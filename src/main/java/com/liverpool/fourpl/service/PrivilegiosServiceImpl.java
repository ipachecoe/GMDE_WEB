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
import com.liverpool.fourpl.beans.Funciones;
import com.liverpool.fourpl.beans.Perfil;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Utils;

@Service
public class PrivilegiosServiceImpl implements PrivilegiosService {

	@Override
	public List<Privilegios> getPrivByPerfilId(String perfilId, String strEndPoint, String token) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", token);
		Privilegios privilegios = new Privilegios();
		privilegios.setPerfilId(perfilId);
		HttpEntity<Privilegios> entityObj = new HttpEntity<Privilegios>(privilegios,headers);
		List<Privilegios> listPriv = new ArrayList<>();
		ResponseEntity<ResponseJSon> responseObj = null;
		try{
			responseObj = restTemplate.exchange(strEndPoint,HttpMethod.POST ,entityObj, ResponseJSon.class);
			
			if(responseObj.getBody().getCode().compareTo("OK") == 0) {
				Gson gson = new Gson();
				String jsonStr = new String();
				ObjectMapper Obj = new ObjectMapper();
				try {
					jsonStr = Obj.writeValueAsString(responseObj.getBody().getData());
					Type listType = new TypeToken<ArrayList<Privilegios>>() {}.getType();
					listPriv = gson.fromJson(jsonStr, listType);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		
		return listPriv;
	}
	
	@Override
    public List<Funciones> getFunciones(String strEndPoint, String token) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);
        HttpEntity<?> entityObj = new HttpEntity<>(headers);
        List<Funciones> listFunciones = new ArrayList<>();
        ResponseEntity<ResponseJSon> responseObj = null;
        try{
            responseObj = restTemplate.exchange(strEndPoint,HttpMethod.POST ,entityObj, ResponseJSon.class);

            if(responseObj.getBody().getCode().compareTo("OK") == 0) {
                Gson gson = new Gson();
                String jsonStr = new String();
                ObjectMapper Obj = new ObjectMapper();
                try {
                    jsonStr = Obj.writeValueAsString(responseObj.getBody().getData());
                    Type listType = new TypeToken<ArrayList<Funciones>>() {}.getType();
                    listFunciones = gson.fromJson(jsonStr, listType);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }catch(Exception ex) {
            ex.printStackTrace();
        }

        return listFunciones;
    }

	@Override
	public int deletePrivilegioModulo(Privilegios privilegios, String strEndPoint, String token) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", token);
		HttpEntity<Privilegios> entityObj = new HttpEntity<Privilegios>(privilegios,headers);
		ResponseEntity<ResponseJSon> responseObj = null;
		try{
			responseObj = restTemplate.exchange(strEndPoint,HttpMethod.POST ,entityObj, ResponseJSon.class);
			if(responseObj.getBody().getCode().compareTo("OK") == 0) {
				return 1;
			}else {
				return 0;
			}
		}catch(Exception ex) {
			ex.printStackTrace();
			return 0;
		}
	}

	@Override
	public int addPrivilegio(Privilegios privilegios, String strEndPoint, String token) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", token);
		HttpEntity<Privilegios> entityObj = new HttpEntity<Privilegios>(privilegios,headers);
		ResponseEntity<ResponseJSon> responseObj = null;
		try{
			responseObj = restTemplate.exchange(strEndPoint,HttpMethod.POST ,entityObj, ResponseJSon.class);
			if(responseObj.getBody().getCode().compareTo("OK") == 0) {
				return 1;
			}else {
				return 0;
			}
		}catch(Exception ex) {
			ex.printStackTrace();
			return 0;
		}
	}
	
	@Override
    public int deletePrivilegio(Privilegios privilegios, String strEndPoint, String token) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);
        HttpEntity<Privilegios> entityObj = new HttpEntity<Privilegios>(privilegios,headers);
        ResponseEntity<ResponseJSon> responseObj = null;
        try{
            responseObj = restTemplate.exchange(strEndPoint,HttpMethod.POST ,entityObj, ResponseJSon.class);
            if(responseObj.getBody().getCode().compareTo("OK") == 0) {
                return 1;
            }else {
                return 0;
            }
        }catch(Exception ex) {
            ex.printStackTrace();
            return 0;
        }
    }
	
	@Override
    public int updatePerfil(Perfil perfil, String strEndPoint, String token) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);
        HttpEntity<Perfil> entityObj = new HttpEntity<>(perfil,headers);
        ResponseEntity<ResponseJSon> responseObj = null;
        try{
            responseObj = restTemplate.exchange(strEndPoint,HttpMethod.POST ,entityObj, ResponseJSon.class);
            if(responseObj.getBody().getCode().compareTo("OK") == 0) {
                return 1;
            }else {
                return 0;
            }
        }catch(Exception ex) {
            ex.printStackTrace();
            return 0;
        }
    }

}
