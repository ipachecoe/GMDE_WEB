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
				document.getElementById('form_tarifa').action = "${pageContext.request.contextPath}/Config/tarifa-nuevoTarifa.action";
				document.getElementById('form_tarifa').submit();
			}
			</script>

<script type="text/javascript">
	
	function operacion(op) {
		if (op == 'D') {
			$(".loader").fadeIn();
			document.getElementById('form_tarifa').action = "tarifa-deleteTarifa.action";
			document.getElementById('form_tarifa').submit();
			
			
		}

		if (op == 'U') {
			
			$(".loader").fadeIn();
			document.getElementById('form_tarifa').action = "tarifa-tarifaUpdate.action";
			document.getElementById('form_tarifa').submit();
			
			
		}

		if (op == 'R') {
			$(".loader").fadeIn();
			document.getElementById('form_tarifa').action = "tarifa-initRed.action";
			document.getElementById('form_tarifa').submit();
			
		}
		if (op == 'A') {
			$(".loader").fadeIn();
			document.getElementById('form_tarifa').action = "tarifa-tarifaAdd.action";
			document.getElementById('form_tarifa').submit();
			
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
				<li>Configurar
				<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Red</li>
			</ul>
		</div>

		<div class="botonGris02M">Configuraci&oacute;n de Red</div>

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

		<s:if test="getFieldErrors().get('warning') != null">
			<div class="cuadroAmarillo" id="mi_msj_war">
				<p>
					<s:text name="getFieldErrors().get('warning')"></s:text>
				</p>
				<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
					onclick="cerrar('mi_msj_war');">
			</div>
		</s:if>




		<s:form id="form_tarifa" action="tarifa-tarifaAdd" namespace="/Config" onsubmit="showLoader();"
			method="post">

			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Red</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>
				
			<div class="fondoForm">
				<input type="hidden" name="tarifa.tipoRed" value="${tarifa.tipoRed}" />
					<br />
					<s:if test="bt_mostrar == true">
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
								<li class="rformaTexto">
									<input type="hidden" id="hdnLista" class="campo" name="tarifa.centroNombre" 
										value="${tarifa.centroNombre}">
									<input type="text" id="_lista" class="campo" disabled 
										value="${tarifa.centroNombre}">
									<s:hidden name="strIdCompuesto"/>
								</li>
								<li class="lt13rojo"><s:if
										test="getFieldErrors().get('err_centroId') != null">
		
										<s:property value="getFieldErrors().get('err_centroId')[0]" />
										<script>
											document.getElementById('_centroId')
													.focus();
										</script>
									</s:if></li>
							</ul>
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>CP
									destino:</li>
								<!--<li class="rformaTexto"><s:select name="tarifa.cpIdDes"
										id="_cpIdDes" cssClass="campo" list="listCp" listKey="cpID"  disabled="true"
										listValue="cpID" headerKey="" headerValue="-- SELECCIONAR --" />
										<input type="hidden" id="hdnCPDes" class="campo" name="tarifa.cpIdDes" 
										value="${tarifa.cpIdDes}">
								</li>-->
								
								<li class="rformaTexto">
									<input type="text" id="_cpIdDes" class="campo" name="tarifa.cpIdDes" autocomplete="off"
									value="${cpID}" list="_CpDesti" placeholder="-- SELECCIONA --">
								<datalist id="_CpDesti">
									<s:iterator id="lcp" value="listCp" status="i">
										<option value="<s:text name="#lcp.cpID"/>">
									</s:iterator>
								</datalist>	
							</li>
								<li class="lt13rojo"><s:if
										test="getFieldErrors().get('err_cpIdDes') != null">
										<s:property value="getFieldErrors().get('err_cpIdDes')[0]" />
										<script>
											document.getElementById('_cpIdDes').focus();
										</script>
									</s:if></li>
							</ul>
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>3PL:</li>
								<li class="rformaTexto"><s:select name="tarifa._3PLId"
										id="_3PLId" cssClass="campo" list="list_3pl" listKey="_3PLID" disabled="true"
										listValue="_3PLNombre" headerKey="" headerValue="-- SELECCIONAR --" />
										<input type="hidden" id="hdn3PLId" class="campo" name="tarifa._3PLId" 
										value="${tarifa._3PLId}">
		
								</li>
								<li class="lt13rojo"><s:if
										test="getFieldErrors().get('err_3PLId') != null">
										<s:property value="getFieldErrors().get('err_3PLId')[0]" />
										<script>
											document.getElementById('_3PLId').focus();
										</script>
									</s:if></li>
							</ul>
					
					</s:if><s:else>
							<s:if test="isAdmin()">
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
								<li class="rformaTexto">						
									<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
										list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
										headerKey="" onchange="obtenerCentros3PL();"/>
										
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_empresaID') != null">
										<s:property value="getFieldErrors().get('err_empresaID')[0]"/>
										<script>document.getElementById('empresaID').focus();</script>
									</s:if>
								</li>
							</ul>
							</s:if>
							
							<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
							<li class="rformaTexto">
								<input type="text" id="_milista" class="campo" name="strIdCompuesto" autocomplete="off"
									value="${strIdCompuesto}" list="_centros" placeholder="-- SELECCIONA --">
								<datalist id="_centros">
									<s:iterator id="lcen" value="%{#attr.SESION_LIST_CENTER}" status="i">
										<option value="<s:text name="#lcen.centroEmpresa"/>,<s:text name="#lcen.centroNombre"/>">
									</s:iterator>
								</datalist>	
							</li>
							<li class="lt13rojo">
								<s:if test="getFieldErrors().get('err_centroId') != null">
									<s:property value="getFieldErrors().get('err_centroId')[0]" />
								</s:if>
							</li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>CP
								destino:</li>
						<!--  	<li class="rformaTexto"><s:select name="tarifa.cpIdDes"
									id="_cpIdDes" cssClass="campo" list="listCp" listKey="cpID" 
									listValue="cpID" headerKey="" headerValue="-- SELECCIONAR --" />
							</li>  -->
							
							<li class="rformaTexto">
									<input type="text" id="_cpIdDes" class="campo" name="tarifa.cpIdDes" autocomplete="off"
									value="${cpID}" list="_CpDesti" placeholder="-- SELECCIONA --">
								<datalist id="_CpDesti">
									<s:iterator id="lcp" value="listCp" status="i">
										<option value="<s:text name="#lcp.cpID"/>">
									</s:iterator>
								</datalist>	
							</li>
							
							
							
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_cpIdDes') != null">
									<s:property value="getFieldErrors().get('err_cpIdDes')[0]" />
									<script>
										document.getElementById('_cpIdDes').focus();
									</script>
								</s:if></li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>3PL:</li>
							<li class="rformaTexto"><s:select name="tarifa._3PLId"
									id="_3PLId" cssClass="campo" list="list_3pl" listKey="_3PLID"
									listValue="_3PLNombre" headerKey="" headerValue="-- SELECCIONAR --" />
	
							</li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_3PLId') != null">
									<s:property value="getFieldErrors().get('err_3PLId')[0]" />
									<script>
										document.getElementById('_3PLId').focus();
									</script>
								</s:if></li>
						</ul>
					
					
					</s:else>

					
					
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Prioridad:</li>
						<li class="rformaTexto"><s:select name="tarifa.prioridad"
								id="_prioridad" cssClass="campo" list="listaprioridad"
								listKey="value" listValue="value" headerKey=""
								headerValue="-- SELECCIONAR --" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_prioridad') != null">
								<s:property value="getFieldErrors().get('err_prioridad')[0]" />
								<script>
									document.getElementById('_prioridad')
											.focus();
								</script>
							</s:if></li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Tarifa:</li>
						<li class="rformaTexto"><input type="text" id="_tarifaCosto"
							name="tarifa.tarifaCosto" value="${tarifa.tarifaCosto}"
							class="campo" maxlength="10" oninput="myMaxLength(this,10);"
							onblur="validarPatron(this, 'F');" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_tarifaCosto') != null">
								<s:property value="getFieldErrors().get('err_tarifaCosto')[0]" />
								<script>
									document.getElementById('_tarifaCosto')
											.focus();
								</script>
							</s:if></li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro">MicroZona:</li>
						<li class="rformaTexto">
							<input type="text" id="_microzona" name="tarifa.microzona" value="${tarifa.microzona}" class="campo" maxlength="30" oninput="myMaxLength(this,30);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_microzona') != null">
								<s:property value="getFieldErrors().get('err_microzona')[0]" />
								<script>
									document.getElementById('_microzona')
											.focus();
								</script>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro">Loc. Entrega:</li>
						<li class="rformaTexto">
							<input type="text" id="_locEntrega" name="tarifa.locEntrega" value="${tarifa.locEntrega}" class="campo" maxlength="30" oninput="myMaxLength(this,30);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_locEntrega') != null">
								<s:property value="getFieldErrors().get('err_locEntrega')[0]" />
								<script>
									document.getElementById('_locEntrega')
											.focus();
								</script>
							</s:if>
						</li>
					</ul> 	

					<br />
				</div>
				<br>
			</div>

			<br />

			<div class="secBotones">


				
				 <s:if test="bt_mostrar == true">
				 	<s:if test="privAll == true || privUpdate == true">
						<button class="botonRosaM" id="bt_Update" type="button" onclick="operacion('U');">Actualizar</button>
					</s:if>
					<s:if test="privAll == true || privDelete == true">
						<button class="botonGris03DescargaM" id="bEliminar" type="button" onClick="operacion('D');">Eliminar</button>
					</s:if>
				 </s:if>
				 <s:else>
				 	<s:if test="privAll == true || privCreate == true">
				 		<button class="botonRosaM" id="bt_Guardar" type="button" onClick="operacion('A');">Guardar</button>
				 	</s:if>					 
				 </s:else>
				 <button class="botonGris03DescargaM" id="bEliminar" type="button" onClick="operacion('R');">Regresar</button>
			</div>
		</s:form>
	</div>


</body>
</html>