<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>
<html lang="es">
<head>

<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta http-equiv="Expires" content="never">
<meta http-equiv="CACHE-CONTROL" content="Private">
<title>4PL Liverpool</title>
<!-- Cargamos Jquery desde su directorio CDN -->
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/styles.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/basicos.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/movil.css"
	media="(max-device-width:767px)">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/desktop.css"
	media="(min-device-width:768px)">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/fonts.css">

<meta name="viewport"
	content="width=device-width, initial-scale=1.0,user-scalable=no">

<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/util.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>    

<script type="text/javascript">
	$(window).load(function() {
		$(".loader").fadeOut("slow");
	});
</script>

<script type="text/javascript">
	function operacion(op) {
		if (op == 'D') {
			$(".loader").fadeIn();
			document.getElementById('form_3pl').action = "3pl-delet_3pl.action";
			document.getElementById('form_3pl').submit();
			$(".loader").fadeOut("slow");
		}

		if (op == 'U') {
			$(".loader").fadeIn();
			document.getElementById('form_3pl').action = "3pl-update_3pl.action";
			document.getElementById('form_3pl').submit();
			$(".loader").fadeOut("slow");
		}

		if (op == 'R') {
			
			$(".loader").fadeIn();
			document.getElementById('form_3pl').action = "3pl-regresa_3pl.action";
			document.getElementById('form_3pl').submit();
			$(".loader").fadeOut("slow");
		}

	}
