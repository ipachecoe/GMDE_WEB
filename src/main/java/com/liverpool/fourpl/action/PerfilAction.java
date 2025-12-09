package com.liverpool.fourpl.action;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.liverpool.fourpl.beans.Perfil;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.service.PerfilService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class PerfilAction  extends BaseAction {
	  
	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	Usuario user_Login;
	@Autowired
	UtilService service_bitacora;
	
	private static final long serialVersionUID = -2618310107174394771L;
	@Autowired
	PerfilService perfilService;
	private List<Perfil> listPerfil;
	 
	public String initPerfiles() {		
		perfilGetAll();
		return "inicio";
	}
	
	public String perfilGetAll() {
		clearFieldErrors();
		if (isValidSession()) {
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			 try {
				 String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");		
					listPerfil = perfilService.getPerfilAll(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PERFIL)+ Constantes.ENDPOINT_PERFIL + "/getAll", token);
					 
					 if(listPerfil!= null) {
//						 addFieldError("OK", "Ok");	
					service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_PERFILES, "Error en lista perfil"),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);

					 }else {			 
						 addFieldError("errors", "Error");
					}		
			} catch (Exception e) {
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_PERFILES, "Error en lista perfil"),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			}
		
		 return "perfiles";
		}else {
			return "login";
		}
	}

	public List<Perfil> getListPerfil() {
		return listPerfil;
	}

	public void setListPerfil(List<Perfil> listPerfil) {
		this.listPerfil = listPerfil;
	}

	
	
}
