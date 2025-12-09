package com.liverpool.fourpl.service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//import org.apache.poi.hssf.record.formula.functions.T;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Bitacora;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiasImg;
import com.liverpool.fourpl.beans.Motivo;
import com.liverpool.fourpl.beans.RequestApp;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.guia.Destinatario;
import com.liverpool.fourpl.beans.guia.GuiasRuta;
import com.liverpool.fourpl.beans.guia.RutaUsuario;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;
import com.liverpool.fourpl.varios.Notificacion;
import com.liverpool.fourpl.varios.Performance;

@Service
public class TrackingServiceImpl implements TrackingService {

	@SuppressWarnings("unchecked")
	@Override
	public List<GuiaEstatus> getGuiasFree(GuiaEstatus guiaEstatus, String endPoint, String token) {
		
		List<GuiaEstatus> listGuias = new ArrayList<>();
		
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<GuiaEstatus> entityObj = new HttpEntity<GuiaEstatus>(guiaEstatus,headers);
		
		ResponseJSon responseJSon = null;
		try{
			responseJSon = restTemplate.postForObject(endPoint, entityObj, ResponseJSon.class);		
			if(responseJSon.getCode().compareTo("OK") == 0) {
				Type listType = new TypeToken<ArrayList<GuiaEstatus>>() {}.getType();
				listGuias = (List<GuiaEstatus>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
			}
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSon = new ResponseJSon();
			responseJSon.setCode(Constantes.RESPONSE_ERR);
			responseJSon.setMessage(Constantes.MSG_TIMEOUT);
		}
		
		return listGuias;
	}

	@Override
	public ResponseJSon postSimpleGuia(GuiaEstatus guiaEstatus, String endPoint, String token) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<GuiaEstatus> entityObj = new HttpEntity<GuiaEstatus>(guiaEstatus,headers);
		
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
	public ResponseJSon requestImagen(GuiasImg guiasImg, String endPoint, String token) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<GuiasImg> entityObj = new HttpEntity<GuiasImg>(guiasImg,headers);
		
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

	@SuppressWarnings("unchecked")
	@Override
	public void requestGeoLoc(Object input, String endPoint, String token, char tipo) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		try {
			switch(tipo) {
			case 'A':
			case 'T':
				HttpEntity<GuiaEstatus> entityGE = new HttpEntity<>((GuiaEstatus) input,headers);
				restTemplate.postForObject(endPoint, entityGE , ResponseJSon.class);
				break;
			case 'U':
				HttpEntity<List<String>> entityObj = new HttpEntity<>((List<String>) input,headers);
				restTemplate.postForObject(endPoint, entityObj , ResponseJSon.class);
				break;
			case 'C':
				entityObj = new HttpEntity<>((List<String>) input,headers);
				restTemplate.postForObject(endPoint, entityObj , ResponseJSon.class);
				break;
			}
		}catch(Exception e) {
			e.printStackTrace();
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Motivo> getListRequest(String endPoint, String token) {
		
		
		List<Motivo> listReturn = new ArrayList<>();
		
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		
		ResponseJSon responseObj = null;
		try{
			responseObj = restTemplate.getForObject(endPoint, ResponseJSon.class);
		
			if(responseObj.getCode().compareTo("OK") == 0) {
				Type listType = new TypeToken<ArrayList<Motivo>>() {}.getType();
				listReturn = (List<Motivo>) Utils.castJsonToObjectList(responseObj.getData(), listType);
			}
		}catch(Exception ex) {
			ex.getMessage();
		}
		
		return listReturn;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Map<String,List<Destinatario>> getListAlertas(String userId, String fecha, String isNew, String endPoint,
			String token) {
		Map<String,List<Destinatario>> listReturn = new HashMap<>();
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		
		StringBuffer sbEndPoint = new StringBuffer(endPoint+"/"+userId+"/"+fecha);
		if(isNew != null)
			sbEndPoint.append("/"+isNew);
		
		ResponseJSon responseObj = null;
		try{
			responseObj = restTemplate.getForObject(endPoint, ResponseJSon.class);
			if(responseObj.getCode().compareTo("OK") == 0) {
				listReturn = (Map<String,List<Destinatario>>) responseObj.getData();
			}
		}catch(Exception ex) {
			ex.getMessage();
		}
		return listReturn;
	}
	
	@Override
	public ResponseJSon postRequestApp(RequestApp ra, String endPoint, String token) {
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<RequestApp> entityObj = new HttpEntity<RequestApp>(ra,headers);
		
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
	public GuiasRuta castResponseJSonGRu(ResponseJSon responseObj) {
		Gson gson = new Gson();
	    String jsonStr = new String();
	    ObjectMapper Obj = new ObjectMapper();
	    GuiasRuta gr = null;
	    
		if(responseObj.getCode().equals("ERR")) {
			return gr;
		}else {
			Object obj = (Object) responseObj.getData();
			try {
				jsonStr = Obj.writeValueAsString(obj);
				gr = gson.fromJson(jsonStr, GuiasRuta.class);
			}catch(Exception ex) {}
		}
		return gr;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<RutaUsuario> castResponseJSonRU(ResponseJSon responseObj) {
	    List<RutaUsuario> lstruta = new ArrayList<RutaUsuario>();
	    if(responseObj.getCode().compareTo("OK") == 0) {
	    	Type listType = new TypeToken<ArrayList<RutaUsuario>>() {}.getType();
	    	lstruta = (List<RutaUsuario>) Utils.castJsonToObjectList(responseObj.getData(), listType);
		}
		return lstruta;
	}
	
	@Override
	public ResponseJSon postGuiaRequest(GuiaRequest gr, String endPoint, String token) {
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<GuiaRequest> entityObj = new HttpEntity<GuiaRequest>(gr,headers);
		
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
	public Performance postPerformance(Performance per, String endPoint, String token) {
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<Performance> entityObj = new HttpEntity<Performance>(per,headers);
		
		Performance rper = null;
		try {
			rper = restTemplate.postForObject(endPoint, entityObj , Performance.class);
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return rper;
	}
	
	@Override
	public Performance castResponseJSonPer(ResponseJSon responseObj) {
		Gson gson = new Gson();
	    String jsonStr = new String();
	    ObjectMapper Obj = new ObjectMapper();
	    Performance per = null;
	    
		if(responseObj.getCode().equals("ERR")) {
			return per;
		}else {
			Object obj = (Object) responseObj.getData();
			try {
				jsonStr = Obj.writeValueAsString(obj);
				per = gson.fromJson(jsonStr, Performance.class);
			}catch(Exception ex) {}
		}
		return per;
	}
	
	@Override
	public GuiasRuta postRequestApp1(RequestApp ra, String endPoint, String token) {
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<RequestApp> entityObj = new HttpEntity<RequestApp>(ra,headers);
		
		GuiasRuta gr = null;
		try {
			gr = restTemplate.postForObject(endPoint, entityObj , GuiasRuta.class);
		}catch(Exception ex) {
			ex.printStackTrace();
			gr = new GuiasRuta();
			gr.setCode(Constantes.RESPONSE_ERR);
			gr.setMessage(Constantes.MSG_TIMEOUT);
		}
		return gr;
	}
	
	@Override
	public ResponseJSon postNotificacion(Notificacion not, String endPoint, String token) {
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<Notificacion> entityObj = new HttpEntity<Notificacion>(not,headers);
		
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
	
	@SuppressWarnings("unchecked")
	@Override
	public List<Bitacora> castResponseJSonBit(ResponseJSon responseObj) {
	    List<Bitacora> lstbit = new ArrayList<Bitacora>();
	    if(responseObj.getCode().compareTo("OK") == 0) {
	    	Type listType = new TypeToken<ArrayList<Bitacora>>() {}.getType();
	    	lstbit = (List<Bitacora>) Utils.castJsonToObjectList(responseObj.getData(), listType);
		}
		return lstbit;
	}
}
