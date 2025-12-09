package com.liverpool.fourpl.action;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.servlet.ServletOutputStream;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Bitacora;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.IndCantidad;
import com.liverpool.fourpl.beans.IndCostos;
import com.liverpool.fourpl.beans.IndEficiencia;
import com.liverpool.fourpl.beans.IndTiempo;
import com.liverpool.fourpl.beans.RequestIndicadores;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.service.IndicadoresService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.ExcelGenerator;
import com.liverpool.fourpl.util.IndicadoTiempoMes;
import com.liverpool.fourpl.util.Utils;

public class IndicadoresAction extends BaseAction {

	private static final long serialVersionUID = 1L;

	@Autowired
	IndicadoresService indicadoresService;

	@Autowired(required=false)
	@Qualifier("requestIndicadoresSingleton")
	private RequestIndicadores requestIndicadores;

	private List<RequestIndicadores> listRequestIndicadores;

	private List<IndCantidad> listIndCantidad;

	private List<IndCostos> listIndCostos;

	@Autowired(required=false)
	@Qualifier("indEficienciaSingleton")
	private IndEficiencia subEficName;

	private List<IndEficiencia> listIndEficiencia;

	private List<IndTiempo> listIndTiempo;

	private List<IndTiempo> listIndTiempoDia;

	@Autowired
	private UtilService utilService;

	private String anioName;
	private String mesName;
	private String fecha;
	private String tienda;
	private String empresa;
	private List<IndEficiencia> listEfic;
	private List<IndicadoTiempoMes> listTiempoMes;
    private boolean tiempo = false;



	public String initCantidades() {
		if(isValidSession()) {
		    String centro = "";
			String empresa = getSession().getCentroEmpresa();
			if(!isAdmin() && !hasPrivilege("Otros", "IND-ALL")) {
				centro = getSession().getCentroId();
			}
			requestIndicadores = new RequestIndicadores();
			httpServletRequest.getSession().setAttribute("LISTA_ANIOS", obtenerListaAnios(setReqDatos(Constantes.INDICADOR_CANTIDADES,null, requestIndicadores, empresa, centro, null)));
			obtenerIndCantidades(setReqDatos(anioName,null, requestIndicadores, empresa, centro, null));
			return "cantidades";
		} else return "login";
	}

	public String initCostos() {
		if(isValidSession()) {
			String centro = "";
			String empresa = getSession().getCentroEmpresa();
			if(!isAdmin() && !hasPrivilege("Otros", "IND-ALL")) {
				centro = getSession().getCentroId();
			}
			requestIndicadores = new RequestIndicadores();
			httpServletRequest.getSession().setAttribute("LISTA_ANIOS", obtenerListaAnios(setReqDatos(Constantes.INDICADOR_COSTOS,null, requestIndicadores, empresa, centro, null)));
			obtenerIndCostos(setReqDatos(anioName,null, requestIndicadores, empresa, centro, null));
			return "costos";
		} else {
			return "login";
		}
	}

	public String initEficiencia() {
		if(isValidSession()) {
			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			String scentro = "";
			String sempresa = "";
			String idCompuestoNew = "";
			
			if(!isAdmin()) {
				sempresa = getSession().getCentroEmpresa();
			}else {
				if(empresa==null || empresa.equals("")) {
					empresa = getSession().getCentroEmpresa();
					sempresa = getSession().getCentroEmpresa();
				}else {
					sempresa = empresa;
				}
			}
			
			this.llenaListas(strToken, sempresa);
			
			if(tienda!=null && !tienda.isEmpty()) {
				@SuppressWarnings("unchecked")
				List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
				boolean existe = false;
				for(Center cen : lstc) {
					if(cen.getCentroNombre().toUpperCase().equals(tienda.toUpperCase())) {
						existe = true;
						idCompuestoNew = cen.getIdcompuesto();
						break;
					}
				}
				if(existe) {
					String[] separa = idCompuestoNew.split(",");
					sempresa = separa[0];
					scentro = separa[1];
				}else {
					tienda = "";
				}
			} else {
			    if(!isAdmin() && !hasPrivilege("Otros", "IND-ALL")) {
					scentro = getSession().getCentroId();
				}
			}
			requestIndicadores = new RequestIndicadores();
			httpServletRequest.getSession().setAttribute("LISTA_ANIOS", obtenerListaAnios(setReqDatos(Constantes.INDICADOR_EFICIENCIA,null, requestIndicadores, sempresa, scentro, null)));
			obtenerIndEficiencia(setReqDatos(anioName,null, requestIndicadores, sempresa, scentro, null));
			return "eficiencia";
		} else {
			return "login";
		}
	}

