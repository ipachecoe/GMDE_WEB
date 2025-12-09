package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;


public enum TipoCentroEstatus {
	ALMACEN("A","Almac\u00e9n"),
	BODEGA("B","Bodega"),
	AMBOS("C","Almac\u00e9n/Bodega");
	
	TipoCentroEstatus(String id, String value)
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

	public boolean equals(TipoCentroEstatus p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	public static TipoCentroEstatus getInstance(String id)
	{
		for(TipoCentroEstatus p : TipoCentroEstatus.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	
	public static List<TipoCentroEstatus> getTipo()
	{
		return Arrays.asList(TipoCentroEstatus.values());
	}
	
	
	
}
