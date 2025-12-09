package com.liverpool.fourpl.action;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiaResponse;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UserService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class AsignarAction extends BaseAction{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 8479515815999382662L;
	private List<GuiaEstatus> listGuia;
	private List<GuiaEstatus> listGuia3PL;
	private List<_3PL> list3PL;
	private String str3PL;
	private String strUserId;
	private String strGuiaId;
	private String strGuiaPen;
	private String strDest;
	private SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmSS");
	private String strReAsig;
	
	@Autowired
	private TrackingService trackingService;
	
	@Autowired 
	private _3PLService _3plService;
	
	@Autowired 
	private UserService userService;
	
	@Autowired 
	private GuiaService guiaService;
	
	@Autowired
	private UtilService utilService;
	
	@Autowired
	UtilService service_bitacora;
	
	public String getStr3PL() {
		return str3PL;
	}

	public void setStr3PL(String str3pl) {
		str3PL = str3pl;
	}

	public String getStrUserId() {
		return strUserId;
	}

	public void setStrUserId(String strUserId) {
		this.strUserId = strUserId;
	}

	public String getStrGuiaId() {
		return strGuiaId;
	}

	public void setStrGuiaId(String strGuiaId) {
		this.strGuiaId = strGuiaId;
	}

	public String getStrGuiaPen() {
		return strGuiaPen;
	}

	public void setStrGuiaPen(String strGuiaPen) {
		this.strGuiaPen = strGuiaPen;
	}

	public String getStrDest() {
		return strDest;
	}

	public void setStrDest(String strDest) {
		this.strDest = strDest;
	}

	public String getStrReAsig() {
		return strReAsig;
	}

	public void setStrReAsig(String strReAsig) {
		this.strReAsig = strReAsig;
	}

	@SuppressWarnings("unchecked")
	public String initAsignar() {
		String res = "inicio";
		
		String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		httpServletRequest.getSession().setAttribute("SESION_LIST_3PL",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",null);
		strReAsig = "ASIG";
		clearFieldErrors();
		if(isValidSession()) {
			String empresaId = getSession().getCentroEmpresa();
			String centroId = getSession().getCentroId();
			GuiaEstatus guiaEstatusSet = new GuiaEstatus();
			guiaEstatusSet.setCentroID(centroId);
			guiaEstatusSet.setCentroEmpresa(empresaId);
			guiaEstatusSet.setGuiaEstatus("'"+Constantes.ESTATUS_CREADA+"'");
			
			List<String> listTmp = new ArrayList<>();
			List<_3PL> list3PLTmp = new ArrayList<>();
			listGuia = new ArrayList<>();
			ResponseJSon responseJSon = trackingService.postSimpleGuia(guiaEstatusSet, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/guiasByStatus", token);
			if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				Type listType = new TypeToken<ArrayList<GuiaEstatus>>() {}.getType();
				listGuia = (List<GuiaEstatus>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
				list3PL = _3plService.get3PLAll(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/getAll", token);
				
				for(GuiaEstatus guiaEstatus : listGuia) {
					if(!listTmp.contains(guiaEstatus.get_3PLID())) {
						listTmp.add(guiaEstatus.get_3PLID());
						_3PL _3pl =  list3PL.stream()
											.filter(aux-> guiaEstatus.get_3PLID().compareTo(aux.get_3PLID()) == 0)
											.findAny()
											.orElse(null);
						if(_3pl != null)
							list3PLTmp.add(_3pl);
					}
				}
			}
			httpServletRequest.getSession().setAttribute("SESION_LIST_3PL",list3PLTmp);
			List<Usuario> listUsu = new ArrayList<>();
			httpServletRequest.getSession().setAttribute("SESION_LIST_REP",listUsu);
			httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",listGuia);
		}else {
			res = "login";
		}
		return res;
	}
	
	@SuppressWarnings("unchecked")
	public String initReAsignar() {
		String res = "inicio";
		
		String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		httpServletRequest.getSession().setAttribute("SESION_LIST_3PL",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",null);
		strReAsig = "REAS";
		clearFieldErrors();
		if(isValidSession()) {
			String empresaId = getSession().getCentroEmpresa();
			String centroId = getSession().getCentroId();
			GuiaEstatus guiaEstatusSet = new GuiaEstatus();
			guiaEstatusSet.setCentroID(centroId);
			guiaEstatusSet.setCentroEmpresa(empresaId);
			guiaEstatusSet.setGuiaEstatus("'"+Constantes.ESTATUS_ASIGNADA+"'");
			
			List<String> listTmp = new ArrayList<>();
			List<_3PL> list3PLTmp = new ArrayList<>();
			listGuia = new ArrayList<>();
			ResponseJSon responseJSon = trackingService.postSimpleGuia(guiaEstatusSet, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/guiasByStatus", token);
			if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				Type listType = new TypeToken<ArrayList<GuiaEstatus>>() {}.getType();
				listGuia = (List<GuiaEstatus>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
				list3PL = _3plService.get3PLAll(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/getAll", token);
				
				for(GuiaEstatus guiaEstatus : listGuia) {
					if(!listTmp.contains(guiaEstatus.get_3PLID())) {
						listTmp.add(guiaEstatus.get_3PLID());
						_3PL _3pl =  list3PL.stream()
											.filter(aux-> guiaEstatus.get_3PLID().compareTo(aux.get_3PLID()) == 0)
											.findAny()
											.orElse(null);
						if(_3pl != null)
							list3PLTmp.add(_3pl);
					}
				}
			}
			httpServletRequest.getSession().setAttribute("SESION_LIST_3PL",list3PLTmp);
			List<Usuario> listUsu = new ArrayList<>();
			httpServletRequest.getSession().setAttribute("SESION_LIST_REP",listUsu);
			httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",listGuia);
		}else {
			res = "login";
		}
		return res;
	}
	
	public String getRepartidores() {
		
		String res = "inicio";
		clearFieldErrors();
		String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		httpServletRequest.getSession().setAttribute("SESION_LIST_REP",null);
		if(isValidSession()) {
			Usuario usuario = new Usuario();
			usuario.setCentroEmpresa(getSession().getCentroEmpresa());
			usuario.setCentroId(getSession().getCentroId());
			usuario.set_3PLId(str3PL);
			
			List<Usuario> listUsu = userService.getRepartidores(usuario, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_USU + "/getRepartidores", token);
			httpServletRequest.getSession().setAttribute("SESION_LIST_REP",listUsu);
		}else {
			res = "login";
		}
		return res;
	}
	
	public String reasignar() {
		
		String res = "inicio";
		clearFieldErrors();
		String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");		
		if(isValidSession()) {
			if( str3PL == null || str3PL.isEmpty() || strUserId == null || strUserId.isEmpty() ||
					strGuiaId == null || strGuiaId.isEmpty()) {
				addFieldError("msg_err", "Llenar todos los campos obligatorios");
				if( str3PL == null || str3PL.isEmpty())
					addFieldError("str3PL", "3PL Obligatorio");
				if( strUserId == null || strUserId.isEmpty())					
					addFieldError("strUserId", "Repartidor Obligatorio");
				if( strGuiaId == null || strGuiaId.isEmpty())
					addFieldError("strGuiaId", "Guia Id Obligatoria");
				res = "inicio";
				return res;
			}
			
			listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS");
			GuiaEstatus guiaEstatus = listGuia.stream()
					.filter(guia-> strGuiaId.compareTo(guia.getGuiaID()) == 0 && str3PL.compareTo(guia.get_3PLID()) == 0)
					.findAny()
					.orElse(null);
			if(guiaEstatus == null) {
				addFieldError("msg_err", "Gu\u00eda inv\u00e1lida");
				res = "inicio";
			}else {

				guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_ASIGNADA);
				guiaEstatus.setGuiaEstatusIDUsuario3PL(strUserId);
				//guiaEstatus.setGuiaEstatusID(Constantes.ESTATUS_ASIGNADA_ID);
				guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());

				ResponseJSon responseJson = trackingService.postSimpleGuia(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/reassign", token);
				if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {						
					addFieldError("msg_ok", responseJson.getMessage() + ", "+ guiaEstatus.getGuiaID());
					clearObj();
				}else {
					addFieldError("msg_err", responseJson.getMessage());
					res = "inicio";
				}
			}
			
		}else {
			res = "login";
		}
		return res;
	}
	
	@SuppressWarnings("unchecked")
	public String nextAsignar() {
		String res = "agregar";
		strReAsig = "ASIG";
		clearFieldErrors();
		String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS3PL",null);
		if(isValidSession()) {
			if( (str3PL == null || str3PL.isEmpty()) || (strUserId == null || strUserId.isEmpty()) ) {
				addFieldError("msg_err", "Llenar todos los campos obligatorios");
				addFieldError("str3PL", "3PL Obligatorio");
				addFieldError("strUserId", "Repartidor Obligatorio");
				res = "inicio";
				return res;
			}
			listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS");
			if(strGuiaId != null && !strGuiaId.isEmpty()) {
				
				GuiaEstatus guiaEstatus = listGuia.stream()
												.filter(guia-> strGuiaId.compareTo(guia.getGuiaID()) == 0 && str3PL.compareTo(guia.get_3PLID()) == 0)
												.findAny()
												.orElse(null);
				if(guiaEstatus == null) {
					addFieldError("msg_err", "Gu\u00eda inv\u00e1lida");
					res = "inicio";
				}else {
					
					guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_ASIGNADA);
					guiaEstatus.setGuiaEstatusIDUsuario3PL(strUserId);
					//guiaEstatus.setGuiaEstatusID(Constantes.ESTATUS_ASIGNADA_ID);
					guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
					
					ResponseJSon responseJson = trackingService.postSimpleGuia(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/assign", token);
					if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
						//Cambio Estatus SOMS
						CambioEstatusSOMS ces = new CambioEstatusSOMS();
						ces.setId_solicitante("3PL");
						ces.setId_peticion(sdf.format(new Date()));					
						ces.setGuia(guiaEstatus.getGuiaID());
						ces.setMensajeria(utilService.getName3PL(guiaEstatus.get_3PLID(),"3PLAlias"));
						ces.setEstatus_3pl(Constantes.ESTATUS_ASIGNADA);
						ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_ASIGNADA, guiaEstatus.get_3PLID()));
						ces.setReferencia(utilService.getGuiaRef(guiaEstatus.getGuiaID(), guiaEstatus.getCentroEmpresa(), 
								guiaEstatus.getCentroID(), guiaEstatus.getPl3ID()));
						ces.setEmpresa(guiaEstatus.getCentroEmpresa());
						
						try {
							ResponseJSon rJson = utilService.requestBrokerGateway(ces, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_SOMS));
							if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty() && 
									rJson.getCode().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_VALIDO_SOMS)) {
								String endPointUpdate = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + 
										"/updateEstatusSOMS";
								utilService.updateEstatusSOMS(endPointUpdate, guiaEstatus, rJson, getStrToken());
					    	}
						}catch(Exception e) {
							addFieldError("msg_war", "Error en env\u00edo a SOMS");
							service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_ASIG, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
						}
						//
						
						listGuia.removeIf(guia-> strGuiaId.compareTo(guia.getGuiaID()) == 0 && str3PL.compareTo(guia.get_3PLID()) == 0);
						httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",listGuia);
						addFieldError("msg_ok", responseJson.getMessage() + ", "+ guiaEstatus.getGuiaID());
					   
					}else {
						addFieldError("msg_err", responseJson.getMessage());
						res = "inicio";
					}
					//cuando se asigna individual se regresa al formulario inicial
					res = "inicio";
				}
			}
			listGuia3PL = listGuia.stream().filter(guia -> str3PL.compareTo(guia.get_3PLID()) == 0).collect(Collectors.toList()) ;
				
			httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS3PL",listGuia3PL);
			
			if(listGuia3PL.size() > 0) {					
				strGuiaId = listGuia3PL.get(0).getGuiaID();
				strGuiaPen = String.valueOf(listGuia3PL.size());
				GuiaRequest guiaRequest = new GuiaRequest();
				guiaRequest.setValor(strGuiaId);
				guiaRequest.setTipo("GUIA");
				ResponseJSon responseJSon = guiaService.buscaGuias(guiaRequest,token, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiasByValor");
				if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
					Type listType = new TypeToken<ArrayList<GuiaResponse>>() {}.getType();
					List<GuiaResponse> listGuiasDetails = (List<GuiaResponse>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
					
					strDest = listGuiasDetails.size() > 0 ? listGuiasDetails.get(0).getDestino():"";
				}
			}else {
				addFieldError("msg_ok", "Asignaci\u00f3n Terminada | , "+ strGuiaId);
				clearObj();
				res = "inicio";
			}
		}else {
			res = "login";
		}
		return res;
	}
	
	@SuppressWarnings("unchecked")
	public String asignarGuia() {
		String res = "agregar";
		strReAsig = "ASIG";
		clearFieldErrors();
		String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(isValidSession()) {
			listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS");
			listGuia3PL = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS3PL");
			
			GuiaEstatus guiaEstatus = listGuia3PL.stream()
												.filter(guia-> strGuiaId.compareTo(guia.getGuiaID()) == 0 && str3PL.compareTo(guia.get_3PLID()) == 0)
												.findAny()
												.orElse(null);
			if(guiaEstatus != null) {
				guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_ASIGNADA);
				guiaEstatus.setGuiaEstatusIDUsuario3PL(strUserId);
				//guiaEstatus.setGuiaEstatusID(Constantes.ESTATUS_ASIGNADA_ID);
				guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
				
				ResponseJSon responseJson = trackingService.postSimpleGuia(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/assign", token);
				if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
					//Cambio Estatus SOMS
					CambioEstatusSOMS ces = new CambioEstatusSOMS();
					ces.setId_solicitante("3PL");
					ces.setId_peticion(sdf.format(new Date()));					
					ces.setGuia(guiaEstatus.getGuiaID());
					ces.setMensajeria(utilService.getName3PL(guiaEstatus.get_3PLID(),"3PLAlias"));
					ces.setEstatus_3pl(Constantes.ESTATUS_ASIGNADA);
					ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_ASIGNADA, guiaEstatus.get_3PLID()));
					ces.setReferencia(utilService.getGuiaRef(guiaEstatus.getGuiaID(), guiaEstatus.getCentroEmpresa(), 
							guiaEstatus.getCentroID(), guiaEstatus.getPl3ID()));
					ces.setEmpresa(guiaEstatus.getCentroEmpresa());
					
					try {
						ResponseJSon rJson = utilService.requestBrokerGateway(ces, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_SOMS));
						if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty() && 
								rJson.getCode().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_VALIDO_SOMS)) {
							String endPointUpdate = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + 
									"/updateEstatusSOMS";
							utilService.updateEstatusSOMS(endPointUpdate, guiaEstatus, rJson, getStrToken());
				    	}
					}catch(Exception e) {
						addFieldError("msg_war", "Error en env\u00edo a SOMS");
						service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_ASIG, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					}
					//
					listGuia.removeIf(guia-> strGuiaId.compareTo(guia.getGuiaID()) == 0 && str3PL.compareTo(guia.get_3PLID()) == 0);
					listGuia3PL.removeIf(guia-> strGuiaId.compareTo(guia.getGuiaID()) == 0 && str3PL.compareTo(guia.get_3PLID()) == 0);
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",listGuia);										
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS3PL",listGuia3PL);
					
					if(listGuia3PL.size() > 0) {
						addFieldError("msg_ok", responseJson.getMessage() + ", "+ guiaEstatus.getGuiaID());
						strGuiaId = listGuia3PL.get(0).getGuiaID();
						strGuiaPen = String.valueOf(listGuia3PL.size());
						GuiaRequest guiaRequest = new GuiaRequest();
						guiaRequest.setValor(strGuiaId);
						guiaRequest.setTipo("GUIA");
						ResponseJSon responseJSon = guiaService.buscaGuias(guiaRequest,token, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiasByValor");
						if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
							Type listType = new TypeToken<ArrayList<GuiaResponse>>() {}.getType();
							List<GuiaResponse> listGuiasDetails = (List<GuiaResponse>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
							
							strDest = listGuiasDetails.size() > 0 ? listGuiasDetails.get(0).getDestino():"";
						}
						
					}else {
						List<_3PL> list3PLTmp = (List<_3PL>) httpServletRequest.getSession().getAttribute("SESION_LIST_3PL");
						list3PLTmp.removeIf(_3pl -> str3PL.compareTo(_3pl.get_3PLID()) == 0);
						httpServletRequest.getSession().setAttribute("SESION_LIST_3PL",list3PLTmp);
						addFieldError("msg_ok", "Asignaci\u00f3n Terminada | " + responseJson.getMessage() + ", "+ guiaEstatus.getGuiaID());
						clearObj();
						res = "inicio";
					}
				}else {
					addFieldError("msg_err", responseJson.getMessage());
					res = "inicio";
				}
			}
		}else {
			res = "login";
		}
		return res;
	}
	
	public String terminarAsig() {
		String res = "inicio";
		strReAsig = "ASIG";
		clearFieldErrors();
		if(isValidSession()) {
			addFieldError("msg_war", "Se Termin\u00f3 asignaci\u00f3n");
			clearObj();
		}else {
			res = "login";
		}
		return res;
	}
	
	private void clearObj() {
		str3PL = "";
		List<Usuario> listUsu = new ArrayList<>();
		httpServletRequest.getSession().setAttribute("SESION_LIST_REP",listUsu);
		strGuiaId = "";
	}
}
