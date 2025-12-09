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
	
	<script type="text/javascript" src="${pageContext.request.contextPath}/jsp/app3pl/js/asignar.js"></script>
	<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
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
<%@include file="/jsp/menu.jsp"%>
	
	<s:form name="asignar" id="asignar" action="asignar-asignarGuia" namespace="/Paqueteria" method="post" onsubmit="showLoader();" >
		<!--section id="content" -->
				
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Asignar</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Asignar paquete</div>
		
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('msg_ok') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<s:text name="getFieldErrors().get('msg_ok')" />
				<img src="../img/liv-close-verdeM.png"
					onclick="cerrar('mi_msj_ok');">
			</div>
			</s:if>
			<s:if test="getFieldErrors().get('msg_err') != null">
			<div class="cuadroRojo" id="mi_msj_err">
				<p>Error al asignar paquete | <s:text name="getFieldErrors().get('msg_err')"></s:text></p>
				<img src="../img/liv-close-rojoM.png"
					onclick="cerrar('mi_msj_err');">
			</div>
			</s:if>
			
			<div class="area2">
				<div class="botonGris02">Asignar paquete</div>
				<!--div class="obliga"><span>* Datos obligatorios</span></div-->
				
				
				<div class="resultadoFactura" id="cresumenFacturaEmitida">
					<!--span class="resultadoHeader"></span-->
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Gu&iacute;as pendientes:</li>
						<li class="resultadoValor"><s:text name="strGuiaPen" /></li>
					</ul>
					<ul class="resultadoDetalle">
					<s:hidden name="strGuiaId" ></s:hidden>
					<s:hidden name="str3PL" ></s:hidden>
					<s:hidden name="strUserId" ></s:hidden>
						<li class="resultadoTag">Gu&iacute;a:</li>
						<li class="resultadoValor"><s:text name="strGuiaId" /></li>
					</ul>
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Destino:</li>
						<li class="resultadoValor"><s:text name="strDest" /></li>
					</ul>
				</div>
				<br>	
			</div>
			
			<br/>
			
			<div class="secBotones">
				<button class="botonRosaM" id="benviar" >Asignar</button>
				<button class="botonGris03DescargaM" id="bdescargar" onclick="terminar();">Terminar</button>
			</div>
				
	</div>
	
	
	</s:form>

	
	</script>
</body>
</html>