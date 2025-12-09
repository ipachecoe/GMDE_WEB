package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;

public interface TarifaSuburbiaService {
	 public ResponseJSon requesTarifa(Tarifa tarifa, String endPoint, String authHeader);
	 
	 public List<Tarifa> getTarifaPrioridad(Tarifa tarifa, String endPoint, String authHeader);
	 
	 public ResponseJSon centro3PLPrioridaCero(Tarifa tarifa, String endPoint, String authHeader);
	 

}
