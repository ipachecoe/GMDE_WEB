package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;


public enum TipoCentro {
	ALMACEN("1","Almac\u00e9n"),
	BODEGA("2","Bodega"),
	CTD("3","CDT");
	
	TipoCentro(String id, String value)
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

	public boolean equals(TipoCentro p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	public static TipoCentro getInstance(String id)
	{
		for(TipoCentro p : TipoCentro.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	
	public static List<TipoCentro> getTipo()
	{
		return Arrays.asList(TipoCentro.values());
	}
	
	
	
}
