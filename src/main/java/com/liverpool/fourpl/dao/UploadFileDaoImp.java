package com.liverpool.fourpl.dao;

import java.sql.BatchUpdateException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Repository;

import com.liverpool.fourpl.beans.CapacidadGeoApartado;
import com.liverpool.fourpl.util.Constantes;

@Repository("uploadFileDao")
public class UploadFileDaoImp extends JdbcDaoSupport implements UploadFileDao {
	
	@Autowired
	Constantes constantes;
	@Autowired 
	private DataSource dataSource;	
	
	private String strSchema;
	
	@PostConstruct
    private void initialize() {
        setDataSource(dataSource);
        try {
        	strSchema = this.getConnection().getMetaData().getUserName();
		} catch (CannotGetJdbcConnectionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
	
	private static String INSERT_IATAZONA = "insert into \"IATAZona\"(\"CentroEmpresa\",IATA,\"Zona\",\"Producto\",\"IDCreacion\",\"FechaCreacion\") values(?,?,?,?,?,sysdate)";
	private static String TRUNCATE_IATAZONA = "truncate table \"IATAZona\"";
	private static String INSERT_ROTULADO = "insert into \"Rotulado\"(\"CentroEmpresa\",CPID,\"Clave\",\"IDCreacion\",\"FechaCreacion\") values(?,?,?,?,sysdate)";
	private static String TRUNCATE_ROTULADO = "truncate table \"Rotulado\"";
	private static String INSERT_ZONAPRECIO = "insert into \"ZonaPrecio\"(\"CentroEmpresa\",\"Zona\",\"3PLID\",\"Peso\",\"Precio\",\"IDCreacion\",\"FechaCreacion\") values(?,?,?,?,?,?,sysdate)";
	private static String TRUNCATE_ZONAPRECIO = "truncate table \"ZonaPrecio\"";
	private static String COUNT_TABLE = "select count(*) COUNT from \"";
	
	@Override
	public int insertIATAZona(List<String> listValue) {		
		
		this.getJdbcTemplate().execute(TRUNCATE_IATAZONA);
		try {
			int[][] updateCounts = this.getJdbcTemplate().batchUpdate(INSERT_IATAZONA,listValue,1000,
			        new ParameterizedPreparedStatementSetter<String>() {
						@Override
			            public void setValues(PreparedStatement ps, String strValues)
							throws SQLException{
			            	try {
			            		String[] splitValues = strValues.split(",");
			                	ps.setString(1, splitValues[0]);
			                	ps.setString(2, splitValues[1]);
			                    ps.setInt(3, Integer.parseInt(splitValues[2]));
			                    ps.setString(4, splitValues[3]);
			                    ps.setString(5, splitValues[4]);
			            	}catch(NumberFormatException e){
			            		e.printStackTrace();
			            	}
			            }
			            
			        });
			int intReturn = 0;
			for(int[] intPos : updateCounts) {
				for(int intPos2 : intPos) {
					if(intPos2 == 1)
						intReturn++;
				}
			}
			
			return intReturn;
		}catch(Exception e){
                        
            return 0;
        }
				
	}

	@Override
	public int insertRotulado(List<String> listValue) {
		this.getJdbcTemplate().execute(TRUNCATE_ROTULADO);
		try {
			int[][] updateCounts = this.getJdbcTemplate().batchUpdate(INSERT_ROTULADO,listValue,1000,
                new ParameterizedPreparedStatementSetter<String>() {
                    public void setValues(PreparedStatement ps, String strValues)
						throws SQLException {
                    	String[] splitValues = strValues.split(",");
                    	ps.setString(1, splitValues[0]);
                    	ps.setString(2, splitValues[1]);
                    	ps.setString(3, splitValues[2]);
                        ps.setString(4, splitValues[3]);
                    }
                });
				
			int intReturn = 0;
			for(int[] intPos : updateCounts) {
				for(int intPos2 : intPos) {
					if(intPos2 == 1)
						intReturn++;
				}
			}
			
			return intReturn;
		}catch(Exception e){
	                    
	        return 0;
	    }
	}

	@Override
	public int insertZonaPrecio(List<String> listValue) {
		this.getJdbcTemplate().execute(TRUNCATE_ZONAPRECIO);
		try {
			int[][] updateCounts = this.getJdbcTemplate().batchUpdate(INSERT_ZONAPRECIO,listValue,1000,
                new ParameterizedPreparedStatementSetter<String>() {
                    public void setValues(PreparedStatement ps, String strValues)
						throws SQLException {
                    	String[] splitValues = strValues.split(",");
                    	ps.setString(1, splitValues[0]);
                    	ps.setInt(2, Integer.parseInt(splitValues[1]));
                    	ps.setString(3, splitValues[2]);
                    	ps.setDouble(4, Double.parseDouble(splitValues[3]));
                    	ps.setDouble(5, Double.parseDouble(splitValues[4]));
                        ps.setString(6, splitValues[5]);
                    }
                });
		
			int intReturn = 0;
			for(int[] intPos : updateCounts) {
				for(int intPos2 : intPos) {
					if(intPos2 == 1)
						intReturn++;
				}
			}
			
			return intReturn;
		}catch(Exception e){
	                    
	        return 0;
	    }
	}

	@Override
	public int countTable(String strTableName) {
		SqlRowSet srs = this.getJdbcTemplate().queryForRowSet(COUNT_TABLE + strTableName + "\""); 
		int rowCount = 0;
		while (srs.next()) {
		      rowCount =  srs.getInt("COUNT");
		    }
		return rowCount;
	}
	
	@Override
	public List<CapacidadGeoApartado> buscaPorApartadoID(String apartadoId) {
		String qry = "call \"GUIAS_4PL\".\"buscaPorApartadoID\"(?,?)";

		List<CapacidadGeoApartado> lstEstatus = this.getJdbcTemplate().execute(qry, new CallableStatementCallback<List<CapacidadGeoApartado>>() {
			@Override
			public List<CapacidadGeoApartado> doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {

				Connection con = cstmt.getConnection();
				con.setAutoCommit(false);

				cstmt.setString(1, apartadoId);
				cstmt.registerOutParameter(2, Types.REF_CURSOR);
				cstmt.execute();

				List<CapacidadGeoApartado> lista = new ArrayList<>();
				ResultSet rs = (ResultSet) cstmt.getObject(2);

				while (rs.next()) {
					CapacidadGeoApartado est = new CapacidadGeoApartado();
					est.setApartadoID(rs.getString("ApartadoID"));
					est.setCentroEmpresa(rs.getString("CentroEmpresa"));
					est.setCentroID(rs.getString("CentroID"));
					est.set_3PLID(rs.getString("3PLID"));
					est.setGuiaRemision(rs.getString("GuiaRemision"));
					est.setProfileID(rs.getString("ApartadoEstatus"));
					est.setUsuario(rs.getString("Usuario"));
					est.setCP(rs.getString("CamposAdicionales"));
					est.setFechaCompra(rs.getString("CreacionTS"));
					lista.add(est);
				}
				return lista;
			}
		});

		return lstEstatus;
	}

}
