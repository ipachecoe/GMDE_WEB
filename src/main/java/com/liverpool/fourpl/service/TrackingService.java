package com.liverpool.fourpl.service;

import java.util.List;
import java.util.Map;

import com.liverpool.fourpl.beans.Bitacora;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiasImg;
import com.liverpool.fourpl.beans.Motivo;
import com.liverpool.fourpl.beans.RequestApp;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.guia.Destinatario;
import com.liverpool.fourpl.beans.guia.GuiasRuta;
import com.liverpool.fourpl.beans.guia.RutaUsuario;
import com.liverpool.fourpl.varios.Notificacion;
import com.liverpool.fourpl.varios.Performance;

public interface TrackingService {
	public List<GuiaEstatus> getGuiasFree(GuiaEstatus guiaEstatus, String endPoint, String token);
	public ResponseJSon postSimpleGuia(GuiaEstatus guiaEstatus, String endPoint, String token);
	public ResponseJSon requestImagen(GuiasImg guiasImg, String endPoint, String token);
	public void requestGeoLoc(Object input, String endPoint, String token, char tipo );	
	public List<Motivo> getListRequest(String endPoint, String token);
	public Map<String,List<Destinatario>> getListAlertas(String userId, String fecha, String isNew,String endPoint, String token);
	public ResponseJSon postRequestApp(RequestApp ra, String endPoint, String token);
	public GuiasRuta castResponseJSonGRu(ResponseJSon responseObj);
	public List<RutaUsuario> castResponseJSonRU(ResponseJSon responseObj);
	public ResponseJSon postGuiaRequest(GuiaRequest gr, String endPoint, String token);
	public Performance postPerformance(Performance per, String endPoint, String token);
	public Performance castResponseJSonPer(ResponseJSon responseObj);
	public GuiasRuta postRequestApp1(RequestApp ra, String endPoint, String token);
	public ResponseJSon postNotificacion(Notificacion not, String endPoint, String token);
	public List<Bitacora> castResponseJSonBit(ResponseJSon responseObj);
	
}
