package com.liverpool.fourpl.action;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiaResponse;
import com.liverpool.fourpl.beans.MensajeNotificacion;
import com.liverpool.fourpl.beans.MensajeNotificacionMail;
import com.liverpool.fourpl.beans.MensajeNotificacionMail.CtxMail;
import com.liverpool.fourpl.beans.MensajeNotificacionPhone;
import com.liverpool.fourpl.beans.RequestApp;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.guia.Destinatario;
import com.liverpool.fourpl.beans.guia.GuiasRuta;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UserService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.UtilidadesBeans;
import com.liverpool.fourpl.util.Utils;

@SuppressWarnings("all")
public class RecolectarAction extends BaseAction{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -6842792733614175211L;
	private String strPend;
	private String strGuiaId;
	private String strIdCompuesto;
	private String strIdComParam;
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmSS");
	
	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	private Usuario usuario;
	
	@Autowired
	private TrackingService trackingService;
	
	@Autowired
	private CentrosService centrosService;
	
	@Autowired 
	private GuiaService guiaService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	UtilService utilService;
	
	@Autowired
	UtilService service_bitacora;
	
	public String getStrPend() {
		return strPend;
	}

	public void setStrPend(String strPend) {
		this.strPend = strPend;
	}

	public String getStrGuiaId() {
		return strGuiaId;
	}

	public void setStrGuiaId(String strGuiaId) {
		this.strGuiaId = strGuiaId;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getStrIdCompuesto() {
		return strIdCompuesto;
	}

	public void setStrIdCompuesto(String strIdCompuesto) {
		this.strIdCompuesto = strIdCompuesto;
	}

	public String getStrIdComParam() {
		return strIdComParam;
	}

	public void setStrIdComParam(String strIdComParam) {
		this.strIdComParam = strIdComParam;
	}
	
	public String initRecolectar() {
		String res = "inicio";
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_CONF",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER",null);				
		
		clearFieldErrors();
		if(isValidSession()) {
			service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),"initRecolectar", getSessionCurr()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			
			List<Center> listCenter = new ArrayList<>();
			
			Center center = new Center();
			center.setCentroEmpresa(getSession().getCentroEmpresa());
							
			ResponseJSon responseJSon = centrosService.requestCenter(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/getAllTable", getStrToken());
			
			if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				
				Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
				listCenter =  (List<Center>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
				
				listCenter.forEach(centerGet -> centerGet.setIdcompuesto(centerGet.getCentroEmpresa()+","+centerGet.getCentroId()) );
								
			}
			
			httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER",listCenter);
			if(listCenter == null || listCenter.isEmpty())
				addFieldError("msg_war", "No se encontraron centros para la empresa " + getSession().getCentroEmpresa());
			
		}else {
			res = "login";
		}
		return res;
	}
	
	public String backRecolectar() {
		String res = "inicio";
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_CONF",null);			
		
		clearFieldErrors();
		if(!isValidSession()) {
			res = "login";
		}
		return res;
	}
	
