package com.liverpool.fourpl.action;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.servlet.ServletOutputStream;

import com.liverpool.fourpl.beans.guia.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Bitacora;
import com.liverpool.fourpl.beans.CambioEstatusSOMS;
import com.liverpool.fourpl.beans.CapacidadGeoApartado;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.ConciliacionFile;
import com.liverpool.fourpl.beans.EnviaGuiaZPLEWM;
import com.liverpool.fourpl.beans.EnvioIdUnico;
import com.liverpool.fourpl.beans.EnvioUnicoEstatus;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiaResponse;
import com.liverpool.fourpl.beans.Motivo;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.Rechazadas;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Respuesta3PL;
import com.liverpool.fourpl.beans.Respuesta4PL;
import com.liverpool.fourpl.beans.TipoEstatusGuia;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans.UsuarioList;
import com.liverpool.fourpl.beans.SolicitudContraGuia;
import com.liverpool.fourpl.contraguia.ObtieneSku;
import com.liverpool.fourpl.contraguia.Res;
import com.liverpool.fourpl.dao.UtilDao;
import com.liverpool.fourpl.dao.CatalogosDao;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.CentrosServiceImpl;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.ReportesService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UsuariosService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.CreatePDF;
import com.liverpool.fourpl.util.ExcelGenerator;
import com.liverpool.fourpl.util.TipoEntrega;
import com.liverpool.fourpl.util.UtilidadesBeans;
import com.liverpool.fourpl.util.Utils;



public class GuiaAction extends BaseAction {

    private static final long serialVersionUID = -5725713013504369769L;

    @Autowired
    CentrosService centrosService;
    @Autowired
    UsuariosService usuarioService;
    @Autowired
    UtilService utilService;
    @Autowired
    GuiaService guiaService;
    @Autowired
    CatalogosDao catalogos;
    @Autowired(required=false)
    @Qualifier("usuarioSingleton")
    Usuario user_emp_Recha;
    @Autowired(required=false)
    @Qualifier("centerSingleton")
    Center centroEmpres;
    @Autowired
    UtilService service_bitacora;
    @Autowired
    private TrackingService trackingService;
    @Autowired
    ReportesService reportesService;
    @Autowired
    UtilDao utilDao;

    private SolicitudGuia sol;
    private SolicitudContraGuia solContra;
    private Articulos ar;
    private String variable;
    private String tipoBusqueda;
    private String idcompuesto;
    private String empresa;
    private String centro;
    private String usuario;
    private String pl3id;
    private String fecini;
    private String fecfin;
    private String guiaID;
    private long folioID;
    private long folioIDImp;
    private String anio;
    private String mes;
    private boolean imprimeIntentos;
    private List<TipoEstatusGuia> listaTipoStatus;
	private List<EstatusBuzon> lstBitaEsta;
    private List<EstatusBuzonOMS> lstBitaEstaOMS;
	private EstatusBuzon bitEstatus;
	private String lpBTMKP;
	private Map<String, List<String>> listaImgs;
	

	//
    private boolean privAll;
    private boolean privUpdate;
    private boolean privIsAdminLiv;
    private boolean privCreate;
    private boolean privRead;
    private boolean privCanc;
    private boolean ups;
    private boolean boce;
    private boolean tiempo = false;
    private String regreso;
    private boolean isContraguia;
    private List<TipoEntrega> listEntrega;

    @Autowired(required=false)
    @Qualifier("rechazadasSingleton")
    private Rechazadas rechazadasaBean;

    private List<Rechazadas> listaRecha;

    private  String rechazadas;
    private String listaEliminar;

    private String estatusGuia = "";
    private String estatus = "";
    
    private List<ConciliacionFile> cfs;
    private String jsonFilesSelected;
    private String fileName;
    private InputStream inputStream;
    @Qualifier("centerSingleton")
	private Center center;
    private boolean bandeCentrofull = false;
    private int cantidadLP;
    private List<Articulos> articulos = new ArrayList<>();
    private Map<String, String> estatusMap;


    public String getListaEliminar() {
        return listaEliminar;
    }

    public void setListaEliminar(String listaEliminar) {
        this.listaEliminar = listaEliminar;
    }

    public List<TipoEntrega> getListEntrega() {
        return listEntrega;
    }

    public void setListEntrega(List<TipoEntrega> listEntrega) {
        this.listEntrega = listEntrega;
    }

    public List<EstatusBuzon> getLstBitaEsta() {
		return lstBitaEsta;
	}

    public List<EstatusBuzonOMS> getLstBitaEstaOMS() {
        return lstBitaEstaOMS;
    }

    public void setLstBitaEstaOMS(List<EstatusBuzonOMS> lstBitaEstaOMS) {
        this.lstBitaEstaOMS = lstBitaEstaOMS;
    }

    public void setLstBitaEsta(List<EstatusBuzon> lstBitaEsta) {
		this.lstBitaEsta = lstBitaEsta;
	}

	public EstatusBuzon getBitEstatus() {
		return bitEstatus;
	}

	public void setBitEstatus(EstatusBuzon bitEstatus) {
		this.bitEstatus = bitEstatus;
	}

	public List<TipoEntrega> listaTipoEntrega(){
        listEntrega = new ArrayList<TipoEntrega>();
        listEntrega= TipoEntrega.getTipo();
        return listEntrega;
    }
	
	public Map<String, List<String>> getListaImgs() {
		return listaImgs;
	}

	public void setListaImgs(Map<String, List<String>> listaImgs) {
		this.listaImgs = listaImgs;
	}

	public int getCantidadLP() {
		return cantidadLP;
	}

	public void setCantidadLP(int cantidadLP) {
		this.cantidadLP = cantidadLP;
	}

	public List<Articulos> getArticulos() {
			return articulos;
		}
	 
	public void setArticulos(List<Articulos> articulos) {
			this.articulos = articulos;
		}
	
	public Map<String, String> getEstatusMap() {
		return estatusMap;
	}

	public void setEstatusMap(Map<String, String> estatusMap) {
		this.estatusMap = estatusMap;
	}

    private List<Rechazadas> listaUp;
    private HashMap<String, String> lstguis_PLS;

    private SimpleDateFormat sdfEstatus = new SimpleDateFormat("yyyyMMdd");
    private SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmSS");
    private boolean acuseIniciado;