	public String initEficienciaGrafica() {
		if(isValidSession()) {
			httpServletRequest.getSession().setAttribute("EFICIENCIA_GRAFICA", subEficName);
			return "eficienciaGrafica";
		} else return "login";
	}

	public String initTiempos() {
		if(isValidSession()) {
			requestIndicadores = new RequestIndicadores();
			String strToken = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			String scentro = "";
			String sempresa = "";
			String idCompuestoNew = "";
			
			if(!isAdmin()) {
				sempresa = getSession().getCentroEmpresa();
			}else {
				if(this.empresa==null || this.empresa.equals("")) {
					sempresa = getSession().getCentroEmpresa();
					this.empresa = getSession().getCentroEmpresa();
				}else {
					sempresa = this.empresa;
				}
			}
			if(!isAdmin() && !hasPrivilege("Otros", "IND-ALL")) {
				scentro = getSession().getCentroId();
			}
			
			//lista centro
			this.llenaListas(strToken, sempresa);
			//anios y meses
			httpServletRequest.getSession().setAttribute("LISTA_ANIOS", obtenerListaAnios(setReqDatos(Constantes.INDICADOR_TIEMPO, mesName, requestIndicadores, sempresa, scentro, fecha)));
			listaTempoMes();

			if(tienda!=null && !tienda.isEmpty()) {
				@SuppressWarnings("unchecked")
				List<Center> lstc = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_CENTROS");
				boolean existe = false;
				for(Center cen : lstc) {
					if(cen.getCentroNombre().toUpperCase().equals(tienda.toUpperCase())) {
						existe = true;
						idCompuestoNew = cen.getIdcompuesto();
						break;
					}
				}
				if(existe) {
					String[] separa = idCompuestoNew.split(",");
					sempresa = separa[0];
					scentro = separa[1];
				}else {
					tienda = "";
				}
			} else {
			    if(!isAdmin() && !hasPrivilege("Otros", "IND-ALL")) {
					scentro = getSession().getCentroId();
				}
			}
			if(fecha==null || fecha.isEmpty()) {
				if(mesName == null || mesName.isEmpty()) {
					Date fechaMes = new Date();
					mesName = new SimpleDateFormat("MM").format(fechaMes);
				}
			}
			obtenerIndTiempo(setReqDatos(anioName, mesName, requestIndicadores, sempresa, scentro, fecha));

			return "tiempos";
		} else {
			return "login";
		}
	}

	public List<IndicadoTiempoMes>listaTempoMes(){
		listTiempoMes = new ArrayList<IndicadoTiempoMes>();
		listTiempoMes= IndicadoTiempoMes.getTipo();
		return listTiempoMes;
	}



