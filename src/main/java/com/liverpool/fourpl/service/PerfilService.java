package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.Perfil;

public interface PerfilService {
	public List<Perfil> getPerfilAll(String strEndPoint, String token);
}
