package com.liverpool.fourpl.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class LogCargaCap {
    private List<String> lstInfoLog;
    private List<String> lstErrLog;
    
    private Integer numSuccess;
    private Integer numErrors;
    
    public LogCargaCap() {
        this.lstInfoLog = new ArrayList<>();
        this.lstErrLog = new ArrayList<>();
        this.numSuccess = 0;
        this.numErrors = 0;
    }
    
    public void ok(String strMessage, Object... params) {
        this.lstInfoLog.add(formatMessage(strMessage, params));
    }
    
    public void err(String strMessage, Object... params) {
        this.lstErrLog.add(formatMessage(strMessage, params));
    }
    
    public void plusErr() {
        this.numErrors++;
    }
    
    public void plusSuccess() {
        this.numSuccess++;
    }
    
    private String formatMessage(String strMessage, Object... params) {
        ObjectMapper om = new ObjectMapper();
        TypeReference<HashMap<String,Object>> typeRef = new TypeReference<HashMap<String,Object>>() {};
        Map<String, Object> mapCap = new HashMap<>();
        for(int idxParam = 0; idxParam < params.length; idxParam++) {
            mapCap.putAll(om.convertValue(params[idxParam], typeRef));
        }
        mapCap.entrySet().stream().forEach((entry) -> {
            if(entry.getValue() == null || String.valueOf(entry.getValue()).isEmpty()) {
                entry.setValue("-");
            }
        });
        StrSubstitutor sub = new StrSubstitutor(mapCap);
        return sub.replace(strMessage);
    }
    
    public String printLog() {
        StringBuilder sb = new StringBuilder();
        sb.append("<span class='reportLogOKHeader'>");
        sb.append("****************************************************************************************************\n");
        sb.append(StringUtils.center(" EXITOS "+numSuccess+" ", 100, "*")).append("\n");
        sb.append("****************************************************************************************************\n");
        sb.append("</span>");
        for(String infoLog : lstInfoLog) {
            sb.append(infoLog).append("\n");
        }
        sb.append("\n\n\n");
        sb.append("<span class='reportLogErrHeader'>");
        sb.append("****************************************************************************************************\n");
        sb.append(StringUtils.center(" ERRORES "+numErrors+" ", 100,"*")).append("\n");
        sb.append("****************************************************************************************************\n");
        sb.append("</span>");
        for(String errLog : lstErrLog) {
            sb.append(errLog).append("\n");
        }
        return sb.toString();
    }
}
