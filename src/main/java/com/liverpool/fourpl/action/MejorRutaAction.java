package com.liverpool.fourpl.action;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.liverpool.fourpl.beans.Bitacora;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.RequestApp;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.guia.Destinatario;
import com.liverpool.fourpl.beans.guia.Estatus;
import com.liverpool.fourpl.beans.guia.Geolocalizacion;
import com.liverpool.fourpl.beans.guia.GuiasRuta;
import com.liverpool.fourpl.beans.guia.Ruta;
import com.liverpool.fourpl.beans.guia.RutaUsuario;
import com.liverpool.fourpl.beans.guia.TotGuiaUsuario;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.UtilidadesBeans;
import com.liverpool.fourpl.varios.Notificacion;

class MejorRutaAction extends BaseAction {
	
	private static final long serialVersionUID = 4126043846787236873L;
	
	@Autowired
	private TrackingService trackingService;
	
	private String idcompuesto;
	private String empresa;
	private String centro;
	private String pl3id;
	private String zona;
	private String repartidor;
	private String fechaCal;
	private String fecini;
	private String tipoBusqueda;
	private String usuarioid;
	
	private String rutasPoli;
	private String geolocalizacion;
	private String marcadores;
	private String aGuias;
	private boolean mostrarPrior;
	private boolean mostrarCambioRuta;
	
	private String linkAndroid;
	private String linkiOS;
	private String linkHarmony;
	
	SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	SimpleDateFormat csdf = new SimpleDateFormat("yyyy-MM-dd");
	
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

	public String getFechaCal() {
		return fechaCal;
	}

	public void setFechaCal(String fechaCal) {
		this.fechaCal = fechaCal;
	}

	public String getFecini() {
		return fecini;
	}

