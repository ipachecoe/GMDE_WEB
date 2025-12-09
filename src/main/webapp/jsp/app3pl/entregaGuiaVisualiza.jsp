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
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
	<script type="text/javascript">
	$(window).load(function() {
	    $(".loader").fadeOut("slow");
	});
	function regresarEntOk(vista){
		document.getElementById('formEntrega').action = 'entregar-'+vista+'.action';
		document.getElementById('formEntrega').submit();
	}
	function terminarGuia(){
		document.getElementById('formEntrega').action = 'entregar-terminarGuia.action';
		document.getElementById('formEntrega').submit();
	}
	document.addEventListener("contextmenu", function(e){
	    e.preventDefault();
	}, false);
	</script>
</head>
<body>
	<div class="loader"></div>
<%@include file="/jsp/menuSinLogout.jsp"%>

 	<s:form id="formEntrega" action="entregar-entregarGuia" namespace="/Paqueteria"  method="post" onsubmit="showLoader();">
 	<!--section id="content" -->
				
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Entrega</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Entrega de Paqueter&iacute;a</div>
		
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('msg_ok') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p><s:text name="getFieldErrors().get('msg_ok')"></s:text></p>
				<img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
					onclick="cerrar('mi_msj_ok');">
			</div>
			</s:if>
			<s:if test="getFieldErrors().get('msg_err') != null">
			<div class="cuadroRojo" id="mi_msj_err">
				<p><s:text name="getFieldErrors().get('msg_err')"></s:text></p>
				<img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
					onclick="cerrar('mi_msj_err');">
			</div>			
			</s:if>
			<s:if test="getFieldErrors().get('msg_war') != null">
			<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('msg_war')"></s:text></p>
			<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>
			
			<div class="area2">
				<div class="botonGris02">Entrega de Paqueter&iacute;a</div>
				<!--div class="obliga"><span>* Datos obligatorios</span></div-->
				
				
				<div class="resultadoFactura" id="cresumenFacturaEmitida">
					<%-- <s:bean name="com.liverpool.fourpl.beans.EntregaGuia" var="entregaGuia" />					
					<s:hidden name="entregaGuia.guiaEstatus.centroID"/>
					<s:hidden name="entregaGuia.guiaEstatus.centroEmpresa"  />
					<s:hidden name="entregaGuia.guiaEstatus.guiaID" />
					<s:hidden name="entregaGuia.guiaEstatus._3PLID" />
					<s:hidden name="entregaGuia.guiaEstatus.guiaEstatusIDUsuario4PL" />
					<s:hidden name="entregaGuia.guiaEstatus.guiaEstatusIDUsuario3PL" /> --%>					
														
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Gu&iacute;a:</li>
						<li class="resultadoValor"><s:text name="entregaGuia.guiaEstatus.guiaID" /></li>
					</ul>
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Domicilio:</li>
						<li class="resultadoValor"><s:text name="entregaGuia.strDestino" /></li>
					</ul>
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Cliente:</li>
						<li class="resultadoValor"><s:text name="entregaGuia.strCliente" /></li>
					</ul>
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Referencia:</li>
						<li class="resultadoValor"><s:text name="entregaGuia.strRef" /></li>
					</ul>
				</div>
				<br>	
			</div>
			
			<br/>
			
			<div class="secBotones">
				<button class="botonGris03RegresaM" id="cancelar" type="button" onclick="regresarEntOk('backInit');">Regresar</button>
				<s:if test="entregaGuia.guiaEstatus.guiaEstatus == 'ENRUTA'">
					<button class="botonRosaM" id="benviar" >Entregar</button>
					<button type="button" class="botonGris03DescargaM" id="bdescargar" onclick="terminarGuia();">No Entregada</button>
				</s:if>
				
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