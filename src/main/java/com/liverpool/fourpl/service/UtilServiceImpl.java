package com.liverpool.fourpl.service;

import java.lang.reflect.Type;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;


import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Bitacora;
import com.liverpool.fourpl.beans.CambioEstatus;
import com.liverpool.fourpl.beans.CambioEstatusOMS;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.EnviaGuiaZ;
import com.liverpool.fourpl.beans.EnviaGuiaZPLEWM;
import com.liverpool.fourpl.beans.Estatus;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.MensajeNotificacion;
import com.liverpool.fourpl.beans.MensajeNotificacionMail;
import com.liverpool.fourpl.beans.MensajeNotificacionPhone;
import com.liverpool.fourpl.beans.Menu;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Respuesta4;
import com.liverpool.fourpl.beans.Respuesta4PL;
import com.liverpool.fourpl.beans.TarifaAuditoria;
import com.liverpool.fourpl.beans.Version;
import com.liverpool.fourpl.beans.guia.Auth;
import com.liverpool.fourpl.beans.guia.Hdr;
import com.liverpool.fourpl.beans.guia.PL3;
import com.liverpool.fourpl.beans.guia.Remitente;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.dao.UtilDao;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;
import com.liverpool.fourpl.varios.Zona;

@Service
public class UtilServiceImpl implements UtilService {

	@Autowired
	UtilDao utilDao;

	@Override
	public Map<String, String> getParametros() {
		return utilDao.getParametros();
	}

	@Override
	public String getTextPerfil(String perfilId) {
		return utilDao.getTextPerfil(perfilId);
	}

	@Override
	public ResponseJSon getPrivilegios(String perfilId, String endPoint, String token) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		Privilegios privilegios = new Privilegios();
		privilegios.setPerfilId(perfilId);
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", token);

		HttpEntity<Privilegios> entityObj = new HttpEntity<Privilegios>(privilegios, headers);
		
		ResponseJSon responseJSon = null;
		try{
			responseJSon = restTemplate.postForObject(endPoint, entityObj, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSon = new ResponseJSon();
			responseJSon.setCode(Constantes.RESPONSE_ERR);
			responseJSon.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSon;
	}

	@Override
	public Boolean guardarBitacora(Bitacora bitacora, String endpoint) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<Bitacora> entity = new HttpEntity<>(bitacora, headers);
		
		ResponseEntity<?> result = null;
		try{
			result = restTemplate.exchange(endpoint, HttpMethod.POST, entity, Boolean.class);
			return (Boolean) result.getBody();
		}catch(Exception ex) {
			ex.printStackTrace();
			return false;
		}
	}
	
	@Override
	public String consultaTrazabilidad(String xmlTraz, String endPoint) {
		String res = "";
		 
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
	    HttpHeaders headers = new HttpHeaders();
	    headers.setContentType(MediaType.APPLICATION_XML);
	    
	    HttpEntity<String> request = new HttpEntity<String>(xmlTraz, headers);
	    
	    ResponseEntity<String> response = null;
	    try{ 
	    	response = restTemplate.postForEntity(endPoint, request, String.class);
	    	res = response.getBody(); 
	    }catch(Exception ex) {
			ex.printStackTrace();
			res = "";
		}
	    return res;
	}

	@Override
	public String getName3PL(String _3plId, String fieldName) {	
		return utilDao.getName3PL(_3plId, fieldName);
	}

