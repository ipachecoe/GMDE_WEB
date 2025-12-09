<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Tiempos de Entrega</title>
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">

</head>
<body>
<input type="hidden" id="changes" name="changes" />


	<s:form name="frm-gi" id="frm-gi" action="gi-initTmpEntrega"
		namespace="/mkp/GI" method="post"
		data-context="${pageContext.request.contextPath}"
		enctype="multipart/form-data">

		<input type="hidden" name="_3PlIdSelected" id="hidden3PL"
			value="<s:property value='_3PlIdSelected' />" />
		<input type="hidden" name="edoOrige" id="hiddenEstado"
			value="<s:property value='edoOrige' />" />
		<input type="hidden" id="ctx"
			value="${pageContext.request.contextPath}" />

		<div class="card livTableTiempo">
			<div class="card-header livTable-header">Configuración de
				tiempos de entrega de guías inteligentes</div>

			<div class="card-body livTable-body">
				<input type="hidden" id="usuarioId"
					value="<s:property value='session.usuarioId'/>" /> <input
					type="hidden" id="ctx" value="${pageContext.request.contextPath}" />
				<div class="filtros-centrados d-flex justify-content-center gap-5">
					<div class="filtro-box">
						<label for="select3PL" class="form-label"> <span
							class="text-danger">*</span> Paquetería
						</label> <select id="select3PL" class="form-select select-sm"
							onchange="onSelect3PL(this)">
							<option value="">--SELECCIONA--</option>
							<s:iterator value="#session.LST_3PL" var="paqueteria">
								<option value="<s:property value='#paqueteria._3PLID' />"
									<s:if test='#paqueteria._3PLID == _3PlIdSelected'>selected</s:if>>
									<s:property value='#paqueteria._3PLID' /> -
									<s:property value='#paqueteria._3PLNombre' />
								</option>
							</s:iterator>
						</select>
					</div>
					<div class="filtro-box">
						<label for="selectEstado" class="form-label"> <span
							class="text-danger">*</span> Estado origen
						</label> <select id="selectEstado" class="form-select select-sm"
							onchange="onSelectEstado(this)"
							<s:if test="_3PlIdSelected == null || _3PlIdSelected == ''">disabled</s:if>>
							<option value="">--SELECCIONA--</option>
							<s:iterator value="#session.LST_ESTADOS" var="estado">
								<option value="<s:property value='#estado.codigoEstado' />"
									<s:if test='#estado.codigoEstado == edoOrige'>selected</s:if>>
									<s:property value='#estado.estado' />
								</option>
							</s:iterator>
						</select>
					</div>
				</div>
				<!-- Carga masiva desde archivo CSV -->
				<div class="mt-4 border-top pt-5">
					<input type="file" name="archivoCsv" id="archivoCsv"
						value='archivoCsv' accept=".csv" required style="display: none;"
						onchange="mostrarNombreArchivo(this)">
					<button class="btn btn-secondary" type="button"
						id="btnSeleccionarCsv">
						<img
							src="${pageContext.request.contextPath}/mkp/img/iconFolder.png"
							alt="Seleccionar archivo CSV" style="margin-right: 5px;">
						Seleccionar archivo CSV
					</button>
					<span id="nombreArchivoSeleccionado" class="ml-2"></span>
					<button class="btn btn-Liv" type="button" id="btnCargarCsv"
						onclick="cargarArchivoCSV()" disabled>
						<i class="bi bi-floppy"></i> Cargar
					</button>
					<div id="spinnerCarga" class="d-none mt-2">
						<span class="spinner-border spinner-border-sm" role="status"
							aria-hidden="true"></span> <span>Cargando archivo...</span>
					</div>
					<div id="alertaCargaCsv" class="alert mt-3 d-none" role="alert"></div>
				</div>
				<table id="nivServTable" class="table mt-4">
					<thead class="table-dark">
						<tr>
							<th>Nombre Paquetería</th>
							<th>Estado origen</th>
							<th>Estado destino</th>
							<th>Tiempo de entrega (HRS)</th>
							<th>Acciones</th>
						</tr>
					</thead>
					<tbody>
						<s:iterator value="#session.LST_TMPENTG" var="tiempoEntrega"
							status="rowStatus">
							<tr id="row-${rowStatus.index}">
								<td><s:property value="threePlId" /></td>
								<td><s:property value="edoOrigen" /></td>
								<td><s:property value="edoDestino" /></td>
								<td><input type="text" class="form-control input-tiempo"
									id="tiempoEntrega-${rowStatus.index}"
									value="<s:property value='tiempoEntrega'/>" disabled
									data-3pl="<s:property value='threePlId'/>"
									data-origen="<s:property value='edoOrigen'/>"
									data-destino="<s:property value='edoDestino'/>"
									data-original="<s:property value='tiempoEntrega'/>"
									placeholder="Ej: 12.50" /></td>
								<td>
									<div id="acciones-default-${rowStatus.index}"
										class="d-flex gap-2 acciones-default">
										<button type="button" class="btn btn-sm btn-outline-primary"
											onclick="enableEdit(${rowStatus.index})" title="Editar">
											<i class="bi bi-pencil"></i>
										</button>
										<a href="#" onclick="selectDelete(event)"
											data-bs-toggle="modal" data-bs-target="#mdl-confDeleteChange"
											data-3pl="<s:property value='threePlId'/>"
											data-origen="<s:property value='edoOrigen'/>"
											data-destino="<s:property value='edoDestino'/>"
											onclick="confirmDelete(${rowStatus.index})"
											title="Eliminar"> <i class="bi bi-trash text-danger"></i>
										</a>
									</div>
									<div id="acciones-edicion-${rowStatus.index}"
										class="d-none gap-2 acciones-edicion">
										<button type="button"
											class="btn btn-sm btn-success text-white"
											onclick="confirmUpdate(${rowStatus.index})"
											data-bs-toggle="modal" data-bs-target="#mdl-confUpdateChange"
											title="Actualizar">
											<i class="bi bi-check-circle"></i>
										</button>
										<button type="button" class="btn btn-sm btn-danger"
											onclick="cancelEdit(${rowStatus.index})" title="Cancelar">
											<i class="bi bi-x-circle"></i>
										</button>
									</div>
								</td>
							</tr>
						</s:iterator>
						<s:if test="#session.LST_TMPENTG.empty">
							<tr>
								<td colspan="5"><s:property value="fieldErrors.WARN[0]" /></td>
							</tr>
						</s:if>
					</tbody>
				</table>
			</div>
		</div>

		<!-- Modales -->
		<div id="confDeleteChange" style="display: none">
			<h5 class="modal-title">¿Desea eliminar el registro?</h5>
		</div>
		<div id="confUpdateChange" style="display: none">
			<h5 class="modal-title">¿Desea actualizar el tiempo de entrega?</h5>
		</div>
	</s:form>


	<!-- JS -->
	<script type="text/javascript"
		src="${pageContext.request.contextPath}/mkp/gi/js/tiempo-de-entrega.js"></script>
	<script type="text/javascript"
		src="${pageContext.request.contextPath}/mkp/gi/js/confirm-dialog.js"></script>
	<script>
    addModalDialog("confDeleteChange", "Confirmación", "saveDelete");
    addModalDialog("confUpdateChange", "Confirmación", "saveUpdate");
</script>
</body>
</html>