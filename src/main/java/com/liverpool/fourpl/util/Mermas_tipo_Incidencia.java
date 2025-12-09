package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum Mermas_tipo_Incidencia {
	
	
	EXTRAVIO_PROV("01","EXTRAVIO PROVEDOR"),
	ROBO_TER("02","ROBO TERCEROS"),
	DANO_PROV("03","DAÑO PROVEDOR"),	
	ENTREGA_NO_REC("04","ENTREGA NO RECONOCIDA");
	
	
	private final String id;
	private final String value;
	
	
	
	Mermas_tipo_Incidencia(String id, String value)
	{
		this. id = id;
		this.value = value;
	}
	public String getId() {
		return id;
	}
	public String getValue() {
		return value;
	}
	public boolean equals(Mermas_tipo_Incidencia p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	
	public static Mermas_tipo_Incidencia getInstance(String id)
	{
		for(Mermas_tipo_Incidencia p : Mermas_tipo_Incidencia.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	public static List<Mermas_tipo_Incidencia> getTipo()
	{
		return Arrays.asList(Mermas_tipo_Incidencia.values());
	}
	

}
