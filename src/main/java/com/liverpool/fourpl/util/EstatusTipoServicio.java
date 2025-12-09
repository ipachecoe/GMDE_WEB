package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum EstatusTipoServicio {	
	
	ACTIVO("Activo","Activo"),
	INACTIVO("Inactivo","Inactivo");
	
	
	EstatusTipoServicio(String id, String value) {
		this. id = id;
		this.value = value;
	}

	private final String id;
	private final String value;
	

	public String getId() {
		return id;
	}
	
	public String getValue() {
		return value;
	}

	public boolean equals(EstatusTipoServicio estatus) {
		return (estatus != null && this.value.equals(estatus.getValue()) && this.id.equals(estatus.getId()) ) ? true : false;
	}
	
	public static EstatusTipoServicio getInstance(String id) {
		for(EstatusTipoServicio estatus : EstatusTipoServicio.values())
			if(estatus.getId().equals(id))
				return estatus;
		return null;
	}
	
	public static List<EstatusTipoServicio> getTipo() {
		return Arrays.asList(EstatusTipoServicio.values());
	}
	
	
	
}
