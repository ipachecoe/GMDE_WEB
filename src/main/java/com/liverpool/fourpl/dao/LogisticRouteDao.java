package com.liverpool.fourpl.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import com.liverpool.fourpl.util.Constantes;

@Repository
public class LogisticRouteDao extends JdbcDaoSupport {
	
	@Autowired
	Constantes constantes;
	@Autowired 
	private DataSource dataSource;
	
	@PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }
	
	public Map<String, String> getRoutes() {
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
}
