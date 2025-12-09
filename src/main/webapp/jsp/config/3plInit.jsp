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
	function obtenerCentros3PL(){
		$(".loader").fadeIn();
		document.getElementById('form_3pl').action = "${pageContext.request.contextPath}/Config/3pl-init3PL.action?regreso=inicio";
		document.getElementById('form_3pl').submit();
	}
</script>
	
	
	
<script type="text/javascript">



	function operacion(op) {
		if (op == 'A') {
			$(".loader").fadeIn();
			document.getElementById('form_3pl').action = "3pl-nuevo_3pl.action";
			document.getElementById('form_3pl').submit();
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
		content: "Alias";
	}
	td:nth-of-type(3):before {
		content: "Nombre";
	}
	td:nth-of-type(4):before {
		content: "Tipo";
	}
	td:nth-of-type(5):before {
		content: "Uso";
	}
	td:nth-of-type(6):before {
		content: "Contacto";
	}
	td:nth-of-type(7):before {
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
				<li class="tituloDesktopRosa">3PL</li>
			</ul>
		</div>

		<div class="botonGris02M">Configuraci&oacute;n de 3PL</div>

		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p>
					<s:text name="getFieldErrors().get('OK')">
					</s:text>
				</p>
				<img
					src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
					onclick="cerrar('mi_msj_ok');">
			</div>
		</s:if>

		<s:if test="getFieldErrors().get('errors') != null">
			<div class="cuadroRojo" id="mi_msj_err">
				<p>
					<s:text name="getFieldErrors().get('errors')"></s:text>
				</p>
				<img
					src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
					onclick="cerrar('mi_msj_err');">
			</div>
		</s:if>



		<s:form id="form_3pl" action="3pl-nuevo_3pl" namespace="/Config" onsubmit="showLoader();"
			method="post">

			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de 3PL</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>




				<div class="fondoForm">
					<s:if test="isAdmin()">
						<br/>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
							<li class="rformaTexto">
								<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
									list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
									headerKey="" onchange="obtenerCentros3PL();"/>
							</li>
							<li class="lt13rojo">
								<s:if test="getFieldErrors().get('err_empresa') != null">
									<s:property value="getFieldErrors().get('err_empresa')[0]" />
									<script>document.getElementById('empresaID').focus();</script>
								</s:if>
							</li>
						</ul>
					</s:if>
					
					<br /> <br /> <br />
					<div id="secTabla" class="capaTablaResp">
					<table id="genericTable" role="table" class="tablaResp">
						<thead role="rowgroup">
							<tr role="row" class="leyendaPagsD">
								<th role="columnheader">ID</th>
								<th role="columnheader">Alias</th>
								<th role="columnheader">Nombre</th>
								<th role="columnheader">Tipo</th>
								<th role="columnheader">Uso</th>
								<th role="columnheader">Contacto</th>
								<th role="columnheader">Correo</th>
							</tr>
							<tr role="row" class="leyendaPagsD">
								<th role="columnheader"></th>
								<th role="columnheader"><input id="alias_filtro"
									type="text" class="campoFiltro" maxlength="4"
									onkeyup="FunctionFiltro(1, this.id)"
									
									oninput="myMaxLength(this,4);"
									onkeypress="return onlyAlfaNumerics(event);" /></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
							</tr>
						</thead>
						<tbody role="rowgroup">
							<s:iterator value="list_3pl">
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><s:a id="_3pl"
											class="lt13rosa" action="3pl-get_3PL.action">
											<s:property value="_3PLID" />
											<s:param name="_3pl._3PLID" value="_3PLID" />
										</s:a></td>
									<td role="cell" class="renglonCelda"><s:property
											value="_3PLAlias" /></td>
									<td role="cell" class="renglonCelda"><s:property
											value="_3PLNombre" /></td>
									<td role="cell" class="renglonCelda">									
								<s:property	value="_3PLTipo" />
									</td>
									<td role="cell" class="renglonCelda"><s:property
											value="_3plInfra" /></td>
									<td role="cell" class="renglonCelda"><s:property
											value="_3PLContacto" /></td>
									<td role="cell" class="renglonCelda"><s:property
											value="_3PLCorreo" /></td>
								</tr>
							</s:iterator>
						</tbody>
					</table>
					</div>				
					<br>
				</div>
				<br>
			</div>

			<br>

			<div class="secBotones">
				<!--button class="botonGris03RegresaM" id="cancelar" type="button" onclick="atras('algo');">Cancelar</button-->
				<s:if test="privAll == true">
					<button class="botonRosaM" id="benviar" type="button" onclick=" operacion('A');">Nuevo</button>
				</s:if>
				<s:elseif test="privCreate == true">
					<button class="botonRosaM" id="benviar" type="button"  onclick=" operacion('A');">Nuevo</button>
				</s:elseif>
			</div>
		</s:form>
	</div>



</body>
</html>