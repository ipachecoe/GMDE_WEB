package com.liverpool.fourpl.action;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.liverpool.fourpl.beans.guia.Estatus;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiaResponse;
import com.liverpool.fourpl.beans.Motivo;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class RetornarExternaAction extends BaseAction{
	
	private String tipoBusqueda;
	private String guiaId;
	private String listaDevolver;
	private String[] statusPermitidos={Constantes.ESTATUS_CREADA,Constantes.ESTATUS_IMPRESA,Constantes.ESTATUS_RECOLECTADA,Constantes.ESTATUS_RECOLECTADA,Constantes.ESTATUS_NOENTREGADA,"NO EXITOSO",Constantes.ESTATUS_CANCELADA,Constantes.ESTATUS_ENRUTA};

	public String getTipoBusqueda() {
		return tipoBusqueda;
	}
	public void setTipoBusqueda(String tipoBusqueda) {
		this.tipoBusqueda = tipoBusqueda;
	}
	public String getGuiaId() {
		return guiaId;
	}
	public void setGuiaId(String guiaId) {
		this.guiaId = guiaId;
	}
	
	public String getListaDevolver() {
		return listaDevolver;
	}
	public void setListaDevolver(String listaDevolver) {
		this.listaDevolver = listaDevolver;
	}

	@Autowired
	private GuiaService guiaService;
	
	@Autowired 
	private _3PLService _3plService;
	
	@Autowired
	CentrosService centrosService;
	
	@Autowired
	private TrackingService trackingService;
	
	@Autowired
	UtilService service_bitacora;

	public String initRetornar() {
		
		String res = "inicio";
		
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",null);
		httpServletRequest.getSession().setAttribute("LISTA_DEVOLVER",null);
		httpServletRequest.getSession().setAttribute("LISTA_ESTATUS",null);
		httpServletRequest.getSession().setAttribute("LISTA_3PL",null);
		httpServletRequest.getSession().setAttribute("LISTA_MOTIVOS",null);
		httpServletRequest.getSession().setAttribute("LISTA_CENTROS",null);
		
		clearFieldErrors();
		if(isValidSession()) {
			Map<String, String> params = utilService.getParametros();
			String strEstatus = params.get("4PL.ESTATUS.RETORNAEXTERNA");
			
			if(strEstatus == null || strEstatus.isEmpty())
				strEstatus = "VCTE,NMEN,VMEN,MRET";
			
			httpServletRequest.getSession().setAttribute("LISTA_ESTATUS",strEstatus);
			
			List<_3PL> list3PL = _3plService.get3PLAll(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/getAll", getStrToken());
			
			List<Motivo> listMotivos = trackingService.getListRequest(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/motivos/listaByEmp/"+getSession().getCentroEmpresa() , getStrToken());
			
			List<Center> listCenter = centrosService.getcentergetAllTable(null, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),getStrToken());
			
			httpServletRequest.getSession().setAttribute("LISTA_3PL",list3PL);
			httpServletRequest.getSession().setAttribute("LISTA_MOTIVOS",listMotivos);
			httpServletRequest.getSession().setAttribute("LISTA_CENTROS",listCenter);
			
		}else {
			res = "login";
		}
		return res;
	}
	
	public String buscaGuia() {
		
		String res = "inicio";				
		
		clearFieldErrors();
		if(isValidSession()) {
			
			if(guiaId == null || guiaId.isEmpty()) {
				addFieldError("err_guiaId", "Capture campo obligatorio");
				return res;
			}
			
			List<GuiaResponse> listGuias = (List<GuiaResponse>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
			String strEstatus = (String) httpServletRequest.getSession().getAttribute("LISTA_ESTATUS");
			
			if(listGuias == null)
				listGuias = new ArrayList<GuiaResponse>();
			
			if(tipoBusqueda.equals("lp")) {
				if(listGuias.stream().filter(guia -> guia.getLp().equals(guiaId)).findAny().orElse(null) != null ) {
					addFieldError("msg_err", "LP " + guiaId + " escaneado previamente");
					httpServletRequest.getSession().setAttribute("LISTA_DEVOLVER",listaDevolver);
					return res;
				}
			}else {
				if(listGuias.stream().filter(guia -> guia.getGuiaID().equals(guiaId)).findAny().orElse(null) != null ) {
					addFieldError("msg_err", "Gu\u00eda " + guiaId + " escaneada previamente");
					httpServletRequest.getSession().setAttribute("LISTA_DEVOLVER",listaDevolver);
					return res;
				}
			}
			
			
			GuiaResponse guiaResponse = new GuiaResponse();
			
			String endPConsultaGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA;
			GuiaRequest guiaQ = new GuiaRequest();
			guiaQ.setTipo(tipoBusqueda.toUpperCase());
			guiaQ.setValor(guiaId);
			
			ResponseJSon responseObj = guiaService.buscaGuias(guiaQ, getStrToken(), endPConsultaGuia + "/getGuiasByValor");
			
			if(responseObj.getCode().equals("ERR")) {
				addFieldError("msg_war", responseObj.getMessage());
				if(tipoBusqueda.equals("lp")) {
					guiaResponse.setLp(guiaId);
					guiaResponse.setGuiaID("");
					guiaResponse.setDias("N");
				}else {
					guiaResponse.setGuiaID(guiaId);	
					guiaResponse.setLp("");
					guiaResponse.setDias("N");
				}
				guiaResponse.setEmpresa("");
				guiaResponse.setCentro("");
				guiaResponse.setPl3id("");
				listGuias.add(guiaResponse);
			}else {
				List<Object> listGuiasTmp = (List<Object>) responseObj.getData();
				
				try {
					Gson gson = new Gson();
				    String jsonStr = new String();
				    ObjectMapper Obj = new ObjectMapper();
				    
				    boolean bMulti = false;		
				    
				    List<GuiaResponse> listTmp = new ArrayList<GuiaResponse>();
			    	for (Object obj : listGuiasTmp) {
			    		jsonStr = Obj.writeValueAsString(obj);
						GuiaResponse guiaP = gson.fromJson(jsonStr, GuiaResponse.class);
						if(Arrays.asList(statusPermitidos).contains(guiaP.getEstatus())) {
							listTmp.add(guiaP);
						}else {
							addFieldError("msg_err",  guiaId + " Estado de retorno no valido");
							httpServletRequest.getSession().setAttribute("LISTA_DEVOLVER",listaDevolver);
							return res;
						}
						
					}
			    	
				    /*if(listTmp != null && listTmp.size() > 1) {
				    					    	
				    	listTmp.removeIf(guia -> guia.getEstatus3pl() != null && guia.getEstatus3pl().equals("ETOT"));
				    	
				    }*/
				    if(listTmp != null && listTmp.size() > 1)
				    	bMulti = true;
				    
				    for(GuiaResponse guiaP : listTmp) {
				    	GuiaResponse guiaTmp = listGuias.stream().filter(guia -> guia.getEmpresa().equals(guiaP.getEmpresa())
				    			&& guia.getCentro().equals(guiaP.getCentro()) && guia.getGuiaID().equals(guiaP.getGuiaID())
				    			&& guia.getPl3id().equals(guiaP.getPl3id())
				    			).findAny().orElse(null);
				    	if(guiaTmp != null)
				    		bMulti = true;
				    }
				    
				    
					for(GuiaResponse guiaP : listTmp) {
						//validacion de estatus
	  					guiaP.setDias(bMulti ? "M" : "S");
	  					
	  					if(guiaP.getDias().equals("S") && strEstatus.contains(guiaP.getEstatus3pl())) {
	  						if(listaDevolver != null && !listaDevolver.isEmpty()) {
	  							listaDevolver += ",";
	  						}else {
	  							listaDevolver = "";
	  						}
	  						listaDevolver += guiaP.getEmpresa() + ";" + guiaP.getCentro() + ";" + guiaP.getPl3id() 
	  							+ ";" + guiaP.getGuiaID() + ";" + guiaP.getLp();
	  					}
	  					
	  					listGuias.add(guiaP);
					}
		        } catch (IOException e) {
		            e.printStackTrace(); 
		        }
				
				
			}
			httpServletRequest.getSession().setAttribute("LISTA_GUIA",listGuias);
			httpServletRequest.getSession().setAttribute("LISTA_DEVOLVER",listaDevolver);
			
		}
		else {
			res = "login";
		}
		return res;
	}
	
	public String retornaGuias() {
		String res = "inicio";				
		
		clearFieldErrors();
		if(isValidSession()) {
			
			if(listaDevolver == null || listaDevolver.isEmpty()) {
				addFieldError("msg_err", "Seleccione una gu\u00eda a retornar");				
				return res;
			}
			
			List<GuiaResponse> listGuias = (List<GuiaResponse>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
			List<_3PL> list3PL = (List<_3PL>) httpServletRequest.getSession().getAttribute("LISTA_3PL");
			List<Motivo> listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("LISTA_MOTIVOS");
			List<Center> listCenter = (List<Center>) httpServletRequest.getSession().getAttribute("LISTA_CENTROS");
			
			SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmss");
			
			List<String> listSelec = Arrays.asList(listaDevolver.split(",")) ;
			
			String endPointConsulta = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID";
			
			for(String strValue : listSelec) {
				String[] strValues = strValue.split(";");
				GuiaResponse guiaResponse = listGuias.stream().filter(guia-> guia.getEmpresa().equals(strValues[0].trim()) 
						&& guia.getCentro().equals(strValues[1].trim())
						&& guia.getPl3id().equals(strValues[2].trim())
						&& guia.getGuiaID().equals(strValues[3].trim())
						).findAny().orElse(null);
				if(guiaResponse != null) {
					GuiaRequest rg = new GuiaRequest();
					rg.setValor(guiaResponse.getGuiaID());
					rg.setEmpresa(guiaResponse.getEmpresa());
					rg.setCentro(guiaResponse.getCentro());
					rg.setPl3(guiaResponse.getPl3id());
					
					ResponseJSon responseObj = guiaService.buscaGuias(rg, getStrToken(), endPointConsulta);
					if(responseObj.getCode().equals("ERR")) {
						addFieldError("msg_err", "Ocurrio un error con la guia " + guiaResponse.getGuiaID());
					}else {
						Object obj = (Object) responseObj.getData();
						try {
							Gson gson = new Gson();
						    String jsonStr = new String();
						    ObjectMapper Obj = new ObjectMapper();
							jsonStr = Obj.writeValueAsString(obj);
							SolicitudGuia sol = gson.fromJson(jsonStr, SolicitudGuia.class);
							
							List<Estatus> listEstatus = new ArrayList<Estatus>(sol.getLstest()) ;
							Estatus estatusGuia = listEstatus.get( listEstatus.size() - 1);
							
							//Valida si es interno o externa la guia
							_3PL _3pl = list3PL.stream().filter( pl3 -> pl3.get_3PLID().equals(sol.getPl3().getId())).findAny().orElse(null);
							if(_3pl != null) {
								GuiaEstatus guiaEstatus = new GuiaEstatus();
								long longEstatusId = Long.parseLong(estatusGuia.getGuiaEstatusID()) + 1;
								
								guiaEstatus.setGuiaID(guiaResponse.getGuiaID());
								guiaEstatus.setCentroID(guiaResponse.getCentro());;
								guiaEstatus.setCentroEmpresa(guiaResponse.getEmpresa());;
								guiaEstatus.set_3PLID(guiaResponse.getPl3id());;
								guiaEstatus.setPl3ID(guiaResponse.getPl3id());
								guiaEstatus.setGuiaEstatusMotivo(estatusGuia.getGuiaMotivo() != null ? estatusGuia.getGuiaMotivo() : "");
								
								guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_DEVUELTA);
								guiaEstatus.setGuiaEstatusIDUsuario4PL(getSession().getUsuarioId());								
								guiaEstatus.setGuiaEstatusID(String.format("%02d", longEstatusId));
								guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());								
								guiaEstatus.setEstatus(Constantes.ESTATUS_DEVUELTA);
								guiaEstatus.setEstatusID(String.format("%02d", longEstatusId));
								guiaEstatus.setIdCreacion(getSession().getUsuarioId());
								
								ResponseJSon responseJson = trackingService.postSimpleGuia(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/assign", getStrToken());
								if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {	
									Center center = listCenter.stream().filter(cen -> cen.getCentroEmpresa().equals(guiaResponse.getEmpresa())
											&& cen.getCentroId().equals(guiaResponse.getCentro())
											).findAny().orElse(null);
									if(center == null) {
										center = new Center();
										center.setCentroTipo("1");
									}
									
									//- Cambio Estatus SOMS
									CambioEstatusSOMS ces = new CambioEstatusSOMS();
									ces.setId_solicitante("3PL");
									ces.setId_peticion(sdf.format(new Date()));					
									ces.setGuia(guiaEstatus.getGuiaID());
									ces.setMensajeria( _3pl.get_3PLAlias() );
									ces.setEstatus_3pl(Constantes.ESTATUS_DEVUELTA);
									
									
//									ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_DEVUELTA, guiaEstatus.get_3PLID(),center.getCentroTipo()));
//									if(ces.getEstatus_4pl() == null || ces.getEstatus_4pl().isEmpty()) {
//										ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_DEVUELTA, guiaEstatus.get_3PLID(),"4"));
//									}
									ces.setEstatus_4pl("RETURNED");
									
									
									
									ces.setReferencia(utilService.getGuiaRefNew(guiaEstatus.getCentroEmpresa(), guiaEstatus.getCentroID(), 
											guiaEstatus.get_3PLID(), guiaEstatus.getGuiaID()));
									ces.setLocacion_paq(guiaEstatus.getCentroID());
									ces.setLocacion_recoge_tda(getSession().getCentroId());
									ces.setEmpresa(guiaEstatus.getCentroEmpresa());
																		
									if(_3pl.get_3plInfra().equals("I") && guiaEstatus.getGuiaEstatusMotivo() != null && !guiaEstatus.getGuiaEstatusMotivo().isEmpty()) {
										Motivo motivo = listMotivos.stream().filter(mot -> mot.getMotivoId().equals(guiaEstatus.getGuiaEstatusMotivo()) && mot.getEstatusEntLiv().equals(ces.getEstatus_4pl()))
												.findAny()
												.orElse(null);
										
										ces.setCausal(motivo != null ? motivo.getCausal():"");
									}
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
									
									addFieldError("msg_ok", "Guia devuelta correctamente, " +guiaEstatus.getGuiaID());
									
									listGuias.remove(guiaResponse);
									
								}else {
									addFieldError("msg_err", responseJson.getMessage());
								}
							}
							
							
						}catch (JsonProcessingException e) {
							e.printStackTrace();
						}
					}
					
				}
			}
			
			httpServletRequest.getSession().setAttribute("LISTA_GUIA",listGuias);
			 
		}else {
			res = "login";
		}
		return res;
	}

}
