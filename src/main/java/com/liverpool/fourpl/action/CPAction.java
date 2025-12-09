package com.liverpool.fourpl.action;

import java.io.IOException;
import java.nio.file.Files;
import java.io.File;
import java.util.List;


import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.service.CPServices;
import com.liverpool.fourpl.service.CPServicesImpl;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class CPAction extends BaseAction {

	private static final long serialVersionUID = 4700085536182973304L;

	
	@Autowired(required=false)
	@Qualifier("cpSingleton")
	
	private int page = 1;
	private int totalPages;
	private int totalRecords;
	private int recordsPerPage = 100; // Número de registros por página

	private String cp_filtro;
	private String municipio_filtro;
	private String ciudad_filtro;
    private String estado_filtro;
	    
	private CP cp;
	private List<CP> listCp;
	private boolean bt_mostrar;
	private boolean privAll = false;
	private boolean privCreate = false;
	private boolean privDelete = false;
	private boolean privUpdate = false;
	private boolean privReed = false;
	
	private File fileCp;

	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	Usuario user_Login;
	@Autowired
	UtilService service_bitacora;
	@Autowired
	CPServicesImpl cpServicesImpl;
	@Autowired
	CPServices cpServices;
	
	/*----------------------------------Paginado para la pantalla de inicio----------------------------------------*/
	public String initCP() {

		clearFieldErrors();
		if (isValidSession()) {
			btPrivilegios();
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();

			String cpFiltro = httpServletRequest.getParameter("cp_filtro");
			String municipioFiltro = httpServletRequest.getParameter("municipio_filtro");
			String ciudadFiltro = httpServletRequest.getParameter("ciudad_filtro");
			String estadoFiltro = httpServletRequest.getParameter("estado_filtro");

			int page = 1;
			String pageParam = httpServletRequest.getParameter("page");
			if (pageParam != null && !pageParam.isEmpty()) {
				try {
					page = Integer.parseInt(pageParam);
				} catch (NumberFormatException e) {
					page = 1; // Si no se puede analizar el número, establecer en 1
				}
			}
			try {
				List<CP> filteredCp = cpServicesImpl.cpAcGetAllFilter(authHeader,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP), cpFiltro, municipioFiltro, ciudadFiltro,
						estadoFiltro);

				// Calcular el número total de registros y páginas
				totalRecords = filteredCp.size();
				totalPages = (int) Math.ceil((double) totalRecords / recordsPerPage);
			
				// Validar la página actual
				if (page < 1) {
					page = 1;
				} else if (page > totalPages) {
					page = totalPages;
				}

				// Obtener los registros para la página actual
				int start = (page - 1) * recordsPerPage;
				int end = Math.min(start + recordsPerPage, totalRecords);
				listCp = filteredCp.subList(start, end);

			} catch (Exception e) {
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CP, e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

			}

			this.setCp_filtro(cpFiltro);
			this.setMunicipio_filtro(municipioFiltro);
			this.setCiudad_filtro(ciudadFiltro);
			this.setEstado_filtro(estadoFiltro);

		} else {
			return "login";
		}

		return "inicio";
	}

	/*----------------------------------Optien el CP seleccionado desde cpInit----------------------------------------*/
	public String cpGet() {
		clearFieldErrors();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
		
			try {

				ResponseJSon responseJSonCP = cpServices.requestCP(cp,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP)+Constantes.ENDPOINT_CP + "/get", authHeader);

				if (responseJSonCP.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CP, responseJSonCP.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					btPrivilegios();
					addFieldError("errors", responseJSonCP.getMessage());
					// Mensaje de error
					System.out.println("Error....." + responseJSonCP.getMessage());
					return "fail";
				} else {
					btPrivilegios();
					Gson gson = new Gson();
					String jsonStr = new String();
					ObjectMapper Obj = new ObjectMapper();
					try {
						jsonStr = Obj.writeValueAsString(responseJSonCP.getData());
						cp = gson.fromJson(jsonStr, CP.class);
						bt_mostrar = true;
					} catch (IOException e) {
						e.printStackTrace();
						service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CP, e.getMessage()),
								getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					}
				}

			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CP, "Error al obtener detalle de CP"+e.getMessage()), 	getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}

			return "cpAc";
		} else {
			return "login";
		}

	}

	/*----------------------------------Add de los CP desde cpAC------------------------------------------*/
	public String cpAdd() {
		clearFieldErrors();
		if (isValidSession()) {
			if (cp.getCpID() == null || cp.getCpID().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpID", " ID Obligatorio");
				btPrivilegios();
				return "fail";
			}

			if (cp.getCpAsentamiento() == null || cp.getCpAsentamiento().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpAsentamiento", "Asentamiento Obligatorio");
				btPrivilegios();
				return "fail";
			}
			if (cp.getCpMunicipio() == null || cp.getCpMunicipio().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpMunicipio", " Municipio Obligatorio");
				btPrivilegios();
				return "fail";
			}
			if (cp.getCpCiudad() == null || cp.getCpCiudad().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpCiudad", " Ciudad Obligatorio");
				btPrivilegios();
				return "fail";
			}
			if (cp.getCpEstado() == null || cp.getCpEstado().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpEstado", " Estado Obligatorio");
				btPrivilegios();
				return "fail";
			}
			if (cp.getCpPais() == null || cp.getCpPais().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpPais", " Pais Obligatorio");
				btPrivilegios();
				return "fail";
			}

			CPServicesImpl cpService = new CPServicesImpl();

			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			cp.setCpIDCreacion(user_Login.getUsuarioId());
			
			try {
				ResponseJSon responseJSonCP = cpService.requestCP(cp,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP)+Constantes.ENDPOINT_CP + "/add", authHeader);
				if (responseJSonCP.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CP, responseJSonCP.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					addFieldError("errors", responseJSonCP.getMessage());
					btPrivilegios();
					// Mensaje de error
					System.out.println("Error....." + responseJSonCP.getMessage());
					return "fail";
				} else {
					btPrivilegios();
					addFieldError("OK", responseJSonCP.getMessage());
				}

			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CP, "Error al crear CP" + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}
			cp = new CP();
			return "cpAc";
		} else {
			return "login";
		}
	}

	/*----------------------------------Borra los CP desde cpAC------------------------------------------*/
	public String cpDelet() {
		clearFieldErrors();
		if (isValidSession()) {
			CPServicesImpl cpService = new CPServicesImpl();

			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();

			try {
				ResponseJSon responseJSonCP = cpService.requestCP(cp,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP)+Constantes.ENDPOINT_CP + "/delete", authHeader);
				if (responseJSonCP.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CP, responseJSonCP.getMessage()),	getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					btPrivilegios();
					addFieldError("errors", responseJSonCP.getMessage());
					// Mensaje de error
					System.out.println("Error....." + responseJSonCP.getMessage());
					return "fail";
				} else {
					btPrivilegios();
					addFieldError("OK", responseJSonCP.getMessage());
				}
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CENTRO, "Error al borrar CP. "+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}

			cp = new CP();
			return "cpAc";
		} else {
			return "login";
		}

	}

	/*----------------------------------actaluiza los CP desde cpAC------------------------------------------*/
	public String cpUpdate() {
		clearFieldErrors();
		if (isValidSession()) {
			CPServicesImpl cpService = new CPServicesImpl();

			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			cp.setCpIDCreacion(user_Login.getUsuarioId());
			try {
				ResponseJSon responseJSonCP = cpService.requestCP(cp,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP)+Constantes.ENDPOINT_CP + "/update", authHeader);
				if (responseJSonCP.getCode().compareTo("ERR") == 0) {
					service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CP, responseJSonCP.getMessage()),		getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					addFieldError("errors", responseJSonCP.getMessage());
					btPrivilegios();
					// Mensaje de error
					System.out.println("Error....." + responseJSonCP.getMessage());
					return "fail";
				} else {
					btPrivilegios();
					addFieldError("OK", responseJSonCP.getMessage());
				}

			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CP, "Error al actualizar CP. "+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				return "fail";
			}

			bt_mostrar = true;
			return "cpAc";
		} else {
			return "login";
		}

	}

	/*----------------------------------Regresa de cpAc ha cpInit----------------------------------------*/
	public String regresCP() {
		clearFieldErrors();
		if (isValidSession()) {
			 String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			 try {
					listCp = cpServicesImpl.cpAcGetAll(authHeader, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP));
					btPrivilegios();
			} catch (Exception e) {
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CP, e.getMessage()),		getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);

			}
			
		} else {
			return "login";
		}
		return "inicio";
	}

	/*----------------------------------Nuevo Cp desde boton cpInit----------------------------------------*/
	public String nuevoCP() {
		clearFieldErrors();
		if (isValidSession()) {
			btPrivilegios();
			cp = new CP();
			return "cpAc";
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
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CP, Constantes.OPERACION_ALL);
		privAll = Utils.tienePrivilegio(lstp, priv);
		//CREATE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CP, Constantes.OPERACION_CREATE);
		privCreate = Utils.tienePrivilegio(lstp, priv);
		//DELETE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CP, Constantes.OPERACION_DELETE);
		privDelete = Utils.tienePrivilegio(lstp, priv);
		//READ
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CP, Constantes.OPERACION_READ);
		privReed = Utils.tienePrivilegio(lstp, priv);
		//UPDATE
		priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_CP, Constantes.OPERACION_UPDATE);
		privUpdate = Utils.tienePrivilegio(lstp, priv);
	}
	
	/*-----------------------------Carga masiva de CP's--------------------------*/
	
	public String loadCP(){

		CPServicesImpl cpService = new CPServicesImpl();

		clearFieldErrors();
		
		if (!isValidSession()) {
		this.cargarCPs();
			return "login";
		}
		
		if(fileCp == null) {
			addFieldError("errors", "Por favor seleccione un archivo");
		this.cargarCPs();
			return "inicio";
		}
		
		String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		String user = user_Login.getUsuarioId();
		try {
			ByteArrayResource fileAsResource = new ByteArrayResource(Files.readAllBytes(fileCp.toPath())){
			    @Override
			    public String getFilename(){
			        return fileCp.getName();
			    }
			};
			MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
			body.add("fileCp", fileAsResource);

			String url = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP)
			            + Constantes.ENDPOINT_CP 
			            + "/loadCp?username=" + user;

		//	String url ="http://localhost:8014/CPApi/4pl/cp/loadCp?username=MRAMIREZG";
			
			ResponseJSon responseCargarCp = cpService.requesMultipartCp(
			        body,
			        url,
			        authHeader
			);
					
			if ( responseCargarCp.getCode().compareTo("ERR") == 0) {
				addFieldError("errors",  responseCargarCp.getMessage());
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CP,
								 responseCargarCp.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
				// Mensaje de error
				System.out.println("Error....." +  responseCargarCp.getMessage());
				this.cargarCPs();
				return "inicio";
			} else {
				addFieldError("OK",  responseCargarCp.getMessage());
			}
			
		} catch (Exception e) {
			addFieldError("errors", "Algo Salio Mal");
			service_bitacora.guardarBitacora(
					Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CP,
							"Error al cargar Cp. " + ExceptionUtils.getRootCauseMessage(e)),
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
			this.cargarCPs();
			return "inicio";
		}
		
		this.cargarCPs();
		return "inicio";
	}
	

	public void cargarCPs() {
	    String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
	    user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
	    String user = user_Login != null ? user_Login.getUsuarioNombre() : "";

	    String cpFiltro = httpServletRequest.getParameter("cp_filtro");
	    String municipioFiltro = httpServletRequest.getParameter("municipio_filtro");
	    String ciudadFiltro = httpServletRequest.getParameter("ciudad_filtro");
	    String estadoFiltro = httpServletRequest.getParameter("estado_filtro");

	    int page = 1;
	    String pageParam = httpServletRequest.getParameter("page");
	    if (pageParam != null && !pageParam.isEmpty()) {
	        try {
	            page = Integer.parseInt(pageParam);
	        } catch (NumberFormatException e) {
	            page = 1; // Si no se puede analizar el número, establecer en 1
	        }
	    }

	    try {
	        List<CP> filteredCp = cpServicesImpl.cpAcGetAllFilter(authHeader,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP), cpFiltro, municipioFiltro, ciudadFiltro, estadoFiltro);
	 
	        totalRecords = filteredCp.size();
	        totalPages = (int) Math.ceil((double) totalRecords / recordsPerPage);

	        // Validar la página actual
	        if (page < 1) {
	            page = 1;
	        } else if (page > totalPages) {
	            page = totalPages;
	        }

	        int start = (page - 1) * recordsPerPage;
	        int end = Math.min(start + recordsPerPage, totalRecords);
	        listCp = filteredCp.subList(start, end);

	    } catch (Exception e) {
	        service_bitacora.guardarBitacora(
	                Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CP, e.getMessage()),
	                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA
	        );
	    }
	    btPrivilegios();
	    this.setCp_filtro(cpFiltro);
	    this.setMunicipio_filtro(municipioFiltro);
	    this.setCiudad_filtro(ciudadFiltro);
	    this.setEstado_filtro(estadoFiltro);
	} 

	
	/*---------------------------------Get AND SET--------------------------*/

	public CP getCp() {
		return cp;
	}
	public void setCp(CP cp) {
		this.cp = cp;
	}
	public List<CP> getListCp() {
		return listCp;
	}
	public void setListCp(List<CP> listCp) {
		this.listCp = listCp;
	}
	public boolean isBt_mostrar() {
		return bt_mostrar;
	}
	public void setBt_mostrar(boolean bt_mostrar) {
		this.bt_mostrar = bt_mostrar;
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

	public boolean isPrivReed() {
		return privReed;
	}

	public void setPrivReed(boolean privReed) {
		this.privReed = privReed;
	}

	public boolean isPrivUpdate() {
		return privUpdate;
	}

	public void setPrivUpdate(boolean privUpdate) {
		this.privUpdate = privUpdate;
	}
	public File getFileCp() {
		return fileCp;
	}

	public void setFileCp(File fileCp) {
		this.fileCp = fileCp;
	}
	public int getPage() {
		return page;
	}

	public void setPage(int page) {
		this.page = page;
	}

	public int getTotalPages() {
		return totalPages;
	}

	public void setTotalPages(int totalPages) {
		this.totalPages = totalPages;
	}

	public int getTotalRecords() {
		return totalRecords;
	}

	public void setTotalRecords(int totalRecords) {
		this.totalRecords = totalRecords;
	}

	public String getCp_filtro() {
		return cp_filtro;
	}

	public void setCp_filtro(String cp_filtro) {
		this.cp_filtro = cp_filtro;
	}

	public String getMunicipio_filtro() {
		return municipio_filtro;
	}

	public void setMunicipio_filtro(String municipio_filtro) {
		this.municipio_filtro = municipio_filtro;
	}

	public String getCiudad_filtro() {
		return ciudad_filtro;
	}

	public void setCiudad_filtro(String ciudad_filtro) {
		this.ciudad_filtro = ciudad_filtro;
	}

	public String getEstado_filtro() {
		return estado_filtro;
	}

	public void setEstado_filtro(String estado_filtro) {
		this.estado_filtro = estado_filtro;
	}

	
}
