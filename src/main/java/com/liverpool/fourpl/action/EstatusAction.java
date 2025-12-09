package com.liverpool.fourpl.action;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.liverpool.fourpl.beans.Color;
import com.liverpool.fourpl.beans.Estatus;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.EstatusService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.NotificaEstatusSistem;
import com.liverpool.fourpl.util.TipoCentroEstatus;
import com.liverpool.fourpl.util.Utils;

public class EstatusAction extends BaseAction {

	private static final long serialVersionUID = 9221025601472482402L;

	@Autowired(required=false)
	@Qualifier("estatusSingleton")
	private Estatus estatus;
	private List<Estatus> listEstatsus;
	 private List<_3PL>list_3PL;
	private boolean bt_mostrar;
	private boolean privAll = false;
	private boolean privCreate = false;
	private boolean privDelete = false;
	private boolean privUpdate = false;
	private boolean privReed = false;
	private boolean envio;
//	private boolean estatuPushATG; // Se comenta para liberacion etf de tipo de doc
	private boolean warning;
	private List<TipoCentroEstatus> listTipo;
	private List<NotificaEstatusSistem> listEstatusNotificaSis;
	private List<Color> listColores;
	
	private String empresa;
	
	@Autowired
	EstatusService estatusService;
	@Autowired
	UtilService service_bitacora;
	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	Usuario user_Login;
	@Autowired
	_3PLService _3plService;

	
	public String initEstatus() {
		clearFieldErrors();
		if (isValidSession()) {
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

			try {
				Estatus est = new Estatus();
				if(empresa==null || empresa.isEmpty()) {
					empresa = getSession().getCentroEmpresa();
				}
				est.setEmpresa(empresa);
				listEstatsus = estatusService.getAllestatusList(est,  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)+Constantes.ENDPOINT_ESTATUS , authHeader);
				this.llenaListas(authHeader, empresa);
				btPrivilegios();				
			} catch (Exception e) {
				// TODO: handle exception
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_ESTATUS, "Error al obtener los Estatus. " + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			}
			
			listColores = new  ArrayList<>();
			Color color= new Color("BLUE","BLUE");
			listColores.add(color);
			
		}else {
			return "login";
		}	
		
