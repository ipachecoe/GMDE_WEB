package com.liverpool.fourpl.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.liverpool.fourpl.dao.UploadFileDao;

@Service
public class UploadFileServiceImp implements UploadFileService {
	
	@Autowired
	UploadFileDao uploadFileDao;
	
	private boolean bError;
	
	public boolean isbError() {
		return bError;
	}

	public void setbError(boolean bError) {
		this.bError = bError;
	}

	@Override
	public int insertIATAZona(List<String> listValue) {
			
		int intReturn = 0;
		bError = false;
		intReturn = uploadFileDao.insertIATAZona(listValue);
		
		if(intReturn == 0) {
			bError = true;
			intReturn = uploadFileDao.countTable("IATAZona");
		}				
		
		return intReturn;
	}

	@Override
	public int insertRotulado(List<String> listValue) {		
		
		int intReturn = 0;
		bError = false;
		intReturn = uploadFileDao.insertRotulado(listValue);
		
		if(intReturn == 0) {
			bError = true;
			intReturn = uploadFileDao.countTable("Rotulado");
		}				
		
		return intReturn;
	}

	@Override
	public int insertZonaPrecio(List<String> listValue) {		
		
		int intReturn = 0;
		bError = false;
		intReturn = uploadFileDao.insertZonaPrecio(listValue);
		
		if(intReturn == 0) {
			bError = true;
			intReturn = uploadFileDao.countTable("ZonaPrecio");
		}				
		
		return intReturn;
	}

}
