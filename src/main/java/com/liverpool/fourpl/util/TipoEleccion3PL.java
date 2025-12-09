package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum TipoEleccion3PL {
	PROVEEDOR_MEJOR("1","PROVEEDOR MEJOR"),
	PROVEEDOR_FIJO("2","PROVEEDOR FIJO");
	
	
	TipoEleccion3PL(String id, String value)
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

	public boolean equals(TipoEleccion3PL p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	public static TipoEleccion3PL getInstance(String id)
	{
		for(TipoEleccion3PL p : TipoEleccion3PL.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	
	public static List<TipoEleccion3PL> getTipo()
	{
		return Arrays.asList(TipoEleccion3PL.values());
	}
	
	
	
}
