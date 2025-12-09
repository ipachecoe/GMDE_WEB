package com.liverpool.fourpl.action;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;

import com.liverpool.fourpl.service.UploadFileService;

public class UploadFileAction extends BaseAction{

	private File fileUpload;
	private int intFileSel;
	
	@Autowired
	UploadFileService uploadFileService;
	
	public File getFileUpload() {
		return fileUpload;
	}

	public void setFileUpload(File fileUpload) {
		this.fileUpload = fileUpload;
	}

	public int getIntFileSel() {
		return intFileSel;
	}

	public void setIntFileSel(int intFileSel) {
		this.intFileSel = intFileSel;
	}

	public String initUpload() {
		clearFieldErrors();
		if (isValidSession()) {

		} else {
			return "login";
		}
		return "inicio";
	}
	
	public String upFile() {
		clearFieldErrors();
		if (isValidSession()) {
			
			if(fileUpload == null || fileUpload.getAbsolutePath().isEmpty()) {
				addFieldError("errors", "Ingresar un archivo");
				return "inicio";
			}
		    String strUserId = getSession().getUsuarioId();
			List<String> listRecords = new ArrayList<>();
			 
	        try (Stream<String> stream = Files.lines( Paths.get(fileUpload.getAbsolutePath()), StandardCharsets.UTF_8)) 
	        {
	            stream.forEach(s ->{
	            	if(!s.isEmpty())
	            		listRecords.add(s+","+strUserId);
	            });	            	            	            
	        }
	        catch (IOException e) 
	        {
	            e.printStackTrace();
	        }
	        
	        if(listRecords.size() - 1 <= 0) {
        		addFieldError("errors", "Archivo vac\u00edo");
        	}else {
        		listRecords.remove(0); // remueve cabecero
        		String[] splitValue = listRecords.get(0).split(",");
        		int intRecords = 0;
        		switch (intFileSel) {
	            case 1: //IATAS - Zonas
	            	if(splitValue.length != 5) {
            			addFieldError("errors", "N\u00famero de campos incorrecto");
        				return "inicio";
            		}
	            	intRecords = uploadFileService.insertIATAZona(listRecords);	            	
	            	break;
	            case 2: //Rotulado
	            	if(splitValue.length != 4) {
            			addFieldError("errors", "N\u00famero de campos incorrecto");
        				return "inicio";
            		}	            	
	            	intRecords = uploadFileService.insertRotulado(listRecords);		            	
	            	break;
	            case 3: //Zonas - Precio
	            	if(splitValue.length != 6) {
            			addFieldError("errors", "N\u00famero de campos incorrecto");
        				return "inicio";
            		}
	            	intRecords = uploadFileService.insertZonaPrecio(listRecords);	            	
	            	break;
	            }
        		if( uploadFileService.isbError()) {
            		addFieldError("errors", "Algunos registros no se lograron insertar por duplicidad o tipos de datos incorrectos\n" + intRecords + " registros insertados");
            	}else {
            		addFieldError("ok", intRecords + " registros insertados");
            	}
        	}
	        
		} else {
			return "login";
		}
		return "inicio";
	}
}
