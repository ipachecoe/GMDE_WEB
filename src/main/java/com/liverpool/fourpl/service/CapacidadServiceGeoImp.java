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
import com.liverpool.fourpl.beans.CapacidadAuditoriaBean;
import com.liverpool.fourpl.beans.CapacidadFlash;
import com.liverpool.fourpl.beans.CapacidadGeoAuditoriaBean;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class CapacidadServiceGeoImp implements CapacidadServiceGeo {

	@Override
	public ResponseJSon capacRequest(Object capacidadBean, String endPoint, String authHeader) {
		
		//endPoint = endPoint.replace("http://172.16.202.78:8080", "http://localhost:8080");
		
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<Object> entity = new HttpEntity<Object>(capacidadBean, headers);
		ResponseJSon responseJSon = null;
		try {
			responseJSon = restTemplate.postForObject(endPoint, entity, ResponseJSon.class);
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
	public List<CapacidadFlash> parseListResponse(ResponseJSon responseJSon) {
		
		List<CapacidadFlash> listCapac = new ArrayList<>();
		try {
			if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
		  		Type listType = new TypeToken<ArrayList<CapacidadFlash>>() {}.getType();
		  		listCapac =  (List<CapacidadFlash>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
			}else {
				listCapac = new ArrayList<CapacidadFlash>();
			}
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return listCapac;
	}

	@Override
	public CapacidadFlash parseResponse(ResponseJSon responseJSon) {
		
		CapacidadFlash capacidadBean = new CapacidadFlash();
		if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
			capacidadBean =  (CapacidadFlash) Utils.castJsonToObject(responseJSon.getData(), CapacidadFlash.class);
		}else {
			capacidadBean = new CapacidadFlash();
		}
		
		return capacidadBean;
	}
	
	
	@Override
    public List<CapacidadGeoAuditoriaBean> parseAuditGeoResponse(ResponseJSon responseJSon) {
        try {
            if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
                Type listType = new TypeToken<ArrayList<CapacidadGeoAuditoriaBean>>() {}.getType();
                return Utils.castJsonToObjectList(responseJSon.getData(), listType);
            }
        }catch(Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
	
	@Override
    public List<CapacidadAuditoriaBean> parseAuditResponse(ResponseJSon responseJSon) {
        try {
            if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
                Type listType = new TypeToken<ArrayList<CapacidadAuditoriaBean>>() {}.getType();
                return Utils.castJsonToObjectList(responseJSon.getData(), listType);
            }
        }catch(Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
	
	

}