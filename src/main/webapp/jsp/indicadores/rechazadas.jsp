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
	</script>
	
	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "3PL"; }
		td:nth-of-type(2):before { content: "Tipo"; }
		td:nth-of-type(3):before { content: "Mes"; }
		td:nth-of-type(4):before { content: "CP Invalido"; }
		td:nth-of-type(5):before { content: "Direccion invalida"; }
		td:nth-of-type(6):before { content: "Otros"; }
	}
	
	</style>

</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>

	<form action=""  onsubmit="showLoader();" method="post">
		<!--section id="content" -->
				
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Indicadores<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Rechazados</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Indicadores de Rechazos</div>
		
			<!-- notificaciones -->
			<div class="cuadroVerde" id="mi_msj_ok"> <p>Mensaje Ok</p> <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');"></div>
			<div class="cuadroRojo" id="mi_msj_err"> <p>Mensaje Error</p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			<div class="cuadroAmarillo" id="mi_msj_war"> <p>Mensaje warning</p><img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			
			<div class="area2">
				<div class="botonGris02">Indicadores de Rechazos</div>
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
							<li class="lt14ngro">A&ntilde;o:</li>
						<li class="rformaTexto">
							<select name="fdto.usoCFDI" class="campo">
								<option>2019</option>
								<option>2018</option>
							</select>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>

					<br/><br/>
					
					
						<table role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">3PL</th>
									<th role="columnheader">Tipo</th>
									<th role="columnheader">Mes</th>
									<th role="columnheader">CP Inv&aacute;lido</th>
									<th role="columnheader">Dir Inv&aacute;lida</th>
									<th role="columnheader">Otro</th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><a class="lt13rosa">IVOY</a></td>
									<td role="cell" class="renglonCelda">Tradicional</td>
									<td role="cell" class="renglonCelda">Enero</td>
									<td role="cell" class="renglonCelda">10</td>
									<td role="cell" class="renglonCelda">11</td>
									<td role="cell" class="renglonCelda">1</td>
								</tr>
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><a class="lt13rosa">FDX</a></td>
									<td role="cell" class="renglonCelda">On demand</td>
									<td role="cell" class="renglonCelda">Enero</td>
									<td role="cell" class="renglonCelda">10</td>
									<td role="cell" class="renglonCelda">11</td>
									<td role="cell" class="renglonCelda">1</td>
								</tr>
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><a class="lt13rosa">EST</a></td>
									<td role="cell" class="renglonCelda">Cross Docking</td>
									<td role="cell" class="renglonCelda">Enero</td>
									<td role="cell" class="renglonCelda">10</td>
									<td role="cell" class="renglonCelda">11</td>
									<td role="cell" class="renglonCelda">1</td>
								</tr>
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><a class="lt13rosa">DHL</a></td>
									<td role="cell" class="renglonCelda">Tradicional</td>
									<td role="cell" class="renglonCelda">Enero</td>
									<td role="cell" class="renglonCelda">10</td>
									<td role="cell" class="renglonCelda">11</td>
									<td role="cell" class="renglonCelda">1</td>
								</tr>
							</tbody>
						</table>
		    
		    		<br/>
				</div>					
			</div>
			
			<br/>
			
			<div class="secBotones">
				<!--button class="botonGris03RegresaM" id="cancelar" type="button" onclick="atras('algo');">Regresar</button-->
				<button class="botonRosaM" id="benviar" onclick="enviar();">Descargar</button>
				<!--button class="botonGris03DescargaM" id="bdescargar" onclick="descargar();">Imprimir</button-->
			</div>
				
	</div>		
	</form>	

</body>
</html>