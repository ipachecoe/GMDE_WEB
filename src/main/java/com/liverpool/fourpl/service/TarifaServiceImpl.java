package com.liverpool.fourpl.service;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;
@Service
public class TarifaServiceImpl implements TarifaService {
	
	@Override
	public ResponseJSon requesMultipartTarifa(Object tarifa, String endPoint, String authHeader) {
	
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new  HttpHeaders();
		headers.set("Authorization", authHeader);
		headers.setContentType(MediaType.MULTIPART_FORM_DATA);
		
		HttpEntity<Object> entityTarifa = new HttpEntity<Object>(tarifa,headers);	
				
		ResponseJSon responseJSonTarifa = null;
		try{
			responseJSonTarifa = restTemplate.postForObject(endPoint, entityTarifa, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSonTarifa = new ResponseJSon();
			responseJSonTarifa.setCode(Constantes.RESPONSE_ERR);
			responseJSonTarifa.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSonTarifa;
	}

	@Override
	public ResponseJSon requesTarifa(Object tarifa, String endPoint, String authHeader) {
	
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new  HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<Object> entityTarifa = new HttpEntity<Object>(tarifa,headers);	
				
		ResponseJSon responseJSonTarifa = null;
		try{
			responseJSonTarifa = restTemplate.postForObject(endPoint, entityTarifa, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSonTarifa = new ResponseJSon();
			responseJSonTarifa.setCode(Constantes.RESPONSE_ERR);
			responseJSonTarifa.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSonTarifa;
	}

	@Override
	public List<Tarifa> getTarifaPrioridad(Tarifa tarifa, String endPoint, String authHeader) {
		
		List<Tarifa> tarifa_Centros = new ArrayList<Tarifa>();
  		ResponseJSon responseJSonTarifa = requesTarifa(tarifa, endPoint+Constantes.ENDPOINT_TARIFA + "/getCentro", authHeader);
  		
  		
	  		if (responseJSonTarifa.getCode().compareTo("OK") == 0) {
				Gson gson = new Gson();
				String jsonStr = new String();
				ObjectMapper Obj = new ObjectMapper();
					try {
						jsonStr = Obj.writeValueAsString(responseJSonTarifa.getData());
							Type listType = new TypeToken<ArrayList<Tarifa>>() {
							}.getType();
						tarifa_Centros = gson.fromJson(jsonStr, listType);
					
					} catch (IOException e) {
					e.printStackTrace();
				}
			}
  			return tarifa_Centros;
	}
	
	@Override
	public List<Tarifa> getTarifaPrioridadBT(Tarifa tarifa, String endPoint, String authHeader) {
		
		List<Tarifa> tarifa_Centros = new ArrayList<Tarifa>();
  		ResponseJSon responseJSonTarifa = requesTarifa(tarifa, endPoint+Constantes.ENDPOINT_TARIFA_BT + "/getCentro", authHeader);
  		
  		
	  		if (responseJSonTarifa.getCode().compareTo("OK") == 0) {
				Gson gson = new Gson();
				String jsonStr = new String();
				ObjectMapper Obj = new ObjectMapper();
					try {
						jsonStr = Obj.writeValueAsString(responseJSonTarifa.getData());
							Type listType = new TypeToken<ArrayList<Tarifa>>() {
							}.getType();
						tarifa_Centros = gson.fromJson(jsonStr, listType);
					
					} catch (IOException e) {
					e.printStackTrace();
				}
			}
  			return tarifa_Centros;
	}

	@Override
	public ResponseJSon centro3PLPrioridaCero(Tarifa tarifa, String endPoint, String authHeader) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new  HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<Tarifa> entityTarifa = new HttpEntity<Tarifa>(tarifa,headers);	
		ResponseJSon responseJSonTarifa = null;
		try{
			responseJSonTarifa = restTemplate.postForObject(endPoint, entityTarifa, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSonTarifa = new ResponseJSon();
			responseJSonTarifa.setCode(Constantes.RESPONSE_ERR);
			responseJSonTarifa.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSonTarifa;
	}
}