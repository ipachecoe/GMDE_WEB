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
	
		td:nth-of-type(1):before { content: "Guia"; }
		td:nth-of-type(2):before { content: "Centro"; }
		td:nth-of-type(3):before { content: "Domicilio"; }	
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
					<li>Mensajer&iacute;a<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Asignadas</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Gu&iacute;as asignadas</div>
		
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('msg_ok') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p><s:text name="getFieldErrors().get('msg_ok')"/></p>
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
			<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('msg_war')"/></p>
			<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>
			
			<div class="area2">
				<div class="botonGris02">Gu&iacute;as asignadas</div>
				
				<br/>
				
				<div class="resultadoFactura" id="cresumenFacturaEmitida">
					<span class="resultadoHeader"><s:text name="#session.SESION_3PL" /></span>
				</div>
				
				<br/>
						
				<div class="fondoForm">
		    		
		    		<br/>
		    		
		    		<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Centro origen:</li>
						<li class="rformaTexto">
						<s:form name="sinAsignar" id="sinAsignar" action="sinAsignar-selectData" namespace="/Paqueteria" method="post" onsubmit="showLoader();">
							<s:select name="strIdCompuesto" id="_strCenterId" cssClass="campo" list="#attr.SESION_LIST_CENTER" 
										listKey="idcompuesto" listValue="centroNombre" headerKey="" headerValue="-- SELECCIONAR --" 
										onchange="this.form.submit()"/>
						</s:form>
						</li>
					</ul>
					
					<br/>
		    			
		    			<div id="secTabla" class="capaTablaResp">
						<table role="table" class="tablaResp" id="genericTable">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Gu&iacute;a</th>
									<th role="columnheader">Centro</th>
									<th role="columnheader">Domicilio</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">
									<input type="text" id="guia_filtro" class="campoFiltro" maxlength="30"  
									oninput="myMaxLength(this,30);" onkeypress="return onlyAlfaNumerics(event);" onkeyup="FunctionFiltro(0, this.id)"/>
									</th>
									<th role="columnheader">
									<input type="text" id="centro_filtro" class="campoFiltro" maxlength="20"  
									oninput="myMaxLength(this,20);" onkeypress="return onlyAlfaNumerics(event);" onkeyup="FunctionFiltro(1, this.id)"/>
									</th>
									<th role="columnheader"></th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:if test="%{#session.SESION_LIST_GUIAS != null}">
									<s:iterator id="guia" value="%{#session.SESION_LIST_GUIAS}">
										<tr role="row" class="renglonRegistro">
											<td role="cell" class="renglonCelda"><s:text name="#guia.guiaEstatus.guiaID" /></td>
											<td role="cell" class="renglonCelda"><s:text name="strCenterName" /></td>
											<td role="cell" class="renglonCelda"><s:text name="#guia.strDestino" /></td>
										</tr>
									</s:iterator>
								</s:if>
							</tbody>
						</table>
						</div>
						
					<br/>
		    		<br/>
					
				</div>	
				
				<br/>
								
			</div>
			
			<br/>
				
	</div>
	
	


</body>
</html>