<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html lang="es">
	<head>
		<meta charset="UTF-8">
		<meta http-equiv="X-UA-Compatible" content="IE=edge">
		<meta http-equiv="Expires" content="never">
		<meta http-equiv="CACHE-CONTROL" content="Private">
		<title>4PL Liverpool</title>
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">		
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
		<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
		<script type="text/javascript" src="${pageContext.request.contextPath}/js/indicadores.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>    
			<script type="text/javascript">
			$(window).load(function() {
				$(".loader").fadeOut("slow");
			});
		</script>
		<script type="text/javascript">
		function operacion(op)
		{
			
			if(op == 'DE')
			{	
				$(".loader").fadeIn();
				document.getElementById('form_costos').action="indicador-descargaCsvCostos.action";
				document.getElementById('form_costos').submit();
				$(".loader").fadeOut("slow");
			}
		}
	
	
	
		
	</script>
		<style>
			@media screen and (max-device-width: 767px) {
				td:nth-of-type(1):before { content: "3PL"; }
				td:nth-of-type(2):before { content: "Tipo"; }
				td:nth-of-type(3):before { content: "Enero"; }
				td:nth-of-type(4):before { content: "Febrero"; }
				td:nth-of-type(5):before { content: "Marzo"; }
				td:nth-of-type(6):before { content: "Abril"; }
				td:nth-of-type(7):before { content: "Mayo"; }
				td:nth-of-type(8):before { content: "Junio"; }
				td:nth-of-type(9):before { content: "Julio"; }
				td:nth-of-type(10):before { content: "Agosto"; }
				td:nth-of-type(11):before { content: "Septiembre"; }
				td:nth-of-type(12):before { content: "Octubre"; }
				td:nth-of-type(13):before { content: "Noviembre"; }
				td:nth-of-type(14):before { content: "Diciembre"; }
			}
		</style>
	</head>
	<body onload="validateYear()">
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>
		<s:form id="form_costos" action="indicador-initCostos" namespace="/Indicadores" onsubmit="showLoader();" method="post">
			<div class="area">
				<div class="lt11grisD">
					<ul class="tituloDesktop">
						<li>Indicadores<li>
						<li>&nbsp;&gt;&nbsp;</li>
						<li class="tituloDesktopRosa">Costos</li>
					</ul>
				</div>
				<div class="botonGris02M">Indicadores de Costos</div>
				<div class="area2">
				<div class="botonGris02">Indicadores de Costos</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
				<div class="fondoForm">
		    		<br/>
		    		<ul class="renglonForma">
						<li class="lt14ngro">A&ntilde;o:</li>
						<li class="rformaTexto">
							<s:select name="anioName" id="anioID" cssClass="campo" 
								list="#attr.LISTA_ANIOS" listKey="anio" listValue="anio" 
								headerKey="" onchange="obtenerIndCostos()"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_usoCFDI') != null">
								<s:property value="getFieldErrors().get('err_usoCFDI')[0]"/>
								<script>document.getElementById('_usoCFDI').focus();</script>
							</s:if>
						</li>
					</ul>
					<br/>
					<br/>
					<div id="secTabla" class="capaTablaResp">
						<table role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">3PL</th>
									<th role="columnheader">Tipo</th>
									<th id="th_1" role="columnheader">Enero</th>
									<th id="th_2" role="columnheader">Febrero</th>
									<th id="th_3" role="columnheader">Marzo</th>
									<th id="th_4" role="columnheader">Abril</th>
									<th id="th_5" role="columnheader">Mayo</th>
									<th id="th_6" role="columnheader">Junio</th>
									<th id="th_7" role="columnheader">Julio</th>
									<th id="th_8" role="columnheader">Agosto</th>
									<th id="th_9" role="columnheader">Septiembre</th>
									<th id="th_10" role="columnheader">Octubre</th>
									<th id="th_11" role="columnheader">Noviembre</th>
									<th id="th_12" role="columnheader">Diciembre</th>
								</tr>
							</thead>
							<tbody id="tdbody" role="rowgroup">
								<s:iterator value="listIndCostos">
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda"><a class="lt13rosa"><s:property value="_3PL" /></a></td>
										<td role="cell" class="renglonCelda"><s:property value="tipo" /></td>
										<td id="td_1" role="cell" class="renglonCelda"><s:property value="costosEnero" /></td>
										<td id="td_2" role="cell" class="renglonCelda"><s:property value="costosFebrero" /></td>
										<td id="td_3" role="cell" class="renglonCelda"><s:property value="costosMarzo" /></td>
										<td id="td_4" role="cell" class="renglonCelda"><s:property value="costosAbril" /></td>
										<td id="td_5" role="cell" class="renglonCelda"><s:property value="costosMayo" /></td>
										<td id="td_6" role="cell" class="renglonCelda"><s:property value="costosJunio" /></td>
										<td id="td_7" role="cell" class="renglonCelda"><s:property value="costosJulio" /></td>
										<td id="td_8" role="cell" class="renglonCelda"><s:property value="costosAgosto" /></td>
										<td id="td_9" role="cell" class="renglonCelda"><s:property value="costosSeptiembre" /></td>
										<td id="td_10" role="cell" class="renglonCelda"><s:property value="costosOctubre" /></td>
										<td id="td_11" role="cell" class="renglonCelda"><s:property value="costosNoviembre" /></td>
										<td id="td_12" role="cell" class="renglonCelda"><s:property value="costosDiciembre" /></td>
									</tr>
								</s:iterator>
							</tbody>
						</table>
						</div>
						<br/>
					</div>
	    		<br/>				
				</div>
				<br/>
				<div class="secBotones">
					<button type="button" class="botonRosaM" id="benviar"  onclick="operacion('DE');">Descargar</button>
				</div>
			</div>
		</s:form>
	</body>
</html>