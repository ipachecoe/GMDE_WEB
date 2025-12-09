package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.UsuarioPass;

public interface UserService {
	  public ResponseJSon requestLogin(Usuario usuario, String endPoint);
	  public List<Usuario> getRepartidores(Usuario usuario, String endPoint, String token);
	  public ResponseJSon requeschangePassword(UsuarioPass usuarioPass, String endPoint);
	  
}
