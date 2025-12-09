package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.Mermas;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface MermasService {
	
	  public ResponseJSon request3plMermas(Mermas centerEmp, String endPoint, String authHeader);

	public List<Mermas>getMermas(Mermas mermas, String endpoin, String authHeader);
	

}
