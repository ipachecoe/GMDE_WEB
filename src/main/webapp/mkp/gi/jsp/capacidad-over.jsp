<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ page import="com.liverpool.fourpl.helpers.json.service.JsonHelper" %>

<!DOCTYPE html>
<html lang="es">
<head>
<style>
@media screen and (max-device-width: 767px) {
	td:nth-of-type(1):before {
		content: "Domingo";
	}
	td:nth-of-type(2):before {
		content: "Lunes";
	}
	td:nth-of-type(3):before {
		content: "Martes";
	}
	td:nth-of-type(4):before {
		content: "Mi&eacute;rcoles";
	}
	td:nth-of-type(5):before {
		content: "Jueves";
	}
	td:nth-of-type(6):before {
		content: "Viernes";
	}
	td:nth-of-type(7):before {
		content: "S&aacute;bado";
	}
}
</style>
</head>
<body>
	<s:form name="frm-gi" id="frm-gi" action="gi-initCapacidadesOVR"
		namespace="/mkp/GII" method="post" onsubmit="showLiverpoolLoader();"
		data-context="${pageContext.request.contextPath}">
		<s:hidden name="changes" id="hdn-changes"></s:hidden>

		<input type="hidden" name="capacidadesModificadas" id="capacidadesModificadas" />
		<input type="hidden" name="edoOrige" id="hiddenEstado"
			value="<s:property value='edoOrige' />" />
		<input type="hidden" id="hiddenAnio"
			value="<s:property value='anio' />" />
		<input type="hidden" id="hidden3PL"
			value="<s:property value='#session.GI_COSTVOL_3PLSELECTED' />" />
		<input type="hidden" id="hiddenSemana" name="semanaSelected"
			value="<s:property value='semana' />" />



		<input type="hidden" id="hiddenProveedorActual"
			value="<s:property value='_3PlIdSelected' />" />

		<div class="card livTableTiempo">
			<div class="card-header livTable-header">
				Configuraci&oacute;n de capacidades por estado <span
					style="float: right; font-size: 13px; font-weight: normal;">
					<s:property value="_3PlIdSelected" /> -
					${sessionScope.PROVEEDOR_NOMBRE}
				</span>
			</div>

			<div class="card-body livTable-body">
				<div class="filtros-centrados d-flex justify-content-center gap-5">
					<div class="filtro-box">
						<div class="label-select-container">

							<label for="selectEstado" class="form-label mb-3"> <span
								class="text-danger">*</span> Estado origen:
							</label> <select id="selectEstado" class="form-select select-sm"
								onchange="onSelectEstado(this)">
								<option value="">--SELECCIONA--</option>
								<s:iterator value="#session.LST_ESTADOS" var="estado">
									<option value="<s:property value='#estado.codigoEstado' />"
										<s:if test='#estado.codigoEstado == edoOrige'>selected</s:if>>
										<s:property value="#estado.codigoEstado" /> -
										<s:property value="#estado.estado" />
									</option>
								</s:iterator>
							</select>

							<button class="btn btn-Liv" type="button"
								onclick="mostrarTodos()">Todos los estados</button>

							<s:if
								test="#session.capacidadOvr == null && (edoOrige != null && edoOrige.trim().length() > 0) &&
                                (#session.SEMANA_ACTUAL != null && semana >= #session.SEMANA_ACTUAL)">
								<button class="btn btn-Liv" type="button"
									onclick="saveCapacidadOverNueva()">Crear capacidad</button>
							</s:if>
						</div>
						<br>
						<s:if test="edoOrige != null && edoOrige.trim().length() > 0">
							<div
								class="d-flex justify-content-center align-items-center gap-2 mb-2">
								<!-- Botón semana anterior -->
								<button class="btn btn-outline-dark" type="button"
									onclick="cambiarSemana('prev')">
									<i class="bi bi-arrow-left-circle"></i>
								</button>

								<!-- Texto de semana actual -->
								<span class="fw-bold">Semana <s:property value="semana" /></span>

								<!-- Botón semana siguiente -->
								<button class="btn btn-outline-dark" type="button"
									onclick="cambiarSemana('next')">
									<i class="bi bi-arrow-right-circle"></i>
								</button>
							</div>


						</s:if>

					</div>
				</div>
				<br>
				<s:if
					test="#session.capacidadOvr != null &&
        (edoOrige != null && edoOrige.trim().length() > 0)">
					<table class="table">
						<thead role="rowgroup">
							<tr role="row" class="leyendaPagsD"
								style="background-color: #E10098">
								<td>&nbsp;</td>
								<th style="color: white;" role="columnheader">Domingo</th>
								<th style="color: white;" role="columnheader">Lunes</th>
								<th style="color: white;" role="columnheader">Martes</th>
								<th style="color: white;" role="columnheader">Mi&eacute;rcoles</th>
								<th style="color: white;" role="columnheader">Jueves</th>
								<th style="color: white;" role="columnheader">Viernes</th>
								<th style="color: white;" role="columnheader">S&aacute;bado</th>
							</tr>
							<!-- Fila con fechas debajo de los días -->
							<tr>
								<td>&nbsp;</td>
								<s:iterator value="#session.capacidadOvr.entrySet()" var="entry">
									<th style="font-size: 15px;"><s:property
											value="#entry.value.fecha" /></th>
								</s:iterator>
							</tr>
						</thead>
						<tbody>
							<tr>
								<td>Total de capacidad configurada</td>
								<s:iterator value="#session.capacidadOvr.entrySet()" var="entry">
									<td class="renglonCelda centerTxt">
									   <s:set var="dia" value="#entry.key" /> 
									   <s:set var="cap" value="#entry.value" />
									   <input type="number"
									       name="capacidad_<s:property value='#dia'/>"
									       id="capacidad_<s:property value='#dia'/>"
									       id="capacidad_<s:property value='#dia'/>" 
									       class="campo"
									       style="width: 60px !important; text-align: right"
									       value="<s:property value='#cap.capacidad'/>"
									       oninput="this.value = this.value.replace(/[^0-9]/g, '')"
									       onchange='onChangeCapacidadValor(${JsonHelper.toJson(cap)}, this.value)' /> 
								    </td>
								</s:iterator>
							</tr>
							<tr>
								<td><div class="tooltip"></div> Capacidad consumida</td>
								<s:iterator
									value="#session.capacidadPorDiaConsumidaOvr.entrySet()"
									var="entry">
									<td class="renglonCelda centerTxt"><s:set var="dia"
											value="#entry.key" /> <s:set var="cap" value="#entry.value" />

										<input type="text"
										name="capacidadConsumida_<s:property value='#dia'/>"
										id="capacidadConsumida_<s:property value='#dia'/>"
										class="campo" readonly
										style="width: 60px !important; text-align: right; background-color: #f0f0f0;"
										value="<s:property value='#cap.capacidad'/>" /> 
										</td>
								</s:iterator>

							</tr>
							<tr style="background-color: #b2dda2">
								<td><div class="tooltip"></div> Capacidad disponible</td>
								<s:iterator
									value="#session.capacidadPorDiaRestanteOvr.entrySet()"
									var="entry">
									<td class="renglonCelda centerTxt"><s:set var="dia"
											value="#entry.key" /> <s:set var="capacidadRestante"
											value="#entry.value" /> <input type="text"
										name="capacidadDisponible_<s:property value='#dia'/>"
										id="capacidadDisponible_<s:property value='#dia'/>"
										class="campo" readonly
										style="width: 60px !important; text-align: right; background-color: #f0f0f0;"
										value="<s:property value='#capacidadRestante'/>" /></td>
								</s:iterator>
							</tr>
						</tbody>
					</table>
				</s:if>
				<s:if test="#session.capacidadOvrTodos.size() > 0">
					<s:iterator value="#session.capacidadOvrTodos.entrySet()"
						var="estadoEntry">
						<s:if test="#estadoEntry.value.size() > 0">
							<!-- Título del estado -->
							<h3 style="color: #E10098; margin-top: 1em;">
								<s:property value="#estadoEntry.key" />
							</h3>

							<!-- Tabla de capacidades por estado -->
							<table class="table">
								<thead role="rowgroup">
									<tr role="row" class="leyendaPagsD"
										style="background-color: #E10098">
										<td>&nbsp;</td>
										<th style="color: white;" role="columnheader">Domingo</th>
										<th style="color: white;" role="columnheader">Lunes</th>
										<th style="color: white;" role="columnheader">Martes</th>
										<th style="color: white;" role="columnheader">Miércoles</th>
										<th style="color: white;" role="columnheader">Jueves</th>
										<th style="color: white;" role="columnheader">Viernes</th>
										<th style="color: white;" role="columnheader">Sábado</th>
									</tr>
									<!-- Fila con fechas debajo de los días -->
									<tr>
										<td>&nbsp;</td>
										<s:iterator value="#estadoEntry.value.entrySet()" var="entry">
											<th style="font-size: 15px;"><s:property
													value="#entry.value.total.fecha" /></th>
										</s:iterator>
									</tr>
								</thead>
								<tbody>
									<!-- Total de capacidad configurada -->
									<tr>
										<td>Total de capacidad configurada</td>
										<s:iterator value="#estadoEntry.value.entrySet()" var="entry">
											<s:set var="dia" value="#entry.key" />
											<s:set var="triple" value="#entry.value" />
											<td class="renglonCelda centerTxt"><input type="number"
												name="capacidad_<s:property value='#dia'/>"
												id="capacidad_<s:property value='#dia'/>" class="campo"
												style="width: 60px !important; text-align: right"
												value="<s:property value='#triple.total.capacidad'/>"
												readonly /> <input type="hidden"
												name="capacidadId_<s:property value='#dia'/>"
												value="<s:property value='#triple.total.capacidadId'/>" />
											</td>
										</s:iterator>
									</tr>

									<!-- Capacidad consumida -->
									<tr>
										<td>Capacidad consumida</td>
										<s:iterator value="#estadoEntry.value.entrySet()" var="entry">
											<s:set var="dia" value="#entry.key" />
											<s:set var="triple" value="#entry.value" />
											<td class="renglonCelda centerTxt"><input type="text"
												name="capacidadConsumida_<s:property value='#dia'/>"
												id="capacidadConsumida_<s:property value='#dia'/>"
												class="campo" readonly
												style="width: 60px !important; text-align: right; background-color: #f0f0f0;"
												value="<s:property value='#triple.consumida.capacidad'/>" />
												<input type="hidden"
												name="capacidadIdConsumida_<s:property value='#dia'/>"
												value="<s:property value='#triple.consumida.capacidadId'/>" />
											</td>
										</s:iterator>
									</tr>

									<!-- Capacidad disponible -->
									<tr style="background-color: #b2dda2">
										<td>Capacidad disponible</td>
										<s:iterator value="#estadoEntry.value.entrySet()" var="entry">
											<s:set var="dia" value="#entry.key" />
											<s:set var="triple" value="#entry.value" />
											<td class="renglonCelda centerTxt"><input type="text"
												name="capacidadDisponible_<s:property value='#dia'/>"
												id="capacidadDisponible_<s:property value='#dia'/>"
												class="campo" readonly
												style="width: 60px !important; text-align: right; background-color: #f0f0f0;"
												value="<s:property value='#triple.restante'/>" /></td>
										</s:iterator>
									</tr>
								</tbody>
							</table>
						</s:if>
					</s:iterator>
				</s:if>
			</div>
			<br>
			<s:if
				test="#session.capacidadOvr != null &&
        (edoOrige != null && edoOrige.trim().length() > 0) &&
        (#session.SEMANA_ACTUAL != null && semana >= #session.SEMANA_ACTUAL)">
				<div class="d-flex justify-content-end pe-5 mt-2">
					<button class="btn btn-Liv" id="btn-save" type="button"
						onclick="submitCambioDeDiaOVR();" disabled>
						<i class="bi bi-floppy"></i> Guardar
					</button>
				</div>
			</s:if>



			<br>
		</div>


		<!-- Modal -->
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
							guardar los cambios</h5>
					</div>
					<div class="modal-footer livModal-buttons">
						<button type="button" class="btn btn-Liv2" data-bs-dismiss="modal">Cancelar</button>
						<button type="button" class="btn btn-Liv" onclick="saveChanges();">S&iacute;</button>
					</div>
				</div>
			</div>
		</div>
	</s:form>
	<script type="text/javascript"
		src="${pageContext.request.contextPath}/mkp/gi/js/capacidad-std.js"></script>
</body>
</html>