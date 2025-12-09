<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>
<html>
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
<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/BrowserPrint-2.0.0.75.min.js"></script>
<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/printZPL.js"></script>
<script type="text/javascript">
	$(window).load(function() {
		$(".loader").fadeOut("slow");
	});
</script>
<script type="text/javascript">
	function operacion(op) {

		if (op == 'G') {
			$(".loader").fadeIn();
			document.getElementById('form_merma').action = "mermas-insertaMermas.action";
			document.getElementById('form_merma').submit();
			$(".loader").fadeOut("slow");
		}
	}
</script>


</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>

	<s:form name="mermas" id="form_merma" action="mermas-insertaMermas"
		namespace="/Config" method="post" onsubmit="showLoader();">

		<!--section id="content" -->
		<select id="selected_device" onchange=onDeviceSelected(this);
			style="display: none;"></select>
		<div class="area">

			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Configurar
					<li>
					<li>&nbsp;&gt;&nbsp;</li>

					<li class="tituloDesktopRosa">Mermas</li>

				</ul>
			</div>
			<div class="botonGris02M">Generaci&oacute;n de Mermas</div>

			<!-- notificaciones -->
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
			<s:if test="getFieldErrors().get('ok') != null">
				<div class="cuadroVerde" id="mi_msj_ok">
					<p>
						<s:text name="getFieldErrors().get('ok')"></s:text>
					</p>
					<img
						src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
						onclick="cerrar('mi_msj_ok');">
				</div>
			</s:if>
			<s:if test="getFieldErrors().get('warning') != null">
				<div class="cuadroAmarillo" id="mi_msj_war">
					<p>
						<s:text name="getFieldErrors().get('warning')"></s:text>
					</p>
					<img
						src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
						onclick="cerrar('mi_msj_war');">
				</div>
			</s:if>

			<div class="area2">

				<div class="botonGris02">Generaci&oacute;n de Mermas</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>

				<div class="fondoForm">
					<br />


				< 	<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>

						<li class="rformaTexto"><s:select name="mermas.centroEmpresa"
								id="_centroEmpresa" class="campo" list="listEmpresa"
								listKey="empresaId" listValue="empresaNom" headerKey=""
								headerValue="-- SELECCIONAR --" /></li>
								
						
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centro') != null">
								<s:property value="getFieldErrors().get('err_centro')[0]" />
							</s:if></li>
					</ul>
					
						<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Centro de
							env&iacute;o:</li>

						<li class="rformaTexto"><s:select name="mermas.centroEnvia"
								id="_centroEnvi" class="campo" list="listcenter"
								listKey="centroId" listValue="centroNombre" headerKey=""
								headerValue="-- SELECCIONAR --" /></li>

						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centroEnvi') != null">
								<s:property value="getFieldErrors().get('err_centroEnvi')[0]" />
								<script>
									document.getElementById('_centroEnvi').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Centro de
							Destino:</li>
						<li class="rformaTexto"><s:select name="mermas.centroDesc"
								id="_centroDes" class="campo" list="listcenter"
								listKey="centroId" listValue="centroNombre" headerKey=""
								headerValue="-- SELECCIONAR --" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centroDes') != null">
								<s:property value="getFieldErrors().get('err_centroDes')[0]" />
								<script>
									document.getElementById('_centroDes').focus();
								</script>
							</s:if></li>
					</ul>
					
					
					
					

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>a&ntilde;o:</li>
						<li class="rformaTexto"><input type="text" name="mermas.anio" class="campo"
							maxlength="4" id="_anio" 	onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,4);"onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_anio') != null">
								<s:property value="getFieldErrors().get('err_anio')[0]" />
								<script>
									document.getElementById('_anio').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Mes:</li>
						<li class="rformaTexto"><s:select name="mermas.mes"
								id="_mes" class="campo" list="listTiempoMes" listKey="id"
								listValue="value" headerKey="" headerValue="-- SELECCIONAR --" />
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_mes') != null">
								<s:property value="getFieldErrors().get('err_mes')[0]" />
								<script>
									document.getElementById('_mes')
											.focus();
								</script>
							</s:if></li>
					</ul>



					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Fecha
							Recolecci&oacute;n:</li>
						<li class="rformaTexto"><input type="text" name="mermas.fechaRecol" class="campo" placeholder="DDMMYY"
							maxlength="6" id="_fecharecol"			
							onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,16);" />
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_fecharecol') != null">
								<s:property value="getFieldErrors().get('err_fecharecol')[0]" />
								<script>
									document.getElementById('_fecharecol')
											.focus();
								</script>
							</s:if></li>
					</ul>


				
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;3PL:</li>
						<li class="rformaTexto">
						<s:select name="mermas._3PLID"
								id="_3PLID" cssClass="campo" list="list_3pl" listKey="_3PLID"
								listValue="_3PLNombre" headerKey=""
								headerValue="-- SELECCIONAR --" />								
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLID') != null">
								<s:property value="getFieldErrors().get('err_3PLID')[0]" />
								<script>
									document.getElementById('_3PLID').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;Num Gu&iacute;a:</li>
						<li class="rformaTexto"><input type="text"
							name="mermas.guiaID" class="campo"	maxlength="40" id="_numGuia"							
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_numGuia') != null">
								<s:property value="getFieldErrors().get('err_numGuia')[0]" />
								<script>
									document.getElementById('_numGuia').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>SKU:</li>
						<li class="rformaTexto"><input type="text"
							name="mermas.sku" class="campo"
							maxlength="40" id="_skumerma"
							
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_skumerma') != null">
								<s:property value="getFieldErrors().get('err_skumerma')[0]" />
								<script>
									document.getElementById('_skumerma')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Num
							Piezas:</li>
						<li class="rformaTexto"><input type="text"
							name="mermas.cant" class="campo"
							maxlength="5" id="_numCan" 	onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,5);" />
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_numCan') != null">
								<s:property value="getFieldErrors().get('err_numCan')[0]" />
								<script>
									document.getElementById('_numCan').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Descripci&oacute;n:</li>
						<li class="rformaTexto"><input type="text"
							name="mermas.descripcion"
							class="campo" maxlength="40" id="_descripMer"						
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_descripMer') != null">
								<s:property value="getFieldErrors().get('err_descripMer')[0]" />
								<script>
									document.getElementById('_descripMer')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Importe
							Reclamado:</li>
						<li class="rformaTexto"><input type="text"
							name="mermas.impReclam" class="campo"
							maxlength="20" id="_importeRecla"							
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,20);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo">
						<s:if test="getFieldErrors().get('err_importeRecla') != null">
								<s:property value="getFieldErrors().get('err_importeRecla')[0]" />
								<script>
									document.getElementById('_importeRecla').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Importe
							Recuperado:</li>
						<li class="rformaTexto"><input type="text"
							name="mermas.impRecup" class="campo"
							maxlength="40" id="_importeRecup"
							
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_importeRecup') != null">
								<s:property value="getFieldErrors().get('err_importeRecup')[0]" />
								<script>
									document.getElementById('_importeRecup').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Fecha de
							Pago:</li>
						<li class="rformaTexto"><input type="text"
							name="mermas.fechaPago" class="campo" 	maxlength="6" id="_fechaPago"	placeholder="DDMMYY"		 		
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,6);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_fechaPago') != null">
								<s:property value="getFieldErrors().get('err_fechaPago')[0]" />
								<script>
									document.getElementById('_fechaPago').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Referencia
							Bancaria:</li>
						<li class="rformaTexto"><input type="text"	name="mermas.referenciaBanco" class="campo"
							maxlength="40" id="_referenciBanco"							
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_referenciBanco') != null">
								<s:property value="getFieldErrors().get('err_referenciBanco')[0]" />
								<script>
									document.getElementById('_referenciBanco').focus();
								</script>
							</s:if></li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo de
							Incidencia:</li>
						<li class="rformaTexto"><s:select name="mermas.tipoIncidente"
								id="_tipoIncidente" class="campo" list="listTipoIncidencia"
								listKey="id" listValue="value" headerKey=""
								headerValue="-- SELECCIONAR --" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_tipoIncidente') != null">
								<s:property value="getFieldErrors().get('err_tipoIncidente')[0]" />
								<script>
									document.getElementById('_tipoIncidente')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Comentarios:</li>
						<li class="rformaTexto"><input type="text"
							name="mermas.comentarios" class="campo"
							maxlength="100" id="_comentarios"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,100);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_comentarios') != null">
								<s:property value="getFieldErrors().get('err_comentarios')[0]" />
								<script>
									document.getElementById('_comentarios').focus();
								</script>
							</s:if></li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Estatus:</li>
						<li class="rformaTexto"><s:select name="mermas.estatus"
								id="_mermasEstatus" class="campo" list="listEstatusMerma"
								listKey="id" listValue="value" headerKey=""
								headerValue="-- SELECCIONAR --" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_mermasEstatus') != null">
								<s:property value="getFieldErrors().get('err_mermasEstatus')[0]" />
								<script>
									document.getElementById('_mermasEstatus')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<br />
				</div>
				<br />
			</div>

			<br>

			
			<div class="secBotones">			
			
			<s:if test="privAll == true">
			<button class="botonRosaM" id="benviar" type="button" onclick="operacion('G');">Guardar</button>
			
			</s:if> <s:elseif test="privCreate == true">	
				<button class="botonRosaM" id="benviar" type="button" onclick="operacion('G');">Guardar</button>
			</s:elseif><s:elseif test="privDelete == true">
			
			</s:elseif> <s:elseif test="privReed == true">
							<button class="botonRosaM" id="benviar" type="button" onclick="operacion('G');">Guardar</button>
			
			</s:elseif><s:elseif test="privUpdate == true">
			</s:elseif>		
			
			
				</div>
			
			
			
			
		</div>
	</s:form>

</body>
</html>