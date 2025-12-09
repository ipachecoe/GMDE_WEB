package com.liverpool.fourpl.action;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CP;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.Motivo;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Tarifa;
import com.liverpool.fourpl.beans.Usuario;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.service.CPServices;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.TarifaService;
import com.liverpool.fourpl.service.TarifaSuburbiaService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.service._3PLService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.PrioridadTarifas;
import com.liverpool.fourpl.util.Utils;

import oracle.security.o3logon.a;

public class RedSuburbiaAction extends BaseAction {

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

	@Autowired
	UtilService service_bitacora;
	@Autowired(required = false)
	@Qualifier("usuarioSingleton")
	Usuario user_Login;
	@Autowired
	TarifaSuburbiaService centerServiceTarifa;
	@Autowired
	CentrosService centrosService;
	@Autowired
	CPServices cpServices;
	@Autowired
	_3PLService _3plService;

	
	public String initRed() {
		clearFieldErrors();
		String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
		
		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", null);
		if (isValidSession()) {

			if (tarifa_Centros == null || Centros3PLDeshaibilita == null) {
				tarifa_Centros = new ArrayList<Tarifa>();
				List<Tarifa> tarifa_Centros_parcial = new ArrayList<Tarifa>();
				
				lista_center();
				
				for (Center center : listcenter) {
				
				tarifa = new Tarifa();
				tarifa.setCentroEmpresa(Constantes.EMPRESA_SUBURBIA);
				tarifa.setCentroId(center.getCentroId());
				
				ResponseJSon responseJSonTarifa = centerServiceTarifa.requesTarifa(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA
								+ "/getCentro",
						authHeader);
				
				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					btPrivilegios();
					// Mensaje de error
					System.out.println("Error....." + responseJSonTarifa.getMessage());
					return "inicio";
				} else {
				
				Type listType = new TypeToken<ArrayList<Tarifa>>() {
				}.getType();
				tarifa_Centros_parcial = (List<Tarifa>) Utils.castJsonToObjectList(responseJSonTarifa.getData(), listType);
					}
				
				tarifa_Centros.addAll(tarifa_Centros_parcial);
				
				}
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
				empresa = getSession().getCentroEmpresa();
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
					addFieldError("err_centroId", "Centro inv\u00e1lido");
					return "inicio";
				}
				tarifa.setCentroId(centerCheck.getCentroId());
				tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
				tarifa.set_3PLId(centro3plEstatsu);

				
				ResponseJSon responseJSonTarifa = centerServiceTarifa.requesTarifa(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA
								+ "/getCentro",
						authHeader);

				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC, responseJSonTarifa.getMessage()),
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
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA + "/get",
						authHeader);
						
				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC, responseJSonTarifa.getMessage()),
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
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
				addFieldError("err_centroId", "Centro inv\u00e1lido");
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

			
			if (tarifa.getPrioridad() == null || tarifa.getPrioridad().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_prioridad", " Prioridad Obligatorio");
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
			tarifa.set_3PLId(tarifa.get_3PLId().substring(0, 3));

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
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA), authHeader);
						

				Tarifa existePrior = tarifa_Centros.stream()
						.filter(tar -> tar.getPrioridad().equals(tarifa.getPrioridad())
								&& tar.getCentroId().trim().equals(tarifa.getCentroId())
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
							getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA
									+ "/update",
							authHeader);
							
					if (responseJSonCen.getCode().compareTo("ERR") == 0) {
						service_bitacora.guardarBitacora(
								Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
				addFieldError("err_centroId", "Centro inv\u00e1lido");
				listas_tarifaAC(authHeader);
				btPrivilegios();
				return "fail";
			}
			if(tarifa== null){
				tarifa = new Tarifa();
			}
			tarifa.setCentroId(centerCheck.getCentroId());
			tarifa.setCentroEmpresa(centerCheck.getCentroEmpresa());
			tarifa.setCentroNombre(strIdCompuesto);
			tarifa.setTipoRed(tarifa.getTipoRed());
			
			if (tarifa.getPrioridad() == null || tarifa.getPrioridad().isEmpty()) {
				addFieldError("errors", "Capture campos obligatorios");
				addFieldError("err_prioridad", " Prioridad Obligatorio");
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
			
			tarifa.set_3PLId(tarifa.get_3PLId().substring(0, 3));
			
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

				/*---------------------------------Validar que la prioridad no se repita por centro getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA)-------------------*/

				List<Tarifa> tarifa_Centros = new ArrayList<Tarifa>();
				tarifa_Centros = centerServiceTarifa.getTarifaPrioridad(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA), authHeader);
						

				for (Tarifa tarifaPrioridad : tarifa_Centros) {
					clearFieldErrors();
					if (tarifaPrioridad.getCentroId().trim().equals(tarifa.getCentroId())
							&& tarifa.getPrioridad().trim().equals("0")) {
						/*--Realiza el llamado cuando la prioridad no exite-------------*/

						ResponseJSon responseJSonTarifa_Prioridad = centerServiceTarifa.requesTarifa(tarifa,
								getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA
										+ "/add",
								authHeader);
								
						if (responseJSonTarifa_Prioridad.getCode().compareTo("ERR") == 0) {
							addFieldError("errors", responseJSonTarifa_Prioridad.getMessage());
							service_bitacora.guardarBitacora(
									Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
							&& tarifaPrioridad.getPrioridad().trim().equals(tarifa.getPrioridad().trim())) {
						addFieldError("errors", "Ya existe Prioriad para ese centro");

						listas_tarifaAC(authHeader);
						btPrivilegios();
						return "tarifaAC";
					}

				}

				ResponseJSon responseJSonTarifa_Prioridad = centerServiceTarifa.requesTarifa(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA + "/add",
						authHeader);
						
				if (responseJSonTarifa_Prioridad.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa_Prioridad.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
				// getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA)+Constantes.ENDPOINT_TARIFA
				// + "/getCentro", authHeader);

			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
				addFieldError("err_centroId", "Centro inv\\u00e1lido");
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

		
			try {
				listas_tarifaAC(authHeader);
				btPrivilegios();

				ResponseJSon responseJSonTarifa_Prioridad = centerServiceTarifa.requesTarifa(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA + "/delete",
						authHeader);
						
				if (responseJSonTarifa_Prioridad.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa_Prioridad.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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

	/*--------------------------------------Obtiene la lista centros para RedInit-------------------------------------------------*/

	@SuppressWarnings("unchecked")
	public void lista_center() {

		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", null);
		center = new Center();
		this.strIdCompuesto = null;

		center.setCentroEmpresa("00112");
		user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

				listcenter = centrosService.getcenterAll(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),
				getStrToken());
		
				for (Center center : listcenter) {
			center.setIdcompuesto(center.getCentroEmpresa() + "," + center.getCentroId());
		}

		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER", listcenter);
	}

	/*-------------------------------------------Descativa los 3PL de red pone prioridad 0  -------------------------------------------*/
	public String centro3plPrioridadceroAll() {

		clearFieldErrors();
		center = new Center();
		tarifa = new Tarifa();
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
				addFieldError("errors", "Capture campos obligatorios 3");
				addFieldError("err_centroId", "Centro Obligatorio");
				return "tarifaInit";
			}
			center = new Center();
			center.setCentroEmpresa("00112");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");
					listcenter = centrosService.getcenterAll(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),
					getStrToken());
			for (Center center : listcenter) {
				center.setIdcompuesto(center.getCentroEmpresa() + "," + center.getCentroId());
			}
			Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listcenter);

			if (centerCheck == null) {
				addFieldError("err_centroId", "Centro inv\\u00e1lido");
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
				addFieldError("errors", "Capture campos obligatorios 2");
				addFieldError("err_centroId_3pl", "3PL Obligatorio");
				return "tarifaInit";
			}

			try {
				// tarifa.setCentroEmpresa(user_Login.getCentroEmpresa());
				tarifa.set_3PLId(centro3plEstatsu);
				ResponseJSon responseJSonTarifa = centerServiceTarifa.centro3PLPrioridaCero(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA
								+ "/disable3PLMassive",
						authHeader);
						
				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC, responseJSonTarifa.getMessage()),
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
				} else {
					if (tarifa_Centros == null || tarifa_Centros.isEmpty()) {
						tarifa_Centros = new ArrayList<Tarifa>();
					}
					// lista_center();
					redGetCentro();
					tarifa.set_3PLId(centro3plEstatsu);
					btPrivilegios();
					addFieldError("OK", responseJSonTarifa.getMessage());
					bt_mostrar = true;
				}
			} catch (Exception e) {
				addFieldError("errors", "Algo Salio Mal");
				bt_mostrar = true;
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
		tarifa = new Tarifa();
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
				addFieldError("errors", "Capture campos obligatorios ");
				addFieldError("err_centroId", "Centro Obligatorio");
				return "tarifaInit";
			}
			
			center.setCentroEmpresa("00112");
			user_Login = (Usuario) httpServletRequest.getSession().getAttribute("SESION_USUARIO");

					listcenter = centrosService.getcenterAll(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO),
					getStrToken());
			
					for (Center center : listcenter) {
				center.setIdcompuesto(center.getCentroEmpresa() + "," + center.getCentroId());
			}
			Center centerCheck = Utils.parseIdCompuestoCenter(strIdCompuesto, listcenter);

			if (centerCheck == null) {
				addFieldError("err_centroId", "Centro inv\\u00e1lido");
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
				addFieldError("errors", "Capture campos obligatorios ");
				addFieldError("err_centroId_3pl", "3PL Obligatorio");
				return "tarifaInit";
			}

			try {
				tarifa.set_3PLId(centro3plEstatsu);
				ResponseJSon responseJSonTarifa = centerServiceTarifa.centro3PLPrioridaCero(tarifa,
						getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TARIFA_SUBURBIA) + Constantes.ENDPOINT_TARIFA_SUBURBIA
								+ "/enable3PLMassive",
						authHeader);
						
				
				if (responseJSonTarifa.getCode().compareTo("ERR") == 0) {
					addFieldError("errors", responseJSonTarifa.getMessage());
					service_bitacora.guardarBitacora(
							Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC, responseJSonTarifa.getMessage()),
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
				} else {

					// lista_center();
					redGetCentro();
					tarifa.set_3PLId(centro3plEstatsu);
					btPrivilegios();
					addFieldError("OK", "habilitados.");
					bt_mostrar = true;
				}
			} catch (Exception e) {
				addFieldError("errors", "Error al realizar habilitaci\u00f3n");
				bt_mostrar = true;
				service_bitacora.guardarBitacora(
						Utils.newBitacora(user, Constantes.PRIVILEGIOS_MODULO_RED_CC,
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
			empresa = Constantes.EMPRESA_SUBURBIA;
		}
		_3PL pl3 = new _3PL();
		pl3.setCentroEmpresa(Constantes.EMPRESA_SUBURBIA);
		//listCp = cpServices.cpAcGetAll(authHeader, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CP));
		list_3pl = _3plService.getAll_3pl(pl3, authHeader, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL));
		lista_center();
		listaPrioridad();
	}

	/*---------------------------Nuevo registro-----------------------------------*/
	public String nuevoTarifa() {
		clearFieldErrors();
		if (isValidSession()) {
			String authHeader = (String) httpServletRequest.getSession().getAttribute("SESION_TOKEN");
//			if(tarifa == null || tarifa.getTipoRed().equals("")){
//				
//			}
//			tarifa.setTipoRed(tarifa.getTipoRed());
			this.empresa=Constantes.EMPRESA_SUBURBIA;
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
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_CC, Constantes.OPERACION_ALL);
		privAll = Utils.tienePrivilegio(lstp, priv);
		// CREATE
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_CC,
				Constantes.OPERACION_CREATE);
		privCreate = Utils.tienePrivilegio(lstp, priv);
		// DELETE
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_CC,
				Constantes.OPERACION_DELETE);
		privDelete = Utils.tienePrivilegio(lstp, priv);
		// READ
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_CC,
				Constantes.OPERACION_READ);
		privReed = Utils.tienePrivilegio(lstp, priv);
		// UPDATE
		priv = new Privilegios(getSession().getPerfilId(), Constantes.PRIVILEGIOS_MODULO_RED_CC,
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

}