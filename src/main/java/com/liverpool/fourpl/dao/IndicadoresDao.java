package com.liverpool.fourpl.dao;

import java.util.Map;

import com.liverpool.fourpl.beans.RequestIndicadores;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface IndicadoresDao {

	public ResponseJSon queryIndicadores(RequestIndicadores reqInd, String endpoint, String authHeader);

	public Map<String, String> getParametros();

}
