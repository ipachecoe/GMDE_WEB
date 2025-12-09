package com.liverpool.fourpl.mkp.service;

import java.io.File;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Capacidad;
import com.liverpool.fourpl.beans.CatalogoFedex;
import com.liverpool.fourpl.beans.CostoVolumetrico;
import com.liverpool.fourpl.beans.Filter;
import com.liverpool.fourpl.beans.NivServ;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.cache.parametro.service.ParametroCache;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;
import com.liverpool.fourpl.varios.TiempoEntregaMKP;

@Service
public class GIService implements Serializable {

    private static final long serialVersionUID = -5904858147850665360L;
    
    @Autowired
    private ParametroCache params;
    
    public List<CostoVolumetrico> getCostosVolumeticos(String token, Filter filtro) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        ResponseJSon responseJSon = null;
        List<CostoVolumetrico> lstCostosVolumetricos = new ArrayList<>();
        
        HttpEntity<Filter> request = new HttpEntity<>(filtro, headers);
        try{
            responseJSon = restTemplate.postForObject(
//                    "http://localhost:8029/"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)
                    + Constantes.ENDPOINT_COSTVOL_MKP+"/filtro", 
                    request,
                    ResponseJSon.class);
            
            if(responseJSon == null || !"OK".equals(responseJSon.getCode())) {
                System.out.println("Error consultando los costos volum&eacute;tricos: " + (responseJSon == null ? "Respuesta vacia" : responseJSon.getMessage()));
                return null;
            }
            
            Type listType = new TypeToken<List<CostoVolumetrico>>(){}.getType();
            lstCostosVolumetricos = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

            return lstCostosVolumetricos;

        }catch(Exception ex) {
            System.out.println("Error consultando los costos volumetricos: " + ExceptionUtils.getRootCauseMessage(ex));
            ex.printStackTrace();
        }
        return null;
    }
    
    public boolean crearCostoVolumetrico(String token, CostoVolumetrico nuevoCostoVolumetrico) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        HttpEntity<CostoVolumetrico> request = new HttpEntity<>(nuevoCostoVolumetrico, headers);
        
        ResponseJSon responseJSon = null;
        try{
            responseJSon = restTemplate.postForObject(
//                    "http://localhost:8029/"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
                    + Constantes.ENDPOINT_COSTVOL_MKP, 
                    request,
                    ResponseJSon.class);
            
            if(!"OK".equals(responseJSon.getCode())) {
                System.out.println("Error creando costo volumetrico: " + responseJSon.getMessage());
                return false;
            }

            return true;

        }catch(Exception ex) {
            System.out.println("Error creando costo volumetrico: " + ExceptionUtils.getRootCauseMessage(ex));
        }
        return false;
    }
    
    public ResponseJSon requesMultipartCrearCostos(Object body, String userId) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.set("userId", userId);

        HttpEntity<Object> entity = new HttpEntity<Object>(body,headers);   

        ResponseJSon responseJSon = null;
        String endPoint =  
                params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)
