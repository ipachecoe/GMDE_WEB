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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">

<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">

<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/jsp/app3pl/js/html5-qrcode.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/jsp/app3pl/js/escanearqr.js"></script>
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
	<s:form name="scanqrform" id="scanqrform" action="scan-evaluarDatosQR" namespace="/Paqueteria" method="post" onsubmit="showLoader();" >
	
		<div class="area">

			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Gu&iacute;a
					<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Recolectar/Devolver</li>
				</ul>
			</div>
			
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
				<div class="botonGris02">Autorizaci&oacute;n de recolecci&oacute;n y devolici&oacute;n</div>
				
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>
				
				<div class="fondoForm">
					<br />
					<ul class="renglonForma">
						<li class="lt14ngro">Recolecci&oacute;n</li>
						<li class="rformaTexto"><nobr>
							<input type="hidden" name="datosQR" id="_datosQR">
							<input type="radio" name="tipoBusqueda" class="campoRadio" value="recolec" checked/>
						</nobr></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">Devoluci&oacute;n</li>
						<li class="rformaTexto"><nobr>
							<input type="radio" name="tipoBusqueda" class="campoRadio" value="devoluc" />
						</nobr></li>
					</ul>
					<br />
					<div id="apoyo" style="text-align: center;margin-bottom: 20px; width:95%">
						<div id="readerQR" style="display: inline-block; position: relative; padding: 0px; border: 1px solid silver;"></div>
						<script>
							var html5QrcodeScanner = new Html5QrcodeScanner(
								"readerQR", { fps: 10, qrbox: 250 });
							
							html5QrcodeScanner.render(onScanSuccess);
							//
							document.getElementById("_btnSolicitar").click();
						</script>
					
					<br>
				</div>
			</div>
		</div>
	</s:form>
	
	

</body>
</html>