	@Override
	public ResponseJSon requestBrokerGateway(CambioEstatusSOMS ces, String endpointBroker) {
		ResponseJSon rJson = null;
		CambioEstatus ce = new CambioEstatus();
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
 
		ce.setCambioEstatusSOMS(ces);
   
		HttpEntity<CambioEstatus> entity = new HttpEntity<>(ce, headers);
		String strJson = "";
		
		try{
			strJson = restTemplate.postForObject(endpointBroker, entity, String.class);
		}catch(Exception ex) {
		    System.err.println("Error consuming broker : " + ExceptionUtils.getRootCauseMessage(ex));
			rJson = new ResponseJSon();
			rJson.setCode(Constantes.RESPONSE_ERR);
			rJson.setMessage(Constantes.MSG_TIMEOUT);
			return rJson;
		}
		
		try {
		    rJson = JsonHelper.fromJson(strJson, ResponseJSon.class);
		}catch(Exception e) {
		    System.err.println("Error parsing broker response: " + ExceptionUtils.getRootCauseMessage(e) + ", response: "+strJson);
            rJson = new ResponseJSon();
            rJson.setCode(Constantes.RESPONSE_ERR);
            rJson.setMessage(Constantes.MSG_TIMEOUT);
            return rJson;
		}
		return rJson;
	}
	@Override
	public ResponseJSon requestApigeeGatewayOms(CambioEstatusOMS cesoms, String endpointEstatusOMS, String endpointApikeyOMS) {
		ResponseJSon rjs = null;
		CambioEstatus ce = new CambioEstatus();
	    RestTemplate restTemplate = new RestTemplate();
	    HttpHeaders headers = new HttpHeaders();
	    headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
	    headers.add("apikey", endpointApikeyOMS);
	    
	    ce.setCambioEstatusOMS(cesoms);   	    
	    
	    HttpEntity<CambioEstatus> entity = new HttpEntity<>(ce, headers);
	    //restTemplate.exchange(endpointBroker, HttpMethod.POST ,entity , Object.class);
	     try {
	 	    rjs = restTemplate.postForObject(endpointEstatusOMS, entity, ResponseJSon.class);
		} catch (Exception ex) {
			// TODO: handle exception
			ex.printStackTrace();
			rjs = new ResponseJSon();
			rjs.setCode(Constantes.RESPONSE_ERR);
			rjs.setMessage(Constantes.MSG_TIMEOUT);
		}
		return rjs;
	    
	}

	@Override
	public String getGuiaRef(String guiaid, String empresa, String centro, String pl3) {
		return utilDao.getGuiaRef(guiaid, empresa, centro, pl3);
	}

	@Override
	public String buscaEstatusLiverpool(String estatus, String pl3, String tipoCentro) {
		return utilDao.buscaEstatusLiverpool(estatus, pl3, tipoCentro);
	}

	@Override
	public List<Estatus> getListEstatusLiv() {
		// TODO Auto-generated method stub
		return utilDao.getListEstatusLiv();
	}

