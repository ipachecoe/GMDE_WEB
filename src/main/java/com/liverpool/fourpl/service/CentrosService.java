package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.ResponseJSon;


public interface CentrosService {
	  public ResponseJSon requestCenter(Center center, String endPoint, String authHeader);
	  
	  public ResponseJSon requesteEmpresa(String endPoint, String authHeader);
		public List<Center> getcenterAll(Center center,  String endPoint, String authHeader);
		public List<Center> getcentergetAllTable(Center center,String endPoint, String authHeader);

	  
	  


}
