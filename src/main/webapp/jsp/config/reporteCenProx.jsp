<%@ taglib prefix="s" uri="/struts-tags" %>
	<!DOCTYPE html>
	<html lang="es">

	<head>
		<meta charset="UTF-8">
		<meta http-equiv="X-UA-Compatible" content="IE=edge">
		<meta http-equiv="Expires" content="never">
		<meta http-equiv="CACHE-CONTROL" content="Private">
		<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
		
		<title>4PL Liverpool</title>
		<!-- Cargamos Jquery desde su directorio CDN -->
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/jquery-ui.min.css">

		<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
		<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
		<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-ui.min.js"></script>
		
		<script type="text/javascript">
			$(window).load(function () {
				$(".loader").fadeOut("slow");
			});
			function obtenerRedConHubAsignados(){
				$(".loader").fadeIn();
				document.getElementById('form_red').action = "${pageContext.request.contextPath}/Indicadores/report-buscarTarifaByCenProx.action";
				document.getElementById('form_red').submit();
			}
		</script>

		<style>
			@media screen and (max-device-width: 767px) {
				td:nth-of-type(1):before {
					content: "CP Destino";
				}
		
				td:nth-of-type(2):before {
					content: "3PL";
				}
		
				td:nth-of-type(3):before {
					content: "Prioridad";
				}
		
				td:nth-of-type(4):before {
					content: "Tarifa";
				}
		
				td:nth-of-type(5):before {
					content: "Editar";
				}
			}
		</style>

	</head>

	<body>
		<div class="loader"></div>
		<%@include file="/jsp/menu.jsp" %>
		
			<!--section id="content" -->

			<div class="area">

				<!-- titulo desktop -->
				<div class="lt11grisD">
					<ul class="tituloDesktop">
						<li>Configurar</li>
						<li>&nbsp;&gt;&nbsp;</li>
						<li class="tituloDesktopRosa">Reporte CenProx</li>
					</ul>
				</div>

				<div class="botonGris02M">Configuracion de CP</div>

				<!-- notificaciones -->
				<s:if test="getFieldErrors().get('OK') != null">
					<div class="cuadroVerde" id="mi_msj_ok">
						<p>
							<s:text name="getFieldErrors().get('OK')"> </s:text>
						</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
							onclick="cerrar('mi_msj_ok');">
					</div>
				</s:if>

				<s:if test="getFieldErrors().get('errors') != null">
					<div class="cuadroRojo" id="mi_msj_err">
						<p>
							<s:text name="getFieldErrors().get('errors')"></s:text>
						</p>
						<img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
							onclick="cerrar('mi_msj_err');">
					</div>
				</s:if>
				<s:if test="getFieldErrors().get('warning') != null">
					<div class="cuadroAmarillo" id="mi_msj_war">
						<p>
							<s:text name="getFieldErrors().get('warning')"></s:text>
						</p>
						<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
							onclick="cerrar('mi_msj_war');">
					</div>
				</s:if>

				<s:form id="form_red" action="report-buscarTarifaByCenProx" namespace="/Indicadores" onsubmit="showLoader();" method="post" enctype="multipart/form-data">
					<div class="area2">
						<div class="botonGris02">Configuracion de CP</div>
						
						<div class="filterDateHeader">
							<s:select name="hubSelected" id="hubSelected" cssClass="campo" list="#session.SESION_HUB_ASIGNADOS" listKey="HubID" listValue="HubNombre" headerKey="" headerValue="-- SELECCIONAR --" onchange="obtenerRedConHubAsignados();" />
						</div>

						<div class="fondoForm">
							<br><br>
							<div id="secTabla" class="capaTablaResp">
								<table role="table" id="genericTable" class="tablaResp">
									<thead role="rowgroup">
										<tr role="row" class="leyendaPagsD">
											<th role="columnheader">Tipo de Red</th>
											<th role="columnheader">Tienda</th>
											<th role="columnheader">CP</th>
											<th role="columnheader">Loc. Entrega</th>
											<th role="columnheader">Microzona</th>
											<th role="columnheader">CenProx</th>
											<th role="columnheader">3PL</th>
										</tr>
										<tr role="row" class="leyendaPagsD">
											<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
										</tr>
									</thead>
									<tbody role="rowgroup">
										<s:iterator value="#session.SESION_TARIFA_CON_HUB">
											<tr role="row" class="renglonRegistro">
												<td role="cell" class="renglonCelda">
													<s:property value="tipoRed" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="centroNombre" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="cpIdDes" /> - <s:property value="cpAsent" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="locEntrega" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="microzona" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="hubNombre" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="_3PLId" /> - <s:property value="plNombre" />
												</td>
											</tr>
										</s:iterator>
									</tbody>
								</table>
							</div>
							<br>
							<br>

						</div>
						<br>
					</div>
			</s:form>
			<s:form id="form_descargarRepCenProx" action="report-descargarRepCenProx" namespace="/Indicadores" method="post">
				<br>
				<div class="secBotones">
					<button class="botonRosaM" id="btnBuscar" type="submit">Descargar</button>
				</div>
				<br>
			</s:form>
			</div>
	</body>

	</html>