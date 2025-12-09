package com.liverpool.fourpl.action;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiaResponse;
import com.liverpool.fourpl.beans.Motivo;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Respuesta3PL;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.guia.EstatusPush;
import com.liverpool.fourpl.beans.guia.GuiaSeguimiento;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UsuariosService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;


public class SeguimientoCcAction extends BaseAction {

	private static final long serialVersionUID = -5725713013504369769L;

	
	@Autowired
	CentrosService centrosService;
	@Autowired
	UsuariosService usuarioService;
	@Autowired
	UtilService utilService;
	@Autowired
	GuiaService guiaService;
	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	Usuario user_emp_Recha;
	@Autowired(required=false)
	@Qualifier("centerSingleton")
	Center centroEmpres;
	@Autowired
	UtilService service_bitacora;
	@Autowired
	private TrackingService trackingService;
	
	private String datosQR;
	private String variable;
	private String repartidor;
	private String causal="CRT";
	private Motivo currentCausal;
	private String empresa;
	private String clase_estep1="";
	private String clase_estep2="";
	private String clase_estep3="";
	private String clase_estep4="";
	private String clase_estep5="";
	private Integer numeroGuias=0;
	
	private String currentGuia="";
	private String currentStatus="";
	private String removeGuia="";
	private List<GuiaSeguimiento> listaRecha=new ArrayList<>();
	private GuiaSeguimiento guiaSeguimientoCurrent = new GuiaSeguimiento();
	
	

