package com.liverpool.fourpl.action;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.servlet.ServletOutputStream;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CapacidadBean;
import com.liverpool.fourpl.beans.CargaEstatusGmde;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.Estatus;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.HubCentro3PL;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Respuesta3PL;
import com.liverpool.fourpl.beans.Respuesta4PL;
import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.beans.guia.EstatusPush;
import com.liverpool.fourpl.beans.guia.Hdr;
import com.liverpool.fourpl.beans.guia.PL3;
import com.liverpool.fourpl.beans.guia.Remitente;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.dao.UtilDao;
import com.liverpool.fourpl.service.CapacidadService;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.HubService;
import com.liverpool.fourpl.service.ReportesService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.LogCargaCap;
import com.liverpool.fourpl.util.Utils;

public class ReportesAction extends BaseAction{

    /**
     *
     */
    private static final long serialVersionUID = -4886800451782869569L;

    private String fecini;
    private String strIdCompuesto;
    private String strEstatus;
    private String type;
    private File fileUpload;
    private StringBuilder strLog;
    private Map<String,String> mapParam;
    private boolean bValidaEstatus;
    private boolean bTipo;
    private String empresa;
    private String pl3id;   
    
    private  LogCargaCap  logCargCap;
    
    private List<Hub> lstHubAsignados;
    private String hubSelected;
    private List<Tarifa> lstTarifaConHub;
    private InputStream csvStream;
    
    @Autowired
    UtilDao utilDao;

    private SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmSS");

    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public String getStrIdCompuesto() {
        return strIdCompuesto;
    }
    public void setStrIdCompuesto(String strIdCompuesto) {
        this.strIdCompuesto = strIdCompuesto;
    }
    public String getFecini() {
        return fecini;
    }
    public void setFecini(String fecini) {
        this.fecini = fecini;
    }
    public String getStrEstatus() {
        return strEstatus;
    }
    public void setStrEstatus(String strEstatus) {
        this.strEstatus = strEstatus;
    }
    public File getFileUpload() {
        return fileUpload;
    }
    public void setFileUpload(File fileUpload) {
        this.fileUpload = fileUpload;
    }
    public StringBuilder getStrLog() {
	    if(strLog == null) {
	        return strLog;
	    }
	    strLog = new StringBuilder(strLog.toString().replace("\n", "<br/>"));
		return strLog;
	}
    public void setStrLog(StringBuilder strLog) {
		this.strLog = strLog;
	}
    public boolean isbTipo() {
        return bTipo;
    }
    public void setbTipo(boolean bTipo) {
        this.bTipo = bTipo;
    }
    public String getEmpresa() {
        return empresa;
    }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
    public String getPl3id() {
        return pl3id;
    }
    public void setPl3id(String pl3id) {
        this.pl3id = pl3id;
    }

    public List<Hub> getLstHubAsignados() {
		return lstHubAsignados;
	}
	public void setLstHubAsignados(List<Hub> lstHubAsignados) {
		this.lstHubAsignados = lstHubAsignados;
	}

	public String getHubSelected() {
		return hubSelected;
	}
	public void setHubSelected(String hubSelected) {
		this.hubSelected = hubSelected;
	}

	public List<Tarifa> getLstTarifaConHub() {
		return lstTarifaConHub;
	}
	public void setLstTarifaConHub(List<Tarifa> lstTarifaConHub) {
		this.lstTarifaConHub = lstTarifaConHub;
	}

	public InputStream getCsvStream() {
		return csvStream;
	}
	public void setCsvStream(InputStream csvStream) {
		this.csvStream = csvStream;
	}

	@Autowired
    CentrosService centrosService;

    @Autowired
    UtilService utilService;
    
    private static final String CAP_CARGA_MASIVA_FORMAT_DATE = "dd-MM-yy";
    
    private static final String OK_MSJ  = "<span class='reportLogOkText'>[E: ${empresa} - C: ${centro}]</span> - ${tipoTran} - La capacidad 3pl: ${_3plid} hub: ${hub:-NA}, ";
    private static final String ERR_MSJ = "<span class='reportLogErrText'>[E: ${empresa} - C: ${centro}]</span> - ${tipoTran} - La capacidad 3pl: ${_3plid} hub: ${hub:-NA}, ";


    @Autowired
    CapacidadService capacidadService;
    @Autowired
    HubService hubService;
    
	@Autowired
	GuiaService guiaService;
	
	@Autowired
	ReportesService reportesService;

	public String initReport() {
		String res = "inicio";
		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_ESTATUS",null);
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		clearFieldErrors();
		if(isValidSession()) {
			if(empresa==null || empresa.equals("")) {
				empresa = getSession().getCentroEmpresa();
			}
			llenaListas(strToken, empresa);
			listas();
			strLog = new StringBuilder();
			List<String> listLog = utilService.getLogPoste();
			if(listLog != null)
			for(String strValor:listLog) {
				strLog.append(strValor + "\n");
			}
		}else {
			res = "login";
		}
		return res;
	}

