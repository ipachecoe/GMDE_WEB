package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum IndicadoTiempoMes {
	ENERO("01","ENERO"),
	FEBRERO("02","FEBRERO"),
	MARZO("03","MARZO"),	
	ABRIL("04","ABRIL"),
	MAYO("05","MAYO"),
	JUNIO("06","JUNIO"),
	JULIO("07","JULIO"),
	AGOSTO("08","AGOSTO"),
	SEPTIEMBRE("09","SEPTIEMBRE"),
	OCTUBRE("10","OCTUBRE"),
	NOVIEMBRE("11","NOVIEMBRE"),
	DICIEMBRE("12","DICIEMBRE");
	
	IndicadoTiempoMes(String id, String value)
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

	public boolean equals(IndicadoTiempoMes p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	public static IndicadoTiempoMes getInstance(String id)
	{
		for(IndicadoTiempoMes p : IndicadoTiempoMes.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	
	public static List<IndicadoTiempoMes> getTipo()
	{
		return Arrays.asList(IndicadoTiempoMes.values());
	}
	
	

}
