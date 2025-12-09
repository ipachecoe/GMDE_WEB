package com.liverpool.fourpl.service;

import java.sql.Date;
import java.util.List;
import java.util.Map;

import com.liverpool.fourpl.beans.Bitacora;
import com.liverpool.fourpl.beans.CambioEstatusOMS;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.EnviaGuiaZPLEWM;
import com.liverpool.fourpl.beans.Estatus;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.Menu;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Respuesta4PL;
import com.liverpool.fourpl.beans.TarifaAuditoria;
import com.liverpool.fourpl.beans.Version;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.varios.Zona;

public interface UtilService {
	public Map<String,String> getParametros();
	public String getTextPerfil(String perfilId);
	public ResponseJSon getPrivilegios(String perfilId, String endPoint, String token);
	public Boolean guardarBitacora(Bitacora bitacora, String endpoint);
	public String consultaTrazabilidad(String remision, String endPoint);
	public String getName3PL(String _3plId, String fieldName);
	public ResponseJSon requestBrokerGateway(CambioEstatusSOMS ces, String endpointBroker);
	public ResponseJSon requestApigeeGatewayOms(CambioEstatusOMS cesoms, String endpointEstatusOMS, String endpointApikeyOMS);
	public String getGuiaRef(String guiaid, String empresa, String centro, String pl3);
	public String buscaEstatusLiverpool(String estatus, String pl3, String tipoCentro);
	public String buscaEstatusLiverpool(String estatus, String pl3);
	public List<Estatus> getListEstatusLiv();
	public ResponseJSon requestBrokerGatewayGG(Respuesta4PL resp4PL, String endpointBroker);
	public List<Version> getVersiones(String endPoint);
	public String getGuiaRefNew(String strEmp, String strCentro, String str3PL, String strGuiaId);
	public String getNotifSMS(String strEmp, String strCausa);
	public void sendNotificaciones(SolicitudGuia sol, String strCausal, String strTexto, String dominio, String endPoint);
	public List<String> getNotifSMSMotivo(String strEmp, String strCausa);
	public List<String> getLogPoste();
	public ResponseJSon requestBrokerGatewayEWM(EnviaGuiaZPLEWM zpl, String endpointBroker);
	public void updateEstatusSOMS(String endPointUpdate, GuiaEstatus guiaP, ResponseJSon rJson, String token);
	public GuiaEstatus buscaUltimoEstatusGuia(String guia);
    public GuiaEstatus buscaUltimoGuiaEstatus(String guia);
	public ResponseJSon requestZona(Zona zona, String endPoint, String authHeader);
	public String buscaEstatusOms(String estatus, String pl3, String tipoCentro);
	public void requestIngestaMicroCherwell(SolicitudGuia sol, String endPoint);
	public com.liverpool.fourpl.beans.Usuario getUsuarioById(String usuarioId);
	public List<TarifaAuditoria> getTarifaAudicionPorDia(Date fecha);
	public List<TarifaAuditoria> getTarifaAudicionPorDiaMKP(Date fecha);
	public List<Hub> getHubAsignados();
	public List<Menu> obtieneMenuPorPerfil(String perfilID);
	public String obtenerSiguienteFfcLp();
}