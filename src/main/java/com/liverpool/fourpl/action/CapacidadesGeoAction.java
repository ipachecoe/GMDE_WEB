package com.liverpool.fourpl.action;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.AuditBean;
import com.liverpool.fourpl.beans.CapacidadFlash;
import com.liverpool.fourpl.beans.CapacidadGeoAuditoriaBean;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.HubCentro3PL;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.CapacidadServiceGeo;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.HubCentro3PlService;
import com.liverpool.fourpl.service.HubService;
import com.liverpool.fourpl.service.TarifaService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.PrioridadTarifas;
import com.liverpool.fourpl.util.Utils;
import com.liverpool.fourpl.varios.AuditType;

@Component
public class CapacidadesGeoAction extends BaseAction {

    /**
     * 
     */
    private static final long serialVersionUID = 983022152998546715L;

    private static final String SEARCH_RANGE_AUDITS = "SEARCH.RANGE.AUDITS";

    private List<Center> listcenter;

    @Autowired
    UtilService service_bitacora;

    @Autowired(required = false)
    @Qualifier("usuarioSingleton")
    Usuario user_Login;

    @Autowired
    CentrosService centrosService;

    @Autowired
    CapacidadServiceGeo capacidadService;

    @Autowired
    _3PLService _3PLService;

    @Autowired
    HubService hubService;

    @Autowired
    HubCentro3PlService hc3Service;

    @Autowired
    TarifaService tarifaService;

    private String strIdCompuesto;
    private CapacidadFlash capacidadStd;
    private CapacidadFlash capacidadEdit;
    private CapacidadFlash capacidadIns;
    private CapacidadFlash capacidadTmp;
    private CapacidadFlash capacidadCV;
    private CapacidadFlash capacidadDis;
	private _3PL _3plBean;
    private String _3plId;
    private List<String> listDayWeek;
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private boolean bEdit;
    private String strDateCur;
    private List<Hub> lista_hubs;
    private Hub hubBean;
    private HubCentro3PL hubCentro3PLBean;
    private String strhubId;
    private String hd3pl;
    private String hdhubid;
    private String _3PLPriority;
    private String hdhubidanterior;
    private String nombreHub;
    private List<CapacidadGeoAuditoriaBean> lstAudits;
    private Center centroSeleccionado;

    private String fecini;
    private String fecfin;
    private Integer page;
    private String filterValue;
    private String filterKey;

    private List<String> listDayActualizados = new ArrayList<>();

    public List<Center> getListcenter() {
        return listcenter;
    }

    public void setListcenter(List<Center> listcenter) {
        this.listcenter = listcenter;
    }

    public String getStrIdCompuesto() {
        return strIdCompuesto;
    }

    public void setStrIdCompuesto(String strIdCompuesto) {
        this.strIdCompuesto = strIdCompuesto;
    }

    public CapacidadFlash getCapacidadStd() {
        return capacidadStd;
    }

    public void setCapacidadStd(CapacidadFlash capacidadStd) {
        this.capacidadStd = capacidadStd;
    }

    public _3PL get_3plBean() {
        return _3plBean;
    }

    public void set_3plBean(_3PL _3plBean) {
        this._3plBean = _3plBean;
    }

    public List<String> getListDayWeek() {
        return listDayWeek;
    }

    public void setListDayWeek(List<String> listDayWeek) {
        this.listDayWeek = listDayWeek;
    }

    public CapacidadFlash getCapacidadTmp() {
        return capacidadTmp;
    }

    public void setCapacidadTmp(CapacidadFlash capacidadTmp) {
        this.capacidadTmp = capacidadTmp;
    }

    public String get_3plId() {
        return _3plId;
    }

    public void set_3plId(String _3plId) {
        this._3plId = _3plId;
    }

    public boolean isbEdit() {
        return bEdit;
    }

    public void setbEdit(boolean bEdit) {
        this.bEdit = bEdit;
    }

    public String getStrDateCur() {
        return strDateCur;
    }

    public void setStrDateCur(String strDateCur) {
        this.strDateCur = strDateCur;
    }

    public CapacidadFlash getcapacidadEdit() {
        return capacidadEdit;
    }

    public void setcapacidadEdit(CapacidadFlash capacidadEdit) {
        this.capacidadEdit = capacidadEdit;
    }

    public CapacidadFlash getCapacidadIns() {
        return capacidadIns;
    }

    public void setcapacidadIns(CapacidadFlash capacidadIns) {
        this.capacidadIns = capacidadIns;
    }

    public List<Hub> getLista_hubs() {
        return lista_hubs;
    }

    public void setLista_hubs(List<Hub> lista_hubs) {
        this.lista_hubs = lista_hubs;
    }

    public Hub getHubBean() {
        return hubBean;
    }

    public void setHubBean(Hub hubBean) {
        this.hubBean = hubBean;
    }

    public HubCentro3PL getHubCentro3PLBean() {
        return hubCentro3PLBean;
    }

    public void setHubCentro3PLBean(HubCentro3PL hubCentro3PLBean) {
        this.hubCentro3PLBean = hubCentro3PLBean;
    }

    public String getStrhubId() {
        return strhubId;
    }

    public void setStrhubId(String strhubId) {
        this.strhubId = strhubId;
    }

    public String getHdhubid() {
        return hdhubid;
    }

    public void setHdhubid(String hdhubid) {
        this.hdhubid = hdhubid;
    }

    public String getHd3pl() {
        return hd3pl;
    }

    public void setHd3pl(String hd3pl) {
        this.hd3pl = hd3pl;
    }

    public String getHdhubidanterior() {
        return hdhubidanterior;
    }

    public void setHdhubidanterior(String hdhubidanterior) {
        this.hdhubidanterior = hdhubidanterior;
    }

    public String getNombreHub() {
        return nombreHub;
    }

    public void setNombreHub(String nombreHub) {
        this.nombreHub = nombreHub;
    }

    public CapacidadFlash getCapacidadCV() {
        return capacidadCV;
    }

    public void setCapacidadCV(CapacidadFlash capacidadCV) {
        this.capacidadCV = capacidadCV;
    }
    
    public List<String> getListDayActualizados() {
        return listDayActualizados;
    }

    public void setListDayActualizados(List<String> listDayActualizados) {
        this.listDayActualizados = listDayActualizados;
    }


    public String initCapacidadesNew() {
        clearFieldErrors();
        httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", null);
        httpServletRequest.getSession().setAttribute("SESION_LIST_CAPAC", null);
        httpServletRequest.getSession().setAttribute("SESION_LIST_PROV", null);
        httpServletRequest.getSession().setAttribute("SESION_PRIV_MODULO", null);
        httpServletRequest.getSession().setAttribute("SESION_LIST_PRIORIDADES", PrioridadTarifas.getTipo());
        if (isValidSession()) {
            strhubId = "";
            _3plBean = new _3PL();
            hubBean = new Hub();
            hubCentro3PLBean = new HubCentro3PL();
            lista_hubs = new ArrayList<>();
            lstAudits = new ArrayList<>();
            lista_center();
            listaHubs();
            btPrivilegios();

        } else {
            return "login";
        }
        return "inicio";
    }

