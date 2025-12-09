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
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.HubCentro3PL;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class HubServiceImpl implements HubService {

    @Override
	public ResponseJSon requestHub(Hub hub, String endPoint, String authHeader) {
	
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new  HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<Hub> entityHub = new HttpEntity<Hub>(hub,headers);	
				
		ResponseJSon responseJSonTarifa = null;
		try{
			responseJSonTarifa = restTemplate.postForObject(endPoint, entityHub, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSonTarifa = new ResponseJSon();
			responseJSonTarifa.setCode(Constantes.RESPONSE_ERR);
			responseJSonTarifa.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSonTarifa;
	}

    @Override
    public List<Hub> getHubAll(Hub hub,String endPoint, String authHeader) {
        List<Hub> listHub  = new ArrayList<Hub>();
		ResponseJSon responseJSongetall = requestHub(hub,  endPoint + "/getAll", authHeader);

		if(responseJSongetall.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
	  		Type listType = new TypeToken<ArrayList<Hub>>() {}.getType();
	  		listHub =  Utils.castJsonToObjectList(responseJSongetall.getData(), listType);
		}
		
		return listHub;
    }

	@Override
	public List<Hub> getHub(Hub hub, String endPoint, String authHeader) {
		List<Hub> lHubs =new ArrayList<>();
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", authHeader);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<Hub> entityObj = new HttpEntity<Hub>(headers);


		ResponseJSon responseObj = new ResponseJSon();
		try {
			responseObj = restTemplate.postForObject(endPoint, entityObj, ResponseJSon.class);
			if (responseObj.getCode().compareTo("OK") == 0) {
				Gson gson = new Gson();
				String jsonStr = new String();
				ObjectMapper Obj = new ObjectMapper();
				try {
					jsonStr = Obj.writeValueAsString(responseObj.getData());
					Type listType = new TypeToken<ArrayList<Hub>>() {
					}.getType();
					lHubs = gson.fromJson(jsonStr, listType);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}catch(Exception ex) {
	    	ex.printStackTrace();
	    }
		return lHubs;
	}

	@Override
	public ResponseJSon requestHubCentro3pl(HubCentro3PL hubCentro3PL, String endPoint, String authHeader) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new  HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<HubCentro3PL> entityHub = new HttpEntity<HubCentro3PL>(hubCentro3PL,headers);	
				
		ResponseJSon responseJSonHubCentro3pl = null;
		try{
			responseJSonHubCentro3pl = restTemplate.postForObject(endPoint, entityHub, ResponseJSon.class);		
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSonHubCentro3pl = new ResponseJSon();
			responseJSonHubCentro3pl.setCode(Constantes.RESPONSE_ERR);
			responseJSonHubCentro3pl.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSonHubCentro3pl;
	}

	@Override
	public List<HubCentro3PL> getAllHubCentro3pl(HubCentro3PL hubCentro3PL, String endPoint, String authHeader) {
		List<HubCentro3PL> listHubCentro3pl  = new ArrayList<HubCentro3PL>();
		ResponseJSon responseJSongetall = requestHubCentro3pl(hubCentro3PL,  endPoint, authHeader);

		if(responseJSongetall.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
	  		Type listType = new TypeToken<ArrayList<HubCentro3PL>>() {}.getType();
	  		listHubCentro3pl =  Utils.castJsonToObjectList(responseJSongetall.getData(), listType);
		}
		
		return listHubCentro3pl;
	}
    
}
