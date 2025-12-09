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
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">		
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
	
	<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
  
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/jsp/app3pl/js/devuelve.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>	
	<script type="text/javascript">
		$(window).load(function() {
		    $(".loader").fadeOut("slow");
		});
		document.addEventListener("contextmenu", function(e){
		    e.preventDefault();
		}, false);
	</script>

</head>
<body>
	<div class="loader"></div>
<%@include file="/jsp/menuSinLogout.jsp"%>

	 <s:form id="formRetornar" action="retornar-authRetorno"
		namespace="/Paqueteria" method="post" onsubmit="showLoader();">
	 	<!--section id="content" -->
				
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Devoluci&oacute;n</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Devoluci&oacute;n de Paqueter&iacute;a</div>
		
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('msg_ok') != null">
				<div class="cuadroVerde" id="mi_msj_ok">
					<p>
						<s:text name="getFieldErrors().get('msg_ok')"></s:text>
					</p>
					<img
						src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
						onclick="cerrar('mi_msj_ok');">
				</div>
			</s:if>
			<s:if test="getFieldErrors().get('msg_err') != null">
				<div class="cuadroRojo" id="mi_msj_err">
					<p>
						<s:text name="getFieldErrors().get('msg_err')"></s:text>
					</p>
					<img
						src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
						onclick="cerrar('mi_msj_err');">
				</div>
			</s:if>
			<s:if test="getFieldErrors().get('msg_war') != null">
				<div class="cuadroAmarillo" id="mi_msj_war">
					<p>
						<s:text name="getFieldErrors().get('msg_war')"></s:text>
					</p>
					<img
						src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
						onclick="cerrar('mi_msj_war');">
				</div>
			</s:if>
			
			<div class="area2">
				<div class="botonGris02">Devoluci&oacute;n de Paqueter&iacute;a</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
				
				<div class="resultadoFactura" id="cresumenFacturaEmitida">
					<!--span class="resultadoHeader"></span-->
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Gu&iacute;as Recibidas:</li>
						<li class="resultadoValor"><s:text name="guiasSelected" /></li>
						<s:hidden name="guiasSelected" />
						<s:hidden name="totGuias" />
						<s:hidden id="_guiasSelected" name="listaRetornarReutil" />
						<s:hidden id="_guiasSelected" name="listaRetornarNReutil" />
					</ul>
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Gu&iacute;as Pendientes del d&iacute;a:</li>
						<li class="resultadoValor"><s:text name="guiasPenDia" /></li>
					</ul>
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Gu&iacute;as Pendientes de d&iacute;as anteriores:</li>
						<li class="resultadoValor"><s:text name="guiasPenDiaAntes" /></li>
					</ul>
				</div>
				
				<div class="fondoForm">
		    		<br/>
		    		
		    		<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Usuario:</li>
						<li class="rformaTexto">
							<input type="text" name="usuario.usuarioId" id="_userId" class="campo" maxlength="20" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,20);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('_userId') != null"><s:property value="getFieldErrors().get('_userId')[0]"/><script>document.getElementById('_userId').focus();</script></s:if>
						</li>
					</ul>
		    		<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Constrase&ntilde;a:</li>
						<li class="rformaTexto">
							<input type="password" name="usuario.usuarioPassword"  id="_passId" class="campo" maxlength="10" onkeyup="alfaNumsMobile(event);" oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('_passId') != null"><s:property value="getFieldErrors().get('_passId')[0]"/></s:if>
						</li>
					</ul>
					<br/>
					
				</div>
				<br>
						
			</div>
			
			<br/>
			
			<div class="secBotones">
				<button class="botonGris03RegresaM" id="bBack" type="button" onclick="regresarDev();">Regresar</button>
				<button class="botonRosaM" id="benviar" >Autorizar</button>
			</div>
				
	</div>
	 </s:form>
	<script type="text/javascript">
	$(document).ready(function () {
	    $('body').bind('cut copy paste', function (e) {
	        e.preventDefault();
	    });	   
	});
	</script>
</body>
</html>