		return "inicio";
	}


	/*---------------------------------------Obtine el estatus selceccionado ---------------------------------------------------------*/
	public String estatusGet() {
		clearFieldErrors();
		if (isValidSession()) {
			Estatus est = new Estatus();
			if(empresa==null || empresa.isEmpty()) {
				empresa = getSession().getCentroEmpresa();
			}
			est.setEmpresa(empresa);
			
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			this.llenaListas(authHeader, empresa);
			listaTipos();
			listEstatusNotificaSis();
			listaColores();
			String estatusNombre = estatus.getNombre();
			//
			
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			try {
				ResponseJSon responseJSonCen = estatusService.requesEstatus(estatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)+Constantes.ENDPOINT_ESTATUS + "/get", authHeader);
				if (responseJSonCen.getCode().compareTo("ERR") == 0) {

					addFieldError("errors", responseJSonCen.getMessage());
					service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_ESTATUS, responseJSonCen.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					btPrivilegios();
					
					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					return "fail";
				} else {
					btPrivilegios();
					Gson gson = new Gson();
					String jsonStr = new String();
					ObjectMapper Obj = new ObjectMapper();
					try {
						jsonStr = Obj.writeValueAsString(responseJSonCen.getData());
						estatus = gson.fromJson(jsonStr, Estatus.class);
						estatus.setNombre(estatusNombre);
						empresa = estatus.getEmpresa();
						bt_mostrar = true;
					} catch (Exception e) {
						e.printStackTrace();
						listEstatsus = estatusService.getAllestatusList(est,  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)+Constantes.ENDPOINT_ESTATUS , authHeader);

						if(listEstatsus == null || listEstatsus.isEmpty()) {
							listEstatsus = new ArrayList<Estatus>();
							addFieldError("err_3plid", " 3PL Sin Registros");
							  
						}
						service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_ESTATUS, e.getMessage()),
								getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
						return "fail";
					}

				}

			} catch (Exception e) {
				e.printStackTrace();
		
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_ESTATUS, "Error al obtener detalle Estatus. " + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}

			return "estatusAC";
		} else {
			return "login";
		}
	}

	/*---------------------------------------Add Estatsus---------------------------------------------------------*/

	public String estatusAdd() {
		clearFieldErrors();
		if (isValidSession()) {
			bt_mostrar = false;
			
			if(empresa==null || empresa.isEmpty()) {
				empresa=this.getSession().getCentroEmpresa();
			}
			estatus.setEmpresa(empresa);
			_3PL pl = new _3PL();
			pl.setCentroEmpresa(empresa);
			
			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			this.llenaListas(strToken, empresa);
			listaTipos();
			listEstatusNotificaSis();
			listaColores();
			
			if (estatus.get_3plid() == null || estatus.get_3plid().isEmpty()) {
				btPrivilegios();
				list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
				if(list_3PL == null || list_3PL.isEmpty()) {
					list_3PL = new ArrayList<_3PL>();
					addFieldError("err_3plid", " 3PL Sin Registros");
				}
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3plid", " 3PL Obligatorio");
				
				return "fail";
			}
			if (estatus.getEstatusEnt3PL() == null || estatus.getEstatusEnt3PL().isEmpty()) {
				btPrivilegios();
				  list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
					if(list_3PL == null || list_3PL.isEmpty()) {
						      list_3PL = new ArrayList<_3PL>();
							  addFieldError("err_3plid", " 3PL Sin Registros");
						  }
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_estatusEnt3PL", "Estatus 3PL Obligatorio");		
				return "fail";
			}
			if (estatus.getEstatusEntLiv() == null || estatus.getEstatusEntLiv().isEmpty()) {
						btPrivilegios();
						list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
			if(list_3PL == null || list_3PL.isEmpty()) {
				      list_3PL = new ArrayList<_3PL>();
					  addFieldError("err_3plid", " 3PL Sin Registros");
			 }
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_estatusEntLiv", "Estatus Obligatorio");		
				return "fail";
			}
			if(estatus.getTipoCentro() == null || estatus.getTipoCentro().isEmpty() ) {
				btPrivilegios();
				list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
				if(list_3PL == null || list_3PL.isEmpty()) {
					      list_3PL = new ArrayList<_3PL>();
						  addFieldError("err_3plid", " 3PL Sin Registros");
				 }
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_tipoCentro", "Tipo de Centro Obligatorio");		
				return "fail";
			}
			
			// Se comenta para liberacion etf de tipo de doc
//			if(estatus.getEstatusNotificaSistem() == null || estatus.getEstatusNotificaSistem().isEmpty() ) {
//				btPrivilegios();
//				list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
//				if(list_3PL == null || list_3PL.isEmpty()) {
//					      list_3PL = new ArrayList<_3PL>();
//						  addFieldError("err_3plid", " 3PL Sin Registros");
//				 }
//				addFieldError("errors", "Capture campos obligatorios");
//				addFieldError("err_EstatusNotificaSis", "Campo Obligatorio Notifica Estatus");		
//				return "fail";
//			}
			
			//
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			estatus.setEstatusEntIdCreacion(user_Login.getUsuarioId());
			if(this.isWarning()) {
				estatus.setEstatusEntWarning("1");
			}else {
				estatus.setEstatusEntWarning("0");
			}
			if(this.isEnvio()) {
				estatus.setEstatusEntEnvio("1");
			}else {
				estatus.setEstatusEntEnvio("0");
			}
			// Se comenta para liberacion etf de tipo de doc
//			if(this.isEstatuPushATG()) {
//				estatus.setEstatusPushATG("1");
//			}else {
//				estatus.setEstatusPushATG("0");
//			}
			try {
//				String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
				ResponseJSon responseJSonCen = estatusService.requesEstatus(estatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)+Constantes.ENDPOINT_ESTATUS + "/add", strToken);

				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					btPrivilegios();
					  list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
				if(list_3PL == null || list_3PL.isEmpty()) {
					      list_3PL = new ArrayList<_3PL>();
						  addFieldError("err_3plid", " 3PL Sin Registros");
						  
				  }
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_ESTATUS, responseJSonCen.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					addFieldError("errors", responseJSonCen.getMessage());
					return "estatusAC";
				} else {
					btPrivilegios(); 
			       list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
				if(list_3PL == null || list_3PL.isEmpty()) {
					      list_3PL = new ArrayList<_3PL>();
						  addFieldError("err_3plid", " 3PL Sin Registros");
						  
					  }
					addFieldError("OK", responseJSonCen.getMessage());
				}

			} catch (Exception e) {
				  		list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
				if(list_3PL == null || list_3PL.isEmpty()) {
				      list_3PL = new ArrayList<_3PL>();
					  addFieldError("err_3plid", " 3PL Sin Registros");
				  
			  }
				addFieldError("errors", e.getMessage());
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_ESTATUS, "Error al crear estatus"+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "estatusAC";
			}
			//estatus = new Estatus();
			return "estatusAC";
		} else {

			return "login";
		}
	}
	/*-----------------------Elimina los estatus--------------------------------------*/

	public String estatusDelet() {
		bt_mostrar = true;
		clearFieldErrors();
		
		if (isValidSession()) {
			if(empresa==null || empresa.isEmpty()) {
				empresa=this.getSession().getCentroEmpresa();
			}
			_3PL pl = new _3PL();
			pl.setCentroEmpresa(empresa);
			
			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			if (estatus.get_3plid() == null || estatus.get_3plid().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3plid", " ID Obligatorio");
				btPrivilegios();
				list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
			if(list_3PL == null || list_3PL.isEmpty()) {
				      list_3PL = new ArrayList<_3PL>();
					  addFieldError("err_3plid", " 3PL Sin Registros");
				  
			  }
				 bt_mostrar = true;
				return "fail";
			}
			if (estatus.getEstatusEnt3PL() == null || estatus.getEstatusEnt3PL().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_estatusEnt3PL", "Estatus 3PL Obligatorio");
				btPrivilegios();
				list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
		   if(list_3PL == null || list_3PL.isEmpty()) {
				      list_3PL = new ArrayList<_3PL>();
					  addFieldError("err_3plid", " 3PL Sin Registros");
				  
			  }
				bt_mostrar = true;
				return "fail";
			}
			
			this.llenaListas(strToken, empresa);
			listaTipos();
			listEstatusNotificaSis();
			listaColores();
			//
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			try {
				String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

				ResponseJSon responseJSonCen = estatusService.requesEstatus(estatus,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)+Constantes.ENDPOINT_ESTATUS + "/delete", authHeader);

				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					btPrivilegios();
					addFieldError("errors", responseJSonCen.getMessage());
					service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_ESTATUS, responseJSonCen.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					bt_mostrar = true;
					list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
			    if(list_3PL == null || list_3PL.isEmpty()) {
					      list_3PL = new ArrayList<_3PL>();
						  addFieldError("err_3plid", " 3PL Sin Registros");
				  }
					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					return "fail";
				} else {
					btPrivilegios();
					addFieldError("OK", responseJSonCen.getMessage());
					list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
				if(list_3PL == null || list_3PL.isEmpty()) {
					      list_3PL = new ArrayList<_3PL>();
						  addFieldError("err_3plid", " 3PL Sin Registros");
					  
				  }
				}

			} catch (Exception e) {
				    addFieldError("errors", e.getMessage());
				    service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_ESTATUS, "Error al eliminar estatus" + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				   list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
			if(list_3PL == null || list_3PL.isEmpty()) {
				      list_3PL = new ArrayList<_3PL>();
					  addFieldError("err_3plid", " 3PL Sin Registros");
				  
			  }
				
				return "fail";
			}
			estatus = new Estatus();
			return "estatusAC";
		} else {
			return "login";
		}
	}

	/*-----------------------------------------Update Estatus----------------------------------------------*/
	public String estatusUpdate() {
		clearFieldErrors();
		
		if (isValidSession()) {
			if(empresa==null || empresa.isEmpty()) {
				empresa=this.getSession().getCentroEmpresa();
			}
			estatus.setEmpresa(empresa);
			
			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			this.llenaListas(strToken, empresa);
			listaTipos();
			listEstatusNotificaSis();
			listaColores();
			//
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			try {
				String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
				estatus.setEstatusEntIdCreacion(user_Login.getUsuarioId());
				if(this.isWarning()) {
					estatus.setEstatusEntWarning("1");
				}else {
					estatus.setEstatusEntWarning("0");
				}
				if(this.isEnvio()) {
					estatus.setEstatusEntEnvio("1");
				}else {
					estatus.setEstatusEntEnvio("0");
				}
				// Se comenta para liberacion etf de tipo de doc
//				if(this.isEstatuPushATG()) {
//					estatus.setEstatusPushATG("1");
//				}else {
//					estatus.setEstatusPushATG("0");
//				}
				ResponseJSon responseJSonCen = estatusService.requesEstatus(estatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)+Constantes.ENDPOINT_ESTATUS + "/update", authHeader);
				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					bt_mostrar= true;
					btPrivilegios();
					addFieldError("errors", responseJSonCen.getMessage());
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_ESTATUS, responseJSonCen.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					return "fail";
				} else {
					bt_mostrar= true;
					btPrivilegios();
					addFieldError("OK", responseJSonCen.getMessage());
				}

			} catch (Exception e) {
				addFieldError("errors", e.getMessage());
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_ESTATUS, "Error al actualizar estatus. "+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			bt_mostrar = true;
			return "estatusAC";
		} else {
			return "login";
		}
	}

	/*--------------------------Regresa de centerAC ha centerInit-----------------------------------*/

	public String regresaEstatusInit() {
		clearFieldErrors();
		
		if (isValidSession()) {
			Estatus est = new Estatus();
			if(empresa==null || empresa.isEmpty()) {
				empresa = getSession().getCentroEmpresa();
			}
			est.setEmpresa(empresa);
			
			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			btPrivilegios();
			listEstatsus = estatusService.getAllestatusList(est,  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)+Constantes.ENDPOINT_ESTATUS , strToken);
			if(listEstatsus == null || listEstatsus.isEmpty()) {
				  listEstatsus = new ArrayList<Estatus>();
				  addFieldError("err_3plid", " 3PL Sin Registros");
			}
			return "inicio";
		} else {
			return "login";
		}
	}

	/*---------------------------Nuevo registro-----------------------------------*/
	public String nuevoEstatus() {
		clearFieldErrors();
		
		if (isValidSession()) {
			if(empresa==null || empresa.isEmpty()) {
				empresa=this.getSession().getCentroEmpresa();
			}
			_3PL pl = new _3PL();
			pl.setCentroEmpresa(empresa);
			
			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			
			list_3PL = _3plService.getAll_3pl(pl, strToken, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));					
			if(list_3PL == null || list_3PL.isEmpty()) {
			list_3PL = new ArrayList<_3PL>();
				  addFieldError("err_3plid", " 3PL Sin Registros");
				  
			}
			btPrivilegios();
			estatus = new Estatus();
			//
			this.llenaListas(strToken, empresa);
			listaTipos();
			listEstatusNotificaSis();
			listaColores();
			return "estatusAC";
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
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_ESTATUS, Constantes.OPERACION_ALL);
		privAll = Utils.tienePrivilegio(lstp, priv);
		//CREATE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_ESTATUS, Constantes.OPERACION_CREATE);
		privCreate = Utils.tienePrivilegio(lstp, priv);
		//DELETE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_ESTATUS, Constantes.OPERACION_DELETE);
		privDelete = Utils.tienePrivilegio(lstp, priv);
		//READ
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_ESTATUS, Constantes.OPERACION_READ);
		privReed = Utils.tienePrivilegio(lstp, priv);
		//UPDATE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_ESTATUS, Constantes.OPERACION_UPDATE);
		privUpdate = Utils.tienePrivilegio(lstp, priv);
	}
	

	/*----------------------Get AND SET---------------------------------------------*/
	public Estatus getEstatus() {
		return estatus;
	}

	public void setEstatus(Estatus estatus) {
		this.estatus = estatus;
	}

	public List<Estatus> getListEstatsus() {
		return listEstatsus;
	}

	public void setListEstatsus(List<Estatus> listEstatsus) {
		this.listEstatsus = listEstatsus;
	}

	public boolean isBt_mostrar() {
		return bt_mostrar;
	}

	public void setBt_mostrar(boolean bt_mostrar) {
		this.bt_mostrar = bt_mostrar;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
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

	public List<_3PL> getList_3PL() {
		return list_3PL;
	}


	public void setList_3PL(List<_3PL> list_3pl) {
		list_3PL = list_3pl;
	}

	public List<TipoCentroEstatus> getListTipo() {
		return listTipo;
	}

	public void setListTipo(List<TipoCentroEstatus> listTipo) {
		this.listTipo = listTipo;
	}	


	public List<NotificaEstatusSistem> getListEstatusNotificaSis() {
		return listEstatusNotificaSis;
	}


	public void setListEstatusNotificaSis(List<NotificaEstatusSistem> listEstatusNotificaSis) {
		this.listEstatusNotificaSis = listEstatusNotificaSis;
	}


	public List<Color> getListColores() {
		return listColores;
	}


	public void setListColores(List<Color> listColores) {
		this.listColores = listColores;
	}

	public List<Color> listaColores(){		
		listColores = new  ArrayList<>();
		Color color1= new Color("Blue","Azul");
		Color color2= new Color("Red","Rojo");
		Color color3= new Color("Green","Verde");
		Color color4= new Color("Black","Negro");
		Color color5= new Color("Yellow","Amarillo");
		
		
		listColores.add(color1);
		listColores.add(color2);
		listColores.add(color3);
		listColores.add(color4);
		listColores.add(color5);
		
		return listColores;
	}
	

	public List<TipoCentroEstatus> listaTipos(){		
		listTipo = new ArrayList<TipoCentroEstatus>();		
		listTipo= TipoCentroEstatus.getTipo();	
		return listTipo;
	}
	
	public List<NotificaEstatusSistem> listEstatusNotificaSis(){		
		listEstatusNotificaSis = new ArrayList<NotificaEstatusSistem>();		
		listEstatusNotificaSis= NotificaEstatusSistem.getTipo();	
		return listEstatusNotificaSis;
	}


	public String getEmpresa() {
		return empresa;
	}


	public void setEmpresa(String empresa) {
		this.empresa = empresa;
	}


	public boolean isEnvio() {
		return envio;
	}


	public void setEnvio(boolean envio) {
		this.envio = envio;
	}


	public boolean isWarning() {
		return warning;
	}


	public void setWarning(boolean warning) {
		this.warning = warning;
	}

	// Se comenta para liberacion etf de tipo de doc
//	public boolean isEstatuPushATG() {
//		return estatuPushATG;
//	}
//
//
//	public void setEstatuPushATG(boolean estatuPushATG) {
//		this.estatuPushATG = estatuPushATG;
//	}
	
	
}