	@SuppressWarnings({ "unchecked" })
	public String obtenerIndCantidades (RequestIndicadores requestIndicadores) {
		clearFieldErrors();
		if(isValidSession()) {
			try {
				  ResponseJSon responseJSon = indicadoresService.queryIndicadores(requestIndicadores, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_INDICADORES)+Constantes.ENDPOINT_INDICADORES + "/cantidades", getStrToken());
				  if (responseJSon.getCode().compareTo(Constantes.RESPONSE_ERR) == 0) {
					  addFieldError("errors", responseJSon.getMessage());
					  utilService.guardarBitacora(
							  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_CANTIDADES, responseJSon.getMessage()),
							  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					  return "fail";
				  } else {
					  listIndCantidad = (List<IndCantidad>) responseJSon.getData();
						 httpServletRequest.getSession().setAttribute("LISTA_CANTIDADES",listIndCantidad);
					  addFieldError("OK", responseJSon.getMessage());
				  }
			} catch (Exception e) {
				addFieldError("errors", "Error al obtener datos de los Indicadores de Cantidades");
				return "fail";
			}
			return null;
		} else {
			return "login";
		}
	}

	@SuppressWarnings("unchecked")
	public String obtenerIndCostos (RequestIndicadores requestIndicadores) {
		clearFieldErrors();
		if(isValidSession()) {
			try {
				  ResponseJSon responseJSon = indicadoresService.queryIndicadores(requestIndicadores, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_INDICADORES)+Constantes.ENDPOINT_INDICADORES + "/costos", getStrToken());
				  if (responseJSon.getCode().compareTo(Constantes.RESPONSE_ERR) == 0) {
					  addFieldError("errors", responseJSon.getMessage());
					  utilService.guardarBitacora(
							  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_COSTOS, responseJSon.getMessage()),
							  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					  return "fail";
				  } else {
					  listIndCostos = (List<IndCostos>) responseJSon.getData();
						 httpServletRequest.getSession().setAttribute("LISTA_COSTOS",listIndCostos);
					  addFieldError("OK", responseJSon.getMessage());
				  }
			} catch (Exception e) {
				addFieldError("errors", "Error al obtener datos de los Indicadores de Costos");
				return "fail";
			}
			return null;
		} else {
			return "login";
		}
	}



	@SuppressWarnings("unchecked")
	public String obtenerIndTiempo(RequestIndicadores requestIndicadores) {
		clearFieldErrors();
		if(isValidSession()) {
			try {
				  ResponseJSon responseJSon = indicadoresService.queryIndicadores(requestIndicadores, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_INDICADORES)+Constantes.ENDPOINT_INDICADORES + "/tiempo", getStrToken());
				  if (responseJSon.getCode().compareTo(Constantes.RESPONSE_ERR) == 0) {
					  addFieldError("errors", responseJSon.getMessage());
					  utilService.guardarBitacora(
							  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_TIEMPO, responseJSon.getMessage()),
							  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					  listaTempoMes();
					  return "fail";
				  } else {
					  listIndTiempo = (List<IndTiempo>) responseJSon.getData();
					  listaTempoMes();
				      obtenerIndTiempoDias(requestIndicadores);
					  httpServletRequest.getSession().setAttribute("LISTA_TIEMPOS",listIndTiempo);
					  addFieldError("OK", responseJSon.getMessage());
				  }
			} catch (Exception e) {
				addFieldError("errors", "Error al obtener datos de los Indicadores de Tiempo");
				return "fail";
			}
			return null;
		} else {
			return "login";
		}

	}

	/*----------------------------Tiempo Dias-----------------------------------------------------------*/

	@SuppressWarnings("unchecked")
	public String obtenerIndTiempoDias(RequestIndicadores requestIndicadores) {
		clearFieldErrors();
		if(isValidSession()) {
			try {
				  ResponseJSon responseJSon = indicadoresService.queryIndicadores(requestIndicadores, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_INDICADORES)+Constantes.ENDPOINT_INDICADORES + "/tiempoDias", getStrToken());
				  if (responseJSon.getCode().compareTo(Constantes.RESPONSE_ERR) == 0) {
					  addFieldError("errors", responseJSon.getMessage());
					  utilService.guardarBitacora(
							  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_TIEMPO, responseJSon.getMessage()),
							  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					  return "fail";
				  } else {
					  listIndTiempoDia = (List<IndTiempo>) responseJSon.getData();
					  httpServletRequest.getSession().setAttribute("LISTA_TIEMPOS_DIAS",listIndTiempoDia);
					  addFieldError("OK", responseJSon.getMessage());
				  }
			} catch (Exception e) {
				addFieldError("errors", "Error al obtener datos de los Indicadores de Tiempo");
				return "fail";
			}
			return null;
		} else {
			return "login";
		}

	}




	@SuppressWarnings("unchecked")
	public String obtenerIndEficiencia (RequestIndicadores requestIndicadores) {
		clearFieldErrors();
		if(isValidSession()) {
			try {
				  ResponseJSon responseJSon = indicadoresService.queryIndicadores(requestIndicadores, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_INDICADORES)+Constantes.ENDPOINT_INDICADORES + "/eficiencia", getStrToken());
				  if (responseJSon.getCode().compareTo(Constantes.RESPONSE_ERR) == 0) {
					  addFieldError("errors", responseJSon.getMessage());
					  utilService.guardarBitacora(
							  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_EFICIENCIA, responseJSon.getMessage()),
							  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
					  return "fail";
				  } else {

					  Type listType = new TypeToken<ArrayList<IndEficiencia>>() {}.getType();
					  listEfic = (List<IndEficiencia>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
					  setListIndEficiencia(listEfic);
					  httpServletRequest.getSession().setAttribute("LISTA_EFICIENCIA",listEfic);

					  addFieldError("OK", responseJSon.getMessage());
				  }
			} catch (Exception e) {
				addFieldError("errors", "Error al obtener datos de los Indicadores de Eficiencia");
				return "fail";
			}
			return null;
		} else {
			return "login";
		}
	}

	@SuppressWarnings("unchecked")
	private List<RequestIndicadores> obtenerListaAnios(RequestIndicadores requestIndicadores) {
		try {
			ResponseJSon responseJSon = indicadoresService.queryIndicadores(requestIndicadores, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_INDICADORES)+Constantes.ENDPOINT_INDICADORES + "/lista_anios", getStrToken());
			if (responseJSon.getCode().compareTo(Constantes.RESPONSE_ERR) == 0) {
				utilService.guardarBitacora(
						  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_LISTA_ANIOS, responseJSon.getMessage()),
						  getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA)+Constantes.PATH_BITACORA);
				  return null;
			  } else {
				  listRequestIndicadores = (List<RequestIndicadores>) responseJSon.getData();
				  return listRequestIndicadores;
			  }
		} catch (Exception e) {
			return null;
		}
	}

	private RequestIndicadores setReqDatos(String opcion,String mes,
			RequestIndicadores requestIndicadores, String empresa, String centro, String fecha) {
		if(fecha != null && !fecha.isEmpty()) {
			requestIndicadores.setFecha(fecha);
		}
		if (opcion != null) {
			requestIndicadores.setAnio(opcion);
			requestIndicadores.setMes(mes);
		} else {
			Date fechaMes = new Date();
			requestIndicadores.setAnio(Integer.toString(Calendar.getInstance().get(Calendar.YEAR)));
		    requestIndicadores.setMes(new SimpleDateFormat("MM").format(fechaMes));
		}
		//Empresa y centro
		requestIndicadores.setEmpresa(empresa);
		requestIndicadores.setCentro(centro);
		return requestIndicadores;
	}


	/*--------------------------Descarga Archivo Cantidades---------------------------------*/


		@SuppressWarnings("unchecked")
		public void descargaCsvCantidades() {
					 /*Titulos de la tabla */
						List<String> encabezado = new ArrayList<String>();
						List<IndCantidad>  indicadorCantidad = new ArrayList<>();

				        encabezado.add("3LP");
						encabezado.add("Tipo");
						encabezado.add("Enero");
						encabezado.add("Febrero");
						encabezado.add("Marzo");
						encabezado.add("Abril");
						encabezado.add("Mayo");
						encabezado.add("Junio");
						encabezado.add("Julio");
						encabezado.add("Agosto");
						encabezado.add("Septiembre");
						encabezado.add("Octubre");
						encabezado.add("Noviembre");
						encabezado.add("Diciembre");
						encabezado.add("Pendientes");
						encabezado.add("Rechazadas");

						String anio = anioName; //requestIndicadores.getAnio();
						String nombreEtiqueta= "Indicadores-Cantidades";
						 /*Contenido de la tabla */
						List<List<String>> tableContent = new ArrayList<List<String>>();
						  List<String> row = null;

						  Type listType = new TypeToken<ArrayList<IndCantidad>>() {}.getType();
						  indicadorCantidad =  (List<IndCantidad>) Utils.castJsonToObjectList(httpServletRequest.getSession().getAttribute("LISTA_CANTIDADES"), listType);

						   for (IndCantidad candidad : indicadorCantidad) {
							   tableContent.add(row = new ArrayList<String>());
							   row.add(candidad.get_3PL().toString());
							   row.add(candidad.getTipo().toString());
							   row.add(candidad.getEnero().toString());
							   row.add(candidad.getFebrero().toString());
							   row.add(candidad.getMarzo().toString());
							   row.add(candidad.getAbril().toString());
							   row.add(candidad.getMayo().toString());
							   row.add(candidad.getJunio().toString());
							   row.add(candidad.getJulio().toString());
							   row.add(candidad.getAgosto().toString());
							   row.add(candidad.getSeptiembre().toString());
							   row.add(candidad.getOctubre().toString());
							   row.add(candidad.getNoviembre().toString());
							   row.add(candidad.getDiciembre().toString());
							   row.add(String.valueOf(candidad.getPendientes()));
							   row.add(String.valueOf(candidad.getRechazos()));
						   }

						   		HSSFWorkbook workbook = new ExcelGenerator().generateExcel(tableContent, encabezado,nombreEtiqueta, tiempo);

						   		try {
						            String fileName = "Indicadores-Cantidades " + anio + ".xls";
						            httpServletResponse.setContentType("application/vnd.ms-excel");
						            httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + fileName);
						            ServletOutputStream fileOut = httpServletResponse.getOutputStream();
						            workbook.write(fileOut);
					                fileOut.close();
						            fileOut.flush();

								} catch (IOException e) {
									  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_CANTIDADES,"Problemas al descargar archivo Cantidades"+ e.getMessage());
									e.printStackTrace();
								}


	}
	/*---------Fin-Cantidades--------*/



