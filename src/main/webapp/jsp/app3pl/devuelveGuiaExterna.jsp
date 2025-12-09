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
	function focusGuia() {
		document.getElementById('_guiaId').focus();
	}
	$(window).load(function() {
		$(".loader").fadeOut("slow");		
	});
	
	function limpiar() {
		$(".loader").fadeIn();
		document.getElementById('formRetornar').action = 'retornarExt-initRetornar.action';
		document.getElementById('formRetornar').submit();
	}
	
	function recibir() {
		$(".loader").fadeIn();
		document.getElementById('formRetornar').action = 'retornarExt-retornaGuias.action';
		document.getElementById('formRetornar').submit();
	}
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

	<s:form id="formRetornar" action="retornarExt-buscaGuia"
		namespace="/Paqueteria" method="post" onsubmit="showLoader();">


		<!--section id="content" -->

		<div class="area">

			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a
					<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Devoluci&oacute;n Externa</li>
				</ul>
			</div>

			<div class="botonGris02M">Devoluci&oacute;n de Paqueter&iacute;a Externa</div>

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
				<div class="botonGris02">Devoluci&oacute;n de Paqueter&iacute;a Externa</div>	
				<br>
				<center>					
				<div class="fondoForm">					
					
					<fieldset style="width: 95%; text-align: left">
						<legend >Referencia</legend>						
						<ul class="renglonForma">
							<li class="rformaTexto">
								<span class="lt13rojo">*</span>
								<input type="text" id="_guiaId" name="guiaId" class="campo" maxlength="30"
									onkeyup="this.value = this.value.toUpperCase();"/>
								<script type="text/javascript">
									document.getElementById('_guiaId').focus();
								</script>
							</li>
							<li class="lt13rojo" style="padding-left: 10px !important">
								<s:if test="getFieldErrors().get('err_guiaId') != null">
									<s:property value="getFieldErrors().get('err_guiaId')[0]" />
									<script>
										document.getElementById('_guiaId').focus();
									</script>
								</s:if>
							</li>
						</ul>
						
						<ul class="renglonForma">
							<li class="rformaTexto"><nobr>
									<input type="radio" name="tipoBusqueda" class="campoRadio" value="lp" onchange="focusGuia()" checked/>
									LP
								</nobr>								
								</li>
						</ul>
						<ul class="renglonForma">
							<li class="rformaTexto"><nobr>
									<input type="radio" name="tipoBusqueda" class="campoRadio" value="guia" onchange="focusGuia()" />									
									Gu&iacute;a
								</nobr></li>
						</ul>
					
					</fieldset>
					
					<br>				
						
				</div>
				</center>
				<br />
				
				<div class="fondoForm">					
					
					<br>
					<div id="noImp">
						<table role="table" class="tablaResp" id="tableRetornos">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">check</th>
									<th role="columnheader">Proveedor</th>
									<th role="columnheader">Guia</th>
									<th role="columnheader">LP</th>
									<th role="columnheader">Estatus 3PL</th>
									<th role="columnheader">Estatus Liv</th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator id="guiaRow" value="#attr.LISTA_GUIA" status="i">
								
								<s:if test="#guiaRow.dias.equals(\"M\")">
									<tr role="row" class="renglonRegistro" style="font-weight: bold !important; color: black;">
								</s:if>
								<s:elseif test="#guiaRow.dias.equals(\"N\")">
									<tr role="row" class="renglonRegistro" style="background-color: #EF7A29;color: black;">
								</s:elseif>
								<s:else>
									<tr role="row" class="renglonRegistro">
								</s:else>
								
									<td role="cell" class="renglonCelda">
										<s:if test="!#guiaRow.dias.equals(\"N\") && #session.LISTA_ESTATUS.contains(#guiaRow.estatus3pl)">
											<s:set var="valorRetorno" value="%{#guiaRow.empresa +';'+ #guiaRow.centro +';' + #guiaRow.pl3id +';' + #guiaRow.guiaID +';' + #guiaRow.lp}"/>
											<s:if test="%{#session.LISTA_DEVOLVER.contains(#valorRetorno)}">
												<input type="checkbox"  id="chexResulta" name="listaDevolver" class="campoRadio" checked="checked"
												 Value ="${guiaRow.empresa};${guiaRow.centro};${guiaRow.pl3id};${guiaRow.guiaID};${guiaRow.lp}"/>
											</s:if>
											<s:else>
												<input type="checkbox"  id="chexResulta" name="listaDevolver" class="campoRadio" Value ="${guiaRow.empresa};${guiaRow.centro};${guiaRow.pl3id};${guiaRow.guiaID};${guiaRow.lp}"/>
											</s:else>											
										</s:if>										
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="#guiaRow.pl3 != null">
											<s:text name="#guiaRow.pl3"/>
										</s:if>
										
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="#guiaRow.guiaID != null">
											<s:text name="#guiaRow.guiaID"/>
										</s:if>
										
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="#guiaRow.lp != null">
											<s:text name="#guiaRow.lp"/>
										</s:if>
										
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="#guiaRow.estatus != null">
											<s:text name="#guiaRow.estatus"/>
										</s:if>
										
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="#guiaRow.estatus3pl != null">
											<s:text name="#guiaRow.estatus3pl"/>
										</s:if>
										
									</td>									
								</tr>
								</s:iterator>
							</tbody>
						</table>
					</div>
					
					<br>				
						
				</div>
				<br>
			</div>

			<br />

			<div class="secBotones">
				<button class="botonGris03RegresaM" id="cancelar" type="button" onclick="limpiar();">Limpiar Pantalla</button>
				<button class="botonRosaM" id="benviar" type="button" onclick="recibir()">Recibir</button>
			</div>

		</div>

	</s:form>

</body>
</html>