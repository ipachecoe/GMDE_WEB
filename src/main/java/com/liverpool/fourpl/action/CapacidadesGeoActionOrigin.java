package com.liverpool.fourpl.action;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.AuditBean;
import com.liverpool.fourpl.beans.CapacidadBean;
import com.liverpool.fourpl.beans.CapacidadGeoAuditoriaBean;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.HubCentro3PL;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.CapacidadService;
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
public class CapacidadesGeoActionOrigin extends BaseAction {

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
	CapacidadService capacidadService;

	@Autowired
	_3PLService _3PLService;
	
	@Autowired
	HubService hubService;

	@Autowired
	HubCentro3PlService hc3Service;
	
	@Autowired
	TarifaService tarifaService;

	private String strIdCompuesto;
	private CapacidadBean capacidadStd;
	private CapacidadBean capacidadCon;
	private CapacidadBean capacidadDis;
	private CapacidadBean capacidadTmp;
	private CapacidadBean capacidadCV;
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

	public CapacidadBean getCapacidadStd() {
		return capacidadStd;
	}

	public void setCapacidadStd(CapacidadBean capacidadStd) {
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

	public CapacidadBean getCapacidadTmp() {
		return capacidadTmp;
	}

	public void setCapacidadTmp(CapacidadBean capacidadTmp) {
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

	public CapacidadBean getCapacidadCon() {
		return capacidadCon;
	}

	public void setCapacidadCon(CapacidadBean capacidadCon) {
		this.capacidadCon = capacidadCon;
	}

	public CapacidadBean getCapacidadDis() {
		return capacidadDis;
	}

	public void setCapacidadDis(CapacidadBean capacidadDis) {
		this.capacidadDis = capacidadDis;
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

	

	public CapacidadBean getCapacidadCV() {
		return capacidadCV;
	}

	public void setCapacidadCV(CapacidadBean capacidadCV) {
		this.capacidadCV = capacidadCV;
	}

	public String initCapacidadesO() {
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

			CapacidadBean capacidadBean = new CapacidadBean();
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
//					"http://localhost:8004"
					+ Constantes.ENDPOINT_CAPACIDADES_GEO
							+ "/getStd3PL",
					getStrToken());
			capacidadStd = capacidadService.parseResponse(responseJSon);
			capacidadTmp = capacidadStd;
            httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadTmp);
		} else {
			return "login";
		}
		return "detail1";
	}

	public String showDetailOvr() {
		clearFieldErrors();
		if (isValidSession()) {

			CapacidadBean capacidadBean = new CapacidadBean();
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

			httpServletRequest.getSession().setAttribute("SESION_3PL",
					_3plBean.get_3PLNombre() + " - " + center.getCentroNombre() + nombreHub);

			Calendar calDay = Calendar.getInstance();
			setDayWeek(calDay);

			capacidadBean.setDate(listDayWeek.get(0));
			strDateCur = listDayWeek.get(0);

			ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//					"http://localhost:8004"
					+ Constantes.ENDPOINT_CAPACIDADES_GEO
							+ "/getWeekOvr",
					getStrToken());
			
			
			capacidadStd = capacidadService.parseResponse(responseJSon);
			capacidadTmp = capacidadStd;
			capacidadStd.setHub(hubCentro3PLBean.getHubId());

			responseJSon = capacidadService.capacRequest(capacidadBean,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//			        "http://localhost:8004"
					+ Constantes.ENDPOINT_CAPACIDADES_GEO
							+ "/getWeekCon",
					getStrToken());
			capacidadCon = capacidadService.parseResponse(responseJSon);

			capacidadDis = new CapacidadBean();
			capacidadCV = new CapacidadBean();

			capacidadDis.setCap1(capacidadStd.getCap1() - capacidadCon.getCap1());
			capacidadDis.setCap2(capacidadStd.getCap2() - capacidadCon.getCap2());
			capacidadDis.setCap3(capacidadStd.getCap3() - capacidadCon.getCap3());
			capacidadDis.setCap4(capacidadStd.getCap4() - capacidadCon.getCap4());
			capacidadDis.setCap5(capacidadStd.getCap5() - capacidadCon.getCap5());
			capacidadDis.setCap6(capacidadStd.getCap6() - capacidadCon.getCap6());
			capacidadDis.setCap7(capacidadStd.getCap7() - capacidadCon.getCap7());
			
			capacidadCV.setCapVenta1(capacidadStd.getCap1() - capacidadCon.getCapVenta1());
			capacidadCV.setCapVenta2(capacidadStd.getCap2() - capacidadCon.getCapVenta2());
			capacidadCV.setCapVenta3(capacidadStd.getCap3() - capacidadCon.getCapVenta3());
			capacidadCV.setCapVenta4(capacidadStd.getCap4() - capacidadCon.getCapVenta4());
			capacidadCV.setCapVenta5(capacidadStd.getCap5() - capacidadCon.getCapVenta5());
			capacidadCV.setCapVenta6(capacidadStd.getCap6() - capacidadCon.getCapVenta6());
			capacidadCV.setCapVenta7(capacidadStd.getCap7() - capacidadCon.getCapVenta7());

			httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadTmp);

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
        try{
            nDays = Integer.parseInt(days);
        }catch (Exception e){}

