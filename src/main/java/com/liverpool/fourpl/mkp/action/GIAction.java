package com.liverpool.fourpl.mkp.action;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.action.BaseAction;
import com.liverpool.fourpl.beans.Capacidad;
import com.liverpool.fourpl.beans.CatalogoFedex;
import com.liverpool.fourpl.beans.CostoVolumetrico;
import com.liverpool.fourpl.beans.Filter;
import com.liverpool.fourpl.beans.NivServ;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.cache.parametro.service.ParametroCache;
import com.liverpool.fourpl.exception.BadReqException;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.mkp.service.GIService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;
import com.liverpool.fourpl.varios.TiempoEntregaMKP;

/**
 * Struts action
 */
public class GIAction extends BaseAction {

    private static final long serialVersionUID = -3641681769187268362L;

    @Autowired
    private GIService giService;

    @Autowired
    private ParametroCache params;

    private String edoOrige;
    private String archivoCsvContentType;
    private String archivoCsvFileName;
    private File archivoCsv;
    Usuario user_Login;
    private String jsonTableFilter;

    private String anio;
    private String semana;
    private String capacidadPorDia;
    
    private File file;
    private List<String> erroresFile;
    
    private String _3PlIdSelected;

    public String getCapacidadPorDia() {
        return capacidadPorDia;
    }

    public void setCapacidadPorDia(String capacidadPorDia) {
        this.capacidadPorDia = capacidadPorDia;
    }

    /**
     * Lists of carriers filtered by already created in nivel de servicio view
     */
    private List<_3PL> lst3PLsNivServ;

    /**
     * Changes from web view
     */
    private Map<String, Map<String, String>> changes;

    /**
     * ======================== Costos volumetricos ==========================
     */

