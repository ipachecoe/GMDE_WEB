package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.Funciones;
import com.liverpool.fourpl.beans.Perfil;
import com.liverpool.fourpl.beans.Privilegios;

public interface PrivilegiosService {
	
	public List<Privilegios> getPrivByPerfilId(String perfilId, String strEndPoint, String token);
	public List<Funciones> getFunciones(String strEndPoint, String token);
	public int deletePrivilegioModulo(Privilegios privilegios, String strEndPoint, String token);
	public int addPrivilegio(Privilegios privilegios, String strEndPoint, String token);
	public int deletePrivilegio(Privilegios privilegios, String strEndPoint, String token);
	public int updatePerfil(Perfil perfil, String strEndPoint, String token);
}
