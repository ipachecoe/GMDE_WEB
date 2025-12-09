package com.liverpool.fourpl.action;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.CapacidadBean;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.beans.TarifaAuditoria;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.service.CPServices;
import com.liverpool.fourpl.service.CapacidadService;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.TarifaService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.PrioridadTarifas;
import com.liverpool.fourpl.util.Utils;

public class TarifaMKPActionNew extends BaseAction {

	private static final long serialVersionUID = -3461197526611908501L;

	@Autowired(required = false)
	@Qualifier("centerSingleton")
	private Center center;
	@Autowired(required = false)
	@Qualifier("tarifaSingleton")
	private Tarifa tarifa;
	private List<Tarifa> listarifa_Centros;
	private List<Tarifa> tarifa_Centros;
	private HashMap<String, String> Centros3PLDes;
	private List<String> Centros3PLDeshaibilita;
	private List<Center> listcenter;
	private List<CP> listCp;
	private List<_3PL> list_3pl;
	private List<PrioridadTarifas> listaprioridad;
	private boolean bt_mostrar = false;
	private boolean privAll = false;
	private boolean privCreate = false;
	private boolean privDelete = false;
	private boolean privUpdate = false;
	private boolean privReed = false;
	private String centro3plEstatsu;

	private String strIdCompuesto;
	private String empresa;
	
	private List<TarifaAuditoria> tarifaAudiciones;
	private String selectedDate;

	@Autowired
	UtilService service_bitacora;
	@Autowired(required = false)
	@Qualifier("usuarioSingleton")
	Usuario user_Login;
	@Autowired
	TarifaService centerServiceTarifa;
	@Autowired
	CentrosService centrosService;
	@Autowired
	CPServices cpServices;
	@Autowired
	_3PLService _3plService;
	@Autowired
	CapacidadService capacidadService;
	
	private File fileRed;
    private String fileRedcontentType;
    private String fileredFilenameRed;

	public String initRed() {
		clearFieldErrors();
		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", null);
		if (isValidSession()) {

			if (tarifa_Centros == null || Centros3PLDeshaibilita == null) {
				tarifa_Centros = new ArrayList<Tarifa>();
				Centros3PLDeshaibilita = new ArrayList<String>();
				Centros3PLDes = new HashMap<String, String>();
				tarifa = new Tarifa();
				tarifa.setTipoRed("0");
				
			}
			lista_center();
			btPrivilegios();

		} else {
			return "login";
		}
		return "inicio";
	}

	public List<PrioridadTarifas> listaPrioridad() {
		listaprioridad = new ArrayList<PrioridadTarifas>();
		listaprioridad = PrioridadTarifas.getTipo();
		return listaprioridad;
	}

	/*--------------------------------------Obtiene los centros seleccionados de la lista--------------------------------------------------*/

	public String getStrIdCompuesto() {
		return strIdCompuesto;
	}

	public void setStrIdCompuesto(String strIdCompuesto) {
		this.strIdCompuesto = strIdCompuesto;
	}
	
	public String redGetCentro() {
		clearFieldErrors();
		if (isValidSession()) {
			if (empresa == null || empresa.equals("")) {
				// empresa = getSession().getCentroEmpresa();
				empresa="99999";
			}
			if(tarifa== null){
				tarifa = new Tarifa();
				tarifa.setTipoRed("0");
			}

			//tarifa = new Tarifa();
			center = new Center();
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

			tarifa.setCentroEmpresa(empresa);
			String user = user_Login.getUsuarioNombre();
			Centros3PLDeshaibilita = new ArrayList<String>();
			tarifa.setTipoRed(tarifa.getTipoRed());
			try {
				// centro
				boolean existe = false;
				Usuario userSes = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

				tarifa.set_3PLId(null);
				Centros3PLDes = new HashMap<String, String>();

				List<Center> listCenter = (List<Center>) httpServletRequest.getSession()
						.getAttribute("SESION_LIST_CENTER");
				Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listCenter);

				if (centerCheck == null) {
					addFieldError("err_centroId", "Centro inv\u00e1lido "+ strIdCompuesto);
					return "inicio";
				}
				tarifa.setCentroId(centerCheck.getCentroId());
				tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
				tarifa.set_3PLId(centro3plEstatsu);

				ResponseJSon responseJSonTarifa = centerServiceTarifa.requesTarifa(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)
						//"http://localhost:8080"
						+ Constantes.ENDPOINT_TARIFA_MKP
								+ "/getCentro",
						authHeader);

				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP, responseJSonTarifa.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
					btPrivilegios();
					// Mensaje de error
					System.out.println("Error....." + responseJSonTarifa.getMessage());
					return "inicio";
				} else {

					Type listType = new TypeToken<ArrayList<Tarifa>>() {
					}.getType();
					tarifa_Centros = (List<Tarifa>) Utils.castJsonToObjectList(responseJSonTarifa.getData(), listType);
					HashMap<String, String> nombrePrioridad = new HashMap<String, String>();

					for (Tarifa nombre3pl : tarifa_Centros) {
						nombrePrioridad.put(nombre3pl.get_3PLId(), nombre3pl.getPlNombre());
					}

					Set<Entry<String, String>> set = nombrePrioridad.entrySet();
					for (Entry<String, String> entry : set) {
						Centros3PLDes.put(entry.getKey(), entry.getValue());
					}

					if (tarifa_Centros == null || Centros3PLDes == null) {
						addFieldError("errors", "Sin Registros");

					}
	
					// lista_center();
					btPrivilegios();
				}

			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
								"Error al obtener las listas centro. " + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

