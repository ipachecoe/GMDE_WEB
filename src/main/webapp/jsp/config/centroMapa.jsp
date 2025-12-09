<%@ taglib prefix="s" uri="/struts-tags"%>

<!DOCTYPE html>
<html lang="es">
<head>
<title>4PL Liverpool</title>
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
	$(document).ready(function() {
		$('#forma').on('keyup keypress', function(e) {
			var keyCode = e.keyCode || e.which;
			if (keyCode === 13) {
				e.preventDefault();
				return false;
			}
		});
	});
	
	function operacion(op)
	{
		if(op == 'R')
		{			
			$(".loader").fadeIn()
			document.getElementById('form_centrosAc').action="center-initCentros.action?mostrarMapa=false";
			document.getElementById('form_centrosAc').submit();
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
content: "Nombre";
}
td:nth-of-type(3):before {
content: "Contacto";
}
td:nth-of-type(4):before {
content: "Correo";
}
}
</style>
</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>

	<div class="area">

		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Centros
				<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Geocercas</li>
			</ul>
		</div>

			<div class="botonGris02M">Mapa de Geocercas</div>

			<!-- notificaciones -->
					<s:if test="getFieldErrors().get('OK') != null">
				<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
				</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
			    </div>
			</s:if>
				
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err"> 
				<p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>		
				
	<s:form id="form_centrosAc" action="center-initCentros" namespace="/Config" onsubmit="showLoader();"  method="post">
			<div class="area2">
				<div class="botonGris02">Mapa de Geocercas</div>
				<div class="fondoForm">
					<br> <br>
					<!-- *** Seccion para mostrar el mapa de la geocerca *** -->
					<s:if test="mostrarMapa == true">
						<div class="secBotones" id="divH" style="width: 95%">
							<input type="hidden" id="hdnLat" name="newLat" value="${newLat}"/>
							<input type="hidden" id="hdnLng" name="newLng" value="${newLng}"/>
							<input type="hidden" id="hdnRadius" name="newRadius" value="${newRadius}"/>
							<div id="divRadio" style="width: 30%"></div>
						</div>
						<br>
						<div id="map" style="height: 600px; width: 95%"></div>
						
						<script>
							var latitud = 22.7711166;
							var longitud = -102.5820923;
							var map;
							function initMap() {
								map = new google.maps.Map(document.getElementById('map'), {
									center: {lat: latitud, lng: longitud},
									zoom: 6,
								});
								
								<c:forEach items="${attr.listcenter}" var="dataCenter" varStatus="loop">
									var marketLiv = new google.maps.Marker({
										position : {
											lat : ${dataCenter.centroLatitud},
											lng : ${dataCenter.centroLongitud}
										},
										map : map,
										icon: {
											url: "http://maps.google.com/mapfiles/ms/icons/pink-dot.png"
										},
										label: {
											text: "${dataCenter.centroNombre}"
										}
									});
									var circulo = {lat: ${dataCenter.centroLatitud}, lng: ${dataCenter.centroLongitud}};
									var sunCircle = {
										strokeColor : "#F5A9F2",
										strokeOpacity : 1,
										strokeWeight : 2,
										fillColor : "#F5A9F2",
										fillOpacity : 0.35,
										map : map,
										center : circulo,
										radius : ${dataCenter.centroRadio} // in meters
									};
									cityCircle = new google.maps.Circle(sunCircle);
								</c:forEach>
							};
							
						</script>
						<script src="https://maps.googleapis.com/maps/api/js?key=<%=session.getAttribute("SESION_KEY_GOOGLE")%>&libraries=drawing&callback=initMap" async defer></script>
						<!--<script src="https://maps.googleapis.com/maps/api/js?libraries=drawing&callback=initMap" async defer></script>-->
					</s:if>
					<br> <br>
				</div>
				<br>
			</div>

			<br>

			<div class="secBotones">
				<button class="botonGris03RegresaM" id="bt_regresar" type="button" onclick="operacion('R');">Regresar</button>
			</div>
			
		</s:form>
	</div>

</body>
</html>