    public String showDetailStd() {
        clearFieldErrors();
        if (isValidSession()) {

            CapacidadFlash capacidadBean = new CapacidadFlash();
            String[] idCompuesto = strIdCompuesto.split(",");
            nombreHub = "";

            if (idCompuesto.length <= 1) {
                return "inicio";
            }
            if (hubCentro3PLBean.getHubId().equals("")) {
                capacidadBean.setEmpresa(idCompuesto[0]);
                capacidadBean.setCentro(idCompuesto[1].split(" ")[0]);
                capacidadBean.set_3plid(_3plBean.get_3PLID());
                capacidadBean.setHub(null);

            } else {
                capacidadBean.setEmpresa(idCompuesto[0]);
                capacidadBean.setCentro(Constantes.CENTRO_DUMMY);
                capacidadBean.set_3plid(_3plBean.get_3PLID());
                capacidadBean.setHub(hubCentro3PLBean.getHubId());
                listaHubs();
                Hub oHub = lista_hubs.stream().filter(h -> h.getHubID().equals(hubCentro3PLBean.getHubId())).findAny()
                        .orElse(new Hub());
                nombreHub = oHub.getHubNombre();
                if (nombreHub != null) {
                    nombreHub = " - " + nombreHub;
                } else {
                    nombreHub = "";
                }
            }

            listcenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");

            Center center = listcenter.stream().filter(cen -> cen.getCentroEmpresa().equals(idCompuesto[0])
                    && cen.getCentroId().equals(idCompuesto[1].split(" ")[0])).findAny().orElse(new Center());

            httpServletRequest.getSession().setAttribute("SESION_3PL",
                    _3plBean.get_3PLNombre() + " - " + center.getCentroNombre() + nombreHub);

			ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
							+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/getStd3PLFlash",
					getStrToken());
			capacidadStd = capacidadService.parseResponse(responseJSon);
			ensureNotNull(capacidadStd); // Asegura que no haya valores nulos

            capacidadTmp = capacidadStd;
            httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadTmp);
        } else {
            return "login";
        }
        return "detail1";
    }

    public void ensureNotNull(CapacidadFlash capacidadStd) {
        if (capacidadStd == null) {
            return;
        }

        for (Field field : capacidadStd.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.getType().equals(int.class) || field.getType().equals(Integer.class)) {
                    if (field.get(capacidadStd) == null) {
                        field.set(capacidadStd, 0);
                    }
                } else if (field.getType().equals(String.class)) {
                    if (field.get(capacidadStd) == null) {
                        field.set(capacidadStd, "");
                    }
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }

    public String showDetailOvr() {
        if (isValidSession()) {
            CapacidadFlash capacidadBean = new CapacidadFlash();
            String[] idCompuesto = strIdCompuesto.split(",");
            nombreHub = "";
            if (idCompuesto.length <= 1) {
                return "inicio";
            }
            if (hubCentro3PLBean.getHubId().equals("")) {
                capacidadBean.setEmpresa(idCompuesto[0]);
                capacidadBean.setCentro(idCompuesto[1].split(" ")[0]);
                capacidadBean.set_3plid(_3plBean.get_3PLID());
                capacidadBean.setHub(null);

            } else {
                capacidadBean.setEmpresa(idCompuesto[0]);
                capacidadBean.setCentro(Constantes.CENTRO_DUMMY);
                capacidadBean.set_3plid(_3plBean.get_3PLID());
                capacidadBean.setHub(hubCentro3PLBean.getHubId());
                listaHubs();
                Hub oHub = lista_hubs.stream().filter(h -> h.getHubID().equals(hubCentro3PLBean.getHubId())).findAny()
                        .orElse(new Hub());
                nombreHub = oHub.getHubNombre();
                if (nombreHub != null) {
                    nombreHub = " - " + nombreHub;
                } else {
                    nombreHub = "";
                }
            }
            bEdit = true;

            listcenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");

            Center center = listcenter.stream().filter(cen -> cen.getCentroEmpresa().equals(idCompuesto[0])
                    && cen.getCentroId().equals(idCompuesto[1].split(" ")[0])).findAny().orElse(new Center());
            String key = _3plBean.get_3PLNombre() + " - " + center.getCentroNombre() + nombreHub;

            httpServletRequest.getSession().setAttribute("SESION_3PL", key);

            Map<String, List<String>> listDayAc = (Map<String, List<String>>) httpServletRequest.getSession()
                    .getAttribute("listDayActualizadosProve");

            if (listDayAc == null) {
                listDayAc = new HashMap<>();
            }

            List<String> listDa = listDayAc.getOrDefault(key, new ArrayList<>());

            listDayActualizados = listDa.isEmpty() ? new ArrayList<>() : listDa;
            Calendar calDay = Calendar.getInstance();
            setDayWeek(calDay);

            capacidadBean.setDate(listDayWeek.get(0));
            strDateCur = listDayWeek.get(0);

			ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
							+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/getWeekOverFlash",
					getStrToken());

            capacidadStd = capacidadService.parseResponse(responseJSon);
            ensureNotNull(capacidadStd); // Asegura que no haya valores nulos
            capacidadTmp = capacidadStd;
            capacidadEdit = capacidadStd;
            capacidadStd.setHub(hubCentro3PLBean.getHubId());
            
            capacidadDis = calcularDisponible(capacidadStd);
            httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadDis);
        } else {
            return "login";
        }
        return "detail2";
    }

    public String showCapacidadesGeoEventos() {
        clearFieldErrors();

        if (!isValidSession()) {
            return "login";
        }

        AuditBean auditBean = new AuditBean();

        if (strIdCompuesto == null || strIdCompuesto.isEmpty()) {
            return "inicio";
        }

        String[] idCompuesto = strIdCompuesto.split(",");

        if (idCompuesto.length <= 1) {
            return "inicio";
        }

        String days = getStrParam(SEARCH_RANGE_AUDITS);
        int nDays = 30;
        try {
            nDays = Integer.parseInt(days);
        } catch (Exception e) {
        }

        LocalDate fi = fecini == null || fecini.isEmpty() ? null
                : LocalDate.parse(fecini, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        LocalDate ff = fecfin == null || fecfin.isEmpty() ? null
                : LocalDate.parse(fecfin, DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        if (fi == null) {
            fi = LocalDate.now().minus(nDays, ChronoUnit.DAYS);
        }

        if (ff == null) {
            ff = fi.plus(nDays, ChronoUnit.DAYS);
        }

		if (fi.compareTo(ff) > 0) {
			addFieldError("errors", "La fecha inicial es mayor que la final, período de tiempo inválido.");
			return "detail3";
		}

        Instant ini = fi.atTime(0, 0).atZone(ZoneId.of("UTC")).toInstant();
        Instant inf = ff.atTime(0, 0).atZone(ZoneId.of("UTC")).toInstant();

		if (inf.minusMillis(ini.toEpochMilli()).toEpochMilli() > nDays * 24L * 60 * 60 * 1000) {
			addFieldError("errors", "Rango de fechas exedido, solo se permiten " + nDays + " días");
			return "detail3";
		}

        auditBean.setFilters(new HashMap<>());
        auditBean.getFilters().put("EmpresaId", idCompuesto[0]);
        auditBean.getFilters().put("CentroId", idCompuesto[1].split(" ")[0]);
        auditBean.getFilters().put("FechaIni", fecini == null ? "" : fecini);
        auditBean.getFilters().put("FechaFin", fecfin == null ? "" : fecfin);

		ResponseJSon responseJSon = capacidadService.capacRequest(auditBean,
				getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
						+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/getCapacidadGeoAudit", getStrToken());
		List<CapacidadGeoAuditoriaBean> lstAudits = (List<CapacidadGeoAuditoriaBean>) capacidadService
				.parseAuditGeoResponse(responseJSon);

        Map<?, ?> cahce3PL = (Map<?, ?>) httpServletRequest.getSession().getAttribute("SESION_CACHE_3PL");
        Map<?, ?> cacheHub = (Map<?, ?>) httpServletRequest.getSession().getAttribute("SESION_CACHE_HUB");

        AuditType at = null;
        StringBuilder sb = null;
        String sepHtml = " <div class=\"sepAudit\">|</div> ";

        for (int idx = 0; idx < lstAudits.size(); idx++) {

            CapacidadGeoAuditoriaBean cgab = lstAudits.get(idx);

            try {
                at = AuditType.valueOf(cgab.getTipo());
            } catch (Exception e) {
                at = null;
                continue;
            }

            Type hashMap = new TypeToken<Map<String, String>>() {
            }.getType();
            Map<String, String> req = new Gson().fromJson(cgab.getRequest(), hashMap);

            cgab.setTipo(at.getDesc());

            if (req.get("_3plid") != null && cahce3PL.containsKey(req.get("_3plid"))) {
                cgab.set_3pliDesc(((_3PL) cahce3PL.get(req.get("_3plid"))).get_3PLNombre());
            } else {
                cgab.set_3pliDesc("--");
            }

            cgab.setHubDesc("--");
            if (req.get("hub") != null && cacheHub.containsKey(req.get("hub"))) {
                cgab.setHubDesc(((Hub) cacheHub.get(req.get("hub"))).getHubNombre());
            }
            if (req.get("hubId") != null && cacheHub.containsKey(req.get("hubId"))) {
                cgab.setHubDesc(((Hub) cacheHub.get(req.get("hubId"))).getHubNombre());
            }

            cgab.setFechaModificada("--");

            switch (at) {
            case ICS:
            case DCS:
                sb = new StringBuilder("id3Pl: " + req.get("_3plid"));

                if (req.get("hub") != null && cacheHub.containsKey(req.get("hub"))) {
                    cgab.setTipo(cgab.getTipo() + " Hub");
                    sb.append(sepHtml + "idHub:").append(req.get("hub"));
                }
                cgab.setRequest(sb.toString());
                break;
            case UCS:
                sb = new StringBuilder();
                // capacidad HD0D
                sb.append("Cap HD0D - ");
                for (String day : Constantes.upCapHD0D.keySet()) {
                    if (sb.length() > 10) {
                        sb.append(sepHtml);
                    }

                    String claveOriginal = day.replace("updcap", "cap");
                    if (req.get(day) != null && "1".equals(req.get(day))) {
                        sb.append("<span class=\"ovDay\">").append(Constantes.upCapHD0D.get(day)).append(":")
                                .append(req.get(claveOriginal)).append("</span>");
                    } else {
                        sb.append(Constantes.upCapHD0D.get(day)).append(":").append(req.get(claveOriginal));
                    }
                }
                // dia siguiente
                sb.append("<br>Cap HD1D - ");
                for (String day : Constantes.upCapHD1D.keySet()) {
                    if (sb.length() > 10) {
                        sb.append(sepHtml);
                    }

                    String claveOriginal = day.replace("updcap", "cap");

                    if (req.get(day) != null && "1".equals(req.get(day))) {
                        sb.append("<span class=\"ovDay\">").append(Constantes.upCapHD1D.get(day)).append(":")
                                .append(req.get(claveOriginal)).append("</span>");
                    } else {
                        sb.append(Constantes.upCapHD1D.get(day)).append(":").append(req.get(claveOriginal));
                    }
                }
                // seguridad HD0D
                sb.append("<br>Seg HD0D - ");
                for (String day : Constantes.upGSegHD0D.keySet()) {
                    if (sb.length() > 10) {
                        sb.append(sepHtml);
                    }
                    String claveOriginal = day.replace("updcapSeg", "capSeg");

                    if (req.get(day) != null && "1".equals(req.get(day))) {
                        sb.append("<spam class=\"ovDay\">").append(Constantes.upGSegHD0D.get(day)).append(":")
                                .append(req.get(claveOriginal)).append("</spam>");
                    } else {
                        sb.append(Constantes.upGSegHD0D.get(day)).append(":").append(req.get(claveOriginal));
                    }
                }
                // Seguridad HD1D
                sb.append("<br>Seg HD1D - ");
                for (String day : Constantes.upGSegHD1D.keySet()) {
                    if (sb.length() > 10) {
                        sb.append(sepHtml);
                    }
                    String claveOriginal = day.replace("updcapSeg", "capSeg");

                    if (req.get(day) != null && "1".equals(req.get(day))) {
                        sb.append("<spam class=\"ovDay\">").append(Constantes.upGSegHD1D.get(day)).append(":")
                                .append(req.get(claveOriginal)).append("</spam>");
                    } else {
                        sb.append(Constantes.upGSegHD1D.get(day)).append(":").append(req.get(claveOriginal));
                    }
                }
                cgab.setRequest(sb.toString());
                break;
            case UCS0:
                LocalDate dateIni = LocalDate.parse(req.get("date"));
                cgab.setFechaModificada(dateIni.toString());
                String diaSemanaLong = dateIni.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("es", "ES"));

                try {
                    Map<String, AuditType> auditMapping = new HashMap<>();
                    auditMapping.put("updcapSegHD0D", AuditType.UGS0);
                    auditMapping.put("updcapSegHD1D", AuditType.UGS1);
                    auditMapping.put("updcapHD1D", AuditType.UCS1);

                    StringBuilder mappedRequest = new StringBuilder();

                    for (Map.Entry<String, AuditType> entry : auditMapping.entrySet()) {
                        String requestKey = entry.getKey();
                        AuditType auditType = entry.getValue();
                        if ("1".equals(req.get(requestKey))) {
                            try {
                                // Clonamos el objeto para que cada campo tenga su propia fila en lstAudits
                                CapacidadGeoAuditoriaBean newAuditBean = cgab.clone();
                                newAuditBean.setTipo(auditType.getDesc());

                                // Se obtiene el valor usando la clave original (quitando "upd")
                                String valor = req.get(requestKey.replace("upd", ""));
                                String requestHtml = "<span class=\"ovDay\">" + diaSemanaLong + ":" + valor + "</span>";

                                newAuditBean.setRequest(requestHtml);
                                lstAudits.add(idx++, newAuditBean);
                            } catch (CloneNotSupportedException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    // Incluso si "updcapHD0D" no es "1", podrías agregar su valor (o no) según la lógica deseada.
                    if ("1".equals(req.get("updcapHD0D"))) {
                        String requestHtml = "<span class=\"ovDay\">" + diaSemanaLong + ":" + req.get("capHD0D") + "</span>";
                        mappedRequest.append(requestHtml);
                    }

                    // Finalmente, asignar la cadena acumulada al objeto principal
                    cgab.setRequest(mappedRequest.toString().trim());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case DH3:
            case UH3:
            case IH3:
                cgab.setRequest("id3Pl: " + req.get("_3plid") + sepHtml + "idHub: " + req.get("hubId"));
                break;
            case EPCS:
                cgab.setRequest("--");
                break;
            case UPCS:
                cgab.setRequest("Prioridad: " + req.get("_3plprioridad"));
                break;
            default:
                break;
            }
        }
        
        
        List<CapacidadGeoAuditoriaBean> filteredAudits = lstAudits.stream()
                .filter(audit -> !audit.getRequest().trim().isEmpty())
                .collect(Collectors.toList());


        this.lstAudits = filteredAudits.subList(0,
                Constantes.AUDIT_BATCH > filteredAudits.size() ? filteredAudits.size() : Constantes.AUDIT_BATCH);
        httpServletRequest.getSession().setAttribute("SESION_LIST_AUDITS", filteredAudits);

        return "detail3";
    }

    public String filterAudits() {
        try {

            String[] keys = filterKey.split(",");
            String[] values = filterValue.split(",");

            List<?> lstAudits = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LIST_AUDITS");

            Map<Method, String> mGets = new HashMap<>();
            for (int idx = 0; idx < keys.length && !filterKey.isEmpty(); idx++) {
                mGets.put(CapacidadGeoAuditoriaBean.class.getDeclaredMethod(
                        "get" + keys[idx].substring(0, 1).toUpperCase() + keys[idx].substring(1)), values[idx]);
            }

            int idxStart = this.page * Constantes.AUDIT_BATCH;

            this.lstAudits = new ArrayList<>();

            String getValue = "";
            boolean isValid = true;

            int idx = 0;
            if (lstAudits == null) {
                return "detail3";
            }
            for (Object audit : lstAudits) {

                if (idx < idxStart) {
                    idx++;
                    continue;
                }

                for (Entry<Method, String> mGet : mGets.entrySet()) {
                    getValue = String.valueOf(mGet.getKey().invoke(audit));
                    if (!getValue.toUpperCase().contains(mGet.getValue().toUpperCase())) {
                        isValid = false;
                        break;
                    }
                }

                if (isValid) {
                    this.lstAudits.add((CapacidadGeoAuditoriaBean) audit);

                    if (this.lstAudits.size() >= Constantes.AUDIT_BATCH) {
                        break;
                    }
                }
                isValid = true;
            }
        } catch (NoSuchMethodException | SecurityException | IllegalArgumentException | IllegalAccessException
                | InvocationTargetException e) {
            e.printStackTrace();
        }
        return "detail3";
    }

    public String saveCapacidadesOvr() {
        try {
            clearFieldErrors();
            if (isValidSession()) {
                capacidadStd.setUserId(getSession().getUsuarioId());
                String[] idCompuesto = strIdCompuesto.split(",");
                if (idCompuesto.length <= 1) {
                    return "inicio";
                }
                capacidadStd.setAuditEmpresa(idCompuesto[0]);
                capacidadStd.setAuditCentro(idCompuesto[1].split(" ")[0]);
                Calendar calProc = Calendar.getInstance();
                calProc.setTime(sdf.parse(capacidadStd.getDate()));
                setDayWeek(calProc);

                String key = (String) httpServletRequest.getSession().getAttribute("SESION_3PL");

                Map<String, List<String>> listDayAc = (Map<String, List<String>>) httpServletRequest.getSession()
                        .getAttribute("listDayActualizadosProve");

                if (listDayAc == null) {
                    listDayAc = new HashMap<>();
                }
                List<String> listDa = listDayAc.getOrDefault(key, new ArrayList<>());

                listDayActualizados = listDa.isEmpty() ? new ArrayList<>() : listDa;

                List<CapacidadFlash> lista = this.generarListaCapacidadFlash(capacidadStd);

                Calendar calCur = Calendar.getInstance();
                try {
                    calProc.setTime(sdf.parse(capacidadStd.getDate()));
                    calCur.setTime(sdf.parse(strDateCur));

                    if (calProc.after(calCur)) {
                        bEdit = true;
                    } else if (calProc.before(calCur)) {
                        bEdit = false;
                    } else {
                        bEdit = true;
                    }
                } catch (ParseException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

				 boolean fechaActualizada = false;

				 for (CapacidadFlash newCapacidad : lista) {
						if (!hubCentro3PLBean.getHubId().equals("")) {
							newCapacidad.setHub(hubCentro3PLBean.getHubId());
							newCapacidad.setCentro(idCompuesto[1].split(" ")[0]);
						} else {
							capacidadStd.setHub(null);
						}
						httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadStd);
						ResponseJSon responseJSon = capacidadService.capacRequest(newCapacidad,
								getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)+
							                   Constantes.ENDPOINT_CAPACIDADES_GEO + "/updateOvrFlash",
								getStrToken());
						

					if ("OK".equalsIgnoreCase(responseJSon.getCode())) {
						addFieldError("OK",
								"La capacidad del día " + newCapacidad.getDate() + " se actualizó correctamente");

						capacidadDis = calcularDisponible(capacidadStd);
						httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadDis);
						
                        // Asegurar que solo se actualiza la fecha una vez
                        if (!fechaActualizada) {
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                            Date date = sdf.parse(newCapacidad.getDate());

                            // Establecer la fecha en el formato correcto
                            String formattedDate = sdf.format(date);

                            capacidadStd.setDate(formattedDate);

                            fechaActualizada = true;
                        }

                    } else {
                        addFieldError("errors", "No se pudo actualizar la capacidad del día " + newCapacidad.getDate()
                                + ". Motivo: " + responseJSon.getMessage());
                    }
                }

                listDayAc.computeIfAbsent(key, k -> new ArrayList<>()).addAll(this.listDayActualizados);

                httpServletRequest.getSession().setAttribute("listDayActualizadosProve", listDayAc);

            } else {
                return "login";
            }

            LoadTableOvrInfo(capacidadStd.get_3plid(), strDateCur);

            return "detail2";
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return "detail2";
        }
    }

    public String LoadTableOvrInfo(String plId, String updateDate) {

        CapacidadFlash capacidadBean = new CapacidadFlash();
        String[] idCompuesto = strIdCompuesto.split(",");
        nombreHub = "";
        if (idCompuesto.length <= 1) {
            return "inicio";
        }
        
        
        if (hubCentro3PLBean.getHubId().equals("")) {
            capacidadBean.setEmpresa(idCompuesto[0]);
            capacidadBean.setCentro(idCompuesto[1].split(" ")[0]);
            capacidadBean.set_3plid(plId);
            capacidadBean.setHub(null);

        } else {
            capacidadBean.setEmpresa(idCompuesto[0]);
            capacidadBean.setCentro(Constantes.CENTRO_DUMMY);
            capacidadBean.set_3plid(plId);
            capacidadBean.setHub(hubCentro3PLBean.getHubId());
            listaHubs();
            Hub oHub = lista_hubs.stream().filter(h -> h.getHubID().equals(hubCentro3PLBean.getHubId())).findAny()
                    .orElse(new Hub());
            nombreHub = oHub.getHubNombre();
            if (nombreHub != null) {
                nombreHub = " - " + nombreHub;
            } else {
                nombreHub = "";
            }
        }
        bEdit = true;

        listcenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");

        Calendar calDay = Calendar.getInstance();
        try {
            calDay.setTime(sdf.parse(updateDate)); 
        } catch (ParseException e) {
            calDay = Calendar.getInstance(); 
        }
        setDayWeek(calDay);

        capacidadBean.setDate(listDayWeek.get(0));
        strDateCur = listDayWeek.get(0);

		ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
				getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
						+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/getWeekOverFlash",
				getStrToken());

        capacidadStd = capacidadService.parseResponse(responseJSon);
        ensureNotNull(capacidadStd); // Asegura que no haya valores nulos
        capacidadTmp = capacidadStd;
        capacidadStd.setHub(hubCentro3PLBean.getHubId());

        httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadTmp);

        return "detail2";
    }

    private List<CapacidadFlash> generarListaCapacidadFlash(CapacidadFlash capacidadStd) {
        List<CapacidadFlash> capacidadList = new ArrayList<>();
        capacidadTmp = (CapacidadFlash) httpServletRequest.getSession().getAttribute("SESION_CAPACOVR");
        
        Calendar today = Calendar.getInstance();
        try {
            today.setTime(sdf.parse(sdf.format(new Date())));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        int[][] capacidadValores = {
            { capacidadStd.getCapSegDomHD0D(), capacidadStd.getCapSegDomHD1D(), capacidadStd.getCapDomHD0D(), capacidadStd.getCapDomHD1D() },
            { capacidadStd.getCapSegLunHD0D(), capacidadStd.getCapSegLunHD1D(), capacidadStd.getCapLunHD0D(), capacidadStd.getCapLunHD1D() },
            { capacidadStd.getCapSegMarHD0D(), capacidadStd.getCapSegMarHD1D(), capacidadStd.getCapMarHD0D(), capacidadStd.getCapMarHD1D() },
            { capacidadStd.getCapSegMieHD0D(), capacidadStd.getCapSegMieHD1D(), capacidadStd.getCapMieHD0D(), capacidadStd.getCapMieHD1D() },
            { capacidadStd.getCapSegJueHD0D(), capacidadStd.getCapSegJueHD1D(), capacidadStd.getCapJueHD0D(), capacidadStd.getCapJueHD1D() },
            { capacidadStd.getCapSegVieHD0D(), capacidadStd.getCapSegVieHD1D(), capacidadStd.getCapVieHD0D(), capacidadStd.getCapVieHD1D() },
            { capacidadStd.getCapSegSabHD0D(), capacidadStd.getCapSegSabHD1D(), capacidadStd.getCapSabHD0D(), capacidadStd.getCapSabHD1D() }
        };

        int[][] capacidadValoresOld = {
            { capacidadTmp.getCapSegDomHD0D(), capacidadTmp.getCapSegDomHD1D(), capacidadTmp.getCapDomHD0D(), capacidadTmp.getCapDomHD1D() },
            { capacidadTmp.getCapSegLunHD0D(), capacidadTmp.getCapSegLunHD1D(), capacidadTmp.getCapLunHD0D(), capacidadTmp.getCapLunHD1D() },
            { capacidadTmp.getCapSegMarHD0D(), capacidadTmp.getCapSegMarHD1D(), capacidadTmp.getCapMarHD0D(), capacidadTmp.getCapMarHD1D() },
            { capacidadTmp.getCapSegMieHD0D(), capacidadTmp.getCapSegMieHD1D(), capacidadTmp.getCapMieHD0D(), capacidadTmp.getCapMieHD1D() },
            { capacidadTmp.getCapSegJueHD0D(), capacidadTmp.getCapSegJueHD1D(), capacidadTmp.getCapJueHD0D(), capacidadTmp.getCapJueHD1D() },
            { capacidadTmp.getCapSegVieHD0D(), capacidadTmp.getCapSegVieHD1D(), capacidadTmp.getCapVieHD0D(), capacidadTmp.getCapVieHD1D() },
            { capacidadTmp.getCapSegSabHD0D(), capacidadTmp.getCapSegSabHD1D(), capacidadTmp.getCapSabHD0D(), capacidadTmp.getCapSabHD1D() }
        };
                
        for (int i = 0; i < listDayWeek.size(); i++) {
            try {
                String fechaStr = listDayWeek.get(i);
                Calendar fechaDia = Calendar.getInstance();
                fechaDia.setTime(sdf.parse(fechaStr));
                // Crear capacidad para el día
                CapacidadFlash capacidad = new CapacidadFlash();
                capacidad.setDate(fechaStr);
                
                // Si la fecha es anterior a hoy, se omite
                if (fechaDia.before(today)) {
                    continue;
                }

                // Verificar si los valores han cambiado
                boolean valoresCambiaron = false;
                for (int j = 0; j < capacidadValores[i].length; j++) {
                    if (capacidadValores[i][j] != capacidadValoresOld[i][j]) {
                        valoresCambiaron = true;
                        break;
                    }
                }

                if (!valoresCambiaron) {
                    continue;
                }
                
                capacidad.setCapSegHD0D(capacidadValores[i][0]);
                capacidad.setCapSegHD1D(capacidadValores[i][1]);
                capacidad.setCapHD0D(capacidadValores[i][2]);
                capacidad.setCapHD1D(capacidadValores[i][3]);

	            // **AQUÍ VAN TUS VALIDACIONES**
	            boolean isValid = validateSameValuesFieldsCapacidadOvr(capacidadTmp, capacidad);
	            if (!isValid) {
	                continue;
	            }

	            boolean isHD0DValid = validateHD(capacidadStd, capacidadTmp, i, fechaStr, "HD0D");
	            if (!isHD0DValid) {
	                continue;
	            }

	            boolean isHD1DValid = validateHD(capacidadStd, capacidadTmp, i, fechaStr, "HD1D");
	            if (!isHD1DValid) {
	                continue;
	            }

	            boolean isSegHD0DValid = validateSegHD(capacidadStd, capacidadTmp, i, fechaStr, "HD0D");
	            if (!isSegHD0DValid) {
	                continue;
	            }

	            boolean isSegHD1DValid = validateSegHD(capacidadStd, capacidadTmp, i, fechaStr, "HD1D");
	            if (!isSegHD1DValid) {
	                continue;
	            }

                // Asignar metadatos
                capacidad.setEmpresa(capacidadStd.getEmpresa());
                capacidad.setCentro(capacidadStd.getCentro());
                capacidad.set_3plid(capacidadStd.get_3plid());
                capacidad.setUserId(capacidadStd.getUserId());

	            capacidadList.add(capacidad);
	            listDayActualizados.add(fechaStr);

            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return capacidadList;
    }


    private boolean validateSameValuesFieldsCapacidadOvr(CapacidadFlash capacidadTmp, CapacidadFlash capacidadStd) {
        String[] getters = { "getCapSegHD0D", "getCapSegHD1D", "getCapHD0D", "getCapHD1D" };
        boolean allEqual = true;

        try {
            for (String getter : getters) {
                int valorTmp = (int) CapacidadFlash.class.getMethod(getter).invoke(capacidadTmp);
                int valorStd = (int) CapacidadFlash.class.getMethod(getter).invoke(capacidadStd);

                if (valorTmp != valorStd || valorStd <= 0) {
                    allEqual = false;
                }
            }
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
            return false;  // Si ocurre un error, retornar falso para evitar omitir validaciones importantes
        }

        return !allEqual;
    }


    private boolean validateHD(CapacidadFlash capacidadStd, CapacidadFlash capacidadOld, int index, String date,
            String tipoHD) {
        String[] dias = { "Dom", "Lun", "Mar", "Mie", "Jue", "Vie", "Sab" };

        if (index < 0 || index >= dias.length) {
            return false;
        }

        String dia = dias[index]; // Obtener el día correspondiente
        String capMethod = "getCap" + dia + tipoHD;
        String capSegMethod = "getCapSeg" + dia + tipoHD;
        String apaMethod = "getApa" + tipoHD + "Sum" + dia;
        String conSinApaMethod = "getConSinApa" + tipoHD + "Sum" + dia;

        int cap = obtenerValor(capacidadStd, capMethod);
        int capOld = obtenerValor(capacidadOld, capMethod);

        // Si la capacidad no cambió, la validación pasa
        if (cap == capOld)
            return true;

        int capS = obtenerValor(capacidadStd, capSegMethod);
        int apa = obtenerValor(capacidadStd, apaMethod);
        int conSinApa = obtenerValor(capacidadStd, conSinApaMethod);

        int suma = capS + apa + conSinApa;

		// Validación de capacidad
		if (cap < suma) {
			addFieldError("errors",
					"No se puede establecer una capacidad menor para " + date
							+ ". Motivo: No se permite editar la capacidad del "
							+ (tipoHD.equals("HD0D") ? "mismo día" : "siguiente día")
							+ ", capacidad mínima requerida: " + suma);
			return false;
		}

        return true; // Si la validación pasa, retorna true
    }

    private boolean validateSegHD(CapacidadFlash capacidadStd, CapacidadFlash capacidadOld, int index, String date,
            String tipoHD) {
        String[] dias = { "Dom", "Lun", "Mar", "Mie", "Jue", "Vie", "Sab" };

		if (index < 0 || index >= dias.length) {
			return false;
		}

        String dia = dias[index]; // Obtener el día correspondiente
        String capSegMethod = "getCapSeg" + dia + tipoHD;
        String capMethod = "getCap" + dia + tipoHD;
        String apaMethod = "getApa" + tipoHD + "Sum" + dia;
        String conSinApaMethod = "getConSinApa" + tipoHD + "Sum" + dia;

        int capS = obtenerValor(capacidadStd, capSegMethod);
        int capSOld = obtenerValor(capacidadOld, capSegMethod);

        // Si no hubo cambios, la validación pasa
        if (capS == capSOld)
            return true;

        int cap = obtenerValor(capacidadStd, capMethod);
        int apa = obtenerValor(capacidadStd, apaMethod);
        int conSinApa = obtenerValor(capacidadStd, conSinApaMethod);

        int suma = capS + apa + conSinApa;
        int resta = cap - suma;

		// Validación de capacidad
		if (resta < 0) {
			addFieldError("errors",
					"No se puede establecer una seguridad mayor para " + date
							+ ". Motivo: No se permite editar la seguridad del "
							+ (tipoHD.equals("HD0D") ? "mismo día" : "siguiente día"));
			return false;
		}

        return true; // Si la validación pasa, retorna true
    }

	private int obtenerValor(CapacidadFlash capacidadStd, String metodo) {
		try {
			return (int) CapacidadFlash.class.getMethod(metodo).invoke(capacidadStd);
		} catch (Exception e) {
			return 0;
		}
	}

    public String saveCapacidadesStd() {
        clearFieldErrors();
        if (isValidSession()) {

            capacidadTmp = (CapacidadFlash) httpServletRequest.getSession().getAttribute("SESION_CAPACOVR");

			// CAPACIDAD MISMO DIA
			if (capacidadStd.getCapDomHD0D() != capacidadTmp.getCapDomHD0D());
			if (capacidadStd.getCapLunHD0D() != capacidadTmp.getCapLunHD0D());
			if (capacidadStd.getCapMarHD0D() != capacidadTmp.getCapMarHD0D());
			if (capacidadStd.getCapMieHD0D() != capacidadTmp.getCapMieHD0D());
			if (capacidadStd.getCapJueHD0D() != capacidadTmp.getCapJueHD0D());
			if (capacidadStd.getCapVieHD0D() != capacidadTmp.getCapVieHD0D());
			if (capacidadStd.getCapSabHD0D() != capacidadTmp.getCapSabHD0D());

			// CAPACIDAD DIA SIGUIENTE
			if (capacidadStd.getCapDomHD1D() != capacidadTmp.getCapDomHD1D());
			if (capacidadStd.getCapLunHD1D() != capacidadTmp.getCapLunHD1D());
			if (capacidadStd.getCapMarHD1D() != capacidadTmp.getCapMarHD1D());
			if (capacidadStd.getCapMieHD1D() != capacidadTmp.getCapMieHD1D());
			if (capacidadStd.getCapJueHD1D() != capacidadTmp.getCapJueHD1D());
			if (capacidadStd.getCapVieHD1D() != capacidadTmp.getCapVieHD1D());
			if (capacidadStd.getCapSabHD1D() != capacidadTmp.getCapSabHD1D());

			// Guias seguridad mismo día
			if (capacidadStd.getCapSegDomHD0D() != capacidadTmp.getCapSegDomHD0D());
			if (capacidadStd.getCapSegLunHD0D() != capacidadTmp.getCapSegLunHD0D());
			if (capacidadStd.getCapSegMarHD0D() != capacidadTmp.getCapSegMarHD0D());
			if (capacidadStd.getCapSegMieHD0D() != capacidadTmp.getCapSegMieHD0D());
			if (capacidadStd.getCapSegJueHD0D() != capacidadTmp.getCapSegJueHD0D());
			if (capacidadStd.getCapSegVieHD0D() != capacidadTmp.getCapSegVieHD0D());
			if (capacidadStd.getCapSegSabHD0D() != capacidadTmp.getCapSegSabHD0D());

			// Guias seguridad siguiente día
			if (capacidadStd.getCapSegDomHD1D() != capacidadTmp.getCapSegDomHD1D());
			if (capacidadStd.getCapSegLunHD1D() != capacidadTmp.getCapSegLunHD1D());
			if (capacidadStd.getCapSegMarHD1D() != capacidadTmp.getCapSegMarHD1D());
			if (capacidadStd.getCapSegMieHD1D() != capacidadTmp.getCapSegMieHD1D());
			if (capacidadStd.getCapSegJueHD1D() != capacidadTmp.getCapSegJueHD1D());
			if (capacidadStd.getCapSegVieHD1D() != capacidadTmp.getCapSegVieHD1D());
			if (capacidadStd.getCapSegSabHD1D() != capacidadTmp.getCapSegSabHD1D());

            String[] idCompuesto = strIdCompuesto.split(",");
            if (idCompuesto.length <= 1) {
                return "inicio";
            }
            capacidadStd.setAuditEmpresa(idCompuesto[0]);
            capacidadStd.setAuditCentro(idCompuesto[1].split(" ")[0]);

			if (!hubCentro3PLBean.getHubId().equals("")) {
				capacidadStd.setHub(hubCentro3PLBean.getHubId());
				capacidadStd.setCentro(Constantes.CENTRO_DUMMY);
			} else {
				capacidadStd.setHub(null);
			}
			capacidadStd.setUserId(getSession().getUsuarioId());
			ResponseJSon responseJSon = capacidadService.capacRequest(capacidadStd,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)+
							Constantes.ENDPOINT_CAPACIDADES_GEO + "/updateStdFlash",
					getStrToken());
			if (responseJSon.getCode().equals("OK")) {
				addFieldError("OK", responseJSon.getMessage());
			} else {
				addFieldError("errors", responseJSon.getMessage());
			}
		} else {
			return "login";
		}
		return "detail1";
	}

    public String guardaCapacidades() {
        clearFieldErrors();
        
        if (isValidSession()) {
            if (_3plId == null || _3plId.isEmpty()) {
                getCapacidadCentro();
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_3PLID", "Seleccionar un proveedor");
                return "inicio"; 
            }

            CapacidadFlash capacidadBean = new CapacidadFlash();
            CapacidadFlash capacidadBeanB = new CapacidadFlash();
            CapacidadFlash capacidadBeanC = new CapacidadFlash();

            String[] idCompuesto = strIdCompuesto.split(",");
            if (idCompuesto.length <= 1) {
                return "inicio";
            }

            capacidadBean.setEmpresa(idCompuesto[0]);
            capacidadBean.setCentro(idCompuesto[1].split(" ")[0]);
            capacidadBean.setAuditEmpresa(idCompuesto[0]);
            capacidadBean.setAuditCentro(idCompuesto[1].split(" ")[0]);
            capacidadBean.set_3plid(_3plId);
            capacidadBean.setHub(null);
            capacidadBeanB = capacidadBean;
            
            String resultado = addCapacidadStd(capacidadBean);

            if (resultado.equals("OK")) {
                addFieldError("OK", "Se agregó con éxito");
                if (strhubId != null && !strhubId.equals("")) {
                    capacidadBean.setHub(strhubId);
                    resultado = guardaHubCentro(capacidadBean);
                    if (resultado.equals("OK")) {
                        capacidadBeanC.setEmpresa(idCompuesto[0]);
                        capacidadBeanC.setCentro(Constantes.CENTRO_DUMMY);
                        capacidadBeanC.setAuditEmpresa(idCompuesto[0]);
                        capacidadBeanC.setAuditCentro(idCompuesto[1].split(" ")[0]);
                        capacidadBeanC.set_3plid(_3plId);
                        capacidadBeanC.setHub(strhubId);
                        resultado = addCapacidadStd(capacidadBeanC);

                        boolean isValidResult = resultado.equals("OK") || resultado.contains("Error (insertStdFlash-01) Ya existe registro");
                        if (!isValidResult) {
                            resultado = borraHubCentro(capacidadBeanB);
                            getCapacidadCentro();
                            addFieldError("errors", resultado);
                            return "inicio";
                        }
                    } else {
                        getCapacidadCentro();
                        addFieldError("errors", resultado);
                        return "inicio";
                    }
                }
            }
            getCapacidadCentro();
            return "inicio";
        } else {
            return "login";
        }
    }


    private String guardaHubCentro(CapacidadFlash capacidadBean) {
        if (hubCentro3PLBean == null) {
            hubCentro3PLBean = new HubCentro3PL();
        }

        hubCentro3PLBean.setCentroId(capacidadBean.getCentro());
        hubCentro3PLBean.setEmpresaId(capacidadBean.getEmpresa());
        hubCentro3PLBean.set_3plid(capacidadBean.get_3plid());
        hubCentro3PLBean.setCapacidad("1");
        hubCentro3PLBean.setIdCreacion(getSession().getUsuarioId());
        hubCentro3PLBean.setHubId(capacidadBean.getHub());
        hubCentro3PLBean.setOrigen(1);
        hubCentro3PLBean.setUserId(getSession().getUsuarioId());
        
        ResponseJSon responseJSon = hc3Service.addHubCentro3plFlash(hubCentro3PLBean, getStrToken());

        if (responseJSon.getCode().equals("OK")) {
            return "OK";
        } else {
            return responseJSon.getMessage();
        }

    }

    private String borraHubCentro(CapacidadFlash capacidadBean) {
        if (hubCentro3PLBean != null) {
            hubCentro3PLBean = new HubCentro3PL();
        }

        hubCentro3PLBean.setCentroId(capacidadBean.getCentro());
        hubCentro3PLBean.setEmpresaId(capacidadBean.getEmpresa());
        hubCentro3PLBean.set_3plid(capacidadBean.get_3plid());
        hubCentro3PLBean.setCapacidad("1");
        hubCentro3PLBean.setIdCreacion(getSession().getUsuarioId());
        hubCentro3PLBean.setHubId(capacidadBean.getHub());
        hubCentro3PLBean.setOrigen(1);
        hubCentro3PLBean.setUserId(getSession().getUsuarioId());

        ResponseJSon responseJSon = hc3Service.deleteHubCentro3plFlash(hubCentro3PLBean, getStrToken());
        if (responseJSon.getCode().equals("OK")) {
            return "OK";
        } else {
            return responseJSon.getMessage();
        }

    }

    public String addCapacidadStd(CapacidadFlash capacidadBean) {

        listcenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
        Center center = listcenter.stream().filter(cen -> cen.getCentroEmpresa().equals(capacidadBean.getEmpresa())
                && cen.getCentroId().equals(capacidadBean.getCentro())).findAny().orElse(new Center());

        capacidadBean.setCapDomHD0D((int) center.getCentroCapacidad());
        capacidadBean.setCapLunHD0D((int) center.getCentroCapacidad());
        capacidadBean.setCapMarHD0D((int) center.getCentroCapacidad());
        capacidadBean.setCapMieHD0D((int) center.getCentroCapacidad());
        capacidadBean.setCapJueHD0D((int) center.getCentroCapacidad());
        capacidadBean.setCapVieHD0D((int) center.getCentroCapacidad());
        capacidadBean.setCapSabHD0D((int) center.getCentroCapacidad());

        capacidadBean.setCapDomHD1D((int) center.getCentroCapacidad());
        capacidadBean.setCapLunHD1D((int) center.getCentroCapacidad());
        capacidadBean.setCapMarHD1D((int) center.getCentroCapacidad());
        capacidadBean.setCapMieHD1D((int) center.getCentroCapacidad());
        capacidadBean.setCapJueHD1D((int) center.getCentroCapacidad());
        capacidadBean.setCapVieHD1D((int) center.getCentroCapacidad());
        capacidadBean.setCapSabHD1D((int) center.getCentroCapacidad());

        capacidadBean.setUserId(getSession().getUsuarioId());

		ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
				getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
						+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/insertStdFlsah",
				getStrToken());
		if (responseJSon.getCode().equals("OK")) {
			return "OK";
		} else {
			return responseJSon.getMessage();
		}

    }

    public String deleteCapacStd() {
        clearFieldErrors();
        if (isValidSession()) {
            CapacidadFlash capacidadBean = new CapacidadFlash();
            String[] idCompuesto = strIdCompuesto.split(",");
            if (idCompuesto.length <= 1) {
                return "inicio";
            }
            capacidadBean.setEmpresa(idCompuesto[0]);
            capacidadBean.setCentro(idCompuesto[1].split(" ")[0]);
            capacidadBean.setAuditEmpresa(idCompuesto[0]);
            capacidadBean.setAuditCentro(idCompuesto[1].split(" ")[0]);
            capacidadBean.set_3plid(_3plBean.get_3PLID());
            capacidadBean.setUserId(getSession().getUsuarioId());
            capacidadBean.setHub(null);

            if (!hubCentro3PLBean.getHubId().equals("") && hubCentro3PLBean.getHubId() != null) {
                hubCentro3PLBean.setEmpresaId(capacidadBean.getEmpresa());
                hubCentro3PLBean.setCentroId(capacidadBean.getCentro());
                hubCentro3PLBean.set_3plid(_3plBean.get_3PLID());
                hubCentro3PLBean.setOrigen(1);
                hubCentro3PLBean.setUserId(getSession().getUsuarioId());

				String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
						+ Constantes.ENDPOINT_HUBCENTRO + "/deleteFlash";
				ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint,
						getStrToken());
				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					getCapacidadCentro();
					addFieldError("OK", responseJSonCen.getMessage());
					return "inicio";
				} else {
					getCapacidadCentro();
					addFieldError("OK", responseJSonCen.getMessage());
					return "inicio";
				}
			}

			ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
							+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/deleteStdFlash",
					getStrToken());
			if (responseJSon.getCode().equals("OK")) {
				getCapacidadCentro();
				addFieldError("OK", responseJSon.getMessage());
			} else {
				addFieldError("errors", responseJSon.getMessage());
			}
		} else {
			return "login";
		}
		return "inicio";
	}

    public String getWeekBefore() {
        clearFieldErrors();
        if (isValidSession()) {
            Calendar calBef = Calendar.getInstance();
            try {
                calBef.setTime(sdf.parse(capacidadStd.getDate()));
                calBef.add(Calendar.DAY_OF_YEAR, -7);

                setDayWeek(calBef);

                strDateCur = listDayWeek.get(0);
                capacidadStd.setDate(strDateCur);
                capacidadStd.setHub(hubCentro3PLBean.getHubId());

                bEdit = isWeekEditable(listDayWeek, sdf); // ✅ Aquí se decide si es editable

                ResponseJSon responseJSon = capacidadService.capacRequest(
                    capacidadStd,
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
                        + Constantes.ENDPOINT_CAPACIDADES_GEO + "/getWeekOverFlash",
                    getStrToken());

                capacidadStd = capacidadService.parseResponse(responseJSon);
                
                capacidadDis = calcularDisponible(capacidadStd);
                httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadDis);
                
            } catch (ParseException e) {
                addFieldError("errors", e.getMessage());
            }
        } else {
            return "login";
        }
        return "detail2";
    }


    public String getWeekNext() {
        clearFieldErrors();
        if (isValidSession()) {
            Calendar calNext = Calendar.getInstance();
            try {
                calNext.setTime(sdf.parse(capacidadStd.getDate()));
                calNext.add(Calendar.DAY_OF_YEAR, 7);

                setDayWeek(calNext);

                strDateCur = listDayWeek.get(0);
                capacidadStd.setDate(strDateCur);
                capacidadStd.setHub(hubCentro3PLBean.getHubId());

                bEdit = isWeekEditable(listDayWeek, sdf); // ✅ Aquí también

                ResponseJSon responseJSon = capacidadService.capacRequest(
                    capacidadStd,
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
                        + Constantes.ENDPOINT_CAPACIDADES_GEO + "/getWeekOverFlash",
                    getStrToken());

                capacidadStd = capacidadService.parseResponse(responseJSon);
                capacidadDis = new CapacidadFlash();
                
                capacidadDis = calcularDisponible(capacidadStd);
                httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadDis);
                
            } catch (ParseException e) {
                addFieldError("errors", e.getMessage());
            }
        } else {
            return "login";
        }
        return "detail2";
    }
    
    
    private CapacidadFlash calcularDiferencias(CapacidadFlash actual, CapacidadFlash editada) {
        CapacidadFlash dif = new CapacidadFlash();

        dif.setCapDomHD0D(actual.getCapDomHD0D() - editada.getCapDomHD0D());
        dif.setCapLunHD0D(actual.getCapLunHD0D() - editada.getCapLunHD0D());
        dif.setCapMarHD0D(actual.getCapMarHD0D() - editada.getCapMarHD0D());
        dif.setCapMieHD0D(actual.getCapMieHD0D() - editada.getCapMieHD0D());
        dif.setCapJueHD0D(actual.getCapJueHD0D() - editada.getCapJueHD0D());
        dif.setCapVieHD0D(actual.getCapVieHD0D() - editada.getCapVieHD0D());
        dif.setCapSabHD0D(actual.getCapSabHD0D() - editada.getCapSabHD0D());

        dif.setCapDomHD1D(actual.getCapDomHD1D() - editada.getCapDomHD1D());
        dif.setCapLunHD1D(actual.getCapLunHD1D() - editada.getCapLunHD1D());
        dif.setCapMarHD1D(actual.getCapMarHD1D() - editada.getCapMarHD1D());
        dif.setCapMieHD1D(actual.getCapMieHD1D() - editada.getCapMieHD1D());
        dif.setCapJueHD1D(actual.getCapJueHD1D() - editada.getCapJueHD1D());
        dif.setCapVieHD1D(actual.getCapVieHD1D() - editada.getCapVieHD1D());
        dif.setCapSabHD1D(actual.getCapSabHD1D() - editada.getCapSabHD1D());

        return dif;
    }


    private void setDayWeek(Calendar calCur) {
        // Calendar de la fecha actual
        SimpleDateFormat yf = new SimpleDateFormat("yyyy");
        SimpleDateFormat mf = new SimpleDateFormat("MM");
        // int anio = Integer.parseInt(yf.format(new Date()));
        // int mes = Integer.parseInt(mf.format(new Date()));

        int anio = Integer.parseInt(yf.format(calCur.getTime()));
        int mes = Integer.parseInt(mf.format(calCur.getTime()));

        listDayWeek = new ArrayList<String>();

        calCur.setFirstDayOfWeek(Calendar.SUNDAY);
        int nWeek = calCur.get(Calendar.WEEK_OF_YEAR);
        int nYear = calCur.get(Calendar.YEAR);

        // para cuando es el cambio de anio ya sea anterior o posterior
        if (mes == 12 && nWeek == 1 && nYear == anio) {
            nYear = nYear + 1;
        }
        if (mes == 1 && nWeek == 1 && nYear < anio) {
            nYear = nYear + 1;
        }

        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.SUNDAY);
        cal.clear();
        cal.set(Calendar.WEEK_OF_YEAR, nWeek);
        cal.set(Calendar.YEAR, nYear);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        listDayWeek.add(sdf.format(cal.getTime()));
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        listDayWeek.add(sdf.format(cal.getTime()));
        cal.set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY);
        listDayWeek.add(sdf.format(cal.getTime()));
        cal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
        listDayWeek.add(sdf.format(cal.getTime()));
        cal.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY);
        listDayWeek.add(sdf.format(cal.getTime()));
        cal.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
        listDayWeek.add(sdf.format(cal.getTime()));
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY);
        listDayWeek.add(sdf.format(cal.getTime()));
    }

    public String updatePriority() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }

        String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        Usuario user = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
        List<?> listCenter = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
        List<?> listCapac = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LIST_CAPAC");

        Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listCenter);

        if (centerCheck == null) {
            getCapacidadCentro();
            btPrivilegios();
            addFieldError("errors", "Centro inv\u00e1lido");
            return "inicio";
        }

		// Valida que si el perfil es 15 y esta asignado al centro que quiere cambiar lo
		// deja pasar y si no lo regresa
		if (user.getPerfilId().equals("15") && !(user.getCentroId().equals(centerCheck.getCentroId()))) {
			getCapacidadCentro();
			btPrivilegios();
			addFieldError("errors", "Usuario no pertenece al centro.");
			return "inicio";
		}

        _3PL _3plSelected = (_3PL) listCapac.stream().filter(_3pl -> ((_3PL) _3pl).get_3PLID().trim().equals(hd3pl))
                .findAny().orElse(null);

        if (_3plSelected == null) {
            getCapacidadCentro();
            btPrivilegios();
            addFieldError("errors", "Proveedor no encontrado");
            return "inicio";
        }

        Tarifa tarifa = new Tarifa();
        tarifa.setCentroId(centerCheck.getCentroId());
        tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
        tarifa.setTipoRed("1");

        List<Tarifa> tarifa_Centros = new ArrayList<Tarifa>();
        tarifa_Centros = tarifaService.getTarifaPrioridad(tarifa, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA),
                authHeader);

        // Se buscan los codigos postales a los cuales esta asignado ese proveedor
        List<Tarifa> cps = tarifa_Centros.stream()
                .filter(tar -> tar.getCentroId().trim().equals(centerCheck.getCentroId())
                        && tar.get_3PLId().trim().equals(hd3pl)
                        && tar.getCentroEmpresa().trim().equals(centerCheck.getCentroEmpresa()))
                .collect(Collectors.toList());

        // Se buscan las tarifas duplicadas para esos codigos postales con la misma
        // prioridad
        List<Tarifa> duplicatePriorities = new ArrayList<Tarifa>();
        if (!"0".equals(_3PLPriority.trim())) {
            for (Tarifa cp : cps) {
                duplicatePriorities.addAll(tarifa_Centros.stream()
                        .filter(tar -> tar.getPrioridad().trim().equals(_3PLPriority.trim())
                                && tar.getCentroId().trim().equals(centerCheck.getCentroId().trim())
                                && tar.getCentroEmpresa().trim().equals(centerCheck.getCentroEmpresa().trim())
                                && tar.getCpIdDes().trim().equals(cp.getCpIdDes().trim())
                                && !tar.get_3PLId().trim().equals(hd3pl))
                        .collect(Collectors.toList()));
            }
        }

        if (duplicatePriorities != null && !duplicatePriorities.isEmpty()) {
            getCapacidadCentro();
            btPrivilegios();
            StringBuilder sb = new StringBuilder();
            duplicatePriorities.forEach(tar -> sb.append("(CP: ").append(tar.getCpIdDes()).append(" - 3PL: ")
                    .append(tar.get_3PLId()).append(") "));
            addFieldError("errors", "Prioridades duplicadas: " + _3PLPriority.trim() + " -> " + sb.toString());
            return "inicio";
        }

        // Se actualiza la prioridad para cada codigo postal
        for (Tarifa cp : cps) {
            cp.setTipoRed("1");
            cp.setPrioridad(_3PLPriority);
        }

        ResponseJSon responseJSon = null;

        if (cps != null && !cps.isEmpty()) {
            responseJSon = tarifaService.requesTarifa(cps,
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA) + Constantes.ENDPOINT_TARIFA + "/list-update",
                    authHeader);

            if (responseJSon.getCode().compareTo("ERR") == 0) {
                getCapacidadCentro();
                btPrivilegios();
                addFieldError("errors", responseJSon.getMessage());
                return "inicio";
            }
        }

        CapacidadFlash capacPriority = new CapacidadFlash();
        capacPriority.setCentro(centerCheck.getCentroId());
        capacPriority.setEmpresa(centerCheck.getCentroEmpresa());
        capacPriority.setAuditCentro(centerCheck.getCentroId());
        capacPriority.setAuditEmpresa(centerCheck.getCentroEmpresa());
        capacPriority.set_3plprioridad(_3PLPriority);
        capacPriority.set_3plid(_3plSelected.get_3PLID());
        capacPriority.setUserId(user.getUsuarioId());

		responseJSon = capacidadService.capacRequest(capacPriority,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//				"http://localhost:8004"
						+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/updatePrioridadFlash",
				getStrToken());

        getCapacidadCentro();
        btPrivilegios();

        if (responseJSon.getCode().compareTo("ERR") == 0) {
            addFieldError("errors", responseJSon.getMessage());
        } else {
            addFieldError("OK", responseJSon.getMessage());
        }

        return "inicio";
    }

    public String getCapacidadCentro() {
        clearFieldErrors();
        httpServletRequest.getSession().setAttribute("SESION_LIST_CAPAC", null);
        httpServletRequest.getSession().setAttribute("SESION_LIST_PROV", null);
        if (isValidSession()) {

            if (strIdCompuesto == null || strIdCompuesto.isEmpty()) {
                return "inicio";
            }
            if (hubCentro3PLBean == null) {
                hubCentro3PLBean = new HubCentro3PL();
            }
            if (hubBean == null) {
                hubBean = new Hub();
            }
            if (strhubId == null || !strhubId.equals("")) {
                strhubId = "";
            }
            if (lista_hubs == null) {
                listaHubs();
                if (lista_hubs == null) {
                    lista_hubs = new ArrayList<>();
                }
            }

            CapacidadFlash capacidadBean = new CapacidadFlash();
            String[] idCompuesto = strIdCompuesto.split(",");

            if (idCompuesto.length <= 1) {
                return "inicio";
            }
            capacidadBean.setEmpresa(idCompuesto[0]);
            capacidadBean.setCentro(idCompuesto[1].split(" ")[0]);

			ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
							+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/getStdCenFlash",
					getStrToken());
			List<CapacidadFlash> listCapac = capacidadService.parseListResponse(responseJSon);
			List<_3PL> list3PL = new ArrayList<_3PL>();
			List<_3PL> list3PLAll = new ArrayList<_3PL>();

            ResponseJSon responseJSon3plList = _3PLService.request3PL(new _3PL(),
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL) + Constantes.ENDPOINT_3PL + "/getAll",
                    getStrToken());
            if (responseJSon3plList.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
                Type listType = new TypeToken<ArrayList<_3PL>>() {
                }.getType();
                list3PLAll = Utils.castJsonToObjectList(responseJSon3plList.getData(), listType);
            }

            for (CapacidadFlash capacBean : listCapac) {
                _3PL _3pl = new _3PL();
                _3pl.set_3PLID(capacBean.get_3plid());
                ResponseJSon responseJSon_3pl = _3PLService.request3PL(_3pl,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL) + Constantes.ENDPOINT_3PL + "/get",
                        getStrToken());
                if (responseJSon_3pl.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
                    _3PL get3pl = (_3PL) Utils.castJsonToObject(responseJSon_3pl.getData(), _3PL.class);
                    get3pl.setHub(capacBean.getHub() != null ? capacBean.getHub() : "");
                    get3pl.setListaHub(lista_hubs);
                    get3pl.set_3PLPrioridad(capacBean.get_3plprioridad());
                    list3PL.add(get3pl);
                    list3PLAll.removeIf(get3PL -> get3PL.get_3PLID().equals(get3pl.get_3PLID()));
                }

            }

            httpServletRequest.getSession().setAttribute("SESION_LIST_CAPAC", list3PL);
            httpServletRequest.getSession().setAttribute("SESION_LIST_PROV", list3PLAll);

            lista_center();
            List<?> centros = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
            Optional<?> opC = centros.stream().filter(c -> ((Center) c).getCentroId().equals(capacidadBean.getCentro()))
                    .findFirst();
            if (opC.isPresent()) {
                centroSeleccionado = (Center) opC.get();
            } else {
                addFieldError("warning", "No se encontro el centro :" + capacidadBean.getCentro());
            }
