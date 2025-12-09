package com.liverpool.fourpl.action;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.EwmRuta;
import com.liverpool.fourpl.beans.EwmTrazo;
import com.liverpool.fourpl.beans.Filter;
import com.liverpool.fourpl.beans.LogisticaTrazo;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.TipoEntrega;
import com.liverpool.fourpl.beans.TrazoLogisticoAuditoriaBean;
import com.liverpool.fourpl.cache.parametro.service.ParametroCache;
import com.liverpool.fourpl.dao.UtilDao;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.service.LogisticRouteService;
import com.liverpool.fourpl.util.Constantes;

public class LogisticRouteAction extends BaseAction {

    private static final long serialVersionUID = -7223264479472147147L;

    @Autowired
    private LogisticRouteService logisticRouteService;
    @Autowired
    private UtilDao utilDao;
    @Autowired
    private ParametroCache params;

    private List<LogisticaTrazo> lstLogisticRoutes;

    private String idTrazoSeleccionado;
    private String jsonTableFilter;
    private File fileTrazos;

    private String centroRecibeSelected;
    private String centroCircuitoSelected;
    private String centroPivoteSelected;
    private String cpSelected;
    private String tipoEntregaSelected;
    private String cpSelectedDestino;
    private String cpSelectedOrigen;
    private boolean circuitoActivo;

    private Map<EwmRuta, List<EwmTrazo>> rutas;
    private SortedMap<Integer, String> resultadoBatch;
    
    private InputStream csvStream;

    public String initTable() {
        String res = "inicio";

        clearFieldErrors();

        if(!isValidSession()) {
            return "login";
        }

        List<TipoEntrega> lstTipoEntrega = utilDao.obtenerTipoEntregas();
        httpServletRequest.getSession().setAttribute("SESION_LST_TIPO_ENTREGA", lstTipoEntrega);
        
        loadRoutes();
        return res;
    }

    public String initConsulta() {
        String res = "inic-consulta";

        clearFieldErrors();

        if(!isValidSession()) {
            return "login";
        }

        List<Center> lstCentros = logisticRouteService.getCenterAll(getStrToken());
        List<CP> lstCp = logisticRouteService.getCpAll(getStrToken());
        List<TipoEntrega> lstTipoEntrega = utilDao.obtenerTipoEntregas();

        httpServletRequest.getSession().setAttribute("SESION_LST_CENTROS", lstCentros);
        httpServletRequest.getSession().setAttribute("SESION_LST_CP", lstCp);
        httpServletRequest.getSession().setAttribute("SESION_LST_TIPO_ENTREGA", lstTipoEntrega);

        rutas = new HashMap<>();
        return res;
    }

    public String initCrear() {
        String res = "inic-crear";

        clearFieldErrors();

        if(!isValidSession()) {
            return "login";
        }

        List<Center> lstCentros = logisticRouteService.getCenterAll(getStrToken());
        List<CP> lstCp = logisticRouteService.getCpAll(getStrToken());
        List<TipoEntrega> lstTipoEntrega = utilDao.obtenerTipoEntregas();

        httpServletRequest.getSession().setAttribute("SESION_LST_CENTROS", lstCentros);
        httpServletRequest.getSession().setAttribute("SESION_LST_CP", lstCp);
        httpServletRequest.getSession().setAttribute("SESION_LST_TIPO_ENTREGA", lstTipoEntrega);

        return res;
    }
    
