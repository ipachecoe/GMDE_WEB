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
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.UsuarioPass;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class UserServiceImpl implements UserService {

	public ResponseJSon requestLogin(Usuario usuario, String endPoint) {
			RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		   HttpHeaders headers = new HttpHeaders();
		   headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		   
		   HttpEntity<Usuario> entityUser = new HttpEntity<Usuario>(usuario,headers);
		    
		   ResponseJSon responseJSon = new ResponseJSon();
		   try {
			   responseJSon = restTemplate.postForObject(endPoint, entityUser , ResponseJSon.class);
		   }catch(Exception ex) {
			   responseJSon.setCode(Constantes.RESPONSE_ERR);
			   responseJSon.setMessage(Constantes.MSG_TIMEOUT);
		   }

		return responseJSon;
	}

	@Override
	public List<Usuario> getRepartidores(Usuario usuario, String endPoint, String token) {
		List<Usuario> listUsu = new ArrayList<>();
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", token);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<Usuario> entityObj = new HttpEntity<Usuario>(usuario,headers);
		
		ResponseJSon responseJSon = null;
		try{
			responseJSon = restTemplate.postForObject(endPoint, entityObj, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSon = new ResponseJSon();
			responseJSon.setCode(Constantes.RESPONSE_ERR);
			responseJSon.setMessage(Constantes.MSG_TIMEOUT);
		}
		
		if(responseJSon.getCode().compareTo("OK") == 0) {
			Gson gson = new Gson();
			String jsonStr = new String();
			ObjectMapper Obj = new ObjectMapper();
			try {
				jsonStr = Obj.writeValueAsString(responseJSon.getData());
				Type listType = new TypeToken<ArrayList<Usuario>>() {}.getType();
				listUsu = gson.fromJson(jsonStr, listType);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		return listUsu;
	}
	
	@Override
	public ResponseJSon requeschangePassword(UsuarioPass usuarioPass, String endPoint) {		
		
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
  		HttpHeaders headers = new  HttpHeaders();		
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));		
		HttpEntity<UsuarioPass> entitypass = new HttpEntity<>(usuarioPass,headers);
		ResponseJSon responseJSon = null;
		try{
			responseJSon = restTemplate.postForObject(endPoint, entitypass, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSon = new ResponseJSon();
			responseJSon.setCode(Constantes.RESPONSE_ERR);
			responseJSon.setMessage(Constantes.MSG_TIMEOUT);
		}		
		return responseJSon;
		
	
	}
}
