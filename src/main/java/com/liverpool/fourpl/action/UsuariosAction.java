package com.liverpool.fourpl.action;



import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.ModificacionesUsuario;
import com.liverpool.fourpl.beans.Perfil;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.TipoServicio;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.UsuarioEstatus;
import com.liverpool.fourpl.beans.UsuarioList;
import com.liverpool.fourpl.beans.Vehiculo;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.PerfilService;
import com.liverpool.fourpl.service.UsuariosService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.EstatusUser;
import com.liverpool.fourpl.util.Utils;


public class UsuariosAction extends BaseAction{


    private static final long serialVersionUID = -7202790075013629488L;

    @Autowired(required=false)
    @Qualifier("centerSingleton")
    private Center center;
    @Autowired(required=false)
    @Qualifier("usuarioSingleton")
    private Usuario usuarioAction;
    private Usuario usuarioOrigen = new Usuario();
    private UsuarioList usuarioList;
    private List<Center> listCenter;
    private List<Usuario> lisUsuario;
    private List<UsuarioEstatus> listStatus;
    private List<UsuarioList> listUserGetAll;
    private ModificacionesUsuario modUsuario;
    private List<ModificacionesUsuario> listaModificaciones;
    private boolean bt_mostrar;
    private List<Perfil> listPerfil;
    private List<Empresa> listEmpresa;
    private List<_3PL> list_3pl;
    private List<EstatusUser> listEstatus;
    private List<TipoServicio> listTipoServicio; 
    private boolean privAll = false;
    private boolean privCreate = false;
    private boolean privDelete = false;
    private boolean privUpdate = false;
    private boolean privReed = false;
    private  boolean updateListEmp = false;
    private String placas;
    private String descripcion;
    private String tipoServicio;
    
    private InputStream csvStream;

    @Autowired
    UsuariosService usuarioService;
    @Autowired(required=false)
    @Qualifier("usuarioSingleton")
    Usuario user_Login;
    @Autowired
    UtilService service_bitacora;
    @Autowired
    PerfilService perfilService;
    @Autowired
    CentrosService centerService ;
    @Autowired
    _3PLService _3plService;

