package com.liverpool.fourpl.service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;


@Service
public class CentrosServiceImpl implements CentrosService {

	@Override
	public ResponseJSon requestCenter(Center center, String endPoint, String authHeader) {
	
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
  		HttpHeaders headers = new  HttpHeaders();		
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));	
		headers.set("Authorization", authHeader);
		HttpEntity<Center> entityCenter = new HttpEntity<>(center,headers);			
		ResponseJSon responseJSon = null; 
		try {
			responseJSon = restTemplate.postForObject(endPoint, entityCenter, ResponseJSon.class);
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSon = new ResponseJSon();
			responseJSon.setCode(Constantes.RESPONSE_ERR);
			responseJSon.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSon;
	}

	@Override
	public ResponseJSon requesteEmpresa(String endPoint, String authHeader) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
  		HttpHeaders headers = new  HttpHeaders();		
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));	
		headers.set("Authorization", authHeader);
		HttpEntity<Empresa> entityCenter = new HttpEntity<>(headers);			
		ResponseJSon responseJSon = null;
		try {
			responseJSon = restTemplate.postForObject(endPoint, entityCenter, ResponseJSon.class);
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSon = new ResponseJSon();
			responseJSon.setCode(Constantes.RESPONSE_ERR);
			responseJSon.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSon;	
	}

	@SuppressWarnings("unchecked")
	public List<Center> getcenterAll(Center center,String endPoint, String authHeader ) {
		List<Center> listcenter  = new ArrayList<Center>();
//		endPoint = "http://localhost:8022";
		ResponseJSon responseJSongetall = requestCenter(center,  endPoint +Constantes.ENDPOINT_CENTRO + "/getAll", authHeader);

		if(responseJSongetall.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
	  		Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
	  		listcenter =  (List<Center>) Utils.castJsonToObjectList(responseJSongetall.getData(), listType);
		}
		
		return listcenter;
	}
	
	
	@SuppressWarnings("unchecked")
	public List<Center> getcentergetAllTable(Center center,String endPoint, String authHeader) {
		List<Center> listcenter  = new ArrayList<Center>();
//		endPoint = "http://localhost:8022";
		ResponseJSon responseJSongetall = requestCenter(center,  endPoint +Constantes.ENDPOINT_CENTRO + "/getAllTable", authHeader);
 		
		if(responseJSongetall.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
	  		Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
	  		listcenter =  (List<Center>) Utils.castJsonToObjectList(responseJSongetall.getData(), listType);
		}
		
		return listcenter;
	}
	
	
	

}
