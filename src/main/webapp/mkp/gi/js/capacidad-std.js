var capacidadesModificadas = {};

function onSelect3PL(selectElement) {
	const value = selectElement.value.trim();
	const form = document.getElementById("frm-gi");

	document.getElementById("hidden3PL").value = value;
	document.getElementById("hidden3PLSTD").value = "";
	form.action = `${form.dataset.context}/mkp/GI/gi-initCapacidades.action`;
	form.submit();
}


function resetFiltroProveedor() {
	const select = document.getElementById("select3PL");
	const hidden = document.getElementById("hidden3PL");
	const form = document.getElementById("frm-gi");

	select.value = "";
	hidden.value = "";
	form.action = `${form.dataset.context}/mkp/GI/gi-initCapacidades.action`;
	form.submit();
}

function enableSaveButton() {
	const btnGuardar = document.getElementById("btn-guardar-nuevo");
	btnGuardar.disabled = true;
	btnGuardar.classList.remove("livHide");
}

function onProveedorNuevoSeleccionado() {
	const value = document.getElementById("nuevoProveedor").value;
	const btnGuardar = document.getElementById("btn-guardar-nuevo");

	if (value && value.trim() !== "") {
		btnGuardar.disabled = false;
	} else {
		btnGuardar.disabled = true;
	}
}

function saveCapacidadNueva() {
	const proveedor = document.getElementById("nuevoProveedor").value.trim();

	if (!proveedor) {
		alert("Debes seleccionar un proveedor.");
		return;
	}

	// Creamos los 7 registros con fechas del 1 al 7
	const inserts = Array.from({ length: 7 }, (_, i) => ({
		_3PLID: proveedor,
		categoria: "pais",
		categoriaId: "1",
		fecha: String(i + 1),
		capacidad: 0,
		estatus: true
	}));

	const data = { insert: inserts };

	document.getElementById("hdn-changes").value = JSON.stringify(data);
	const form = document.getElementById("frm-gi");
	form.action = `${form.dataset.context}/mkp/GI/gi-insertCapacidad.action`;
	form.submit();
}

function verCapacidadSTD(threePlId) {
	const form = document.getElementById("frm-gi");

	document.getElementById("hidden3PLSTD").value = threePlId;
	document.getElementById("hidden3PL").value = "";
	form.action = `${form.dataset.context}/mkp/GI/gi-initCapacidadSTD.action`;
	form.submit();
}

function onChangeCapacidadValor(capacidad, newValue){
    document.getElementById("btn-save").removeAttribute('disabled');
    capacidad.capacidad = newValue;
    capacidadesModificadas[capacidad.fecha] = capacidad;
}

function submitCambioDeDia() {
	const form = document.getElementById("frm-gi");
    document.getElementById("capacidadesModificadas").value=JSON.stringify(capacidadesModificadas);
    
	form.action = `${form.dataset.context}/mkp/GI/gi-actualizarDiaEspecifico.action`;
	form.submit();
}

function verCapacidadOVR(threePlId) {
	const form = document.getElementById("frm-gi");

	document.getElementById("hidden3PLSTD").value = threePlId;
	document.getElementById("hidden3PL").value = "";
	form.action = `${form.dataset.context}/mkp/GI/gi-initCapacidadOVR.action`;
	form.submit();
}


function onSelectEstado(selectElement) {
	const estado = selectElement.value;
	const hiddenEstado = document.getElementById("hiddenEstado");
	const form = document.getElementById("frm-gi");

	if (!estado) {
		console.warn("⚠️ Estado vacío. Selecciona un estado.");
		return;
	}

	hiddenEstado.value = estado;
	form.action = `${form.dataset.context}/mkp/GI/gi-cargarCapacidadOVR.action`;
	form.submit();
}


function mostrarTodos() {
	const form = document.getElementById("frm-gi");

	// Limpiar el select de estado
	const selectEstado = document.getElementById("selectEstado");
	if (selectEstado) {
		selectEstado.value = "";
	}

	// Limpiar campo hidden del estado si existe
	const hiddenEstado = document.getElementById("hiddenEstado");
	if (hiddenEstado) {
		hiddenEstado.value = "";
	}

	// Establecer acción y enviar formulario
	form.action = `${form.dataset.context}/mkp/GI/gi-cargarAllCapacidadOVR.action`;
	form.submit();
}


function saveCapacidadOverNueva() {
  const proveedor = document.getElementById("hidden3PL")?.value?.trim() || '';
  const estado = document.getElementById("hiddenEstado")?.value?.trim() || '';
  const semana = document.getElementById("hiddenSemana")?.value?.trim() || '';
  const anio = document.getElementById("hiddenAnio")?.value?.trim() || '';

  if (!proveedor || !estado || !semana || !anio) {
    alert("Faltan datos obligatorios para crear la capacidad.");
    return;
  }

  const primerDia = new Date(anio, 0, 1);
  const primerDomingo = new Date(primerDia.setDate(primerDia.getDate() + (semana - 1) * 7));
  const offset = primerDomingo.getDay();
  const domingo = new Date(primerDomingo.setDate(primerDomingo.getDate() - offset));

  const inserts = Array.from({ length: 7 }, (_, i) => {
    const fecha = new Date(domingo);
    fecha.setDate(domingo.getDate() + i);
    return {
      _3PLID: proveedor,
      categoria: "estado",
      categoriaId: estado,
      fecha: fecha.toISOString().split("T")[0],
      capacidad: 0,
      estatus: true,
    };
  });

  const data = { insert: inserts };
  document.getElementById("hdn-changes").value = JSON.stringify(data);

  const form = document.getElementById("frm-gi");
  form.action = `${form.dataset.context}/mkp/GI/gi-insertCapacidadOver.action`;
  form.submit();
};



function cambiarSemana(direccion) {
  const semanaInput = document.getElementById("hiddenSemana");
  const semanaActual = parseInt(semanaInput.value);
  const nuevaSemana = direccion === 'next' ? semanaActual + 1 : semanaActual - 1;
  
  console.log(
	  semanaInput,
	  semanaActual,
	  nuevaSemana
  )

  if (nuevaSemana < 1 || nuevaSemana > 52) {
    alert("La semana debe estar entre 1 y 52.");
    return;
  }

  const hiddenEstado = document.getElementById("hiddenEstado");
  const estado = hiddenEstado.value;

  if (!estado) {
    alert("Selecciona un estado para continuar.");
    return;
  }

  onSelectEstadoSemana({ value: estado }, nuevaSemana);
}

function onSelectEstadoSemana(selectElement, semana) {
  const estado = selectElement.value;
  const hiddenEstado = document.getElementById("hiddenEstado");
  const hiddenSemana = document.getElementById("hiddenSemana");
  const form = document.getElementById("frm-gi");

  hiddenEstado.value = estado;
  hiddenSemana.value = semana;
  
  console.log({
	  hiddenSemana,
	  hiddenEstado,
	  estado,
	  semana
  })

  form.action = `${form.dataset.context}/mkp/GI/gi-cargarCapacidadOVR.action`;
  form.submit();
}


function submitCambioDeDiaOVR() {
    const form = document.getElementById("frm-gi");
    document.getElementById("capacidadesModificadas").value=JSON.stringify(capacidadesModificadas);
    
    form.action = `${form.dataset.context}/mkp/GI/gi-updateCapacidadOver.action`;
    form.submit();
}







