package com.liverpool.fourpl.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Filter;
import com.liverpool.fourpl.beans.LogisticaTrazo;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.cache.parametro.service.ParametroCache;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class LogisticRouteService  {

    @Autowired
    private ParametroCache params;

    public List<LogisticaTrazo> getAll(Filter filter) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<?> entityObj = new HttpEntity<>(headers);
        List<LogisticaTrazo> lstTrazos = new ArrayList<>();
        ResponseEntity<ResponseJSon> responseObj = null;
        try{

            String url = 
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA 
                    + "/trazo?filter={filter}";

            responseObj = restTemplate.exchange(
                    url,
                    HttpMethod.GET ,
                    entityObj, 
                    ResponseJSon.class,
                    JsonHelper.toJson(filter));

            if(responseObj.getBody().getCode().compareTo("OK") == 0) {
                String strJson = JsonHelper.toJson(responseObj.getBody().getData());
                Type listType = new TypeToken<List<LogisticaTrazo>>() {}.getType();
                lstTrazos = JsonHelper.fromJson(strJson, listType);
            }
        }
        catch(HttpClientErrorException hcee) {}
        catch(Exception ex) {
            ex.printStackTrace();
        }

        return lstTrazos;
    }

    public ResponseJSon requesCrearTrazo(LogisticaTrazo trazo) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> entityTrazo = new HttpEntity<Object>(trazo,headers);   

        ResponseJSon responseJSonTrazo = null;
        try{

            String endPoint =  
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
//                    "http://localhost:8011"
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA 
                    + "/trazo";

            responseJSonTrazo = restTemplate.postForObject(endPoint, entityTrazo, ResponseJSon.class);        
        }catch(HttpClientErrorException | HttpServerErrorException hee) {
            try {
                responseJSonTrazo = JsonHelper.fromJson(hee.getResponseBodyAsString(), ResponseJSon.class);
                if(StringUtils.isEmpty(responseJSonTrazo.getMessage())){
                    responseJSonTrazo.setMessage(hee.getResponseBodyAsString());
                }
            }catch(Exception e) {
                responseJSonTrazo = new ResponseJSon();
                responseJSonTrazo.setCode("ERROR");
                responseJSonTrazo.setMessage(ExceptionUtils.getRootCauseMessage(hee));
            }
        }catch(Exception ex) {
            ex.printStackTrace();
            responseJSonTrazo = new ResponseJSon();
            responseJSonTrazo.setCode("ERROR");
            responseJSonTrazo.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseJSonTrazo;
    }
    
    public ResponseJSon requestActualizarTrazo(LogisticaTrazo trazo) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> entityTrazo = new HttpEntity<>(trazo, headers);
        ResponseJSon responseJSonTrazo;

        try {
            String endPoint =
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA
                    + "/trazo";

            ResponseEntity<ResponseJSon> response = restTemplate.exchange(
                    endPoint,
                    HttpMethod.PATCH,
                    entityTrazo,
                    ResponseJSon.class
            );

            responseJSonTrazo = response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException hee) {
            try {
                responseJSonTrazo = JsonHelper.fromJson(hee.getResponseBodyAsString(), ResponseJSon.class);
                if (StringUtils.isEmpty(responseJSonTrazo.getMessage())) {
                    responseJSonTrazo.setMessage(hee.getResponseBodyAsString());
                }
            } catch (Exception e) {
                responseJSonTrazo = new ResponseJSon();
                responseJSonTrazo.setCode("ERROR");
                responseJSonTrazo.setMessage(ExceptionUtils.getRootCauseMessage(hee));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            responseJSonTrazo = new ResponseJSon();
            responseJSonTrazo.setCode("ERROR");
            responseJSonTrazo.setMessage(Constantes.MSG_TIMEOUT);
        }

        return responseJSonTrazo;
    }


    public ResponseJSon requesEliminarTrazo(LogisticaTrazo trazo) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> entityTrazo = new HttpEntity<Object>(trazo,headers);   

        ResponseJSon responseJSonTrazo = null;
        try{

            String endPoint =  
            params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
//                    "http://localhost:8011"
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA 
                    + "/trazo";

            ResponseEntity<ResponseJSon> res = restTemplate.exchange(endPoint, HttpMethod.DELETE, entityTrazo, ResponseJSon.class);
            responseJSonTrazo = res.getBody();
        }catch(HttpClientErrorException | HttpServerErrorException hee) {
            try {
                responseJSonTrazo = JsonHelper.fromJson(hee.getResponseBodyAsString(), ResponseJSon.class);
                if(StringUtils.isEmpty(responseJSonTrazo.getMessage())){
                    responseJSonTrazo.setMessage(hee.getResponseBodyAsString());
                }
            }catch(Exception e) {
                responseJSonTrazo = new ResponseJSon();
                responseJSonTrazo.setCode("ERROR");
                responseJSonTrazo.setMessage(ExceptionUtils.getRootCauseMessage(hee));
            }
        }catch(Exception ex) {
            ex.printStackTrace();
            responseJSonTrazo = new ResponseJSon();
            responseJSonTrazo.setCode("ERROR");
            responseJSonTrazo.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseJSonTrazo;
    }

    public ResponseJSon requesConsultarRuta(LogisticaTrazo trazo) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> entityTrazo = new HttpEntity<Object>(trazo,headers);   

        ResponseJSon responseJSonTrazo = null;
        try{

            String endPoint =  
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
//                    "http://localhost:8011"
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA 
                    + "/trazo/ruta";

            ResponseEntity<ResponseJSon> res = restTemplate.exchange(endPoint, HttpMethod.POST, entityTrazo, ResponseJSon.class);
            responseJSonTrazo = res.getBody();
        }catch(HttpClientErrorException | HttpServerErrorException hee) {
            try {
                responseJSonTrazo = JsonHelper.fromJson(hee.getResponseBodyAsString(), ResponseJSon.class);
                if(StringUtils.isEmpty(responseJSonTrazo.getMessage())){
                    responseJSonTrazo.setMessage(hee.getResponseBodyAsString());
                }
            }catch(Exception e) {
                responseJSonTrazo = new ResponseJSon();
                responseJSonTrazo.setCode("ERROR");
                responseJSonTrazo.setMessage(ExceptionUtils.getRootCauseMessage(hee));
            }
        }catch(Exception ex) {
            ex.printStackTrace();
            responseJSonTrazo = new ResponseJSon();
            responseJSonTrazo.setCode("ERROR");
            responseJSonTrazo.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseJSonTrazo;
    }

    public ResponseJSon requesMultipartCrearTrazos(Object body, String user) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<Object> entityTrazo = new HttpEntity<Object>(body,headers);   

        ResponseJSon responseJSonTrazo = null;
        try{

            String endPoint =  
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
//                    "http://localhost:8011"
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA 
                    + "/trazo/file";

            String urlConParams = UriComponentsBuilder.fromHttpUrl(endPoint)
                    .queryParam("user", user)
                    .toUriString();
            
            responseJSonTrazo = restTemplate.postForObject(urlConParams, entityTrazo, ResponseJSon.class);        
        }catch(HttpClientErrorException | HttpServerErrorException hee) {
            try {
                responseJSonTrazo = JsonHelper.fromJson(hee.getResponseBodyAsString(), ResponseJSon.class);
                if(StringUtils.isEmpty(responseJSonTrazo.getMessage())){
                    responseJSonTrazo.setMessage(hee.getResponseBodyAsString());
                }
            }catch(Exception e) {
                responseJSonTrazo = new ResponseJSon();
                responseJSonTrazo.setCode("ERROR");
                responseJSonTrazo.setMessage(ExceptionUtils.getRootCauseMessage(hee));
            }
        }catch(Exception ex) {
            ex.printStackTrace();
            responseJSonTrazo = new ResponseJSon();
            responseJSonTrazo.setCode("ERROR");
            responseJSonTrazo.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseJSonTrazo;
    }

    public ResponseJSon requesMultipartEliminarTrazos(Object body) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<Object> entityTrazo = new HttpEntity<Object>(body,headers);   

        ResponseJSon responseJSonTrazo = null;
        try{

            String endPoint =  
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
//                    "http://localhost:8011"
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA 
                    + "/trazo/file";

            ResponseEntity<ResponseJSon> res = restTemplate.exchange(endPoint, HttpMethod.DELETE, entityTrazo, ResponseJSon.class);
            responseJSonTrazo = res.getBody();
        }catch(HttpClientErrorException | HttpServerErrorException hee) {
            try {
                responseJSonTrazo = JsonHelper.fromJson(hee.getResponseBodyAsString(), ResponseJSon.class);
                if(StringUtils.isEmpty(responseJSonTrazo.getMessage())){
                    responseJSonTrazo.setMessage(hee.getResponseBodyAsString());
                }
            }catch(Exception e) {
                responseJSonTrazo = new ResponseJSon();
                responseJSonTrazo.setCode("ERROR");
                responseJSonTrazo.setMessage(ExceptionUtils.getRootCauseMessage(hee));
            }
        }catch(Exception ex) {
            ex.printStackTrace();
            responseJSonTrazo = new ResponseJSon();
            responseJSonTrazo.setCode("ERROR");
            responseJSonTrazo.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseJSonTrazo;
    }

    public List<Center> getCenterAll(String authHeader ) {
        List<Center> listcenter  = new ArrayList<Center>();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();       
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));   
        headers.set("Authorization", authHeader);

        HttpEntity<Center> entityCenter = new HttpEntity<>(headers);
        ResponseJSon responseJSon = null; 

        try {

            String endpoint = params.get(Constantes.PARAMETER_ENDPOINT_CENTRO)
                    +Constantes.ENDPOINT_CENTRO + "/getAllTable";
            responseJSon = restTemplate.postForObject(endpoint, entityCenter, ResponseJSon.class);

            Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
            String strJsonCentres = JsonHelper.toJson(responseJSon.getData());
            listcenter =  JsonHelper.fromJson(strJsonCentres, listType);

        }catch(Exception ex) {
            ex.printStackTrace();
        }

        return listcenter;
    }

    public List<CP> getCpAll(String authHeader) {
        List<CP> lstCp  = new ArrayList<>();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();       
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));   
        headers.set("Authorization", authHeader);

        HttpEntity<CP> entityCenter = new HttpEntity<>(headers);         
        ResponseJSon responseJSon = null; 

        try {

            String endpoint = params.get(Constantes.PARAMETER_ENDPOINT_CP)
                    + Constantes.ENDPOINT_CP + "/getAll";
            responseJSon = restTemplate.postForObject(endpoint, entityCenter, ResponseJSon.class);

            Type listType = new TypeToken<ArrayList<CP>>() {}.getType();
            String strJsonCp = JsonHelper.toJson(responseJSon.getData());
            lstCp =  JsonHelper.fromJson(strJsonCp, listType);

        }catch(Exception ex) {
            ex.printStackTrace();
        }

        return lstCp;
    }
    
    public LogisticaTrazo getTrazoByCentroYCP(String centroRecibe, String cp) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> entity = new HttpEntity<>(headers);

        try {
            String endPoint =
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
//                  "http://localhost:8011"
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA
                    + "/trazo/find?centroRecibe=" + centroRecibe + "&cp=" + cp;
            
            ResponseEntity<ResponseJSon> response = restTemplate.exchange(
                    endPoint,
                    HttpMethod.GET,
                    entity,
                    ResponseJSon.class
            );

            ResponseJSon body = response.getBody();

            if (body != null && "OK".equalsIgnoreCase(body.getCode()) && body.getData() != null) {
                return JsonHelper.fromJson(JsonHelper.toJson(body.getData()), LogisticaTrazo.class);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public ResponseJSon getEventosTrazo(String endpoint, String token) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        if (token != null && !token.isEmpty()) {
            headers.set("Authorization", token);
        }

        HttpEntity<Object> entity = new HttpEntity<>(headers);
        ResponseJSon responseJSon = null;

        try {
            ResponseEntity<ResponseJSon> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.GET,
                    entity,
                    ResponseJSon.class
            );

            responseJSon = response.getBody();

            if (responseJSon == null) {
                responseJSon = new ResponseJSon();
                responseJSon.setCode("ERROR");
                responseJSon.setMessage("Respuesta vacía del servicio de eventos de trazo.");
            }
        } catch (HttpClientErrorException | HttpServerErrorException hee) {
            try {
                responseJSon = JsonHelper.fromJson(hee.getResponseBodyAsString(), ResponseJSon.class);
                if (StringUtils.isEmpty(responseJSon.getMessage())) {
                    responseJSon.setMessage(hee.getResponseBodyAsString());
                }
            } catch (Exception e) {
                responseJSon = new ResponseJSon();
                responseJSon.setCode("ERROR");
                responseJSon.setMessage(ExceptionUtils.getRootCauseMessage(hee));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            responseJSon = new ResponseJSon();
            responseJSon.setCode("ERROR");
            responseJSon.setMessage("Error al obtener los eventos de trazo: " + ExceptionUtils.getRootCauseMessage(ex));
        }

        return responseJSon;
    }
    
    public InputStream requestDescargarTrazoCsv(String user) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        try {
            String endPoint =  
            		params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA)
//                 "http://localhost:8011"
                    + Constantes.ENDPOINT_LOGISTICA_TRAZO_SUBURBIA 
                    + "/trazo/file/download";

            String urlConParams = UriComponentsBuilder.fromHttpUrl(endPoint)
                    .queryParam("user", user)
                    .toUriString();

            ResponseEntity<byte[]> response = restTemplate.exchange(
                    urlConParams,
                    HttpMethod.GET,
                    null,
                    byte[].class
            );

            return new ByteArrayInputStream(response.getBody());

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error descargando CSV: " + e.getMessage());
        }
    }


}
