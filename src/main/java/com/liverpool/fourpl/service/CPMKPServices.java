package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface CPMKPServices {
	  public ResponseJSon requestCP(CP center, String endPoint, String authHeader);
	  public List<CP> cpAcGetAll(String authHeader,String endPoint);
	  public List<CP> cpAcGetAllFilter(String authHeader,String endPoint, String cpFiltro, String municipioFiltro, String estadoFiltro, String ciudadFiltro);
	  public ResponseJSon requesMultipartCp(Object cp, String endPoint, String authHeader);
}
