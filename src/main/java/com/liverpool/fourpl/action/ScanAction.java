package com.liverpool.fourpl.action;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.zxing.WriterException;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiaResponse;
import com.liverpool.fourpl.beans.MensajeNotificacion;
import com.liverpool.fourpl.beans.MensajeNotificacionMail;
import com.liverpool.fourpl.beans.MensajeNotificacionMail.CtxMail;
import com.liverpool.fourpl.beans.MensajeNotificacionPhone;
import com.liverpool.fourpl.beans.RequestApp;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.guia.Destinatario;
import com.liverpool.fourpl.beans.guia.GuiasRuta;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UserService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.QRCodeGenerator;
import com.liverpool.fourpl.util.UtilidadesBeans;
import com.liverpool.fourpl.util.Utils;

@SuppressWarnings("all")
public class ScanAction extends BaseAction{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -6842792733614175211L;
	private String tipoBusqueda;
	private String datosQR;
	private String id_usuario;
	private String id_3pl;
	private String guia;
	private boolean muestraQR;
	private String qrArray;
	private String qrImage;
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmSS");
	
	@Autowired(required=false)
	@Qualifier("usuarioSingleton")
	private Usuario usuario;
	
	@Autowired
	private TrackingService trackingService;
	
	@Autowired
	private CentrosService centrosService;
	
	@Autowired 
	private GuiaService guiaService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	UtilService utilService;
	
	@Autowired
	UtilService service_bitacora;

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
	
	public String getTipoBusqueda() {
		return tipoBusqueda;
	}

	public void setTipoBusqueda(String tipoBusqueda) {
		this.tipoBusqueda = tipoBusqueda;
	}

	public String getDatosQR() {
		return datosQR;
	}

	public void setDatosQR(String datosQR) {
		this.datosQR = datosQR;
	}

	public String getId_usuario() {
		return id_usuario;
	}

	public void setId_usuario(String id_usuario) {
		this.id_usuario = id_usuario;
	}

	public String getId_3pl() {
		return id_3pl;
	}

	public void setId_3pl(String id_3pl) {
		this.id_3pl = id_3pl;
	}

	public String getGuia() {
		return guia;
	}

	public void setGuia(String guia) {
		this.guia = guia;
	}

	public boolean getMuestraQR() {
		return muestraQR;
	}

	public void setMuestraQR(boolean muestraQR) {
		this.muestraQR = muestraQR;
	}

	public String getQrArray() {
		return qrArray;
	}

	public void setQrArray(String qrArray) {
		this.qrArray = qrArray;
	}
	
	public String getQrImage() {
		return qrImage;
	}
	
	public void setQrImage(String img) {
		this.qrImage = img;
	}

	public String initScan() {
		String res = "escanearqr";
		if(!isValidSession()) {
			res = "login";
		}
		return res;
	}
	
