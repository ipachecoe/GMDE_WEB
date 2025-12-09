package com.liverpool.fourpl.action;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.service._3PLServiceImpl;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Tipo3PL;
import com.liverpool.fourpl.util.Utils;

public class _3PLAction extends BaseAction {

	private static final long serialVersionUID = 2844355763650328858L;

	
	@Autowired(required=false)
	@Qualifier("_3plSingleton")
	private _3PL _3pl;
	private List<_3PL> list_3pl;
	private List<_3PL> list_3pl_tipos;
	private Character uso;
	private boolean bt_mostrar;
	private List<Tipo3PL> listTipo;
	private boolean privAll = false;
	private boolean privCreate = false;
	private boolean privDelete = false;
	private boolean privUpdate = false;
	private boolean privReed = false;
	private String empresa;
	private String regreso;
	

	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	Usuario user_Login;
	@Autowired
	UtilService service_bitacora;
	@Autowired
	_3PLService _3PLService;	
	@Autowired
	_3PLServiceImpl _3plServiceImpl;
	
	
	public String obtenerCentros3PL() {
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(strToken != null) {
			if(!isValidSession()) {
				return "login";
			}
		} else {
			return "login";
		}
		btPrivilegios();
		llenaListas(strToken, empresa);
		
		return regreso;
	}
	
	public String init3PL() {
		clearFieldErrors();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			listTipo = listaTipos();
			btPrivilegios();
			list_3pl= new ArrayList<_3PL>();
			_3PL pl = new _3PL();
			
			if(empresa==null || empresa.equals("")) {
				empresa = getSession().getCentroEmpresa();
			}
			super.llenaListas(authHeader, empresa);
			pl.setCentroEmpresa(empresa);
			
			list_3pl_tipos = _3plServiceImpl.getAll_3pl(pl, authHeader, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL) );		
			
