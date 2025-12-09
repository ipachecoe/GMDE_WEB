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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css"	media="(max-device-width:767px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">


<meta name="viewport"
	content="width=device-width, initial-scale=1.0,user-scalable=no">

<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>    
			<script type="text/javascript">
			$(window).load(function() {
				$(".loader").fadeOut("slow");
			});
			</script>
	<script type="text/javascript">
		$(document).ready(function() {
			$('#forma').on('keyup keypress', function(e) {
				var keyCode = e.keyCode || e.which;
				if (keyCode === 13) {	
					e.preventDefault();
					return false;
				}
			});
		});	
		
		function obtenerEstatus3PL(){
			$(".loader").fadeIn();
			document.getElementById('form_estatus').action = "${pageContext.request.contextPath}/Config/estatus-initEstatus.action";
			document.getElementById('form_estatus').submit();
		}
		
		function operacion(op)
		{
			if(op == 'N')
			{
				$(".loader").fadeIn();
				document.getElementById('form_estatus').action="estatus-nuevoEstatus.action";
				document.getElementById('form_estatus').submit();
				$(".loader").fadeOut("slow");
			}
		}
	
		
	</script>

	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "3PL"; }
		td:nth-of-type(2):before { content: "Tipo de equivalencia"; }
		td:nth-of-type(3):before { content: "Estatus 3PL"; }
		td:nth-of-type(4):before { content: "Estatus 4PL"; }
		td:nth-of-type(5):before { content: "Estatus GMDE"; }
		td:nth-of-type(6):before { content: "Estatus OMS"; }
		td:nth-of-type(7):before { content: "Tipo Centro"; }
		td:nth-of-type(8):before { content: "Envio Micrositio"; }
		td:nth-of-type(9):before { content: "Alerta"; }
		td:nth-of-type(10):before { content: "Cabecero"; }
		td:nth-of-type(11):before { content: "Titulo"; }
		td:nth-of-type(12):before { content: "Descripcion"; }
		td:nth-of-type(13):before { content: "Color"; }
		
	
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
					<li class="tituloDesktopRosa">Estatus</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Configuraci&oacute;n de Estatus</div>
		
			
			<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
				<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
				</p>
			    <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
			    </div>
			</s:if>
				
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err"> 
				<p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>
			
			
	<s:form  id="form_estatus"  action="estatus-nuevoEstatus" namespace="/Config" onsubmit="showLoader();" method="post">	
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Estatus</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
										
				<div class="fondoForm">
		    		<br>
		    		<s:if test="isAdmin()">
					<ul class="renglonForma">
						<li class="lt14ngro">Empresa:</li>
						<li class="rformaTexto">						
							<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
								list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
								headerKey="" onchange="obtenerEstatus3PL();"/>
								
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_empresaID') != null">
								<s:property value="getFieldErrors().get('err_empresaID')[0]"/>
								<script>document.getElementById('empresaID').focus();</script>
							</s:if>
						</li>
					</ul>
					</s:if>
		    		<br>
		    		<div id="secTabla" class="capaTablaResp">
						<table id="genericTable" role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">3PL</th>
									<th role="columnheader">Tipo de equivalencia</th>
									<th role="columnheader">Estatus 3PL</th>
									<th role="columnheader">Estatus 4PL</th>
									<th role="columnheader">Estatus GMDE</th>
									<th role="columnheader">Estatus OMS</th>
									<th role="columnheader">Tipo Centro</th>
									<th role="columnheader">Env&iacute; Micrositio</th>
									<th role="columnheader">Alerta</th>
									<!-- th role="columnheader">Push ATG</th>	 -->								
									<th role="columnheader">Cabecero</th>
									<th role="columnheader">T&iacute;tulo</th>
									<th role="columnheader">Descripci&oacute;n</th>
									<th role="columnheader">Color Cabecero</th>
									<!-- th role="columnheader">Notifica Sistemas</th-->
								</tr>
								
								<tr role="row" class="leyendaPagsD">					
									<th role="columnheader">
										<input id="3PL_filtro"  type="text"  class="campoFiltro" maxlength="10"
										 onkeyup="FunctionFiltro(0, this.id)" 
										oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
									</th> 
									<th role="columnheader"></th>
									<th role="columnheader">
										<input id="E3PL_filtro"  type="text"  class="campoFiltro" maxlength="10"
										 onkeyup="FunctionFiltro(2, this.id)" 
										oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
									</th>
									<th role="columnheader">
										<input id="E4PL_filtro"  type="text"  class="campoFiltro" maxlength="10"
										 onkeyup="FunctionFiltro(3, this.id)" 
										oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
									</th>
									<th role="columnheader">
										<input id="EGMDE_filtro"  type="text"  class="campoFiltro" maxlength="10"
										 onkeyup="FunctionFiltro(4, this.id)" 
										oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
									</th>
									<th role="columnheader">
										<input id="EOMS_filtro"  type="text"  class="campoFiltro" maxlength="10"
										 onkeyup="FunctionFiltro(5, this.id)" 
										oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
									</th>
									<th role="columnheader"></th>
									<th role="columnheader">
										<input id="Envio_filtro"  type="text"  class="campoFiltro" maxlength="10"
										 onkeyup="FunctionFiltro(7, this.id)" 
										oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
									</th>
									<th role="columnheader">
										<input id="Warn_filtro"  type="text"  class="campoFiltro" maxlength="10"
										 onkeyup="FunctionFiltro(8, this.id)" 
										oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
									</th>
									
									<th role="columnheader"></th>
									<th role="columnheader"></th>
									<th role="columnheader"></th>
									<th role="columnheader"></th>
									
								</tr>
							</thead>
							<tbody role="rowgroup">
							<s:iterator value="listEstatsus">  
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda">
									<s:a class="lt13rosa"  action="estatus-estatusGet.action">
									<s:property value="_3plid"/> -									
									<s:property value="nombre"/> 
									<s:param name="estatus._3plid" value="_3plid" />
									<s:param name="estatus.nombre" value="nombre" />									 
									<s:param name="estatus.estatusEnt3PL" value="estatusEnt3PL" />
									<s:param name="estatus.tipoCentro" value="tipoCentro" />
									<s:param name="estatus.estatusCausal" value="estatusCausal" />
									</s:a>									
									</td>
								    <td role="cell" class="renglonCelda"><s:property value="estatusCausal"/></td>
									<td role="cell" class="renglonCelda"><s:property value="estatusEnt3PL"/></td>
									<td role="cell" class="renglonCelda"><s:property value="estatusEntLiv"/></td>
									<td role="cell" class="renglonCelda">
										<s:if test="estatusEntGmde != null">
											<s:property value="estatusEntGmde"/>
										</s:if>&nbsp;
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="estatusEntOms != null">
											<s:property value="estatusEntOms"/>
										</s:if>&nbsp;
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="tipoCentro.equals(\"A\")">
											Alm&aacute;cen
										</s:if>
										<s:elseif test="tipoCentro.equals(\"B\")" >
											Bodega
										</s:elseif>
										<s:else>
											Alm&aacute;cen/Bodega
										</s:else>										
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="estatusEntEnvio.equals(\"1\")">
											Activo
										</s:if>
										<s:elseif test="estatusEntEnvio.equals(\"0\")" >
											Inactivo
										</s:elseif>&nbsp;
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="estatusEntWarning.equals(\"1\")">
											Activo
										</s:if>
										<s:elseif test="estatusEntWarning.equals(\"0\")" >
											Inactivo
										</s:elseif>&nbsp;
									</td>
								 <!--	<td role="cell" class="renglonCelda">
										<s:if test="estatuPushATG.equals(\"1\")">
											Activo
										</s:if>
										<s:elseif test="estatuPushATG.equals(\"0\")" >
											Inactivo
										</s:elseif>&nbsp;
									</td>  -->
									<td role="cell" class="renglonCelda">
										<s:if test="estatusEntHeader != null">
											<s:property value="estatusEntHeader"/>
										</s:if>&nbsp;
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="estatusEntTitulo != null">
											<s:property value="estatusEntTitulo"/>
										</s:if>&nbsp;
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="estatusEntDescripcion != null">
											<s:property value="estatusEntDescripcion"/>
										</s:if>&nbsp;
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="estatusEntColor != null">
											<s:property value="estatusEntColor"/>
										</s:if>&nbsp;
									</td>
								<!--	<td role="cell" class="renglonCelda">
										<s:if test="estatusNotificaSistem.equals(\"1\")">
											Activo
										</s:if>
										<s:elseif test="estatusNotificaSistem.equals(\"0\")" >
											Inactivo
										</s:elseif>&nbsp;
									</td>   -->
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
				<button class="botonRosaM" id="benviar" type="button" onclick="operacion('N');">Nuevo</button>
				</s:if>
				 <s:elseif test="privCreate == true">			
						<button class="botonRosaM" id="benviar" type="button" onclick=" operacion('N');">Nuevo</button>
				</s:elseif>
			</div>
				</s:form>
	</div>
	
	


</body>
</html>