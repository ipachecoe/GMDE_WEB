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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">

<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">

<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/jsp/app3pl/js/asignar.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>	
<script type="text/javascript">
	$(window).load(function() {
	    $(".loader").fadeOut("slow");
	});
	document.addEventListener("contextmenu", function(e){
	    e.preventDefault();
	}, false);
</script>
</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>
	<s:form name="asignar" id="asignar" action="asignar-nextAsignar" namespace="/Paqueteria" method="post" onsubmit="showLoader();return exeSubmit()" >	
		<div class="area">

			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a
					<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<s:if test="strReAsig.trim().contains('ASIG')">
						<li class="tituloDesktopRosa">Asignar</li>
					</s:if>
					<s:else>
						<li class="tituloDesktopRosa">Re-Asignar</li>
					</s:else>
					
				</ul>
			</div>
			<s:if test="strReAsig.trim().contains('ASIG')">
				<div class="botonGris02M">Asignar paquete</div>
			</s:if>
			<s:else>
				<div class="botonGris02M">Re-Asignar paquete</div>
			</s:else>
			

			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('msg_ok') != null">
			
				<s:if test="strReAsig.trim().contains('ASIG')">
					<div class="cuadroVerde" id="mi_msj_ok">
					<p>Asignaci&oacute;n terminada</p>
					<img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
						onclick="cerrar('mi_msj_ok');">
					</div>
					</s:if>
					<s:else>
						<div class="cuadroVerde" id="mi_msj_ok">
						<s:text name="getFieldErrors().get('msg_ok')"></s:text>
						<img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
							onclick="cerrar('mi_msj_ok');">
						</div>
					</s:else>
				</s:if>
			<s:if test="getFieldErrors().get('msg_err') != null">
			<div class="cuadroRojo" id="mi_msj_err">
				<p>Error al asignar paquete | <s:text name="getFieldErrors().get('msg_err')"></s:text></p>
				<img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
					onclick="cerrar('mi_msj_err');">
			</div>			
			</s:if>
			<s:if test="getFieldErrors().get('msg_war') != null">
			<div class="cuadroAmarillo" id="mi_msj_war"> <p>Faltaron paquetes por recolectar</p>
			<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>
			
			<div class="area2">
				
				<s:if test="strReAsig.trim().contains('ASIG')">
					<div class="botonGris02">Asignar paquete</div>
				</s:if>
				<s:else>
					<div class="botonGris02">Re-Asignar paquete</div>
				</s:else>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>

				<div class="fondoForm">
					<br />

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>3PL:</li>
						<li class="rformaTexto">
						<s:select name="str3PL" id="_str3PL" cssClass="campo" list="#session.SESION_LIST_3PL" 
										listKey="_3PLID" listValue="_3PLNombre" headerKey="" headerValue="-- SELECCIONAR --" 
										onchange="getRepartidores()"/>
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('str3PL') != null">
								<s:property value="getFieldErrors().get('str3PL')[0]" />
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Repartidor:</li>
						<li class="rformaTexto">
							<s:select name="strUserId" id="_strUserId" cssClass="campo" list="#session.SESION_LIST_REP" 
										listKey="usuarioId" listValue="usuarioNombre" headerKey="" headerValue="-- SELECCIONAR --" 
										/>
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('strUserId') != null">
								<s:property value="getFieldErrors().get('strUserId')[0]" />
							</s:if></li>
					</ul>



					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Guia:</li>
						<li class="rformaTexto">
							<input type="text" id="_strGuiaId"
							name="strGuiaId" class="campo" maxlength="30"
							onkeyup="this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,30);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('strGuiaId') != null">
								<s:property value="getFieldErrors().get('strGuiaId')[0]" />
								<script>
									document.getElementById('_strGuiaId').focus();
								</script>
							</s:if></li>
					</ul>

					<br />
				</div>
				<br>
			</div>

			<br />

			<div class="secBotones">
				<s:hidden name="strReAsig" id="_strReAsig"></s:hidden>
				<s:if test="strReAsig.trim().contains('ASIG')">
					<button class="botonRosaM" id="benviar" >Seleccionar</button>
				</s:if>
				<s:else>
					<button class="botonRosaM" id="breAsig" >Re-Asignar</button>
				</s:else>
				
			</div>

		</div>
	</s:form>
	
	

</body>
</html>