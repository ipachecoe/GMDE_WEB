package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.Estatus;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface EstatusService {
	 public ResponseJSon requesEstatus( Estatus estatus, String endPoint, String authHeader);
	 public List<Estatus> getAllestatusList(Estatus estatus, String endPoint, String authHeader);
}