    /**
     * Metodo que busca los datos con los que se va a carga la pantalla de usuarios.
     * Se envia la lista de usuarios con estatus activo y la lista de estatus que puede tener un usuario.
     *
     * @author Modificado por Saul Morales
     **/
    public String initUsuarios() {
        clearFieldErrors();
        if (isValidSession()) {
            usuarioAction= new Usuario();
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();

            if (listStatus == null || listStatus.isEmpty()) {
                listStatus = new ArrayList<UsuarioEstatus>();
            }
            listStatus = usuarioService.requestUsuarioEstatusList(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU), getStrToken());
            try {
                if (isMaster()) {
                    listUserGetAll = usuarioService.getUsuariosAll(null, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU), getStrToken());
                    if (listUserGetAll == null|| listUserGetAll.isEmpty()) {
                        service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_USUARIOS, "Error al obtener lista Usuario por Admin Liv."),
                                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA
                        );
                    }
                } else {
                    usuarioAction.setCentroEmpresa(user_Login.getCentroEmpresa());
                    listUserGetAll = usuarioService.getUsuarioByEmp(usuarioAction, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU), getStrToken());
                    if (listUserGetAll == null|| listUserGetAll.isEmpty()) {
                        service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_USUARIOS, "Error al obtener lista Usuarios por Empresa. "),
                                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA
                        );
                    }
                }
                httpServletRequest.getSession().setAttribute("LST_USUARIOS", listUserGetAll);
                btPrivilegios();
            } catch (Exception e) {
                service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_USUARIOS, "Error al obtener lista Usuarios. "+ e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA
                );
            }
        } else {
            return "login";
        }
        return "inicio";
    }

    /**
     * Metodo para redirecionar a la pantalla de eventos de usuario.
     *
     * @author Saul Morales
     **/
    @SuppressWarnings("unchecked")
    public String usuarioEvent() {
        clearFieldErrors();
        if (isValidSession()) {
            modUsuario = new ModificacionesUsuario();
            modUsuario.setUsuario(usuarioAction.getUsuarioId());
            listaModificaciones = usuarioService.getUserModificacionesList(modUsuario, 
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU),
                    //"http://localhost:8080",
                    getStrToken());
        } else {
            return "login";
        }
        return "event";
    }

    /**
     * Metodo para redirecionar a la pantalla de usuarios.
     *
     * @author Saul Morales
     **/
    @SuppressWarnings("unchecked")
    public String regresarUsuario() {
        clearFieldErrors();
        if (isValidSession()) {
            return "usuariosAC";
        } else {
            return "login";
        }
    }


    /*---------------------------Obtiene el Usuario Seleccionado desde usuarioInit----------------------------------------------   */
    @SuppressWarnings("unchecked")
    public String usuarioGet() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();
            try {
                ResponseJSon responseJSonUser = usuarioService.requestUsuario(usuarioAction,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU) +
//                        "http://localhost:8005" +
                        Constantes.ENDPOINT_USU + "/get",
                        authHeader
                );
                //ResponseJSon responseJSonUser = usuarioService.requestUsuario(usuarioAction,"http://localhost:8080/UsuarioApi/4pl/user/get",authHeader);
                if (responseJSonUser.getCode().compareTo("ERR") == 0) {
                    addFieldError("errors", responseJSonUser.getMessage());
                    service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_USUARIOS,
                                    responseJSonUser.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA
                    );
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    // Mensaje de error
                    System.out.println("Error....." + responseJSonUser.getMessage());
                    bt_mostrar = true;
                    return "fail";
                } else {
                    bt_mostrar = true;
                    httpServletRequest.getSession().setAttribute("UPDATE_LIST_EMP",bt_mostrar);
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    Gson gson = new Gson();
                    String jsonStr = new String();
                    ObjectMapper Obj = new ObjectMapper();
                    try {
                        jsonStr = Obj.writeValueAsString(responseJSonUser.getData());
                        usuarioAction = gson.fromJson(jsonStr, Usuario.class);
                        usuarioAction.setUsuarioPassword("");
                        httpServletRequest.getSession().setAttribute("USUARIO_ORIGEN",usuarioAction);
                        //centro
                        center.setCentroEmpresa(usuarioAction.getCentroEmpresa());
                        ResponseJSon responseJSon = centerService.requestCenter(
                                center,
                                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO+"/getAll",
                                getStrToken()
                        );
                        if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
                            Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
                            listCenter =  (List<Center>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
                            for(Center cen : listCenter) {
                                if(cen.getCentroId().equals(usuarioAction.getCentroId())) {
                                    usuarioAction.setCentroNombre(cen.getCentroNombre());
                                    break;
                                }
                            }
                        }
                        httpServletRequest.getSession().setAttribute("CENTRO_EMPRESA",usuarioAction.getCentroEmpresa());
                    } catch (IOException e) {
                        e.printStackTrace();
                        service_bitacora.guardarBitacora(Utils.newBitacora(user,
                                        Constantes.PRIVILEGIOS_MODULO_USUARIOS,
                                        e.getMessage()),
                                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA
                        );
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                addFieldError("errors", "Algo Salio Mal");
                service_bitacora.guardarBitacora(Utils.newBitacora(user,
                                Constantes.PRIVILEGIOS_MODULO_USUARIOS,
                                "Error al obtener los detalles de usuario. "+ e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA
                );
            }
        }else {
            return "login";
        }
        return "usuariosAC";
    }

 /*---------------------------Agrega usuario desde usuariosAC--------------------------------*/

    @SuppressWarnings("unchecked")
    public String usuariorAdd() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

            if(usuarioAction.getUsuarioId()== null || usuarioAction.getUsuarioId().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioId", " Usuario Obligatorio");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if(usuarioAction.getCentroEmpresa()== null || usuarioAction.getCentroEmpresa().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_centroEmpresa", " Empresa Obligatorio");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if(usuarioAction.getUsuarioNombre()==null || usuarioAction.getUsuarioNombre().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioNombre", " Nombre Obligatorio");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if(usuarioAction.getUsuarioCorreo()==null || usuarioAction.getUsuarioCorreo().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioCorreo", " Correo Obligatorio");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if (usuarioAction.getPerfilId()== null || usuarioAction.getPerfilId().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_perfilId", " Perfil Obligatorio");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if (usuarioAction.getCentroNombre()== null || usuarioAction.getCentroNombre().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            } else {
                boolean existe = false;
                center = new Center();
                center.setCentroEmpresa(usuarioAction.getCentroEmpresa());
                ResponseJSon responseJSon = centerService.requestCenter(center,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO) + Constantes.ENDPOINT_CENTRO + "/getAll", getStrToken());
                if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
                    Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
                    listCenter =  (List<Center>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
                    for(Center cen : listCenter) {
                        if(cen.getCentroNombre().toUpperCase().equals(usuarioAction.getCentroNombre().toUpperCase())) {
                            usuarioAction.setCentroId(cen.getCentroId());
                            existe = true;
                        }
                    }
                }
                if(!existe) {
                    addFieldError("errors", "Centro incorrecto");
                    addFieldError("err_centroId", " Seleccione un Centro v\u00e1lido de la lista");
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    return "fail";
                }
            }

            if(usuarioAction.getUsuarioEstatus()==null || usuarioAction.getUsuarioEstatus().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioEstatus", "Estado Obligatorio");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            usuarioAction.setIdCrea(user_Login.getUsuarioId());
            usuarioAction.setUsuarioPassword(getStrPassword());
            ResponseJSon responseJSonUser = usuarioService.requestUsuario(usuarioAction, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_USU + "/add", authHeader);
            if (responseJSonUser.getCode().compareTo("ERR") == 0) {
                addFieldError("errors", responseJSonUser.getMessage());
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }else {
                ModificacionesUsuario modUsuario = creaUsuario(usuarioAction.getUsuarioId(), usuarioAction.getUsuarioNombre(), "Alta de usuario", user_Login.getUsuarioId(), user_Login.getUsuarioNombre());
                usuarioService.registerModUsuario(modUsuario, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU), authHeader);
                usuarioGet();
                btPrivilegios();
                listas(authHeader);
                addFieldError("OK", responseJSonUser.getMessage());
                usuarioAction = new Usuario();
            }

        }else {
            return "login";
        }
        return "usuariosAC";
    }


