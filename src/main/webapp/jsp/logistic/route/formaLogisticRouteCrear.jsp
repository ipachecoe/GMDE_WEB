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
	function crearTrazo() {
    	$(".loader").fadeIn();
    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-crearTrazo.action";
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
    <s:form name="logisticRouteForm" id="logisticRouteForm" action="logisticRoute-initConsulta" namespace="/LogisticRoute" method="post" onsubmit="showLoader();">
        <!--section id="content" -->
        <div class="rps-container">
            <!-- titulo desktop -->
            <div class="lt11grisD">
                <ul class="tituloDesktop">
                    <li>Log&iacute;stica
                    <li>
                    <li>&nbsp;&gt;&nbsp;</li>
                    <li>Trazo</li>
                    <li>
                    <li>&nbsp;&gt;&nbsp;</li>
                    <li class="tituloDesktopRosa">Crear trazo</li>
                </ul>
            </div>
            <div class="botonGris02M">Crear trazo</div>
            <!-- notificaciones -->
            <div class="rps-container-notification">
                <s:if test="getFieldErrors().get('errors') != null">
                    <div class="cuadroRojo" id="mi_msj_err">
                        <p>
                            <s:text name="getFieldErrors().get('errors')"></s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
                    </div>
                </s:if>
                <s:if test="getFieldErrors().get('ok') != null">
                    <div class="cuadroVerde" id="mi_msj_ok">
                        <p>
                            <s:text name="getFieldErrors().get('ok')"></s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
                    </div>
                </s:if>
                <s:if test="getFieldErrors().get('warning') != null">
                    <div class="cuadroAmarillo" id="mi_msj_war">
                        <p>
                            <s:text name="getFieldErrors().get('warning')"></s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');">
                    </div>
                </s:if>
            </div>
            <div class="rps-container-form">
                <div class="rps-form-header">
                    <span>Creaci&oacute;n de trazo</span>
                </div>
                <div class="rps-obliga">
                    <span>* Datos obligatorios</span>
                </div>
                <div class="fondoForm">
                    <ul class="renglonForma">
                        <li class="lt14ngro">
                            <span class="lt13rojo">*</span>
                            Centro que recibe:
                        </li>
                        <li class="rformaTexto">
                            <input  type="text" 
                                    id="ipt_searchCentroRecibe" 
                                    class="campo" 
                                    name="centroRecibeSelected" 
                                    autocomplete="off" 
                                    list="dl_centroRecibe"
                                    placeholder="-- SELECCIONA --"
                            >
                            <datalist id="dl_centroRecibe" >
                                <s:iterator var="centro" value="%{#attr.SESION_LST_CENTROS}" status="i">
                                    <option value="${centro.centroId}">${centro.centroEmpresa} -> ${centro.centroNombre}</option>
                                </s:iterator>
                            </datalist>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_centroRecibe') != null">
                                <s:property value="getFieldErrors().get('err_centroRecibe')[0]" />
                            </s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro">
                            CP:
                        </li>
                        <li class="rformaTexto">
                            <input  type="text" 
                                    id="ipt_searchCp" 
                                    class="campo" 
                                    name="cpSelected" 
                                    autocomplete="off"  
                                    list="dl_cp" 
                                    placeholder="-- SELECCIONA --">
                            <datalist id="dl_cp">
                                <s:iterator var="cp" value="%{#attr.SESION_LST_CP}" status="i">
                                    <option value="${cp.cpID}">${cp.cpEstado} -> ${cp.cpID}</option>
                                </s:iterator>
                            </datalist>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_cp') != null">
                                <s:property value="getFieldErrors().get('err_cp')[0]" />
                            </s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro">
                            Circuito Activo:
                        </li>
                        <li class="rformaTexto">
                            <s:checkbox name="circuitoActivo" value="%{circuitoActivo}"></s:checkbox>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro">
                            Centro circuito:
                        </li>
                        <li class="rformaTexto">
                            <input  type="text" 
                                    id="ipt_searchCentroCircuito" 
                                    class="campo" 
                                    name="centroCircuitoSelected" 
                                    autocomplete="off" 
                                    list="dl_centroCircuito"  
                                    placeholder="-- SELECCIONA --" >
                                    
                            <datalist id="dl_centroCircuito">
                                <s:iterator var="centro" value="%{#attr.SESION_LST_CENTROS}" status="i">
                                    <option value="${centro.centroId}">${centro.centroEmpresa} -> ${centro.centroNombre}</option>
                                </s:iterator>
                            </datalist>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_centroCircuito') != null">
                                <s:property value="getFieldErrors().get('err_centroCircuito')[0]" />
                            </s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro">
                            Centro pivote:
                        </li>
                        <li class="rformaTexto">
                            <input  type="text" 
                                    id="ipt_searchCentroPivote" 
                                    class="campo" 
                                    name="centroPivoteSelected" 
                                    autocomplete="off"  
                                    list="dl_centroPivote" 
                                    placeholder="-- SELECCIONA --" >
                                    
                            <datalist id="dl_centroPivote">
                                <s:iterator var="centro" value="%{#attr.SESION_LST_CENTROS}" status="i">
                                    <option value="${centro.centroId}">${centro.centroEmpresa} -> ${centro.centroNombre}</option>
                                </s:iterator>
                            </datalist>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_centroPivote') != null">
                                <s:property value="getFieldErrors().get('err_centroPivote')[0]" />
                            </s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro">
                            <span class="lt13rojo">*</span>
                            Tipo de entrega:
                        </li>
                        <li class="rformaTexto">
                            <input  type="text" 
                                    id="ipt_tipoEntregaSelected" 
                                    class="campo" 
                                    name="tipoEntregaSelected" 
                                    autocomplete="off"  
                                    list="dl_tipoEntrega" 
                                    placeholder="-- SELECCIONA --" >
                                    
                            <datalist id="dl_tipoEntrega">
                                <s:iterator var="te" value="%{#attr.SESION_LST_TIPO_ENTREGA}" status="i">
                                    <option value="${te.id}">${te.id} -> ${te.nombre}</option>
                                </s:iterator>
                            </datalist>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_tipoEntrega') != null">
                                <s:property value="getFieldErrors().get('err_tipoEntrega')[0]" />
                            </s:if>
                        </li>
                    </ul>
                    <div class="rps-container-botones">
                        <div class="rps-boton">
                            <button class="botonGrisM" id="bt_back" type="button" onclick="gotoTabla();">Regresar</button>
                        </div>
                        <div class="rps-boton">
                            <button class="botonRosaM" id="bt_nuevo" type="button" onclick="crearTrazo();">Crear trazo</button>
                        </div>
                    </div>
                </div>
            </div>
            <br />
        </div>
    </s:form>
</body>
</html>