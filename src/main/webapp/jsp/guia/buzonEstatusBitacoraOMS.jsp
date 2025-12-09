<%@ taglib prefix="s" uri="/struts-tags"%>  
<!DOCTYPE html>
<html lang="es">
<head>
<title>4PL Liverpool</title>
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta http-equiv="Expires" content="never">
<meta http-equiv="CACHE-CONTROL" content="Private">
<title>4PL Liverpool</title>
<!-- Cargamos Jquery desde su directorio CDN -->
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/styles.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/basicos.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/movil.css"
	media="(max-device-width:767px)">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/desktop.css"
	media="(min-device-width:768px)">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/fonts.css">

<meta name="viewport"
	content="width=device-width, initial-scale=1.0,user-scalable=no">

<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/util.js"></script>
	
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
	
	function operacion(op)
	{
		if(op == 'N')
		{			
			$(".loader").fadeIn()
			document.getElementById('form_centrosAc').action="center-nuevocenter.action";
			document.getElementById('form_centrosAc').submit();
			$(".loader").fadeOut("slow");
		}
		if(op == 'V')
		{			
			$(".loader").fadeIn()
			document.getElementById('form_centrosAc').action="center-initCentros.action?mostrarMapa=true";
			document.getElementById('form_centrosAc').submit();
			$(".loader").fadeOut("slow");
		}
	}
	
	 function regresarC() {
         document.getElementById('form_centrosAc').action = "${pageContext.request.contextPath}/Guia/guia-regresaGuiaEstatus.action";
         document.getElementById('form_centrosAc').submit();
     }
    
    <th role="columnheader">Orden</th>
    <th role="columnheader">LP</th>
	<th role="columnheader">Guia</th>
	<th role="columnheader">Estatus OMS</th>
	<th role="columnheader">Estatus Gestor</th>
	<th role="columnheader">Estatus ID</th>
	<th role="columnheader">Estatus Envio</th>
	<th role="columnheader">Fecha envio status</th>
	
</script>
<style>
	@media screen and (max-device-width: 767px) {

	td:nth-of-type(1):before {
	content: "Orden";
	}
		td:nth-of-type(2):before {
	content: "LP";
	}
		td:nth-of-type(3):before {
	content: "Guia";
	}
		td:nth-of-type(4):before {
	content: "Estatus OMS";
	}
		td:nth-of-type(5):before {
	content: "Estatus Gestor";
	}
	    td:nth-of-type(6):before {
	content: "Estatus ID";
	}
	    td:nth-of-type(7):before {
    content: "Estatus Envio";
    }
        td:nth-of-type(8):before {
    content: "Fecha envio status";
    }
   
	}
</style>
</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>

	<div class="area">

		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Configurar
				<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Buzon</li>
			</ul>
		</div>

			<div class="botonGris02M">Bitacora Buzon</div>

			<!-- notificaciones -->
					<s:if test="getFieldErrors().get('OK') != null">
				<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
				</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
			    </div>
			</s:if>
				
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err"> 
				<p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>		
				
	<s:form id="form_centrosAc" action="center-nuevocenter" namespace="/Config" onsubmit="showLoader();"  method="post">
			<div class="area2">
				<div class="botonGris02">Bitacora Buzon Estatus</div>
					
				<div class="fondoForm">
					<br> <br>
					<div id="secTabla" class="capaTablaResp">
					<table id="genericTable" role="table" class="tablaResp">
						<thead role="rowgroup">
							<tr role="row" class="leyendaPagsD">
							    <th role="columnheader">Orden</th>
							    <th role="columnheader">LP</th>
								<th role="columnheader">Guia</th>
								<th role="columnheader">Estatus OMS</th>
								<th role="columnheader">Estatus Gestor</th>
								<th role="columnheader">Estatus ID</th>
								<th role="columnheader">Estatus Envio</th>
								<th role="columnheader">Fecha envio status</th>
								
							</tr>
							<tr role="row" class="leyendaPagsD">
								<th role="columnheader"></th>
								<th role="columnheader">
								    <input type="text" id="_guiaEstatus4PL" class="campoFiltro" onkeyup="FunctionFiltro(4, this.id);"/>
								</th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								<th role="columnheader"></th>
								
							</tr>
						</thead>
						<tbody role="rowgroup">
						<s:iterator value="lstBitaEstaOMS">
							<tr role="row" class="renglonRegistro">
								<td role="cell"class="renglonCelda"><s:property value="orden"/></td> 
								<td role="cell"class="renglonCelda"><s:property value="lp" /></td>
								<td role="cell"class="renglonCelda"><s:property value="guia" /></td>
								<td role="cell"class="renglonCelda"><s:property value="estatusOMS" /></td>
								<td role="cell"class="renglonCelda"><s:property value="estatusGestor" /></td>
								<td role="cell"class="renglonCelda"><s:property value="estatusId" /></td>
								<td role="cell"class="renglonCelda"><s:property value="statusEnvio" /></td>
								<td role="cell"class="renglonCelda"><s:property value="fechaCreacion"/></td>
								
							</tr>							
							</s:iterator>					
						</tbody>
					</table>
					</div>
					<br> <br>

				</div>
				<br>
			</div>

			<br>

			<div class="secBotones">
				<!--button class="botonGris03RegresaM" id="cancelar" type="button" onclick="atras('algo');">Cancelar</button-->
            <button class="botonGris03RegresaM" id="bregresar" type="button" onclick="regresarC();">Regresar</button>
			</div>
			
		</s:form>
	</div>

</body>
</html>