    public String initGuiaForma() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        httpServletRequest.getSession().setAttribute("SESION_CONTRGUIA", "FALSE");
        sol = new SolicitudGuia();
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);

                llenaLP();
                return "formaGuia";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }
    
    public String initGuiaFormaFFC() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        httpServletRequest.getSession().setAttribute("SESION_CONTRGUIA", "FALSE");
        sol = new SolicitudGuia();
        ar = new Articulos();
        ar.setLp(utilService.obtenerSiguienteFfcLp());

        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);

                llenaLP();
                return "formaGuiaFFC";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    public static <T> Predicate<T> distinctByKey(
            Function<? super T, ?> keyExtractor) {

        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    public String initGuiaConsulta() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        httpServletRequest.getSession().setAttribute("SESSION_MOTIVOS",null);
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
               
                llenaPermisos();
                llenaListas(strToken, empresa);
                List<Motivo> listMotivos = trackingService.getListRequest(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/motivos/listaByEmp/"+getSession().getCentroEmpresa() , getStrToken());
                List<Motivo> lisMotivosFin = listMotivos.stream()
                        .filter(distinctByKey(m -> m.getMotivoId()))
                        .collect(Collectors.toList());

                httpServletRequest.getSession().setAttribute("SESSION_MOTIVOS",lisMotivosFin);
//                 Prueba buzon 
                
                return "consultaGuia";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    @SuppressWarnings("unchecked")
    public String consutarGuias() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        httpServletRequest.getSession().setAttribute("SESION_GUIAS", null);
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_APARTADO", null);
        
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        llenaPermisos();
        llenaListas(strToken, empresa);        

        Map<String, String> params = utilService.getParametros();

        String endPConsultaGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA;
        String endPConsulIdUnico = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA;

        //String endPConsultaGuia = "http://localhost:8080/CenterApi/4pl/guia";

        Gson gson = new Gson();
        String jsonStr = new String();
        String jsonStrUnico = new String();
        ObjectMapper Obj = new ObjectMapper();
        String idUni = null;

        GuiaRequest guiaQ = new GuiaRequest();
        List<GuiaRequest> listaGuiaQ = new ArrayList<>();
        boolean banderaIdunico = false;
        //Valida tipo de busqueda
        if(variable!=null && !variable.equals("")) { //busqueda por guia, remision, referencia o lp
            String[] arregloGuias = variable.split("\\r\\n");
              
            
            if(arregloGuias.length > 1 && tipoBusqueda.toUpperCase().equals("IDUNICO")) {
            	addFieldError("errors", "Solo se permiten consultar 1 ID de seguimiento por operaci&oacute;n");
                return "consultaGuia";
            }
            if(arregloGuias.length > 10 ) {
            	addFieldError("errors", "Solo se permiten consultar hasta 10 l&iacute;neas por operaci&oacute;n");
                return "consultaGuia";
            }
//            Se valida si la busqued es por ID unico para buscar los datos y mostrar el trazo 
             if (arregloGuias.length ==  1 &&tipoBusqueda.toUpperCase().equals("IDUNICO")) {
            	 banderaIdunico = true;
            	   idUni = arregloGuias[0];
             }
            
            for (int i =0; i<arregloGuias.length;i++) {
                GuiaRequest guia = new GuiaRequest();
                guia.setTipo(tipoBusqueda.toUpperCase());
                guia.setValor(arregloGuias[i]);
                listaGuiaQ.add(guia);
            }
            endPConsultaGuia = endPConsultaGuia + "/getListaGuias";
            //endPConsultaGuia = "http://localhost:8080/CenterApi/4pl/guia/getListaGuias";
        } else { //Busqueda por centro, 3pl y/o fechas
            if(fecini==null || fecini.equals("")) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_fecini", "Fecha inicio obligatorio");
                return "consultaGuia";
            }
            if(fecfin==null || fecfin.equals("")) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_fecfin", "Fecha fin obligatorio");
                return "consultaGuia";
            }
            if((fecini!=null && fecfin!=null)) {
            	if(!fecini.substring(0, 4).equals(fecfin.substring(0, 4))) {
            		addFieldError("errors", "No se pueden realizar consultas de diferentes años");
                    return "consultaGuia";
            	}else {
            		DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyMMdd"); 
            		LocalDate fechaInicio = LocalDate.parse(fecini, formato); 
            		LocalDate fechaFin = LocalDate.parse(fecfin, formato); 
            		if(fechaFin.minusDays(30).isAfter(fechaInicio)) {
            			addFieldError("errors", "No se pueden realizar consultas mayores a 1 mes");
            			 return "consultaGuia";
            		}
            	}
            }
            //Busqueda de guias  2019
            user_emp_Recha = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String idCompuestoNew = "";
            if (idcompuesto != null && !idcompuesto.isEmpty()) {
                List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
                boolean existe = false;
                for(Center cen : lstc) {
                    if(cen.getCentroNombre().toUpperCase().equals(idcompuesto.toUpperCase())) {
                        existe = true;
                        idCompuestoNew = cen.getIdcompuesto();
                        break;
                    }
                }
                if(existe) {
                    String[] separa = idCompuestoNew.split(",");
                    empresa = separa[0];
                    centro = separa[1];
                    guiaQ.setCentro(centro);
                }else {
                    addFieldError("errors", "Centro incorrecto");
                    addFieldError("err_centro", "Seleccione un Centro v\u00e1lido de la lista");
                    return "consultaGuia";
                }
            }

            guiaQ.setEmpresa(empresa);
            guiaQ.setPl3(pl3id);
            guiaQ.setFecini(fecini);
            guiaQ.setFecfin(fecfin);
            endPConsultaGuia = endPConsultaGuia + "/getGuiasDatos";
            //endPConsultaGuia = "http://localhost:8080/CenterApi/4pl/guia/getGuiasDatos";
        }
        List<GuiaResponse> lstg = new ArrayList<GuiaResponse>();
        List<EnvioIdUnico> lstgIdUnico = new ArrayList<EnvioIdUnico>();
        List<CapacidadGeoApartado> lstApartadoEstatus = new ArrayList<>();
        
        if (variable != null && !variable.isEmpty() && "REMISION".equalsIgnoreCase(tipoBusqueda)) {
            String[] remisiones = variable.split("\\r\\n");
            for (String rem : remisiones) {
                if (rem != null && !rem.trim().isEmpty()) {
                    try {
                        List<CapacidadGeoApartado> parcial = guiaService.getApartadoID(rem.trim());
                        if (parcial != null && !parcial.isEmpty()) {
                            lstApartadoEstatus.addAll(parcial);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            httpServletRequest.getSession().setAttribute("SESION_APARTADO", lstApartadoEstatus);
        }  
        
        List<String> listEstatusEliminar = new ArrayList<>();
        if(params.containsKey("4PL.ESTATUS.ELIMINAR")) {
            listEstatusEliminar = Arrays.asList( params.get("4PL.ESTATUS.ELIMINAR").split(","));
        }else {
            listEstatusEliminar.add("CONF");
            listEstatusEliminar.add("LIPR");
        }
        Calendar calDayCur = Calendar.getInstance();
        Calendar calDayEst = Calendar.getInstance();
        ResponseJSon responseObj = null;
        ResponseJSon responseObjIUnico = null;
        if (!listaGuiaQ.isEmpty() && listaGuiaQ.size() > 0) {
            responseObj = guiaService.buscaListaGuias(listaGuiaQ, strToken, endPConsultaGuia);
        } else {
            responseObj = guiaService.buscaGuias(guiaQ, strToken, endPConsultaGuia);
        }
        
        Map<String, String> catalogoFinal = new LinkedHashMap<>();
        List<String> trazo = new ArrayList<String>();
        List<Map<String, String>> nodos = new ArrayList<>();

//      Se llena la lista de los id unicos cuando se
      if (banderaIdunico) {
          GuiaRequest idUniCons = new GuiaRequest();
          idUniCons.setValor(idUni);

    	  endPConsulIdUnico = endPConsulIdUnico + "/getGuiaEstatusIdUnico";
    	  try {
              responseObjIUnico = guiaService.buscaIdUnico(idUniCons, strToken, endPConsulIdUnico);
              List<Object> lstUnico = (List<Object>) responseObjIUnico.getData();
              
              Set<String> listaSinDuplicados = new HashSet<>();
              
              for(Object objunico : lstUnico) {
            	  EnvioIdUnico enviUnico  = new EnvioIdUnico();

            	  try {
    				jsonStrUnico = Obj.writeValueAsString(objunico);
    				
    				EnvioUnicoEstatus guiaUnico = gson.fromJson(jsonStrUnico, EnvioUnicoEstatus.class);

    	            enviUnico.setIdUnico_destino(guiaUnico.getIdUnico_destino()); // Centror del registro de id unico
    	          	enviUnico.setEstatus(guiaUnico.getGuiaEstatus4Pl());
    	          	enviUnico.setGuiaId(guiaUnico.getGuiasID());
    	          	enviUnico.setId_seguimiento(guiaUnico.getGmdeId());
    	        	enviUnico.setLp(guiaUnico.getlPIdUnico());
    	          	enviUnico.setOrigen(guiaUnico.getCentroIdOrig()); //Centro de la guia
    	          	enviUnico.setPretenencia(guiaUnico.get_3PLID());
    	          	enviUnico.setRemision(guiaUnico.getRemision());
    	          	enviUnico.setIdUnico_fecha(guiaUnico.getIdUnico_fecha());
    	          	lstgIdUnico.add(enviUnico);
    	          	
    	          	listaSinDuplicados.add(guiaUnico.getCentroIdOrig());
    	          	listaSinDuplicados.add(guiaUnico.getIdUnico_destino());
    			} catch (JsonProcessingException e) {
    				// TODO Auto-generated catch block
    				e.printStackTrace();
    			}
                 
              }
              
              List<String> listaFinal = new ArrayList<>(listaSinDuplicados);
              
              catalogoFinal = catalogos.getCatalogoCentro(listaFinal);
              
              /*for (Map.Entry<String, String> entry : catalogoFinal.entrySet()) {
            	    System.out.println("CentroID: " + entry.getKey() + " - Nombre: " + entry.getValue());
              }
              
              System.out.println("IDUnico");
              System.out.println(idUni);*/
              
              trazo = catalogos.getTrazo(idUni);
             
              for(String i : trazo) {
            	  if (i == null)
            		  continue;
            	  
            	  ObjectMapper mapper = new ObjectMapper();
            	  
            	  JsonNode root = mapper.readTree(i);
            	  
            	  JsonNode nodosNode = root.get("nodos");
            	  
            	  nodos = mapper.convertValue(
            	            nodosNode,
            	            mapper.getTypeFactory().constructCollectionType(List.class, Map.class)
            	        );
              }
              
              /*System.out.println(trazo);
              
              System.out.println("Contenido de 'nodos':");*/
              
              DateTimeFormatter entrada = DateTimeFormatter.ofPattern("yyyyMMdd");
        	  DateTimeFormatter salida  = DateTimeFormatter.ofPattern("yyyy-MM-dd");
              
              for (Map<String, String> nodo : nodos) {
                  if(nodo.get("fecsal") != null) {
                	  LocalDate fechaConvertida = LocalDate.parse(nodo.get("fecsal"), entrada);
                	  String fechaFinal = fechaConvertida.format(salida);
                	  
                	  nodo.put("fecsal", fechaFinal);
                  }
              }
              

		} catch (Exception e) {
			// TODO: handle exception
		}
      
      }else {
    	  lstgIdUnico = new ArrayList<EnvioIdUnico>();
     }
      if (lstgIdUnico.size()<0) {
          addFieldError("err_no_encontrados", "N&uacute;meros no encontrados: "+idUni.toString());
      }
      
      
        if(responseObj.getCode().equals("ERR")) {
            addFieldError("errors", responseObj.getMessage());
            if(tipoBusqueda.toLowerCase().equals("referencia") ||
                    tipoBusqueda.toLowerCase().equals("lp")) {
                try {
                    //Busca en rechazadas
                    Rechazadas re = new Rechazadas();
                    re.setRechazadasReferencia(this.variable);
                    List<Rechazadas> lstr = guiaService.rechazadasGetAll(re,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_RECHAZADAS),Constantes.GUIA_RECHAZOS_VALOR,strToken);
                    if(lstr.size()>0) {
                        addFieldError("errors", lstr.get(0).getRechazadasCausa());
                    }
                }catch(Exception ex) {
                    ex.printStackTrace();
                }
            }
            return "consultaGuia";
        }else {
            List<Object> lst = (List<Object>) responseObj.getData();
            StringBuffer noEncontrados = new StringBuffer();
            try {
                for(Object obj : lst) {
                    jsonStr = Obj.writeValueAsString(obj);
                    GuiaResponse guiaP = gson.fromJson(jsonStr, GuiaResponse.class);
                    if (guiaP.getNoEncontrado()) {
                        noEncontrados.append(guiaP.getGuiaID()+", ");
                    } else {
                        if (params.get("LLAVES.UPS").contains(guiaP.getPl3id().toUpperCase())) {
                            guiaP.setUps(true);
                        } else {
                            guiaP.setUps(false);
                        }
                        //Para las etiquetas boce

                        guiaP.setBoce(false);
                        if (guiaP.getGuiaTipoEtiqueta() != null && guiaP.getGuiaTipoEtiqueta().equals("ZPL")) {
                            guiaP.setBoce(true);
                        } else if (guiaP.getGuiaTipoEtiqueta() != null && guiaP.getGuiaTipoEtiqueta().equals("CARTA")) {
                            guiaP.setBoce(false);
                        }

                        //Intentos entrega
                        int intentosImpresion = 0;
                        int intentosReales = 0;
                        try {
                            intentosImpresion = Integer.parseInt(params.get("GUIA.INTENTOS.IMPRESION"));
                            intentosReales = Integer.parseInt(guiaP.getIntentos()) + 1;
                        } catch (Exception e) {
                        }
                        if (intentosReales > intentosImpresion) {
                            guiaP.setImprimir(false);
                        } else {
                            guiaP.setImprimir(true);
                        }

                        //validacion del mismo centro si no es admin
                        if (!getSession().getPerfilId().equals("09")) {
                            if (!guiaP.getCentro().equals(getSession().getCentroId())) {
                                guiaP.setImprimir(false);
                            }
                        }

                        calDayEst.clear();
                        guiaP.setDias("0");
                        try {
                            calDayEst.setTime(sdfEstatus.parse(guiaP.getFechaEstatusTs()));
                            long longDifMS = calDayCur.getTimeInMillis() - calDayEst.getTimeInMillis();
                            long longDias = longDifMS / (1000 * 60 * 60 * 24);
                            guiaP.setDias(String.valueOf(longDias));
                        } catch (ParseException e) {
                        }
                        guiaP.setShowEliminar(listEstatusEliminar.contains(guiaP.getEstatus3pl()) ? true : false);
                        lstg.add(guiaP);
                    }
                }
                if (!"".equals(noEncontrados.toString())) {
                    addFieldError("err_no_encontrados", "N&uacute;meros no encontrados: "+noEncontrados.toString());
                }
            } catch (IOException e) {
                e.printStackTrace();
            }  
            listaTipoStatus = guiaService.requestListaTipoEstatus(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU), getStrToken());
            httpServletRequest.getSession().setAttribute("SESION_LISTA_TIPO_ESTATUS", listaTipoStatus);
            httpServletRequest.getSession().setAttribute("SESION_GUIAS", lstg);
            httpServletRequest.getSession().setAttribute("SESION_IDUNICO", lstgIdUnico);
            httpServletRequest.getSession().setAttribute("CATALOGO_CENTROS", catalogoFinal);
            httpServletRequest.getSession().setAttribute("SESION_TRAZO", nodos);
            
            
        }
        variable = "";
        sol = null;

        return "listaGuia";
    }

    public String muestraBitacoraEstatus() {
        GuiaRequest   rg =(GuiaRequest) httpServletRequest.getSession().getAttribute("SESION_RG");
        SolicitudGuia solicitud = (SolicitudGuia) httpServletRequest.getSession().getAttribute("SOL");
        String guia = rg.getValor();
        //guia = "5405904731628702992727";
        
        if (solicitud.getExtraFields()!= null && solicitud.getExtraFields().getSistema_orden().equals("OMS")) {
            lstBitaEstaOMS = utilDao.buscaDatosGuiaBitacoraOMS(guia);
            return "listaBitacoraOMS";
        }
        else {
            lstBitaEsta = utilDao.buscaDatosGuiaBitacora(guia);
            return "listaBitaora";
        }
    }
    
    
    
     
    public String regresaGuiaEstatus() {
    	GuiaRequest   rg =(GuiaRequest) httpServletRequest.getSession().getAttribute("SESION_RG");
    	this.guiaID = rg.getValor();
        this.empresa = rg.getEmpresa();
        this.centro = rg.getCentro();       
        this.pl3id = rg.getPl3();   	
     String pag = muestraGuia();
    return pag;
  }
  
    
    public String muestraGuia() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
               
            }
        } else {
            return "login";
        }
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        llenaPermisos();
        llenaListas(strToken, empresa);

        Map<String, String> params = utilService.getParametros();

        //Busca los datos completos de la guia
        String endPointConsulta = 
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+
                Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID";
        //String endPointConsulta = "http://localhost:8073/GuiaApi/4pl/guia/getGuiaID";

        @SuppressWarnings("unchecked")
        List<Motivo> listMotivos = (List<Motivo>) httpServletRequest.getSession().getAttribute("SESSION_MOTIVOS");

        Gson gson = new Gson();
        String jsonStr = new String();
        ObjectMapper Obj = new ObjectMapper();
        GuiaRequest rg = new GuiaRequest();
        rg.setValor(this.guiaID);
        rg.setEmpresa(this.empresa);
        rg.setCentro(this.centro);
        rg.setPl3(this.pl3id);
        ResponseJSon responseObj = guiaService.buscaGuias(rg, strToken, endPointConsulta);
        httpServletRequest.getSession().setAttribute("SESION_RG", rg);
        
        if(responseObj.getCode().equals("ERR")) {
            addFieldError("errors", responseObj.getMessage());
            //return "consultaGuia";
        }else {
            List<String> listEstatusEliminar = new ArrayList<>();
            if(params.containsKey("4PL.ESTATUS.ELIMINAR")) {
                listEstatusEliminar = Arrays.asList( params.get("4PL.ESTATUS.ELIMINAR").split(","));
            }else {
                listEstatusEliminar.add("CONF");
                listEstatusEliminar.add("LIPR");
            }
            Object obj = (Object) responseObj.getData();
            try {
                jsonStr = Obj.writeValueAsString(obj);
                sol = gson.fromJson(jsonStr, SolicitudGuia.class);

                //compuesto
                @SuppressWarnings("unchecked")
                List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
                for(Center cen : lstc) {
                    if(cen.getCentroId().equals(sol.getHdr().getRemitente().getCentro())) {
                        sol.getHdr().getRemitente().setIdcompuesto(cen.getCentroNombre());
                        break;
                    }
                }

                if(params.get("LLAVES.UPS").contains(sol.getPl3().getId())) {
                    sol.getPl3().setUps(true);
                }else {
                    sol.getPl3().setUps(false);
                }
                sol.getPl3().setBoce(false);
                if (sol.getHdr().getRemitente().getTipoEtiqueta()!=null && sol.getHdr().getRemitente().getTipoEtiqueta().equals("ZPL")){
                    sol.getPl3().setBoce(true);
                }else	if (sol.getHdr().getRemitente().getTipoEtiqueta()!=null && sol.getHdr().getRemitente().getTipoEtiqueta().equals("CARTA")){
                    sol.getPl3().setBoce(false);
                }

                //Intentos entrega
                int intentosImpresion = 0;
                int intentosReales = 0;
                try {
                    if(sol.getIntentos()==null) {
                        sol.setIntentos("0");
                    }
                    intentosImpresion = Integer.parseInt(params.get("GUIA.INTENTOS.IMPRESION"));
                    intentosReales = Integer.parseInt(sol.getIntentos()) + 1;
                }catch(Exception e) {}
                //
                if(intentosReales > intentosImpresion) {
                    this.imprimeIntentos = false;
                }else {
                    this.imprimeIntentos = true;
                }

                //validacion del mismo centro si no es admin
                if(!getSession().getPerfilId().equals("09")) {
                    if(!sol.getHdr().getRemitente().getCentro().equals(getSession().getCentroId())) {
                        this.imprimeIntentos = false;
                    }
                }

                if(sol.getLstest()!=null) {
                    int intIndex = 0;
                    listaImgs = new HashMap<>();
                    for(Estatus est : sol.getLstest()) {
                        Timestamp ts = new Timestamp(est.getGuiaEstatusFecha());
                        est.setStrEstatusFecha(ts.toString());
                        
                        if (!est.getGuiaEstatusFoto().equals("")) {
                            String imgs = est.getGuiaEstatusFoto();
                            // Inicializar el HashMap (asegúrate que esté declarado como Map<String, List<String>>)
                            List<String> imagenesList = new ArrayList<>();

                            if (!imgs.contains(";")) {
                                imagenesList.add(imgs);
                            } else {
                                String[] imagenesArray = imgs.split(";");
                                for (String imagen : imagenesArray) {
                                    if (!imagen.trim().isEmpty()) {
                                        imagenesList.add(imagen);
                                    }
                                }
                            }
                            
                            // Insertamos la lista de imágenes en el HashMap usando la ID como clave
                            listaImgs.put(est.getGuiaEstatusID(), imagenesList);
                        }


                        if(est.getGuiaEstatus3PL().equals(Constantes.ESTATUS_CANCELADA)) {
                            sol.setEstatus(est.getGuiaEstatus3PL());
                        }
                        if(est.getGuiaMotivo() != null && !est.getGuiaMotivo().isEmpty()) {
                            Motivo motivo = listMotivos.stream().filter(mot -> mot.getMotivoId().equals(est.getGuiaMotivo())).findAny().orElse(null);
                            if(motivo != null) {
                                est.setGuiaMotivo(motivo.getMotivoDesc());
                            }
                        }
                        if(listEstatusEliminar.contains(est.getGuiaEstatus4PL())) {
                            try {
                                if(est.getGuiaEstatus4PL().equals("CONF")) {
                                    Estatus estLipr = sol.getLstest().stream().filter(estatus -> estatus.getGuiaEstatus4PL() != null && estatus.getGuiaEstatus4PL().equals("LIPR"))
                                            .findAny()
                                            .orElse(null);
                                    long longDifMS = 0;
                                    long longDias = 0;
                                    if(estLipr != null) {
                                        longDifMS = estLipr.getGuiaEstatusFecha() - est.getGuiaEstatusFecha();
                                    }else {
                                        longDifMS = Calendar.getInstance().getTimeInMillis() - est.getGuiaEstatusFecha();
                                    }
                                    longDias = longDifMS / (1000 * 60 * 60 * 24);
                                    est.setDias(String.valueOf(longDias));
                                }else if(est.getGuiaEstatus4PL().equals("LIPR")) {
                                    long longDifMS = 0;
                                    long longDias = 0;

                                    if(intIndex < sol.getLstest().size() -1) {
                                        Estatus estLipr = sol.getLstest().get(intIndex+1);
                                        longDifMS = estLipr.getGuiaEstatusFecha() - est.getGuiaEstatusFecha();
                                    }else {
                                        longDifMS = Calendar.getInstance().getTimeInMillis() - est.getGuiaEstatusFecha();
                                    }
                                    longDias = longDifMS / (1000 * 60 * 60 * 24);
                                    est.setDias(String.valueOf(longDias));
                                }
                            }catch(Exception e) {

                            }

                        }
                        intIndex++;
                    }
                }
                //Direcciones fecha
                if(sol.getLstdes()!=null) {
                    for(Destinatario des : sol.getLstdes()) {
                        Timestamp ts = new Timestamp(des.getFecha_entrega());
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        String strDate  = dateFormat.format(ts);
                        des.setDes_fecha_entrega(strDate);
                    }
                }
                httpServletRequest.getSession().setAttribute("SOL", sol);
            } catch (JsonProcessingException e) {
            } catch (Exception ex) {}
        }
        List<Articulos> articulos = sol.getArticulos();
        List<Articulos> newArts = new ArrayList<>();
        DecimalFormat df = new DecimalFormat("0.00");

        for (Articulos articulo : articulos) {
            Articulos nuevoArticulo = articulo;
            nuevoArticulo.setPeso(df.format(Double.parseDouble(articulo.getPeso())));
            newArts.add(nuevoArticulo);
        }
        sol.setArticulos(newArts);

        return "listaGuia";
    }

    @SuppressWarnings("unchecked")
    public String guardaGuia() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        
        //FOD2020 Recuperar para ver enq ue modulo esta  SESION_CONTRGUIA
        String contraGuia = (String) httpServletRequest.getSession().getAttribute("SESION_CONTRGUIA");
        boolean isContra = false;
        if (contraGuia.equals("TRUE")) {
        	sol.setTipoEntrega("1"); // Para el tipo de guia 1 es guia normal de contraguia
            regreso = "formaContraGuia";
            isContra = true;
        }else {
            regreso = "formaGuia";
        }
        
        
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }

        llenaPermisos();
        llenaListas(strToken, empresa);
        llenaLP();

        //para contraguias
        if(sol.getHdr().getDestinatario().getCentroIDEntrega()!=null &&
                !sol.getHdr().getDestinatario().getCentroIDEntrega().equals("") ) {
            isContra = true;
            sol.setTipoEntrega("1"); // Para el tipo de guia 1 es guia normal de contraguia
            regreso = "formaContraGuia";
        }else {
            isContra = false;
            regreso = "formaGuia";
        }

        //Validiciones
        if(!isContra) {
            if (sol.getTipoEntrega().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("errerr_tipoEntrega", "Elecci\u00f3n de Tipo de Entrega Obligatorio");
                return "regreso";
            }
        }
        if(sol.getHdr().getRemitente().getRemision() == null || sol.getHdr().getRemitente().getRemision().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_remision", "Remisi\u00f3n obligatorio");
            return regreso;
        }
        if(sol.getHdr().getRemitente().getReferencia() == null || sol.getHdr().getRemitente().getReferencia().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_referencia", "Referencia obligatorio");
            return regreso;
        }
        if(sol.getHdr().getRemitente().getReferencia().length()!=20){
            addFieldError("errors", "Longitud incorrecta Referencia");
            addFieldError("err_referencia", "Referencia debe contener 20 caracteres");
            return regreso;
        }
        if(sol.getHdr().getRemitente().getIdcompuesto() == null || sol.getHdr().getRemitente().getIdcompuesto().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_centro", "Centro obligatorio");
            return regreso;
        }
        //empresa y centro
        String idCompuestoNew = "";
        List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
        boolean existe = false;
        for(Center cen : lstc) {
            if(cen.getCentroNombre().toUpperCase().equals(sol.getHdr().getRemitente().getIdcompuesto().toUpperCase())) {
                existe = true;
                idCompuestoNew = cen.getIdcompuesto();
                break;
            }
        }
        if(existe) {
            String[] separa = idCompuestoNew.split(",");
            empresa = separa[0];
            centro = separa[1];
            sol.getHdr().getRemitente().setCentro(centro);
            sol.getHdr().getRemitente().setEmpresa(empresa);
        }else {
            empresa="";
            centro="";
            addFieldError("errors", "Centro incorrecto");
            addFieldError("err_centro", "Seleccione un Centro v\u00e1lido de la lista");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getNombre_cliente() == null || sol.getHdr().getDestinatario().getNombre_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_nombre", "Destinatario obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getEmail_cliente() == null || sol.getHdr().getDestinatario().getEmail_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_correo", "Correo obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getTel_cliente() == null || sol.getHdr().getDestinatario().getTel_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_telefono", "Tel\u00e9fono obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getCalle_cliente() == null || sol.getHdr().getDestinatario().getCalle_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_calle", "Calle obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getNum_ext_cliente() == null || sol.getHdr().getDestinatario().getNum_ext_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_ext", "Num exterior obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getColonia_cliente() == null || sol.getHdr().getDestinatario().getColonia_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_asentamiento", "Asentamiento obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getCp_cliente() == null || sol.getHdr().getDestinatario().getCp_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_cp", "CP obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getDelegacion_municipio_cliente() == null || sol.getHdr().getDestinatario().getDelegacion_municipio_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_municipio", "Municipio obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getCiudad_cliente() == null || sol.getHdr().getDestinatario().getCiudad_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_ciudad", "Ciudad obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getEstado_cliente() == null || sol.getHdr().getDestinatario().getEstado_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_estado", "Estado obligatorio");
            return regreso;
        }
        if(sol.getHdr().getDestinatario().getPais_cliente() == null || sol.getHdr().getDestinatario().getPais_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_pais", "Pa\u00eds obligatorio");
            return regreso;
        }

        //Articulos
        List<Articulos> lstar = (List<Articulos>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");
        if(lstar!=null && lstar.size()>0) {
            if(isContra && lstar.size()>1) {
                addFieldError("errors", "S\u00f3lo es posible registrar un LP");
                return regreso;
            }
            sol.setArticulos(lstar);

            //Es necesario buscar los datos del remitente para generacion de la guia
            String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get";
            Center center = new Center();
            center.setCentroEmpresa(empresa);
            center.setCentroId(centro);
            ResponseJSon responseObj = centrosService.requestCenter(center, endCentro, strToken); // obtine los datos del centro todos
            Gson gson = new Gson();
            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();
            try {
            	String plRestringido = null;
                jsonStr = Obj.writeValueAsString(responseObj.getData());
                center = gson.fromJson(jsonStr, Center.class);
                //Setea datos de remitente
                String idPeticion = Utils.formatDatePeticionGuia(new Date());
                Remitente rem = new Remitente("WEB", idPeticion, getSession().getUsuarioId(), sol.getHdr().getRemitente().getEmpresa(),
                        sol.getHdr().getRemitente().getRemision(), sol.getHdr().getRemitente().getReferencia(), "0",
                        sol.getHdr().getRemitente().getCentro(), center.getCentroNombre(), center.getCentroCalle(),
                        center.getCentroNumExt(), center.getCentroNumInt(), center.getCentroEntreCalles(),
                        center.getCentroAsentamiento(), center.getCentroMunicipio(), center.getCentroEstado(),
                        center.getCentroPais(), center.getCentroCP(), center.getCentroCorreo(), center.getCentroCiudad(),
                        center.getCentroTelefono(), center.getCentroTipoEtiqueta());
                sol.getHdr().setRemitente(rem);
                 plRestringido = (String) httpServletRequest.getSession().getAttribute("SESION_PLRESTRINGIDOS");
                 if (!(plRestringido== null)) {
                     sol.set_3plRestringidos(Arrays.asList(plRestringido.split(",")));

                 }else {
                     sol.set_3plRestringidos(Arrays.asList());
                 }
                
                //Realiza la peticion para la guia (si es 1 es por defecto, si es 2 mismo dia geo y 3 sig dia geo                       
                
                if(sol.getTipoEntrega() == null ||  sol.getTipoEntrega().isEmpty()) {
					rem.setTipo_envio("1");
                }else if(sol.getTipoEntrega().equals("2")) {
                	rem.setTipo_envio(Constantes.TIPO_ENVIO_HD0D);
				} else if (sol.getTipoEntrega().equals("3")) {
					rem.setTipo_envio(Constantes.TIPO_ENVIO_HD1D);
				}
                
                String endPointG;
                if (!isContra) {
                    if(sol.getTipoEntrega().equals("1")) {// por defecto
                        endPointG=
                        		getStrEndPoint(Constantes.PARAMETER_ENDPOINT_GUIA)
                        		//"http://localhost:8080"
                        		+ Constantes.ENDPOINT_GUIA_FACHADA
                        		+ "/generacionGuias";
                    }else {//geolocalizados
                        endPointG= 
                                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_GUIA_GEO)+
//                                "http://localhost:8080" +
                        		Constantes.ENDPOINT_GUIA_FACHADA + 
                        		"/generacionGuias";
                    }
                }else {
                    endPointG= 
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_GUIA)+
                            //"http://localhost:8080" +
                    		Constantes.ENDPOINT_GUIA_FACHADA + 
                    		"/generacionGuias";
                }


                //**para obtener el json
                ObjectMapper mapper = new ObjectMapper();
                String jsonString="";
                try {
                    jsonString = mapper.writeValueAsString(sol);
                } catch (JsonProcessingException e1) {
                    e1.getMessage();
                }

                Respuesta3PL res3 = guiaService.requestGuia(sol, endPointG, strToken);
                if(res3!=null && res3.getRespuesta()!=null && !res3.getRespuesta().equals("")) {
                    if(res3.getTipo_respuesta().equals("ERR")) {
                        addFieldError("errors", "No se pudo generar la gu\u00eda. " + res3.getRespuesta());
                    } else {
                        addFieldError("ok", res3.getRespuesta());
                        sol = new SolicitudGuia();
                        ar = new Articulos();
                        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
                    }
                } else {
                    addFieldError("errors", "Error de comunicaci\u00f3n al generar la gu\u00eda.");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            addFieldError("errors", "No se ha registrado ning\u00fan LP");
            return regreso;
        }

        llenaLP();
        return regreso;
    }

    @SuppressWarnings("unchecked")
    public String guardaGuiaFFC() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        Map<String, String> params = utilService.getParametros();
        if (strToken != null) {
            if (!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }

        regreso = "formaGuiaFFC";

        if (empresa == null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }

        llenaPermisos();
        llenaListas(strToken, empresa);
        llenaLP();

        if (sol.getTipoEntrega().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("errerr_tipoEntrega", "Elección de Tipo de Entrega Obligatorio");
            return regreso;
        }

        if (sol.getHdr().getRemitente().getRemision() == null || sol.getHdr().getRemitente().getRemision().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_remision", "Remisión obligatorio");
            return regreso;
        }

        if (sol.getHdr().getRemitente().getReferencia() == null || sol.getHdr().getRemitente().getReferencia().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_referencia", "Referencia obligatorio");
            return regreso;
        }

        if (sol.getHdr().getRemitente().getReferencia().length() != 20) {
            addFieldError("errors", "Longitud incorrecta Referencia");
            addFieldError("err_referencia", "Referencia debe contener 20 caracteres");
            return regreso;
        }

        if (sol.getHdr().getRemitente().getIdcompuesto() == null || sol.getHdr().getRemitente().getIdcompuesto().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_centro", "Centro obligatorio");
            return regreso;
        }

        String idCompuestoNew = "";
        List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
        boolean existe = false;
        for (Center cen : lstc) {
            if (cen.getCentroNombre().toUpperCase().equals(sol.getHdr().getRemitente().getIdcompuesto().toUpperCase())) {
                existe = true;
                idCompuestoNew = cen.getIdcompuesto();
                break;
            }
        }

        if (existe) {
            String[] separa = idCompuestoNew.split(",");
            empresa = separa[0];
            centro = separa[1];
            sol.getHdr().getRemitente().setCentro(centro);
            sol.getHdr().getRemitente().setEmpresa(empresa);
        } else {
            empresa = "";
            centro = "";
            addFieldError("errors", "Centro incorrecto");
            addFieldError("err_centro", "Seleccione un Centro válido de la lista");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getNombre_cliente() == null || sol.getHdr().getDestinatario().getNombre_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_nombre", "Destinatario obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getEmail_cliente() == null || sol.getHdr().getDestinatario().getEmail_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_correo", "Correo obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getTel_cliente() == null || sol.getHdr().getDestinatario().getTel_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_telefono", "Teléfono obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getCalle_cliente() == null || sol.getHdr().getDestinatario().getCalle_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_calle", "Calle obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getNum_ext_cliente() == null || sol.getHdr().getDestinatario().getNum_ext_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_ext", "Num exterior obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getColonia_cliente() == null || sol.getHdr().getDestinatario().getColonia_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_asentamiento", "Asentamiento obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getCp_cliente() == null || sol.getHdr().getDestinatario().getCp_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_cp", "CP obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getDelegacion_municipio_cliente() == null || sol.getHdr().getDestinatario().getDelegacion_municipio_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_municipio", "Municipio obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getCiudad_cliente() == null || sol.getHdr().getDestinatario().getCiudad_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_ciudad", "Ciudad obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getEstado_cliente() == null || sol.getHdr().getDestinatario().getEstado_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_estado", "Estado obligatorio");
            return regreso;
        }

        if (sol.getHdr().getDestinatario().getPais_cliente() == null || sol.getHdr().getDestinatario().getPais_cliente().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_pais", "País obligatorio");
            return regreso;
        }

        if (articulos != null && !articulos.isEmpty()) {
            httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", articulos);
        }

        List<Articulos> lstar = (List<Articulos>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");
        if (lstar != null && !lstar.isEmpty()) {
            sol.setArticulos(lstar);

            try {
                String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO) + Constantes.ENDPOINT_CENTRO + "/get";
                Center center = new Center();
                center.setCentroEmpresa(empresa);
                center.setCentroId(centro);

                ResponseJSon responseObj = centrosService.requestCenter(center, endCentro, strToken);
                Gson gson = new Gson();
                ObjectMapper Obj = new ObjectMapper();
                String jsonStr = Obj.writeValueAsString(responseObj.getData());
                center = gson.fromJson(jsonStr, Center.class);

                String idPeticion = Utils.formatDatePeticionGuia(new Date());
                Remitente rem = new Remitente(
                    "WEB", idPeticion, getSession().getUsuarioId(),
                    sol.getHdr().getRemitente().getEmpresa(),
                    sol.getHdr().getRemitente().getRemision(),
                    sol.getHdr().getRemitente().getReferencia(), "0",
                    sol.getHdr().getRemitente().getCentro(), center.getCentroNombre(),
                    center.getCentroCalle(), center.getCentroNumExt(), center.getCentroNumInt(),
                    center.getCentroEntreCalles(), center.getCentroAsentamiento(),
                    center.getCentroMunicipio(), center.getCentroEstado(),
                    center.getCentroPais(), center.getCentroCP(), center.getCentroCorreo(),
                    center.getCentroCiudad(), center.getCentroTelefono(),
                    center.getCentroTipoEtiqueta()
                );
              
                if (sol.getTipoEntrega() == null || sol.getTipoEntrega().isEmpty()) {
                    rem.setTipo_envio("1");
                } else if (sol.getTipoEntrega().equals("2")) {
                    rem.setTipo_envio(Constantes.TIPO_ENVIO_HD0D);
                } else if (sol.getTipoEntrega().equals("3")) {
                    rem.setTipo_envio(Constantes.TIPO_ENVIO_HD1D);
                }

                sol.getHdr().setRemitente(rem);
                // Se set la bandera de FFC Fulfiment para poder generar la guia con la red fulfiment
				sol.getHdr().getRemitente().setTipo_envio(params.get("TIPO.ENVIO.FULFILLMENT"));

                String endPointG;

                if ("1".equals(sol.getTipoEntrega())) {
                    endPointG = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_GUIA)
                               + Constantes.ENDPOINT_GUIA_FACHADA + "/generacionGuias";
                } else {
                    endPointG = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_GUIA_GEO)
                               + Constantes.ENDPOINT_GUIA_FACHADA + "/generacionGuias";
                }


                Respuesta3PL res3 = guiaService.requestGuia(sol, endPointG, strToken);
                if (res3 != null && res3.getRespuesta() != null && !res3.getRespuesta().equals("")) {
                    if (res3.getTipo_respuesta().equals("ERR")) {
                        addFieldError("errors", "No se pudo generar la guía. " + res3.getRespuesta());
                    } else {
                        addFieldError("ok", res3.getRespuesta());
                        sol = new SolicitudGuia();
                        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
                        String siguienteLp = utilService.obtenerSiguienteFfcLp();
                        ar = new Articulos();
                        ar.setLp(siguienteLp);
                    }
                } else {
                    addFieldError("errors", "Error de comunicación al generar la guía.");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            addFieldError("errors", "No se ha registrado ningún LP");
            return regreso;
        }

        llenaLP();
        return regreso;
    }

    
    public String guardaGuiaDevolBTMKP () {
        clearFieldErrors();
        
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken == null || !isValidSession()) {
            return "login";
        }
        
        List<?> lstArt = (List<?>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");
        if(lstArt == null || lstArt.size() == 0) {
            addFieldError("errors", "No se ha consultado ning&uacute;n n&uacute;mero de orden");
            return "formaDevolBTMKP";
        }
        
        if(lstArt.size() > 1) {
            addFieldError("errors", "S\u00f3lo es posible registrar un LP");
            return "formaDevolBTMKP";
        }
        
        if(StringUtils.isEmpty(sol.getBigTicketMKP().getNumPzs())) {
            addFieldError("errors", "Ingrese el n&uacute;mero de piezas o bultos");
            return "formaDevolBTMKP";
        }
        
        if(StringUtils.isEmpty(sol.getBigTicketMKP().getRemision())) {
            addFieldError("errors", "Ingrese un valor para la remisi&oacute;n");
            return "formaDevolBTMKP";
        }
        
        Map<String, String> mapParam = utilService.getParametros();
        
        List<Articulos> lst = new ArrayList<Articulos>(); 
        lstArt.forEach(art -> lst.add((Articulos) art));
        
        sol.setHdr(new Hdr());
        sol.setArticulos(lst);
        
        String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get";
        Center center = new Center();
        center.setCentroEmpresa(getSession().getCentroEmpresa());
        center.setCentroId(getSession().getCentroId());
        ResponseJSon responseObj = centrosService.requestCenter(center, endCentro, strToken);
        
        String jsonStr = JsonHelper.toJson(responseObj.getData());
        center = JsonHelper.fromJson(jsonStr, Center.class);
        
        String idPeticion = Utils.formatDatePeticionGuia(new Date());
        
        String referncia = sol.getBigTicketMKP().getNumOrd()+ ((Articulos)lstArt.get(0)).getLp();
        
        Remitente rem = new Remitente("WEB", idPeticion, getSession().getUsuarioId(), getSession().getCentroEmpresa(),
                sol.getBigTicketMKP().getNumOrd(), referncia, "0",
                center.getCentroId(), center.getCentroNombre(), center.getCentroCalle(),
                center.getCentroNumExt(), center.getCentroNumInt(), center.getCentroEntreCalles(),
                center.getCentroAsentamiento(), center.getCentroMunicipio(), center.getCentroEstado(),
                center.getCentroPais(), center.getCentroCP(), center.getCentroCorreo(), center.getCentroCiudad(),
                center.getCentroTelefono(), center.getCentroTipoEtiqueta());
        
        rem.setTipo_envio_mktp("DevMKP-BT");
        
        sol.getHdr().setRemitente(rem);
        
        Destinatario dest = new Destinatario();
        dest.setNombre_cliente(mapParam.get("BT_MKP_DEST_NOM"));
        dest.setEmail_cliente(mapParam.get("BT_MKP_DEST_EMAIL"));
        dest.setTel_cliente(mapParam.get("BT_MKP_DEST_TEL"));
        dest.setCalle_cliente(mapParam.get("BT_MKP_DEST_CALLE"));
        dest.setNum_ext_cliente(mapParam.get("BT_MKP_DEST_NUM_EXT"));
        dest.setDelegacion_municipio_cliente(mapParam.get("BT_MKP_DEST_DEL"));
        dest.setEstado_cliente(mapParam.get("BT_MKP_DEST_EDO"));
        dest.setPais_cliente(mapParam.get("BT_MKP_DEST_PAIS"));
        dest.setCp_cliente(mapParam.get("BT_MKP_DEST_CP"));
        
        sol.getHdr().setDestinatario(dest);
        
        String endPoint= 
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_GUIA)
//                "http://localhost:8013"
                + Constantes.ENDPOINT_GUIA 
                + "/solicitudGuia";
        
        Respuesta3PL res = guiaService.requestGuia(sol, endPoint, strToken);
        if(res!=null && res.getRespuesta()!=null && !res.getRespuesta().equals("")) {
            if(res.getTipo_respuesta().equals("ERR")) {
                addFieldError("errors", "No se pudo generar la gu\u00eda. " + res.getRespuesta());
            } else {
                addFieldError("ok", res.getRespuesta());
                sol = new SolicitudGuia();
                ar = new Articulos();
                httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
            }
        } else {
            addFieldError("errors", "Error de comunicaci\u00f3n al generar la gu\u00eda.");
        }
        
        return "formaDevolBTMKP";
    }

    @SuppressWarnings("unchecked")
    public String agregaArticulo() {
        String regreso = "formaGuia";
        boolean isContra = false;
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }

        llenaPermisos();
        llenaListas(strToken, empresa);

        //para contraguias
        if(isContraguia) {
            isContra = true;
            regreso = "formaContraGuia";
        }else {
            llenaLP();
        }
		String cen  = null;
		cen = sol.getHdr().getRemitente().getIdcompuestofulfillment();
		  if(cen==null || cen.equals("")|| cen.isEmpty()) { //busqueda por guia, remision, referencia o lp
		        bandeCentrofull = false;
	        }else{
		        bandeCentrofull = true;
	        }

        //Validaciones
        if(ar.getLp() == null || ar.getLp().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_lp", "LP obligatorio");
            return regreso;
        }
        if(isContra) {
            //Validaciones agregar lp para contraguias
            if(ar.getUnidad_medida_peso() == null || ar.getUnidad_medida_peso().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_medpeso", "Unidad de peso obligatorio");
                return regreso;
            }
            if(ar.getUnidad_medida_dimension() == null || ar.getUnidad_medida_dimension().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_meddim", "Unidad de dimensi\u00f3n obligatorio");
                return regreso;
            }
            if(ar.getPeso() == null || ar.getPeso().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_peso", "Peso obligatorio");
                return regreso;
            }
            if(ar.getLargo() == null || ar.getLargo().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_largo", "Largo obligatorio");
                return regreso;
            }
            if(ar.getAncho() == null || ar.getAncho().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_ancho", "Ancho obligatorio");
                return regreso;
            }
            if(ar.getAlto() == null || ar.getAlto().isEmpty()) {
                addFieldError("errors", "Capture campos obligatorios");
                addFieldError("err_alto", "Alto obligatorio");
                return regreso;
            }
            if(ar.getPrecio() == null || ar.getPrecio().isEmpty()) {
                ar.setPrecio("0");
            }
        }

        List<Articulos> lstar = (List<Articulos>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");
        if(lstar!=null && lstar.size()>0) {
            Articulos atem = lstar.stream().filter(arti -> arti.getLp().compareTo(ar.getLp()) == 0).findAny().orElse(null);
            if(atem != null) {
                if(isContra) {
                    lstar.remove(atem);
                }else {
                    addFieldError("errors", "LP ya fu\u00e9 agregado");
                    addFieldError("err_lp", "LP ya fu\u00e9 agregado");
                    return regreso;
                }
            }
        } else {
            lstar = new ArrayList<Articulos>();
        }
        lstar.add(ar);
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);
        ar = new Articulos();
        llenaLP();
        return regreso;
    }

    @SuppressWarnings("unchecked")
    public String eliminaArticulo() {
        String regreso = "formaGuia";
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        //para contraguias
        if(sol.getHdr().getDestinatario().getCentroIDEntrega()!=null &&
                !sol.getHdr().getDestinatario().getCentroIDEntrega().equals("") ) {
            regreso = "formaContraGuia";
        }

        llenaPermisos();
        llenaListas(strToken, empresa);
        llenaLP();

        if(ar.getLp() == null || ar.getLp().isEmpty()) {
            addFieldError("errors", "Sin LP");
            return regreso;
        }

        List<Articulos> lstar = (List<Articulos>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");
        if(lstar!=null && lstar.size()>0) {
            Articulos atem = lstar.stream().filter(arti -> arti.getLp().compareTo(ar.getLp()) == 0).findAny().orElse(null);
            if(atem != null) {
                lstar.remove(atem);
                httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);
                ar = new Articulos();
            }
        } else {
            lstar = new ArrayList<Articulos>();
            httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);
        }
        llenaLP();
        return regreso;
    }
    
    @SuppressWarnings("unchecked")
    public String eliminaArticuloFFC() {
        String regreso = "formaGuiaFFC";
        clearFieldErrors();

        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if (strToken != null) {
            if (!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }

        if (empresa == null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }

        llenaPermisos();
        llenaListas(strToken, empresa);

        if (ar.getLp() == null || ar.getLp().isEmpty()) {
            addFieldError("errors", "Sin LP");
            return regreso;
        }

        try {
            List<Articulos> lstar = (List<Articulos>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");

            if (lstar != null && !lstar.isEmpty()) {
                Articulos atem = lstar.stream()
                    .filter(arti -> arti.getLp().equals(ar.getLp()))
                    .findFirst()
                    .orElse(null);

                if (atem != null) {
                    lstar.remove(atem);
                    String primerLp = lstar.get(0).getLp();
                    int baseSufijo = Integer.parseInt(primerLp.substring(3));

                    for (int i = 0; i < lstar.size(); i++) {
                        String nuevoLp = String.format("FFC%07d", baseSufijo + i);
                        lstar.get(i).setLp(nuevoLp);
                    }

                    httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);
                    addFieldError("ok", "LP borrado correctamente");

                } else {
                    addFieldError("errors", "No se encontró el LP a eliminar");
                }

            } else {
                addFieldError("errors", "No hay artículos para eliminar");
            }
            String siguienteLp;
            if (lstar != null && !lstar.isEmpty()) {
                String ultimoLp = lstar.get(lstar.size() - 1).getLp();
                int nuevoSufijo = Integer.parseInt(ultimoLp.substring(3)) + 1;
                siguienteLp = String.format("FFC%07d", nuevoSufijo);
            } else {
                siguienteLp = utilService.obtenerSiguienteFfcLp();
            }

            ar = new Articulos();
            ar.setLp(siguienteLp);
            llenaLP();

        } catch (Exception ex) {
            ex.printStackTrace();
            addFieldError("errors", "No se puede eliminar LP");
        }

        return regreso;
    }
    
    @SuppressWarnings("unchecked")
    public String agregaArticuloFFC() {
        String regreso = "formaGuiaFFC";
        clearFieldErrors();

        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if (strToken != null) {
            if (!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }

        if (empresa == null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }

        llenaPermisos();
        llenaListas(strToken, empresa);
        llenaLP(); 

        String cen = sol.getHdr().getRemitente().getIdcompuestofulfillment();
        bandeCentrofull = (cen != null && !cen.isEmpty());

        if (ar.getLp() == null || ar.getLp().isEmpty()) {
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_lp", "LP obligatorio");
            return regreso;
        }

        List<Articulos> lstar = (List<Articulos>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");
        if (lstar == null) {
            lstar = new ArrayList<>();
        }

        if (cantidadLP <= 0) {
            cantidadLP = 1;
        }
        
        if (cantidadLP > 50) {
            addFieldError("errors", "No puedes ingresar más de 50 LP's");
            return regreso;
        }

        String lpBase;

     if (ar != null && ar.getLp() != null && !ar.getLp().isEmpty()) {
         lpBase = ar.getLp(); 
     } else {
         lpBase = utilService.obtenerSiguienteFfcLp();
     }

     int sufijoBase = Integer.parseInt(lpBase.substring(3));


        for (int i = 0; i < cantidadLP; i++) {
            Articulos copia = new Articulos();
            String lpGenerado = String.format("FFC%07d", sufijoBase + i);
            copia.setLp(lpGenerado);

            copia.setUnidad_medida_peso(ar.getUnidad_medida_peso());
            copia.setUnidad_medida_dimension(ar.getUnidad_medida_dimension());
            copia.setPeso(ar.getPeso());
            copia.setLargo(ar.getLargo());
            copia.setAncho(ar.getAncho());
            copia.setAlto(ar.getAlto());
            copia.setPrecio(ar.getPrecio());

            lstar.add(copia);
        }

        ar.setLp(String.format("FFC%07d", sufijoBase + cantidadLP));

        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);

        addFieldError("ok", "Se agregaron correctamente " + cantidadLP + " LP" + (cantidadLP > 1 ? "s" : "") + ".");

        llenaLP();
        return regreso;
    }



    
    @SuppressWarnings("unchecked")
    public String eliminaBTMKPArticulo() {
        String regreso = "formaDevolBTMKP";
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken == null || !isValidSession()) {
            return "login";
        }

        if(lpBTMKP == null || lpBTMKP.isEmpty()) {
            addFieldError("errors", "Sin LP");
            return regreso;
        }

        List<Articulos> lstar = (List<Articulos>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");
        if(lstar!=null && lstar.size() > 1) {
            lstar = lstar.stream().filter(a -> a.getLp().compareTo(lpBTMKP) != 0).collect(Collectors.toList());
        } else {
            addFieldError("errors", "Se necesita al menos un LP para generar la devoluci&oacute;n");
        }
        
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);
        
        return regreso;
    }

    @SuppressWarnings("unchecked")
    public String editarArticulo() {
        String regreso = "formaContraGuia";
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        //para contraguias
        if(sol.getHdr().getDestinatario().getCentroIDEntrega()!=null &&
                !sol.getHdr().getDestinatario().getCentroIDEntrega().equals("") ) {
            regreso = "formaContraGuia";
        }

        llenaPermisos();
        llenaListas(strToken, empresa);

        if(ar.getLp() == null || ar.getLp().isEmpty()) {
            addFieldError("errors", "Sin LP");
            return regreso;
        }

        List<Articulos> lstar = (List<Articulos>) httpServletRequest.getSession().getAttribute("SESION_ARTICULOS");
        if(lstar!=null && lstar.size()>0) {
            Articulos atem = lstar.stream().filter(arti -> arti.getLp().compareTo(ar.getLp()) == 0).findAny().orElse(null);
            if(atem != null) {
                ar = new Articulos();
                ar.setLp(atem.getLp());
                ar.setAlto(atem.getAlto());
                ar.setAncho(atem.getAncho());
                ar.setLargo(atem.getLargo());
                ar.setPeso(atem.getPeso());
                ar.setUnidad_medida_dimension(atem.getUnidad_medida_dimension());
                ar.setUnidad_medida_peso(atem.getUnidad_medida_peso());
            }
        } else {
            lstar = new ArrayList<Articulos>();
            httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);
        }
        return regreso;
    }
    private void llenaLP() {
        if (ar == null) {
            ar = new Articulos();
        }

        if (ar.getLp() == null || ar.getLp().isEmpty()) {
            ar.setLp("");
        }

        ar.setUnidad_medida_peso("KG");
        ar.setUnidad_medida_dimension("CM");

        if (ar.getPeso() == null || ar.getPeso().isEmpty()) ar.setPeso("1");
        if (ar.getAlto() == null || ar.getAlto().isEmpty()) ar.setAlto("10");
        if (ar.getLargo() == null || ar.getLargo().isEmpty()) ar.setLargo("10");
        if (ar.getAncho() == null || ar.getAncho().isEmpty()) ar.setAncho("10");
    }
    

    @SuppressWarnings("unchecked")
    private void llenaPermisos() {
        //Privilegios
        Privilegios priv = null;
        List<Privilegios> lstp = (List<Privilegios>) httpServletRequest.getSession().getAttribute("SESION_PRIVILEGIOS");
        //ALL
        priv = new Privilegios(getSession().getPerfilId(),
                Constantes.PRIVILEGIOS_MODULO_GUIA,
                Constantes.OPERACION_ALL);
        privAll = Utils.tienePrivilegio(lstp, priv);
        //UPDATE
        priv = new Privilegios(getSession().getPerfilId(),
                Constantes.PRIVILEGIOS_MODULO_GUIA,
                Constantes.OPERACION_UPDATE);
        privUpdate = Utils.tienePrivilegio(lstp, priv);
        //IsAdminLiv
        privIsAdminLiv = isAdmin();
        //CREATE
        priv = new Privilegios(getSession().getPerfilId(),
                Constantes.PRIVILEGIOS_MODULO_GUIA,
                Constantes.OPERACION_CREATE);
        privCreate = Utils.tienePrivilegio(lstp, priv);

        if (privCreate == false) {

            priv = new Privilegios(getSession().getPerfilId(), // FOD2021
                    Constantes.PRIVILEGIOS_MODULO_GUIA,
                    Constantes.OPERACION_CREATE_ACUSE);
            privCreate = Utils.tienePrivilegio(lstp, priv);
        }
        if (privCreate == false) {

            priv = new Privilegios(getSession().getPerfilId(), // FOD2021
                    Constantes.PRIVILEGIOS_MODULO_GUIA,
                    Constantes.OPERACION_CREATE_CONTRAGUIA);
            privCreate = Utils.tienePrivilegio(lstp, priv);
        }

        //READ
        priv = new Privilegios(getSession().getPerfilId(),
                Constantes.PRIVILEGIOS_MODULO_GUIA,
                Constantes.OPERACION_READ);
        privRead = Utils.tienePrivilegio(lstp, priv);

        //Cancela
        priv = new Privilegios(getSession().getPerfilId(),
                Constantes.PRIVILEGIOS_MODULO_GUIA,
                Constantes.OPERACION_DELETE);
        privCanc = Utils.tienePrivilegio(lstp, priv);

        //Se aprovecha para llenar lista de tipos de entrega para incluir geolocalizacos
        listaTipoEntrega();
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
        llenaPermisos();
        llenaListas(strToken, empresa);

        return regreso;
    }

    public String  buscaUsuariosCombo() {
        String ret = "acuse";
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        llenaPermisos();
        llenaListas(strToken, empresa);
        this.getEstatusAcuse(strToken);
        try {
            user_emp_Recha = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            String idCompuestoNew = "";
            if (idcompuesto == null || idcompuesto.isEmpty()) {
                empresa = user_emp_Recha.getCentroEmpresa();
            } else {
                @SuppressWarnings("unchecked")
                List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
                boolean existe = false;
                for(Center cen : lstc) {
                    if(cen.getCentroNombre().toUpperCase().equals(idcompuesto.toUpperCase())) {
                        existe = true;
                        idCompuestoNew = cen.getIdcompuesto();
                        break;
                    }
                }
                if(existe) {
                    String[] separa = idCompuestoNew.split(",");
                    empresa = separa[0];
                    centro = separa[1];
                }else {
                    addFieldError("errors", "Centro incorrecto");
                    addFieldError("err_centro", "Seleccione un Centro v\u00e1lido de la lista");
                    return "acuse";
                }
            }

            String endUsu = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_USU);

            Usuario us = new Usuario();
            us.setCentroEmpresa(empresa);
            List<UsuarioList> nlstusl = new ArrayList<UsuarioList>();
            List<UsuarioList> lstusl = usuarioService.getUsuarioByEmp(us, endUsu, strToken);

            for(UsuarioList ul : lstusl) {
                if(centro.equals(ul.getCentroId())) {
                    nlstusl.add(ul);
                }
            }

            httpServletRequest.getSession().setAttribute("SESION_USUARIOS_LIST", nlstusl);
        }catch(Exception ex) {
            ex.getMessage();
        }
        return ret;
    }

    public String consultaTrazabilidad() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        //
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        llenaPermisos();
        this.llenaListas(strToken, empresa);
        Map<String, String> mapParam = utilService.getParametros();

        //Obtiene el XML
        String xmlRequest = Utils.getXMLTrazabilidad(sol.getHdr().getRemitente().getRemision());
        String xmlRequestEMH = Utils.getOVREMHRequest(sol.getHdr().getRemitente().getRemision());
        String xmlRequestEMD = Utils.getOVREMDRequest(sol.getHdr().getRemitente().getRemision());

        //Busca los datos de la captura
        try {
            String xmlResponse = utilService.consultaTrazabilidad(xmlRequest, mapParam.get("BROKER.ENDPOINT.TRAZABILIDAD"));
            String xmlResponseEMH = utilService.consultaTrazabilidad(xmlRequestEMH, mapParam.get("BROKER.ENDPOINT.REMISIONESAV"));
            String xmlResponseEMD = utilService.consultaTrazabilidad(xmlRequestEMD, mapParam.get("BROKER.ENDPOINT.REMISIONESAV"));

            //Solo CP
            Destinatario desCP = Utils.obtieneDatosRemitente(xmlResponse);

            //Interpreta Response destinatario
            Destinatario des = Utils.obtieneDatosEMH(xmlResponseEMH);
            if(des!=null) {
                des.setCp_cliente(desCP.getCp_cliente());
                des.setPais_cliente("MEXICO");
            }
            sol.getHdr().setDestinatario(des);

            //Interpreta Response lps
            List<Articulos> lstar = Utils.obtieneLPsEMD(xmlResponseEMD);
            httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);
            
            GuiaRequest guiaR = new GuiaRequest();
            guiaR.setTipo("REMISION");
            guiaR.setValor(sol.getHdr().getRemitente().getRemision());
            
            if(hasPrivilege("Guia", "DEVOL_SBB") || hasPrivilege("Guia", "ALL")) {
                String endPGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiasByValor";
                ResponseJSon responseObj = guiaService.buscaGuias(guiaR, strToken, endPGuia);
                if(responseObj.getCode().equals("ERR")) {
                    addFieldError("errors", "Error buscando remision : " + responseObj.getMessage());
                }else {
                    List<?> lst = (List<?>) responseObj.getData();
                    if(lst.size() > 0) {
                        String jsonStr = JsonHelper.toJson(lst.get(0));
                        GuiaResponse guiaP = JsonHelper.fromJson(jsonStr, GuiaResponse.class);
                        solContra =  new SolicitudContraGuia();
                        solContra.setEmpresa(guiaP.getEmpresa());
                        solContra.setGuiaId(guiaP.getGuiaID());
                        solContra.setCentroOrigen(guiaP.getCentro());
                        solContra.setPlId(guiaP.getPl3id());
                    }
                }
            }

        }catch(Exception ex) {
            addFieldError("errors", "Error consultando remision : " + ExceptionUtils.getRootCauseMessage(ex));
        }
        return "formaGuia";
    }
    
    public String consultaTrazabilidadFFC() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        //
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        llenaPermisos();
        this.llenaListas(strToken, empresa);
        Map<String, String> mapParam = utilService.getParametros();

        //Obtiene el XML
        String xmlRequest = Utils.getXMLTrazabilidad(sol.getHdr().getRemitente().getRemision());
        String xmlRequestEMH = Utils.getOVREMHRequest(sol.getHdr().getRemitente().getRemision());
        String xmlRequestEMD = Utils.getOVREMDRequest(sol.getHdr().getRemitente().getRemision());

        //Busca los datos de la captura
        try {
            String xmlResponse = utilService.consultaTrazabilidad(xmlRequest, mapParam.get("BROKER.ENDPOINT.TRAZABILIDAD"));
            String xmlResponseEMH = utilService.consultaTrazabilidad(xmlRequestEMH, mapParam.get("BROKER.ENDPOINT.REMISIONESAV"));
            String xmlResponseEMD = utilService.consultaTrazabilidad(xmlRequestEMD, mapParam.get("BROKER.ENDPOINT.REMISIONESAV"));

            //Solo CP
            Destinatario desCP = Utils.obtieneDatosRemitente(xmlResponse);

            //Interpreta Response destinatario
            Destinatario des = Utils.obtieneDatosEMH(xmlResponseEMH);
            if(des!=null) {
                des.setCp_cliente(desCP.getCp_cliente());
                des.setPais_cliente("MEXICO");
            }
            sol.getHdr().setDestinatario(des);

            //Interpreta Response lps
            List<Articulos> lstar = Utils.obtieneLPsEMDFFC(xmlResponseEMD, httpServletRequest);
            httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", lstar);

            String lpWarning = (String) httpServletRequest.getSession().getAttribute("LP_WARNING");
            if (lpWarning != null) {
                addFieldError("errors", "Esta remision no pertenece a una Guia FFC");
                httpServletRequest.getSession().removeAttribute("LP_WARNING");
            }
            
            GuiaRequest guiaR = new GuiaRequest();
            guiaR.setTipo("REMISION");
            guiaR.setValor(sol.getHdr().getRemitente().getRemision());
            
            if(hasPrivilege("Guia", "DEVOL_SBB") || hasPrivilege("Guia", "ALL")) {
                String endPGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiasByValor";
                ResponseJSon responseObj = guiaService.buscaGuias(guiaR, strToken, endPGuia);
                if(responseObj.getCode().equals("ERR")) {
                    addFieldError("errors", "Error buscando remision : " + responseObj.getMessage());
                }else {
                    List<?> lst = (List<?>) responseObj.getData();
                    if(lst.size() > 0) {
                        String jsonStr = JsonHelper.toJson(lst.get(0));
                        GuiaResponse guiaP = JsonHelper.fromJson(jsonStr, GuiaResponse.class);
                        solContra =  new SolicitudContraGuia();
                        solContra.setEmpresa(guiaP.getEmpresa());
                        solContra.setGuiaId(guiaP.getGuiaID());
                        solContra.setCentroOrigen(guiaP.getCentro());
                        solContra.setPlId(guiaP.getPl3id());
                    }
                }
            }

        }catch(Exception ex) {
            addFieldError("errors", "Error consultando remision : " + ExceptionUtils.getRootCauseMessage(ex));
        }
        return "formaGuiaFFC";
    }


    /*----------------------------------Rechazadas-----------------------------------------------------------*/
    private List<Boolean> cont;

    public  String consultaRechazadas(){
        clearFieldErrors();
        //SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }

        if (isValidSession()) {
            listaRecha= new ArrayList<Rechazadas>();
            String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            user_emp_Recha = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
            rechazadasaBean= new Rechazadas();
            try {
                if((fecini==null || fecini.isEmpty()) && (variable==null || variable.isEmpty())) {
                    addFieldError("errors", "Debe seleccionar alg\u00fan criterio de b\u00fasqueda");
                    httpServletRequest.getSession().setAttribute("LISTA_RECHAZADAS", null);
                }else {
                    rechazadasaBean.setRechazadasRemision(this.variable);
                    rechazadasaBean.setCentroEmpresa(empresa);
                    rechazadasaBean.setRechazadasTS(fecini);
                    rechazadasaBean.setRechazadasIdTran(fecini);
                    listaRecha = guiaService.rechazadasGetAll(rechazadasaBean,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_RECHAZADAS),Constantes.GUIA_RECHAZADASGETbBYEMPRE,authHeader);
                    if(listaRecha.size()<=0) {
                        addFieldError("errors", "No se encontr\u00f3 informaci\u00f3n.");
                    }
                    httpServletRequest.getSession().setAttribute("LISTA_RECHAZADAS",listaRecha);
                }
            } catch (Exception e) {
                service_bitacora.guardarBitacora(Utils.newBitacora(user_emp_Recha.getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_GUIA, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
            }
        }else {
            return "login";
        }
        return "rechazadas";
    }

    public  String initRechazadas(){
        if (!isValidSession()) {
            return "login";
        }
        clearFieldErrors();
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        return "rechazadas";
    }


    /*-----------------------UpdateRechazadas------------------------------------*/
    public String updateRechazadas() {

        listaUp = new ArrayList<Rechazadas>();
        rechazadasaBean= new Rechazadas();
        user_emp_Recha = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
        String user = user_emp_Recha.getUsuarioNombre();

        String rechazada="";
        if(rechazadas!=null && !rechazadas.equals("")) {
            String[] rech= rechazadas.split(",");
            for (int i=0; i < rech.length; i++) {
                String[] rencha = rech[i].split(";");
                rechazadasaBean = new Rechazadas();
                rechazadasaBean.set_3plID(rencha[0].trim());
                rechazadasaBean.setCentroID(rencha[1].trim());
                rechazadasaBean.setCentroEmpresa(rencha[2].trim());
                rechazadasaBean.setRechazadasIdTran(rencha[3].trim());
                rechazadasaBean.setRechazadasRemision(rencha[4].trim());
                rechazadasaBean.setRechazadasReferencia(rencha[5].trim());

                rechazadasaBean.setRechazadasIDModif(user_emp_Recha.getUsuarioId());

                ResponseJSon responseJSonrecahUpdate = guiaService.requesRechazadas(rechazadasaBean, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_RECHAZADAS)+Constantes.ENDPOINT_CONSULTA_GUIA + "/updateGuiasRechazadas", getStrToken());

                if (responseJSonrecahUpdate.getCode().compareTo("ERR") == 0) {
                    addFieldError("errors", responseJSonrecahUpdate.getMessage());
                    service_bitacora.guardarBitacora(Utils.newBitacora(user,Constantes.PRIVILEGIOS_MODULO_GUIA, responseJSonrecahUpdate.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                    // Mensaje de error
                    System.out.println("Error....." + responseJSonrecahUpdate.getMessage());
                }else {
                    addFieldError("OK", responseJSonrecahUpdate.getMessage());
                }
            }
        }
        rechazada = initRechazadas();
        return rechazada;
    }


    public String consultaGuiasFromIndicadores() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAS", null);
        if(strToken != null) {
            if(isValidSession()) {
                String idCompuestoNew = "";
                llenaPermisos();
                llenaListas(strToken, empresa);
                Map<String, String> params = utilService.getParametros();
                //
                GuiaRequest gr = new GuiaRequest();

                if(centro!=null && !centro.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
                    boolean existe = false;
                    for(Center cen : lstc) {
                        if(cen.getCentroId().toUpperCase().equals(centro.toUpperCase())) {
                            existe = true;
                            idCompuestoNew = cen.getIdcompuesto();
                            break;
                        }
                    }
                    if(existe) {
                        String[] separa = idCompuestoNew.split(",");
                        empresa = separa[0];
                        centro = separa[1];
                    }
                }
                gr.setEmpresa(empresa);
                gr.setCentro(centro);
                gr.setPl3(pl3id);
                //
                String tiposEstatus = "";
                String tipo = "";
                if(variable.equals("ASIGNADA")) {
                    tipo = params.get("ASIGNADA");
                } else if(variable.equals("ENRUTA")) {
                    tipo = params.get("EN RUTA");
                } else if(variable.equals("ENTREGADA")) {
                    tipo = params.get("ENTREGADA");
                } else if(variable.equals("NOEXITOSA")) {
                    tipo = params.get("NO EXITOSA");
                } else if(variable.equals("RETORNADA")) {
                    tipo = params.get("RETORNADA");
                }else if(variable.equals("IMPRESA")) {
                    tipo = params.get("OTRO ESTATUS 1");
                }else if(variable.equals("CANCELADA")) {
                    tipo = params.get("OTRO ESTATUS 2");
                }
                String[] atipo = tipo.split(",");
                for(String t : atipo) {
                    tiposEstatus = tiposEstatus + "'" + t + "',";
                }
                try {
                    tiposEstatus = tiposEstatus.substring(0, tiposEstatus.length()-1);
                }catch(Exception ex) {}
                gr.setTipo(tiposEstatus);

                if(fecini!=null && !fecini.isEmpty()) {
                    gr.setFecini(fecini);
                    gr.setFecfin(fecini);
                } else {
                    Calendar calInicio = Calendar.getInstance();
                    if(anio!=null && !anio.equals(""))
                        calInicio.set(Integer.parseInt(anio), Integer.parseInt(mes)-1, 1);
                    else
                        calInicio.set(Calendar.getInstance().get(Calendar.YEAR), Integer.parseInt(mes)-1, 1);

                    calInicio.set(Calendar.DAY_OF_MONTH,1);
                    Calendar calFin = Calendar.getInstance();
                    if(anio!=null && !anio.equals(""))
                        calFin.set(Integer.parseInt(anio), Integer.parseInt(mes)-1, calFin.getActualMaximum(Calendar.DAY_OF_MONTH));
                    else
                        calFin.set(Calendar.getInstance().get(Calendar.YEAR), Integer.parseInt(mes)-1, calFin.getActualMaximum(Calendar.DAY_OF_MONTH));

                    String fecini = Utils.getFechaFormato(calInicio.getTime(), "yyMMdd");
                    String fecfin = Utils.getFechaFormato(calFin.getTime(), "yyMMdd");
                    gr.setFecini(fecini);
                    gr.setFecfin(fecfin);
                }

                String endPConsultaGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiasFromIndi";
                //endPConsultaGuia = "http://localhost:8082/GuiaApi/4pl/guia/getGuiasFromIndi";

                List<GuiaResponse> lstg = new ArrayList<GuiaResponse>();
                Gson gson = new Gson();
                String jsonStr = new String();
                ObjectMapper Obj = new ObjectMapper();

                ResponseJSon responseObj = guiaService.buscaGuias(gr, strToken, endPConsultaGuia);
                if(responseObj.getCode().equals("ERR")) {
                    addFieldError("errors", responseObj.getMessage());
                    return "listaGuia";
                }else {
                    @SuppressWarnings("unchecked")
                    List<Object> lst = (List<Object>) responseObj.getData();
                    try {
                        for(Object obj : lst) {
                            jsonStr = Obj.writeValueAsString(obj);
                            GuiaResponse guiaP = gson.fromJson(jsonStr, GuiaResponse.class);
                            lstg.add(guiaP);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    if (listaTipoStatus == null || listaTipoStatus.isEmpty()) {
                        listaTipoStatus = new ArrayList<TipoEstatusGuia>();
                    }
                    httpServletRequest.getSession().setAttribute("SESION_GUIAS", lstg);
                }
                return "listaGuia";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    public String initGuiaImprime() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);
                return "guiaImprime";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    /**
     * Impresion y generacion de folios para los acuses
     */
    public String imprimirSimple() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        llenaPermisos();
        llenaListas(strToken, empresa);

        //Valida tipo de busqueda
        if(variable==null || variable.equals("")) { //busqueda por guia, remision, referencia o lp
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_variable", "Campo obligatorio");
            return "guiaImprime";
        }

        Map<String, String> params = utilService.getParametros();

        String endPGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA;
        String endpointIngesta = params.get("4PL.ENDPOINT.INGESTA") + com.liverpool.fourpl.util.Constantes.ENDPOINT_INGESTA+"/updateTracking";

        Gson gson = new Gson();
        String jsonStr = new String();
        ObjectMapper Obj = new ObjectMapper();
        GuiaRequest guiaQ = new GuiaRequest();
        //
        guiaQ.setTipo(tipoBusqueda.toUpperCase());
        guiaQ.setValor(variable);
        String endPConsultaGuia = endPGuia + "/getGuiasByValor";
        //String endPConsultaGuia = "http://localhost:8080/CenterApi/4pl/guia/getGuiasByValor";

        ResponseJSon responseObj = guiaService.buscaGuias(guiaQ, strToken, endPConsultaGuia);
        if(responseObj.getCode().equals("ERR")) {
            addFieldError("errors", responseObj.getMessage());
            if(tipoBusqueda.toLowerCase().equals("referencia") ||
                    tipoBusqueda.toLowerCase().equals("lp")) {
                try {
                    //Busca en rechazadas
                    Rechazadas re = new Rechazadas();
                    re.setRechazadasReferencia(this.variable);
                    List<Rechazadas> lstr = guiaService.rechazadasGetAll(re,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_RECHAZADAS),Constantes.GUIA_RECHAZOS_VALOR,strToken);
                    if(lstr.size()>0) {
                        addFieldError("errors", lstr.get(0).getRechazadasCausa());
                    }
                }catch(Exception ex) {
                    ex.printStackTrace();
                }
            }
            return "guiaImprime";
        }else {
            @SuppressWarnings("unchecked")
            List<Object> lst = (List<Object>) responseObj.getData();
            try {
                if(lst.size() > 0) {
                    jsonStr = Obj.writeValueAsString(lst.get(0));
                    GuiaResponse guiaP = gson.fromJson(jsonStr, GuiaResponse.class);
                  //**SE AGREGA PERFIL RECLAMADOR, SALTA TODAS LAS VALIDACIONES Y ENVÍO DE MENSAJES. SOLO SIRVE PARA IMPRIMIR
                    	if (getSession().getPerfilId() != null && params.get("USUARIOS.RECLAMADOR").contains(getSession().getPerfilId())) {
                    	//se salta todo
                    	httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", guiaP);
                    	if(params.get("LLAVES.UPS").contains(guiaP.getPl3id().toUpperCase())) {
	                        ups = true;
	                    }else {
	                        ups = false;
	                    }
	                    //etiqueta zpl boce=true
	                    guiaP.setBoce(false);
	                    boce = false;
	                    if (guiaP.getGuiaTipoEtiqueta()!=null && guiaP.getGuiaTipoEtiqueta().equals("ZPL")){
	                        guiaP.setBoce(true);
	                        boce = true;
	                    }else	if (guiaP.getGuiaTipoEtiqueta()!=null && guiaP.getGuiaTipoEtiqueta().equals("CARTA")){
	                        guiaP.setBoce(false);
	                        boce = false;
	                    }
                    	return "guiaImprime";
                    //Para los demás perfiles trabaja normalmente
                    }else{
                    
	                    GuiaEstatus ultimoEstatus = utilService.buscaUltimoGuiaEstatus(guiaP.getGuiaID());
	                    
	                    String estNoImp = params.get("4PL.ESTATUS.NO_IMPRIME");
                        List<String> lstEstNoImp = Arrays.asList(StringUtils.isEmpty(estNoImp) ? new String[0] :estNoImp.split(","));

                        if (lstEstNoImp.contains(ultimoEstatus.getEstatus())) {
	                        addFieldError("errors", "Estado " + ultimoEstatus.getEstatus() + ", no permite reimpresi&oacute;n");
	                        return "guiaImprime";
	                    }
	
	                    if(!guiaP.getCentro().equals(getSession().getCentroId())) {
	                        addFieldError("errors", "La gu\u00eda no pertenece a su Localidad, no es posible imprimirla.");
	                        return "guiaImprime";
	                    }
	
	                    int intentosImpresion = 0;
	                    int intentosReales = 0;
	                    try {
	                        intentosImpresion = Integer.parseInt(params.get("GUIA.INTENTOS.IMPRESION"));
	                        intentosReales = Integer.parseInt(guiaP.getIntentos()) + 1;
	                    }catch(Exception e) {}
	                    if(intentosReales > intentosImpresion) {
	                        addFieldError("errors", "Intento de entrega: " + intentosReales + " - Intentos de entrega permitidos: " + intentosImpresion + ". No se puede imprimir.");
	                        return "guiaImprime";
	                    }
	
	                    if(params.get("LLAVES.UPS").contains(guiaP.getPl3id().toUpperCase())) {
	                        ups = true;
	                    }else {
	                        ups = false;
	                    }
	                    //etiqueta zpl boce=true
	                    guiaP.setBoce(false);
	                    boce = false;
	                    if (guiaP.getGuiaTipoEtiqueta()!=null && guiaP.getGuiaTipoEtiqueta().equals("ZPL")){
	                        guiaP.setBoce(true);
	                        boce = true;
	                    }else	if (guiaP.getGuiaTipoEtiqueta()!=null && guiaP.getGuiaTipoEtiqueta().equals("CARTA")){
	                        guiaP.setBoce(false);
	                        boce = false;
	                    }
	
	                    //**Busca estatus**
	                    List<com.liverpool.fourpl.beans.guia.Estatus> lstE = new ArrayList<com.liverpool.fourpl.beans.guia.Estatus>();
	                    String endPEstatus = endPGuia + "/getGuiaEstatus";
	                    GuiaRequest gEstatus = new GuiaRequest();
	                    gEstatus.setValor(guiaP.getGuiaID());
	                    gEstatus.setEmpresa(guiaP.getEmpresa());
	                    gEstatus.setCentro(guiaP.getCentro());
	                    gEstatus.setPl3(guiaP.getPl3id());
	
	                    gson = new Gson();
	                    Obj = new ObjectMapper();
	                    ResponseJSon responseEst = guiaService.buscaGuias(gEstatus, strToken, endPEstatus);
	                    if(responseEst.getCode().equals("ERR")) {
	                        addFieldError("errors", responseObj.getMessage());
	                    }else {
	                        @SuppressWarnings("unchecked")
	                        List<Object> lstO = (List<Object>) responseEst.getData();
	                        try {
	                            for(Object obj : lstO) {
	                                jsonStr = Obj.writeValueAsString(obj);
	                                com.liverpool.fourpl.beans.guia.Estatus est = gson.fromJson(jsonStr, com.liverpool.fourpl.beans.guia.Estatus.class);
	                                lstE.add(est);
	                            }
	                        } catch (IOException e) {
	                            e.getMessage();
	                        }
	                        com.liverpool.fourpl.beans.guia.Estatus cancelado =
	                                lstE.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(Constantes.ESTATUS_CANCELADA))
	                                        .findAny()
	                                        .orElse(null);
	                        com.liverpool.fourpl.beans.guia.Estatus impresa =
	                                lstE.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(Constantes.ESTATUS_IMPRESA))
	                                        .findAny()
	                                        .orElse(null);
	                        com.liverpool.fourpl.beans.guia.Estatus creada =
	                                lstE.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(Constantes.ESTATUS_CREADA))
	                                        .findAny()
	                                        .orElse(null);
	                        //Si ya esta cancelada no imprime
	                        if(cancelado==null) {
	                            httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", guiaP);
	                        }else {
	                            addFieldError("errors", "El No. de Gu\u00eda: " + guiaP.getGuiaID() + " est\u00e1 en estatus CANCELADA.");
	                            return "guiaImprime";
	                        }
	
	                        //***Valida si el estatus creado fue entregado a SOMS para intentar reintento
	                        if(creada!=null) {
	                            guiaP.setUsuario(creada.getGuiaUsuario());
	                        }
	                        // Solo lo hace con soms
	                        if (guiaP.getIdCreacion().equals("SOMS")) {
	                            if(guiaP.getCodSOMS()==null || guiaP.getCodSOMS().isEmpty() || !guiaP.getCodSOMS().equals(Constantes.ESTATUS_VALIDO_SOMS) ) {
	                                if(!this.rutinaReenvioGuiaSOMS(guiaP, endPGuia, strToken)) {
	                                    addFieldError("errors", "La gu\u00eda ha sido cancelada por inconsistencia en los datos con SOMS u OMS.");
	                                    httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
	                                    return "guiaImprime";
	                                }
	                            }
	                        }
	
	                        //***Valida si la etiqueta fue entregada a EWM para intentar reintento
	                        //if(guiaP.getCodEWM()==null || guiaP.getCodEWM().isEmpty() || !guiaP.getCodEWM().equals(Constantes.ESTATUS_VALIDO_EWM) ) {
	                        //	if(boce && params.get("IDCENTRO.BODEGACENTRAL").contains(guiaP.getCentro())) {
	                        //		this.rutinaReenvioEWM(guiaP, endPGuia, strToken);
	                        //	}
	                        //}
	
	                        this.rutinaEnvioEstatusSOMS(guiaP, endPGuia, strToken);
	                        
	                        if(Constantes.MKP_3PL_BT.equals(guiaP.getPl3id().toUpperCase())) {
	                            GuiaEstatus guiaEstatus = new GuiaEstatus();
	                            guiaEstatus.set_3PLID(guiaP.getPl3id());
	                            guiaEstatus.setGuiaID(guiaP.getGuiaID());
	                            guiaEstatus.setCentroEmpresa(guiaP.getEmpresa());
	                            guiaEstatus.setCentroID(guiaP.getCentro());
	                            guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_ENTREGADA);
	                            guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
	                            guiaEstatus.setEstatus(Constantes.ESTATUS_ENTREGADA);
	                            guiaEstatus.setIdCreacion(getSession().getUsuarioId());
	                            guiaEstatus.setPl3ID(guiaP.getPl3id());

	                            String endPInsEst = endPGuia + "/insertGuiaEstatus";
	                            ResponseJSon responseJSon = guiaService.requestGuiaEstatus(guiaEstatus, endPInsEst, strToken);
	                            if(!responseJSon.getCode().equals(Constantes.RESPONSE_OK)) {
	                                addFieldError("errors", "La guia BT no se pudo poner en estatus terminal, intente de nuevo, o contacte a su administrador");
                                    httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
                                    return "guiaImprime";
	                            }
	                        }
	                        
	                        //**Envia cambio de estatus a SOMS***
	                        if(impresa==null && !guiaP.getIdCreacion().equals(Constantes.SOLICITANTE_EWM)
	                                && !guiaP.getIdCreacion().equals(Constantes.SOLICITANTE_XDU)) // FOD 20211019
	                        {                            //notificacion a cherwell ***
	                            try {
	                                SolicitudGuia osol = new SolicitudGuia();
	                                osol.setGuiaid(guiaP.getGuiaID());
	                                osol.setEstatus(Constantes.ESTATUS_IMPRESA);
	                                osol.setFechaCrea(new Timestamp(System.currentTimeMillis()));
	                                osol.setPl3(new PL3());
	                                osol.getPl3().setId(guiaP.getPl3id());
	                                osol.setHdr(new Hdr());
	                                osol.getHdr().setRemitente(new Remitente());
	                                osol.getHdr().setDestinatario(new Destinatario());
	                                osol.getHdr().getRemitente().setRemision(guiaP.getRemision());
	                                osol.getHdr().getRemitente().setReferencia(guiaP.getReferencia());

	                                utilService.requestIngestaMicroCherwell(osol, endpointIngesta);
	                            }catch(Exception ex) {
	                                ex.printStackTrace();
	                            }
	
	                        }
	                    }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return "guiaImprime";
    }

    /**
     *************************************************************************************************************
     **************************************** IMPRESION ACUSE INI ******************************************************
     *************************************************************************************************************
     */

    public String initGuiaAcuse() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);
                //Acuse boton
                this.getEstatusAcuse(strToken);
                //Busqueda listas Folios
                llenaTablasFolios(strToken);
                return "acuse";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    /**
     * Impresion y generacion de folios para los acuses
     */
    public String imprimirGuias() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        llenaPermisos();
        llenaListas(strToken, empresa);

        //Valida tipo de busqueda
        if(variable==null || variable.equals("")) { //busqueda por guia, remision, referencia o lp
            addFieldError("errors", "Capture campos obligatorios");
            addFieldError("err_variable", "Campo obligatorio");
            return "acuse";
        }

        //Busqueda listas Folios
        llenaTablasFolios(strToken);
        //Acuse boton
        AcuseFolio afID = this.getEstatusAcuse(strToken);
        if(afID!=null && afID.getAcuseEstatus()!=null && afID.getAcuseEstatus().equals("I")) {
            Map<String, String> params = utilService.getParametros();

            String endPGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA;
            String endpointIngesta = params.get("4PL.ENDPOINT.INGESTA") + com.liverpool.fourpl.util.Constantes.ENDPOINT_INGESTA+"/updateTracking";

            Gson gson = new Gson();
            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();
            GuiaRequest guiaQ = new GuiaRequest();
            //
            guiaQ.setTipo(tipoBusqueda.toUpperCase());
            guiaQ.setValor(variable);
            String endPConsultaGuia = endPGuia + "/getGuiasByValor";
            //endPConsultaGuia = "http://localhost:8081/GuiaApi/4pl/guia/getGuiasByValor";

            ResponseJSon responseObj = guiaService.buscaGuias(guiaQ, strToken, endPConsultaGuia);
            if(responseObj.getCode().equals("ERR")) {
                addFieldError("errors", responseObj.getMessage());
                if(tipoBusqueda.toLowerCase().equals("referencia") ||
                        tipoBusqueda.toLowerCase().equals("lp")) {
                    try {
                        //Busca en rechazadas
                        Rechazadas re = new Rechazadas();
                        re.setRechazadasReferencia(this.variable);
                        List<Rechazadas> lstr = guiaService.rechazadasGetAll(re,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_RECHAZADAS),Constantes.GUIA_RECHAZOS_VALOR,strToken);
                        if(lstr.size()>0) {
                            addFieldError("errors", lstr.get(0).getRechazadasCausa());
                        }
                    }catch(Exception ex) {
                        ex.printStackTrace();
                    }
                }
                return "acuse";
            }else {
                @SuppressWarnings("unchecked")
                List<Object> lst = (List<Object>) responseObj.getData();
                try {
                    if(lst.size() > 0) {
                        jsonStr = Obj.writeValueAsString(lst.get(0));
                        GuiaResponse guiaP = gson.fromJson(jsonStr, GuiaResponse.class);
                        
                        //**SE AGREGA PERFIL RECLAMADOR, SALTA TODAS LAS VALIDACIONES Y ENVÍO DE MENSAJES. SOLO SIRVE PARA IMPRIMIR
                        if(getSession().getPerfilId()!=null && getSession().getPerfilId().trim().equals("14")) {
                        	//se salta todo
                        	httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", guiaP);
                        	return "acuse";
                        //Para los demás perfiles trabaja normalmente
                        }else{
                        
	                        if(!guiaP.getCentro().equals(getSession().getCentroId())) {
	                            addFieldError("errors", "La gu\u00eda no pertenece a su Localidad, no es posible imprimirla.");
	                            return "acuse";
	                        }
	
	                        int intentosImpresion = 0;
	                        int intentosReales = 0;
	                        try {
	                            intentosImpresion = Integer.parseInt(params.get("GUIA.INTENTOS.IMPRESION"));
	                            intentosReales = Integer.parseInt(guiaP.getIntentos()) + 1;
	                        }catch(Exception e) {}
	                        if(intentosReales > intentosImpresion) {
	                            addFieldError("errors", "Intento de entrega: " + intentosReales + " - Intentos de entrega permitidos: " + intentosImpresion + ". No se puede imprimir.");
	                            return "acuse";
	                        }
	
	                        if(params.get("LLAVES.UPS").contains(guiaP.getPl3id().toUpperCase())) {
	                            ups = true;
	                        }else {
	                            ups = false;
	                        }
	                        //etiqueta zpl boce=true
	                        guiaP.setBoce(false);
	                        boce = false;
	                        if (guiaP.getGuiaTipoEtiqueta()!=null && guiaP.getGuiaTipoEtiqueta().equals("ZPL")){
	                            guiaP.setBoce(true);
	                            boce = true;
	                        }else	if (guiaP.getGuiaTipoEtiqueta()!=null && guiaP.getGuiaTipoEtiqueta().equals("CARTA")){
	                            guiaP.setBoce(false);
	                            boce = false;
	                        }
	
	                        //**Busca estatus**
	                        List<com.liverpool.fourpl.beans.guia.Estatus> lstE = new ArrayList<com.liverpool.fourpl.beans.guia.Estatus>();
	                        String endPEstatus = endPGuia + "/getGuiaEstatus";
	                        GuiaRequest gEstatus = new GuiaRequest();
	                        gEstatus.setValor(guiaP.getGuiaID());
	                        gEstatus.setEmpresa(guiaP.getEmpresa());
	                        gEstatus.setCentro(guiaP.getCentro());
	                        gEstatus.setPl3(guiaP.getPl3id());
	
	                        gson = new Gson();
	                        Obj = new ObjectMapper();
	                        ResponseJSon responseEst = guiaService.buscaGuias(gEstatus, strToken, endPEstatus);
	                        if(responseEst.getCode().equals("ERR")) {
	                            addFieldError("errors", responseObj.getMessage());
	                        }else {
	                            @SuppressWarnings("unchecked")
	                            List<Object> lstO = (List<Object>) responseEst.getData();
	                            try {
	                                for(Object obj : lstO) {
	                                    jsonStr = Obj.writeValueAsString(obj);
	                                    com.liverpool.fourpl.beans.guia.Estatus est = gson.fromJson(jsonStr, com.liverpool.fourpl.beans.guia.Estatus.class);
	                                    lstE.add(est);
	                                }
	                            } catch (IOException e) {
	                                e.getMessage();
	                            }
	
	                            com.liverpool.fourpl.beans.guia.Estatus cancelado =
	                                    lstE.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(Constantes.ESTATUS_CANCELADA))
	                                            .findAny()
	                                            .orElse(null);
	                            com.liverpool.fourpl.beans.guia.Estatus impresa =
	                                    lstE.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(Constantes.ESTATUS_IMPRESA))
	                                            .findAny()
	                                            .orElse(null);
	                            com.liverpool.fourpl.beans.guia.Estatus creada =
	                                    lstE.stream().filter(estatus -> estatus.getGuiaEstatus3PL().equals(Constantes.ESTATUS_CREADA))
	                                            .findAny()
	                                            .orElse(null);
	                            //Si ya está cancelada no imprime
	                            if(cancelado==null) {
	                                httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", guiaP);
	                            }else {
	                                addFieldError("errors", "El No. de Gu\u00eda: " + guiaP.getGuiaID() + " est\u00e1 en estatus CANCELADA.");
	                                return "acuse";
	                            }
	
	                            //***Valida si el estatus creado fue entregado a SOMS para intentar reintento
	                            if(creada!=null) {
	                                guiaP.setUsuario(creada.getGuiaUsuario());
	                            }
	                            // FOD 20211019	Se agrea el if para soms
	                            if (guiaP.getIdCreacion().equals("SOMS")) {
	                                //Solo se cancela para cuando es SOMS
	                                if(guiaP.getCodSOMS()==null || guiaP.getCodSOMS().isEmpty() || !guiaP.getCodSOMS().equals(Constantes.ESTATUS_VALIDO_SOMS) ) {
	                                    if(!this.rutinaReenvioGuiaSOMS(guiaP, endPGuia, strToken)) {
	                                        addFieldError("errors", "La gu\u00eda ha sido cancelada por inconsistencia en los datos con SOMS u OMS.");
	                                        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
	                                        return "acuse";
	                                    }
	                                }
	                            }
	                            //***Valida si la etiqueta fue entregada a EWM para intentar reintento
	//		  					if(guiaP.getCodEWM()==null || guiaP.getCodEWM().isEmpty() || !guiaP.getCodEWM().equals(Constantes.ESTATUS_VALIDO_EWM) ) {
	//		  						if(boce && params.get("IDCENTRO.BODEGACENTRAL").contains(guiaP.getCentro())) {
	//		  							this.rutinaReenvioEWM(guiaP, endPGuia, strToken);
	//		  						}
	//		  					}
	
	                            //**Envia cambio de estatus a SOMS***
	                            if(impresa==null && !guiaP.getIdCreacion().equals(Constantes.SOLICITANTE_EWM)
	                                    && !guiaP.getIdCreacion().equals(Constantes.SOLICITANTE_XDU)) // FOD 20211019
	                            {
	                                this.rutinaEnvioEstatusSOMS(guiaP, endPGuia, strToken);
	
	                                //notificacion a cherwell ***
	                                try {
	                                    SolicitudGuia osol = new SolicitudGuia();
	                                    osol.setGuiaid(guiaP.getGuiaID());
	                                    osol.setEstatus(Constantes.ESTATUS_IMPRESA);
	                                    osol.setFechaCrea(new Timestamp(System.currentTimeMillis()));
	                                    osol.setPl3(new PL3());
	                                    osol.getPl3().setId(guiaP.getPl3id());
	                                    osol.setHdr(new Hdr());
	                                    osol.getHdr().setRemitente(new Remitente());
	                                    osol.getHdr().setDestinatario(new Destinatario());
	                                    osol.getHdr().getRemitente().setRemision(guiaP.getRemision());
	                                    osol.getHdr().getRemitente().setReferencia(guiaP.getReferencia());
	
	                                    utilService.requestIngestaMicroCherwell(osol, endpointIngesta);
	                                }catch(Exception ex) {
	                                    ex.printStackTrace();
	                                }
	                            }
	                        }
	
	                        //Valida que ya exista la guia para otro folio y el numero de impresiones
	                        String endExisteFolioGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE+"/existeFolioGuia";
	                        //endExisteFolioGuia = "http://localhost:8081/GuiaApi/4pl/acuse/existeFolioGuia";
	                        AcuseFolio acfo = new AcuseFolio();
	                        acfo.setGuiaID(guiaP.getGuiaID());
	                        acfo.setAcuseID(afID.getAcuseID());
	                        AcuseFolio afo = guiaService.existeFolioGuia(acfo, strToken, endExisteFolioGuia);
	
	                        if(afo!=null && afo.getFolioID()>0) {
	                            addFieldError("errors", "El No. de Gu\u00eda: " + guiaP.getGuiaID() + " ya fue asignado al folio: " + afo.getFolioID());
	                            return "acuse";
	                        }
	
	                        //Rutina para generar folio y asignar guia
	                        String endAddFolio = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE+"/addGuiaFolio";
	                        //endAddFolio = "http://localhost:8081/GuiaApi/4pl/acuse/addGuiaFolio";
	
	                        AcuseFolio af = new AcuseFolio();
	                        af.setFolioEstatus("A"); //Estatus activo del folio
	                        af.setAcuseEstatus("I");//Acuse iniciado
	                        af.setGuiaID(guiaP.getGuiaID());
	                        af.setCentroEmpresa(guiaP.getEmpresa());
	                        af.setCentroID(guiaP.getCentro());
	                        af.setPl(guiaP.getPl3id());
	                        af.setUsuarioID(getSession().getUsuarioId());
	                        af.setAcuseID(afID.getAcuseID());
	                        guiaService.addGuiaFolio(af, strToken, endAddFolio);
	
	                    }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else {
            addFieldError("errors", "No se ha iniciado el escaneo para el acuse");
        }
        return "acuse";
    }

    /**
     * Inicio de Acuse
     */
    public String acuseIni() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);
                //Busqueda listas Folios
                llenaTablasFolios(strToken);

                String endPupdateEstatus = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE + "/updateEstatusAcuse";
                //endPupdateEstatus = "http://localhost:8081/GuiaApi/4pl/acuse/updateEstatusAcuse";

                //Actualiza estatus a iniciado = I
                AcuseFolio af = new AcuseFolio();
                af.setCentroEmpresa(getSession().getCentroEmpresa());
                af.setCentroID(getSession().getCentroId());
                af.setUsuarioID(getSession().getUsuarioId());
                af.setAcuseEstatus("I");
                AcuseFolio afID = this.getEstatusAcuse(strToken);
                if(afID!=null && afID.getAcuseEstatus()!=null && afID.getAcuseEstatus().equals("I")) {
                    af.setAcuseID(afID.getAcuseID());
                }
                boolean exito = guiaService.updateEstatusAcuse(af, strToken, endPupdateEstatus);
                if(exito) {
                    addFieldError("ok", "Se ha iniciado el escaneo");
                    this.acuseIniciado = true;
                } else {
                    addFieldError("errors", "No se logr\u00f3 iniciar el escaneo");
                    this.acuseIniciado = false;
                }
                return "acuse";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    /**
     * Fin de Acuse
     */
    public String acuseFin() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);
                //Busqueda listas Folios
                llenaTablasFolios(strToken);

                String endPupdateEstatus = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE + "/updateEstatusAcuse";
                //endPupdateEstatus = "http://localhost:8081/GuiaApi/4pl/acuse/updateEstatusAcuse";

                //Actualiza estatus a finalizado = F
                AcuseFolio af = new AcuseFolio();
                af.setCentroEmpresa(getSession().getCentroEmpresa());
                af.setCentroID(getSession().getCentroId());
                af.setUsuarioID(getSession().getUsuarioId());
                af.setAcuseEstatus("F");
                AcuseFolio afID = this.getEstatusAcuse(strToken);
                if(afID!=null && afID.getAcuseEstatus()!=null && afID.getAcuseEstatus().equals("I")) {
                    af.setAcuseID(afID.getAcuseID());
                    boolean exito = guiaService.updateEstatusAcuse(af, strToken, endPupdateEstatus);
                    if(exito) {
                        addFieldError("ok", "Se ha finalizado el escaneo");
                        this.acuseIniciado = false;
                    } else {
                        addFieldError("errors", "No se logr\u00f3 finalizar el escaneo");
                        this.acuseIniciado = true;
                    }
                }else {

                }

                return "acuse";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    /**
     * Fin de Acuse solo para administrador
     */
    public String acuseFinAdmin() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);
                //Acuse boton
                this.getEstatusAcuse(strToken);
                //Busqueda listas Folios
                llenaTablasFolios(strToken);

                String endPupdateEstatus = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE + "/updateEstatusAcuse";
                //endPupdateEstatus = "http://localhost:8081/GuiaApi/4pl/acuse/updateEstatusAcuse";
                String endPGetEstatus = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE + "/getEstatusAcuse";
                //endPGetEstatus = "http://localhost:8081/GuiaApi/4pl/acuse/getEstatusAcuse";

                //Valida que se seleccionen datos
                user_emp_Recha = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
                String idCompuestoNew = "";
                if (idcompuesto == null || idcompuesto.isEmpty()) {
                    addFieldError("errors", "Seleccione campos obligatorios");
                    addFieldError("err_centro", "Seleccione un Centro v\u00e1lido de la lista");
                    return "acuse";
                } else {
                    @SuppressWarnings("unchecked")
                    List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
                    boolean existe = false;
                    for(Center cen : lstc) {
                        if(cen.getCentroNombre().toUpperCase().equals(idcompuesto.toUpperCase())) {
                            existe = true;
                            idCompuestoNew = cen.getIdcompuesto();
                            break;
                        }
                    }
                    if(existe) {
                        String[] separa = idCompuestoNew.split(",");
                        empresa = separa[0];
                        centro = separa[1];
                    }else {
                        addFieldError("errors", "Centro incorrecto");
                        addFieldError("err_centro", "Seleccione un Centro v\u00e1lido de la lista");
                        return "acuse";
                    }
                }

                if (usuario == null || usuario.isEmpty()) {
                    addFieldError("errors", "Seleccione campos obligatorios");
                    addFieldError("err_centro", "Seleccione un Usuario v\u00e1lido de la lista");
                    return "acuse";
                }

                //Admistrador actualiza estatus a finalizado = F
                AcuseFolio afs = new AcuseFolio();
                afs.setCentroEmpresa(empresa);
                afs.setCentroID(centro);
                afs.setUsuarioID(usuario);
                afs.setAcuseEstatus("I");
                AcuseFolio afID = guiaService.getEstatusAcuse(afs, strToken, endPGetEstatus);
                if(afID!=null && afID.getAcuseEstatus()!=null && afID.getAcuseEstatus().equals("I")) {
                    //Admistrador actualiza estatus a finalizado = F
                    AcuseFolio afu = new AcuseFolio();
                    afu.setCentroEmpresa(empresa);
                    afu.setCentroID(centro);
                    afu.setUsuarioID(usuario);
                    afu.setAcuseEstatus("F");
                    afu.setAcuseID(afID.getAcuseID());
                    boolean exito = guiaService.updateEstatusAcuse(afu, strToken, endPupdateEstatus);
                    if(exito) {
                        addFieldError("ok", "Se ha finalizado el escaneo");
                        this.acuseIniciado = false;
                    } else {
                        addFieldError("errors", "No se logr\u00f3 finalizar el escaneo");
                        this.acuseIniciado = true;
                    }
                }else {
                    addFieldError("errors", "No se encontr\u00f3 acuse iniciado.");
                    this.acuseIniciado = false;
                }
                return "acuse";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    /**
     * Busqueda informacion para tablas de folios
     */
    public String buscarFolios() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        httpServletRequest.getSession().setAttribute("SESION_LISTA_FOLIOS_IMP", null);
        httpServletRequest.getSession().setAttribute("SESION_LISTA_FOLIOS_NOF", null);
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);
                //Boton estatus
                this.getEstatusAcuse(strToken);
                //Busqueda listas Folios
                llenaTablasFolios(strToken);
            } else {
                return "login";
            }
        } else {
            return "login";
        }
        return "acuse";
    }

    /**
     *
     **/
    public String imprimirAcuse() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        String url = getRequest().getRequestURL().toString();
        String context = url.substring(0, url.length() - getRequest().getRequestURI().length()) + getRequest().getContextPath();
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);
                //Acuse boton
                this.getEstatusAcuse(strToken);
                //Busqueda listas Folios
                llenaTablasFolios(strToken);

                //Busqueda de folio para imprimir
                String endPGuiaLP = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE + "/getGuiaLP";
                //endPGuiaLP = "http://localhost:8081/GuiaApi/4pl/acuse/getGuiaLP";
                String endPCen3pl = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE + "/getFolCen3PL";
                //endPCen3pl = "http://localhost:8081/GuiaApi/4pl/acuse/getFolCen3PL";

                AcuseFolio oaf = new AcuseFolio();
                oaf.setFolioID(folioIDImp);
                List<GuiaResponse> lstLP = guiaService.listaGuiaResponse(oaf, strToken, endPGuiaLP);
                List<GuiaResponse> lstC3 = guiaService.listaGuiaResponse(oaf, strToken, endPCen3pl);

                CreatePDF cpdf = new CreatePDF();
                try {
                    String b64pdf = cpdf.createPdfAcuse(lstLP, lstC3, context);
                    GuiaResponse gr = new GuiaResponse();
                    gr.setEtiqueta(b64pdf);
                    httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", gr);
                } catch (Exception ex) {
                    ex.getMessage();
                }
                return "acuse";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    private void llenaTablasFolios(String strToken) {
        String endPListaF = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE + "/listaFolios";
        //endPListaF = "http://localhost:8081/GuiaApi/4pl/acuse/listaFolios";

        AcuseFolio oaf = new AcuseFolio();
        oaf.setCentroEmpresa(getSession().getCentroEmpresa());
        oaf.setCentroID(getSession().getCentroId());
        List<AcuseFolio> lstFolio = null;
        List<AcuseFolio> lstImp = new ArrayList<AcuseFolio>();
        List<AcuseFolio> lstNoF = new ArrayList<AcuseFolio>();

        if(folioID>0) {
            oaf.setFolioID(folioID);
            lstFolio = guiaService.listaFoliosGen(oaf, strToken, endPListaF);
            if(lstFolio!=null && lstFolio.size()>0) {
                try {
                    if(lstFolio.get(0).getFolioEstatus().equals("A")) {
                        lstNoF.add(lstFolio.get(0));
                    } else if(lstFolio.get(0).getFolioEstatus().equals("C")) {
                        lstImp.add(lstFolio.get(0));
                    }
                }catch(Exception ex) {}
            }
        }
        if(fecini!=null && !fecini.equals("")) {
            oaf.setStrFolioFecha(fecini);
        } else {
            oaf.setStrFolioFecha(Utils.formatDate2(new Date()));
        }
        //Folio en cero para buscar todo de la fecha
        oaf.setFolioID(0);
        List<AcuseFolio> lstAF = guiaService.listaFoliosGen(oaf, strToken, endPListaF);

        if(lstAF!=null && lstAF.size()>0) {
            for(AcuseFolio pasoaf : lstAF) {
                if(pasoaf.getFolioEstatus().equals("A")) {
                    lstNoF.add(pasoaf);
                } else if(pasoaf.getFolioEstatus().equals("C")) {
                    lstImp.add(pasoaf);
                }
            }
        }
        httpServletRequest.getSession().setAttribute("SESION_LISTA_FOLIOS_IMP", lstImp);
        httpServletRequest.getSession().setAttribute("SESION_LISTA_FOLIOS_NOF", lstNoF);
    }

    private AcuseFolio getEstatusAcuse(String strToken) {
        //estatus del botín
        String endPGetEstatus = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ACUSE + "/getEstatusAcuse";
        //endPGetEstatus = "http://localhost:8081/GuiaApi/4pl/acuse/getEstatusAcuse";
        AcuseFolio af = new AcuseFolio();
        af.setCentroEmpresa(getSession().getCentroEmpresa());
        af.setCentroID(getSession().getCentroId());
        af.setUsuarioID(getSession().getUsuarioId());
        af.setAcuseEstatus("I");
        AcuseFolio naf = guiaService.getEstatusAcuse(af, strToken, endPGetEstatus);
        if(naf!=null) {
            //Si estatus iniciado = I
            if(naf.getAcuseEstatus()!=null && naf.getAcuseEstatus().equals("I")) {
                this.acuseIniciado = true;
            }else {
                this.acuseIniciado = false;
            }
        }else {
            this.acuseIniciado = false;
        }
        return naf;
    }


    /**
     *************************************************************************************************************
     **************************************** IMPRESION ACUSE FIN ******************************************************
     *************************************************************************************************************
     */

    public SolicitudGuia getSol() {
        return sol;
    }
    public void setSol(SolicitudGuia sol) {
        this.sol = sol;
    }
    public Articulos getAr() {
        return ar;
    }
    public void setAr(Articulos ar) {
        this.ar = ar;
    }
    public String getVariable() {
        return variable;
    }
    public void setVariable(String variable) {
        this.variable = variable;
    }
    public String getTipoBusqueda() {
        return tipoBusqueda;
    }
    public void setTipoBusqueda(String tipoBusqueda) {
        this.tipoBusqueda = tipoBusqueda;
    }
    public String getIdcompuesto() {
        return idcompuesto;
    }
    public void setIdcompuesto(String idcompuesto) {
        this.idcompuesto = idcompuesto;
    }
    public String getEmpresa() {
        return empresa;
    }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
    public String getCentro() {
        return centro;
    }
    public void setCentro(String centro) {
        this.centro = centro;
    }
    public String getUsuario() {
        return usuario;
    }
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    public String getPl3id() {
        return pl3id;
    }
    public void setPl3id(String pl3id) {
        this.pl3id = pl3id;
    }
    public String getFecini() {
        return fecini;
    }
    public void setFecini(String fecini) {
        this.fecini = fecini;
    }
    public String getFecfin() {
        return fecfin;
    }
    public void setFecfin(String fecfin) {
        this.fecfin = fecfin;
    }
    public String getGuiaID() {
        return guiaID;
    }
    public void setGuiaID(String guiaID) {
        this.guiaID = guiaID;
    }
    public long getFolioID() {
        return folioID;
    }
    public void setFolioID(long folioID) {
        this.folioID = folioID;
    }
    public long getFolioIDImp() {
        return folioIDImp;
    }
    public void setFolioIDImp(long folioIDImp) {
        this.folioIDImp = folioIDImp;
    }
    public boolean isPrivAll() {
        return privAll;
    }
    public void setPrivAll(boolean privAll) {
        this.privAll = privAll;
    }

    public boolean isPrivUpdate() {
        return privUpdate;
    }

    public void setPrivUpdate(boolean privUpdate) {
        this.privUpdate = privUpdate;
    }

    public boolean isPrivIsAdminLiv() {
        return privIsAdminLiv;
    }

    public void setPrivIsAdminLiv(boolean privIsAdminLiv) {
        this.privIsAdminLiv = privIsAdminLiv;
    }

    public boolean isPrivCreate() {
        return privCreate;
    }
    public void setPrivCreate(boolean privCreate) {
        this.privCreate = privCreate;
    }
    public boolean isPrivRead() {
        return privRead;
    }
    public void setPrivRead(boolean privRead) {
        this.privRead = privRead;
    }
    public boolean isUps() {
        return ups;
    }
    public void setUps(boolean ups) {
        this.ups = ups;
    }
    public boolean isBoce() {
        return boce;
    }
    public void setBoce(boolean boce) {
        this.boce = boce;
    }
    public List<Rechazadas> getListaRecha() {
        return listaRecha;
    }
    public void setListaRecha(List<Rechazadas> listaRecha) {
        this.listaRecha = listaRecha;
    }
    public List<Boolean> getCont() {
        return cont;
    }
    public void setCont(List<Boolean> cont) {
        this.cont = cont;
    }
    public Rechazadas getRechazadasaBean() {
        return rechazadasaBean;
    }
    public void setRechazadasaBean(Rechazadas rechazadasaBean) {
        this.rechazadasaBean = rechazadasaBean;
    }
    public String getRechazadas() {
        return rechazadas;
    }
    public void setRechazadas(String rechazadas) {
        this.rechazadas = rechazadas;
    }
    public List<Rechazadas> getListaUp() {
        return listaUp;
    }
    public void setListaUp(List<Rechazadas> listaUp) {
        this.listaUp = listaUp;
    }
    public HashMap<String, String> getLstguis_PLS() {
        return lstguis_PLS;
    }
    public void setLstguis_PLS(HashMap<String, String> lstguis_PLS) {
        this.lstguis_PLS = lstguis_PLS;
    }
    public boolean isAcuseIniciado() {
        return acuseIniciado;
    }
    public void setAcuseIniciado(boolean acuseIniciado) {
        this.acuseIniciado = acuseIniciado;
    }
    public boolean isTiempo() {
        return tiempo;
    }
    public void setTiempo(boolean tiempo) {
        this.tiempo = tiempo;
    }
    public String getAnio() {
        return anio;
    }
    public void setAnio(String anio) {
        this.anio = anio;
    }
    public String getMes() {
        return mes;
    }
    public void setMes(String mes) {
        this.mes = mes;
    }
    public boolean isPrivCanc() {
        return privCanc;
    }
    public void setPrivCanc(boolean privCanc) {
        this.privCanc = privCanc;
    }

    public boolean isImprimeIntentos() {
        return imprimeIntentos;
    }

    public void setImprimeIntentos(boolean imprimeIntentos) {
        this.imprimeIntentos = imprimeIntentos;
    }
    public String getRegreso() {
        return regreso;
    }
    public void setRegreso(String regreso) {
        this.regreso = regreso;
    }
    public List<TipoEstatusGuia> getListaTipoStatus() {
        return listaTipoStatus;
    }
    public void setListaTipoStatus(List<TipoEstatusGuia> listaTipoStatus) {
        this.listaTipoStatus = listaTipoStatus;
    }
    public String getEstatusGuia() {
        return estatusGuia;
    }
    public void setEstatusGuia(String estatusGuia) {
        this.estatusGuia = estatusGuia;
    }
    public String getEstatus() {
        return estatus;
    }
    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public String getLpBTMKP() {
        return lpBTMKP;
    }

    public void setLpBTMKP(String lpBTMKP) {
        this.lpBTMKP = lpBTMKP;
    }

    public boolean isBandeCentrofull() {
		return bandeCentrofull;
	}

	public void setBandeCentrofull(boolean bandeCentrofull) {
		this.bandeCentrofull = bandeCentrofull;
	}

	public void descargaCSV() {
		/*Titulos de la tabla */
        List<String> encabezado = new ArrayList<String>();
        List<Rechazadas>  lst_rechazada = new ArrayList<>();

        encabezado.add("Fecha");
        encabezado.add("Centro");
        encabezado.add("3PL");
        encabezado.add("Id Tran");
        encabezado.add("Remision");
        encabezado.add("Referencia");
        encabezado.add("Causa");

        String nombreEtiqueta= "Guias-Rechazadas";
        String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		
		/*Contenido de la tabla */
        List<List<String>> tableContent = new ArrayList<List<String>>();
        List<String> row = null;

        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        if(fecini==null || fecini.isEmpty()) {
            fecini = sdfEstatus.format(new Date());
        }
        rechazadasaBean = new Rechazadas();
        rechazadasaBean.setRechazadasRemision(null);
        rechazadasaBean.setCentroEmpresa(empresa);
        rechazadasaBean.setRechazadasTS(fecini);
        rechazadasaBean.setRechazadasIdTran(fecini);
        lst_rechazada = guiaService.rechazadasGetAll(rechazadasaBean,getStrEndPoint(Constantes.PARAMETER_ENDPOINT_RECHAZADAS),Constantes.GUIA_RECHAZADASGETbBYEMPRE,authHeader);

        for (Rechazadas eficiencia : lst_rechazada) {
            try {
                tableContent.add(row = new ArrayList<String>());
                row.add(eficiencia.getRechazadasTS());
                row.add(eficiencia.getCentroNombre().toString());
                row.add(eficiencia.get_3plAlias().toString());
                try {
                    row.add(eficiencia.getRechazadasIdTran().toString());
                }catch(Exception ex) {
                    row.add("");
                }
                row.add(eficiencia.getRechazadasRemision().toString());
                row.add(eficiencia.getRechazadasReferencia().toString());
                row.add(eficiencia.getRechazadasCausa().toString());
            }catch(Exception ex) {
                ex.getMessage();
            }
        }

        HSSFWorkbook workbook = new ExcelGenerator().generateExcel(tableContent, encabezado,nombreEtiqueta, tiempo);
        try {
            String fileName = "Guias-Rechazadas "  + ".xls";
            httpServletResponse.setContentType("application/vnd.ms-excel");
            httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            ServletOutputStream fileOut = httpServletResponse.getOutputStream();
            workbook.write(fileOut);
            fileOut.close();
            fileOut.flush();

        } catch (IOException e) {
            new Bitacora(getSession().getUsuarioId(), Constantes.PRIVILEGIOS_MODULO_GUIA,"Problemas al descargar archivo guias rechazadas"+ e.getMessage());
            e.printStackTrace();
        }
    }

    public String eliminarGuia() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        Map<String, String> params = utilService.getParametros();
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);
                @SuppressWarnings("unchecked")
                List<GuiaResponse> listGuias = (List<GuiaResponse>) httpServletRequest.getSession().getAttribute("SESION_GUIAS");
                httpServletRequest.getSession().setAttribute("SESION_GUIAS", null);
                Boolean existenEliminados = false;
                Boolean existenCanceladas = false;
                Boolean banderaCancelada = false;
                StringBuilder guias = new StringBuilder("Gu\u00edas previamente eliminadas o con estatus no permitido para cancelar: ");
                String estadosPermitidos = params.get("ESTATUS.PERMITE.CANCELAR");
                
                Map<String, Boolean> mapaEstados = new HashMap<>();
                for (String estado : estadosPermitidos.split(",")) {
                    mapaEstados.put(estado.trim(), true);
                }

                for (GuiaResponse guia: listGuias) { 
                	
					int maximEstaus = listGuias.size() - 1;
					GuiaResponse esta = listGuias.get(maximEstaus);
					String estadoBuscar = esta.getEstatus3pl();
					boolean sePermiteCancelar = mapaEstados.containsKey(estadoBuscar);
					if (sePermiteCancelar)
						banderaCancelada = true;
        		       
                    if (guia.getSelected() && banderaCancelada) { // Se compara con los estaus de 3Pl por que se tiene invertido las equivalencia
                    	 banderaCancelada = false;
                        String endPConsultaGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA;
                        //endPConsultaGuia = "http://localhost:8090/GuiaApi/4pl/guia";
                        String endCancelarGuia = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA) +Constantes.ENDPOINT_CONSULTA_GUIA;
                        //String endCancelarGuia = "http://localhost:8073/GuiaApi/4pl/guia";
                        GuiaEstatus guiaEstatus = new GuiaEstatus();

                        guiaEstatus.set_3PLID(guia.getPl3id());
                        guiaEstatus.setGuiaID(guia.getGuiaID());
                        guiaEstatus.setCentroEmpresa(guia.getEmpresa());
                        guiaEstatus.setCentroID(guia.getCentro());
                        guiaEstatus.setGuiaEstatus("CANCELADA");
                        guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
                        guiaEstatus.setEstatus("CANCELADA");
                        guiaEstatus.setIdCreacion(getSession().getUsuarioId());
                        guiaEstatus.setPl3ID(guia.getPl3id());
                        GuiaRequest cancelarGuia= new GuiaRequest();
                        cancelarGuia.setValor(guia.getGuiaID());
                        ResponseJSon cancelResponse = guiaService.requestCancelarGuia(
                                cancelarGuia, endCancelarGuia + "/cancelarGuia", strToken);

                        if (!Constantes.RESPONSE_OK.equals(cancelResponse.getCode())) {
                            existenCanceladas = true;
                            guias.append(guia.getGuiaID() + " (").append(cancelResponse.getMessage()).append("), ");
                            continue;
                        }
                        
                        ResponseJSon responseJSon = guiaService.requestGuiaEstatus(guiaEstatus, endPConsultaGuia + "/insertGuiaEstatus", strToken);
                        if(responseJSon.getCode().equals(Constantes.RESPONSE_OK)) {
                            //Cambio Estatus SOMS
                        	
                            CambioEstatusSOMS ces = new CambioEstatusSOMS();
                            ces.setId_solicitante(guia.getIdCreacion());
                            ces.setId_peticion(sdf.format(new Date()));
                            ces.setGuia(guiaEstatus.getGuiaID());
                            ces.setMensajeria(utilService.getName3PL(guia.getPl3id(),"3PLAlias"));
                            ces.setEstatus_3pl("CANCELADA");
                            ces.setEstatus_4pl(utilService.buscaEstatusLiverpool("CANCELADA", guiaEstatus.get_3PLID()));
                            ces.setReferencia(utilService.getGuiaRef(guiaEstatus.getGuiaID(), guiaEstatus.getCentroEmpresa(),
                                    guiaEstatus.getCentroID(), guiaEstatus.getPl3ID()));
                            ces.setEmpresa(guiaEstatus.getCentroEmpresa());

                            try {
                                ResponseJSon rJson = utilService.requestBrokerGateway(ces, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_SOMS));
                                if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty()) {
                                    GuiaEstatus ge = utilService.buscaUltimoEstatusGuia(guiaEstatus.getGuiaID());
                                    String idEstatus = UtilidadesBeans.cerosIzquierda(String.valueOf(Integer.parseInt(ge.getGuiaEstatusID())), 2);
                                    String endPointUpdate = endPConsultaGuia + "/updateEstatusSOMS";
                                    SolicitudGuia sol = new SolicitudGuia();
                                    Hdr hdr = new Hdr();
                                    Remitente rem = new Remitente();
                                    PL3 pl3 = new PL3();
                                    rem.setCentro(guiaEstatus.getCentroID());
                                    rem.setEmpresa(guiaEstatus.getCentroEmpresa());
                                    hdr.setRemitente(rem);
                                    pl3.setId(guiaEstatus.get_3PLID());
                                    sol.setGuiaid(guiaEstatus.getGuiaID());
                                    sol.setHdr(hdr);
                                    sol.setPl3(pl3);
                                    sol.setIdEstatus(idEstatus);
                                    sol.setCodSOMS(rJson.getCode());
                                    sol.setResSOMS(rJson.getMessage());
                                    guiaService.requestUpdateEstatus(sol, strToken, endPointUpdate);
                                    existenEliminados = true;
                                }
                            }catch(Exception e) {
                                addFieldError("msg_war", "Error en env\u00edo a SOMS, gua: " + guia.getGuiaID());
                                service_bitacora.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_GUIA, e.getMessage()),getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                            }
                            //
                            listGuias.forEach(g -> {
                                if( g.getCentro().equals(guiaEstatus.getCentroID())
                                        && g.getEmpresa().equals(guiaEstatus.getCentroEmpresa()) && g.getGuiaID().equals(guiaEstatus.getGuiaID())) {
                                    g.setEstatus3pl(ces.getEstatus_4pl());
                                    g.setEstatus(ces.getEstatus_3pl());
                                    g.setShowEliminar(false);
                                }
                            });
                        } else {
                            addFieldError("errors", "Error al cancelar la gu\u00eda " + guiaEstatus.getGuiaID());
                        }
                    } else {
//                        if ("CANCELADA".equals(guia.getEstatus())) {
                        if(!banderaCancelada) {
                            existenCanceladas = true;
                            guias.append(guia.getGuiaID()+", ");
                        }
                    }
                }
                if (existenEliminados) {
                	addFieldError("ok", "Gu\u00edas(s) Eliminada(s).");
                }
                if (existenCanceladas) {
                    addFieldError("errors", guias.toString());
                }
                httpServletRequest.getSession().setAttribute("SESION_GUIAS", listGuias);
                sol = null;
                return "listaGuia";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    private StringBuffer strLog;
    public StringBuffer getStrLog() {
        return strLog;
    }
    public void setStrLog(StringBuffer strLog) {
        this.strLog = strLog;
    }
    
    public List<ConciliacionFile> getCfs() {
        return cfs;
    }

    public void setCfs(List<ConciliacionFile> cfs) {
        this.cfs = cfs;
    }

    public String getJsonFilesSelected() {
        return jsonFilesSelected;
    }

    public void setJsonFilesSelected(String jsonFilesSelected) {
        this.jsonFilesSelected = jsonFilesSelected;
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

    public String cambiaEstatusGuia() {
        llenaPermisos();
        List<GuiaResponse> lstg = (List<GuiaResponse>) httpServletRequest.getSession().getAttribute("SESION_GUIAS");
        httpServletRequest.getSession().setAttribute("SESION_GUIAS", null);
        for (GuiaResponse guia: lstg) {
            guia.setSelected(false);
        }
        String[] arrayGuiaId = estatusGuia.replace(" ","").split(",");
        for(String strValues: arrayGuiaId) {
            for (GuiaResponse guia: lstg) {
                if (strValues.equals(guia.getGuiaID())) {
                    guia.setSelected(true);
                }
            }
        }
        estatusGuia="";
        httpServletRequest.getSession().setAttribute("SESION_GUIAS", lstg);
        //sol = (SolicitudGuia) httpServletRequest.getSession().getAttribute("SOL");
        sol = null;
        return "listaGuia";
    }

    public String actualizaEstatus() {
        llenaPermisos();
        List<GuiaResponse> lstg = (List<GuiaResponse>) httpServletRequest.getSession().getAttribute("SESION_GUIAS");
        httpServletRequest.getSession().setAttribute("SESION_GUIAS", null);
        
        
        if (estatusMap != null && !estatusMap.isEmpty()) {
        	System.out.println("estatus map " + estatusMap.toString());
            for (GuiaResponse guia : lstg) {
                String nuevoEstatus = estatusMap.get(guia.getGuiaID());
                if (nuevoEstatus != null && guia.getSelected()) {
                    guia.setEstatus(nuevoEstatus);
                }
            }
        } else if (estatus != null && !estatus.isEmpty()) {
            String[] arrayEstatus = estatus.replace(" ","").split(",");
            int contador = 0;
            for (GuiaResponse guia : lstg) {
                if (guia.getSelected() && contador < arrayEstatus.length) {
                    guia.setEstatus(arrayEstatus[contador]);
                    contador++;
                }
            }
        } else {
   		 addFieldError("errors", "No se recibieron estatus para actualiza:");
        }

        httpServletRequest.getSession().setAttribute("SESION_GUIAS", lstg);
        sol = (SolicitudGuia) httpServletRequest.getSession().getAttribute("SOL");
        return "listaGuia";
    }

    public String pushEstatus() {
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        llenaPermisos();
        List<GuiaResponse> lstg = (List<GuiaResponse>) httpServletRequest.getSession().getAttribute("SESION_GUIAS");
        httpServletRequest.getSession().setAttribute("SESION_GUIAS", null);
        for (GuiaResponse guia: lstg) {
        	if (guia.getEstatus().isEmpty() || guia.getEstatus()== null) {
        		 addFieldError("errors", "Seleccione almenos un estatus: "+guia.getGuiaID());
                 httpServletRequest.getSession().setAttribute("SESION_GUIAS", lstg);
                 sol = null;
                 return "listaGuia";
        	}
            if (guia.getSelected()) {
                if (validaEstatusFinal(guia.getEstatus3pl())) {
                    addFieldError("errors", "No se puede cambiar de estatus, estatus actual: "+guia.getEstatus3pl());
                    httpServletRequest.getSession().setAttribute("SESION_GUIAS", lstg);
                    sol = null;
                    return "listaGuia";
                }
                Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
                CambioEstatusSOMS ces = new CambioEstatusSOMS();
            	SimpleDateFormat sdiafechaSoms = new SimpleDateFormat("yyyy-MM-dd"); 
            	SimpleDateFormat sdHoraSoms = new SimpleDateFormat("HH:mm:ss"); 
    			Date date = new Date();
                
                String fechSistema = null;
				String horaSistema  = null;
				
				fechSistema = sdiafechaSoms.format(date);
				horaSistema =sdHoraSoms.format(date);
				
                ces.setId_solicitante("R4PL");
                ces.setId_peticion(sdf.format(Calendar.getInstance().getTime()));
                ces.setGuia(guia.getGuiaID());
                ces.setMensajeria(guia.getPl3Alias());

                String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_ESTATUS;
                GuiaEstatus guiaEstatusTmp = new GuiaEstatus();
                guiaEstatusTmp.setEstatus(guia.getEstatus());
                guiaEstatusTmp.set_3plAlias(guia.getPl3());
                String estatus3pl = guiaService.getEstatus3pl(guiaEstatusTmp, endPoint, strToken);
//              //OMS
//				com.liverpool.fourpl.beans.Estatus estatusLiv = utilDao.getEstatus(sol.getPl3().getId(), estatus3pl, sol.getHdr().getRemitente().getTipoCentro());


                ces.setEstatus_3pl(estatus3pl);
                ces.setEstatus_4pl(guia.getEstatus());
                ces.setReferencia(guia.getReferencia());
                ces.setEmpresa(guia.getEmpresa());
                ces.setFecha_evento(fechSistema);
				ces.setHora_evento(horaSistema);
				ces.setFecha_Sistema(fechSistema);
				ces.setHora_Sistema(horaSistema);
				ces.setTipo_guia(guia.getTipo_guia());
                
                
                String strLogSingle = guia.getGuiaID() + "," + guia.getReferencia() + "," + guia.getPl3() + ";";
                //Los reportes no esperan la respuesta de SOMS
                strLog = new StringBuffer();
                try {                	  
                	ObjectMapper objectMapper = new ObjectMapper();
                	String usuarioJson = objectMapper.writeValueAsString(ces);
                	Respuesta3PL respuesta3PL = new Respuesta3PL();
                	
               	 // Se integra para direccionar al push
                    //Los reportes no esperan la respuesta de SOMS
                    try {
                    	/**
                    	 Implemantacio de push para notificar los estatus por carga de archivo	 **/
                    	
            		    String endPGuia1 = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+"/PushApi/3pl/cambioEstatusPush";
//            			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
            			SimpleDateFormat sdate2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                    	EstatusPush estapush = new EstatusPush();
                    	
                    	estapush.setThirdPL(user_Login.getUsuarioId()+"*");
                    	estapush.setTn_reference(guia.getReferencia());
                    	estapush.setCode(estatus3pl);
                    	estapush.setCommen("");
                    	estapush.setEstimated_delivery_date("");
                    	estapush.setTracking_number(guia.getGuiaID());
                    	estapush.setDate(sdate2.format(new Date()));
//                    	estapush.setInsertEstatusweb("WEB");
                    	
        				 respuesta3PL = guiaService.requestPushEstatus(estapush,strToken,endPGuia1);
                    	
        				
        				 if(respuesta3PL!=null && respuesta3PL.getTipo_respuesta()!=null && !respuesta3PL.getTipo_respuesta().isEmpty()) {
                             if (!"OK".equals(respuesta3PL.getTipo_respuesta())) {
                                 addFieldError("errors", respuesta3PL.getTipo_respuesta()+" : "+respuesta3PL.getRespuesta());
                             }else {
                                 addFieldError("ok", respuesta3PL.getTipo_respuesta());
                             }
                             
                             
                             
                             Gson gson = new Gson();
                             String json = gson.toJson(estapush);

                             System.out.println("PUSH_WEB: "+json);
                             
                         utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL, strLogSingle
                                        + guia.getRemision() + "," + guia.getEstatus3pl() + " Env\u00edo de cambio de estatus a SOMS: "+respuesta3PL.getTipo_respuesta()+" "+respuesta3PL.getRespuesta()),
                                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);

                  

                        strLog.append(strLogSingle + guia.getRemision()+ "," + guia.getEstatus3pl() + " Env\u00edo de cambio de estatus a SOMS/OMS: "+respuesta3PL.getRespuesta());
        				 }
        			} catch(Exception e) {
                        strLog.append(strLogSingle + guia.getRemision() + "," + guia.getEstatus3pl()
                                + " Error en env\u00edo de cambio de estatus a SOMS - " + e.getMessage() + " \n");
                        utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL, strLogSingle
                                        + guia.getRemision() + "," + guia.getEstatus3pl() + " Error en env\u00edo de cambio de estatus a SOMS - " + e.getMessage() + " \n"),
                                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                    }

                    strLog.append(strLogSingle + guia.getPl3() + "," + guia.getEstatus() + " Env\u00edo de cambio de estatus a SOMS/OMS: "+ respuesta3PL.getRespuesta());
                }catch(Exception e) {
                    strLog.append(strLogSingle + guia.getPl3() + "," + guia.getEstatus()
                            + " Error en env\u00edo de cambio de estatus a SOMS - " +  " \n");
                    utilService.guardarBitacora(Utils.newBitacora(getSession().getUsuarioId(),Constantes.PRIVILEGIOS_MODULO_REPORTES4PL, strLogSingle
                                    + guia.getPl3() + "," + guia.getEstatus() + " Error en env\u00edo de cambio de estatus a SOMS - " + e.getMessage() + " \n"),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
                }
            }
        }
        httpServletRequest.getSession().setAttribute("SESION_GUIAS", lstg);
        sol = null;
        return "listaGuia";
    }

    public Boolean validaEstatusFinal(String estatus) {
        return "RALM".equals(estatus) || "ETOT".equals(estatus);
    }

    public String initContraGuiaForma() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        httpServletRequest.getSession().setAttribute("SESION_CONTRGUIA", "TRUE");
        sol = new SolicitudGuia();
        if(strToken != null) {
            if(isValidSession()) {
                if(empresa==null || empresa.equals("")) {
                    empresa = getSession().getCentroEmpresa();
                }
                llenaPermisos();
                llenaListas(strToken, empresa);

                llenaLP();
                return "formaContraGuia";
            } else {
                return "login";
            }
        } else {
            return "login";
        }
    }

    public String initDevolBTMKPForma() {
        
        clearFieldErrors();
        
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        httpServletRequest.getSession().setAttribute("SESION_GUIAPRINT", null);
        httpServletRequest.getSession().setAttribute("SESION_CONTRGUIA", "FALSE");
        
        if(strToken == null || !isValidSession()) {
            return "login";
        }
        
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        
        llenaPermisos();
        
        return "formaDevolBTMKP";
    }
    
    public String initConciEstatusForma() {

        clearFieldErrors();

        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

        if(strToken == null || !isValidSession()) {
            return "login";
        }

        String endpoint = 
                //"http://localhost:8080"
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)
                +Constantes.ENDPOINT_ESTATUS
                +"/conciliacion";

        cfs = guiaService.getEstatusConciliacionFile(endpoint, strToken);
        httpServletRequest.getSession().setAttribute("SESION_CFS", cfs);

        if(cfs == null) {
            addFieldError("errors", "Error consultando los archivos de conciliaci&oacute;n, contacte a su administrador");
            return "formaConciliacionEstatus";
        }


        return "formaConciliacionEstatus";
    }
    
    @SuppressWarnings("unchecked")
    public String btnDownloadFiles() {
        clearFieldErrors();

        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

        if(strToken == null || !isValidSession()) {
            return "login";
        }

        cfs = (List<ConciliacionFile>) httpServletRequest.getSession().getAttribute("SESION_CFS");

        Type mapType = new TypeToken<Map<String, Boolean>>(){}.getType();
        Map<String, Boolean> files = JsonHelper.fromJson(jsonFilesSelected, mapType);

        String endpoint = 
                //"http://localhost:8080"
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)
                +Constantes.ENDPOINT_ESTATUS
                +"/conciliacion/download";

        for(Entry<String, Boolean> file : files.entrySet()) {

            if(!file.getValue()) {
                continue;
            }

            inputStream = guiaService.getDownloadConciliacionFile(endpoint, strToken, file.getKey());
            if(inputStream == null) {
                addFieldError("errors", "Error descargando archivo, contacte a su administrador");
                return "formaConciliacionEstatus";
            }
            fileName = file.getKey();

            addFieldError("OK", "Archivo descargado : " + file.getKey());
            break;
        }

        return "formaConciliacionEstatusDownload"; 
    }

    @SuppressWarnings("unchecked")
    public String btnDeleteFiles() {
        clearFieldErrors();

        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");

        if(strToken == null || !isValidSession()) {
            return "login";
        }

        cfs = (List<ConciliacionFile>) httpServletRequest.getSession().getAttribute("SESION_CFS");
        Type mapType = new TypeToken<Map<String, Boolean>>(){}.getType();
        Map<String, Boolean> files = JsonHelper.fromJson(jsonFilesSelected, mapType);

        String endpoint = 
                //"http://localhost:8080"
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_ESTATUS)
                +Constantes.ENDPOINT_ESTATUS
                +"/conciliacion";

        for(Entry<String, Boolean> file : files.entrySet()) {

            if(!file.getValue()) {
                continue;
            }

            if(guiaService.getDeleteConciliacionFile(endpoint, strToken, file.getKey())) {
                addFieldError("OK", "Archivo borrado correctamente : " + file.getKey());
            }else {
                addFieldError("errors", "Error al borrar arhcivo : " + file.getKey() + ", contacte a su administrador");
            }
        }

        if(!files.isEmpty()){
            cfs = guiaService.getEstatusConciliacionFile(endpoint, strToken);
        }else {
            addFieldError("OK", "No se selecciono ningun documento para borrar");
        }

        return "formaConciliacionEstatus"; 
    }

    public String consultaContraguia() {
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        if(strToken != null) {
            if(!isValidSession()) {
                return "login";
            }
        } else {
            return "login";
        }
        if(empresa==null || empresa.equals("")) {
            empresa = getSession().getCentroEmpresa();
        }
        llenaPermisos();

        this.llenaListas(strToken, empresa);
        Map<String, String> mapParam = utilService.getParametros();
        Res  res = new Res();
        String mensajetodo = null;
        try {
        	if (sol.getHdr().getRemitente().getRemision() == null || sol.getHdr().getRemitente().getRemision().isEmpty()) {
    			addFieldError("errors", "Capture campos obligatorios");
    			addFieldError("err_remision", "Remision Obligatorio");
    			return "formaContraGuia";
    		}
            //busca datos de la contraguia
            ObtieneSku osku = new ObtieneSku();
            osku.setOrderId(sol.getHdr().getRemitente().getRemision() + Constantes.COMPLEMENTO_REMISION);
              res = guiaService.buscaSKU(osku, mapParam.get(Constantes.PARAMETER_ENDPOINT_CONTRAGUIA));
            if(res!=null && res.getCentroId()!=01) {
                //se agrega exclusion de guias que tienen no guias en cero
                int noguias = 0;
                try {
                    noguias = Integer.parseInt(res.getTotal_guias());
                }catch(Exception x) {
                    x.getMessage();
                }
                // Validacion Contra guias aun que manden cero pasa la contraguia S9_Q3
                if(noguias >= 0) {
                    //llena la referencia con el consecutivo
                    long cons = res.getConsecutivo();
                    cons = cons+1;
                    String referencia = Utils.rellenarCeros(String.valueOf(cons), 10);
                    sol.getHdr().getRemitente().setReferencia(sol.getHdr().getRemitente().getRemision() + referencia);

                    //articulos
                    httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", res.getLstart());

                    //busca informacion del seller
                    String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get";
                    Center center = new Center();
                    center.setCentroEmpresa(mapParam.get(Constantes.ID_EMPRESA_MKPL));
                    center.setCentroId(String.valueOf(res.getCentroId()));
                    ResponseJSon responseObj = centrosService.requestCenter(center, endCentro, strToken);
                    Gson gson = new Gson();
                    String jsonStr = new String();
                    ObjectMapper Obj = new ObjectMapper();


                    try {
                        jsonStr = Obj.writeValueAsString(responseObj.getData());
                        center = gson.fromJson(jsonStr, Center.class);
                        // FOD 2020 Cambio no exite Centro para Market
                        if (center.getCentroCalle().isEmpty() || center.getCentroCalle() == null) {
                            addFieldError("errors", "No exite  Centro para Marketplace");
                            return "formaContraGuia";
                        }
                        Destinatario des = new Destinatario();
                        des.setNombre_cliente(center.getCentroNombre().toUpperCase());
                        des.setEmail_cliente(center.getCentroCorreo());
                        des.setTel_cliente(Utils.getNoNulo(center.getCentroTelefono()));
                        des.setCalle_cliente(Utils.getNoNulo(center.getCentroCalle()));
                        des.setNum_ext_cliente(Utils.getNoNulo(center.getCentroNumExt()));
                        des.setNum_int_cliente(Utils.getNoNulo(center.getCentroNumInt()));
                        des.setEntre_calles(Utils.getNoNulo(center.getCentroEntreCalles()));
                        des.setColonia_cliente(Utils.getNoNulo(center.getCentroAsentamiento()));
                        des.setCp_cliente(center.getCentroCP());
                        des.setDelegacion_municipio_cliente(Utils.getNoNulo(center.getCentroMunicipio()));
                        des.setCiudad_cliente(Utils.getNoNulo(center.getCentroCiudad()));
                        des.setEstado_cliente(Utils.getNoNulo(center.getCentroEstado()));
                        des.setPais_cliente(Utils.getNoNulo(center.getCentroPais()));
                        des.setCentroEmpresa(center.getCentroEmpresa());
                        des.setCentroIDEntrega(center.getCentroId());
                        sol.getHdr().setDestinatario(des);
                         try {
                             httpServletRequest.getSession().setAttribute("SESION_PLRESTRINGIDOS",center.get_3plRestringidosCenter());
						} catch (Exception e) {
							// TODO: handle exception
						}
                    }catch(Exception ex) {
                        ex.getMessage();
                    }
                } else {
                    //addFieldError("errors", "Remisi\u00f3n exclu\u00edda. No. de Guias = 0");
                	addFieldError("contraguia", res.getMsj().toString());
                    return "formaContraGuia";
                }
            }else {
            	
            	if (res.getTipomensaje().equals("SELL")) {
            		
            		
            		addFieldError("contraguia", res.getMsj().toString());
                    return "formaContraGuia";
					
				}else if ((res.getTipomensaje().equals("EXC"))) {
					addFieldError("errors", res.getMsj().toString());
                    return "formaContraGuia";					
				}
            	
                // Obtener el mensaje desde Broker
                //addFieldError("errors", "No se exite la Remisi\u00f3n.");
//                addFieldError("contraguia", "El seller administra las guias de retorno, favor de dar clic en el boton solicitar e intentar consultar o imprimir la guia en 2 horas");
//                return "formaContraGuia";
            }

        }catch(Exception ex) {
            //ADD CB Local, eliminar cunado se despliegue a QA
            //addFieldError("contraguia", "Posible solicitud de contraguia");
        	 if (res.getMsj()!= null) {
     			addFieldError("errors", res.getMsj().toString());
        	 }else {
                 addFieldError("errors", "Exception en consulta de Remision");

        	 }

            ex.getMessage();
            
        }
        return "formaContraGuia";
    }
    
    public String consultaGuiaBTMKP() {
        clearFieldErrors();

        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);

        if(strToken == null || !isValidSession()) {
            return "login";
        }
        
        if(StringUtils.isEmpty(sol.getBigTicketMKP().getNumOrd())) {
            return "formaDevolBTMKP";
        }

        Map<String, String> mapParam = utilService.getParametros();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        try {
            //busca datos de la contraguia
            ObtieneSku osku = new ObtieneSku();
            osku.setOrderId(sol.getBigTicketMKP().getNumOrd() + Constantes.COMPLEMENTO_REMISION);
            Res  res = guiaService.buscaSKU(osku, mapParam.get(Constantes.PARAMETER_ENDPOINT_CONTRAGUIA));
            
            if(res.getCentroId()== 0l) {
                addFieldError("errors", res.getMsj().toString());
                return "formaDevolBTMKP";
            }

            if(res.getLstart() == null || res.getLstart().size() == 0) {
                addFieldError("errors", "La orden " + sol.getBigTicketMKP().getNumOrd() + " no contiene SKU's");
                return "formaDevolBTMKP";
            }

            sol.getBigTicketMKP().setTipoProducto("Big Ticket");
            sol.getBigTicketMKP().setOrigen(StringUtils.isEmpty(getSession().getCentroNombre()) ? getSession().getCentroId() : getSession().getCentroNombre());
            sol.getBigTicketMKP().setDestino("Devolucion a PLAN bodega 811 logistica inversa");
            sol.getBigTicketMKP().setNumPzs("1");

            //articulos
            httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", res.getLstart());

            //busca informacion del seller
            String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get";
            Center center = new Center();
            center.setCentroEmpresa(mapParam.get(Constantes.ID_EMPRESA_MKPL));
            center.setCentroId(String.valueOf(res.getCentroId()));
            ResponseJSon responseObj = centrosService.requestCenter(center, endCentro, strToken);
            Gson gson = new Gson();
            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();


            try {
                jsonStr = Obj.writeValueAsString(responseObj.getData());
                center = gson.fromJson(jsonStr, Center.class);
                if (center.getCentroCalle().isEmpty() || center.getCentroCalle() == null) {
                    addFieldError("errors", "No exite  Centro para Marketplace");
                    return "formaDevolBTMKP";
                }
                sol.getBigTicketMKP().setIdSeller(center.getCentroId());
                sol.getBigTicketMKP().setNomSeller(center.getCentroNombre());
                sol.getBigTicketMKP().setFechaImpr(sdf.format(new Date()));

            }catch(Exception ex) {
                addFieldError("errors", "Respuesta del servicio no soportada: " + ExceptionUtils.getRootCauseMessage(ex));
            }

        }catch(Exception ex) {
            addFieldError("errors", "Exception en consulta de n&uacute;mero de orden: " + ExceptionUtils.getRootCauseMessage(ex));
        }

        return "formaDevolBTMKP";
    }

    private boolean rutinaReenvioGuiaSOMS(GuiaResponse guiaP, String endPGuia, String strToken) {
        boolean correcto = true;
        boolean isFallo = false;
        Respuesta4PL pl4 = new Respuesta4PL();
        pl4.setId_solicitante(guiaP.getUsuario());
        pl4.setId_peticion(sdf.format(Calendar.getInstance().getTime()));
        pl4.setEmpresa(guiaP.getEmpresa());
        pl4.setReferencia(guiaP.getReferencia());
        pl4.setGuia(guiaP.getGuiaID());
        pl4.setMensajeria(guiaP.getPl3Alias());
        pl4.setRespuesta("01");
        pl4.setDes_respuesta("CREADA");

        try {
            ResponseJSon rJson = utilService.requestBrokerGatewayGG(pl4, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_GUIASOMS));
            if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty()) {
                String endPointUpdate = endPGuia + "/updateGuiaEstatusSOMS";
                SolicitudGuia sol = new SolicitudGuia();
                Hdr hdr = new Hdr();
                Remitente rem = new Remitente();
                PL3 pl3 = new PL3();
                rem.setCentro(guiaP.getCentro());
                rem.setEmpresa(guiaP.getEmpresa());
                hdr.setRemitente(rem);
                pl3.setId(guiaP.getPl3id());
                sol.setGuiaid(guiaP.getGuiaID());
                sol.setHdr(hdr);
                sol.setPl3(pl3);
                sol.setCodSOMS(rJson.getCode());
                sol.setResSOMS(rJson.getMessage());
                guiaService.requestUpdateEstatus(sol, strToken, endPointUpdate);
                if(!rJson.getCode().equals(Constantes.ESTATUS_VALIDO_SOMS)) {
                    isFallo = true;
                }
            }else {
                isFallo = true;
            }
        }catch(Exception exj) {
            isFallo = true;
            exj.printStackTrace();
        }
        if(isFallo) {
            GuiaEstatus guiaEstatus = new GuiaEstatus();
            guiaEstatus.set_3PLID(guiaP.getPl3id());
            guiaEstatus.setGuiaID(guiaP.getGuiaID());
            guiaEstatus.setCentroEmpresa(guiaP.getEmpresa());
            guiaEstatus.setCentroID(guiaP.getCentro());
            guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_CANCELADA);
            guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
            guiaEstatus.setEstatus(Constantes.ESTATUS_CANCELADA);
            guiaEstatus.setIdCreacion(getSession().getUsuarioId());
            guiaEstatus.setPl3ID(guiaP.getPl3id());

            String endPInsEst = endPGuia + "/insertGuiaEstatus";
            guiaService.requestGuiaEstatus(guiaEstatus, endPInsEst, strToken);
            correcto = false;

        }
        return correcto;
    }

    private boolean rutinaReenvioEWM(GuiaResponse guiaP, String endPGuia, String strToken) {
        boolean correcto = true;
        EnviaGuiaZPLEWM zpl = new EnviaGuiaZPLEWM();
        zpl.setGuia(guiaP.getGuiaID());
        zpl.setRemision(guiaP.getRemision());
        zpl.setEtiqueta(guiaP.getEtiqueta());
        zpl.setAlias3pl(guiaP.getPl3Alias());
        zpl.setReferencia(guiaP.getReferencia());
        try {
            ResponseJSon rJson = utilService.requestBrokerGatewayEWM(zpl, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_EWM));
            if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty() && rJson.getCode().equals(Constantes.ESTATUS_VALIDO_EWM)) {
                String endPointUpdate = endPGuia + "/updateGuiaEstatusEWM";
                SolicitudGuia sol = new SolicitudGuia();
                Hdr hdr = new Hdr();
                Remitente rem = new Remitente();
                PL3 pl3 = new PL3();
                rem.setCentro(guiaP.getCentro());
                rem.setEmpresa(guiaP.getEmpresa());
                hdr.setRemitente(rem);
                pl3.setId(guiaP.getPl3id());
                sol.setGuiaid(guiaP.getGuiaID());
                sol.setHdr(hdr);
                sol.setPl3(pl3);
                sol.setCodSOMS(rJson.getCode());
                sol.setResSOMS(rJson.getMessage());
                guiaService.requestUpdateEstatus(sol, strToken, endPointUpdate);
            }
        }catch(Exception exj) {
            exj.printStackTrace();
        }
        return correcto;
    }

    private boolean rutinaEnvioEstatusSOMS(GuiaResponse guiaP, String endPGuia, String strToken) {

        boolean correcto = true;
        GuiaEstatus guiaEstatus = new GuiaEstatus();
        guiaEstatus.set_3PLID(guiaP.getPl3id());
        guiaEstatus.setGuiaID(guiaP.getGuiaID());
        guiaEstatus.setCentroEmpresa(guiaP.getEmpresa());
        guiaEstatus.setCentroID(guiaP.getCentro());
        guiaEstatus.setGuiaEstatus(Constantes.ESTATUS_IMPRESA);
        guiaEstatus.setGuiaEstatusIDCreacion(getSession().getUsuarioId());
        guiaEstatus.setEstatus(Constantes.ESTATUS_IMPRESA);
        guiaEstatus.setIdCreacion(getSession().getUsuarioId());
        guiaEstatus.setPl3ID(guiaP.getPl3id());

        String endPInsEst = endPGuia + "/insertGuiaEstatus";
        ResponseJSon responseJSon = guiaService.requestGuiaEstatus(guiaEstatus, endPInsEst, strToken);

        if(responseJSon.getCode().equals(Constantes.RESPONSE_OK)) {
            CambioEstatusSOMS ces = new CambioEstatusSOMS();
            SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmSS");
            ces.setId_solicitante(guiaP.getIdCreacion());
            ces.setId_peticion(sdf.format(new Date()));
            ces.setGuia(guiaP.getGuiaID());
            ces.setMensajeria(utilService.getName3PL(guiaP.getPl3id(),"3PLAlias"));
            ces.setEstatus_3pl(Constantes.ESTATUS_IMPRESA);
            ces.setEstatus_4pl(utilService.buscaEstatusLiverpool(Constantes.ESTATUS_IMPRESA, guiaP.getPl3id()));
            ces.setReferencia(utilService.getGuiaRef(guiaP.getGuiaID(), guiaP.getEmpresa(), guiaP.getCentro(), guiaP.getPl3id()));
            ces.setEmpresa(guiaP.getEmpresa());
            try {
                ResponseJSon rJson = utilService.requestBrokerGateway(ces, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_SOMS));
                if(rJson!=null && rJson.getCode()!=null && !rJson.getCode().isEmpty()) {
                    String endPointUpdate = endPGuia + "/updateEstatusSOMS";
                    SolicitudGuia sol = new SolicitudGuia();
                    Hdr hdr = new Hdr();
                    Remitente rem = new Remitente();
                    PL3 pl3 = new PL3();
                    rem.setCentro(guiaP.getCentro());
                    rem.setEmpresa(guiaP.getEmpresa());
                    hdr.setRemitente(rem);
                    pl3.setId(guiaP.getPl3id());
                    sol.setGuiaid(guiaP.getGuiaID());
                    sol.setHdr(hdr);
                    sol.setPl3(pl3);
                    sol.setIdEstatus("02");
                    sol.setCodSOMS(rJson.getCode());
                    sol.setResSOMS(rJson.getMessage());
                    guiaService.requestUpdateEstatus(sol, strToken, endPointUpdate);
                }

            }catch(Exception e) {
                e.getMessage();
            }
        }
        return correcto;
    }

    public String solicitudContraguia () {
        String remision =null;
        String tienda =null;
        String nombreTienda =null;
        String tipoEtiqueta =null;

        String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        Usuario user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

        remision = sol.getHdr().getRemitente().getRemision() + Constantes.COMPLEMENTO_REMISION;
        tienda = user_Login.getCentroId();

        CentrosServiceImpl centerService = new CentrosServiceImpl();
        ResponseJSon responseJson = new ResponseJSon();
        Center center = new Center();
        center.setCentroEmpresa(user_Login.getCentroEmpresa());
        center.setCentroId(user_Login.getCentroId());

        try {
            ResponseJSon responseJSonCen = centerService.requestCenter(center,
                    getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get", authHeader);

            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                // Mensaje de error
                System.out.println("Error....." + responseJSonCen.getMessage());
                addFieldError("error", "No puedo obtener Centro" + user_Login.getCentroEmpresa() + "-" +user_Login.getCentroId());
                return "formaContraGuia";
            } else {
                Gson gson = new Gson();
                String jsonStr = new String();
                ObjectMapper Obj = new ObjectMapper();
                try {
                    jsonStr = Obj.writeValueAsString(responseJSonCen.getData());
                    center = gson.fromJson(jsonStr, Center.class);
                    nombreTienda = center.getCentroNombre();
                    tipoEtiqueta = center.getCentroTipoEtiqueta();

                    RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
                    HttpHeaders headers = new HttpHeaders();
                    headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
                    //Add CB Seteo de Solicitud
                    SolicitudGuiaExterna solicitud = new SolicitudGuiaExterna();
                    solicitud.setRemision(remision);
                    solicitud.setTienda(tienda);
                    solicitud.setNombreTienda(nombreTienda);
                    solicitud.setTipoEtiqueta(tipoEtiqueta);
                    //Get de EndPoint
                    String endPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_SCGE);
                    HttpEntity<SolicitudGuiaExterna> entity = new HttpEntity<>(solicitud, headers);
                    //ResponseEntity<String> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , String.class);
                    ResponseJSon result=restTemplate.postForObject(endPoint, entity, ResponseJSon.class);
                    jsonStr = Obj.writeValueAsString(result);
                    //Limpia el caracert \
                    //jsonStr = jsonStr.replace("\\", "");
                    responseJson = gson.fromJson(jsonStr, ResponseJSon.class);
                    if(responseJson.getCode().equals("201")) {
                        addFieldError("ok",  responseJson.getMessage());
                    } else {
                        addFieldError("errors", "Error en Envio de Contraguia: " +responseJson.getMessage());
                        return "formaContraGuia";
                    }

                    return "formaContraGuia";
                } catch(Exception e) {
                    addFieldError("errors", "Error en Envio de Contraguia (Exception) al MicroServicio");
                    return "formaContraGuia";
                }
            }
        } catch(Exception e) {
            addFieldError("ok", "Error Catch Contraguia, para Remision: "+ remision);
            return "formaContraGuia";
        }

    }
	/*---------------------------Obtine el centro al  ser seleccionado des de centroInit -----------------------------------*/

	public String centroInitGet() {
		
		bandeCentrofull = true;
		sol.getHdr().getDestinatario().setCentroIDEntrega("");
		String cen  = null;
		  clearFieldErrors();
	        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
	        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
	        if(strToken != null) {
	            if(!isValidSession()) {
	                 return "login";
	            }
	        } else {
	            return "login";
	        }
	        
	        try {
	            Center center = new Center();
	            cen = sol.getHdr().getRemitente().getIdcompuestofulfillment();
	           
	            if(cen==null || cen.equals("")|| cen.isEmpty()) { //busqueda por guia, remision, referencia o lp
		            addFieldError("errors", "Centro no capturado");
		            llenaPermisos();
			        this.llenaListas(strToken, empresa);
			        sol = new SolicitudGuia();
			        return "formaGuia";
		        }
	            center.setCentroEmpresa(getSession().getCentroEmpresa());
	            center.setCentroId(cen.substring(0,4));
	        	 //Es necesario buscar los datos del remitente para generacion de la guia
	            String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get";
	          
                ResponseJSon responseJSonCen = centrosService.requestCenter(center, endCentro, strToken);
				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					//service_bitacora.guardarBitacora(Utils.newBitacora(center.getCentroId(), Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),	getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			        
			        addFieldError("errors", responseJSonCen.getMessage());
		            llenaPermisos();
			        this.llenaListas(strToken, empresa);
			        sol = new SolicitudGuia();

					return "formaGuia";
				} else {
					Gson gson = new Gson();
					String jsonStr = new String();
					ObjectMapper Obj = new ObjectMapper();
					
					jsonStr = Obj.writeValueAsString(responseJSonCen.getData());
					center = gson.fromJson(jsonStr, Center.class);
					// Realizamos el llenado para los campos en 
					sol.getHdr().getDestinatario().setNombre_cliente(center.getCentroContacto());
					sol.getHdr().getDestinatario().setEmail_cliente(center.getCentroCorreo());
					sol.getHdr().getDestinatario().setCalle_cliente(center.getCentroCalle());
					sol.getHdr().getDestinatario().setLada_cliente("");
					sol.getHdr().getDestinatario().setNum_ext_cliente(center.getCentroNumExt());
					sol.getHdr().getDestinatario().setNum_int_cliente(center.getCentroNumInt());
					sol.getHdr().getDestinatario().setEdificio_cliente("");
					sol.getHdr().getDestinatario().setEntre_calles(center.getCentroEntreCalles());
					sol.getHdr().getDestinatario().setDelegacion_municipio_cliente(center.getCentroMunicipio());
					sol.getHdr().getDestinatario().setLada_cliente("");
					sol.getHdr().getDestinatario().setCiudad_cliente(center.getCentroCiudad());
					sol.getHdr().getDestinatario().setColonia_cliente(center.getCentroAsentamiento());
					sol.getHdr().getDestinatario().setEstado_cliente(center.getCentroEstado());
					sol.getHdr().getDestinatario().setPais_cliente(center.getCentroPais());
					sol.getHdr().getDestinatario().setTel_cliente(center.getCentroTelefono());
					sol.getHdr().getDestinatario().setCp_cliente(center.getCentroCP());
					
					if(empresa==null || empresa.equals("")) {
			            empresa = getSession().getCentroEmpresa();
			        }
			        llenaPermisos();
			        this.llenaListas(strToken, empresa);
				}
			} catch (Exception e) {
				 addFieldError("errors", "Error consultando centro : " + ExceptionUtils.getRootCauseMessage(e));
		         llenaPermisos();
			     this.llenaListas(strToken, empresa);
			     sol = new SolicitudGuia();
			     return "formaGuia";
			}

	        return "formaGuia";
	}
	public String centroInitGetFFC() {
		
		bandeCentrofull = true;
        Map<String, String> params = utilService.getParametros();
		sol.getHdr().getDestinatario().setCentroIDEntrega("");
		String cen  = null;
		  clearFieldErrors();
	        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
	        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
	        if(strToken != null) {
	            if(!isValidSession()) {
	                 return "login";
	            }
	        } else {
	            return "login";
	        }
	        
	        try {
	            Center center = new Center();
	            cen = sol.getHdr().getRemitente().getIdcompuestofulfillment();
	           
	            if(cen==null || cen.equals("")|| cen.isEmpty()) { //busqueda por guia, remision, referencia o lp
		            addFieldError("errors", "Centro no capturado");
		            llenaPermisos();
			        this.llenaListas(strToken, empresa);
			        sol = new SolicitudGuia();
			        return "formaGuiaFFC";
		        }
	            center.setCentroEmpresa(getSession().getCentroEmpresa());
	            center.setCentroId(cen.substring(0,4));
	        	 //Es necesario buscar los datos del remitente para generacion de la guia
	            String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get";
	          
                ResponseJSon responseJSonCen = centrosService.requestCenter(center, endCentro, strToken);
				if (responseJSonCen.getCode().compareTo("ERR") == 0) {
					//service_bitacora.guardarBitacora(Utils.newBitacora(center.getCentroId(), Constantes.PRIVILEGIOS_MODULO_CENTRO, responseJSonCen.getMessage()),	getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
			        
			        addFieldError("errors", responseJSonCen.getMessage());
		            llenaPermisos();
			        this.llenaListas(strToken, empresa);
			        sol = new SolicitudGuia();

					return "formaGuiaFFC";
				} else {
					Gson gson = new Gson();
					String jsonStr = new String();
					ObjectMapper Obj = new ObjectMapper();
					
					jsonStr = Obj.writeValueAsString(responseJSonCen.getData());
					center = gson.fromJson(jsonStr, Center.class);
					// Realizamos el llenado para los campos en 
					sol.getHdr().getDestinatario().setNombre_cliente(center.getCentroContacto());
					sol.getHdr().getDestinatario().setEmail_cliente(center.getCentroCorreo());
					sol.getHdr().getDestinatario().setCalle_cliente(center.getCentroCalle());
					sol.getHdr().getDestinatario().setLada_cliente("");
					sol.getHdr().getDestinatario().setNum_ext_cliente(center.getCentroNumExt());
					sol.getHdr().getDestinatario().setNum_int_cliente(center.getCentroNumInt());
					sol.getHdr().getDestinatario().setEdificio_cliente("");
					sol.getHdr().getDestinatario().setEntre_calles(center.getCentroEntreCalles());
					sol.getHdr().getDestinatario().setDelegacion_municipio_cliente(center.getCentroMunicipio());
					sol.getHdr().getDestinatario().setLada_cliente("");
					sol.getHdr().getDestinatario().setCiudad_cliente(center.getCentroCiudad());
					sol.getHdr().getDestinatario().setColonia_cliente(center.getCentroAsentamiento());
					sol.getHdr().getDestinatario().setEstado_cliente(center.getCentroEstado());
					sol.getHdr().getDestinatario().setPais_cliente(center.getCentroPais());
					sol.getHdr().getDestinatario().setTel_cliente(center.getCentroTelefono());
					sol.getHdr().getDestinatario().setCp_cliente(center.getCentroCP());					
					if(empresa==null || empresa.equals("")) {
			            empresa = getSession().getCentroEmpresa();
			        }
			        llenaPermisos();
			        this.llenaListas(strToken, empresa);
				}
			} catch (Exception e) {
				 addFieldError("errors", "Error consultando centro : " + ExceptionUtils.getRootCauseMessage(e));
		         llenaPermisos();
			     this.llenaListas(strToken, empresa);
			     sol = new SolicitudGuia();
			     return "formaGuiaFFC";
			}

	        return "formaGuiaFFC";
	}
	
	public String getCentroDestino() {
	    bandeCentrofull = false;
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        
        if(StringUtils.isEmpty(strToken) || !isValidSession()) {
            return "login";
        }
        
        llenaPermisos();
        this.llenaListas(strToken, empresa);
    
        try {
            
            if(solContra == null ||  StringUtils.isEmpty(solContra.getCentroDestino())) {
                addFieldError("errors", "Centro no capturado");
                return "formaGuia";
            }
            
            String[] cen = solContra.getCentroDestino().split(",");
            
            Center centerSelected = new Center();
            centerSelected.setCentroEmpresa(StringUtils.trim(cen[0]));
            centerSelected.setCentroId(StringUtils.trim(cen[1]));
            
             //Es necesario buscar los datos del remitente para generacion de la guia
            String endCentro = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/get";
            
            ResponseJSon responseJSonCen = centrosService.requestCenter(centerSelected, endCentro, strToken);
            if (responseJSonCen.getCode().compareTo("ERR") == 0) {
                addFieldError("errors", "Error consultando centro : " + responseJSonCen.getMessage());
                sol = new SolicitudGuia();
                return "formaGuia";
            } 
            
            centerSelected = JsonHelper.fromJson(JsonHelper.toJson(responseJSonCen.getData()), Center.class);
            
            // Realizamos el llenado para los campos en
            sol.getHdr().getRemitente().setCentro_destino(centerSelected.getCentroId());
            sol.getHdr().getDestinatario().setNombre_cliente(centerSelected.getCentroContacto());
            sol.getHdr().getDestinatario().setEmail_cliente(centerSelected.getCentroCorreo());
            sol.getHdr().getDestinatario().setCalle_cliente(centerSelected.getCentroCalle());
            sol.getHdr().getDestinatario().setLada_cliente("");
            sol.getHdr().getDestinatario().setNum_ext_cliente(centerSelected.getCentroNumExt());
            sol.getHdr().getDestinatario().setNum_int_cliente(centerSelected.getCentroNumInt());
            sol.getHdr().getDestinatario().setEdificio_cliente("");
            sol.getHdr().getDestinatario().setEntre_calles(centerSelected.getCentroEntreCalles());
            sol.getHdr().getDestinatario().setDelegacion_municipio_cliente(centerSelected.getCentroMunicipio());
            sol.getHdr().getDestinatario().setLada_cliente("");
            sol.getHdr().getDestinatario().setCiudad_cliente(centerSelected.getCentroCiudad());
            sol.getHdr().getDestinatario().setColonia_cliente(centerSelected.getCentroAsentamiento());
            sol.getHdr().getDestinatario().setEstado_cliente(centerSelected.getCentroEstado());
            sol.getHdr().getDestinatario().setPais_cliente(centerSelected.getCentroPais());
            sol.getHdr().getDestinatario().setTel_cliente(centerSelected.getCentroTelefono());
            sol.getHdr().getDestinatario().setCp_cliente(centerSelected.getCentroCP());
            
//            if(empresa==null || empresa.equals("")) {
//                empresa = getSession().getCentroEmpresa();
//            }
            
        } catch (Exception e) {
             addFieldError("errors", "Error consultando centro : " + ExceptionUtils.getRootCauseMessage(e));
             e.printStackTrace();
             sol = new SolicitudGuia();
        }

        return "formaGuia";

    }
	
	public String consultaArticulos() {
        
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        
        if(StringUtils.isEmpty(strToken) || !isValidSession()) {
            return "login";
        }
        
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        llenaPermisos();
        this.llenaListas(strToken, empresa);
        
        if(StringUtils.isEmpty(sol.getHdr().getRemitente().getReferencia())
                || solContra == null
                || StringUtils.isEmpty(solContra.getGuiaId())
                || StringUtils.isEmpty(solContra.getCentroOrigen())
                || StringUtils.isEmpty(solContra.getPlId())){
            return "formaGuia";
        }
        
        String referencia = sol.getHdr().getRemitente().getReferencia();

        //Busca los datos completos de la guia
        String endPointConsulta = 
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+
                Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID";
        
        GuiaRequest gr = new GuiaRequest();
        gr.setValor(solContra.getGuiaId());
        gr.setEmpresa(solContra.getEmpresa());
        gr.setCentro(solContra.getCentroOrigen());
        gr.setPl3(solContra.getPlId());
        ResponseJSon responseObj = guiaService.buscaGuias(gr, strToken, endPointConsulta);
        
        if(responseObj.getCode().equals("ERR")) {
            addFieldError("errors", "Error buscando articulos : " + responseObj.getMessage());
            return "formaGuia";
        }
        
        SolicitudGuia solG = JsonHelper.fromJson(JsonHelper.toJson(responseObj.getData()), SolicitudGuia.class);
        
        List<Articulos> articulos = solG.getArticulos().stream().filter(art -> referencia.contains(art.getLp())).collect(Collectors.toList());
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", articulos);
        
        return "formaGuia";
    }
	
	public String consultaArticulosFFC() {
        
        clearFieldErrors();
        String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
        
        if(StringUtils.isEmpty(strToken) || !isValidSession()) {
            return "login";
        }
        
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", null);
        llenaPermisos();
        this.llenaListas(strToken, empresa);
        
        if(StringUtils.isEmpty(sol.getHdr().getRemitente().getReferencia())
                || solContra == null
                || StringUtils.isEmpty(solContra.getGuiaId())
                || StringUtils.isEmpty(solContra.getCentroOrigen())
                || StringUtils.isEmpty(solContra.getPlId())){
            return "formaGuiaFFC";
        }
        
        String referencia = sol.getHdr().getRemitente().getReferencia();

        //Busca los datos completos de la guia
        String endPointConsulta = 
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+
                Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID";
        
        GuiaRequest gr = new GuiaRequest();
        gr.setValor(solContra.getGuiaId());
        gr.setEmpresa(solContra.getEmpresa());
        gr.setCentro(solContra.getCentroOrigen());
        gr.setPl3(solContra.getPlId());
        ResponseJSon responseObj = guiaService.buscaGuias(gr, strToken, endPointConsulta);
        
        if(responseObj.getCode().equals("ERR")) {
            addFieldError("errors", "Error buscando articulos : " + responseObj.getMessage());
            return "formaGuia";
        }
        
        SolicitudGuia solG = JsonHelper.fromJson(JsonHelper.toJson(responseObj.getData()), SolicitudGuia.class);
        
        List<Articulos> articulos = solG.getArticulos().stream().filter(art -> referencia.contains(art.getLp())).collect(Collectors.toList());
        httpServletRequest.getSession().setAttribute("SESION_ARTICULOS", articulos);
        
        return "formaGuiaFFC";
    }
    

    public boolean getIsContraguia() {
        return isContraguia;
    }

    public void setIsContraguia(boolean isContraguia) {
        this.isContraguia = isContraguia;
    }

    public SolicitudContraGuia getSolContra() {
        return solContra;
    }

    public void setSolContra(SolicitudContraGuia solContra) {
        this.solContra = solContra;
    }
}

class SolicitudGuiaExterna {

	private String remision;
	private String tienda;
	private String nombreTienda;
	private String tipoEtiqueta;

	public String getRemision() {
		return remision;
	}

	public void setRemision(String remision) {
		this.remision = remision;
	}

	public String getTienda() {
		return tienda;
	}

	public void setTienda(String tienda) {
		this.tienda = tienda;
	}

	public String getNombreTienda() {
		return nombreTienda;
	}

	public void setNombreTienda(String nombreTienda) {
		this.nombreTienda = nombreTienda;
	}

	public String getTipoEtiqueta() {
		return tipoEtiqueta;
	}

	public void setTipoEtiqueta(String tipoEtiqueta) {
		this.tipoEtiqueta = tipoEtiqueta;
	}
}

