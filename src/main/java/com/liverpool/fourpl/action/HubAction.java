package com.liverpool.fourpl.action;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.HubCentro3PL;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.CPServices;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.HubService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class HubAction extends BaseAction {

    /**
     * 
     */
    private static final long serialVersionUID = -8039253347985212217L;

    @Autowired(required = false)
    @Qualifier("hubCentro3plSingleton")
    private HubCentro3PL hubCentro3PL;

    @Autowired(required = false)
    @Qualifier("hubSingleton")
    private Hub hub;

    @Autowired(required = false)
    @Qualifier("usuarioSingleton")
    Usuario user_Login;

    @Autowired(required = false)
    @Qualifier("centerSingleton")
    private Center center;

    @Autowired
    private HubService hubService;
    @Autowired
    UtilService service_bitacora;
    @Autowired
    CentrosService centrosService;
    @Autowired
    CPServices cpServices;
    @Autowired
    _3PLService _3plService;

    private List<Hub> lista_hubs;
    private List<HubCentro3PL> lista_hubCentro3PL;
    private String strIdCompuesto;
    private boolean privAll = false;
    private boolean privCreate = false;
    private boolean privDelete = false;
    private boolean privUpdate = false;
    private boolean privReed = false;
    private List<Center> listcenter;
    private List<_3PL> list_3pl;
    private String empresa;
    private boolean bt_mostrar = false;
    private List<HubCentro3PL> listaHubCentro;

    public String initHub() {
        httpServletRequest.getSession().setAttribute("SESION_HUBS", null);
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

            llenaListas(authHeader);
            btPrivilegios();
            return "inicio";
        } else {
            return "login";
        }

    }

    public String hubInitGet() {
        clearActionErrors();
        if (isValidSession()) {
            bt_mostrar = true;
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();
            bt_mostrar = true;
            btPrivilegios();
            /*try {

                ResponseJSon responseJSonhubCentro = hubService.requestHubCentro3pl(hubCentro3PL,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO + "/get",
                        authHeader);
                if (responseJSonhubCentro.getCode().compareTo("ERR") == 0) {
                    addFieldError("errors", responseJSonhubCentro.getMessage());
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                    responseJSonhubCentro.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
                    btPrivilegios();
                    bt_mostrar = true;
                    // Mensaje de error
                    System.out.println("Error....." + responseJSonhubCentro.getMessage());

                    return "fail";
                } else {

                    btPrivilegios();
                    bt_mostrar = true;

                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                bt_mostrar = true;
                service_bitacora.guardarBitacora(
                        Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                "Error al obtener los detalles hub. " + e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
                return "fail";
            }*/
            return "hubAC";
        } else {
            return "login";
        }
    }

    /*--------------------------------------Obtiene la lista Hub para HubInit-------------------------------------------------*/
    public void llenaListas(String authHeader) {
        if (empresa == null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        _3PL pl3 = new _3PL();
        pl3.setCentroEmpresa(empresa);
        list_3pl = _3plService.getAll_3pl(pl3, authHeader, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));
        lista_center();
        listaHubs();

    }

    public void listaHubs() {
        String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
        lista_hubs = new ArrayList<Hub>();
        lista_hubCentro3PL = new ArrayList<HubCentro3PL>();
        String endpoint = "";
        if (empresa == null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        if (hubCentro3PL == null) {
            hubCentro3PL = new HubCentro3PL();
        }
        /*
         * hubCentro3PL.setEmpresaId(empresa); if
         * (!user_Login.getPerfilId().equals("01")) { endpoint =
         * getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) +
         * Constantes.ENDPOINT_HUBCENTRO + "/getAll"; } else { endpoint =
         * getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) +
         * Constantes.ENDPOINT_HUBCENTRO + "/getAllByEmpresaId"; } lista_hubCentro3PL =
         * hubService.getAllHubCentro3pl(hubCentro3PL, endpoint, authHeader);
         */
        lista_hubs = hubService.getHubAll(hub,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUB, authHeader);

    }

    public String nuevo_hub() {
        clearActionErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            if (hubCentro3PL == null) {
                hubCentro3PL = new HubCentro3PL();
            }
            if (hub == null) {
                hub = new Hub();
            }
            // llenaListas(authHeader);
            btPrivilegios();
            bt_mostrar = false;
            return "hubAC";
        } else {
            return "login";
        }
    }

    /*---------------------------Obtien la lista de las empresas------------------------------------------------*/

    @SuppressWarnings("unchecked")
    public void lista_center() {
        Gson gson = new Gson();
        String jsonStr = new String();
        ObjectMapper Obj = new ObjectMapper();

        httpServletRequest.getSession().setAttribute("SESION_EMPRESAS", null);
        httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", null);
        String endEmpresa = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO) + Constantes.ENDPOINT_EMPRESA
                + "/getAll";

        // Lista empresas
        List<Empresa> lste = new ArrayList<Empresa>();
        Empresa emp = new Empresa();
        ResponseJSon resOEmp = centrosService.requesteEmpresa(endEmpresa, getStrToken());
        List<Object> lst = (List<Object>) resOEmp.getData();
        try {
            for (Object obj : lst) {
                jsonStr = Obj.writeValueAsString(obj);
                emp = gson.fromJson(jsonStr, Empresa.class);
                lste.add(emp);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        httpServletRequest.getSession().setAttribute("SESION_EMPRESAS", lste);

        center = new Center();
        this.strIdCompuesto = null;
        Usuario user = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

        if (empresa == null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        center.setCentroEmpresa(empresa);
        user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

        listcenter = centrosService.getcenterAll(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),
                getStrToken());

        for (Center center : listcenter) {
            center.setIdcompuesto(center.getCentroEmpresa() + "," + center.getCentroId());
        }

        httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", listcenter);

    }

    @SuppressWarnings("unchecked")
    public void listaHubCentroByEmpresa() {
        Gson gson = new Gson();
        String jsonStr = new String();
        ObjectMapper Obj = new ObjectMapper();

        String hubcentroall = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO) + Constantes.ENDPOINT_EMPRESA
                + "/getAllByEmpresaId";

        HubCentro3PL hcp = new HubCentro3PL();
        hcp.setEmpresaId(getSession().getCentroEmpresa());
        ResponseJSon resOEmp = centrosService.requesteEmpresa(hubcentroall, getStrToken());
        List<Object> lst = (List<Object>) resOEmp.getData();
        try {
            for (Object obj : lst) {
                jsonStr = Obj.writeValueAsString(obj);
                hcp = gson.fromJson(jsonStr, HubCentro3PL.class);
                lista_hubCentro3PL.add(hcp);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /*----------------------hub add-------------------------------------------------------*/
    @SuppressWarnings("unchecked")
    public String hubAdd() {
        clearFieldErrors();
        if (isValidSession()) {

            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();

            List<Center> listCenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
            Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listCenter);

            if (centerCheck == null) {
                addFieldError("err_centroId", "Centro inv\u00e1lido");
                llenaListas(authHeader);
                btPrivilegios();
                return "fail";
            }
            hubCentro3PL.setIdCreacion(user_Login.getUsuarioId());
            

            if (hubCentro3PL.getHubNombre() == null || hubCentro3PL.getHubNombre().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_hubNombre", " Nombre Hub Obligatorio");
                llenaListas(authHeader);
                btPrivilegios();
                return "fail";
            }

            if (hubCentro3PL.get_3plid() == null || hubCentro3PL.get_3plid().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_3PLId", " 3PL destino Obligatorio");
                llenaListas(authHeader);
                btPrivilegios();
                return "fail";
            }
            if (hubCentro3PL.getCapacidad() == null || hubCentro3PL.getCapacidad().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_capacidad", " Capacidad Obligatorio");
                llenaListas(authHeader);
                btPrivilegios();
                return "fail";
            }

            try {

                String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                        + "/add";
                ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, authHeader);
                if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                    addFieldError("errors", responseJSonCen.getMessage());
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB, responseJSonCen.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
                    // Mensaje de error
                    System.out.println("Error....." + responseJSonCen.getMessage());
                    return "fail";
                } else {
                    addFieldError("OK", responseJSonCen.getMessage());
                    hubCentro3PL = new HubCentro3PL();
                    btPrivilegios();
                    listaHubs();
                    return "inicio";
                }

            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                service_bitacora.guardarBitacora(
                        Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                "Error al crear nueva hub." + e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
                llenaListas(authHeader);
                btPrivilegios();
                return "fail";
            }
        } else {
            return "login";
        }

    }

    public String hub_Add() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();
            btPrivilegios();
            /*if (hub.getHubID() == null || hub.getHubID().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_HubId", " ID Hub Obligatorio");
                return "fail";
            }*/
            hub.setHubID(calculaID());
            if (hub.getHubNombre() == null || hub.getHubNombre().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_hubNombre", " Nombre Hub Obligatorio");
                return "fail";
            }
            hub.setIdCreacion(user_Login.getUsuarioId());
            try {
                ResponseJSon responseJSonHub = hubService.requestHub(hub,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUB + "/add",
                        authHeader);

                if (responseJSonHub.getCode().compareTo("ERR") == 0) {
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB, responseJSonHub.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                    // Mensaje de error
                    System.out.println("Error....." + responseJSonHub.getMessage());
                    addFieldError("errors", responseJSonHub.getMessage());
                    bt_mostrar = true;
                    return "fail";
                } else {
                    addFieldError("OK", responseJSonHub.getMessage());
                    bt_mostrar = false;
                    hub = null;
                    listaHubs();

                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                service_bitacora.guardarBitacora(
                        Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                "Error al borrar hub" + e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
                bt_mostrar = true;
                return "fail";
            }

            return "inicio";
        } else {
            return "login";
        }
    }

    /*---------------------------Borra hub--------------------------------------*/
    public String hubDelete() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();
            btPrivilegios();

            if (hubCentro3PL.getHubId() == null || hubCentro3PL.getHubId().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_centroId", " ID Obligatorio");
                return "fail";
            }

            try {
                ResponseJSon responseJSonHubCentro = hubService.requestHubCentro3pl(hubCentro3PL,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO + "/delete",
                        authHeader);

                if (responseJSonHubCentro.getCode().compareTo("ERR") == 0) {
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                    responseJSonHubCentro.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                    // Mensaje de error
                    System.out.println("Error....." + responseJSonHubCentro.getMessage());
                    addFieldError("errors", responseJSonHubCentro.getMessage());
                    bt_mostrar = true;
                    return "fail";
                } else {
                    addFieldError("OK", responseJSonHubCentro.getMessage());
                    bt_mostrar = false;
                    hubCentro3PL = null;
                    listaHubs();

                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                service_bitacora.guardarBitacora(
                        Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                "Error al borrar hub" + e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
                bt_mostrar = true;
                return "fail";
            }

            return "inicio";
        } else {
            return "login";
        }
    }

    public String hub_Delete() {
        clearFieldErrors();
        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();
            btPrivilegios();

            if (hub.getHubID() == null || hub.getHubID().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_centroId", " ID Obligatorio");
                return "fail";
            }

            try {
                ResponseJSon responseJSonHubCentro = hubService.requestHub(hub,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUB + "/delete",
                        authHeader);

                if (responseJSonHubCentro.getCode().compareTo("ERR") == 0) {
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                    responseJSonHubCentro.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                    // Mensaje de error
                    System.out.println("Error....." + responseJSonHubCentro.getMessage());
                    addFieldError("errors", responseJSonHubCentro.getMessage());
                    bt_mostrar = true;
                    return "fail";
                } else {
                    addFieldError("OK", responseJSonHubCentro.getMessage());
                    bt_mostrar = false;
                    hubCentro3PL = null;
                    listaHubs();

                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                service_bitacora.guardarBitacora(
                        Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                "Error al borrar hub" + e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
                bt_mostrar = true;
                return "fail";
            }

            return "inicio";
        } else {
            return "login";
        }
    }

    /*---------------------------Actualiza los centros desde hubAC---------------------------------------------*/
    public String hubUpdate() {
        clearFieldErrors();

        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();
            bt_mostrar = true;
            btPrivilegios();

            hubCentro3PL.setIdModificacion(user_Login.getUsuarioId());
            try {
                ResponseJSon responseJSonHubCentro = hubService.requestHubCentro3pl(hubCentro3PL,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO + "/update",
                        authHeader);

                if (responseJSonHubCentro.getCode().compareTo("ERR") == 0) {
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                    responseJSonHubCentro.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                    addFieldError("errors", responseJSonHubCentro.getMessage());
                    // Mensaje de error
                    System.out.println("Error....." + responseJSonHubCentro.getMessage());
                    return "fail";
                } else {
                    addFieldError("OK", responseJSonHubCentro.getMessage());

                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                service_bitacora.guardarBitacora(
                        Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                "Error al actulizar hub. " + e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                return "fail";
            }

            return "hubAC";
        } else {
            return "login";
        }

    }

    public String hub_Update() {
        clearFieldErrors();

        if (isValidSession()) {
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String user = user_Login.getUsuarioNombre();
            bt_mostrar = true;
            btPrivilegios();

            hub.setIdmodificacion(user_Login.getUsuarioId());
            try {
                ResponseJSon responseJSonHubCentro = hubService.requestHub(hub,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUB + "/update",
                        authHeader);

                if (responseJSonHubCentro.getCode().compareTo("ERR") == 0) {
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                    responseJSonHubCentro.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                    addFieldError("errors", responseJSonHubCentro.getMessage());
                    // Mensaje de error
                    System.out.println("Error....." + responseJSonHubCentro.getMessage());
                    return "fail";
                } else {
                    addFieldError("OK", responseJSonHubCentro.getMessage());
                    bt_mostrar = false;
                    hub = null;
                    listaHubs();
                }
            } catch (Exception e) {
                addFieldError("errors", "Algo Salio Mal");
                service_bitacora.guardarBitacora(
                        Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_HUB,
                                "Error al actulizar hub. " + e.getMessage()),
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                return "fail";
            }

            return "inicio";
        } else {
            return "login";
        }

    }

    /*---------------------------Privilegios para botones-----------------------------------------------------------------*/

    public void btPrivilegios() {

        // Privilegios
        Privilegios priv = null;
        @SuppressWarnings("unchecked")
        List<Privilegios> lstp = (List<Privilegios>) httpServletRequest.getSession().getAttribute("SESION_PRIVILEGIOS");
        // ALL
        priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_HUB, Constantes.OPERACION_ALL);
        privAll = Utils.tienePrivilegio(lstp, priv);
        // CREATE
        priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_HUB,
                Constantes.OPERACION_CREATE);
        privCreate = Utils.tienePrivilegio(lstp, priv);
        // DELETE
        priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_HUB,
                Constantes.OPERACION_DELETE);
        privDelete = Utils.tienePrivilegio(lstp, priv);
        // READ
        priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_HUB,
                Constantes.OPERACION_READ);
        privReed = Utils.tienePrivilegio(lstp, priv);
        // UPDATE
        priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_HUB,
                Constantes.OPERACION_UPDATE);
        privUpdate = Utils.tienePrivilegio(lstp, priv);
    }

    private String calculaID(){
        String uuid = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return uuid.substring((uuid.length()-4), uuid.length());
    }

    public List<Hub> getLista_hubs() {
        return lista_hubs;
    }

    public void setLista_hubs(List<Hub> lista_hubs) {
        this.lista_hubs = lista_hubs;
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

    public List<Center> getListcenter() {
        return listcenter;
    }

    public void setListcenter(List<Center> listcenter) {
        this.listcenter = listcenter;
    }

    public List<_3PL> getList_3pl() {
        return list_3pl;
    }

    public void setList_3pl(List<_3PL> list_3pl) {
        this.list_3pl = list_3pl;
    }

    public HubCentro3PL getHubCentro3PL() {
        return hubCentro3PL;
    }

    public void setHubCentro3PL(HubCentro3PL hubCentro3PL) {
        this.hubCentro3PL = hubCentro3PL;
    }

    public Hub getHub() {
        return hub;
    }

    public void setHub(Hub hub) {
        this.hub = hub;
    }

    public List<HubCentro3PL> getLista_hubCentro3PL() {
        return lista_hubCentro3PL;
    }

    public void setLista_hubCentro3PL(List<HubCentro3PL> lista_hubCentro3PL) {
        this.lista_hubCentro3PL = lista_hubCentro3PL;
    }

    public boolean isBt_mostrar() {
        return bt_mostrar;
    }

    public void setBt_mostrar(boolean bt_mostrar) {
        this.bt_mostrar = bt_mostrar;
    }

    public String getStrIdCompuesto() {
        return strIdCompuesto;
    }

    public void setStrIdCompuesto(String strIdCompuesto) {
        this.strIdCompuesto = strIdCompuesto;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public List<HubCentro3PL> getListaHubCentro() {
        return listaHubCentro;
    }

    public void setListaHubCentro(List<HubCentro3PL> listaHubCentro) {
        this.listaHubCentro = listaHubCentro;
    }

}