//          this.setStatusCaja(listCapac);

            List<_3PL> list3PLC = _3plService.get3PLAll(
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL) + Constantes.ENDPOINT_3PL + "/getAll",
                    getStrToken());
            HashMap<String, _3PL> cache3PL = (HashMap<String, _3PL>) list3PLC.stream()
                    .collect(Collectors.toMap(_3PL::get_3PLID, Function.identity()));

			List<Hub> lsthubs = hubService.getHubAll(hubBean, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
					+ Constantes.ENDPOINT_HUB, getStrToken());
			HashMap<String, Hub> cacheHub = (HashMap<String, Hub>) lsthubs.stream()
					.collect(Collectors.toMap(Hub::getHubID, Function.identity()));

            httpServletRequest.getSession().setAttribute("SESION_CACHE_3PL", cache3PL);
            httpServletRequest.getSession().setAttribute("SESION_CACHE_HUB", cacheHub);

        } else {
            return "login";
        }
        return "inicio";
    }


    public void lista_center() {

        Center center = new Center();

        Usuario user = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
        center.setCentroEmpresa(user.getCentroEmpresa());
        user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

		if (isAdmin()) {
			listcenter = centrosService.getcentergetAllTable(null,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), getStrToken());

		} else {
			listcenter = centrosService.getcenterAll(center,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), getStrToken());
		}
		for (Center centerTmp : listcenter) {
			centerTmp.setIdcompuesto(centerTmp.getCentroEmpresa() + "," + centerTmp.getCentroId());
		}

        httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", listcenter);

    }

    public void btPrivilegios() {

        // Privilegios
        Privilegios priv = null;
        @SuppressWarnings("unchecked")
        List<Privilegios> lstp = (List<Privilegios>) httpServletRequest.getSession().getAttribute("SESION_PRIVILEGIOS");
        // ALL
        priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_CAPACIDADES,
                Constantes.OPERACION_ALL);
        String strPriv = Utils.tienePrivilegioBuffer(lstp, priv);
        httpServletRequest.getSession().setAttribute("SESION_PRIV_MODULO", strPriv);
    }

	public void listaHubs() {
		String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		lista_hubs = hubService.getHubAll(hubBean, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
				+ Constantes.ENDPOINT_HUB, authHeader);

    }

    public String addHub() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            Usuario user = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

            if (hubCentro3PLBean == null) {
                hubCentro3PLBean = new HubCentro3PL();
            }
            String[] idCompuesto = strIdCompuesto.split(",");

            if (idCompuesto.length <= 1) {
                return "inicio";
            }

            hubCentro3PLBean.set_3plid(hd3pl);
            hubCentro3PLBean.setEmpresaId(idCompuesto[0]);
            hubCentro3PLBean.setCentroId(idCompuesto[1].split(" ")[0]);
            hubCentro3PLBean.setIdCreacion(user.getUsuarioId());
            hubCentro3PLBean.setOrigen(1);
            hubCentro3PLBean.setUserId(getSession().getUsuarioId());

            hubCentro3PLBean.setCapacidad("1");

            if (hubCentro3PLBean.get_3plid() == null || hubCentro3PLBean.get_3plid().isEmpty()) {
                addFieldError("errors", "Ocurrio un error al actualizar los datos");
                hubBean = new Hub();
                hubCentro3PLBean = new HubCentro3PL();
                lista_hubs = new ArrayList<>();

                btPrivilegios();
                return "inicio";
            }

            if (hdhubid.equals("") && !hdhubidanterior.equals("")) {
                // borras relacion hub centro 3 pl
                try {
                    hubCentro3PLBean.setHubId(hdhubidanterior);

					String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
							+ Constantes.ENDPOINT_HUBCENTRO + "/deleteFlash";
					ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint,
							authHeader);
				
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						addFieldError("errors", responseJSonCen.getMessage());
						getCapacidadCentro();
						hdhubid = "";
						hdhubidanterior = "";
						return "inicio";
					} else {
						addFieldError("OK", responseJSonCen.getMessage());
						getCapacidadCentro();
						btPrivilegios();
						hdhubid = "";
						hdhubidanterior = "";

                        return "inicio";
                    }

                } catch (Exception e) {
                    addFieldError("errors", "Algo Salio Mal");
                    getCapacidadCentro();
                    hdhubid = "";
                    hdhubidanterior = "";
                    btPrivilegios();
                    return "inicio";
                }

            } else if (!hdhubid.equals("") && hdhubidanterior.equals("")) {
                // agrega relacion e inserta standar
                try {
                    hubCentro3PLBean.setHubId(hdhubid);

					String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
							+ Constantes.ENDPOINT_HUBCENTRO + "/addFlash";
					ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint,
							authHeader);
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						addFieldError("errors", responseJSonCen.getMessage());
						hubBean = new Hub();
						hubCentro3PLBean = new HubCentro3PL();
						lista_hubs = new ArrayList<>();
						getCapacidadCentro();
						return "fail";
					} else {

						try {
							addCapacidadStdHub(hubCentro3PLBean);
						} catch (Exception e) {
							endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
									+ Constantes.ENDPOINT_HUBCENTRO + "/deleteFlash";
						
							responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint, authHeader);
							if (responseJSonCen.getCode().compareTo("ERR") == 0) {
								addFieldError("errors", responseJSonCen.getMessage());
								getCapacidadCentro();
								hdhubid = "";
								hdhubidanterior = "";
								return "inicio";
							} else {
								addFieldError("OK", responseJSonCen.getMessage());
								getCapacidadCentro();
								btPrivilegios();
								hdhubid = "";
								hdhubidanterior = "";

                                return "inicio";
                            }
                        }
                        hdhubid = "";
                        hdhubidanterior = "";
                        getCapacidadCentro();
                        btPrivilegios();

                        return "inicio";
                    }
                    // borrar relacion de hub

                } catch (Exception e) {
                    addFieldError("errors", "Algo Salio Mal");
                    getCapacidadCentro();
                    hdhubid = "";
                    hdhubidanterior = "";
                    btPrivilegios();
                    return "inicio";
                }

            } else if (!hdhubid.equals("") && !hdhubidanterior.equals("") && !hdhubid.equals(hdhubidanterior)) {
                try {
                    hubCentro3PLBean.setHubId(hdhubidanterior);

					String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
							+ Constantes.ENDPOINT_HUBCENTRO + "/deleteFlash";
					ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint,
							authHeader);
					
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						addFieldError("errors", responseJSonCen.getMessage());

                    } else {
                        addFieldError("OK", responseJSonCen.getMessage());
                        // getCapacidadCentro();
                        btPrivilegios();

                    }

                    hubCentro3PLBean.setHubId(hdhubid);

					endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
							+ Constantes.ENDPOINT_HUBCENTRO + "/addFlash";
					responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint, authHeader);
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						addFieldError("errors", responseJSonCen.getMessage());
						hubBean = new Hub();
						hubCentro3PLBean = new HubCentro3PL();
						lista_hubs = new ArrayList<>();
						return "inicio";
					} else {

						try {
							addCapacidadStdHub(hubCentro3PLBean);
						} catch (Exception e) {
							endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
									+ Constantes.ENDPOINT_HUBCENTRO + "/deleteFlash";
							responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint, authHeader);
							if (responseJSonCen.getCode().compareTo("ERR") == 0) {
								addFieldError("errors", responseJSonCen.getMessage());
								getCapacidadCentro();
								hdhubid = "";
								hdhubidanterior = "";
								return "inicio";
							} else {
								addFieldError("OK", responseJSonCen.getMessage());
								getCapacidadCentro();
								btPrivilegios();
								hdhubid = "";
								hdhubidanterior = "";

                                return "inicio";
                            }
                        }
                        hdhubid = "";
                        hdhubidanterior = "";
                        getCapacidadCentro();
                        btPrivilegios();

                        return "inicio";
                    }
                    // borrar relacion de hub

                } catch (Exception e) {
                    addFieldError("errors", "Algo Salio Mal");
                    getCapacidadCentro();
                    hdhubid = "";
                    hdhubidanterior = "";
                    btPrivilegios();
                    return "inicio";
                }

            } else {
                getCapacidadCentro();
                hdhubid = "";
                hdhubidanterior = "";
                btPrivilegios();
                return "inicio";
            }

        } else {
            return "login";
        }

    }

    public String addCapacidadStdHub(HubCentro3PL hubCentro3PL) throws Exception {
        clearFieldErrors();
        if (isValidSession()) {
            if (hubCentro3PL.get_3plid() == null || hubCentro3PL.get_3plid().isEmpty()) {
                addFieldError("errors", "Seleccionar un proveedor");
            } else {
                CapacidadFlash capacidadB = new CapacidadFlash();
                ResponseJSon responseJSon;

                if (hubCentro3PL.getEmpresaId() == null || hubCentro3PL.getEmpresaId().isEmpty()) {
                    return "inicio";
                }
                capacidadB.setEmpresa(hubCentro3PL.getEmpresaId());
                capacidadB.setCentro(Constantes.CENTRO_DUMMY);
                capacidadB.setAuditCentro(hubCentro3PL.getCentroId());
                capacidadB.setAuditEmpresa(hubCentro3PL.getEmpresaId());
                capacidadB.set_3plid(hubCentro3PL.get_3plid());
                capacidadB.setHub(hubCentro3PL.getHubId());

				responseJSon = capacidadService.capacRequest(capacidadB,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
								+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/getStd3PLFlash",
						getStrToken());
				capacidadStd = capacidadService.parseResponse(responseJSon);

                if (capacidadStd.get_3plid() == null) {

                    listcenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");

                    Center center = listcenter.stream()
                            .filter(cen -> cen.getCentroEmpresa().equals(capacidadB.getEmpresa())
                                    && cen.getCentroId().equals(capacidadB.getCentro()))
                            .findAny().orElse(new Center());
                    capacidadB.setCapDomHD0D((int) center.getCentroCapacidad());
                    capacidadB.setCapLunHD0D((int) center.getCentroCapacidad());
                    capacidadB.setCapMarHD0D((int) center.getCentroCapacidad());
                    capacidadB.setCapMieHD0D((int) center.getCentroCapacidad());
                    capacidadB.setCapJueHD0D((int) center.getCentroCapacidad());
                    capacidadB.setCapVieHD0D((int) center.getCentroCapacidad());
                    capacidadB.setCapSabHD0D((int) center.getCentroCapacidad());

                    capacidadB.setCapDomHD1D((int) center.getCentroCapacidad());
                    capacidadB.setCapLunHD1D((int) center.getCentroCapacidad());
                    capacidadB.setCapMarHD1D((int) center.getCentroCapacidad());
                    capacidadB.setCapMieHD1D((int) center.getCentroCapacidad());
                    capacidadB.setCapJueHD1D((int) center.getCentroCapacidad());
                    capacidadB.setCapVieHD1D((int) center.getCentroCapacidad());
                    capacidadB.setCapSabHD1D((int) center.getCentroCapacidad());

                    capacidadB.setUserId(getSession().getUsuarioId());

					responseJSon = capacidadService.capacRequest(capacidadB,
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
									+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/insertStdFlsah",
							getStrToken());
					if (responseJSon.getCode().equals("OK")) {
						getCapacidadCentro();
						addFieldError("OK", responseJSon.getMessage());
					} else {
						if (!responseJSon.getMessage().contains("key")) {
							throw new Exception("Algo salio mal");
						}
					}
				}

            }
        } else {
            return "login";
        }
        return "inicio";
    }
    
    private boolean isWeekEditable(List<String> listDayWeek, SimpleDateFormat sdf) {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        for (String day : listDayWeek) {
            try {
                Date date = sdf.parse(day);
                if (!date.before(today.getTime())) {
                    return true; 
                }
            } catch (ParseException e) {
                System.err.println("Error al parsear fecha: " + day + " -> " + e.getMessage());
            }
        }

        return false; 
    }
    
    public boolean isEditable(int i) {
        try {
            String diaSemana = listDayWeek.get(i);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date fechaDia = sdf.parse(diaSemana);

            Calendar calHoy = Calendar.getInstance();
            calHoy.set(Calendar.HOUR_OF_DAY, 0);
            calHoy.set(Calendar.MINUTE, 0);
            calHoy.set(Calendar.SECOND, 0);
            calHoy.set(Calendar.MILLISECOND, 0);
            Date fechaHoy = calHoy.getTime();

            return !fechaDia.before(fechaHoy); 
        } catch (Exception e) {
            return false;
        }
    }
    
        private CapacidadFlash calcularDisponible(CapacidadFlash std) {
        CapacidadFlash dis = new CapacidadFlash();
        // Helper para no repetir la resta
        BiFunction<Integer,Integer,Integer> resta = (total, suma) -> total - suma;

        // HD0D
        dis.setCapDomHD0D(resta.apply(std.getCapDomHD0D(), std.getConSinApaHD0DSumDom() + std.getApaHD0DSumDom()));
        dis.setCapLunHD0D(resta.apply(std.getCapLunHD0D(), std.getConSinApaHD0DSumLun() + std.getApaHD0DSumLun()));
        dis.setCapMarHD0D(resta.apply(std.getCapMarHD0D(), std.getConSinApaHD0DSumMar() + std.getApaHD0DSumMar()));
        dis.setCapMieHD0D(resta.apply(std.getCapMieHD0D(), std.getConSinApaHD0DSumMie() + std.getApaHD0DSumMie()));
        dis.setCapJueHD0D(resta.apply(std.getCapJueHD0D(), std.getConSinApaHD0DSumJue() + std.getApaHD0DSumJue()));
        dis.setCapVieHD0D(resta.apply(std.getCapVieHD0D(), std.getConSinApaHD0DSumVie() + std.getApaHD0DSumVie()));
        dis.setCapSabHD0D(resta.apply(std.getCapSabHD0D(), std.getConSinApaHD0DSumSab() + std.getApaHD0DSumSab()));

        // HD1D
        dis.setCapDomHD1D(resta.apply(std.getCapDomHD1D(), std.getConSinApaHD1DSumDom() + std.getApaHD1DSumDom()));
        dis.setCapLunHD1D(resta.apply(std.getCapLunHD1D(), std.getConSinApaHD1DSumLun() + std.getApaHD1DSumLun()));
        dis.setCapMarHD1D(resta.apply(std.getCapMarHD1D(), std.getConSinApaHD1DSumMar() + std.getApaHD1DSumMar()));
        dis.setCapMieHD1D(resta.apply(std.getCapMieHD1D(), std.getConSinApaHD1DSumMie() + std.getApaHD1DSumMie()));
        dis.setCapJueHD1D(resta.apply(std.getCapJueHD1D(), std.getConSinApaHD1DSumJue() + std.getApaHD1DSumJue()));
        dis.setCapVieHD1D(resta.apply(std.getCapVieHD1D(), std.getConSinApaHD1DSumVie() + std.getApaHD1DSumVie()));
        dis.setCapSabHD1D(resta.apply(std.getCapSabHD1D(), std.getConSinApaHD1DSumSab() + std.getApaHD1DSumSab()));

        return dis;
    }
    public List<CapacidadGeoAuditoriaBean> getLstAudits() {
        return lstAudits;
    }

    public void setLstAudits(List<CapacidadGeoAuditoriaBean> lstAudits) {
        this.lstAudits = lstAudits;
    }

    public String getFecini() {
        return fecini;
    }

    public void setFecini(String fecini) {
        this.fecini = fecini;
    }

    public String getFecfin() {
        return fecfin;
    }

    public void setFecfin(String fecfin) {
        this.fecfin = fecfin;
    }

    public String getFilterValue() {
        return filterValue;
    }

    public void setFilterValue(String filterValue) {
        this.filterValue = filterValue;
    }

    public String getFilterKey() {
        return filterKey;
    }

    public void setFilterKey(String filterKey) {
        this.filterKey = filterKey;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public String get_3PLPriority() {
        return _3PLPriority;
    }

    public void set_3PLPriority(String _3plPriority) {
        _3PLPriority = _3plPriority;
    }

    public Center getCentroSeleccionado() {
        return centroSeleccionado;
    }

    public void setCentroSeleccionado(Center centroSeleccionado) {
        this.centroSeleccionado = centroSeleccionado;
    }
    public CapacidadFlash getCapacidadDis() {
 		return capacidadDis;
 	}

 	public void setCapacidadDis(CapacidadFlash capacidadDis) {
 		this.capacidadDis = capacidadDis;
 	}

}

