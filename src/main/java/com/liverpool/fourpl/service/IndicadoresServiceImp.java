package com.liverpool.fourpl.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.liverpool.fourpl.beans.RequestIndicadores;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.dao.IndicadoresDao;

@Service
public class IndicadoresServiceImp implements IndicadoresService {

	@Autowired
	private IndicadoresDao indicadoresDao;

	@Override
	public ResponseJSon queryIndicadores(RequestIndicadores reqInd, String endpoint, String authHeader) {
		return indicadoresDao.queryIndicadores(reqInd, endpoint, authHeader);
	}

	@Override
	public Map<String, String> getParametros() {
		return indicadoresDao.getParametros();
	}

}
