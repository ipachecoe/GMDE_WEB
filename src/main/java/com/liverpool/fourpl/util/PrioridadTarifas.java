package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;

public enum PrioridadTarifas {
	PRIORIDAD0("00","0 "),
	PRIORIDAD1("01","1 "),
	PRIORIDAD2("02","2 "),
	PRIORIDAD3("03","3 "),
	PRIORIDAD4("04","4 "),
	PRIORIDAD5("05","5 "),
	PRIORIDAD6("06","6 "),
	PRIORIDAD7("07","7 "),
	PRIORIDAD8("08","8 "),
	PRIORIDAD9("09","9 "),
	PRIORIDAD10("10","10 "),
	PRIORIDAD11("11","11 "),
	PRIORIDAD12("12","12 "),
    PRIORIDAD13("13","13 "),
    PRIORIDAD14("14","14 "),
    PRIORIDAD15("15","15 "),
    PRIORIDAD16("16","16 "),
    PRIORIDAD17("17","17 "),
    PRIORIDAD18("18","18 "),
    PRIORIDAD19("19","19 "),
    PRIORIDAD20("20","20 ");
	
	PrioridadTarifas(String id, String value)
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

	public boolean equals(PrioridadTarifas tipo)
	{
		return (tipo != null && this.value.equals(tipo.getValue()) && this.id.equals(tipo.getId()) ) ? true : false;
	}
	
	public static PrioridadTarifas getInstance(String id)
	{
		for(PrioridadTarifas tipo : PrioridadTarifas.values())
			if(tipo.getId().equals(id))
				return tipo;
		return null;
	}
	
	public static List<PrioridadTarifas> getTipo()
	{
		return Arrays.asList(PrioridadTarifas.values());
	}
	

}
