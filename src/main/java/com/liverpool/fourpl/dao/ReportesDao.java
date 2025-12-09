package com.liverpool.fourpl.dao;

import java.util.List;

import com.liverpool.fourpl.beans.Tarifa;

public interface ReportesDao {
	public List<String> getReporteCreadas(String empresa, String centro, String pl3, String fecha, String tipo);
	public List<String> getReporteEstatus(String empresa, String centro, String pl3, String estatus, String fecha, String tipo);
	public List<Tarifa> getRedConHubAsignados(String hubId);
}