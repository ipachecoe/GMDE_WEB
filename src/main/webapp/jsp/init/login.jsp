<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>

<html lang="es">
<head>
<meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
<meta http-equiv="Pragma" content="no-cache">
<meta http-equiv="Expires" content="0">

<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta http-equiv="Expires" content="never">
<meta http-equiv="CACHE-CONTROL" content="Private">
<title>4PL Liverpool</title>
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
<script type="text/javascript"
src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>	
<script type="text/javascript">
document.addEventListener("contextmenu", function(e){
    e.preventDefault();
}, false);
$(window).load(function() {
    $(".loader").fadeOut("slow");
});
</script>
<script type="text/javascript">
	function operacion(op) {
		if (op == 'L') {

			document.getElementById('form_login').action = "login-validarUsuario.action";
			document.getElementById('form_login').submit();
		}

		if (op == 'U') {

			document.getElementById('form_login').action = "login-changePassword.action";
			document.getElementById('form_login').submit();
		}
		
	}
	
	function mostrarContrasena(op){
		
		if (op == 'P') {
			var tipo = document.getElementById("_password");
		      if(tipo.type == "password"){
		          tipo.type = "text";
		      }else{
		          tipo.type = "password";
		      }
		}
		
		if (op == 'PR') {
			var tipo = document.getElementById("_passwordNueva");
		      if(tipo.type == "password"){
		          tipo.type = "text";
		      }else{
		          tipo.type = "password";
		      }
		}
	      
	  }
		
</script>

</head>
<body>
	<div class="loader"></div>
	<div class="menu">
		<input id="toggle" type="checkbox" /> <label for="toggle" class="drop">
			<svg width="36px" height="36px" viewBox="0 0 48 48">
				<path d="M6 36h36v-4H6v4zm0-10h36v-4H6v4zm0-14v4h36v-4H6z"></path></svg>
		</label>
		<nav>
			<a href="#" class="lt17bco">Login</a>
		</nav>
	</div>

	<div class="titulo">
		<span class="lt14grisM02">Sistema Gestor</span>
		<!--span class="lt14grisM02"></span-->
		<span class="lt16grisM01">4PL</span>
	</div>

	<!--section id="content" -->

	<div class="area">

		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Sistema 4PL
				<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">07/05/2025 v5.0.4</li>
			</ul>
		</div>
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



		<s:form id="form_login" action="login-validarUsuario"
			namespace="/Login" method="post" onsubmit="showLoader();">
			<div class="area2">
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>

				<div class="fondoForm">
					<br />

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Usuario:</li>
						<li class="rformaTexto">
							<s:textfield name="usuario.usuarioId" id="_usr" 
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
								cssClass="campo" maxlength="20" oninput="myMaxLength(this,20);"/>
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_usuario') != null">
								<s:property value="getFieldErrors().get('err_usuario')[0]" />
								<script>
									document.getElementById('_usr').focus();
								</script>
							</s:if></li>
					</ul>
				<s:if test="contraNueva != true">
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>
							Contrase&ntilde;a:</li>
						<li class="rformaTexto">
							<s:password name="usuario.usuarioPassword" id="_password" cssClass="campo"/>
							<br>
														
								<input  type="checkbox"  onclick="mostrarContrasena('P');" id="mostrar_contrasena" /> 
								<span class="lt13rojo">&nbsp;&nbsp;Mostrar Contrase&ntilde;a.</span> 			
							
							</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_contrasena') != null">
								<s:property value="getFieldErrors().get('err_contrasena')[0]" />
								<script>
									document.getElementById('_password')
											.focus();
								</script>
							</s:if></li>
					</ul>
					</s:if>

					
					<s:if test="contraNueva == true">				
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>
							Contrase&ntilde;a Actual:</li>
						<li class="rformaTexto">
							<s:password name="usuario.usuarioPassword" id="_password" cssClass="campo"/>
							<br>
							<s:if test="contraNueva != true">							
								<input  type="checkbox"  onclick="mostrarContrasena('P');" id="mostrar_contrasena" /> 
								<span class="lt13rojo">&nbsp;&nbsp;Mostrar Contrase&ntilde;a.</span> 			
							</s:if>
							</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_contrasena') != null">
								<s:property value="getFieldErrors().get('err_contrasena')[0]" />
								<script>
									document.getElementById('_password')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Nueva Contrase&ntilde;a:</li>
						<li class="rformaTexto">
						
						<input type="password" id="_passwordNueva" name="userPass.passwordNew" class="campo" autocomplete="off" />
						<br>
					
						<input  type="checkbox"  onclick="mostrarContrasena('PR');" id="mostrar_contrasena_nueva" /> 
						<span class="lt13rojo">&nbsp;&nbsp;Mostrar Contrase&ntilde;a.</span> 
						
						
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_passwordNueva') != null">
								<s:property value="getFieldErrors().get('err_passwordNueva')[0]" />
								<script>
									document.getElementById('_passwordNueva')
											.focus();
								</script>
							</s:if></li>
					</ul>
				</s:if>
		<br>
				</div>
				<br>
			</div>
			<br>
			<div class="secBotones">
				<s:if test="contraNueva == true">
					<input id="btCambia" type="button"  onclick="operacion('U');" Class="botonRosaM" value="Cambiar"/>
				</s:if>
				<s:else>
					<button id="btIngresa" Class="botonRosaM">Ingresar</button>
				</s:else>
			</div>


		</s:form>
	</div>
</body>
</html>