	public String execReport() {
		String res = "inicio";
		strLog = new StringBuilder();		
		clearFieldErrors();
		if(isValidSession()) {
		    if(type.equals("scapacidades")) {
		        
		        processFileCargaCapacidad();
		        
		    } else if(type.equals("sguia") || type.equals("sestatus") || type.equals("sestatusGmd") ) {
				if(fileUpload == null || fileUpload.getAbsolutePath().isEmpty()) {
					addFieldError("err_file", "Campo Obligatorio, Ingresar un archivo");
					addFieldError("errors", "Faltan Campos Obligatorios");
					return "inicio";
				}
				List<String> listRecords = new ArrayList<>();
				 
		        try (Stream<String> stream = Files.lines( Paths.get(fileUpload.getAbsolutePath()), StandardCharsets.UTF_8)) 
		        {
		            stream.forEach(s ->{
		            	if (!s.isEmpty()) listRecords.add(s);
		            });
		        }
		        catch (IOException e) 
		        {
		            e.printStackTrace();
		        }
		        if(listRecords.size() - 1 <= 0) {
	        		addFieldError("errors", "Archivo vac\u00edo");
	        	}else {
	        		listRecords.remove(0);
        			String[] strSplit = listRecords.get(0).split(",");
	        		if (type.equals("sguia") && strSplit.length != 4) {
	        			addFieldError("errors", "Layout incorrecto en archivo");
						return "inicio";
	        		} else if(type.equals("sestatus") && strSplit.length != 6) {
	        			addFieldError("errors", "Layout incorrecto en archivo");
						return "inicio";
	        		} else if(type.equals("sestatusGmd") && strSplit.length != 7) {// cambio carga estatus GMD
	        			addFieldError("errors", "Layout incorrecto en archivo");
						return "inicio";
	        		}
	        	}
		        
		        mapParam = utilService.getParametros();
		        
		        if(mapParam.containsKey("REPORTES.4PL.VALIDAESTATUS")) {
		        	bValidaEstatus = mapParam.get("REPORTES.4PL.VALIDAESTATUS").equals("ACTIVO") ? true:false;
		        }else {
		        	bValidaEstatus = true;
		        }
		        
				// Validamos si es para sestatusGmd y poder hacer el orden por fecha pasar GCP
				if (type.equals("sestatusGmd")) {
					List<CargaEstatusGmde> listRecords_ordenRep = new ArrayList<>();

					// Recorremos la lista para ir ordenando por fecha prueba 2
					for (String strValor : listRecords) {
						String[] arrayValores = strValor.split(",");
						CargaEstatusGmde carg = new CargaEstatusGmde(arrayValores[0], arrayValores[1], arrayValores[2],
								arrayValores[3], arrayValores[4], arrayValores[5], arrayValores[6]);
						listRecords_ordenRep.add(carg);
					}
					Collections.sort(listRecords_ordenRep, Comparator.comparing(CargaEstatusGmde::getFecha_total));
					listRecords.clear();
					for (CargaEstatusGmde cargaEstatusGmde : listRecords_ordenRep) {
						 String listaOrde = cargaEstatusGmde.getEmpresa()+"," +
								 			cargaEstatusGmde.getGuiaId()+"," +
								 			cargaEstatusGmde.getReferencia()+"," +
								 			cargaEstatusGmde.getAlias()+"," +
								 			cargaEstatusGmde.getEstatus_3pl()+"," +
								 			cargaEstatusGmde.getEstatus_liv()+"," +
								 			cargaEstatusGmde.getFecha_total();
						listRecords.add(listaOrde);
						
					}
					// listRecords_ordenRep.stream().sorted(Comparator.comparing(CargaEstatusGmde::getFecha_total))
					// .forEach( System.out::println);
				}

		        
                //List<SolicitudGuia> listGuia = getDatosGuias(listRecords,type);
                Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
                for(String strValores : listRecords) {
                    String[] arrayValores = strValores.split(",");
                    if(arrayValores.length > 0) {
                        String strLogSingle = arrayValores[1] + "," + arrayValores[2] + "," + arrayValores[3] + ";";
                        //String strLogSingle = arrayValores[0] + "," + arrayValores[1] + "," + arrayValores[2] + ";";

                        if (type.equals("sguia")) {
                            Respuesta4PL pl4 = new Respuesta4PL();
                            pl4.setId_solicitante("R4PL");
                            pl4.setId_peticion(sdf.format(Calendar.getInstance().getTime()));
                            pl4.setReferencia(arrayValores[2]);
                            pl4.setGuia(arrayValores[1]);
                            pl4.setMensajeria(arrayValores[3]);
                            pl4.setRespuesta("01");
                            pl4.setDes_respuesta("CREADA");
                            pl4.setEmpresa(arrayValores[0]);

                            try {
                                ResponseJSon json = utilService.requestBrokerGatewayGG(pl4, mapParam.get("BROKER.ENDPOINT.GUIASOMS.REEN"));
                                utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL,
                                        strLogSingle + " Envío de cambio de estatus a SOMS: "+json.getCode()+" "+json.getMessage()),
                                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                                if(json!=null && json.getCode()!=null && !json.getCode().isEmpty()) {
                                    if (!"00000".equals(json.getCode())) {
                                        addFieldError("errors", json.getCode()+" : "+json.getMessage());
                                    }
                                    GuiaEstatus guiaEstatus = new GuiaEstatus();
                                    guiaEstatus.setGuiaID(arrayValores[1]);
                                    guiaEstatus.setGuiaEstatusIDCreacion(user_Login.getUsuarioId()+"*");
                                    guiaEstatus.setCodSoms(json.getCode());
                                    guiaEstatus.setResSoms(json.getMessage());

                                    utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL,
                                                    "EndPoint insertGuiaEstatus guias: "+getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES) + Constantes.ENDPOINT_REPORTES + "/insertGuiaEstatus"),
                                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);

                                    reportesService.insertGuiaEstatus(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES), getStrToken());
                                }
                                strLog.append(strLogSingle + "Env\u00edo a SOMS OK: "+json.getMessage());
                            } catch(Exception e) {
                                strLog.append(strLogSingle + "Error en env\u00edo a SOMS - " + e.getMessage() + " \n");
                                utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL,
                                        strLogSingle + "Error en env\u00edo a SOMS - " + e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                            }
                        } else if(type.equals("sestatus")) {
                        	/** EMPRESA [0],GUIA [1],REFERENCIA [2],3PL [3],Estado 3pl [4],Estado LIV [5], Estado OMS [6] **/

                            //Los reportes no esperan la respuesta de SOMS
                            try {
                            	/**
                            	 Implemantacio de push para notificar los estatus por carga de archivo	 **/
                            	
                    		    String endPGuia1 = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+"/PushApi/3pl/cambioEstatusPush";
                    			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
                    			SimpleDateFormat sdate2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                            	EstatusPush estapush = new EstatusPush();
                            	
                            	estapush.setThirdPL(user_Login.getUsuarioId()+"*");
                            	estapush.setTn_reference(arrayValores[2]);
                            	estapush.setCode(arrayValores[4]);
                            	estapush.setCommen("");
                            	estapush.setEstimated_delivery_date("");
                            	estapush.setTracking_number(arrayValores[1]);
                            	estapush.setDate(sdate2.format(new Date()));
                            	estapush.setInsertEstatusweb("WEB");
                            	
                				Respuesta3PL respuesta3PL = guiaService.requestPushEstatus(estapush,strToken,endPGuia1);
                            	
                				
                				 if(respuesta3PL!=null && respuesta3PL.getTipo_respuesta()!=null && !respuesta3PL.getTipo_respuesta().isEmpty()) {
                                     if (!"OK".equals(respuesta3PL.getTipo_respuesta())) {
                                         addFieldError("errors", respuesta3PL.getTipo_respuesta()+" : "+respuesta3PL.getRespuesta());
                                     }
//                                     GuiaEstatus guiaEstatus = new GuiaEstatus();
//                                     guiaEstatus.setGuiaID(arrayValores[1]);
//                                     guiaEstatus.setGuiaEstatus(arrayValores[4]);
//                                     guiaEstatus.setGuiaEstatusIDCreacion(user_Login.getUsuarioId()+"*");
//                                     guiaEstatus.setCodSoms(respuesta3PL.getTipo_respuesta());
//                                     guiaEstatus.setResSoms(respuesta3PL.getRespuesta());
//
//                                     utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL,
//                                                     "EndPoint insertGuiaEstatus: "+getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES) + Constantes.ENDPOINT_REPORTES + "/insertGuiaEstatus"),
//                                             getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
//
//                                     reportesService.insertGuiaEstatus(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES), getStrToken());
                                 }
                            	
                            	
                            	//OMS
                                /** TrackingNo GuiID
                    				StatusCode; EstusOMS
                    		    	IgnoreUpdate;  Siempre N
                    		    	SCAC;   3PLAlias
                    				OrderNo; Remision                     
                                **/
                            	
//                            	
                        		
                        		// Envio a SOMS
//                            	CambioEstatusSOMS ces = new CambioEstatusSOMS();
//                                ces.setId_solicitante("R4PL");
//                                ces.setId_peticion(sdf.format(Calendar.getInstance().getTime()));
//                                ces.setGuia(arrayValores[1]);
//                                ces.setMensajeria(arrayValores[3]);
//                                ces.setEstatus_3pl(arrayValores[4]);
//                                ces.setEstatus_4pl(arrayValores[5]);
//                                ces.setReferencia(arrayValores[2]);
//                                ces.setEmpresa(arrayValores[0]);
//                                
//                                ResponseJSon json = utilService.requestBrokerGateway(ces, getStrEndPoint("BROKER.ENDPOINT.ESTATUSSOMS.REEN"));
                                utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL, strLogSingle
                                                + arrayValores[3] + "," + arrayValores[4] + " Env\u00edo de cambio de estatus a SOMS: "+respuesta3PL.getTipo_respuesta()+" "+respuesta3PL.getRespuesta()),
                                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);

                                // Si guardó en SOMS se inserta en Gestor, TODO: después cambiar a OMS.
//                                if(json!=null && json.getCode()!=null && !json.getCode().isEmpty()) {
//                                    if (!"00000".equals(json.getCode())) {
//                                        addFieldError("errors", json.getCode()+" : "+json.getMessage());
//                                    }
//                                    GuiaEstatus guiaEstatus = new GuiaEstatus();
//                                    guiaEstatus.setGuiaID(arrayValores[1]);
//                                    guiaEstatus.setGuiaEstatus(arrayValores[4]);
//                                    guiaEstatus.setGuiaEstatusIDCreacion(user_Login.getUsuarioId()+"*");
//                                    guiaEstatus.setCodSoms(json.getCode());
//                                    guiaEstatus.setResSoms(json.getMessage());
//
//                                    utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL,
//                                                    "EndPoint insertGuiaEstatus: "+getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES) + Constantes.ENDPOINT_REPORTES + "/insertGuiaEstatus"),
//                                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
//
//                                    reportesService.insertGuiaEstatus(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES), getStrToken());
//                                }

