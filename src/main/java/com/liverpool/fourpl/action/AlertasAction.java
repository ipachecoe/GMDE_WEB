package com.liverpool.fourpl.action;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import com.google.gson.Gson;
import com.liverpool.fourpl.beans.guia.Destinatario;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;

public class AlertasAction extends BaseAction {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 7440260513592919156L;

	@Autowired
	private TrackingService trackingService;
	
	@Autowired
	UtilService service_bitacora;
	
	SimpleDateFormat sdfAlerta = new SimpleDateFormat("yyyyMMdd");
	SimpleDateFormat sdfFechaHora = new SimpleDateFormat("yyyyMMddHHmmss");
	
	int intReturn;
	String strJson;
	String strFechaHora;
	String strGuiaId;
	private String fileName;
	private String filePath;
	private InputStream inputStream;
	private long contentLength;
	
	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public int getIntReturn() {
		return intReturn;
	}

	public void setIntReturn(int intReturn) {
		this.intReturn = intReturn;
	}

	public String getStrJson() {
		return strJson;
	}

	public void setStrJson(String strJson) {
		this.strJson = strJson;
	}

	public String getStrFechaHora() {
		return strFechaHora;
	}

	public void setStrFechaHora(String strFechaHora) {
		this.strFechaHora = strFechaHora;
	}

	public String getStrGuiaId() {
		return strGuiaId;
	}

	public void setStrGuiaId(String strGuiaId) {
		this.strGuiaId = strGuiaId;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public InputStream getInputStream() {
		return inputStream;
	}

	public void setInputStream(InputStream inputStream) {
		this.inputStream = inputStream;
	}

	public long getContentLength() {
		return contentLength;
	}

	public void setContentLength(long contentLength) {
		this.contentLength = contentLength;
	}

	public String initAlertas() {
		String res = "inicio";
		
		String token = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_NEE",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_CD",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_EMT",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_EDT",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_REPORTS",null);
		clearFieldErrors();
		if(isValidSession()) {
			
			Map<String,List<Destinatario>> mapAlertas =	trackingService.getListAlertas(getSession().getUsuarioId(), sdfAlerta.format(Calendar.getInstance().getTime()), 
					null, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/moto/alertas", getStrToken());
					//null, "http://localhost:8090"+Constantes.ENDPOINT_TRACKING + "/moto/alertas", getStrToken());
			
			mapAlertas.forEach((key,listAlert)->{
				switch (key) {
				case Constantes.ALERTA_ENENTREGA:
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_NEE",(List<Destinatario>) listAlert);
					break;
				case Constantes.ALERTA_CAMDOM:
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_CD",(List<Destinatario>) listAlert);
					break;
				case Constantes.ALERTA_MTIENDA:
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_EMT",(List<Destinatario>) listAlert);
					break;
				case Constantes.ALERTA_DTIENDA:
					httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_EDT",(List<Destinatario>) listAlert);
					break;
				case Constantes.ALERTA_REPDRILL:
					httpServletRequest.getSession().setAttribute("SESION_LIST_REPORTS",(List<Destinatario>) listAlert);
					break;
				}
			});
			strFechaHora = sdfFechaHora.format(Calendar.getInstance().getTime());
			
		}else {
			res = "login";
		}
		return res;
	}
	
	public String getAlertNew() {
		intReturn = 0;
		if(isValidSession()) {
			
			Map<String,List<Destinatario>> mapAlertas =	trackingService.getListAlertas(getSession().getUsuarioId(), sdfAlerta.format(Calendar.getInstance().getTime()), 
					"X", getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/moto/alertas", getStrToken());
			
			mapAlertas.forEach((key,listAlert)->{
				intReturn +=  listAlert.size();
			});
			
			Gson gson = new Gson();
			strJson = gson.toJson(intReturn > 99 ? "+99":intReturn);
			getResponse().setContentType("text/html;charset=iso-8859-1");
			try {
				getResponse().getWriter().write(strJson);
			} catch (IOException e) {
				e.printStackTrace();
			}
			
		}
						
		return null;
	}	
	
	public String checkAlerta() {
		intReturn = 0;
		if(isValidSession()) {
			try {
				List<String> listInput = new ArrayList<String>();
				listInput.add(getSession().getUsuarioId());
				listInput.add(strGuiaId);
				listInput.add(strFechaHora);
				trackingService.requestGeoLoc(listInput, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/moto/checkAlerta", getStrToken(), 'C');
				
				Map<String,List<Destinatario>> mapAlertas =	trackingService.getListAlertas(getSession().getUsuarioId(), sdfAlerta.format(Calendar.getInstance().getTime()), 
						"X", getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/moto/alertas", getStrToken());
				
				mapAlertas.forEach((key,listAlert)->{
					intReturn +=  listAlert.size();
				});
				
				Gson gson = new Gson();
				strJson = gson.toJson(intReturn > 99 ? "+99":intReturn);
				getResponse().setContentType("text/html;charset=iso-8859-1");
				try {
					getResponse().getWriter().write(strJson);
				} catch (IOException e) {
					e.printStackTrace();
				}
				strFechaHora = sdfFechaHora.format(Calendar.getInstance().getTime());
			}catch(Exception ex) {
				ex.printStackTrace();
			}
			
		}
		
		return null;
	}
	
	public String downloadFile() {
		String res = "inicio";

	      try {
	    	  File fileToDownload = new File(filePath);
	    	  
	          inputStream = new FileInputStream(fileToDownload);
	          contentLength = fileToDownload.length();
	  
	      } catch(IOException e) {
	         e.printStackTrace();
	         return "login";
	      }
		return res;
	}
}
