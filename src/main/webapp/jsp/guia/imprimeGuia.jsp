<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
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

<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/BrowserPrint-2.0.0.75.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/printZPL.js"></script>

<script type="text/javascript">
	function imprimirSimple(){
		document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-imprimirSimple.action";
		document.getElementById('guia').submit();
	}
</script>
</head>
<body>
	<%@include file="/jsp/menu.jsp" %>

	<s:form name="guia" id="guia" action="guia-imprimirSimple" namespace="/Guia" method="post" >
		<div class="area">

			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Gu&iacute;as
					<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Impresi&oacute;n</li>
				</ul>
			</div>

			<div class="botonGris02M">Impresi&oacute;n de Gu&iacute;as</div>

			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err"> <p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>
			<s:if test="getFieldErrors().get('ok') != null">
				<div class="cuadroVerde" id="mi_msj_ok"> <p><s:text name="getFieldErrors().get('ok')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');"></div>
			</s:if>
			<s:if test="getFieldErrors().get('warning') != null">
				<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('warning')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>

			<div class="area2">
				<div class="botonGris02">Impresi&oacute;n de Gu&iacute;as</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>

				<div class="fondoForm">
					<br />

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>&nbsp;</li>
						<li class="rformaTexto">
							<input type="text" id="_variable"
							name="variable" class="campo" maxlength="30"
							oninput="myMaxLength(this,30);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_variable') != null">
								<s:property value="getFieldErrors().get('err_variable')[0]" />
								<script>
									document.getElementById('_variable').focus();
								</script>
							</s:if>
						</li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="lp" checked/>
								LP
							</nobr></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="guia" />
								Gu&iacute;a
							</nobr></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="referencia" /> 
								Referencia
							</nobr></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="remision" /> 
								Remisi&oacute;n
							</nobr></li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="idunico" /> 
								ID Unic&oacute;&nbsp;&nbsp;
							</nobr></li>
					</ul>
					
					<br />
				</div>
				<br/>
			</div>

			<br />

			<div class="secBotones">
				<s:if test="privAll==true || privRead==true">
					<button class="botonRosaM" id="benviar" onclick="imprimirSimple();">Imprimir</button>
				</s:if>
			</div>
			<s:if test="#attr.SESION_GUIAPRINT!=null && !#attr.SESION_GUIAPRINT.etiqueta.equals(\"\")">
				<input type="hidden" value="${attr.SESION_GUIAPRINT.etiqueta}" id="hdnEtiqueta"/>
				<iframe id="frmImpresion" style="display:none;"></iframe>
				<s:if test="boce==true">
					<select id="selected_device" onchange=onDeviceSelected(this); style="display:none;"></select>
					<script>
						//imprimeComplejo();
							applicationType = "text/plain"   						
						    var etiqueta = document.getElementById('hdnEtiqueta').value;
							transformaB64toPDF2(etiqueta, 'frmImpresion',applicationType );						
					</script>
				</s:if>
				<s:else>
					<script>
						var applicationType = "application/pdf";
					</script>
					<s:if test="ups==true">
						<script>
							applicationType = "image/gif";
						</script>
					</s:if>
					<script>
						var etiqueta = document.getElementById('hdnEtiqueta').value;
						transformaB64toPDF(etiqueta, 'frmImpresion', applicationType); 
					</script>
				</s:else>
			</s:if>
		</div>
	</s:form>
	
</body>
</html>