package com.liverpool.fourpl.action;


import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.Mermas;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.CentrosServiceImpl;
import com.liverpool.fourpl.service.MermasService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Estatus_Merma;
import com.liverpool.fourpl.util.IndicadoTiempoMes;
import com.liverpool.fourpl.util.Mermas_tipo_Incidencia;
import com.liverpool.fourpl.util.Utils;

public class MermasAction extends BaseAction {
	
	 /**
	 * 
	 */
	private static final long serialVersionUID = -163023386819097953L;
	
	 private Center center;
	 private List<Center> listcenter;	 
	 private List<Mermas>listaMermas;
	 private Mermas mermas;
	 private List<String> Centros3PLDeshaibilita;
	 private String strIdCompuesto;
	 private List<IndicadoTiempoMes> listTiempoMes;  
	 private List<Mermas_tipo_Incidencia> listTipoIncidencia;
	 private List<Estatus_Merma> listEstatusMerma;
	 private boolean privAll = false;
	 private boolean privCreate = false;
	 private boolean privDelete = false;
	 private boolean privUpdate = false;
	 private boolean privReed = false;
	 private List<_3PL> list_3pl;
	 private List<Integer>  List_anio;
	 private List<Mermas> listMermasinit;
	 private List<Empresa> listEmpresa;
	 private Usuario user_Login;
	 
	 @Autowired
	 _3PLService _3plService;
	 @Autowired
	 UtilService service_bitacora;
	 @Autowired
	 CentrosService centrosService;
	 @Autowired
	 MermasService mermasService;
	 @Autowired
	 CentrosServiceImpl centerService;
	
	 public String initMermas() {
		clearFieldErrors();	
		if(isValidSession()) {
			mermas= new Mermas();
			lista_center();
			listaTempoMes();
			btPrivilegios();		
		}
		return"inicio";
	}
	
	/*--------------------------------------Obtiene los la lista de mes para mermainit--------------------------------------------------*/

	public List<IndicadoTiempoMes>listaTempoMes(){		
		listTiempoMes = new ArrayList<IndicadoTiempoMes>();		
		listTiempoMes= IndicadoTiempoMes.getTipo();	
		return listTiempoMes;
	}
	
	/*--------------------------------------Obtiene loslos tipos de mermas--------------------------------------------------*/
	public List<Mermas_tipo_Incidencia>listaTipoInicidencia(){		
		listTipoIncidencia = new ArrayList<Mermas_tipo_Incidencia>();		
		listTipoIncidencia= Mermas_tipo_Incidencia.getTipo();	
		return listTipoIncidencia;
	}
	
	/*--------------------------------------Obtiene los status de las mermas --------------------------------------------------*/
	public List<Estatus_Merma>listaEstatusMerma(){		
		listEstatusMerma = new ArrayList<Estatus_Merma>();		
		listEstatusMerma= Estatus_Merma.getTipo();	
		return listEstatusMerma;
	}	
	

/*--------------------------------------Obtiene la lista de las por filtro centroEmpresa,3pl,año mes --------------------------------------------------*/
	
