package com.liverpool.fourpl.dao;

import java.util.List;

import com.liverpool.fourpl.beans.CapacidadGeoApartado;

public interface UploadFileDao {

	public int insertIATAZona(List<String> listValue) ;
	public int insertRotulado(List<String> listValue);	
	public int insertZonaPrecio(List<String> listValue);
	public int countTable(String strTableName);
	public List<CapacidadGeoApartado> buscaPorApartadoID(String apartadoId);	
	
}
