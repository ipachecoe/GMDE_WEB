package com.liverpool.fourpl.service;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.ModificacionesUsuario;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.TipoServicio;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.UsuarioEstatus;
import com.liverpool.fourpl.beans.UsuarioList;
import com.liverpool.fourpl.beans.Vehiculo;
import com.liverpool.fourpl.dao.UtilDao;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class UsuariosServiceImpl implements UsuariosService {
    private List<UsuarioList> listUsuarioEmp;
    @Autowired
    private UtilDao utilDao;

    @Override
    public ResponseJSon requestUsuario(Usuario usuario, String endPoint, String authHeader ) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<Usuario> entityUser = new HttpEntity<Usuario>(usuario,headers);

        ResponseJSon responseUsuario = null;
        try{
            responseUsuario = restTemplate.postForObject(endPoint,  entityUser, ResponseJSon.class);
        }catch(Exception ex) {
            ex.printStackTrace();
            responseUsuario = new ResponseJSon();
            responseUsuario.setCode(Constantes.RESPONSE_ERR);
            responseUsuario.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseUsuario;
    }

    /**
     * Metodo que guarda los movimientos del usuario {Altas, activo, inactivo, eliminado, cambios de centro y perfil, ademas
     * de registrar al responsable del cambio, fecha y hora} en Controller.
     *
     * @param endPoint
     * @param authHeader
     * @return listaUsuarioEstatus Lista con los estatus en los que se puede encontrar un usuario.
     **/
    @Override
    public ResponseJSon registerModUsuario(ModificacionesUsuario usuario, String endPoint, String authHeader ) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<ModificacionesUsuario> entityUser = new HttpEntity<ModificacionesUsuario>(usuario,headers);

        ResponseJSon responseUsuario = null;
        try{
            responseUsuario = restTemplate.postForObject(endPoint + Constantes.ENDPOINT_USU + "/addModificacionUsuario",  entityUser, ResponseJSon.class);
            //responseUsuario = restTemplate.postForObject("http://localhost:8080/UsuarioApi/4pl/user/addModificacionUsuario",  entityUser, ResponseJSon.class);
        }catch(Exception ex) {
            ex.printStackTrace();
            responseUsuario = new ResponseJSon();
            responseUsuario.setCode(Constantes.RESPONSE_ERR);
            responseUsuario.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseUsuario;
    }

    @Override
    public ResponseJSon resetPassword(Usuario usuario, String endPoint) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        HttpEntity<Usuario> entityUser = new HttpEntity<Usuario>(usuario,headers);

        ResponseJSon responseUsuario = null;
        try{
            responseUsuario = restTemplate.postForObject(endPoint,  entityUser, ResponseJSon.class);
        }catch(Exception ex) {
            ex.printStackTrace();
            responseUsuario = new ResponseJSon();
            responseUsuario.setCode(Constantes.RESPONSE_ERR);
            responseUsuario.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseUsuario;
    }

    public ResponseJSon requestUsuarioList(UsuarioList usuarioList, String endPoint, String authHeader) {


        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<UsuarioList> entityUser = new HttpEntity<UsuarioList>(usuarioList,headers);

        ResponseJSon responseUsuario = null;
        try{
            responseUsuario = restTemplate.postForObject(endPoint,  entityUser, ResponseJSon.class);
        }catch(Exception ex) {
            ex.printStackTrace();
            responseUsuario = new ResponseJSon();
            responseUsuario.setCode(Constantes.RESPONSE_ERR);
            responseUsuario.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseUsuario;
    }

    @Override
    public List<UsuarioList> getUsuariosAll(UsuarioList usuarioList, String endPoint, String authHeader) {

        listUsuarioEmp = new ArrayList<UsuarioList>();
        ResponseJSon responseJSonUser = requestUsuarioList(null, endPoint + Constantes.ENDPOINT_USU + "/getUsuariosAll", authHeader);

        if (responseJSonUser.getCode().compareTo("OK") == 0) {
            Gson gson = new Gson();
            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();
            try {
                jsonStr = Obj.writeValueAsString(responseJSonUser.getData());
                Type listType = new TypeToken<ArrayList<UsuarioList>>() {
                }.getType();
                listUsuarioEmp = gson.fromJson(jsonStr, listType);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }




        return listUsuarioEmp;

    }

    /**
     * Metodo que busca la lista de estatus de usuario {Activo, inactivo o eliminado}, con esta lista llenamos
     * el combo de estatus de la tabla de usuarios, misma que nos va permitir, filtar los registros de la tabla.
     *
     * @param endPoint
     * @param authHeader
     * @return listaUsuarioEstatus Lista con los estatus en los que se puede encontrar un usuario.
     **/
    @Override
    public List<UsuarioEstatus> requestUsuarioEstatusList(String endPoint, String authHeader) {
        List<UsuarioEstatus> listaUsuarioEstatus = new ArrayList<UsuarioEstatus>();
        ResponseJSon responseJsonEstatus = requestUsuarioEstatusAll(null, endPoint + Constantes.ENDPOINT_USU + "/getUsuariosEstatusAll", authHeader);
        //ResponseJSon responseJsonEstatus = requestUsuarioEstatusAll(null, "http://localhost:8080/UsuarioApi/4pl/user/getUsuariosEstatusAll", authHeader);
        if (responseJsonEstatus.getCode().compareTo("OK") == 0) {
            Gson gson = new Gson();
            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();
            try {
                jsonStr = Obj.writeValueAsString(responseJsonEstatus.getData());
                Type listType = new TypeToken<ArrayList<UsuarioEstatus>>() {}
                        .getType();
                listaUsuarioEstatus = gson.fromJson(jsonStr, listType);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return listaUsuarioEstatus;
    }

    /**
     * Metodo que realiza la llamada al servicio que provee la lista de los estatus de usuarios.
     *
     * @param endPoint
     * @param authHeader
     * @return responseEstatus del servicio que provee la lista de los estatus que puede tenr un usuario.
     **/
    public ResponseJSon requestUsuarioEstatusAll(UsuarioEstatus usuarioEstatusList, String endPoint, String authHeader) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<UsuarioEstatus> entityStatus = new HttpEntity<UsuarioEstatus>(usuarioEstatusList, headers);
        ResponseJSon responseEstatus = null;
        try {
            responseEstatus = restTemplate.postForObject(endPoint, entityStatus, ResponseJSon.class);
        } catch(Exception ex) {
            ex.printStackTrace();
            responseEstatus = new ResponseJSon();
            responseEstatus.setCode(Constantes.RESPONSE_ERR);
            responseEstatus.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseEstatus;
    }

    /**
     * Metodo que busca la lista de modificaciones que ha sufrido un usuario en el tiempo {Activo, inactivo o eliminado},
     * con esta lista llenamos la tabla de modificaciones de usuarios.
     *
     * @param endPoint
     * @param authHeader
     * @return listaModificacionesUsuario Lista con las modificaciones que ha pidido tener un usuario.
     **/
    @Override
    public List<ModificacionesUsuario> getUserModificacionesList(ModificacionesUsuario modUsuario, String endPoint, String authHeader) {
        List<ModificacionesUsuario> listaModificacionesUsuario = new ArrayList<ModificacionesUsuario>();
        ResponseJSon responseJsonEstatus = getUserEventsAll(modUsuario, endPoint + Constantes.ENDPOINT_USU + "/getUsuariosModificaciones", authHeader);
        //ResponseJSon responseJsonEstatus = getUserEventsAll(modUsuario, "http://localhost:8080/UsuarioApi/4pl/user/getUsuariosModificaciones", authHeader);
        if (responseJsonEstatus.getCode().compareTo("OK") == 0) {
            Gson gson = new Gson();
            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();
            try {
                jsonStr = Obj.writeValueAsString(responseJsonEstatus.getData());
                Type listType = new TypeToken<ArrayList<ModificacionesUsuario>>() {}
                        .getType();
                listaModificacionesUsuario = gson.fromJson(jsonStr, listType);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return listaModificacionesUsuario;
    }

    /**
     * Metodo que realiza la llamada al servicio que provee la lista de modificaciones que ha sufrido un usuario en el tiempo.
     *
     * @param endPoint
     * @param authHeader
     * @return responseEstatus del servicio que provee la lista de los estatus que puede tenr un usuario.
     **/
    public ResponseJSon getUserEventsAll(ModificacionesUsuario modUsuario, String endPoint, String authHeader) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<ModificacionesUsuario> entityStatus = new HttpEntity<ModificacionesUsuario>(modUsuario, headers);
        ResponseJSon responseEstatus = null;
        try {
            responseEstatus = restTemplate.postForObject(endPoint, entityStatus, ResponseJSon.class);
        } catch(Exception ex) {
            ex.printStackTrace();
            responseEstatus = new ResponseJSon();
            responseEstatus.setCode(Constantes.RESPONSE_ERR);
            responseEstatus.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseEstatus;
    }

    @Override
    public List<UsuarioList> getUsuarioByEmp(Usuario usuario, String endPoint, String authHeader) {
        listUsuarioEmp = new ArrayList<UsuarioList>();

        ResponseJSon responseJSonUser = requestUsuario(usuario, endPoint + Constantes.ENDPOINT_USU + "/getUsuariosEmp", authHeader);
        if (responseJSonUser.getCode().compareTo("OK") == 0) {
            Gson gson = new Gson();
            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();
            try {
                jsonStr = Obj.writeValueAsString(responseJSonUser.getData());
                Type listType = new TypeToken<ArrayList<UsuarioList>>() {
                }.getType();
                listUsuarioEmp = gson.fromJson(jsonStr, listType);

            } catch (IOException e) {
                e.printStackTrace();

            }
        }
        return listUsuarioEmp;
    }

    @Override
    public ResponseJSon requestVehiculo(Vehiculo ve, String endPoint, String authHeader ) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<Vehiculo> entityUser = new HttpEntity<Vehiculo>(ve,headers);

        ResponseJSon responseUsuario = null;
        try{
            responseUsuario = restTemplate.postForObject(endPoint,  entityUser, ResponseJSon.class);
        }catch(Exception ex) {
            ex.printStackTrace();
            responseUsuario = new ResponseJSon();
            responseUsuario.setCode(Constantes.RESPONSE_ERR);
            responseUsuario.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseUsuario;
    }
    
    /** Tipos Servicios **/
    @Override
    public List<TipoServicio> getTiposServicios(String estatus) {
       return utilDao.getTipoServicioList(estatus);
    }
    
    @Override
    public Integer saveTipoServicio(TipoServicio tipoServicio) {
       return utilDao.saveTipoServicio(tipoServicio);
    }
    
    @Override
    public Integer updateTipoServicio(TipoServicio tipoServicio) {
       return utilDao.updateTipoServicio(tipoServicio);
    }

}