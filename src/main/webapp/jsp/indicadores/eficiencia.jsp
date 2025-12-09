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
			$( document ).ready(function() {
				document.getElementById('idcompuesto').addEventListener('blur', function () {
					$(".loader").fadeIn();
					document.getElementById('form_eficiencia').action = 'indicador-initEficiencia.action';
					document.getElementById('form_eficiencia').submit();
					$(".loader").fadeOut("slow");
				});
			});
		</script>
		<script type="text/javascript">
			function operacion(op)
			{	
				if(op == 'DE')
				{	
					$(".loader").fadeIn();
					document.getElementById('form_eficiencia').action="indicador-descargaCsvEficiencia.action";
					document.getElementById('form_eficiencia').submit();
					$(".loader").fadeOut("slow");
				}
			}
	</script>
		
		<style>
			@media screen and (max-device-width: 767px) {
				td:nth-of-type(1):before { content: "3PL"; }
				td:nth-of-type(2):before { content: "Tipo"; }
				td:nth-of-type(3):before { content: "Mes"; }
				td:nth-of-type(4):before { content: "1 2"; }
				td:nth-of-type(5):before { content: "3 5"; }
				td:nth-of-type(6):before { content: "6 10"; }
				td:nth-of-type(7):before { content: "11 15"; }
				td:nth-of-type(8):before { content: "16 30"; }
				td:nth-of-type(9):before { content: "31 60"; }
				td:nth-of-type(10):before { content: "Mayor 60"; }
			}
		</style>
	</head>
	<body>
		<div class="loader"></div>	
		<%@include file="/jsp/menu.jsp"%>
			<s:form id="form_eficiencia" action="indicador-initEficiencia" namespace="/Indicadores" onsubmit="showLoader();" method="post">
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
					<div class="fondoForm">
			    		<br/>
			    		<ul class="renglonForma">
			    			<li class="lt14ngro">A&ntilde;o:</li>
							<li class="rformaTexto">
								<s:select name="anioName" id="anioID" cssClass="campo" 
									list="#attr.LISTA_ANIOS" listKey="anio" listValue="anio" 
									headerKey="" onchange="obtenerIndEficiencia()"/>
							</li>
							<li class="lt13rojo">
								<s:if test="getFieldErrors().get('err_usoCFDI') != null">
									<s:property value="getFieldErrors().get('err_usoCFDI')[0]"/>
									<script>document.getElementById('_usoCFDI').focus();</script>
								</s:if>
							</li>
						</ul>
						
						<s:if test="isAdmin()">
							<ul class="renglonForma">
								<li class="lt14ngro">Empresa:</li>
								<li class="rformaTexto">						
											<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
										list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
										headerKey="" onchange="obtenerIndEficiencia()"/>
										
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_empresaID') != null">
										<s:property value="getFieldErrors().get('err_empresaID')[0]"/>
										<script>document.getElementById('empresaID').focus();</script>
									</s:if>
								</li>
							</ul>
							</s:if>
							
							<ul class="renglonForma">
								<li class="lt14ngro">Centro:</li>
								<li class="rformaTexto">
									<input type="text" id="idcompuesto" name="tienda" value="${tienda}" autocomplete="off"
										class="campo" list="_centros" placeholder="-- SELECCIONA --">
									<datalist id="_centros">
										<s:iterator id="lcen" value="#session.SESION_CENTROS" status="i">
											<option value="<s:text name="#lcen.centroNombre"/>">
										</s:iterator>
									</datalist>
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_centro') != null">
										<s:property value="getFieldErrors().get('err_centro')[0]"/>
										<script>document.getElementById('idcompuesto').focus();</script>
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
										<th role="columnheader">Mes</th>
										<th role="columnheader">1-2</th>
										<th role="columnheader">3-5</th>
										<th role="columnheader">6-10</th>
										<th role="columnheader">11-15</th>
										<th role="columnheader">16-30</th>
										<th role="columnheader">31-60</th>
										<th role="columnheader">&gt;60</th>
									</tr>
								</thead>
								<tbody id="tdbody" role="rowgroup">
									<s:iterator id="rowEfic" value="listIndEficiencia">
										<tr role="row" class="renglonRegistro">
											<td role="cell" class="renglonCelda">
											
												<s:a id="_3pl" class="lt13rosa" action="indicador-initEficienciaGrafica.action">
													<s:property value="_3PL" />
													<s:param name="subEficName._3PL" value="_3PL" />
													<s:param name="subEficName.tipo" value="tipo" />
													<s:param name="subEficName.mes" value="mes" />
													<s:param name="subEficName.rango1" value="rango1" />
													<s:param name="subEficName.rango2" value="rango2" />
													<s:param name="subEficName.rango3" value="rango3" />
													<s:param name="subEficName.rango4" value="rango4" />
													<s:param name="subEficName.rango5" value="rango5" />
													<s:param name="subEficName.rango6" value="rango6" />
													<s:param name="subEficName.rango7" value="rango7" />
												 </s:a>
											</td>
											<td role="cell" class="renglonCelda"><s:property value="tipo" /></td>
											<td role="cell" class="renglonCelda"><s:property value="mes" /></td>
											<td role="cell" class="renglonCelda"><s:property value="rango1" /></td>
											<td role="cell" class="renglonCelda"><s:property value="rango2" /></td>
											<td role="cell" class="renglonCelda"><s:property value="rango3" /></td>
											<td role="cell" class="renglonCelda"><s:property value="rango4" /></td>
											<td role="cell" class="renglonCelda"><s:property value="rango5" /></td>
											<td role="cell" class="renglonCelda"><s:property value="rango6" /></td>
											<td role="cell" class="renglonCelda"><s:property value="rango7" /></td>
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
					<button type="button" class="botonRosaM" id="benviar"  onclick="operacion('DE');" >Descargar</button>
				</div>
			</div>
		</s:form>
	</body>
</html>