/*--------------------------------Elimina usuario desde usuariosAC--------------------------------*/
    /**
     * Se agrega funcionalidad para registrar los eventos de usuario (altas).
     *
     * @author Modificado por Saul Morales
     **/
    public  String usuarioDelet() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();
            if(usuarioAction.getUsuarioId()== null || usuarioAction.getUsuarioId().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioId", " Usuario Obligatorio");
                bt_mostrar = false;
                httpServletRequest.getSession().setAttribute("UPDATE_LIST_EMP",bt_mostrar);
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }
            try {
                ResponseJSon responseJSonUser = usuarioService.requestUsuario(usuarioAction, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_USU + "/delete", authHeader);
                //ResponseJSon responseJSonUser = usuarioService.requestUsuario(usuarioAction, "http://localhost:8080/UsuarioApi/4pl/user/delete", authHeader);
                if (responseJSonUser.getCode().compareTo("ERR") == 0) {
                    bt_mostrar = false;
                    httpServletRequest.getSession().setAttribute("UPDATE_LIST_EMP",bt_mostrar);
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    addFieldError("errors", responseJSonUser.getMessage());
                    service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_USUARIOS, responseJSonUser.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                    return "fail";
                } else {
                    ModificacionesUsuario modUsuario = creaUsuario(usuarioAction.getUsuarioId(), usuarioAction.getUsuarioNombre(), "Usuario eliminado", user_Login.getUsuarioId(), user_Login.getUsuarioNombre());
                    usuarioService.registerModUsuario(modUsuario, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU), authHeader);
                    //usuarioGet();
                    bt_mostrar = false;
                    httpServletRequest.getSession().setAttribute("UPDATE_LIST_EMP",bt_mostrar);
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    addFieldError("OK", responseJSonUser.getMessage());
                    usuarioAction = new Usuario();
                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                bt_mostrar = false;
                httpServletRequest.getSession().setAttribute("UPDATE_LIST_EMP",bt_mostrar);
                service_bitacora.guardarBitacora(Utils.newBitacora(user,  Constantes.PRIVILEGIOS_MODULO_USUARIOS, "Error al eliminar usuario. " + e.getMessage()), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                return "fail";
            }
        } else {
            return "login";
        }
        return "usuariosAC";
    }



	/*---------------------------Actualiza usuario desde usuariosAC--------------------------------*/
    /**
     * Se agrega funcionalidad para registrar los eventos de usuario (altas).
     *
     * @author Modificado por Saul Morales
     **/
    @SuppressWarnings("unchecked")
    public String usuarioUpdate() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            String centroEmp= (String) httpServletRequest.getSession().getAttribute("CENTRO_EMPRESA");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            listPerfil = (List<Perfil>) httpServletRequest.getSession().getAttribute("PROFILE_LIST");

            center = new Center();
            center.setCentroEmpresa(user_Login.getCentroEmpresa());
            String user = user_Login.getUsuarioNombre();
            usuarioAction.setIdCrea(user_Login.getUsuarioId());
            usuarioAction.setCentroEmpresa(centroEmp);

            if(usuarioAction.getUsuarioId()== null || usuarioAction.getUsuarioId().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioId", " Usuario Obligatorio");
                bt_mostrar = true;
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if(usuarioAction.getCentroEmpresa()== null || usuarioAction.getCentroEmpresa().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_centroEmpresa", " Empresa Obligatorio");
                bt_mostrar = true;
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if(usuarioAction.getUsuarioNombre()==null || usuarioAction.getUsuarioNombre().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioNombre", " Nombre Obligatorio");
                bt_mostrar = true;
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if(usuarioAction.getUsuarioCorreo()==null || usuarioAction.getUsuarioCorreo().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioCorreo", " Correo Obligatorio");
                bt_mostrar = true;
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }
            
            Optional<Perfil> perfilSelected = listPerfil.stream().filter(p -> p.getPerfilId().equals(usuarioAction.getPerfilId())).findFirst();

            if (usuarioAction.getPerfilId()== null || usuarioAction.getPerfilId().isEmpty() || !perfilSelected.isPresent()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_perfilId", " Perfil Obligatorio");
                bt_mostrar = true;
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }
            
            if(!Objects.isNull(perfilSelected.get().getEmpresa()) && !perfilSelected.get().getEmpresa().equals(usuarioAction.getCentroEmpresa())) {
                addFieldError("errors", "El perfil seleccionado no corresponde a la empresa seleccionada");
                addFieldError("err_perfilId", " Perfil invalido");
                bt_mostrar = true;
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            if (usuarioAction.getCentroNombre()== null || usuarioAction.getCentroNombre().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_centroId", " Centro Obligatorio");
                bt_mostrar = true;
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            } else {
                boolean existe = false;
                center = new Center();
                center.setCentroEmpresa(usuarioAction.getCentroEmpresa());
                ResponseJSon responseJSon = centerService.requestCenter(center,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO) + Constantes.ENDPOINT_CENTRO + "/getAll", getStrToken());
                if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
                    Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
                    listCenter =  (List<Center>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
                    for(Center cen : listCenter) {
                        if(StringUtils.equals(StringUtils.upperCase(cen.getCentroNombre()), StringUtils.upperCase(usuarioAction.getCentroNombre()))) {
                            usuarioAction.setCentroId(cen.getCentroId());
                            existe = true;
                        }
                    }
                }
                if(!existe) {
                    addFieldError("errors", "Centro incorrecto");
                    addFieldError("err_centroId", " Seleccione un Centro v\u00e1lido de la lista");
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    return "fail";
                }
            }

            if(usuarioAction.getUsuarioEstatus()==null || usuarioAction.getUsuarioEstatus().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_usuarioEstatus", "Estado Obligatorio");
                bt_mostrar = true;
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return "fail";
            }

            try {
                //set atributos para gestion de administracion en bitacora
                usuarioAction.setIdCrea(getSession().getUsuarioId());
                ResponseJSon responseJSonUser = usuarioService.requestUsuario(usuarioAction, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_USU + "/update", authHeader);
                if (responseJSonUser.getCode().compareTo("ERR") == 0) {
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_USUARIOS,  responseJSonUser.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                    bt_mostrar = true;
                    addFieldError("errors", responseJSonUser.getMessage());
                    // Mensaje de error
                    System.out.println("Error....." + responseJSonUser.getMessage());
                    return "fail";
                } else {
                    ModificacionesUsuario modUsuario = creaUsuario(usuarioAction.getUsuarioId(), usuarioAction.getUsuarioNombre(), detectarCambios(), user_Login.getUsuarioId(), user_Login.getUsuarioNombre());
                    usuarioService.registerModUsuario(modUsuario, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU), authHeader);
                    usuarioGet();
                    bt_mostrar = true;
                    httpServletRequest.getSession().setAttribute("UPDATE_LIST_EMP",bt_mostrar);
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    addFieldError("OK", responseJSonUser.getMessage());
                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_USUARIOS, "Error al actulzar usuario. "+e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                return "fail";
            }
        } else {
            return "login";
        }
        return "usuariosAC";
    }

    /*------------------nuevoUsuerAC-------------------------------------------------------------*/
    public String nuevoUser(){

        clearFieldErrors();
        if (isValidSession()) {
            usuarioAction = new Usuario();
            bt_mostrar = false;
            httpServletRequest.getSession().setAttribute("UPDATE_LIST_EMP",bt_mostrar);
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            try {
                btPrivilegios();
                listas(authHeader);
            } catch (Exception e) {
                return "usuariosAC";
            }
        }else {
            return "login";
        }

        return "usuariosAC";
    }
    /*------------------------------ resrPassword----------------------------------------------------*/
    public String resrPassword() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            center = new Center();
            center.setCentroEmpresa(user_Login.getCentroEmpresa());
            usuarioAction.setCentroEmpresa(user_Login.getCentroEmpresa());
            String user = user_Login.getUsuarioNombre();

            try {

                ResponseJSon responseJSonUser = usuarioService.resetPassword(usuarioAction,  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_AUTH + "/resetPassword");

                if (responseJSonUser.getCode().compareTo("ERR") == 0) {
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    bt_mostrar = true;
                    service_bitacora.guardarBitacora(Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_USUARIOS,  responseJSonUser.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                    bt_mostrar = true;
                    addFieldError("errors", responseJSonUser.getMessage());
                    // Mensaje de error
                    System.out.println("Error....." + responseJSonUser.getMessage());
                    return "fail";
                } else {
                    bt_mostrar = true;
                    btPrivilegios();
                    listas(authHeader);
                    centroEmpresa();
                    addFieldError("OK", responseJSonUser.getMessage());
                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_USUARIOS, "Error al resetear password. "+e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                return "fail";
            }

        }else {
            return "login";
        }
        return "usuariosAC";
    }
/*-------------------------------Llena las listas para el registro de ususarios-------------------------------------------------------------------*/

    @SuppressWarnings("unchecked")
    public void listas(String authHeader){
        user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
        listEmpresa= new ArrayList<Empresa>();
        // LLenado de lista 
        listTipoServicio = new ArrayList<TipoServicio>();
        listTipoServicio = usuarioService.getTiposServicios("Activo");
        
        if (isMaster()) {
            ResponseJSon responseJSonCen = centerService.requesteEmpresa(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_EMPRESA)+Constantes.ENDPOINT_EMPRESA + "/getAll", authHeader);
            listEmpresa = (List<Empresa>) responseJSonCen.getData();
            listPerfil =  new  ArrayList<Perfil>();
            listCenter= new ArrayList<Center>();
            list_3pl =  new ArrayList<_3PL>();
            listEstatus= new ArrayList<EstatusUser>();
        } else {
            List<Empresa> litsREspon = new ArrayList<Empresa>();

            ResponseJSon responseJSonCen = centerService.requesteEmpresa(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_EMPRESA)+Constantes.ENDPOINT_EMPRESA + "/getAll", authHeader);

            Type listType = new TypeToken<ArrayList<Empresa>>() {}.getType();
            litsREspon =  (List<Empresa>) Utils.castJsonToObjectList(responseJSonCen.getData(), listType);
            for (Empresa emp : litsREspon) {
                if(emp.getEmpresaId().equals( user_Login.getCentroEmpresa())) {
                    listEmpresa.add(emp);
                }

            }
            //listEmpresa = (List<Empresa>) responseJSonCen.getData();
            listPerfil =  new  ArrayList<Perfil>();
            listCenter= new ArrayList<Center>();
            list_3pl =  new ArrayList<_3PL>();
            listEstatus= new ArrayList<EstatusUser>();

            if (listEmpresa == null || listEmpresa.isEmpty()) {
                listEmpresa = new ArrayList<Empresa>();

            }
        }
    }
    /*-------------------------------------------Obtine centroEmpresa al seleccionar la empresa------------------------------------------------------------------------*/
    @SuppressWarnings("unchecked")
    public String centroEmpresa() {
        bt_mostrar = (boolean)httpServletRequest.getSession().getAttribute("UPDATE_LIST_EMP");
        String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        btPrivilegios();
        user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
        listEmpresa= new ArrayList<Empresa>();

        if (isMaster())  {
            ResponseJSon responseJSonCen = centerService.requesteEmpresa(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_EMPRESA)+Constantes.ENDPOINT_EMPRESA + "/getAll", authHeader);
            listEmpresa = (List<Empresa>) responseJSonCen.getData();
            listPerfil =  new  ArrayList<Perfil>();
            listCenter= new ArrayList<Center>();
            list_3pl =  new ArrayList<_3PL>();
            listEstatus= new ArrayList<EstatusUser>();
        }else {
            List<Empresa> litsREspon = new ArrayList<Empresa>();

            ResponseJSon responseJSonCen = centerService.requesteEmpresa(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_EMPRESA)+Constantes.ENDPOINT_EMPRESA + "/getAll", authHeader);

            Type listType = new TypeToken<ArrayList<Empresa>>() {}.getType();
            litsREspon =  (List<Empresa>) Utils.castJsonToObjectList(responseJSonCen.getData(), listType);
            for (Empresa emp : litsREspon) {
                if(emp.getEmpresaId().equals( user_Login.getCentroEmpresa())) {
                    listEmpresa.add(emp);
                    break;
                }

            }
            //listEmpresa = (List<Empresa>) responseJSonCen.getData();
            listPerfil =  new  ArrayList<Perfil>();
            listCenter= new ArrayList<Center>();
            list_3pl =  new ArrayList<_3PL>();
            listEstatus= new ArrayList<EstatusUser>();
        }

        _3PL pl = new _3PL();
        pl.setCentroEmpresa(usuarioAction.getCentroEmpresa());
        listPerfil = perfilService.getPerfilAll( 
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PERFIL) +
//                "http://localhost:8007" +
                Constantes.ENDPOINT_PERFIL + 
                "/getAll", authHeader);

        if(!user_Login.getIsMaster()) {
            listPerfil = listPerfil.stream().filter(p -> {
                return !Objects.isNull(p.getEmpresa()) && p.getEmpresa().equals(user_Login.getCentroEmpresa());
                }).collect(Collectors.toList());
        }
        httpServletRequest.getSession().setAttribute("PROFILE_LIST",listPerfil);
        list_3pl = _3plService.getAll_3pl(pl, authHeader,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));
        httpServletRequest.getSession().setAttribute("LIST_3PL",list_3pl);
        listEstatus= EstatusUser.getTipo();
        center = new Center();
        center.setCentroEmpresa(usuarioAction.getCentroEmpresa());
        ResponseJSon responseJSon = centerService.requestCenter(center,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO) + Constantes.ENDPOINT_CENTRO + "/getAll", getStrToken());
        if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
            Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
            listCenter =  (List<Center>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
        }
        if (listEmpresa == null || listEmpresa.isEmpty()) {
            listEmpresa = new ArrayList<Empresa>();
            addFieldError("err_centroEmpresa", " Empresa Sin Registros");

            return "usuariosAC";

        } else 	 if (listPerfil== null || listPerfil.isEmpty()) {
            listPerfil= new ArrayList<Perfil>();
            addFieldError("err_perfilId", " Perfil Sin Registros");
            return "usuariosAC";

        }else if (listCenter== null || listCenter.isEmpty()) {
            listCenter= new ArrayList<Center>();
            addFieldError("err_centroId", "Centro Sin Registros");

            return "usuariosAC";

        }else if (list_3pl== null || list_3pl.isEmpty()  ) {
            list_3pl= new ArrayList<_3PL>();
            addFieldError("err_3PLID", "3PL Sin Registros");

            return "usuariosAC";

        }else if (listEstatus== null || listEstatus.isEmpty() ) {
            listEstatus= new ArrayList<EstatusUser>();
            addFieldError("err_usuarioEstatus", "Estado Sin Registros");
            return "usuariosAC";
        }

        return "usuariosAC";
    }

    public String vehiculoAddUpdate() {
        String res = "usuariosAC";
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            btPrivilegios();
            listas(authHeader);
            centroEmpresa();

            if(placas== null || placas.isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios Placas");
                addFieldError("err_placas", "Placas Obligatorio");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return res;
            }
            if(descripcion== null || descripcion.isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios Descripcion");
                addFieldError("err_descripcion", "Descripcion Obligatorio");
                btPrivilegios();
                listas(authHeader);
                centroEmpresa();
                return res;
            }
      
            Vehiculo ve = new Vehiculo();
            ve.setUsuario(usuarioAction.getUsuarioId());
            ve.setPlacas(placas);
            ve.setDescripcion(descripcion);
            ve.setTipoServicioId(tipoServicio);
            ve.setIdCreacion(getSession().getUsuarioId());
            // String endpoint = "http://localhost:8080//UsuarioApi/4pl/user/addUpdVehiculo";
            String endpoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU) + Constantes.ENDPOINT_USU + "/addUpdVehiculo";
            ResponseJSon responseJSonUser = usuarioService.requestVehiculo(ve, endpoint, authHeader);
            if (responseJSonUser.getCode().compareTo("ERR") == 0) {
                addFieldError("errors", responseJSonUser.getMessage());
                return res;
            }else {
                usuarioGet();
                addFieldError("OK", responseJSonUser.getMessage());
            }
            btPrivilegios();
            listas(authHeader);
            centroEmpresa();
        } else {
            return "login";
        }
        return res;
    }

    public String vehiculoDelete() {
        String res = "usuariosAC";
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

            Vehiculo ve = new Vehiculo();
            ve.setUsuario(usuarioAction.getUsuarioId());
            ve.setPlacas(placas);
            ResponseJSon responseJSonUser = usuarioService.requestVehiculo(ve, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_USU + "/deleteVehiculo", authHeader);
            if (responseJSonUser.getCode().compareTo("ERR") == 0) {
                addFieldError("errors", responseJSonUser.getMessage());
                return res;
            }else {
                usuarioGet();
                addFieldError("OK", responseJSonUser.getMessage());
            }

            btPrivilegios();
            listas(authHeader);
            centroEmpresa();
        }else {
            return "login";
        }
        return res;
    }

    public String vehiculoSelect() {
        String res = "usuariosAC";
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

            Vehiculo ve = new Vehiculo();
            ve.setUsuario(usuarioAction.getUsuarioId());
            ve.setPlacas(placas);
            ResponseJSon responseJSonUser = usuarioService.requestVehiculo(ve, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_USU + "/vehiculoSelect", authHeader);
            if (responseJSonUser.getCode().compareTo("ERR") == 0) {
                addFieldError("errors", responseJSonUser.getMessage());
                return res;
            }else {
                usuarioGet();
                addFieldError("OK", responseJSonUser.getMessage());
            }

            btPrivilegios();
            listas(authHeader);
            centroEmpresa();
        }else {
            return "login";
        }
        return res;
    }

    /**
     * Metodo que crea el objeto con el que se hara el registro de las modificaciones de los usuarios..
     *
     * @author Saul Morales
     **/
    public ModificacionesUsuario creaUsuario(String nuevoUsuario, String nombre, String tipoEvento, String usuarioEvento, String nombreUsuarioEvento) {
        Date fecha = new Date();
        SimpleDateFormat formatDia = new SimpleDateFormat("dd-MM-yyyy");
        ModificacionesUsuario usuario = new ModificacionesUsuario();
        usuario.setUsuario(nuevoUsuario);
        usuario.setNombre(nombre);
        usuario.setTipoEvento(tipoEvento);
        usuario.setFechaEvento(formatDia.format(fecha));
        usuario.setHoraEvento(new SimpleDateFormat("HH:mm:ss").format(Calendar.getInstance().getTime()));
        usuario.setUsuarioEvento(usuarioEvento);
        usuario.setNombreUsuarioEvento(nombreUsuarioEvento);
        return usuario;
    }

    /**
     * Metodo que detecta cambios en los atributos del usuario, para registrar las modificaciones de los mimos.
     *
     * @author Saul Morales
     **/
    public String detectarCambios() {
        StringBuilder cambios = new StringBuilder("");
        try {
            usuarioOrigen = (Usuario) httpServletRequest.getSession().getAttribute("USUARIO_ORIGEN");
            if (!usuarioOrigen.getUsuarioEstatus().equals(usuarioAction.getUsuarioEstatus())) {
                cambios.append("Cambio de estatus a: "+usuarioAction.getUsuarioEstatus());
            }
            if (!usuarioOrigen.getCentroNombre().equals(usuarioAction.getCentroNombre())) {
                cambios.append(cambios.length()>1 ? " <br> ":"");
                cambios.append("Cambio a Centro: "+usuarioAction.getCentroNombre());
            }
            if (!usuarioOrigen.getPerfilId().equals(usuarioAction.getPerfilId())) {
                cambios.append(cambios.length()>1 ? " <br> ":"");
                List<Perfil> listPerfil = (List<Perfil>) httpServletRequest.getSession().getAttribute("PROFILE_LIST");
                for (Perfil perfil : listPerfil) {
                    if (perfil.getPerfilId().equals(usuarioAction.getPerfilId())) {
                        cambios.append("Cambio de Perfil a: "+perfil.getPerfilNombre());
                    }
                }
            }
            if (!usuarioOrigen.get_3PLId().equals(usuarioAction.get_3PLId())) {
                cambios.append(cambios.length()>1 ? " <br> ":"");
                List<_3PL> list3pl = (List<_3PL>) httpServletRequest.getSession().getAttribute("LIST_3PL");
                for (_3PL _3pl : list3pl) {
                    if (_3pl.get_3PLID().equals(usuarioAction.get_3PLId())) {
                        cambios.append("Cambio de 3PL a: "+usuarioAction.get_3PLId());
                    }
                }
            }
            if (!usuarioOrigen.getUsuarioNombre().equals(usuarioAction.getUsuarioNombre())) {
                cambios.append(cambios.length()>1 ? " <br> ":"");
                cambios.append("Cambio de Nombre a: "+usuarioAction.getUsuarioNombre());
            }
            if (!usuarioOrigen.getUsuarioCorreo().equals(usuarioAction.getUsuarioCorreo())) {
                cambios.append(cambios.length()>1 ? " <br> ":"");
                cambios.append("Cambio de Correo a: "+usuarioAction.getUsuarioCorreo());
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
        return cambios.toString();
    }

	  /*---------------------------Privilegios para botones-----------------------------------------------------------------*/

    public void btPrivilegios() {

        //Privilegios
        Privilegios priv = null;
        @SuppressWarnings("unchecked")
        List<Privilegios> lstp = (List<Privilegios>) httpServletRequest.getSession().getAttribute("SESION_PRIVILEGIOS");
        //ALL
        priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_USUARIOS, Constantes.OPERACION_ALL);
        privAll = Utils.tienePrivilegio(lstp, priv);
        //CREATE
        priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_USUARIOS, Constantes.OPERACION_CREATE);
        privCreate = Utils.tienePrivilegio(lstp, priv);
        //DELETE
        priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_USUARIOS, Constantes.OPERACION_DELETE);
        privDelete = Utils.tienePrivilegio(lstp, priv);
        //READ
        priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_USUARIOS, Constantes.OPERACION_READ);
        privReed = Utils.tienePrivilegio(lstp, priv);
        //UPDATE
        priv = new Privilegios(getSession().getPerfilId(),Constantes.PRIVILEGIOS_MODULO_USUARIOS, Constantes.OPERACION_UPDATE);
        privUpdate = Utils.tienePrivilegio(lstp, priv);
    }
    
    public String descargarReporte() {

        if(!isValidSession()) {
            return "login";
        }

        httpServletResponse.setContentType("text/csv");
        httpServletResponse.setHeader("Content-Disposition", "attachment; filename=\"Usuarios.csv\"");

        try {
            httpServletRequest.setCharacterEncoding("UTF-8");
            OutputStream outputStream = httpServletResponse.getOutputStream();


            //Se agrega cabecera
            String cabecera = "Usuario, Empresa, Perfil, Centro, Nombre, Correo, Estado\n";
            outputStream.write(cabecera.getBytes());

            //Se agregan usuarios buscados
            List<?> lstUsers = (List<?>) httpServletRequest.getSession().getAttribute("LST_USUARIOS");
            for(Object u : lstUsers) {
                UsuarioList ul = (UsuarioList)u;
                StringBuilder sbUsuario = new StringBuilder();

                sbUsuario.append(ul.getUsuarioId()).append(", ")
                .append(ul.getCentroEmpDesc()).append(", ")
                .append(ul.getPerfilDesc()).append(", ")
                .append(ul.getCentroDesc()).append(", ")
                .append(ul.getUsuarioNombre()).append(", ")
                .append(ul.getUsuarioCorreo()).append(", ")
                .append(ul.getUsuarioEstatus()).append("\n");
                outputStream.write(sbUsuario.toString().getBytes());
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream(); 
            baos.writeTo(outputStream);
            setCsvStream(new ByteArrayInputStream(baos.toByteArray()));

            //Se manda la información
            outputStream.flush();
            outputStream.close();
            baos.close();

        } catch (IOException e) {
            System.out.println("Error descargando reporte de usuarios: "+ExceptionUtils.getRootCauseMessage(e));
            return "inicio";
        }

        return "descargaReporte";
    }


		/*----------------------Get AND SET---------------------------------------------*/


    public List<Center> getListCenter() {
        return listCenter;
    }
    public void setListCenter(List<Center> listCenter) {
        this.listCenter = listCenter;
    }
    public List<Usuario> getLisUsuario() {
        return lisUsuario;
    }
    public void setLisUsuario(List<Usuario> lisUsuario) {
        this.lisUsuario = lisUsuario;
    }
    public boolean isBt_mostrar() {
        return bt_mostrar;
    }
    public void setBt_mostrar(boolean bt_mostrar) {
        this.bt_mostrar = bt_mostrar;
    }
    public List<Empresa> getListEmpresa() {
        return listEmpresa;
    }
    public void setListEmpresa(List<Empresa> listEmpresa) {
        this.listEmpresa = listEmpresa;
    }
    public List<Perfil> getListPerfil() {
        return listPerfil;
    }
    public void setListPerfil(List<Perfil> listPerfil) {
        this.listPerfil = listPerfil;
    }
    public List<_3PL> getList_3pl() {
        return list_3pl;
    }
    public void setList_3pl(List<_3PL> list_3pl) {
        this.list_3pl = list_3pl;
    }
    public Center getCenter() {
        return center;
    }
    public void setCenter(Center center) {
        this.center = center;
    }
    public List<EstatusUser> getListEstatus() {
        return listEstatus;
    }
    public void setListEstatus(List<EstatusUser> listEstatus) {
        this.listEstatus = listEstatus;
    }
    public boolean isPrivAll() {
        return privAll;
    }
    public void setPrivAll(boolean privAll) {
        this.privAll = privAll;
    }
    public boolean isPrivCreate() {
        return privCreate;
    }
    public void setPrivCreate(boolean privCreate) {
        this.privCreate = privCreate;
    }
    public boolean isPrivDelete() {
        return privDelete;
    }
    public void setPrivDelete(boolean privDelete) {
        this.privDelete = privDelete;
    }
    public boolean isPrivUpdate() {
        return privUpdate;
    }
    public void setPrivUpdate(boolean privUpdate) {
        this.privUpdate = privUpdate;
    }
    public boolean isPrivReed() {
        return privReed;
    }
    public void setPrivReed(boolean privReed) {
        this.privReed = privReed;
    }
    public Usuario getUsuarioAction() {
        return usuarioAction;
    }
    public void setUsuarioAction(Usuario usuarioAction) {
        this.usuarioAction = usuarioAction;
    }
    public Usuario getUsuarioOrigen() {
        return usuarioOrigen;
    }
    public void setUsuarioOrigen(Usuario usuarioOrigen) {
        this.usuarioOrigen = usuarioOrigen;
    }
    public UsuarioList getUsuarioList() {
        return usuarioList;
    }
    public void setUsuarioList(UsuarioList usuarioList) {
        this.usuarioList = usuarioList;
    }
    public List<UsuarioList> getListUserGetAll() {
        return listUserGetAll;
    }
    public void setListUserGetAll(List<UsuarioList> listUserGetAll) {
        this.listUserGetAll = listUserGetAll;
    }
    public boolean isUpdateListEmp() {
        return updateListEmp;
    }
    public void setUpdateListEmp(boolean updateListEmp) {
        this.updateListEmp = updateListEmp;
    }
    public String getPlacas() {
        return placas;
    }
    public void setPlacas(String placas) {
        this.placas = placas;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
   
    public ModificacionesUsuario getModUsuario() {
		return modUsuario;
	}

	public void setModUsuario(ModificacionesUsuario modUsuario) {
		this.modUsuario = modUsuario;
	}

	public String getTipoServicio() {
		return tipoServicio;
	}

	public void setTipoServicio(String tipoServicio) {
		this.tipoServicio = tipoServicio;
	}

	public List<UsuarioEstatus> getListStatus() {
        return listStatus;
    }
    public void setListStatus(List<UsuarioEstatus> listStatus) {
        this.listStatus = listStatus;
    }
    public List<ModificacionesUsuario> getListaModificaciones() {
        return listaModificaciones;
    }
    public void setListaModificaciones(List<ModificacionesUsuario> listaModificaciones) {
        this.listaModificaciones = listaModificaciones;
    }
    public List<TipoServicio> getListTipoServicio() {
        return listTipoServicio;
    }
    public void setListTipoServicio(List<TipoServicio> listaTipoServicio) {
        this.listTipoServicio = listaTipoServicio;
    }
    public InputStream getCsvStream() {
        return csvStream;
    }

    public void setCsvStream(InputStream csvStream) {
        this.csvStream = csvStream;
    }
}
