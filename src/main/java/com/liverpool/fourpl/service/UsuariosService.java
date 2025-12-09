package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.ModificacionesUsuario;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.TipoServicio;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.UsuarioEstatus;
import com.liverpool.fourpl.beans.UsuarioList;
import com.liverpool.fourpl.beans.Vehiculo;

public interface UsuariosService {
    public ResponseJSon requestUsuario(Usuario usuario, String endPoint , String authHeader);
    public ResponseJSon registerModUsuario(ModificacionesUsuario modUsuario, String endPoint , String authHeader);
    public ResponseJSon resetPassword(Usuario usuario, String endPoint);
    public ResponseJSon requestUsuarioList(UsuarioList usuarioList, String endPoint , String authHeader);
    public List<UsuarioList>  getUsuariosAll(UsuarioList usuarioList,String endPoint, String token);
    public List<UsuarioList> getUsuarioByEmp(Usuario usuario, String endPoint , String authHeader);
    public ResponseJSon requestVehiculo(Vehiculo ve, String endPoint, String authHeader);
    public List<UsuarioEstatus> requestUsuarioEstatusList(String endPoint , String authHeader);
    public List<ModificacionesUsuario> getUserModificacionesList(ModificacionesUsuario modUsuario, String endPoint , String authHeader);
    // Tipos Servicios
    public List<TipoServicio> getTiposServicios(String estatus);
    public Integer saveTipoServicio(TipoServicio tipoServicio);
    public Integer updateTipoServicio(TipoServicio tipoServicio);
}