//                "http://localhost:8029"
                + Constantes.ENDPOINT_COSTVOL_MKP 
                + "/file";
        
        System.out.println("Se envia el archivo a : " + endPoint);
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
    
    public boolean actualizarCostoVolumetrico(String token, CostoVolumetrico costoVolumetrico) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        HttpEntity<CostoVolumetrico> request = new HttpEntity<>(costoVolumetrico, headers);
        
        try{
            restTemplate.put(
//                    "http://localhost:8029/"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
                    + Constantes.ENDPOINT_COSTVOL_MKP, 
                    request);

            return true;

        }catch(Exception ex) {
            System.out.println("Error actualizando costo volumetrico: " + ExceptionUtils.getRootCauseMessage(ex));
        }
        return false;
    }
    
    public boolean borrarCostoVolumetrico(String token, CostoVolumetrico costoVolumetrico) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        HttpEntity<CostoVolumetrico> request = new HttpEntity<>(costoVolumetrico, headers);
        
        try{
            restTemplate.exchange(
//                    "http://localhost:8029/"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
                    + Constantes.ENDPOINT_COSTVOL_MKP, 
                    HttpMethod.DELETE,
                    request, String.class);

            return true;

        }catch(Exception ex) {
            System.out.println("Error borrando costo volumetrico: " + ExceptionUtils.getRootCauseMessage(ex));
        }
        return false;
    }

    public List<NivServ> getNivelesDeServicio(String token) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        ResponseJSon responseJSon = null;
        List<NivServ> lstNiveles = new ArrayList<>();
        try{
            responseJSon = restTemplate.getForObject(
//                    "http://localhost:8029/"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
                    + Constantes.ENDPOINT_NIVSERV_MKP, ResponseJSon.class);
            if(responseJSon == null || !"OK".equals(responseJSon.getCode())) {
                System.out.println("Error consultando los niveles de servicio: " + (responseJSon == null ? "Respuesta vacia" : responseJSon.getMessage()));
                return null;
            }
            
            Type listType = new TypeToken<List<NivServ>>(){}.getType();
            lstNiveles = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

            return lstNiveles;

        }catch(Exception ex) {
            System.out.println("Error consultando los niveles de servicio: " + ExceptionUtils.getRootCauseMessage(ex));
            ex.printStackTrace();
        }
        return null;
    }
    
    public boolean crearNiveleDeServicio(String token, NivServ nuevoNivServ) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        HttpEntity<NivServ> request = new HttpEntity<>(nuevoNivServ, headers);
        
        ResponseJSon responseJSon = null;
        try{
            responseJSon = restTemplate.postForObject(
//                    "http://localhost:8029/"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
                    + Constantes.ENDPOINT_NIVSERV_MKP, 
                    request,
                    ResponseJSon.class);
            if(!"OK".equals(responseJSon.getCode())) {
                System.out.println("Error creando nivel de servicio: " + responseJSon.getMessage());
                return false;
            }

            return true;

        }catch(Exception ex) {
            System.out.println("Error creando nivel de servicio: " + ExceptionUtils.getRootCauseMessage(ex));
        }
        return false;
    }
    
    public boolean actualizarNiveleDeServicio(String token, NivServ nuevoNivServ) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        HttpEntity<NivServ> request = new HttpEntity<>(nuevoNivServ, headers);
        
        try{
            restTemplate.put(
//                    "http://localhost:8029/"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
                    + Constantes.ENDPOINT_NIVSERV_MKP, 
                    request);

            return true;

        }catch(Exception ex) {
            System.out.println("Error actualizando nivel de servicio: " + ExceptionUtils.getRootCauseMessage(ex));
        }
        return false;
    }


    public List<_3PL> get3plByEmpresa(String token, String empresa) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);
        
        _3PL req = new _3PL();
        req.setCentroEmpresa(empresa);
        
        HttpEntity<_3PL> request = new HttpEntity<_3PL>(req, headers);

        List<_3PL> list_3pl = null;
        try {
            ResponseJSon responseJSon_3pl = restTemplate.postForObject(params.get(Constantes.PARAMETER_ENDPOINT_3PL) + Constantes.ENDPOINT_3PL + "/getByEmpresa", request, ResponseJSon.class);
            if(!"OK".equals(responseJSon_3pl.getCode())) {
                System.out.println("Error consultando los 3pl's de servicio: " + responseJSon_3pl.getMessage());
                return null;
            }

            Type listType = new TypeToken<ArrayList<_3PL>>() {}.getType();
            list_3pl = JsonHelper.fromJson(JsonHelper.toJson(responseJSon_3pl.getData()), listType);

        }catch(Exception ex) {
            System.out.println("Error consultando los 3pl's de servicio: " + ExceptionUtils.getRootCauseMessage(ex));
        }
        return list_3pl;
    }
    
    /**
	 * ======================== TIEMPO ENTREGA ==========================
	 */
    
    public List<TiempoEntregaMKP> getTiempoEntrega(String token) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        ResponseJSon responseJSon = null;
        List<TiempoEntregaMKP> lstTiempos = new ArrayList<>();
    
        try{
            responseJSon = restTemplate.getForObject(
//                    "http://localhost:8014"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
                    + Constantes.ENDPOINT_TMPENTREGA_MKP, ResponseJSon.class);
            if(responseJSon == null || !"OK".equals(responseJSon.getCode())) {
                return null;
            }            
            
            Type listType = new TypeToken<List<TiempoEntregaMKP>>(){}.getType();
            lstTiempos = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

            return lstTiempos;

        }catch(Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public boolean borrarTiempoEntrega(String token, TiempoEntregaMKP timeMkp) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        HttpEntity<TiempoEntregaMKP> request = new HttpEntity<>(timeMkp, headers);
        
        try{
            restTemplate.exchange(
//                    "http://localhost:8014"
                    params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
                    + Constantes.ENDPOINT_TMPENTREGA_MKP, 
                    HttpMethod.DELETE,
                    request, String.class);

            return true;

        }catch(Exception ex) {
        }
        return false;
    }
    
    public boolean actualizarTiempoEntrega(String token, TiempoEntregaMKP timeMkp) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<TiempoEntregaMKP> request = new HttpEntity<>(timeMkp, headers);

        try {
            restTemplate.exchange(
//                "http://localhost:8014"
                params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)
                + Constantes.ENDPOINT_TMPENTREGA_MKP,
                HttpMethod.PUT,
                request,
                String.class
            );

            return true;
        } catch (Exception ex) {
            return false;
        }
    }
    
    public List<TiempoEntregaMKP> getTiempoEntregaProEdo(String token, String threePlId, String estadoOrigen) {
    	 threePlId = threePlId != null ? threePlId.replaceAll("[\\s,]", "") : "";
    	 estadoOrigen = estadoOrigen != null ? estadoOrigen.replaceAll("[\\s,]", "") : "";

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        StringBuilder urlBuilder = new StringBuilder(
//        		"http://localhost:8014" 
        		params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
        		+ Constantes.ENDPOINT_TMPENTREGA_MKP);
        
        List<String> queryParams = new ArrayList<>();

        if (!StringUtils.isEmpty(threePlId)) {
            queryParams.add("3plid=" + threePlId);
        }
        if (!StringUtils.isEmpty(estadoOrigen)) {
            queryParams.add("origen=" + estadoOrigen);
        }

        if (!queryParams.isEmpty()) {
            urlBuilder.append("?").append(String.join("&", queryParams));
        }

        String url = urlBuilder.toString();

        try {
            ResponseJSon responseJSon = restTemplate.getForObject(url, ResponseJSon.class);
            if (responseJSon != null && "OK".equals(responseJSon.getCode())) {
                Type listType = new TypeToken<List<TiempoEntregaMKP>>() {}.getType();
                return JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);
            }
        } catch (Exception ex) {
        }
        return null;
    }
    
    public List<CatalogoFedex> getEstados(String token) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        // Construcción dinámica del endpoint
        StringBuilder urlBuilder = new StringBuilder(
//        		"http://localhost:8014" 
        		params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)
        				+ Constantes.ENDPOINT_TMPENTREGA_MKP + "/estados");

        String url = urlBuilder.toString();

        try {
            ResponseJSon responseJSon = restTemplate.getForObject(url, ResponseJSon.class);
            if (responseJSon != null && "OK".equals(responseJSon.getCode())) {
                Type listType = new TypeToken<List<CatalogoFedex>>() {}.getType();
                return JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);
            }
        } catch (Exception ex) {
        }
        return null;
    }

    public ResponseJSon cargaMasivaTiempoEntrega(File archivoCsv, String usuario, String token) throws Exception {
        try {
            RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
            ByteArrayResource fileAsResource = new ByteArrayResource(Files.readAllBytes(archivoCsv.toPath())) {
                @Override
                public String getFilename() {
                    return "archivo.csv";
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("tmpEntrega", new HttpEntity<>(fileAsResource, getFileHeaders("archivo.csv")));
            body.add("usuario", usuario);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            headers.set("Authorization", token);

            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

            StringBuilder url = new StringBuilder(params.get(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP));
            url.append(Constantes.ENDPOINT_TMPENTREGA_MKP);

            ResponseEntity<String> rawResponse = restTemplate.exchange(
                url.toString(),
                HttpMethod.POST,
                request,
                String.class
            );

            MediaType contentType = rawResponse.getHeaders().getContentType();
            String responseBody = rawResponse.getBody();

            if (contentType != null && contentType.includes(MediaType.APPLICATION_JSON)) {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readValue(responseBody, ResponseJSon.class);
            } else {
                throw new Exception("La respuesta del backend no fue JSON. Content-Type: " + contentType);
            }

        } catch (HttpClientErrorException.BadRequest bre) {
            try {
                String errorBody = bre.getResponseBodyAsString();
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(errorBody);

                String userMessage = root.path("data").asText(null);
                if (userMessage == null || userMessage.isEmpty()) {
                    userMessage = root.path("message").asText("Ocurrió un error");
                }

                ResponseJSon response = new ResponseJSon();
                response.setCode("INFO");
                response.setMessage(userMessage);

                return response;
            } catch (Exception parseError) {
                throw new Exception("Error al interpretar respuesta 400: " + parseError.getMessage());
            }
        }
    }


    private HttpHeaders getFileHeaders(String fileName) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData("tmpEntrega", fileName);
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM); 
        return headers;
    }



