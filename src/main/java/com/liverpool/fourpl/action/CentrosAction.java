package com.liverpool.fourpl.action;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.dao.UtilDao;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.CentrosServiceImpl;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.TipoCentro;
import com.liverpool.fourpl.util.TipoCentroEtiqueta;
import com.liverpool.fourpl.util.TipoEleccion3PL;
import com.liverpool.fourpl.util.Utils;
import com.liverpool.fourpl.varios.Zona;

public class CentrosAction extends BaseAction {

	private static final long serialVersionUID = 8765435518893529877L;
	@Autowired
	CentrosService sent;
	@Autowired(required=false)
	@Qualifier("centerSingleton")
	private Center center;
	private List<Center> listcenter;
	@Autowired
	UtilService service_bitacora;
	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	Usuario user_Login;
	@Autowired(required=false)
	@Qualifier("empresaSingleton")
	private Empresa empresa;
	@Autowired
    CentrosServiceImpl centerService;
	@Autowired
	private UtilDao utilDao;
	private List<Empresa> listEmpresa;
	private List<Map<String, String>> listGITipos;
	private List<Zona> listZona;
	private boolean bt_mostrar = false;
	private boolean mostrarMapa = false;
	LoginAction loginusertoken = new LoginAction();
	private List<TipoCentro> listTipo;
	private List<TipoCentroEtiqueta> listTipoEtiqueta;	
	private List<TipoEleccion3PL> listEleccion3PL;	
	private boolean privAll = false;
	private boolean privCreate = false;
	private boolean privDelete = false;
	private boolean privUpdate = false;
	private boolean privReed = false;
	
	private double newLat;
	private double newLng;
	private double newRadius;
	private boolean auto;

