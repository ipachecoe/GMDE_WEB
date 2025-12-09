<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags" %> 
<%@ taglib  uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.liverpool.fourpl.helpers.json.service.JsonHelper" %>
<!DOCTYPE html>
<html>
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
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/BrowserPrint-2.0.0.75.min.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/printZPL.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/gmde-modal-dialog.js"></script>
	<script type="text/javascript">
		var page = 0;
		var pageRecrods = 10;
		var filterTriggerTimeOut;
		var tableFilter;
		$(window).load(function() {
		    $(".loader").fadeOut("slow");
		});
		if (document.readyState !== 'loading') {
			$(".loader").fadeOut("slow");
		} else {
			document.addEventListener("DOMContentLoaded", function(){
				var inputJsonTableFilter = document.getElementById("jsonTableFilter")
				if(inputJsonTableFilter && inputJsonTableFilter.value){
					tableFilter = JSON.parse(inputJsonTableFilter.value);
					if(tableFilter.filters){
						for (let [key, value] of Object.entries(tableFilter.filters)) {
                            if(key == "circuitoActivo"){
                            	document.getElementById("fltr_"+key).value = (value == undefined ? "Todos" : (value ? "Activo" : "Inactivo")); 
                            }else{
                            	document.getElementById("fltr_"+key).value = value
                            }
							
						}
					}
                    if(tableFilter.records){
                    	document.getElementById("rowsSelected").value = tableFilter.records
                    	pageRecrods = tableFilter.records;
                    }
					page = tableFilter.offset / pageRecrods; 
				}
				document.getElementById("navPage").innerHTML = page;
		        $(".loader").fadeOut("slow");
		    });
		}
        
		function nextPage(){
	        var rows = document.getElementsByClassName("renglonRegistro");
	        if(!rows || rows.length <= 0){
	            return;
	        }
	        page++;
	        FunctionAuditFiltro(false, false);
	    }
	    
	    function beforePage(){
	        if(page <= 0){  
	            page = 0;
	            return;
	        }
	        page--;
	        FunctionAuditFiltro(false, false);
	    }
	    
	    function FunctionAuditFiltro(resetPage, waitForMoreInput) {
	        
	        clearTimeout(filterTriggerTimeOut);
	        var inputsFilter = document.getElementById("rowFilters").querySelectorAll('[id^="fltr_"]');
	        var input;
	        if(resetPage){
	            page = 0;
	        }
	        pageRecrods = document.getElementById("rowsSelected").value;
	        tableFilter = {"records" : pageRecrods, "offset" : pageRecrods * page, "filters" : {}}
	        
	        for (i = 0; i < inputsFilter.length; i++) {
	            
	            input = inputsFilter[i];
	        
	            if(input.value){
	            	tableFilter["filters"][input.name] = input.value;
	            }
                if(input.name == "circuitoActivo"){
                    if(input.value == 'Todos'){
                    	tableFilter["filters"]["circuitoActivo"] = null;
                    }else if(input.value == 'Activo'){
                    	tableFilter["filters"]["circuitoActivo"] = true;
                    }else {
                    	tableFilter["filters"]["circuitoActivo"] = false;
                    }
                }
	        }
	        
	        var jsonTableFilter = document.getElementById("jsonTableFilter");
	        jsonTableFilter.value = JSON.stringify(tableFilter);
	        
	        filterTriggerTimeOut = setTimeout(function(){
	            $(".loader").fadeIn();
	            document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-loadRoutes.action";
	            document.getElementById('logisticRouteForm').enctype = "";
	    		document.getElementById('logisticRouteForm').submit();
	        },waitForMoreInput ? 1000 : 0);
	        
	    }
	    function cargarArchivoCrear() {
	    	$(".loader").fadeIn();
	    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-crearTrazos.action";
	    	document.getElementById('logisticRouteForm').enctype = "multipart/form-data";
    		document.getElementById('logisticRouteForm').submit();
	    }
	    function cargarArchivoEliminar() {
	    	$(".loader").fadeIn();
	    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-eliminarTrazos.action";
	    	document.getElementById('logisticRouteForm').enctype = "multipart/form-data";
    		document.getElementById('logisticRouteForm').submit();
	    }
	    function eliminarTrazo(centroRecibe, cp, centroCircuito, tipoEntrega) {
	    	$(".loader").fadeIn();
            
	    	var centroRecibeSelected = document.getElementById("centroRecibeSelected");
	    	var centroCircuitoSelected = document.getElementById("centroCircuitoSelected");
            var cpSelected = document.getElementById("cpSelected");
            var tipoEntregaSelected = document.getElementById("tipoEntregaSelected");
            
            centroRecibeSelected.value = centroRecibe;
            centroCircuitoSelected.value = centroCircuito;
            cpSelected.value = cp;
            tipoEntregaSelected.value = tipoEntrega;
            
	    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-eliminarTrazo.action";
	    	document.getElementById('logisticRouteForm').enctype = "";
    		document.getElementById('logisticRouteForm').submit();
	    }
	    function gotoCrearTrazo() {
	    	$(".loader").fadeIn();
	    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-initCrear.action";
	    	document.getElementById('logisticRouteForm').enctype = "";
    		document.getElementById('logisticRouteForm').submit();
	    }
	    
	    function eventoTrazo() {
	    	$(".loader").fadeIn();
	    	document.getElementById('logisticRouteForm').action = "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-showEventosTrazo.action";
	    	document.getElementById('logisticRouteForm').enctype = "";
    		document.getElementById('logisticRouteForm').submit();
	    }
	    
	    function descargarCSVV2() {
	        $(".loader").fadeIn();

	        const form = document.getElementById('logisticRouteForm');

	        form.removeAttribute("onsubmit");
	        form.setAttribute("method", "post");
	        form.setAttribute("enctype", "");

	        form.setAttribute("action",
	            "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-descargarTrazoCsv.action"
	        );

	        console.log("Action final:", form.action);

	        form.submit();
	        $(".loader").fadeOut("slow");
	    }


	    function previewFile(input, idLabel){
            var filename = $('input[type=file]').val().split('\\').pop();

            if(filename){
	            $("#"+idLabel).html(filename);
            }
        }

	</script>
	<script type="text/javascript">
