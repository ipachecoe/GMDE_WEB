<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ page import="com.liverpool.fourpl.helpers.json.service.JsonHelper"%>
<%@taglib  uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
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
		var page = 0;
		var pageRecrods = 50;
		var filterTriggerTimeOut;
		var tableFilter;

		document.addEventListener("DOMContentLoaded", function(){
	        $(".loader").fadeOut("slow");
	    });

		function consultarRuta() {
	    	$(".loader").fadeIn();
	    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-consultarRuta.action";
	    	document.getElementById('logisticRouteForm').enctype = "";
    		document.getElementById('logisticRouteForm').submit();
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
                    <li class="tituloDesktopRosa">Consultar ruta</li>
                </ul>
            </div>
            <div class="botonGris02M">Consultar ruta</div>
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
                    <span>Consulta ruta</span>
                </div>
                <div class="rps-obliga">
                    <span>* Datos obligatorios</span>
                </div>
                <div class="rps-form-body">
                    <div class="rps-container-botones">
                        <div class="rps-boton">
                            <button class="botonRosaM" id="bt_nuevo" type="button" onclick="consultarRuta()" >Consultar Ruta</button>
                        </div>
                    </div>
                    <div class="rsp-form-container-input-row">
                        <div class="renglonForma">
	                        <div class="lt14ngro rsp-form-input-label">
	                           <span class="lt13rojo">*</span>
	                           Tipo de entrega
	                        </div>
	                        <div class="rformaTexto rsp-form-input-field">
	                            <input  type="text" 
	                                    id="ipt_searchTipoEntrega" 
	                                    class="campo" 
	                                    name="tipoEntregaSelected" 
	                                    autocomplete="off" 
	                                    list="dl_tipoEntrega"
	                                    placeholder="-- SELECCIONA --"
	                            >
	                            <datalist id="dl_tipoEntrega">
	                                <s:iterator var="te" value="%{#attr.SESION_LST_TIPO_ENTREGA}" status="i">
	                                    <option value="${te.id}">${te.id} -> ${te.nombre}</option>
	                                </s:iterator>
	                            </datalist>
	                        </div>
                        </div>
                    </div>
                    <div class="rsp-form-container-input-row">
                        <div class="rsp-form-sub-container-input-col">
                            <div class="rsp-form-sub-container-title">
                                Origen
                            </div>
                            <div class="renglonForma">
                                <div class="lt14ngro rsp-form-input-label">
                                    <span class="lt13rojo">*</span>
                                    Centro:
                                </div>
                                <div class="rformaTexto rsp-form-input-field">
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
                                </div>
                                <div class="lt13rojo">
                                    <s:if test="getFieldErrors().get('err_centroRecibe') != null">
                                        <s:property value="getFieldErrors().get('err_centroRecibe')[0]" />
                                    </s:if>
                                </div>
                            </div>
                            <div class="renglonForma">
                                <div class="lt14ngro rsp-form-input-label">
                                    <span class="lt13rojo">*</span>
                                    CP:
                                </div>
                                <div class="rformaTexto rsp-form-input-field">
                                    <input  type="text" 
                                            id="ipt_searchCpOrigen" 
                                            class="campo" 
                                            name="cpSelectedOrigen" 
                                            autocomplete="off"  
                                            list="dl_cpOrigen" 
                                            placeholder="-- SELECCIONA --">
                                    <datalist id="dl_cpOrigen">
                                        <s:iterator var="cpOrigen" value="%{#attr.SESION_LST_CP}" status="i">
                                            <option value="${cpOrigen.cpID}">${cpOrigen.cpEstado} -> ${cpOrigen.cpID}</option>
                                        </s:iterator>
                                    </datalist>
                                </div>
                                <div class="lt13rojo">
                                    <s:if test="getFieldErrors().get('err_cp') != null">
                                        <s:property value="getFieldErrors().get('err_cp')[0]" />
                                    </s:if>
                                </div>
                            </div>
                        </div>
                        <div class="renglonForma">
                            <div class="lt14ngro rsp-form-input-label">
                                <span class="lt13rojo">*</span>
                                CP Destino:
                            </div>
                            <div class="rformaTexto rsp-form-input-field">
                                <input  type="text" 
                                        id="ipt_searchCpDestino" 
                                        class="campo" 
                                        name="cpSelectedDestino" 
                                        autocomplete="off"  
                                        list="dl_cpDestino" 
                                        placeholder="-- SELECCIONA --">
                                <datalist id="dl_cpDestino">
                                    <s:iterator var="cpDestino" value="%{#attr.SESION_LST_CP}" status="i">
                                        <option value="${cpDestino.cpID}">${cpDestino.cpEstado} -> ${cpDestino.cpID}</option>
                                    </s:iterator>
                                </datalist>
                            </div>
                            <div class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_cp') != null">
                                    <s:property value="getFieldErrors().get('err_cp')[0]" />
                                </s:if>
                            </div>
                        </div>
                    </div>
                    <div class="lr-container">
                        <s:iterator value="rutas" var="ruta" status="statusTrazo">
                            <div class="lr-container-header">
                                <div>
                                Tipo de entrega : ${ruta.key.tipoEntrega} 
                                </div>
                                <div>
                                |
                                </div>
                                <div>
                                Tipo de ruta : ${ruta.key.tipo}
                                </div>
                            </div>
                            <div class="lr-container-body">
                                <c:forEach var="trazo" items="${ruta.value}" varStatus="statusTrazo">
                                    <c:if test="${statusTrazo.index == 0}">
                                        <div class="lr-container-nodo">
                                            <div class="lr-nodo-header">
                                                Origen
                                            </div>
                                            <div class="lr-nodo-body">
                                                ${trazo.origen}
                                            </div>
                                        </div>
                                    </c:if>
                                    <c:if test="${statusTrazo.index > 0 && !statusTrazo.last}">
                                        <div class="lr-container-nodo">
                                            <div class="lr-nodo-header">
                                                Nodo ${statusTrazo.index}
                                            </div>
                                            <div class="lr-nodo-body">
                                                ${trazo.origen}
                                            </div>
                                        </div>
                                    </c:if>
                                    <c:if test="${statusTrazo.last}">
                                        <div class="lr-container-nodo">
                                            <div class="lr-nodo-header">
                                                Destino
                                            </div>
                                            <div class="lr-nodo-body">
                                                ${trazo.origen}
                                            </div>
                                        </div>
                                    </c:if>
                                </c:forEach>
                            </div>
                        </s:iterator>
                    </div>
                </div>
            </div>
            <br />
        </div>
    </s:form>
</body>
</html>