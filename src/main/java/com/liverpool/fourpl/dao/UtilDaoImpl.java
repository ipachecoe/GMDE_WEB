package com.liverpool.fourpl.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import com.liverpool.fourpl.beans.Estatus;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.Menu;
import com.liverpool.fourpl.beans.TarifaAuditoria;
import com.liverpool.fourpl.beans.TipoEntrega;
import com.liverpool.fourpl.beans.TipoServicio;
import com.liverpool.fourpl.beans.guia.EstatusBuzon;
import com.liverpool.fourpl.beans.guia.EstatusBuzonOMS;
import com.liverpool.fourpl.util.Constantes;

import oracle.jdbc.OracleTypes;

@Repository("utilDao")
public class UtilDaoImpl extends JdbcDaoSupport implements UtilDao {
	
	@Autowired
	Constantes constantes;
	@Autowired 
	private DataSource dataSource;
	
	@PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }
	
	@Override
	public Map<String, String> getParametros() {
		Map<String,String> mapParam = this.getJdbcTemplate().execute(Constantes.CALL_PARAMETROS,
				new CallableStatementCallback<Map<String,String>>() {
			@Override

			public Map<String,String> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Map<String,String> mapP = new HashMap<String,String>();

				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);
				
				cstmt.registerOutParameter(1, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(1);
				
				while(rs.next()) {
					mapP.put(rs.getString(1), rs.getString(2));
				}
				return mapP;
				
			}

		});
		
		return mapParam;
	}

	@Override
	public String getTextPerfil(String perfilId) {
		String strPerfilText = this.getJdbcTemplate().execute(Constantes.CALL_GET_PERFIL,
				new CallableStatementCallback<String>() {
			@Override

			public String doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, perfilId);
				cstmt.registerOutParameter(2, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(2);
				String strPerfil = new String();
				while(rs.next()) {
					strPerfil =rs.getString(2);
				}
				return strPerfil;
				
			}

		});
		
		return strPerfilText;
	}

	@Override
	public String getName3PL(String _3plId, String fieldName) {
		return this.getJdbcTemplate().execute(Constantes.CALL_GET_3PL,
				new CallableStatementCallback<String>() {
			@Override

			public String doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, _3plId);
				cstmt.registerOutParameter(2, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(2);
				String strPerfil = new String();
				while(rs.next()) {
					strPerfil =rs.getString(fieldName);
				}
				return strPerfil;
				
			}

		});
	}

	@Override
	public String getGuiaRef(String guiaid, String empresa, String centro, String pl3) {
		return this.getJdbcTemplate().execute(Constantes.CALL_BUSCAGUIAID,
				new CallableStatementCallback<String>() {
			@Override

			public String doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, guiaid);
				cstmt.setString(2, centro);
				cstmt.setString(3, empresa);
				cstmt.setString(4, pl3);
				cstmt.registerOutParameter(5, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(5);
				String strRef = "";
				while(rs.next()) {
					strRef = rs.getString("GuiaReferencia");
				}
				return strRef;
			}

		});
	}

	@Override
	public String buscaEstatusLiverpool(String estatus, String pl3, String tipoCentro) {
		String qry = "call \"GUIAS_4PL\".\"buscaEstatusLiverpool\"(?,?,?,?)";
		String res = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<String>() {
			@Override
			public String doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, pl3);
				cstmt.setString(2, estatus);
				cstmt.setString(3, tipoCentro);
				cstmt.registerOutParameter(4, Types.REF_CURSOR);
				cstmt.execute();
				String re = "";
				ResultSet rs = (ResultSet) cstmt.getObject(4);
				while(rs.next()) {
					re = rs.getString("EstatusEntLiv");
				}
				return re;
			}
		});
		return res;
	}

	@Override
	public List<Estatus> getListEstatusLiv() {
		String qry = "select DISTINCT \"EstatusEntLiv\" from \"EstatusEntrega\"";
		return this.getJdbcTemplate().query(qry,(rs,rowNum) -> new Estatus("", "", rs.getString("EstatusEntLiv")) );
						
	}

	@Override
	public String getGuiaRefNew(String strEmp, String strCentro, String str3PL, String strGuiaId) {
		return this.getJdbcTemplate().execute(Constantes.CALL_BUSCAGUIAID2,
				new CallableStatementCallback<String>() {
			@Override

			public String doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, strGuiaId);
				cstmt.setString(2, strCentro);
				cstmt.setString(3, strEmp);
				cstmt.setString(4, str3PL);
				cstmt.registerOutParameter(5, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(5);
				String strRef = "";
				while(rs.next()) {
					strRef = rs.getString("GuiaReferencia");
				}
				return strRef;
			}

		});
	}

	@Override
	public String getNotifSMS(String strEmp, String strCausa) {
		return this.getJdbcTemplate().execute(Constantes.CALL_BUSCA_NOTIF_SMS,
				new CallableStatementCallback<String>() {
			@Override

			public String doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, strEmp);
				cstmt.setString(2, strCausa);
				cstmt.registerOutParameter(3, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(3);
				String strSMS = "";
				while(rs.next()) {
					strSMS = rs.getString("Texto");
				}
				return strSMS;
			}

		});
	}
	
	@Override
	public List<String> getNotifSMSMotivo(String strEmp, String strCausa) {
		return this.getJdbcTemplate().execute(Constantes.CALL_BUSCA_NOTIF_SMS_MOTIVO,
				new CallableStatementCallback<List<String>>() {
			@Override

			public List<String> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {

				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, strEmp);
				cstmt.setString(2, strCausa);
				cstmt.registerOutParameter(3, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(3);
				
				List<String> listTexto = new ArrayList<String>();
				
				while(rs.next()) {
					listTexto.add(rs.getString("TipoNotif"));
					listTexto.add(rs.getString("Texto"));
				}
				return listTexto;
			}

		});
	}

	@Override
	public List<String> getLogPoste() {
		return this.getJdbcTemplate().execute("call \"REPORTES_4PL\".\"getLogPosteo\"(?)",
				new CallableStatementCallback<List<String>>() {
			@Override

			public List<String> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {

				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.registerOutParameter(1, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(1);				
				
				List<String> listTexto = new ArrayList<String>();
				
				while(rs.next()) {
					listTexto.add(rs.getString("LogTexto"));
				}
				return listTexto;
			}

		});
	}
	
	@Override
	public GuiaEstatus buscaUltimoEstatusGuia(String guia) {
		String qry = "call \"GUIAS_4PL\".\"seleccionaGuiasEstatus\"(?,?,?,?)";
		GuiaEstatus ges = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<GuiaEstatus>() {
			@Override
			public GuiaEstatus doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				GuiaEstatus ge = new GuiaEstatus();

				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, "");
				cstmt.setString(2, guia);
				cstmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
				cstmt.registerOutParameter(4, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(4);
				while(rs.next()) {
					ge.setEstatus(rs.getString("GuiaEstatus"));
					ge.setEstatusID(rs.getString("GuiaEstatusID"));
                    ge.setGuiaEstatusID(rs.getString("GuiaEstatusID"));
				}
				rs.close();
				cstmt.close();
				return ge;
			}
		});
		return ges;
	}

    @Override
    public GuiaEstatus buscaUltimoGuiaEstatus(String guia) {
        GuiaEstatus ges = this.getJdbcTemplate().execute(Constantes.CALL_BUSCA_ULTIMA_GUIA_ESTATUS, new CallableStatementCallback<GuiaEstatus>() {
            @Override
            public GuiaEstatus doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
                GuiaEstatus ge = new GuiaEstatus();

				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

                cstmt.setString(1, guia);
                cstmt.registerOutParameter(2, Types.REF_CURSOR);
                cstmt.execute();

                ResultSet rs = (ResultSet) cstmt.getObject(2);
                while(rs.next()) {
                    ge.setEstatus(rs.getString("GuiaEstatus"));
                }
                rs.close();
                cstmt.close();
                return ge;
            }
        });
        return ges;
    }
	
	@Override
	public String buscaEstatusOMS(String estatus, String pl3, String tipoCentro) {
		String qry = "call \"GUIAS_4PL\".\"buscaEstatusOMS\"(?,?,?,?)";
		String res = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<String>() {
			@Override
			public String doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, pl3);
				cstmt.setString(2, estatus);
				cstmt.setString(3, tipoCentro);
				cstmt.registerOutParameter(4, Types.REF_CURSOR);
				cstmt.execute();
				String re = "";
				ResultSet rs = (ResultSet) cstmt.getObject(4);
				while(rs.next()) {
					re = rs.getString("EstatusEntOMS");
				}
				return re;
			}
		});
		return res;
	}
	@Override
	public com.liverpool.fourpl.beans.Estatus getEstatus(String id3pl, String estatus, String tipocentro) {
		return this.getJdbcTemplate().execute("call \"ESTATUS_4PL\".\"getEstatus\"(?,?,?,?)", new CallableStatementCallback<com.liverpool.fourpl.beans.Estatus>() {
			@Override
			public com.liverpool.fourpl.beans.Estatus doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, id3pl);
				cstmt.setString(2, estatus);
				cstmt.setString(3, tipocentro);
				cstmt.registerOutParameter(4, Types.REF_CURSOR);
				cstmt.execute();
				ResultSet rs = (ResultSet) cstmt.getObject(4);
				boolean bVal = false;
				com.liverpool.fourpl.beans.Estatus estatusR = new com.liverpool.fourpl.beans.Estatus();
				while(rs.next()) {
					bVal = true;
					estatusR.set_3plid(rs.getString("3PLID"));
					estatusR.setEstatusEnt3PL(rs.getString("EstatusEnt3PL"));
					estatusR.setEstatusEntLiv(rs.getString("EstatusEntLiv"));
					estatusR.setEstatusEntIdCreacion(rs.getString("EstatusEntIDCreacion"));
					try {
						estatusR.setEstatusEntFechaCreacion(String.valueOf(rs.getTimestamp("EstatusEntFechaCreacion").getTime()));
					}catch(Exception e) {}
					estatusR.setTipoCentro(rs.getString("EstatusTipoCentro"));
					estatusR.setEmpresa(rs.getString("CentroEmpresa"));
					estatusR.setEstatusEntOms(rs.getString("EstatusEntOMS"));
					estatusR.setEstatusEntTitulo(rs.getString("EstatusEntTitulo"));
					estatusR.setEstatusEntDescripcion(rs.getString("EstatusEntDescripcion"));
					estatusR.setEstatusEntWarning(rs.getString("EstatusEntWarning"));
					estatusR.setEstatusEntEnvio(rs.getString("EstatusEntEnvio"));
					
				}
				rs.close();
				cstmt.close();
				return bVal ? estatusR : null;
			}
		});
	}
	// Servicio para consulta de usuarios
	@Override
	public com.liverpool.fourpl.beans.Usuario getUsuarioById(String usuarioId) {
		com.liverpool.fourpl.beans.Usuario usuarioRet = this.getJdbcTemplate().execute("call \"USUARIO_4PL\".\"getUsuarioById\"(?,?)",
				new CallableStatementCallback<com.liverpool.fourpl.beans.Usuario>() {
			@Override
			public com.liverpool.fourpl.beans.Usuario doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				com.liverpool.fourpl.beans.Usuario usuario = new com.liverpool.fourpl.beans.Usuario();

				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, usuarioId);
				cstmt.registerOutParameter(2, Types.REF_CURSOR);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(2);
				boolean bVal = false;
				
				while(rs.next()) {
					bVal = true;
					usuario.setUsuarioId(rs.getString("UsuarioID"));
					usuario.setPerfilId(rs.getString("PerfilID"));
					usuario.setCentroId(rs.getString("CentroID"));
					usuario.setCentroEmpresa(rs.getString("CentroEmpresa"));
					usuario.setUsuarioNombre(rs.getString("UsuarioNombre"));
					usuario.setUsuarioCorreo(rs.getString("UsuarioCorreo"));
					usuario.setUsuarioEstatus(rs.getString("UsuarioEstatus"));
					usuario.setUsuarioPassword(rs.getString("UsuarioContrasena"));
					usuario.setIdCrea(rs.getString("UsuarioIDCreacion"));
					usuario.setCentroEmpName(rs.getString("EmpresaNombre"));
					try {
						usuario.setTsCrea(rs.getTimestamp("UsuarioFechaCreacion").getTime());
					}catch(Exception e) {}
					try {
						usuario.setFechaIngreso(rs.getTimestamp("UsuarioFechaIngreso").getTime());
					}catch(Exception e) {}
					try {
						usuario.setFechaNac(rs.getTimestamp("UsuarioFechaNac").getTime());
					}catch(Exception e) {}
					
					usuario.set_3PLId(rs.getString("Usuario3PL"));
				}
				rs.close();
				cstmt.close();
				return bVal ? usuario : null;
			}
		});
		return usuarioRet;
	}
	
	/** Consulta de Tipo Servicio **/
	@Override
	public List<TipoServicio> getTipoServicioList(String estatus) {
		return this.getJdbcTemplate().execute("call \"USUARIO_4PL\".\"getTipoServicio\"(?,?)", new CallableStatementCallback<List<TipoServicio>>() {
			@Override
			public List<TipoServicio> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {

				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, estatus);
				cstmt.registerOutParameter(2, Types.REF_CURSOR);
				cstmt.execute();
				ResultSet rs = (ResultSet) cstmt.getObject(2);				
				List<TipoServicio> listTipoServicio = new ArrayList<TipoServicio>();
				
				if (rs != null) {
					while(rs.next()) {
						TipoServicio ts = new TipoServicio();
						ts.setTipoServicioId(rs.getInt("TipoServicioID"));
						ts.setTipoServicioNombre(rs.getString("TipoServicioNombre"));
						ts.setEstatus(rs.getString("Estatus"));
						listTipoServicio.add(ts);
					}
					rs.close();
				}
				cstmt.close();
				return listTipoServicio;
			}

		});
	}
	
	@Override
	public Integer saveTipoServicio(TipoServicio tipoServicio) {
		return this.getJdbcTemplate().execute("call \"USUARIO_4PL\".\"insertTipoServicio\"(?,?)", new CallableStatementCallback<Integer>() {
			@Override
			public Integer doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				cstmt.setString(1, tipoServicio.getTipoServicioNombre());
				cstmt.registerOutParameter(2, OracleTypes.NUMBER);
				cstmt.execute();
				Integer res = cstmt.getInt(2);
                cstmt.close();
                return res;
			}

		});
	}
	
	@Override
	public Integer updateTipoServicio(TipoServicio tipoServicio) {
		return this.getJdbcTemplate().execute("call \"USUARIO_4PL\".\"updateTipoServicio\"(?,?,?,?)", new CallableStatementCallback<Integer>() {
			@Override
			public Integer doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				cstmt.setInt(1, tipoServicio.getTipoServicioId());
				cstmt.setString(2, tipoServicio.getTipoServicioNombre());
				cstmt.setString(3, tipoServicio.getEstatus());
				cstmt.registerOutParameter(4, OracleTypes.NUMBER);
				cstmt.execute();
				Integer res = cstmt.getInt(4);
                cstmt.close();
                return res;
			}

		});
	}


	@Override
	public List<EstatusBuzonOMS> buscaDatosGuiaBitacoraOMS(final String guiaid) {
		String qry = "call \"BUZON_ESTATUS_4PL\".\"getGuiaIDOMS\"(?, ?)";
		List<EstatusBuzonOMS> lstRet = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<EstatusBuzonOMS>>() {
			@Override
			public List<EstatusBuzonOMS> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				List<EstatusBuzonOMS> lst = new ArrayList<EstatusBuzonOMS>();

				cstmt.setString(1, guiaid);
				cstmt.registerOutParameter(2, java.sql.Types.REF_CURSOR);
				cstmt.execute();

				ResultSet rs = (ResultSet) cstmt.getObject(2);

				while(rs.next()) {
					EstatusBuzonOMS ebOMS = new EstatusBuzonOMS();
					ebOMS.setFechaCreacion(rs.getTimestamp("fechaCreacion"));
					ebOMS.setOrden(rs.getString("orden"));
					ebOMS.setCentroId("CentroID");
					ebOMS.setCentroEmpresa("CentroEmpresa");
					ebOMS.setSku(rs.getString("sku"));
					ebOMS.setPz(rs.getString("pz"));
					ebOMS.setLp(rs.getString("lp"));
					ebOMS.setGuia(rs.getString("guia"));
					ebOMS.setEstatusOMS(rs.getString("estatusOMS"));
					ebOMS.setFechaEstatus(rs.getString("fechaEstatus"));
					ebOMS.setEstatusGestor(rs.getString("estatusGestor"));
					ebOMS.setFechaEnvio(rs.getString("fechaEnvio"));
					ebOMS.setStatusEnvio(rs.getBoolean("enviado"));
					ebOMS.setEstatusId(rs.getString("guiaEstatusID"));

					
					lst.add(ebOMS);
				}
				rs.close();
				cstmt.close();
				return lst;
			}
		});
		return lstRet;
	}

	@Override
	public List<EstatusBuzon> buscaDatosGuiaBitacora(final String guiaid) {	
		String qry = "call \"BUZON_ESTATUS_4PL\".\"getBitacoraEstatus\"(?,?)";
		List<EstatusBuzon> lstRet = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<EstatusBuzon>>() {
			@Override
			public List<EstatusBuzon> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				List<EstatusBuzon> lst = new ArrayList<EstatusBuzon>();
				cstmt.setString(1, guiaid);				
				cstmt.registerOutParameter(2, Types.REF_CURSOR);
				cstmt.execute();

				ResultSet rs = (ResultSet) cstmt.getObject(2);
				while(rs.next()) {
					EstatusBuzon sol = new EstatusBuzon();
					sol.setGuiaID(rs.getString("GuiaID"));
					sol.setTnReferencia(rs.getString("GuiaReferencia"));
				    sol.setRemision(rs.getString("GuiaRemision"));
					sol.setlP(rs.getString("LP"));
					sol.setGuiaEstatus4PL(rs.getString("EstatusEntLiv"));
					sol.setIntentos(rs.getString("Nointentos"));
					sol.setCodSoms(rs.getString("CodiSoms"));
					sol.setFechaIntento(rs.getTimestamp("Fechaintento"));					
					sol.setResSOMS(rs.getString("MsjSOMS"));
					lst.add(sol);
				}
				rs.close();
				cstmt.close();
				return lst;
			}
		});
		return lstRet;
	}

	@Override
	public List<TarifaAuditoria> getTarifaAudicionPorDia(Date fecha){
		String qry = "call \"TARIFA_4PL\".\"getAudicionPorDia\"(?,?)";
		List<TarifaAuditoria> lstRet = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<TarifaAuditoria>>() {
			@Override
			public List<TarifaAuditoria> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				List<TarifaAuditoria> lst = new ArrayList<TarifaAuditoria>();
				cstmt.setDate(1, fecha);				
				cstmt.registerOutParameter(2,  Types.REF_CURSOR);
				cstmt.execute();

				ResultSet rs = (ResultSet) cstmt.getObject(2);
				while(rs.next()) {
					TarifaAuditoria sol = new TarifaAuditoria();
					sol.setUsuarioId(rs.getString("UsuarioId"));
					sol.setAccion(rs.getString("Tipo"));
				    sol.setFechaModificacion(rs.getDate("FechaCreacion"));
					sol.setResultado(rs.getString("Peticion") + " --> " + rs.getString("Respuesta"));
					sol.setUsuarioNombre(rs.getString("UsuarioNombre"));
					lst.add(sol);
				}
				rs.close();
				cstmt.close();
				return lst;
			}
		});
		return lstRet;
	}


	@Override
	public List<TarifaAuditoria> getTarifaAudicionPorDiaMKP(Date fecha){
		String qry = "call \"MKP_TARIFA_4PL\".\"getAudicionPorDia\"(?,?)";
		List<TarifaAuditoria> lstRet = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<TarifaAuditoria>>() {
			@Override
			public List<TarifaAuditoria> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				List<TarifaAuditoria> lst = new ArrayList<TarifaAuditoria>();
				cstmt.setDate(1, fecha);				
				cstmt.registerOutParameter(2,  Types.REF_CURSOR);
				cstmt.execute();

				ResultSet rs = (ResultSet) cstmt.getObject(2);
				while(rs.next()) {
					TarifaAuditoria sol = new TarifaAuditoria();
					sol.setUsuarioId(rs.getString("UsuarioId"));
					sol.setAccion(rs.getString("Tipo"));
				    sol.setFechaModificacion(rs.getDate("FechaCreacion"));
					sol.setResultado(rs.getString("Peticion") + " --> " + rs.getString("Respuesta"));
					sol.setUsuarioNombre(rs.getString("UsuarioNombre"));
					lst.add(sol);
				}
				rs.close();
				cstmt.close();
				return lst;
			}
		});
		return lstRet;
	}

	@Override
	public List<Hub> getHubAsignados(){
		String qry = "call \"UTIL_4PL\".\"getHubAsignados\"(?)";
		List<Hub> lstRet = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<Hub>>() {
			@Override
			public List<Hub> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				List<Hub> lst = new ArrayList<Hub>();			
				cstmt.registerOutParameter(1, Types.REF_CURSOR);
				cstmt.execute();

				ResultSet rs = (ResultSet) cstmt.getObject(1);
				while(rs.next()) {
					Hub h = new Hub();
					h.setHubID(rs.getString("HubID"));
					h.setHubNombre(rs.getString("HubNombre"));
					lst.add(h);
				}
				rs.close();
				cstmt.close();
				return lst;
			}
		});
		return lstRet;
	}
	
	@Override
    public List<Menu> obtieneMenuPorPerfil(String perfilID) {
        String qry = "call \"UTIL_4PL\".\"obtieneMenu\"(?,?)";
        return this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<Menu>>() {
            @Override
            public List<Menu> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
                
                Connection con = cstmt.getConnection();
                con.setAutoCommit(false);

                cstmt.setString(1, perfilID);
                cstmt.registerOutParameter(2, Types.REF_CURSOR);
                cstmt.execute();
                ResultSet rs = (ResultSet) cstmt.getObject(2);
                
                List<Menu> menu = new ArrayList<>();
                Map<Integer, List<Menu>> submenus = new HashMap<>();
                while(rs.next()) {
                    
                    Menu m = new Menu();
                    m.setAction(rs.getString("Action"));
                    m.setIcon(rs.getString("Icon"));
                    m.setJspPage(rs.getString("JSPPagina"));
                    m.setNamespace(rs.getString("Namespace"));
                    m.setStrNavigation(rs.getString("StrNavegacion"));
                    m.setTitle(rs.getString("Titulo"));
                    m.setMenuID(rs.getInt("MenuID"));
                    m.setOrden(rs.getInt("Orden"));
                    
                    Integer parentID = rs.getInt("PadreMenuID");
                    if(parentID != null && parentID > 0) {
                        if(!submenus.containsKey(parentID)) {
                            submenus.put(parentID, new ArrayList<Menu>());
                        }
                        submenus.get(parentID).add(m);
                    }else {
                        menu.add(m);
                    }
                }
                
                menu.sort((m1, m2) -> m1.getOrden().compareTo(m2.getOrden()));
                
                for(Menu m : menu) {
                    if(submenus.containsKey(m.getMenuID())) {
                        submenus.get(m.getMenuID()).sort((m1, m2) -> m1.getOrden().compareTo(m2.getOrden()));
                        m.setSubMenus(submenus.get(m.getMenuID()));
                    }
                }
                
                return menu;
            }
        });
	}
	
	@Override
    public String obtenerSiguienteFfcLp() {
        String qry = "{ ? = call \"GUIAS2_4PL_V2\".\"obtener_siguiente_ffc_lp\"() }";

        return this.getJdbcTemplate().execute(qry, new CallableStatementCallback<String>() {
            @Override
            public String doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
                cstmt.registerOutParameter(1, Types.VARCHAR);
                cstmt.execute();
                return cstmt.getString(1);
            }
        });
    }
	
	@Override
    public List<TipoEntrega> obtenerTipoEntregas() {
        String qry = "call \"TARIFA_4PL\".\"getTipoEntregas\"(?)";
        return this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<TipoEntrega>>() {
            @Override
            public List<TipoEntrega> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
                
                Connection con = cstmt.getConnection();
                con.setAutoCommit(false);

                cstmt.registerOutParameter(1, Types.REF_CURSOR);
                cstmt.execute();
                ResultSet rs = (ResultSet) cstmt.getObject(1);
                
                List<TipoEntrega> tipoEntregas = new ArrayList<>();
                while(rs.next()) {
                    
                    TipoEntrega te = new TipoEntrega();
                    te.setId(rs.getString("Id"));
                    te.setNombre(rs.getString("Nombre"));
                    te.setOrden(rs.getInt("Orden"));
                    
                    tipoEntregas.add(te);
                }
                
                return tipoEntregas;
            }
        });
    }
	
	@Override
    public List<Map<String, String>> obtenerGITipos() {
        String qry = "call \"MKP_GUIAS_INTELIGENTES\".\"getGITipos\"(?)";
        return this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<Map<String, String>>>() {
            @Override
            public List<Map<String, String>> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
                
                Connection con = cstmt.getConnection();
                con.setAutoCommit(false);

                cstmt.registerOutParameter(1, Types.REF_CURSOR);
                cstmt.execute();
                ResultSet rs = (ResultSet) cstmt.getObject(1);
                
                List<Map<String, String>> gITipos = new ArrayList<>();
                while(rs.next()) {
                    
                    Map<String, String> gIT = new HashMap<String, String>();
                    gIT.put("id", rs.getString("GIId"));
                    gIT.put("descripcion", rs.getString("Descripcion"));
                    
                    gITipos.add(gIT);
                }
                
                return gITipos;
            }
        });
    }
	
	@Override
    public List<Map<String, String>> obtenerMKPEstados() {
        String qry = "call \"MKP_CP_4PL\".\"getCatEstado\"(?)";
        return this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<Map<String, String>>>() {
            @Override
            public List<Map<String, String>> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
                
                Connection con = cstmt.getConnection();
                con.setAutoCommit(false);

                cstmt.registerOutParameter(1, Types.REF_CURSOR);
                cstmt.execute();
                ResultSet rs = (ResultSet) cstmt.getObject(1);
                
                List<Map<String, String>> items = new ArrayList<>();
                while(rs.next()) {
                    
                    Map<String, String> item = new HashMap<String, String>();
                    item.put("id", rs.getString("Id"));
                    item.put("nombre", rs.getString("Nombre"));
                    
                    items.add(item);
                }
                
                return items;
            }
        });
    }
	
	@Override
    public List<Map<String, String>> obtenerMKPPaises() {
        String qry = "call \"MKP_CP_4PL\".\"getCatPais\"(?)";
        return this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<Map<String, String>>>() {
            @Override
            public List<Map<String, String>> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
                
                Connection con = cstmt.getConnection();
                con.setAutoCommit(false);

                cstmt.registerOutParameter(1, Types.REF_CURSOR);
                cstmt.execute();
                ResultSet rs = (ResultSet) cstmt.getObject(1);
                
                List<Map<String, String>> items = new ArrayList<>();
                while(rs.next()) {
                    
                    Map<String, String> item = new HashMap<String, String>();
                    item.put("id", rs.getString("Id"));
                    item.put("nombre", rs.getString("Nombre"));
                    
                    items.add(item);
                }
                
                return items;
            }
        });
    }


}
