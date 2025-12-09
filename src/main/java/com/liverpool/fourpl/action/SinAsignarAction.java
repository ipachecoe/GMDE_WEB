package com.liverpool.fourpl.action;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.EntregaGuia;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.GuiaService;
import com.liverpool.fourpl.service.TrackingService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class SinAsignarAction extends BaseAction{
		
	private String strCenterId;
	private String strCenterEmp;
	private String strIdCompuesto;
	private String strCenterName;
	
	public String getStrCenterId() {
		return strCenterId;
	}

	public void setStrCenterId(String strCenterId) {
		this.strCenterId = strCenterId;
	}

	public String getStrCenterName() {
		return strCenterName;
	}

	public void setStrCenterName(String strCenterName) {
		this.strCenterName = strCenterName;
	}

	public String getStrIdCompuesto() {
		return strIdCompuesto;
	}

	public void setStrIdCompuesto(String strIdCompuesto) {
		this.strIdCompuesto = strIdCompuesto;
	}
	
	public String getStrCenterEmp() {
		return strCenterEmp;
	}

	public void setStrCenterEmp(String strCenterEmp) {
		this.strCenterEmp = strCenterEmp;
	}
	@Autowired
	private TrackingService trackingService;
	
	@Autowired
	private CentrosService centrosService;
	
	@Autowired 
	private GuiaService guiaService;
	
	@Autowired
	UtilService utilService;
	
	public String initSinAsignar() {
		String res = "inicio";
		
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_ALL",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER",null);
		
		clearFieldErrors();
		if(isValidSession()) {
			if(getSession().get_3PLId() == null || getSession().get_3PLId().isEmpty()) {
				addFieldError("msg_war", "Usuario sin provvedor 3PL asignado");
				httpServletRequest.getSession().setAttribute("SESION_3PL","Sin 3PL Asignado");
				httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER",new ArrayList<>());
				return res;
			}
			httpServletRequest.getSession().setAttribute("SESION_3PL",utilService.getName3PL(getSession().get_3PLId(),"3PLNombre"));
			List<String> listTmp = new ArrayList<>();
			List<Center> listCenter = new ArrayList<>();
			List<Center> listCenterD = new ArrayList<>();
			List<GuiaEstatus> listGuia = new ArrayList<>();
			List<GuiaEstatus> listGuiaTmp = new ArrayList<>();
			
			GuiaEstatus guiaEstatusSet = new GuiaEstatus();
			guiaEstatusSet.setCentroID(getSession().getCentroId());
			guiaEstatusSet.setCentroEmpresa(getSession().getCentroEmpresa());
			guiaEstatusSet.setGuiaEstatus("'"+Constantes.ESTATUS_CREADA+"'");
			
			ResponseJSon responseJSon = trackingService.postSimpleGuia(guiaEstatusSet, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_TRACKING)+Constantes.ENDPOINT_TRACKING + "/guiasAllByStatus", getStrToken());
			
			if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
				Type listType = new TypeToken<ArrayList<GuiaEstatus>>() {}.getType();
				listGuiaTmp = (List<GuiaEstatus>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
				
				listGuia = listGuiaTmp.stream()
									  .filter(guia -> guia.get_3PLID().compareTo(getSession().get_3PLId()) == 0)
									  .collect(Collectors.toList()) ;
				Center center = new Center();
				center.setCentroEmpresa(getSession().getCentroEmpresa());
				responseJSon = centrosService.requestCenter(center, getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO)+Constantes.ENDPOINT_CENTRO + "/getAllTable", getStrToken());
				if(responseJSon.getCode().compareTo(Constantes.RESPONSE_OK) == 0) {
					listType = new TypeToken<ArrayList<Center>>() {}.getType();
					listCenter =  (List<Center>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
				}
				for(GuiaEstatus guiaEstatus : listGuia) {
					if(!listTmp.contains(guiaEstatus.getCentroID())) {
						listTmp.add(guiaEstatus.getCentroID());
						Center centerGet =  listCenter.stream()
											.filter(aux-> guiaEstatus.getCentroID().compareTo(aux.getCentroId()) == 0)
											.findAny()
											.orElse(null);
						if(centerGet != null) {
							centerGet.setIdcompuesto(centerGet.getCentroEmpresa()+","+centerGet.getCentroId());
							listCenterD.add(centerGet);
						}
					}
				}
			}
			httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS_ALL",listGuia);
			httpServletRequest.getSession().setAttribute("SESION_LIST_CENTER",listCenterD);
			if(listGuia == null || listGuia.isEmpty())
				addFieldError("msg_war", "No se encontraron guias sin asignadar");
		}else {
			res = "login";
		}
		return res;
	}
	
	public String selectData() {
		String res = "inicio";
		clearFieldErrors();
		httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",null);
		if(isValidSession()) {
			if(strIdCompuesto != null && !strIdCompuesto.isEmpty()) {
				String strArr[] = strIdCompuesto.split(",");
				strCenterEmp = strArr[0];
				strCenterId = strArr[1];
				List<GuiaEstatus> listGuia = (List<GuiaEstatus>) httpServletRequest.getSession().getAttribute("SESION_LIST_GUIAS_ALL");
				List<Center> listCenter = (List<Center>) httpServletRequest.getSession().getAttribute("SESION_LIST_CENTER");
				Center center = listCenter.stream().filter(cen->cen.getCentroId().compareTo(strCenterId) == 0
																&& cen.getCentroEmpresa().compareTo(strCenterEmp) == 0)
												   .findAny()
												   .orElse(null);
				strCenterName = center.getCentroNombre();
				List<EntregaGuia> listGuiaEnt = new ArrayList<>();
				for(GuiaEstatus guiaEstatus : listGuia) {
					if(guiaEstatus.getCentroID().compareTo(strCenterId) == 0 &&
					   guiaEstatus.getCentroEmpresa().compareTo(strCenterEmp) == 0) {
						EntregaGuia entregaGuia = new EntregaGuia();
						entregaGuia.setGuiaEstatus(guiaEstatus);
						
						GuiaRequest rg = new GuiaRequest();
						rg.setValor(guiaEstatus.getGuiaID());
						
						ResponseJSon responseObj = guiaService.buscaGuias(rg, getStrToken(), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CONSULTA_GUIA)+Constantes.ENDPOINT_CONSULTA_GUIA + "/getGuiaID");
						if(responseObj.getCode().equals(Constantes.RESPONSE_OK)) {
							SolicitudGuia sol = (SolicitudGuia) Utils.castJsonToObjectList(responseObj.getData(), SolicitudGuia.class);
							StringBuffer sbDestino = new StringBuffer();
							sbDestino.append(sol.getHdr().getDestinatario().getCalle_cliente() + " ");
							sbDestino.append(sol.getHdr().getDestinatario().getNum_ext_cliente() != null ? sol.getHdr().getDestinatario().getNum_ext_cliente() + " " : "" );
							sbDestino.append(sol.getHdr().getDestinatario().getEdificio_cliente() != null ? sol.getHdr().getDestinatario().getEdificio_cliente() + " " : "" );
							sbDestino.append(sol.getHdr().getDestinatario().getNum_int_cliente() != null ? sol.getHdr().getDestinatario().getNum_int_cliente() + "," :"" );
							sbDestino.append(sol.getHdr().getDestinatario().getColonia_cliente() != null ? sol.getHdr().getDestinatario().getColonia_cliente() + "," :"");
							sbDestino.append(sol.getHdr().getDestinatario().getDelegacion_municipio_cliente()  != null ? sol.getHdr().getDestinatario().getDelegacion_municipio_cliente() + ",":"");
							sbDestino.append(sol.getHdr().getDestinatario().getEstado_cliente() != null ? sol.getHdr().getDestinatario().getEstado_cliente() + ",":"" );
							sbDestino.append(sol.getHdr().getDestinatario().getCp_cliente());
							entregaGuia.setStrDestino(sbDestino.toString());
							entregaGuia.setStrCliente(sol.getHdr().getDestinatario().getNombre_cliente());
							entregaGuia.setStrRef(sol.getHdr().getRemitente().getReferencia() != null ? sol.getHdr().getRemitente().getReferencia():"");
						}
						listGuiaEnt.add(entregaGuia);
					}
				}
				httpServletRequest.getSession().setAttribute("SESION_LIST_GUIAS",listGuiaEnt);
			}			
		}else {
			res = "login";
		}
		return res;
		
	}

}