/**
 * ======================== CAPACIDADES ==========================
 */
    public List<Capacidad> getCapacidades(String token, String anio, String semana) {
        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(Year.now().getValue());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        try {
            String url = params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP) 
                       + Constantes.ENDPOINT_CAPACIDADES_MKP
                       + "/?semana=" + semana
                       + "&anio=" + anio
                       + "&_3plId="
                       + "&categoria=pais"
                       + "&categoriaId=1";

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<ResponseJSon> responseEntity = restTemplate.exchange(
                url, HttpMethod.GET, entity, ResponseJSon.class
            );

            ResponseJSon responseJSon = responseEntity.getBody();

            if (responseJSon == null || !"OK".equals(responseJSon.getCode())) {
                return null;
            }

            Type listType = new TypeToken<List<Capacidad>>() {}.getType();
            List<Capacidad> lstCapacidad = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

            lstCapacidad = lstCapacidad.stream()
                .collect(Collectors.collectingAndThen(
                    Collectors.toMap(
                        c -> c.get_3PLID() + "-" + c.getCategoria() + "-" + c.getCategoriaId(),
                        c -> c,
                        (existing, replacement) -> existing
                    ),
                    map -> new ArrayList<>(map.values())
                ));

            return lstCapacidad;

        } catch (Exception ex) {
			System.out.println("Respuesta no válida o código distinto de OK: " + ex.getStackTrace());
        }

        return null;
    }


    public List<Capacidad> getCapacidadPro(String token, String threePlId, String anio, String semana) {
        threePlId = threePlId != null ? threePlId.replaceAll("[\\s,]", "") : "";

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(Year.now().getValue());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        StringBuilder urlBuilder = new StringBuilder(
            params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP)
            + Constantes.ENDPOINT_CAPACIDADES_MKP + "/"
        );

        List<String> queryParams = new ArrayList<>();
        queryParams.add("semana=" + semana);
        queryParams.add("anio=" + anio);
        if (threePlId != null && !threePlId.isEmpty()) {
            queryParams.add("_3plId=" + threePlId);
        }
        queryParams.add("categoria=pais");
        queryParams.add("categoriaId=1");

        urlBuilder.append("?").append(String.join("&", queryParams));
        String url = urlBuilder.toString();

        try {
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class
            );

            String jsonBody = responseEntity.getBody();
            ResponseJSon responseJSon = JsonHelper.fromJson(jsonBody, ResponseJSon.class);

            if (responseJSon != null && "OK".equals(responseJSon.getCode())) {
                Type listType = new TypeToken<List<Capacidad>>() {}.getType();


                List<Capacidad> lstCapacidad = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

                return lstCapacidad;
            }

        } catch (Exception ex) {
			System.out.println("Respuesta no válida o código distinto de OK: " + ex.getStackTrace());
        }

        return null;
    }
    
	public List<Capacidad> getCapacidadesPorProveedor(String token, String threePlId, String anio, String semana) {
		String cleanThreePlId = (threePlId != null) ? threePlId.replaceAll("[\\s,]", "") : "";

		if (anio == null || anio.trim().isEmpty()) {
			anio = String.valueOf(Year.now().getValue());
		}

		if (semana == null || semana.trim().isEmpty()) {
			WeekFields weekFields = WeekFields.of(Locale.getDefault());
			semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
		}

		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", token);

		StringBuilder urlBuilder = new StringBuilder(
				params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP) + Constantes.ENDPOINT_CAPACIDADES_MKP + "/");

		List<String> queryParams = new ArrayList<>();
		queryParams.add("semana=" + semana);
		queryParams.add("anio=" + anio);
		queryParams.add("categoria=pais");
		queryParams.add("categoriaId=1");

		if (!cleanThreePlId.isEmpty()) {
			queryParams.add("_3plId=" + cleanThreePlId);
		}

		urlBuilder.append("?").append(String.join("&", queryParams));
		String url = urlBuilder.toString();

		try {
			HttpEntity<String> entity = new HttpEntity<>(headers);
			ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

			String jsonBody = responseEntity.getBody();
			ResponseJSon responseJSon = JsonHelper.fromJson(jsonBody, ResponseJSon.class);

			if (responseJSon != null && "OK".equals(responseJSon.getCode())) {
				Type listType = new TypeToken<List<Capacidad>>() {
				}.getType();
				List<Capacidad> lstCapacidad = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

				lstCapacidad = lstCapacidad.stream().filter(c -> c.get_3PLID().equals(cleanThreePlId)).limit(1)
						.collect(Collectors.toList());

				return lstCapacidad;
			}

		} catch (Exception ex) {
			System.out.println("Respuesta no válida o código distinto de OK: " + ex.getStackTrace());
		}
		return null;
	}
	
	 public List<Capacidad> getCapacidadConsuPro(String token, String threePlId, String anio, String semana) {
	        threePlId = threePlId != null ? threePlId.replaceAll("[\\s,]", "") : "";

	        if (anio == null || anio.trim().isEmpty()) {
	            anio = String.valueOf(Year.now().getValue());
	        }

	        if (semana == null || semana.trim().isEmpty()) {
	            WeekFields weekFields = WeekFields.of(Locale.getDefault());
	            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
	        }

	        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

	        HttpHeaders headers = new HttpHeaders();
	        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
	        headers.set("Authorization", token);

	        StringBuilder urlBuilder = new StringBuilder(
	            params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP)
	            + Constantes.ENDPOINT_CAPACIDADES_MKP + "/consumo" + "/"
	        );

	        List<String> queryParams = new ArrayList<>();
	        queryParams.add("semana=" + semana);
	        queryParams.add("anio=" + anio);
	        if (threePlId != null && !threePlId.isEmpty()) {
	            queryParams.add("_3plId=" + threePlId);
	        }
	        queryParams.add("categoria=pais");
	        queryParams.add("categoriaId=1");

	        urlBuilder.append("?").append(String.join("&", queryParams));
	        String url = urlBuilder.toString();

	        try {
	            HttpEntity<String> entity = new HttpEntity<>(headers);
	            ResponseEntity<String> responseEntity = restTemplate.exchange(
	                url, HttpMethod.GET, entity, String.class
	            );

	            String jsonBody = responseEntity.getBody();
	            ResponseJSon responseJSon = JsonHelper.fromJson(jsonBody, ResponseJSon.class);

	            if (responseJSon != null && "OK".equals(responseJSon.getCode())) {
	            	Type listType = new TypeToken<List<Capacidad>>() {}.getType();

	            	List<Capacidad> lstCapacidad = JsonHelper.fromJson(
	            	    JsonHelper.toJson(responseJSon.getData()), listType
	            	);

	            	Set<String> diasExistentes = lstCapacidad.stream()
	            	    .map(Capacidad::getFecha)
	            	    .collect(Collectors.toSet());

	            	for (int i = 1; i <= 7; i++) {
	            	    String dia = String.valueOf(i);
	            	    if (!diasExistentes.contains(dia)) {
	            	        Capacidad capacidadFaltante = new Capacidad();
	            	        capacidadFaltante.setFecha(dia);
	            	        capacidadFaltante.setCapacidad(0);
	            	        capacidadFaltante.set_3PLID(threePlId);
	            	        capacidadFaltante.setCategoria("pais");
	            	        capacidadFaltante.setCategoriaId("1");

	            	        lstCapacidad.add(capacidadFaltante);
	            	    }
	            	}

	            	lstCapacidad.sort(Comparator.comparingInt(c -> Integer.parseInt(c.getFecha())));
	            	return lstCapacidad;

	            }

	        } catch (HttpClientErrorException.BadRequest ex) {
	            System.out.println("⚠️ BadRequest detectado, generando capacidad por default..., no consumo");

	            List<Capacidad> lstCapacidad = new ArrayList<>();
	            for (int i = 1; i <= 7; i++) {
	                Capacidad capacidad = new Capacidad();
	                capacidad.setFecha(String.valueOf(i));
	                capacidad.setCapacidad(0);
	                capacidad.set_3PLID(threePlId);
	                capacidad.setCategoria("pais");
	                capacidad.setCategoriaId("1");

	                lstCapacidad.add(capacidad);
	            }

	            return lstCapacidad;

	        } catch (Exception ex) {
	            System.out.println("❌ Error inesperado: " + ex.getMessage());
	            ex.printStackTrace();
	        }

	        return null;
	    }
	    

    
    public ResponseJSon insertCapacidad(String token, Capacidad capacidad) {
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

	    String url = params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP) 
	               + Constantes.ENDPOINT_CAPACIDADES_MKP;

	    try {
	        String json = JsonHelper.toJson(capacidad);

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_JSON);
	        headers.set("Authorization", token);
	        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

	        HttpEntity<String> request = new HttpEntity<>(json, headers);

	        ResponseEntity<ResponseJSon> response = restTemplate.postForEntity(url, request, ResponseJSon.class);
	        return response.getBody();

	    } catch (Exception ex) {
	        ex.printStackTrace();

	        ResponseJSon errorResponse = new ResponseJSon();
	        errorResponse.setCode("ERROR");
	        errorResponse.setMessage("Error al insertar capacidad: " + ex.getMessage());
	        return errorResponse;
	    }
	}
    
    
    public ResponseJSon actualizarCapacidad(String token, List<Capacidad> capacidades) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        String url = 
                params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP)
