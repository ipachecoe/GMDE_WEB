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
<script type="text/javascript">
	$(window).load(function() {
		$(".loader").fadeOut("slow");
	});
</script>
<style>
@media screen and (max-device-width: 767px) {
	td:nth-of-type(1):before {
		content: "Domingo";
	}
	td:nth-of-type(2):before {
		content: "Lunes";
	}
	td:nth-of-type(3):before {
		content: "Martes";
	}
	td:nth-of-type(4):before {
		content: "Mi&eacute;rcoles";
	}
	td:nth-of-type(5):before {
		content: "Jueves";
	}
	td:nth-of-type(6):before {
		content: "Viernes";
	}
	td:nth-of-type(7):before {
		content: "S&aacute;bado";
	}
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
                <li>Configurar
                <li>
                <li>&nbsp;&gt;&nbsp;</li>
                <li class="tituloDesktopRosa">Capacidades Geo</li>
            </ul>
        </div>
        <div class="botonGris02M">Configuraci&oacute;n de Capacidades</div>
        <!-- notificaciones -->
        <s:if test="getFieldErrors().get('OK') != null">
            <div class="cuadroVerde" id="mi_msj_ok">
                <p>
                    <s:text name="getFieldErrors().get('OK')">
                    </s:text>
                </p>
                <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
            </div>
        </s:if>
        <s:if test="getFieldErrors().get('errors') != null">
            <div class="cuadroRojo" id="mi_msj_err">
                <p>
                    <s:text name="getFieldErrors().get('errors')"></s:text>
                </p>
                <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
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
        <s:form id="form_capac" action="capacgeoNEW-saveCapacidadesStd" namespace="/Config" onsubmit="showLoader();" method="post">
            <div class="area2">
                <div class="botonGris02">Configuraci&oacute;n de Capacidades Est&aacute;ndar</div>
                <div class="resultadoFactura" id="cresumenFacturaEmitida">
                    <span class="resultadoHeader">
                        <s:text name="#session.SESION_3PL" />
                    </span>
                </div>
                <div class="fondoForm">
                    <br>
                    <div id="secTabla" class="capaTablaResp">
                        <table role="table" id="genericTable" class="tablaResp capacidad-tabla" style="margin-top: 3em">
                            <thead role="rowgroup">
                                <tr role="row" class="leyendaPagsD" style="background-color: #E10098">
                                    <td>&nbsp;</td>
                                    <th style="color: white;" role="columnheader">Domingo</th>
                                    <th style="color: white;" role="columnheader">Lunes</th>
                                    <th style="color: white;" role="columnheader">Martes</th>
                                    <th style="color: white;" role="columnheader">Mi&eacute;rcoles</th>
                                    <th style="color: white;" role="columnheader">Jueves</th>
                                    <th style="color: white;" role="columnheader">Viernes</th>
                                    <th style="color: white;" role="columnheader">S&aacute;bado</th>
                                </tr>
                            </thead>
                            <tbody role="rowgroup">
                                <s:hidden name="capacidadStd.empresa" />
                                <s:hidden name="capacidadStd.centro" />
                                <s:hidden name="capacidadStd._3plid" />
                                <s:hidden name="strIdCompuesto" />
                                <s:hidden name="hubCentro3PLBean.hubId" />
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Es un apartado de venta para no sobreofertar gu&iacute;as (Se descuenta de tu capacidad instalada diaria) HD0D</span>
                                        </div>
                                        Guias seguridad mismo día HD0D
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegDomHD0D" id="_capSegDomHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegDomHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegDomHD0D" />
                                            <s:hidden name="capacidadStd.capSegDomHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegLunHD0D" id="_capSegLunHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegLunHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(2)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegLunHD0D" />
                                            <s:hidden name="capacidadStd.capSegLunHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegMarHD0D" id="_capSegMarHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegMarHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(3)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegMarHD0D" />
                                            <s:hidden name="capacidadStd.capSegMarHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegMieHD0D" id="_capSegMieHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegMieHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(4)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegMieHD0D" />
                                            <s:hidden name="capacidadStd.capSegMieHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegJueHD0D" id="_capSegJueHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegJueHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(5)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegJueHD0D" />
                                            <s:hidden name="capacidadStd.capSegJueHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegVieHD0D" id="_capSegVieHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegVieHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(6)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegVieHD0D" />
                                            <s:hidden name="capacidadStd.capSegVieHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegSabHD0D" id="_capSegSabHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegSabHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(7)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegSabHD0D" />
                                            <s:hidden name="capacidadStd.capSegSabHD0D" />
                                        </s:else>
                                    </td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Es un apartado de venta para no sobreofertar gu&iacute;as (Se descuenta de tu capacidad instalada diaria) HD1D</span>
                                        </div>
                                        Gu&iacute;as seguridad siguiente dia HD1D
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegDomHD1D" id="_capSegDomHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegDomHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegDomHD1D" />
                                            <s:hidden name="capacidadStd.capSegDomHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegLunHD1D" id="_capSegLunHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegLunHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(2)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegLunHD1D" />
                                            <s:hidden name="capacidadStd.capSegLunHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegMarHD1D" id="_capSegMarHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegMarHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(3)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegMarHD1D" />
                                            <s:hidden name="capacidadStd.capSegMarHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegMieHD1D" id="_capSegMieHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegMieHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(4)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegMieHD1D" />
                                            <s:hidden name="capacidadStd.capSegMieHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegJueHD1D" id="_capSegJueHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegJueHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(5)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegJueHD1D" />
                                            <s:hidden name="capacidadStd.capSegJueHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegVieHD1D" id="_capSegVieHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegVieHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(6)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegVieHD1D" />
                                            <s:hidden name="capacidadStd.capSegVieHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSegSabHD1D" id="_capSegSabHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSegSabHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(7)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSegSabHD1D" />
                                            <s:hidden name="capacidadStd.capSegSabHD1D" />
                                        </s:else>
                                    </td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Disponibilidad de gu&iacute;as para generar con fecha compromiso de entrega HD0D y ofertar a la caja de FEE</span>
                                        </div>
                                        Capacidad mismo d&iacute;a 
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capDomHD0D" id="_capDomHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capDomHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(1)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capDomHD0D" />
                                            <s:hidden name="capacidadStd.capDomHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capLunHD0D" id="_capLunHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capLunHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(2)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capLunHD0D" />
                                            <s:hidden name="capacidadStd.capLunHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capMarHD0D" id="_capMarHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capMarHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(3)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capMarHD0D" />
                                            <s:hidden name="capacidadStd.capMarHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capMieHD0D" id="_capMieHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capMieHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(4)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capMieHD0D" />
                                            <s:hidden name="capacidadStd.capMieHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capJueHD0D" id="_capJueHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capJueHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(5)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capJueHD0D" />
                                            <s:hidden name="capacidadStd.capJueHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capVieHD0D" id="_capVieHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capVieHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(6)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capVieHD0D" />
                                            <s:hidden name="capacidadStd.capVieHD0D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSabHD0D" id="_capSabHD0D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSabHD0D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(7)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSabHD0D" />
                                            <s:hidden name="capacidadStd.capSabHD0D" />
                                        </s:else>
                                    </td>
                                </tr>
                                 <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Disponibilidad de gu&iacute;as para generar con fecha compromiso de entrega HD0D y ofertar a la caja de FEE</span>
                                        </div>
                                        Capacidad del d&iacute;a siguiente
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capDomHD1D" id="_capDomHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capDomHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(1)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capDomHD1D" />
                                            <s:hidden name="capacidadStd.capDomHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capLunHD1D" id="_capLunHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capLunHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(2)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capLunHD1D" />
                                            <s:hidden name="capacidadStd.capLunHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capMarHD1D" id="_capMarHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capMarHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(3)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capMarHD1D" />
                                            <s:hidden name="capacidadStd.capMarHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capMieHD1D" id="_capMieHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capMieHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(4)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capMieHD1D" />
                                            <s:hidden name="capacidadStd.capMieHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capJueHD1D" id="_capJueHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capJueHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(5)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capJueHD1D" />
                                            <s:hidden name="capacidadStd.capJueHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capVieHD1D" id="_capVieHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capVieHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(6)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capVieHD1D" />
                                            <s:hidden name="capacidadStd.capVieHD1D" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.capSabHD1D" id="_capSabHD1D" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.capSabHD1D})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(7)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.capSabHD1D" />
                                            <s:hidden name="capacidadStd.capSabHD1D" />
                                        </s:else>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                    <br>
                    <br>
                </div>
                <br>
            </div>
            <br>
            <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                <div class="secBotones">
                    <button class="botonRosaM" id="benviar">Guardar</button>
                </div>
            </s:if>
        </s:form>
        <s:form id="returFrm" action="capacgeoNEW-getCapacidadCentro.action" namespace="/Config">
            <s:hidden name="strIdCompuesto" />
            <div class="btnBack">
                <button style="float:left" class="botonRosaM" type="submit">Regresar</button>
            </div>
        </s:form>
    </div>
</body>
</html>