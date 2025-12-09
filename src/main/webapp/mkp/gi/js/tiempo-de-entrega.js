let tiempoEditado = {};
let indexToUpdate = null;
let currentlyEditing = null;

function enableEdit(index) {
	if (currentlyEditing !== null && currentlyEditing !== index) {
		cancelEdit(currentlyEditing);
	}
	currentlyEditing = index;

	const input = document.getElementById(`tiempoEntrega-${index}`);
	input.disabled = false;
	input.focus();

	// Oculta íconos de editar/eliminar
	const accionesDefault = document.getElementById(`acciones-default-${index}`);
	if (accionesDefault) {
		accionesDefault.classList.add("d-none");
	}

	// Muestra íconos de actualizar/cancelar
	const accionesEdicion = document.getElementById(`acciones-edicion-${index}`);
	if (accionesEdicion) {
		accionesEdicion.classList.remove("d-none");
		accionesEdicion.classList.add("d-flex");
	}
}

function cancelEdit(index) {
	const input = document.getElementById(`tiempoEntrega-${index}`);
	input.value = input.getAttribute("data-original");
	input.disabled = true;
	input.classList.remove("is-invalid");

	// Mostrar íconos de editar/eliminar
	document.getElementById(`acciones-default-${index}`).classList.remove("d-none");

	// Ocultar íconos de actualizar/cancelar
	const edicion = document.getElementById(`acciones-edicion-${index}`);
	edicion.classList.add("d-none");
	edicion.classList.remove("d-flex");

	currentlyEditing = null;
}

function confirmUpdate(index) {
	const input = document.getElementById(`tiempoEntrega-${index}`);
	const value = input.value.trim();

	const regex = /^\d{1,2}(\.\d{1,2})?$/;
	if (!regex.test(value)) {
		input.classList.add("is-invalid");
		return;
	}

	input.classList.remove("is-invalid");

	tiempoEditado[index] = {
		threePlId: input.getAttribute("data-3pl"),
		edoOrigen: input.getAttribute("data-origen"),
		edoDestino: input.getAttribute("data-destino"),
		tiempoEntrega: value
	};
	console.log("👀 Datos enviados al backend:", tiempoEditado[index]);

	indexToUpdate = index;
	input.disabled = true;
	document.getElementById(`acciones-default-${index}`).classList.remove("d-none");

	const edicion = document.getElementById(`acciones-edicion-${index}`);
	edicion.classList.add("d-none");
	edicion.classList.remove("d-flex");

	currentlyEditing = null;
}


function saveUpdate() {
	if (indexToUpdate === null) return;

	showLiverpoolLoader();

	const data = tiempoEditado[indexToUpdate];
	const form = document.getElementById("frm-gi");

	// Elimina inputs anteriores generados dinámicamente
	form.querySelectorAll(".dynamic-changes").forEach((input) => input.remove());

	// Creamos el JSON como string
	const jsonChanges = JSON.stringify({ update: data });

	// Insertamos el JSON como un único input hidden
	const input = document.createElement("input");
	input.type = "hidden";
	input.name = "changes";
	input.value = jsonChanges;
	input.classList.add("dynamic-changes");
	form.appendChild(input);

	form.action = "gi-saveTiempoEntregaUpdate.action";
	form.submit();
}



function selectDelete(event) {
	const anchor = event.currentTarget;
	const threePl = anchor.getAttribute("data-3pl");
	const origen = anchor.getAttribute("data-origen");
	const destino = anchor.getAttribute("data-destino");

	document.getElementById("hdn-deleteSelected").value = `${threePl}|${origen}|${destino}`;
}

function saveDelete() {
	showLiverpoolLoader();

	const parts = document.getElementById("hdn-deleteSelected").value.split("|");

	const data = {
		delete: {
			threePlId: parts[0],
			edoOrigen: parts[1],
			edoDestino: parts[2]
		}
	};

	document.getElementById("hdn-changes").value = JSON.stringify(data);
	document.getElementById("frm-gi").action = "gi-saveTiempoEntregaDelete.action";
	document.getElementById("frm-gi").submit();
}

document.addEventListener('DOMContentLoaded', function() {
	const accionesEdicion = document.querySelectorAll('[id^="acciones-edicion-"]');
	accionesEdicion.forEach(div => {
		div.style.display = "none";
	});

	const accionesDefault = document.querySelectorAll('[id^="acciones-default-"]');
	accionesDefault.forEach(div => {
		div.style.display = "flex";
	});

	const inputsTiempoEntrega = document.querySelectorAll('[id^="tiempoEntrega-"]');
	inputsTiempoEntrega.forEach(input => {
		input.disabled = true;
	});
});

window.addEventListener('DOMContentLoaded', function() {
	const select3PL = document.getElementById("select3PL");
	const estadoSelect = document.getElementById("selectEstado");

	if (!select3PL.value || select3PL.value.trim() === '') {
		estadoSelect.disabled = true;
	} else {
		estadoSelect.disabled = false;
	}
});


function onSelect3PL(selectElement) {
	const value = selectElement.value.trim();
	const hidden3PL = document.getElementById("hidden3PL");
	const hiddenEstado = document.getElementById("hiddenEstado");
	const estadoSelect = document.getElementById("selectEstado");
	const form = document.getElementById("frm-gi");

	hidden3PL.value = value;
	hiddenEstado.value = "";
	estadoSelect.disabled = !value;
	form.action = `${form.dataset.context}/mkp/GI/gi-initTmpEntrega.action`;
	form.submit();
}

function onSelectEstado(selectElement) {
	const estadoValue = selectElement.value.trim();
	const hiddenEstado = document.getElementById("hiddenEstado");
	const hidden3PL = document.getElementById("hidden3PL");
	const form = document.getElementById("frm-gi");

	hiddenEstado.value = estadoValue;
	form.action = `${form.dataset.context}/mkp/GI/gi-initTmpEntrega.action`;
	form.submit();
}


function cargarArchivoCSV() {
	const archivoInput = document.getElementById("archivoCsv");
	const archivo = archivoInput.files[0];
	const btn = document.getElementById("btnCargarCsv");
	const spinner = document.getElementById("spinnerCarga");
	const form = document.getElementById("frm-gi");

	if (!archivo) {
		mostrarAlerta("Por favor selecciona un archivo CSV.", "danger");
		return;
	}

	btn.disabled = true;
	spinner.classList.remove("d-none");
	form.action = `${form.dataset.context}/mkp/GI/gi-cargarTiempoEntregaDesdeArchivo.action`;
	form.submit();
}

function mostrarAlerta(mensaje, tipo) {
	const alerta = document.getElementById("alertaCargaCsv");
	alerta.textContent = mensaje;
	alerta.className = `alert alert-${tipo} mt-3`;
	alerta.classList.remove("d-none");

	setTimeout(() => {
		alerta.classList.add("d-none");
	}, 4000);
}

document.getElementById('btnSeleccionarCsv').addEventListener('click', function() {
	document.getElementById('archivoCsv').click();
});

function mostrarNombreArchivo(input) {
	const nombreArchivo = input.files.length > 0 ? input.files[0].name : '';
	document.getElementById('nombreArchivoSeleccionado').textContent = nombreArchivo;
	// Habilitar el botón de guardar solo si se ha seleccionado un archivo
	document.getElementById('btnCargarCsv').disabled = !nombreArchivo;
}