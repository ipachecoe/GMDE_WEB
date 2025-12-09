package com.liverpool.fourpl.mkp.action;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.action.BaseAction;
import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.Filter;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.dao.UtilDao;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.mkp.service.ConfService;

public class ConfAction extends BaseAction {

    /**
     * 
     */
    private static final long serialVersionUID = 4056060674531098686L;
    
    @Autowired
    private ConfService confService;
    
    @Autowired
    private UtilDao utilDao;
    
    private String jsonTableFilter;
    
    private CP cpSelected;
    
    private File file;
    private List<String> erroresFile;
    
    /**
     * Changes from web view
     */
    private Map<String, Map<String, String>> changes;
    
    /**
     * Initialize web view
     * 
     * @return
     */
    public String initCP() {
        clearFieldErrors();
        if (!isValidSession()) {
            return "login";
        }

        loadCPs();
        
        setCurrentJspPage("/mkp/config/jsp/cp-list.jsp");

        return "inicio";
    }
    
    public String loadCPs() {
        if (!isValidSession()) {
            return "login";
        }
        
        Filter tableFilter = null;

        try {
            tableFilter = JsonHelper.fromJson(jsonTableFilter, Filter.class);
        }catch(Exception e) {}

        if(tableFilter == null) {
            tableFilter = new Filter();
            tableFilter.setRecords(5);
        }

        String token = getStrToken();
        List<CP> lstCPs = confService.getCPs(token, tableFilter);
        
        if (lstCPs == null || lstCPs.isEmpty()) {
            lstCPs = new ArrayList<CP>();
            addFieldError("WARN", "No se encontraron codigos postales");
        }
        
        httpServletRequest.getSession(false).setAttribute("LST_CP", lstCPs);
        return "inicio";
    }
    
    public String redirectCPEdit() {
        if (!isValidSession()) {
            return "login";
        }
        
        if (changes == null || changes.isEmpty() || changes.get("edit") == null || StringUtils.isEmpty(changes.get("edit").get("cpID"))) {
            addFieldError("WARN", "No se selecciono in CP");
            return "inicio";
        }
        
        String cpID = changes.get("edit").get("cpID");
        
        List<?> cps = (List<?>) httpServletRequest.getSession(false).getAttribute("LST_CP");
        
        Optional<?> opCp = cps.stream().filter(cp -> ((CP)cp).getCpID().equals(cpID)).findFirst();
        
        if(opCp.isPresent()) {
            this.setCpSelected((CP)opCp.get());
        }
        
        loadCatalogs();
        setCurrentJspPage("/mkp/config/jsp/cp-item.jsp");
        return "inicio";
    }
    
    public String redirectCPList() {
        if (!isValidSession()) {
            return "login";
        }
        
        loadCatalogs();
        setCurrentJspPage("/mkp/config/jsp/cp-list.jsp");
        return "inicio";
    }
    
    public String redirectCPCrete() {
        if (!isValidSession()) {
            return "login";
        }

        this.setCpSelected(new CP());
        
        loadCatalogs();
        setCurrentJspPage("/mkp/config/jsp/cp-item.jsp");
        return "inicio";
    }
    
    public String saveChange() {
        if (!isValidSession()) {
            return "login";
        }
        
        if (cpSelected == null) {
            addFieldError("WARN", "No se selecciono in CP");
            return "inicio";
        }
        
        if (StringUtils.isEmpty(cpSelected.getCpID())) {
            addFieldError("WARN", "Codigo postal invalido");
            return "inicio";
        }
        
        if (StringUtils.isEmpty(cpSelected.getCpEstado())) {
            addFieldError("WARN", "Se requiere seleccionar un estado");
            return "inicio";
        }
        
        if (StringUtils.isEmpty(cpSelected.getCpPais())) {
            addFieldError("WARN", "Se requiere seleccionar un pais");
            return "inicio";
        }
        boolean isOK = false;
        if (changes == null || changes.isEmpty() || changes.get("edit") == null || StringUtils.isEmpty(changes.get("edit").get("cpID"))) {
            isOK = confService.createCP(getStrToken(), cpSelected);
        }else {
            isOK = confService.updateCP(getStrToken(), cpSelected);
        }
        
        loadCPs();
        if(isOK) {
            addFieldError("OK", "Cambios guardados");
        }else {
            addFieldError("ERR", "Error guardando cambios, contacte a su administrador");
        }
        setCurrentJspPage("/mkp/config/jsp/cp-list.jsp");
        return "inicio";
    }
    