    public String initActualizar() {
        String res = "inic-actualizar";
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        String centroRecibe = getCentroRecibeSelected();
        String cp = getCpSelected();

        if (centroRecibe != null && centroRecibe.contains("-")) {
            centroRecibe = centroRecibe.split("-")[0].trim();
        }
        if (StringUtils.isEmpty(centroRecibe) || StringUtils.isEmpty(cp)) {
            addFieldError("errors", "Centro o CP inválidos");
            return "inicio";
        }

        LogisticaTrazo trazo = logisticRouteService.getTrazoByCentroYCP(centroRecibe, cp);

        if (trazo == null) {
            addFieldError("errors", "No se encontró trazo para centro " + centroRecibe + " y CP " + cp);
            return res;
        }

        httpServletRequest.getSession().setAttribute("SESION_TRAZO_ACTUAL", trazo);
        List<Center> lstCentros = logisticRouteService.getCenterAll(getStrToken());
        List<CP> lstCp = logisticRouteService.getCpAll(getStrToken());
        List<TipoEntrega> lstTipoEntrega = utilDao.obtenerTipoEntregas();

        // Guardar en sesión
        httpServletRequest.getSession().setAttribute("SESION_LST_CENTROS", lstCentros);
        httpServletRequest.getSession().setAttribute("SESION_LST_CP", lstCp);
        httpServletRequest.getSession().setAttribute("SESION_LST_TIPO_ENTREGA", lstTipoEntrega);

        return res;
    }

    public String loadRoutes() {
        Filter tableFilter = null;

        try {
            tableFilter = JsonHelper.fromJson(jsonTableFilter, Filter.class);
        }catch(Exception e) {}

        if(tableFilter == null) {
            tableFilter = new Filter();
            tableFilter.setRecords(10);
        }

        setLstLogisticRoutes(logisticRouteService.getAll(tableFilter));
        if(getLstLogisticRoutes() == null || getLstLogisticRoutes().isEmpty()) {
            addFieldError("warning", "No se encontraron datos");
        }
        return "inicio";
    }

    public String crearTrazo() {

        clearFieldErrors();
        if(!isValidSession()) {
            return "login";
        }

        List<?> lstCentros = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LST_CENTROS");
        List<?> lstCp = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LST_CP");

        if(StringUtils.isEmpty(centroRecibeSelected)) {
            addFieldError("err_centroRecibe", "Dato requerido");
            return "inic-crear";
        }

        if(!lstCentros.stream().filter( centro -> ((Center)centro).getCentroId().equals(centroRecibeSelected)).findFirst().isPresent()) {
            addFieldError("err_centroRecibe", "Dato invalido");
            return "inic-crear";
        }

        if(!StringUtils.isEmpty(centroCircuitoSelected) && !lstCentros.stream().filter( centro -> ((Center)centro).getCentroId().equals(centroCircuitoSelected)).findFirst().isPresent()) {
            addFieldError("err_centroCircuito", "Dato invalido");
            return "inic-crear";
        }

        if(!StringUtils.isEmpty(centroPivoteSelected) && !lstCentros.stream().filter( centro -> ((Center)centro).getCentroId().equals(centroPivoteSelected)).findFirst().isPresent()) {
            addFieldError("err_centroPivote", "Dato invalido");
            return "inic-crear";
        }

        if(!StringUtils.isEmpty(cpSelected) && !lstCp.stream().filter( cp -> ((CP)cp).getCpID().equals(cpSelected)).findFirst().isPresent()) {
            addFieldError("err_cp", "Dato invalido");
            return "inic-crear";
        }
        
        if(StringUtils.isEmpty(tipoEntregaSelected)) {
            addFieldError("err_tipoEntrega", "Dato invalido");
            return "inic-crear";
        }

        LogisticaTrazo trazo = new LogisticaTrazo();

        trazo.setCentroRecibe(centroRecibeSelected);
        trazo.setCp(StringUtils.isEmpty(cpSelected) ? "" : cpSelected);
        trazo.setCircuitoActivo(circuitoActivo);
        trazo.setCentroCircuito(StringUtils.isEmpty(centroCircuitoSelected) ? "" : centroCircuitoSelected);
        trazo.setCentroPivote(StringUtils.isEmpty(centroPivoteSelected) ? "" : centroPivoteSelected);
        trazo.setTipoEntrega(tipoEntregaSelected);
        if (isValidSession() && getSession() != null) {
            trazo.setUsuario(getSession().getUsuarioNombre());
        } else {
            trazo.setUsuario("SYSTEM");
        }

        ResponseJSon resJson = logisticRouteService.requesCrearTrazo(trazo);

        if (StringUtils.equals("OK", resJson.getCode())) {
            addFieldError("ok", resJson.getMessage());
        } else {
            addFieldError("errors", resJson.getMessage());
            return "inic-crear";
        }

        return "inic-crear";
    }
    
