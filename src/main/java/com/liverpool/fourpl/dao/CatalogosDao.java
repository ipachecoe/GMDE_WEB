package com.liverpool.fourpl.dao;

import java.util.List;
import java.util.Map;

public interface CatalogosDao {
	public Map<String, String> getCatalogoCentro(List<String> lista);
	public List<String> getTrazo(String guiaIDUnico);
	public List<List<String>> getEmpresa();
	public List<List<String>> get3PL();
	public List<List<String>> getDataKPIs(String fechaI, String fechaF);
	public List<List<String>> getRechazadas(String fechaI, String fechaF);
	public List<List<String>> getRechazadasAll(String fechaI, String fechaF);
}