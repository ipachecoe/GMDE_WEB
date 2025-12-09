package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum Estatus_Merma {
	
	

	NOTIFICADO("01","NOTIFICADO"),
	VALIDACION("02","EN VALIDACION"),
	PENDIENTE_PAG("03","PENDIENTE DE PAGO"),	
	PROCEDE_PROV("04","NO PROCEDE PROVEDOR"),
	PROCEDE_LIV("05","NO PROCEDE LIVERPOOL"),
	PAGADO("06","PAGADO"),
	ENCONTRADO("07","ENCONTRADO");
	

	private final String id;
	private final String value;
	
	
	
	Estatus_Merma(String id, String value)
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
	public boolean equals(Estatus_Merma p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	
	public static Estatus_Merma getInstance(String id)
	{
		for(Estatus_Merma p : Estatus_Merma.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	public static List<Estatus_Merma> getTipo()
	{
		return Arrays.asList(Estatus_Merma.values());
	}
	


}
