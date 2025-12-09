package com.liverpool.fourpl.service;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Perfil;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Utils;

@Service
public class PerfilServiceImpl implements PerfilService {

	@Override
	public List<Perfil> getPerfilAll(String strEndPoint, String token) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", token);
		
		HttpEntity<?> entityObj = new HttpEntity<>(headers);
		List<Perfil> listPerfil = new ArrayList<>();
		ResponseEntity<ResponseJSon> responseObj = null;
		try{
			responseObj = restTemplate.exchange(strEndPoint,HttpMethod.GET ,entityObj, ResponseJSon.class);
			
			if(responseObj.getBody().getCode().compareTo("OK") == 0) {
				Gson gson = new Gson();
				String jsonStr = new String();
				ObjectMapper Obj = new ObjectMapper();
				try {
					jsonStr = Obj.writeValueAsString(responseObj.getBody().getData());
					Type listType = new TypeToken<ArrayList<Perfil>>() {}.getType();
					listPerfil = gson.fromJson(jsonStr, listType);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		
		return listPerfil;
	}

}
