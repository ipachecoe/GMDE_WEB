package com.liverpool.fourpl.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class CPMKPServicesImpl  implements CPMKPServices {


	List<CP> listCp;
	
	@Override
	public ResponseJSon requestCP(CP cp, String endPoint, String authHeader) {
		
		
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new  HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		HttpEntity<CP> entityCenter = new HttpEntity<CP>(cp,headers);			
		ResponseJSon responseJSon = null;
		try {
			responseJSon = restTemplate.postForObject(endPoint, entityCenter, ResponseJSon.class);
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
	public List<CP> cpAcGetAll(String authHeader,String endPoint) {
		
				listCp = new ArrayList<CP>();	
				ResponseJSon responseJSonCP = requestCP(null, endPoint + Constantes.ENDPOINT_CP_MKP + "/getAll", authHeader);				
					listCp = (List<CP>) responseJSonCP.getData();				
			return listCp;
		} 

	@SuppressWarnings("unchecked")
	@Override
	public List<CP> cpAcGetAllFilter(String authHeader,String endPoint, String cpFiltro, String municipioFiltro, String ciudadFiltro, String estadoFiltro) {
		
				listCp = new ArrayList<CP>();	

				   // Construye los parámetros de filtro
				   Map<String, String> queryParams = new HashMap<>();
				   if (cpFiltro != null && !cpFiltro.isEmpty()) {
					   queryParams.put("cpFiltro", cpFiltro);
				   }
				   if (municipioFiltro != null && !municipioFiltro.isEmpty()) {
					   queryParams.put("municipioFiltro", municipioFiltro);
				   }
				   if (ciudadFiltro != null && !ciudadFiltro.isEmpty()) {
					   queryParams.put("ciudadFiltro", ciudadFiltro);
				   }
				   if (estadoFiltro != null && !estadoFiltro.isEmpty()) {
					   queryParams.put("estadoFiltro", estadoFiltro);
				   }
			   
				   // Construye el endpoint dinámico con los filtros
				   String dynamicEndpoint = endPoint + Constantes.ENDPOINT_CP_MKP + "/getAllFilter";


				   
				   // Si hay filtros, agrega los parámetros a la URL
				   if (!queryParams.isEmpty()) {
					   String queryString = queryParams.entrySet()
							   .stream()
							   .map(entry -> entry.getKey() + "=" + entry.getValue())
							   .collect(Collectors.joining("&"));
					   dynamicEndpoint += "?" + queryString;
				   }
				
				
				
				ResponseJSon responseJSonCP = requestCP(null, dynamicEndpoint, authHeader);				
				listCp = (List<CP>) responseJSonCP.getData();				
			return listCp;
		} 


		@Override
		public ResponseJSon requesMultipartCp(Object cp, String endPoint, String authHeader) {

			RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
			HttpHeaders headers = new HttpHeaders();
			headers.set("Authorization", authHeader);
			headers.setContentType(MediaType.MULTIPART_FORM_DATA);

			HttpEntity<Object> entityCp = new HttpEntity<>(cp, headers);

			ResponseJSon responseJSonCp = null;
			try {
				responseJSonCp = restTemplate.postForObject(endPoint, entityCp, ResponseJSon.class);
			} catch (Exception ex) {
				ex.printStackTrace();
				responseJSonCp = new ResponseJSon();
				responseJSonCp.setCode(Constantes.RESPONSE_ERR);
				responseJSonCp.setMessage(Constantes.MSG_TIMEOUT);
			}
			return responseJSonCp;
		}
	
}