	public String initCentros() {
		String ret = "inicio";
		clearFieldErrors();			
		if (isValidSession()) {
			llenaListas();
			center = new Center();
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			center = new Center();
			center.setCentroEmpresa(user_Login.getCentroEmpresa());
			if (isAdmin()) {
				listcenter = centerService.getcentergetAllTable(null, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), getStrToken());
		
			}else {		
				listcenter = centerService.getcenterAll(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), getStrToken());
			}
			if(mostrarMapa) {
				ret = "mapaGeo";
			}
		}else {
			return "login";
		}		
		return ret;
		
	}

	public List<TipoCentro>listaTipos(){		
		listTipo = new ArrayList<TipoCentro>();		
		listTipo= TipoCentro.getTipo();	
		return listTipo;
	}
	
	public List<TipoCentroEtiqueta>listaTiposEtieutas(){		
		listTipoEtiqueta = new ArrayList<TipoCentroEtiqueta>();		
		listTipoEtiqueta= TipoCentroEtiqueta.getTipo();	
		return listTipoEtiqueta;
	}
	
	public List<TipoEleccion3PL> listaEleccion3PL(){		
		listEleccion3PL = new ArrayList<TipoEleccion3PL>();		
		listEleccion3PL= TipoEleccion3PL.getTipo();	
		return listEleccion3PL;
	}
	
	
	/*-----------------------Registra Centros Add-----------------------------------------------------*/
	public String centrosAcRegistro() {
		clearFieldErrors();

		if (isValidSession()) {
			llenaListas();
			
			String val = validaciones();
			if(val!=null && !val.isEmpty()) {
				return val;
			}
			
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			center.setCentroIDCreacion(user_Login.getUsuarioId());
			try {
			
				String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/add";
				ResponseJSon responseJSonCen = centerService.requestCenter(center, endPoint, authHeader);

				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonCen.getMessage());
					service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					return "fail";
				} else {
					addFieldError("OK", responseJSonCen.getMessage());
					center = new Center();
				}
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, "Error al crear nuevo centro.  "+e.getMessage()), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
		} else {
			return "login";
		}

		return "centroAC";
	}

	/*---------------------------Borra centro--------------------------------------*/
	public String centrosAcDelet() {
		clearFieldErrors();
		if (isValidSession()) {
			bt_mostrar = true;
			llenaListas();
			if (center.getCentroId() == null || center.getCentroId().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centroId", " ID Obligatorio");
				return "fail";
			}
			if (center.getCentroEmpresa() == null || center.getCentroEmpresa().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centroEmpresa", "Empresa Obligatorio");
				return "fail";
			}

			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");	
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			

			try {
				ResponseJSon responseJSonCen = centerService.requestCenter(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/delete", authHeader);

				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO,responseJSonCen.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				
					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					addFieldError("errors", responseJSonCen.getMessage());
					return "fail";
				} else {
					addFieldError("OK", responseJSonCen.getMessage());
				}
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CENTRO, "Error al borrar centro"+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			center = null;
			return "centroAC";
		} else {
			return "login";
		}
	}

	/*---------------------------Actualiza los centros desde centerAC---------------------------------------------*/
	public String centrosAcUpdate() {
		clearFieldErrors();

		if (isValidSession()) {
			llenaListas();
			bt_mostrar = true;
			String val = validaciones();
			if(val!=null && !val.isEmpty()) {
				return val;
			}
			
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			center.setCentroIDCreacion(user_Login.getUsuarioId());
			try {
				ResponseJSon responseJSonCen = centerService.requestCenter(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/update", authHeader);

				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					bt_mostrar = true;
					addFieldError("errors", responseJSonCen.getMessage());
					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					return "fail";
				} else {
					addFieldError("OK", responseJSonCen.getMessage());

				}
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, "Error al actulizar centro. "+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			
			return "centroAC";
		} else {
			return "login";
		}

	}
	
	/*--------------------------- Actualiza los datos de la geocerca  -----------------------------------*/
	public String centrosAcUpdateGeocerca() {
		clearFieldErrors();
		bt_mostrar = true;
		if (isValidSession()) {
			llenaListas();
			
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			center.setCentroIDCreacion(user_Login.getUsuarioId());
			if(auto) {
				Map<String, String> mapParam = utilService.getParametros();
				double radio = 5000;
				try {
					radio = Double.parseDouble(mapParam.get("GEOCERCA.RADIO"));
				}catch(Exception ex) {}
				center.setCentroGeoLat(center.getCentroLatitud());
				center.setCentroGeoLng(center.getCentroLongitud());
				center.setCentroRadio(radio);
			}else {
				center.setCentroGeoLat(newLat);
				center.setCentroGeoLng(newLng);
				center.setCentroRadio(newRadius);
			}
			
			try {
				ResponseJSon responseJSonCen = centerService.requestCenter(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/updateGeocerca", authHeader);

				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					bt_mostrar = true;
					addFieldError("errors", responseJSonCen.getMessage());
					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					return "fail";
				} else {
					addFieldError("OK", responseJSonCen.getMessage());

				}
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, "Error al actualizar geocerca. "+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			
			return "centroAC";
		} else {
			return "login";
		}
	}

	/*---------------------------Obtine el centro al  ser seleccionado des de centroInit -----------------------------------*/

	public String centroInitGet() {
		clearFieldErrors();
		if (isValidSession()) {
			llenaListas();
			
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			try {
				
				ResponseJSon responseJSonCen = centerService.requestCenter(center,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+
//						"http://localhost:8022"+
						Constantes.ENDPOINT_CENTRO + "/get", authHeader);

				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),	getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);

					// Mensaje de error
					System.out.println("Error....." + responseJSonCen.getMessage());
					addFieldError("errors", responseJSonCen.getMessage());
					return "fail";
				} else {
					Gson gson = new Gson();
					String jsonStr = new String();
					ObjectMapper Obj = new ObjectMapper();
					try {
						jsonStr = Obj.writeValueAsString(responseJSonCen.getData());
						center = gson.fromJson(jsonStr, Center.class);
						bt_mostrar = true;
						
						if(mostrarMapa) {
							newLat = center.getCentroGeoLat();
							newLng = center.getCentroGeoLng();
							newRadius = center.getCentroRadio();
						}
					} catch (IOException e) {
						e.printStackTrace();
						service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, e.getMessage()),
								getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					}
				}
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, "Error al obtener detalle de centro. "+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			return "centroAC";
		} else {
			return "login";
		}

	}

	/*---------------------------Obtien la lista de las empresas------------------------------------------------*/
	@SuppressWarnings("unchecked")
	public List<Empresa> listEmpresaZona() {
		
		String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		String user = user_Login.getUsuarioNombre();
		listEmpresa = new ArrayList<Empresa>();

		try {
			ResponseJSon responseJSonCen = centerService.requesteEmpresa(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_EMPRESA)+Constantes.ENDPOINT_EMPRESA + "/getAll", authHeader);

			if (responseJSonCen.getCode().compareTo("ERR") == 0) {
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				System.out.println("Error....." + responseJSonCen.getMessage());
			} else {
				listEmpresa = (List<Empresa>) responseJSonCen.getData();
			}
			
			Center center = new Center();
			center.setCentroEmpresa(getSession().getCentroEmpresa());
			responseJSonCen = centerService.requestCenter(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_EMPRESA)+Constantes.ENDPOINT_EMPRESA + "/getZonaEmp", authHeader);
			if (responseJSonCen.getCode().compareTo("ERR") == 0) {
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				System.out.println("Error....." + responseJSonCen.getMessage());
				//FOD 2021
				listZona = new ArrayList<Zona>();	
			} else {
				listZona = (List<Zona>) responseJSonCen.getData();
			}
		} catch (Exception e) {
			service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CENTRO, "Error al obtener la lista de empresa o zona "+e.getMessage()),
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
		}
		return listEmpresa;
	}
	
	public List<Map<String, String>> listaGITIpo() {
	    listGITipos = utilDao.obtenerGITipos(); 
	    return  listGITipos;
	}
	/*--------------------------Regresa de centerAC ha centerInit-----------------------------------*/

	@SuppressWarnings("unchecked")
	public String regrescenteInit() {
		clearActionErrors();
		if (isValidSession()) {	
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			center.setCentroEmpresa(user_Login.getCentroEmpresa());		
			ResponseJSon responseJSon = centerService.requestCenter(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/getAll", getStrToken());
		  	if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
		  		Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
		  		btPrivilegios();
		  		listcenter = (List<Center>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
			}
			return "inicio";
		} else {
			return "login";
		}
	}

	/*---------------------------Nuevo registro-----------------------------------*/
	public String nuevocenter() {
		if (isValidSession()) {
			llenaListas();
			center = new Center();
			return "nuevocenter";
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
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CENTRO, Constantes.OPERACION_ALL);
		privAll = Utils.tienePrivilegio(lstp, priv);
		//CREATE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CENTRO, Constantes.OPERACION_CREATE);
		privCreate = Utils.tienePrivilegio(lstp, priv);
		//DELETE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CENTRO, Constantes.OPERACION_DELETE);
		privDelete = Utils.tienePrivilegio(lstp, priv);
		//READ
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CENTRO, Constantes.OPERACION_READ);
		privReed = Utils.tienePrivilegio(lstp, priv);
		//UPDATE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CENTRO, Constantes.OPERACION_UPDATE);
		privUpdate = Utils.tienePrivilegio(lstp, priv);
	}

	public void llenaListas() {
		listEmpresaZona();
		listaTipos();
		listaTiposEtieutas();
		listaEleccion3PL();
		btPrivilegios();
		listaGITIpo();
	}
	
	public String validaciones() {
		if (center.getCentroId() == null || center.getCentroId().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroId", " ID Obligatorio");
			return "fail";
		}
		if (center.getCentroEmpresa() == null || center.getCentroEmpresa().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroEmpresa", "Empresa Obligatorio");
			return "fail";
		}

		if (center.getCentroTipo() == null || center.getCentroTipo().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroTipo", "Tipo Obligatorio");
			return "fail";
		}
		if (center.getCentroNombre() == null || center.getCentroNombre().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroNombre", "Nombre Obligatorio");
			return "fail";
		}
		if (center.getCentroContacto() == null || center.getCentroContacto().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroContacto", "Contacto Obligatorio");
			return "fail";
		}
		if (center.getCentroCorreo() == null || center.getCentroCorreo().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroCorreo", "Correo Obligatorio");
			return "fail";
		}

		if (center.getCentroTelefono() == null || center.getCentroTelefono().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroTelefono", "Telefono Obligatorio");
			return "fail";
		}

		if (center.getCentroCalle() == null || center.getCentroCalle().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroCalle", "Calle Obligatorio");
			return "fail";
		}
		
		
		if (center.getCentroNumExt() == null || center.getCentroNumExt().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroNumExt", "N\u00fameroExt Obligatorio");
			return "fail";
		}
		
		if (center.getCentroAsentamiento() == null || center.getCentroAsentamiento().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroAsentamiento", "Asentamiento Obligatorio");
			return "fail";
		}
		if (center.getCentroCP() == null || center.getCentroCP().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroCP", "CP Obligatorio");
			return "fail";
		}
		if (center.getCentroMunicipio() == null || center.getCentroMunicipio().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroMunicipio", "Municipio Obligatorio");
			return "fail";
		}

		if (center.getCentroCiudad() == null || center.getCentroCiudad().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroCiudad", "Ciudad Obligatorio");
			return "fail";
		}
		if (center.getCentroEstado() == null || center.getCentroEstado().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroEstado", "Estado Obligatorio");
			return "fail";
		}
		if (center.getCentroPais() == null || center.getCentroPais().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroPais", "Pais Obligatorio");
			return "fail";
		}			
		if (center.getCentroTipoEtiqueta() == null || center.getCentroTipoEtiqueta().isEmpty()) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroTipoEtiqueta", "Tipo Etiqueta Obligatorio");
			return "fail";    
		}
		if (center.getCentroTipo3PL() <= 0) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroEleccion3PL", "Elecci\u00f3n de Proveedor Obligatorio");
			return "fail";
		}
		if (center.getCentroCapacidad() <= 0) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroCapacidad", "Capacidad Obligatorio");
			return "fail";
		}
		if (center.getCentroRadio() <= 0) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_centroRadio", "Radio Obligatorio");
			return "fail";
		}
		if (center.getZonaID() <= 0) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_zona", "Zona Obligatorio");
			return "fail";
		}
		return null;
	}
	
	/*----------------------Get AND SET---------------------------------------------*/
	public Center getCenter() {
		return center;
	}
	public void setCenter(Center center) {
		this.center = center;
	}
	public List<Center> getListcenter() {
		return listcenter;
	}
	public void setListcenter(List<Center> listcenter) {
		this.listcenter = listcenter;
	}
	public boolean isBt_mostrar() {
		return bt_mostrar;
	}
	public void setBt_mostrar(boolean bt_mostrar) {
		this.bt_mostrar = bt_mostrar;
	}
	public boolean isMostrarMapa() {
		return mostrarMapa;
	}
	public void setMostrarMapa(boolean mostrarMapa) {
		this.mostrarMapa = mostrarMapa;
	}
	public List<Empresa> getListEmpresa() {
		return listEmpresa;
	}
	public void setListEmpresa(List<Empresa> listEmpresa) {
		this.listEmpresa = listEmpresa;
	}
	public List<Zona> getListZona() {
		return listZona;
	}
	public void setListZona(List<Zona> listZona) {
		this.listZona = listZona;
	}
	public List<TipoCentro> getListTipo() {
		return listTipo;
	}
	public void setListTipo(List<TipoCentro> listTipo) {
		this.listTipo = listTipo;
	}
	public Empresa getEmpresa() {
		return empresa;
	}
	public void setEmpresa(Empresa empresa) {
		this.empresa = empresa;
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

	public List<TipoCentroEtiqueta> getListTipoEtiqueta() {
		return listTipoEtiqueta;
	}

	public void setListTipoEtiqueta(List<TipoCentroEtiqueta> listTipoEtiqueta) {
		this.listTipoEtiqueta = listTipoEtiqueta;
	}

	public List<TipoEleccion3PL> getListEleccion3PL() {
		return listEleccion3PL;
	}

	public void setListEleccion3PL(List<TipoEleccion3PL> listEleccion3PL) {
		this.listEleccion3PL = listEleccion3PL;
	}

	public double getNewLat() {
		return newLat;
	}

	public void setNewLat(double newLat) {
		this.newLat = newLat;
	}

	public double getNewLng() {
		return newLng;
	}

	public void setNewLng(double newLng) {
		this.newLng = newLng;
	}

	public double getNewRadius() {
		return newRadius;
	}

	public void setNewRadius(double newRadius) {
		this.newRadius = newRadius;
	}

	public boolean isAuto() {
		return auto;
	}

	public void setAuto(boolean auto) {
		this.auto = auto;
	}

    public List<Map<String, String>> getListGITipos() {
        return listGITipos;
    }

    public void setListGITipos(List<Map<String, String>> listGITipos) {
        this.listGITipos = listGITipos;
    }
}
