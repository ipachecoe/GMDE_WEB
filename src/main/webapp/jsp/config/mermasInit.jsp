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
		
		
		//function getTarifas() {
		//	$(".loader").fadeIn();
		//	document.getElementById('form_red').action = 'tarifa-redGetCentro.action';
		//	document.getElementById('form_red').submit();
		//	$(".loader").fadeOut("slow");
		
		//	}
		
		function operacion(op)
		{
			if(op == 'N')
			{
				$(".loader").fadeIn();
				document.getElementById('form_merma').action="mermas-nuevasmermas.action";
				document.getElementById('form_merma').submit();
				$(".loader").fadeOut("slow");
			}	

			if(op == 'B')
			{
				$(".loader").fadeIn();
				document.getElementById('form_merma').action="mermas-getmermas.action";
				document.getElementById('form_merma').submit();
				$(".loader").fadeOut("slow");
			}		
			
		}
	</script>
	
	<style>

	@media screen and (max-device-width: 767px) {
	td:nth-of-type(1):before { content: "Centro"; }
	td:nth-of-type(2):before { content: "Fecha Recolección"; }
	td:nth-of-type(3):before { content: "3PL"; }	
	td:nth-of-type(4):before { content: "No.Guia"; }
	td:nth-of-type(5):before { content: "Importe Reclamado"; }
	td:nth-of-type(6):before { content: "Importe Recuperado"; }
	td:nth-of-type(7):before { content: "Tipo Incidencia"; }
	td:nth-of-type(8):before { content: "Descripcion"; }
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
					<li>Configurar<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Mermas</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Configuraci&oacute;n de Mermas</div>
		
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
			<s:if test="getFieldErrors().get('warning') != null">
			<div class="cuadroAmarillo" id="mi_msj_war">
				<p>
					<s:text name="getFieldErrors().get('warning')"></s:text>
				</p>
				<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
					onclick="cerrar('mi_msj_war');">
			</div>
		</s:if>
			
			
	<s:form id="form_merma" action="mermas-initMermas"  namespace="/Config"  method="post" onsubmit="showLoader();"> 	
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Mermas</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>	
				
						
				<div class="fondoForm">
		    		<br><br>
		    		
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Centro :</li>
						<li class="rformaTexto">
						
						<s:select name="mermas.centroEnvia"
								id="_mermacentro" class="campo" list="listcenter" listKey="centroId"
								listValue="centroNombre" headerKey="" headerValue="-- SELECCIONAR --" />
						</li>
							<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err__mermacentro') != null">
								<s:property value="getFieldErrors().get('err__mermacentro')[0]" />
								<script>
									document.getElementById('__mermacentro').focus();
								</script>
							</s:if></li>
					</ul>					
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>3PL:</li>
						<li class="rformaTexto">
						
						<s:select name="mermas._3PLID"
								id="_3PLIDmer" cssClass="campo" list="list_3pl" listKey="_3PLID"
								listValue="_3PLNombre" headerKey=""
								headerValue="-- SELECCIONAR --" />
								
						</li>
							<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLIDmer') != null">
								<s:property value="getFieldErrors().get('err_3PLIDmer')[0]" />
								<script>
									document.getElementById('_3PLIDmer').focus();
								</script>
							</s:if></li>
					</ul>
					
					<ul class="renglonForma"> 
							<li class="lt14ngro"><span class="lt13rojo">*</span>AÑO:</li>
						<li class="rformaTexto">	
						<s:select name="mermas.anio" 
								id="_anioMerma" cssClass="campo" list="List_anio"  
								 headerKey=""
								headerValue="-- SELECCIONAR --" />	
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_anioMerma') != null">
								<s:property value="getFieldErrors().get('err_anioMerma')[0]" />
								<script>
									document.getElementById('_anioMerma').focus();
								</script>
							</s:if></li>
					</ul>
					
				 <ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Mes:</li>
						<li class="rformaTexto"><s:select name="mermas.mes"
								id="_mermasMes" class="campo" list="listTiempoMes" listKey="id"
								listValue="value" headerKey="" headerValue="-- SELECCIONAR --" />
						</li>
					<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_mermasMes') != null">
								<s:property value="getFieldErrors().get('err_mermasMes')[0]" />
								<script>
									document.getElementById('_mermasMes').focus();
								</script>
							</s:if></li>
					</ul>
		    		
		    		<br><br>
		    		<div id="secTabla" class="capaTablaResp">
						<table role="table" id="genericTable" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Centro</th> 							
									<th role="columnheader">Fecha Recolección</th>
									<th role="columnheader">3PL</th>
									<th role="columnheader">No.Guia</th>									
									<th role="columnheader">Importe Reclamado</th>
									<th role="columnheader">Importe Recuperado</th>
									<th role="columnheader">Tipo Incidencia</th>
									<th role="columnheader">Descripcion</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader"><input type="text" id="cpDestino_fitro" class="campoFiltro" onkeyup="FunctionFiltro(0, this.id)"/></th>
									<th role="columnheader"><input type="text" id="_3pl_filtro" class="campoFiltro" onkeyup="FunctionFiltro(1, this.id)"/></th>
									<th role="columnheader"></th>
									<th role="columnheader"></th>
									<th role="columnheader"></th>
									<th role="columnheader"></th>
									<th role="columnheader"></th>
									<th role="columnheader"></th>									
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator value="listMermasinit"> 
							
								<tr role="row" class="renglonRegistro">									
									<td role="cell" class="renglonCelda"> <s:property value="centroEnvia"/></td> 
									<td role="cell" class="renglonCelda"><s:property value="fechaRecol"/></td>
									<td role="cell" class="renglonCelda"><s:property value="_3PLID"/></td>
									<td role="cell" class="renglonCelda"><s:property value="GuiaID"/></td>
									<td role="cell" class="renglonCelda"><s:property value="impReclam"/></td>
									<td role="cell" class="renglonCelda"><s:property value="impRecup"/></td>
									<td role="cell" class="renglonCelda"><s:property value="tipoIncidente"/></td>
									<td role="cell" class="renglonCelda"><s:property value="comentarios"/></td>					
								</tr>								
								</s:iterator>
							</tbody>
						</table>
						</div>
					<br>
		    		<br>
					
				</div>	
				<br>				
			</div>
			
			<br>
		
		
		<div class="secBotones">			
			
			<s:if test="privAll == true">
				<button class="botonGris03DescargaM" id="bt_guardar"	type="button" onClick="operacion('B');">Buscar</button>
				<button class="botonRosaM" id="benviar" type="button" onclick= "operacion('N');">Nuevo</button>			
			</s:if> <s:elseif test="privCreate == true">	
                <button class="botonGris03DescargaM" id="bt_guardar"	type="button" onClick="operacion('B');">Buscar</button>
				<button class="botonRosaM" id="benviar" type="button" onclick= "operacion('N');">Nuevo</button>
			</s:elseif><s:elseif test="privDelete == true">
			
			</s:elseif> <s:elseif test="privReed == true">
			    <button class="botonGris03DescargaM" id="bt_guardar"	type="button" onClick="operacion('B');">Buscar</button>
				<button class="botonRosaM" id="benviar" type="button" onclick= "operacion('N');">Nuevo</button>
			</s:elseif><s:elseif test="privUpdate == true">
			</s:elseif>		
			
			
				</div>
		
		
		
		</div>
	</s:form>
	
	
	
 

</body>
</html>