                                strLog.append(strLogSingle + arrayValores[3] + "," + arrayValores[4] + " Env\u00edo de cambio de estatus a SOMS: "+respuesta3PL.getRespuesta());
                            } catch(Exception e) {
                                strLog.append(strLogSingle + arrayValores[3] + "," + arrayValores[4]
                                        + " Error en env\u00edo de cambio de estatus a SOMS - " + e.getMessage() + " \n");
                                utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL, strLogSingle
                                                + arrayValores[3] + "," + arrayValores[4] + " Error en env\u00edo de cambio de estatus a SOMS - " + e.getMessage() + " \n"),
                                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                            }
                        }else if(type.equals("sestatusGmd")){ //Carga de estatus solo en GMD
                                                   
                            try {  
//                            	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu/MM/dd HH:mm:ss.SSS");
//                            String text = "2011/10/02 18:48:05.123";
//                            LocalDateTime dateTime = LocalDateTime.parse(text, formatter);
                            	
                            	SimpleDateFormat sd1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX"); 
                            	Date dfec = null;
                    			try {
                    				dfec = sd1.parse(arrayValores[6]);
                    				dfec=validaDate(dfec);
                    				
                    			}catch(Exception e) {
                    				dfec = new Date();
                    			}
                            	
                                    GuiaEstatus guiaEstatus = new GuiaEstatus();
                                    guiaEstatus.setGuiaID(arrayValores[1]);
                                    guiaEstatus.setGuiaEstatus(arrayValores[4]);
                                    guiaEstatus.setGuiaEstatusIDCreacion(user_Login.getUsuarioId()+"_GMD");
                                    guiaEstatus.setCodSoms("00000");
                                    guiaEstatus.setResSoms("Insertado Solo En Base de Datos");// 
                                    guiaEstatus.setEstatusTS(new Timestamp(dfec.getTime()));

                                Boolean estado =     reportesService.insertGuiaEstatusGestor(guiaEstatus, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES), getStrToken());
                                   if (estado == true ) {
                                	   strLog.append(strLogSingle + arrayValores[3] + "," + arrayValores[4] + " Insertado Solo En Base de Datos Correctamente");

								} else {
									
	                                strLog.append(strLogSingle + arrayValores[3] + "," + arrayValores[4] + " Se presento un error al insertar : ");

								}
                                


                            }catch(Exception e) {
                                strLog.append(strLogSingle + arrayValores[3] + "," + arrayValores[4]
                                        + " Error en en insertar estatus base de datos - " + e.getMessage() + " \n");
                                utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL, strLogSingle
                                                + arrayValores[3] + "," + arrayValores[4] + " Error en en insertar estatus base de datos - " + e.getMessage() + " \n"),
                                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                            }
                        }
                        
                        
                    }
		        }
		        
			}else {
				if(fecini == null || fecini.isEmpty()) {
					addFieldError("err_fecini", "Campo Obligatorio");
					addFieldError("errors", "Faltan Campos Obligatorios");
					return "inicio";
				}
				if(isAdmin()) {
					if(empresa==null || empresa.isEmpty()) {
						addFieldError("err_empresaID", "Campo Obligatorio");
						addFieldError("errors", "Faltan Campos Obligatorios");
						return "inicio";
					}
				}
//				if(!getSession().getPerfilId().equals("01") && ( strIdCompuesto == null || strIdCompuesto.isEmpty())) {
//					addFieldError("err_centroId", "Campo Obligatorio");
//					addFieldError("errors", "Faltan Campos Obligatorios");
//					return "inicio";
//				}
				String strEmp = null;
				String strCentro = null;
				if(strIdCompuesto != null && !strIdCompuesto.isEmpty()) {
					String[] splitIdComp = strIdCompuesto.split(",");
					if(splitIdComp.length <= 1) {
						addFieldError("msg_err","Centro inv\u00e1lido");
						return "inicio";
					}
					strEmp = splitIdComp[0];
					strCentro = splitIdComp[1].split(" ")[0];
				}else {
				    if(isAdmin()) {
						strEmp = empresa;
					}else {
						strEmp = getSession().getCentroEmpresa();
					}
				}
				httpServletResponse.setContentType("text/csv");
				if (type.equals("rgeneradas"))
					httpServletResponse.setHeader("Content-Disposition", "attachment; filename=\"ReporteGeneradas.csv\"");
				else {
					httpServletResponse.setHeader("Content-Disposition", "attachment; filename=\"ReporteEstatus.csv\"");
				}
				try
			    {
			        OutputStream outputStream = httpServletResponse.getOutputStream();
			        List<String> listReport = reportesService.getRecordsReport(type, strEmp, strCentro, pl3id, strEstatus, fecini, bTipo ? "1":"2");
			        for(String outputResult: listReport)
			        	outputStream.write(outputResult.getBytes());
			        outputStream.flush();
			        outputStream.close();
			    }
			    catch(Exception e)
			    {
			        e.printStackTrace();
			    }
			}
		}else {
			res = "login";
		}
		
		return res;
	}
	
	private void processFileCargaCapacidad() {
	    List<String> listRecords = readLines(fileUpload);
	    
	    if(listRecords == null || listRecords.isEmpty()) {
            addFieldError("err_file", "Campo Obligatorio, Ingresar un archivo");
            addFieldError("errors", "Faltan Campos Obligatorios");
            return;
        }
	    
	    logCargCap = new LogCargaCap();
	    strLog = new StringBuilder();
	    
	    strLog.append("Procesando archivo de carga de capacidad ...\n\n");
	    
	    CapacidadBean capacidadBean = null;
	    
	    List<CapacidadBean> capacities = new ArrayList<>();
	    List<CapacidadBean> capacitiesGeo = new ArrayList<>();
	    
	    List<Center> lstCenter = centrosService.getcentergetAllTable(null, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), getStrToken());
	    
	    String endEmpresa = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_EMPRESA + "/getAll";
	    ResponseJSon resOEmp = centrosService.requesteEmpresa(endEmpresa, getStrToken());
	    
	    List<Empresa> lstEnterprice = new ArrayList<>();
	    
	    if(resOEmp.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
            Type listType = new TypeToken<ArrayList<Empresa>>() {}.getType();
            lstEnterprice = Utils.castJsonToObjectList(resOEmp.getData(), listType);
        }
	    
        List<_3PL> lst3pl = _3plService.get3PLAll(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL)+Constantes.ENDPOINT_3PL + "/getAll", getStrToken());
        List<Hub> lsthubs = hubService.getHubAll(new Hub(), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUB, getStrToken());
	    
	    int idx = 0;
	    
	    for(String line : listRecords) {
	        idx++;
	        
            try {
                capacidadBean = validateLineCargaCapacidad(line, lstCenter, lstEnterprice, lst3pl, lsthubs);
             }catch(Exception e) {
            	logCargCap.err("<span class='reportLogErrText'>[ERROR]</span> - No se pudo procesar la Linea # "+idx+" - ["+line+"], debido al siguiente error: "+e.getMessage());
                logCargCap.plusErr();
                continue;
            }
            
            if("E".equalsIgnoreCase(capacidadBean.getTipoTran())) {
                capacities.add(capacidadBean);
            }else {
                capacitiesGeo.add(capacidadBean);
            }
	    }
	    
	    processCapacitiesGeo(capacitiesGeo, lstCenter);
	    processCapacities(capacities, lstCenter);
	    
	    strLog.append(logCargCap.printLog());
	    
	}
	
	private void processCapacitiesGeo(List<CapacidadBean> capacities, List<Center> centers) {
	    
	    Map<String, List<CapacidadBean>> centros = new HashMap<>();
	    String idCentro = null;
	    
	    for(CapacidadBean capacidadBean : capacities) {
	        
	        idCentro = capacidadBean.getEmpresa()+","+capacidadBean.getCentro();
	        
	        if(!centros.containsKey(idCentro)) {
                ResponseJSon responseJSon = 
	                    capacidadService.capacRequest(capacidadBean,
	                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO) + Constantes.ENDPOINT_CAPACIDADES_GEO + "/getStdCen",
	                    getStrToken());
	            centros.put(idCentro, capacidadService.parseListResponse(responseJSon));
	        }
	        
	        List<CapacidadBean> existsCapacities = 
	                centros.get(idCentro)
            	        .stream()
            	        .filter((capacity) -> compareCapacities(capacity, capacidadBean))
            	        .collect(Collectors.toList());
	        
	        if(existsCapacities != null && existsCapacities.size() > 1) {
	            StringBuilder errDesc  = new StringBuilder(ERR_MSJ + " no se puede procesar ya que se encontraron mas de una capacidad en el sistema y no se sabe cual actualziar\nCapacidades encontradas en el sistema: [\n");
	            existsCapacities.stream().forEach(capacity -> errDesc.append(capacity.toString()).append("\n"));
	            errDesc.append("]\n");
	            logCargCap.err(errDesc.toString(), capacidadBean);
	            logCargCap.plusErr();
	            continue;
	        }
	        
	        try {
    	        //1.- No existe
    	        if(existsCapacities == null || existsCapacities.isEmpty()) {
                    crearCapacidadGeoHub(capacidadBean, centers);
                    existsCapacities.add((CapacidadBean) capacidadBean.clone());
                    existsCapacities.get(0).setHub("");
    	        }
    	        //2.- El hub es distinto y se necesita actualizar
    	        if(!Utils.equalsIgnoreCaseStrs(existsCapacities.get(0).getHub(), capacidadBean.getHub())) {
    	            actualizaHubCapacidadGeo(capacidadBean, existsCapacities.get(0), centers);
    	        }
    	        //3.- Si hay datos para sobrescribir semana 
    	        if(capacidadBean.isOver()) {
    	            sobrescribeSemanaCapacidadGeo(capacidadBean);
    	        }
	        } catch (Exception e) {
	            logCargCap.plusErr();
	            logCargCap.err(ERR_MSJ + "Error interno al procesar la linea: "+e.getMessage(), capacidadBean);
                continue;
            }
	        logCargCap.plusSuccess();
	    }
	}
	
	private void processCapacities(List<CapacidadBean> capacities, List<Center> centers) {
	    Map<String, List<CapacidadBean>> centros = new HashMap<>();
        String idCentro = null;
        
        for(CapacidadBean capacidadBean : capacities) {
            
            idCentro = capacidadBean.getEmpresa()+","+capacidadBean.getCentro();
            
            if(!centros.containsKey(idCentro)) {
                ResponseJSon responseJSon = 
                        capacidadService.capacRequest(capacidadBean,
                        getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES) + Constantes.ENDPOINT_CAPACIDADES + "/getStdCen",
                        getStrToken());
                centros.put(idCentro, capacidadService.parseListResponse(responseJSon));
            }
            
            List<CapacidadBean> existsCapacities = 
                    centros.get(idCentro)
                        .stream()
                        .filter((capacity) -> compareCapacities(capacity, capacidadBean))
                        .collect(Collectors.toList());
            
            if(existsCapacities != null && existsCapacities.size() > 1) {
                StringBuilder errDesc  = new StringBuilder(ERR_MSJ + " no se puede procesar ya que se encontraron mas de una capacidad en el sistema y no se sabe cual actualziar\nCapacidades encontradas en el sistema: [\n");
                existsCapacities.stream().forEach(capacity -> errDesc.append(capacity.toString()).append("\n"));
                errDesc.append("]\n");
                logCargCap.err(errDesc.toString(), capacidadBean);
                logCargCap.plusErr();
                continue;
            }
            
            try {
                //1.- No existe
                if(existsCapacities == null || existsCapacities.isEmpty()) {
                    crearCapacidadHub(capacidadBean, centers);
                    existsCapacities.add((CapacidadBean) capacidadBean.clone());
                    existsCapacities.get(0).setHub("");
                }
                //2.- El hub es distinto y se necesita actualizar
                if(!Utils.equalsIgnoreCaseStrs(existsCapacities.get(0).getHub(), capacidadBean.getHub())) {
                    actualizaHubCapacidad(capacidadBean, existsCapacities.get(0), centers);
                }
                //3.- Si hay datos para sobrescribir semana 
                if(capacidadBean.isOver()) {
                    sobrescribeSemanaCapacidad(capacidadBean);
                }
            } catch (Exception e) {
                logCargCap.plusErr();
                logCargCap.err(ERR_MSJ + "Error interno al procesar la linea: "+e.getMessage(), capacidadBean);
                continue;
            }
            logCargCap.plusSuccess();
        }
    }
	
	private void actualizaHubCapacidadGeo(CapacidadBean capacidadBean, CapacidadBean existsCapacity, List<Center> centers) throws Exception{
	    
	    HubCentro3PL hubCentro3PL = prepareHubBeanCapacidadGeoBean(capacidadBean);
	    
	  //1.- Borrado
	    if(StringUtils.isEmpty(capacidadBean.getHub()) && !StringUtils.isEmpty(existsCapacity.getHub())) {
	        
	        hubCentro3PL.setHubId(existsCapacity.getHub());

	        String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                    + "/delete";
            ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, getStrToken());
            
            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                logCargCap.err(ERR_MSJ+" no pudo ser desvinculada del hub debido al siguiente error: "+responseJSonCen.getMessage(), existsCapacity);
                throw new Exception("Continue");
            } else {
                logCargCap.ok(OK_MSJ+" se desvinculo del hub correctamente", existsCapacity);
            }
            
	    }//.- Actualización
	    else if(!StringUtils.isEmpty(capacidadBean.getHub()) && !StringUtils.isEmpty(existsCapacity.getHub()) && !capacidadBean.getHub().equalsIgnoreCase(existsCapacity.getHub())) {
	        
	        hubCentro3PL.setHubId(existsCapacity.getHub());

	        String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                    + "/delete";
            ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, getStrToken());
            
            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                logCargCap.err(ERR_MSJ+" no pudo ser desvinculada del hub anterior debido al siguiente error: "+responseJSonCen.getMessage(), existsCapacity);
                throw new Exception("Continue");
            } else {
                logCargCap.ok(OK_MSJ+" se desvinculo correctamenete del hub", existsCapacity);
            }
            
            hubCentro3PL.setHubId(capacidadBean.getHub());

            endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                    + "/add";
            responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, getStrToken());
            
            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                logCargCap.err(ERR_MSJ+" no puede ser ligada al nuevo hub debido al siguiente error: "+responseJSonCen.getMessage(), capacidadBean);
                throw new Exception("Continue");
            } else {
                logCargCap.ok(OK_MSJ+" esta lista para ser ligada al nuevo hub", capacidadBean);
            }
            
            addCapacidadGeoHub(capacidadBean, hubCentro3PL, centers);
	        
	        
	    }//.- Creación
	    else if(!StringUtils.isEmpty(capacidadBean.getHub()) && StringUtils.isEmpty(existsCapacity.getHub())) {
	        
	        String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
	                + "/add";
	        ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, getStrToken());
	        
	        if (responseJSonCen.getCode().compareTo("ERR") == 0) {
	            logCargCap.err(ERR_MSJ+" no puede ser ligada al nuevo hub debido al siguiente error: "+responseJSonCen.getMessage(), capacidadBean);
                throw new Exception("Continue");
	        }
	        
	        addCapacidadGeoHub(capacidadBean, hubCentro3PL, centers);
	    }
	}
	
	private void sobrescribeSemanaCapacidadGeo(CapacidadBean capacidadBean) throws Exception{
	    
	    CapacidadBean c = prepareOvrWeekCapacidadBean(capacidadBean);
	    
	    ResponseJSon responseJSon = capacidadService.capacRequest(c,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO) + Constantes.ENDPOINT_CAPACIDADES_GEO
                        + "/getWeekOvr",
                getStrToken());
	    
	    CapacidadBean ovrWeek = capacidadService.parseResponse(responseJSon);
	    
	    Method ms = null, mg = null;
	    
	    for(int day = 1; day <=7; day++) {
        	ms = ovrWeek.getClass().getMethod("setOvr"+day,int.class);
            ms.invoke(ovrWeek, 0);
        }
	    
	    Calendar cal = Calendar.getInstance();
        cal.setTime(c.getOvrDate());
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        
        ms = ovrWeek.getClass().getMethod("setCap"+dayOfWeek,float.class);
        mg = c.getClass().getMethod("getCap"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        ms = ovrWeek.getClass().getMethod("setPorcSeg"+dayOfWeek,double.class);
        mg = c.getClass().getMethod("getPorcSeg"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        ms = ovrWeek.getClass().getMethod("setPorcDs"+dayOfWeek,double.class);
        mg = c.getClass().getMethod("getPorcDs"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        ms = ovrWeek.getClass().getMethod("setOvr"+dayOfWeek,int.class);
        mg = c.getClass().getMethod("getOvr"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        ms = ovrWeek.getClass().getMethod("setMtx"+dayOfWeek,String.class);
        mg = c.getClass().getMethod("getMtx"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        
        ovrWeek.setUserId(c.getUserId());
        ovrWeek.setAuditCentro(c.getAuditCentro());
        ovrWeek.setAuditEmpresa(c.getAuditEmpresa());
        
        responseJSon = capacidadService.capacRequest(ovrWeek,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO) 
                //"http://localhost:8080"
                + Constantes.ENDPOINT_CAPACIDADES_GEO
                        + "/updateWeekOvr",
                getStrToken());
        
        if (responseJSon.getCode().equals("OK")) {
            logCargCap.ok(OK_MSJ + " fue actualizada sobrescribiendo el d&iacute;a: ${dateporc} con los siguientes valores, CapInst: ${cap"+dayOfWeek+"}, PorcSeg: ${porcSeg"+dayOfWeek+"} y PorcDiaSig: ${porcDs"+dayOfWeek+"}", capacidadBean);
        } else {
            logCargCap.err(ERR_MSJ + " no pude ser actualizada sobrescribiendo la semana,\nError: " + responseJSon.getMessage(), capacidadBean);
            throw new Exception("Continue");
        }
	}
	
	private void crearCapacidadGeoHub(CapacidadBean capacidadBean, List<Center> centers) throws Exception{
	    CapacidadBean c =  prepareInsertCapacidadBean(capacidadBean, centers);
        
        ResponseJSon responseJSon = capacidadService.capacRequest(c,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO) + Constantes.ENDPOINT_CAPACIDADES_GEO
                        + "/insertStd",
                        getStrToken());
        
        if (responseJSon.getCode().equals("OK")) {
            logCargCap.ok(OK_MSJ + " fue registrada correctamente ", c);
        } else {
            logCargCap.err(ERR_MSJ+" no pudo registrarse debido al siguiente error: " + responseJSon.getMessage(), c);
            throw new Exception("Continue");
        }
	}
	
	private HubCentro3PL prepareHubBeanCapacidadGeoBean(CapacidadBean capacidadBean) {
	    HubCentro3PL hubCentro3PL = new HubCentro3PL();

	    hubCentro3PL.set_3plid(capacidadBean.get_3plid());
	    hubCentro3PL.setEmpresaId(capacidadBean.getAuditEmpresa());
	    hubCentro3PL.setCentroId(capacidadBean.getAuditCentro());
	    hubCentro3PL.setIdCreacion(getSession().getUsuarioId());
	    hubCentro3PL.setOrigen(1);
	    hubCentro3PL.setUserId(getSession().getUsuarioId());
	    hubCentro3PL.setHubId(capacidadBean.getHub());

	    hubCentro3PL.setCapacidad("1");
	    
	    return hubCentro3PL;
	}
	
	private CapacidadBean prepareInsertCapacidadBean(CapacidadBean capacidadBean, List<Center> centers) {
	    CapacidadBean c = new CapacidadBean();
	    try {
             c = capacidadBean.clone();
        } catch (CloneNotSupportedException e) {
            
        }
	    
	    Center center = centers.stream().filter(cen -> cen.getCentroEmpresa().equals(capacidadBean.getEmpresa())
                && cen.getCentroId().equals(capacidadBean.getCentro())).findAny().orElse(new Center());
	    
	    c.setCap1((float) center.getCentroCapacidad());
	    c.setCap2((float) center.getCentroCapacidad());
	    c.setCap3((float) center.getCentroCapacidad());
	    c.setCap4((float) center.getCentroCapacidad());
	    c.setCap5((float) center.getCentroCapacidad());
	    c.setCap6((float) center.getCentroCapacidad());
	    c.setCap7((float) center.getCentroCapacidad());
	    c.setUserId(getSession().getUsuarioId());
	    c.setHub("");
	    
	    return c;
	}
	
	private CapacidadBean prepareOvrWeekCapacidadBean(CapacidadBean capacidadBean){
	    CapacidadBean c = new CapacidadBean();
        try {
             c = capacidadBean.clone();
        } catch (CloneNotSupportedException e) {
            
        }
	    
        if(c.getHub() != null && !c.getHub().isEmpty()) {
            c.setCentro(Constantes.CENTRO_DUMMY);
        }else {
            c.setHub(null);
        }
        c.setUserId(getSession().getUsuarioId());
        
        return c;
    }
	
	public void addCapacidadGeoHub(CapacidadBean capacidadBean, HubCentro3PL hubCentro3PL, List<Center> centers) throws Exception{
        CapacidadBean capacidadB = new CapacidadBean();
        ResponseJSon responseJSon;

        capacidadB.setEmpresa(hubCentro3PL.getEmpresaId());
        capacidadB.setCentro(Constantes.CENTRO_DUMMY);
        capacidadB.setAuditCentro(hubCentro3PL.getCentroId());
        capacidadB.setAuditEmpresa(hubCentro3PL.getEmpresaId());
        capacidadB.set_3plid(hubCentro3PL.get_3plid());
        capacidadB.setHub(hubCentro3PL.getHubId());

        responseJSon = capacidadService.capacRequest(capacidadB,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO) + Constantes.ENDPOINT_CAPACIDADES_GEO
                        + "/getStd3PL",
                getStrToken());
        
        CapacidadBean capacidadStd = capacidadService.parseResponse(responseJSon);

        if (capacidadStd.get_3plid() == null) {

            Center center = centers.stream()
                    .filter(cen -> cen.getCentroEmpresa().equals(capacidadB.getEmpresa())
                            && cen.getCentroId().equals(capacidadB.getCentro()))
                    .findAny().orElse(new Center());

            capacidadB.setCap1((float) center.getCentroCapacidad());
            capacidadB.setCap2((float) center.getCentroCapacidad());
            capacidadB.setCap3((float) center.getCentroCapacidad());
            capacidadB.setCap4((float) center.getCentroCapacidad());
            capacidadB.setCap5((float) center.getCentroCapacidad());
            capacidadB.setCap6((float) center.getCentroCapacidad());
            capacidadB.setCap7((float) center.getCentroCapacidad());
            capacidadB.setUserId(getSession().getUsuarioId());

            responseJSon = capacidadService.capacRequest(capacidadB,
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO)
                            + Constantes.ENDPOINT_CAPACIDADES_GEO + "/insertStd",
                    getStrToken());
            
            if (!responseJSon.getCode().equals("OK") && !responseJSon.getMessage().contains("key")) {
                logCargCap.err(ERR_MSJ+ " no se pudo ligar con el hub debido al siguiente error: "+responseJSon.getMessage(), capacidadBean);
                responseJSon = hubService.requestHubCentro3pl(hubCentro3PL, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                        + "/delete", getStrToken());
                if (responseJSon.getCode().compareTo("ERR") == 0) {
                    logCargCap.err(ERR_MSJ+ " quedo inconsistente ya que no se pudo borrar el hub asignado debido al siguiente error: "+responseJSon.getMessage(), capacidadBean);
                } else {
                    logCargCap.ok(OK_MSJ+ " se desvincula correctamente del hub debido al rollback", capacidadBean);
                }
                throw new Exception("Continue");
            }else {
                logCargCap.ok(OK_MSJ+ " se liga correctamente al hub", capacidadBean);
            }
        }else {
            logCargCap.ok(OK_MSJ+ " se liga correctamente al hub", capacidadBean);
        }
    }
	
	private HubCentro3PL prepareHubBeanCapacidadBean(CapacidadBean capacidadBean) {
        HubCentro3PL hubCentro3PL = new HubCentro3PL();

        hubCentro3PL.set_3plid(capacidadBean.get_3plid());
        hubCentro3PL.setEmpresaId(capacidadBean.getAuditEmpresa());
        hubCentro3PL.setCentroId(capacidadBean.getAuditCentro());
        hubCentro3PL.setIdCreacion(getSession().getUsuarioId());
        hubCentro3PL.setOrigen(0);
        hubCentro3PL.setUserId(getSession().getUsuarioId());
        hubCentro3PL.setHubId(capacidadBean.getHub());

        hubCentro3PL.setCapacidad("1");
        
        return hubCentro3PL;
    }
	
	public void addCapacidadStdHub(CapacidadBean capacidadBean, HubCentro3PL hubCentro3PL, List<Center> centers) throws Exception{
        CapacidadBean capacidadB = new CapacidadBean();
        ResponseJSon responseJSon;

        capacidadB.setEmpresa(hubCentro3PL.getEmpresaId());
        capacidadB.setCentro(Constantes.CENTRO_DUMMY);
        capacidadB.setAuditCentro(hubCentro3PL.getCentroId());
        capacidadB.setAuditEmpresa(hubCentro3PL.getEmpresaId());
        capacidadB.set_3plid(hubCentro3PL.get_3plid());
        capacidadB.setHub(hubCentro3PL.getHubId());

        responseJSon = capacidadService.capacRequest(capacidadB,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES) + Constantes.ENDPOINT_CAPACIDADES
                        + "/getStd3PL",
                getStrToken());
        
        CapacidadBean capacidadStd = capacidadService.parseResponse(responseJSon);

        if (capacidadStd.get_3plid() == null) {

            Center center = centers.stream()
                    .filter(cen -> cen.getCentroEmpresa().equals(capacidadB.getEmpresa())
                            && cen.getCentroId().equals(capacidadB.getCentro()))
                    .findAny().orElse(new Center());

            capacidadB.setCap1((float) center.getCentroCapacidad());
            capacidadB.setCap2((float) center.getCentroCapacidad());
            capacidadB.setCap3((float) center.getCentroCapacidad());
            capacidadB.setCap4((float) center.getCentroCapacidad());
            capacidadB.setCap5((float) center.getCentroCapacidad());
            capacidadB.setCap6((float) center.getCentroCapacidad());
            capacidadB.setCap7((float) center.getCentroCapacidad());
            capacidadB.setUserId(getSession().getUsuarioId());

            responseJSon = capacidadService.capacRequest(capacidadB,
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES)
                            + Constantes.ENDPOINT_CAPACIDADES + "/insertStd",
                    getStrToken());
            
            if (!responseJSon.getCode().equals("OK") && !responseJSon.getMessage().contains("key")) {
                logCargCap.err(ERR_MSJ+ " no se pudo ligar con el hub debido al siguiente error: "+responseJSon.getMessage(), capacidadBean);
                responseJSon = hubService.requestHubCentro3pl(hubCentro3PL, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                        + "/delete", getStrToken());
                if (responseJSon.getCode().compareTo("ERR") == 0) {
                    logCargCap.err(ERR_MSJ+ " quedo inconsistente ya que no se pudo borrar el hub asignado debido al siguiente error: "+responseJSon.getMessage(), capacidadBean);
                } else {
                    logCargCap.ok(OK_MSJ+ " se desvincula correctamente del hub debido al rollback", capacidadBean);
                }
                throw new Exception("Continue");
            }else {
                logCargCap.ok(OK_MSJ+ " se liga correctamente al hub", capacidadBean);
            }
        }else {
            logCargCap.ok(OK_MSJ+ " se liga correctamente al hub", capacidadBean);
        }
    }

	private void actualizaHubCapacidad(CapacidadBean capacidadBean, CapacidadBean existsCapacity, List<Center> centers) throws Exception{
        
        HubCentro3PL hubCentro3PL = prepareHubBeanCapacidadBean(capacidadBean);
        
      //1.- Borrado
        if(StringUtils.isEmpty(capacidadBean.getHub()) && !StringUtils.isEmpty(existsCapacity.getHub())) {
            
            hubCentro3PL.setHubId(existsCapacity.getHub());

            String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                    + "/delete";
            ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, getStrToken());
            
            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                logCargCap.err(ERR_MSJ+" no pudo ser desvinculada del hub debido al siguiente error: "+responseJSonCen.getMessage(), existsCapacity);
                throw new Exception("Continue");
            } else {
                logCargCap.ok(OK_MSJ+" se desvinculo del hub correctamente", existsCapacity);
            }
            
        }//.- Actualización
        else if(!StringUtils.isEmpty(capacidadBean.getHub()) && !StringUtils.isEmpty(existsCapacity.getHub()) && !capacidadBean.getHub().equalsIgnoreCase(existsCapacity.getHub())) {
            
            hubCentro3PL.setHubId(existsCapacity.getHub());

            String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                    + "/delete";
            ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, getStrToken());
            
            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                logCargCap.err(ERR_MSJ+" no pudo ser desvinculada del hub anterior debido al siguiente error: "+responseJSonCen.getMessage(), existsCapacity);
                throw new Exception("Continue");
            } else {
                logCargCap.ok(OK_MSJ+" se desvinculo correctamenete del hub", existsCapacity);
            }
            
            hubCentro3PL.setHubId(capacidadBean.getHub());

            endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                    + "/add";
            responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, getStrToken());
            
            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                logCargCap.err(ERR_MSJ+" no puede ser ligada al nuevo hub debido al siguiente error: "+responseJSonCen.getMessage(), capacidadBean);
                throw new Exception("Continue");
            } else {
                logCargCap.ok(OK_MSJ+" esta lista para ser ligada al nuevo hub", capacidadBean);
            }
            
            addCapacidadStdHub(capacidadBean, hubCentro3PL, centers);
            
            
        }//.- Creación
        else if(!StringUtils.isEmpty(capacidadBean.getHub()) && StringUtils.isEmpty(existsCapacity.getHub())) {
            
            String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO
                    + "/add";
            ResponseJSon responseJSonCen = hubService.requestHubCentro3pl(hubCentro3PL, endPoint, getStrToken());
            
            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                logCargCap.err(ERR_MSJ+" no puede ser ligada al nuevo hub debido al siguiente error: "+responseJSonCen.getMessage(), capacidadBean);
                throw new Exception("Continue");
            }
            
            addCapacidadStdHub(capacidadBean, hubCentro3PL, centers);
        }
    }
	
	private void sobrescribeSemanaCapacidad(CapacidadBean capacidadBean) throws Exception{
        
        CapacidadBean c = prepareOvrWeekCapacidadBean(capacidadBean);
        
        ResponseJSon responseJSon = capacidadService.capacRequest(c,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES) + Constantes.ENDPOINT_CAPACIDADES
                        + "/getWeekOvr",
                getStrToken());
        
        CapacidadBean ovrWeek = capacidadService.parseResponse(responseJSon);
        
        Method ms = null, mg = null;
        
        for(int day = 1; day <=7; day++) {
        	ms = ovrWeek.getClass().getMethod("setOvr"+day,int.class);
            ms.invoke(ovrWeek, 0);
        }
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(c.getOvrDate());
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        
        ms = ovrWeek.getClass().getMethod("setCap"+dayOfWeek,float.class);
        mg = c.getClass().getMethod("getCap"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        ms = ovrWeek.getClass().getMethod("setPorcSeg"+dayOfWeek,double.class);
        mg = c.getClass().getMethod("getPorcSeg"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        ms = ovrWeek.getClass().getMethod("setPorcDs"+dayOfWeek,double.class);
        mg = c.getClass().getMethod("getPorcDs"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        ms = ovrWeek.getClass().getMethod("setOvr"+dayOfWeek,int.class);
        mg = c.getClass().getMethod("getOvr"+dayOfWeek);
        ms.invoke(ovrWeek, mg.invoke(c));
        
        ovrWeek.setUserId(c.getUserId());
        ovrWeek.setAuditCentro(c.getAuditCentro());
        ovrWeek.setAuditEmpresa(c.getAuditEmpresa());
        
        responseJSon = capacidadService.capacRequest(ovrWeek,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES) 
                //"http://localhost:8080"
                + Constantes.ENDPOINT_CAPACIDADES
                        + "/updateWeekOvr",
                getStrToken());
        
        if (responseJSon.getCode().equals("OK")) {
            logCargCap.ok(OK_MSJ + " fue actualizada sobrescribiendo el d&iacute;a: ${dateporc} con los siguientes valores, CapInst: ${cap"+dayOfWeek+"}", capacidadBean);
        } else {
            logCargCap.err(ERR_MSJ + " no pude ser actualizada sobrescribiendo la semana,\nError: " + responseJSon.getMessage(), capacidadBean);
            throw new Exception("Continue");
        }
    }
	
	private void crearCapacidadHub(CapacidadBean capacidadBean, List<Center> centers) throws Exception{
        CapacidadBean c =  prepareInsertCapacidadBean(capacidadBean, centers);
        
        ResponseJSon responseJSon = capacidadService.capacRequest(c,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES) + Constantes.ENDPOINT_CAPACIDADES
                        + "/insertStd",
                        getStrToken());
        
        if (responseJSon.getCode().equals("OK")) {
            logCargCap.ok(OK_MSJ + " fue registrada correctamente ", capacidadBean);
        } else {
            logCargCap.err(ERR_MSJ+" no pudo registrarse debido al siguiente error: " + responseJSon.getMessage(), capacidadBean);
            throw new Exception("Continue");
        }
    }
	
	private boolean compareCapacities(CapacidadBean c1, CapacidadBean c2) {
	    return Utils.equalsIgnoreCaseStrs(c1.getCentro(),c2.getCentro()) &&
                Utils.equalsIgnoreCaseStrs(c1.getEmpresa(),c2.getEmpresa()) &&
                Utils.equalsIgnoreCaseStrs(c1.get_3plid(),c2.get_3plid());
    }
	
	private CapacidadBean validateLineCargaCapacidad(String line, List<Center> lstCenter, List<Empresa> lstEnterprice, List<_3PL> lst3pl, List<Hub> lstHub) throws Exception{
	    String[] fields = null;
	    if(line == null || line.isEmpty()) {
	        throw new Exception("Linea vacia");
	    }
	    
	    fields = line.split(",", -1);
	    
	    if(fields.length != 10){
	        throw new Exception("El numero de campos de entrda son diez y se reciben : "+fields.length);
	    }
	    
	    if(StringUtils.isEmpty(fields[2])){
	        throw new Exception("Se necesita llenar el nombre del proveedor");
	    }
	    
	    CapacidadBean capacidadBean = new CapacidadBean();
	    capacidadBean.setEmpresa(parseEmterprice(fields[0]));
	    capacidadBean.setCentro(fields[1]);
	    capacidadBean.setAuditEmpresa(parseEmterprice(fields[0]));
        capacidadBean.setAuditCentro(fields[1]);
	    capacidadBean.set_3plid(fields[3]);
	    capacidadBean.setHub(fields[4]);
	    if("Geolocalizada".equalsIgnoreCase(fields[5])) {
	        capacidadBean.setTipoTran("G");
	    }else if("Estandar".equalsIgnoreCase(fields[5])) {
	        capacidadBean.setTipoTran("E");
	    }else {
	        throw new Exception("No se puede reconocer el tipo de capacidad " + fields[5]);
	    }
	    
	    List<Center> eC = lstCenter.stream().filter(c -> c.getCentroId().equalsIgnoreCase(capacidadBean.getCentro())).collect(Collectors.toList());
	    if(eC == null || eC.isEmpty()) {
	        throw new Exception("El centro " + capacidadBean.getCentro() + " no existe");
	    }
	    
	    List<Empresa> eE = lstEnterprice.stream().filter(e -> e.getEmpresaId().equalsIgnoreCase(capacidadBean.getEmpresa())).collect(Collectors.toList());
	    if(eE == null || eE.isEmpty()) {
            throw new Exception("La empresa " + capacidadBean.getEmpresa() + " no existe");
        }
	    List<_3PL> e3 = lst3pl.stream().filter(_3pl -> _3pl.get_3PLID().equalsIgnoreCase(capacidadBean.get_3plid())).collect(Collectors.toList());
	    if(e3 == null || e3.isEmpty()) {
            throw new Exception("El proveedor " + capacidadBean.get_3plid() + " no existe");
        }
	    
	    if(!StringUtils.isEmpty(capacidadBean.getHub())) {
	        List<Hub> eH = lstHub.stream().filter(h -> h.getHubID().equalsIgnoreCase(capacidadBean.getHub())).collect(Collectors.toList());
	        if(eH == null || eH.isEmpty()) {
	            throw new Exception("El Hub " + capacidadBean.getHub() + " no existe");
	        }
	    }
	    
	    try {
	        capacidadBean.setOvrDate(new SimpleDateFormat(CAP_CARGA_MASIVA_FORMAT_DATE ).parse(fields[6]));
	    }catch(Exception e) {
	        throw new Exception("Formato de fecha invalido, se esperaba :"+CAP_CARGA_MASIVA_FORMAT_DATE + ", se tiene : "+fields[6]);
	    }
	    
	    if(capacidadBean.getOvrDate().compareTo(DateUtils.truncate(new Date(), Calendar.DATE)) < 0 ) {
	    	throw new Exception("No se permiten actualizar fechas anteriores a hoy: "+fields[6]);
	    }
	    
        Calendar c = Calendar.getInstance();
        c.setTime(capacidadBean.getOvrDate());
        capacidadBean.setDateporc(new SimpleDateFormat("yyyy-MM-dd").format(c.getTime()));
        
        int dayOfWeek = c.get(Calendar.DAY_OF_WEEK);
        
        c.add(Calendar.DAY_OF_YEAR, -dayOfWeek+1);
        capacidadBean.setDate(new SimpleDateFormat("yyyy-MM-dd").format(c.getTime()));
        
        Method ms;
        
        if(StringUtils.isEmpty(fields[7]) && StringUtils.isEmpty(fields[8]) && StringUtils.isEmpty(fields[9])){
            capacidadBean.setOver(false);
        }else if(!StringUtils.isEmpty(fields[7]) && "E".equalsIgnoreCase(capacidadBean.getTipoTran())) {
            capacidadBean.setOver(true);
            try {
                ms = capacidadBean.getClass().getMethod("setCap"+dayOfWeek,float.class);
                ms.invoke(capacidadBean, parseCapacity(fields[7]));
                ms = capacidadBean.getClass().getMethod("setOvr"+dayOfWeek,int.class);
                ms.invoke(capacidadBean, 1);
            }catch (NoSuchMethodException | SecurityException | InvocationTargetException | IllegalArgumentException | IllegalAccessException e) {
                throw new Exception("Error interno, no se encuentran los metodos setCap# en el bean CapacidadBean.class");
            }
        }else if(StringUtils.isEmpty(fields[7]) || StringUtils.isEmpty(fields[8]) || StringUtils.isEmpty(fields[9])) {
            throw new Exception("Error faltan campos para sobrescribir la semana");
        }else {
            capacidadBean.setOver(true);
            try {
                ms = capacidadBean.getClass().getMethod("setCap"+dayOfWeek,float.class);
                ms.invoke(capacidadBean, parseCapacity(fields[7]));
                ms = capacidadBean.getClass().getMethod("setPorcSeg"+dayOfWeek,double.class);
                ms.invoke(capacidadBean, parsePorcent(fields[8]));
                ms = capacidadBean.getClass().getMethod("setPorcDs"+dayOfWeek,double.class);
                ms.invoke(capacidadBean, parsePorcent(fields[9]));
                ms = capacidadBean.getClass().getMethod("setOvr"+dayOfWeek,int.class);
                ms.invoke(capacidadBean, 1);
                ms = capacidadBean.getClass().getMethod("setMtx"+dayOfWeek,String.class);
                ms.invoke(capacidadBean, "1,1,1");
            }catch (NoSuchMethodException | SecurityException | InvocationTargetException | IllegalArgumentException | IllegalAccessException e) {
                throw new Exception("Error interno, no se encuentran los metodos setCap# setPorcSeg# setPorcDs# setMtx# en el bean CapacidadBean.class");
            }
        }
	    
	    return capacidadBean;
	}
	
	private String parseEmterprice(String enterprice) {
	    return String.format("%5s", enterprice).replace(" ", "0");
	}
	
	private Double parsePorcent(String porcent) throws Exception{
	    try {
	        porcent = porcent.trim().replace("%", "");
	        return Double.parseDouble(porcent);
	    }catch(NumberFormatException nfe) {
	        throw new Exception("El porcentaje "+porcent+" no se puede interpretar como un n&uacute;mero");
	    }
	}
	
	private Float parseCapacity(String capacity) throws Exception{
        try {
            capacity = capacity.trim();
            return Float.parseFloat(capacity);
        }catch(NumberFormatException nfe) {
            throw new Exception("La capacidad"+capacity+" no se puede interpretar como un n&uacute;mero");
        }
    }
	
	private List<String> readLines(File f){
	    if(f == null || f.getAbsolutePath().isEmpty()) {
            return null;
        }
        
        List<String> lines = new ArrayList<>();
        
        try {
            Stream<String> stream = Files.lines( Paths.get(f.getAbsolutePath()), StandardCharsets.UTF_8);
            lines = stream.filter(l -> !l.isEmpty()).collect(Collectors.toList());
            lines.remove(0);
            stream.close();
        } catch (IOException e) {
            LOG.error("Error reading file: "+e.getMessage(), e);
        }
        return lines;
	}
	
	public void listas() {
		
		Center center = new Center();
		
		Usuario user = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		center.setCentroEmpresa(user.getCentroEmpresa());
		
		List<Center> listcenter = new ArrayList<>();

		if(isAdmin()) {
			listcenter = centrosService.getcentergetAllTable(null, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),
					getStrToken());

		} else {
			listcenter = centrosService.getcenterAll(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),
					getStrToken());
		}
		for (Center centerTmp : listcenter) {
			centerTmp.setIdcompuesto(centerTmp.getCentroEmpresa() + "," + centerTmp.getCentroId());
		}
		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER",listcenter);
		
		List<Estatus> listEstatus = utilService.getListEstatusLiv();
		
		httpServletRequest.getSession().setAttribute("SESION_LIST_ESTATUS",listEstatus);
	}
	
	public List<SolicitudGuia> getDatosGuias(List<String> listGuias, String type){
		String endPointConsulta = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID";
		List<SolicitudGuia> listDataGuias = new ArrayList<>();
		for(String strValor : listGuias) {
			String[] arrValues = strValor.split(",");
			GuiaRequest rg = new GuiaRequest();
			rg.setValor(arrValues[0]);
			
			ResponseJSon responseObj = guiaService.buscaGuias(rg, getStrToken(), endPointConsulta);
			SolicitudGuia sol;
			if(responseObj.getCode().equals("ERR")) {
				sol = new SolicitudGuia();
				sol.setGuiaid(arrValues[0]);
				Hdr hdr = new Hdr();
				Remitente rem = new Remitente();
				rem.setReferencia(arrValues[1]);
				hdr.setRemitente(rem);				
				sol.setHdr(hdr);
				PL3 _3pl = new PL3();
				_3pl.setAlias(arrValues[2]);
				sol.setGuiaMensaje("No existe guia " + arrValues[0] + " en el sistema 4PL");
				
			}else {
				sol = (SolicitudGuia) Utils.castJsonToObject(responseObj.getData(), SolicitudGuia.class) ;	
				sol.getPl3().setAlias(arrValues[2]);
				sol.setGuiaMensaje("");
			}
			if(type.equals("sestatus")) {
				sol.setIdEstatus(arrValues[3]);
				sol.setEstatus(arrValues[4]);
				
				int intLast = sol.getLstest().size() - 1;
				com.liverpool.fourpl.beans.guia.Estatus estatusLast = sol.getLstest().get(intLast);
				if(bValidaEstatus && (!estatusLast.getGuiaEstatus3PL().equals(arrValues[3]) 
					|| !estatusLast.getGuiaEstatus4PL().equals(arrValues[4])) ){
					sol.setGuiaMensaje("Estatus incorrectos, estatus ingresados " + arrValues[3] + "," + arrValues[4] 
							+ ", Estatus en sistema " + estatusLast.getGuiaEstatus3PL() + "," + estatusLast.getGuiaEstatus4PL());
				}
			}
			listDataGuias.add(sol);
		}
		
		return listDataGuias;
	}
	
	public String obtenerCentros3PL() {
		String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		if(strToken != null) {
			if(!isValidSession()) {
				return "login";
			}
		} else {
			return "login";
		}
		llenaListas(strToken, empresa);
		
		return "inicio";
	}
	
	private  Date validaDate(Date date) {
		Calendar fechaEstatus = Calendar.getInstance();
		Calendar fechaHoy = Calendar.getInstance();
		fechaEstatus.setTime(date);
		if(fechaEstatus.get(Calendar.YEAR) != fechaHoy.get(Calendar.YEAR) || fechaEstatus.after(fechaHoy) ) {
			return Calendar.getInstance().getTime();
				
			
		}	
		return date;

	}
	
	public String initReportCenProx() {
		clearFieldErrors();
		
		if(!isValidSession()) {
			return "login";
		}
		httpServletRequest.getSession().setAttribute("SESION_TARIFA_CON_HUB", new ArrayList<>());
		httpServletRequest.getSession().setAttribute("SESION_HUB_ASIGNADOS", utilService.getHubAsignados());
		
		return "tblRepCenProx";
	}
	
	public String buscarTarifaByCenProx() {
		clearFieldErrors();
		
		if(!isValidSession()) {
			return "login";
		}
		lstTarifaConHub = reportesService.getRedConHubAsignados(hubSelected);
		httpServletRequest.getSession().setAttribute("SESION_TARIFA_CON_HUB", lstTarifaConHub);
		
		return "tblRepCenProx"; 
	}
	
	public String descargarRepCenProx() {
		clearFieldErrors();
		
		if(!isValidSession()) {
			return "login";
		}
		
		httpServletResponse.setContentType("application/octet-stream");
		httpServletResponse.setHeader("Content-Disposition", "attachment; filename=\"ReporteCenProx.csv\"");
		try
	    {
			ServletOutputStream outputStream = httpServletResponse.getOutputStream();
			List<?> reportData = (List<?>) httpServletRequest.getSession().getAttribute("SESION_TARIFA_CON_HUB");
			lstTarifaConHub = new ArrayList<>();
			reportData.forEach(o -> lstTarifaConHub.add((Tarifa) o));
	        List<String> listReport = reportesService.getReportRedConHubAsignados(lstTarifaConHub);
	        for(String outputResult: listReport)
	        	outputStream.write(outputResult.getBytes());
	        
	        ByteArrayOutputStream baos = new ByteArrayOutputStream(); 
	        baos.writeTo(outputStream);
	        setCsvStream(new ByteArrayInputStream(baos.toByteArray()));
	        outputStream.flush();
	        outputStream.close();
	        baos.close();
	    }
	    catch(Exception e)
	    {
	        e.printStackTrace();
	    }
		
		return "expRepCenProx"; 	
	}
}