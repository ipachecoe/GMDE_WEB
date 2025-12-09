<%@ taglib prefix="s" uri="/struts-tags" %>
	<!DOCTYPE html>
	<html lang="es">

	<head>
		<meta charset="UTF-8">
		<meta http-equiv="X-UA-Compatible" content="IE=edge">
		<meta http-equiv="Expires" content="never">
		<meta http-equiv="CACHE-CONTROL" content="Private">
		<title>4PL Liverpool</title>
		<!-- Cargamos Jquery desde su directorio CDN -->
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css"
			media="(min-device-width:768px)">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">

		<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">

		<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
		<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
		<script type="text/javascript">
			$(window).load(function () {
				$(".loader").fadeOut("slow");
			});
			function obtenerCentros3PL() {
				$(".loader").fadeIn();
				document.getElementById('form_hub').action = "${pageContext.request.contextPath}/Config/hub-initHub.action?regreso=inicio";
				document.getElementById('form_hub').submit();
			}
		</script>



		<script type="text/javascript">



			function operacion(op) {
				if (op == 'A') {
					$(".loader").fadeIn();
					document.getElementById('form_hub').action = "hub-nuevo_hub.action";
					document.getElementById('form_hub').submit();
					$(".loader").fadeOut("slow");
				}
			}
		</script>

		<style>
			@media screen and (max-device-width: 767px) {
				td:nth-of-type(1):before {
					content: "ID";
				}

				td:nth-of-type(2):before {
					content: "Hub";
				}

				td:nth-of-type(3):before {
					content: "Empresa";
				}

				td:nth-of-type(4):before {
					content: "Centro";
				}

				td:nth-of-type(5):before {
					content: "3PL";
				}


			}
		</style>
	</head>

	<body>
		<div class="loader"></div>

		<%@include file="/jsp/menu.jsp" %>

			<div class="area">

				<!-- titulo desktop -->
				<div class="lt11grisD">
					<ul class="tituloDesktop">
						<li>Configurar
						<li>
						<li>&nbsp;&gt;&nbsp;</li>
						<li class="tituloDesktopRosa">Hub</li>
					</ul>
				</div>

				<div class="botonGris02M">Configuraci&oacute;n de Hub</div>

				<!-- notificaciones -->
				<s:if test="getFieldErrors().get('OK') != null">
					<div class="cuadroVerde" id="mi_msj_ok">
						<p>
							<s:text name="getFieldErrors().get('OK')">
							</s:text>
						</p>
						<img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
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



				<s:form id="form_hub" action="hub-nuevo_hub" namespace="/Config" onsubmit="showLoader();" method="post">

					<div class="area2">
						<div class="botonGris02">Configuraci&oacute;n de Hub</div>
						<div class="obliga">
							<span>* Datos obligatorios</span>
						</div>
						<div class="fondoForm">
							<br />
							<!--<s:if test="#session.SESION_USUARIO.perfilId.equals(\"01\")">
								<br />
								<ul class="renglonForma">
									<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
									<s:select name="empresa" id="empresaID" cssClass="campo"
									headerValue="-- SELECCIONA --" list="#session.SESION_EMPRESAS"
									listKey="empresaId" listValue="empresaNom" headerKey=""
									onchange="obtenerCentros3PL();" />
									<li class="lt13rojo">
										<s:if test="getFieldErrors().get('err_empresa') != null">
											<s:property value="getFieldErrors().get('err_empresa')[0]" />
											<script>document.getElementById('hubID').focus();</script>
										</s:if>
									</li>
								</ul>
							</s:if>-->
							<div id="secTabla" class="capaTablaResp">
								<table id="genericTable" role="table" class="tablaResp">
									<thead role="rowgroup">
										<tr role="row" class="leyendaPagsD">
											<th role="columnheader">ID</th>
											<th role="columnheader">Hub</th>
											<!--<th role="columnheader">Empresa</th>
											<th role="columnheader">Centro</th>
											<th role="columnheader">3PL</th>-->
											<th role="columnheader"></th>
										</tr>
										<tr role="row" class="leyendaPagsD">
											<th role="columnheader">
												<input id="alias_filtro" type="text" class="campoFiltro" maxlength="4"
													onkeyup="FunctionFiltro(1, this.id)" oninput="myMaxLength(this,4);"
													onkeypress="return onlyAlfaNumerics(event);" />
											</th>
											<th role="columnheader">												
											</th>
											<th role="columnheader"></th>
											<!--<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>-->
										</tr>
									</thead>
									<tbody role="rowgroup">
										<s:iterator value="lista_hubs">
											<tr role="row" class="renglonRegistro">
												<td role="cell" class="renglonCelda">
													<s:property value="hubID" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="hubNombre" />
												</td>
												<!--<td role="cell" class="renglonCelda">
													<s:property value="empresaNombre" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="centroNombre" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="_3PLNombre" />
												</td>-->

												<td role="cell" class="renglonCelda">
													<s:a id="hubId" class="lt13rosa" action="hub-hubInitGet.action">
														Editar
														<s:param name="hub.hubID" value="hubID" />
														<s:param name="hub.hubNombre" value="hubNombre" />
													</s:a>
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


					<br>

					<div class="secBotones">

						<s:if test="privAll == true || privCreate == true">
							<button class="botonRosaM" id="benviar" type="button"
								onclick=" operacion('A');">Nuevo</button>
						</s:if>
					</div>
				</s:form>
			</div>



	</body>

	</html>