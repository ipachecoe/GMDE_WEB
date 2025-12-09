package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;

public interface TarifaService {
	
	 public ResponseJSon requesMultipartTarifa(Object multipart, String endPoint, String authHeader);
	 public ResponseJSon requesTarifa(Object tarifa, String endPoint, String authHeader);
	 
	 public List<Tarifa> getTarifaPrioridad(Tarifa tarifa, String endPoint, String authHeader);
	 public List<Tarifa> getTarifaPrioridadBT(Tarifa tarifa, String endPoint, String authHeader);

	 
	 public ResponseJSon centro3PLPrioridaCero(Tarifa tarifa, String endPoint, String authHeader);
	 

}