	public  String initSeguimiento(){
		
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",null);
		Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if (!isValidSession()) {
			return "login";
		}
		clearFieldErrors();
		httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
		if(empresa==null || empresa.equals("")) {
			empresa = getSession().getCentroEmpresa();
		}
		
		List<Motivo> listMotivos = trackingService.getListRequest(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/motivos/listaByEmp/"+Constantes.EMPRESA_SUBURBIA , getStrToken());
		
		httpServletRequest.getSession().setAttribute("CAUSALES", listMotivos);
		this.repartidor=user_Login.getUsuarioId();
		
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",listaRecha);
		numeroGuias=listaRecha.size();
		return "ccSuburbia";
	}
	
	public  String agregaGuiaSeguimiento(){
		// Escanea Guía
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		List<Motivo> listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("CAUSALES");
		List<GuiaSeguimiento> listaRecha = (List<GuiaSeguimiento>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
		Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		this.repartidor=user_Login.getUsuarioId();
		
		if (!isValidSession()) {
			return "login";
		}
		clearFieldErrors();
		if(empresa==null || empresa.equals("")) {
			empresa = getSession().getCentroEmpresa();
		}
		
		variable=datosQR;
		this.numeroGuias=  listaRecha.size();
		
		httpServletRequest.getSession().setAttribute("CAUSALES", listMotivos);
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",listaRecha);
		
		
		// Agregar seguimiento
		strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("CAUSALES");
		String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			
		
		listaRecha = (List<GuiaSeguimiento>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
		if (!isValidSession()) {
			return "login";
		}
				
		clearFieldErrors();
		httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
		if(empresa==null || empresa.equals("")) {
			empresa = getSession().getCentroEmpresa();
			
		}
		
		
		if(variable==null || variable.equals("")) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_variable", "La Guia obligatoria");
			return "ccSuburbia";
		}
		if(repartidor==null || repartidor.equals("")) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_repartidor", "El repartidor es obligatorio");
			return "ccSuburbia";
		}
		// Se valida que el repartidor esté activo
		try {
			com.liverpool.fourpl.beans.Usuario datosRepartidor = utilService.getUsuarioById(repartidor);
			if (datosRepartidor == null || !datosRepartidor.getUsuarioEstatus().equals("Activo")) {
				addFieldError("errors", "El repartidor no se encuentra activo");
				return "ccSuburbia";
			}
		} catch (Exception e) {
			addFieldError("errors", "El repartidor no se encuentra activo");
			return "ccSuburbia";
		}
		
		
		if(causal==null || causal.equals("")) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_causalID", "El causal es obligatorio");
			return "ccSuburbia";
		}
		
			
		Motivo currentMotivo = listMotivos.stream()
				  .filter(motivo -> causal.equals(motivo.getCausal()))
				  .findAny()
				  .orElse(null);
		
		
		
		GuiaSeguimiento guiaSeguimientoS = listaRecha.stream()
				  .filter(item -> variable.equals(item.getIdGuia()))
				  .findAny()
				  .orElse(null);
		
		if(guiaSeguimientoS !=null ) {
			addFieldError("errors", "La Guia ya ha sido agregada");
			variable="";
			return "ccSuburbia";
		}
		
		
		
				
        String endPGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA;
        
		Gson gson = new Gson();
	    String jsonStr = new String();
	    ObjectMapper Obj = new ObjectMapper();
	    GuiaRequest guiaQ = new GuiaRequest();
		guiaQ.setTipo("GUIA");
		guiaQ.setValor(variable);
		guiaQ.setEmpresa(Constantes.EMPRESA_SUBURBIA);
		
		String endPConsultaGuia = endPGuia + "/getGuiasByValor";
		ResponseJSon responseObj = guiaService.buscaGuias(guiaQ, strToken, endPConsultaGuia);
		
		
		SimpleDateFormat sdfAlerta = new SimpleDateFormat("yyyyMMdd");
		if(responseObj.getCode().equals("ERR")) {
			addFieldError("errors", responseObj.getMessage());
			return "ccSuburbia";
		}else {
			List<Object> lst = (List<Object>) responseObj.getData();
			
			try {
				if(lst.size() > 0) {
					jsonStr = Obj.writeValueAsString(lst.get(0));
					GuiaResponse guiaP = gson.fromJson(jsonStr, GuiaResponse.class);
					guiaSeguimientoCurrent.setIdGuia(guiaP.getGuiaID());
					guiaSeguimientoCurrent.setReferencia(guiaP.getReferencia());
					guiaSeguimientoCurrent.setFechaCreacion(guiaP.getFechaEstatusTs());
					guiaSeguimientoCurrent.setCentroDestino(guiaP.getDestino());
					guiaSeguimientoCurrent.setCentroOrigen(guiaP.getCentro());
					guiaSeguimientoCurrent.setMotivo(currentMotivo.getMotivoDesc());
					guiaSeguimientoCurrent.setEstatus(guiaP.getEstatus());
					
					String user = user_Login.getUsuarioNombre();				
					Center center= new Center();
					center.setCentroId(guiaP.getCentro());
					center.setCentroEmpresa(guiaP.getEmpresa());
					ResponseJSon responseJSonCen = centrosService.requestCenter(center,
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get", authHeader);
					
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),	getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
						addFieldError("errors", responseJSonCen.getMessage());
						return "ccSuburbia";
					} else {
						jsonStr = Obj.writeValueAsString(responseJSonCen.getData());
						center = gson.fromJson(jsonStr, Center.class);
						guiaSeguimientoCurrent.setCentroOrigen(center.getCentroNombre());
					}
					

				}
				  } catch (IOException e) {
			            e.printStackTrace(); 
			        }
				
		}
		

		
		if((guiaSeguimientoCurrent.getEstatus() == null || guiaSeguimientoCurrent.getEstatus().isEmpty() ) || (user_Login.getCentroId().equals(Constantes.CEDIS_ID_SUBURBIA) && (!guiaSeguimientoCurrent.getEstatus().equals("RECOLECTADO") && !guiaSeguimientoCurrent.getEstatus().equals("LLEGACEDIS"))) ||
				(!user_Login.getCentroId().equals(Constantes.CEDIS_ID_SUBURBIA) && (!guiaSeguimientoCurrent.getEstatus().equals("IMPRESA") && !guiaSeguimientoCurrent.getEstatus().equals("SALECEDIS")))
				) {
			addFieldError("errors", "La guia no se encuentra en un estatus valido para este usuario");
		}else {
			currentStatus=guiaSeguimientoCurrent.getEstatus();
			currentGuia=guiaSeguimientoCurrent.getIdGuia();
			checaStatus();
			listaRecha.add(guiaSeguimientoCurrent);
			numeroGuias++;
		}
		
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",listaRecha);
		variable="";
		return "ccSuburbia";
	}
	
	
	
	public String avanzaEstatus() {
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		List<GuiaSeguimiento> listaRecha = (List<GuiaSeguimiento>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
		List<Motivo> listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("CAUSALES");
		Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		
		
		if (!isValidSession()) {
			return "login";
		}
		
		
		
		
		//clearFieldErrors();

		for(GuiaSeguimiento guia : listaRecha) {
		
		    String endPGuia1 = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+"/PushApi/3pl/cambioEstatusPush";

			EstatusPush estatusPush= new EstatusPush();
			Boolean isCedis=  user_Login.getCentroId().equals(Constantes.CEDIS_ID_SUBURBIA);
			estatusPush.setCode(guia.getEstatus());
			
			
			switch(guia.getEstatus()) {
			  case "IMPRESA":
				  if(!isCedis)
				   estatusPush.setCode("RECOLECTADO");
			  break;
			  case "RECOLECTADO":
				  if(isCedis)
				    estatusPush.setCode("LLEGACEDIS");
			  break;
			  case "LLEGACEDIS":
				  if(isCedis)
				    estatusPush.setCode("SALECEDIS");
			  break;
			  case "SALECEDIS":
				  if(!isCedis)
					estatusPush.setCode("ENTREGADO");
			  break;
			  case "ENTREGADO":
				 	estatusPush.setCode("ENTREGADO");
			  break;
			  
//			  default:
//				  if(!isCedis)
//				      estatusPush.setCode("RECOLECTADO");
//				  else
//					  estatusPush.setCode("LLEGACEDIS");
//				 break;
			}
			
			
			if(!estatusPush.getCode().equals(guia.getEstatus())) {
				estatusPush.setTracking_number(guia.getIdGuia());
				estatusPush.setThirdPL(Constantes.PL3ID_SUBURBIA);
				estatusPush.setUser_autoriza(guia.getRepartidor());
				estatusPush.setId_solicitante(guia.getRepartidor());
				
				Motivo currentMotivo = listMotivos.stream()
						  .filter(motivo -> guia.getMotivo().equals(motivo.getMotivoDesc()))
						  .findAny()
						  .orElse(null);
				estatusPush.setMotivo(currentMotivo.getMotivoId());
				
				
				
				Respuesta3PL respuesta3PL=guiaService.requestPushEstatus(estatusPush,
			    		strToken,endPGuia1 );
				
				if(respuesta3PL.getTipo_respuesta().equals("ERR")) {
					addFieldError("errors", "guia: "+ guia.getIdGuia() +" "+ respuesta3PL.getRespuesta());
				}else {
					addFieldError("OK", "guia: "+ guia.getIdGuia() +" "+ respuesta3PL.getRespuesta());
				}
			}
		}
		listaRecha=new ArrayList<>();
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",listaRecha);
		variable="";
		return "ccSuburbia";
		
		
	}
	
	
	
	
	public  String scaneaGuia(){
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		List<Motivo> listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("CAUSALES");
		List<GuiaSeguimiento> listaRecha = (List<GuiaSeguimiento>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
		Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		this.repartidor=user_Login.getUsuarioId();
		
		if (!isValidSession()) {
			return "login";
		}
		clearFieldErrors();
		if(empresa==null || empresa.equals("")) {
			empresa = getSession().getCentroEmpresa();
		}
		
		variable=datosQR;
		this.numeroGuias=  listaRecha.size();
		
		httpServletRequest.getSession().setAttribute("CAUSALES", listMotivos);
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",listaRecha);
		return "ccSuburbia";
	}
 
	
	
	public String removeGuia() {
		List<Motivo> listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("CAUSALES");
		List<GuiaSeguimiento> listaRecha = (List<GuiaSeguimiento>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
		Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		
		if (!isValidSession()) {
			return "login";
		}
		this.repartidor=user_Login.getUsuarioId();
		
		
		
		int inx=-1;
		for(GuiaSeguimiento guiaSeguimiento:listaRecha) {
			if(guiaSeguimiento.getIdGuia().equals(this.removeGuia)) {
				inx=listaRecha.indexOf(guiaSeguimiento);
			}
		}
		
		if(inx >=0)
			listaRecha.remove(inx);
	
		httpServletRequest.getSession().setAttribute("CAUSALES", listMotivos);
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",listaRecha);
		this.numeroGuias=  listaRecha.size();
		
		
		return "ccSuburbia";	
	}
	
	public String checaStatus() {
		List<Motivo> listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("CAUSALES");
		List<GuiaSeguimiento> listaRecha = (List<GuiaSeguimiento>) httpServletRequest.getSession().getAttribute("LISTA_GUIA");
		Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		this.repartidor=user_Login.getUsuarioId();
		
		clase_estep1="";
		clase_estep2="";
		clase_estep3="";
		clase_estep4="";
		clase_estep5="";
	
		
		if (!isValidSession()) {
			return "login";
		}
		
		switch(this.currentStatus) {
	
		 case "IMPRESA":
			    clase_estep1="active";
		  break;
		  case "RECOLECTADO":
				clase_estep1="active";
				clase_estep2="active";
		  break;
		  case "LLEGACEDIS":
				clase_estep1="active";
				clase_estep2="active";
				clase_estep3="active";
		  break;
		  case "SALECEDIS":
				clase_estep1="active";
				clase_estep2="active";
				clase_estep3="active";
				clase_estep4="active";
		  break;
		  case "ENTREGADO":
				clase_estep1="active";
				clase_estep2="active";
				clase_estep3="active";
				clase_estep4="active";
				clase_estep5="active";
				
		  break;
//		  default:
//			  if( user_Login.getCentroId().equals(Constantes.CEDIS_ID_SUBURBIA)) {
//				   this.currentStatus="LLEGACEDIS";
//				   checaStatus();
//			  }else  {
//				  this.currentStatus="IMPRESA";
//			  }
		  //break;  
		  
		
		}
	
		httpServletRequest.getSession().setAttribute("CAUSALES", listMotivos);
		httpServletRequest.getSession().setAttribute("LISTA_GUIA",listaRecha);
		this.numeroGuias=  listaRecha.size();
		
		
		return "ccSuburbia";
	}
	

	public String getVariable() {
		return variable;
	}

	public void setVariable(String variable) {
		this.variable = variable;
	}

	public String getRepartidor() {
		return repartidor;
	}

	public void setRepartidor(String repartidor) {
		this.repartidor = repartidor;
	}

	public String getCausal() {
		return causal;
	}

	public void setCausal(String causal) {
		this.causal = causal;
	}

	public String getEmpresa() {
		return empresa;
	}

	public void setEmpresa(String empresa) {
		this.empresa = empresa;
	}

	public List<GuiaSeguimiento> getListaRecha() {
		return listaRecha;
	}

	public void setListaRecha(List<GuiaSeguimiento> listaRecha) {
		this.listaRecha = listaRecha;
	}

	public String getDatosQR() {
		return datosQR;
	}

	public void setDatosQR(String datosQR) {
		this.datosQR = datosQR;
	}

	public GuiaSeguimiento getGuiaSeguimientoCurrent() {
		return guiaSeguimientoCurrent;
	}

	public void setGuiaSeguimientoCurrent(GuiaSeguimiento guiaSeguimientoCurrent) {
		this.guiaSeguimientoCurrent = guiaSeguimientoCurrent;
	}

	public String getCurrentGuia() {
		return currentGuia;
	}

	public void setCurrentGuia(String currentGuia) {
		this.currentGuia = currentGuia;
	}

	public String getCurrentStatus() {
		return currentStatus;
	}

	public void setCurrentStatus(String currentStatus) {
		this.currentStatus = currentStatus;
	}

	public String getClase_estep1() {
		return clase_estep1;
	}

	public void setClase_estep1(String clase_estep1) {
		this.clase_estep1 = clase_estep1;
	}

	public String getClase_estep2() {
		return clase_estep2;
	}

	public void setClase_estep2(String clase_estep2) {
		this.clase_estep2 = clase_estep2;
	}

	public String getClase_estep3() {
		return clase_estep3;
	}

	public void setClase_estep3(String clase_estep3) {
		this.clase_estep3 = clase_estep3;
	}

	public String getClase_estep4() {
		return clase_estep4;
	}

	public void setClase_estep4(String clase_estep4) {
		this.clase_estep4 = clase_estep4;
	}

	public Motivo getCurrentCausal() {
		return currentCausal;
	}

	public void setCurrentCausal(Motivo currentCausal) {
		this.currentCausal = currentCausal;
	}

	public Integer getNumeroGuias() {
		return numeroGuias;
	}

	public void setNumeroGuias(Integer numeroGuias) {
		this.numeroGuias = numeroGuias;
	}

	public String getRemoveGuia() {
		return removeGuia;
	}

	public void setRemoveGuia(String removeGuia) {
		this.removeGuia = removeGuia;
	}

	
	
	
	
	
	
	

}