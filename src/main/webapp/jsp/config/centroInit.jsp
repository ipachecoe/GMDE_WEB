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
		if(op == 'N')
		{			
			$(".loader").fadeIn()
			document.getElementById('form_centrosAc').action="center-nuevocenter.action";
			document.getElementById('form_centrosAc').submit();
			$(".loader").fadeOut("slow");
		}
		if(op == 'V')
		{			
			$(".loader").fadeIn()
			document.getElementById('form_centrosAc').action="center-initCentros.action?mostrarMapa=true";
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
				<li>Configurar
				<li>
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
				<p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>		
				
	<s:form id="form_centrosAc" action="center-nuevocenter" namespace="/Config" onsubmit="showLoader();"  method="post">
			<div class="area2" style="width: 1171px;">
				<div class="botonGris02">Configuraci&oacute;n de Centro</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>			
				<div class="fondoForm">
					<br> <br>
					<div id="secTabla" class="capaTablaResp">
					<table id="genericTable" role="table" class="tablaResp">
						<thead role="rowgroup">
							<tr role="row" class="leyendaPagsD">							
								<th role="columnheader">ID</th>
								<th role="columnheader">Nombre</th>
								<th role="columnheader">Contacto</th>
								<th role="columnheader">Correo</th>
								<th role="columnheader">Tipo de Servicio GI</th>
							</tr>
							<tr role="row" class="leyendaPagsD">
								<th role="columnheader">
								<input id ="id_filtra" type="text" 	class="campoFiltro" maxlength="4"
									onkeypress="return onlyNumbers(event);"
									onkeyup="FunctionFiltro(0, this.id)" oninput="myMaxLength(this,4);" />	
									</th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
							</tr>
						</thead>
						<tbody role="rowgroup">
						<s:iterator value="listcenter">  
							<tr role="row" class="renglonRegistro">
								<td role="cell" class="renglonCelda">
									<s:a id="centroInt" class="lt13rosa" action="center-centroInitGet.action">
									   <s:property value="centroId"/>	
								       <s:param name="center.centroId" value="centroId" />
								       <s:param name="center.centroEmpresa" value="centroEmpresa" />								
							 		</s:a>
								</td>
								<td role="cell"class="renglonCelda"><s:property value="centroNombre"/></td>
								<td role="cell"class="renglonCelda"><s:property value="centroContacto"/></td>
								<td role="cell"class="renglonCelda"><s:property value="centroCorreo" /></td>
								<td role="cell"class="renglonCelda"><s:property value="giTipo" /></td>
							</tr>							
							</s:iterator>					
						</tbody>
					</table>
					</div>
					<br> <br>

				</div>
				<br>
			</div>

			<br>

			<div class="secBotones">
				<!--button class="botonGris03RegresaM" id="cancelar" type="button" onclick="atras('algo');">Cancelar</button-->
				<s:if test="privAll == true">
				<button class="botonRosaM" id="bt_nuevo" type="button" onclick="operacion('N');">Nuevo</button>
				</s:if>
				 <s:elseif test="privCreate == true">			
						<button class="botonRosaM" id="benviar" type="button" onclick=" operacion('N');">Nuevo</button>
				</s:elseif>
				<button class="botonRosaM" id="bt_vermapa" type="button" onclick="operacion('V');">Ver Mapa</button>
			</div>
			
		</s:form>
	</div>

</body>
</html>