    public String saveCPFile() {

        clearFieldErrors();
        if(!isValidSession()) {
            return "login";
        }

        if(file == null) {
            addFieldError("errors", "Por favor seleccione un archivo");
            loadCPs();
            return "inicio";
        }

        try {
            ByteArrayResource fileAsResource = new ByteArrayResource(Files.readAllBytes(file.toPath())){
                @Override
                public String getFilename(){
                    return file.getName();
                }
            };  
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileAsResource);

            ResponseJSon responsecP = confService.requesMultipartCP(body, getSession().getUsuarioId(), getStrToken());
            if (StringUtils.equals(responsecP.getCode(), "OK")) {
                Map<?,?> results = (Map<?, ?>) responsecP.getData();
                Map<?, ?> errores = (Map<?, ?>) results.get("badLines");
                
                erroresFile = new ArrayList<String>();
                errores.entrySet().forEach(obj -> erroresFile.add(String.valueOf(obj)));
                
                addFieldError("OK", responsecP.getMessage()+ ", errores: " + errores.size());
            } else {
                addFieldError("ERR", responsecP.getMessage());
            }

        } catch (IOException e) {
            addFieldError("ERR", "Error cargando lista de codigos postales: " + ExceptionUtils.getRootCauseMessage(e));
        }

        loadCPs();

        return "inicio";
    }
    
    public String deleteCP() {
        
        if (changes == null || changes.isEmpty() || changes.get("delete") == null || StringUtils.isEmpty(changes.get("delete").get("cpID"))) {
            addFieldError("WARN", "No se selecciono in CP");
            return "inicio";
        }
        
        String cpID = changes.get("delete").get("cpID");
        
        CP cp = new CP();
        cp.setCpID(cpID);
        
        confService.deleteCP(getStrToken(), cp);
        
        loadCPs();
        addFieldError("OK", "Codigo postal borrado");
        setCurrentJspPage("/mkp/config/jsp/cp-list.jsp");
        return "inicio";
        
    }
    
    /**
     * ======================== Reusable methods ==========================
     */
    
    
    private void loadCatalogs() {
        List<Map<String, String>> lstEstados = utilDao.obtenerMKPEstados();
        lstEstados.sort( new Comparator<Map<String, String>>() {
            @Override
            public int compare(Map<String, String> o1, Map<String, String> o2) {
                return o1.get("nombre").compareTo(o2.get("nombre"));
            }
        });;
        httpServletRequest.getSession(false).setAttribute("LST_ESTADOS", lstEstados);
        
        List<Map<String, String>> lstPaises = utilDao.obtenerMKPPaises();
        lstPaises.sort( new Comparator<Map<String, String>>() {
            @Override
            public int compare(Map<String, String> o1, Map<String, String> o2) {
                return o1.get("nombre").compareTo(o2.get("nombre"));
            }
        });;
        httpServletRequest.getSession(false).setAttribute("LST_PAISES", lstPaises);
    }
    
    /**
     * ======================== Getters & Setters==========================
     */

    public String getJsonTableFilter() {
        return jsonTableFilter;
    }

    public void setJsonTableFilter(String jsonTableFilter) {
        this.jsonTableFilter = jsonTableFilter;
    }

    public Map<String, Map<String, String>> getChanges() {
        return changes;
    }

    public void setChanges(String changes) {
        try {
            TypeToken<Map<String, Map<String, String>>> changesType = new TypeToken<Map<String, Map<String, String>>>() {
            };
            this.changes = JsonHelper.fromJson(changes, changesType.getType());
        } catch (Exception e) {
            this.changes = new HashMap<>();
            System.out.println("Error leyendo cambios : " + ExceptionUtils.getRootCauseMessage(e));
        }
    }

    public CP getCpSelected() {
        return cpSelected;
    }

    public void setCpSelected(CP cpSelected) {
        this.cpSelected = cpSelected;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public List<String> getErroresFile() {
        return erroresFile;
    }

    public void setErroresFile(List<String> erroresFile) {
        this.erroresFile = erroresFile;
    }
    

}
