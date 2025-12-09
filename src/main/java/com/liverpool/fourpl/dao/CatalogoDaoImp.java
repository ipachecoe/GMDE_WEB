package com.liverpool.fourpl.dao;

import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;


@Repository("catalogosDao")
public class CatalogoDaoImp extends JdbcDaoSupport implements CatalogosDao {
	
	@Autowired 
	private DataSource dataSource;
	
	private NamedParameterJdbcTemplate namedJdbc;
	
	@PostConstruct
    private void initialize() {
		setDataSource(dataSource);
		this.namedJdbc = new NamedParameterJdbcTemplate(dataSource);   
    }

	@Override
	public Map<String, String> getCatalogoCentro(List<String> lista) {
		try {
			String sql = "SELECT \"CentroID\", \"CentroNombre\" " +
	                "FROM \"Centro\" " +
	                "WHERE \"CentroID\" IN (:ids)";
			MapSqlParameterSource params = new MapSqlParameterSource("ids", lista);
			
			Map<String, String> resultado = new LinkedHashMap<>();
			
			namedJdbc.query(sql, params, rs -> {
				String centroAux = rs.getString("CentroID");
				
	            resultado.put(centroAux, rs.getString("CentroNombre").replace(centroAux, ""));
	        });
			
			return resultado;
		} catch (Exception e) {
			System.out.println("Error getCatalogoCentro");
			
			return new LinkedHashMap<>();
		}
	}
	
	@Override
	public List<String> getTrazo(String guiaIDUnico) {
	    String sql = "SELECT \"Trazo\" FROM \"EnvioUnico\" WHERE \"GMDEID\" = :id";
	    MapSqlParameterSource params = new MapSqlParameterSource("id", guiaIDUnico);
	    try {
	        return namedJdbc.queryForList(sql, params, String.class);
	    } catch (Exception e) {
	        System.out.println("Error getTrazo: " + e.getMessage());
	        return new ArrayList<>();
	    }
	}
	
	public List<List<String>> getEmpresa() {
	    String sql = "SELECT \"EmpresaID\", \"EmpresaNombre\" FROM \"APL_4PL\".\"Empresa\"";
	    try {
	    	return namedJdbc.query(sql,
	                new MapSqlParameterSource(),
	                (rs, rowNum) -> Arrays.asList(
	                        rs.getString("EmpresaID"),
	                        rs.getString("EmpresaNombre")
	                )
	        );
	    } catch (Exception e) {
	        System.out.println("Error getTrazo: " + e.getMessage());
	        return new ArrayList<>();
	    }
	}
	
	public List<List<String>> get3PL() {
	    String sql = "SELECT \"3PLID\", \"3PLNombre\" FROM \"APL_4PL\".\"3PL\"";
	    try {
	    	return namedJdbc.query(sql,
	                new MapSqlParameterSource(),
	                (rs, rowNum) -> Arrays.asList(
	                        rs.getString("3PLID"),
	                        rs.getString("3PLNombre")
	                )
	        );
	    } catch (Exception e) {
	        System.out.println("Error getTrazo: " + e.getMessage());
	        return new ArrayList<>();
	    }
	}
	
	@Override
	public List<List<String>> getDataKPIs(String fechaI, String fechaF) {
		String sql = "SELECT COALESCE(\"GuiaTipoEnvio\", 'tradicional') AS \"GuiaTipoEnvio\", \"3PLID\", \"CentroEmpresa\", COUNT(*) AS total_entregas " +
	             "FROM \"APL_4PL\".\"Guia\" " +
	             "WHERE \"GuiaTS\" >= :fechaI AND \"GuiaTS\" <= :fechaF " +
	             // "WHERE \"GuiaTS\" >= '2025-01-01 00:00:00' AND \"GuiaTS\" <= '2025-12-31 23:59:59' " +
	             "GROUP BY COALESCE(\"GuiaTipoEnvio\", 'tradicional'), \"3PLID\", \"CentroEmpresa\"";
		
	    try {
	        LocalDate dI = LocalDate.parse(fechaI);
	        LocalDate dF = LocalDate.parse(fechaF);

	        LocalDateTime startOfDay = dI.atStartOfDay();
	        LocalDateTime endOfDay = dF.atTime(23, 59, 59, 999_000_000); 

	        Timestamp tsStart = Timestamp.valueOf(startOfDay);
	        Timestamp tsEnd = Timestamp.valueOf(endOfDay);

	        MapSqlParameterSource params = new MapSqlParameterSource()
	                .addValue("fechaI", tsStart, Types.TIMESTAMP)
	                .addValue("fechaF", tsEnd, Types.TIMESTAMP);
	    	
	        System.out.println("PARAMS => fechaI=" + tsStart + " | fechaF=" + tsEnd);
	        
	    	return namedJdbc.query(sql,
	    			params,
	                (rs, rowNum) -> Arrays.asList(
	                        rs.getString("GuiaTipoEnvio"),
	                        rs.getString("3PLID"),
	                        rs.getString("CentroEmpresa"),
	                        String.valueOf(rs.getInt("total_entregas"))
	                )
	        );
	    } catch (Exception e) {
	        System.out.println("Error getDataKPIs: " + e.getMessage());
	        return new ArrayList<>();
	    }
	}
	
