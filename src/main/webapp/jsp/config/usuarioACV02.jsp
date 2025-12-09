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
		$(document).ready(function() {
			$('#forma').on('keyup keypress', function(e) {
				var keyCode = e.keyCode || e.which;
				if (keyCode === 13) {	
					e.preventDefault();
					return false;
				}
			});
		});	
	</script>
	
	
</head>
<body>
<%@include file="/jsp/menu.jsp"%>
			
	<!--section id="content" -->
				
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Configurar<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Usuario</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Configuraci&oacute;n de Usuario</div>
		
			<!-- notificaciones -->
			<div class="cuadroVerde" id="mi_msj_ok"> <p>Mensaje Ok</p> <img src="../img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');"></div>
			<div class="cuadroRojo" id="mi_msj_err"> <p>Mensaje Error</p> <img src="../img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			<div class="cuadroAmarillo" id="mi_msj_war"> <p>Mensaje warning</p><img src="../img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Usuario</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
				
				
				<!--div class="resultadoFactura" id="cresumenFacturaEmitida">
					<span class="resultadoHeader">Resumen de campos por grabar</span>
					<ul class="resultadoDetalle">
						<li class="resultadoTag">Campo:</li>
						<li class="resultadoValor">valor a actualizar</li>
					</ul>
				</div-->
						
				<div class="fondoForm">
		    		<br/>
		    		
		    		<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Usuario:</li>
						<li class="rformaTexto">
							<input type="text" name="fdto.usoCFDI" class="campo" maxlength="20" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,20);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
						<li class="rformaTexto">
							<select name="fdto.usoCFDI" class="campo">
								<option>Liverpool</option>
								<option>Externo</option>
								<option>Externo 3PL</option>
							</select>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Nombre:</li>
						<li class="rformaTexto">
							<input type="text" name="fdto.usoCFDI" class="campo" maxlength="40" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Correo:</li>
						<li class="rformaTexto">
							<input type="text" name="fdto.usoCFDI" class="campo" maxlength="40" onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onblur="validarPatron(this, 'E');"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Perfil:</li>
						<li class="rformaTexto">
							<select name="fdto.usoCFDI" class="campo">
								<option>Administrador Liverpool</option>
								<option>Operador Liverpool</option>
								<option>Soporte</option>
							</select>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
						<li class="rformaTexto">
							<select name="fdto.usoCFDI" class="campo">
								<option>Liverpool Santa Fe</option>
								<option>Liverpool Insurgentes</option>
								<option>Bodega Central</option>
							</select>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro">3PL:</li>
						<li class="rformaTexto">
							<select name="fdto.usoCFDI" class="campo">
								<option>Bicicletero</option>
								<option>Transportes Pedrito</option>
								<option>Ahi voy</option>
							</select>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Estado:</li>
						<li class="rformaTexto">
							<select name="fdto.usoCFDI" class="campo">
								<option>Activo</option>
								<option>Inactivo</option>
							</select>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Contrase&ntilde;a:</li>
						<li class="rformaTexto">
							<input type="text" name="fdto.usoCFDI" class="campo" maxlength="10" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Fecha nacimiento:</li>
						<li class="rformaTexto">
							<input type="text" name="fdto.usoCFDI" class="campo" placeholder="YYYYMMDD" maxlength="8" onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Fecha ingreso:</li>
						<li class="rformaTexto">
							<input type="text" name="fdto.usoCFDI" class="campo" placeholder="YYYYMMDD" maxlength="8" onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
		    
		    		<br/>
				</div>					
			</div>
			
			<br/>
			
			<div class="secBotones">
				<button class="botonGris03RegresaM" id="cancelar" type="button" onclick="atras('algo');">Regresar</button>
				<button class="botonRosaM" id="benviar" onclick="enviar();">Guardar</button>
				<button class="botonGris03DescargaM" id="bdescargar" onclick="descargar();">Eliminar</button>
			</div>
				
	</div>
	
	


</body>
</html>