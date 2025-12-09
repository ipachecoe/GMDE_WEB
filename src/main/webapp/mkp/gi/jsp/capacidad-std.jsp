<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ page import="com.liverpool.fourpl.helpers.json.service.JsonHelper" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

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
	<s:form name="frm-gi" id="frm-gi" action="gi-initCapacidades"
		namespace="/mkp/GII" method="post" onsubmit="showLiverpoolLoader();">
		<s:hidden name="changes" id="hdn-changes"></s:hidden>
		<input type="hidden" name="_3PlIdSelected" id="hidden3PL" value="<s:property value='_3PlIdSelected' />" />
		<input type="hidden" name="capacidadesModificadas" id="capacidadesModificadas" />

		<div class="card livTableTiempo">
			<div class="card-header livTable-header">
				Configuraci&oacute;n de capacidades por pa&iacute;s 
				<span style="float: right; font-size: 13px; font-weight: normal;">
					<s:property value="_3PlIdSelected" /> -
					${sessionScope.PROVEEDOR_NOMBRE}
				</span>
			</div>

			<div class="card-body livTable-body">
				<br>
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
					</thead>
					<tbody>
						<tr>
							<td>Total de capacidad configurada</td>
							<s:iterator value="#session.capacidadPorDia.entrySet()"
								var="entry">
								<td class="renglonCelda centerTxt">
								
								    <s:set var="dia" value="#entry.key" /> 
								    <s:set var="cap" value="#entry.value" />

									<input 
									   type="number"
                                       name="capacidad_<s:property value='#dia'/>"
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
							<s:iterator value="#session.capacidadPorDiaConsumida.entrySet()" var="entry">
								<td class="renglonCelda centerTxt">
								    <s:set var="dia" value="#entry.key" /> 
								    <s:set var="cap" value="#entry.value" />
								    
									<input 
									   type="text" 
									   name="capacidadConsumida_<s:property value='#dia'/>" 
									   id="capacidadConsumida_<s:property value='#dia'/>" 
									   class="campo" readonly style="width: 60px !important; text-align: right; background-color: #f0f0f0;" 
									   value="<s:property value='#cap.capacidad'/>" /> 
									   
							     </td>
							</s:iterator>

						</tr>


						<tr style="background-color: #b2dda2">
							<td><div class="tooltip"></div> Capacidad disponible</td>
							<s:iterator value="#session.capacidadRestantePorDia.entrySet()"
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
			</div>
			<br>
			<div class="d-flex justify-content-end pe-5 mt-2">
				<button class="btn btn-Liv" id="btn-save" type="button"
					onclick="submitCambioDeDia();" disabled>
					<i class="bi bi-floppy"></i> Guardar
				</button>
			</div>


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