	public void setFecini(String fecini) {
		this.fecini = fecini;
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

	public String getRutasPoli() {
		return rutasPoli;
	}

	public void setRutasPoli(String rutasPoli) {
		this.rutasPoli = rutasPoli;
	}

	public String getGeolocalizacion() {
		return geolocalizacion;
	}

	public void setGeolocalizacion(String geolocalizacion) {
		this.geolocalizacion = geolocalizacion;
	}

	public String getMarcadores() {
		return marcadores;
	}

	public void setMarcadores(String marcadores) {
		this.marcadores = marcadores;
	}

	public String getaGuias() {
		return aGuias;
	}

	public void setaGuias(String aGuias) {
		this.aGuias = aGuias;
	}

	public boolean isMostrarPrior() {
		return mostrarPrior;
	}

	public void setMostrarPrior(boolean mostrarPrior) {
		this.mostrarPrior = mostrarPrior;
	}

	public boolean isMostrarCambioRuta() {
		return mostrarCambioRuta;
	}

	public void setMostrarCambioRuta(boolean mostrarCambioRuta) {
		this.mostrarCambioRuta = mostrarCambioRuta;
	}

	public String getLinkAndroid() {
		return linkAndroid;
	}

	public void setLinkAndroid(String linkAndroid) {
		this.linkAndroid = linkAndroid;
	}

	public String getLinkiOS() {
		return linkiOS;
	}

	public void setLinkiOS(String linkiOS) {
		this.linkiOS = linkiOS;
	}

	public String getLinkHarmony() {
		return linkHarmony;
	}

	public void setLinkHarmony(String linkHarmony) {
		this.linkHarmony = linkHarmony;
	}

	public String descargaApp() {
		String res = "descargaApp";
		
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		
		linkAndroid = getStrEndPoint(Constantes.URL_ANDROID);
		linkiOS = getStrEndPoint(Constantes.URL_IOS);
		linkHarmony = getStrEndPoint(Constantes.URL_HARMONY);
		
		return res;
	}
	
	public String initMejorRuta() {
		String res = "mejorruta";
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		
		this.limpiaSesiones();
		
		if(empresa==null || empresa.equals("")) {
			empresa = getSession().getCentroEmpresa();
		}
		
		llenaListas(strToken, empresa);
		
		return res;
	}
	
	public String consultarMejorRuta() {
		String res = "mejorruta";
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		
		this.limpiaSesiones();
		
		if(isAdmin()) {
			if(empresa==null || empresa.isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_empresaID", "Empresa obligatorio");
				return res;
			}
		}else {
			if(empresa==null || empresa.equals("")) {
				empresa = getSession().getCentroEmpresa();
			}
		}
		llenaListas(strToken, empresa);
		try {
			String idCompuestoNew = "";
			if (idcompuesto != null && !idcompuesto.isEmpty()) {
				@SuppressWarnings("unchecked")
				List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
				boolean existe = false;
				for(Center cen : lstc) {
					if(cen.getCentroNombre().toUpperCase().equals(idcompuesto.toUpperCase())) {
						existe = true;
						idCompuestoNew = cen.getIdcompuesto();
						break;
					}
				}
				if(existe) {
					String[] separa = idCompuestoNew.split(",");
					empresa = separa[0];
					centro = separa[1];
				}else {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_centro", "Seleccione un Centro v\u00e1lido de la lista");
					return res;
				}
			}
			
			if(fechaCal==null || fechaCal.equals("")) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_fecini", "Fecha obligatorio");
				return res;
			}else {
				fecini = sdf.format(csdf.parse(fechaCal));
			}
			
			GuiaRequest guiaQ = new GuiaRequest();
			guiaQ.setCentro(centro);
			guiaQ.setEmpresa(empresa);
			guiaQ.setPl3(pl3id);
			guiaQ.setFecini(fecini);
			guiaQ.setZona(zona);
			if(repartidor!=null) {
				repartidor = repartidor.toUpperCase();
			}
			guiaQ.setRepartidor(repartidor);
			guiaQ.setTipo(tipoBusqueda);
			
			//busca la informacion en base a datos capturados
			String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/consultaGuiasRepartidor";
			//endPoint = "http://localhost:8081/MejorRutaApi/4pl/mr/consultaGuiasRepartidor";
			ResponseJSon responseJSon = trackingService.postGuiaRequest(guiaQ, endPoint, getStrToken());
			if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0 ||
					responseJSon.getCode().compareTo(Constantes.RESPONSE_WARNING) == 0) {
				List<RutaUsuario> lstruta = trackingService.castResponseJSonRU(responseJSon);
				httpServletRequest.getSession().setAttribute("SESION_BUSQUEDA_COMPLETA", lstruta);
				
				List<RutaUsuario> lstUsuarios = new ArrayList<RutaUsuario>();
				List<Destinatario> lstdes = new ArrayList<Destinatario>();
				//solo busca el cabecero
				if(lstruta != null && lstruta.size()>0) {
					int noExitosas = 0, noGuias = 0;
					for(int i=0; i<lstruta.size(); i++) {
						RutaUsuario ruA = lstruta.get(i); 
						RutaUsuario rusm1 = null;
						if(i<lstruta.size()-1) {
							rusm1 = lstruta.get(i+1);
						}
						
						noGuias++;
						if(ruA.getDes().getEstatus().equals(Constantes.ESTATUS_ENTREGADA)) {
							noExitosas++;
						}
						
						lstdes.add(ruA.getDes());
						
						//control de guias por usuario
						if( rusm1==null || ruA.getUsuarioid()!=null && !ruA.getUsuarioid().equals(rusm1.getUsuarioid()) ) {
							RutaUsuario ru = new RutaUsuario();
							ru.setNoExitosas(noExitosas);
							ru.setNoGuias(noGuias);
							ru.setVehiculo(ruA.getVehiculo());
							ru.setUsuarioid(ruA.getUsuarioid());
							ru.setLstruta(ruA.getLstruta());
							ru.setGeolocalizacion(ruA.getGeolocalizacion());
							ru.setLstest(ruA.getLstest());
							ru.setLstdes(lstdes);
							lstUsuarios.add(ru);
							
							//limpia lista destinatarios (guias) para siguiente Usuario
							lstdes = new ArrayList<Destinatario>();
							
							noGuias = 0;
							noExitosas = 0;
						}
					}
					httpServletRequest.getSession().setAttribute("SESION_USUARIOS_CAB", lstUsuarios);
				}
			}else {
				addFieldError("errors", responseJSon.getMessage());
				return res;
			}
		}catch(Exception ex) {
			ex.printStackTrace();
			addFieldError("errors", ex.getMessage());
			return res;
		}
		
