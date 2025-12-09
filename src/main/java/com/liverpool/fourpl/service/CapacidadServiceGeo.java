package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.CapacidadAuditoriaBean;
import com.liverpool.fourpl.beans.CapacidadFlash;
import com.liverpool.fourpl.beans.CapacidadGeoAuditoriaBean;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface CapacidadServiceGeo {
	
	public ResponseJSon capacRequest(Object capacidadBean, String endPoint, String authHeader);
	public List<CapacidadFlash> parseListResponse(ResponseJSon responseJSon);
	public CapacidadFlash parseResponse(ResponseJSon responseJSon);
	public List<CapacidadGeoAuditoriaBean> parseAuditGeoResponse(ResponseJSon responseJSon);
	public List<CapacidadAuditoriaBean> parseAuditResponse(ResponseJSon responseJSon);

}