        LocalDate fi = fecini == null || fecini.isEmpty() ? null :LocalDate.parse(fecini, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        LocalDate ff = fecfin == null || fecfin.isEmpty() ? null :LocalDate.parse(fecfin, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        
        if(fi == null) {
            fi = LocalDate.now().minus(nDays, ChronoUnit.DAYS);
        }
        
        if(ff == null) {
            ff = fi.plus(nDays, ChronoUnit.DAYS);
        }
        
        if(fi.compareTo(ff) > 0) {
            addFieldError("errors", "La fecha inicial es mayor que la final, periodo de tiempo invalido");
            return "detail3";
        }
        
        Instant ini = fi.atTime(0, 0).atZone(ZoneId.of("UTC")).toInstant();
        Instant inf = ff.atTime(0, 0).atZone(ZoneId.of("UTC")).toInstant();
        
        if(inf.minusMillis(ini.toEpochMilli()).toEpochMilli() > nDays*24L*60*60*1000) {
            addFieldError("errors", "Rango de fechas exedido, solo se permiten "+nDays+" dias");
            return "detail3";
        }

        auditBean.setFilters(new HashMap<>());
        auditBean.getFilters().put("EmpresaId", idCompuesto[0]);
        auditBean.getFilters().put("CentroId", idCompuesto[1].split(" ")[0]);
        auditBean.getFilters().put("FechaIni", fecini == null ? "" : fecini);
        auditBean.getFilters().put("FechaFin", fecfin == null ? "" : fecfin);

        ResponseJSon responseJSon = capacidadService.capacRequest(auditBean, 
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//                "http://localhost:8004"
                + Constantes.ENDPOINT_CAPACIDADES_GEO+ "/getCapacidadGeoAudit", 
                getStrToken());
        List<CapacidadGeoAuditoriaBean> lstAudits = (List<CapacidadGeoAuditoriaBean>) capacidadService.parseAuditGeoResponse(responseJSon);

        Map<?, ?> cahce3PL = (Map<?, ?>) httpServletRequest.getSession().getAttribute("SESION_CACHE_3PL");
        Map<?, ?> cacheHub = (Map<?, ?>) httpServletRequest.getSession().getAttribute("SESION_CACHE_HUB");

        AuditType at = null;
        StringBuilder sb = null;
        String sepHtml = " <div class=\"sepAudit\">|</div> ";

        for(int idx = 0; idx < lstAudits.size(); idx++) {
            
            CapacidadGeoAuditoriaBean cgab = lstAudits.get(idx);

            try {
                at = AuditType.valueOf(cgab.getTipo());
            }catch(Exception e) {
                at = null;
                continue;
            }

            Type hashMap = new TypeToken<Map<String, String>>() {}.getType();
            Map<String, String> req = new Gson().fromJson(cgab.getRequest(), hashMap);

            cgab.setTipo(at.getDesc());

            if(req.get("_3plid") != null && cahce3PL.containsKey(req.get("_3plid"))) {
                cgab.set_3pliDesc(((_3PL) cahce3PL.get(req.get("_3plid"))).get_3PLNombre());
            }else {
                cgab.set_3pliDesc("--");
            }

            cgab.setHubDesc("--");
            if(req.get("hub") != null && cacheHub.containsKey(req.get("hub"))) {
                cgab.setHubDesc(((Hub) cacheHub.get(req.get("hub"))).getHubNombre());
            }
            if(req.get("hubId") != null && cacheHub.containsKey(req.get("hubId"))) {
                cgab.setHubDesc(((Hub) cacheHub.get(req.get("hubId"))).getHubNombre());
            }

            cgab.setFechaModificada("--");

            switch(at) {
            case ICS:
            case DCS:
                sb = new StringBuilder("id3Pl: "+req.get("_3plid"));

                if(req.get("hub") != null && cacheHub.containsKey(req.get("hub"))) {
                    cgab.setTipo(cgab.getTipo()+" Hub");
                    sb.append(sepHtml+"idHub:").append(req.get("hub"));
                }
                cgab.setRequest(sb.toString());
                break;
            case UCS:
                sb = new StringBuilder();
                //capacidades
                sb.append("Cap - ");
                for(String day : Constantes.ovrDays.keySet()){
                    if(!"1".equals(day.substring(3))){
                        sb.append(sepHtml);
                    }
                    if(req.get(day) != null && "1".equals(req.get(day))) {
                        sb.append("<spam class=\"ovDay\">").append(Constantes.ovrDays.get(day)).append(":").append(req.get("cap"+day.substring(3))).append("</spam>");
                    }else {
                        sb.append(Constantes.ovrDays.get(day)).append(":").append(req.get("cap"+day.substring(3)));
                    }
                }
                //dia siguiente
                sb.append("<br>DS - ");
                for(String day : Constantes.upDDs.keySet()){
                    if(!"1".equals(day.substring(9))){
                        sb.append(sepHtml);
                    }
                    if(req.get(day) != null && "1".equals(req.get(day))) {
                        sb.append("<spam class=\"ovDay\">").append(Constantes.upDDs.get(day)).append(":").append(req.get("porcDs"+day.substring(9))).append("</spam>");
                    }else {
                        sb.append(Constantes.upDDs.get(day)).append(":").append(req.get("porcDs"+day.substring(9)));
                    }
                }
                //seguridad
                sb.append("<br>Seg - ");
                for(String day : Constantes.upDSeg.keySet()){
                    if(!"1".equals(day.substring(10))){
                        sb.append(sepHtml);
                    }
                    if(req.get(day) != null && "1".equals(req.get(day))) {
                        sb.append("<spam class=\"ovDay\">").append(Constantes.upDSeg.get(day)).append(":").append(req.get("porcSeg"+day.substring(10))).append("</spam>");
                    }else {
                        sb.append(Constantes.upDSeg.get(day)).append(":").append(req.get("porcSeg"+day.substring(10)));
                    }
                }
                cgab.setRequest(sb.toString());
                break;
            case UWO:
                LocalDate dateIni = LocalDate.parse(req.get("date"));
                LocalDate dateFin = dateIni.plusDays(6);
                cgab.setFechaModificada(dateIni + " -> " + dateFin);
                
                try {
                    sb = new StringBuilder();
                    CapacidadGeoAuditoriaBean cgabPorSeg = cgab.clone();
                    cgabPorSeg.setTipo(AuditType.UWSO.getDesc());
                    
                    for(String day : Constantes.mtxDays.keySet()){
                        if(!"1".equals(day.substring(3))){
                            sb.append(sepHtml);
                        }
                        if(req.get(day) != null && "1".equals(getOvrMtx(req.get(day),2))) {
                            sb.append("<spam class=\"ovDay\">").append(Constantes.mtxDays.get(day)).append(":").append(req.get("porcSeg"+day.substring(3))).append("</spam>");
                        }else {
                            sb.append(Constantes.mtxDays.get(day)).append(":").append(req.get("porcSeg"+day.substring(3)));
                        }
                    }
                    cgabPorSeg.setRequest(sb.toString());
                    
                    sb = new StringBuilder();
                    CapacidadGeoAuditoriaBean cgabPorDiaSig = cgab.clone();
                    cgabPorDiaSig.setTipo(AuditType.UWDSO.getDesc());
                    
                    for(String day : Constantes.mtxDays.keySet()){
                        if(!"1".equals(day.substring(3))){
                            sb.append(sepHtml);
                        }
                        if(req.get(day) != null && "1".equals(getOvrMtx(req.get(day),1))) {
                            sb.append("<spam class=\"ovDay\">").append(Constantes.mtxDays.get(day)).append(":").append(req.get("porcDs"+day.substring(3))).append("</spam>");
                        }else {
                            sb.append(Constantes.mtxDays.get(day)).append(":").append(req.get("porcDs"+day.substring(3)));
                        }
                    }
                    cgabPorDiaSig.setRequest(sb.toString());
                    
                    lstAudits.add(idx,cgabPorDiaSig);
                    lstAudits.add(idx,cgabPorSeg);
                } catch (CloneNotSupportedException e) {
                    e.printStackTrace();
                }

                sb = new StringBuilder();
                for(String day : Constantes.mtxDays.keySet()){
                    if(!"1".equals(day.substring(3))){
                        sb.append(sepHtml);
                    }
                    if(req.get(day) != null && "1".equals(getOvrMtx(req.get(day),0))) {
                        sb.append("<spam class=\"ovDay\">").append(Constantes.mtxDays.get(day)).append(":").append(req.get("cap"+day.substring(3))).append("</spam>");
                    }else {
                        sb.append(Constantes.mtxDays.get(day)).append(":").append(req.get("cap"+day.substring(3)));
                    }
                }
                cgab.setRequest(sb.toString());
                break;
            case DH3:
            case UH3:
            case IH3:
                cgab.setRequest("id3Pl: "+req.get("_3plid")+sepHtml+"idHub: "+req.get("hubId"));
                break;
            case EPCS:
                cgab.setRequest("--");
                break;
            case UPCS:
                cgab.setRequest("Prioridad: "+req.get("_3plprioridad"));
                break;
            default:
                break;
            }
        }

        this.lstAudits = lstAudits.subList(0, Constantes.AUDIT_BATCH > lstAudits.size() ? lstAudits.size() : Constantes.AUDIT_BATCH);
        httpServletRequest.getSession().setAttribute("SESION_LIST_AUDITS", lstAudits);

        return "detail3";
    }

    public String filterAudits() {
        try {

            String[] keys = filterKey.split(",");
            String[] values = filterValue.split(",");

            List<?> lstAudits = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LIST_AUDITS");

            Map<Method, String> mGets = new HashMap<>();
            for(int idx = 0; idx < keys.length && !filterKey.isEmpty(); idx++) {
                mGets.put(CapacidadGeoAuditoriaBean.class.getDeclaredMethod("get"+keys[idx].substring(0,1).toUpperCase()+keys[idx].substring(1)), values[idx]);
            }

            int idxStart = this.page * Constantes.AUDIT_BATCH;

            this.lstAudits = new ArrayList<>();

            String getValue = "";
            boolean isValid = true;

            int idx = 0;
            if(lstAudits == null ) {
                return "detail3";
            }
            for(Object audit : lstAudits) {

                if(idx < idxStart) {
                    idx++;
                    continue;
                }

                for(Entry<Method, String> mGet : mGets.entrySet()) {
                    getValue = String.valueOf(mGet.getKey().invoke(audit));
                    if(!getValue.toUpperCase().contains(mGet.getValue().toUpperCase())) {
                        isValid = false;
                        break;
                    }
                }

                if(isValid) {
                    this.lstAudits.add((CapacidadGeoAuditoriaBean) audit);

                    if(this.lstAudits.size() >= Constantes.AUDIT_BATCH) {
                        break;
                    }
                }
                isValid = true;
            }
        } catch (NoSuchMethodException | SecurityException | IllegalArgumentException | IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
        return "detail3";
    }

	public String saveCapacidadesOvr() {
		clearFieldErrors();
		if (isValidSession()) {
			capacidadTmp = (CapacidadBean) httpServletRequest.getSession().getAttribute("SESION_CAPACOVR");
			capacidadStd.setUserId(getSession().getUsuarioId());
			String[] idCompuesto = strIdCompuesto.split(",");
            if (idCompuesto.length <= 1) {
                return "inicio";
            }
            capacidadStd.setAuditEmpresa(idCompuesto[0]);
            capacidadStd.setAuditCentro(idCompuesto[1].split(" ")[0]);
            
			if (capacidadStd.getOvr1() == 1)
				if (capacidadStd.getCap1() == capacidadTmp.getCap1() && capacidadStd.getPorcDs1() == capacidadTmp.getPorcDs1() && capacidadStd.getPorcSeg1() == capacidadTmp.getPorcSeg1())
					capacidadStd.setOvr1(0);
			if (capacidadStd.getOvr2() == 1)
				if (capacidadStd.getCap2() == capacidadTmp.getCap2() && capacidadStd.getPorcDs2() == capacidadTmp.getPorcDs2() && capacidadStd.getPorcSeg2() == capacidadTmp.getPorcSeg2())
					capacidadStd.setOvr2(0);
			if (capacidadStd.getOvr3() == 1)
				if (capacidadStd.getCap3() == capacidadTmp.getCap3() && capacidadStd.getPorcDs3() == capacidadTmp.getPorcDs3() && capacidadStd.getPorcSeg3() == capacidadTmp.getPorcSeg3())
					capacidadStd.setOvr3(0);
			if (capacidadStd.getOvr4() == 1)
				if (capacidadStd.getCap4() == capacidadTmp.getCap4() && capacidadStd.getPorcDs4() == capacidadTmp.getPorcDs4() && capacidadStd.getPorcSeg4() == capacidadTmp.getPorcSeg4())
					capacidadStd.setOvr4(0);
			if (capacidadStd.getOvr5() == 1)
				if (capacidadStd.getCap5() == capacidadTmp.getCap5() && capacidadStd.getPorcDs5() == capacidadTmp.getPorcDs5() && capacidadStd.getPorcSeg5() == capacidadTmp.getPorcSeg5())
					capacidadStd.setOvr5(0);
			if (capacidadStd.getOvr6() == 1)
				if (capacidadStd.getCap6() == capacidadTmp.getCap6() && capacidadStd.getPorcDs6() == capacidadTmp.getPorcDs6() && capacidadStd.getPorcSeg6() == capacidadTmp.getPorcSeg6())
					capacidadStd.setOvr6(0);
			if (capacidadStd.getOvr7() == 1)
				if (capacidadStd.getCap7() == capacidadTmp.getCap7() && capacidadStd.getPorcDs7() == capacidadTmp.getPorcDs7() && capacidadStd.getPorcSeg7() == capacidadTmp.getPorcSeg7())
					capacidadStd.setOvr7(0);
			
			capacidadStd.setMtx1(Float.compare(capacidadStd.getCap1(),capacidadTmp.getCap1()) != 0 ? "1" : "0");
			capacidadStd.setMtx1(capacidadStd.getMtx1() + (Double.compare(capacidadStd.getPorcDs1(),capacidadTmp.getPorcDs1()) != 0 ? ",1" : ",0"));
			capacidadStd.setMtx1(capacidadStd.getMtx1() + (Double.compare(capacidadStd.getPorcSeg1(),capacidadTmp.getPorcSeg1()) != 0 ? ",1" : ",0"));

			capacidadStd.setMtx2(Float.compare(capacidadStd.getCap2(),capacidadTmp.getCap2()) != 0 ? "1" : "0");
			capacidadStd.setMtx2(capacidadStd.getMtx2() + (Double.compare(capacidadStd.getPorcDs2(),capacidadTmp.getPorcDs2()) != 0 ? ",1" : ",0"));
			capacidadStd.setMtx2(capacidadStd.getMtx2() + (Double.compare(capacidadStd.getPorcSeg2(),capacidadTmp.getPorcSeg2()) != 0 ? ",1" : ",0"));

			capacidadStd.setMtx3(Float.compare(capacidadStd.getCap3(),capacidadTmp.getCap3()) != 0 ? "1" : "0");
			capacidadStd.setMtx3(capacidadStd.getMtx3() + (Double.compare(capacidadStd.getPorcDs3(),capacidadTmp.getPorcDs3()) != 0 ? ",1" : ",0"));
			capacidadStd.setMtx3(capacidadStd.getMtx3() + (Double.compare(capacidadStd.getPorcSeg3(),capacidadTmp.getPorcSeg3()) != 0 ? ",1" : ",0"));

			capacidadStd.setMtx4(Float.compare(capacidadStd.getCap4(),capacidadTmp.getCap4()) != 0 ? "1" : "0");
			capacidadStd.setMtx4(capacidadStd.getMtx4() + (Double.compare(capacidadStd.getPorcDs4(),capacidadTmp.getPorcDs4()) != 0 ? ",1" : ",0"));
			capacidadStd.setMtx4(capacidadStd.getMtx4() + (Double.compare(capacidadStd.getPorcSeg4(),capacidadTmp.getPorcSeg4()) != 0 ? ",1" : ",0"));

			capacidadStd.setMtx5(Float.compare(capacidadStd.getCap5(),capacidadTmp.getCap5()) != 0 ? "1" : "0");
			capacidadStd.setMtx5(capacidadStd.getMtx5() + (Double.compare(capacidadStd.getPorcDs5(),capacidadTmp.getPorcDs5()) != 0 ? ",1" : ",0"));
			capacidadStd.setMtx5(capacidadStd.getMtx5() + (Double.compare(capacidadStd.getPorcSeg5(),capacidadTmp.getPorcSeg5()) != 0 ? ",1" : ",0"));

			capacidadStd.setMtx6(Float.compare(capacidadStd.getCap6(),capacidadTmp.getCap6()) != 0 ? "1" : "0");
			capacidadStd.setMtx6(capacidadStd.getMtx6() + (Double.compare(capacidadStd.getPorcDs6(),capacidadTmp.getPorcDs6()) != 0 ? ",1" : ",0"));
			capacidadStd.setMtx6(capacidadStd.getMtx6() + (Double.compare(capacidadStd.getPorcSeg6(),capacidadTmp.getPorcSeg6()) != 0 ? ",1" : ",0"));

			capacidadStd.setMtx7(Float.compare(capacidadStd.getCap7(),capacidadTmp.getCap7()) != 0 ? "1" : "0");
			capacidadStd.setMtx7(capacidadStd.getMtx7() + (Double.compare(capacidadStd.getPorcDs7(),capacidadTmp.getPorcDs7()) != 0 ? ",1" : ",0"));
			capacidadStd.setMtx7(capacidadStd.getMtx7() + (Double.compare(capacidadStd.getPorcSeg7(),capacidadTmp.getPorcSeg7()) != 0 ? ",1" : ",0"));
			
			Calendar calProc = Calendar.getInstance();
            Calendar calCur = Calendar.getInstance();
            try {
                calProc.setTime(sdf.parse(capacidadStd.getDate()));
                calCur.setTime(sdf.parse(strDateCur));

                setDayWeek(calProc);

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
			
			String validacion = validateWeekOvr(capacidadStd, capacidadCon, capacidadDis);
			if(validacion != null) {
			    addFieldError("errors", validacion);
			    return "detail2";
			}
			
			if (!hubCentro3PLBean.getHubId().equals("")) {
				capacidadStd.setHub(hubCentro3PLBean.getHubId());
				capacidadStd.setCentro(Constantes.CENTRO_DUMMY);
			} else {
				capacidadStd.setHub(null);
			}
			httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadStd);
			ResponseJSon responseJSon = capacidadService.capacRequest(capacidadStd,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO) 
//					"http://localhost:8004"
					+ Constantes.ENDPOINT_CAPACIDADES_GEO
							+ "/updateWeekOvr",
					getStrToken());
			if (responseJSon.getCode().equals("OK")) {
				addFieldError("OK", responseJSon.getMessage());

				capacidadDis = new CapacidadBean();

				capacidadDis.setCap1(capacidadStd.getCap1() - capacidadCon.getCap1());
				capacidadDis.setCap2(capacidadStd.getCap2() - capacidadCon.getCap2());
				capacidadDis.setCap3(capacidadStd.getCap3() - capacidadCon.getCap3());
				capacidadDis.setCap4(capacidadStd.getCap4() - capacidadCon.getCap4());
				capacidadDis.setCap5(capacidadStd.getCap5() - capacidadCon.getCap5());
				capacidadDis.setCap6(capacidadStd.getCap6() - capacidadCon.getCap6());
				capacidadDis.setCap7(capacidadStd.getCap7() - capacidadCon.getCap7());
			} else {
				addFieldError("errors", responseJSon.getMessage());
			}
		} else {
			return "login";
		}
		return "detail2";
	}
	
	public String validateWeekOvr(CapacidadBean capacidadStd, CapacidadBean capacidadCon, CapacidadBean capacidadDis) {
        try {
            List<String> mtxModif = new ArrayList<>();
            mtxModif.add(capacidadStd.getMtx1());
            mtxModif.add(capacidadStd.getMtx2());
            mtxModif.add(capacidadStd.getMtx3());
            mtxModif.add(capacidadStd.getMtx4());
            mtxModif.add(capacidadStd.getMtx5());
            mtxModif.add(capacidadStd.getMtx6());
            mtxModif.add(capacidadStd.getMtx7());

            for(int idxMtx = 0; idxMtx < mtxModif.size(); idxMtx ++) {
                int idxDay = idxMtx + 1;
                if("0,0,0".equals(mtxModif.get(idxMtx))) {
                    continue;
                }
                
                int guiasSeg, guiasDiaSig, guiasCapInst = 0;
                int guiasCompVen, guiasGenDia, guiasDisp = 0;
                
                int guiasSegDS, guiasDiaSigDS, guiasCapInstDS = 0;
                int guiasCompVenDS, guiasGenDiaDS, guiasDispDS = 0;
                
                guiasSeg = (int)((Double)CapacidadBean.class.getMethod("getPorcSeg" + idxDay).invoke(capacidadStd)).floatValue();
                guiasDiaSig = (int)((Double)CapacidadBean.class.getMethod("getPorcDs" + idxDay).invoke(capacidadStd)).floatValue();
                guiasCapInst = (int)((Float)CapacidadBean.class.getMethod("getCap" + idxDay).invoke(capacidadStd)).floatValue();
                
                guiasCompVen = (int)((Float)CapacidadBean.class.getMethod("getCapVenta" + idxDay).invoke(capacidadCon)).floatValue();
                guiasGenDia = (int)((Float)CapacidadBean.class.getMethod("getCap" + idxDay).invoke(capacidadCon)).floatValue();
                guiasDisp = (int)((Float)CapacidadBean.class.getMethod("getCap" + idxDay).invoke(capacidadDis)).floatValue();
                
                if(idxMtx == 6) {
                    Calendar calNext = Calendar.getInstance();
                    String currDate = capacidadStd.getDate();
                    calNext.setTime(sdf.parse(capacidadStd.getDate()));
                    calNext.add(Calendar.DAY_OF_YEAR, 7);
                    capacidadStd.setDate(sdf.format(calNext.getTime()));
                    
                    ResponseJSon responseJSon = capacidadService.capacRequest(capacidadStd,
                              getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//                            "http://localhost:8004"
                            + Constantes.ENDPOINT_CAPACIDADES_GEO
                                    + "/getWeekOvr",
                            getStrToken());
                    CapacidadBean nexWeekCapacidadStd = capacidadService.parseResponse(responseJSon);
                    
                    responseJSon = capacidadService.capacRequest(capacidadStd,
                              getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//                            "http://localhost:8004"
                            + Constantes.ENDPOINT_CAPACIDADES_GEO
                                    + "/getWeekCon",
                            getStrToken());
                    CapacidadBean nexWeekcapacidadCon = capacidadService.parseResponse(responseJSon);
                    CapacidadBean nexWeekcapacidadDis = new CapacidadBean();
                    nexWeekcapacidadDis.setCap1(nexWeekCapacidadStd.getCap1() - nexWeekcapacidadCon.getCap1());
                    
                    capacidadStd.setDate(currDate);
                    
                    guiasSegDS = (int)((Double)CapacidadBean.class.getMethod("getPorcSeg1").invoke(nexWeekCapacidadStd)).floatValue();
                    guiasDiaSigDS = (int)((Double)CapacidadBean.class.getMethod("getPorcDs1").invoke(nexWeekCapacidadStd)).floatValue();
                    guiasCapInstDS = (int)((Float)CapacidadBean.class.getMethod("getCap1").invoke(nexWeekCapacidadStd)).floatValue();
                    
                    guiasCompVenDS = (int)((Float)CapacidadBean.class.getMethod("getCapVenta1").invoke(nexWeekcapacidadCon)).floatValue();
                    guiasGenDiaDS = (int)((Float)CapacidadBean.class.getMethod("getCap1").invoke(nexWeekcapacidadCon)).floatValue();
                    guiasDispDS = (int)((Float)CapacidadBean.class.getMethod("getCap1").invoke(nexWeekcapacidadDis)).floatValue();
                }else {
                    guiasSegDS = (int)((Double)CapacidadBean.class.getMethod("getPorcSeg" + (idxDay+1)).invoke(capacidadStd)).floatValue();
                    guiasDiaSigDS = (int)((Double)CapacidadBean.class.getMethod("getPorcDs" + (idxDay+1)).invoke(capacidadStd)).floatValue();
                    guiasCapInstDS = (int)((Float)CapacidadBean.class.getMethod("getCap" + (idxDay+1)).invoke(capacidadStd)).floatValue();
                    
                    guiasCompVenDS = (int)((Float)CapacidadBean.class.getMethod("getCapVenta" + (idxDay+1)).invoke(capacidadCon)).floatValue();
                    guiasGenDiaDS = (int)((Float)CapacidadBean.class.getMethod("getCap" + (idxDay+1)).invoke(capacidadCon)).floatValue();
                    guiasDispDS = (int)((Float)CapacidadBean.class.getMethod("getCap" + (idxDay+1)).invoke(capacidadDis)).floatValue();
                }
                
                String[] modfications = mtxModif.get(idxMtx).split(",");
                
                //Capacidad instalada modificada
                if("1".equals(modfications[0])) {
                    if(guiasCapInst < guiasGenDia) {
                        return "No se permite editar la capacidad instalada del d&iacute;a "+listDayWeek.get(idxMtx) + " a " + guiasCapInst +" debido a que hoy ya se generaron " + guiasGenDia + " gu&iacute;as";
                    }
                }
                
                //Guias dia siguiente modificadas
                if("1".equals(modfications[1])) {
                    if(guiasDiaSig < guiasGenDiaDS) {
                        return "No se permite editar la capacidad del d&iacute;a siguiente del d&iacute;a " + listDayWeek.get(idxMtx) + " a " + guiasDiaSig + " debido a que hoy ya se generaron " + guiasGenDiaDS + " gu&iacute;as del d&iacute;a siguiente";
                    }
                    if(guiasDiaSig > guiasCapInstDS) {
                        return "No se permite editar la capacidad del d&iacute;a siguiente del d&iacute;a " + listDayWeek.get(idxMtx) + " a " + guiasDiaSig + " debido a que solo se tienen disponibles " + guiasCapInstDS + " gu&iacute;as del d&iacute;a siguiente";
                    }
                }
                
                //Guias de seguridad modificadas
                if("1".equals(modfications[2])) {
                    if(guiasSeg < 0) {
                        return "No se permiten valores negativos en el d&iacute;a " + listDayWeek.get(idxMtx);
                    }
                    if(guiasSeg > guiasCapInst - (guiasCompVen + guiasGenDia)) {
                        return "No se permite editar la capacidad de seguridad del d&iacute;a " + listDayWeek.get(idxMtx) + " a " + guiasSeg + " debido a que solo se tienen disponibles hasta " + (guiasCapInst - (guiasCompVen + guiasGenDia)) + " gu&iacute;as de seguridad"; 
                    }
                }
            }
            
        } catch (Exception e) {
            return ExceptionUtils.getRootCauseMessage(e);
        }
        
        return null;
    }

	public String saveCapacidadesStd() {
		clearFieldErrors();
		if (isValidSession()) {
		    
		    capacidadTmp = (CapacidadBean) httpServletRequest.getSession().getAttribute("SESION_CAPACOVR");
		    
		    if (capacidadStd.getCap1() != capacidadTmp.getCap1())
                capacidadStd.setOvr1(1);
		    if (capacidadStd.getCap2() != capacidadTmp.getCap2())
                capacidadStd.setOvr2(1);
		    if (capacidadStd.getCap3() != capacidadTmp.getCap3())
                capacidadStd.setOvr3(1);
		    if (capacidadStd.getCap4() != capacidadTmp.getCap4())
                capacidadStd.setOvr4(1);
		    if (capacidadStd.getCap5() != capacidadTmp.getCap5())
                capacidadStd.setOvr5(1);
		    if (capacidadStd.getCap6() != capacidadTmp.getCap6())
                capacidadStd.setOvr6(1);
		    if (capacidadStd.getCap7() != capacidadTmp.getCap7())
                capacidadStd.setOvr7(1);
		    
		    if(capacidadStd.getPorcDs1() != capacidadTmp.getPorcDs1())
		    	capacidadStd.setUpDporcDs1(1);
		    if(capacidadStd.getPorcDs2() != capacidadTmp.getPorcDs2())
		    	capacidadStd.setUpDporcDs2(1);
		    if(capacidadStd.getPorcDs3() != capacidadTmp.getPorcDs3())
		    	capacidadStd.setUpDporcDs3(1);
		    if(capacidadStd.getPorcDs4() != capacidadTmp.getPorcDs4())
		    	capacidadStd.setUpDporcDs4(1);
		    if(capacidadStd.getPorcDs5() != capacidadTmp.getPorcDs5())
		    	capacidadStd.setUpDporcDs5(1);
		    if(capacidadStd.getPorcDs6() != capacidadTmp.getPorcDs6())
		    	capacidadStd.setUpDporcDs6(1);
		    if(capacidadStd.getPorcDs7() != capacidadTmp.getPorcDs7())
		    	capacidadStd.setUpDporcDs7(1);
		    
		    if(capacidadStd.getPorcSeg1() != capacidadTmp.getPorcSeg1())
		    	capacidadStd.setUpDporcSeg1(1);
		    if(capacidadStd.getPorcSeg2() != capacidadTmp.getPorcSeg2())
		    	capacidadStd.setUpDporcSeg2(1);
		    if(capacidadStd.getPorcSeg3() != capacidadTmp.getPorcSeg3())
		    	capacidadStd.setUpDporcSeg3(1);
		    if(capacidadStd.getPorcSeg4() != capacidadTmp.getPorcSeg4())
		    	capacidadStd.setUpDporcSeg4(1);
		    if(capacidadStd.getPorcSeg5() != capacidadTmp.getPorcSeg5())
		    	capacidadStd.setUpDporcSeg5(1);
		    if(capacidadStd.getPorcSeg6() != capacidadTmp.getPorcSeg6())
		    	capacidadStd.setUpDporcSeg6(1);
		    if(capacidadStd.getPorcSeg7() != capacidadTmp.getPorcSeg7())
		    	capacidadStd.setUpDporcSeg7(1);
		    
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
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//					"http://localhost:8004"
					+ Constantes.ENDPOINT_CAPACIDADES_GEO
							+ "/updateStd",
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
				addFieldError("errors", "Seleccionar un proveedor");
				getCapacidadCentro();
			} else {

				CapacidadBean capacidadBean = new CapacidadBean();
				CapacidadBean capacidadBeanB = new CapacidadBean();
				CapacidadBean capacidadBeanC = new CapacidadBean();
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
					addFieldError("OK", "Se agrego con exito");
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

							if (!resultado.equals("OK")) {
								addFieldError("errors", resultado);
								resultado = borraHubCentro(capacidadBeanB);
								getCapacidadCentro();
								return "inicio";
							}
						} else {

							addFieldError("errors", resultado);
							getCapacidadCentro();
							return "inicio";
						}
					}
				}
				getCapacidadCentro();
				return "inicio";

			}
			return "inicio";
		} else {
			return "login";
		}

	}

	private String guardaHubCentro(CapacidadBean capacidadBean) {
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
		

		ResponseJSon responseJSon = hc3Service.addHubCentro3pl(hubCentro3PLBean, getStrToken());
		if (responseJSon.getCode().equals("OK")) {

			return "OK";
		} else {
			return responseJSon.getMessage();
		}

	}

	private String borraHubCentro(CapacidadBean capacidadBean) {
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

		ResponseJSon responseJSon = hc3Service.deleteHubCentro3pl(hubCentro3PLBean, getStrToken());
		if (responseJSon.getCode().equals("OK")) {
			return "OK";
		} else {
			return responseJSon.getMessage();
		}

	}

	public String addCapacidadStd(CapacidadBean capacidadBean) {

		listcenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");

		Center center = listcenter.stream().filter(cen -> cen.getCentroEmpresa().equals(capacidadBean.getEmpresa())
				&& cen.getCentroId().equals(capacidadBean.getCentro())).findAny().orElse(new Center());

		capacidadBean.setCap1((float) center.getCentroCapacidad());
		capacidadBean.setCap2((float) center.getCentroCapacidad());
		capacidadBean.setCap3((float) center.getCentroCapacidad());
		capacidadBean.setCap4((float) center.getCentroCapacidad());
		capacidadBean.setCap5((float) center.getCentroCapacidad());
		capacidadBean.setCap6((float) center.getCentroCapacidad());
		capacidadBean.setCap7((float) center.getCentroCapacidad());
		capacidadBean.setUserId(getSession().getUsuarioId());

//		ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
//				getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//		        "http://localhost:8004"
//				+ Constantes.ENDPOINT_CAPACIDADES_GEO
//						+ "/insertStd",
//				getStrToken());
		
		ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
				getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
		        //"http://localhost:8004"
				+ Constantes.ENDPOINT_CAPACIDADES_GEO
						+ "/insertStd",
				getStrToken());
		if (responseJSon.getCode().equals("OK")) {
			// getCapacidadCentro();
			return "OK";
		} else {
			return responseJSon.getMessage();
		}

	}

	public String deleteCapacStd() {
		clearFieldErrors();
		if (isValidSession()) {
			CapacidadBean capacidadBean = new CapacidadBean();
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

				String endPoint = 
				        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//				        "http://localhost:8027"
				        + Constantes.ENDPOINT_HUBCENTRO
						+ "/delete";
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
//			        "http://localhost:8004"
					+ Constantes.ENDPOINT_CAPACIDADES_GEO
							+ "/deleteStd",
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
			Calendar calCur = Calendar.getInstance();
			try {
				calBef.setTime(sdf.parse(capacidadStd.getDate()));
				calCur.setTime(sdf.parse(strDateCur));

				calBef.add(Calendar.DAY_OF_YEAR, -7);

				setDayWeek(calBef);

				capacidadStd.setDate(listDayWeek.get(0));
				capacidadStd.setHub(hubCentro3PLBean.getHubId());// FOD20211012


				if (calBef.before(calCur)) {
					bEdit = false;
				} else if (calBef.after(calCur)) {
					bEdit = true;
				} else {
					bEdit = true;
				}

				ResponseJSon responseJSon = capacidadService.capacRequest(capacidadStd,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//				        "http://localhost:8004"
						+ Constantes.ENDPOINT_CAPACIDADES_GEO
								+ "/getWeekOvr",
						getStrToken());
				capacidadStd = capacidadService.parseResponse(responseJSon);
				capacidadTmp = capacidadStd;
				responseJSon = capacidadService.capacRequest(capacidadStd,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//				        "http://localhost:8004"
						+ Constantes.ENDPOINT_CAPACIDADES_GEO
								+ "/getWeekCon",
						getStrToken());
				capacidadCon = capacidadService.parseResponse(responseJSon);

				capacidadDis = new CapacidadBean();

				capacidadDis.setCap1(capacidadStd.getCap1() - capacidadCon.getCap1());
				capacidadDis.setCap2(capacidadStd.getCap2() - capacidadCon.getCap2());
				capacidadDis.setCap3(capacidadStd.getCap3() - capacidadCon.getCap3());
				capacidadDis.setCap4(capacidadStd.getCap4() - capacidadCon.getCap4());
				capacidadDis.setCap5(capacidadStd.getCap5() - capacidadCon.getCap5());
				capacidadDis.setCap6(capacidadStd.getCap6() - capacidadCon.getCap6());
				capacidadDis.setCap7(capacidadStd.getCap7() - capacidadCon.getCap7());

				httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadTmp);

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
			Calendar calCur = Calendar.getInstance();
			try {
				calNext.setTime(sdf.parse(capacidadStd.getDate()));
				calCur.setTime(sdf.parse(strDateCur));

				calNext.add(Calendar.DAY_OF_YEAR, 7);

				setDayWeek(calNext);

				if (calNext.after(calCur)) {
					bEdit = true;
				} else if (calNext.before(calCur)) {
					bEdit = false;
				} else {
					bEdit = true;
				}

				capacidadStd.setDate(listDayWeek.get(0));
				capacidadStd.setHub(hubCentro3PLBean.getHubId());// FOD20211012


				ResponseJSon responseJSon = capacidadService.capacRequest(capacidadStd,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//				        "http://localhost:8004"
						+ Constantes.ENDPOINT_CAPACIDADES_GEO
								+ "/getWeekOvr",
						getStrToken());
				capacidadStd = capacidadService.parseResponse(responseJSon);
				capacidadTmp = capacidadStd;

				responseJSon = capacidadService.capacRequest(capacidadStd,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//				        "http://localhost:8004"
						+ Constantes.ENDPOINT_CAPACIDADES_GEO
								+ "/getWeekCon",
						getStrToken());
				capacidadCon = capacidadService.parseResponse(responseJSon);

				capacidadDis = new CapacidadBean();

				capacidadDis.setCap1(capacidadStd.getCap1() - capacidadCon.getCap1());
				capacidadDis.setCap2(capacidadStd.getCap2() - capacidadCon.getCap2());
				capacidadDis.setCap3(capacidadStd.getCap3() - capacidadCon.getCap3());
				capacidadDis.setCap4(capacidadStd.getCap4() - capacidadCon.getCap4());
				capacidadDis.setCap5(capacidadStd.getCap5() - capacidadCon.getCap5());
				capacidadDis.setCap6(capacidadStd.getCap6() - capacidadCon.getCap6());
				capacidadDis.setCap7(capacidadStd.getCap7() - capacidadCon.getCap7());

				httpServletRequest.getSession().setAttribute("SESION_CAPACOVR", capacidadTmp);

			} catch (ParseException e) {
				addFieldError("errors", e.getMessage());
			}
		} else {
			return "login";
		}
		return "detail2";
	}
	
	private String getOvrMtx(String mtx, int idx) {
	    if(mtx == null) {
	        return "0";
	    }
	    String[] ovrMtx = mtx.split(",");
	    return ovrMtx[idx];
	}

	private void setDayWeek(Calendar calCur) {
		// Calendar de la fecha actual
		SimpleDateFormat yf = new SimpleDateFormat("yyyy");
		SimpleDateFormat mf = new SimpleDateFormat("MM");
		//int anio = Integer.parseInt(yf.format(new Date()));
		//int mes = Integer.parseInt(mf.format(new Date()));
		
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
        
      //Valida que si el perfil es 15 y esta asignado al centro que quiere cambiar lo deja pasar y si no lo regresa 
	     if (user.getPerfilId().equals("15") && !(user.getCentroId().equals(centerCheck.getCentroId()))) {	    	 
	    		 getCapacidadCentro();
	 	        btPrivilegios();
	 	        addFieldError("errors", "Usuario no pertenecese al centro.");
	 	        return "inicio";
	     }
        
        _3PL _3plSelected = (_3PL) listCapac.stream()
                .filter(_3pl -> ((_3PL)_3pl).get_3PLID().trim().equals(hd3pl))
                .findAny().orElse(null);
        
        if(_3plSelected == null) {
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
        tarifa_Centros = tarifaService.getTarifaPrioridad(tarifa,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA), authHeader);
        
        // Se buscan los codigos postales a los cuales esta asignado ese proveedor
        List<Tarifa> cps = tarifa_Centros.stream()
                .filter(tar -> tar.getCentroId().trim().equals(centerCheck.getCentroId())
                        && tar.get_3PLId().trim().equals(hd3pl)
                        && tar.getCentroEmpresa().trim().equals(centerCheck.getCentroEmpresa()))
                .collect(Collectors.toList());
        
        // Se buscan las tarifas duplicadas para esos codigos postales con la misma prioridad
        List<Tarifa> duplicatePriorities = new ArrayList<Tarifa>();
        if(!"0".equals(_3PLPriority.trim())) {
            for(Tarifa cp : cps) {
                duplicatePriorities.addAll(tarifa_Centros.stream()
                        .filter(tar -> tar.getPrioridad().trim().equals(_3PLPriority.trim())
                                && tar.getCentroId().trim().equals(centerCheck.getCentroId().trim())
                                && tar.getCentroEmpresa().trim().equals(centerCheck.getCentroEmpresa().trim())
                                && tar.getCpIdDes().trim().equals(cp.getCpIdDes().trim())
                                && !tar.get_3PLId().trim().equals(hd3pl))
                        .collect(Collectors.toList()));
            }
        }
        
        if(duplicatePriorities != null && !duplicatePriorities.isEmpty()) {
            getCapacidadCentro();
            btPrivilegios();
            StringBuilder sb = new StringBuilder();
            duplicatePriorities.forEach(tar -> sb.append("(CP: ").append(tar.getCpIdDes()).append(" - 3PL: ").append(tar.get_3PLId()).append(") "));
            addFieldError("errors", "Prioridades duplicadas: "+_3PLPriority.trim()+" -> "+sb.toString());
            return "inicio";
        }
        
        // Se actualiza la prioridad para cada codigo postal
        for(Tarifa cp : cps) {
            cp.setTipoRed("1");
            cp.setPrioridad(_3PLPriority);
        }
        
        ResponseJSon responseJSon = null;
        
        if(cps != null && !cps.isEmpty()) {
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
        
        CapacidadBean capacPriority = new CapacidadBean();
        capacPriority.setCentro(centerCheck.getCentroId());
        capacPriority.setEmpresa(centerCheck.getCentroEmpresa());
        capacPriority.setAuditCentro(centerCheck.getCentroId());
        capacPriority.setAuditEmpresa(centerCheck.getCentroEmpresa());
        capacPriority.set_3plprioridad(_3PLPriority);
        capacPriority.set_3plid(_3plSelected.get_3PLID());
        capacPriority.setUserId(user.getUsuarioId());
        
        responseJSon = capacidadService.capacRequest(capacPriority,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//                "http://localhost:8004"
                + Constantes.ENDPOINT_CAPACIDADES_GEO + "/updatePrioridad",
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

			CapacidadBean capacidadBean = new CapacidadBean();
			String[] idCompuesto = strIdCompuesto.split(",");

			if (idCompuesto.length <= 1) {
				return "inicio";
			}
			capacidadBean.setEmpresa(idCompuesto[0]);
			capacidadBean.setCentro(idCompuesto[1].split(" ")[0]);

			ResponseJSon responseJSon = capacidadService.capacRequest(capacidadBean,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//					"http://localhost:8004"
					+ Constantes.ENDPOINT_CAPACIDADES_GEO
							+ "/getStdCen",
					getStrToken());
			List<CapacidadBean> listCapac = capacidadService.parseListResponse(responseJSon);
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

			for (CapacidadBean capacBean : listCapac) {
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
			Optional<?> opC = centros.stream().filter(c -> ((Center)c).getCentroId().equals(capacidadBean.getCentro())).findFirst();
			if(opC.isPresent()) {
			    centroSeleccionado = (Center) opC.get();
			}else {
			    addFieldError("warning", "No se encontro el centro :" + capacidadBean.getCentro());
			}
			
			List<_3PL> list3PLC = _3plService.get3PLAll(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/getAll", getStrToken());
            HashMap<String, _3PL> cache3PL = (HashMap<String, _3PL>) list3PLC.stream().collect(Collectors.toMap(_3PL::get_3PLID, Function.identity()));

            List<Hub> lsthubs = hubService.getHubAll(hubBean, 
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//                    "http://localhost:8027"
                    + Constantes.ENDPOINT_HUB, getStrToken());
            HashMap<String, Hub> cacheHub = (HashMap<String, Hub>) lsthubs.stream().collect(Collectors.toMap(Hub::getHubID, Function.identity()));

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
//			        "http://localhost:8022",
			        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),
					getStrToken());

		} else {
			listcenter = centrosService.getcenterAll(center,
//			        "http://localhost:8022",
			        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), 
			        getStrToken());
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
		lista_hubs = hubService.getHubAll(hubBean,
				getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//				"http://localhost:8027"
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

					String endPoint = 
					        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//					        "http://localhost:8027"
					        + Constantes.ENDPOINT_HUBCENTRO
							+ "/delete";
					ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint,
							authHeader);
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						addFieldError("errors", responseJSonCen.getMessage());
						System.out.println("Error....." + responseJSonCen.getMessage());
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

					String endPoint = 
					        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//					        "http://localhost:8027"
					        + Constantes.ENDPOINT_HUBCENTRO
							+ "/add";
					ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint,
							authHeader);
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						addFieldError("errors", responseJSonCen.getMessage());
						System.out.println("Error....." + responseJSonCen.getMessage());
						hubBean = new Hub();
						hubCentro3PLBean = new HubCentro3PL();
						lista_hubs = new ArrayList<>();
						getCapacidadCentro();
						return "fail";
					} else {

						try {
							addCapacidadStdHub(hubCentro3PLBean);
						} catch (Exception e) {
							endPoint = 
							        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//							        "http://localhost:8027"
							        + Constantes.ENDPOINT_HUBCENTRO
									+ "/delete";
							responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint, authHeader);
							if (responseJSonCen.getCode().compareTo("ERR") == 0) {
								addFieldError("errors", responseJSonCen.getMessage());
								System.out.println("Error....." + responseJSonCen.getMessage());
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

					String endPoint = 
					        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//					        "http://localhost:8027"
					        + Constantes.ENDPOINT_HUBCENTRO
							+ "/delete";
					ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint,
							authHeader);
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						addFieldError("errors", responseJSonCen.getMessage());
						System.out.println("Error....." + responseJSonCen.getMessage());

					} else {
						addFieldError("OK", responseJSonCen.getMessage());
						// getCapacidadCentro();
						btPrivilegios();

					}

					hubCentro3PLBean.setHubId(hdhubid);

					endPoint = 
					        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//					        "http://localhost:8027"
					        + Constantes.ENDPOINT_HUBCENTRO
							+ "/add";
					responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint, authHeader);
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						addFieldError("errors", responseJSonCen.getMessage());
						System.out.println("Error....." + responseJSonCen.getMessage());
						hubBean = new Hub();
						hubCentro3PLBean = new HubCentro3PL();
						lista_hubs = new ArrayList<>();
						return "inicio";
					} else {

						try {
							addCapacidadStdHub(hubCentro3PLBean);
						} catch (Exception e) {
							endPoint = 
							        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB)
//							        "http://localhost:8027"
							        + Constantes.ENDPOINT_HUBCENTRO
									+ "/delete";
							responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PLBean, endPoint, authHeader);
							if (responseJSonCen.getCode().compareTo("ERR") == 0) {
								addFieldError("errors", responseJSonCen.getMessage());
								System.out.println("Error....." + responseJSonCen.getMessage());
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
				CapacidadBean capacidadB = new CapacidadBean();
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
//						"http://localhost:8004"
						+ Constantes.ENDPOINT_CAPACIDADES_GEO
								+ "/getStd3PL",
						getStrToken());
				capacidadStd = capacidadService.parseResponse(responseJSon);

				if (capacidadStd.get_3plid() == null) {

					listcenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");

					Center center = listcenter.stream()
							.filter(cen -> cen.getCentroEmpresa().equals(capacidadB.getEmpresa())
									&& cen.getCentroId().equals(capacidadB.getCentro()))
							.findAny().orElse(new Center());

					capacidadB.setCap1((float) center.getCentroCapacidad());
					capacidadB.setCap2((float) center.getCentroCapacidad());
					capacidadB.setCap3((float) center.getCentroCapacidad());
					capacidadB.setCap4((float) center.getCentroCapacidad());
					capacidadB.setCap5((float) center.getCentroCapacidad());
					capacidadB.setCap6((float) center.getCentroCapacidad());
					capacidadB.setCap7((float) center.getCentroCapacidad());
					capacidadB.setUserId(getSession().getUsuarioId());

					responseJSon = capacidadService.capacRequest(capacidadB,
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
//							"http://localhost:8004"
									+ Constantes.ENDPOINT_CAPACIDADES_GEO + "/insertStd",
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
	
	public boolean isEditable(Integer listDayWeekIndex) {
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	    
        try {
            Date dateToEdit = sdf.parse(listDayWeek.get(listDayWeekIndex));
            Date today = sdf.parse(sdf.format(new Date()));
            return today.compareTo(dateToEdit) <= 0;
        } catch (ParseException e) {
            System.err.println("Error casting date to edit : " + ExceptionUtils.getRootCauseMessage(e));
        }
	    return true;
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

}
