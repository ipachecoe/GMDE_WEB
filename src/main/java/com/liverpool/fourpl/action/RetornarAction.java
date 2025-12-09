package com.liverpool.fourpl.action;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.Motivo;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UserService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class RetornarAction extends BaseAction{
	
	private static final long serialVersionUID = 5491977034559523764L;

	@Autowired
	private TrackingService trackingService;
	
	@Autowired 
	private CentrosService centrosService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	UtilService service_bitacora;
		
	@Autowired(required=false)
	@Qualifier("guiaEstatusSingleton")
	private GuiaEstatus guiaEstatus;
	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	private Usuario usuario;
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmSS");
	
	private String listaRetornarReutil;
	private String listaRetornarNReutil;
	private String totGuias;
	private String guiasSelected;
	private String guiasPenDia;
	private String guiasPenDiaAntes;
	private int intGuiasPenDia;
	private int intGuiasPenDiaAntes;	

	public String getTotGuias() {
		return totGuias;
	}
	public void setTotGuias(String totGuias) {
		this.totGuias = totGuias;
	}
	public GuiaEstatus getGuiaEstatus() {
		return guiaEstatus;
	}
	public void setGuiaEstatus(GuiaEstatus guiaEstatus) {
		this.guiaEstatus = guiaEstatus;
	}
	public Usuario getUsuario() {
		return usuario;
	}
	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
	public String getListaRetornarReutil() {
		return listaRetornarReutil;
	}
	public void setListaRetornarReutil(String listaRetornarReutil) {
		this.listaRetornarReutil = listaRetornarReutil;
	}
	public String getListaRetornarNReutil() {
		return listaRetornarNReutil;
	}
	public void setListaRetornarNReutil(String listaRetornarNReutil) {
		this.listaRetornarNReutil = listaRetornarNReutil;
	}
	public String getGuiasSelected() {
		return guiasSelected;
	}
	public void setGuiasSelected(String guiasSelected) {
		this.guiasSelected = guiasSelected;
	}
	public String getGuiasPenDia() {
		return guiasPenDia;
	}
	public void setGuiasPenDia(String guiasPenDia) {
		this.guiasPenDia = guiasPenDia;
	}
	public String getGuiasPenDiaAntes() {
		return guiasPenDiaAntes;
	}
	public void setGuiasPenDiaAntes(String guiasPenDiaAntes) {
		this.guiasPenDiaAntes = guiasPenDiaAntes;
	}
	
	public String initRetornar() {
		String res = "inicio";
		
		httpServletRequest.getSession().setAttribute("LISTA_GUIA_REUTIL",null);
		httpServletRequest.getSession().setAttribute("LISTA_GUIA_NOREUTIL",null);
		httpServletRequest.getSession().setAttribute("LISTA_GUIA_DEVOLVER",null);
		httpServletRequest.getSession().setAttribute("LISTA_GUIA_REUTIL_CHECK",null);
		httpServletRequest.getSession().setAttribute("LISTA_GUIA_NOREUTIL_CHECK",null);
		
		clearFieldErrors();
		if(isValidSession()) {
			searchGuias();
			
		}else {
			res = "login";
		}
		return res;
	}
	
	public void searchGuias() {
		List<GuiaEstatus> listGuia = new ArrayList<>();
		List<GuiaEstatus> listGuiaReutil = new ArrayList<>();
		List<GuiaEstatus> listGuiaNReutil = new ArrayList<>();
		totGuias = "0";
		guiasSelected = "0";			
		
		GuiaEstatus guiaEstatusSet = new GuiaEstatus();
		//Se complementa para cuando el usuario es de multi-almacen
		if(Integer.parseInt(super.getSession().getPerfilId()) != 9) {
			guiaEstatusSet.setCentroID(getSession().getCentroId());
			guiaEstatusSet.setCentroEmpresa(getSession().getCentroEmpresa());
		}else {
			guiaEstatusSet.setCentroEmpresa(getSession().getCentroEmpresa());
		}
		
//		guiaEstatusSet.setGuiaEstatus("'"+Constantes.ESTATUS_NOENTREGADA + "','" + Constantes.ESTATUS_CAMDOM
//				+ "','" + Constantes.ESTATUS_SIGDIA + "','" + Constantes.ESTATUS_ENTTIENDA+"','"+ Constantes.ESTATUS_ENTREGADA+"','"+ Constantes.ESTATUS_ENRUTA+"','"+ Constantes.ESTATUS_IMPRESA+"'");
		
		guiaEstatusSet.setGuiaEstatus("'"+Constantes.ESTATUS_NOENTREGADA + "','" + Constantes.ESTATUS_CAMDOM
				+ "','" + Constantes.ESTATUS_SIGDIA + "','" + Constantes.ESTATUS_ENTTIENDA+"' ");
		
		
		guiaEstatusSet.set_3PLID(getSession().get_3PLId());			
		
		ResponseJSon responseJSon = trackingService.postSimpleGuia(guiaEstatusSet, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/guiasAllByStatus", getStrToken());
		if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
			Type listType = new TypeToken<ArrayList<GuiaEstatus>>() {}.getType();
			listGuia = (List<GuiaEstatus>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
			//Elimina guias que no son del usuario
			listGuia.removeIf(guia -> guia.getGuiaEstatusIDUsuario3PL()!=null && guia.getGuiaEstatusIDUsuario3PL().compareTo(getSession().getUsuarioId()) != 0);	
						
			List<Motivo> listMotivos = trackingService.getListRequest(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/motivos/listaByEmp/"+getSession().getCentroEmpresa() , getStrToken());
			listMotivos.removeIf(motivo -> !motivo.getMotivoModulo().equals("MOTO"));
			
			if(listGuia.size() <= 0) {
				addFieldError("msg_war", "Sin gu\u00edas para retornar");
			}else {
				totGuias = String.valueOf(listGuia.size());
				
				for(GuiaEstatus guiaEstatus : listGuia) {
					
					Motivo motivo = listMotivos.stream().filter(mot -> mot.getMotivoId().equals(guiaEstatus.getGuiaEstatusMotivo()) ).findAny().orElse(null);

					if(motivo != null && motivo.getReutil() == 'X' && guiaEstatus.getIntentos() <= 2) {
						listGuiaReutil.add(guiaEstatus);
					}else {
						listGuiaNReutil.add(guiaEstatus);
					}
				}										
				
				httpServletRequest.getSession().setAttribute("LISTA_GUIA_REUTIL",listGuiaReutil);
				httpServletRequest.getSession().setAttribute("LISTA_GUIA_NOREUTIL",listGuiaNReutil);
			}									
			
		}
	}
	
	public String confirmaRetorno() {
		String res = "inicio";
		httpServletRequest.getSession().setAttribute("LISTA_GUIA_DEVOLVER",null);
		
		clearFieldErrors();
		if(isValidSession()) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			String strCalDay = sdf.format(Calendar.getInstance().getTime());
			
			intGuiasPenDia = 0;
			intGuiasPenDiaAntes = 0;
			
			if((listaRetornarReutil == null || listaRetornarReutil.isEmpty()) &&
					(listaRetornarNReutil == null || listaRetornarNReutil.isEmpty()) ) {
				addFieldError("msg_err", "Seleccione por lo menos una gu\u00eda para retornar");
				guiasSelected = "0";
				List<GuiaEstatus> listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_REUTIL");
				int totalGuias = 0;
				
				if(listGuia != null && !listGuia.isEmpty())
					totalGuias += listGuia.size();
				
				listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_NOREUTIL");
				if(listGuia != null && !listGuia.isEmpty())
					totalGuias += listGuia.size();
				
				totGuias = String.valueOf(totalGuias);
				return res;
			}
			int intCount = 0;
			List<GuiaEstatus> listGuiaDevolver = new ArrayList<GuiaEstatus>();
			
			if(listaRetornarReutil != null && !listaRetornarReutil.isEmpty()) {
				String[] arrGuias = listaRetornarReutil.split(",");		
				List<GuiaEstatus> listGuia = new ArrayList<GuiaEstatus>((List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_REUTIL"));
				intCount += arrGuias.length;
				
				for(String strValues: arrGuias) {
					
					String[] arrValues = strValues.split(";");
					String strGuiaId  = arrValues[0];
					String strCentro  = arrValues[1];
					String strEmpresa = arrValues[2];
					
					GuiaEstatus guiaEstatus = listGuia.stream().filter(guia -> guia.getGuiaID().equals(strGuiaId) 
							&& guia.getCentroEmpresa().equals(strEmpresa)&& guia.getCentroID().equals(strCentro)).findAny().orElse(null);					
					listGuiaDevolver.add(guiaEstatus);					
					listGuia.remove(guiaEstatus);
						
				}
				
				listGuia.forEach(guia -> {
					String strCalDayTmp = sdf.format( new Date(guia.getGuiaEstatusTS()) );
					if(strCalDayTmp.equals(strCalDay)) {
						intGuiasPenDia++;
					}else {
						intGuiasPenDiaAntes++;
					}
				});
				
			}else {
				List<GuiaEstatus> listGuia = new ArrayList<GuiaEstatus>((List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_REUTIL"));
				listGuia.forEach(guia -> {
					String strCalDayTmp = sdf.format( new Date(guia.getGuiaEstatusTS()) );
					if(strCalDayTmp.equals(strCalDay)) {
						intGuiasPenDia++;
					}else {
						intGuiasPenDiaAntes++;
					}
				});
			}
			if(listaRetornarNReutil != null && !listaRetornarNReutil.isEmpty()) {
				String[] arrGuias = listaRetornarNReutil.split(",");
				List<GuiaEstatus> listGuia = new ArrayList<GuiaEstatus>((List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_NOREUTIL"));
				intCount += arrGuias.length;
				
				for(String strValues: arrGuias) {
					String[] arrValues = strValues.split(";");
					String strGuiaId  = arrValues[0];
					String strCentro  = arrValues[1];
					String strEmpresa = arrValues[2];
					
					GuiaEstatus guiaEstatus = listGuia.stream().filter(guia -> guia.getGuiaID().equals(strGuiaId) 
							&& guia.getCentroEmpresa().equals(strEmpresa)&& guia.getCentroID().equals(strCentro)).findAny().orElse(null);					
					listGuiaDevolver.add(guiaEstatus);					
					listGuia.remove(guiaEstatus);
					
				}
				
				listGuia.forEach(guia -> {
					String strCalDayTmp = sdf.format( new Date(guia.getGuiaEstatusTS()) );
					if(strCalDayTmp.equals(strCalDay)) {
						intGuiasPenDia++;
					}else {
						intGuiasPenDiaAntes++;
					}
				});
			}else {
				List<GuiaEstatus> listGuia = new ArrayList<GuiaEstatus>((List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_NOREUTIL"));
				listGuia.forEach(guia -> {
					String strCalDayTmp = sdf.format( new Date(guia.getGuiaEstatusTS()) );
					if(strCalDayTmp.equals(strCalDay)) {
						intGuiasPenDia++;
					}else {
						intGuiasPenDiaAntes++;
					}
				});
			}
			
			guiasPenDia = String.valueOf(intGuiasPenDia);
			guiasPenDiaAntes = String.valueOf(intGuiasPenDiaAntes);
			
			httpServletRequest.getSession().setAttribute("LISTA_GUIA_DEVOLVER",listGuiaDevolver);
			guiasSelected = String.valueOf(intCount);
			
			res = "confirma";
			
		}else {
			res = "login";
		}
		return res;
	}
	
	public String authRetorno() {
		String res = "confirma";
		clearFieldErrors();
		if(isValidSession()) {
			if( usuario == null ) {
				addFieldError("msg_err", "Capturar campos obligatorios");
				if(usuario.getUsuarioId().isEmpty() )
					addFieldError("_userId", "Campo usuario obligatorio");
				if(usuario.getUsuarioPassword().isEmpty())
					addFieldError("_passId", "Campo constrase\u00f1a obligatorio");
			}else {
				List<GuiaEstatus> listGuiaDevolver = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_DEVOLVER");
				
				if(listGuiaDevolver == null || listGuiaDevolver.isEmpty()) {
					addFieldError("msg_err", "Ocurrio un error al recuperar lista de guias seleccionadas, vuelva a seleccionarlas");
					httpServletRequest.getSession().setAttribute("LISTA_GUIA_REUTIL",null);
					httpServletRequest.getSession().setAttribute("LISTA_GUIA_NOREUTIL",null);
					httpServletRequest.getSession().setAttribute("LISTA_GUIA_DEVOLVER",null);
					httpServletRequest.getSession().setAttribute("LISTA_GUIA_REUTIL_CHECK",null);
					httpServletRequest.getSession().setAttribute("LISTA_GUIA_NOREUTIL_CHECK",null);
					res = "inicio";
					searchGuias();
					return res;
				}
				
				ResponseJSon responsejso = userService.requestLogin(usuario, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_AUTH + "/confirm");
				if(responsejso.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
					Usuario usuarioGet = (Usuario) Utils.castJsonToObject(responsejso.getData(), Usuario.class);
					if(usuarioGet == null || usuarioGet.getCentroEmpresa() == null || usuarioGet.getCentroEmpresa().isEmpty()) {
						addFieldError("msg_err", "Ocurrio un error al recuperar usuario que autoriza, vuelva a ingresarlo");
						return res;
					}
					//if( (usuarioGet.getPerfilId().compareTo("01") == 0 && guiaEstatus.getCentroEmpresa().compareTo(usuarioGet.getCentroEmpresa()) == 0) ||
					//	(usuarioGet.getPerfilId().compareTo("02") == 0 && guiaEstatus.getCentroEmpresa().compareTo(usuarioGet.getCentroEmpresa()) == 0 
						//&& guiaEstatus.getCentroID().compareTo(usuarioGet.getCentroId()) == 0)  
					if( (isAdmin() && listGuiaDevolver.get(0).getCentroEmpresa().compareTo(usuarioGet.getCentroEmpresa()) == 0) ||
		                (hasPrivilege("Otros", "RETORNAR-ACTION") && listGuiaDevolver.get(0).getCentroEmpresa().compareTo(usuarioGet.getCentroEmpresa()) == 0 )
						) {
						List<Motivo> listMotivos = trackingService.getListRequest(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/motivos/listaByEmp/"+getSession().getCentroEmpresa() , getStrToken());
						for(GuiaEstatus guiaEstatus : listGuiaDevolver) {
							long longEstatusId = Long.parseLong(guiaEstatus.getGuiaEstatusID()) + 1;
							
							
							guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_DEVUELTA);
							guiaEstatus.setGuiaEstatusIDUsuario4PL(usuario.getUsuarioId());
							//guiaEstatus.setGuiaEstatusID(Constantes.ESTATUS_DEVUELTA_ID);
							guiaEstatus.setGuiaEstatusID(String.format("%02d", longEstatusId));
							guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
							
							guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_DEVUELTA);
							guiaEstatus.setGuiaEstatusID(String.format("%02d", longEstatusId));
							guiaEstatus.setIdCreacion(getSession().getUsuarioId());
																											
							ResponseJSon responseJson = trackingService.postSimpleGuia(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/assign", getStrToken());
							if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {	
								//Recupera Datos de Centro
								Center center = new Center();
								center.setCentroEmpresa(usuarioGet.getCentroEmpresa());
								center.setCentroId(usuarioGet.getCentroId());
								ResponseJSon responseJSonCen = centrosService.requestCenter(center,
										getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get", getStrToken());
								if (responseJSonCen.getCode().compareTo("OK") == 0) {
									Gson gson = new Gson();
									String jsonStr = new String();
									ObjectMapper Obj = new ObjectMapper();
									try {
										jsonStr = Obj.writeValueAsString(responseJSonCen.getData());
										center = gson.fromJson(jsonStr, Center.class);
										
									} catch (IOException e) {
										center.setCentroTipo("1");
									}
								}
								//Cambio Estatus SOMS
								CambioEstatusSOMS ces = new CambioEstatusSOMS();
								ces.setId_solicitante("3PL");
								ces.setId_peticion(sdf.format(new Date()));					
								ces.setGuia(guiaEstatus.getGuiaID());
								ces.setMensajeria(utilService.getName3PL(guiaEstatus.get_3PLID(),"3PLAlias"));
								ces.setEstatus_3pl(Constantes.ESTATUS_DEVUELTA);
								
								
								String centrosRolado= getStrEndPoint(Constantes.PARAMETER_ROLADO_CENTROS);
								String[] centrosRoladoArray=centrosRolado.split(",");
								boolean esRolado= Arrays.stream(centrosRoladoArray).anyMatch( center.getCentroId()::equals);
								
								if(esRolado) {
									ces.setEstatus_4pl(utilService.buscaEstatusOms(Constantes.ESTATUS_DEVUELTA, guiaEstatus.get_3PLID(),center.getCentroTipo()));
									if(ces.getEstatus_4pl() == null || ces.getEstatus_4pl().isEmpty()) {
										ces.setEstatus_4pl(utilService.buscaEstatusOms(Constantes.ESTATUS_DEVUELTA, guiaEstatus.get_3PLID(),"4"));
									}
							    }else {	
									ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_DEVUELTA, guiaEstatus.get_3PLID(),center.getCentroTipo()));
									if(ces.getEstatus_4pl() == null || ces.getEstatus_4pl().isEmpty()) {
										ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_DEVUELTA, guiaEstatus.get_3PLID(),"4"));
									}
								}
								
								
								ces.setReferencia(utilService.getGuiaRefNew(guiaEstatus.getCentroEmpresa(), guiaEstatus.getCentroID(), 
										guiaEstatus.get_3PLID(), guiaEstatus.getGuiaID()));
								ces.setEmpresa(guiaEstatus.getCentroEmpresa());
								
								ces.setLocacion_paq(guiaEstatus.getCentroID());
								ces.setLocacion_recoge_tda(usuarioGet.getCentroId());
								Motivo motivo = listMotivos.stream().filter(mot -> mot.getMotivoId().equals(guiaEstatus.getGuiaEstatusMotivo()) && mot.getEstatusEntLiv().equals(ces.getEstatus_4pl()))
										.findAny()
										.orElse(null);
								
								ces.setCausal(motivo != null ? motivo.getCausal():"");
								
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
									service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_RET, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
								}
								//
								
								addFieldError("msg_ok", "Guia devuelta correctamente, " +guiaEstatus.getGuiaID());	
																
							}else {
								addFieldError("msg_err", responseJson.getMessage());							
							}	
							httpServletRequest.getSession().setAttribute("LISTA_GUIA_REUTIL",null);
							httpServletRequest.getSession().setAttribute("LISTA_GUIA_NOREUTIL",null);
							httpServletRequest.getSession().setAttribute("LISTA_GUIA_DEVOLVER",null);
							httpServletRequest.getSession().setAttribute("LISTA_GUIA_REUTIL_CHECK",null);
							httpServletRequest.getSession().setAttribute("LISTA_GUIA_NOREUTIL_CHECK",null);
							res = "inicio";
							searchGuias();
						}
					}else {
						addFieldError("msg_err", "Usuario no v\u00e1lido para confirmar");
					}										
				}else {
					addFieldError("msg_err", responsejso.getMessage());
				}
			}
		}else {
			res = "login";
		}
		return res;
	}
	
	public String initBack() {
		String res = "inicio";
		clearFieldErrors();
		if(isValidSession()) {
			List<GuiaEstatus> listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_REUTIL");			
			int totalGuias = 0;
			
			if(listGuia != null && !listGuia.isEmpty())
				totalGuias += listGuia.size();
			
			listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("LISTA_GUIA_NOREUTIL");
			if(listGuia != null && !listGuia.isEmpty())
				totalGuias += listGuia.size();
			
			totGuias = String.valueOf(totalGuias);
			
			httpServletRequest.getSession().setAttribute("LISTA_GUIA_REUTIL_CHECK",listaRetornarReutil);
			httpServletRequest.getSession().setAttribute("LISTA_GUIA_NOREUTIL_CHECK",listaRetornarNReutil);
			
		}else {
			res = "login";
		}
		return res;
	}
	
}
