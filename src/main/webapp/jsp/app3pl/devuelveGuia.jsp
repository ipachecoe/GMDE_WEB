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
	function verGuia() {
		$(".loader").fadeIn();
		document.getElementById('formEntrega').action = 'retornar-verRetornar.action';
		document.getElementById('formEntrega').submit();
	}
	$(window).load(function() {
		$(".loader").fadeOut("slow");		
	});
</script>
<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "Gu\u00eda"; }
		td:nth-of-type(2):before { content: "Check"; }
	}
	
	
	</style>
</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menuSinLogout.jsp"%>

	<s:form id="formRetornar" action="retornar-confirmaRetorno"
		namespace="/Paqueteria" method="post" onsubmit="showLoader();">


		<!--section id="content" -->

		<div class="area">

			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a
					<li>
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
					<img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
				</div>
			</s:if>
			<s:if test="getFieldErrors().get('msg_err') != null">
				<div class="cuadroRojo" id="mi_msj_err">
					<p>
						<s:text name="getFieldErrors().get('msg_err')"></s:text>
					</p>
					<img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
				</div>
			</s:if>
			<s:if test="getFieldErrors().get('msg_war') != null">
				<div class="cuadroAmarillo" id="mi_msj_war">
					<p>
						<s:text name="getFieldErrors().get('msg_war')"></s:text>
					</p>
					<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');">
				</div>
			</s:if>

			<div class="area2">
				<div class="botonGris02">Devoluci&oacute;n de Paqueter&iacute;a</div>						
				<div id="retornos">
					<br>
					<p style="text-align: right !important;padding-right: 30px;" >Gu&iacute;as: <s:text name="totGuias"/></p>	
					<div style="display: flex; justify-content: flex-end;">				
					<p style="text-align: right !important;padding-right: 10px;">Gu&iacute;as Seleccionadas: </p>
					<p class="classGuiasSel" id="_guiasSelected" style="padding-right: 30px;"><s:text name="guiasSelected"/></p>
					</div>
					<br>				
					<s:if test="%{#session.LISTA_GUIA_REUTIL != null && #session.LISTA_GUIA_REUTIL.size() > 0}">	
						<div class="fondoForm">
							<br />						
							Guias Reutilizables
							<div class="capaTablaResp">
								<table role="table" class="tablaResp">
								<thead role="rowgroup">
									<tr role="row" class="leyendaPagsD">
										<th role="columnheader">Gu&iacute;a</th>
										<th role="columnheader">Check</th>
									</tr>
								</thead>
								<tbody role="rowgroup">
									<s:iterator id="guiaRow" value="%{#session.LISTA_GUIA_REUTIL}">
										<tr role="row" class="renglonRegistro">
											<td role="cell" class="renglonCelda" style="background-color: green; color: white;">
												<s:property value="#guiaRow.guiaID"/>
											</td>
											<td role="cell" class="renglonCelda">
												<center>
												<s:set var="valorReutil" value="%{#guiaRow.guiaID +';'+ #guiaRow.centroID +';' + #guiaRow.centroEmpresa}"/>
												<s:if test="%{#session.LISTA_GUIA_REUTIL_CHECK.contains(#valorReutil)}">
													<input type="checkbox"  id="chexResulta" name="listaRetornarReutil" class="campoRadio" checked="checked"
												value ="${guiaRow.guiaID};${guiaRow.centroID};${guiaRow.centroEmpresa}" onchange="isCheckGuia(this)"/>
												</s:if>
												<s:else><input type="checkbox"  id="chexResulta" name="listaRetornarReutil" class="campoRadio" 
												value ="${guiaRow.guiaID};${guiaRow.centroID};${guiaRow.centroEmpresa}" onchange="isCheckGuia(this)"/>
												</s:else>
												
												</center>
											</td>										
										</tr>
									</s:iterator>
								</tbody>
								</table>
							</div>							
						</div>
					</s:if>
					
					<s:if test="%{#session.LISTA_GUIA_NOREUTIL != null && #session.LISTA_GUIA_NOREUTIL.size() > 0}">
						<div class="fondoForm">
							<br />	
							Guias Deshabilitadas
							<div class="capaTablaResp">
								<table role="table" class="tablaResp capaTablaResp">
								<thead role="rowgroup">
									<tr role="row" class="leyendaPagsD">
										<th role="columnheader">Gu&iacute;a</th>
										<th role="columnheader">Check</th>
									</tr>
								</thead>
								<tbody role="rowgroup">
									<s:iterator id="guiaRow" value="%{#session.LISTA_GUIA_NOREUTIL}">
										<tr role="row" class="renglonRegistro">
											<td role="cell" class="renglonCelda" style="background-color: yellow; color: black;" >
												<s:property value="#guiaRow.guiaID"/>
											</td>
											<td role="cell" class="renglonCelda">
												<center>
												<s:set var="valorReutil" value="%{#guiaRow.guiaID +';'+ #guiaRow.centroID +';' + #guiaRow.centroEmpresa}"/>												
												<s:if test="%{#session.LISTA_GUIA_NOREUTIL_CHECK.contains(#valorReutil)}">
													<input type="checkbox"  id="chexResulta" name="listaRetornarNReutil" class="campoRadio" checked="checked"
													value ="${guiaRow.guiaID};${guiaRow.centroID};${guiaRow.centroEmpresa}" onchange="isCheckGuia(this)"/>
												</s:if>
												<s:else>
													<input type="checkbox"  id="chexResulta" name="listaRetornarNReutil" class="campoRadio" 
													value ="${guiaRow.guiaID};${guiaRow.centroID};${guiaRow.centroEmpresa}" onchange="isCheckGuia(this)"/>
												</s:else>
												
												</center>
											</td>										
										</tr>
									</s:iterator>
								</tbody>
								</table>
							</div>	
						</div>						
					</s:if>
						
					</div>
					<br />


			</div>

			<br />

			<div class="secBotones">
				<button class="botonRosaM" id="benviar">Devolver</button>
			</div>

		</div>

	</s:form>

</body>
</html>