<!DOCTYPE html>
<%@ taglib prefix="s" uri="/struts-tags" %>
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
	function operacion(op)
	{
		if(op == 'A')
		{	 	
			$(".loader").fadeIn();
			document.getElementById('guia').action="guia-updateRechazadas.action";
			document.getElementById('guia').submit();
							 
		}
		if(op == 'DE')
		{	
			$(".loader").fadeIn();
			document.getElementById('guia').action="guia-descargaCSV.action";
			document.getElementById('guia').submit();
			$(".loader").fadeOut("slow");
		}
		if(op == 'C')
		{	
			$(".loader").fadeIn();
			document.getElementById('guia').action="guia-consultaRechazadas.action";
			document.getElementById('guia').submit();
			$(".loader").fadeOut("slow");
		}
	}
	
	
	
		
	</script>
	
	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "Fecha"; }
		td:nth-of-type(2):before { content: "Centro"; }
		td:nth-of-type(3):before { content: "3PL"; }
		td:nth-of-type(4):before { content: "Id Tran"; }
		td:nth-of-type(5):before { content: "Remision"; }
		td:nth-of-type(6):before { content: "Referencia"; }
		td:nth-of-type(7):before { content: "Causa"; }
		/*td:nth-of-type(8):before { content: "Resuelto"; }*/
	}
	
	</style>
	
</head>
<body>
	<div class="loader"></div>
 <%@include file="/jsp/menu.jsp"%>
 

			
	<!--section id="content" -->
				
	<div class="area">
		
		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Gu&iacute;as<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Rechazadas</li>
			</ul>
		</div>
	
		<div class="botonGris02M">Tratamiento de Rechazadas</div>
	
		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
			<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
			</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
		    </div>
		</s:if>
		<s:if test="getFieldErrors().get('errors') != null">
			<div class="cuadroRojo" id="mi_msj_err"> 
			<p><s:text name="getFieldErrors().get('errors')"></s:text></p>
			 <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
		</s:if>
				
				
	   <s:form name="guia" id="guia" action="guia-initRechazadas" namespace="/Guia" method="post" >
	   	
			<div class="area2">
				<div class="botonGris02">Tratamiento de Rechazadas</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
						
				<div class="fondoForm">
		    		<br/>
		    		<s:if test="isAdmin()">
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
						<li class="rformaTexto">						
							<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
								list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
								headerKey="" onchange="obtenerCentros3PL();"/>
								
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
						<li class="lt14ngro">Fecha Inicio:</li>
						<li class="rformaTexto">
							<input type="text" name="fecini" id="_fecini" class="campo" placeholder="YYYYMMDD"
							maxlength="8" onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);"
							value="${fecini}" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_fecini') != null">
								<s:property value="getFieldErrors().get('err_fecini')[0]" />
								<script>
									document.getElementById('_fecini').focus();
								</script>
							</s:if>
						</li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">Remisi&oacute;n:</li>
						<li class="rformaTexto">
							<input type="text" id="_variable" name="variable" class="campo" maxlength="30"
								oninput="myMaxLength(this,30);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_variable') != null">
								<s:property value="getFieldErrors().get('err_variable')[0]" />
								<script>
									document.getElementById('_variable').focus();
								</script>
							</s:if>
						</li>
					</ul>
					<br/>
					
					<div class="capaTablaResp">
						<table id="genericTable" role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Fecha</th>
									<th role="columnheader">Centro</th>
									<th role="columnheader">3PL</th>
									<th role="columnheader">Id Tran</th>
									<th role="columnheader">Remisi&oacute;n</th>
									<th role="columnheader">Referencia</th>
									<th role="columnheader">Causa</th>
									<!-- th role="columnheader">Resuelto</th-->
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">
										<input id="fecha_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(0, this.id)"/>
									</th>
									<th role="columnheader">
										<input id="centro_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(1, this.id)"/>
									</th>
									<th role="columnheader">
										<input id="trespl_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(2, this.id)"/>
									</th>
									<th role="columnheader">
										<input id="trans_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(3, this.id)"/>	
									</th>
									<th role="columnheader">
										<input id="remision_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(4, this.id)"/>
									</th>
									<th role="columnheader">
										<input id="referencia_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(5, this.id)"/>
									</th>
									<th role="columnheader"></th>
									<!--th role="columnheader"></th-->
								</tr>
							</thead>
							<tbody role="rowgroup">
							 <s:iterator value="listaRecha" >
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><s:property value="rechazadasTS"/>	</td>
									<td role="cell" class="renglonCelda"><s:property value="centroNombre"/>	</td>									
									<td role="cell" class="renglonCelda"><s:property value="_3plAlias"/> </td>
									<td role="cell" class="renglonCelda"><s:property value="rechazadasIdTran"/>	</td>
									<td role="cell" class="renglonCelda"><s:property value="rechazadasRemision"/> </td>
									<td role="cell" class="renglonCelda"><s:property value="rechazadasReferencia"/>	</td>
									<td role="cell" class="renglonCelda"><s:property value="rechazadasCausa"/> </td>
									<!--td role="cell" class="renglonCelda">
									<input type="checkbox"  id="chexResulta" name="rechazadas" 
									class="campoRadio" Value ="${_3plID};${centroID};${centroEmpresa};${rechazadasIdTran};${rechazadasRemision};${rechazadasReferencia}"/>								
									</td-->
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
				<button type="button" class="botonRosaM" id="btConsulta" onclick="operacion('C');">Consultar</button>
				<!-- button type="button" class="botonRosaM" id="btAplica" onclick="operacion('A');">Aplicar</button-->
				<button type="button" class="botonGris03DescargaM" id="bdescargar" onclick="operacion('DE');" >Descargar</button>
			</div>
				
		</s:form>
	</div>
</body>
</html>