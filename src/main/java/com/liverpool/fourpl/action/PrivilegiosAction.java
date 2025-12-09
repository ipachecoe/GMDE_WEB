package com.liverpool.fourpl.action;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Funciones;
import com.liverpool.fourpl.beans.Perfil;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.service.PerfilService;
import com.liverpool.fourpl.service.PrivilegiosService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.UtilLiv;

public class PrivilegiosAction extends BaseAction{

    /**
     * 
     */
    private static final long serialVersionUID = -1747525153435735197L;

    private List<Perfil> listPerfil;
    private Map<String, List<Funciones>> funciones;
    private String strPerfilId;
    private String jsonPrivilegiosModificados;
    private List<Privilegios> privilegios;

    private Boolean isPerfilMaster;

    @Autowired
    PerfilService perfilService;

    @Autowired
    PrivilegiosService privilegiosService;

    public String initPrivilegios() {
        String res = "privilegios";

        String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

        clearFieldErrors();
        if(!isValidSession()) {
            return "login";
        }

        listPerfil = perfilService.getPerfilAll(
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PERFIL)
//                "http://localhost:8007"
                + Constantes.ENDPOINT_PERFIL 
                + "/getAll"
                , token);

        List<Funciones> lstFun = privilegiosService.getFunciones(
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PRIV)
//                "http://localhost:8006"
                +Constantes.ENDPOINT_PRIV 
                + "/getFunciones"
                , token);

        Usuario usuario = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

        listPerfil = listPerfil.stream().filter(p -> {
            return usuario.getIsMaster() || usuario.getPerfilEmpresa().equals(p.getEmpresa());
        }).collect(Collectors.toList());

        funciones = new LinkedHashMap<String, List<Funciones>>();
        lstFun.forEach(f -> {
            String modulo = f.getFuncionModuloDesc(); 
            if(!funciones.containsKey(modulo)) {
                funciones.put(modulo, new ArrayList<Funciones>());
            }
            funciones.get(modulo).add(f);
        });

        httpServletRequest.getSession().setAttribute("SESION_LISTA_PERFIL",listPerfil);
        httpServletRequest.getSession().setAttribute("SESION_FUNCIONES",funciones);
        return res;
    }

    public String selectPrivilegio() {
        String res = "privilegios";
        clearFieldErrors();

        if(!isValidSession()) {
            return "login";
        }

        getPrivilegiosByPerfilId();

        return res;
    }

    public String savePrivilegios() {
        String res = "privilegios";
        clearFieldErrors();

        if(!isValidSession()) {
            return "login";
        }

        if(strPerfilId == null || (strPerfilId != null && strPerfilId.isEmpty()) ) {
            getPrivilegiosByPerfilId();
            addFieldError("msg_error", "Campo Perfil Obligatorio");
            return res;
        }

        String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        Usuario usuario = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
        

        List<?> lstPerfiles = (List<?>) httpServletRequest.getSession().getAttribute("SESION_LISTA_PERFIL");
        Optional<?> perfilSelected = (Optional<?>)lstPerfiles.stream().filter(p -> ((Perfil)p).getPerfilId().equals(strPerfilId)).findFirst();

        if(usuario.getIsMaster() && perfilSelected.isPresent() && isPerfilMaster != ((Perfil)perfilSelected.get()).getIsMaster()) {
            Perfil p = UtilLiv.cloneObject((Perfil)perfilSelected.get(), Perfil.class);
            p.setIsMaster(isPerfilMaster);
            if(privilegiosService.updatePerfil(p, 
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PERFIL)
//                    "http://localhost:8007"
                    +Constantes.ENDPOINT_PERFIL
                    +"/update", token)  < 1) {
                addFieldError("msg_error", "Error al actualizar el perfil "+p.getPerfilNombre()+"\n");
            }else {
                ((Perfil)perfilSelected.get()).setIsMaster(isPerfilMaster);
                addFieldError("msg_success", "Perfil actualizado \n");
            }
        }

        Type type = new TypeToken<Map<String, String>>() {}.getType();
        Map<String, String> privilegiosModificados = JsonHelper.fromJson(jsonPrivilegiosModificados, type);

        if(Objects.isNull(privilegiosModificados) || privilegiosModificados.isEmpty()) {
            getPrivilegiosByPerfilId();
            addFieldError("msg_success", "No se ha modificado ningun privilegio");
            return res;
        }
        
        StringBuffer sbError = new StringBuffer();

        for(Entry<String, String> privilegio : privilegiosModificados.entrySet()) {
            Privilegios privilegios = null;
            String[] modFun = privilegio.getKey().split("-_-");
            privilegios = new Privilegios();
            privilegios.setPerfilId(strPerfilId);
            privilegios.setFuncionModulo(modFun[0]);
            privilegios.setFuncionOper(modFun[1]);
            if("true".equalsIgnoreCase(privilegio.getValue())) {
                if(privilegiosService.addPrivilegio(privilegios, 
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PRIV)+
//                        "http://localhost:8006" +
                        Constantes.ENDPOINT_PRIV + "/add", token) < 1) {
                    sbError.append("Error al agregar privilegios "+modFun[0]+"\n");
                }
            }else {
                if(privilegiosService.deletePrivilegio(privilegios, 
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PRIV)+
//                        "http://localhost:8006"+
                        Constantes.ENDPOINT_PRIV + "/delete", token) < 1) {
                    sbError.append("Error al remover privilegios "+modFun[0]+"\n");
                }
            }
        }

        getPrivilegiosByPerfilId();
        if(sbError.length() > 0) {
            addFieldError("msg_error", sbError.toString());
        }else {
            addFieldError("msg_success", "Privilegios actualizados correctamente");
        }
        return res;
    }

    @SuppressWarnings("unchecked")
    private void getPrivilegiosByPerfilId() {
        listPerfil = (List<Perfil>) httpServletRequest.getSession().getAttribute("SESION_LISTA_PERFIL");
        Optional<Perfil> perfilSelected = listPerfil.stream().filter(p -> p.getPerfilId().equals(strPerfilId)).findFirst();
        if(perfilSelected.isPresent()) {
            isPerfilMaster = perfilSelected.get().getIsMaster();
        }

        String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

        funciones = (Map<String, List<Funciones>>) httpServletRequest.getSession().getAttribute("SESION_FUNCIONES");
        funciones.forEach((k, v) ->v.forEach(f -> f.setOnOff(false)));

        List<Privilegios> listPriv = privilegiosService.getPrivByPerfilId(strPerfilId, 
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PRIV)
//                "http://localhost:8006"
                + Constantes.ENDPOINT_PRIV 
                + "/get", token);

        for(Privilegios privilegios : listPriv) {

            String modulo = privilegios.getFuncionModuloDesc();
            List<Funciones> modFunciones = funciones.get(modulo);

            if(modFunciones == null) {
                continue;
            }

            for(Funciones f : modFunciones){
                if(f.getFuncionOper().equals(privilegios.getFuncionOper())
                        && f.getFuncionModulo().equals(privilegios.getFuncionModulo())) {
                    f.setOnOff(true);
                    break;
                }
            }
        }
    }

    public String getStrPerfilId() {
        return strPerfilId;
    }

    public void setStrPerfilId(String strPerfilId) {
        this.strPerfilId = strPerfilId;
    }

    public String getPerfilId() {
        return strPerfilId;
    }

    public void setPerfilId(String strPerfilId) {
        this.strPerfilId = strPerfilId;
    }   

    public List<Perfil> getListPerfil() {
        return listPerfil;
    }

    public void setListPerfil(List<Perfil> listPerfil) {
        this.listPerfil = listPerfil;
    }

    public Boolean getIsPerfilMaster() {
        return isPerfilMaster;
    }

    public void setIsPerfilMaster(Boolean isPerfilMaster) {
        this.isPerfilMaster = isPerfilMaster;
    }

    public List<Privilegios> getPrivilegios() {
        return privilegios;
    }

    public void setPrivilegios(List<Privilegios> privilegios) {
        this.privilegios = privilegios;
    }

    public Map<String, List<Funciones>> getFunciones() {
        return funciones;
    }

    public void setFunciones(Map<String, List<Funciones>> funciones) {
        this.funciones = funciones;
    }

    public String getJsonPrivilegiosModificados() {
        return jsonPrivilegiosModificados;
    }

    public void setJsonPrivilegiosModificados(String jsonPrivilegiosModificados) {
        this.jsonPrivilegiosModificados = jsonPrivilegiosModificados;
    }
}