			for (_3PL listTipo_3pl : list_3pl_tipos) {
				for (Tipo3PL tipo_3pl : listTipo) {	
					if(String.valueOf(listTipo_3pl.get_3PLTipo()).equals(String.valueOf( tipo_3pl.getId()))) {				
						listTipo_3pl.set_3PLTipo(String.valueOf(tipo_3pl.getValue()));				
						list_3pl.add(listTipo_3pl);
					}
				}
			}
			}else {
				return "login";
			}
		if(regreso==null || regreso.isEmpty()) {
			regreso="inicio";
		}
		return regreso;
	}
	public List<Tipo3PL>listaTipos(){		
		listTipo = new ArrayList<Tipo3PL>();		
		listTipo= Tipo3PL.getTipo();	
		return listTipo;
	}
	

	/*----------------------------------obtiene 3PL de acuerdo al id seleccionado de 3plInit------------------------------------*/

	public String get_3PL() {
		clearFieldErrors();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
		
			try {
				ResponseJSon responseJSon_3pl = _3PLService.request3PL(_3pl, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/get", authHeader);

				if (responseJSon_3pl.getCode().compareTo("ERR") == 0) {
					listaTipos();
					btPrivilegios();
					uso = _3pl.get_3plInfra();
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_3PL, responseJSon_3pl.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					addFieldError("errors", responseJSon_3pl.getMessage());
					// Mensaje de error
					System.out.println("Error....." + responseJSon_3pl.getMessage());
					return "fail";
				} else {
					listaTipos();
					btPrivilegios();
					Gson gson = new Gson();
					String jsonStr = new String();
					ObjectMapper Obj = new ObjectMapper();
					try {
						jsonStr = Obj.writeValueAsString(responseJSon_3pl.getData());
						_3pl = gson.fromJson(jsonStr, _3PL.class);
						uso = _3pl.get_3plInfra();
						empresa = _3pl.getCentroEmpresa();
						bt_mostrar = true;
						
						super.llenaListas(authHeader, empresa);
					} catch (IOException e) {
						e.printStackTrace();
						addFieldError("errors", "Algo Salio Mal");
						service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_3PL, responseJSon_3pl.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
						return "fail";
					}
				}
			} catch (Exception exc) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_3PL, "Error al obener detalles de _3PL. "+exc.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			return "3pl_3pl";
		} else {

			return "login";
		}

	}
	/*-----------------------------------Agrega  3PL------------------------------------*/

	public String add_3pl() {
		clearFieldErrors();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			
			if(empresa==null || empresa.equals("")) {
				empresa = getSession().getCentroEmpresa();
			}
			super.llenaListas(authHeader, empresa);
			_3pl.setCentroEmpresa(empresa);
			listaTipos();
			btPrivilegios();
			
			if (_3pl.get_3PLID() == null || _3pl.get_3PLID().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLID", " ID Obligatorio");
				return "fail";
			}

			if (_3pl.get_3PLNombre() == null || _3pl.get_3PLNombre().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLNombre", "Nombre Obligatorio");
				return "fail";
			}

			if (_3pl.get_3PLAlias() == null || _3pl.get_3PLAlias().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLAlias", "Alias Obligatorio");
				return "fail";
			}
			if (_3pl.get_3PLRFC() == null || _3pl.get_3PLRFC().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLRFC", " RFC Obligatorio");
				return "fail";
			}

			if (_3pl.get_3PLContacto() == null || _3pl.get_3PLContacto().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLContacto", " Contacto Obligatorio");
				return "fail";
			}
			if (_3pl.get_3PLCorreo() == null || _3pl.get_3PLCorreo().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLCorreo", "Correo Obligatorio");
				return "fail";
			}

			if (_3pl.get_3PLTelefono() == null || _3pl.get_3PLTelefono().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLTelefono", " Tel\u00e9fono Obligatorio");
				return "fail";
			}

			if (_3pl.get_3PLTipo() == null || _3pl.get_3PLTipo().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLTipo", " Tipo Obligatorio");
				return "fail";
			}
			if (_3pl.get_3plInfra() == null || _3pl.get_3plInfra().equals(null)) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3plInfra", " Uso Obligatorio");
				return "fail";
			}
			if (_3pl.get_3PLCostoNE() == 0) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3plCostoNE", " Costo no entregado obligatorio");
				return "fail";
			}
			if (_3pl.get_3PLMuestra() == null || _3pl.get_3PLMuestra().equals(null)) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3plMuestra", "Valido en App Mobile obligatorio");
				return "fail";
			}
			
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			_3pl.set_3PLIDCreacion(user_Login.getUsuarioId());
		
			try {
				ResponseJSon responseJSon_3pl = _3PLService.request3PL(_3pl, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/add", authHeader);

				if (responseJSon_3pl.getCode().compareTo("ERR") == 0) {
					listaTipos();
					btPrivilegios();
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_3PL, responseJSon_3pl.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					addFieldError("errors", responseJSon_3pl.getMessage());
					// Mensaje de error
					System.out.println("Error....." + responseJSon_3pl.getMessage());
					return "fail";
				} else {
					listaTipos();
					btPrivilegios();
					addFieldError("OK", responseJSon_3pl.getMessage());
					_3pl = null;
				}
			} catch (Exception exc) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_3PL, "Error al guardar _3pl."+ exc.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			return "3pl_3pl";
		} else {

			return "login";
		}

	}

	/*-----------------------------------Actualiza el 3PL------------------------------------*/
	public String update_3pl() {
		clearFieldErrors();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			_3pl.set_3PLIDCreacion(user_Login.getUsuarioId());
			
			try {
				if(empresa==null || empresa.equals("")) {
					empresa = getSession().getCentroEmpresa();
				}
				super.llenaListas(authHeader, empresa);
				_3pl.setCentroEmpresa(empresa);
				listaTipos();
				btPrivilegios();
				
				bt_mostrar = true;
				uso = _3pl.get_3plInfra();
				
				if (_3pl.get_3PLID() == null || _3pl.get_3PLID().isEmpty()) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3PLID", " ID Obligatorio");
					return "fail";
				}

				if (_3pl.get_3PLNombre() == null || _3pl.get_3PLNombre().isEmpty()) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3PLNombre", "Nombre Obligatorio");
					return "fail";
				}

				if (_3pl.get_3PLAlias() == null || _3pl.get_3PLAlias().isEmpty()) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3PLAlias", "Alias Obligatorio");
					return "fail";
				}
				if (_3pl.get_3PLRFC() == null || _3pl.get_3PLRFC().isEmpty()) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3PLRFC", " RFC Obligatorio");
					return "fail";
				}

				if (_3pl.get_3PLContacto() == null || _3pl.get_3PLContacto().isEmpty()) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3PLContacto", " Contacto Obligatorio");
					return "fail";
				}
				if (_3pl.get_3PLCorreo() == null || _3pl.get_3PLCorreo().isEmpty()) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3PLCorreo", "Correo Obligatorio");
					return "fail";
				}

				if (_3pl.get_3PLTelefono() == null || _3pl.get_3PLTelefono().isEmpty()) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3PLTelefono", " Tel\u00e9fono Obligatorio");
					return "fail";
				}

				if (_3pl.get_3PLTipo() == null || _3pl.get_3PLTipo().isEmpty()) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3PLTipo", " Tipo Obligatorio");
					return "fail";
				}
				if (_3pl.get_3plInfra() == null || _3pl.get_3plInfra().equals(null)) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3plInfra", " Uso Obligatorio");
					return "fail";
				}
				if (_3pl.get_3PLCostoNE() == 0) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3plCostoNE", " Costo no entregado obligatorio");
					return "fail";
				}
				if (_3pl.get_3PLMuestra() == null || _3pl.get_3PLMuestra().equals(null)) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_3plMuestra", "Valido en App Mobile obligatorio");
					return "fail";
				}
				
				ResponseJSon responseJSon_3pl = _3PLService.request3PL(_3pl, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/update", authHeader);
				if (responseJSon_3pl.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_3PL, responseJSon_3pl.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					addFieldError("errors", responseJSon_3pl.getMessage());
					// Mensaje de error
					System.out.println("Error....." + responseJSon_3pl.getMessage());
					return "fail";
				} else {
					addFieldError("OK", responseJSon_3pl.getMessage());
				}

			} catch (Exception exc) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_3PL, "Error al actualizar _3pl.  "+exc.getMessage() ),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}

			bt_mostrar = true;
			return "3pl_3pl";
		} else {
			return "login";
		}

	}

	/*----------------------------------Borra 3PL-----------------------------------------*/
	public String delet_3pl() {
		clearFieldErrors();
		if (isValidSession()) {
			
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			try {
				if(empresa==null || empresa.equals("")) {
					empresa = getSession().getCentroEmpresa();
				}
				super.llenaListas(authHeader, empresa);
				
				ResponseJSon responseJSon_3pl = _3PLService.request3PL(_3pl,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/delete", authHeader);
				if (responseJSon_3pl.getCode().compareTo("ERR") == 0) {
					listaTipos();
					btPrivilegios();
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_3PL, responseJSon_3pl.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					String errX = Utils.validaErrBD(responseJSon_3pl.getMessage());
					addFieldError("errors", errX);
					// Mensaje de error
					System.out.println("Error....." + responseJSon_3pl.getMessage());
					return "fail";
				} else {
					listaTipos();					
					btPrivilegios();
					addFieldError("OK", responseJSon_3pl.getMessage());
				}

			} catch (Exception exc) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_3PL, "Error al borrar _3pl. "+exc.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			_3pl = null;
			return "3pl_3pl";
		} else {
			return "login";
		}

	}

	/*----------------------------------Regresa de _3plAc ha _3plInit----------------------------------------*/
	public String regresa_3pl() {
		clearFieldErrors();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			_3PL pl = new _3PL();
			
			if(empresa==null || empresa.equals("")) {
				empresa = getSession().getCentroEmpresa();
			}
			super.llenaListas(authHeader, empresa);
			
			pl.setCentroEmpresa(empresa);
			list_3pl=_3plServiceImpl.getAll_3pl(pl, authHeader, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));
			btPrivilegios();
			return "inicio";
		} else {

			return "login";
		}

	}

	/*----------------------------------Nuevo 3pl desde boton cpInit----------------------------------------*/
	public String nuevo_3pl() {
		clearFieldErrors();
		if (isValidSession()) {
			listaTipos();
			btPrivilegios();
			_3pl = new _3PL();
			return "3pl_3pl";
		} else {
			return "login";
		}

	}