		return res;
	}
	
	public String seleccionarUsuario() {
		String res = "mejorruta";
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		
		if(isAdmin()) {
			if(empresa==null || empresa.isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_empresaID", "Empresa obligatorio");
				return res;
			}
		}else {
			if(empresa==null || empresa.equals("")) {
				empresa = getSession().getCentroEmpresa();
			}
		}
		
		marcadores = "";
		try {
			GuiaRequest guiaQ = new GuiaRequest();
			guiaQ.setCentro(centro);
			guiaQ.setEmpresa(empresa);
			guiaQ.setPl3(pl3id);
			guiaQ.setFecini(fecini);
			guiaQ.setZona(zona);
			if(repartidor!=null) {
				repartidor = repartidor.toUpperCase();
			}
			guiaQ.setRepartidor(repartidor);
			guiaQ.setTipo(tipoBusqueda);
			
			//bandera para funcionamiento del cambio de ruta
			String sCambioRuta = "";
			try{
				sCambioRuta = getStrEndPoint("4PL.HABILITA.CAMBIO.RUTA");
			}catch(Exception e) {
				sCambioRuta = "SI";
			}
			this.mostrarCambioRuta = false;
			if(sCambioRuta.equals("SI")) {
				this.mostrarCambioRuta = true;
			}
			
			//busca la informacion en base a datos capturados
			String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/consultaGuiasRepartidor";
			//endPoint = "http://localhost:8081/MejorRutaApi/4pl/mr/consultaGuiasRepartidor";
			ResponseJSon responseJSon = trackingService.postGuiaRequest(guiaQ, endPoint, getStrToken());
			List<RutaUsuario> lstruta = new ArrayList<>();
			if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0 ||
					responseJSon.getCode().compareTo(Constantes.RESPONSE_WARNING) == 0) {
				lstruta = trackingService.castResponseJSonRU(responseJSon);
				httpServletRequest.getSession().setAttribute("SESION_BUSQUEDA_COMPLETA", lstruta);
			}
			if(lstruta != null && lstruta.size()>0) {
				int noGuiasRecol=0, noGExitosas=0, noVisit = 0, noProces=0, noPorVis=0, noDevueltas=0;
				float fEfectividad = 0f;
				List<Destinatario> lstUsuarioGuias = new ArrayList<>();
				List<Destinatario> lstUsuarioGuiasFin = new ArrayList<>();
				
				for(int i=0; i<lstruta.size(); i++) {
					RutaUsuario ruA = lstruta.get(i);
					if(this.usuarioid.equals(ruA.getUsuarioid())) {
						Date fechaRecoleccion = new Date();
						noGuiasRecol++;
						long minutos = ruA.getDes().getTiempo_ruta() / 60;
						ruA.getDes().setTiempo_ruta(minutos);
						
						List<Estatus> lstest = ruA.getLstest();
						Estatus ultimo = lstest.get(lstest.size()-1);
						Estatus entregada = 
								lstest.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_ENTREGADA))
								.findAny()
								.orElse(null);
						Estatus devuelta =
								lstest.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_DEVUELTA))
								.findAny()
								.orElse(null);
						Estatus noentregada =
								lstest.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_NOENTREGADA))
								.findAny()
								.orElse(null);
						boolean enruta = false;
						for(Estatus oEstatus : lstest){
							Calendar cal = Calendar.getInstance();
							cal.setTimeInMillis(oEstatus.getGuiaEstatusFecha());
							Date dia = new Date(cal.getTimeInMillis());
							String sdia = sdf.format(dia);
							if(oEstatus.getGuiaEstatus3PL().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_ENRUTA) && sdia.equals(this.fecini)	&&
									ultimo.getGuiaEstatus3PL().equals(oEstatus.getGuiaEstatus3PL())) {
								enruta = true;
							}
							if(oEstatus.getGuiaEstatus3PL().equals(com.liverpool.fourpl.util.Constantes.ESTATUS_RECOLECTADA) && sdia.equals(this.fecini)) {
								fechaRecoleccion = dia;
							}
						};
						
						String isColor="V";
						if(entregada!=null && ultimo.getGuiaEstatus3PL().equals(entregada.getGuiaEstatus3PL())) {
							isColor = "V";
							noGExitosas++;
						}else if(devuelta!=null && ultimo.getGuiaEstatus3PL().equals(devuelta.getGuiaEstatus3PL())) {
							isColor = "R";
							noDevueltas++;
						}else if(noentregada!=null && ultimo.getGuiaEstatus3PL().equals(noentregada.getGuiaEstatus3PL())) {
							isColor = "R";
						}else if(enruta) {
							noProces++;
							isColor = "R";
						}
						
						//Separa las guias entregadas y devueltas
						if((entregada!=null && ultimo.getGuiaEstatus3PL().equals(entregada.getGuiaEstatus3PL())) ||
								devuelta!=null && ultimo.getGuiaEstatus3PL().equals(devuelta.getGuiaEstatus3PL())) {
							lstUsuarioGuiasFin.add(ruA.getDes());
						}else {
							lstUsuarioGuias.add(ruA.getDes());
						}
						
						//geoposiciones de las guias
