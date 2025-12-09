<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ page import="com.liverpool.fourpl.helpers.json.service.JsonHelper"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta http-equiv="Expires" content="never">
<meta http-equiv="CACHE-CONTROL" content="Private">
<title>4PL Liverpool</title>

<!-- Estilos -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">

<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>

<script type="text/javascript">
$(document).ready(function() {
    $(".loader").fadeOut("slow");

    var rowsPerPage = 10;
    var rows = $("#eventosTable tbody tr");
    var totalRows = rows.length;
    var totalPages = Math.ceil(totalRows / rowsPerPage);
    var currentPage = 0;

    function showPage(page) {
        rows.hide();
        rows.slice(page * rowsPerPage, (page + 1) * rowsPerPage).show();
        $("#navPage").text((page + 1) + " / " + totalPages);
        toggleNav();
    }

    function toggleNav() {
        if (currentPage === 0) {
            $("#navBefore img").css("opacity", "0.4").css("pointer-events", "none");
        } else {
            $("#navBefore img").css("opacity", "1").css("pointer-events", "auto");
        }

        if (currentPage >= totalPages - 1) {
            $("#navNext img").css("opacity", "0.4").css("pointer-events", "none");
        } else {
            $("#navNext img").css("opacity", "1").css("pointer-events", "auto");
        }
    }

    window.nextPage = function() {
        if (currentPage + 1 < totalPages) {
            currentPage++;
            showPage(currentPage);
        }
    }

    window.beforePage = function() {
        if (currentPage > 0) {
            currentPage--;
            showPage(currentPage);
        }
    }

    showPage(currentPage);
});

function gotoTrazoTable() {
    $(".loader").fadeIn();
    var form = document.getElementById('logisticRouteForm');
    form.action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-initTable.action";
    form.submit();
}
</script>

<style>
#wrapper {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 10px;
    gap: 10px;
}

</style>
</head>

<body>
<div class="loader"></div>
<%@ include file="/jsp/menu.jsp"%>

<s:form name="logisticRouteForm" id="logisticRouteForm"
        action="logisticRoute-showEventosTrazo"
        namespace="/LogisticRoute"
        method="post"
        onsubmit="showLoader();">

    <div class="rps-container">

        <!-- Titulo -->
        <div class="lt11grisD">
            <ul class="tituloDesktop">
                <li>Logistica</li>
                <li>&nbsp;&gt;&nbsp;</li>
                <li>Trazo</li>
                <li>&nbsp;&gt;&nbsp;</li>
                <li class="tituloDesktopRosa">Eventos</li>
            </ul>
        </div>

        <div class="botonGris02M">Eventos de trazo logistico</div>

        <!-- Notificaciones -->
        <div class="rps-container-notification">
            <s:if test="getFieldErrors().get('errors') != null">
                <div class="cuadroRojo" id="mi_msj_err">
                    <p><s:text name="getFieldErrors().get('errors')"/></p>
                    <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
                </div>
            </s:if>
            <s:if test="getFieldErrors().get('ok') != null">
                <div class="cuadroVerde" id="mi_msj_ok">
                    <p><s:text name="getFieldErrors().get('ok')"/></p>
                    <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
                </div>
            </s:if>
        </div>

        <!-- Tabla -->
        <div class="rps-container-form">
            <div class="rps-form-header">
                    <span>Eventos de trazo</span>
                </div>
                  <br/>
            <table id="eventosTable" role="table" class="rps-table">
                <thead>
                <tr class="leyendaPagsD">
                    <th>Locacion que recibe</th>
                    <th>Evento</th>
                    <th>Descripcion</th>
                    <th>Fecha</th>
                    <th>Usuario</th>
                </tr>
                </thead>
                <tbody>
                <s:iterator value="#session.SESION_EVENTOS_TRAZO" var="evento">
                    <tr class="renglonRegistro">
                        <td class="renglonCelda textAlignLeft"><s:property value="#evento.centroId"/></td>
                        <td class="renglonCelda textAlignLeft"><s:property value="#evento.tipo"/></td>
                        <td class="renglonCelda textAlignLeft"><s:property value="#evento.request"/></td>
                        <td class="renglonCelda textAlignCenter"><s:property value="#evento.fechaCreacion"/></td>
                        <td class="renglonCelda textAlignLeft"><s:property value="#evento.usuarioId"/></td>
                    </tr>
                </s:iterator>
                </tbody>
            </table>

            <div id="wrapper">
                <div id="navBefore"><img src="${pageContext.request.contextPath}/img/navbefore.png" onclick="beforePage()"></div>
                <div id="navPage"></div>
                <div id="navNext"><img src="${pageContext.request.contextPath}/img/navnext.png" onclick="nextPage()"></div>
            </div>
        </div>

        <div class="rps-container-botones">
            <div class="rps-boton">
                <button class="botonGrisM" id="bt_regresar" type="button" onclick="gotoTrazoTable();">
                    Regresar a trazos
                </button>
            </div>
        </div>

    </div>
</s:form>
</body>
</html>