	public String getmermas() {
		clearFieldErrors();
		if (isValidSession()) {			
			
	  	String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
	  	user_Login= (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
	  	String user = user_Login.getUsuarioNombre();
	  	if (mermas.getCentroEnvia() == null || mermas.getCentroEnvia().isEmpty()) {						
			lista_center();
			listaTempoMes();
			btPrivilegios();
			listaTipoInicidencia();
			listaEstatusMerma();
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err__mermacentro", "Centro");
			return "inicio";
		}
	  	if (mermas.get_3PLID() == null || mermas.get_3PLID().isEmpty()) {				
			lista_center();
			listaTempoMes();
			btPrivilegios();
			listaTipoInicidencia();
			listaEstatusMerma();
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_3PLIDmer", "3PL Obligatorio");
			return "inicio";
		}
	
	if (mermas.getAnio() == 0) {
		
		lista_center();
		listaTempoMes();
		btPrivilegios();
		listaTipoInicidencia();
		listaEstatusMerma();
		addFieldError("errors", "Capture campos obligatorios");
		addFieldError("err_anioMerma", "Año Obligatorio");
		return "inicio";
	}
	if (mermas.getMes() == 0) {
				
				lista_center();
				listaTempoMes();
				btPrivilegios();
				listaTipoInicidencia();
				listaEstatusMerma();
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_mermasMes", "Mes Obligatorio");
				return "inicio";
			}
	  	
	  	 try {
	  		//centro
	  		boolean existe = false;
	  		listMermasinit = new ArrayList<>();
			listaMermas = mermasService.getMermas(mermas, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MERMAS), getStrToken());
		if (listaMermas.isEmpty()|| listaMermas == null) {			
			
			addFieldError("errors", "No se existen datos.");
			lista_center();
			listaTempoMes();
			btPrivilegios();
			listaTipoInicidencia();
			listaEstatusMerma();
		}		
		
		for (Mermas listMer : listaMermas) {				
			 SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			 Date date=new Date(Long.parseLong(listMer.getFechaRecol()));				 										
			listMer.setFechaRecol(dateFormat.format(date).toString());				
			listMermasinit.add(listMer);			 
		}	 				
			lista_center();
			 listaTempoMes();
			 btPrivilegios();
			 
		} catch (Exception e) {
			addFieldError("errors", "Algo Salio Mal");
			service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_MERMAS, "Error al obtener las listas 3pl de Mermas. "+e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);

   		return "fail";	
   		}
	    
		}else {
			return "login";
		}		
	    	    	
