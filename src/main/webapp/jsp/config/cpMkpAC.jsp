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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css"	media="(max-device-width:767px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">

<meta name="viewport"
	content="width=device-width, initial-scale=1.0,user-scalable=no">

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
	

	function operacion(op)
	{
		if(op == 'D')
		{
				$(".loader").fadeIn()
				document.getElementById('form_cp').action="mkpcp-cpDelet.action";
				document.getElementById('form_cp').submit();
				$(".loader").fadeOut("slow");

		}
		
		if(op == 'U')
			{
			    $(".loader").fadeIn()
				document.getElementById('form_cp').action="mkpcp-cpUpdate.action";
				document.getElementById('form_cp').submit();
				$(".loader").fadeOut("slow");

			}
					
	
		if(op == 'R')
		{
				$(".loader").fadeIn()
				document.getElementById('form_cp').action="mkpcp-regresCP.action";
				document.getElementById('form_cp').submit();
				$(".loader").fadeOut("slow");
		}

		if (op == 'LOAD') {
					$(".loader").fadeIn();
					document.getElementById('form_cp').action = "mkpcp-loadCP.action";
					document.getElementById('form_cp').enctype = "multipart/form-data";
					document.getElementById('form_cp').submit();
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
				<li class="tituloDesktopRosa">CP MKP</li>
			</ul>
		</div>

		<div class="botonGris02M">Configuraci&oacute;n de CP MKP</div>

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

		<s:form id="form_cp" namespace="/Config" action="mkpcp-cpAdd"
			onsubmit="showLoader();" method="post">

			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de MKP CP</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>

				<div class="fondoForm">
					<br>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>CP:</li>

						<s:if test="bt_mostrar == true">
							<li class="rformaTexto"><input type="text" id="_cpID"
								name="cp.cpID" value="${cp.cpID}" class="campo" maxlength="5"
								readonly="readonly" onkeypress="return onlyNumbers(event);"
								onkeyup="numberMobile(event);" oninput="myMaxLength(this,5);" />
							</li>
						</s:if>
						<s:else>
							<li class="rformaTexto"><input type="text" id="_cpID"
								name="cp.cpID" value="${cp.cpID}" class="campo" maxlength="5"
								onkeypress="return onlyNumbers(event);"
								onkeyup="numberMobile(event);" oninput="myMaxLength(this,5);" />
							</li>
						</s:else>

						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_cpID') != null">
								<s:property value="getFieldErrors().get('err_cpID')[0]" />
								<script>
									document.getElementById('_cpID').focus();
								</script>
							</s:if></li>
					</ul>






					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Asentamiento:</li>
						<li class="rformaTexto"><input id="_cpAsentamiento"
							type="text" name="cp.cpAsentamiento" value="${cp.cpAsentamiento}"
							class="campo" maxlength="40"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_cpAsentamiento') != null">
								<s:property
									value="getFieldErrors().get('err_cpAsentamiento')[0]" />
								<script>
									document.getElementById('_cpAsentamiento').focus();
								</script>
							</s:if></li>
					</ul>



					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Municipio:</li>
						<li class="rformaTexto"><input type="text" id="_cpMunicipio"
							value="${cp.cpMunicipio}" name="cp.cpMunicipio" class="campo"
							maxlength="40"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_cpMunicipio') != null">
								<s:property value="getFieldErrors().get('err_cpMunicipio')[0]" />
								<script>
									document.getElementById('_cpMunicipio').focus();
								</script>
							</s:if></li>
					</ul>


					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Ciudad:</li>
						<li class="rformaTexto"><input type="text" id="cpCiudad"
							name="cp.cpCiudad" value="${cp.cpCiudad}" class="campo"
							maxlength="40"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_cpCiudad') != null">
								<s:property value="getFieldErrors().get('err_cpCiudad')[0]" />
								<script>
									document.getElementById('_cpCiudad').focus();
								</script>
							</s:if></li>
					</ul>


					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Estado:</li>
						<li class="rformaTexto"><input type="text" id="_cpEstado"
							value="${cp.cpEstado}" name="cp.cpEstado" class="campo"
							maxlength="40"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_cpEstado') != null">
								<s:property value="getFieldErrors().get('err_cpEstado')[0]" />
								<script>
									document.getElementById('_cpEstado').focus();
								</script>
							</s:if></li>
					</ul>


					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Pa&iacute;s:</li>
						<li class="rformaTexto"><input type="text" id="_cpPais"
							value="${cp.cpPais}" name="cp.cpPais" class="campo"
							maxlength="40"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_cpPais') != null">
								<s:property value="getFieldErrors().get('err_cpPais')[0]" />
								<script>
	
									document.getElementById('_cpPais').focus();
								</script>
							</s:if></li>
					</ul>


					<br>
				</div>
				<br>
			</div>

			<br>


			<div class="secBotones">
				<s:if test="privAll == true">
					<s:if test="bt_mostrar == true">
						<button class="botonRosaM" id="bt_Update" type="button"
							onclick="operacion('U');">Actualizar</button>
						<button class="botonGris03DescargaM" id="bEliminar" type="button"
							onClick="operacion('D');">Eliminar</button>
					</s:if>
					<s:else>
						<button class="botonRosaM" id="bt_Guardar" onclick="cpAdd();">Guardar</button>
					</s:else>

				</s:if>
				<s:elseif test="privCreate == true">
					<s:if test="bt_mostrar == true">
					</s:if>
					<s:else>
						<button class="botonRosaM" id="bt_Guardar" onclick="cpAdd();">Guardar</button>
					</s:else>

				</s:elseif>
				<s:elseif test="privDelete == true">
					<button class="botonGris03DescargaM" id="bEliminar" type="button"
						onClick="operacion('D');">Eliminar</button>

				</s:elseif>
				<s:elseif test="privReed == true">
				</s:elseif>
				<s:elseif test="privUpdate == true">
					<button class="botonRosaM" id="bt_Update" type="button"
						onclick="operacion('U');">Actualizar</button>
				</s:elseif>
			</div>
		</s:form>
	</div>





</body>
</html>