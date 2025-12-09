package com.liverpool.fourpl.interceptor;

import java.text.SimpleDateFormat;
import java.util.Date;

import javax.servlet.http.HttpServletRequest;

import org.apache.struts2.dispatcher.RequestMap;
import org.apache.struts2.dispatcher.mapper.ActionMapping;

import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;

public class ActionInterceptor extends AbstractInterceptor {

    /**
     * 
     */
    private static final long serialVersionUID = -8210827532878196178L;

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        /* let us do some pre-processing */
        Date ini = new Date(); 
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-dd-MM hh:mm:ss.SSS");
        ActionContext ac = invocation.getInvocationContext();
        HttpServletRequest request = (HttpServletRequest)ac.get("com.opensymphony.xwork2.dispatcher.HttpServletRequest");
        ActionMapping am = (ActionMapping) ((RequestMap)ac.get("request")).get("struts.actionMapping");
        /* let us call action or next interceptor */
        String result = invocation.invoke();
        
        String sessionId = "NA";
        if(request.getSession(false) != null) {
            sessionId = request.getSession(false).getId();
        }

        /* let us do some post-processing */
        Date end = new Date();
        System.out.println(sessionId + " - " + am.getNamespace()+"/" + am.getName() + " start at "+ sdf.format(ini) + " <-> takes " + ((end.getTime() - ini.getTime())) + " millis \n");

        return result;
    }

}
