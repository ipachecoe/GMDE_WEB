package com.liverpool.fourpl.action;

import org.springframework.beans.factory.annotation.Autowired;

import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.varios.Performance;

class PerformanceAction extends BaseAction {
	
	private static final long serialVersionUID = 4126043846787236873L;
	
	@Autowired
	private TrackingService trackingService;
	
	private String idcompuesto;
	private String empresa;
	private String centro;
	private String pl3id;
	private String zona;
	private String repartidor;
	private String fecini;
	private String fecfin;
	private String tipoBusqueda;
	private String usuarioid;
	private Performance pf;
	
	public String getIdcompuesto() {
		return idcompuesto;
	}

	public void setIdcompuesto(String idcompuesto) {
		this.idcompuesto = idcompuesto;
	}

	public String getEmpresa() {
		return empresa;
	}

	public void setEmpresa(String empresa) {
		this.empresa = empresa;
	}

	public String getCentro() {
		return centro;
	}

	public void setCentro(String centro) {
		this.centro = centro;
	}

	public String getPl3id() {
		return pl3id;
	}

	public void setPl3id(String pl3id) {
		this.pl3id = pl3id;
	}

	public String getZona() {
		return zona;
	}

	public void setZona(String zona) {
		this.zona = zona;
	}

	public String getRepartidor() {
		return repartidor;
	}

	public void setRepartidor(String repartidor) {
		this.repartidor = repartidor;
	}

	public String getFecini() {
		return fecini;
	}

	public void setFecini(String fecini) {
		this.fecini = fecini;
	}

	public String getFecfin() {
		return fecfin;
	}

	public void setFecfin(String fecfin) {
		this.fecfin = fecfin;
	}

	public String getTipoBusqueda() {
		return tipoBusqueda;
	}

	public void setTipoBusqueda(String tipoBusqueda) {
		this.tipoBusqueda = tipoBusqueda;
	}

	public String getUsuarioid() {
		return usuarioid;
	}

	public void setUsuarioid(String usuarioid) {
		this.usuarioid = usuarioid;
	}

	public Performance getPf() {
		return pf;
	}

	public void setPf(Performance pf) {
		this.pf = pf;
	}

	public String initPerformance() {
		String res = "performance";
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		
		
		if(empresa==null || empresa.equals("")) {
			empresa = getSession().getCentroEmpresa();
		}
		llenaListas(strToken, empresa);
		
		return res;
	}
	
	public String buscaPerformance() {
		String res = "performance";
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PERFORMANCE)+Constantes.ENDPOINT_PERFORMANCE + "/performanceUsuario";
		//endPoint = "http://localhost:8081/PerformanceApi/3pl/performanceUsuario";
		llenaListas(strToken, empresa);
		
		//valida campos
		if(repartidor==null || repartidor.equals("")) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_repartidor", "Repartidor obligatorio");
			return res;
		}
		if(fecini==null || fecini.equals("")) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_fecini", "Fecha inicio obligatorio");
			return res;
		}
		if(fecfin==null || fecfin.equals("")) {
			addFieldError("errors", "Capture campos obligatorios");
			addFieldError("err_fecfin", "Fecha fin obligatorio");
			return res;
		}
		
		//Busca performance de usuario con datos proporcionados
		Performance per = new Performance();
		per.setId_usuario(repartidor.toUpperCase());
		per.setFecini(fecini);
		per.setFecfin(fecfin);
		
		pf = trackingService.postPerformance(per, endPoint, strToken);
		if(pf==null || pf.getCode().compareTo(Constantes.RESPONSE_OK) != 0) {
			addFieldError("errors", "No existe informaci\u00f3n");
			pf = null;
		}
		
		return res;
	}
	
	public String obtenerCentros3PL() {
		String res = "performance";
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		
		llenaListas(strToken, empresa);
		return res;
	}
}