$(document).ready(function() {
    // Mostrar loader al cargar la página
    $(window).on("load", function() {
        $(".loader").fadeOut("slow");
    });

    // Manejar clic en el enlace del centro
    $(document).on("click", ".linkCentro", function(e) {
        e.preventDefault();

        // Obtener valores del data attribute
        const centroRecibe = $(this).data("centro");
        const cp = $(this).data("cp");

        if (!centroRecibe || !cp) {
            alert("No se pudo obtener el centro o el código postal del trazo.");
            return;
        }

        // Mostrar loader
        $(".loader").fadeIn();

        // Crear formulario dinámico y enviar los datos al backend
        const form = $("<form>", {
            method: "post",
            action: "${pageContext.request.contextPath}/LogisticRoute/logisticRoute-initActualizar.action"
        });

        form.append($("<input>", {
            type: "hidden",
            name: "centroRecibeSelected",
            value: centroRecibe
        }));

        form.append($("<input>", {
            type: "hidden",
            name: "cpSelected",
            value: cp
        }));

        // Agregar el formulario al body y enviarlo
        $("body").append(form);
        form.submit();
    });
});
</script>

	
</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>

 	<s:form name="logisticRouteForm" id="logisticRouteForm" action="logisticRoute-initTable" namespace="/LogisticRoute" method="post" onsubmit="showLoader();">
 		<s:hidden id="jsonTableFilter" name="jsonTableFilter" />
        <s:hidden id="centroRecibeSelected" name="centroRecibeSelected" />
        <s:hidden id="cpSelected" name="cpSelected"  />
        <s:hidden id="centroCircuitoSelected" name="centroCircuitoSelected"  />
        <s:hidden id="tipoEntregaSelected" name="tipoEntregaSelected"  />
 		<!--section id="content" -->
		<div class="rps-container">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Log&iacute;stica<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Trazo</li>
				</ul>
			</div>
			<div class="botonGris02M">Trazo log&iacute;stico</div>
		
			<!-- notificaciones -->
			<div class="rps-container-notification">
				<s:if test="getFieldErrors().get('errors') != null">
					<div class="cuadroRojo" id="mi_msj_err"> <p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
				</s:if>
				<s:if test="getFieldErrors().get('ok') != null">
					<div class="cuadroVerde" id="mi_msj_ok"> <p><s:text name="getFieldErrors().get('ok')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');"></div>
				</s:if>
				<s:if test="getFieldErrors().get('warning') != null">
					<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('warning')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
				</s:if>
			</div>
			<div class="rps-container-botones">
				
				<div class="rps-boton">
					<button class="botonRosaM" id="bt_nuevo" type="button" onclick="gotoCrearTrazo();">Crear trazo</button>
				</div>
			</div>
			<div class="rps-container-table">
		    	<br/>
				<table id="genericTable" role="table" class="rps-table">
					<thead role="rowgroup">
						<tr role="row" class="leyendaPagsD">
							<th role="columnheader">Locaci&oacute;n que recibe</th>
							<th role="columnheader">Es Circuito</th>
							<th role="columnheader">Bodega Circuito</th>
							<th role="columnheader">CP</th>
							<th role="columnheader">Bodega Pivote</th>
							<th role="columnheader">Tipo Entrega</th>
							<th role="columnheader">Acciones</th>
						</tr>
						<tr role="row" class="leyendaPagsD" id="rowFilters">
							<th role="columnheader">
								<input id="fltr_centroRecibe" name="centroRecibe" type="text" class="campoFiltro" oninput="FunctionAuditFiltro(true, true)" />
							</th>
							<th role="columnheader">
                                <select id="fltr_circuitoActivo" name="circuitoActivo" oninput="FunctionAuditFiltro(true, false)" class="campoFiltro">
                                    <option selected="selected">Todos</option>
                                    <option>Activo</option>
                                    <option>Inactivo</option>
                                </select>
                            </th>
							<th role="columnheader">
								<input id="fltr_centroCircuito" name="centroCircuito" type="text"  class="campoFiltro" oninput="FunctionAuditFiltro(true, true)"/>
							</th>
							<th role="columnheader">
								<input id="fltr_cp" name="cp" type="text"  class="campoFiltro" oninput="FunctionAuditFiltro(true, true)"/>
							</th>
							<th role="columnheader">
								<input id="fltr_centroPivote" name="centroPivote" type="text"  class="campoFiltro" oninput="FunctionAuditFiltro(true, true)"/>
							</th>
							<th role="columnheader">
                                <select id="fltr_tipoEntrega" name="tipoEntrega" oninput="FunctionAuditFiltro(true, false)" class="campoFiltro">
                                    <option value="0" selected="selected">Todos</option>
                                    <option value="1">C&amp;C</option>
                                    <option value="2">Cliente</option>
                                </select>
                            </th>
							<th role="columnheader"></th>
						</tr>
					</thead>
					<tbody role="rowgroup">
						<s:iterator value="lstLogisticRoutes" var="route">

							<tr role="row" class="renglonRegistro">
								<td role="cell" class="renglonCelda textAlignLeft"><a
									href="#" class="linkCentro"
									data-centro="<s:property value='centroRecibe'/>"
									data-cp="<s:property value='cp'/>"
									style="color: #E10098; text-decoration: none;">
										<s:property value="centroRecibe" />
								</a></td>

								<td role="cell" class="renglonCelda"><input type="checkbox"
									disabled="disabled" ${route.circuitoActivo ? 'checked' : ''} />
								</td>
								<td role="cell" class="renglonCelda textAlignLeft"><s:property
										value="centroCircuito" /></td>
								<td role="cell" class="renglonCelda"><s:property value="cp" />
								</td>
								<td role="cell" class="renglonCelda textAlignLeft"><s:property
										value="centroPivote" /></td>
								<td role="cell" class="renglonCelda textAlignLeft"><s:iterator
										var="te" value="%{#attr.SESION_LST_TIPO_ENTREGA}" status="i">
								        ${te.getId().equals(tipoEntrega)?te.getNombre():''}
	                                </s:iterator></td>
								<td role="cell" class="renglonCelda"><a class="lt13rosa"
									onclick="eliminarTrazo('${centroRecibe}', '${cp}', '${centroCircuito}', '${tipoEntrega}');"
									style="cursor: pointer;"> <img
										src="${pageContext.request.contextPath}/img/delete.jpg"
										style="width: 1.5em;" title="Eliminar" alt="Eliniar">
								</a></td>
							</tr>
						</s:iterator>
					</tbody>
				</table>
                <hr />
				<div class="auditPagginator">
                    <div id="wrapper">
                        <div id="navBefore"><img src="${pageContext.request.contextPath}/img/navbefore.png" onclick="beforePage()"></div>
                        <div id="navPage"></div>
                        <div id="navNext"><img src="${pageContext.request.contextPath}/img/navnext.png" onclick="nextPage()"></div>
                    </div>
                    <div class="rowsPagginator">
                        <select id="rowsSelected" oninput="FunctionAuditFiltro(true, false)" class="campo">
                            <option selected="selected">10</option>
                            <option>30</option>
                            <option>50</option>
                            <option>100</option>
                        </select>
                    </div>
                </div>
			</div>
			<br/>
					
			<div class="rps-container-botones">
				
				<div class="rps-boton">
					<button class="botonRosaM" id="bt_nuevo" type="button" onclick="eventoTrazo();">Eventos</button>
				</div>
				<div class="secFile">
					<div class="inpFile">
						<p id="lblFileUpload">
					    	Selecciona un archivo
					    </p>
						<label for="fileUpload">
						    <img  src="${pageContext.request.contextPath}/img/iconFolder.png"/>
						</label>
						<s:file name="fileTrazos" onchange="previewFile(this, 'lblFileUpload')" id="fileUpload"/>
					</div>
				</div>
				<div class="rps-boton">
					<button class="botonRosaM" id="bt_nuevo" type="button" onclick="cargarArchivoCrear();">Cargar trazos</button>
				</div>
				<div class="rps-boton">
					<button class="botonRosaM" id="bt_nuevo_csv" type="button" onclick="descargarCSVV2();">Descargar trazo</button>
				</div>
			</div>
			
		</div>
        <c:if test="${resultadoBatch != null && !resultadoBatch.isEmpty()}">
            <div id="md-results">
                <div class="rps-container-table">
                    <br/>
                    <table id="genericTable" role="table" class="rps-table">
                        <thead role="rowgroup">
                            <tr role="row" class="leyendaPagsD">
                                <th role="columnheader"># Linea</th>
                                <th role="columnheader">Error</th>
                            </tr>
                        </thead>
                        <tbody role="rowgroup">
                            <s:iterator value="resultadoBatch" var="line">
                                <tr role="row" class="renglonRegistro">
                                    <td role="cell" class="renglonCelda textAlignLeft"> 
                                        ${line.key}
                                    </td>
                                    <td role="cell" class="renglonCelda textAlignLeft"> 
                                        ${line.value}
                                    </td>
                                </tr>
                            </s:iterator>
                        </tbody>
                    </table>
                </div>
            </div>
            <script>
                addModalDialog("md-results", 'Resultado');
                showDialogOK('md-results');
            </script>
        </c:if>
	</s:form>
</body>
</html>