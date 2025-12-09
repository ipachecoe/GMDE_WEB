package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum EstatusUser {	
	
	ACTIVO("1","Activo"),
	INACTIVO("2","Inactivo"),
	BLOQUEADO("3", "Bloqueado");
	
	
	EstatusUser(String id, String value)
	{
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

	public boolean equals(EstatusUser estatus)
	{
		return (estatus != null && this.value.equals(estatus.getValue()) && this.id.equals(estatus.getId()) ) ? true : false;
	}
	
	public static EstatusUser getInstance(String id)
	{
		for(EstatusUser estatus : EstatusUser.values())
			if(estatus.getId().equals(id))
				return estatus;
		return null;
	}
	
	public static List<EstatusUser> getTipo()
	{
		return Arrays.asList(EstatusUser.values());
	}
	
	
	
}
