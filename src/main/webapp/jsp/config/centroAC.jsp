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
	</script>
	<script type="text/javascript">
		
		function operacion(op) {
			if(op == 'D') {			
				$(".loader").fadeIn();
				document.getElementById('form_centrosAc').action="center-centrosAcDelet.action";
				document.getElementById('form_centrosAc').submit();
				$(".loader").fadeOut("slow");
			}
			
			if(op == 'U') {
				$(".loader").fadeIn();
				document.getElementById('form_centrosAc').action="center-centrosAcUpdate.action";
				document.getElementById('form_centrosAc').submit();
				$(".loader").fadeOut("slow");
			}
		
			if(op == 'R') {
				$(".loader").fadeIn();
				document.getElementById('form_centrosAc').action="center-regrescenteInit.action";
				document.getElementById('form_centrosAc').submit();
				$(".loader").fadeOut("slow");
			}

			if(op == 'M') {
				$(".loader").fadeIn();
				document.getElementById('form_centrosAc').action="center-centroInitGet.action?mostrarMapa=true";
				document.getElementById('form_centrosAc').submit();
				$(".loader").fadeOut("slow");
			}

			if(op == 'G') {
				$(".loader").fadeIn();
				document.getElementById('form_centrosAc').action="center-centrosAcUpdateGeocerca.action?mostrarMapa=true";
				document.getElementById('form_centrosAc').submit();
				$(".loader").fadeOut("slow");
			}

			if(op == 'A') {
				$(".loader").fadeIn();
				document.getElementById('form_centrosAc').action="center-centrosAcUpdateGeocerca.action?mostrarMapa=true&auto=true";
				document.getElementById('form_centrosAc').submit();
				$(".loader").fadeOut("slow");
			}

			if(op == 'O') {
				$(".loader").fadeIn();
				document.getElementById('form_centrosAc').action="center-centroInitGet.action?mostrarMapa=false";
				document.getElementById('form_centrosAc').submit();
				$(".loader").fadeOut("slow");
			}
		}
	</script>
	