	public String evaluarDatosQR() {
		String res = "escanearqr";
		if(isValidSession()) {
			httpServletRequest.getSession().setAttribute("SESION_LIST_DESTINATARIOS", null);
			
			this.muestraQR = false;
			
			if(datosQR==null || datosQR.isEmpty()) {
				addFieldError("errors", "El QR no contiene informaci\u00f3n.");
				return res;
			}
			
			try {
				String[] info = datosQR.split("&");
				id_usuario = info[0].replace("id_usuario=", "");
				id_3pl = info[1].replace("id_3pl=", "");
				String b64guias = info[2].replace("lista_guias=", "");
				
				String[] aGuias = UtilidadesBeans.transformaB64toString(b64guias).split(",");
				
				//validacion del usuario en sesion
				if(!isAdmin() && !hasPrivilege("Otros", "ESC-QR")) {
					addFieldError("errors", "Usuario sin autorizaci\u00f3n.");
					return res;
				}
				if(hasPrivilege("Otros", "ESC-QR")) {
					for(String guia : aGuias) {
						String centroGuia = guia.substring(5,9);
						String centroOp = getSession().getCentroId();
						if(!centroGuia.equals(centroOp)) {
							addFieldError("errors", "Centro del usuario autorizador no corresponde a la guia: " + guia);
							return res;
						}
					}
				}
				
				RequestApp ra = new RequestApp();
				ra.setUser_autoriza(getSession().getUsuarioId());
				ra.setId_usuario(id_usuario);
				ra.setId_3pl(id_3pl);
				ra.setLista_guias(b64guias);
				
				if(tipoBusqueda.toLowerCase().equals("recolec")) {
					//invoca MS para recoleccion
					String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/recolectar";
					ResponseJSon responseJSon = trackingService.postRequestApp(ra, endPoint, getStrToken());
					if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0 ||
							responseJSon.getCode().compareTo(Constantes.RESPONSE_WARNING) == 0) {
						
						GuiasRuta gr = trackingService.castResponseJSonGRu(responseJSon);
						if(gr != null) {
							httpServletRequest.getSession().setAttribute("SESION_LIST_DESTINATARIOS", gr.getGuiasruta());
						}
					}else {
						addFieldError("errors", responseJSon.getMessage());
						return res;
					}
					res = "recoleccionqr";
				}else if(tipoBusqueda.toLowerCase().equals("devoluc")) {
					//invoca MS para devolver
					String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/devolver";
					//endPoint = "http://localhost:8081/MejorRutaApi/4pl/mr/devolver";
					ResponseJSon responseJSon = trackingService.postRequestApp(ra, endPoint, getStrToken());
					if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0 ||
							responseJSon.getCode().compareTo(Constantes.RESPONSE_WARNING) == 0) {
						
						GuiasRuta gr = trackingService.castResponseJSonGRu(responseJSon);
						List<Destinatario> lstAll = new ArrayList<>();
						if(gr != null) {
							String guiasEx = "", guiasERR = "";
							boolean success=false, fail=false;
							
							//correctas
							if(gr.getGuiasruta().size()>0) {
								lstAll.addAll(gr.getGuiasruta());
								success=true;
								for(Destinatario des : gr.getGuiasruta()) {
									guiasEx = guiasEx + des.getGuiaID() + ",";
								}
								if(!guiasEx.isEmpty()) {
									guiasEx = guiasEx.substring(0, guiasEx.length()-1);
								}
							}
							//errores
							if(gr.getGuiaserror().size()>0) {
								lstAll.addAll(gr.getGuiaserror());
								fail = true;
								for(Destinatario des : gr.getGuiaserror()) {
									guiasERR = guiasERR + des.getGuiaID() + ",";
								}
								if(!guiasERR.isEmpty()) {
									guiasERR = guiasERR.substring(0, guiasERR.length()-1);
								}
							}
							httpServletRequest.getSession().setAttribute("SESION_LIST_DESTINATARIOS", lstAll);
							
							//arma cadena qr
							String codigo = "", mensaje = "", strGuiasErr = "", strGuiasEx = "";
							if(success && !fail) {
								codigo = "ok";
								strGuiasEx = "&guiasruta=" + guiasEx;
							}else if(!success && fail) {
								codigo = "error";
								mensaje = "Problema con ("+gr.getGuiaserror().size()+") guias";
								strGuiasErr = "&guiaserror=" + guiasERR;
							}else if(success && fail) {
								codigo = "okparcial";
								mensaje = "Problema con ("+gr.getGuiaserror().size()+") guias";
								strGuiasEx = "&guiasruta=" + guiasEx;
								strGuiasErr = "&guiaserror="+guiasERR;
							}
							String usuarioAutoriza = "&user_autoriza=" + getSession().getUsuarioId();
							
							this.muestraQR = true;
							//arma qr final
							String respuesta = "code="+codigo+"&message="+ mensaje + usuarioAutoriza + strGuiasEx + strGuiasErr;
							qrArray = UtilidadesBeans.transformaStringtoB64(respuesta);
							qrImage = this.generateQR(qrArray);

						}
					}else {
						addFieldError("errors", responseJSon.getMessage());
						return res;
					}
					res = "devolucionqr";
				}
			}catch (Exception ex) {
				service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),"evaluarDatosQR", "CodigoQR invalido" + " - " + ex.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				addFieldError("errors", "El QR no es v\u00e1lido.");
			}
		}else {
			res = "login";
		}
		return res;
	}
	
	public String confirmarRecoleccion() {
		String res = "recoleccionqr";
		this.muestraQR = false;
		if(isValidSession()) {
			
			try {
				List<Destinatario> lstdes = (List<Destinatario>) httpServletRequest.getSession().getAttribute("SESION_LIST_DESTINATARIOS");
				
				String guiasEx = "";
				String guiasERR = "";
				for(Destinatario des : lstdes) {
					if(des.getBandera()!=null && !des.getBandera().isEmpty()) {
						guiasERR = guiasERR + des.getGuiaID() + ",";
					}else {
						guiasEx = guiasEx + des.getGuiaID() + ",";
					}
				}
				if(guiasEx.isEmpty()) {
					this.muestraQR = true;
					String respuesta = "code=error&message=No hay guias validas&guiaserror="+guiasERR;
					qrArray = UtilidadesBeans.transformaStringtoB64(respuesta);
					qrImage = this.generateQR(qrArray);
					addFieldError("errors", "No hay gu\u00edas v\u00e1lidas.");
					return res;
				}
				guiasEx = guiasEx.substring(0, guiasEx.length()-1);
				String b64guias = UtilidadesBeans.transformaStringtoB64(guiasEx);
				
				RequestApp ra = new RequestApp();
				ra.setUser_autoriza(getSession().getUsuarioId());
				ra.setId_usuario(id_usuario);
				ra.setId_3pl(id_3pl);
				ra.setLista_guias(b64guias);
				
				//invoca MS para recoleccion
				ResponseJSon responseJSon = trackingService.postRequestApp(ra, 
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_MEJOR_RUTA)+Constantes.ENDPOINT_MEJOR_RUTA + "/confirmaRecoleccion", 
						getStrToken());
				if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0 ||
						responseJSon.getCode().compareTo(Constantes.RESPONSE_WARNING) == 0) {
					this.muestraQR = true;
					GuiasRuta gr = trackingService.castResponseJSonGRu(responseJSon);
					
					//arma la cadena
					String strGuiasEx="", strGuiasErr="", codigo="", mensaje="";
					guiasEx = "";
					for(Destinatario des : gr.getGuiasruta()) {
						guiasEx = guiasEx + des.getGuiaID() + ",";
					}
					if(!guiasEx.isEmpty()) {
						guiasEx = guiasEx.substring(0,guiasEx.length()-1);
						codigo = "ok";
						strGuiasEx = "&guiasruta=" + guiasEx;
					}
					//codigos
					if(!guiasERR.isEmpty()) {
						guiasERR = guiasERR.substring(0, guiasERR.length()-1);
						String[] arrERR = guiasERR.split(",");
						codigo = "okparcial";
						mensaje = "Problema con ("+arrERR.length+") guias";
						strGuiasErr = "&guiaserror="+guiasERR;
					}
					String usuarioAutoriza = "&user_autoriza=" + getSession().getUsuarioId();
					
					this.muestraQR = true;
					//arma qr final
					String respuesta = "code="+codigo+"&message=" +mensaje + usuarioAutoriza + strGuiasEx + strGuiasErr;
					qrArray = UtilidadesBeans.transformaStringtoB64(respuesta);
					qrImage = this.generateQR(qrArray);
					
					httpServletRequest.getSession().setAttribute("SESION_LIST_DESTINATARIOS", null); //aqui es
					addFieldError("ok", responseJSon.getMessage());
				}else {
					this.muestraQR = true;
					String respuesta = "code=error&message="+responseJSon.getMessage();
					qrArray = UtilidadesBeans.transformaStringtoB64(respuesta);
					qrImage = this.generateQR(qrArray);
					addFieldError("errors", responseJSon.getMessage());
					return res;
				}
			}catch (Exception ex) {
				service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),"confirmarRecoleccion", ex.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				addFieldError("errors", "Error al confirmar." + ex.getMessage());
			}
		}else {
			res = "login";
		}
		return res;
	}
	
	public String borrarGuia() {
		String res = "recoleccionqr";
		if(isValidSession()) {
			try {
				List<Destinatario> lstdes = (List<Destinatario>) httpServletRequest.getSession().getAttribute("SESION_LIST_DESTINATARIOS");
				lstdes.removeIf(n -> n.getGuiaID().equals(guia));
				httpServletRequest.getSession().setAttribute("SESION_LIST_DESTINATARIOS", lstdes);
			}catch (Exception ex) {
				service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),"borrarGuia", "ERR al borrar guia " + " - " + ex.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				addFieldError("errors", "Error al borrar gu\u00eda.");
			}
		}else {
			res = "login";
		}
		return res;
	}

	public String generateQR(String qrArray) {
        try {
			 QRCodeGenerator qrCodeGenerator = new QRCodeGenerator();
            return qrCodeGenerator.generateQRFromBase64(qrArray, 300, 300);
        } catch (WriterException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }

}