    public String actualizarTrazo() {

        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        List<?> lstCentros = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LST_CENTROS");
        List<?> lstCp = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LST_CP");

        // Validaciones básicas
        if (StringUtils.isEmpty(centroRecibeSelected)) {
            addFieldError("err_centroRecibe", "Dato requerido");
            return "inic-actualizar";
        }

        if (!lstCentros.stream()
                .anyMatch(c -> ((Center) c).getCentroId().equals(centroRecibeSelected))) {
            addFieldError("err_centroRecibe", "Centro inválido");
            return "inic-actualizar";
        }

        if (StringUtils.isEmpty(cpSelected)) {
            addFieldError("err_cp", "Código postal requerido");
            return "inic-actualizar";
        }

        if (!lstCp.stream()
                .anyMatch(cp -> ((CP) cp).getCpID().equals(cpSelected))) {
            addFieldError("err_cp", "Código postal inválido");
            return "inic-actualizar";
        }

        if (StringUtils.isEmpty(centroCircuitoSelected)
                && StringUtils.isEmpty(centroPivoteSelected)
                && StringUtils.isEmpty(tipoEntregaSelected)) {
            addFieldError("err_campos", "Debe modificar al menos un campo (Centro Circuito, Centro Pivote o Tipo de Entrega)");
            return "inic-actualizar";
        }

        LogisticaTrazo trazo = new LogisticaTrazo();
        trazo.setCentroRecibe(centroRecibeSelected);
        trazo.setCp(cpSelected);
        trazo.setCentroCircuito(StringUtils.isEmpty(centroCircuitoSelected) ? "" : centroCircuitoSelected);
        trazo.setCentroPivote(StringUtils.isEmpty(centroPivoteSelected) ? "" : centroPivoteSelected);
        trazo.setTipoEntrega(StringUtils.isEmpty(tipoEntregaSelected) ? "" : tipoEntregaSelected);
        if (isValidSession() && getSession() != null) {
            trazo.setUsuario(getSession().getUsuarioNombre());
        } else {
            trazo.setUsuario("SYSTEM");
        }

        ResponseJSon resJson = logisticRouteService.requestActualizarTrazo(trazo);
        

        if (StringUtils.equals("OK", resJson.getCode())) {
            addFieldError("ok", resJson.getMessage());

            LogisticaTrazo trazoActualizado = logisticRouteService.getTrazoByCentroYCP(
                trazo.getCentroRecibe(), trazo.getCp()
            );

            if (trazoActualizado != null) {
                httpServletRequest.getSession().setAttribute("SESION_TRAZO_ACTUAL", trazoActualizado);
            }

        } else {
            addFieldError("errors", resJson.getMessage());
            return "inic-actualizar";
        }

        return "inic-actualizar";

    }

