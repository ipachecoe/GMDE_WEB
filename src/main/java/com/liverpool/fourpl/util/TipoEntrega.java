package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum TipoEntrega {
	DEFECTO("1","POR DEFECTO"),
	MDIA("2","MISMO DIA GEO"),
	SDIA("3","SIGUIENTE DIA GEO");
	
	
	TipoEntrega(String id, String value)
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

	public boolean equals(TipoEntrega p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	public static TipoEntrega getInstance(String id)
	{
		for(TipoEntrega p : TipoEntrega.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	
	public static List<TipoEntrega> getTipo()
	{
		return Arrays.asList(TipoEntrega.values());
	}
	
	
	
}
