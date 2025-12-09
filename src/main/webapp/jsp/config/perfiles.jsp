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
		$(document).ready(function() {
			$('#forma').on('keyup keypress', function(e) {
				var keyCode = e.keyCode || e.which;
				if (keyCode === 13) {	
					e.preventDefault();
					return false;
				}
			});
		});	
	</script>
	
	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "Perfil"; }
		td:nth-of-type(2):before { content: "Nombre"; }
	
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
					<li class="tituloDesktopRosa">Perfiles</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Vizualizaci&oacute;n de Perfiles</div>
		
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
			
			
			
	<s:form name="perfil" id="perfil_fomr" action="perfil-perfilGetAll" namespace="/Config" onsubmit="showLoader();" method="get">			
	
			<div class="area2">
				<div class="botonGris02">Vizualizaci&oacute;n de Perfiles</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>				
				
						
				<div class="fondoForm">
		    		<br>
		    		<br>
		    		<div id="secTabla" class="capaTablaResp">
						<table role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Perfil</th>
									<th role="columnheader">Nombre</th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator value="listPerfil">  
							
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><s:property value="perfilId"/></td>
									<td role="cell" class="renglonCelda"><s:property value="PerfilNombre"/></td>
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
		</s:form>
	</div>
	
	
		


</body>
</html>