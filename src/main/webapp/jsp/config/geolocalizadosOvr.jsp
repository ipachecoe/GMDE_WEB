<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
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
	
	function updateGSHD0D(count) {
		document.getElementById('_covr' + count).value = "1";
	}
	function updateGSHD1D(count) {
		document.getElementById('_covr' + count).value = "1";
	}
	function updateGHD0D(count) {
		document.getElementById('_covr' + count).value = "1";
	}
	function updateGHD1D(count) {
		document.getElementById('_covr' + count).value = "1";
	}
	function getWeekBefore() {
		$(".loader").fadeIn();
		document.getElementById('form_capacGeo').action = 'capacgeoNEW-getWeekBefore.action';
		document.getElementById('form_capacGeo').submit();
	}
	function getWeekNext() {
		$(".loader").fadeIn();
		document.getElementById('form_capacGeo').action = 'capacgeoNEW-getWeekNext.action';
		document.getElementById('form_capacGeo').submit();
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
		content: "Miï¿½rcoles";
	}
	td:nth-of-type(6):before {
		content: "Jueves";
	}
	td:nth-of-type(7):before {
		content: "Viernes";
	}
	td:nth-of-type(8):before {
		content: "Sï¿½bado";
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

		<div class="botonGris02M">Configuraci&oacute;n de Capacidades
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


		<s:form id="form_capacGeo" action="capacgeoNEW-saveCapacidadesOvr"
			namespace="/Config" onsubmit="showLoader();" method="post">
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Capacidades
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
						<table role="table" id="genericTable"
							class="tablaResp capacidad-tabla">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD"
									style="background-color: #E10098">
									<th role="columnheader"></th>
									<th style="color: white;" role="columnheader">Domingo <s:if
											test="%{listDayActualizados.contains(listDayWeek.get(0))}">
											<font color=#FFD700">*</font>
										</s:if><br>
										<p style="margin: 0px; font-size: 13px; color: #fda968">
											<s:text name="listDayWeek.get(0)" />
										</p>
									</th>
									<th style="color: white;" role="columnheader">Lunes <s:if
											test="%{listDayActualizados.contains(listDayWeek.get(1))}">
											<font color=#FFD700>*</font>
										</s:if><br>
										<p style="margin: 0px; font-size: 13px; color: #fda968">
											<s:text name="listDayWeek.get(1)" />
										</p>
									</th>
									<th style="color: white;" role="columnheader">Martes <s:if
											test="%{listDayActualizados.contains(listDayWeek.get(2))}">
											<font color=#FFD700>*</font>
										</s:if> <br>
										<p style="margin: 0px; font-size: 13px; color: #fda968">
											<s:text name="listDayWeek.get(2)" />
										</p>
									</th>
									<th style="color: white;" role="columnheader">
										Mi&eacute;rcoles <s:if
											test="%{listDayActualizados.contains(listDayWeek.get(3))}">
											<font color=#FFD700>*</font>
										</s:if> <br>
										<p style="margin: 0px; font-size: 13px; color: #fda968">
											<s:text name="listDayWeek.get(3)" />
										</p>
									</th>
									<th style="color: white;" role="columnheader">Jueves <s:if
											test="%{listDayActualizados.contains(listDayWeek.get(4))}">
											<font color=#FFD700>*</font>
										</s:if> <br>
										<p style="margin: 0px; font-size: 13px; color: #fda968">
											<s:text name="listDayWeek.get(4)" />
										</p>
									</th>
									<th style="color: white;" role="columnheader">Viernes <s:if
											test="%{listDayActualizados.contains(listDayWeek.get(5))}">
											<font color=#FFD700>*</font>
										</s:if> <br>
										<p style="margin: 0px; font-size: 13px; color: #fda968">
											<s:text name="listDayWeek.get(5)" />
										</p>
									</th>
									<th style="color: white;" role="columnheader">
										S&aacute;bado <s:if
											test="%{listDayActualizados.contains(listDayWeek.get(6))}">
											<font color=#FFD700>*</font>
										</s:if> <br>
										<p style="margin: 0px; font-size: 13px; color: #fda968">
											<s:text name="listDayWeek.get(6)" />
										</p>
									</th>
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
								<s:hidden name="strDateCur" value="%{listDayWeek.get(0)}" />
								<s:hidden name="hubCentro3PLBean.hubId" />

								<s:hidden name="listDayActualizados.contains(listDayWeek.get(0))" id="_covr1" />
								<s:hidden name="listDayActualizados.contains(listDayWeek.get(1))" id="_covr2" />
								<s:hidden name="listDayActualizados.contains(listDayWeek.get(2))" id="_covr3" />
								<s:hidden name="listDayActualizados.contains(listDayWeek.get(3))" id="_covr4" />
								<s:hidden name="listDayActualizados.contains(listDayWeek.get(4))" id="_covr5" />
								<s:hidden name="listDayActualizados.contains(listDayWeek.get(5))" id="_covr6" />
								<s:hidden name="listDayActualizados.contains(listDayWeek.get(6))" id="_covr7" />
								<tr>
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Es
												un apartado de venta para no sobreofertar gu&iacute;as (Se
												descuenta de tu capacidad instalada diaria) HD0D</span> Guias
											seguridad mismo d&iacute;a HD0D
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(0) }">
											<s:textfield name="capacidadStd.capSegDomHD0D"
												id="_capSegDomHD0D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegDomHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD0D(1)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegDomHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegDomHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(1) }">
											<s:textfield name="capacidadStd.capSegLunHD0D"
												id="_capSegLunHD0D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegLunHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD0D(2)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegLunHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegLunHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(2) }">
											<s:textfield name="capacidadStd.capSegMarHD0D"
												id="_capSegMarHD0D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegMarHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD0D(3)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegMarHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegMarHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(3) }">
											<s:textfield name="capacidadStd.capSegMieHD0D"
												id="_capSegMieHD0D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegMieHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD0D(4)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegMieHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegMieHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(4) }">
											<s:textfield name="capacidadStd.capSegJueHD0D"
												id="_capSegJueHD0D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegJueHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD0D(5)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegJueHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegJueHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(5) }">
											<s:textfield name="capacidadStd.capSegVieHD0D"
												id="_capSegVieHD0D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegVieHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD0D(6)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegVieHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegVieHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(6) }">
											<s:textfield name="capacidadStd.capSegSabHD0D"
												id="_capSegSabHD0D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegSabHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD0D(7)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegSabHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegSabHD0D" />
										</s:else></td>
								</tr>
								<tr>
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Es
												un apartado de venta para no sobreofertar gu&iacute;as (Se
												descuenta de tu capacidad instalada diaria) HD1D</span> Guias
											seguridad siguiente d&iacute;a HD1D
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(0) }">
											<s:textfield name="capacidadStd.capSegDomHD1D"
												id="_capSegDomHD1D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegDomHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD1D(1)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegDomHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegDomHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(1) }">
											<s:textfield name="capacidadStd.capSegLunHD1D"
												id="_capSegLunHD1D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegLunHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD1D(2)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegLunHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegLunHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(2) }">
											<s:textfield name="capacidadStd.capSegMarHD1D"
												id="_capSegMarHD1D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegMarHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD1D(3)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegMarHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegMarHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(3) }">
											<s:textfield name="capacidadStd.capSegMieHD1D"
												id="_capSegMieHD1D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegMieHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD1D(4)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegMieHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegMieHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(4) }">
											<s:textfield name="capacidadStd.capSegJueHD1D"
												id="_capSegJueHD1D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegJueHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD1D(5)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegJueHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegJueHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(5) }">
											<s:textfield name="capacidadStd.capSegVieHD1D"
												id="_capSegVieHD1D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegVieHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD1D(6)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegVieHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegVieHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(6) }">
											<s:textfield name="capacidadStd.capSegSabHD1D"
												id="_capSegSabHD1D" cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSegSabHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGSHD1D(7)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSegSabHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSegSabHD1D" />
										</s:else></td>
								</tr>
								<tr>
									<td>
										<div class="tooltip">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Disponibilidad
												de gu&iacute;as para generar con fecha compromiso de
												entrega, HD0D y ofertar a la caja de FEE</span>
										</div> Capacidad mismo d&iacute;a (HD0D)
									</td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(0) }">
											<s:textfield name="capacidadStd.capDomHD0D" id="_capDomHD0D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capDomHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD0D(1)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capDomHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capDomHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(1) }">
											<s:textfield name="capacidadStd.capLunHD0D" id="_capLunHD0D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capLunHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD0D(2)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capLunHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capLunHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(2) }">
											<s:textfield name="capacidadStd.capMarHD0D" id="_capMarHD0D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capMarHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD0D(3)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capMarHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capMarHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(3) }">
											<s:textfield name="capacidadStd.capMieHD0D" id="_capMieHD0D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capMieHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD0D(4)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capMieHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capMieHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(4) }">
											<s:textfield name="capacidadStd.capJueHD0D" id="_capJueHD0D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capJueHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD0D(5)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capJueHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capJueHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(5) }">
											<s:textfield name="capacidadStd.capVieHD0D" id="_capVieHD0D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capVieHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD0D(6)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capVieHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capVieHD0D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(6) }">
											<s:textfield name="capacidadStd.capSabHD0D" id="_capSabHD0D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSabHD0D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD0D(7)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSabHD0D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSabHD0D" />
										</s:else></td>
								</tr>

								<tr>
									<td>
										<div class="tooltip">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Disponibilidad
												de gu&iacute;as para generar con fecha compromiso de
												entrega, HD1D y ofertar a la caja de FEE</span>
										</div> Capacidad siguiente d&iacute;a (HD1D)
									</td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(0) }">
											<s:textfield name="capacidadStd.capDomHD1D" id="_capDomHD1D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capDomHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD1D(1)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capDomHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capDomHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(1) }">
											<s:textfield name="capacidadStd.capLunHD1D" id="_capLunHD1D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capLunHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD1D(2)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capLunHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capLunHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(2) }">
											<s:textfield name="capacidadStd.capMarHD1D" id="_capMarHD1D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capMarHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD1D(3)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capMarHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capMarHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(3) }">
											<s:textfield name="capacidadStd.capMieHD1D" id="_capMieHD1D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capMieHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD1D(4)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capMieHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capMieHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(4) }">
											<s:textfield name="capacidadStd.capJueHD1D" id="_capJueHD1D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capJueHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD1D(5)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capJueHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capJueHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(5) }">
											<s:textfield name="capacidadStd.capVieHD1D" id="_capVieHD1D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capVieHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD1D(6)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capVieHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capVieHD1D" />
										</s:else></td>
									<td role="cell" class="renglonCelda centerTxt"><s:if
											test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) && isEditable(6) }">
											<s:textfield name="capacidadStd.capSabHD1D" id="_capSabHD1D"
												cssClass="campo"
												style="width: 60px !important; text-align:right"
												value="%{getText('{0,number,#0}',{capacidadStd.capSabHD1D})}"
												oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"
												onchange="updateGHD1D(7)" />
										</s:if> <s:else>
											<fmt:formatNumber value="${capacidadStd.capSabHD1D}"
												minFractionDigits="0" maxFractionDigits="0" />
											<s:hidden name="capacidadStd.capSabHD1D" />
										</s:else></td>
								</tr>
								<!-- 								EMPEIZA LAS OPERACIONES  -->
								<tr>
									<td style="padding: 0;" colspan="8">
										<div style="height: 10px;"></div>
									</td>
								</tr>
								<tr>
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Capacidad
												total disponible para generaci&oacute;n de gu&iacute;as
												(Suma de capacidad para mismo d&iacute;a y siguiente
												d&iacute;a)</span> Capacidad instalada diaria <br>
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.capaInstaDiariaDom}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.capaInstaDiariaDom" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.capaInstaDiariaLun}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.capaInstaDiariaLun" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.capaInstaDiariaMar}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.capaInstaDiariaMar" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.capaInstaDiariaMie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.capaInstaDiariaMie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.capaInstaDiariaJue}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.capaInstaDiariaJue" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.capaInstaDiariaVie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.capaInstaDiariaVie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.capaInstaDiariaSab}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.capaInstaDiariaSab" /></td>
								</tr>
								<tr style="background-color: #d2d0d0">
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Son
												gu&iacute;as generadas durante el d&iacute;a, asignadas a un
												proveedor en espec&iacute;fico sin ningun apartado de venta
												con compromiso entrega HD0D </span> Capacidad consumida mismo día<br>
											sin apartado venta (HD0D)<br>
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD0DSumDom}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD0DSumDom" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD0DSumLun}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD0DSumLun" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD0DSumMar}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD0DSumMar" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD0DSumMie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD0DSumMie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD0DSumJue}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD0DSumJue" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD0DSumVie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD0DSumVie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD0DSumSab}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD0DSumSab" /></td>
								</tr>

								<tr>
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Son
												gu&iacute;as generadas durante el d&iacute;a, asignadas a un
												proveedor en espec&iacute;fico sin ningun apartado de venta
												con compromiso entrega HD1D</span> Capacidad consumida d&iacute;a
											siguiente<br> sin apartado venta (HD1D)<br>
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD1DSumDom}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD1DSumDom" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD1DSumLun}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD1DSumLun" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD1DSumMar}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD1DSumMar" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD1DSumMie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD1DSumMie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD1DSumJue}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD1DSumJue" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD1DSumVie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD1DSumVie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conSinApaHD1DSumSab}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conSinApaHD1DSumSab" /></td>
								</tr>

								<tr style="background-color: #d2d0d0">
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Son
												gu&iacute;as generadas durante el d&iacute;a, asignadas a un
												proveedor en espec&iacute;fico con apartado (Match) de venta
												y compromiso entrega HD0D </span> Capacidad consumida con apartado<br>
											venta mismo d&iacute;a (HD0D)<br>
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD0DSumDom}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD0DSumDom" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD0DSumLun}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD0DSumLun" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD0DSumMar}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD0DSumMar" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD0DSumMie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD0DSumMie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD0DSumJue}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD0DSumJue" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD0DSumVie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD0DSumVie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD0DSumSab}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD0DSumSab" /></td>
								</tr>

								<tr>
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Son
												gu&iacute;as generadas durante el d&iacute;a, asignadas a un
												proveedor en específico con apartado (Match) de venta y
												compromiso entrega HD1D</span> Capacidad consumida con apartado<br>
											venta siguiente d&iacute;a (HD1D) <br>
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD1DSumDom}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD1DSumDom" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD1DSumLun}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD1DSumLun" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD1DSumMar}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD1DSumMar" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD1DSumMie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD1DSumMie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD1DSumJue}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD1DSumJue" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD1DSumVie}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD1DSumVie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.conApaHD1DSumSab}"
											minFractionDigits="0" maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.conApaHD1DSumSab" /></td>
								</tr>

								<!-- VALISAR ESTA PARTE MAÑANAAA -->
								<tr style="background-color: #d2d0d0">
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Son
												compras con compromiso de entrega que nos llegan de ATG con
												indicador HD0D</span> Guias compromiso mismo d&iacute;a<br>
											(Apartado Venta HD0D)<br>
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD0DSumDom}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD0DSumDom" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD0DSumLun}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD0DSumLun" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD0DSumMar}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD0DSumMar" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD0DSumMie}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD0DSumMie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD0DSumJue}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD0DSumJue" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD0DSumVie}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD0DSumVie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD0DSumSab}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD0DSumSab" /></td>
								</tr>

								<tr>
									<td>
										<div class="tooltip"
											style="display: flex; align-items: center;">
											<img src="${pageContext.request.contextPath}/img/info.png"
												width="22" height="22"> <span class="tooltiptext">Son
												compras con compromiso de entrega que nos llegan de ATG con
												indicador HD1D</span> Guias compromiso siguiente d&iacute;a<br>
											(Apartado Venta HD1D)<br>
										</div>
									</td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD1DSumDom}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD1DSumDom" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD1DSumLun}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD1DSumLun" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD1DSumMar}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD1DSumMar" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD1DSumMie}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD1DSumMie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD1DSumJue}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD1DSumJue" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD1DSumVie}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD1DSumVie" /></td>
									<td role="cell" class="renglonCelda centerTxt"><fmt:formatNumber
											value="${capacidadStd.apaHD1DSumSab}" minFractionDigits="0"
											maxFractionDigits="0" /> <s:hidden
											name="capacidadStd.apaHD1DSumSab" /></td>
								</tr>
						<!--  Nuevos dos rengloes-->	
						<tr style="background-color: #d2d0d0">
					    <td>
					        <div class="tooltip" style="display: flex; align-items: center;">
					            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
					            <span class="tooltiptext">Capacidad disponible total para la generaci&oacute;n de gu&iacute;as con compromiso entrega mismo d&iacute;a HD0D</span>
					            </span>
					            Capacidad disp. para generar en firme mismo d&iacute;a (HD0D)
					        </div>
					    </td>
					    <td role="cell" class="renglonCelda centerTxt">
					        <c:choose>
					            <c:when test="${capacidadDis.capDomHD0D < 0}">
					                0
					            </c:when>
					            <c:otherwise>
					                <fmt:formatNumber value="${capacidadDis.capDomHD0D}" minFractionDigits="0" maxFractionDigits="0" />
					            </c:otherwise>
					        </c:choose>
					        <s:hidden name="capacidadDis.capDomHD0D" />
					    </td>
					    <td role="cell" class="renglonCelda centerTxt">
					        <c:choose>
					            <c:when test="${capacidadDis.capLunHD0D < 0}">
					                0
					            </c:when>
					            <c:otherwise>
					                <fmt:formatNumber value="${capacidadDis.capLunHD0D}" minFractionDigits="0" maxFractionDigits="0" />
					            </c:otherwise>
					        </c:choose>
					        <s:hidden name="capacidadDis.capLunHD0D" />
					    </td>
					    <td role="cell" class="renglonCelda centerTxt">
					        <c:choose>
					            <c:when test="${capacidadDis.capMarHD0D < 0}">
					                0
					            </c:when>
					            <c:otherwise>
					                <fmt:formatNumber value="${capacidadDis.capMarHD0D}" minFractionDigits="0" maxFractionDigits="0" />
					            </c:otherwise>
					        </c:choose>
					        <s:hidden name="capacidadDis.capMarHD0D" />
					    </td>
					    <td role="cell" class="renglonCelda centerTxt">
					        <c:choose>
					            <c:when test="${capacidadDis.capMieHD0D < 0}">
					                0
					            </c:when>
					            <c:otherwise>
					                <fmt:formatNumber value="${capacidadDis.capMieHD0D}" minFractionDigits="0" maxFractionDigits="0" />
					            </c:otherwise>
					        </c:choose>
					        <s:hidden name="capacidadDis.capMieHD0D" />
					    </td>
					    <td role="cell" class="renglonCelda centerTxt">
					        <c:choose>
					            <c:when test="${capacidadDis.capJueHD0D < 0}">
					                0
					            </c:when>
					            <c:otherwise>
					                <fmt:formatNumber value="${capacidadDis.capJueHD0D}" minFractionDigits="0" maxFractionDigits="0" />
					            </c:otherwise>
					        </c:choose>
					        <s:hidden name="capacidadDis.capJueHD0D" />
					    </td>
					    <td role="cell" class="renglonCelda centerTxt">
					        <c:choose>
					            <c:when test="${capacidadDis.capVieHD0D < 0}">
					                0
					            </c:when>
					            <c:otherwise>
					                <fmt:formatNumber value="${capacidadDis.capVieHD0D}" minFractionDigits="0" maxFractionDigits="0" />
					            </c:otherwise>
					        </c:choose>
					        <s:hidden name="capacidadDis.capVieHD0D" />
					    </td>
					    <td role="cell" class="renglonCelda centerTxt">
					        <c:choose>
					            <c:when test="${capacidadDis.capSabHD0D < 0}">
					                0
					            </c:when>
					            <c:otherwise>
					                <fmt:formatNumber value="${capacidadDis.capSabHD0D}" minFractionDigits="0" maxFractionDigits="0" />
					            </c:otherwise>
					        </c:choose>
					        <s:hidden name="capacidadDis.capSabHD0D" />
					    </td>
					</tr>
					<tr style="background-color: #d2d0d0">
				    <td>
				        <div class="tooltip" style="display: flex; align-items: center;">
				            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
				            <span class="tooltiptext">Capacidad disponible total para la generaci&oacute;n de gu&iacute;as con compromiso entrega siguiente d&iacute;a HD1D</span>
				            </span>
				            Capacidad disp. para generar en firme siguiente d&iacute;a (HD1D)
				        </div>
				    </td>
				    <td role="cell" class="renglonCelda centerTxt">
				        <c:choose>
				            <c:when test="${capacidadDis.capDomHD1D < 0}">
				                0
				            </c:when>
				            <c:otherwise>
				                <fmt:formatNumber value="${capacidadDis.capDomHD1D}" minFractionDigits="0" maxFractionDigits="0" />
				            </c:otherwise>
				        </c:choose>
				        <s:hidden name="capacidadDis.capDomHD1D" />
				    </td>
				    <td role="cell" class="renglonCelda centerTxt">
				        <c:choose>
				            <c:when test="${capacidadDis.capLunHD1D < 0}">
				                0
				            </c:when>
				            <c:otherwise>
				                <fmt:formatNumber value="${capacidadDis.capLunHD1D}" minFractionDigits="0" maxFractionDigits="0" />
				            </c:otherwise>
				        </c:choose>
				        <s:hidden name="capacidadDis.capLunHD1D" />
				    </td>
				    <td role="cell" class="renglonCelda centerTxt">
				        <c:choose>
				            <c:when test="${capacidadDis.capMarHD1D < 0}">
				                0
				            </c:when>
				            <c:otherwise>
				                <fmt:formatNumber value="${capacidadDis.capMarHD1D}" minFractionDigits="0" maxFractionDigits="0" />
				            </c:otherwise>
				        </c:choose>
				        <s:hidden name="capacidadDis.capMarHD1D" />
				    </td>
				    <td role="cell" class="renglonCelda centerTxt">
				        <c:choose>
				            <c:when test="${capacidadDis.capMieHD1D < 0}">
				                0
				            </c:when>
				            <c:otherwise>
				                <fmt:formatNumber value="${capacidadDis.capMieHD1D}" minFractionDigits="0" maxFractionDigits="0" />
				            </c:otherwise>
				        </c:choose>
				        <s:hidden name="capacidadDis.capMieHD1D" />
				    </td>
				    <td role="cell" class="renglonCelda centerTxt">
				        <c:choose>
				            <c:when test="${capacidadDis.capJueHD1D < 0}">
				                0
				            </c:when>
				            <c:otherwise>
				                <fmt:formatNumber value="${capacidadDis.capJueHD1D}" minFractionDigits="0" maxFractionDigits="0" />
				            </c:otherwise>
				        </c:choose>
				        <s:hidden name="capacidadDis.capJueHD1D" />
				    </td>
				    <td role="cell" class="renglonCelda centerTxt">
				        <c:choose>
				            <c:when test="${capacidadDis.capVieHD1D < 0}">
				                0
				            </c:when>
				            <c:otherwise>
				                <fmt:formatNumber value="${capacidadDis.capVieHD1D}" minFractionDigits="0" maxFractionDigits="0" />
				            </c:otherwise>
				        </c:choose>
				        <s:hidden name="capacidadDis.capVieHD1D" />
				    </td>
				    <td role="cell" class="renglonCelda centerTxt">
				        <c:choose>
				            <c:when test="${capacidadDis.capSabHD1D < 0}">
				                0
				            </c:when>
				            <c:otherwise>
				                <fmt:formatNumber value="${capacidadDis.capSabHD1D}" minFractionDigits="0" maxFractionDigits="0" />
				            </c:otherwise>
				        </c:choose>
				        <s:hidden name="capacidadDis.capSabHD1D" />
				    </td>
				</tr>		
						<tr style="background-color: #b2dda2">
						    <td>
						        <div class="tooltip" style="display: flex; align-items: center;">
						            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
						            <span class="tooltiptext">Capacidad disponible para la generaci&oacute;n de gu&iacute;as con compromiso entrega mismo dia HD0D</span>
						            Capacidad disponible mismo d&iacute;a (HD0D)
						        </div>
						    </td>
						    <td role="cell" class="renglonCelda centerTxt">
						        <c:choose>
						            <c:when test="${capacidadStd.capDisponibleHD0DDom < 0}">
						                0
						            </c:when>
						            <c:otherwise>
						                <fmt:formatNumber value="${capacidadStd.capDisponibleHD0DDom}" minFractionDigits="0" maxFractionDigits="0" />
						            </c:otherwise>
						        </c:choose>
						        <s:hidden name="capacidadStd.capDisponibleHD0DDom" />
						    </td>
						    <td role="cell" class="renglonCelda centerTxt">
						        <c:choose>
						            <c:when test="${capacidadStd.capDisponibleHD0DLun < 0}">
						                0
						            </c:when>
						            <c:otherwise>
						                <fmt:formatNumber value="${capacidadStd.capDisponibleHD0DLun}" minFractionDigits="0" maxFractionDigits="0" />
						            </c:otherwise>
						        </c:choose>
						        <s:hidden name="capacidadStd.capDisponibleHD0DLun" />
						    </td>
						    <td role="cell" class="renglonCelda centerTxt">
						        <c:choose>
						            <c:when test="${capacidadStd.capDisponibleHD0DMar < 0}">
						                0
						            </c:when>
						            <c:otherwise>
						                <fmt:formatNumber value="${capacidadStd.capDisponibleHD0DMar}" minFractionDigits="0" maxFractionDigits="0" />
						            </c:otherwise>
						        </c:choose>
						        <s:hidden name="capacidadStd.capDisponibleHD0DMar" />
						    </td>
						    <td role="cell" class="renglonCelda centerTxt">
						        <c:choose>
						            <c:when test="${capacidadStd.capDisponibleHD0DMie < 0}">
						                0
						            </c:when>
						            <c:otherwise>
						                <fmt:formatNumber value="${capacidadStd.capDisponibleHD0DMie}" minFractionDigits="0" maxFractionDigits="0" />
						            </c:otherwise>
						        </c:choose>
						        <s:hidden name="capacidadStd.capDisponibleHD0DMie" />
						    </td>
						    <td role="cell" class="renglonCelda centerTxt">
						        <c:choose>
						            <c:when test="${capacidadStd.capDisponibleHD0DJue < 0}">
						                0
						            </c:when>
						            <c:otherwise>
						                <fmt:formatNumber value="${capacidadStd.capDisponibleHD0DJue}" minFractionDigits="0" maxFractionDigits="0" />
						            </c:otherwise>
						        </c:choose>
						        <s:hidden name="capacidadStd.capDisponibleHD0DJue" />
						    </td>
						    <td role="cell" class="renglonCelda centerTxt">
						        <c:choose>
						            <c:when test="${capacidadStd.capDisponibleHD0DVie < 0}">
						                0
						            </c:when>
						            <c:otherwise>
						                <fmt:formatNumber value="${capacidadStd.capDisponibleHD0DVie}" minFractionDigits="0" maxFractionDigits="0" />
						            </c:otherwise>
						        </c:choose>
						        <s:hidden name="capacidadStd.capDisponibleHD0DVie" />
						    </td>
						    <td role="cell" class="renglonCelda centerTxt">
						        <c:choose>
						            <c:when test="${capacidadStd.capDisponibleHD0DSab < 0}">
						                0
						            </c:when>
						            <c:otherwise>
						                <fmt:formatNumber value="${capacidadStd.capDisponibleHD0DSab}" minFractionDigits="0" maxFractionDigits="0" />
						            </c:otherwise>
						        </c:choose>
						        <s:hidden name="capacidadStd.capDisponibleHD0DSab" />
						    </td>
						</tr>
					     <tr style="background-color: #b2dda2">
							    <td>
							        <div class="tooltip" style="display: flex; align-items: center;">
							            <img src="${pageContext.request.contextPath}/img/info.png" width="22" height="22">
							            <span class="tooltiptext">Capacidad disponible para la generaci&oacute;n de gu&iacute;as con compromiso entrega siguiente d&iacute;a HD1D </span>
							            Capacidad disponible siguiente d&iacute;a (HD1D)
							        </div>
							    </td>
							    <td role="cell" class="renglonCelda centerTxt">
							        <c:choose>
							            <c:when test="${capacidadStd.capDisponibleHD1DDom < 0}">
							                0
							            </c:when>
							            <c:otherwise>
							                <fmt:formatNumber value="${capacidadStd.capDisponibleHD1DDom}" minFractionDigits="0" maxFractionDigits="0" />
							            </c:otherwise>
							        </c:choose>
							        <s:hidden name="capacidadStd.capDisponibleHD1DDom" />
							    </td>
							    <td role="cell" class="renglonCelda centerTxt">
							        <c:choose>
							            <c:when test="${capacidadStd.capDisponibleHD1DLun < 0}">
							                0
							            </c:when>
							            <c:otherwise>
							                <fmt:formatNumber value="${capacidadStd.capDisponibleHD1DLun}" minFractionDigits="0" maxFractionDigits="0" />
							            </c:otherwise>
							        </c:choose>
							        <s:hidden name="capacidadStd.capDisponibleHD1DLun" />
							    </td>
							    <td role="cell" class="renglonCelda centerTxt">
							        <c:choose>
							            <c:when test="${capacidadStd.capDisponibleHD1DMar < 0}">
							                0
							            </c:when>
							            <c:otherwise>
							                <fmt:formatNumber value="${capacidadStd.capDisponibleHD1DMar}" minFractionDigits="0" maxFractionDigits="0" />
							            </c:otherwise>
							        </c:choose>
							        <s:hidden name="capacidadStd.capDisponibleHD1DMar" />
							    </td>
							    <td role="cell" class="renglonCelda centerTxt">
							        <c:choose>
							            <c:when test="${capacidadStd.capDisponibleHD1DMie < 0}">
							                0
							            </c:when>
							            <c:otherwise>
							                <fmt:formatNumber value="${capacidadStd.capDisponibleHD1DMie}" minFractionDigits="0" maxFractionDigits="0" />
							            </c:otherwise>
							        </c:choose>
							        <s:hidden name="capacidadStd.capDisponibleHD1DMie" />
							    </td>
							    <td role="cell" class="renglonCelda centerTxt">
							        <c:choose>
							            <c:when test="${capacidadStd.capDisponibleHD1DJue < 0}">
							                0
							            </c:when>
							            <c:otherwise>
							                <fmt:formatNumber value="${capacidadStd.capDisponibleHD1DJue}" minFractionDigits="0" maxFractionDigits="0" />
							            </c:otherwise>
							        </c:choose>
							        <s:hidden name="capacidadStd.capDisponibleHD1DJue" />
							    </td>
							    <td role="cell" class="renglonCelda centerTxt">
							        <c:choose>
							            <c:when test="${capacidadStd.capDisponibleHD1DVie < 0}">
							                0
							            </c:when>
							            <c:otherwise>
							                <fmt:formatNumber value="${capacidadStd.capDisponibleHD1DVie}" minFractionDigits="0" maxFractionDigits="0" />
							            </c:otherwise>
							        </c:choose>
							        <s:hidden name="capacidadStd.capDisponibleHD1DVie" />
							    </td>
							    <td role="cell" class="renglonCelda centerTxt">
							        <c:choose>
							            <c:when test="${capacidadStd.capDisponibleHD1DSab < 0}">
							                0
							            </c:when>
							            <c:otherwise>
							                <fmt:formatNumber value="${capacidadStd.capDisponibleHD1DSab}" minFractionDigits="0" maxFractionDigits="0" />
							            </c:otherwise>
							        </c:choose>
							        <s:hidden name="capacidadStd.capDisponibleHD1DSab" />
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
		<s:form id="returFrm" action="capacgeoNEW-getCapacidadCentro.action" namespace="/Config">
            <s:hidden name="strIdCompuesto" />
            <div class="btnBack">
                <button style="float:left" class="botonRosaM" type="submit">Regresar</button>
            </div>
        </s:form>
	</div>
</body>
</html>