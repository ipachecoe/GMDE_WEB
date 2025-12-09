package com.liverpool.fourpl.service;


import java.io.InputStream;
import java.util.List;

import com.liverpool.fourpl.beans.CapacidadGeoApartado;
import com.liverpool.fourpl.beans.ConciliacionFile;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiaResponse;
import com.liverpool.fourpl.beans.Rechazadas;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Respuesta3PL;
import com.liverpool.fourpl.beans.TipoEstatusGuia;
import com.liverpool.fourpl.beans.guia.AcuseFolio;
import com.liverpool.fourpl.beans.guia.EstatusPush;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.contraguia.ObtieneSku;
import com.liverpool.fourpl.contraguia.Res;

public interface GuiaService {

    public Respuesta3PL requestGuia(SolicitudGuia sol, String endPoint, String authHeader);
    public ResponseJSon buscaGuias(GuiaRequest guia, String authHeader, String endPoint);
    public ResponseJSon buscaListaGuias(List<GuiaRequest> listaGuias, String authHeader, String endPoint);
    public ResponseJSon requesRechazadas(Rechazadas rechazadas, String endPoint , String  authHeader );
    public List<Rechazadas> rechazadasGetAll(Rechazadas rechazadas, String authHeader, String getGuiasRechazadas, String endPoint);
    public ResponseJSon requestGuiaEstatus(GuiaEstatus guiaEstatus, String endPoint , String  authHeader );
    public ResponseJSon requestAcuses(AcuseFolio af, String authHeader, String endPoint);
    public AcuseFolio getEstatusAcuse(AcuseFolio af, String authHeader, String endPoint);
    public AcuseFolio existeFolioGuia(AcuseFolio af, String authHeader, String endPoint);
    public boolean updateEstatusAcuse(AcuseFolio af, String authHeader, String endPoint);
    public boolean addGuiaFolio(AcuseFolio af, String authHeader, String endPoint);
    public List<AcuseFolio> listaFoliosGen(AcuseFolio af, String authHeader, String endPoint);
    public List<GuiaResponse> listaGuiaResponse(AcuseFolio af, String authHeader, String endPoint);
    public Res buscaSKU(ObtieneSku osku, String endPoint);
    public void requestUpdateEstatus(SolicitudGuia sol, String authHeader, String endPoint);
    public Respuesta3PL requestPushEstatus(EstatusPush sol, String authHeader, String endPoint);
    public List<TipoEstatusGuia> requestListaTipoEstatus(String endPoint , String authHeader);
    public String getEstatus3pl(GuiaEstatus guiaEstatus, String endPoint, String authHeader);
    public List<ConciliacionFile> getEstatusConciliacionFile(String endPoint, String authHeader);
    public InputStream getDownloadConciliacionFile(String endPoint, String authHeader, String fileName);
    public Boolean getDeleteConciliacionFile(String endPoint, String authHeader, String fileName);
    public ResponseJSon buscaIdUnico(GuiaRequest listaGuias, String authHeader, String endPoint);
    public ResponseJSon requestCancelarGuia(GuiaRequest guia, String endPoint, String authHeader);
    public List<CapacidadGeoApartado> getApartadoID(String apartadoId);

}