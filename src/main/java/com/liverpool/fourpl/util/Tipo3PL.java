package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;


public enum Tipo3PL {
	CROSS_DOCKIN("1","Cross Docking"), // CRS
	TRADICIONAL("2","Directa"), // EDT
	DIRECTA("3","Tradicional"), // TRD
	RADIO_EXTENDIDO("4","Radio extendido"); // REX
	
	Tipo3PL(String id, String value)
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

	public boolean equals(Tipo3PL p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	public static Tipo3PL getInstance(String id)
	{
		for(Tipo3PL p : Tipo3PL.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	
	public static List<Tipo3PL> getTipo()
	{
		return Arrays.asList(Tipo3PL.values());
	}
	
	
	
}
