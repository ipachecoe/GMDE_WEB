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
	  	<script type="text/javascript" src="https://www.gstatic.com/charts/loader.js"></script>
	  	<script type="text/javascript" src="https://www.google.com/jsapi"></script>
		<script type="text/javascript" src="${pageContext.request.contextPath}/js/indicadores.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>    
			<script type="text/javascript">
			$(window).load(function() {
				$(".loader").fadeOut("slow");
			});
		</script>		
		<script type="text/javascript">
		google.charts.load('current', {'packages':['bar']});
		google.charts.setOnLoadCallback(drawChart);
		function drawChart() {
			var data = google.visualization.arrayToDataTable([
				['Rangos', '#Guias'],
				['1-2', ${EFICIENCIA_GRAFICA.rango1}],
				['3-5', ${EFICIENCIA_GRAFICA.rango2}],
				['6-10', ${EFICIENCIA_GRAFICA.rango3}],
				['11-15', ${EFICIENCIA_GRAFICA.rango4}],
				['16-30', ${EFICIENCIA_GRAFICA.rango5}],
				['31-60', ${EFICIENCIA_GRAFICA.rango6}],
				['>60', ${EFICIENCIA_GRAFICA.rango7}]
			]);
			var chart = new google.charts.Bar(document.getElementById('chart_div'));
			chart.draw(data, null);
		}
		</script>
	</head>
	<body onload="getQueryVariable('subEficName.tipo')">
		<div class="loader"></div>
		<%@include file="/jsp/menu.jsp"%>
		<s:form id="form_eficienciaGrafica" action="indicador-initEficiencia" namespace="/Indicadores" onsubmit="showLoader();" method="post">
			<div class="area">
				<div class="lt11grisD">
					<ul class="tituloDesktop">
						<li>Indicadores<li>
						<li>&nbsp;&gt;&nbsp;</li>
						<li class="tituloDesktopRosa">Eficiencia</li>
					</ul>
				</div>
				<div class="botonGris02M">Indicadores de Eficiencia</div>
				<div class="area2">
					<div class="botonGris02">Indicadores de Eficiencia</div>
					<div class="obliga"><span>* Datos obligatorios</span></div>
					<div class="resultadoFactura" id="cresumenFacturaEmitida">
						<ul class="resultadoDetalle">
							<li class="resultadoTag">3PL:</li>
							<li id="li3pl" class="resultadoValor">${EFICIENCIA_GRAFICA._3PL}</li>
						</ul>
						<ul class="resultadoDetalle">
							<li class="resultadoTag">Tipo:</li>
							<li id="liTipo" class="resultadoValor">${EFICIENCIA_GRAFICA.tipo}</li>
						</ul>
						<ul class="resultadoDetalle">
							<li class="resultadoTag">Año consulta:</li>
							<li id="liMes" class="resultadoValor">${EFICIENCIA_GRAFICA.mes}</li>
						</ul>
					</div>
					<br/>
					<br/>
					<div class="divGrafica">
						<div id="chart_div"></div>
					</div>
				</div>	
			<br/>
			<div class="secBotones">
				<button class="botonGris03RegresaM" id="cancelar" type="button" onclick="atras()">Regresar</button>
			</div>	
			<br/>			
			</div>
			<br/>
		</s:form>
	</body>
</html>