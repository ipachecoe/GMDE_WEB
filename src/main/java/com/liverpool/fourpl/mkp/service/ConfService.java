package com.liverpool.fourpl.mkp.service;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.Filter;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.cache.parametro.service.ParametroCache;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class ConfService implements Serializable{

    /**
     * 
     */
    private static final long serialVersionUID = -7744929301116757309L;
    
    @Autowired
    private ParametroCache params;

    public List<CP> getCPs(String token, Filter filtro) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        ResponseJSon responseJSon = null;
        List<CP> lstCPs = new ArrayList<>();
        
        HttpEntity<Filter> request = new HttpEntity<>(filtro, headers);
        try{
            responseJSon = restTemplate.postForObject(
//                    "http://localhost:8030/"
                    params.get(Constantes.PARAMETER_ENDPOINT_CP_MKP)
                    + Constantes.ENDPOINT_CP_MKP+"/filtro", 
                    request,
                    ResponseJSon.class);
            
            if(responseJSon == null || !"OK".equals(responseJSon.getCode())) {
                System.out.println("Error consultando los codigos postales: " + (responseJSon == null ? "Respuesta vacia" : responseJSon.getMessage()));
                return null;
            }
            
            Type listType = new TypeToken<List<CP>>(){}.getType();
            lstCPs = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

            return lstCPs;

        }catch(Exception ex) {
            System.out.println("Error consultando los costos volumetricos: " + ExceptionUtils.getRootCauseMessage(ex));
            ex.printStackTrace();
        }
        return null;
    }
    
    public Boolean createCP(String token, CP cp) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        ResponseJSon responseJSon = null;
        
        HttpEntity<CP> request = new HttpEntity<>(cp, headers);
        try{
            responseJSon = restTemplate.postForObject(
//                    "http://localhost:8030/"
                    params.get(Constantes.PARAMETER_ENDPOINT_CP_MKP)
                    + Constantes.ENDPOINT_CP_MKP+"/add", 
                    request,
                    ResponseJSon.class);
            
            if(responseJSon == null || !"OK".equals(responseJSon.getCode())) {
                System.out.println("Error creando codigo postal: " + (responseJSon == null ? "Respuesta vacia" : responseJSon.getMessage()));
                return false;
            }
            
            return true;

        }catch(Exception ex) {
            System.out.println("Error creando codigo postal: " + ExceptionUtils.getRootCauseMessage(ex));
            ex.printStackTrace();
        }
        return false;
    }
    
    public Boolean updateCP(String token, CP cp) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        ResponseJSon responseJSon = null;
        
        HttpEntity<CP> request = new HttpEntity<>(cp, headers);
        try{
            responseJSon = restTemplate.postForObject(
//                    "http://localhost:8030/"
                    params.get(Constantes.PARAMETER_ENDPOINT_CP_MKP)
                    + Constantes.ENDPOINT_CP_MKP+"/update", 
                    request,
                    ResponseJSon.class);
            
            if(responseJSon == null || !"OK".equals(responseJSon.getCode())) {
                System.out.println("Error actualizando codigo postal: " + (responseJSon == null ? "Respuesta vacia" : responseJSon.getMessage()));
                return false;
            }
            
            return true;

        }catch(Exception ex) {
            System.out.println("Error actualizando codigo postal: " + ExceptionUtils.getRootCauseMessage(ex));
            ex.printStackTrace();
        }
        return false;
    }
    
    public Boolean deleteCP(String token, CP cp) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        ResponseJSon responseJSon = null;
        
        HttpEntity<CP> request = new HttpEntity<>(cp, headers);
        try{
            responseJSon = restTemplate.postForObject(
//                    "http://localhost:8030/"
                    params.get(Constantes.PARAMETER_ENDPOINT_CP_MKP)
                    + Constantes.ENDPOINT_CP_MKP+"/delete", 
                    request,
                    ResponseJSon.class);
            
            if(responseJSon == null || !"OK".equals(responseJSon.getCode())) {
                System.out.println("Error borrando codigo postal: " + (responseJSon == null ? "Respuesta vacia" : responseJSon.getMessage()));
                return false;
            }
            
            return true;

        }catch(Exception ex) {
            System.out.println("Error borrando codigo postal: " + ExceptionUtils.getRootCauseMessage(ex));
            ex.printStackTrace();
        }
        return false;
    }
    
    public ResponseJSon requesMultipartCP(Object body, String userId, String token) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.set("userId", userId);
        headers.set("Authorization", token);

        HttpEntity<Object> entity = new HttpEntity<Object>(body,headers);   

        ResponseJSon responseJSon = null;
        String endPoint =  
                params.get(Constantes.PARAMETER_ENDPOINT_CP_MKP)
//                "http://localhost:8030"
                + Constantes.ENDPOINT_CP_MKP 
                + "/loadCp?username="+userId;
        try{

            responseJSon = restTemplate.postForObject(endPoint, entity, ResponseJSon.class);        
        }catch(HttpClientErrorException | HttpServerErrorException hee) {
            try {
                responseJSon = JsonHelper.fromJson(hee.getResponseBodyAsString(), ResponseJSon.class);
                if(StringUtils.isEmpty(responseJSon.getMessage())){
                    responseJSon.setMessage(hee.getResponseBodyAsString());
                }
            }catch(Exception e) {
                responseJSon = new ResponseJSon();
                responseJSon.setCode("ERROR");
                responseJSon.setMessage(ExceptionUtils.getRootCauseMessage(hee));
            }
        }catch(Exception ex) {
            ex.printStackTrace();
            responseJSon = new ResponseJSon();
            responseJSon.setCode("ERROR");
            responseJSon.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseJSon;
    }
}
