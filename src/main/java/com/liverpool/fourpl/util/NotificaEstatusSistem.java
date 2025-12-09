package com.liverpool.fourpl.util;

import java.util.Arrays;
import java.util.List;


public enum NotificaEstatusSistem {
	GUARDAGMD("0","Guardar En GMD"),
	NOTIFICASISTEM("1","Envio a todos");
	
	NotificaEstatusSistem(String id, String value)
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

	public boolean equals(NotificaEstatusSistem p)
	{
		return ( p != null && this.value.equals(p.getValue()) && this.id.equals(p.getId()) ) ? true : false;
	}
	
	public static NotificaEstatusSistem getInstance(String id)
	{
		for(NotificaEstatusSistem p : NotificaEstatusSistem.values())
			if(p.getId().equals(id))
				return p;
		return null;
	}
	
	public static List<NotificaEstatusSistem> getTipo()
	{
		return Arrays.asList(NotificaEstatusSistem.values());
	}
	
	
	
}
