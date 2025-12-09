package com.liverpool.fourpl.action;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.UsuarioPass;
import com.liverpool.fourpl.beans.Version;
import com.liverpool.fourpl.cache.parametro.service.ParametroCache;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UserService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class LoginAction extends BaseAction {


	private static final long serialVersionUID = 1659447717092551183L;
	
	private static final String MKP_HOME_PAGE = "/mkp/jsp/home.jsp";
	
	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	private Usuario usuario;
	private boolean  contraNueva = false;
	@Autowired(required=false)
	@Qualifier("usuarioPassSingleton")
	private UsuarioPass userPass;
	
	@Autowired
	UserService userService ;
	
	@Autowired
	UtilService service_bitacora;
	
	@Autowired
	UtilService utilService;
	
	@Autowired
	TrackingService trackingService;
	
	@Autowired
	private ParametroCache params;
	
	private String strLat, strLng;
	
	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
	
	public boolean isContraNueva() {
		return contraNueva;
	}

	public void setContraNueva(boolean contraNueva) {
		this.contraNueva = contraNueva;
	}

	public UsuarioPass getUserPass() {
		return userPass;
	}

	public void setUserPass(UsuarioPass userPass) {
		this.userPass = userPass;
	}
	
	public String version() {
		clearFieldErrors();
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(strToken != null) {
			if(!isValidSession()) {
				return "login";
			}
		} else {
			return "login";
		}
		try {
			String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_USU + "/versiones";
			List<Version> lstV = utilService.getVersiones(endPoint);
			httpServletRequest.getSession().setAttribute("SESION_VERSIONES", lstV);
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return "version";
	}

	public String init() {
		clearFieldErrors();
		usuario = new Usuario();
		return "loginindex";
	}
	
	public String loginIndex() {
		clearFieldErrors();
		
		usuario = new Usuario();
		if(!isValidSessionInit()) {
			return "login";
		}
		
		usuario = getSession();
		if(params.get(Constantes.ID_EMPRESA_MKPL).equals(usuario.getCentroEmpresa())) {
		    setNavigation(null);
		    setCurrentJspPage(MKP_HOME_PAGE);
		    return "mkp-success";
		}
		return "success";
	}

	public String validarUsuario(){
		clearFieldErrors();
		
		String result = "success";
		try {
		    if(getSession() != null) {
	            if(params.get(Constantes.ID_EMPRESA_MKPL).equals(getSession().getCentroEmpresa())) {
	                setCurrentJspPage(MKP_HOME_PAGE);
	                result = "mkp-success";
	            }
	            
	            if(isValidSessionInit()) {
	                return result;
	            }
		    }
		    
			if(usuario.getUsuarioId() == null || usuario.getUsuarioId().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_usuario", "Usuario Obligatorio");
				return "login";
			}
			
			if(usuario.getUsuarioPassword() == null || usuario.getUsuarioPassword().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_contrasena", "Contrase\u00f1a Obligatoria");
				return "login";
			}
			
			ResponseJSon responsejso = userService.requestLogin(usuario, 
			        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)
//			        "http://localhost:8005"
			        +Constantes.ENDPOINT_AUTH
			        + "/login");
			 if(responsejso.getMessage().startsWith("90")){
				contraNueva = true;
				addFieldError("errors", "Contrase\u00f1a por defecto, se solicita cambio inmediato");
				return "login";
			}else if (responsejso.getCode().compareTo("ERR") == 0) {
				
				addFieldError("errors", responsejso.getMessage());
				return "login";
			}
			else {
				Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").create();
			    String jsonStr = new String();
			    ObjectMapper Obj = new ObjectMapper();
			    Usuario usu = new Usuario();
			    try { 
		            jsonStr = Obj.writeValueAsString(responsejso.getData()); 
		            usu = gson.fromJson(jsonStr, Usuario.class); 
		        	contraNueva = true;
		        } catch (IOException e) { 
		            e.printStackTrace(); 
		        }
			    
			    params.refresh();
			    
			    String token = responsejso.getToken();
			    
			    if(params.get(Constantes.ID_EMPRESA_MKPL).equals(usu.getCentroEmpresa())) {
			        setNavigation(null);
			        setSession(usu, token,usuario.getUsuarioPassword());
			        setSessionDataForMKP(usu, token);
			        setCurrentJspPage(MKP_HOME_PAGE);
			        result = "mkp-success";
			    }else {
			        
			        setSession(usu, token,usuario.getUsuarioPassword());
	                
	                //sesion key google
	                String keyGoogle = getStrEndPoint(Constantes.PARAMETER_KEY_GOOGLE);
	                String endpointGoogle = getStrEndPoint(Constantes.PARAMETER_URL_GOOGLE);
	                String endpointRoads = getStrEndPoint(Constantes.PARAMETER_URL_ROADS);
	                httpServletRequest.getSession(false).setAttribute("SESION_KEY_GOOGLE", keyGoogle);
	                httpServletRequest.getSession(false).setAttribute("SESION_URL_GOOGLE", endpointGoogle);
	                httpServletRequest.getSession(false).setAttribute("SESION_URL_ROADS", endpointRoads);
	                
	                //combos de empresas y demas
	                this.llenaListas(token, getSession().getCentroEmpresa());
			    }
			    
			    service_bitacora.guardarBitacora(Utils.newBitacora(usuario.getUsuarioId(),"Login", getSessionCurr()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			    return result;
			}
		}catch(Exception ex) {
		    ex.printStackTrace();
		    addFieldError("errors", "Error login : " + ExceptionUtils.getRootCauseMessage(ex));
			return "login";
		}
	}
	
	public String closeSession() {
		try {
			try {
			    if(getSession() != null) {
			        service_bitacora.guardarBitacora(
	                        Utils.newBitacora(
	                                getSession().getUsuarioId(),
	                                "KillLogin", 
	                                getSessionCurr()),
	                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA
	                        );
			        killSession();
			    }
			}catch(Exception e) {
				e.printStackTrace();
			}	
			usuario = null;
		}catch(Exception e) {
			e.printStackTrace();
		}
		return "login";
	}
	
	public String changePassword(){	
		
		if(userPass.getPasswordNew() == null || userPass.getPasswordNew().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_passwordNueva", "Contrase\u00f1a Obligatoria");
			contraNueva = true;
			return "login";
		}				
		try {		
				userPass.setPasswordCur(usuario.getUsuarioPassword());
				userPass.setUsuarioId(usuario.getUsuarioId());
			ResponseJSon responsejsopass = userService.requeschangePassword(userPass, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_AUTH + "/changePassword");

			if (responsejsopass.getCode().compareTo("ERR") == 0) {
				addFieldError("errors", responsejsopass.getMessage());
				contraNueva = true;
				return "login";				
			}else {
				usuario.setUsuarioId((userPass.getUsuarioId()));
				usuario.setUsuarioPassword(userPass.getPasswordNew());
				validarUsuario();
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		if(params.get(Constantes.ID_EMPRESA_MKPL).equals(getSession().getCentroEmpresa())) {
		    setCurrentJspPage("/mkp/jsp/home.jsp");
		    return "mkp-success";
		}
		return "success";		
		
	}	
	
	public void setGeoLoc() {
		List<String> listInput = new ArrayList<String>();
		listInput.add(getSession().getUsuarioId());
		listInput.add(strLat);
		listInput.add(strLng);
		
		trackingService.requestGeoLoc(listInput, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/moto/geoloc", getStrToken(), 'U');
	}
	
	
}