    /**
     * Initialize web view for costros volumetricos
     * 
     * @return
     */
    public String initCostoVolumetrico() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }

        loadCatalogs();
        loadCostosVolumetricos();

        return "inicio";
    }

    public String loadCostosVolumetricos() {
        if (!isValidSession()) {
            return "login";
        }
        
        Filter tableFilter = null;

        try {
            tableFilter = JsonHelper.fromJson(jsonTableFilter, Filter.class);
        }catch(Exception e) {}

        if(tableFilter == null) {
            tableFilter = new Filter();
            tableFilter.setRecords(5);
        }

        String token = getStrToken();
        List<CostoVolumetrico> lstCostosVolumetricos = giService.getCostosVolumeticos(token, tableFilter);
        
        if (lstCostosVolumetricos == null || lstCostosVolumetricos.isEmpty()) {
            lstCostosVolumetricos = new ArrayList<CostoVolumetrico>();
            addFieldError("WARN", "No se encontraron costos volum&eacute;tricos");
        }
        
        List<?> lst3pls = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_3PL");
        
        lstCostosVolumetricos.stream()
            .forEach(cv -> {
                Optional<?> opPl = lst3pls.stream().filter(pl -> ((_3PL)pl).get_3PLID().equals(cv.get_3PLID())).findFirst();
                if(opPl.isPresent()) {
                    cv.set_3PLDescripcion(((_3PL)opPl.get()).get_3PLNombre());
                }else {
                    cv.set_3PLDescripcion(cv.get_3PLID() + " - Sin desc.");
                }
            });
        
        httpServletRequest.getSession(false).setAttribute("LST_COSTVOL", lstCostosVolumetricos);
        return "inicio";
    }

    public String saveCostoVolumetricoChanges() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }
        String token = getStrToken();

        if (changes == null || changes.isEmpty()) {
            addFieldError("WARN", "No se encontraron cambios a guardar");
            return "inicio";
        }
        
        List<CostoVolumetrico> newRecords = new ArrayList<CostoVolumetrico>();

        boolean eixistsError = false;
        for (Entry<String, Map<String, String>> change : changes.entrySet()) {

            if (StringUtils.contains(change.getKey(), "nuevo") && change.getValue().containsKey("min")
                    && change.getValue().containsKey("max") && change.getValue().containsKey("local")
                    && change.getValue().containsKey("foraneo") && change.getValue().containsKey("_3pl")) {

                CostoVolumetrico costVol = new CostoVolumetrico();
                costVol.set_3PLID(change.getValue().get("_3pl"));
                costVol.setVolumenMin(Utils.parseInt(change.getValue().get("min")));
                costVol.setVolumenMax(Utils.parseInt(change.getValue().get("max")));
                costVol.setCostoLocal(Utils.parseFloat(change.getValue().get("local")));
                costVol.setCostoForaneo(Utils.parseFloat(change.getValue().get("foraneo")));
                costVol.setIdModificacion(getSession().getUsuarioId());

                CostoVolumetrico costVolConflicto = getCostoVolumetricoConflict(costVol, newRecords);

                if (costVolConflicto != null) {
                    addFieldError("ERR", "Error guardando nuevo costo, conflicto con el volumen : "
                            + costVolConflicto.getVolumenMin() + " a " + costVolConflicto.getVolumenMax());
                    eixistsError = true;
                } else {
                    newRecords.add(costVol);
                }
            }

            if (!StringUtils.contains(change.getKey(), "nuevo")) {
                final CostoVolumetrico cvCurrent = getCostoVolumetricoByPesos(change.getKey());

                if (change.getValue().containsKey("local")) {
                    cvCurrent.setCostoLocal(Utils.parseFloat(change.getValue().get("local")));
                }
                if (change.getValue().containsKey("foraneo")) {
                    cvCurrent.setCostoForaneo(Utils.parseFloat(change.getValue().get("foraneo")));
                }
                cvCurrent.setIdModificacion(getSession().getUsuarioId());
                if (!giService.actualizarCostoVolumetrico(token, cvCurrent)) {
                    addFieldError("ERR",
                            "Error guardando los cambios para en costo asignado a los pesos : " + change.getKey());
                    eixistsError = true;
                }
            }
        }
        
        for(CostoVolumetrico cv : newRecords) {
            if (!giService.crearCostoVolumetrico(token, cv)) {
                addFieldError("ERR", "Error guardando los cambios para en nuevo costo");
                eixistsError = true;
            }
        }
        
        loadCostosVolumetricos();
        if (!eixistsError) {
            addFieldError("OK", "Cambios guardados");
        }
        return "inicio";
    }
    
    public String saveCostos() {

        clearFieldErrors();
        if(!isValidSession()) {
            return "login";
        }

        if(file == null) {
            addFieldError("errors", "Por favor seleccione un archivo");
            loadCostosVolumetricos();
            return "inicio";
        }

        try {
            ByteArrayResource fileAsResource = new ByteArrayResource(Files.readAllBytes(file.toPath())){
                @Override
                public String getFilename(){
                    return file.getName();
                }
            };  
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileAsResource);

            ResponseJSon responseCreaTrazos = giService.requesMultipartCrearCostos(body, getSession().getUsuarioId());
            if (StringUtils.equals(responseCreaTrazos.getCode(), "OK")) {
                Map<?,?> results = (Map<?, ?>) responseCreaTrazos.getData();
                List<?> errores = (List<?>) results.get("errores");
                
                erroresFile = new ArrayList<String>();
                errores.forEach(obj -> erroresFile.add(String.valueOf(obj)));
                
                addFieldError("OK", responseCreaTrazos.getMessage()+ ", errores: " + errores.size());
            } else {
                addFieldError("ERR", responseCreaTrazos.getMessage());
            }

        } catch (IOException e) {
            addFieldError("ERR", "Error cargando lista de costos: " + ExceptionUtils.getRootCauseMessage(e));
        }

        loadCostosVolumetricos();

        return "inicio";
    }

    public String saveCostoVolumetricoDelete() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }
        String token = getStrToken();

        if (changes == null || changes.isEmpty()) {
            addFieldError("WARN", "No se encontro el costo a eliminar");
            return "inicio";
        }

        boolean eixistsError = false;
        for (Entry<String, Map<String, String>> change : changes.entrySet()) {
            if (!"delete".equals(change.getKey())) {
                continue;
            }

            CostoVolumetrico costVol = new CostoVolumetrico();
            costVol.set_3PLID(change.getValue().get("_3pl"));
            costVol.setVolumenMin(Utils.parseInt(change.getValue().get("min")));
            costVol.setVolumenMax(Utils.parseInt(change.getValue().get("max")));
            costVol.setIdModificacion(getSession().getUsuarioId());

            if (!giService.borrarCostoVolumetrico(token, costVol)) {
                addFieldError("ERR", "Error borrando costo");
                eixistsError = true;
            }
        }

        loadCostosVolumetricos();
        if (!eixistsError) {
            addFieldError("OK", "Costo borrado");
        }
        return "inicio";
    }

    private CostoVolumetrico getCostoVolumetricoByPesos(String idCosto) {
        final List<?> lstPLs = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_COSTVOL");

        if (lstPLs == null || lstPLs.isEmpty()) {
            return new CostoVolumetrico();
        }

        String plMinMax[] = idCosto.split("-");
        for (Object obj : lstPLs) {
            CostoVolumetrico cv = (CostoVolumetrico) obj;
            if(!StringUtils.equals(cv.get_3PLID(), plMinMax[0])){
                continue;
            }
            if (cv.getVolumenMin() == Utils.parseInt(plMinMax[1]) && cv.getVolumenMax() == Utils.parseInt(plMinMax[2])) {
                return cv;
            }
        }
        return new CostoVolumetrico();
    }

    public CostoVolumetrico getCostoVolumetricoConflict(CostoVolumetrico costVol, List<CostoVolumetrico> newRecords) {
        
        Filter tableFilter = new Filter();
        tableFilter.setRecords(10);
        tableFilter.setFilters(new HashMap<String, String>());
        tableFilter.getFilters().put("_3plsid", costVol.get_3PLID());

        String token = getStrToken();
        List<CostoVolumetrico> lstCostosVolumetricos = giService.getCostosVolumeticos(token, tableFilter);
        
        if(lstCostosVolumetricos == null) {
            lstCostosVolumetricos = new ArrayList<CostoVolumetrico>();
        }
        
        lstCostosVolumetricos.addAll(newRecords);

        if (lstCostosVolumetricos == null || lstCostosVolumetricos.isEmpty()) {
            return null;
        }

        for (CostoVolumetrico cv : lstCostosVolumetricos) {
            
            if (costVol.getVolumenMin() >= cv.getVolumenMin() && costVol.getVolumenMin() <= cv.getVolumenMax()) {
                return cv;
            }

            if (costVol.getVolumenMax() >= cv.getVolumenMin() && costVol.getVolumenMax() <= cv.getVolumenMax()) {
                return cv;
            }
        }
        return null;
    }

    /**
     * ======================== Nivel de servicio ==========================
     */

    /**
     * Initialize web view for nivel de servicio
     * 
     * @return
     */
    public String initNivServ() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }

        loadCatalogs();
        loadNivelesDeServicio();

        return "inicio";
    }

    /**
     * Saves all changes occurred for the view Niveles de servicio
     * 
     * @return
     */
    public String saveNivelesDeServicioChanges() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }
        String token = getStrToken();

        if (changes == null || changes.isEmpty()) {
            addFieldError("WARN", "No se encontraron cambios a guardar");
            return "inicio";
        }
        boolean eixistsError = false;
        NivServ nsUp = new NivServ();
        for (Entry<String, Map<String, String>> change : changes.entrySet()) {

            if ("nuevo".equals(change.getKey()) && change.getValue().containsKey("iptCbx")
                    && change.getValue().containsKey("iptTxt") && change.getValue().containsKey("iptCkb")) {
                NivServ nivServ = new NivServ();
                nivServ.set_3PLID(change.getValue().get("iptCbx").trim());
                nivServ.setPuntaje(Utils.parseFloat(change.getValue().get("iptTxt")));
                nivServ.setEstatus(Utils.parseBoolean(change.getValue().get("iptCkb")));
                if (!giService.crearNiveleDeServicio(token, nivServ)) {
                    addFieldError("ERR", "Error guardando los cambios para en nuevo nievl de servicio");
                    eixistsError = true;
                }
            }

            if (!"nuevo".equals(change.getKey())) {
                final NivServ nsCurrent = getNivServBy3PlId(change.getKey());

                nsUp.set_3PLID(change.getKey().trim());
                nsUp.setPuntaje(nsCurrent.getPuntaje());
                nsUp.setEstatus(nsCurrent.getEstatus());

                if (change.getValue().containsKey("iptTxt")) {
                    nsUp.setPuntaje(Utils.parseFloat(change.getValue().get("iptTxt")));
                }
                if (change.getValue().containsKey("iptCkb")) {
                    nsUp.setEstatus(Utils.parseBoolean(change.getValue().get("iptCkb")));
                }
                if (!giService.actualizarNiveleDeServicio(token, nsUp)) {
                    addFieldError("ERR", "Error guardando los cambios el nivel de servicio " + change.getKey());
                    eixistsError = true;
                }
            }
        }
        loadNivelesDeServicio();
        if (!eixistsError) {
            addFieldError("OK", "Cambios guardados");
        }
        return "inicio";
    }

    private NivServ getNivServBy3PlId(String id) {
        final List<?> lstPLs = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_NIVSERV");
        for (Object obj : lstPLs) {
            NivServ nv = (NivServ) obj;
            if (nv.get_3PLID().contains(id)) {
                return nv;
            }
        }
        return new NivServ();
    }

    private void loadNivelesDeServicio() {
        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
        List<NivServ> lstNivelesServ = giService.getNivelesDeServicio(token);
        httpServletRequest.getSession(false).setAttribute("LST_NIVSERV", lstNivelesServ);

        if (lstNivelesServ == null || lstNivelesServ.isEmpty()) {
            addFieldError("WARN", "No se encontraron costos volum&eacute;tricos");
        }
    }

    public List<_3PL> getLst3PLsNivServ() {
        final List<?> lstObj3Pls = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_3PL");
        final List<?> lstObjsNivServ = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_NIVSERV");
        lst3PLsNivServ = new ArrayList<_3PL>();
        if (lstObj3Pls == null) {
            return lst3PLsNivServ;
        }
        if (lstObjsNivServ == null) {
            lstObj3Pls.forEach(obj -> {
                lst3PLsNivServ.add((_3PL) obj);
            });
            return lst3PLsNivServ;
        }
        for (Object objPl : lstObj3Pls) {
            Optional<?> opNs = lstObjsNivServ.stream().filter((objNs) -> {
                String plId = ((NivServ) objNs).get_3PLID().substring(0, ((NivServ) objNs).get_3PLID().indexOf("-"));
                return ((_3PL) objPl).get_3PLID().equals(plId.trim());
            }).findFirst();
            if (!opNs.isPresent()) {
                lst3PLsNivServ.add((_3PL) objPl);
            }
        }
        return lst3PLsNivServ;
    }

    public void setLst3PLsNivServ(List<_3PL> lst3pLs) {
        lst3PLsNivServ = lst3pLs;
    }

    /**
     * ======================== Tiempos de entrega ==========================
     */

    public String initTmpEntrega() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        loadCatalogs();
        String threePlId = httpServletRequest.getParameter("_3PlIdSelected");
        String estadoOrigen = httpServletRequest.getParameter("edoOrige");

        set_3PlIdSelected(httpServletRequest.getParameter("_3PlIdSelected"));
        setEdoOrige(estadoOrigen);
        if (threePlId != null && !threePlId.trim().isEmpty()) {
            loadEstados();
        } else {
            httpServletRequest.getSession(false).removeAttribute("LST_ESTADOS");
        }

        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
        List<TiempoEntregaMKP> lstTiempos = giService.getTiempoEntregaProEdo(token, threePlId, estadoOrigen);
        httpServletRequest.getSession(false).setAttribute("LST_TMPENTG", lstTiempos);

        if (lstTiempos == null || lstTiempos.isEmpty()) {
            addFieldError("WARN", "No se encontraron tiempos de entrega para los criterios seleccionados.");
        }

        return "inicio";
    }

    public String saveTiempoEntregaDelete() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }
        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");

        if (changes == null || changes.isEmpty()) {
            addFieldError("WARN", "No se encontro el tiempo de entrega a eliminar");
            return "inicio";
        }

        boolean eixistsError = false;
        for (Entry<String, Map<String, String>> change : changes.entrySet()) {
            if (!"delete".equals(change.getKey())) {
                continue;
            }
            String threePlId = obtenerCodigo(change.getValue().get("threePlId"));
            String edoOrigen = obtenerCodigo(change.getValue().get("edoOrigen"));
            String edoDestino = obtenerCodigo(change.getValue().get("edoDestino"));
            ;

            if (threePlId == null || edoOrigen == null || edoDestino == null) {
                addFieldError("ERR", "Faltan campos para borrar el tiempo de entrega");
                eixistsError = true;
                continue;
            }
            TiempoEntregaMKP timeMkp = new TiempoEntregaMKP();
            timeMkp.setThreePlId(threePlId);
            timeMkp.setEdoOrigen(edoOrigen);
            timeMkp.setEdoDestino(edoDestino);

            if (!giService.borrarTiempoEntrega(token, timeMkp)) {
                addFieldError("ERR", "Error borrando tiempo de entrega");
                eixistsError = true;
            }
        }

        loadTiempoEntrega();
        if (!eixistsError) {
            addFieldError("OK", "Tiempo de entrega borrado");
        }
        return "inicio";
    }

    public String buscarPor_3PL() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }

        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
        String threePlId = httpServletRequest.getParameter("_3PlIdSelected");
        String estadoOrigen = httpServletRequest.getParameter("edoOrige");

        set_3PlIdSelected(threePlId);
        setEdoOrige(estadoOrigen);

        List<TiempoEntregaMKP> lstTiempos = giService.getTiempoEntregaProEdo(token, threePlId, null);
        httpServletRequest.getSession(false).setAttribute("LST_TMPENTG", lstTiempos);

        if (lstTiempos == null || lstTiempos.isEmpty()) {
            addFieldError("WARN", "No se encontraron tiempos de entrega para la paquetería seleccionada.");
        }

        return "inicio";
    }

    public String saveTiempoEntregaUpdate() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }

        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
        user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

        if (changes == null || changes.isEmpty()) {
            addFieldError("WARN", "No se encontr&oacute; el tiempo de entrega a actualizar");
            return "inicio";
        }

        boolean existsError = false;

        for (Entry<String, Map<String, String>> change : changes.entrySet()) {
            if (!"update".equals(change.getKey())) {
                continue;
            }
            String threePlId = obtenerCodigo(change.getValue().get("threePlId"));
            String edoOrigen = obtenerCodigo(change.getValue().get("edoOrigen"));
            String edoDestino = obtenerCodigo(change.getValue().get("edoDestino"));
            String tiempoEntregaStr = change.getValue().get("tiempoEntrega");

            if (threePlId == null || edoOrigen == null || edoDestino == null || tiempoEntregaStr == null) {
                addFieldError("ERR", "Faltan campos para actualizar el tiempo de entrega");
                existsError = true;
                continue;
            }

            TiempoEntregaMKP timeMkp = new TiempoEntregaMKP();
            timeMkp.setThreePlId(threePlId);
            timeMkp.setEdoOrigen(edoOrigen);
            timeMkp.setEdoDestino(edoDestino);
            timeMkp.setTiempoEntrega(tiempoEntregaStr);
            timeMkp.setIdCreacion(user_Login.getUsuarioId());

            if (!giService.actualizarTiempoEntrega(token, timeMkp)) {
                addFieldError("ERR", "Error actualizando tiempo de entrega");
                existsError = true;
            }
        }

        loadTiempoEntrega();
        if (!existsError) {
            addFieldError("OK", "Tiempo de entrega actualizado correctamente");
        }

        return "inicio";
    }

    private String obtenerCodigo(String valor) {
        if (valor == null || !valor.contains(" - "))
            return valor;
        return valor.split(" - ")[0].trim();
    }

    public String cargarTiempoEntregaDesdeArchivo() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        if (archivoCsv == null) {
            addFieldError("ERR", "Debe seleccionar un archivo CSV.");
            return loadTiempoEntrega();
        }

        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
        user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
        String usuario = user_Login != null ? user_Login.getUsuarioId() : null;

        try {
            ResponseJSon response = giService.cargaMasivaTiempoEntrega(archivoCsv, usuario, token);

            if (response != null) {
                switch (response.getCode()) {
                case "OK":
                    addFieldError("OK", response.getMessage());
                    break;
                default:
                    addFieldError("ERR", response.getMessage());
                    break;
                }
            } else {
                addFieldError("ERR", "Error desconocido al procesar la respuesta.");
            }

        } catch (BadReqException bre) {
            addFieldError("ERR", bre.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            addFieldError("ERR", "Error: " + ExceptionUtils.getRootCauseMessage(e));
        }

        return loadTiempoEntrega();
    }

    public String loadTiempoEntrega() {
        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
        List<TiempoEntregaMKP> lstTiempos = giService.getTiempoEntrega(token);
        httpServletRequest.getSession(false).setAttribute("LST_TMPENTG", lstTiempos);

        if (lstTiempos == null || lstTiempos.isEmpty()) {
            addFieldError("WARN", "No se encontraron tiempos de entrega");
        }

        return "inicio";
    }

    public String getEdoOrige() {
        return edoOrige;
    }

    public void setEdoOrige(String edoOrige) {
        httpServletRequest.getSession(false).setAttribute("GI_TMPEntrega", edoOrige);
        this.edoOrige = edoOrige;

    }

    public File getArchivoCsv() {
        return archivoCsv;
    }

    public void setArchivoCsv(File archivoCsv) {
        this.archivoCsv = archivoCsv;
    }

    public String getArchivoCsvContentType() {
        return archivoCsvContentType;
    }

    public void setArchivoCsvContentType(String ct) {
        this.archivoCsvContentType = ct;
    }

    public void setArchivoCsvFileName(String fn) {
        this.archivoCsvFileName = fn;
    }

    public String getArchivoCsvFileName() {
        return archivoCsvFileName;
    }

    /**
     * ======================== CAPACIDADES ==========================
     */

    public String initCapacidades() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(LocalDate.now().getYear());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        loadCatalogs();

        String threePlIdRaw = httpServletRequest.getParameter("_3PlIdSelected");
        String threePlId = obtenerCodigo(threePlIdRaw);
        set_3PlIdSelected(threePlIdRaw);

        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");

        List<Capacidad> lstTiempos;

        if (threePlId != null && !threePlId.trim().isEmpty()) {
            lstTiempos = giService.getCapacidadesPorProveedor(token, threePlId, anio, semana);
            System.out.printf("📦 Buscando capacidades con: 3PL=%s, año=%s, semana=%s%n", threePlId, anio, semana);
        } else {
            lstTiempos = giService.getCapacidades(token, anio, semana);
        }

        httpServletRequest.getSession(false).setAttribute("LST_CAPAC", lstTiempos);

        if (lstTiempos == null || lstTiempos.isEmpty()) {
            addFieldError("WARN", "No se encontraron capacidades para los criterios seleccionados.");
        }

        setCurrentJspPage("/mkp/gi/jsp/capacidad.jsp");

        return "inicio";
    }

    public String insertCapacidad() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        String token = getStrToken();
        String changesJson = httpServletRequest.getParameter("changes");

        if (changesJson == null || changesJson.trim().isEmpty()) {
            addFieldError("ERR", "No se recibió información para insertar.");
            return "inicio";
        }

        Map<String, Object> parsed;
        try {
            parsed = JsonHelper.fromJson(changesJson, new TypeToken<Map<String, Object>>() {
            }.getType());
        } catch (Exception ex) {
            ex.printStackTrace();
            addFieldError("ERR", "Formato JSON inválido.");
            return "inicio";
        }

        Object insertObj = parsed.get("insert");

        List<Capacidad> capacidades;
        try {
            capacidades = JsonHelper.fromJson(JsonHelper.toJson(insertObj), new TypeToken<List<Capacidad>>() {
            }.getType());
        } catch (Exception ex) {
            ex.printStackTrace();
            addFieldError("ERR", "Error al procesar capacidades.");
            return "inicio";
        }

        if (capacidades == null || capacidades.isEmpty()) {
            addFieldError("ERR", "No hay registros para insertar.");
            return "inicio";
        }

        for (Capacidad capacidad : capacidades) {
            ResponseJSon response = giService.insertCapacidad(token, capacidad);
            if (response == null || !"OK".equals(response.getCode())) {
                addFieldError("ERR", response != null ? response.getMessage() : "Error al registrar capacidad.");
                return "inicio";
            }
        }

        loadCapacidades();

        addFieldError("OK", "Capacidades registradas correctamente");
        return "inicio";
    }

    public String loadCapacidades() {
        if (!isValidSession()) {
            return "login";
        }

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(Year.now().getValue());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        String token = getStrToken();
        List<Capacidad> lstCapacidades = giService.getCapacidades(token, anio, semana);
        httpServletRequest.getSession(false).setAttribute("LST_CAPAC", lstCapacidades);

        if (lstCapacidades == null || lstCapacidades.isEmpty()) {
            addFieldError("WARN", "No se encontraron capacidades");
        }

        return SUCCESS;
    }

    // CAPACIDAD STS
    public String initCapacidadSTD() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(LocalDate.now().getYear());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        String threePlIdRaw = httpServletRequest.getParameter("threePlStdId");
        String threePlId = obtenerCodigo(threePlIdRaw);

        set_3PlIdSelected(threePlIdRaw);
        String proveedorNombre = "";
        List<?> proveedores = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_3PL");

        if (proveedores != null) {
            for (Object obj : proveedores) {
                _3PL prov = (_3PL)obj;
                if (threePlIdRaw != null && threePlIdRaw.equals(prov.get_3PLID())) {
                    proveedorNombre = prov.get_3PLNombre();
                    break;
                }
            }
        }

        httpServletRequest.getSession(false).setAttribute("PROVEEDOR_NOMBRE", proveedorNombre);

        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");

        List<Capacidad> total = this.obtenerCapacidadConfig(token, threePlId, anio, semana);
        List<Capacidad> consumida = this.obtenerCapacidadConsuConfig(token, threePlId, anio, semana);

        Map<String, Integer> restantePorDia = obtenerCapacidadRestante(total, consumida);
        httpServletRequest.getSession(false).setAttribute("capacidadRestantePorDia", restantePorDia);

        setCurrentJspPage("/mkp/gi/jsp/capacidad-std.jsp");
        return "inicio";
    }

    private List<Capacidad> obtenerCapacidadConfig(String token, String plid, String anio, String semana) {
        List<Capacidad> lstCapacidad = giService.getCapacidadPro(token, plid, anio, semana);

        if (lstCapacidad != null && !lstCapacidad.isEmpty()) {
            Map<String, Capacidad> capacidadPorDia = new LinkedHashMap<>();

            lstCapacidad.sort(Comparator.comparing(Capacidad::getFecha));

            Iterator<Capacidad> it = lstCapacidad.iterator();
            while (it.hasNext()) {
                Capacidad cap = it.next();
                String dia = cap.getFecha();
                capacidadPorDia.put(dia, cap);
            }

            httpServletRequest.getSession(false).setAttribute("capacidadPorDia", capacidadPorDia);
        }

        return lstCapacidad;
    }

    private List<Capacidad> obtenerCapacidadConsuConfig(String token, String plid, String anio, String semana) {
        List<Capacidad> lstCapacidad = giService.getCapacidadConsuPro(token, plid, anio, semana);

        if (lstCapacidad != null && !lstCapacidad.isEmpty()) {
            Map<String, Capacidad> capacidadPorDia = new LinkedHashMap<>();

            lstCapacidad.sort(Comparator.comparing(Capacidad::getFecha));

            Iterator<Capacidad> it = lstCapacidad.iterator();
            while (it.hasNext()) {
                Capacidad cap = it.next();
                String dia = cap.getFecha();
                capacidadPorDia.put(dia, cap);
            }

            httpServletRequest.getSession(false).setAttribute("capacidadPorDiaConsumida", capacidadPorDia);
        }
        return lstCapacidad;
    }

    private Map<String, Integer> obtenerCapacidadRestante(List<Capacidad> total, List<Capacidad> consumida) {
        Map<String, Integer> totalPorDia = total.stream()
                .collect(Collectors.toMap(Capacidad::getFecha, Capacidad::getCapacidad, (a, b) -> b));

        Map<String, Integer> consumidaPorDia = consumida.stream()
                .collect(Collectors.toMap(Capacidad::getFecha, Capacidad::getCapacidad, (a, b) -> b));

        Map<String, Integer> restantePorDia = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : totalPorDia.entrySet()) {
            String dia = entry.getKey();
            int totalCap = entry.getValue();
            int consumidaCap = consumidaPorDia.getOrDefault(dia, 0);
            int restante = totalCap - consumidaCap;
            restantePorDia.put(dia, restante);
        }

        return restantePorDia;
    }

    public String actualizarDiaEspecifico() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        String token = getStrToken();
        String jsonCapacidadesModificadas = httpServletRequest.getParameter("capacidadesModificadas");

        TypeToken<Map<String, Capacidad>> lstString = new TypeToken<Map<String, Capacidad>>() {};
        Map<String, Capacidad> capaModi = JsonHelper.fromJson(jsonCapacidadesModificadas, lstString);

        if (capaModi == null || capaModi.isEmpty()) {
            addFieldError("WARN", "Modifique un valor antes de guardar.");
            return "inicio";
        }

        Map<?, ?> capacidadConsumida = (Map<?, ?>) getJspInput("capacidadPorDiaConsumida");

        if (capacidadConsumida == null) {
            addFieldError("ERR", "No se encontro la capacidad consumida para el día.");
            return "inicio";
        }

        for(Entry<String, Capacidad> cap : capaModi.entrySet()) {
            try {
                if (cap.getValue().getCapacidad() < ((Capacidad)capacidadConsumida.get(cap.getKey())).getCapacidad()) {
                    SimpleDateFormat sdf = new SimpleDateFormat("EEEE");
                    SimpleDateFormat sdfCD = new SimpleDateFormat("yyyy/MM/dd");
                    addFieldError("ERR", "El nuevo valor no puede ser menor a la capacidad consumida. Fecha : " + sdf.format(sdfCD.parse(cap.getValue().getFechaCapacidad())) + " -> " + cap.getValue().getFechaCapacidad());
                    return "inicio";
                }
            }catch(Exception e) {
                addFieldError("ERR", "El valor ingresado no es válido.");
                return "inicio";
            }
        }

        List<Capacidad> lstCapModi = capaModi.entrySet().stream()
                .map(e -> e.getValue())
                .collect(Collectors.toList());

        ResponseJSon response = giService.actualizarCapacidad(token, lstCapModi);

        if (response == null || !"OK".equals(response.getCode())) {
            addFieldError("ERR", response != null ? response.getMessage() : "Error al actualizar capacidad.");
            return "inicio";
        }

        addFieldError("OK", "Dias actualizado correctamente.");
        loadCapacidadesStd(); // actualiza lista

        setCurrentJspPage("/mkp/gi/jsp/capacidad-std.jsp");
        return "inicio";
    }

    public String loadCapacidadesStd() {
        if (!isValidSession()) {
            return "login";
        }

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(Year.now().getValue());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        String token = getStrToken();

        String threePlId = (String) httpServletRequest.getSession(false).getAttribute("GI_COSTVOL_3PLSELECTED");
        if (threePlId == null || threePlId.trim().isEmpty()) {
            addFieldError("ERR", "No se ha seleccionado una paquetería (3PL).");
            return "inicio";
        }

        List<Capacidad> total = this.obtenerCapacidadConfig(token, threePlId, anio, semana);
        List<Capacidad> consumida = this.obtenerCapacidadConsuConfig(token, threePlId, anio, semana);

        Map<String, Integer> restantePorDia = obtenerCapacidadRestante(total, consumida);

        httpServletRequest.getSession(false).setAttribute("capacidadRestantePorDia", restantePorDia);

        return "success";
    }


    /**
     * ======================== Reusable methods ==========================
     */

    public String initCapacidadOVR() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(LocalDate.now().getYear());
        }
        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }
        httpServletRequest.getSession(false).setAttribute("SEMANA_ACTUAL", semana);

        String threePlIdRaw = httpServletRequest.getParameter("threePlStdId");
        String threePlId = obtenerCodigo(threePlIdRaw);

        set_3PlIdSelected(threePlId);

        String proveedorNombre = "";
        List<?> proveedores = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_3PL");

        if (proveedores != null) {
            for (Object obj : proveedores) {
                _3PL prov = (_3PL) obj;
                if (threePlIdRaw != null && threePlIdRaw.equals(prov.get_3PLID())) {
                    System.out.println("codigo raw nombre " + threePlIdRaw);
                    System.out.println("nombre " + prov.get_3PLNombre());
                    proveedorNombre = prov.get_3PLNombre();
                    break;
                }
            }
        }
        httpServletRequest.getSession(false).setAttribute("PROVEEDOR_NOMBRE", proveedorNombre);

        httpServletRequest.getSession(false).removeAttribute("capacidadOvr");
        httpServletRequest.getSession(false).removeAttribute("capacidadOvrTodos");

        loadEstados();

        setCurrentJspPage("/mkp/gi/jsp/capacidad-over.jsp");
        return "inicio";
    }


    public String cargarCapacidadOVR() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(LocalDate.now().getYear());
        }
        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        httpServletRequest.getSession(false).removeAttribute("capacidadOvr");
        httpServletRequest.getSession(false).removeAttribute("capacidadOvrTodos");

        String estadoOrigen = httpServletRequest.getParameter("edoOrige");
        String semanaSelected = httpServletRequest.getParameter("semanaSelected");


        setEdoOrige(estadoOrigen);

        String three3plId = this.get_3PlIdSelected();

        loadEstados();

        if (estadoOrigen != null && !estadoOrigen.trim().isEmpty()) {
            String token = getStrToken();
            this.obtenerCapacidadOver(token, three3plId, anio, semanaSelected, estadoOrigen);
        }else {
            addFieldError("WARN", "Selecciona un estado.");
        }
        semana = semanaSelected;

        return "inicio";
    }


    public String cargarAllCapacidadOVR() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(LocalDate.now().getYear());
        }
        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        httpServletRequest.getSession(false).removeAttribute("capacidadOvr");
        httpServletRequest.getSession(false).removeAttribute("capacidadOvrTodos");

        String three3plId = this.get_3PlIdSelected();

        loadEstados();

        String token = getStrToken();

        try {
            this.obtenerCapacidadOverTodos(token, three3plId, anio, semana, "");
        } catch (Exception e) {
            // Atrapas el error y lo manejas tú mismo
            addFieldError("WARN", "No se encontraron capacidades para ningun estado: " );
            return "inicio";
        }

        return "inicio";
    }


    private List<Capacidad> obtenerCapacidadOver(String token, String plid, String anio, String semana, String estado) {
        List<Capacidad> lstCapacidad = giService.getCapacidadOver(token, plid, anio, semana, estado);

        if (lstCapacidad != null && !lstCapacidad.isEmpty()) {
            Map<String, Capacidad> capacidadPorDia = new LinkedHashMap<>();

            lstCapacidad.sort(Comparator.comparing(Capacidad::getFecha));

            for (Capacidad cap : lstCapacidad) {
                String dia = cap.getFecha();
                capacidadPorDia.put(dia, cap);
            }

            httpServletRequest.getSession(false).setAttribute("capacidadOvr", capacidadPorDia);
            List<Capacidad> consumida = this.obtenerCapacidadConsuOVR(token, plid, anio, semana, estado, lstCapacidad);

            this.obtenerCapacidadRestanteOVR(lstCapacidad, consumida);

        } else {
            addFieldError("WARN", "No se encontraron capacidades para el estado.");
        }

        return lstCapacidad;
    }

    private List<Capacidad> obtenerCapacidadConsuOVR(String token, String plid, String anio, String semana, String estado, List<Capacidad> totalList) {
        List<Capacidad> lstCapacidad = giService.getCapacidadOverConsu(token, plid, anio, semana, estado);

        Map<String, Capacidad> capacidadPorDia = new LinkedHashMap<>();

        if (lstCapacidad != null && !lstCapacidad.isEmpty()) {
            lstCapacidad.sort(Comparator.comparing(Capacidad::getFecha));
            for (Capacidad cap : lstCapacidad) {
                capacidadPorDia.put(cap.getFecha(), cap);
            }
        } else {
            for (Capacidad totalCap : totalList) {
                Capacidad dummy = new Capacidad();
                dummy.setFecha(totalCap.getFecha());
                dummy.setCapacidad(0);
                dummy.setCategoriaId(totalCap.getCategoriaId());
                dummy.set_3PLID(totalCap.get_3PLID());
                capacidadPorDia.put(dummy.getFecha(), dummy);
            }
        }

        httpServletRequest.getSession(false).setAttribute("capacidadPorDiaConsumidaOvr", capacidadPorDia);

        return new ArrayList<>(capacidadPorDia.values());
    }


    private Map<String, Integer> obtenerCapacidadRestanteOVR(List<Capacidad> total, List<Capacidad> consumida) {
        Map<String, Integer> totalPorDia = total.stream()
                .collect(Collectors.toMap(Capacidad::getFecha, Capacidad::getCapacidad, (a, b) -> b));

        Map<String, Integer> consumidaPorDia = consumida.stream()
                .collect(Collectors.toMap(Capacidad::getFecha, Capacidad::getCapacidad, (a, b) -> b));

        Map<String, Integer> restantePorDia = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : totalPorDia.entrySet()) {
            String dia = entry.getKey();
            int totalCap = entry.getValue();
            int consumidaCap = consumidaPorDia.getOrDefault(dia, 0);
            int restante = totalCap - consumidaCap;
            restantePorDia.put(dia, restante);
        }

        httpServletRequest.getSession(false).setAttribute("capacidadPorDiaRestanteOvr", restantePorDia);

        return restantePorDia;
    }


    private void obtenerCapacidadOverTodos(String token, String plid, String anio, String semana, String estadoOg) {
        List<Capacidad> totalList = giService.getCapacidadOver(token, plid, anio, semana, estadoOg);
        List<Capacidad> consumidaList = giService.getCapacidadOverConsu(token, plid, anio, semana, estadoOg);
        List<?> estados = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_ESTADOS");

        Map<String, Map<String, Capacidad>> totalPorEstado = new HashMap<>();
        Map<String, Map<String, Capacidad>> consumidaPorEstado = new HashMap<>();

        for (Capacidad cap : totalList) {
            String categoriaId = cap.getCategoriaId();
            if (categoriaId == null) {
                continue;
            }

            String estado = estados.stream().filter(e -> categoriaId.equals(((CatalogoFedex)e).getCodigoEstado()))
                    .map(e -> ((CatalogoFedex)e).getEstado()).findFirst().orElse(null);

            if (estado != null) {
                totalPorEstado.computeIfAbsent(estado, k -> new HashMap<>()).put(cap.getFecha(), cap);
            }
        }

        if(consumidaList != null)
            for (Capacidad cap : consumidaList) {
                String categoriaId = cap.getCategoriaId();
                if (categoriaId == null) {
                    continue;
                }

                String estado = estados.stream().filter(e -> categoriaId.equals(((CatalogoFedex)e).getCodigoEstado()))
                        .map(e -> ((CatalogoFedex)e).getEstado()).findFirst().orElse(null);

                if (estado != null) {
                    consumidaPorEstado.computeIfAbsent(estado, k -> new HashMap<>()).put(cap.getFecha(), cap);
                }
            }
        Map<String, Map<String, CapacidadTriple>> capacidadFinal = new LinkedHashMap<>();

        for (Map.Entry<String, Map<String, Capacidad>> totalEntry : totalPorEstado.entrySet()) {
            String estado = totalEntry.getKey();
            Map<String, Capacidad> totalPorDia = totalEntry.getValue();

            Map<String, Capacidad> consumidaPorDia = consumidaPorEstado.computeIfAbsent(estado, k -> new HashMap<>());

            for (String dia : totalPorDia.keySet()) {
                consumidaPorDia.computeIfAbsent(dia, d -> {
                    Capacidad dummy = new Capacidad();
                    dummy.setFecha(d);
                    dummy.setCapacidad(0);
                    dummy.setCategoriaId(totalPorDia.get(d).getCategoriaId());
                    dummy.set_3PLID(totalPorDia.get(d).get_3PLID());
                    return dummy;
                });
            }

            Map<String, CapacidadTriple> triplePorDia = new LinkedHashMap<>();
            List<String> fechasOrdenadas = new ArrayList<>(totalPorDia.keySet());
            fechasOrdenadas.sort(Comparator.naturalOrder());

            for (String dia : fechasOrdenadas) {
                Capacidad total = totalPorDia.get(dia);
                Capacidad consumida = consumidaPorDia.get(dia);
                int restante = total.getCapacidad() - consumida.getCapacidad();

                CapacidadTriple triple = new CapacidadTriple(total, consumida, restante);
                triplePorDia.put(dia, triple);
            }

            capacidadFinal.put(estado, triplePorDia);
        }

        httpServletRequest.getSession(false).setAttribute("capacidadOvrTodos", capacidadFinal);
    }

    public String insertCapacidadOver() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        String token = getStrToken();
        String changesJson = httpServletRequest.getParameter("changes");

        if (changesJson == null || changesJson.trim().isEmpty()) {
            addFieldError("ERR", "No se recibió información para insertar.");
            return "inicio";
        }

        Map<String, Object> parsed;
        try {
            parsed = JsonHelper.fromJson(changesJson, new TypeToken<Map<String, Object>>() {
            }.getType());
        } catch (Exception ex) {
            ex.printStackTrace();
            addFieldError("ERR", "Formato JSON inválido.");
            return "inicio";
        }

        if (parsed == null || !parsed.containsKey("insert")) {
            addFieldError("ERR", "No se encontró la clave 'insert' en el JSON.");
            return "inicio";
        }

        Object insertObj = parsed.get("insert");

        List<Capacidad> capacidades;
        try {
            capacidades = JsonHelper.fromJson(JsonHelper.toJson(insertObj), new TypeToken<List<Capacidad>>() {
            }.getType());
        } catch (Exception ex) {
            ex.printStackTrace();
            addFieldError("ERR", "Error al procesar capacidades.");
            return "inicio";
        }

        if (capacidades == null || capacidades.isEmpty()) {
            addFieldError("ERR", "No hay registros para insertar.");
            return "inicio";
        }

        String fechaStr = capacidades.get(0).getFecha().replace("/", "-");
        LocalDate fecha = LocalDate.parse(fechaStr);

        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        semana = String.valueOf(fecha.get(weekFields.weekOfWeekBasedYear()));

        for (Capacidad capacidad : capacidades) {
            Capacidad nueva = new Capacidad();
            nueva.set_3PLID(capacidad.get_3PLID());
            nueva.setCategoria("estado");
            nueva.setCategoriaId(capacidad.getCategoriaId());
            nueva.setCapacidad(capacidad.getCapacidad());
            nueva.setEstatus(true);

            nueva.setFecha(capacidad.getFecha().replace("-", "/"));

            ResponseJSon response = giService.insertCapacidadOver(token, nueva);
            if (response == null || !"OK".equals(response.getCode())) {
                addFieldError("ERR", response != null ? response.getMessage() : "Error al registrar capacidad.");
                return "inicio";
            }
        }

        loadCapacidadesOver();
        addFieldError("OK", "Capacidades registradas correctamente.");
        return "inicio";
    }

    public String loadCapacidadesOver() {
        if (!isValidSession()) {
            return "login";
        }

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(Year.now().getValue());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        String token = getStrToken();

        String threePlId = (String) httpServletRequest.getSession(false).getAttribute("GI_COSTVOL_3PLSELECTED");
        if (threePlId == null || threePlId.trim().isEmpty()) {
            addFieldError("ERR", "No se ha seleccionado una paquetería (3PL).");
            return "inicio";
        }

        String estadoOrigen = httpServletRequest.getParameter("edoOrige");

        this.obtenerCapacidadOver(token, threePlId, anio, semana, estadoOrigen);
        return "success";
    }

    public String updateCapacidadOver() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        String token = getStrToken();
        String jsonCapacidadesModificadas = httpServletRequest.getParameter("capacidadesModificadas");

        TypeToken<Map<String, Capacidad>> lstString = new TypeToken<Map<String, Capacidad>>() {};
        Map<String, Capacidad> capaModi = JsonHelper.fromJson(jsonCapacidadesModificadas, lstString);

        if (capaModi == null || capaModi.isEmpty()) {
            addFieldError("WARN", "Modifique un valor antes de guardar.");
            return "inicio";
        }

        Map<?, ?> capacidadConsumida = (Map<?, ?>) getJspInput("capacidadPorDiaConsumidaOvr");

        if (capacidadConsumida == null) {
            addFieldError("ERR", "No se encontró la capacidad consumida para el día.");
            return "inicio";
        }

        for(Entry<String, Capacidad> cap : capaModi.entrySet()) {
            try {
                if (cap.getValue().getCapacidad() < ((Capacidad)capacidadConsumida.get(cap.getKey())).getCapacidad()) {
                    addFieldError("ERR", "El nuevo valor no puede ser menor a la capacidad consumida.");
                    return "inicio";
                }
            }catch(Exception e) {
                addFieldError("ERR", "El valor ingresado no es válido.");
                return "inicio";
            }
        }

        List<Capacidad> lstCapModi = capaModi.entrySet().stream().map(e -> e.getValue()).collect(Collectors.toList());

        ResponseJSon response = giService.updateCapacidadOver(token, lstCapModi);

        if (response == null || !"OK".equals(response.getCode())) {
            addFieldError("ERR", response != null ? response.getMessage() : "Error al actualizar capacidad.");
            return "inicio";
        }

        addFieldError("OK", "Capacidad actualizada correctamente.");

        loadCapacidadesOver(); 
        return "inicio";
    }

    public void setAnio(String anio) {
        this.anio = anio;
    }

    public String getAnio() {
        return anio;
    }

    public void setSemana(String semana) {
        this.semana = semana;
    }

    public String getSemana() {
        return semana;
    }

    /**
     * ======================== Reusable methods ==========================
     */

    private void loadCatalogs() {
        String token = getStrToken();
        List<_3PL> lst3pls = giService.get3plByEmpresa(token, params.get(Constantes.ID_EMPRESA_MKPL));
        httpServletRequest.getSession(false).setAttribute("LST_3PL", lst3pls);
    }

    public String getChanges() {
        return JsonHelper.toJson(changes);
    }

    public void setChanges(String changes) {
        try {
            TypeToken<Map<String, Map<String, String>>> changesType = new TypeToken<Map<String, Map<String, String>>>() {
            };
            this.changes = JsonHelper.fromJson(changes, changesType.getType());
        } catch (Exception e) {
            this.changes = new HashMap<>();
            System.out.println("Error leyendo cambios : " + ExceptionUtils.getRootCauseMessage(e));
        }
    }

    public String get_3PLDescSelected() {
        final List<?> lstObj3Pls = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_3PL");
        Optional<?> op3Pl = lstObj3Pls.stream().filter(ojb3Pl -> {
            return ((_3PL) ojb3Pl).get_3PLID().equals(_3PlIdSelected);
        }).findFirst();
        return ((_3PL) op3Pl.get()).get_3PLID() + " - " + ((_3PL) op3Pl.get()).get_3PLNombre();
    }

    private void loadEstados() {
        String token = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
        List<CatalogoFedex> lst3pls = giService.getEstados(token);
        httpServletRequest.getSession(false).setAttribute("LST_ESTADOS", lst3pls);
    }

    public String get_3PlIdSelected() {
        Object obj3PlSel = httpServletRequest.getSession(false).getAttribute("GI_COSTVOL_3PLSELECTED");
        if (obj3PlSel != null) {
            _3PlIdSelected = String.valueOf(obj3PlSel);
        }
        return _3PlIdSelected;
    }

    public void set_3PlIdSelected(String _3PlIdSelected) {
        httpServletRequest.getSession(false).setAttribute("GI_COSTVOL_3PLSELECTED", _3PlIdSelected);
        this._3PlIdSelected = _3PlIdSelected;
    }

    public String getJsonTableFilter() {
        return jsonTableFilter;
    }

    public void setJsonTableFilter(String jsonTableFilter) {
        this.jsonTableFilter = jsonTableFilter;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public List<String> getErroresFile() {
        return erroresFile;
    }

    public void setErroresFile(List<String> erroresFile) {
        this.erroresFile = erroresFile;
    }

}