    public String eliminarTrazo() {

        clearFieldErrors();
        if(!isValidSession()) {
            return "login";
        }

        if(StringUtils.isEmpty(centroRecibeSelected)) {
            addFieldError("warning", "Seleccione un centro para eliminar");
            return "inicio";
        }

        LogisticaTrazo trazo = new LogisticaTrazo();

        String[] centroSelected = StringUtils.isEmpty(centroRecibeSelected) ? new String[1] : StringUtils.split(centroRecibeSelected, " - ");
        String[] centroCirSelected = StringUtils.isEmpty(centroCircuitoSelected) ? new String[1] : StringUtils.split(centroCircuitoSelected, " - ");
        String[] centroPivSelected = StringUtils.isEmpty(centroPivoteSelected) ? new String[1] : StringUtils.split(centroPivoteSelected, " - ");

        trazo.setCentroRecibe(centroSelected[0]);
        trazo.setCp(cpSelected);
        trazo.setCentroCircuito(centroCirSelected[0]);
        trazo.setCentroPivote(centroPivSelected[0]);
        trazo.setTipoEntrega(tipoEntregaSelected);
        if (isValidSession() && getSession() != null) {
            trazo.setUsuario(getSession().getUsuarioNombre());
        } else {
            trazo.setUsuario("SYSTEM");
        }

        ResponseJSon resJson = logisticRouteService.requesEliminarTrazo(trazo);

        if (StringUtils.equals("OK", resJson.getCode())) {
            addFieldError("ok", resJson.getMessage());
        } else {
            addFieldError("errors", resJson.getMessage());
        }

        loadRoutes();

        return "inicio";
    }

    public String crearTrazos() {

        clearFieldErrors();
        if(!isValidSession()) {
            return "login";
        }

        if(fileTrazos == null) {
            addFieldError("errors", "Por favor seleccione un archivo");
            loadRoutes();
            return "inicio";
        }

        try {
            ByteArrayResource fileAsResource = new ByteArrayResource(Files.readAllBytes(fileTrazos.toPath())){
                @Override
                public String getFilename(){
                    return fileTrazos.getName();
                }
            };  
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileAsResource);

            String user = "SYSTEM";
        	if (isValidSession() && getSession() != null) {
                user = getSession().getUsuarioNombre();
            }
        	
            ResponseJSon responseCreaTrazos = logisticRouteService.requesMultipartCrearTrazos(body,user);

            if (StringUtils.equals(responseCreaTrazos.getCode(), "OK")) {
                Map<?,?> results = (Map<?, ?>) responseCreaTrazos.getData();
                resultadoBatch = new TreeMap<>();
                results.forEach( (k, v) -> {
                    String key = String.valueOf(k);
                    resultadoBatch.put(Integer.parseInt(key.substring(0, key.indexOf(" - "))), key.substring(key.indexOf(" - ")));
                });
                addFieldError("ok", responseCreaTrazos.getMessage()+ ", errores: " + results.size());
            } else {
                addFieldError("errors", responseCreaTrazos.getMessage());
            }

        } catch (IOException e) {
            addFieldError("errors", "Error cargando archivo de creacion de trazos: " + ExceptionUtils.getRootCauseMessage(e));
        }

        loadRoutes();