//						marcadores = marcadores + ruA.getGuiaid() + "," + ruA.getDes().getOrderID() + "," + isColor  + "," + ruA.getDes().getLat_cliente() + "," + ruA.getDes().getLng_cliente() + ";";
						marcadores = marcadores + ruA.getGuiaid() + "," + ruA.getDes().getOrderID() + "," + isColor  + "," + ruA.getDes().getGuiaEstatusLatitudDes() + "," + ruA.getDes().getGuiaEstatusLongitudDeS() + "," + ruA.getDes().getLat_cliente() + "," + ruA.getDes().getLng_cliente() +";";

						//ruta google
						if(ruA.getDes().getOrderID() > 0) {
							rutasPoli="";
							for(Ruta rut: ruA.getLstruta()) {
								rutasPoli = rutasPoli + rut.getRuta() + ",";
							}
							if(rutasPoli!=null && !rutasPoli.isEmpty()) {
								rutasPoli =  rutasPoli.substring(0, rutasPoli.length()-1);
								rutasPoli = rutasPoli.replace("\\", "\\\\");
							}
							
							//geolocalizacion vehiculo
							geolocalizacion =ruA.getGeolocalizacion();
						}
						
						//mostrar boton de actualizar ruta
						mostrarPrior = true;
						Date fechaDia = sdf.parse( sdf.format(new Date()) );
						if(fechaRecoleccion.compareTo(fechaDia) < 0) {
							mostrarPrior = false;
						}
					}
				}
				
				if(marcadores!=null && !marcadores.isEmpty()) {
					marcadores = marcadores.substring(0,marcadores.length()-1);
				}

				//totales y variables
				noVisit = noGExitosas + noDevueltas;
				noPorVis = noGuiasRecol - noVisit;
				
				TotGuiaUsuario tgu = new TotGuiaUsuario();
				tgu.setEntregadasRecolectadas(noGuiasRecol);
				tgu.setEntregadasExitosas(noGExitosas);
				tgu.setSitiosVisitados(noVisit);
				tgu.setSitiosPorVisitar(noPorVis);
				tgu.setEnProceso(noProces);
				
				fEfectividad = ( (float)noGExitosas / (float)noGuiasRecol ) * 100.00f;
				String efectividadRuta = String.format("%.0f%%", fEfectividad);
				tgu.setEfectividadRuta(efectividadRuta);
				
				httpServletRequest.getSession().setAttribute("SESION_RUTA_USU_FIN", lstUsuarioGuiasFin);
				httpServletRequest.getSession().setAttribute("SESION_RUTA_USU", lstUsuarioGuias);
				httpServletRequest.getSession().setAttribute("SESION_RUTA_DETALLE", tgu);
				httpServletRequest.getSession().setAttribute("SESION_MEJOR_RUTA", rutasPoli);
				httpServletRequest.getSession().setAttribute("SESION_RUTA_COOR", geolocalizacion);
				httpServletRequest.getSession().setAttribute("SESION_COOR_GUIAS", marcadores);
			}
		}catch(Exception ex) {
			ex.printStackTrace();
			addFieldError("errors", ex.getMessage());
		}
		return res;
	}
	
	public String modificaPrioridad() {
		String res = "mejorruta";
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		try {
			if(empresa==null || empresa.equals("")) {
				empresa = getSession().getCentroEmpresa();
			}
			llenaListas(strToken, empresa);
			
			@SuppressWarnings("unchecked")
			List<RutaUsuario> lstruta = (List<RutaUsuario>) httpServletRequest.getSession().getAttribute("SESION_BUSQUEDA_COMPLETA");
			String pl3id = "", b64Guias = "";
			if(lstruta.size()>0) {
				RutaUsuario ru = lstruta.stream().filter(oru -> oru.getUsuarioid().equals(this.usuarioid))
						.findAny()
						.orElse(null);
				try {
					pl3id = ru.getDes().getPl3id();
					empresa = ru.getDes().getCentroEmpresa();
					
					mostrarPrior = true;
					Date fechaCrea = sdf.parse( sdf.format(df.parse(ru.getDes().getDes_fecha_creacion())) );
					Date fechaDia = sdf.parse( sdf.format(new Date()) );
					if(fechaCrea.compareTo(fechaDia) < 0) {
						mostrarPrior = false;
					}
				}catch(Exception e) {
					e.printStackTrace();
				}
			}
			if(!aGuias.isEmpty()) {
				aGuias = aGuias.substring(0, aGuias.length()-1);
				b64Guias = UtilidadesBeans.transformaStringtoB64(aGuias);
			}
			
			//busca la informacion en base a datos capturados
			String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/cambioRuta";
			String endPointN = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/addNotificacion";
			String endPointG = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/geolocalizacion";
			//endPoint = "http://localhost:8081/MejorRutaApi/4pl/mr/cambioRuta";
			//endPointN = "http://localhost:8081/MejorRutaApi/4pl/mr/addNotificacion";
			//endPointG = "http://localhost:8081/MejorRutaApi/4pl/mr/geolocalizacion";
			
			RequestApp ra = new RequestApp();
			ra.setId_usuario(this.usuarioid);
			ra.setLista_guias(b64Guias);
			ra.setId_3pl(pl3id);
			ra.setUser_autoriza(getSession().getUsuarioId());
			ra.setFecha(sdf.format(new Date()));
			
			ResponseJSon rs = trackingService.postRequestApp(ra, endPointG, getStrToken());
			if(rs.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				Gson gson = new Gson();
			    String jsonStr = new String();
			    ObjectMapper Obj = new ObjectMapper();
				Object obj = (Object) rs.getData();
				Geolocalizacion geo = new Geolocalizacion();
				try {
					jsonStr = Obj.writeValueAsString(obj);
					geo = gson.fromJson(jsonStr, Geolocalizacion.class);
				}catch(Exception ex) {}
				String[] arrCoor = geo.getGeolocalizacion().split(";");
				String[] latlng = arrCoor[arrCoor.length-1].split(","); 
				ra.setLat_origen(latlng[0]);
				ra.setLng_origen(latlng[1]);
			}else {
				String guia = aGuias.split(",")[0];
				RutaUsuario ru = lstruta.stream().filter(ruta -> ruta.getGuiaid().equals(guia))
						.findAny()
						.orElse(null);
				ra.setLat_origen(ru.getDes().getLat_cliente());
				ra.setLng_origen(ru.getDes().getLng_cliente());
			}
			
			GuiasRuta gr = trackingService.postRequestApp1(ra, endPoint, getStrToken());
			if(gr!=null && gr.getCode()!=null && !gr.getCode().equals(Constantes.RESPONSE_ERR)) {
				if(gr.getCode().compareTo(Constantes.RESPONSE_OK) != 0) {
					addFieldError("errors", gr.getCode() + "-" + gr.getMessage());
				}	
				List<Destinatario> lstUsuarioGuias = new ArrayList<>();
				List<Destinatario> lstUsuarioGuiasFin = new ArrayList<>();
				
				for(Destinatario des : gr.getGuiasruta()) {
					//Separa las guias entregadas y devueltas
					if(des.getEstatus().equals(Constantes.ESTATUS_ENTREGADA) || 
							des.getEstatus().equals(Constantes.ESTATUS_DEVUELTA)) {
						lstUsuarioGuiasFin.add(des);
					}else {
						lstUsuarioGuias.add(des);
					}
				}
				
				rutasPoli="";
				for(Ruta rut: gr.getRutas()) {
					rutasPoli = rutasPoli + rut.getRuta() + ",";
				}
				if(rutasPoli!=null && !rutasPoli.isEmpty()) {
					rutasPoli =  rutasPoli.substring(0, rutasPoli.length()-1);
				}
				geolocalizacion = (String) httpServletRequest.getSession().getAttribute("SESION_RUTA_COOR");
				marcadores = (String) httpServletRequest.getSession().getAttribute("SESION_COOR_GUIAS");
				
				httpServletRequest.getSession().setAttribute("SESION_RUTA_USU_FIN", lstUsuarioGuiasFin);
				httpServletRequest.getSession().setAttribute("SESION_RUTA_USU", lstUsuarioGuias);
				httpServletRequest.getSession().setAttribute("SESION_MEJOR_RUTA", rutasPoli);
				httpServletRequest.getSession().setAttribute("SESION_RUTA_COOR", geolocalizacion);
				httpServletRequest.getSession().setAttribute("SESION_COOR_GUIAS", marcadores);
				
				//Guarda la notificacion
				Notificacion not = new Notificacion();
				not.setBandera("0");
				not.setDescargado("0");
				not.setEmpresa(empresa);
				not.setPl3id(pl3id);
				not.setUsuario(usuarioid);
				not.setUsuario_creacion(getSession().getUsuarioId());
				not.setDescripcion(Constantes.NOTIF_DESCRIPCION);
				trackingService.postNotificacion(not, endPointN, getStrToken());
			}else {
				addFieldError("errors", gr.getCode() + "-" + gr.getMessage());
				httpServletRequest.getSession().setAttribute("SESION_MEJOR_RUTA", rutasPoli);
				httpServletRequest.getSession().setAttribute("SESION_RUTA_COOR", geolocalizacion);
				httpServletRequest.getSession().setAttribute("SESION_COOR_GUIAS", marcadores);
			}
		}catch(Exception ex) {
			ex.printStackTrace();
			addFieldError("errors", ex.getMessage());
		}
		return res;
	}
	
	public String historiaRuta() {
		String res = "mejorruta";
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		try {
			if(empresa==null || empresa.equals("")) {
				empresa = getSession().getCentroEmpresa();
			}
			llenaListas(strToken, empresa);
			
			@SuppressWarnings("unchecked")
			List<RutaUsuario> lstruta = (List<RutaUsuario>) httpServletRequest.getSession().getAttribute("SESION_BUSQUEDA_COMPLETA");
			String ids = "";
			if(lstruta.size()>0) {
				RutaUsuario ru = lstruta.get(0);
				pl3id = ru.getDes().getPl3id();
				empresa = ru.getDes().getCentroEmpresa();
				
				mostrarPrior = true;
				Date fechaCrea = sdf.parse( sdf.format(df.parse(ru.getDes().getDes_fecha_creacion())) );
				Date fechaDia = sdf.parse( sdf.format(new Date()) );
				if(fechaCrea.compareTo(fechaDia) < 0) {
					mostrarPrior = false;
				}
				
				//ids
				ids = ru.getIdsBitacora();
			}
			
			//busca la informacion en base a datos capturados
			String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/historiaRuta";
			//endPoint = "http://localhost:8081/MejorRutaApi/4pl/mr/historiaRuta";
			
			RequestApp ra = new RequestApp();
			ra.setLista_guias(ids);
			
			geolocalizacion = (String) httpServletRequest.getSession().getAttribute("SESION_RUTA_COOR");
			rutasPoli = (String) httpServletRequest.getSession().getAttribute("SESION_MEJOR_RUTA");
			marcadores = (String) httpServletRequest.getSession().getAttribute("SESION_COOR_GUIAS");
			
			ResponseJSon rs = trackingService.postRequestApp(ra, endPoint, strToken);
			if(rs.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				List<Bitacora> lst = trackingService.castResponseJSonBit(rs);
				httpServletRequest.getSession().setAttribute("SESION_BITACORA_RUTAS", lst);
			}else {
				addFieldError("errors", rs.getCode() + "-" + rs.getMessage());
			}
		}catch(Exception ex) {
			ex.printStackTrace();
			addFieldError("errors", ex.getMessage());
		}
		return res;
	}
	
	public String obtenerCentros3PL() {
		String res = "mejorruta";
		
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(!isValidSession()) {
			res = "login";
			return res;
		}
		
		llenaListas(strToken, empresa);
		return res;
	}
	
	private void limpiaSesiones() {
		httpServletRequest.getSession().setAttribute("SESION_BUSQUEDA_COMPLETA", null);
		httpServletRequest.getSession().setAttribute("SESION_USUARIOS_CAB", null);
		httpServletRequest.getSession().setAttribute("SESION_RUTA_USU_FIN", null);
		httpServletRequest.getSession().setAttribute("SESION_RUTA_USU", null);
		httpServletRequest.getSession().setAttribute("SESION_RUTA_DETALLE", null);
		httpServletRequest.getSession().setAttribute("SESION_MEJOR_RUTA", null);
		httpServletRequest.getSession().setAttribute("SESION_RUTA_COOR", null);
		httpServletRequest.getSession().setAttribute("SESION_BITACORA_RUTAS", null);
		httpServletRequest.getSession().setAttribute("SESION_COOR_GUIAS", null);
	}
}