/*-------------------Descarga Archivo Costos---------------------------------------------------*/
		@SuppressWarnings("unchecked")
		public void descargaCsvCostos(){

			 /*Titulos de la tabla */
			List<String> encabezado = new ArrayList<String>();
			List<IndCostos>  indicadorCostos = new ArrayList<>();

	        encabezado.add("3LP");
			encabezado.add("Tipo");
			encabezado.add("Enero");
			encabezado.add("Febrero");
			encabezado.add("Marzo");
			encabezado.add("Abril");
			encabezado.add("Mayo");
			encabezado.add("Junio");
			encabezado.add("Julio");
			encabezado.add("Agosto");

			String anio = anioName;//requestIndicadores.getAnio();
			String nombreEtiqueta= "Indicadores-Costos-"+ anio;
			List<List<String>> tableContent = new ArrayList<List<String>>();
			  List<String> row = null;

			  Type listType = new TypeToken<ArrayList<IndCostos>>() {}.getType();
			  indicadorCostos =  (List<IndCostos>) Utils.castJsonToObjectList(httpServletRequest.getSession().getAttribute("LISTA_COSTOS"), listType);
			   for (IndCostos costos : indicadorCostos) {
				   tableContent.add(row = new ArrayList<String>());
				   row.add(costos.get_3PL().toString());
				   row.add(costos.getTipo().toString());
				   row.add(costos.getCostosEnero().toString());
				   row.add(costos.getCostosFebrero().toString());
				   row.add(costos.getCostosMarzo().toString());
				   row.add(costos.getCostosAbril().toString());
				   row.add(costos.getCostosMayo().toString());
				   row.add(costos.getCostosJunio().toString());
				   row.add(costos.getCostosJulio().toString());
				   row.add(costos.getCostosAgosto().toString());
			}
			   	   HSSFWorkbook workbook = new ExcelGenerator().generateExcel(tableContent, encabezado,nombreEtiqueta, tiempo);

		   	try {

		           String fileName = "Indicadores-Costos " + anio + ".xls";
		           httpServletResponse.setContentType("application/vnd.ms-excel");
		           httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + fileName);
		           ServletOutputStream fileOut = httpServletResponse.getOutputStream();
		           workbook.write(fileOut);
	               fileOut.close();
		           fileOut.flush();

				} catch (IOException e) {
					  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_COSTOS,"Problemas al descargar archivo Costos" +e.getMessage());
					e.printStackTrace();
				}

		}


