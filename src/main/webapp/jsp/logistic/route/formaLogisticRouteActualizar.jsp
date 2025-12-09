<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ page import="com.liverpool.fourpl.helpers.json.service.JsonHelper"%>
<!DOCTYPE html>
<html>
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
<script type="text/javascript" src="${pageContext.request.contextPath}/js/BrowserPrint-2.0.0.75.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/printZPL.js"></script>
<script type="text/javascript">
    var lisCentroRecibe = undefined;
	document.addEventListener("DOMContentLoaded", function() {
		$(".loader").fadeOut("slow");
	});
	$(window).load(function() {
	    $(".loader").fadeOut("slow");
	});
	function actualizarTrazo() {
    	$(".loader").fadeIn();
    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-actualizarTrazo.action";
    	document.getElementById('logisticRouteForm').enctype = "";
		document.getElementById('logisticRouteForm').submit();
    }
	function gotoTabla() {
    	$(".loader").fadeIn();
    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-initTable.action";
    	document.getElementById('logisticRouteForm').enctype = "";
		document.getElementById('logisticRouteForm').submit();
    }
    function onblurSelectedOption(event, dlInput){
    	if(!dlInput.value.includes("->") || !dlInput.value.startsWith(".") || !dlInput.value.endsWith(".")){
    		dlInput.value = "";
        }else{
        	lisCentroRecibe = dlInput.value; 
        }
    }
</script>
</head>
<body>
    <div class="loader"></div>
    <%@include file="/jsp/menu.jsp"%>

    <s:form name="logisticRouteForm" id="logisticRouteForm" namespace="/LogisticRoute" method="post" onsubmit="showLoader();">
        <div class="rps-container">

            <!-- título -->
            <div class="lt11grisD">
                <ul class="tituloDesktop">
                    <li>Log&iacute;stica</li>
                    <li>&nbsp;&gt;&nbsp;</li>
                    <li>Trazo</li>
                    <li>&nbsp;&gt;&nbsp;</li>
                    <li class="tituloDesktopRosa">Actualizar trazo</li>
                </ul>
            </div>

            <div class="botonGris02M">Actualizar trazo</div>

            <!-- Notificaciones -->
            <div class="rps-container-notification">
                <s:if test="getFieldErrors().get('errors') != null">
                    <div class="cuadroRojo" id="mi_msj_err">
                        <p><s:text name="getFieldErrors().get('errors')" /></p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
                    </div>
                </s:if>
                <s:if test="getFieldErrors().get('ok') != null">
                    <div class="cuadroVerde" id="mi_msj_ok">
                        <p><s:text name="getFieldErrors().get('ok')" /></p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
                    </div>
                </s:if>
            </div>

            <!-- formulario -->
            <div class="rps-container-form">
                <div class="rps-form-header">
                    <span>Actualizaci&oacute;n de trazo</span>
                </div>
                <div class="rps-obliga">
                    <span>* Datos obligatorios</span>
                </div>

				<div class="fondoForm">
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Centro
							que recibe:</li>
						<li class="rformaTexto"><input type="text"
							class="campo campo-readonly" name="centroRecibeSelected"
							readonly="readonly" tabindex="-1"
							value="<s:property value="#session.SESION_TRAZO_ACTUAL.centroRecibe"/>" />
						</li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro">CP:</li>
						<li class="rformaTexto"><input type="text"
							class="campo campo-readonly" name="cpSelected"
							readonly="readonly" tabindex="-1"
							value="<s:property value="#session.SESION_TRAZO_ACTUAL.cp"/>" />
						</li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro">Centro pivote:</li>
						<li class="rformaTexto"><input type="text"
							id="ipt_searchCentroPivote" class="campo"
							name="centroPivoteSelected" autocomplete="off"
							list="dl_centroPivote"
							value="<s:property value="#session.SESION_TRAZO_ACTUAL.centroPivote"/>" />
							<datalist id="dl_centroPivote">
								<s:iterator var="centro" value="%{#attr.SESION_LST_CENTROS}">
									<option value="${centro.centroId}">${centro.centroEmpresa}
										-> ${centro.centroNombre}</option>
								</s:iterator>
							</datalist></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo de
							entrega:</li>
						<li class="rformaTexto"><input type="text"
							id="ipt_tipoEntregaSelected" class="campo"
							name="tipoEntregaSelected" autocomplete="off"
							list="dl_tipoEntrega"
							value="<s:property value="#session.SESION_TRAZO_ACTUAL.tipoEntrega"/>" />
							<datalist id="dl_tipoEntrega">
								<s:iterator var="te" value="%{#attr.SESION_LST_TIPO_ENTREGA}">
									<option value="${te.id}">${te.id}-> ${te.nombre}</option>
								</s:iterator>
							</datalist></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">Circuito Activo:</li>
						<li class="rformaTexto"><s:checkbox name="circuitoActivo"
								value="%{#session.SESION_TRAZO_ACTUAL.circuitoActivo}" /></li>
					</ul>
					<div class="rps-container-botones">
						<div class="rps-boton">
							<button class="botonGrisM" type="button" onclick="gotoTabla();">Regresar</button>
						</div>
						<div class="rps-boton">
							<button class="botonRosaM" type="button"
								onclick="actualizarTrazo();">Actualizar trazo</button>
						</div>
					</div>
				</div>
			</div>
            <br/>
        </div>
    </s:form>
</body>
</html>