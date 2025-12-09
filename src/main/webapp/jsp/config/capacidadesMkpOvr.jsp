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
	function updateFlag(count){
		document.getElementById('_covr'+count).value = "1";
	}
	function getWeekBefore(){
		$(".loader").fadeIn();
		document.getElementById('form_capac').action = 'capacmkp-getWeekBefore.action';
		document.getElementById('form_capac').submit();
	}
	function getWeekNext(){
		$(".loader").fadeIn();
		document.getElementById('form_capac').action = 'capacmkp-getWeekNext.action';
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
		content: "Mi�rcoles";
	}
	td:nth-of-type(6):before {
		content: "Jueves";
	}
	td:nth-of-type(7):before {
		content: "Viernes";
	}
	td:nth-of-type(8):before {
		content: "S�bado";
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
				<li class="tituloDesktopRosa">Capacidades Flash MKP</li>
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


		<s:form id="form_capac" action="capacmkp-saveCapacidadesOvr" namespace="/Config"
			onsubmit="showLoader();" method="post">
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Capacidades MKP Semanal</div>	
				<div class="resultadoFactura" id="cresumenFacturaEmitida">
					<span class="resultadoHeader"><s:text name="#session.SESION_3PL" /></span>
				</div>			

				<div class="fondoForm">
					<br>
					<br>
					<div id="secTabla" class="capaTablaResp">
						<div style="text-align:center">
							<img style="margin-right:10px" src="${pageContext.request.contextPath}/img/navbefore.png" onclick="getWeekBefore()"	title="Semana Anterior">
							<img style="margin-left:10px" src="${pageContext.request.contextPath}/img/navnext.png" onclick="getWeekNext()" title="Siguiente Semana">
						</div>
						<table role="table" id="genericTable" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader"></th>
									<th role="columnheader">Domingo
									<s:if test="capacidadStd.ovr1 == 1"><font color="red">*</font></s:if>
									<br><p style="margin:0px;font-size:13px; color:blue"><s:text name="listDayWeek.get(0)"/></p></th>
									<th role="columnheader">Lunes
									<s:if test="capacidadStd.ovr2 == 1"><font color="red">*</font></s:if>
									<br><p style="margin:0px;font-size:13px; color:blue"><s:text name="listDayWeek.get(1)"/></p></th>
									<th role="columnheader">Martes
									<s:if test="capacidadStd.ovr3 == 1"><font color="red">*</font></s:if>
									<br><p style="margin:0px;font-size:13px; color:blue"><s:text name="listDayWeek.get(2)"/></p></th>
									<th role="columnheader">Mi&eacute;rcoles
									<s:if test="capacidadStd.ovr4 == 1"><font color="red">*</font></s:if>
									<br><p style="margin:0px;font-size:13px; color:blue"><s:text name="listDayWeek.get(3)"/></p></th>
									<th role="columnheader">Jueves
									<s:if test="capacidadStd.ovr5 == 1"><font color="red">*</font></s:if>
									<br><p style="margin:0px;font-size:13px; color:blue"><s:text name="listDayWeek.get(4)"/></p></th>
									<th role="columnheader">Viernes
									<s:if test="capacidadStd.ovr6 == 1"><font color="red">*</font></s:if>
									<br><p style="margin:0px;font-size:13px; color:blue"><s:text name="listDayWeek.get(5)"/></p></th>
									<th role="columnheader">S&aacute;bado
									<s:if test="capacidadStd.ovr7 == 1"><font color="red">*</font></s:if>
									<br><p style="margin:0px;font-size:13px; color:blue"><s:text name="listDayWeek.get(6)"/></p></th>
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
								
								<s:hidden name="capacidadStd.ovr1" id="_covr1"/>
								<s:hidden name="capacidadStd.ovr2" id="_covr2"/>
								<s:hidden name="capacidadStd.ovr3" id="_covr3"/>
								<s:hidden name="capacidadStd.ovr4" id="_covr4"/>
								<s:hidden name="capacidadStd.ovr5" id="_covr5"/>
								<s:hidden name="capacidadStd.ovr6" id="_covr6"/>
								<s:hidden name="capacidadStd.ovr7" id="_covr7"/>
								<tr>
									<td>Capacidad Config.</td>
									<td>
										<center>
										<s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) }">
										<s:textfield name="capacidadStd.cap1" id="_cap1" cssClass="campo" style="width: 60px !important; text-align:right" onchange="updateFlag(1)"
											value="%{getText('{0,number,#0}',{capacidadStd.cap1}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"/>
										</s:if>
										<s:else>
										<s:text   name="capacidadStd.cap1" />
										<s:hidden name="capacidadStd.cap1" />
										</s:else>
										
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) }">
										<s:textfield name="capacidadStd.cap2" id="_cap2" cssClass="campo" style="width: 60px !important; text-align:right" onchange="updateFlag(2)"
											value="%{getText('{0,number,#0}',{capacidadStd.cap2}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"/>
										</s:if>
										<s:else>
										<s:text   name="capacidadStd.cap2" />
										<s:hidden name="capacidadStd.cap2" />
										</s:else>
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) }">
										<s:textfield name="capacidadStd.cap3" id="_cap3" cssClass="campo" style="width: 60px !important; text-align:right" onchange="updateFlag(3)"
										value="%{getText('{0,number,#0}',{capacidadStd.cap3}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"/>
										</s:if>
										<s:else>
										<s:text   name="capacidadStd.cap3" />
										<s:hidden name="capacidadStd.cap3" />
										</s:else>
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) }">
										<s:textfield name="capacidadStd.cap4" id="_cap4" cssClass="campo" style="width: 60px !important; text-align:right" onchange="updateFlag(4)"
										value="%{getText('{0,number,#0}',{capacidadStd.cap4}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"/>
										</s:if>
										<s:else>
										<s:text   name="capacidadStd.cap4" />
										<s:hidden name="capacidadStd.cap4" />
										</s:else>
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) }">
										<s:textfield name="capacidadStd.cap5" id="_cap5" cssClass="campo" style="width: 60px !important; text-align:right" onchange="updateFlag(5)"
										value="%{getText('{0,number,#0}',{capacidadStd.cap5}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"/>
										</s:if>
										<s:else>
										<s:text   name="capacidadStd.cap5" />
										<s:hidden name="capacidadStd.cap5" />
										</s:else>
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) }">
										<s:textfield name="capacidadStd.cap6" id="_cap6" cssClass="campo" style="width: 60px !important; text-align:right" onchange="updateFlag(6)"
										value="%{getText('{0,number,#0}',{capacidadStd.cap6}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"/>
										</s:if>
										<s:else>
										<s:text   name="capacidadStd.cap6" />
										<s:hidden name="capacidadStd.cap6" />
										</s:else>
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:if test="%{isbEdit() && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')) }">
										<s:textfield name="capacidadStd.cap7" id="_cap7" cssClass="campo" style="width: 60px !important; text-align:right" onchange="updateFlag(7)"
										value="%{getText('{0,number,#0}',{capacidadStd.cap7}) }" oninput="this.value = this.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1');"/>
										</s:if>
										<s:else>
										<s:text  name="capacidadStd.cap7" />
										<s:hidden name="capacidadStd.cap7" />
										</s:else>
										</center>
									</td>
								</tr>
								<tr>
									<td>Capacidad Consumida</td>
									<td>
										<center>
										<s:text   name="capacidadCon.cap1" />
										<s:hidden name="capacidadCon.cap1" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadCon.cap2" />
										<s:hidden name="capacidadCon.cap2" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadCon.cap3" />
										<s:hidden name="capacidadCon.cap3" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadCon.cap4" />
										<s:hidden name="capacidadCon.cap4" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadCon.cap5" />
										<s:hidden name="capacidadCon.cap5" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadCon.cap6" />
										<s:hidden name="capacidadCon.cap6" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text  name="capacidadCon.cap7" />
										<s:hidden name="capacidadCon.cap7" />
										</center>
									</td>
								</tr>
								<tr>
									<td>Capacidad Disponible</td>
									<td>
										<center>
										<s:text   name="capacidadDis.cap1" />
										<s:hidden name="capacidadDis.cap1" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadDis.cap2" />
										<s:hidden name="capacidadDis.cap2" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadDis.cap3" />
										<s:hidden name="capacidadDis.cap3" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadDis.cap4" />
										<s:hidden name="capacidadDis.cap4" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadDis.cap5" />
										<s:hidden name="capacidadDis.cap5" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text   name="capacidadDis.cap6" />
										<s:hidden name="capacidadDis.cap6" />
										</center>
									</td>
									<td role="cell" class="renglonCelda">
										<center>
										<s:text  name="capacidadDis.cap7" />
										<s:hidden name="capacidadDis.cap7" />
										</center>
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
			<s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE')}">
			<div class="secBotones">
				<s:if test="isbEdit()">
				<button class="botonRosaM" id="benviar" >Guardar</button>
				</s:if>
			</div>
			</s:if>
		</s:form>
	</div>




</body>
</html>