				return "inicio";
			}

		} else {
			return "login";
		}

		return "inicio";
	}

	/*-------------------------------------------Obtiene la tarifa seleccionada para editar------------------------------------------------------------------------------*/
	public String tarifaGet() {
		clearFieldErrors();
		bt_mostrar = true;
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			try {
				tarifa.setTipoRed(tarifa.getTipoRed());

				ResponseJSon responseJSonTarifa = centerServiceTarifa.requesTarifa(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
						//"http://localhost:8080"
						+ Constantes.ENDPOINT_TARIFA_MKP + "/get",
						authHeader);
						
				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP, responseJSonTarifa.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
					listas_tarifaAC(authHeader);
					btPrivilegios();
					bt_mostrar = true;
					// Mensaje de error
					System.out.println("Error....." + responseJSonTarifa.getMessage());
					listas_tarifaAC(authHeader);
					return "fail";
				} else {
					listas_tarifaAC(authHeader);
					btPrivilegios();
					bt_mostrar = true;
					strIdCompuesto = tarifa.getCentroEmpresa() + "," + tarifa.getCentroNombre();
				}
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				bt_mostrar = true;
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
								"Error al obtener los detalles tarifa. " + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
				return "fail";
			}
			return "tarifaAC";

		} else {
			return "login";
		}
	}

	/*--------------------------------------Actualiza Tarifas---------------------------------------------------------------------*/

	public String tarifaUpdate() {
		clearFieldErrors();
		bt_mostrar = true;
		if (isValidSession()) {
			center = new Center();
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();

			if (strIdCompuesto == null || strIdCompuesto.isEmpty()) {
				strIdCompuesto = tarifa.getCentroNombre();
			}

			List<Center> listCenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
			Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listCenter);

			if (centerCheck == null) {
				addFieldError("err_centroId", "Centro inv\u00e1lido"+ strIdCompuesto);
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}
			tarifa.setCentroId(centerCheck.getCentroId());
			tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
			tarifa.setCentroNombre(strIdCompuesto);
			tarifa.setTipoRed(tarifa.getTipoRed());

			if (tarifa.getCentroNombre() == null || tarifa.getCentroNombre().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centroId", "Centro Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				bt_mostrar = true;

				return "fail";
			} else {
				boolean existe = false;
				Usuario userSes = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
				center.setCentroEmpresa(centerCheck.getCentroEmpresa());

			}

			if (tarifa.getCpIdDes() == null || tarifa.getCpIdDes().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpIdDes", " CP destino Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				bt_mostrar = true;
				return "fail";
			}

			if (tarifa.get_3PLId() == null || tarifa.get_3PLId().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLId", " 3PL destino Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				bt_mostrar = true;
				return "fail";
			}
			if (tarifa.getPrioridad() == null || tarifa.getPrioridad().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_prioridad", " Prioridad Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				bt_mostrar = true;
				return "fail";
			}

			if (tarifa.getTarifaCosto() == 0.0) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_tarifaCosto", " Costo Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				bt_mostrar = true;
				return "fail";
			}

			try {
				// Validar que la prioridad no se repita por centro
				List<Tarifa> tarifa_Centros = new ArrayList<Tarifa>();
				tarifa_Centros = centerServiceTarifa.getTarifaPrioridad(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP), authHeader);
						

				Tarifa existePrior = tarifa_Centros.stream()
						.filter(tar -> tar.getPrioridad().equals(tarifa.getPrioridad())
								&& tar.getCentroId().trim().equals(tarifa.getCentroId())
								&& tar.getCpIdDes().trim().equals(tarifa.getCpIdDes())
								&& tar.getCentroEmpresa().equals(tarifa.getCentroEmpresa()))
						.findAny().orElse(null);
						

				if (!tarifa.getPrioridad().trim().equals("0") && existePrior != null
						&& !existePrior.get_3PLId().equals(tarifa.get_3PLId())) {
					addFieldError("errors", "Ya existe esa prioriad para el 3PL " + existePrior.get_3PLId());
					listas_tarifaAC(authHeader);
					btPrivilegios();
					return "tarifaAC";
				} else {
					/*--Realiza el llamado cuando la prioridad no exite-------------*/
					ResponseJSon responseJSonCen = centerServiceTarifa.requesTarifa(tarifa,
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)
							//"http://localhost:8080"
							+ Constantes.ENDPOINT_TARIFA_MKP
							+ "/update",
							authHeader);
							
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						service_bitacora.guardarBitacora(
								Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
										responseJSonCen.getMessage()),
								getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
						bt_mostrar = true;
						addFieldError("errors", responseJSonCen.getMessage());
						listas_tarifaAC(authHeader);
						btPrivilegios();
						// Mensaje de error
						System.out.println("Error....." + responseJSonCen.getMessage());
						return "fail";
					} else {
						listas_tarifaAC(authHeader);
						btPrivilegios();
						addFieldError("OK", responseJSonCen.getMessage());
						bt_mostrar = true;
						return "tarifaAC";
					}
				}
				/*--------------------Fin Validacion---------------------*/
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
								"Error al Actulizar tarifa. " + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}
		} else {
			return "login";
		}
	}

	/*----------------------Tarifa add-------------------------------------------------------*/
	@SuppressWarnings("unchecked")
	public String tarifaAdd() {
		clearFieldErrors();
		if (isValidSession()) {

			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();
			// tarifa.setCentroEmpresa(user_Login.getCentroEmpresa());

			List<Center> listCenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
			Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listCenter);

			if (centerCheck == null) {
				addFieldError("err_centroId", "Centro inv\u00e1lido"+ strIdCompuesto);
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}
			if(tarifa== null){
				tarifa = new Tarifa();
				tarifa.setTipoRed("0");
			}
			tarifa.setCentroId(centerCheck.getCentroId());
			tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
			tarifa.setCentroNombre(strIdCompuesto);
			tarifa.setTipoRed(tarifa.getTipoRed());

			if (tarifa.getCpIdDes() == null || tarifa.getCpIdDes().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpIdDes", " CP destino Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}

			if (tarifa.get_3PLId() == null || tarifa.get_3PLId().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLId", " 3PL destino Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}
			if (tarifa.getPrioridad() == null || tarifa.getPrioridad().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_prioridad", " Prioridad Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}

			if (tarifa.getTarifaCosto() == 0.0) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_tarifaCosto", " Costo Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}

			try {
				listas_tarifaAC(authHeader);
				btPrivilegios();

				/*---------------------------------Validar que la prioridad no se repita por centro getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)-------------------*/

				List<Tarifa> tarifa_Centros = new ArrayList<Tarifa>();
				tarifa_Centros = centerServiceTarifa.getTarifaPrioridad(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP), authHeader);
						

				for (Tarifa tarifaPrioridad : tarifa_Centros) {
					clearFieldErrors();
					if (tarifaPrioridad.getCentroId().trim().equals(tarifa.getCentroId())
							&& tarifaPrioridad.getCpIdDes().trim().equals(tarifa.getCpIdDes())
							&& tarifa.getPrioridad().trim().equals("0")) {
						/*--Realiza el llamado cuando la prioridad no exite-------------*/

						ResponseJSon responseJSonTarifa_Prioridad = centerServiceTarifa.requesTarifa(tarifa,
								getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)
								+ Constantes.ENDPOINT_TARIFA_MKP
										+ "/add",
								authHeader);
								
						if (responseJSonTarifa_Prioridad.getCode().compareTo("ERR") == 0) {
							addFieldError("errors", responseJSonTarifa_Prioridad.getMessage());
							service_bitacora.guardarBitacora(
									Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
											responseJSonTarifa_Prioridad.getMessage()),
									getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
							// Mensaje de error
							System.out.println("Error....." + responseJSonTarifa_Prioridad.getMessage());
							listas_tarifaAC(authHeader);
							btPrivilegios();
							return "fail";
						} else {
							listas_tarifaAC(authHeader);
							btPrivilegios();
							addFieldError("OK", responseJSonTarifa_Prioridad.getMessage());
							return "tarifaAC";
						}

					} else if (tarifaPrioridad.getCentroId().trim().equals(tarifa.getCentroId())
							&& tarifaPrioridad.getCpIdDes().trim().equals(tarifa.getCpIdDes())
							&& tarifaPrioridad.getPrioridad().trim().equals(tarifa.getPrioridad().trim())) {
						addFieldError("errors", "Ya existe Prioriad para ese centro");

						listas_tarifaAC(authHeader);
						btPrivilegios();
						return "tarifaAC";
					}

				}

				ResponseJSon responseJSonTarifa_Prioridad = centerServiceTarifa.requesTarifa(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) 
						//"http://localhost:8080"
						+ Constantes.ENDPOINT_TARIFA_MKP 
						+ "/add",
						authHeader);
						
				if (responseJSonTarifa_Prioridad.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa_Prioridad.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
									responseJSonTarifa_Prioridad.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
					// Mensaje de error
					System.out.println("Error....." + responseJSonTarifa_Prioridad.getMessage());
					listas_tarifaAC(authHeader);
					btPrivilegios();
					return "fail";
				} else {
					listas_tarifaAC(authHeader);
					btPrivilegios();
					addFieldError("OK", responseJSonTarifa_Prioridad.getMessage());

				}
				/*=============este ya estaba no se descomenta========*/
				// responseJSonTarifa = centerServiceTarifa.requesTarifa(tarifa,
				// getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)+Constantes.ENDPOINT_TARIFA_MKP
				// + "/getCentro", authHeader);

			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
								"Error al crear nueva tarifa." + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}
		} else {
			return "login";
		}

		return "tarifaAC";
	}

	/*---------------------------Borra Tarifas--------------------------------------------*/
	public String deleteTarifa() {
		clearFieldErrors();
		bt_mostrar = true;
		if (isValidSession()) {
			bt_mostrar = true;
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();

			List<Center> listCenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
			Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listCenter);

			if (centerCheck == null) {
				addFieldError("err_centroId", "Centro inv\\u00e1lido"+ strIdCompuesto);
				return "inicio";
			}
			if(tarifa== null){
				tarifa = new Tarifa();
				tarifa.setTipoRed("0");
			}
			tarifa.setCentroId(centerCheck.getCentroId());
			tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
			tarifa.setCentroNombre(strIdCompuesto);
			tarifa.setTipoRed(tarifa.getTipoRed());

			if (tarifa.getCpIdDes() == null || tarifa.getCpIdDes().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_cpIdDes", " CP destino Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}

			if (tarifa.get_3PLId() == null || tarifa.get_3PLId().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_3PLId", " 3PL destino Obligatorio");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}

			try {
				listas_tarifaAC(authHeader);
				btPrivilegios();

				ResponseJSon responseJSonTarifa_Prioridad = centerServiceTarifa.requesTarifa(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) + Constantes.ENDPOINT_TARIFA_MKP + "/delete",
						authHeader);
						
				if (responseJSonTarifa_Prioridad.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa_Prioridad.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
									responseJSonTarifa_Prioridad.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
					// Mensaje de error
					System.out.println("Error....." + responseJSonTarifa_Prioridad.getMessage());
					listas_tarifaAC(authHeader);
					btPrivilegios();
					return "fail";
				} else {
					listas_tarifaAC(authHeader);
					btPrivilegios();
					addFieldError("OK", responseJSonTarifa_Prioridad.getMessage());
				}

			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
								"Error al borrar tarifa. " + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
				return "fail";
			}
			tarifa = null;
			return "tarifaAC";
		} else {
			return "login";

		}

	}
	
	public String actualizarRed(){
		clearFieldErrors();
		initRed();
		if (!isValidSession()) {
			return "login";
		}
		
		if(fileRed == null) {
			addFieldError("errors", "Por favor seleccione un archivo");
			return "inicio";
		}
		
		String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
		String user = user_Login.getUsuarioNombre();
		try {
			ByteArrayResource fileAsResource = new ByteArrayResource(Files.readAllBytes(fileRed.toPath())){
			    @Override
			    public String getFilename(){
			        return fileRed.getName();
			    }
			};
			MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
			body.add("fileRed", fileAsResource);
			body.add("username", user_Login.getUsuarioId());

			ResponseJSon responseActualizarRed = centerServiceTarifa.requesMultipartTarifa(body,
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP)
					//"http://localhost:8080"
					+ Constantes.ENDPOINT_TARIFA_MKP 
					+ "/actualizarRed",
					authHeader);
					
			if (responseActualizarRed.getCode().compareTo("ERR") == 0) {
				addFieldError("errors", responseActualizarRed.getMessage());
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
								responseActualizarRed.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
				// Mensaje de error
				System.out.println("Error....." + responseActualizarRed.getMessage());
				return "inicio";
			} else {
				addFieldError("OK", responseActualizarRed.getMessage());
			}
			
		} catch (Exception e) {
			addFieldError("errors", "Algo Salio Mal");
			service_bitacora.guardarBitacora(
					Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
							"Error al actualizar Red. " + ExceptionUtils.getRootCauseMessage(e)),
					getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
			return "inicio";
		}
		
		return "inicio";
	}
	
	public String initAuditionTarifa() {
		clearFieldErrors();
		if (!isValidSession()) {
			return "login";
		}
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		try {
			selectedDate = sdf.format(new Date());
			tarifaAudiciones = utilService.getTarifaAudicionPorDiaMKP(new java.sql.Date(sdf.parse(selectedDate).getTime()));
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return "tarifaAudicion";
	}
	
	public String buscarAudicionPorDia() {
		clearFieldErrors();
		if (!isValidSession()) {
			return "login";
		}
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		try {
			Date dtSelectedDate = sdf.parse(selectedDate);
			tarifaAudiciones = utilService.getTarifaAudicionPorDiaMKP(new java.sql.Date(dtSelectedDate.getTime()));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return "tarifaAudicion";
	}

	/*--------------------------------------Obtiene la lista centros para RedInit-------------------------------------------------*/

	@SuppressWarnings("unchecked")
	public void lista_center() {
		Gson gson = new Gson();
		String jsonStr = new String();
		ObjectMapper Obj = new ObjectMapper();

		httpServletRequest.getSession().setAttribute("SESION_EMPRESAS", null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", null);
		String endEmpresa = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO) + Constantes.ENDPOINT_EMPRESA
				+ "/getAll";

		// Lista empresas
		List<Empresa> lste = new ArrayList<Empresa>();
		Empresa emp = new Empresa();
		ResponseJSon resOEmp = centrosService.requesteEmpresa(endEmpresa, getStrToken());
		List<Object> lst = (List<Object>) resOEmp.getData();
		try {
			for (Object obj : lst) {
				jsonStr = Obj.writeValueAsString(obj);
				emp = gson.fromJson(jsonStr, Empresa.class);
				lste.add(emp);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		httpServletRequest.getSession().setAttribute("SESION_EMPRESAS", lste);

		center = new Center();
		this.strIdCompuesto = null;
		Usuario user = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

		if (empresa == null || empresa.equals("")) {
			// empresa = getSession().getCentroEmpresa();
			empresa="99999";
		}
		center.setCentroEmpresa(empresa);
		user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

		// ResponseJSon responseJSon = centrosService.requestCenter(center,
		// getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO
		// + "/getAll", getStrToken());

		// if (user_Login.getPerfilId().equals("01")) {
		// listcenter = centrosService.getcentergetAllTable(null,
		// getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO), getStrToken());

		// }else {
		listcenter = centrosService.getcenterAll(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),
				getStrToken());
		// }
		for (Center center : listcenter) {
			center.setIdcompuesto(center.getCentroEmpresa() + "," + center.getCentroId());
		}

		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", listcenter);

		// if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
		// Type listType = new TypeToken<ArrayList<Center>>() {}.getType();
		// listcenter = (List<Center>)
		// Utils.castJsonToObjectList(responseJSon.getData(), listType);
		// }

	}

	/*-------------------------------------------Descativa los 3PL de red pone prioridad 0  -------------------------------------------*/
	public String centro3plPrioridadceroAll() {

		clearFieldErrors();
		center = new Center();
		//tarifa = new Tarifa();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();

			if (strIdCompuesto == null || strIdCompuesto.isEmpty()) {
				Centros3PLDes = new HashMap<String, String>();
				// lista_center();
				redGetCentro();
				btPrivilegios();
				bt_mostrar = true;
				listas_tarifaAC(authHeader);
				clearFieldErrors();
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centroId", "Centro Obligatorio");
				return "tarifaInit";
			}
			List<Center> listCenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
			Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listCenter);

			if (centerCheck == null) {
				addFieldError("err_centroId", "Centro inv\\u00e1lido"+ strIdCompuesto);
				return "inicio";
			}
			
			tarifa.setCentroId(centerCheck.getCentroId());
			tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
			tarifa.setTipoRed(tarifa.getTipoRed());

			if (centro3plEstatsu == null || centro3plEstatsu.isEmpty()) {

				Centros3PLDes = new HashMap<String, String>();
				// lista_center();
				redGetCentro();
				btPrivilegios();
				bt_mostrar = true;
				listas_tarifaAC(authHeader);
				clearFieldErrors();
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centroId_3pl", "3PL Obligatorio");
				return "tarifaInit";
			}

			try {
				// tarifa.setCentroEmpresa(user_Login.getCentroEmpresa());
				tarifa.set_3PLId(centro3plEstatsu);
				ResponseJSon responseJSonTarifa = centerServiceTarifa.centro3PLPrioridaCero(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) + Constantes.ENDPOINT_TARIFA_MKP
								+ "/disable3PLMassive",
						authHeader);
                
						
				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP, responseJSonTarifa.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

					if (tarifa_Centros == null || tarifa_Centros.isEmpty()) {
						tarifa_Centros = new ArrayList<Tarifa>();
					}
					Centros3PLDes = new HashMap<String, String>();
					// lista_center();
					redGetCentro();
					btPrivilegios();
					bt_mostrar = true;
					// Mensaje de error
					System.out.println("Error....." + responseJSonTarifa.getMessage());
					listas_tarifaAC(authHeader);
					return "tarifaInit";
				}
				
				CapacidadBean capacPriority = new CapacidadBean();
                capacPriority.setCentro(centerCheck.getCentroId());
                capacPriority.setEmpresa(centerCheck.getCentroEmpresa());
                capacPriority.setAuditCentro(centerCheck.getCentroId());
                capacPriority.setAuditEmpresa(centerCheck.getCentroEmpresa());
                capacPriority.set_3plprioridad("0");
                capacPriority.set_3plid(centro3plEstatsu);
                capacPriority.setUserId(user_Login.getUsuarioId());
                
                String endpoint = "";
                if("0".equals(tarifa.getTipoRed())){
                    endpoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP) + Constantes.ENDPOINT_CAPACIDADES_MKP + "/updatePrioridad";
                }else {
                    endpoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO_MKP) + Constantes.ENDPOINT_CAPACIDADES_GEO_MKP + "/updatePrioridad";
                }
                
                ResponseJSon responseJSonCapa = capacidadService.capacRequest(capacPriority,
                        endpoint,
                        getStrToken());
                
                if (responseJSonCapa.getCode().compareTo("ERR") == 0) {
                    addFieldError("errors", responseJSonCapa.getMessage());
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP, responseJSonCapa.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                    if (tarifa_Centros == null || tarifa_Centros.isEmpty()) {
                        tarifa_Centros = new ArrayList<Tarifa>();
                    }
                    Centros3PLDes = new HashMap<String, String>();
                    redGetCentro();
                    btPrivilegios();
                    bt_mostrar = true;
                    listas_tarifaAC(authHeader);
                    return "tarifaInit";
                }
				
                if (tarifa_Centros == null || tarifa_Centros.isEmpty()) {
                    tarifa_Centros = new ArrayList<Tarifa>();
                }
                // lista_center();
                
                redGetCentro();
                tarifa.set_3PLId(centro3plEstatsu);
                btPrivilegios();
                addFieldError("OK", responseJSonTarifa.getMessage());
                bt_mostrar = true;
                
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				bt_mostrar = true;
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
								"Error al hacer Update disable3PLMassive . " + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
				return "fail";
			}
			return "tarifaInit";

		} else {
			return "login";
		}

	}

	/*-------------------------------------------Habilita los CP para la configuracion (prioridad) -------------------------------*/
	public String habilitarPrioridadCero() {
		clearFieldErrors();

		center = new Center();
		//tarifa = new Tarifa();
		if (isValidSession()) {

			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
			String user = user_Login.getUsuarioNombre();

			if (strIdCompuesto == null || strIdCompuesto.isEmpty()) {
				Centros3PLDes = new HashMap<String, String>();
				// lista_center();
				redGetCentro();
				btPrivilegios();
				bt_mostrar = true;
				listas_tarifaAC(authHeader);
				clearFieldErrors();
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centroId", "Centro Obligatorio");
				return "tarifaInit";
			}
			List<Center> listCenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
			Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listCenter);

			if (centerCheck == null) {
				addFieldError("err_centroId", "Centro inv\\u00e1lido"+ strIdCompuesto);
				return "inicio";
			}
			tarifa.setCentroId(centerCheck.getCentroId());
			tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
			tarifa.setTipoRed(tarifa.getTipoRed());

			if (centro3plEstatsu == null || centro3plEstatsu.isEmpty()) {
				Centros3PLDes = new HashMap<String, String>();
				// lista_center();
				redGetCentro();
				btPrivilegios();
				bt_mostrar = true;
				listas_tarifaAC(authHeader);
				clearFieldErrors();
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_centroId_3pl", "3PL Obligatorio");
				return "tarifaInit";
			}

			try {
				tarifa.set_3PLId(centro3plEstatsu);
				ResponseJSon responseJSonTarifa = centerServiceTarifa.centro3PLPrioridaCero(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_MKP) + Constantes.ENDPOINT_TARIFA_MKP
								+ "/enable3PLMassive",
						authHeader);
						
				
				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP, responseJSonTarifa.getMessage()),
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
					if (tarifa_Centros == null || tarifa_Centros.isEmpty()) {
						tarifa_Centros = new ArrayList<Tarifa>();
					}
					Centros3PLDes = new HashMap<String, String>();
					// lista_center();
					redGetCentro();
					btPrivilegios();
					bt_mostrar = true;

					System.out.println("Error....." + responseJSonTarifa.getMessage());
					listas_tarifaAC(authHeader);
					return "tarifaInit";
				} 
				
				CapacidadBean capacPriority = new CapacidadBean();
                capacPriority.setCentro(centerCheck.getCentroId());
                capacPriority.setEmpresa(centerCheck.getCentroEmpresa());
                capacPriority.setAuditCentro(centerCheck.getCentroId());
                capacPriority.setAuditEmpresa(centerCheck.getCentroEmpresa());
                capacPriority.set_3plid(centro3plEstatsu);
                capacPriority.setUserId(user_Login.getUsuarioId());
                
                String endpoint = "";
                if("0".equals(tarifa.getTipoRed())){
                    endpoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_MKP) + Constantes.ENDPOINT_CAPACIDADES_MKP + "/enablePrioridad";
                }else {
                    endpoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CAPACIDADES_GEO_MKP) + Constantes.ENDPOINT_CAPACIDADES_GEO_MKP + "/enablePrioridad";
                }
                
                ResponseJSon responseJSonCapa = capacidadService.capacRequest(capacPriority,
                        endpoint,
                        getStrToken());
                
                if (responseJSonCapa.getCode().compareTo("ERR") == 0) {
                    addFieldError("errors", responseJSonCapa.getMessage());
                    service_bitacora.guardarBitacora(
                            Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP, responseJSonCapa.getMessage()),
                            getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);

                    if (tarifa_Centros == null || tarifa_Centros.isEmpty()) {
                        tarifa_Centros = new ArrayList<Tarifa>();
                    }
                    Centros3PLDes = new HashMap<String, String>();
                    redGetCentro();
                    btPrivilegios();
                    bt_mostrar = true;
                    listas_tarifaAC(authHeader);
                    return "tarifaInit";
                }
                
                if (tarifa_Centros == null || tarifa_Centros.isEmpty()) {
                    tarifa_Centros = new ArrayList<Tarifa>();
                }

				// lista_center();
				redGetCentro();
				tarifa.set_3PLId(centro3plEstatsu);
				btPrivilegios();
				addFieldError("OK", "CPs habilitados.");
				bt_mostrar = true;
				
			} catch (Exception e) {
				addFieldError("errors", "Error al realizar habilitaci\u00f3n");
				bt_mostrar = true;
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_MKP,
								"Error al hacer habilitacion . " + e.getMessage()),
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_BITACORA) + Constantes.PATH_BITACORA);
				return "fail";
			}
			return "tarifaInit";
		} else {
			return "login";
		}
	}

	/*---------------Obtinene listaCenter, lista3PL, listaCP, Lista Prioridad RedAC ---------------------------------------------------------------*/
	public void listas_tarifaAC(String authHeader) {
		if (empresa == null || empresa.equals("")) {
			// empresa = getSession().getCentroEmpresa();
			empresa="99999";
		}
		_3PL pl3 = new _3PL();
		pl3.setCentroEmpresa(empresa);
		listCp = cpServices.cpAcGetAll(authHeader, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP_MKP));
		list_3pl = _3plService.getAll_3pl(pl3, authHeader, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));
		lista_center();
		listaPrioridad();
	}

	/*---------------------------Nuevo registro-----------------------------------*/
	public String nuevoTarifa() {
		clearFieldErrors();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
			if(tarifa == null || tarifa.getTipoRed().equals("")){
				
			}
			tarifa.setTipoRed(tarifa.getTipoRed());
			listas_tarifaAC(authHeader);
			
			btPrivilegios();
		} else {
			return "login";
		}
		//tarifa = null;
		return "tarifaAC";
	}

	/*------------------------------Regresa Init--------------------------------------------*/
	public String regresaInit() {
		// lista_center();
		clearFieldErrors();
		btPrivilegios();
		redGetCentro();
		return "inicio";
	}
	/*---------------------------Privilegios para botones-----------------------------------------------------------------*/

	public void btPrivilegios() {

		// Privilegios
		Privilegios priv = null;
		@SuppressWarnings("unchecked")
		List<Privilegios> lstp = (List<Privilegios>) httpServletRequest.getSession().getAttribute("SESION_PRIVILEGIOS");
		// ALL
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_MKP, Constantes.OPERACION_ALL);
		privAll = Utils.tienePrivilegio(lstp, priv);
		// CREATE
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_MKP,
				Constantes.OPERACION_CREATE);
		privCreate = Utils.tienePrivilegio(lstp, priv);
		// DELETE
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_MKP,
				Constantes.OPERACION_DELETE);
		privDelete = Utils.tienePrivilegio(lstp, priv);
		// READ
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_MKP,
				Constantes.OPERACION_READ);
		privReed = Utils.tienePrivilegio(lstp, priv);
		// UPDATE
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_MKP,
				Constantes.OPERACION_UPDATE);
		privUpdate = Utils.tienePrivilegio(lstp, priv);
	}

	/*----------------------Get AND SET---------------------------------------------*/

	public Tarifa getTarifa() {
		return tarifa;
	}

	public void setTarifa(Tarifa tarifa) {
		this.tarifa = tarifa;
	}

	public List<Tarifa> getListarifa_Centros() {
		return listarifa_Centros;
	}

	public void setListarifa_Centros(List<Tarifa> listarifa_Centros) {
		this.listarifa_Centros = listarifa_Centros;
	}

	public List<Center> getListcenter() {
		return listcenter;
	}

	public void setListcenter(List<Center> listcenter) {
		this.listcenter = listcenter;
	}

	public Center getCenter() {
		return center;
	}

	public void setCenter(Center center) {
		this.center = center;
	}

	public List<CP> getListCp() {
		return listCp;
	}

	public void setListCp(List<CP> listCp) {
		this.listCp = listCp;
	}

	public List<_3PL> getList_3pl() {
		return list_3pl;
	}

	public void setList_3pl(List<_3PL> list_3pl) {
		this.list_3pl = list_3pl;
	}

	public List<PrioridadTarifas> getListaprioridad() {
		return listaprioridad;
	}

	public void setListaprioridad(List<PrioridadTarifas> listaprioridad) {
		this.listaprioridad = listaprioridad;
	}

	public boolean isBt_mostrar() {
		return bt_mostrar;
	}

	public void setBt_mostrar(boolean bt_mostrar) {
		this.bt_mostrar = bt_mostrar;
	}

	public boolean isPrivAll() {
		return privAll;
	}

	public void setPrivAll(boolean privAll) {
		this.privAll = privAll;
	}

	public boolean isPrivCreate() {
		return privCreate;
	}

	public void setPrivCreate(boolean privCreate) {
		this.privCreate = privCreate;
	}

	public boolean isPrivDelete() {
		return privDelete;
	}

	public void setPrivDelete(boolean privDelete) {
		this.privDelete = privDelete;
	}

	public boolean isPrivUpdate() {
		return privUpdate;
	}

	public void setPrivUpdate(boolean privUpdate) {
		this.privUpdate = privUpdate;
	}

	public boolean isPrivReed() {
		return privReed;
	}

	public void setPrivReed(boolean privReed) {
		this.privReed = privReed;
	}

	public List<Tarifa> getTarifa_Centros() {
		return tarifa_Centros;
	}

	public void setTarifa_Centros(List<Tarifa> tarifa_Centros) {
		this.tarifa_Centros = tarifa_Centros;
	}

	public String getCentro3plEstatsu() {
		return centro3plEstatsu;
	}

	public void setCentro3plEstatsu(String centro3plEstatsu) {
		this.centro3plEstatsu = centro3plEstatsu;
	}

	public HashMap<String, String> getCentros3PLDes() {
		return Centros3PLDes;
	}

	public void setCentros3PLDes(HashMap<String, String> centros3plDes) {
		Centros3PLDes = centros3plDes;
	}

	public List<String> getCentros3PLDeshaibilita() {
		return Centros3PLDeshaibilita;
	}

	public void setCentros3PLDeshaibilita(List<String> centros3plDeshaibilita) {
		Centros3PLDeshaibilita = centros3plDeshaibilita;
	}

	public String getEmpresa() {
		return empresa;
	}

	public void setEmpresa(String empresa) {
		this.empresa = empresa;
	}

	public File getFileRed() {
		return fileRed;
	}

	public void setFileRed(File fileRed) {
		this.fileRed = fileRed;
	}

	public String getFileRedcontentType() {
		return fileRedcontentType;
	}

	public void setFileRedcontentType(String fileRedcontentType) {
		this.fileRedcontentType = fileRedcontentType;
	}

	public String getFileredFilenameRed() {
		return fileredFilenameRed;
	}

	public void setFileredFilenameRed(String fileredFilenameRed) {
		this.fileredFilenameRed = fileredFilenameRed;
	}

	public List<TarifaAuditoria> getTarifaAudiciones() {
		return tarifaAudiciones;
	}

	public void setTarifaAudiciones(List<TarifaAuditoria> tarifaAudiciones) {
		this.tarifaAudiciones = tarifaAudiciones;
	}

	public String getSelectedDate() {
		return selectedDate;
	}

	public void setSelectedDate(String selectedDate) {
		this.selectedDate = selectedDate;
	}

}