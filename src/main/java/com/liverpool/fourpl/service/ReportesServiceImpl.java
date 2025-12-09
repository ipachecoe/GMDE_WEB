package com.liverpool.fourpl.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.RequestIndicadores;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.dao.ReportesDao;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class ReportesServiceImpl implements ReportesService {

    @Autowired
    ReportesDao reporteDao;

    @Override
    public List<String> getRecordsReport(String typeReport, String empresa, String centro, String pl3,
                                         String estatus, String fecha, String tipo) {
        List<String> listRecords = new ArrayList<>();
        String strCabecero = "Guia ID" + "," + "Remision" + "," + "LP" + "," + "ShimentGroup" + "," + "ID Unico" + "," + "Referencia" + "," +
                "3PL ID" + "," + "3PL Alias" + "," + "Centro" + "," + "Empresa" + "," + "FechaCreacion"
                + "," + "Dest.Nombre" + "," + "Dest.Telefono" + "," + "Dest.CP" + "," + "Dest.Estado"
                + "," + "Dest.Municipio" + "," + "Estatus3PL" + "," + "EstatusLiv" + ","+ "EstatusEntGMDE"+
                ","+ "EstatusEntOMS" + "," + "FechaEstatus" + "," + "FechaGenGuia" + "," + "Usuario Moto" + "," +
                "Cod. SOMS" + "," + "Desc. SOMS" + "," + "Cod. EWM" + "," + "Desc. EWM" + "," +
                "GuiaTipoEnvio" + "," + "Placas" + "," + "Descripcion" + "," + "TipoServicio" + "\n";
        if (typeReport.equals("rgeneradas"))
            listRecords = reporteDao.getReporteCreadas(empresa, centro, pl3, fecha, tipo);
        else {
            listRecords = reporteDao.getReporteEstatus(empresa, centro, pl3, (estatus == null || estatus.isEmpty() ? null: estatus.replace(" ","")), fecha, tipo);
        }
        listRecords.add(0, strCabecero);
        return listRecords;
    }

    @Override
    public ResponseJSon restReporteKPI(String empresa, String anio, String mes, String endPoint, String authHeader, String usuario) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);

        RequestIndicadores requestIndicadores = new RequestIndicadores();
        requestIndicadores.setAnio(anio);
        requestIndicadores.setEmpresa(empresa);
        requestIndicadores.setMes(mes);
        requestIndicadores.setUsuario(usuario);

        HttpEntity<RequestIndicadores> entity = new HttpEntity<RequestIndicadores>(requestIndicadores,headers);

        ResponseJSon responseJSon = null;
        try{
            responseJSon = restTemplate.postForObject(endPoint, entity, ResponseJSon.class);
        }catch(Exception ex) {
            ex.printStackTrace();
            responseJSon = new ResponseJSon();
            responseJSon.setCode(Constantes.RESPONSE_ERR);
            responseJSon.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseJSon;
    }

    /**
     * Metodo para actualizar el estatus de la guia en GuiaEstatus
     * @param endPoint
     * @param authHeader
     * @return
     **/
    @Override
    public Boolean insertGuiaEstatus(GuiaEstatus guia, String endPoint, String authHeader) {
        GuiaEstatus usuarioEstatus = new GuiaEstatus();
        ResponseJSon responseJsonEstatus = requestInsertGuiaEstatus(guia, endPoint + Constantes.ENDPOINT_REPORTES + "/insertGuiaEstatus", authHeader);
        //ResponseJSon responseJsonEstatus = requestInsertGuiaEstatus(guia, "http://localhost:8080/ReportesApi/4pl/insertGuiaEstatus", authHeader);
        if (responseJsonEstatus.getCode().compareTo("OK") == 0) {
            return (Boolean) responseJsonEstatus.getData();
        }
        return false;
    }
    
    
    /**
     * Metodo para actualizar el estatus de la guia en GuiaEstatus solo guardara en gestor 
     * @param endPoint
     * @param authHeader
     * @return
     **/
    @Override
    public Boolean insertGuiaEstatusGestor(GuiaEstatus guia,  String endPoint, String authHeader) {
        GuiaEstatus usuarioEstatus = new GuiaEstatus();
        ResponseJSon responseJsonEstatus = requestInsertGuiaEstatusGmd(guia, endPoint + Constantes.ENDPOINT_REPORTES + "/insertGuiaEstatusGMD", authHeader);
//        ResponseJSon responseJsonEstatus = requestInsertGuiaEstatusGmd(guia, "http://localhost:8080/ReportesApi/4pl/insertGuiaEstatusGMD", authHeader);
        if (responseJsonEstatus.getCode().compareTo("OK") == 0) {
            return (Boolean) responseJsonEstatus.getData();
        }
        return false;
    }
    
    

    /**
     * Metodo para actualizar el estatus de la guia en GuiaEstatus
     * @param endPoint
     * @param authHeader
     * @return
     **/
    public ResponseJSon requestInsertGuiaEstatus(GuiaEstatus guia, String endPoint, String authHeader) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<GuiaEstatus> entityStatus = new HttpEntity<GuiaEstatus>(guia, headers);
        ResponseJSon responseEstatus = null;
        try {
            responseEstatus = restTemplate.postForObject(endPoint, entityStatus, ResponseJSon.class);
        } catch(Exception ex) {
            ex.printStackTrace();
            responseEstatus = new ResponseJSon();
            responseEstatus.setCode(Constantes.RESPONSE_ERR);
            responseEstatus.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseEstatus;
    }

    
    /**
     * Metodo para actualizar el estatus de la guia en GuiaEstatus
     * @param endPoint
     * @param authHeader
     * @return
     **/
    public ResponseJSon requestInsertGuiaEstatusGmd(GuiaEstatus guia,  String endPoint, String authHeader) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);      
        HttpEntity<GuiaEstatus> entityStatus = new HttpEntity<GuiaEstatus>(guia, headers);
        ResponseJSon responseEstatus = null;
        try {
            responseEstatus = restTemplate.postForObject(endPoint, entityStatus, ResponseJSon.class);
        } catch(Exception ex) {
            ex.printStackTrace();
            responseEstatus = new ResponseJSon();
            responseEstatus.setCode(Constantes.RESPONSE_ERR);
            responseEstatus.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseEstatus;
    }
    
    public List<Tarifa> getRedConHubAsignados(String hubId){
    	return reporteDao.getRedConHubAsignados(hubId);
    }
    
    @Override
    public List<String> getReportRedConHubAsignados(List<Tarifa> red) {
        List<String> listRecords = new ArrayList<>();
        String strCabecero = "Tipo de Red,Tienda,CP,Loc. Entrega,Microzona,CenProx,3PL\n";
        
        listRecords.add(strCabecero);
        listRecords.add(red.stream().map(r -> {
        	StringBuilder sb = new StringBuilder(r.getTipoRed()).append(",");
        	sb.append(r.getCentroNombre()).append(",")
        	.append(r.getCpIdDes()).append("-").append(r.getCpAsent()).append(",")
        	.append(r.getLocEntrega()).append(",")
        	.append(r.getMicrozona()).append(",")
        	.append(r.getHubNombre()).append(",")
        	.append(r.get_3PLId()).append("-").append(r.getPlNombre()).append("\n");
        	return sb.toString();
        }).reduce("", String::concat));
        
        return listRecords;
    }

}