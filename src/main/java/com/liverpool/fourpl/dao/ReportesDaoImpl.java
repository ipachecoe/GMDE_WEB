package com.liverpool.fourpl.dao;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.util.Constantes;

import oracle.jdbc.OracleTypes;

@Repository("reportesDao")
public class ReportesDaoImpl extends JdbcDaoSupport implements ReportesDao {
	
	@Autowired 
	private DataSource dataSource;
	
	@PostConstruct
    private void initialize() {
        setDataSource(dataSource);        
    }
	
	@Override
	public List<String> getReporteCreadas(String empresa, String centro, String pl3, String fecha, String tipo) {
		return this.getJdbcTemplate().execute(Constantes.CALL_REPO_GEN,
				new CallableStatementCallback<List<String>>() {
			@Override

			public List<String> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Connection cxn = cstmt.getConnection();
				cstmt.setString(1, empresa);
				cstmt.setString(2, centro);
				cstmt.setString(3, pl3);
				cstmt.setString(4, fecha);
				cstmt.setString(5, tipo);
				cstmt.registerOutParameter(6, Types.REF_CURSOR);
				cxn.setAutoCommit(false);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(6);
				List<String> listRecords = new ArrayList<>();
				while(rs.next()) {
					listRecords.add(rs.getString(1)+"\n");
				}
				rs.close();
				cstmt.close();
				return listRecords;
				
			}

		});
	}

	@Override
	public List<String> getReporteEstatus(String empresa, String centro, String pl3, String estatus, String fecha, String tipo) {
		return this.getJdbcTemplate().execute(Constantes.CALL_REPO_EST,
				new CallableStatementCallback<List<String>>() {
			@Override

			public List<String> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Connection cxn = cstmt.getConnection();
				cstmt.setString(1, empresa);
				cstmt.setString(2, centro);
				cstmt.setString(3, pl3);
				cstmt.setString(4, fecha);
				cstmt.setString(5, estatus);
				cstmt.setString(6, tipo);
				cstmt.registerOutParameter(7, Types.REF_CURSOR);
				cxn.setAutoCommit(false);
				cstmt.execute();
				
				ResultSet rs = (ResultSet) cstmt.getObject(7);
				List<String> listRecords = new ArrayList<>();
				while(rs.next()) {
					listRecords.add(rs.getString(1)+"\n");
				}
				rs.close();
				cstmt.close();
				return listRecords;
				
			}

		});
	}

	@Override
	public List<Tarifa> getRedConHubAsignados(String hubId) {
		return this.getJdbcTemplate().execute(Constantes.CALL_REPO_Red_CON_HUB,
				new CallableStatementCallback<List<Tarifa>>() {
			@Override

			public List<Tarifa> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {
				Connection cxn = cstmt.getConnection();
				cstmt.setString(1, hubId);
				cstmt.registerOutParameter(2, Types.REF_CURSOR);
				cxn.setAutoCommit(false);
				cstmt.execute();

				ResultSet rs = (ResultSet) cstmt.getObject(2);
				List<Tarifa> listRecords = new ArrayList<>();
				while(rs.next()) {
					Tarifa t = new Tarifa();
					t.setTipoRed(rs.getString("TipoRed"));
					t.setCentroId(rs.getString("CentroID"));
					t.setCentroNombre(rs.getString("CentroNombre"));
					t.setCpIdDes(rs.getString("CPID"));
					t.setCpAsent(rs.getString("CPAsentamiento"));
					t.setLocEntrega(rs.getString("LocEntrega"));
					t.setMicrozona(rs.getString("Microzona"));
					t.setHubNombre(rs.getString("HubNombre"));
					t.set_3PLId(rs.getString("3PLID"));
					t.setPlNombre(rs.getString("3PLNombre"));
					listRecords.add(t);
				}
				rs.close();
				cstmt.close();
				return listRecords;

			}

		});
	}

}
