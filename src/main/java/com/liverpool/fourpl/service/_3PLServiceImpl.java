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
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class _3PLServiceImpl implements _3PLService {

	@Override
	public List<_3PL> get3PLAll(String strEndPoint, String token) {
		List<_3PL> list3PL = new ArrayList<>();

		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<_3PL> entityObj = new HttpEntity<_3PL>(headers);
		
		ResponseJSon responseObj = new ResponseJSon();
		try {
			responseObj = restTemplate.postForObject(strEndPoint, entityObj, ResponseJSon.class);
			if (responseObj.getCode().compareTo("OK") == 0) {
				Gson gson = new Gson();
				String jsonStr = new String();
				ObjectMapper Obj = new ObjectMapper();
				try {
					jsonStr = Obj.writeValueAsString(responseObj.getData());
					Type listType = new TypeToken<ArrayList<_3PL>>() {
					}.getType();
					list3PL = gson.fromJson(jsonStr, listType);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}catch(Exception ex) {
	    	ex.printStackTrace();
	    }

		return list3PL;
	}

	@Override
	public ResponseJSon request3PL(_3PL pl, String endPoint, String authHeader) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<_3PL> entity3PL = new HttpEntity<_3PL>(pl, headers);
		
		ResponseJSon responseJSon = new ResponseJSon();
		try {
			responseJSon = restTemplate.postForObject(endPoint, entity3PL, ResponseJSon.class);
		}catch(Exception ex) {
			responseJSon.setCode(Constantes.RESPONSE_ERR);
			responseJSon.setMessage(Constantes.MSG_TIMEOUT);
	    	ex.printStackTrace();
	    }
		return responseJSon;
	}

	@Override
	public List<_3PL> getAll_3pl(_3PL pl, String authHeader, String endPoint) {

		List<_3PL> list_3pl = new ArrayList<_3PL>();
		try {
			ResponseJSon responseJSon_3pl = request3PL(pl, endPoint + Constantes.ENDPOINT_3PL + "/getByEmpresa", authHeader);
			Type listType = new TypeToken<ArrayList<_3PL>>() {}.getType();
			list_3pl = JsonHelper.fromJson(JsonHelper.toJson(responseJSon_3pl.getData()), listType); 
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return list_3pl;
	}


}