</script>
</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>


	<!--section id="content"-->

	<div class="area">

		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Configurar
				<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">3PL</li>
			</ul>
		</div>

		<div class="botonGris02M">Configuraci&oacute;n de 3PL</div>

		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p>
					<s:text name="getFieldErrors().get('OK')">
					</s:text>
				</p>
				<img
					src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
					onclick="cerrar('mi_msj_ok');">
			</div>
		</s:if>

		<s:if test="getFieldErrors().get('errors') != null">
			<div class="cuadroRojo" id="mi_msj_err">
				<p>
					<s:text name="getFieldErrors().get('errors')"></s:text>
				</p>
				<img
					src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
					onclick="cerrar('mi_msj_err');">
			</div>
		</s:if>



		<s:form id="form_3pl" action="3pl-add_3pl" namespace="/Config"
			method="post" onsubmit="showLoader();">

			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de 3PL</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>




				<div class="fondoForm">
					<br />

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>ID:</li>
						<s:if test="bt_mostrar == true">

							<li class="rformaTexto"><input id="_3PLID" type="text"
								name="_3pl._3PLID" value="${_3pl._3PLID}" class="campo"
								maxlength="3" readonly="readonly"
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
								oninput="myMaxLength(this,3);"
								onkeypress="return onlyAlfaNumerics(event);" /></li>

						</s:if>
						<s:else>

							<li class="rformaTexto"><input id="_3PLID" type="text"
								name="_3pl._3PLID" value="${_3pl._3PLID}" class="campo"
								maxlength="3"
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
								oninput="myMaxLength(this,3);"
								onkeypress="return onlyAlfaNumerics(event);" /></li>

						</s:else>


						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLID') != null">
								<s:property value="getFieldErrors().get('err_3PLID')[0]" />
								<script>
									document.getElementById('__3PLID').focus();
								</script>
							</s:if></li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Nombre:</li>
						<li class="rformaTexto"><input id="_3PLNombre" type="text"
							name="_3pl._3PLNombre" value="${_3pl._3PLNombre}" class="campo"
							maxlength="40"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLNombre') != null">
								<s:property value="getFieldErrors().get('err_3PLNombre')[0]" />
								<script>
									document.getElementById('_3PLNombre')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Alias:</li>
						<li class="rformaTexto"><input id="_3PLAlias" type="text"
							name="_3pl._3PLAlias" value="${_3pl._3PLAlias}" class="campo"
							maxlength="4"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,4);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLAlias') != null">
								<s:property value="getFieldErrors().get('err_3PLAlias')[0]" />
								<script>
									document.getElementById('_3PLAlias')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>RFC:</li>
						<li class="rformaTexto"><input id="_3PLRFC" type="text"
							name="_3pl._3PLRFC" value="${_3pl._3PLRFC}" class="campo"
							maxlength="13"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,13);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLRFC') != null">
								<s:property value="getFieldErrors().get('err_3PLRFC')[0]" />
								<script>
									document.getElementById('_3PLRFC').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Contacto:</li>
						<li class="rformaTexto"><input id="_3PLContacto" type="text"
							name="_3pl._3PLContacto" value="${_3pl._3PLContacto}"
							class="campo" maxlength="40"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLContacto') != null">
								<s:property value="getFieldErrors().get('err_3PLContacto')[0]" />
								<script>
									document.getElementById('_3PLContacto')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Correo:</li>
						<li class="rformaTexto"><input id="_3PLCorreo" type="text"
							name="_3pl._3PLCorreo" value="${_3pl._3PLCorreo}" class="campo"
							maxlength="40" onkeyup="this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onblur="validarPatron(this, 'E');" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLCorreo') != null">
								<s:property value="getFieldErrors().get('err_3PLCorreo')[0]" />
								<script>
									document.getElementById('_3PLCorreo')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Tel&eacute;fono:</li>
						<li class="rformaTexto"><input id="_3PLTelefono" type="text"
							name="_3pl._3PLTelefono" value="${_3pl._3PLTelefono}"
							class="campo" maxlength="15"
							onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);" />
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLTelefono') != null">
								<s:property value="getFieldErrors().get('err_3PLTelefono')[0]" />
								<script>
									document.getElementById('_3PLTelefono')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo:</li>
						<li class="rformaTexto"><s:select name="_3pl._3PLTipo"
								id="_3PLTipo" class="campo" list="listTipo" listKey="id"
								listValue="value" headerKey="" headerValue="-- SELECCIONAR --" />

						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLTipo') != null">
								<s:property value="getFieldErrors().get('err_3PLTipo')[0]" />
								<script>
									document.getElementById('_3PLTipo').focus();
								</script>
							</s:if></li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Uso:</li>
						<li class="rformaTexto"><nobr>
							<s:if test="uso == 'E' ">
								<input id="_3plInfra" type="radio" name="_3pl._3plInfra"
										value="E" class="campoRadio" checked="checked" /> Externo
								</nobr> <nobr>
									<input type="radio" name="_3pl._3plInfra" value="I"
										class="campoRadio" /> Interno
								
							</s:if>
							<s:elseif test="uso == 'I'">
								<input id="_3plInfra" type="radio" name="_3pl._3plInfra"
										value="E" class="campoRadio" /> Externo
								</nobr> <nobr>
									<input type="radio" name="_3pl._3plInfra" value="I"
										class="campoRadio" checked="checked"/> Interno
							</s:elseif>
							<s:else>
								<input id="_3plInfra" type="radio" name="_3pl._3plInfra"
										value="E" class="campoRadio" /> Externo
								</nobr> <nobr>
									<input type="radio" name="_3pl._3plInfra" value="I"
										class="campoRadio"/> Interno
							</s:else>
							</nobr>
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3plInfra') != null">
								<s:property value="getFieldErrors().get('err_3plInfra')[0]" />
								<script>
									document.getElementById('_3plInfra').focus();
								</script>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
						<li class="rformaTexto">
							<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
								list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
								headerKey="" onchange="obtenerCentros3PL();"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_empresa') != null">
								<s:property value="getFieldErrors().get('err_empresa')[0]" />
								<script>document.getElementById('empresaID').focus();</script>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Costo no entregadas:</li>
						<li class="rformaTexto">
							<input id="_3PLCostoNE" type="text" name="_3pl._3PLCostoNE" value="${_3pl._3PLCostoNE}"
								class="campo" maxlength="15" onkeypress="return onlyNumbers(event);" 
								onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_3PLCostoNE') != null">
								<s:property value="getFieldErrors().get('err_3PLCostoNE')[0]" />
								<script>
									document.getElementById('_3PLCostoNE').focus();
								</script>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>V&aacute;lido App Mobile:</li>
						<li class="rformaTexto"><nobr>
							<s:if test="_3pl._3PLMuestra.equals(\"1\")">
								<input id="_3PLMuestra" type="radio" name="_3pl._3PLMuestra"
										value="1" class="campoRadio" checked="checked" /> Si se muestra
								</nobr> <nobr>
									<input type="radio" name="_3pl._3PLMuestra" value="0"
										class="campoRadio" /> No se muestra
								
							</s:if>
							<s:elseif test="_3pl._3PLMuestra.equals(\"0\")">
								<input id="_3PLMuestra" type="radio" name="_3pl._3PLMuestra"
										value="1" class="campoRadio" /> Si se muestra
								</nobr> <nobr>
									<input type="radio" name="_3pl._3PLMuestra" value="0"
										class="campoRadio" checked="checked"/> No se muestra
							</s:elseif>
							<s:else>
								<input id="_3PLMuestra" type="radio" name="_3pl._3PLMuestra"
										value="1" class="campoRadio" /> Si se muestra
								</nobr> <nobr>
									<input type="radio" name="_3pl._3PLMuestra" value="0"
										class="campoRadio"/> No se muestra
							</s:else>
							</nobr>
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLMuestra') != null">
								<s:property value="getFieldErrors().get('err_3PLMuestra')[0]" />
								<script>
									document.getElementById('_3PLMuestra').focus();
								</script>
							</s:if>
						</li>
					</ul>
					
					<br />
				</div>
				<br>
			</div>

			<br />

			<div class="secBotones">

				<s:if test="privAll == true">

					<s:if test="bt_mostrar == true">
						<button class="botonRosaM" id="bt_Update" type="button"
							onclick="operacion('U');">Actualizar</button>
						<button class="botonGris03DescargaM" id="bEliminar" type="button"
							onClick="operacion('D');">Eliminar</button>
					</s:if>
					<s:else>
						<button class="botonRosaM" id="bt_Guardar" onclick="add_3pl();">Guardar</button>
					</s:else>

				</s:if>
				<s:elseif test="privCreate == true">
					<s:if test="bt_mostrar == true">
						
						</s:if><s:else>
					<button class="botonRosaM" id="bt_Guardar" onclick="add_3pl();">Guardar</button>
					</s:else>

				</s:elseif>
				<s:elseif test="privDelete == true">
					<button class="botonGris03DescargaM" id="bEliminar" type="button"
						onClick="operacion('D');">Eliminar</button>

				</s:elseif>
				<s:elseif test="privReed == true">
				</s:elseif>
				<s:elseif test="privUpdate == true">
					<button class="botonRosaM" id="bt_Update" type="button"
						onclick="operacion('U');">Actualizar</button>
				</s:elseif>

			</div>
		</s:form>
	</div>



</body>
</html>