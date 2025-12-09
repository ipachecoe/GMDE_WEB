<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Capacidades</title>
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">

</head>
<body>
	<s:form name="frm-gi" id="frm-gi" action="gi-initCapacidades"
		namespace="/mkp/GI" method="post"
		data-context="${pageContext.request.contextPath}">

		<s:hidden name="changes" id="hdn-changes" />
		<input type="hidden" name="_3PLID" id="hidden3PL"
			value="<s:property value='_3PlIdSelected' />" />

		<input type="hidden" name="threePlStdId" id="hidden3PLSTD" />


		<div class="card livTableTiempo">
			<div class="card-header livTable-header">Configuraci&oacute;n
				de capacidades</div>
			<div class="card-body livTable-body">

				<!-- Combo de proveedores -->
				<div class="filtros-centrados d-flex justify-content-center gap-5">
					<div class="filtro-box">
						<div class="label-select-container">
							<label for="select3PL" class="form-label paqueteria-label">
								<span class="text-danger">*</span> Paqueter&iacute;a
							</label> <select id="select3PL" name="_3PlIdSelected"
								class="form-select select-sm" onchange="onSelect3PL(this)">
								<option value="">--SELECCIONA--</option>
								<s:iterator value="#session.LST_3PL" var="paqueteria">
									<option value="<s:property value='#paqueteria._3PLID' />"
										<s:if test="#paqueteria._3PLID == _3PlIdSelected">selected</s:if>>
										<s:property value="#paqueteria._3PLID" /> -
										<s:property value="#paqueteria._3PLNombre" />
									</option>
								</s:iterator>
							</select>
							<button class="btn btn-Liv" id="btn-reset-proveedor"
								type="button" onclick="resetFiltroProveedor()">
								<i class="bi bi-person-lines-fill"></i> TODOS
							</button>
						</div>
					</div>
				</div>

				<!-- Tabla de capacidades -->
				<table class="table">
					<thead>
						<tr>
							<th scope="col">Proveedor</th>
							<th scope="col">Capacidad Estandar Pa&iacute;s</th>
							<th scope="col">Capacidad Estado</th>
						</tr>
					</thead>
					<tbody>
						<s:iterator value="#session.LST_CAPAC" var="capacidad"
							status="rowStatus">
							<tr>
								<td style="text-align: left;"><s:property
										value="#capacidad._3PLID" /> - <s:iterator
										value="#session.LST_3PL" var="prov">
										<s:if test="#prov._3PLID == #capacidad._3PLID">
											<s:property value="#prov._3PLNombre" />
										</s:if>
									</s:iterator></td>

								<td><i class="bi bi-calendar3 text-primary"
									style="cursor: pointer"
									onclick="verCapacidadSTD('<s:property value='#capacidad._3PLID'/>')"
									title="Capacidad Estandar Pais"></i></td>

								<td><i class="bi bi-calendar3 text-success"
									style="cursor: pointer"
									onclick="verCapacidadOVR('<s:property value='#capacidad._3PLID'/>')"
									title="Capacidad Estado"></i></td>

							</tr>

						</s:iterator>

						<!-- Fila para nuevo registro -->
						<tr class="collapse thNuevoRegistro" id="fila-nueva-capacidad">
							<td><select id="nuevoProveedor" class="form-select w-auto"
								onchange="onProveedorNuevoSeleccionado()">
									<option value="">-- Selecciona proveedor --</option>
									<s:iterator value="#session.LST_3PL" var="prov">
										<option value="<s:property value='#prov._3PLID' />">
											<s:property value="#prov._3PLID" /> -
											<s:property value="#prov._3PLNombre" />
										</option>
									</s:iterator>
							</select></td>
							<td class="text-center"><i
								class="bi bi-calendar3 text-primary"></i></td>
							<td class="text-center"><i
								class="bi bi-calendar3 text-success"></i></td>
						</tr>
					</tbody>
				</table>


			</div>
			<div class="livTable-bodyBtnsCap mb-2">
				<div class="gi-nivserv-acciones-white-space"></div>
				<button class="btn btn-Liv" id="btn-guardar-nuevo" type="button"
					data-bs-toggle="modal" data-bs-target="#mdl-confSaveChange">
					<i class="bi bi-floppy"></i> Guardar
				</button>

				<button class="btn btn-Liv2" id="btn-new"
					onclick="enableSaveButton();" type="button"
					data-bs-toggle="collapse" data-bs-target=".thNuevoRegistro"
					aria-expanded="false" aria-controls="thNuevoRegistro">
					<i class="bi bi-plus-lg" id="btn-new-icon"></i> Nueva
					paquer&iacute;a
				</button>
			</div>
		</div>

		<!-- Modal Confirmación Guardado -->
		<div class="modal fade" id="mdl-confSaveChange"
			data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1"
			aria-labelledby="mdl-confSaveChangeLabel" aria-hidden="true">
			<div class="modal-dialog modal-dialog-centered">
				<div class="modal-content">
					<div class="modal-header">
						<button type="button" class="btn-close" data-bs-dismiss="modal"
							aria-label="Close"></button>
					</div>
					<div class="modal-body">
						<h5 class="modal-title" id="staticBackdropLabel">Desea
							agregar este proveedor?</h5>
					</div>
					<div class="modal-footer livModal-buttons">
						<button type="button" class="btn btn-Liv2" data-bs-dismiss="modal">Cancelar</button>
						<button type="button" class="btn btn-Liv"
							onclick="saveCapacidadNueva();">S&iacute;</button>
					</div>
				</div>
			</div>
		</div>
	</s:form>

	<script type="text/javascript"
		src="${pageContext.request.contextPath}/mkp/gi/js/capacidad-std.js"></script>
</body>
</html>