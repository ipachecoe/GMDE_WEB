package com.liverpool.fourpl.dao;

import java.sql.Date;
import java.util.List;
import java.util.Map;

import com.liverpool.fourpl.beans.Estatus;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.Menu;
import com.liverpool.fourpl.beans.TarifaAuditoria;
import com.liverpool.fourpl.beans.TipoEntrega;
import com.liverpool.fourpl.beans.TipoServicio;
import com.liverpool.fourpl.beans.guia.EstatusBuzon;
import com.liverpool.fourpl.beans.guia.EstatusBuzonOMS;

public interface UtilDao {
	public Map<String,String> getParametros();
	public String getTextPerfil(String perfilId);	
	public String getName3PL(String _3plId,String fieldName);
	public String getGuiaRef(String guiaid, String empresa, String centro, String pl3);
	public String getGuiaRefNew(String strEmp, String strCentro, String str3PL, String strGuiaId);
	public String buscaEstatusLiverpool(String estatus, String pl3, String tipoCentro);
	public List<Estatus> getListEstatusLiv();
	public String getNotifSMS(String strEmp, String strCausa);
	public List<String> getNotifSMSMotivo(String strEmp, String strCausa);
	public List<String> getLogPoste();
	public GuiaEstatus buscaUltimoEstatusGuia(String guia);
    public GuiaEstatus buscaUltimoGuiaEstatus(String guia);
	public String buscaEstatusOMS(String estatus, String pl3, String tipoCentro);
	public com.liverpool.fourpl.beans.Estatus getEstatus(String id3pl, String estatus, String tipocentro);
	public com.liverpool.fourpl.beans.Usuario getUsuarioById(String usuarioId);
	public List<TipoServicio> getTipoServicioList(String estatus);
	public Integer saveTipoServicio(TipoServicio tipoServicio);
	public Integer updateTipoServicio(TipoServicio tipoServicio);
	public List<EstatusBuzon> buscaDatosGuiaBitacora(String guia);
	public List<EstatusBuzonOMS> buscaDatosGuiaBitacoraOMS(String guiaid);
	public List<TarifaAuditoria> getTarifaAudicionPorDia(Date fecha);
	public List<TarifaAuditoria> getTarifaAudicionPorDiaMKP(Date fecha);
	public List<Hub> getHubAsignados();
	public List<Menu> obtieneMenuPorPerfil(String perfilID);
	public String obtenerSiguienteFfcLp();
	public List<TipoEntrega> obtenerTipoEntregas();
	public List<Map<String, String>> obtenerGITipos();
    public List<Map<String, String>> obtenerMKPEstados();
    public List<Map<String, String>> obtenerMKPPaises();

}