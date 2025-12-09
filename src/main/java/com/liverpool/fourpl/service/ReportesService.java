package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;

public interface ReportesService {
	public List<String> getRecordsReport(String typeReport, String empresa, String centro, String pl3, String estatus, String fecha, String tipo );
	public ResponseJSon restReporteKPI(String empresa, String anio, String mes, String endPoint, String authHeader, String usuario);
    public Boolean insertGuiaEstatus(GuiaEstatus guia, String endPoint , String authHeader);
    public Boolean insertGuiaEstatusGestor(GuiaEstatus guia, String endPoint , String authHeader);
    public List<Tarifa> getRedConHubAsignados(String hubId);
    public List<String> getReportRedConHubAsignados(List<Tarifa> red);
    
}