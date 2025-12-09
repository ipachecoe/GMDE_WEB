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
			function update() {
				$(".loader").fadeIn();
				document.getElementById('form_kpi').action = 'indicadorKPI-updateReporteKPI.action';
				document.getElementById('form_kpi').submit();
			}
			function generaDrill() {
				$(".loader").fadeIn();
				document.getElementById('form_kpi').action = 'indicadorKPI-generaExcelKPIDrill.action';
				document.getElementById('form_kpi').submit();
			}
		</script>
	
		<style>
			@media screen and (max-device-width: 767px) {
				td:nth-of-type(1):before { content: "3PL"; }
			}
		</style>
	</head>
	<body>
		<div class="loader"></div>
		<%@include file="/jsp/menu.jsp"%>
			<s:form id="form_kpi" action="indicadorKPI-getReporteKPI" namespace="/Indicadores"  onsubmit="showLoader();" method="post">
				<s:hidden name="strFechaModif"></s:hidden>
				<div class="area">
					<div class="lt11grisD">
						<ul class="tituloDesktop">
							<li>Indicadores<li>
							<li>&nbsp;&gt;&nbsp;</li>
							<li class="tituloDesktopRosa">Costos 2</li>
						</ul>
					</div>
					<div class="botonGris02M">Indicadores de Costos 2</div>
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
						<div class="botonGris02">Indicadores de Costos 2</div>
						<div class="obliga"><span>* Datos obligatorios</span></div>	
						<div class="fondoForm">
				    		<br/>
							
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span> Empresa:</li>
								<li class="rformaTexto">						
											<s:select name="strIdEmpresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
										list="#session.SESION_LIST_EMPRESAS" listKey="empresaId" listValue="empresaNom"
										headerKey=""/>
										
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_empresaID') != null">
										<s:property value="getFieldErrors().get('err_empresaID')[0]"/>
										<script>document.getElementById('empresaID').focus();</script>
									</s:if>
								</li>
							</ul>
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span> A&ntilde;o:</li>
								<li class="rformaTexto">						
											<s:select name="strAnio" id="anio" cssClass="campo" headerValue="-- SELECCIONA --"
										list="#session.SESION_LIST_ANIOS" headerKey="" />
										
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_anio') != null">
										<s:property value="getFieldErrors().get('err_anio')[0]"/>
										<script>document.getElementById('anio').focus();</script>
									</s:if>
								</li>
							</ul>
							
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span> Mes:</li>
								<li class="rformaTexto">						
											<s:select name="strMes" id="mes" cssClass="campo" headerValue="-- SELECCIONA --"
										list="#{'01':'Enero', '02':'Febrero', '03':'Marzo', '04':'Abril','05':'Mayo', '06':'Junio', '07':'Julio', '08':'Agosto',
										'09':'Septiembre', '10':'Octubre', '11':'Noviembre', '12':'Diciembre'}" 
										headerKey="" />
										
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_mes') != null">
										<s:property value="getFieldErrors().get('err_mes')[0]"/>
										<script>document.getElementById('mes').focus();</script>
									</s:if>
								</li>
							</ul>																				
							<br/>
						</div>
					<br/>					
					</div>
				<br/>
				<div class="secBotones">	
					<button class="botonRosaM" id="benviar" >Consultar</button>	
					<button class="botonGris03DescargaM" id="bdescargar" onclick="update();">Generar/Actualizar</button>			
				</div>
			</div>
		
		<s:if test="%{#session.SESION_LIST_KPI != null}">
		<br>
		<div class="area">			
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li class="tituloDesktopRosa">&Uacute;ltima actualizaci&oacute;n <s:text name="#attr.strFechaModif" /></li>											
				</ul>				
			</div>	
			<s:a cssClass="lt13rosa" action="indicadorKPI-exportaExcelKPI" namespace="/Indicadores" >
				<img src="${pageContext.request.contextPath}/img/fileExcel.ico" width="40" height="40" alt="Descargar">					
			</s:a>
			<img src="${pageContext.request.contextPath}/img/fileExcel2.png" width="50" height="40" alt="Descargar2" onclick="generaDrill()">
			<div class="area2">
				<div class="botonGris02">Desde &Uacute;ltimo Estatus</div>
				
				<table role="table" class="tablaResp">
					<thead role="rowgroup">
						<tr role="row" class="leyendaPagsD">
							<th role="columnheader">Tipo Proveedor</th>
							<th role="columnheader">Proveedor</th>
							<th role="columnheader">Total</th>
							<th role="columnheader">1 a 5 d&iacute;as</th>
							<th role="columnheader">6 a 10 d&iacute;as</th>
							<th role="columnheader">11 a 15 d&iacute;as</th>
							<th role="columnheader">16 a 30 d&iacute;as</th>
							<th role="columnheader">+30 d&iacute;as</th>							
						</tr>
					</thead>
					<tbody role="rowgroup">
						<s:iterator id="reporteKPI" value="%{#session.SESION_LIST_KPI}">
							<tr role="row" class="renglonRegistro">
								<td role="cell" class="renglonCelda">
									<s:if test="#reporteKPI.tipo3PL.equals(\"1\")">
										Cross Docking
									</s:if>
									<s:elseif test="#reporteKPI.tipo3PL.equals(\"2\")">
										Directa
									</s:elseif>
									<s:else>
										Tradicional
									</s:else>
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.nombre3PL" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.est01 + #reporteKPI.est02 + #reporteKPI.est03 + #reporteKPI.est04 + #reporteKPI.est05" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.est01" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.est02" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.est03" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.est04" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.est05" />
								</td>
							</tr>
						</s:iterator>
					</tbody>
				</table>
			</div>
			<br>
			<div class="area2">
				<div class="botonGris02">Desde Creaci&oacute;n</div>
				<table role="table" class="tablaResp">
					<thead role="rowgroup">
						<tr role="row" class="leyendaPagsD">
							<th role="columnheader">Tipo Proveedor</th>
							<th role="columnheader">Proveedor</th>
							<th role="columnheader">Total</th>
							<th role="columnheader">1 a 5 d&iacute;as</th>
							<th role="columnheader">6 a 10 d&iacute;as</th>
							<th role="columnheader">11 a 15 d&iacute;as</th>
							<th role="columnheader">16 a 30 d&iacute;as</th>
							<th role="columnheader">+30 d&iacute;as</th>							
						</tr>
					</thead>
					<tbody role="rowgroup">
						<s:iterator id="reporteKPI" value="%{#session.SESION_LIST_KPI}">
							<tr role="row" class="renglonRegistro">
								<td role="cell" class="renglonCelda">									
									<s:if test="#reporteKPI.tipo3PL.equals(\"1\")">
										Cross Docking
									</s:if>
									<s:elseif test="#reporteKPI.tipo3PL.equals(\"2\")">
										Directa
									</s:elseif>
									<s:else>
										Tradicional
									</s:else>
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.nombre3PL" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.crt01 + #reporteKPI.crt02 + #reporteKPI.crt03 + #reporteKPI.crt04 + #reporteKPI.crt05" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.crt01" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.crt02" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.crt03" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.crt04" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.crt05" />
								</td>
							</tr>
						</s:iterator>
					</tbody>
				</table>
			</div>
			<br>
			<div class="area2">
				<div class="botonGris02">Estatus Terminales</div>
				<table role="table" class="tablaResp">
					<thead role="rowgroup">
						<tr role="row" class="leyendaPagsD">
							<th role="columnheader">Tipo Proveedor</th>
							<th role="columnheader">Proveedor</th>
							<th role="columnheader">GNU</th>
							<th role="columnheader">Retornadas</th>
							<th role="columnheader">Entregadas</th>
							<th role="columnheader">Costo Entrega</th>							
						</tr>
					</thead>
					<tbody role="rowgroup">
						<s:iterator id="reporteKPI" value="%{#session.SESION_LIST_KPI}">
							<tr role="row" class="renglonRegistro">
								<td role="cell" class="renglonCelda">
									<s:if test="#reporteKPI.tipo3PL.equals(\"1\")">
										Cross Docking
									</s:if>
									<s:elseif test="#reporteKPI.tipo3PL.equals(\"2\")">
										Directa
									</s:elseif>
									<s:else>
										Tradicional
									</s:else>
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.nombre3PL" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.gnu" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.retor" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.entre" />
								</td>
								<td role="cell" class="renglonCelda">
									<s:text name="#reporteKPI.costo" />
								</td>
							</tr>
						</s:iterator>
					</tbody>
				</table>
			</div>
		</div>
		</s:if>
		</s:form>	
	</body>
</html>