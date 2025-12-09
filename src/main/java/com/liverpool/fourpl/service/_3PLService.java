package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans._3PL;

public interface _3PLService {
	public List<_3PL> get3PLAll(String strEndPoint, String token);
	public ResponseJSon request3PL(_3PL pl, String endPoint, String authHeader);
	public List<_3PL> getAll_3pl(_3PL pl, String authHeader, String endPoint);
}
