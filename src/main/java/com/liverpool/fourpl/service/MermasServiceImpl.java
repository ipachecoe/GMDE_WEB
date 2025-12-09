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
import com.liverpool.fourpl.beans.Mermas;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class MermasServiceImpl implements MermasService {	
	
	@Override
	public ResponseJSon request3plMermas(Mermas centerEmp, String endPoint, String authHeader) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
  		HttpHeaders headers = new  HttpHeaders();		
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));	
		headers.set("Authorization", authHeader);
		HttpEntity<Mermas> entityObj = new HttpEntity<>(centerEmp,headers);			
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
	public List<Mermas> getMermas(Mermas centerEmp, String endPoint, String authHeader) {
		List<Mermas> listaMer3pl = new ArrayList<Mermas>();	 	
		ResponseJSon responseJsongt3plMeram = request3plMermas(centerEmp, endPoint +  Constantes.ENDPOINT_MERMAS+ "/getmermasAll", authHeader);
		if(responseJsongt3plMeram.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {				
	  		Type listType = new TypeToken<ArrayList<Mermas>>() {}.getType();
	  		listaMer3pl =  (List<Mermas>) Utils.castJsonToObjectList(responseJsongt3plMeram.getData(), listType);
	  		
	  		
		}
		
		return listaMer3pl;
	}

	

}