			return "inicio";		
	 }

	/*-----------------------------Inserta en la mermas--------------------------------------------------------*/
	
	public String insertaMermas() {
		clearFieldErrors();
		if (isValidSession()) {		
	  
	  		 
		if (mermas.getCentroEmpresa() == null || mermas.getCentroEmpresa().isEmpty()) {						
				lista_center();
			    listEmpresa();
				listaTempoMes();
				btPrivilegios();
				listaTipoInicidencia();
				listaEstatusMerma();
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centro", "Centro Empresa");
				return "mermasAC";
			}
if (mermas.getCentroEnvia() == null || mermas.getCentroEnvia().isEmpty()) {
				
				lista_center();
				listEmpresa();
				listaTempoMes();
				btPrivilegios();
				listaTipoInicidencia();
				listaEstatusMerma();
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centroEnvi", "Centro Envio Obligatorio");
				return "mermasAC";
			}
			if (mermas.getCentroDesc() == null || mermas.getCentroDesc().isEmpty()) {
						
						lista_center();
						listEmpresa();
						listaTempoMes();
						btPrivilegios();
						listaTipoInicidencia();
						listaEstatusMerma();
						addFieldError("errors", "Capture campos obligatorios");
						addFieldError("err_centroDes", "Centro Destino Obligatorio");
						return "mermasAC";
					}
		
		if (mermas.getAnio() == 0) {
			
			lista_center();
			listEmpresa();
			listaTempoMes();
			btPrivilegios();
			listaTipoInicidencia();
			listaEstatusMerma();
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_anio", "Año Obligatorio");
			return "mermasAC";
		}
		if (mermas.getMes() == 0) {
					
					lista_center();
					listEmpresa();
					listaTempoMes();
					btPrivilegios();
					listaTipoInicidencia();
					listaEstatusMerma();
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_mes", "Mes Obligatorio");
					return "mermasAC";
				}
		if (mermas.getFechaRecol() == null || mermas.getFechaRecol().isEmpty()) {
			
			lista_center();
			listEmpresa();
			listaTempoMes();
			btPrivilegios();
			listaTipoInicidencia();
			listaEstatusMerma();
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_fecharecol", "Fecha  Obligatorio");
			return "mermasAC";
		}
		
			if (mermas.get_3PLID() == null || mermas.get_3PLID().isEmpty()) {				
				lista_center();
				listEmpresa();
				listaTempoMes();
				btPrivilegios();
				listaTipoInicidencia();
				listaEstatusMerma();
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLID", "3PL Obligatorio");
				return "mermasAC";
			}
			
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		  	user_Login= (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		  	String user = user_Login.getUsuarioNombre();
		  	
		  	 try {
		  	
//		  		idCreacion
		  		 mermas.setIdCreacion(user_Login.getUsuarioId());
		  		 mermas.setIdModif(user_Login.getUsuarioId());
		  		 
 			ResponseJSon responseJSonMerma = mermasService.request3plMermas(mermas, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MERMAS)+Constantes.ENDPOINT_MERMAS+"/add", getStrToken());
					

			if (responseJSonMerma.getCode().compareTo("ERR") == 0) {
				addFieldError("errors", responseJSonMerma.getMessage());
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_MERMAS, responseJSonMerma.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				// Mensaje de error
				System.out.println("Error....." + responseJSonMerma.getMessage());
				
				//listaMermas = mermasService.getMermas(mermas, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MERMAS), getStrToken());
				lista_center();
				listEmpresa();
				listaTempoMes();
				btPrivilegios();
				listaTipoInicidencia();
				listaEstatusMerma();
			
				return "fail";
			} else {
//				listaMermas = mermasService.getMermas(mermas, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MERMAS), getStrToken());
				mermas= new Mermas();
				center = new Center();
				lista_center();
				listEmpresa();
				listaTempoMes();
				btPrivilegios();
				listaTipoInicidencia();
				listaEstatusMerma();
				
				addFieldError("ok", "Datos insertados correctos");
				addFieldError("ok", responseJSonMerma.getMessage());
				
			}			
											  		 
		} catch (Exception e) {
			addFieldError("errors", "Algo Salio Mal");
			service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_MERMAS, "Error al obtener las listas 3pl de Mermas. "+e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);

   		return "fail";	
   		}
	    
		}else {
			return "login";
		}		
	    	    	
			return "mermasAC";		
	 }

	
	
	
	/*--------------------------------------Obtiene la lista centros para Mermas-------------------------------------------------*/
	
	 @SuppressWarnings("unchecked")
	public void lista_center() {
		 
		 
		   String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");			 
			 user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO"); 
			 
		 center = new Center();
		 Usuario user = (Usuario)  httpServletRequest.getSession().getAttribute("SESION_USUARIO");		  	
		  	center.setCentroEmpresa(user.getCentroEmpresa());
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			_3PL pl3 = new _3PL();
			pl3.setCentroEmpresa(user.getCentroEmpresa());
		  	
			if (isAdmin()) {
				listcenter = centrosService.getcentergetAllTable(null, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), getStrToken());
				list_3pl = _3plService.get3PLAll(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/getAll", authHeader);

			}else {		
				listcenter = centrosService.getcenterAll(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), getStrToken());
				list_3pl = _3plService.getAll_3pl(pl3, authHeader,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));
			}
		  	for(Center center: listcenter) {
				center.setIdcompuesto(center.getCentroEmpresa()+","+center.getCentroId());
			}
			
			   Calendar fecha = Calendar.getInstance();
		        int anioActual = fecha.get(Calendar.YEAR);
		        int aux = anioActual-5;
		        
		       	
		        List_anio = new ArrayList<Integer>(); 
		         while (aux <= anioActual) {        	 
		        	  
		        	 List_anio.add(aux);
		        	 aux++;					
				}

  	
			 
			
	 }
		/*---------------------------Privilegios para botones-----------------------------------------------------------------*/
		
	 /*---------------------------Nuevo registro-----------------------------------*/
	 public String nuevasmermas() {
			clearFieldErrors();
			if (isValidSession()) {
				String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
				mermas= new Mermas();
				listaMermas= new ArrayList<>();
				listcenter= new ArrayList<>();
				list_3pl= new ArrayList<>();
				listaTipoInicidencia();
				listaTempoMes();
				listaEstatusMerma();
				lista_center();
				listEmpresa();
				btPrivilegios();
			} else {
				return "login";
			}
//			tarifa = null;
			return "mermasAC";
		}


	 
	 /*---------------------------Privilegios para botones-----------------------------------------------------------------*/
		
		public void btPrivilegios() {

			//Privilegios
			Privilegios priv = null;		
			@SuppressWarnings("unchecked")
			List<Privilegios> lstp = (List<Privilegios>) httpServletRequest.getSession().getAttribute("SESION_PRIVILEGIOS");
			//ALL
			priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_RED, Constantes.OPERACION_ALL);
			privAll = Utils.tienePrivilegio(lstp, priv);
			//CREATE
			priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_RED, Constantes.OPERACION_CREATE);
			privCreate = Utils.tienePrivilegio(lstp, priv);
			//DELETE
			priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_RED, Constantes.OPERACION_DELETE);
			privDelete = Utils.tienePrivilegio(lstp, priv);
			//READ
			priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_RED, Constantes.OPERACION_READ);
			privReed = Utils.tienePrivilegio(lstp, priv);
			//UPDATE
			priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_RED, Constantes.OPERACION_UPDATE);
			privUpdate = Utils.tienePrivilegio(lstp, priv);
		}
		/*---------------------------Obtien la lista de las empresas------------------------------------------------*/
		@SuppressWarnings("unchecked")
		public List<Empresa> listEmpresa() {
			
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
			} catch (Exception e) {
				service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_CENTRO, "Error al obtener la lista de empresa "+e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			}

			return listEmpresa;
		}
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

	public Mermas getMermas() {
		return mermas;
	}

	public void setMermas(Mermas mermas) {
		this.mermas = mermas;
	}

	public List<String> getCentros3PLDeshaibilita() {
		return Centros3PLDeshaibilita;
	}



	public void setCentros3PLDeshaibilita(List<String> centros3plDeshaibilita) {
		Centros3PLDeshaibilita = centros3plDeshaibilita;
	}


	public List<IndicadoTiempoMes> getListTiempoMes() {
		return listTiempoMes;
	}


	public void setListTiempoMes(List<IndicadoTiempoMes> listTiempoMes) {
		this.listTiempoMes = listTiempoMes;
	}


	public String getStrIdCompuesto() {
		return strIdCompuesto;
	}


	public void setStrIdCompuesto(String strIdCompuesto) {
		this.strIdCompuesto = strIdCompuesto;
	}


	public List<_3PL> getList_3pl() {
		return list_3pl;
	}


	public void setList_3pl(List<_3PL> list_3pl) {
		this.list_3pl = list_3pl;
	}

	public List<Mermas_tipo_Incidencia> getListTipoIncidencia() {
		return listTipoIncidencia;
	}

	public void setListTipoIncidencia(List<Mermas_tipo_Incidencia> listTipoIncidencia) {
		this.listTipoIncidencia = listTipoIncidencia;
	}

	public List<Estatus_Merma> getListEstatusMerma() {
		return listEstatusMerma;
	}

	public void setListEstatusMerma(List<Estatus_Merma> listEstatusMerma) {
		this.listEstatusMerma = listEstatusMerma;
	}
	

	public List<Mermas> getListaMermas() {
		return listaMermas;
	}

	public void setListaMermas(List<Mermas> listaMermas) {
		this.listaMermas = listaMermas;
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

	public List<Integer> getList_anio() {
		return List_anio;
	}

	public void setList_anio(List<Integer> list_anio) {
		List_anio = list_anio;
	}

	public List<Mermas> getListMermasinit() {
		return listMermasinit;
	}

	public void setListMermasinit(List<Mermas> listMermasinit) {
		this.listMermasinit = listMermasinit;
	}

	public List<Empresa> getListEmpresa() {
		return listEmpresa;
	}

	public void setListEmpresa(List<Empresa> listEmpresa) {
		this.listEmpresa = listEmpresa;
	}

	

	
	
	

}
