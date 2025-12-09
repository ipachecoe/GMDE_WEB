<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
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
	$(window).load(function() {
		$(".loader").fadeOut("slow");
	});
	function updateFlag(count) {
		document.getElementById('_covr' + count).value = "1";
	}
	function updatePS(count) {
		document.getElementById('_covr' + count).value = "1";
	}
	function updateDS(count) {
		document.getElementById('_covr' + count).value = "1";
	}
	function getWeekBefore() {
		$(".loader").fadeIn();
		document.getElementById('form_capac').action = 'capacgeomkp-getWeekBefore.action';
		document.getElementById('form_capac').submit();
	}
	function getWeekNext() {
		$(".loader").fadeIn();
		document.getElementById('form_capac').action = 'capacgeomkp-getWeekNext.action';
		document.getElementById('form_capac').submit();
	}
</script>

<style>
@media screen and (max-device-width: 767px) {
	td:nth-of-type(1):before {
		content: "";
	}
	td:nth-of-type(2):before {
		content: "Domingo";
	}
	td:nth-of-type(3):before {
		content: "Lunes";
	}
	td:nth-of-type(4):before {
		content: "Martes";
	}
	td:nth-of-type(5):before {
		content: "Miercoles";
	}
	td:nth-of-type(6):before {
		content: "Jueves";
	}
	td:nth-of-type(7):before {
		content: "Viernes";
	}
	td:nth-of-type(8):before {
		content: "Sabado";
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

		<div class="botonGris02M">Configuraci&oacute;n de Capacidades MKP
			Geo</div>

		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p>
					<s:text name="getFieldErrors().get('OK')">
					</s:text>
				</p>
				<img
					src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
					onclick="cerrar('mi_msj_ok');">
			</div>
		</s:if>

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


		<s:form id="form_capac" action="capacgeomkp-saveCapacidadesOvr"
			namespace="/Config" onsubmit="showLoader();" method="post">
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Capacidades MKP
					Semanal</div>
				<div class="resultadoFactura" id="cresumenFacturaEmitida">
					<span class="resultadoHeader"><s:text
							name="#session.SESION_3PL" /></span>
				</div>

				<div class="fondoForm">
					<br> <br>
					<div id="secTabla" class="capaTablaResp">
						<div style="text-align: center">
							<img style="margin-right: 10px"
								src="${pageContext.request.contextPath}/img/navbefore.png"
								onclick="getWeekBefore()" title="Semana Anterior"> <img
								style="margin-left: 10px"
								src="${pageContext.request.contextPath}/img/navnext.png"
								onclick="getWeekNext()" title="Siguiente Semana">
						</div>
						<table role="table" id="genericTable" class="tablaResp capacidad-tabla">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader"></th>
									<th role="columnheader">
                                        Domingo 
                                        <s:if test="capacidadStd.ovr1 == 1">
											<font color="red">*</font>
										</s:if>
                                        <br>
								        <p style="margin: 0px; font-size: 13px; color: blue">
											<s:text name="listDayWeek.get(0)" />
										</p>
                                    </th>
									<th role="columnheader">Lunes <s:if
											test="capacidadStd.ovr2 == 1">
											<font color="red">*</font>
										</s:if> <br>
									<p style="margin: 0px; font-size: 13px; color: blue">
											<s:text name="listDayWeek.get(1)" />
										</p></th>
									<th role="columnheader">Martes <s:if
											test="capacidadStd.ovr3 == 1">
											<font color="red">*</font>
										</s:if> <br>
									<p style="margin: 0px; font-size: 13px; color: blue">
											<s:text name="listDayWeek.get(2)" />
										</p></th>
									<th role="columnheader">Mi&eacute;rcoles <s:if
											test="capacidadStd.ovr4 == 1">
											<font color="red">*</font>
										</s:if> <br>
									<p style="margin: 0px; font-size: 13px; color: blue">
											<s:text name="listDayWeek.get(3)" />
										</p></th>
									<th role="columnheader">Jueves <s:if
											test="capacidadStd.ovr5 == 1">
											<font color="red">*</font>
										</s:if> <br>
									<p style="margin: 0px; font-size: 13px; color: blue">
											<s:text name="listDayWeek.get(4)" />
										</p></th>
									<th role="columnheader">Viernes <s:if
											test="capacidadStd.ovr6 == 1">
											<font color="red">*</font>
										</s:if> <br>
									<p style="margin: 0px; font-size: 13px; color: blue">
											<s:text name="listDayWeek.get(5)" />
										</p></th>
									<th role="columnheader">S&aacute;bado <s:if
											test="capacidadStd.ovr7 == 1">
											<font color="red">*</font>
										</s:if> <br>
									<p style="margin: 0px; font-size: 13px; color: blue">
											<s:text name="listDayWeek.get(6)" />
										</p></th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:hidden name="capacidadStd.empresa" />
                                <s:hidden name="capacidadStd.centro" />
                                <s:hidden name="capacidadStd.hub" />
                                <s:hidden name="capacidadStd._3plid" />
                                <s:hidden name="capacidadStd.date" />
                                <s:hidden name="strIdCompuesto" />
                                <s:hidden name="listDayWeek" />
                                <s:hidden name="strDateCur" />
                                <s:hidden name="hubCentro3PLBean.hubId" />

                                <s:hidden name="capacidadStd.ovr1" id="_covr1" />
                                <s:hidden name="capacidadStd.ovr2" id="_covr2" />
                                <s:hidden name="capacidadStd.ovr3" id="_covr3" />
                                <s:hidden name="capacidadStd.ovr4" id="_covr4" />
                                <s:hidden name="capacidadStd.ovr5" id="_covr5" />
                                <s:hidden name="capacidadStd.ovr6" id="_covr6" />
                                <s:hidden name="capacidadStd.ovr7" id="_covr7" />
                                
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Son las gu&iacute;as que se apartan para no ofertar mismo d&iacute;a HD0D</span>
                                        </div>
                                        Capacidad asegurada
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if
                                            test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(0) }">
                                            <s:textfield name="capacidadStd.porcSeg1" id="_porcSeg1" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcSeg1})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"  onchange="updatePS(1)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcSeg1}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcSeg1" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(1) }">
                                            <s:textfield name="capacidadStd.porcSeg2" id="_porcSeg2" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcSeg2})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updatePS(2)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcSeg2}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcSeg2"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(2) }">
                                            <s:textfield name="capacidadStd.porcSeg3" id="_porcSeg3" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcSeg3})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updatePS(3)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcSeg3}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcSeg3"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(3) }">
                                            <s:textfield name="capacidadStd.porcSeg4" id="_porcSeg4" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcSeg4})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updatePS(4)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcSeg4}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcSeg4"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(4) }">
                                            <s:textfield name="capacidadStd.porcSeg5" id="_porcSeg5" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcSeg5})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updatePS(5)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcSeg5}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcSeg5"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(5) }">
                                            <s:textfield name="capacidadStd.porcSeg6" id="_porcSeg6" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcSeg6})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updatePS(6)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcSeg6}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcSeg6"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(6) }">
                                            <s:textfield name="capacidadStd.porcSeg7" id="_porcSeg7" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcSeg7})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updatePS(7)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcSeg7}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcSeg7"/>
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
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(0) }">
                                            <s:textfield name="capacidadStd.porcDs1" id="_porcDs1" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcDs1})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updateDS(1)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcDs1}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcDs1"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(1) }">
                                            <s:textfield name="capacidadStd.porcDs2" id="_porcDs2" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcDs2})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updateDS(2)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcDs2}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcDs2"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(2) }">
                                            <s:textfield name="capacidadStd.porcDs3" id="_porcDs3" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcDs3})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updateDS(3)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcDs3}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcDs3"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(3) }">
                                            <s:textfield name="capacidadStd.porcDs4" id="_porcDs4" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcDs4})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updateDS(4)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcDs4}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcDs4"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(4) }">
                                            <s:textfield name="capacidadStd.porcDs5" id="_porcDs5" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcDs5})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updateDS(5)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcDs5}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcDs5"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(5) }">
                                            <s:textfield name="capacidadStd.porcDs6" id="_porcDs6" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcDs6})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updateDS(6)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcDs6}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcDs6"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(6) }">
                                            <s:textfield name="capacidadStd.porcDs7" id="_porcDs7" cssClass="campo" style="width: 60px !important; text-align:right" value="%{getText('{0,number,#0}',{capacidadStd.porcDs7})}" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" onchange="updateDS(7)"/>
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.porcDs7}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.porcDs7"/>
                                        </s:else>
                                    </td>
                                </tr>
                                
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Capacidad total disponible para generaci&oacute;n de gu&iacute;as</span>
                                        </div>
                                        Capacidad instalada diaria
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if
                                            test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(0) }">
                                            <s:textfield name="capacidadStd.cap1" id="_cap1"
                                                cssClass="campo"
                                                style="width: 60px !important; text-align:right"
                                                onchange="updateFlag(1)"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap1}) }"
                                                oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.cap1}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.cap1" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if
                                            test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(1) }">
                                            <s:textfield name="capacidadStd.cap2" id="_cap2"
                                                cssClass="campo"
                                                style="width: 60px !important; text-align:right"
                                                onchange="updateFlag(2)"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap2}) }"
                                                oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.cap2}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.cap2" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if
                                            test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(2) }">
                                            <s:textfield name="capacidadStd.cap3" id="_cap3"
                                                cssClass="campo"
                                                style="width: 60px !important; text-align:right"
                                                onchange="updateFlag(3)"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap3}) }"
                                                oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.cap3}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.cap3" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if
                                            test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(3) }">
                                            <s:textfield name="capacidadStd.cap4" id="_cap4"
                                                cssClass="campo"
                                                style="width: 60px !important; text-align:right"
                                                onchange="updateFlag(4)"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap4}) }"
                                                oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.cap4}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.cap4" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if
                                            test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(4) }">
                                            <s:textfield name="capacidadStd.cap5" id="_cap5"
                                                cssClass="campo"
                                                style="width: 60px !important; text-align:right"
                                                onchange="updateFlag(5)"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap5}) }"
                                                oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.cap5}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.cap5" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if
                                            test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(5) }">
                                            <s:textfield name="capacidadStd.cap6" id="_cap6"
                                                cssClass="campo"
                                                style="width: 60px !important; text-align:right"
                                                onchange="updateFlag(6)"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap6}) }"
                                                oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.cap6}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.cap6" />
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <s:if
                                            test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(6) }">
                                            <s:textfield name="capacidadStd.cap7" id="_cap7"
                                                cssClass="campo"
                                                style="width: 60px !important; text-align:right"
                                                onchange="updateFlag(7)"
                                                value="%{getText('{0,number,#0}',{capacidadStd.cap7}) }"
                                                oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');" />
                                        </s:if>
                                        <s:else>
                                            <fmt:formatNumber value="${capacidadStd.cap7}" minFractionDigits="0" maxFractionDigits="0"/>
                                            <s:hidden name="capacidadStd.cap7" />
                                        </s:else>
                                    </td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Son compras con compromiso de entrega que nos llegan de ATG</span>
                                        </div>
                                        Gu&iacute;as compromiso vendidas
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.capVenta1}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.capVenta1"/>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.capVenta2}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.capVenta2"/>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.capVenta3}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.capVenta3"/>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.capVenta4}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.capVenta4"/>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.capVenta5}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.capVenta5"/>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.capVenta6}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.capVenta6"/>
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.capVenta7}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.capVenta7"/>
                                    </td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Son gu&iacute;as generadas asignadas a un proveedor en espec&iacute;fico</span>
                                        </div>
                                        Gu&iacute;as generadas del d&iacute;a
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.cap1}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.cap1" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.cap2}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.cap2" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.cap3}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.cap3" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.cap4}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.cap4" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.cap5}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.cap5" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.cap6}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.cap6" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadCon.cap7}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadCon.cap7" />
                                    </td>
                                </tr>
                                <tr>
                                    <td>
                                        <div class="tooltip">
                                            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
                                            <span class="tooltiptext">Capacidad disponible para la generaci&oacute;n de gu&iacute;as</span>
                                        </div>
                                        Capacidad disp. para generar en firme
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadDis.cap1}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadDis.cap1" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadDis.cap2}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadDis.cap2" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadDis.cap3}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadDis.cap3" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadDis.cap4}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadDis.cap4" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadDis.cap5}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadDis.cap5" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadDis.cap6}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadDis.cap6" />
                                    </td>
                                    <td role="cell" class="renglonCelda centerTxt">
                                        <fmt:formatNumber value="${capacidadDis.cap7}" minFractionDigits="0" maxFractionDigits="0"/>
                                        <s:hidden name="capacidadDis.cap7" />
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
					<br> <br>

				</div>
				<br>
			</div>

			<br>
			<s:if
				test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
				<div class="secBotones">
					<s:if test="isbEdit()">
						<button class="botonRosaM" id="benviar">Guardar</button>
					</s:if>
				</div>
			</s:if>
		</s:form>
	</div>




</body>
</html>