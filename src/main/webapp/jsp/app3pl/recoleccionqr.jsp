<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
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
	<script type="text/javascript">
		function confirmar(){
			document.getElementById('recolform').action = "${pageContext.request.contextPath}/Paqueteria/scan-confirmarRecoleccion.action";
    		document.getElementById('recolform').submit();
		}
		function regresarQR(){
			document.getElementById('recolform').action = "${pageContext.request.contextPath}/Paqueteria/scan-initScan.action";
    		document.getElementById('recolform').submit();
		}
	</script>
	

	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "Gu\u00eda"; }
		td:nth-of-type(2):before { content: "Cliente"; }
		td:nth-of-type(3):before { content: "Direcci\u00f3n"; }
		td:nth-of-type(4):before { content: "Estatus"; }
		td:nth-of-type(5):before { content: "Geoposicion"; }
		td:nth-of-type(6):before { content: "Mensaje"; }
		td:nth-of-type(7):before { content: "Eliminar"; }
	}
	
	
	</style>
	
</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>

	<s:form name="recolform" id="recolform" action="scan-confirmarRecoleccion" namespace="/Paqueteria" method="post" onsubmit="showLoader();">
				
	<div class="area">
		
		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Confirmaci&oacute;n<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Recolecci&oacute;n</li>
			</ul>
		</div>
	
		<div class="botonGris02M">Recolecci&oacute;n</div>
		
		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('errors') != null">
			<div class="cuadroRojo" id="mi_msj_err"> <p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
		</s:if>
		<s:if test="getFieldErrors().get('ok') != null">
			<div class="cuadroVerde" id="mi_msj_ok"> <p><s:text name="getFieldErrors().get('ok')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');"></div>
		</s:if>
		<s:if test="getFieldErrors().get('warning') != null">
			<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('warning')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
		</s:if>
		
		<div class="area2">
			<div class="botonGris02">Recolecci&oacute;n</div>
			<div class="obliga"><span>* Datos obligatorios</span></div>
			
			<div class="fondoForm">
				
			<s:if test="#attr.SESION_LIST_DESTINATARIOS != null">
				<div id="noImp" style="width:100%; overflow:auto;">
				<table role="table" class="tablaResp" id="genericTable">
						<thead role="rowgroup">
							<tr role="row" class="leyendaPagsD">
								<th role="columnheader">Gu&iacute;a
									<s:hidden name="id_usuario"/>
									<s:hidden name="id_3pl"/>
								</th>
								<th role="columnheader">Cliente</th>
								<th role="columnheader">Direcci&oacute;n</th>
								<th role="columnheader">Estatus</th>
								<th role="columnheader">Geoposici&oacute;n</th>
								<th role="columnheader">Mensaje</th>
								<th role="columnheader">Eliminar</th>
							</tr>
							<tr role="row" class="leyendaPagsD">
								<th role="columnheader"><input type="text" id="_guia" class="campoFiltro" onkeyup="FunctionFiltro(0, this.id);"/></th>
								<th role="columnheader"><input type="text" id="_cliente" class="campoFiltro" onkeyup="FunctionFiltro(1, this.id);"/></th>
								<th role="columnheader"><input type="text" id="_direccion" class="campoFiltro" onkeyup="FunctionFiltro(2, this.id);"/></th>
								<th role="columnheader"><input type="text" id="_estatus" class="campoFiltro" onkeyup="FunctionFiltro(3, this.id);"/></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
							</tr>
						</thead>
						<tbody role="rowgroup">
							<s:iterator id="recoRow" value="#attr.SESION_LIST_DESTINATARIOS" status="i">
							<tr role="row" class="renglonRegistro">
								<td role="cell" class="renglonCelda">
									<s:text name="#recoRow.guiaID"/>
								</td>
								<td role="cell" class="renglonCelda">
									<s:if test="#recoRow.nombre_cliente != null">
										<s:text name="#recoRow.nombre_cliente"/>
									</s:if>
									&nbsp;
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#recoRow.nombre_cliente"/>&nbsp;
									<s:text name="#recoRow.calle_cliente"/>&nbsp;
									<s:text name="#recoRow.num_ext_cliente"/>&nbsp;
									<s:text name="#recoRow.colonia_cliente"/>&nbsp;
									<s:text name="#recoRow.delegacion_municipio_cliente"/>
								</td>
								<td role="cell" class="renglonCelda">
									<s:if test="#recoRow.estatus != null">
										<s:text name="#recoRow.estatus"/>
									</s:if>
									&nbsp;
								</td>
								<td role="cell" class="renglonCelda">
									<s:if test="#recoRow.lat_cliente != null">
										<s:text name="#recoRow.lat_cliente"/>,
										<s:text name="#recoRow.lng_cliente"/>
									</s:if>
									&nbsp;
								</td>
								<td role="cell" class="renglonCelda">
									<div style="color: red;">
									<s:if test="#recoRow.bandera != null">
										<s:text name="#recoRow.bandera"/>
									</s:if>
									&nbsp;
									</div>
								</td>
								<td role="cell" class="renglonCelda">
									<center>													
										<s:a action="scan-borrarGuia" cssClass="lt13rosa" namespace="/Paqueteria" onclick="showLoader()">
											<img src="${pageContext.request.contextPath}/img/delete.jpg" width="20" height="20">
											<s:param name="guia" value="#recoRow.guiaID" />
										</s:a>
									</center>
								</td>
							</tr>
							</s:iterator>
						</tbody>
					</table>
					</div>
	    		</s:if>
	    		<br/>
			</div>	
			<br/>				
		</div>
		
		<br/>
		
		<div class="secBotones">
			<input type="button" class="botonRosaM" id="bconfirmar" onclick="confirmar();" value="Confirmar"/>
		</div>
		
		<s:if test="muestraQR == true">
		
		<br/><br/>
		<!-- Seccion para el codigo qr de validacion -->
		<style>
			.qr-code {
				max-width: 300px;
				margin: 10px;
			}
		</style>
		  <div class="area2">
				<!-- Aquí va la imagen del QR, con el atributo src asignado directamente al valor base64 -->
				<div id="apoyo" style="text-align: center;margin-bottom: 20px; width:100%">
					<img class="qr-code img-thumbnail img-responsive" src="data:image/png;base64,${qrImage}" />
				</div>
		</div>
		
		<br/><br/>
		
		<div class="secBotones">
			<button class="botonGris03RegresaM" id="bBack" type="button" onclick="regresarQR();">Regresar</button>
			<!-- En este caso, no necesitas este campo hidden porque ya estás pasando el Base64 directo -->
			<input type="hidden" id="content" value="${qrArray}"/>
		</div> 
		</s:if>
	</div>
	</s:form>
</body>
</html>