//                "http://localhost:8025"
                   + Constantes.ENDPOINT_CAPACIDADES_MKP
                   +"/lst";

        try {
            String json = JsonHelper.toJson(capacidades);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", token);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<String> request = new HttpEntity<>(json, headers);

            ResponseEntity<ResponseJSon> response = restTemplate.exchange(
                url, HttpMethod.PUT, request, ResponseJSon.class
            );

            return response.getBody();

        } catch (Exception ex) {
            ex.printStackTrace();

            ResponseJSon errorResponse = new ResponseJSon();
            errorResponse.setCode("ERROR");
            errorResponse.setMessage("Error al actualizar capacidad: " + ex.getMessage());
            return errorResponse;
        }
    }

    //CAOACIDADES OVER
    public List<Capacidad> getCapacidadOver(String token, String threePlId, String anio, String semana, String estado) {
        threePlId = threePlId != null ? threePlId.replaceAll("[\\s,]", "") : "";

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(Year.now().getValue());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        StringBuilder urlBuilder = new StringBuilder(
            params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP)
            + Constantes.ENDPOINT_CAPACIDADES_MKP + "/"
        );

        List<String> queryParams = new ArrayList<>();
        queryParams.add("semana=" + semana);
        queryParams.add("anio=" + anio);

        if (threePlId != null && !threePlId.isEmpty()) {
            queryParams.add("_3plId=" + threePlId);
        }

        queryParams.add("categoria=estado");

        if (estado != null) {
            queryParams.add("categoriaId=" + estado);
        } else {
            System.out.println("⚠️ Advertencia: estado es nulo o vacío, no se incluirá en la URL.");
        }


        urlBuilder.append("?").append(String.join("&", queryParams));
        String url = urlBuilder.toString();

        System.out.println("📡 URL construida para getCapacidadOver: " + url);

        try {
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class
            );

            String jsonBody = responseEntity.getBody();
            System.out.println("📥 JSON crudo recibido:\n" + jsonBody);

            ResponseJSon responseJSon = JsonHelper.fromJson(jsonBody, ResponseJSon.class);

            if (responseJSon != null && "OK".equals(responseJSon.getCode())) {
                Type listType = new TypeToken<List<Capacidad>>() {}.getType();
                List<Capacidad> lstCapacidad = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

                System.out.println("✅ Capacidad recibida: " + lstCapacidad.size() + " registros.");
                return lstCapacidad;
            } else {
                System.out.println("❌ Respuesta no válida o código distinto de OK.");
            }

        } catch (Exception ex) {
            System.out.println("❌ No se pudo obtener la capacidad: " + ex.getMessage());
        }


        return null;
    }
    
    
    public List<Capacidad> getCapacidadOverConsu(String token, String threePlId, String anio, String semana, String estado) {
        threePlId = threePlId != null ? threePlId.replaceAll("[\\s,]", "") : "";

        if (anio == null || anio.trim().isEmpty()) {
            anio = String.valueOf(Year.now().getValue());
        }

        if (semana == null || semana.trim().isEmpty()) {
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            semana = String.valueOf(LocalDate.now().get(weekFields.weekOfWeekBasedYear()));
        }

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", token);

        StringBuilder urlBuilder = new StringBuilder(
            params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP)
            + Constantes.ENDPOINT_CAPACIDADES_MKP + "/consumo"
        );

        List<String> queryParams = new ArrayList<>();
        queryParams.add("semana=" + semana);
        queryParams.add("anio=" + anio);

        if (threePlId != null && !threePlId.isEmpty()) {
            queryParams.add("_3plId=" + threePlId);
        }

        queryParams.add("categoria=estado");

        if (estado != null) {
            queryParams.add("categoriaId=" + estado);
        } else {
            System.out.println("⚠️ Advertencia: estado es nulo o vacío, no se incluirá en la URL.");
        }


        urlBuilder.append("?").append(String.join("&", queryParams));
        String url = urlBuilder.toString();

        System.out.println("📡 URL construida para getCapacidadOver: " + url);

        try {
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class
            );

            String jsonBody = responseEntity.getBody();
            System.out.println("📥 JSON crudo recibido:\n" + jsonBody);

            ResponseJSon responseJSon = JsonHelper.fromJson(jsonBody, ResponseJSon.class);

            if (responseJSon != null && "OK".equals(responseJSon.getCode())) {
                Type listType = new TypeToken<List<Capacidad>>() {}.getType();
                List<Capacidad> lstCapacidad = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);

                System.out.println("✅ Capacidad recibida: " + lstCapacidad.size() + " registros.");
                return lstCapacidad;
            } else {
                System.out.println("❌ Respuesta no válida o código distinto de OK.");
            }

        } catch (Exception ex) {
            System.out.println("❌ No se pudo obtener la capacidad: " + ex.getMessage());
        }


        return null;
    }
    
    public ResponseJSon insertCapacidadOver(String token, Capacidad capacidad) {
	    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

	    String url = params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP) 
	               + Constantes.ENDPOINT_CAPACIDADES_MKP;

	    try {
	        String json = JsonHelper.toJson(capacidad);

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_JSON);
	        headers.set("Authorization", token);
	        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

	        HttpEntity<String> request = new HttpEntity<>(json, headers);

	        ResponseEntity<ResponseJSon> response = restTemplate.postForEntity(url, request, ResponseJSon.class);
	        return response.getBody();

	    } catch (Exception ex) {
	        ex.printStackTrace();

	        ResponseJSon errorResponse = new ResponseJSon();
	        errorResponse.setCode("ERROR");
	        errorResponse.setMessage("Error al insertar capacidad: " + ex.getMessage());
	        return errorResponse;
	    }
	}
    
    public ResponseJSon updateCapacidadOver(String token, List<Capacidad> capacidades) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());

        String url = 
                    params.get(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP) 
//                    "http://localhost:8025"
                   + Constantes.ENDPOINT_CAPACIDADES_MKP
                   +"/lst";

        try {
            String json = JsonHelper.toJson(capacidades);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", token);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<String> request = new HttpEntity<>(json, headers);

            ResponseEntity<ResponseJSon> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                request,
                ResponseJSon.class
            );

            return response.getBody();

        } catch (Exception ex) {
            ex.printStackTrace();

            ResponseJSon errorResponse = new ResponseJSon();
            errorResponse.setCode("ERROR");
            errorResponse.setMessage("Error al actualizar capacidad: " + ex.getMessage());
            return errorResponse;
        }
    }


}