</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>

	<!--section id="content" -->
		 			
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Configurar<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Centro</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Configuraci&oacute;n de Centro</div>
		
			<!-- notificaciones -->
			
			<s:if test="getFieldErrors().get('OK') != null">
				<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
				</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
			    </div>
			</s:if>
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err"> 
				<p><s:text name="getFieldErrors().get('errors')"></s:text></p>
				 <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>
			
			
  		<s:form id="form_centrosAc" action="center-centrosAcRegistro" namespace="/Config" onsubmit="showLoader();" method="post">  	
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Centro</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
				
						
				<div class="fondoForm">
		    		<br>
		    		
		    		<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>ID:</li>
						<s:if test="bt_mostrar == true">
							<li class="rformaTexto">					
								<input	id="_centroId" type="text" name="center.centroId" value="${center.centroId}" 
							 class="campo" maxlength="12" readonly="readonly"
								onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" 
								oninput="myMaxLength(this,12);" /> 							
							</li>						
						</s:if>
						<s:else>
						<li class="rformaTexto">	
						<input	id="_centroId" type="text" name="center.centroId" value="${center.centroId}" 
						 class="campo" maxlength="12" 
							onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" 
							oninput="myMaxLength(this,12);" /> 							
						</li>
						</s:else>
						
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroId') != null">
							<s:property value="getFieldErrors().get('err_centroId')[0]"/>
							<script>
									document.getElementById('_centroId').focus();
							</script>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
						<li class="rformaTexto">
													
							<s:select name="center.centroEmpresa" id="_centroEmpresa" class="campo" list="listEmpresa" 
										listKey="empresaId" listValue="empresaNom" headerKey="" headerValue="-- SELECCIONAR --"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroEmpresa') != null">
							<s:property value="getFieldErrors().get('err_centroEmpresa')[0]"/>
							<script>document.getElementById('_centroEmpresa').focus();
							</script>
							</s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo:</li>
						<li class="rformaTexto">
							<s:select name="center.centroTipo" id="_listTipo" class="campo" list="listTipo" 
										listKey="id" listValue="value" headerKey="" headerValue="-- SELECCIONAR --"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroTipo') != null">
							<s:property value="getFieldErrors().get('err_centroTipo')[0]"/>
							<script>document.getElementById('_centroTipo').focus();</script></s:if>
						</li>
						
						
						
						
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Nombre:</li>
						<li class="rformaTexto">
							<input type="text" id ="_centroNombre" name="center.centroNombre" value="${center.centroNombre}" 
							class="campo" maxlength="40" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
							
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroNombre') != null">
							<s:property value="getFieldErrors().get('err_centroNombre')[0]"/>
							<script>document.getElementById('_centroNombre').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Contacto:</li>
						<li class="rformaTexto">
							<input type="text"  id="_centroContacto"name="center.centroContacto"  value="${center.centroContacto}" 
							class="campo" maxlength="40" 
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroContacto') != null">
							<s:property value="getFieldErrors().get('err_centroContacto')[0]"/>
							<script>document.getElementById('_centroContacto').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Correo:</li>
						<li class="rformaTexto">
							<input type="text"  id="_centroCorreo"name="center.centroCorreo" value="${center.centroCorreo}" 
							 class="campo" maxlength="40" onkeyup="this.value = this.value.toUpperCase();" 
							 oninput="myMaxLength(this,40);" onblur="validarPatron(this, 'E');"/>
						</li>	
						
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroCorreo') != null">
							<s:property	value="getFieldErrors().get('err_centroCorreo')[0]"/>
							<script>document.getElementById('_centroCorreo').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Tel&eacute;fono:</li>
						<li class="rformaTexto">
							<input type="text"  id="_centroTelefono"name="center.centroTelefono" value="${center.centroTelefono}"
							class="campo" maxlength="15" onkeypress="return onlyNumbers(event);" 
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroTelefono') != null">
							<s:property value="getFieldErrors().get('err_centroTelefono')[0]"/>
							<script>document.getElementById('_centroTelefono').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Calle:</li>
						<li class="rformaTexto">
							<input type="text"  id ="_centroCalle"name="center.centroCalle"  value="${center.centroCalle}" 
							class="campo" maxlength="40" 
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroCalle') != null">
							<s:property value="getFieldErrors().get('err_centroCalle')[0]"/>
							<script>document.getElementById('_centroCalle').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>N&uacute;meroInt:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroNumInt" name="center.centroNumInt"  value="${center.centroNumInt}"
							class="campo" maxlength="20" 
							onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,20);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroNumInt') != null">
							<s:property value="getFieldErrors().get('err_centroNumInt')[0]"/>
							<script>document.getElementById('_centroNumInt').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>N&uacute;meroExt:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroNumExt" name="center.centroNumExt"  value="${center.centroNumExt}"
							class="campo" maxlength="20" 
							onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,20);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroNumExt') != null">
							<s:property value="getFieldErrors().get('err_centroNumExt')[0]"/>
							<script>document.getElementById('_centroNumExt').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>Entre Calles:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroEntreCalles" name="center.centroEntreCalles" value="${center.centroEntreCalles}"
							class="campo" maxlength="20" 
							onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,20);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroEntreCalles') != null">
							<s:property value="getFieldErrors().get('err_centroEntreCalles')[0]"/>
							<script>document.getElementById('_centroEntreCalles').focus();</script></s:if>
						</li>
					</ul>
					
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Asentamiento:</li>
						<li class="rformaTexto">
							<input type="text"  id="_centroAsentamiento" name="center.centroAsentamiento" value="${center.centroAsentamiento}"
							class="campo" maxlength="40"
							 onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" 
							 oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroAsentamiento') != null">
							<s:property value="getFieldErrors().get('err_centroAsentamiento')[0]"/>
							<script>document.getElementById('_centroAsentamiento').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>CP:</li>
						<li class="rformaTexto">
							<input type="text" id ="_centroCP"name="center.centroCP" value="${center.centroCP}"
							class="campo" maxlength="5" 
							onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,5);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroCP') != null">
							<s:property value="getFieldErrors().get('err_centroCP')[0]"/>
							<script>document.getElementById('_centroCP').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Municipio:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroMunicipio" name="center.centroMunicipio" value="${center.centroMunicipio}"
							 class="campo" maxlength="40"
							 onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" 
							 oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroMunicipio') != null">
							<s:property value="getFieldErrors().get('err_centroMunicipio')[0]"/>
							<script>document.getElementById('_centroMunicipio').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Ciudad:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroCiudad" name="center.centroCiudad"  value="${center.centroCiudad}"
							class="campo" maxlength="40" 
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" 
							oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroCiudad') != null">
							<s:property value="getFieldErrors().get('err_centroCiudad')[0]"/>
							<script>document.getElementById('_centroCiudad').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Estado:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroEstado" name="center.centroEstado"  value="${center.centroEstado}"
							class="campo" maxlength="40" 
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" 
							oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroEstado') != null"><s:property 
							value="getFieldErrors().get('err_centroEstado')[0]"/>
							<script>document.getElementById('_centroEstado').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Pa&iacute;s:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroPais" name="center.centroPais" value="${center.centroPais}"
							  class="campo" maxlength="40"
							 onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" 
							 oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroPais') != null">
							<s:property value="getFieldErrors().get('err_centroPais')[0]"/>
							<script>document.getElementById('_centroPais').focus();</script></s:if>
						</li>
					</ul>
					<!-- 2019 Fod CCambio -->
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo Etiqueta:</li>
						<li class="rformaTexto">
							<s:select name="center.centroTipoEtiqueta" id="_centroTipoEtiqueta" class="campo" list="listTipoEtiqueta" 
										listKey="id" listValue="value" headerKey="" headerValue="-- SELECCIONAR --"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroTipoEtiqueta') != null">
							<s:property value="getFieldErrors().get('err_centroTipoEtiqueta')[0]"/>
							<script>document.getElementById('_centroTipoEtiqueta').focus();</script></s:if>
						</li>	
					</ul>
					
		    		<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Elecci&oacute;n de Proveedor:</li>
						<li class="rformaTexto">
							<s:select name="center.centroTipo3PL" id="_centroEleccion3PL" class="campo" list="listEleccion3PL" 
										listKey="id" listValue="value" headerKey="0" headerValue="-- SELECCIONAR --"/>
							<s:hidden name="center.centroLatitud"/>
							<s:hidden name="center.centroLongitud"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroEleccion3PL') != null">
							<s:property value="getFieldErrors().get('err_centroEleccion3PL')[0]"/>
							<script>document.getElementById('_centroEleccion3PL').focus();</script></s:if>
						</li>	
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Capacidad:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroCapacidad" name="center.centroCapacidad" value="${center.centroCapacidad}"
							  class="campo" maxlength="10" oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroCapacidad') != null">
							<s:property value="getFieldErrors().get('err_centroCapacidad')[0]"/>
							<script>document.getElementById('_centroCapacidad').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro">Centro (Lat, Lng):</li>
						<li class="rformaTexto">
							${center.centroLatitud}, ${center.centroLongitud}
						</li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro">Geocerca (Lat, Lng):</li>
						<li class="rformaTexto">
							${center.centroGeoLat}, ${center.centroGeoLng}
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Radio Geocerca:</li>
						<li class="rformaTexto">
							<input type="text" id="_centroRadio" name="center.centroRadio" value="${center.centroRadio}"
							  class="campo" maxlength="20" oninput="myMaxLength(this,20);" onblur="validarPatron(this, 'F');"/> (metros)
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centroRadio') != null">
							<s:property value="getFieldErrors().get('err_centroRadio')[0]"/>
							<script>document.getElementById('_centroRadio').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Zona:</li>
						<li class="rformaTexto">
													
							<s:select name="center.zonaID" id="_zonaid" class="campo" list="listZona" 
										listKey="zonaID" listValue="nombre" headerKey="0" headerValue="-- SELECCIONAR --"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_zona') != null">
							<s:property value="getFieldErrors().get('err_zona')[0]"/>
							<script>document.getElementById('_zonaid').focus();
							</script>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Tipo de Servicio GI:</li>
                        <li class="rformaTexto">
                            <s:select name="center.giTipo" id="_centroGITipo" class="campo" list="listGITipos" 
                                        listKey="get('id')" listValue="get('descripcion')" headerKey="" headerValue="-- SELECCIONAR --"/>
                        </li>
                    </ul>
                    
                    <ul class="renglonForma">
                        <li class="lt14ngro">Proveedores restringidos para GI: </li>
                        <li class="rformaTexto">
                            ${center._3plRestringidosCenter}
                        </li>
                    </ul>
					
		    		<br>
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
						var latitud = ${center.centroLatitud};
						var longitud = ${center.centroLongitud};
						var geoLat = ${center.centroGeoLat};
						var geoLng = ${center.centroGeoLng};
						var map;
						var marketLiv;
						var liverpoolStore = {lat: latitud, lng: longitud};
						var circulo = {lat: geoLat, lng: geoLng};
						function initMap() {
							map = new google.maps.Map(document.getElementById('map'), {
								center: {lat: latitud, lng: longitud},
								zoom: 12,
							});
							
							marketLiv = new google.maps.Marker({
								position: liverpoolStore,
								map:map,
								icon: {
									url: "http://maps.google.com/mapfiles/ms/icons/pink-dot.png"
								},
								draggable: false,
								animation: google.maps.Animation.DROP
							});
	
							var sunCircle = {
								strokeColor : "#F5A9F2",
								strokeOpacity : 1,
								strokeWeight : 2,
								fillColor : "#F5A9F2",
								fillOpacity : 0.35,
								map : map,
								center : circulo,
								radius : ${center.centroRadio} // in meters
							};
							cityCircle = new google.maps.Circle(sunCircle);
							//cityCircle.bindTo('center', circulo, 'position');
	
							var drawingManager = new google.maps.drawing.DrawingManager({
								drawingControlOptions:{
									drawingModes:['circle']
								}
							});
							drawingManager.setMap(map);
	
							google.maps.event.addListener(drawingManager, 'overlaycomplete', function(event){
								if(event.type == 'circle'){
									//borra los circulos anteriores
									cityCircle.setMap(null);
									
									cityCircle = new google.maps.Circle(event.overlay);
									var center = cityCircle.getCenter();
									var radius = cityCircle.getRadius();
									
									document.getElementById("hdnLat").value = center.lat();
									document.getElementById("hdnLng").value = center.lng();
									document.getElementById("hdnRadius").value = radius;
									document.getElementById("divRadio").innerHTML = "<li class='lt14ngro'>Radio: " + radius + " metros</li>";
								}
							})
							
						};
						
						function toggleBounce(){
							if(marketLiv.getAnimation() !== null){
								marketLiv.setAnimation(null);
							}else{
								marketLiv.setAnimation(google.maps.Animation.BOUNCE);
							}
						}
					</script>
					<script src="https://maps.googleapis.com/maps/api/js?key=<%=session.getAttribute("SESION_KEY_GOOGLE")%>&libraries=drawing&callback=initMap" async defer></script>
					<!--<script src="https://maps.googleapis.com/maps/api/js?libraries=drawing&callback=initMap" async defer></script>-->
				</s:if>
				</div>
				<br><br>
			</div>
			
			<br>
			<div class="secBotones">
				<s:if test="bt_mostrar == true">
					<s:if test="mostrarMapa == true">
						<s:if test="privAll == true || privUpdate == true">
							<button  class="botonRosaM" id="bt_UpdateAut" type="button" onclick="operacion('A');">Geocerca Autom&aacute;tica</button>
							<button  class="botonRosaM" id="bt_UpdateMap" type="button" onclick="operacion('G');">Actualizar Geocerca</button>
						</s:if>
						<button class="botonGris03DescargaM" id="bOcultar"  type="button" onClick="operacion('O');">Ocultar Mapa</button>
					</s:if>
					<s:else>
						<button  class="botonRosaM" id="bt_Map" type="button" onclick="operacion('M');">Ver Mapa</button>
					</s:else>
					<s:if test="privAll == true || privUpdate == true">
						<button  class="botonRosaM" id="bt_Update" type="button" onclick="operacion('U');">Actualizar</button>
					</s:if>
					<s:if test="privAll == true || privDelete == true">
						<button class="botonGris03DescargaM" id="bEliminar"  type="button" onClick="operacion('D');">Eliminar</button>
					</s:if>
				</s:if>
				<s:else>
					<s:if test="privAll == true || privCreate == true">
						<button  class="botonRosaM" id="bt_Guardar" onclick="centrosAcRegistro();">Guardar</button>	
					</s:if>
				</s:else>
			</div>
			
			<br><br><br>
			
		</s:form>
	</div>
</body>
</html>
