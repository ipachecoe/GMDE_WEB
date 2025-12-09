package com.liverpool.fourpl.action;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.EntregaGuia;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiasImg;
import com.liverpool.fourpl.beans.Motivo;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class EntregarAction extends BaseAction {
	/**
	 * 
	 */
	private static final long serialVersionUID = -8518109613564660549L;

	@Autowired
	private TrackingService trackingService;
	
	@Autowired 
	private GuiaService guiaService;
	
	@Autowired
	UtilService service_bitacora;
	
	@Autowired(required=false)
	@Qualifier("entregarGuiaSingleton")
	private EntregaGuia entregaGuia;
	
	private String strIdentif;
	private String strFirma64;
	private String strImg64;
	private String strGuiaId;
	private String strEmp;
	private String strCentro;
	private String str3PL;
	private String strParentesco;
	private String strPersona;
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmSS");
	
	public EntregaGuia getEntregaGuia() {
		return entregaGuia;
	}

	public void setEntregaGuia(EntregaGuia entregaGuia) {
		this.entregaGuia = entregaGuia;
	}

	public String getStrIdentif() {
		return strIdentif;
	}

	public void setStrIdentif(String strIdentif) {
		this.strIdentif = strIdentif;
	}

	public String getStrFirma64() {
		return strFirma64;
	}

	public void setStrFirma64(String strFirma64) {
		this.strFirma64 = strFirma64;
	}

	public String getStrImg64() {
		return strImg64;
	}

	public void setStrImg64(String strImg64) {
		this.strImg64 = strImg64;
	}

	public String getStrGuiaId() {
		return strGuiaId;
	}

	public void setStrGuiaId(String strGuiaId) {
		this.strGuiaId = strGuiaId;
	}

	public String getStrParentesco() {
		return strParentesco;
	}

	public void setStrParentesco(String strParentesco) {
		this.strParentesco = strParentesco;
	}

	public String getStrPersona() {
		return strPersona;
	}

	public void setStrPersona(String strPersona) {
		this.strPersona = strPersona;
	}

	public String getStrEmp() {
		return strEmp;
	}

	public void setStrEmp(String strEmp) {
		this.strEmp = strEmp;
	}

	public String getStrCentro() {
		return strCentro;
	}

	public void setStrCentro(String strCentro) {
		this.strCentro = strCentro;
	}

	public String getStr3PL() {
		return str3PL;
	}

	public void setStr3PL(String str3pl) {
		str3PL = str3pl;
	}

	@SuppressWarnings("unchecked")
	public String initEntregar() {
		String res = "inicio";
		
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",null);
		httpServletRequest.getSession().setAttribute("SESSION_MOTIVOS",null);
		httpServletRequest.getSession().setAttribute("SESSION_MOTIVOS_MODULO",null);
		
		clearFieldErrors();
		if(isValidSession()) {
			List<GuiaEstatus> listGuia = new ArrayList<>();
			List<EntregaGuia> listGuiaEnt = new ArrayList<>();
			
//			try {
//				listGuiaEnt = (List<EntregaGuia>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
//			}catch(Exception ex) {
//				ex.getMessage();
//			}
			
			List<Motivo> listMotivos = trackingService.getListRequest(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/motivos/listaByEmp/"+getSession().getCentroEmpresa() , getStrToken());
			listMotivos.removeIf(motivo -> !motivo.getMotivoModulo().equals("MOTO"));		
			
			List<Motivo> lisMotivosFin = listMotivos.stream() 
					  .filter(distinctByKey(m -> m.getMotivoId())) 
					  .collect(Collectors.toList());
			
			httpServletRequest.getSession().setAttribute("SESSION_MOTIVOS",lisMotivosFin);
			httpServletRequest.getSession().setAttribute("SESSION_MOTIVOS_MODULO",listMotivos);
			
			//service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),"initEntregar	", getSessionCurr()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			
			GuiaEstatus guiaEstatusSet = new GuiaEstatus();
			if(Integer.parseInt(super.getSession().getPerfilId()) != 9) {
				guiaEstatusSet.setCentroID(getSession().getCentroId());
			}
			guiaEstatusSet.setCentroEmpresa(getSession().getCentroEmpresa());
			guiaEstatusSet.setGuiaEstatus("'"+Constantes.ESTATUS_RECOLECTADA+"','"+Constantes.ESTATUS_ENRUTA+"'");
			guiaEstatusSet.set_3PLID(getSession().get_3PLId());
			
			ResponseJSon responseJSon = new ResponseJSon();
//			boolean conInfo = false;
//			if(listGuiaEnt!=null && listGuiaEnt.size()>0) {
//				responseJSon.setCode(Constantes.RESPONSE_OK);
//				conInfo = true;
//			}else {
				responseJSon = trackingService.postSimpleGuia(guiaEstatusSet, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/guiasAllByStatus", getStrToken());
//			}
//			if(!conInfo) {
				if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
					Type listType = new TypeToken<ArrayList<GuiaEstatus>>() {}.getType();
					listGuia = (List<GuiaEstatus>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
				
					listGuia.removeIf(guia -> guia.getGuiaEstatusIDUsuario3PL()!=null && guia.getGuiaEstatusIDUsuario3PL().compareTo(getSession().getUsuarioId()) != 0);
					
					for(GuiaEstatus guiaEstatus : listGuia) {
						EntregaGuia entregaGuia = new EntregaGuia();
						entregaGuia.setGuiaEstatus(guiaEstatus);
						
						GuiaRequest rg = new GuiaRequest();
						rg.setValor(guiaEstatus.getGuiaID());
						rg.setEmpresa(guiaEstatus.getCentroEmpresa());
						rg.setCentro(guiaEstatus.getCentroID());
						rg.setPl3(guiaEstatus.get_3PLID());
						
						ResponseJSon responseObj = guiaService.buscaGuias(rg, getStrToken(), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID");
						if(responseObj.getCode().equals(Constantes.RESPONSE_OK)) {
							SolicitudGuia sol = (SolicitudGuia) Utils.castJsonToObjectList(responseObj.getData(), SolicitudGuia.class);
							StringBuffer sbDestino = new StringBuffer();
							sbDestino.append(sol.getHdr().getDestinatario().getCalle_cliente() + " ");
							sbDestino.append(sol.getHdr().getDestinatario().getNum_ext_cliente() != null ? sol.getHdr().getDestinatario().getNum_ext_cliente() + " " : "" );
							sbDestino.append(sol.getHdr().getDestinatario().getEdificio_cliente() != null ? sol.getHdr().getDestinatario().getEdificio_cliente() + " " : "" );
							sbDestino.append(sol.getHdr().getDestinatario().getNum_int_cliente() != null ? sol.getHdr().getDestinatario().getNum_int_cliente() + "," :"" );
							sbDestino.append(sol.getHdr().getDestinatario().getColonia_cliente() != null ? sol.getHdr().getDestinatario().getColonia_cliente() + "," :"");
							sbDestino.append(sol.getHdr().getDestinatario().getDelegacion_municipio_cliente()  != null ? sol.getHdr().getDestinatario().getDelegacion_municipio_cliente() + ",":"");
							sbDestino.append(sol.getHdr().getDestinatario().getEstado_cliente() != null ? sol.getHdr().getDestinatario().getEstado_cliente() + ",":"" );
							sbDestino.append(sol.getHdr().getDestinatario().getCp_cliente());
							entregaGuia.setStrDestino(sbDestino.toString());
							entregaGuia.setStrCliente(sol.getHdr().getDestinatario().getNombre_cliente());
							entregaGuia.setStrRef(sol.getHdr().getRemitente().getReferencia() != null ? sol.getHdr().getRemitente().getReferencia():"");
						}
						listGuiaEnt.add(entregaGuia);
					}
				}
//			}
//			if(listGuiaEnt.size() <= 0) {
//				addFieldError("msg_war", "Sin gu\u00edas para entregar");
//				httpServletRequest.getSession().setAttribute("LISTA_GUIA",null);
//			}else {
				httpServletRequest.getSession().setAttribute("LISTA_GUIA",listGuiaEnt);
//			}
		}else {
			res = "login";
		}
		return res;
	}
	
	public String initTracking() {
		String res = "inicio";
		clearFieldErrors();
		if(!isValidSession()) {
			res = "login";
		}else {
			List<EntregaGuia> listGuiaEnt = (List<EntregaGuia>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
			
			Map<String, String> mapParam = utilService.getParametros();
			
			String endPointConsulta = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID";
			String endPointNotif = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_NOTIFICACIONES)+Constantes.ENDPOINT_NOTIFICACIONES + "/envio";
			
			for(EntregaGuia entregaGuia : listGuiaEnt) {
				GuiaEstatus guiaEstatus = entregaGuia.getGuiaEstatus();
				if(guiaEstatus.get_3PLID().equals(str3PL) && guiaEstatus.getCentroEmpresa().equals(strEmp) 
					&& guiaEstatus.getCentroID().equals(strCentro) && guiaEstatus.getGuiaID().equals(strGuiaId)) {
					long longEstatusId = Long.parseLong(guiaEstatus.getGuiaEstatusID()) + 1;
					guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_ENRUTA);
					guiaEstatus.setGuiaEstatusIDUsuario3PL(getSession().getUsuarioId());
					guiaEstatus.setGuiaEstatusID( String.format("%02d", longEstatusId) );
					guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
					
					ResponseJSon responseJson = trackingService.postSimpleGuia(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/assign", getStrToken());
					if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
						//Cambio Estatus SOMS
						CambioEstatusSOMS ces = new CambioEstatusSOMS();
						ces.setId_solicitante("3PL");
						ces.setId_peticion(sdf.format(new Date()));					
						ces.setGuia(entregaGuia.getGuiaEstatus().getGuiaID());
						ces.setMensajeria(utilService.getName3PL(entregaGuia.getGuiaEstatus().get_3PLID(),"3PLAlias"));
						ces.setEstatus_3pl(Constantes.ESTATUS_RECOLECTADA);
						ces.setEstatus_4pl("VCTE");
						ces.setReferencia(entregaGuia.getStrRef());
						ces.setEmpresa(entregaGuia.getGuiaEstatus().getCentroEmpresa());
						
						try {
							ResponseJSon rJson = utilService.requestBrokerGateway(ces, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_SOMS));
							if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty() && 
									rJson.getCode().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_VALIDO_SOMS)) {
								String endPointUpdate = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + 
										"/updateEstatusSOMS";
								utilService.updateEstatusSOMS(endPointUpdate, entregaGuia.getGuiaEstatus(), rJson, getStrToken());
					    	}
						}catch(Exception e) {
							addFieldError("msg_war", "Error en env\u00edo a SOMS");
							service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_ENTR, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
						}
						trackingService.requestGeoLoc(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/moto/inicia", getStrToken(), 'A');
						
						//Recupera datos para notificaciones
						
						GuiaRequest rg = new GuiaRequest();
						rg.setValor(guiaEstatus.getGuiaID());
						rg.setEmpresa(guiaEstatus.getCentroEmpresa());
						rg.setCentro(guiaEstatus.getCentroID());
						rg.setPl3(guiaEstatus.get_3PLID());
						responseJson = guiaService.buscaGuias(rg, getStrToken(), endPointConsulta);
						if(responseJson.getCode().equals("ERR")) {
							addFieldError("errors", "Error en notificacion para guia: " + guiaEstatus.getGuiaID() + ", " + responseJson.getMessage());									
						}else {
							Gson gson = new Gson();
						    String jsonStr = new String();
						    ObjectMapper Obj = new ObjectMapper();
							Object obj = (Object) responseJson.getData();
							try {
								jsonStr = Obj.writeValueAsString(obj);
								SolicitudGuia sol = gson.fromJson(jsonStr, SolicitudGuia.class);
								
								String strNotifSMS = utilService.getNotifSMS(entregaGuia.getGuiaEstatus().getCentroEmpresa(), Constantes.NOTIF_ENRUTA);
								
								String strDominio = "https://dominio.micrositio/";
								if(mapParam.containsKey("4PL.DOMINIO.MICROSITIO")) {
									strDominio = mapParam.get("4PL.DOMINIO.MICROSITIO");
								}
								
								utilService.sendNotificaciones(sol, Constantes.NOTIF_ENRUTA, strNotifSMS, strDominio, endPointNotif );
							}catch (Exception e) {
								e.printStackTrace();
							}
						}
					}else {	
						addFieldError("msg_err", responseJson.getMessage());												
					}
					
					break;
				}				
			}
			httpServletRequest.getSession().setAttribute("LISTA_GUIA",listGuiaEnt);
		}
		return res;
	}
	
	public String backInit() {
		String res = "inicio";
		clearFieldErrors();
		if(!isValidSession()) {
			res = "login";
		}
		return res;
	}
	
	public String showDetail() {
		String res = "detail";
		clearFieldErrors();
		if(!isValidSession()) {
			res = "login";
		}else {
			httpServletRequest.getSession().setAttribute("SESSION_GUIAID",strGuiaId);
			@SuppressWarnings("unchecked")
			List<EntregaGuia> listGuiaEnt = (List<EntregaGuia>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
			for(EntregaGuia entregaGuiaTmp : listGuiaEnt) {
				GuiaEstatus guiaEstatus = entregaGuiaTmp.getGuiaEstatus();
				if(guiaEstatus.get_3PLID().equals(str3PL) && guiaEstatus.getCentroEmpresa().equals(strEmp) 
					&& guiaEstatus.getCentroID().equals(strCentro) && guiaEstatus.getGuiaID().equals(strGuiaId)) {
					this.entregaGuia = entregaGuiaTmp;
					break;
				}
			}
			httpServletRequest.getSession().setAttribute("SESSION_ENTREGAGUIA",this.entregaGuia);
		}
		return res;
	}
	
	public String entregarGuia() {
		String res = "confirm";
		clearFieldErrors();
		if(!isValidSession()) {
			res = "login";
		}else {
			this.entregaGuia = (EntregaGuia) httpServletRequest.getSession().getAttribute("SESSION_ENTREGAGUIA");			
			strGuiaId = this.entregaGuia.getGuiaEstatus().getGuiaID();	
			strCentro = this.entregaGuia.getGuiaEstatus().getCentroID();
			str3PL = this.entregaGuia.getGuiaEstatus().get_3PLID();
			strEmp = this.entregaGuia.getGuiaEstatus().getCentroEmpresa();
		}
		return res;
	}
	
	public String terminarGuia() {
		String res = "terminar";
		clearFieldErrors();
		if(!isValidSession()) {
			res = "login";
		}else {
			this.entregaGuia = (EntregaGuia) httpServletRequest.getSession().getAttribute("SESSION_ENTREGAGUIA");			
			strGuiaId = this.entregaGuia.getGuiaEstatus().getGuiaID();
			strCentro = this.entregaGuia.getGuiaEstatus().getCentroID();
			str3PL = this.entregaGuia.getGuiaEstatus().get_3PLID();
			strEmp = this.entregaGuia.getGuiaEstatus().getCentroEmpresa();
									
		}
		return res;
	}
	
	public static <T> Predicate<T> distinctByKey(
		    Function<? super T, ?> keyExtractor) {
		   
		    Map<Object, Boolean> seen = new ConcurrentHashMap<>(); 
		    return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null; 
		}

	public String entregarGuiaConfirm() {
		String res = "inicio";
		clearFieldErrors();
		if(isValidSession()) {
			this.entregaGuia = (EntregaGuia) httpServletRequest.getSession().getAttribute("SESSION_ENTREGAGUIA");
			
			service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),"entregarGuiaConfirm", entregaGuia.getGuiaEstatus().getGuiaID() + ","+getSessionCurr()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			if(strIdentif == null || strIdentif.isEmpty()) {
				addFieldError("msg_err", "Falta Identificaci\u00f3n");
				addFieldError("_strIdentif", "Campo Obigatorio");
				return "confirm";
			}
			if(strPersona == null || strPersona.isEmpty()) {
				addFieldError("msg_err", "Falta Persona que recibe");
				addFieldError("_strPersona", "Campo Obigatorio");
				return "confirm";
			}
			if(strParentesco == null || strParentesco.isEmpty()) {
				addFieldError("msg_err", "Falta Parentesco");
				addFieldError("_strParentesco", "Campo Obigatorio");
				return "confirm";
			}
			if(strFirma64.contains(Constantes.IMG_EMPTY_CANVAS)) {
				addFieldError("msg_err", "Falta Firma");
				addFieldError("sig-canvas", "Campo Obigatorio");
				return "confirm";
			}
			GuiasImg guiasImg =  new GuiasImg();
			
			guiasImg.setGuiaEstatus(Constantes.ESTATUS_ENTREGADA);
			//guiasImg.setGuiaEstatusId(Constantes.ESTATUS_ENTREGADA_ID);
			long longEstatusId = Long.parseLong(entregaGuia.getGuiaEstatus().getGuiaEstatusID()) + 1;
			guiasImg.setGuiaEstatusId( String.format("%02d", longEstatusId) );
			
			guiasImg.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
			guiasImg.setGuiaFirmaB64(strFirma64);
			guiasImg.setGuiaId(entregaGuia.getGuiaEstatus().getGuiaID());
			guiasImg.setGuiaImagenB64(strImg64 != null ? strImg64:"");
			guiasImg.setGuiaNomReci(strIdentif);
			guiasImg.setGuiaPersona(strPersona);
			guiasImg.setGuiaParentesco(strParentesco);
			
			entregaGuia.getGuiaEstatus().setGuiaEstatusMotivo("");
			
			entregaGuia.getGuiaEstatus().setGuiaEstatus(Constantes.ESTATUS_ENTREGADA);
			entregaGuia.getGuiaEstatus().setGuiaEstatusID( String.format("%02d", longEstatusId) );
			entregaGuia.getGuiaEstatus().setGuiaEstatusIDCreacion(getSession().getUsuarioId());
			
			ResponseJSon responseJson = trackingService.postSimpleGuia(entregaGuia.getGuiaEstatus(), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/assign", getStrToken());
			if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {		
				//Cambio Estatus SOMS
				CambioEstatusSOMS ces = new CambioEstatusSOMS();
				ces.setId_solicitante("3PL");
				ces.setId_peticion(sdf.format(new Date()));					
				ces.setGuia(entregaGuia.getGuiaEstatus().getGuiaID());
				ces.setMensajeria(utilService.getName3PL(entregaGuia.getGuiaEstatus().get_3PLID(),"3PLAlias"));
				ces.setEstatus_3pl(Constantes.ESTATUS_ENTREGADA);
				ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_ENTREGADA, entregaGuia.getGuiaEstatus().get_3PLID()));
				ces.setReferencia(entregaGuia.getStrRef());
				ces.setEmpresa(entregaGuia.getGuiaEstatus().getCentroEmpresa());
				
				try {
					ResponseJSon rJson = utilService.requestBrokerGateway(ces, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_SOMS));
					if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty() && 
							rJson.getCode().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_VALIDO_SOMS)) {
						String endPointUpdate = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + 
								"/updateEstatusSOMS";
						utilService.updateEstatusSOMS(endPointUpdate, entregaGuia.getGuiaEstatus(), rJson, getStrToken());
			    	}
					
				}catch(Exception e) {
					addFieldError("msg_war", "Error en env\u00edo a SOMS");
					service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_ENTR, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				}
				//
				responseJson = trackingService.requestImagen(guiasImg, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/guiasImagenes", getStrToken());				
				if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {		
					@SuppressWarnings("unchecked")
					List<EntregaGuia> listGuiaEnt = (List<EntregaGuia>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
					listGuiaEnt.removeIf(guia-> entregaGuia.getGuiaEstatus().getGuiaID().compareTo(guia.getGuiaEstatus().getGuiaID()) == 0);	
					httpServletRequest.getSession().setAttribute("LISTA_GUIA",listGuiaEnt);
					addFieldError("msg_ok", "Gu\u00eda Entregada " + entregaGuia.getGuiaEstatus().getGuiaID());
					//Termina tracking
					try {
						trackingService.requestGeoLoc(entregaGuia.getGuiaEstatus(), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/moto/termina", getStrToken(), 'T');
					}catch(Exception e) {
						e.printStackTrace();
					}
										
					if(listGuiaEnt.size() <= 0)
						addFieldError("msg_war", "Gu\u00edas Entregadas");
				}else {
					addFieldError("msg_err", responseJson.getMessage());							
				}
			}else {
				addFieldError("msg_err", responseJson.getMessage());							
			}
			
		}else {
			res = "login";
		}
		return res;
	}
	
	public String noEntregarGuiaConfirm() {
		String res = "inicio";
		clearFieldErrors();
		if(isValidSession()) {
			this.entregaGuia = (EntregaGuia) httpServletRequest.getSession().getAttribute("SESSION_ENTREGAGUIA");
			
			List<Motivo> listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("SESSION_MOTIVOS_MODULO");
			service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),"noEntregarGuiaConfirm", entregaGuia.getGuiaEstatus().getGuiaID() + ","+getSessionCurr()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA); 
			
			GuiasImg guiasImg =  new GuiasImg();
			guiasImg.setGuiaEstatus(Constantes.ESTATUS_NOENTREGADA);
			
			long longEstatusId = Long.parseLong(entregaGuia.getGuiaEstatus().getGuiaEstatusID()) + 1;
			guiasImg.setGuiaEstatusId( String.format("%02d", longEstatusId) );
			//guiasImg.setGuiaEstatusId(Constantes.ESTATUS_NOENTREGADA_ID);
			guiasImg.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
			guiasImg.setGuiaId(entregaGuia.getGuiaEstatus().getGuiaID());
			guiasImg.setGuiaImagenB64(strImg64 != null ? strImg64:"");
			guiasImg.setGuiaFirmaB64("");
			
			entregaGuia.getGuiaEstatus().setGuiaEstatus(Constantes.ESTATUS_NOENTREGADA);
			//entregaGuia.getGuiaEstatus().setGuiaEstatusID(Constantes.ESTATUS_NOENTREGADA_ID);
			entregaGuia.getGuiaEstatus().setGuiaEstatusID(String.format("%02d", longEstatusId));
			entregaGuia.getGuiaEstatus().setGuiaEstatusIDCreacion(getSession().getUsuarioId());
			entregaGuia.getGuiaEstatus().setGuiaEstatusMotivo(strIdentif);
			
			Map<String, String> mapParam = utilService.getParametros();
			
			String endPointConsulta = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID";
			String endPointNotif = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_NOTIFICACIONES)+Constantes.ENDPOINT_NOTIFICACIONES + "/envio";
			
			ResponseJSon responseJson = trackingService.postSimpleGuia(entregaGuia.getGuiaEstatus(), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/assign", getStrToken());
			if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {					
				//Cambio Estatus SOMS
				CambioEstatusSOMS ces = new CambioEstatusSOMS();
				ces.setId_solicitante("3PL");
				ces.setId_peticion(sdf.format(new Date()));					
				ces.setGuia(entregaGuia.getGuiaEstatus().getGuiaID());
				ces.setMensajeria(utilService.getName3PL(entregaGuia.getGuiaEstatus().get_3PLID(),"3PLAlias"));
				ces.setEstatus_3pl(Constantes.ESTATUS_NOENTREGADA);
				ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_NOENTREGADA, entregaGuia.getGuiaEstatus().get_3PLID()));
				ces.setReferencia(entregaGuia.getStrRef());
				ces.setEmpresa(entregaGuia.getGuiaEstatus().getCentroEmpresa());
				
				Motivo motivo = listMotivos.stream().filter(mot -> mot.getMotivoId().equals(strIdentif) && mot.getEstatusEntLiv().equals(ces.getEstatus_4pl()))
						.findAny()
						.orElse(null);
				
				ces.setCausal(motivo != null ? motivo.getCausal():"");
				try {
					ResponseJSon rJson = utilService.requestBrokerGateway(ces, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_SOMS));
					if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty() && 
							rJson.getCode().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_VALIDO_SOMS)) {
						String endPointUpdate = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + 
								"/updateEstatusSOMS";
						utilService.updateEstatusSOMS(endPointUpdate, entregaGuia.getGuiaEstatus(), rJson, getStrToken());
			    	}
				}catch(Exception e) {
					addFieldError("msg_war", "Error en env\u00edo a SOMS");
					service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_NOENTR, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				}
				//Termina tracking
				try {
					trackingService.requestGeoLoc(entregaGuia.getGuiaEstatus(), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/moto/termina", getStrToken(), 'T');
				}catch(Exception e) {
					e.printStackTrace();
				}
				//
				responseJson = trackingService.requestImagen(guiasImg, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/guiasImagenes", getStrToken());				
				if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {		
					@SuppressWarnings("unchecked")
					List<EntregaGuia> listGuiaEnt = (List<EntregaGuia>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
					listGuiaEnt.removeIf(guia-> entregaGuia.getGuiaEstatus().getGuiaID().compareTo(guia.getGuiaEstatus().getGuiaID()) == 0);	
					httpServletRequest.getSession().setAttribute("LISTA_GUIA",listGuiaEnt);
					addFieldError("msg_ok", "Gu\u00eda No Entregada " + entregaGuia.getGuiaEstatus().getGuiaID());
					if(listGuiaEnt.size() <= 0)
						addFieldError("msg_war", "Sin gu\u00edas para entregar");
					
					//Recupera datos para notificaciones
					
					GuiaRequest rg = new GuiaRequest();
					rg.setValor(entregaGuia.getGuiaEstatus().getGuiaID());
					rg.setEmpresa(entregaGuia.getGuiaEstatus().getCentroEmpresa());
					rg.setCentro(entregaGuia.getGuiaEstatus().getCentroID());
					rg.setPl3(entregaGuia.getGuiaEstatus().get_3PLID());
					responseJson = guiaService.buscaGuias(rg, getStrToken(), endPointConsulta);
					if(responseJson.getCode().equals("ERR")) {
						addFieldError("errors", "Error en notificacion para guia: " + entregaGuia.getGuiaEstatus().getGuiaID() + ", " + responseJson.getMessage());									
					}else {
						Gson gson = new Gson();
					    String jsonStr = new String();
					    ObjectMapper Obj = new ObjectMapper();
						Object obj = (Object) responseJson.getData();
						try {
							jsonStr = Obj.writeValueAsString(obj);
							SolicitudGuia sol = gson.fromJson(jsonStr, SolicitudGuia.class);
							
							List<String> listNotifSMS = utilService.getNotifSMSMotivo(entregaGuia.getGuiaEstatus().getCentroEmpresa(), strIdentif);
							
							String strDominio = "https://dominio.micrositio/";
							if(mapParam.containsKey("4PL.DOMINIO.MICROSITIO")) {
								strDominio = mapParam.get("4PL.DOMINIO.MICROSITIO");
							}
							if(listNotifSMS != null && !listNotifSMS.isEmpty())							
								utilService.sendNotificaciones(sol, listNotifSMS.get(0), listNotifSMS.get(1), strDominio, endPointNotif );
						}catch (Exception e) {
							e.printStackTrace();
						}
					}
				}else {
					addFieldError("msg_err", responseJson.getMessage());							
				}
			}else {
				addFieldError("msg_err", responseJson.getMessage());							
			}
		}
		else {
			res = "login";
		}
		return res;
	}
}
