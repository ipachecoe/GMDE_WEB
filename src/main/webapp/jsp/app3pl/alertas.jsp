<%@ taglib prefix="s" uri="/struts-tags" %>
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
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movilalert.css" media="(max-device-width:767px)">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktopalert.css" media="(min-device-width:768px)">		
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
	
	<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
  
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>	
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/bootstrap.min.js"></script>
	<script type="text/javascript">
		$(window).load(function() {
		    $(".loader").fadeOut("slow");		    
		});
		function fDownload(fileName, filePath){
			document.getElementById('formDownload').action = 'reportes-download.action?fileName='+fileName+'&filePath='+filePath;
			document.getElementById('formDownload').submit();
		};	
	</script>
	
</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>
			
	<!--section id="content" -->
				
	<div class="area">
		
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>4PL<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Alertas</li>
				</ul>
			</div>			
				
			<div id="alertas">
			<s:hidden id="_fechaHora" name="strFechaHora" />
			<s:if test="%{#session.SESION_LIST_GUIAS_NEE != null}">
				<div class="card" >
			    <div id="headingEnEntrega">
			      <h5 class="mb-0">
			        <button class="btn btn-link botonRosaAlert" data-toggle="collapse" data-target="#collapseEnEntrega" aria-controls="collapseEnEntrega">
			          Guias en Ruta de Entrega
			        </button>
			      </h5>
			    </div>
			
			    <div id="collapseEnEntrega" class="collapse" aria-labelledby="headingEnEntrega" data-parent="#alertas">
			      <div class="card-body">
			        <s:iterator id="destinatario" value="%{#session.SESION_LIST_GUIAS_NEE}">
			        	<fieldset class="cuadroVerdeAlert">
						    <s:if test="#destinatario.getEstatus().equals(\"CAMBIODOM\") || #destinatario.getEstatus().equals(\"SIGDIA\") ">
			        		<legend class="legendAlert">Cambio de Domicilio</legend>
						  	<div class="card cAlerta">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
						  		
						  		<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>

						  	</div>
			        	</s:if>
						<s:elseif test="#destinatario.estatus.equals(\"ENTTIENDA\") ">
			        		<s:if test="#destinatario.centroID.equals(#destinatario.centroIDEntrega) ">
			        			<legend class="legendAlert">Retornar a tienda inicial</legend>
							  	<div class="card cAlerta">
							  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
							  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
							  		<s:hidden id="_centroId" name="#destinatario.centroID" />
							  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
							  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
							  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
							  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
							  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
							  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
							    	<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>
							    	<p class="cardHeaderP">Tienda: <s:if test="#destinatario.centroNombre != null"><s:text name="#destinatario.centroNombre" /></s:if></p>

							  	</div>
			        		</s:if>
			        		<s:else>
			        			<legend class="legendAlert">Retornar a otra tienda</legend>
							  	<div class="card cAlerta">
							  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
							  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
							  		<s:hidden id="_centroId" name="#destinatario.centroID" />
							  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
							  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
							  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
							  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
							  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
							  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
							    	<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>
							    	<p class="cardHeaderP">Tienda: <s:if test="#destinatario.centroNombre != null"><s:text name="#destinatario.centroNombre" /></s:if></p>
							  	</div>
			        		</s:else>
			        	</s:elseif>						  						  
						</fieldset>
					</s:iterator>
			      </div>
			    </div>
			  </div>
				
			</s:if>
			
			<s:if test="%{#session.SESION_LIST_GUIAS_CD != null}">
				<div class="card">
			    <div id="headingCDom">
			      <h5 class="mb-0">
			        <button class="btn btn-link botonRosaAlert" data-toggle="collapse" data-target="#collapseCDom" aria-controls="collapseCDom">
			          Cambio de Domicilio
			        </button>
			      </h5>
			    </div>
			
			    <div id="collapseCDom" class="collapse" aria-labelledby="headingCDom" data-parent="#alertas">
			      <div class="card-body">
			        <s:iterator id="destinatario" value="%{#session.SESION_LIST_GUIAS_CD}">
			        	
			        	<s:if test="#destinatario.bandera == '01' ">
						  	<div class="card cuadroVerdeAlert cAlerta">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
						    	<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>						    	
						  	</div>
		        		</s:if>
		        		<s:else>
						  	<div class="card cuadroAmarilloAlert cAlerta">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
						    	<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>
						  	</div>
		        		</s:else>
					</s:iterator>
			      </div>
			    </div>
			  </div>
				
			</s:if>
			
			<s:if test="%{#session.SESION_LIST_GUIAS_EDT != null}">
				<div class="card">
			    <div id="headingEDT">
			      <h5 class="mb-0">
			        <button class="btn btn-link botonRosaAlert" data-toggle="collapse" data-target="#collapseEDT" aria-controls="collapseEDT">
			          Retorno a otra tienda
			        </button>
			      </h5>
			    </div>
			
			    <div id="collapseEDT" class="collapse" aria-labelledby="headingEDT" data-parent="#alertas">
			      <div class="card-body">
			        <s:iterator id="destinatario" value="%{#session.SESION_LIST_GUIAS_EDT}">
			        	<s:if test="#destinatario.bandera == '01' ">
						  	<div class="card cuadroVerdeAlert cAlerta">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
						    	
					    		<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>
					    		<p class="cardHeaderP">Tienda: <s:if test="#destinatario.centroNombre != null"><s:text name="#destinatario.centroNombre" /></s:if></p>
						    	
						  	</div>
		        		</s:if>
		        		<s:else>
						  	<div class="card cuadroAmarilloAlert cAlerta">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />						    	
					    		<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>
					    		<p class="cardHeaderP">Tienda: <s:if test="#destinatario.centroNombre != null"><s:text name="#destinatario.centroNombre" /></s:if></p>						    	
						  	</div>
		        		</s:else>
					</s:iterator>
			      </div>
			    </div>
			  </div>
				
			</s:if>
			
			<s:if test="%{#session.SESION_LIST_GUIAS_EMT != null}">
				<div class="card">
			    <div id="headingEMT">
			      <h5 class="mb-0">
			        <button class="btn btn-link botonRosaAlert" data-toggle="collapse" data-target="#collapseEMT" aria-controls="collapseEMT">
			          Retorno a tienda inicial
			        </button>
			      </h5>
			    </div>
			
			    <div id="collapseEMT" class="collapse" aria-labelledby="headingEMT" data-parent="#alertas">
			      <div class="card-body">
			        <s:iterator id="destinatario" value="%{#session.SESION_LIST_GUIAS_EMT}">
			        	<s:if test="#destinatario.bandera == '01' ">
						  	<div class="card cuadroVerdeAlert cAlerta">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
						    	
					    		<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>
					    		<p class="cardHeaderP">Tienda: <s:if test="#destinatario.centroNombre != null"><s:text name="#destinatario.centroNombre" /></s:if></p>
						    	
						  	</div>
		        		</s:if>
		        		<s:else>
						  	<div class="card cuadroAmarilloAlert cAlerta">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
						    	
					    		<p class="cardHeaderP">Gu&iacute;a: <s:text name="#destinatario.guiaID" /></p>
					    		<p class="cardHeaderP">Tienda: <s:if test="#destinatario.centroNombre != null"><s:text name="#destinatario.centroNombre" /></s:if></p>
						    	
						  	</div>
		        		</s:else>
					</s:iterator>
			      </div>
			    </div>
			  </div>
				
			</s:if>
			
			<s:if test="%{#session.SESION_LIST_REPORTS != null}">
				<div class="card">
			    <div id="headingCDom">
			      <h5 class="mb-0">
			        <button class="btn btn-link botonRosaAlert" data-toggle="collapse" data-target="#collapseCDom" aria-controls="collapseCDom">
			          Reportes
			        </button>
			      </h5>
			    </div>
			
			    <div id="collapseCDom" class="collapse" aria-labelledby="headingCDom" data-parent="#alertas">
			      <div class="card-body">
			        <s:iterator id="destinatario" value="%{#session.SESION_LIST_REPORTS}">
			        	
			        	<s:if test="#destinatario.bandera == '01' ">
						  	<div class="card cuadroVerdeAlert cAlertaRep">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_enCalle" name="#destinatario.entre_calles" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />
						    	<p class="cardHeaderP"><s:text name="#destinatario.entre_calles" /></p>						    	
						  	</div>
		        		</s:if>
		        		<s:else>
						  	<div class="card cuadroAmarilloAlert cAlertaRep">
						  		<s:hidden id="_guiaID" name="#destinatario.guiaID" />
						  		<s:hidden id="_centroEntrega" name="#destinatario.centroNombre" />
						  		<s:hidden id="_centroId" name="#destinatario.centroID" />
						  		<s:hidden id="_centroEmp" name="#destinatario.centroEmpresa" />
						  		<s:hidden id="_calle" name="#destinatario.calle_cliente" />
						  		<s:hidden id="_enCalle" name="#destinatario.entre_calles" />
						  		<s:hidden id="_numExt" name="#destinatario.num_ext_cliente" />
						  		<s:hidden id="_colonia" name="#destinatario.colonia_cliente" />
						  		<s:hidden id="_delegacion" name="#destinatario.delegacion_municipio_cliente" />
						  		<s:hidden id="_cp" name="#destinatario.cp_cliente" />						  		
						    	<p class="cardHeaderP"><s:text name="#destinatario.entre_calles" /></p>
						  	</div>
		        		</s:else>
					</s:iterator>
			      </div>
			    </div>
			  </div>
				
			</s:if>
			
			</div>
		</div>
	
	<div id="miModal" class="modal">
	  <div class="modal-contenido">
	    <div class="card">
	    	<div class="card-header">
	    		<p class="cardHeaderP" id="_guiaModal"/>	    		
	    		<p class="cardHeaderP" id="_tiendaModal"/>
	    	</div>
	    	<div class="card-body">
	    	<b>Nueva Direcci&oacute;n: </b> <br> <br>	    		
	    		<p id="_direccion"/>
	    	</div> 
	  	</div>    		    
	  </div>  
	</div>
	
	<div id="miModalRep" class="modal">
	  <div class="modal-contenido">
	    <div class="card">
	    	<div class="card-header">
	    		<p class="cardHeaderP" id="_guiaModalRep"/>	 
	    	</div>
	    	<div class="card-body">
	    	<s:form id="formDownload" action="reportes-downloadFile2" namespace="/Alertas">
	    	<b>Descargar Reporte: </b> <br><br>	    		
	    		<p id="_direccionRep"/>	
	    		<p id="_detalleRep"/>	
	    		<p id="_urlDownload"/>	
	    	</s:form>    			    		
	    	</div> 
	  	</div>    		    
	  </div>  
	</div>
	
	<script type="text/javascript">
	var modal = document.getElementById('miModal');
	var modalRep = document.getElementById('miModalRep');
		
		window.addEventListener("click", function(event) {
			if (event.target == modal) {
		    	window.location.assign("#");
		    }
			if (event.target == modalRep) {
		    	window.location.assign("#");
		    }
		});
		
		$(document).on('click','.cAlerta',  function() {	
	    	
	    	var eleGuia 	  = $(this).find('#_guiaID').val();
	    	var eleCentroEnt  = $(this).find('#_centroEntrega').val();
	    	var eleCentroId   = $(this).find('#_centroId').val();
	    	var eleCentroEmp  = $(this).find('#_centroEmp').val();
	    	var eleCalle      = $(this).find('#_calle').val();
	    	var eleNumExt     = $(this).find('#_numExt').val();
	    	var eleColonia    = $(this).find('#_colonia').val();
	    	var eleDelegacion = $(this).find('#_delegacion').val();
	    	var eleCP         = $(this).find('#_cp').val();	 
	    	var eleFechahora  = $('#_fechaHora').val();
	    	
	    	var eleDireccion = "";
	    	if(eleCalle != null && eleCalle != ''){
	    		eleDireccion = eleDireccion + eleCalle;
	    		if(eleNumExt != null && eleNumExt != ''){
		    		eleDireccion = eleDireccion + " " + eleNumExt + ", ";
		    	}else{
		    		eleDireccion = eleDireccion + ", ";
		    	}
		    		
	    	}
	    	if(eleColonia != null && eleColonia != ''){
	    		eleDireccion = eleDireccion + eleColonia + ", ";
	    	}
	    	if(eleDelegacion != null && eleDelegacion != ''){
	    		eleDireccion = eleDireccion + eleDelegacion + ", ";
	    	}
	    	if(eleCP != null && eleCP != ''){
	    		eleDireccion = eleDireccion + eleCP + ".";
	    	}
	    	
	    	document.getElementById('_guiaModal').innerHTML = 'Gu&iacute;a: ' + eleGuia;
	    	if(eleCentroEnt != null && eleCentroEnt != ''){
	    		document.getElementById('_tiendaModal').innerHTML = "Tienda Entrega: " + eleCentroEnt;
	    	}else{
	    		document.getElementById('_tiendaModal').innerHTML = "";
	    	}
	    	if($(this)[0].className == 'card cuadroVerdeAlert cAlerta'){
	    		$(this)[0].className = 'card cuadroAmarilloAlert cAlerta'
	    	}
	    	document.getElementById('_direccion').innerHTML = eleDireccion;
	    		    
	    	var endpoint = '${pageContext.request.contextPath}' + "/Notificacion/checkAlerta.action?strGuiaId=" + eleGuia + "&strFechaHora=" + eleFechahora;
	    	console.log(endpoint);
	    	$.ajax({
	    		type: "POST",
  			    url:  endpoint ,
  			  	dataType : 'json',
				processData : true,
			    async : true,
  			    success: function(respuesta) {
  			    	console.log("ejecucion correcta check");
  			    	$('#_countAlert').text(respuesta);
  			    },
  			    error: function() {
  			      console.log("No se ha podido obtener la información");
  			    }
  			  });
	    	
	    	window.location.assign("#miModal");
	    });
	    
	$(document).on('click','.cAlertaRep',  function() {	
		
		var eleGuia 	  = $(this).find('#_guiaID').val();
		var eleCentroEnt  = $(this).find('#_centroEntrega').val();
		var eleCentroId   = $(this).find('#_centroId').val();
		var eleCentroEmp  = $(this).find('#_centroEmp').val();
		var eleCalle      = $(this).find('#_calle').val();
		var eleEnCalle    = $(this).find('#_enCalle').val();
		var eleNumExt     = $(this).find('#_numExt').val();
		var eleColonia    = $(this).find('#_colonia').val();
		var eleDelegacion = $(this).find('#_delegacion').val();
		var eleCP         = $(this).find('#_cp').val();	 
		var eleFechahora  = $('#_fechaHora').val();
		
		document.getElementById('_guiaModalRep').innerHTML = eleEnCalle;

		if($(this)[0].className == 'card cuadroVerdeAlert cAlertaRep'){
			$(this)[0].className = 'card cuadroAmarilloAlert cAlertaRep'
		}
		document.getElementById('_direccionRep').innerHTML = eleEnCalle;
		document.getElementById('_detalleRep').innerHTML = eleCalle;
		if(!eleCalle.includes("Error")){
			var actionHtml = '<button id="btnDown" type="button" value="download" class="btn btn-info btn-sm" onclick="fDownload(&quot;' + eleCalle + '&quot;,&quot;'+eleColonia+'&quot;)"><img src="${pageContext.request.contextPath}/img/fileExcel.ico" width="20px" height="20px" border="none" /></button>';
			document.getElementById('_urlDownload').innerHTML = actionHtml;
		}else{
			document.getElementById('_urlDownload').innerHTML = "";
		}
		
				
		var endpoint = '${pageContext.request.contextPath}' + "/Notificacion/checkAlerta.action?strGuiaId=" + eleGuia + "&strFechaHora=" + eleFechahora;
		console.log(endpoint);
		$.ajax({
			type: "POST",
			    url:  endpoint ,
			  	dataType : 'json',
			processData : true,
		    async : true,
			    success: function(respuesta) {
			    	console.log("ejecucion correcta check");
			    	$('#_countAlert').text(respuesta);
			    },
			    error: function() {
			      console.log("No se ha podido obtener la información");
			    }
			  });
		
		window.location.assign("#miModalRep");
	});	
	</script>
</body>
</html>