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
		document.addEventListener("contextmenu", function(e){
		    e.preventDefault();
		}, false);
	</script>

	<style>
	#sig-canvas {
		border: 2px dotted #CCCCCC;
		border-radius: 5px;
		cursor: crosshair;
	}
	</style>
</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menuSinLogout.jsp"%>

	<s:form id="formEntrega" action="entregar-entregarGuiaConfirm" namespace="/Paqueteria"  method="post" onsubmit="return loadFirma();" >
		<!--section id="content" -->
				
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Entrega</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Entrega de Paqueter&iacute;a</div>
		
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('msg_ok') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p><s:text name="getFieldErrors().get('msg_ok')"></s:text></p>
				<img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
					onclick="cerrar('mi_msj_ok');">
			</div>
			</s:if>
			<s:if test="getFieldErrors().get('msg_err') != null">
			<div class="cuadroRojo" id="mi_msj_err">
				<p><s:text name="getFieldErrors().get('msg_err')"></s:text></p>
				<img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
					onclick="cerrar('mi_msj_err');">
			</div>			
			</s:if>
			<s:if test="getFieldErrors().get('msg_war') != null">
			<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('msg_war')"></s:text></p>
			<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>
			
			<div class="area2">
				<div class="botonGris02">Entrega de Paqueter&iacute;a</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
				
				<div class="fondoForm">
		    		<br/>
		    		<%-- <s:bean name="com.liverpool.fourpl.beans.EntregaGuia" var="entregaGuia" />
		    		<s:hidden name="entregaGuia.guiaEstatus.centroID"></s:hidden>
					<s:hidden name="entregaGuia.guiaEstatus.centroEmpresa"></s:hidden> --%>
					<s:hidden name="strGuiaId"></s:hidden>
					<s:hidden name="strEmp"></s:hidden>
					<s:hidden name="strCentro"></s:hidden>
					<s:hidden name="str3PL"></s:hidden>
		    		<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Gu&iacute;a:</li>
						<li class="rformaTexto">
							<s:text name="entregaGuia.guiaEstatus.guiaID" />
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Identificaci&oacute;n:</li>
						<li class="rformaTexto">
							<s:textfield type="text" id="_strIdentif" name="strIdentif" cssClass="campo" maxlength="40" onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);"></s:textfield>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('_strIdentif') != null"><s:property value="getFieldErrors().get('_strIdentif')[0]"/><script>document.getElementById('_strIdentif').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Persona que recibe:</li>
						<li class="rformaTexto">
							<s:textfield type="text" id="_strPersona" name="strPersona" cssClass="campo" maxlength="40" onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);"></s:textfield>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('_strPersona') != null"><s:property value="getFieldErrors().get('_strPersona')[0]"/><script>document.getElementById('_strIdentif').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Parentesco:</li>
						<li class="rformaTexto">
							<s:textfield type="text" id="_strParentesco" name="strParentesco" cssClass="campo" maxlength="40" onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);"></s:textfield>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('_strParentesco') != null"><s:property value="getFieldErrors().get('_strParentesco')[0]"/><script>document.getElementById('_strIdentif').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Firma:</li>
						<li class="rformaTexto">
							<s:hidden name="strFirma64" id="strFirma64" />
							<canvas id="sig-canvas" width="390" height="200" ></canvas>
							<br>
							<br>
							<br>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('sig-canvas') != null"><s:property value="getFieldErrors().get('sig-canvas')[0]"/><script>document.getElementById('sig-canvas').focus();</script></s:if>
						</li>
					</ul>
		    		
		    		<br/>
		    		<br/>
		    		<br/>
		    		<br/>
		    		<br/>
		    		<br/>
		    		<br/>
		    		<br/>
					&nbsp;<a class="lt13rosa">Evidencia visita</a>
					<br/>
					
				</div>
				
				<br>	
			</div>
			
			<br/>
			
			<div class="secBotones">
				<button class="botonGris03RegresaM" id="cancelar" type="button" onclick="regresarEntOk('showDetail');">Regresar</button>
				<button class="botonRosaM" id="benviar" >Entregar</button>
				<input type="file" accept="image/*" id="selectedFile" capture="camera" onchange="loadFile(event)" style="display: none;">
				<button type="button" class="botonGris03DescargaM" id="bdescargar" onclick="document.getElementById('selectedFile').click();">Tomar Foto</button>
				<input type="hidden" id="strImg64" name="strImg64" value="">
				<button type="button" class="botonGris03DescargaM" id="sig-clearBtn" >Limpiar Firma</button>
			</div>
				
	</div>
	</s:form>
	<script src="${pageContext.request.contextPath}/jsp/app3pl/js/entrega.js"></script>
	<script>
		document.getElementById('sig-canvas').addEventListener('touchmove', function (event) { 
	  		event.preventDefault();
		},{passive: false});
	  var loadFile = function(event) {
	    var reader = new FileReader();
	    reader.onload = function(){    
	        document.getElementById('strImg64').value = reader.result;
	    };
	    reader.readAsDataURL(event.target.files[0]);
	  };
	  function regresarEntOk(vista){
			document.getElementById('formEntrega').action = 'entregar-'+vista+'.action';
			document.getElementById('formEntrega').submit();
		}
		
	</script>
	<script type="text/javascript">
	$(document).ready(function () {
	    $('body').bind('cut copy paste', function (e) {
	        e.preventDefault();
	    });	   
	});
	</script>
</body>
</html>