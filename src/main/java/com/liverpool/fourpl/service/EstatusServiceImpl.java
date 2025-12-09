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
import com.liverpool.fourpl.beans.Estatus;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class EstatusServiceImpl implements EstatusService {

	@Override
	public ResponseJSon requesEstatus(Estatus estatus, String endPoint, String authHeader) {
		
		
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new  HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<Estatus> entity3PL = new HttpEntity<Estatus>(estatus,headers);	
		ResponseJSon responseJSonEstatus = null;
		try {
			responseJSonEstatus = restTemplate.postForObject(endPoint, entity3PL, ResponseJSon.class);
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSonEstatus = new ResponseJSon();
			responseJSonEstatus.setCode(Constantes.RESPONSE_ERR);
			responseJSonEstatus.setMessage(Constantes.MSG_TIMEOUT);
		}
		
		return responseJSonEstatus;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Estatus> getAllestatusList(Estatus estatus, String endPoint, String authHeader) {
		List<Estatus> listEstatus  = new ArrayList<Estatus>();
		String fpoint = endPoint + "/getEstatusByEmpresa";
		ResponseJSon responseJSongetall = requesEstatus(estatus,  fpoint, authHeader);

		if(responseJSongetall.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
			Type listType = new TypeToken<ArrayList<Estatus>>() {}.getType();
	  		listEstatus =  (List<Estatus>) Utils.castJsonToObjectList(responseJSongetall.getData(), listType);}	  
		
			return listEstatus;
	}
}
	
	
	
	