        return "inicio";
    }

    public String eliminarTrazos() {

        clearFieldErrors();
        if(!isValidSession()) {
            return "login";
        }

        if(fileTrazos == null) {
            addFieldError("errors", "Por favor seleccione un archivo");
            loadRoutes();
            return "inicio";
        }

        try {
            ByteArrayResource fileAsResource = new ByteArrayResource(Files.readAllBytes(fileTrazos.toPath())){
                @Override
                public String getFilename(){
                    return fileTrazos.getName();
                }
            };  
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileAsResource);

            ResponseJSon responseEliminaTrazos = logisticRouteService.requesMultipartEliminarTrazos(body);

            if (StringUtils.equals(responseEliminaTrazos.getCode(), "OK")) {
                Map<?,?> results = (Map<?, ?>) responseEliminaTrazos.getData();
                resultadoBatch = new TreeMap<>();
                results.forEach( (k, v) -> {
                    String key = String.valueOf(k);
                    resultadoBatch.put(Integer.parseInt(key.substring(0, key.indexOf(" - "))), key.substring(key.indexOf(" - ")));
                });
                addFieldError("ok", responseEliminaTrazos.getMessage()+ ", errores: " + results.size());
            } else {
                addFieldError("errors", responseEliminaTrazos.getMessage());
            }

        } catch (IOException e) {
            addFieldError("errors", "Error cargando archivo de eliminacion de trazos: " + ExceptionUtils.getRootCauseMessage(e));
        }

        loadRoutes();

        return "inicio";
    }

    public String consultarRuta() {

        clearFieldErrors();
        if(!isValidSession()) {
            return "login";
        }

        if(StringUtils.isEmpty(cpSelectedOrigen) && StringUtils.isEmpty(centroRecibeSelected)) {
            addFieldError("warning", "Seleccione codigo postal origen o un centro origen");
            return "inic-consulta";
        }

        if(StringUtils.isEmpty(cpSelectedDestino)) {
            addFieldError("warning", "Seleccione codigo postal destino");
            return "inic-consulta";
        }
        
        if(StringUtils.isEmpty(tipoEntregaSelected)) {
            addFieldError("warning", "Seleccione codigo postal destino");
            return "inic-consulta";
        }

        LogisticaTrazo trazo = new LogisticaTrazo();

        List<?> lstCentros = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LST_CENTROS");
        List<?> lstCp = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LST_CP");

        List<?> lstCentrosRecibe = null;
        if(StringUtils.isEmpty(cpSelectedOrigen)) {
            lstCentrosRecibe = lstCentros.stream().filter(c -> ((Center)c).getCentroId().equals(centroRecibeSelected)).collect(Collectors.toList());
            if(lstCentrosRecibe == null || lstCentrosRecibe.isEmpty()) {
                addFieldError("warning", "Centro invalido");
                return "inic-consulta";
            }
        }else {
            lstCentrosRecibe = lstCentros.stream().filter(c -> ((Center)c).getCentroCP().equals(cpSelectedDestino)).collect(Collectors.toList());
            if(lstCentrosRecibe == null || lstCentrosRecibe.isEmpty()) {
                addFieldError("warning", "No se encontro ningun centro con ese codigo postal");
                return "inic-consulta";
            }
        }

        
        EwmRuta ruta =  new EwmRuta();
        rutas = new HashMap<>();
        for(Object objCentroRecibe : lstCentrosRecibe) {
            Center centroRecibe = (Center)objCentroRecibe;
            
            trazo.setCentroRecibe(centroRecibe.getCentroId());
            trazo.setCp(cpSelectedDestino);
            trazo.setTipoEntrega(tipoEntregaSelected);

            ResponseJSon resJson = logisticRouteService.requesConsultarRuta(trazo);
            
            if (StringUtils.equals(resJson.getCode(), "OK")) {
                addFieldError("ok", resJson.getMessage());
                String jsonRuta = JsonHelper.toJson(resJson.getData());
                ruta = JsonHelper.fromJson(jsonRuta, EwmRuta.class);
                
                if(ruta.getNodos() == null) {
                   ruta.setNodos(new ArrayList<EwmTrazo>());
                }

                for(int idx = 0; idx < ruta.getNodos().size(); idx ++) {

                    final EwmTrazo t = ruta.getNodos().get(idx);
                    Object objC =lstCentros.stream().filter(c -> ((Center)c).getCentroId().equals(t.getOrigen())).findFirst().orElseGet(null);

                    if(objC != null) {
                        t.setOrigen(((Center)objC).getCentroNombre());
                    }else {
                        t.setOrigen(t.getOrigen() + " - Centro no encontrado");
                    }
                }

                EwmTrazo trazoCP = new EwmTrazo();
                Object objCP =lstCp.stream().filter(c -> ((CP)c).getCpID().equals(cpSelectedDestino)).findFirst().orElseGet(null);
                if(objCP != null) {
                    trazoCP.setOrigen(cpSelectedDestino + " - " + ((CP)objCP).getCpEstado() + " - " + ((CP)objCP).getCpAsentamiento());
                }else {
                    trazoCP.setOrigen(cpSelectedDestino + " - Codigo postal no encontrado");
                }
                ruta.getNodos().add(trazoCP);
                ruta.setTipoEntrega(getTipoEntregaDesc(ruta.getTipoEntrega()));

            } else {
                addFieldError("errors", "Centro[" + centroRecibe.getCentroId() + "] : " + resJson.getMessage() + " -> " + JsonHelper.toJson(resJson.getData()));
            }
            rutas.put(ruta, ruta.getNodos());
        }

        return "inic-consulta";
    }
    
    public String showEventosTrazo() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        try {
            String endpoint = params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
                + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA
                + "/trazo/auditoria";

            ResponseJSon responseJSon = logisticRouteService.getEventosTrazo(endpoint, getStrToken());

            if (!"OK".equalsIgnoreCase(responseJSon.getCode())) {
                addFieldError("errors", responseJSon.getMessage());
                return "eventos-trazo";
            }

            ObjectMapper mapper = new ObjectMapper();

            List<TrazoLogisticoAuditoriaBean> lstEventos = mapper.convertValue(
                responseJSon.getData(),
                new TypeReference<List<TrazoLogisticoAuditoriaBean>>() {}
            );

            for (TrazoLogisticoAuditoriaBean evento : lstEventos) {
                String tipo = evento.getTipo() != null ? evento.getTipo().trim() : "";
                String descripcion = "";

                try {
                    Map<String, Object> reqMap = mapper.readValue(evento.getRequest(), Map.class);

                    switch (tipo) {
                        case "CTL":
                            descripcion = String.format(
                                "Centro: %s, CP: %s, Circuito: %s, Pivote: %s, Tipo: %s",
                                reqMap.get("centroRecibe"), reqMap.get("cp"),
                                reqMap.get("centroCircuito"), reqMap.get("centroPivote"),
                                reqMap.get("tipoEntrega"));
                            evento.setTipo("Crea trazo logístico");
                            break;

                        case "UCC":
                            descripcion = "Centro circuito: " + reqMap.get("centroCircuito");
                            evento.setTipo("Actualiza centro circuito");
                            break;

                        case "UCP":
                            descripcion = "Centro pivote: " + reqMap.get("centroPivote");
                            evento.setTipo("Actualiza centro pivote");
                            break;

                        case "UTE":
                            descripcion = "Tipo entrega: " + reqMap.get("tipoEntrega");
                            evento.setTipo("Actualiza tipo entrega");
                            break;

                        case "DTL":
                            descripcion = String.format("Centro: %s, CP: %s",
                                    reqMap.get("centroRecibe"), reqMap.get("cp"));
                            evento.setTipo("Borra trazo logístico");
                            break;

                        case "CAT":
                            descripcion = "Se cargó un archivo de trazo logístico";
                            evento.setTipo("Carga archivo csv");
                            break;

                        case "CSV":
                            descripcion = "Se descargó el archivo CSV de trazo logístico";
                            evento.setTipo("Descarga CSV de trazo logístico");
                            break;

                        default:
                            descripcion = reqMap.entrySet().stream()
                                    .map(e -> e.getKey() + ": " + e.getValue())
                                    .collect(Collectors.joining(", "));
                            evento.setTipo("Evento desconocido (" + tipo + ")");
                            break;
                    }

                } catch (Exception ex) {
                    descripcion = evento.getRequest(); // Si no se puede parsear, se deja literal
                }

                evento.setRequest(descripcion);
            }

            httpServletRequest.getSession().setAttribute("SESION_EVENTOS_TRAZO", lstEventos);

        } catch (Exception e) {
            e.printStackTrace();
            addFieldError("errors", "Error al obtener los eventos de trazo: " + e.getMessage());
        }

        return "eventos-trazo";
    }
    
	public String descargarTrazoCsv() {
		clearFieldErrors();

		if (!isValidSession()) {
			return "login";
		}

		try {
			String user = "SYSTEM";
			if (isValidSession() && getSession() != null) {
				user = getSession().getUsuarioNombre();
			}

			this.csvStream = logisticRouteService.requestDescargarTrazoCsv(user);
			return "success";
		} catch (Exception e) {
			e.printStackTrace();
			addActionError("Error al descargar el archivo CSV: " + e.getMessage());
			return "inicio";
		}
	}

    public List<LogisticaTrazo> getLstLogisticRoutes() {
        return lstLogisticRoutes;
    }

    public void setLstLogisticRoutes(List<LogisticaTrazo> lstLogisticRoutes) {
        this.lstLogisticRoutes = lstLogisticRoutes;
    }

    public String getIdTrazoSeleccionado() {
        return idTrazoSeleccionado;
    }

    public void setIdTrazoSeleccionado(String idTrazoSeleccionado) {
        this.idTrazoSeleccionado = idTrazoSeleccionado;
    }

    public String getJsonTableFilter() {
        return jsonTableFilter;
    }

    public void setJsonTableFilter(String jsonTableFilter) {
        this.jsonTableFilter = jsonTableFilter;
    }

    public File getFileTrazos() {
        return fileTrazos;
    }

    public void setFileTrazos(File fileTrazos) {
        this.fileTrazos = fileTrazos;
    }

    public String getCentroRecibeSelected() {
        return centroRecibeSelected;
    }

    public void setCentroRecibeSelected(String centroRecibeSelected) {
        this.centroRecibeSelected = centroRecibeSelected;
    }

    public String getCentroCircuitoSelected() {
        return centroCircuitoSelected;
    }

    public void setCentroCircuitoSelected(String centroCircuitoSelected) {
        this.centroCircuitoSelected = centroCircuitoSelected;
    }

    public String getCentroPivoteSelected() {
        return centroPivoteSelected;
    }

    public void setCentroPivoteSelected(String centroPivoteSelected) {
        this.centroPivoteSelected = centroPivoteSelected;
    }

    public String getCpSelected() {
        return cpSelected;
    }

    public void setCpSelected(String cpSelected) {
        this.cpSelected = cpSelected;
    }

    public String getTipoEntregaSelected() {
        return tipoEntregaSelected;
    }

    public void setTipoEntregaSelected(String tipoEntregaSelected) {
        this.tipoEntregaSelected = tipoEntregaSelected;
    }

    public Boolean getCircuitoActivo() {
        return circuitoActivo;
    }

    public void setCircuitoActivo(Boolean circuitoActivo) {
        this.circuitoActivo = circuitoActivo;
    }

    public Map<EwmRuta,List<EwmTrazo>> getRutas() {
        return rutas;
    }

    public void setRutas(Map<EwmRuta,List<EwmTrazo>> rutas) {
        this.rutas = rutas;
    }

    public String getCpSelectedOrigen() {
        return cpSelectedOrigen;
    }

    public void setCpSelectedOrigen(String cpSelectedOrigen) {
        this.cpSelectedOrigen = cpSelectedOrigen;
    }

    public String getCpSelectedDestino() {
        return cpSelectedDestino;
    }

    public void setCpSelectedDestino(String cpSelectedDestino) {
        this.cpSelectedDestino = cpSelectedDestino;
    }

    public Map<Integer, String> getResultadoBatch() {
        return resultadoBatch;
    }

    public void setResultadoBatch(SortedMap<Integer, String> resultadoBatch) {
        this.resultadoBatch = resultadoBatch;
    }
    
    public String getTipoEntregaDesc(String idTipoEntrega) {
        List<?> lstTipoEntregas = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LST_TIPO_ENTREGA");
        for(Object obj :  lstTipoEntregas) {
            TipoEntrega te = (TipoEntrega)obj;
            if(te.getId().equals(idTipoEntrega)) {
                return te.getNombre();
            }
        }
        return "NA";
    }
    
    public InputStream getCsvStream() {
        return csvStream;
    }
}
