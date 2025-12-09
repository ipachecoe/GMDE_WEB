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
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>    
			
	<script type="text/javascript">$(window).load(function() { $(".loader").fadeOut("slow"); });</script>
	<script type="text/javascript">
		$(document).ready(function(){
			$('#form_tiposervicioedit').on('keyup keypress', function(e) {
			  var keyCode = e.keyCode || e.which;
			  if (keyCode === 13) { 
			    e.preventDefault();
			    return false;
			  }
			});	
		});
		
		function editarTipoServicio() {
			$(".loader").fadeIn();
			document.getElementById('form_tiposervicioedit').action = "${pageContext.request.contextPath}/Config/tiposervicio-tipoServicioEdit.action";
			document.getElementById('form_tiposervicioedit').submit();
		}
		
		function crearTipoServicio() {
			$(".loader").fadeIn();
			document.getElementById('form_tiposervicioedit').action = "${pageContext.request.contextPath}/Config/tiposervicio-tipoServicioCreate.action";
			document.getElementById('form_tiposervicioedit').submit();
		}
		
		function goBack() {
			$(".loader").fadeIn();
			document.getElementById('form_tiposervicioedit').action = "${pageContext.request.contextPath}/Config/tiposervicio-initTipoServicio.action";
			document.getElementById('form_tiposervicioedit').submit();
		}
	</script>
	
	<style>
		@media screen and (max-device-width: 767px) {
			td:nth-of-type(1):before { content: "Centro"; }
			td:nth-of-type(2):before { content: "Fecha Recolección"; }
			td:nth-of-type(3):before { content: "3PL"; }	
			td:nth-of-type(4):before { content: "No.Guia"; }
			td:nth-of-type(5):before { content: "Importe Reclamado"; }
			td:nth-of-type(6):before { content: "Importe Recuperado"; }
			td:nth-of-type(7):before { content: "Tipo Incidencia"; }
			td:nth-of-type(8):before { content: "Descripcion"; }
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
				<li>Configurar<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Tipo de Servicio</li>
			</ul>
		</div>
	
		<div class="botonGris02M">Edici&oacute;n Tipo de Servicio</div>
		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
			<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
			</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
		    </div>
		</s:if>
			
		<s:if test="getFieldErrors().get('errors') != null">
			<div class="cuadroRojo" id="mi_msj_err"> 
			<p><s:text name="getFieldErrors().get('errors')"></s:text></p>
			 <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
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
		
		
		<s:form id="form_tiposervicioedit" action="tiposervicio-tipoServicioEdit"  namespace="/Config"  method="post" onsubmit="showLoader();"> 	
			<div class="area2">
				<div class="botonGris02">
					<s:if test="creacion"> Nuevo Tipo de Servicio </s:if>
					<s:else> Edici&oacute;n Tipo de Servicio </s:else>
				</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>	

				<div class="fondoForm">
	    			<br><br>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Nombre:</li>
						<li class="rformaTexto">
							<input type="hidden" name="tipoServicioSelected.tipoServicioId" name="tipoServicioSelected.tipoServicioId" 
								value="${tipoServicioSelected.tipoServicioId}">
							<input type="text" name="tipoServicioSelected.tipoServicioNombre" class="campo"
							value="${tipoServicioSelected.tipoServicioNombre}"
							maxlength="15" id="_nombre" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,15);" onkeypress="return onlyAlfaNumerics(event);" />
						</li>
							<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_nombreTipoServ') != null">
								<s:property value="getFieldErrors().get('err_nombreTipoServ')[0]" />
								<script>
									document.getElementById('err_nombreTipoServ').focus();
								</script>
							</s:if></li>
					</ul>	
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Estatus:</li>
						<li class="rformaTexto">
						<s:select name="tipoServicioSelected.estatus"
								id="_nombre" cssClass="campo" list="listEstatus" listKey="id"
								listValue="value" headerKey=""
								headerValue="-- SELECCIONAR --" 
								value="%{tipoServicioSelected.{estatus}}"
								disabled="%{creacion}"/>
								
						</li>
							<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_estatusTipoServ') != null">
								<s:property value="getFieldErrors().get('err_estatusTipoServ')[0]" />
								<script>
									document.getElementById('err_estatusTipoServ').focus();
								</script>
							</s:if></li>
					</ul>			
					<br>
		    		<br>
				</div>	
				<br>				
			</div>
			<br>
			
			<div class="secBotones">	
				<s:if test="creacion"> <button class="botonRosaM" id="bt_crear" type="button" onClick="crearTipoServicio()">Crear</button> </s:if>
				<s:else> <button class="botonRosaM" id="bt_editar" type="button" onClick="editarTipoServicio()">Editar</button> </s:else>
				<button class="botonGris03DescargaM" id="bt_regresar" type="button" onClick="goBack()">Regresar</button>					
			</div>
		</s:form>
	</div>	
</body>
</html>