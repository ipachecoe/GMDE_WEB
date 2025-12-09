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
                <li class="tituloDesktopRosa">Capacidades MKP Geo</li>
            </ul>
        </div>
        <div class="botonGris02M">Configuraci&oacute;n de Capacidades MKP</div>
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
        <s:form id="form_capac" action="capacgeomkp-saveCapacidadesStd" namespace="/Config" onsubmit="showLoader();" method="post">
            <div class="area2">
                <div class="botonGris02">Configuraci&oacute;n de Capacidades MKP Est&aacute;ndar</div>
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
                                <tr role="row" class="leyendaPagsD">
                                    <td>&nbsp;</td>
                                    <th role="columnheader">Domingo</th>
                                    <th role="columnheader">Lunes</th>
                                    <th role="columnheader">Martes</th>
                                    <th role="columnheader">Mi&eacute;rcoles</th>
                                    <th role="columnheader">Jueves</th>
                                    <th role="columnheader">Viernes</th>
                                    <th role="columnheader">S&aacute;bado</th>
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
                                            <span class="tooltiptext">Son las gu&iacute;as que se apartan para no ofertar mismo d&iacute;a HD0D</span>
                                        </div>
                                        Capacidad asegurada
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcSeg1" id="_porcSeg1" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcSeg1})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcSeg1" />
                                            <s:hidden name="capacidadStd.porcSeg1" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcSeg2" id="_porcSeg2" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcSeg2})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(2)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcSeg2" />
                                            <s:hidden name="capacidadStd.porcSeg2" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcSeg3" id="_porcSeg3" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcSeg3})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(3)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcSeg3" />
                                            <s:hidden name="capacidadStd.porcSeg3" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcSeg4" id="_porcSeg4" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcSeg4})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(4)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcSeg4" />
                                            <s:hidden name="capacidadStd.porcSeg4" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcSeg5" id="_porcSeg5" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcSeg5})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(5)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcSeg5" />
                                            <s:hidden name="capacidadStd.porcSeg5" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcSeg6" id="_porcSeg6" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcSeg6})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(6)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcSeg6" />
                                            <s:hidden name="capacidadStd.porcSeg6" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcSeg7" id="_porcSeg7" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcSeg7})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updatePS(7)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcSeg7" />
                                            <s:hidden name="capacidadStd.porcSeg7" />
                                        </s:else>
                                    </td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Disponibilidad de gu&iacute;as para generar con fecha compromiso de entrega, HD1D y ofertar a la caja de FEE</span>
                                        </div>
                                        Capacidad del d&iacute;a siguiente
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcDs1" id="_porcDs1" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcDs1})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(1)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcDs1" />
                                            <s:hidden name="capacidadStd.porcDs1" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcDs2" id="_porcDs2" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcDs2})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(2)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcDs2" />
                                            <s:hidden name="capacidadStd.porcDs2" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcDs3" id="_porcDs3" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcDs3})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(3)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcDs3" />
                                            <s:hidden name="capacidadStd.porcDs3" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcDs4" id="_porcDs4" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcDs4})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(4)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcDs4" />
                                            <s:hidden name="capacidadStd.porcDs4" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcDs5" id="_porcDs5" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcDs5})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(5)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcDs5" />
                                            <s:hidden name="capacidadStd.porcDs5" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcDs6" id="_porcDs6" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcDs6})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(6)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcDs6" />
                                            <s:hidden name="capacidadStd.porcDs6" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.porcDs7" id="_porcDs7" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.porcDs7})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
                                                onchange="updateDS(7)" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.porcDs7" />
                                            <s:hidden name="capacidadStd.porcDs7" />
                                        </s:else>
                                    </td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Capacidad total disponible para generaci&oacute;n de gu&iacute;as</span>
                                        </div>
                                        Capacidad instalada est&aacute;ndar
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.cap1" id="_cap1" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap1}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.cap1" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.cap2" id="_cap2" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap2}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.cap2" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.cap3" id="_cap3" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap3}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.cap3" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.cap4" id="_cap4" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap4}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.cap4" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.cap5" id="_cap5" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap5}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.cap5" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.cap6" id="_cap6" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap6}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.cap6" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
                                            <s:textfield name="capacidadStd.cap7" id="_cap7" cssClass="campo" style="width: 60px !important; text-align:right"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap7}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <s:text name="capacidadStd.cap7" />
                                        </s:else>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="color: red" colspan="8">
                                        <div style="margin-top: 1em">
                                            La capacidad diaria es la resta entre la capacidad instalada y la capacidad asegurada
                                        </div>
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
    </div>
</body>
</html>