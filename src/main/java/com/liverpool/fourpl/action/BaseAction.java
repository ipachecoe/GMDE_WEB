package com.liverpool.fourpl.action;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.utils.URIBuilder;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.Menu;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.UserService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;
import com.liverpool.fourpl.util.MenuModels.MenuItem;
import com.liverpool.fourpl.util.MenuModels.SubmenuItem;
import com.liverpool.fourpl.varios.Zona;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

public class BaseAction extends ActionSupport implements 
	// ApplicationAware, 
	ServletRequestAware, 
	ServletResponseAware {

	private static final long serialVersionUID = 1804416269814542285L;
	protected HttpServletRequest httpServletRequest;
	protected HttpServletResponse httpServletResponse;
	protected Map<String, Object> application;
	@SuppressWarnings("unused")
	private String strToken;
	private String strEndPoint;
	private String defaulPassword;
	
	private String currentJspPage;
	private String actionName;
	private List<String> navigation;
	private String strNavigation;
	private String addNavigation;

	@Autowired
	UtilService utilService;
	@Autowired
	UserService userService ;
	@Autowired
	CentrosService centrosService;
	@Autowired
	_3PLService _3plService;

	@Override
	public void setServletRequest(HttpServletRequest hsreq) {
		this.httpServletRequest = hsreq;
	}

	@Override
	public void setServletResponse(HttpServletResponse hsres) {
		this.httpServletResponse = hsres;
	}
	
	public String getStrToken() {
	    if(httpServletRequest.getSession(false) == null ) {
	        return "";
	    }
		return (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
	}

	public void setStrToken(String strToken) {
		this.strToken = strToken;
	}
	
	public String getSessionCurr() {
		return "SessionId: " + httpServletRequest.getSession(false).getId() + ",Usuario: " + getSession().toString();
	}

	public HttpServletResponse getResponse() {
		return ServletActionContext.getResponse();
	}

	public HttpServletRequest getRequest() {
		return ServletActionContext.getRequest();
	}

	public WebApplicationContext getContext() {
		return WebApplicationContextUtils.getWebApplicationContext(httpServletRequest.getSession(false).getServletContext());
	}

	public String getStrEndPoint(String endPointClave) {
		Map<String, String> mapParam = utilService.getParametros();
		strEndPoint = mapParam.get(endPointClave);
		return strEndPoint;
	}
	public String getStrPassword() {
		if(defaulPassword == null || defaulPassword.isEmpty()){
			Map<String, String> mapParam = utilService.getParametros();
			defaulPassword = mapParam.get(Constantes.PARAMETER_DEFAULTPASSWORD);
			
		}
		return defaulPassword;
	}
	public String getStrParam(String claveParam) {
        Map<String, String> mapParam = utilService.getParametros();
        defaulPassword = mapParam.get(claveParam);
        return defaulPassword;
    }

	public void setStrEndPoint(String strEndPoint) {
		this.strEndPoint = strEndPoint;
	}

	protected boolean isValidSession() {
		if(httpServletRequest.getSession(false) == null){
			addFieldError("errors", "Sesi\u00f3n expirada");
			return false;
		}
		
		String authToken = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
		if (authToken == null || authToken.isEmpty()) {
			return false;
		}

		String token = authToken.substring(7);
		
		Map<String, String> mapParam = utilService.getParametros();
		String strSecretKey = mapParam.get("CLAVE.SECRETA");
		try {
			@SuppressWarnings("unused")
			Claims claims = Jwts.parser().setSigningKey(strSecretKey).parseClaimsJws(token).getBody();
		Calendar calExp = Calendar.getInstance();
		Calendar calCur = Calendar.getInstance();
		String strTimeAct = claims.get("exp")+"000";
		calExp.setTimeInMillis(Long.parseLong(strTimeAct));
		calExp.add(Calendar.MINUTE, -2);
		
		if(calExp.compareTo(calCur) < 0 ) {
			Usuario usuario = new Usuario();
			usuario.setUsuarioId((String)claims.get("sub"));
			usuario.setUsuarioPassword((String)claims.get("password"));
			ResponseJSon responseJson = userService.requestLogin(usuario, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_AUTH + "/login");
			if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				usuario = (Usuario) Utils.castJsonToObject(responseJson.getData(), Usuario.class);
				setSession(usuario, responseJson.getToken(),(String)claims.get("password"));
			}
		}
		}catch( io.jsonwebtoken.ExpiredJwtException ex) {
			Usuario usuario = new Usuario();
			usuario.setUsuarioId((String)httpServletRequest.getSession(false).getAttribute("SESION_USUARIOID"));
			usuario.setUsuarioPassword((String)httpServletRequest.getSession(false).getAttribute("SESION_PASS"));
			ResponseJSon responseJson = userService.requestLogin(usuario, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU)+Constantes.ENDPOINT_AUTH + "/login");
			if(responseJson.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				usuario = (Usuario) Utils.castJsonToObject(responseJson.getData(), Usuario.class);
				setSession(usuario, responseJson.getToken(),(String)httpServletRequest.getSession(false).getAttribute("SESION_PASS"));
			}
		}
			return true;
	}
	
	protected boolean isValidSessionInit() {
		
		if(httpServletRequest.getSession(false) == null){
			return false;
		}
		String authToken = (String) httpServletRequest.getSession(false).getAttribute("SESION_TOKEN");
		if (authToken == null || authToken.isEmpty()) {
			return false;
		}

		return true;
	}

	protected void killSession() {
		try {
			//httpServletRequest.getSession().invalidate();
		    HttpSession hs =  httpServletRequest.getSession(false);
		    if(hs == null) {
		        return ;
		    }
			Usuario usu = (Usuario) hs.getAttribute("SESION_USUARIO");
			if (usu != null && !usu.getUsuarioId().isEmpty()) {
				httpServletRequest.getSession(false).removeAttribute("SESION_USUARIO");
				httpServletRequest.getSession(false).removeAttribute("SESION_TOKEN");
				httpServletRequest.getSession(false).removeAttribute("SESION_PERFIL");
				httpServletRequest.getSession(false).removeAttribute("SESION_MENU");
				httpServletRequest.getSession(false).removeAttribute("SESION_PRIVILEGIOS");
				httpServletRequest.getSession(false).removeAttribute("SESION_PERFILID");
				httpServletRequest.getSession(false).removeAttribute("SESION_TRACKING_URL");
			}
			httpServletRequest.getSession().invalidate();
		}catch(Exception e) {
			e.printStackTrace();
		}
	}

	protected void setSession(Usuario usuario, String token, String password) {
		httpServletRequest.getSession(true);
		httpServletRequest.getSession(false).setAttribute("SESION_USUARIO", usuario);
		httpServletRequest.getSession(false).setAttribute("SESION_USUARIOID", usuario.getUsuarioId());
		httpServletRequest.getSession(false).setAttribute("SESION_TRACKING_URL", getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING );
		httpServletRequest.getSession(false).setAttribute("SESION_PASS", password);
		httpServletRequest.getSession(false).setAttribute("SESION_TOKEN", token);
		httpServletRequest.getSession(false).setAttribute("SESION_PERFIL", utilService.getTextPerfil(usuario.getPerfilId()));
		httpServletRequest.getSession(false).setAttribute("SESION_PERFILID", usuario.getPerfilId());
		ResponseJSon responseJSon = utilService.getPrivilegios(usuario.getPerfilId(), 
		        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PRIV)+
//		        "http://localhost:8006" +
		        Constantes.ENDPOINT_PRIV + "/get",token);
		if (responseJSon.getCode().compareTo("OK") == 0 && responseJSon.getData() != null) {
			Gson gson = new Gson();
			String jsonStr = new String();
			ObjectMapper Obj = new ObjectMapper();
			List<Privilegios> listPriv = new ArrayList<Privilegios>();
			try {
				jsonStr = Obj.writeValueAsString(responseJSon.getData());
				Type listType = new TypeToken<ArrayList<Privilegios>>() {
				}.getType();
				listPriv = gson.fromJson(jsonStr, listType);
				httpServletRequest.getSession(false).setAttribute("SESION_PRIVILEGIOS", listPriv);
				this.loadMenu(listPriv);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

	}
	
	protected void setSessionDataForMKP(Usuario usuario, String token) {
        httpServletRequest.getSession(true);
        httpServletRequest.getSession(false).setAttribute("SESION_USUARIO", usuario);
        httpServletRequest.getSession(false).setAttribute("SESION_USUARIOID", usuario.getUsuarioId());
        httpServletRequest.getSession(false).setAttribute("SESION_TOKEN", token);
        httpServletRequest.getSession(false).setAttribute("SESION_PERFIL", utilService.getTextPerfil(usuario.getPerfilId()));
        httpServletRequest.getSession(false).setAttribute("SESION_PERFILID", usuario.getPerfilId());
        
//      httpServletRequest.getSession(false).setAttribute("SESION_PASS", password);
        ResponseJSon responseJSon = utilService.getPrivilegios(usuario.getPerfilId(), 
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PRIV)+
//              "http://localhost:8006" +
                Constantes.ENDPOINT_PRIV + "/get",token);
        if (responseJSon.getCode().compareTo("OK") == 0 && responseJSon.getData() != null) {
            List<Privilegios> listPriv = new ArrayList<Privilegios>();
            Type listType = new TypeToken<ArrayList<Privilegios>>() {}.getType();
            listPriv = JsonHelper.fromJson(JsonHelper.toJson(responseJSon.getData()), listType);
            httpServletRequest.getSession(false).setAttribute("SESION_PRIVILEGIOS", listPriv);
            this.loadMkpMenu(usuario.getPerfilId());
        }
    }

	protected Usuario getSession() {
	    
	    if(httpServletRequest.getSession(false) == null ) {
	        return null;
	    }
	    
		Usuario usu = (Usuario) httpServletRequest.getSession(false).getAttribute("SESION_USUARIO");
		if (usu != null && !usu.getUsuarioId().isEmpty()) {
			return usu;
		} else {
			return null;
		}
	}
	
	@SuppressWarnings("unchecked")
    public Boolean hasPrivilege(String moduleName, String functionName) {
        List<Privilegios> listPriv = (List<Privilegios>) httpServletRequest.getSession().getAttribute("SESION_PRIVILEGIOS");
        Optional<Privilegios> opPriv = listPriv.stream().filter(p -> moduleName.equals(p.getFuncionModulo()) && functionName.equals(p.getFuncionOper())).findFirst();
        return opPriv.isPresent();
    }

    public Boolean isAdmin() {
        Usuario usu = (Usuario) httpServletRequest.getSession(false).getAttribute("SESION_USUARIO");
        String perfil = usu.getPerfilId();
        if (usu != null && !usu.getUsuarioId().isEmpty()) {
            return usu.getIsMaster() ||"01".equals(perfil);
        }
        return false;
    }
    
    public Boolean isMaster() {
        Usuario usu = (Usuario) httpServletRequest.getSession(false).getAttribute("SESION_USUARIO");
        if (usu != null && !usu.getUsuarioId().isEmpty()) {
            return usu.getIsMaster();
        }
        return false;
    }

	protected void loadMenu(List<Privilegios> listPriv) {
		httpServletRequest.getSession(false).setAttribute("SESION_MENU", null);
		httpServletRequest.getSession(false).setAttribute("SESION_NEW_MENU", null);
		StringBuffer sbMenu = new StringBuffer();
		StringBuffer sbTitle = new StringBuffer();
		StringBuffer sbSubMenu = new StringBuffer();
		
		List<MenuItem> menuAll = new ArrayList<>();
		
		//Alertas
		sbTitle.append("<a href=\""+httpServletRequest.getContextPath()+"/Alertas/alertas-initAlertas.action\" onclick=\"showLoader();\"><li>Alertas</li></a>");
		MenuItem alertas = new MenuItem("Alertas", httpServletRequest.getContextPath() + "/Alertas/alertas-initAlertas.action");
		menuAll.add(alertas);
		
		sbMenu.append(sbTitle);
		sbTitle = new StringBuffer();
		sbSubMenu = new StringBuffer();
		
		// Indicadores
		sbTitle.append("<a href=\"#\">Indicadores</a>");
		MenuItem indicadores = new MenuItem("Indicadores", "#");
		List<SubmenuItem> indicadoresItems = new ArrayList<>();
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Cantidades") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Indicadores/indicador-initCantidades.action\" onclick=\"showLoader();\"><li>Cantidades</li></a>");
		
			// indicadoresItems.add(new SubmenuItem("Cantidades", httpServletRequest.getContextPath() + "/Indicadores/indicador-initCantidades.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Costos") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Indicadores/indicador-initCostos.action\" onclick=\"showLoader();\"><li>Costos</li></a>");
		
			// indicadoresItems.add(new SubmenuItem("Costos", httpServletRequest.getContextPath() + "/Indicadores/indicador-initCostos.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Tiempos") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Indicadores/indicador-initTiempos.action\" onclick=\"showLoader();\"><li>Tiempos</li></a>");
		
			// indicadoresItems.add(new SubmenuItem("Tiempos", httpServletRequest.getContextPath() + "/Indicadores/indicador-initTiempos.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Eficiencia") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Indicadores/indicador-initEficiencia.action\" onclick=\"showLoader();\"><li>Eficiencia</li></a>");
		
			// indicadoresItems.add(new SubmenuItem("Eficiencia", httpServletRequest.getContextPath() + "/Indicadores/indicador-initEficiencia.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Reportes") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Indicadores/report-initReport.action\" onclick=\"showLoader();\"><li>Reportes 4PL</li></a>");
		
			indicadoresItems.add(new SubmenuItem("Reportes 4PL", httpServletRequest.getContextPath() + "/Indicadores/report-initReport.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("ReportesKPI") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Indicadores/indicadorKPI-initReporteKPI.action\" onclick=\"showLoader();\"><li>Costos 2</li></a>");
		
			// indicadoresItems.add(new SubmenuItem("Costos 2", httpServletRequest.getContextPath() + "/Indicadores/indicadorKPI-initReporteKPI.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("ReportesCenProx") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Indicadores/report-initReportCenProx.action\" onclick=\"showLoader();\"><li>Reporte CenProx</li></a>");
		
			indicadoresItems.add(new SubmenuItem("Reporte CenProx", httpServletRequest.getContextPath()+"/Indicadores/report-initReportCenProx.action"));
		}
		sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/KPIs/kpis-initKPIs.action\" onclick=\"showLoader();\"><li>KPIs</li></a>");
		
		indicadoresItems.add(new SubmenuItem("KPIs", httpServletRequest.getContextPath() + "/KPIs/kpis-initKPIs.action"));
		
		if(sbSubMenu.length() > 0) {
			sbMenu.append(sbTitle);
			sbMenu.append(sbSubMenu);
			
			indicadores.setSubmenuCont(indicadoresItems);
			menuAll.add(indicadores);
		}        
        // Guias inteligentes
        if(listPriv.stream().anyMatch(priv -> StringUtils.equals(priv.getPerfilId(), "30"))){
            sbTitle = new StringBuffer();
            sbSubMenu = new StringBuffer();
            sbTitle.append("<a href=\"#\" >Gu&iacute;as inteligentes</a>");
            MenuItem guiasInt = new MenuItem("Gu&iacute;as inteligentes", "#");
    		List<SubmenuItem> guiasIntItems = new ArrayList<>();
    		
            try {
                URI uri = new URIBuilder(httpServletRequest.getContextPath()+"/mkp/GI/gi-initNivServ.action")
                        .addParameter("currentJspPage", "/mkp/gi/jsp/nivel-de-servicio.jsp")
                        .addParameter("actionName", "gi-initNivServ.action")
                        .addParameter("strNavigation", "Guias Inteligentes&-&Nivel De Servicio")
                        .build();
                
                sbSubMenu.append("<a href=\""+uri.toString()+"\" onclick=\"showLoader();\"><li>Nivel De Servicio</li></a>");
                guiasIntItems.add(new SubmenuItem("Nivel De Servicio", uri.toString()));
                
                uri = new URIBuilder(httpServletRequest.getContextPath()+"/mkp/GI/gi-initCostoVolumetrico.action")
                        .addParameter("currentJspPage", "/mkp/gi/jsp/costo-volumetria.jsp")
                        .addParameter("actionName", "gi-initCostoVolumetrico.action")
                        .addParameter("strNavigation", "Guias Inteligentes&-&Costos Volumetricos")
                        .build();
                
                sbSubMenu.append("<a href=\""+uri.toString()+"\" onclick=\"showLoader();\"><li>Costros volumetricos</li></a>");
                guiasIntItems.add(new SubmenuItem("Costros volumetricos", uri.toString()));
            } catch (URISyntaxException e) {
                e.printStackTrace();
            }
            
            sbMenu.append(sbTitle);
            sbMenu.append(sbSubMenu);
            
            guiasInt.setSubmenuCont(guiasIntItems);
			menuAll.add(guiasInt);
        }
        
		
		sbTitle = new StringBuffer();
		sbSubMenu = new StringBuffer();
		
		// Indicadores
		sbTitle.append("<a href=\"#\" >Gu&iacute;as</a>");
		MenuItem guias = new MenuItem("Guías", "#");
		List<SubmenuItem> guiasItems = new ArrayList<>();
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Guia") == 0 && priv.getFuncionOper().compareTo("READ") == 0)) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaConsulta.action\" onclick=\"showLoader();\"><li>Consultar</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaImprime.action\" onclick=\"showLoader();\"><li>Imprimir</li></a>");
			
			guiasItems.add(new SubmenuItem("Consultar", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaConsulta.action"));
			guiasItems.add(new SubmenuItem("Imprimir", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaImprime.action"));
		}
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Guia") == 0 && priv.getFuncionOper().compareTo("CREATE") == 0) ) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaForma.action\" onclick=\"showLoader();\"><li>Generar</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaFormaFFC.action\" onclick=\"showLoader();\"><li>Generar FFC</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initRechazadas.action\" onclick=\"showLoader();\"><li>Rechazadas</li></a>");

			guiasItems.add(new SubmenuItem("Generar", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaForma.action"));
			guiasItems.add(new SubmenuItem("Generar", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaFormaFFC.action"));
			guiasItems.add(new SubmenuItem("Rechazadas", httpServletRequest.getContextPath() + "/Guia/guia-initRechazadas.action"));
		}
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Guia") == 0 && priv.getFuncionOper().compareTo("CONTRAGUIACREA") == 0) ) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initContraGuiaForma.action\" onclick=\"showLoader();\"><li>Contragu&iacute;as MKP</li></a>");
			
			guiasItems.add(new SubmenuItem("Contraguías MKP", httpServletRequest.getContextPath() + "/Guia/guia-initContraGuiaForma.action"));
		}
		
		//FOD2021
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Guia") == 0 && priv.getFuncionOper().compareTo("ACUSECREA") == 0) ) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaAcuse.action\" onclick=\"showLoader();\"><li>Acuse</li></a>");
		
			guiasItems.add(new SubmenuItem("Acuse", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaAcuse.action"));
		}
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Guia") == 0 && priv.getFuncionOper().compareTo("DEVOL_BT_MKP") == 0) ) {
            sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initDevolBTMKPForma.action\" onclick=\"showLoader();\"><li>Devoluciones BT MKP</li></a>");
            
            guiasItems.add(new SubmenuItem("Devoluciones BT MKP", httpServletRequest.getContextPath() + "/Guia/guia-initDevolBTMKPForma.action"));
        }
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Guia") == 0 && priv.getFuncionOper().compareTo("CON_ESTATUS") == 0) ) {
            sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initConciEstatusForma.action\" onclick=\"showLoader();\"><li>Conciliaci&oacute;n 3PL</li></a>");
        
            // guiasItems.add(new SubmenuItem("Conciliación 3PL", httpServletRequest.getContextPath() + "/Guia/guia-initConciEstatusForma.action"));
		}
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Guia") == 0 && priv.getFuncionOper().compareTo("ALL") == 0)) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaConsulta.action\" onclick=\"showLoader();\"><li>Consultar</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaImprime.action\" onclick=\"showLoader();\"><li>Imprimir</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaAcuse.action\" onclick=\"showLoader();\"><li>Acuse</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaForma.action\" onclick=\"showLoader();\"><li>Generar</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initGuiaFormaFFC.action\" onclick=\"showLoader();\"><li>Generar FFC</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initContraGuiaForma.action\" onclick=\"showLoader();\"><li>Contragu&iacute;as MKP</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initRechazadas.action\" onclick=\"showLoader();\"><li>Rechazadas</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initDevolBTMKPForma.action\" onclick=\"showLoader();\"><li>Devoluciones BT MKP</li></a>");
	        sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/guia-initConciEstatusForma.action\" onclick=\"showLoader();\"><li>Conciliaci&oacute;n 3PL</li></a>");
		
	        guiasItems.add(new SubmenuItem("Consultar", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaConsulta.action"));
			guiasItems.add(new SubmenuItem("Imprimir", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaImprime.action"));
			guiasItems.add(new SubmenuItem("Acuse", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaAcuse.action"));
			guiasItems.add(new SubmenuItem("Generar", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaForma.action"));
			guiasItems.add(new SubmenuItem("Generar FFC", httpServletRequest.getContextPath() + "/Guia/guia-initGuiaFormaFFC.action"));
			guiasItems.add(new SubmenuItem("Contraguías MKP", httpServletRequest.getContextPath() + "/Guia/guia-initContraGuiaForma.action"));
			guiasItems.add(new SubmenuItem("Rechazadas", httpServletRequest.getContextPath() + "/Guia/guia-initRechazadas.action"));
			guiasItems.add(new SubmenuItem("Devoluciones BT MKP", httpServletRequest.getContextPath() + "/Guia/guia-initDevolBTMKPForma.action"));
			// guiasItems.add(new SubmenuItem("Conciliación 3PL", httpServletRequest.getContextPath() + "/Guia/guia-initConciEstatusForma.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("RetornarExt") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/retornarExt-initRetornar.action\" onclick=\"showLoader();\"><li>Retornar Externa</li></a>");
		
			// guiasItems.add(new SubmenuItem("Retornar Externa", httpServletRequest.getContextPath() + "/Paqueteria/retornarExt-initRetornar.action"));
		}
		if(sbSubMenu.length() > 0) {
			sbMenu.append(sbTitle);
			sbMenu.append(sbSubMenu);
			
			guias.setSubmenuCont(guiasItems);
			menuAll.add(guias);
		}
		sbTitle = new StringBuffer();
		sbSubMenu = new StringBuffer();
		//Configuracion
		sbTitle.append("<a href=\"#\" >Configuraci&oacute;n</a>");
		MenuItem config = new MenuItem("Configuración", "#");
		List<SubmenuItem> configItems = new ArrayList<>();
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("3PL") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/3pl-init3PL.action\" onclick=\"showLoader();\"><li>3PL</li></a>");
		
			configItems.add(new SubmenuItem("3PL", httpServletRequest.getContextPath() + "/Config/3pl-init3PL.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("CP") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/cp-initCP.action\" onclick=\"showLoader();\"><li>CP</li></a>");
		
			configItems.add(new SubmenuItem("CP", httpServletRequest.getContextPath()+"/Config/cp-initCP.action"));
		}//CP Mkp
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("CP-MKP") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/mkpcp-initCP.action\" onclick=\"showLoader();\"><li>CP MKP</li></a>");
		
			configItems.add(new SubmenuItem("CP MKP", httpServletRequest.getContextPath()+"/Config/mkpcp-initCP.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Hubs") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/hub-initHub.action\" onclick=\"showLoader();\"><li>Hubs</li></a>");
		
			configItems.add(new SubmenuItem("Hubs", httpServletRequest.getContextPath()+"/Config/hub-initHub.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Centros") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/center-initCentros.action\" onclick=\"showLoader();\"><li>Centros</li></a>");
		
			configItems.add(new SubmenuItem("Centros", httpServletRequest.getContextPath()+"/Config/center-initCentros.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Red") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/tarifa-initRed.action\" onclick=\"showLoader();\"><li>Red</li></a>");
			
			configItems.add(new SubmenuItem("Red", httpServletRequest.getContextPath()+"/Config/tarifa-initRed.action"));
		}//red MKp
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Red-MKP") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/redMkp-initRed.action\" onclick=\"showLoader();\"><li>Red MKP</li></a>");
		
			configItems.add(new SubmenuItem("Red MKP", httpServletRequest.getContextPath()+"/Config/redMkp-initRed.action"));
		}// cambio BT
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("RedBT") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/redBigT-initRed.action\" onclick=\"showLoader();\"><li>Red BT</li></a>");
		
			configItems.add(new SubmenuItem("Red BT", httpServletRequest.getContextPath()+"/Config/redBigT-initRed.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("RedCC") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/redsuburbia-initRed.action\" onclick=\"showLoader();\"><li>Red C&C Sub</li></a>");
		
			// configItems.add(new SubmenuItem("Red C&C Sub", httpServletRequest.getContextPath()+"/Config/redsuburbia-initRed.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Estatus") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/estatus-initEstatus.action\" onclick=\"showLoader();\"><li>Estatus</li></a>");
		
			configItems.add(new SubmenuItem("Estatus", httpServletRequest.getContextPath()+"/Config/estatus-initEstatus.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Perfiles") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/perfil-initPerfiles.action\" onclick=\"showLoader();\"><li>Perfiles</li></a>");
		
			configItems.add(new SubmenuItem("Perfiles", httpServletRequest.getContextPath()+"/Config/perfil-initPerfiles.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Usuarios") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/usuario-initUsuarios.action\" onclick=\"showLoader();\"><li>Usuarios</li></a>");
			
			configItems.add(new SubmenuItem("Usuarios", httpServletRequest.getContextPath()+"/Config/usuario-initUsuarios.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Privilegios") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/config-initPrivilegios.action\" onclick=\"showLoader();\"><li>Privilegios</li></a>");
		
			configItems.add(new SubmenuItem("Privilegios", httpServletRequest.getContextPath()+"/Config/config-initPrivilegios.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Capacidad") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/capac-initCapacidades.action\" onclick=\"showLoader();\"><li>Capacidades</li></a>");
//			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath() +"/Config/capacgeo-initCapacidadesO.action\" onclick=\"showLoader();\"><li>Capacidades Geo Old</li></a>");	
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath() +"/Config/capacgeoNEW-initCapacidadesNew.action\" onclick=\"showLoader();\"><li>Capacidades Geo</li></a>");	
			
			
			configItems.add(new SubmenuItem("Capacidades", httpServletRequest.getContextPath()+"/Config/capac-initCapacidades.action"));
			configItems.add(new SubmenuItem("Capacidades Geo", httpServletRequest.getContextPath()+"/Config/capacgeoNEW-initCapacidadesNew.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Capacidad-MKP") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath() +"/Config/capacmkp-initCapacidades.action\" onclick=\"showLoader();\"><li>Capacidades MKP</li></a>");
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath() +"/Config/capacgeomkp-initCapacidades.action\" onclick=\"showLoader();\"><li>Capacidades Geo MKP</li></a>");
		
			configItems.add(new SubmenuItem("Capacidades MKP", httpServletRequest.getContextPath()+"/Config/capacmkp-initCapacidades.action"));
			configItems.add(new SubmenuItem("Capacidades Geo MKP", httpServletRequest.getContextPath()+"/Config/capacgeomkp-initCapacidades.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("CargaArchivo") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/updaload-initUpload.action\" onclick=\"showLoader();\"><li>Carga de Archivos</li></a>");		
		
			// configItems.add(new SubmenuItem("Carga de Archivos", httpServletRequest.getContextPath()+"/Config/updaload-initUpload.action"));
		}if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Mermas") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty())) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/mermas-initMermas.action\" onclick=\"showLoader();\"><li>Mermas</li></a>");
		
			// configItems.add(new SubmenuItem("Mermas", httpServletRequest.getContextPath()+"/Config/mermas-initMermas.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("TipoServicio") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Config/tiposervicio-initTipoServicio.action\" onclick=\"showLoader();\"><li>Tipos de Servicios</li></a>");
		
			configItems.add(new SubmenuItem("Tipos de Servicios", httpServletRequest.getContextPath()+"/Config/tiposervicio-initTipoServicio.action"));
		}
		
		if(sbSubMenu.length() > 0) {
			sbMenu.append(sbTitle);
			sbMenu.append(sbSubMenu);
			
			config.setSubmenuCont(configItems);
			menuAll.add(config);
		}
		//Paqueteria
		sbTitle = new StringBuffer();
		sbSubMenu = new StringBuffer();
		
		sbTitle.append("<a href=\"#\">Mensajeria</a>");
		MenuItem mensaj = new MenuItem("Mensajeria", "#");
		List<SubmenuItem> mensajItems = new ArrayList<>();
		
		/*if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("SinAsignar") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty()))
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/sinAsignar-initSinAsignar.action\" onclick=\"showLoader();\"><li>Asignadas</li></a>");
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Asignar") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty()))
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/asignar-initAsignar.action\" onclick=\"showLoader();\"><li>Asignar</li></a>");
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("ReAsignar") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty()))
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/reasignar-initReAsignar.action\" onclick=\"showLoader();\"><li>Re-Asignar</li></a>");*/
		
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("DownApp") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/mr-descargaApp.action\" onclick=\"showLoader();\"><li>Descarga LiverDeliver</li></a>");
		
			// mensajItems.add(new SubmenuItem("Descarga LiverDeliver", httpServletRequest.getContextPath()+"/Paqueteria/mr-descargaApp.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("MejorRuta") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/mr-initMejorRuta.action\" onclick=\"showLoader();\"><li>Rutas Repartidores</li></a>");
		
			mensajItems.add(new SubmenuItem("Rutas Repartidores", httpServletRequest.getContextPath()+"/Paqueteria/mr-initMejorRuta.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Scan") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/scan-initScan.action\" onclick=\"showLoader();\"><li>Recolecci&oacute;n y Retorno Internas</li></a>");
		
			// mensajItems.add(new SubmenuItem("Recolección y Retorno Internas", httpServletRequest.getContextPath()+"/Paqueteria/scan-initScan.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Perf") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/pfm-initPerformance.action\" onclick=\"showLoader();\"><li>Performance de usuario</li></a>");
		
			// mensajItems.add(new SubmenuItem("Performance de usuario", httpServletRequest.getContextPath()+"/Paqueteria/pfm-initPerformance.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Recolectar") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/recolectar-initRecolectar.action\" onclick=\"showLoader();\"><li>*Recolectar</li></a>");
		
			// mensajItems.add(new SubmenuItem("*Recolectar", httpServletRequest.getContextPath()+"/Paqueteria/recolectar-initRecolectar.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Entregar") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/entregar-initEntregar.action\" onclick=\"showLoader();\"><li>*Entregar</li></a>");
		
			// mensajItems.add(new SubmenuItem("*Entregar", httpServletRequest.getContextPath()+"/Paqueteria/entregar-initEntregar.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("Retornar") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Paqueteria/retornar-initRetornar.action\" onclick=\"showLoader();\"><li>*Retornar</li></a>");
		
			// mensajItems.add(new SubmenuItem("*Retornar", httpServletRequest.getContextPath()+"/Paqueteria/retornar-initRetornar.action"));
		}
		if(listPriv.stream().anyMatch(priv -> priv.getFuncionModulo().compareTo("PrivGuiasCCSub") == 0 && priv.getFuncionOper() != null && !priv.getFuncionOper().isEmpty() && !"HIDE-MODULE".equals(priv.getFuncionOper()))) {
			sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/Guia/seguimiento-initSeguimiento.action\" onclick=\"showLoader();\"><li>Seguimiento C&C Sub</li></a>");
			
			mensajItems.add(new SubmenuItem("Seguimiento C&C Sub", httpServletRequest.getContextPath()+"/Paqueteria/seguimiento-initSeguimiento.action"));
		}
		
		
		if(sbSubMenu.length() > 0) {
			sbMenu.append(sbTitle);
			sbMenu.append(sbSubMenu);
			
			mensaj.setSubmenuCont(mensajItems);
			menuAll.add(mensaj);
		}
		
		//Paqueteria
        sbTitle = new StringBuffer();
        sbSubMenu = new StringBuffer();
        
        MenuItem logistica = new MenuItem("Logística", "#");
		List<SubmenuItem> logisticaItems = new ArrayList<>();
        
		sbTitle.append("<a href=\"#\" >Log&iacute;stica</a>");
        sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/LogisticRoute/logisticRoute-initTable.action\" onclick=\"showLoader();\"><li>Trazos</li></a>");
        sbSubMenu.append("<a href=\""+httpServletRequest.getContextPath()+"/LogisticRoute/logisticRoute-initConsulta.action\" onclick=\"showLoader();\"><li>Consulta ruta</li></a>");
        
        logisticaItems.add(new SubmenuItem("Trazos", httpServletRequest.getContextPath()+"/LogisticRoute/logisticRoute-initTable.action"));
        logisticaItems.add(new SubmenuItem("Consulta ruta", httpServletRequest.getContextPath()+"/LogisticRoute/logisticRoute-initConsulta.action"));
        
        if(sbSubMenu.length() > 0) {
            sbMenu.append(sbTitle);
            sbMenu.append(sbSubMenu);
            
            logistica.setSubmenuCont(logisticaItems);
			menuAll.add(logistica);
        }
		
        
        
		httpServletRequest.getSession(false).setAttribute("SESION_MENU", sbMenu.toString());
		httpServletRequest.getSession(false).setAttribute("SESION_NEW_MENU", menuAll);
	}
	
	protected void loadMkpMenu(String perfilID) {
        httpServletRequest.getSession(false).setAttribute("SESION_MENU_DB", null);
        
        List<Menu> lstMenu = utilService.obtieneMenuPorPerfil(perfilID);
        
        httpServletRequest.getSession(false).setAttribute("SESION_MENU_DB", lstMenu);
    }
	
	//Listas
	@SuppressWarnings("unchecked")
	public void llenaListas(String strToken, String empresa) {
		httpServletRequest.getSession().setAttribute("SESION_CENTROS", null);
		httpServletRequest.getSession().setAttribute("SESION_CENTROS_FULFILLMENT", null);

		httpServletRequest.getSession().setAttribute("SESION_EMPRESAS", null);
		httpServletRequest.getSession().setAttribute("SESION_3PL", null);
		httpServletRequest.getSession().setAttribute("SESION_ZONAS", null);
		try {
			String actionName = ActionContext.getContext().getName();
			
			Gson gson = new Gson();
		    String jsonStr = new String();
		    ObjectMapper Obj = new ObjectMapper();
			String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/getAllTable";
			String endEmpresa = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_EMPRESA + "/getAll";
			String end3PL = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/getByEmpresa";
			String endZonas = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_PERFORMANCE)+Constantes.ENDPOINT_PERFORMANCE + "/getZonas";
			//endZonas = "http://localhost:8081/PerformanceApi/3pl/getZonas";
			
			//Lista empresas<
			List<Empresa> lste = new ArrayList<Empresa>();
			Empresa emp = new Empresa();
			ResponseJSon resOEmp = centrosService.requesteEmpresa(endEmpresa, strToken);
			List<Object> lst = (List<Object>) resOEmp.getData();
			try {
				for(Object obj : lst) {
					jsonStr = Obj.writeValueAsString(obj);
					emp = gson.fromJson(jsonStr, Empresa.class);
					lste.add(emp);
				}
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
			httpServletRequest.getSession().setAttribute("SESION_EMPRESAS", lste);
			
			if(empresa==null) {
				empresa = getSession().getCentroEmpresa();
			}
			
			//especial solo para la consulta y por empresa
			boolean isConsulta = false;
			if(actionName.contains("guia-initGuiaConsulta") || actionName.contains("guia-consutarGuias")
					 || actionName.contains("guia-muestraGuia")) {
				isConsulta = true;
			}
			
			//Lista Centros
			List<Center> lstc = new ArrayList<Center>();
			List<Center> lstcF = new ArrayList<Center>();
			List<Center> lstcSBB = new ArrayList<Center>();
			Center center = new Center();
			center.setCentroEmpresa(empresa);
			ResponseJSon responseObj = centrosService.requestCenter(center, endCentro, strToken);
			try {
				lst = (List<Object>) responseObj.getData();
				for(Object obj : lst) {
					jsonStr = Obj.writeValueAsString(obj);
					center = gson.fromJson(jsonStr, Center.class);
					//Filtra centros por perfil y coloca llave compuesta
					center.setIdcompuesto(center.getCentroEmpresa()+","+center.getCentroId());
					
					if(center.getCentroEmpresa().equals("00112")) {
					    lstcSBB.add(center);
					}
					
					if(isConsulta || isAdmin() || hasPrivilege("Otros", "EMP-CENT-SESS")) {
						if(center.getCentroEmpresa().equals(empresa)) {
							lstc.add(center);
						}
					} else {
						String centroIDses = getSession().getCentroId(); 
						if(centroIDses.equals(center.getCentroId())) {
							lstc.add(center);
						}
					}
					
					if(center.getCentroEmpresa().equals(empresa)) {
						lstcF.add(center);
					}
					
				}
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
			httpServletRequest.getSession().setAttribute("SESION_CENTROS", lstc);
			httpServletRequest.getSession().setAttribute("SESION_CENTROS_FULFILLMENT", lstcF);
			httpServletRequest.getSession().setAttribute("SESION_CENTROS_SBB", lstcSBB);
			
			//3PL
			List<_3PL> lst3 = new ArrayList<_3PL>();
			_3PL pl3 = new _3PL();
			pl3.setCentroEmpresa(empresa);
			responseObj = _3plService.request3PL(pl3, end3PL, strToken);
			
			try {
				lst = (List<Object>) responseObj.getData();
				for(Object obj : lst) {
					jsonStr = Obj.writeValueAsString(obj);
					pl3 = gson.fromJson(jsonStr, _3PL.class);
					lst3.add(pl3);
				}
	        } catch (IOException e) { 
	            e.getMessage();
	        }
			httpServletRequest.getSession().setAttribute("SESION_3PL", lst3);
			
			//Zonas por empres
			List<Zona> lstz = new ArrayList<Zona>();
			Zona zona = new Zona();
			zona.setEmpresa(empresa);
			responseObj = utilService.requestZona(zona, endZonas, strToken);
			
			try {
				lst = (List<Object>) responseObj.getData();
				for(Object obj : lst) {
					jsonStr = Obj.writeValueAsString(obj);
					zona = gson.fromJson(jsonStr, Zona.class);
					lstz.add(zona);
				}
	        } catch (IOException e) { 
	            e.getMessage();
	        }
			httpServletRequest.getSession().setAttribute("SESION_ZONAS", lstz);
		}catch(Exception ex) {}
	}

    public String getCurrentJspPage() {
        if(!StringUtils.isEmpty(currentJspPage)) {
            return currentJspPage;
        }
        Object sCjp = httpServletRequest.getSession(false).getAttribute("CURRENT_JSP_PAGE");
        if(sCjp != null) {
            return String.valueOf(sCjp);
        }
        return "";
    }

    public void setCurrentJspPage(String currentJspPage) {
        httpServletRequest.getSession(false).setAttribute("CURRENT_JSP_PAGE", currentJspPage);
        this.currentJspPage = currentJspPage;
    }

    public List<String> getNavigation() {
        if(navigation != null) {
            return navigation;
        }
        Object sNav = httpServletRequest.getSession(false).getAttribute("NAVIGATION");
        if(sNav != null) {
            Type listType = new TypeToken<List<String>>(){}.getType();
            navigation = JsonHelper.fromJson(String.valueOf(sNav), listType);
        }
        return navigation;
    }

    public void setNavigation(List<String> navigation) {
        if(navigation == null) {
            navigation = new ArrayList<String>();
        }
        httpServletRequest.getSession(false).setAttribute("NAVIGATION", JsonHelper.toJson(navigation));
        this.navigation = navigation;
    }

    public String getStrNavigation() {
        return strNavigation;
    }

    public void setStrNavigation(String strNavigation) {
        setNavigation(Arrays.asList(strNavigation.split("&-&")));
        this.strNavigation = strNavigation;
    }

    public String getAddNavigation() {
        return addNavigation;
    }

    public void setAddNavigation(String addNavigation) {
        if(getNavigation() == null) {
            setNavigation(new ArrayList<String>());
        }
        getNavigation().add(addNavigation);
        setNavigation(getNavigation());
        
        this.addNavigation = addNavigation;
    }

    public String getActionName() {
        if(!StringUtils.isEmpty(actionName)) {
            return actionName;
        }
        Object sAn = httpServletRequest.getSession(false).getAttribute("ACTION_NAME");
        if(sAn != null) {
            return String.valueOf(sAn);
        }
        return "";
    }

    public void setActionName(String actionName) {
        httpServletRequest.getSession(false).setAttribute("ACTION_NAME", actionName);
        this.actionName = actionName;
    }
    
    public Object getJspInput(String inputName) {
        return httpServletRequest.getSession(false).getAttribute(inputName);
    }
}