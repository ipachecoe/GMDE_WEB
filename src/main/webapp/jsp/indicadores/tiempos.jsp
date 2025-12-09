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
		
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/jquery-ui-1.10.2.custom.css" />
				
		<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>		
			<script type="text/javascript">
			$(window).load(function() {
				$(".loader").fadeOut("slow");
			});
			$( document ).ready(function() {
				document.getElementById('idcompuesto').addEventListener('blur', function () {
					$(".loader").fadeIn();
					document.getElementById('form_tiempo').action = 'indicador-initTiempos.action';
					document.getElementById('form_tiempo').submit();
					$(".loader").fadeOut("slow");
				});
				document.getElementById('fechaID').addEventListener('blur', function () {
					$(".loader").fadeIn();
					document.getElementById('form_tiempo').action = 'indicador-initTiempos.action';
					document.getElementById('form_tiempo').submit();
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
					document.getElementById('form_tiempo').action="indicador-descargaCsvTiempo.action";
					document.getElementById('form_tiempo').submit();
					$(".loader").fadeOut("slow");
				}
			}
			
			
		</script>
		
		<script type="text/javascript">
			
			$(document).ready(function () {  
	            $('tr.renglonRegistro')  
	                .css("cursor", "pointer")  
	                .click(function () {  
	                    $(this).siblings('.child-' + this.id).toggle();  
	                });  
	            $('tr[@class^=child-]').hide().children('td');  
	    	});			
		</script>
	
		
		
		
		
		<style>
			@media screen and (max-device-width: 767px) {
				td:nth-of-type(1):before { content: "3PL"; }
				td:nth-of-type(2):before { content: "Tipo"; }
				td:nth-of-type(3):before { content: "Mes"; }
/* 				td:nth-of-type(4):before { content: "Asignadas"; } */
				td:nth-of-type(4):before { content: "Creadas"; }
				td:nth-of-type(5):before { content: "Canceladas"; }
				td:nth-of-type(6):before { content: "Impresas"; }
				td:nth-of-type(7):before { content: "En ruta"; }
				td:nth-of-type(8):before { content: "No exitosas"; }
				td:nth-of-type(9):before { content: "Retornadas"; }
				td:nth-of-type(10):before { content: "Entregadas"; }
			}
		</style>
	</head>
	<body>
		<div class="loader"></div>
		<%@include file="/jsp/menu.jsp"%>
			<s:form id="form_tiempo" action="indicador-initTiempos" namespace="/Indicadores"  onsubmit="showLoader();" method="post">
				<div class="area">
					<div class="lt11grisD">
						<ul class="tituloDesktop">
							<li>Indicadores<li>
							<li>&nbsp;&gt;&nbsp;</li>
							<li class="tituloDesktopRosa">Tiempos</li>
						</ul>
					</div>
					<div class="botonGris02M">Indicadores de Tiempos</div>
					<div class="area2">
						<div class="botonGris02">Indicadores de Tiempos</div>
						<div class="obliga"><span>* Datos obligatorios</span></div>	
						<div class="fondoForm">
				    		<br/>
				    		
				    		<ul class="renglonForma">
								<li class="lt14ngro">A&ntilde;o:</li>
								<li class="rformaTexto">
									<s:select name="anioName" id="anioID" cssClass="campo" 
										list="#attr.LISTA_ANIOS" listKey="anio" listValue="anio" 
										headerKey="" />
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_anioID') != null">
										<s:property value="getFieldErrors().get('err_anioID')[0]"/>
										<script>document.getElementById('anioID').focus();</script>
									</s:if>
								</li>
							</ul>
							
							<ul class="renglonForma">
								<li class="lt14ngro">Mes:</li>
								<li class="rformaTexto">						
											<s:select name="mesName" id="mesID" cssClass="campo" 
										list="listTiempoMes" listKey="id" listValue="value"
										headerKey="" onchange="obtenerIndTiempo()"/>
										
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_mesID') != null">
										<s:property value="getFieldErrors().get('err_mesID')[0]"/>
										<script>document.getElementById('mesID').focus();</script>
									</s:if>
								</li>
							</ul>
							
							<s:if test="isAdmin()">
							<ul class="renglonForma">
								<li class="lt14ngro">Empresa:</li>
								<li class="rformaTexto">						
											<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
										list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
										headerKey="" onchange="obtenerIndTiempo()"/>
										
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
							
							<ul class="renglonForma">
								<li class="lt14ngro">Fecha:</li>
								<li class="rformaTexto">						
									<input type="text" name="fecha" id="fechaID" class="campo" placeholder="YYYYMMDD"
										maxlength="8" onkeypress="return onlyNumbers(event);"
										onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);" 
										value="${fecha}"/>
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_fechaID') != null">
										<s:property value="getFieldErrors().get('err_fechaID')[0]"/>
										<script>document.getElementById('fechaID').focus();</script>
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
											<th role="columnheader">Creadas</th>
											<th role="columnheader">Canceladas</th>
											<th role="columnheader">Impresas</th>
											<th role="columnheader">En ruta</th>
											<th role="columnheader">No exitosas</th>
											<th role="columnheader">Retornadas</th>
											<th role="columnheader">Entregadas</th>
										</tr>
									</thead>
									
									
							        <s:set var="varId" value="0" />
				                    <s:set var="varKey" value="" />
							<s:iterator id="renglon" value="listIndTiempo" status="contador"  >
							
								<s:if test="%{#varKey != #renglon._3PL}">
									<s:set var="varId" value="%{#varId+1}" />
							        <s:set var="varKey" value="%{#renglon.key}" />
										<tr role="row" id="row${varId}" class="renglonRegistro" >										
											<td role="cell" class="renglonCelda">
											<a class="lt13rosa"><s:property value="_3PL" /></a></td>
											<td role="cell" class="renglonCelda"><s:property value="tipo" /></td>
											<td role="cell" class="renglonCelda"><s:property value="mes" /></td>
											<td role="cell" class="renglonCelda">
												<s:property value="asignadas" />
											</td>
											<td role="cell" class="renglonCelda">
												<s:property value="otroEstatus2" />
											</td>
											<td role="cell" class="renglonCelda">
												<s:property value="otroEstatus" />
											</td>
											<td role="cell" class="renglonCelda">
												<s:property value="enRuta" />
											</td>
											<td role="cell" class="renglonCelda">
												<s:property value="noExitosas" />
											</td>
											<td role="cell" class="renglonCelda">
												<s:property value="retornadas" />
											</td>
											<td role="cell" class="renglonCelda">
												<s:property value="entregadas" />
											</td>
										</tr>
									</s:if>
									
									
									<s:iterator id="renglonDias" value="listIndTiempoDia" status="contador"  >	
									<s:if test="#renglon._3PL == #renglonDias._3PL">
									<tr  role="row" class="child-row${varId} renglonRegistroDias"  style="display: none;"  >
											<td role="cell" class="renglonCelda">- <s:property value="_3PL" /></td>
											<td role="cell" class="renglonCelda"><s:property value="centroNombre" /></td>
											<td role="cell" class="renglonCelda"><s:property value="indTiempoDia" /></td>
											<td role="cell" class="renglonCelda">
												<s:a cssClass="renglonCelda" namespace="/Guia" action="guia-consultaGuiasFromIndicadores">
													<s:param name="pl3id" value="#renglon.id3PL"/>
													<s:param name="centro">${centroID}</s:param>
													<s:param name="empresa">${centroEmpresa}</s:param>
													<s:param name="fecini">${indTiempoDia}</s:param>
													<s:param name="variable">ASIGNADA</s:param>
													<s:property value="asignadas" />
												</s:a>
											</td>
											<td role="cell" class="renglonCelda">
												<s:a cssClass="renglonCelda" namespace="/Guia" action="guia-consultaGuiasFromIndicadores">
													<s:param name="pl3id" value="#renglon.id3PL"/>
													<s:param name="centro">${centroID}</s:param>
													<s:param name="empresa">${centroEmpresa}</s:param>
													<s:param name="fecini">${indTiempoDia}</s:param>
													<s:param name="variable">CANCELADA</s:param>
													<s:property value="otroEstatus2" />
												</s:a>
											</td>
											<td role="cell" class="renglonCelda">
												<s:a cssClass="renglonCelda" namespace="/Guia" action="guia-consultaGuiasFromIndicadores">
													<s:param name="pl3id" value="#renglon.id3PL"/>
													<s:param name="centro">${centroID}</s:param>
													<s:param name="empresa">${centroEmpresa}</s:param>
													<s:param name="fecini">${indTiempoDia}</s:param>
													<s:param name="variable">IMPRESA</s:param>
													<s:property value="otroEstatus" />
												</s:a>
											</td>
											<td role="cell" class="renglonCelda">
												<s:a cssClass="renglonCelda" namespace="/Guia" action="guia-consultaGuiasFromIndicadores">
													<s:param name="pl3id" value="#renglon.id3PL"/>
													<s:param name="centro">${centroID}</s:param>
													<s:param name="empresa">${centroEmpresa}</s:param>
													<s:param name="fecini">${indTiempoDia}</s:param>
													<s:param name="variable">ENRUTA</s:param>
													<s:property value="enRuta" />
												</s:a>
											</td>
											<td role="cell" class="renglonCelda">
												<s:a cssClass="renglonCelda" namespace="/Guia" action="guia-consultaGuiasFromIndicadores">
													<s:param name="pl3id" value="#renglon.id3PL"/>
													<s:param name="centro">${centroID}</s:param>
													<s:param name="empresa">${centroEmpresa}</s:param>
													<s:param name="fecini">${indTiempoDia}</s:param>
													<s:param name="variable">NOEXITOSA</s:param>
													<s:property value="noExitosas" />
												</s:a>
											</td>
											<td role="cell" class="renglonCelda">
												<s:a cssClass="renglonCelda" namespace="/Guia" action="guia-consultaGuiasFromIndicadores">
													<s:param name="pl3id" value="#renglon.id3PL"/>
													<s:param name="centro">${centroID}</s:param>
													<s:param name="empresa">${centroEmpresa}</s:param>
													<s:param name="fecini">${indTiempoDia}</s:param>
													<s:param name="variable">RETORNADA</s:param>
													<s:property value="retornadas" />
												</s:a>
											</td>
											<td role="cell" class="renglonCelda">
												<s:a cssClass="renglonCelda" namespace="/Guia" action="guia-consultaGuiasFromIndicadores">
													<s:param name="pl3id" value="#renglon.id3PL"/>
													<s:param name="centro">${centroID}</s:param>
													<s:param name="empresa">${centroEmpresa}</s:param>
													<s:param name="fecini">${indTiempoDia}</s:param>
													<s:param name="variable">ENTREGADA</s:param>
													<s:property value="entregadas" />
												</s:a>
											</td>
										</tr>
									</s:if>		
															
									
										</s:iterator>
										
										</s:iterator>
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