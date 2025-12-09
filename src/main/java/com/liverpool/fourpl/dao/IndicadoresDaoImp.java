package com.liverpool.fourpl.dao;

import java.util.Arrays;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;

import com.liverpool.fourpl.beans.RequestIndicadores;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Repository(Constantes.REPOSITORY_DAO)
public class IndicadoresDaoImp extends JdbcDaoSupport implements IndicadoresDao {

	@Autowired
	Constantes constants;
	
	@Autowired
	private DataSource dataSource;

	@PostConstruct
	private void initialize() {
		setDataSource(dataSource);
	}

	@Override
	public ResponseJSon queryIndicadores(RequestIndicadores reqInd, String endpoint, String authHeader) {
		RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
		HttpHeaders headers = new  HttpHeaders();
		HttpEntity<?> httpEntity;
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.set("Authorization", authHeader);
		httpEntity = reqInd == null ? new HttpEntity<>(headers) : new HttpEntity<>(reqInd,headers);
		ResponseJSon responseJSon = null;
		try{
			responseJSon = restTemplate.postForObject(endpoint, httpEntity, ResponseJSon.class);
		}catch(Exception ex) {
			ex.printStackTrace();
			responseJSon = new ResponseJSon();
			responseJSon.setCode(Constantes.RESPONSE_ERR);
			responseJSon.setMessage(Constantes.MSG_TIMEOUT);
		}
		return responseJSon;
	}

	@Override
	public Map<String, String> getParametros() {
		// TODO Auto-generated method stub
		return null;
	}

}
