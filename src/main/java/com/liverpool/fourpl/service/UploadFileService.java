package com.liverpool.fourpl.service;

import java.util.List;

public interface UploadFileService {
	public boolean isbError();
	public int insertIATAZona(List<String> listValue);
	public int insertRotulado(List<String> listValue);	
	public int insertZonaPrecio(List<String> listValue);
	
}