	@Override
	public ResponseJSon requestBrokerGatewayGG(Respuesta4PL resp4pl, String endpointBroker) {
		ResponseJSon rJson = null;
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
	    HttpHeaders headers = new HttpHeaders();
	    headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
	    
	    Respuesta4 pet = new Respuesta4();
	    pet.setRespuesta4PL(resp4pl);
    	HttpEntity<Respuesta4> entity = new HttpEntity<>(pet, headers);
	    
    	try{
			rJson = restTemplate.postForObject(endpointBroker, entity, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			rJson = new ResponseJSon();
			rJson.setCode(Constantes.RESPONSE_ERR);
			rJson.setMessage(Constantes.MSG_TIMEOUT);
		}
		return rJson;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<Version> getVersiones(String endPoint) {
		List<Version> lst = new ArrayList<Version>();
		try {
			RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			HttpEntity<String> entityObj = new HttpEntity<String>("X", headers);
			ResponseJSon responseObj = restTemplate.postForObject(endPoint, entityObj, ResponseJSon.class);
			
			Type listType = new TypeToken<ArrayList<Version>>() {}.getType();
			lst =  (List<Version>) Utils.castJsonToObjectList(responseObj.getData(), listType);
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return lst;
	}
	
	@Override
	public String getGuiaRefNew(String strEmp, String strCentro, String str3PL, String strGuiaId) {
		return utilDao.getGuiaRefNew(strEmp, strCentro, str3PL, strGuiaId);
	}

	@Override
	public String buscaEstatusLiverpool(String estatus, String pl3) {
		return utilDao.buscaEstatusLiverpool(estatus, pl3, "4");
	}

	@Override
	public String getNotifSMS(String strEmp, String strCausa) {
		return utilDao.getNotifSMS(strEmp, strCausa);
	}

	@Override
	public void sendNotificaciones(SolicitudGuia sol, String strCausal, String strTexto, String dominio, String endPoint) {
		MensajeNotificacion notificacion = new MensajeNotificacion();
		
		String guiaIdB64 = Base64.getEncoder().encodeToString(sol.getGuiaid().getBytes());
		guiaIdB64 = guiaIdB64.replaceAll("=", "");		
		
		notificacion.setEmpresa(sol.getHdr().getRemitente().getEmpresa());
		if(sol.getHdr().getDestinatario().getEmail_cliente() != null && !sol.getHdr().getDestinatario().getEmail_cliente().isEmpty()) {
			MensajeNotificacionMail notificacionMail = new MensajeNotificacionMail();
			notificacionMail.setEmail(sol.getHdr().getDestinatario().getEmail_cliente());
			notificacionMail.setCtx(notificacionMail.new CtxMail());
			
			notificacionMail.getCtx().setLink(dominio + guiaIdB64);
			switch (sol.getHdr().getRemitente().getEmpresa()) {
			case "00009":
				notificacionMail.getCtx().setNegocio("LIV");
				break;

			default:
				notificacionMail.getCtx().setNegocio("SUB");
				break;
			}
	        
	        notificacionMail.getCtx().setNoArticulos(String.valueOf(sol.getArticulos().size()));
	        notificacionMail.getCtx().setNombreCliente(sol.getHdr().getDestinatario().getNombre_cliente());        
	        notificacionMail.getCtx().setRemision(sol.getHdr().getRemitente().getRemision());
	        notificacionMail.getCtx().setTienda(sol.getHdr().getRemitente().getCentroDesc());
	        notificacionMail.getCtx().setTipoMensaje(strCausal);
	        notificacionMail.getCtx().setToken("token1234");
	        
	        notificacion.setNotMail(notificacionMail);
	        
		}
		if (sol.getHdr().getDestinatario().getTel_cliente() != null && !sol.getHdr().getDestinatario().getTel_cliente().isEmpty()) {
			MensajeNotificacionPhone notificacionPhone = new MensajeNotificacionPhone();
			notificacionPhone.setCtx(notificacionPhone.new CtxPhone());
			
			notificacionPhone.setMobilePhone(sol.getHdr().getDestinatario().getTel_cliente());			
			
			String strTextoSMS = strTexto.replace("[PEDIDO]", sol.getHdr().getRemitente().getRemision());
			strTextoSMS = strTextoSMS.replace("[ARTICULOS]", String.valueOf(sol.getArticulos().size()));
			strTextoSMS = strTextoSMS.replace("[URL]", dominio + guiaIdB64);
			
			notificacionPhone.getCtx().setMessage(strTextoSMS);
			notificacion.setNotPhone(notificacionPhone);
			
		}
		
		notificacion.setEmpresa(sol.getHdr().getRemitente().getEmpresa());
		
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
	    HttpHeaders headers = new HttpHeaders();
	    headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
	    
	    HttpEntity<MensajeNotificacion> entity = new HttpEntity<>(notificacion, headers);
	    try {
	    	restTemplate.exchange(endPoint, HttpMethod.POST ,entity , ResponseJSon.class);
	    }catch(Exception ex) {
	    	ex.printStackTrace();
	    }
	}

	@Override
	public List<String> getNotifSMSMotivo(String strEmp, String strCausa) {
		return utilDao.getNotifSMSMotivo(strEmp, strCausa);
	}

	@Override
	public List<String> getLogPoste() {
		return utilDao.getLogPoste();
	}
	
	@Override
	public ResponseJSon requestBrokerGatewayEWM(EnviaGuiaZPLEWM zpl, String endpointBroker) {
		ResponseJSon rJson = null;
		try {
			RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		    HttpHeaders headers = new HttpHeaders();
		    headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			EnviaGuiaZ pet = new EnviaGuiaZ();
	    	pet.setEnviaGuiaZPLEWM(zpl);
		    HttpEntity<EnviaGuiaZ> entity = new HttpEntity<>(pet, headers);
		    //
		    try{
				rJson = restTemplate.postForObject(endpointBroker, entity, ResponseJSon.class);		
			}catch(Exception ex) {
				ex.printStackTrace();
				rJson = new ResponseJSon();
				rJson.setCode(Constantes.RESPONSE_ERR);
				rJson.setMessage(Constantes.MSG_TIMEOUT);
			}
		}catch(Exception ex) {
			ex.getMessage();
		}
		return rJson;
	}
	
	@Override
	public void updateEstatusSOMS(String endPointUpdate, GuiaEstatus guiaP, ResponseJSon rJson, String token) {
		SolicitudGuia sol = new SolicitudGuia();
		Hdr hdr = new Hdr();
		Remitente rem = new Remitente();
		PL3 pl3 = new PL3();
		rem.setCentro(guiaP.getCentroID());
		rem.setEmpresa(guiaP.getCentroEmpresa());
		hdr.setRemitente(rem);
		pl3.setId(guiaP.get_3PLID());
		sol.setGuiaid(guiaP.getGuiaID());
		sol.setHdr(hdr);
		sol.setPl3(pl3);
		sol.setIdEstatus(guiaP.getEstatusID());
		sol.setCodSOMS(rJson.getCode());
		sol.setResSOMS(rJson.getMessage());
		
		//
		Auth auth = new Auth();
		auth.setToken(token);
		sol.setAuth(auth);
	     
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
	    HttpHeaders headers = new HttpHeaders();
	    headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
	    
	    HttpEntity<SolicitudGuia> entity = new HttpEntity<>(sol, headers);
	    try {
	    	restTemplate.exchange(endPointUpdate, HttpMethod.POST ,entity , ResponseJSon.class);
	    }catch(Exception ex) {
	    	ex.printStackTrace();
	    }
	}
	
	@Override
	public GuiaEstatus buscaUltimoEstatusGuia(String guia) {
		return utilDao.buscaUltimoEstatusGuia(guia);
	}

    @Override
    public GuiaEstatus buscaUltimoGuiaEstatus(String guia) {
        return utilDao.buscaUltimoGuiaEstatus(guia);
    }
	
	@Override
	public ResponseJSon requestZona(Zona zona, String endPoint, String authHeader) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<Zona> entityZona = new HttpEntity<Zona>(zona, headers);
		
		ResponseJSon rJson = null;
		try{
			rJson = restTemplate.postForObject(endPoint, entityZona, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			rJson = new ResponseJSon();
			rJson.setCode(Constantes.RESPONSE_ERR);
			rJson.setMessage(Constantes.MSG_TIMEOUT);
		}
		return rJson;
	}
	
	@Override
	public String buscaEstatusOms(String estatus, String pl3, String tipoCentro) {
		return utilDao.buscaEstatusOMS(estatus, pl3, tipoCentro);
	}
	
	@Override
	public void requestIngestaMicroCherwell(SolicitudGuia sol, String endPoint) {
		RestTemplate restTemplate = new RestTemplate();
  		HttpHeaders headers = new  HttpHeaders();		
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<SolicitudGuia> entitySol = new HttpEntity<>(sol,headers);			
		restTemplate.postForObject(endPoint, entitySol, ResponseJSon.class);
	}
	
	   @Override
	    public String obtenerSiguienteFfcLp() {
	        return utilDao.obtenerSiguienteFfcLp();
	    }

	@Override
	public com.liverpool.fourpl.beans.Usuario getUsuarioById(String usuarioId) {
		return utilDao.getUsuarioById(usuarioId);
	}
	
	@Override
	public List<TarifaAuditoria> getTarifaAudicionPorDia(Date fecha) {
		return utilDao.getTarifaAudicionPorDia(fecha);
	}

	@Override
	public List<TarifaAuditoria> getTarifaAudicionPorDiaMKP(Date fecha) {
		return utilDao.getTarifaAudicionPorDiaMKP(fecha);
	}
	
	@Override
	public List<Hub> getHubAsignados() {
		return utilDao.getHubAsignados();
	}
	
	@Override
	public List<Menu> obtieneMenuPorPerfil(String perfilID){
	    return utilDao.obtieneMenuPorPerfil(perfilID);
	}
}