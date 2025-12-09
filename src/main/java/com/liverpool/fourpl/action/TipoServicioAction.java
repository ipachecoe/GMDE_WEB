package com.liverpool.fourpl.action;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import com.liverpool.fourpl.beans.TipoServicio;
import com.liverpool.fourpl.service.UsuariosService;
import com.liverpool.fourpl.util.EstatusTipoServicio;


public class TipoServicioAction extends BaseAction {
	private static final long serialVersionUID = -163023386819097953L;
	@Autowired
	UsuariosService usuarioService;
	
	private List<TipoServicio> tipoServicioList;
	private List<EstatusTipoServicio> listEstatus;
	private String editId;
	private TipoServicio tipoServicioSelected;
	private boolean creacion = false;
	
	/** Lista los tipos de servicios disponibles **/
	@SuppressWarnings("unchecked")
	public String initTipoServicio() {
		clearFieldErrors();
		if (isValidSession()) {
			getTiposServiciosList();
			return "inicio";
		}
		return "login";
	}
	
	/** Llena los campos de edición con el Tipo de servicio seleccionado **/
	@SuppressWarnings("unchecked")
	public String tipoServicioAC() {
		clearFieldErrors();
		if (isValidSession()) {
			getEstatusList();
			getTiposServiciosList();
			Integer editIdInt = Integer.parseInt(editId.replace(",", "").trim());
			tipoServicioList = tipoServicioList.stream().filter(ts -> ts.getTipoServicioId() == editIdInt).collect(Collectors.toList());
			tipoServicioSelected = tipoServicioList.size() > 0 ? tipoServicioList.get(0) : null;
			return tipoServicioSelected != null ? "tipoServAC" : "inicio";
		}
		return "login";
	}
	
	/** Edita un tipo de servicio existente**/
	@SuppressWarnings("unchecked")
	public String tipoServicioEdit() {
		clearFieldErrors();
		if (isValidSession()) {
			if (tipoServicioSelected != null) {
				boolean error = false;
				if (tipoServicioSelected.getTipoServicioId() == null || tipoServicioSelected.getTipoServicioId() == 0) {
	                addFieldError("err_nombreTipoServ", "Tipo de servicio no seleccionado");
	                error = true;
				}
				if (tipoServicioSelected.getTipoServicioNombre() == null || tipoServicioSelected.getTipoServicioNombre().equals("")) {
	                addFieldError("err_nombreTipoServ", "Nombre Obligatorio");
	                error = true;
				}
				if (tipoServicioSelected.getEstatus() == null || tipoServicioSelected.getEstatus().equals("")) {
	                addFieldError("err_estatusTipoServ", "Estatus Obligatorio");
	                error = true;
				}
				if (error) {
					addFieldError("errors", "Capture campos obligatorios");
					getEstatusList();
					return "tipoServAC";
				}
				Integer resultUpdate = usuarioService.updateTipoServicio(tipoServicioSelected);
				getTiposServiciosList();
				if (resultUpdate == 1) {
					addFieldError("OK", "Tipo de servicio actualizado");
					return "inicio";
				} else {
					addFieldError("errors", "Error al actualizar tipo servicio, por favor intente más tarde");
					getEstatusList();
					return "tipoServAC";
				}
			} else {
				addFieldError("errors", "No hay tipo de servicio seleccionado");
				getTiposServiciosList();
				return "inicio";
			}
		}
		return "login";
	}
	
	/** Crea un nuevo tipo de servicio **/
	@SuppressWarnings("unchecked")
	public String tipoServicioCreate() {
		clearFieldErrors();
		if (isValidSession()) {
			if (tipoServicioSelected != null) {
				creacion = true;
				if (tipoServicioSelected.getTipoServicioNombre() == null || tipoServicioSelected.getTipoServicioNombre().equals("")) {
					addFieldError("errors", "Capture campos obligatorios");
					addFieldError("err_nombreTipoServ", "Nombre Obligatorio");
					getEstatusList();
					tipoServicioSelected.setEstatus("Activo");
					return "tipoServAC";
				}
			
				Integer resultUpdate = usuarioService.saveTipoServicio(tipoServicioSelected);
				getTiposServiciosList();
				if (resultUpdate == 1) {
					addFieldError("OK", "Tipo de servicio creado!");
					return "inicio";
				} else {
					addFieldError("errors", "Error al crear tipo servicio, por favor intente más tarde");
					getEstatusList();
					return "tipoServAC";
				}
			} else {
				addFieldError("errors", "No hay tipo de servicio seleccionado");
				getTiposServiciosList();
				return "inicio";
			}
		}
		return "login";
	}
	
	/** Redirige al formulario de creación **/
	@SuppressWarnings("unchecked")
	public String tipoServicioNew() {
		clearFieldErrors();
		if (isValidSession()) {
			getEstatusList();
			tipoServicioSelected = new TipoServicio();
			tipoServicioSelected.setEstatus("Activo");
			tipoServicioSelected.setTipoServicioNombre("");
			creacion = true;
			return "tipoServAC";
		}
		return "login";	
	}

	/** Obtiene lista de Tipos Servicios Registrados **/
	public void getTiposServiciosList() {
		tipoServicioList = new ArrayList<TipoServicio>();
		tipoServicioList = usuarioService.getTiposServicios(null);
	}
	
	/** Llena lista de estatus **/
	public void getEstatusList() {
		listEstatus = new ArrayList<EstatusTipoServicio>();
		listEstatus.add(EstatusTipoServicio.ACTIVO);
		listEstatus.add(EstatusTipoServicio.INACTIVO);
	}

	// Getters and setters
	public List<TipoServicio> getTipoServicioList() {
		return tipoServicioList;
	}
	public void setTipoServicioList(List<TipoServicio> tipoServicioList) {
		this.tipoServicioList = tipoServicioList;
	}
	
	public List<EstatusTipoServicio> getListEstatus() {
		return listEstatus;
	}
	public void setListEstatus(List<EstatusTipoServicio> listEstatus) {
		this.listEstatus = listEstatus;
	}
	
	public String getEditId() {
		return editId;
	}
	public void setEditId(String editId) {
		this.editId = editId;
	}
	
	public TipoServicio getTipoServicioSelected() {
		return tipoServicioSelected;
	}
	public void setTipoServicioSelected(TipoServicio tipoServicioSelected) {
		this.tipoServicioSelected = tipoServicioSelected;
	}
	
	public boolean getCreacion() {
		return creacion;
	}
	public void setCreacion(boolean creacion) {
		this.creacion = creacion;
	}

}