/*-------------------------------Fin-Cotos-----------------------------------------------------*/


/*-------------------Descarga Archivo Tiempos---------------------------------------------------*/

		@SuppressWarnings("unchecked")
		public void descargaCsvTiempo(){
			boolean tiempo = true;
			 /*Titulos de la tabla */
			List<String> encabezado = new ArrayList<String>();
			List<IndTiempo>  indicadorTiempos = new ArrayList<>();
			List<IndTiempo>  indicadorTiempoDias = new ArrayList<>();

	        encabezado.add("3LP");
			encabezado.add("Tipo");
			encabezado.add("Mes");
			encabezado.add("Creadas");
			encabezado.add("Canceladas");
			encabezado.add("Impresas");
			encabezado.add("En ruta");
			encabezado.add("No exitosas");
			encabezado.add("Retornadas");
			encabezado.add("Entregadas");

			String anio = anioName; //requestIndicadores.getAnio();
			String nombreEtiqueta= "Indicadores-Tiempos-"+ anio;
			List<List<String>> tableContent = new ArrayList<List<String>>();
			  List<String> row = null;

			  Type listType = new TypeToken<ArrayList<IndTiempo>>() {}.getType();
			  indicadorTiempos =  (List<IndTiempo>) Utils.castJsonToObjectList(httpServletRequest.getSession().getAttribute("LISTA_TIEMPOS"), listType);
			  indicadorTiempoDias =  (List<IndTiempo>) Utils.castJsonToObjectList(httpServletRequest.getSession().getAttribute("LISTA_TIEMPOS_DIAS"), listType);



			  for (IndTiempo tiempos  : indicadorTiempos) {
				   tableContent.add(row = new ArrayList<String>());
				   row.add(tiempos.get_3PL().toString());
				   row.add(tiempos.getTipo().toString());
				   row.add(tiempos.getMes().toString());
				   row.add(tiempos.getAsignadas().toString());
				   row.add(tiempos.getOtroEstatus2().toString());
				   row.add(tiempos.getOtroEstatus().toString());
				   row.add(tiempos.getEnRuta().toString());
				   row.add(tiempos.getNoExitosas().toString());
				   row.add(tiempos.getRetornadas().toString());
				   row.add( String.valueOf(tiempos.getEntregadas()));

				  for (IndTiempo tiempoDias : indicadorTiempoDias) {
					  if (tiempos.get_3PL().toString().equals(tiempoDias.get_3PL().toString())) {
						  tableContent.add(row = new ArrayList<String>());
						  row.add( "-"+tiempoDias.get_3PL().toString());
						   row.add(tiempoDias.getCentroNombre().toString());
						   row.add(tiempoDias.getIndTiempoDia().toString());
						   row.add(tiempoDias.getAsignadas().toString());
						   row.add(tiempoDias.getOtroEstatus2().toString());
						   row.add(tiempoDias.getOtroEstatus().toString());
						   row.add(tiempoDias.getEnRuta().toString());
						   row.add(tiempoDias.getNoExitosas().toString());
						   row.add(tiempoDias.getRetornadas().toString());
						   row.add( String.valueOf(tiempoDias.getEntregadas()));



					}

				}

			}
			   	   HSSFWorkbook workbook = new ExcelGenerator().generateExcel(tableContent, encabezado,nombreEtiqueta, tiempo );

		   	try {

		           String fileName = "Indicadores-Tiempos " + anio + ".xls";
		           httpServletResponse.setContentType("application/vnd.ms-excel");
		           httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + fileName);
		           ServletOutputStream fileOut = httpServletResponse.getOutputStream();
		           workbook.write(fileOut);
	               fileOut.close();
		           fileOut.flush();

				} catch (IOException e) {
					  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_TIEMPO,"Problemas al descargar archivo Tiempo" +e.getMessage());
					e.printStackTrace();
				}

		}
