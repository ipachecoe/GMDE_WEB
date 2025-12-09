package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum TipoCentroEtiqueta {
	ZPL("ZPL","ZPL"),
	CARTA("CARTA","CARTA");
	
	
	TipoCentroEtiqueta(String id, String value)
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

	public boolean equals(TipoCentroEtiqueta p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	public static TipoCentroEtiqueta getInstance(String id)
	{
		for(TipoCentroEtiqueta p : TipoCentroEtiqueta.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	
	public static List<TipoCentroEtiqueta> getTipo()
	{
		return Arrays.asList(TipoCentroEtiqueta.values());
	}
	
	
	
}
