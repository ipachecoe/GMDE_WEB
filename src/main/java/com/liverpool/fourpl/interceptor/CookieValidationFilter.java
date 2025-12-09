package com.liverpool.fourpl.interceptor;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.interceptor.ServletRequestAware;

import com.liverpool.fourpl.util.Utils;

public class CookieValidationFilter implements Filter, ServletRequestAware {
    
    protected HttpServletRequest httpServletRequest;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Inicialización del filtro, si es necesario.
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String sessionid = httpRequest.getSession(false) == null ? "--" : httpRequest.getSession(false).getId();

        // Comprobar si existe la cabecera "Set-Cookie"
        if (httpResponse.containsHeader("SET-COOKIE") && httpRequest.getSession(false) != null) {
            sessionid = httpRequest.getSession(false).getId();
            httpResponse.setHeader("SET-COOKIE", "JSESSIONID=" + sessionid + ";Path=/<whatever>; Secure; HttpOnly");
        }

        String actionName = httpRequest.getRequestURL().toString();
        System.out.println(sessionid + " - Action Executed : " + actionName);
        Enumeration<String> params = httpRequest.getParameterNames();
        Map<String, String> mParams = new HashMap<>(); 

        while (params.hasMoreElements()) {
            String paramName = params.nextElement();
            String value = httpRequest.getParameter(paramName);
            String limpia = Utils.limpia(value);
            mParams.put(paramName, value);

            // Para contraguía, no se valida la palabra "select"
            if (value.toUpperCase().contains("SELECT") && actionName.contains("guia-")) {
                System.out.println( sessionid + " - DETECTADO: " + value);
            } else {
                if (!limpia.equals(value)) {
                    System.out.println(">>>>> ELIMINA SESIÓN POR ATAQUE DETECTADO [" + sessionid + "]");
                    httpRequest.getSession().invalidate();
                }
            }   
        }
        
//        System.out.println(sessionid + " - Params: " + JsonHelper.toJson(mParams));
//        
//        System.out.println("<<<<< CookieValidation END [" + sessionid + "]\n");

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Limpieza o liberación de recursos, si es necesario.
    }

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.httpServletRequest = request;
    }

}
