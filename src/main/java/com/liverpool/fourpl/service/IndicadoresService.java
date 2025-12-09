package com.liverpool.fourpl.service;

import java.util.Map;

import com.liverpool.fourpl.beans.RequestIndicadores;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface IndicadoresService {

	public ResponseJSon queryIndicadores(RequestIndicadores reqInd, String endpoint, String authHeader);

	public Map<String, String> getParametros();

}
