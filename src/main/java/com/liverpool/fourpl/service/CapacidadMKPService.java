package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.CapacidadAuditoriaBean;
import com.liverpool.fourpl.beans.CapacidadBean;
import com.liverpool.fourpl.beans.CapacidadGeoAuditoriaBean;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface CapacidadMKPService {
	
	public ResponseJSon capacRequest(Object capacidadBean, String endPoint, String authHeader);
	public List<CapacidadBean> parseListResponse(ResponseJSon responseJSon);
	public CapacidadBean parseResponse(ResponseJSon responseJSon);
	public List<CapacidadGeoAuditoriaBean> parseAuditGeoResponse(ResponseJSon responseJSon);
	public List<CapacidadAuditoriaBean> parseAuditResponse(ResponseJSon responseJSon);

}