/*-------------------------------Fin-Tiempos-----------------------------------------------------*/

/*--------------------------Descarga Archivo Eficiencia---------------------------------*/

		@SuppressWarnings("unchecked")
		public void descargaCsvEficiencia() {
					 /*Titulos de la tabla */
						List<String> encabezado = new ArrayList<String>();
						List<IndEficiencia>  indicadorEficiencia = new ArrayList<>();

				        encabezado.add("3LP");
						encabezado.add("Tipo");
						encabezado.add("Mes");
						encabezado.add("1-2");
						encabezado.add("3-5");
						encabezado.add("6-10");
						encabezado.add("11-15");
						encabezado.add("16-30");
						encabezado.add("31-60");
						encabezado.add(">60");

						String anio = anioName; //requestIndicadores.getAnio();
						String nombreEtiqueta= "Indicadores-Eficiencia-"+ anio;



						 /*Contenido de la tabla */
						List<List<String>> tableContent = new ArrayList<List<String>>();
						  List<String> row = null;

						  Type listType = new TypeToken<ArrayList<IndEficiencia>>() {}.getType();
						  indicadorEficiencia =  (List<IndEficiencia>) Utils.castJsonToObjectList(httpServletRequest.getSession().getAttribute("LISTA_EFICIENCIA"), listType);

						   for (IndEficiencia eficiencia : indicadorEficiencia) {
							   tableContent.add(row = new ArrayList<String>());
							   row.add(eficiencia.get_3PL().toString());
							   row.add(eficiencia.getTipo().toString());
							   row.add(eficiencia.getMes().toString());
							   row.add(eficiencia.getRango1().toString());
							   row.add(eficiencia.getRango2().toString());
							   row.add(eficiencia.getRango3().toString());
							   row.add(eficiencia.getRango4().toString());
							   row.add(eficiencia.getRango5().toString());
							   row.add(eficiencia.getRango6().toString());
							   row.add(eficiencia.getRango7().toString());


						   }

						   		HSSFWorkbook workbook = new ExcelGenerator().generateExcel(tableContent, encabezado,nombreEtiqueta, tiempo);

						   		try {

						            String fileName = "Indicadores-Eficiencia " + anio + ".xls";
						            httpServletResponse.setContentType("application/vnd.ms-excel");
						            httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + fileName);
						            ServletOutputStream fileOut = httpServletResponse.getOutputStream();
						            workbook.write(fileOut);
					                fileOut.close();
						            fileOut.flush();

								} catch (IOException e) {
									  new Bitacora(getSession().getUsuarioId(), Constantes.INDICADOR_CANTIDADES,"Problemas al descargar archivo Cantidades"+ e.getMessage());
									e.printStackTrace();
								}


	}
	/*---------Fin-Eficiencia--------*/	


	public RequestIndicadores getRequestIndicadores() {
		return requestIndicadores;
	}

	public void setRequestIndicadores(RequestIndicadores requestIndicadores) {
		this.requestIndicadores = requestIndicadores;
	}

	public List<RequestIndicadores> getListRequestIndicadores() {
		return listRequestIndicadores;
	}

	public void setListRequestIndicadores(List<RequestIndicadores> listRequestIndicadores) {
		this.listRequestIndicadores = listRequestIndicadores;
	}

	public List<IndCantidad> getListIndCantidad() {
		return listIndCantidad;
	}

	public void setListIndCantidad(List<IndCantidad> listIndCantidad) {
		this.listIndCantidad = listIndCantidad;
	}

	public List<IndCostos> getListIndCostos() {
		return listIndCostos;
	}

	public void setListIndCostos(List<IndCostos> listIndCostos) {
		this.listIndCostos = listIndCostos;
	}

	public List<IndEficiencia> getListIndEficiencia() {
		return listIndEficiencia;
	}

	public void setListIndEficiencia(List<IndEficiencia> listIndEficiencia) {
		this.listIndEficiencia = listIndEficiencia;
	}

	public List<IndTiempo> getListIndTiempo() {
		return listIndTiempo;
	}

	public void setListIndTiempo(List<IndTiempo> listIndTiempo) {
		this.listIndTiempo = listIndTiempo;
	}

	public String getAnioName() {
		return anioName;
	}

	public void setAnioName(String anioName) {
		this.anioName = anioName;
	}
	public IndEficiencia getSubEficName() {
		return subEficName;
	}
	public void setSubEficName(IndEficiencia subEficName) {
		this.subEficName = subEficName;
	}

	public List<IndicadoTiempoMes> getListTiempoMes() {
		return listTiempoMes;
	}

	public void setListTiempoMes(List<IndicadoTiempoMes> listTiempoMes) {
		this.listTiempoMes = listTiempoMes;
	}

	public String getMesName() {
		return mesName;
	}

	public void setMesName(String mesName) {
		this.mesName = mesName;
	}

	public List<IndTiempo> getListIndTiempoDia() {
		return listIndTiempoDia;
	}

	public void setListIndTiempoDia(List<IndTiempo> listIndTiempoDia) {
		this.listIndTiempoDia = listIndTiempoDia;
	}

	public boolean isTiempo() {
		return tiempo;
	}

	public void setTiempo(boolean tiempo) {
		this.tiempo = tiempo;
	}

	public String getFecha() {
		return fecha;
	}

	public void setFecha(String fecha) {
		this.fecha = fecha;
	}

	public String getTienda() {
		return tienda;
	}

	public void setTienda(String tienda) {
		this.tienda = tienda;
	}

	public String getEmpresa() {
		return empresa;
	}

	public void setEmpresa(String empresa) {
		this.empresa = empresa;
	}

}