	public String addScanGuiaAdd() {
		String res = "inicio";
		clearFieldErrors();
		if(isValidSession()) {
			List<String> listTmp = (List<String>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS");
			if(listTmp == null)
				listTmp = new ArrayList<String>();				
			
			if(!listTmp.isEmpty() && listTmp.contains(strGuiaId)) {
				addFieldError("msg_err","Gu\u00eda " + strGuiaId + " previamente escaneada");
			}else {
				listTmp.add(strGuiaId);
			}
			strGuiaId = new String();
			httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",listTmp);
			
		}else {
			res = "login";
		}
		return res;
	}
	
	public String deleteGuiaId() {
		String res = "inicio";
		clearFieldErrors();
		if(isValidSession()) {
			List<String> listTmp = (List<String>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS");
			if(listTmp == null)
				listTmp = new ArrayList<String>();
			
			if(listTmp.contains(strGuiaId)) {
				listTmp.remove(strGuiaId);
			}else {
				addFieldError("msg_err","Gu\u00eda " + strGuiaId + " no escaneada");
			}
			strGuiaId = new String();
			httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",listTmp);
			strIdCompuesto = strIdComParam;
		}else {
			res = "login";
		}
		return res;
	}
	
	public String confirmarRecogido() {
		String res = "inicio";
		clearFieldErrors();
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_CONF",null);
		if(isValidSession()) {
			List<String> listTmp = (List<String>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS");
			
			if(listTmp == null)
				listTmp = new ArrayList<String>();
			
			if(listTmp.size() <= 0) {
				addFieldError("msg_war","Lista de gu\u00edas vac\u00eda");
			} 
			
			String centroid = null;
			String empresaid = null;
			if(Integer.parseInt(super.getSession().getPerfilId()) != 9) {
				if(strIdCompuesto == null || strIdCompuesto.isEmpty()) {
					addFieldError("msg_err","Falta campo obligatorio");
					addFieldError("msg_center","Campo obligatorio");
					return res;
				}else {
					String[] splitCentroEmp = strIdCompuesto.split(",");
					
					if(splitCentroEmp.length <= 1) {
						addFieldError("msg_err","Centro inv\u00e1lido");
						return "inicio";
					}
					
					centroid = splitCentroEmp[1].split(" ")[0];
					empresaid = splitCentroEmp[0];
				}	
			}else {
				empresaid = getSession().getCentroEmpresa();
			}
				
			String strGuiaIdList = String.join("','", listTmp);
			strGuiaIdList = "'"+strGuiaIdList+"'";
			String srt3PLId = getSession().get_3PLId();
			
			
			GuiaEstatus guiaEstatusSet = new GuiaEstatus();
			guiaEstatusSet.setCentroID(centroid);	
			guiaEstatusSet.setCentroEmpresa(empresaid);
			guiaEstatusSet.setGuiaEstatus("'"+Constantes.ESTATUS_IMPRESA + "','" + Constantes.ESTATUS_DEVUELTA+"','" + Constantes.ESTATUS_RUTEO+"'");
			guiaEstatusSet.setGuiaID(strGuiaIdList);
			//
			guiaEstatusSet.set_3PLID(srt3PLId);
			
			ResponseJSon responseJSon = trackingService.postSimpleGuia(guiaEstatusSet, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/guiasByStatus", getStrToken());
			if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				Type listType = new TypeToken<ArrayList<GuiaEstatus>>() {}.getType();
				
				List<GuiaEstatus> listGuiaTmp = (List<GuiaEstatus>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
				boolean bError = false;
				
				for(String strGuiaId : listTmp ) {
					
					GuiaEstatus getGuiaEstatus = listGuiaTmp.stream()
								.filter(guiaId -> guiaId.get_3PLID().equals(srt3PLId) && guiaId.getGuiaID().equals(strGuiaId) )
								.findAny().orElse(null);
					
					if(getGuiaEstatus != null) {
						if( getGuiaEstatus.getGuiaEstatus().equals(Constantes.ESTATUS_IMPRESA) 
							|| getGuiaEstatus.getGuiaEstatus().equals(Constantes.ESTATUS_DEVUELTA)
							|| getGuiaEstatus.getGuiaEstatus().equals(Constantes.ESTATUS_RUTEO)) {
							
							if(getGuiaEstatus.getGuiaEstatus().equals(Constantes.ESTATUS_DEVUELTA)) {
								if( (getGuiaEstatus.getGuiaEstatusMotivo().trim().equals("MOT01") && getGuiaEstatus.getIntentos() >= 3 ) 
								  || !getGuiaEstatus.getGuiaEstatusMotivo().trim().equals("MOT01")) {
									addFieldError("msg_err","Gu\u00eda " + strGuiaId + " inv\u00e1lida\n");
									bError = true;
								}
							}
						}else {
							addFieldError("msg_err","Gu\u00eda " + strGuiaId + " inv\u00e1lida estatus actual no v\u00e1lido\n");
							bError = true;
						}
					}else {
						addFieldError("msg_err","Gu\u00eda " + strGuiaId + " inv\u00e1lida para el 3PL o centro asignado\n");
						bError = true;
					}
					
				}
				if(!bError) {
					strPend = String.valueOf(listTmp.size());
					res = "confirm";
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_CONF",listGuiaTmp);
				}
				
			}else {
				addFieldError("msg_err","Ocurrio un error al validar lista de guias");
			}
			
		}else {
			res = "login";
		}
		return res;
	}	
	
	public String authRecolectar() {
		String res = "confirm";
		clearFieldErrors();
		if(isValidSession()) {
			if( usuario == null || (usuario.getUsuarioId().isEmpty() || usuario.getUsuarioPassword().isEmpty())) {
				addFieldError("msg_err", "Capturar campos obligatorios");
				addFieldError("msg_erru", "Campo usuario obligatorio");
				addFieldError("msg_errp", "Campo constrase\u00f1a obligatorio");
			}else {
				Map<String, String> mapParam = utilService.getParametros();
				String strPerfilAuth = mapParam.get("RECOLECTA_PERFILAUTH");
				String strDominio = "https://dominio.micrositio/";
				if(mapParam.containsKey("4PL.DOMINIO.MICROSITIO")) {
					strDominio = mapParam.get("4PL.DOMINIO.MICROSITIO");
				}
				
				
				String endPointConsulta = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID";
				String endPointNotif = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_NOTIFICACIONES)+Constantes.ENDPOINT_NOTIFICACIONES + "/envio";
				
				ResponseJSon responsejso = userService.requestLogin(usuario, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_AUTH + "/confirm");
				if(responsejso.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
					Usuario usuarioGet = (Usuario) Utils.castJsonToObject(responsejso.getData(), Usuario.class);
					
					List<GuiaEstatus> listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS_CONF");	
					String strNotifSMS = utilService.getNotifSMS(usuarioGet.getCentroEmpresa(), Constantes.NOTIF_RECOLECTADA );
					boolean guiasCorrectasPerfil = true;
					
					//Solo pueden autorizar el perfil 1 admin liver o perfil 2 operador cuando pertenecen las guias a su centro
					for(GuiaEstatus guiaEstatus: listGuia) {	
						if( (isAdmin() && guiaEstatus.getCentroEmpresa().compareTo(usuarioGet.getCentroEmpresa()) == 0) ||
								(usuarioGet.getPerfilId().compareTo("02") == 0 && guiaEstatus.getCentroEmpresa().compareTo(usuarioGet.getCentroEmpresa()) == 0 
								&& guiaEstatus.getCentroID().compareTo(usuarioGet.getCentroId()) == 0)
								) {
							continue;
						}else {
							addFieldError("msg_err", "Usuario inv\u00e1lido para la gu\u00eda: " + guiaEstatus.getGuiaID() + ". ");
							guiasCorrectasPerfil = false;
						}
					}
					if(!guiasCorrectasPerfil) {
						return res;
					}
					
					for(GuiaEstatus guiaEstatus: listGuia) {
						long longEstatusId = Long.parseLong(guiaEstatus.getGuiaEstatusID()) + 1;
						guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_RECOLECTADA);
						guiaEstatus.setGuiaEstatusIDUsuario4PL(usuario.getUsuarioId());
						guiaEstatus.setGuiaEstatusIDUsuario3PL(getSession().getUsuarioId());
						guiaEstatus.setGuiaEstatusID( String.format("%02d", longEstatusId) );
						guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
						
						ResponseJSon responseJson = trackingService.postSimpleGuia(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/assign", getStrToken());
						if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {		
							//Cambio Estatus SOMS
							CambioEstatusSOMS ces = new CambioEstatusSOMS();
							ces.setId_solicitante("3PL");
							ces.setId_peticion(sdf.format(new Date()));					
							ces.setGuia(guiaEstatus.getGuiaID());
							ces.setMensajeria(utilService.getName3PL(guiaEstatus.get_3PLID(),"3PLAlias"));
							ces.setEstatus_3pl(Constantes.ESTATUS_RECOLECTADA);
							ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_RECOLECTADA, guiaEstatus.get_3PLID()));
							ces.setReferencia(utilService.getGuiaRefNew(guiaEstatus.getCentroEmpresa(),guiaEstatus.getCentroID(),
									guiaEstatus.get_3PLID(), guiaEstatus.getGuiaID() ));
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
								service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_RECOLEC, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
							}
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
									
									utilService.sendNotificaciones(sol, Constantes.NOTIF_RECOLECTADA, strNotifSMS, strDominio, endPointNotif );
								}catch (Exception e) {
									e.printStackTrace();
								}
							}
												   
						}else {
							addFieldError("msg_err", responseJson.getMessage());							
						}
					}
						
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_CONF",null);
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",null);
					addFieldError("msg_ok", listGuia.size() + " Guias recolectadas y confirmadas");	
					clearFields();
					res = "inicio";
				}else {
					addFieldError("msg_err", responsejso.getMessage());
				}
			}
		}else {
			res = "login";
		}
		return res;
	}
	
	private void clearFields() {
		strIdCompuesto = new String();
		strGuiaId = new String();
		strPend = new String();
	}
}