/*---------------------------Privilegios para botones-----------------------------------------------------------------*/
	
	public void btPrivilegios() {

		//Privilegios
		Privilegios priv = null;		
		@SuppressWarnings("unchecked")
		List<Privilegios> lstp = (List<Privilegios>) httpServletRequest.getSession().getAttribute("SESION_PRIVILEGIOS");
		//ALL
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_3PL, Constantes.OPERACION_ALL);
		privAll = Utils.tienePrivilegio(lstp, priv);
		//CREATE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_3PL, Constantes.OPERACION_CREATE);
		privCreate = Utils.tienePrivilegio(lstp, priv);
		//DELETE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_3PL, Constantes.OPERACION_DELETE);
		privDelete = Utils.tienePrivilegio(lstp, priv);
		//READ
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_3PL, Constantes.OPERACION_READ);
		privReed = Utils.tienePrivilegio(lstp, priv);
		//UPDATE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_3PL, Constantes.OPERACION_UPDATE);
		privUpdate = Utils.tienePrivilegio(lstp, priv);
	}
	
	
	/*---------------------------------Get AND SET--------------------------*/

	public List<_3PL> getList_3pl() {
		return list_3pl;
	}

	public void setList_3pl(List<_3PL> list_3pl) {
		this.list_3pl = list_3pl;
	}
	public _3PL get_3pl() {
		return _3pl;
	}
	public void set_3pl(_3PL _3pl) {
		this._3pl = _3pl;
	}
	public boolean isBt_mostrar() {
		return bt_mostrar;
	}
	public void setBt_mostrar(boolean bt_mostrar) {
		this.bt_mostrar = bt_mostrar;
	}
	public Character getUso() {
		return uso;
	}
	public void setUso(Character uso) {
		this.uso = uso;
	}
	public List<Tipo3PL> getListTipo() {
		return listTipo;
	}
	public void setListTipo(List<Tipo3PL> listTipo) {
		this.listTipo = listTipo;
	}
	public boolean isPrivAll() {
		return privAll;
	}
	public void setPrivAll(boolean privAll) {
		this.privAll = privAll;
	}
	public boolean isPrivCreate() {
		return privCreate;
	}
	public void setPrivCreate(boolean privCreate) {
		this.privCreate = privCreate;
	}
	public boolean isPrivDelete() {
		return privDelete;
	}
	public void setPrivDelete(boolean privDelete) {
		this.privDelete = privDelete;
	}
	public boolean isPrivUpdate() {
		return privUpdate;
	}
	public void setPrivUpdate(boolean privUpdate) {
		this.privUpdate = privUpdate;
	}
	public boolean isPrivReed() {
		return privReed;
	}
	public void setPrivReed(boolean privReed) {
		this.privReed = privReed;
	}
	public List<_3PL> getList_3pl_tipos() {
		return list_3pl_tipos;
	}
	public void setList_3pl_tipos(List<_3PL> list_3pl_tipos) {
		this.list_3pl_tipos = list_3pl_tipos;
	}
	public String getEmpresa() {
		return empresa;
	}
	public void setEmpresa(String empresa) {
		this.empresa = empresa;
	}
	public String getRegreso() {
		return regreso;
	}
	public void setRegreso(String regreso) {
		this.regreso = regreso;
	}
	
	
}