	@Override
	public List<List<String>> getRechazadas(String fechaI, String fechaF) {
		String sql = "SELECT \"3PLID\", \"CentroEmpresa\", COUNT(*) AS total_entregas " +
				 "FROM \"APL_4PL\".\"Rechazadas\" r " +  
	             "WHERE \"RechazadasTS\" >= :fechaI AND \"RechazadasTS\" <= :fechaF " +
	             // "WHERE \"RechazadasTS\" >= '2025-01-01 00:00:00' AND \"RechazadasTS\" <= '2025-12-31 23:59:59' " +
	             "AND NOT EXISTS (" + 
	             "SELECT 1 FROM \"APL_4PL\".\"Guia\" g WHERE g.\"GuiaRemision\"  = r.\"RechazadasRemision\")" +
	             "GROUP BY \"3PLID\", \"CentroEmpresa\"";
		
	    try {
	    	LocalDate dI = LocalDate.parse(fechaI);
	        LocalDate dF = LocalDate.parse(fechaF);

	        LocalDateTime startOfDay = dI.atStartOfDay();
	        LocalDateTime endOfDay = dF.atTime(23, 59, 59, 999_000_000); 

	        Timestamp tsStart = Timestamp.valueOf(startOfDay);
	        Timestamp tsEnd = Timestamp.valueOf(endOfDay);
	        
	        MapSqlParameterSource params = new MapSqlParameterSource()
	                .addValue("fechaI", tsStart, Types.TIMESTAMP)
	                .addValue("fechaF", tsEnd, Types.TIMESTAMP);
	    	
	    	return namedJdbc.query(sql,
	    			params,
	                (rs, rowNum) -> Arrays.asList(
	                        rs.getString("3PLID"),
	                        rs.getString("CentroEmpresa"),
	                        String.valueOf(rs.getInt("total_entregas"))
	                )
	        );
	    } catch (Exception e) {
	        System.out.println("Error getDataKPIs: " + e.getMessage());
	        return new ArrayList<>();
	    }
	}
	
	public List<List<String>> getRechazadasAll(String fechaI, String fechaF) {
		String sql = "SELECT \"3PLID\", \"CentroEmpresa\", COUNT(*) AS total_entregas " +
				 "FROM \"APL_4PL\".\"Rechazadas\" r " +  
	             "WHERE \"RechazadasTS\" >= :fechaI AND \"RechazadasTS\" <= :fechaF " +
	             // "WHERE \"RechazadasTS\" >= '2025-01-01 00:00:00' AND \"RechazadasTS\" <= '2025-12-31 23:59:59' " +
	             "GROUP BY \"3PLID\", \"CentroEmpresa\"";
		
	    try {
	    	LocalDate dI = LocalDate.parse(fechaI);
	        LocalDate dF = LocalDate.parse(fechaF);

	        LocalDateTime startOfDay = dI.atStartOfDay();
	        LocalDateTime endOfDay = dF.atTime(23, 59, 59, 999_000_000); 

	        Timestamp tsStart = Timestamp.valueOf(startOfDay);
	        Timestamp tsEnd = Timestamp.valueOf(endOfDay);
	        
	        MapSqlParameterSource params = new MapSqlParameterSource()
	                .addValue("fechaI", tsStart, Types.TIMESTAMP)
	                .addValue("fechaF", tsEnd, Types.TIMESTAMP);
	    	
	    	return namedJdbc.query(sql,
	    			params,
	                (rs, rowNum) -> Arrays.asList(
	                        rs.getString("3PLID"),
	                        rs.getString("CentroEmpresa"),
	                        String.valueOf(rs.getInt("total_entregas"))
	                )
	        );
	    } catch (Exception e) {
	        System.out.println("Error getDataKPIs: " + e.getMessage());
	        return new ArrayList<>();
	    }
	}

}
