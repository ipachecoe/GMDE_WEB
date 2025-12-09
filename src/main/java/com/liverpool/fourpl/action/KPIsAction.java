package com.liverpool.fourpl.action;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.liverpool.fourpl.dao.CatalogosDao;

public class KPIsAction extends BaseAction {
	
	@Autowired
    CatalogosDao catalogos;
	
	private static final long serialVersionUID = 7440260513592919159L;

	public String initKPIs() {
		
		if(isValidSession()) {
			httpServletRequest.getSession().setAttribute("SESION_DATAKPIS", null);
			
			return SUCCESS;
		}
		
		return "login";
		
	}
	
	
	public String getInfo() {
		try {
		clearFieldErrors();
		
		if(isValidSession()) {
			HttpServletRequest request = ServletActionContext.getRequest();
			HttpSession session = httpServletRequest.getSession();

		    String fechaI = request.getParameter("fechaI");
		    String fechaF = request.getParameter("fechaF");
		    int totalG = 0;
		    int totalR = 0;
		    int totalF = 0;
			
		    LocalDate fecha = LocalDate.parse(fechaI);
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
	        String fechaFormateadaI = fecha.format(formatter);
	        
	        fecha = LocalDate.parse(fechaF);
	        formatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
	        String fechaFormateadaF = fecha.format(formatter);
		    
		    
			List<List<String>> catalogoFinal = new ArrayList<>();
			catalogoFinal = catalogos.getDataKPIs(fechaI, fechaI);
			
			List<List<String>> catalogoRechazos = new ArrayList<>();
			catalogoRechazos = catalogos.getRechazadas(fechaI, fechaI);
			
			List<List<String>> catalogoRechazosAll = new ArrayList<>();
			catalogoRechazosAll = catalogos.getRechazadasAll(fechaI, fechaI);
			
			List<List<String>> catalogoEmpresa = 
				    (List<List<String>>) session.getAttribute("SESION_EMPREZA");

			if (catalogoEmpresa == null || catalogoEmpresa.isEmpty()) {
			    catalogoEmpresa = catalogos.getEmpresa();

			    System.out.println("Recarga empresa");
			}
			
			
			JsonObject json = new JsonObject();
			
			for(List<String> i : catalogoFinal) {
				totalG += Integer.parseInt(i.get(3));
				
				if (i.get(0).startsWith("H")) {  
					totalF += Integer.parseInt(i.get(3));
			    }
				
				if (!json.has(i.get(1))) {
					JsonObject jsonAux = new JsonObject();
					JsonArray arrayjson = new JsonArray();
					
					jsonAux.addProperty("credas", Integer.parseInt(i.get(3)));
					jsonAux.addProperty("rechazadas", 0);
					
	                json.add(i.get(1), jsonAux);
	            } 
	            // Si ya existe, solo incrementamos
	            else {
	            	JsonObject jsonAux = json.getAsJsonObject(i.get(1));
	                int valorActual = jsonAux.get("credas").getAsInt();
	                
	                jsonAux.addProperty("credas", valorActual + Integer.parseInt(i.get(3)));
	            }
			}
			
			for(List<String> i : catalogoRechazos) {
				totalR += Integer.parseInt(i.get(2)); 
			}
			
			for(List<String> i : catalogoRechazosAll) {
				if (!json.has(i.get(0))) {
					JsonObject jsonAux = new JsonObject();
					JsonArray arrayjson = new JsonArray();
					
					jsonAux.addProperty("credas", 0);
					jsonAux.addProperty("rechazadas", Integer.parseInt(i.get(2)));
					
	                json.add(i.get(0), jsonAux);
	            } 
	            // Si ya existe, solo incrementamos
	            else {
	            	JsonObject jsonAux = json.getAsJsonObject(i.get(0));
	                int valorActual = jsonAux.get("rechazadas").getAsInt();
	                
	                jsonAux.addProperty("rechazadas", valorActual + Integer.parseInt(i.get(2)));
	            }
			}
			
			httpServletRequest.getSession().setAttribute("SESION_DATAKPIS", catalogoFinal);
			httpServletRequest.getSession().setAttribute("SESION_RECHAZOS", catalogoRechazos);
			httpServletRequest.getSession().setAttribute("SESION_EMPREZA", catalogoEmpresa);
			httpServletRequest.getSession().setAttribute("SESION_PERIODO", fechaFormateadaI + " - " + fechaFormateadaF);
			httpServletRequest.getSession().setAttribute("SESION_TOTALG", totalG);
			httpServletRequest.getSession().setAttribute("SESION_TOTALR", totalR);
			httpServletRequest.getSession().setAttribute("SESION_TOTALF", totalF);
			httpServletRequest.getSession().setAttribute("SESION_GRAFICAS", json.toString());
			
			return SUCCESS;
		}
		
		return "login";
		
		}catch(Exception ex) {
		    ex.printStackTrace();
		    addFieldError("errors", "Error login : " + ExceptionUtils.getRootCauseMessage(ex));
			return "login";
		}
	}
}
