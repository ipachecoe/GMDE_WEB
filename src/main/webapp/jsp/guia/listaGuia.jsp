<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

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
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/BrowserPrint-2.0.0.75.min.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/printZPL.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/guias.js"></script>

    <script type="text/javascript">
        $(window).load(function () {
            $(".loader").fadeOut("slow");
            $('#newRequest').hide();
            $('#arribaNuevaConsulta').hide();
            $('#abajoDetalle').hide();
        });
    </script>
    <script type="text/javascript">
        function regresarC() {
            document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-initGuiaConsulta.action";
            document.getElementById('guia').submit();
        }
        function eliminarGuia() {
            document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-eliminarGuia.action";
            document.getElementById('guia').submit();
            $(".loader").fadeIn("slow");
        }
        function cambiaEstatusGuia() {
            document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-cambiaEstatusGuia.action";
            document.getElementById('guia').submit();
            $(".loader").fadeIn("slow");
        }
        function actualizaEstatus() {
            document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-actualizaEstatus.action";
            document.getElementById('guia').submit();
            $(".loader").fadeIn("slow");
        }
        function pushEstatus() {
            document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-pushEstatus.action";
            document.getElementById('guia').submit();
            $(".loader").fadeIn("slow");
        }
        function consultar() {
            $(".loader").fadeIn();
            document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-consutarGuias.action";
            document.getElementById('guia').submit();
        }
        function muestraNuevaConsulta(){
            $('#newRequest').show(1000);
            $('#arribaNuevaConsulta').show();
            $('#abajoNuevaConsulta').hide();
        }
        function ocultaNuevaConsulta(){
            $('#newRequest').hide(1000);
            $('#abajoNuevaConsulta').show();
            $('#arribaNuevaConsulta').hide();
        }
        function muestraIdUnicoConsulta(){
            $('#showDetailIunico').show(1000);
            $('#arribaIdunicoConsulta').show();
            $('#abajoIdunicoConsulta').hide();
        }
        function ocultaIdUnicoConsulta(){
            $('#showDetailIunico').hide(1000);
            $('#abajoIdUnicoConsulta').show();
            $('#arribaIdunicoConsulta').hide();
        }
        function muestraApartado(){
            $('#showApartado').show(1000);
            $('#arribaApartado').show();
            $('#abajoApartado').hideApartado();
        }
        function ocultaApartado(){
            $('#showApartado').hide(1000);
            $('#abajoApartado').show();
            $('#arribaApartado').hide();
        }
        function muestraDetalle(){
            $('#showDetail').show(1000);
            $('#arribaDetalle').show();
            $('#abajoDetalle').hide();
        }
        function ocultaDetalle(){
            $('#showDetail').hide(1000);
            $('#abajoDetalle').show();
            $('#arribaDetalle').hide();
        } 
    </script>
    
    <script type="text/javascript">
    $(document).ready(function(){
        $('.renglonRegistro').on('click', function(){
            $(this).next('.dropdown-row').slideToggle("fast");
        });
    });
	</script>
    

    <style>
        @media screen and (max-device-width: 767px) {
            td:nth-of-type(1):before {content: "";}
            td:nth-of-type(2):before {content: "Guï¿½a";}
            td:nth-of-type(3):before {content: "3PL";}
            td:nth-of-type(4):before {content: "Repartidor";}
            td:nth-of-type(5):before {content: "CP";}
            td:nth-of-type(6):before {content: "Remision";}
            td:nth-of-type(7):before {content: "LP";}
            td:nth-of-type(8):before {content: "Estatus 3PL";}
            td:nth-of-type(9):before {content: "Estatus";}
            td:nth-of-type(10):before {content: "D\00edas";}
            td:nth-of-type(11):before {content: "Intentos";}
            td:nth-of-type(12):before {content: "Cod. SOMS";}
            td:nth-of-type(13):before {content: "Desc. SOMS";}
            td:nth-of-type(14):before {content: "Cod. EWM";}
            td:nth-of-type(15):before {content: "Desc. EWM";}
        }
    </style>
    
     <style type="text/css">
     .flex-container {
     display: flex;
     flex-direction: row;
     align-items: center; 
     gap: 10px; 
     padding: 10px; 
     background-color: #f8f8f8; 
     }
     .imagen-estatus {
     margin-right: 10px;
     max-width: 200px;
     max-height: 300px;
   }
   .centrado {
       text-align: center;
   }
   div.area {
   				box-sizing: border-box;
   			  margin: 0 auto !important; ; 
   			  padding-left: 0px !important;
   			  width: calc(100vw - 20px) !important;
   			  
   			}
   			div.area2 {
   			  box-sizing: border-box;
   			  margin: 0 auto; 
   			  padding-left: 0px !important;
   			  width: calc(100vw - 20px) !important;
   			  max-width: 1100px !important;
   			  
   			}
			
			
			.tablaResp{
				width:calc(100vw - 30px) !important;
			}
			.alertas{
				display: block !important;
				margin: 0 auto !important; 
				margin-bottom: 1rem !important;
			}
     </style>
     
</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp" %>
<s:form name="guia" id="guia" namespace="/Guia" method="post" onsubmit="showLoader();">
    <!--section id="content" -->
    <select id="selected_device" onchange=onDeviceSelected(this); style="display:none;"></select>
    <div class="area">
        <!-- titulo desktop -->
        <div class="lt11grisD">
            <ul class="tituloDesktop">
                <li>Gu&iacute;as
                <li>
                <li>&nbsp;&gt;&nbsp;</li>
                <li class="tituloDesktopRosa">Consultar</li>
            </ul>
        </div>

        <div class="botonGris02M">Consulta de Gu&iacute;as</div>
        <!-- notificaciones -->
        <s:if test="getFieldErrors().get('errors') != null">
            <div class="cuadroRojo alertas" id="mi_msj_err"><p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img
                    src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
            </div>
        </s:if>
        <s:if test="getFieldErrors().get('ok') != null">
            <div class="cuadroVerde alertas" id="mi_msj_ok"><p><s:text name="getFieldErrors().get('ok')"></s:text></p> <img
                    src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
            </div>
        </s:if>
        <s:if test="getFieldErrors().get('warning') != null">
            <div class="cuadroAmarillo alertas" id="mi_msj_war"><p><s:text name="getFieldErrors().get('warning')"></s:text></p>
                <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');">
            </div>
        </s:if>

        <div class="area2">
            <div class="botonGris02">
                <div>
                    <img src="${pageContext.request.contextPath}/img/arriba.png" id="arribaNuevaConsulta" onclick="ocultaNuevaConsulta()">
                    <img src="${pageContext.request.contextPath}/img/abajo.png" id="abajoNuevaConsulta" onclick="muestraNuevaConsulta()">
                    Nueva Consulta
                </div>
            </div>
            <div class="obliga"><span>* Datos obligatorios</span></div>
            <br/>
            <div class="fondoForm" id="newRequest">
                <ul class="renglonForma">
                    <li class="rformaTexto" style="height: 190px">
                        <ul class="renglonForma">
                                <li class="rformaTexto" style="width: 290px;">Se pueden consultar m&aacute;ximo 10 registros</li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="rformaTexto">
                                <s:textarea id="_variable" name="variable" cols="60" rows="10"/>
                            </li>
                        </ul>
                    </li>
        <ul class="renglonForma">
                    
                    <!--<li class="rformaTexto"><nobr>
                        <input type="radio" name="tipoBusqueda" class="campoRadio" value="lp" checked/>LP&nbsp;&nbsp;
                    </nobr></li>
                    <li class="rformaTexto"><nobr>
                        <input type="radio" name="tipoBusqueda" class="campoRadio" value="guia"/>Gu&iacute;a&nbsp;&nbsp;
                    </nobr></li>
                    <li class="rformaTexto"><nobr>
                        <input type="radio" name="tipoBusqueda" class="campoRadio" value="referencia"/>Referencia&nbsp;&nbsp;
                    </li>
                    <li class="rformaTexto" ><nobr>
                            <input type="radio" name="tipoBusqueda" class="campoRadio" value="remision"/>Remisi&oacute;n&nbsp;&nbsp;
                        </li></nobr>
                     
                      <li class="rformaTexto" ><nobr>
                      <input type="radio" name="tipoBusqueda" class="campoRadio" value="sg"/>Shipping Group&nbsp;&nbsp;
                       </li></nobr>
                       <li class="rformaTexto" ><nobr>
                            <input type="radio" name="tipoBusqueda" class="campoRadio" value="idunico"/>ID Unic&oacute;&nbsp;&nbsp;
                      </li></nobr>-->
					  
					  <li class="rformaTexto">
  						  <label for="tipoBusquedaSelect"><b>Tipo de b&uacute;squeda:</b></label>
  						  <nobr>
  						    <select name="tipoBusqueda" id="tipoBusquedaSelect" class="campoRadio">
  						      <option value="lp" selected>LP</option>
  						      <option value="guia">Gu&iacute;a</option>
  						      <option value="referencia">Referencia</option>
  						      <option value="remision">Remisi&oacute;n</option>
  						      <option value="sg">Shipping Group</option>
  						      <option value="idunico">ID Unic&oacute;</option>
  						    </select>
  						  </nobr>
  						</li>
                         <li class="rformaTexto" style="height: 150px">
                            <div class="secBotones" id="divH1" style="width: 70%;">
                                <s:if test="privAll==true || privRead==true">
                                    <br> <br> <br>
                                <button class="botonRosaM" id="benviar" onclick="consultar();" style="vertical-align: middle;">Consultar</button>
                            </s:if>
                            <br><br><br>
                        </div>
                    </li>
                  </ul>
                </ul>
            </div>
        </div>
        <br/>
        <!-- Inico de Informacion de id Unico  -->
        
       <s:if test="#attr.SESION_IDUNICO != null">
            <div class="area2">
                <div class="botonGris02">
                    <div>
                        <img src="${pageContext.request.contextPath}/img/arriba.png" id="arribaIdunicoConsulta" onclick="ocultaIdUnicoConsulta()">
                        <img src="${pageContext.request.contextPath}/img/abajo.png" id="abajoIdUnicoConsulta" onclick="muestraIdUnicoConsulta()">
                            CONSULTA ID UNICO
                    </div>
                </div>
                  <br/>
                <div class="fondoForm" id="showDetailIunico">
                               <br/>  
                   <div class="fondoForm" id="showDetailIdunicobt" style="width:100%; overflow:auto;">
                
                    <s:if test="#attr.SESION_IDUNICO != null">
                        <style>
                            @media screen and (max-device-width: 767px) {
                                table#tblEstatus td:nth-of-type(1):before { content: "ID Seguimiento"; }
                                table#tblEstatus td:nth-of-type(2):before { content: "Origen"; }
                                table#tblEstatus td:nth-of-type(3):before { content: "Centro Actual"; }
                                table#tblEstatus td:nth-of-type(4):before { content: "Pertenencia"; }
                                table#tblEstatus td:nth-of-type(5):before { content: "Remisi&oacute;n"; }
                                table#tblEstatus td:nth-of-type(6):before { content: "LP"; }
                                table#tblEstatus td:nth-of-type(7):before { content: "Gu&iacute;a"; }
                                table#tblEstatus td:nth-of-type(8):before { content: "Estatus"; }
                                .imgDomic{
                                    max-width:300px;
                                }
                            }
                        </style>
                        
                        <s:if test="#attr.SESION_IDUNICO != null">
                        
                            <table id="tblEstatus" role="table" class="tablaResp">
                                <thead role="rowgroup">
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">ID Seguimiento</th>
									<th role="columnheader">Nombre de tienda</th>
                                    <th role="columnheader">Origen</th>
                                    <th role="columnheader">Destino</th>
									<th role="columnheader">Nombre de tienda</th>
                                    <th role="columnheader">Pertenencia</th>
                                    <th role="columnheader">Remisi&oacute;n</th>
                                    <th role="columnheader">LP</th>
                                    <th role="columnheader">Gu&iacute;a</th>
                                    <th role="columnheader">Estatus</th>
									<th role="columnheader">Fecha EWM</th>
                                </tr>
                                </thead>
                                <tbody role="rowgroup">
                                <s:iterator id="est" value="#attr.SESION_IDUNICO" status="i">
                                    <tr role="row" class="renglonRegistro">
                                        <td role="cell" class="renglonCelda">                                         <s:if test="#est.id_seguimiento != null">
                                        <s:text name="#est.id_seguimiento"/>
                                        </s:if>
                                        
                                        
                                        </td>
										
										<td role="cell" class="renglonCelda">
										                                        
                                        <s:if test="#attr.CATALOGO_CENTROS[#est.origen] != null">
                                        <s:property value="#attr.CATALOGO_CENTROS[#est.origen]" />
                                        </s:if>
                                        
                                        </td>
										
                                        <td role="cell" class="renglonCelda">
                                        
                                        <s:if test="#est.origen != null">
                                        <s:text name="#est.origen"/>
                                        </s:if>
                                        
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                         <s:if test="#est.idUnico_destino != null">
                                        <s:text name="#est.idUnico_destino"/>
                                        </s:if>
                                        </td>
										
										<td role="cell" class="renglonCelda">
																				                                        
                                        <s:if test="#attr.CATALOGO_CENTROS[#est.idUnico_destino] != null">
                                        <s:property value="#attr.CATALOGO_CENTROS[#est.idUnico_destino]" /></p>
                                        </s:if>
                                        
                                        </td>
										
                                        <td role="cell" class="renglonCelda">
                                        <s:if test="#est.pretenencia != null">
                                        <s:text name="#est.pretenencia"/>
                                        </s:if>
                                        
                                        </td>
                                       
                                        <td role="cell" class="renglonCelda">
                                         <s:if test="#est.remision != null">
                                        <s:text name="#est.remision"/>
                                        </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                        <s:if test="#est.lp != null">
                                        <s:text name="#est.lp"/>
                                        </s:if>
                                        
                                        </td>
                                        
                                        <td role="cell" class="renglonCelda">
                                        <s:if test="#est.GuiaId != null">
                                        <s:text name="#est.GuiaId"/>
                                        </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                        <s:if test="#est.estatus != null">
                                        <s:text name="#est.estatus"/>
                                        </s:if>
                                        
                                        </td>
										<td role="cell" class="renglonCelda">
                                        <s:if test="#est.idUnico_fecha != null">
                                        <s:text name="#est.idUnico_fecha"/>
                                        </s:if>
                                        
                                        </td>
                                        
                                        
                                        
                                        
                                        
                                    </tr>
                                </s:iterator>
                                </tbody>
                            </table>
                        
                        </s:if>
                        <br/>
                       
                       

           
                       
                    </s:if>
                  
                  
                    
                          
                </div>
              <br/>
			  <s:if test="#attr.SESION_TRAZO.size() > 0">
			  
			  <div class="fondoForm" id="showDetailIunico">
				<center id="columnheader">TRAZO ORIGINAL</center>
                         <br/>  
             	<div class="fondoForm" id="showDetailIdunicobt" style="width:100%; overflow:auto;">
          
              
                  <style>
                      @media screen and (max-device-width: 767px) {
                          table#tblEstatus td:nth-of-type(1):before { content: "ID Seguimiento"; }
                          table#tblEstatus td:nth-of-type(2):before { content: "Origen"; }
                          table#tblEstatus td:nth-of-type(3):before { content: "Centro Actual"; }
                          table#tblEstatus td:nth-of-type(4):before { content: "Pertenencia"; }
                          table#tblEstatus td:nth-of-type(5):before { content: "Remisi&oacute;n"; }
                          table#tblEstatus td:nth-of-type(6):before { content: "LP"; }
                          table#tblEstatus td:nth-of-type(7):before { content: "Gu&iacute;a"; }
                          table#tblEstatus td:nth-of-type(8):before { content: "Estatus"; }
                          .imgDomic{
                              max-width:300px;
                          }
                      }
                  </style>
                  
                      <table id="tblEstatus" role="table" class="tablaResp">
                          <thead role="rowgroup">
                          <tr role="row" class="leyendaPagsD">
                              <th role="columnheader">#</th>
                              <th role="columnheader">Origen</th>
                              <th role="columnheader">Destino</th>
							<th role="columnheader">Fecha</th>
                          </tr>
                          </thead>
                          <tbody role="rowgroup">
                          <s:iterator id="est" value="#attr.SESION_TRAZO" status="i">
                              <tr role="row" class="renglonRegistro">
                                  
                                  <td role="cell" class="renglonCelda centrado">
	                                  <s:if test="#est.consec != null">
	                                  <s:text name="#est.consec"/>
	                                  </s:if>
                                  </td>
                                 
                                  <td role="cell" class="renglonCelda centrado">
									<s:if test="#attr.CATALOGO_CENTROS[#est.origen] != null">
										<s:property value="#attr.CATALOGO_CENTROS[#est.origen]" /> -
									</s:if>
	                             	<s:if test="#est.origen != null">
	                                	<s:text name="#est.origen"/>
	                                </s:if>
                                  </td>
								  
                                  <td role="cell" class="renglonCelda centrado">
									<s:if test="#attr.CATALOGO_CENTROS[#est.destino] != null">
										<s:property value="#attr.CATALOGO_CENTROS[#est.destino]" /> -
									</s:if>
	                                  <s:if test="#est.destino != null">
	                                  <s:text name="#est.destino"/>
	                                  </s:if>
                                  </td>
								  
                                  <td role="cell" class="renglonCelda centrado">
	                                <s:if test="#est.fecsal != null">
	                                	<s:text name="#est.fecsal"/>
	                                </s:if>
                                  </td>
                              </tr>
                          </s:iterator>
                          </tbody>
                      </table>
                  
                  <br/>
          		</div>
            </div>
			</s:if>
            <br/>
            </div>
        </s:if>

    
        
       <!--  Fin de Informacion de ID Unico  -->
        <!--  Empieza lo de apartado ID (remison)  -->
       
<s:if test="#attr.SESION_APARTADO != null">
    <div class="area2">
        <div class="botonGris02">
            <div>
                <img src="${pageContext.request.contextPath}/img/arriba.png" id="arribaApartado" onclick="ocultaApartado()">
                <img src="${pageContext.request.contextPath}/img/abajo.png" id="abajoApartado" onclick="muestraApartado()">
                CONSULTA ID APARTADO
            </div>
        </div>
        <br/>
        <div class="fondoForm" id="showApartado">
            <br/>
            <div class="fondoForm" id="showApartadoTabla" style="width:100%; overflow:auto;">

                <style>
                    @media screen and (max-device-width: 767px) {
                        table#tblApartado td:nth-of-type(1):before { content: "Apartado ID"; }
                        table#tblApartado td:nth-of-type(2):before { content: "Centro Empresa"; }
                        table#tblApartado td:nth-of-type(3):before { content: "Centro ID"; }
                        table#tblApartado td:nth-of-type(4):before { content: "3PL"; }
                        table#tblApartado td:nth-of-type(5):before { content: "Remisi&oacute;n"; }
                        table#tblApartado td:nth-of-type(6):before { content: "Estatus"; }
                        table#tblApartado td:nth-of-type(7):before { content: "Descripci&oacute;n"; }
                        table#tblApartado td:nth-of-type(8):before { content: "Usuario"; }
                        table#tblApartado td:nth-of-type(9):before { content: "Fecha"; }
                        .imgDomic { max-width:300px; }
                    }
                </style>

                <table id="tblApartado" role="table" class="tablaResp">
                    <thead role="rowgroup">
                        <tr role="row" class="leyendaPagsD">
                            <th role="columnheader">Apartado ID</th>
                            <th role="columnheader">Centro Empresa</th>
                            <th role="columnheader">Centro ID</th>
                            <th role="columnheader">3PL</th>
                            <th role="columnheader">Remisi&oacute;n</th>
                            <th role="columnheader">Estatus</th>
                            <th role="columnheader">Descripci&oacute;n</th>
                            <th role="columnheader">Usuario</th>
                            <th role="columnheader">Fecha</th>
                        </tr>
                    </thead>
                    <tbody role="rowgroup">
                        <s:iterator id="apart" value="#attr.SESION_APARTADO" status="i">
                            <tr role="row" class="renglonRegistro">
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart.apartadoID != null">
                                        <s:text name="#apart.apartadoID"/>
                                    </s:if>
                                </td>
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart.centroEmpresa != null">
                                        <s:text name="#apart.centroEmpresa"/>
                                    </s:if>
                                </td>
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart.centroID != null">
                                        <s:text name="#apart.centroID"/>
                                    </s:if>
                                </td>
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart._3PLID != null">
                                        <s:text name="#apart._3PLID"/>
                                    </s:if>
                                </td>
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart.guiaRemision != null">
                                        <s:text name="#apart.guiaRemision"/>
                                    </s:if>
                                </td>
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart.profileID != null">
                                        <s:text name="#apart.profileID"/>
                                    </s:if>
                                </td>
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart.CP != null">
                                        <s:text name="#apart.CP"/>
                                    </s:if>
                                </td>
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart.usuario != null">
                                        <s:text name="#apart.usuario"/>
                                    </s:if>
                                </td>
                                <td role="cell" class="renglonCelda">
                                    <s:if test="#apart.fechaCompra != null">
                                        <s:text name="#apart.fechaCompra"/>
                                    </s:if>
                                </td>
                            </tr>
                        </s:iterator>
                    </tbody>
                </table>

            </div>
            <br/>
        </div>
        <br/>
    </div>
</s:if>
       
  
                <div class="area2">
            <div class="botonGris02">Consulta de Gu&iacute;as</div>
            <div class="obliga"><span>* Datos obligatorios</span></div>

            <div class="fondoForm">
                <s:if test="#attr.SESION_GUIAS != null">
                    <div id="noImp" style="width:100%; overflow:auto;">
                        <table role="table" class="tablaResp" id="genericTable">
                            <thead role="rowgroup">
                            <tr role="row" class="leyendaPagsD">
                                <th role="columnheader"></th>
                                <th role="columnheader">Gu&iacute;a</th>
                                <th role="columnheader">3PL</th>
                                <th role="columnheader">Repartidor</th>
                                <th role="columnheader">Remisi&oacute;n</th>
                                <th role="columnheader">LP</th>
                                <th role="columnheader">Estatus 3PL</th>
                                <th role="columnheader">Estatus</th>
                                <th role="columnheader">D&iacute;as</th>
                                <th role="columnheader">Intentos</th>
                                <th role="columnheader">ID Unico</th>
                            </tr>
                            <tr role="row" class="leyendaPagsD">
                                <th role="columnheader"></th>
                                <th role="columnheader">
                                    <input type="text" id="_guia" class="campoFiltro" onkeyup="FunctionFiltro(0, this.id);"/>
                                </th>
                                <th role="columnheader">
                                    <input type="text" id="_3pl" class="campoFiltro" onkeyup="FunctionFiltro(1, this.id);"/>
                                </th>
                                <th role="columnheader">
                                    <input type="text" id="_repartidor" class="campoFiltro" onkeyup="FunctionFiltro(2, this.id);"/>
                                </th>
       
                                <th role="columnheader">
                                    <input type="text" id="_remision" class="campoFiltro" onkeyup="FunctionFiltro(4, this.id);"/>
                                </th>
                                <th role="columnheader">
                                    <input type="text" id="_lp" class="campoFiltro" onkeyup="FunctionFiltro(5, this.id);"/>
                                </th>
                                <th role="columnheader">
                                    <input type="text" id="_estatus3pl" class="campoFiltro" onkeyup="FunctionFiltro(6, this.id);"/>
                                </th>
                                <th role="columnheader">
                                    <input type="text" id="_estatus" class="campoFiltro" onkeyup="FunctionFiltro(7, this.id);"/>
                                </th>
                                <th role="columnheader"></th>
                                <th role="columnheader"></th>
                                <th role="columnheader"></th>
                                <th role="columnheader"></th>
                                <th role="columnheader"></th>
                                <th role="columnheader"></th>
                                <th role="columnheader"></th>
                            </tr>
                            </thead>
                            <tbody role="rowgroup">
                            <s:iterator id="guiaRow" value="#attr.SESION_GUIAS" status="i">
                                <tr role="row" class="renglonRegistro">
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="#guiaRow.selected">
                                            <input type="checkbox" name="estatusGuia" value="${guiaRow.guiaID}"
                                                   id="_selected" onchange="cambiaEstatusGuia();" checked="checked"/>
                                        </s:if>
                                        <s:else>
                                            <input type="checkbox" name="estatusGuia" value="${guiaRow.guiaID}"
                                                   id="_selected" onchange="cambiaEstatusGuia();"/>
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:a action="guia-muestraGuia" cssClass="lt13rosa" namespace="/Guia"
                                             onclick="showLoader();">
                                            <s:param name="guiaID" value="#attr.guiaRow.guiaID"/>
                                            <s:param name="centro" value="#attr.guiaRow.centro"/>
                                            <s:param name="empresa" value="#attr.guiaRow.empresa"/>
                                            <s:param name="pl3id" value="#attr.guiaRow.pl3id"/>
                                            <s:text name="#guiaRow.guiaID"/>
                                        </s:a>
                                    </td>
                                    <td role="cell" class="renglonCelda"><s:text name="#guiaRow.pl3"/></td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="#guiaRow.usuario != null">
                                            <s:text name="#guiaRow.usuario"/>
                                        </s:if>
                                        <s:else>
                                            &nbsp;
                                        </s:else>
                                    </td>
                                    <td role="cell" class="renglonCelda"><s:text name="#guiaRow.remision"/></td>
                                    <td role="cell" class="renglonCelda"><s:text name="#guiaRow.lp"/></td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="#guiaRow.estatus != null">
                                            <s:text name="#guiaRow.estatus3pl"/>
                                        </s:if>
                                        &nbsp;
                                    </td>
                                    <td role="cell" class="renglonCelda">
									    <s:if test="#guiaRow.estatus != null">
									       <s:select 
											    name="%{'estatusMap[' + \"'\" + #guiaRow.guiaID + \"'\" + ']'}"
											    cssClass="campo"
											    list="#attr.SESION_LISTA_TIPO_ESTATUS"
											    listKey="descripcion"
											    listValue="nombre"
											    headerKey=""
											    headerValue="-- SELECCIONA --"
											    value="#guiaRow.estatus"
											    disabled="%{!#guiaRow.selected}"
											    onchange="actualizaEstatus();"/>
									    </s:if>
									    &nbsp;
									</td>

                                    <td role="cell" class="renglonCelda">
                                        <s:if test="#guiaRow.dias != null">
                                            <s:text name="#guiaRow.dias"/>
                                        </s:if>
                                        &nbsp;
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="#guiaRow.intentos != null">
                                            <s:text name="#guiaRow.intentos"/>
                                        </s:if>
                                        &nbsp;
                                    </td>
                                    <td role="cell" class="renglonCelda">
                                        <s:if test="#guiaRow.gmdeId != null">
                                            <s:text name="#guiaRow.gmdeId"/>
                                        </s:if>&nbsp;
                                    </td>
                                </tr>
                            </s:iterator>
                            </tbody>
                        </table>
                    </div>
                    <br>
                    <div class="lt13rojo">
                        <s:if test="getFieldErrors().get('err_no_encontrados') != null">
                            <s:property value="getFieldErrors().get('err_no_encontrados')[0]" escape="false" />
                            <script>
                                document.getElementById('genericTable').focus();
                            </script>
                        </s:if>
                    </div>
                </s:if>
                <br/>
            </div>
            <br/>
        </div>
        <input type="hidden" id="installedPrinterName" name="installedPrinterName" value="3487">
        <br/>
        <div class="secBotones">
            <s:if test="privAll==true || privCanc==true">
                <button class="botonGris03DescargaM" id="beliminar" type="button" onclick="eliminarGuia();">Eliminar</button>
            </s:if>
            <!--s:if test="privAll==true || privRead==true">-->
            <!--<button class="botonRosaM" id="bimprimir" type="button" onclick="imprimirGuia();">Imprimir</button>-->
            <!--s:if>-->
            
            <s:if test="privUpdate==true || privAll==true">
                <button class="botonRosaM" id="bpush" type="button" onclick="pushEstatus();">Push Status</button>
            </s:if>
            <iframe id="frmPrint" style="display:none;"></iframe>
            <button class="botonGris03RegresaM" id="bregresar" type="button" onclick="regresarC();">Regresar</button>
        </div>
        <br><br><br> 
        
        
        
  <!-- Consulta detalles de la guia  -->
           
        <s:if test="sol != null">
            <div class="area2">
                <div class="botonGris02">
                    <div>
                        <img src="${pageContext.request.contextPath}/img/arriba.png" id="arribaDetalle" onclick="ocultaDetalle()">
                        <img src="${pageContext.request.contextPath}/img/abajo.png" id="abajoDetalle" onclick="muestraDetalle()">
                            ${sol.guiaid} - ${sol.pl3.pl3Desc}
                    </div>
                </div>
                  <br/>
                <div class="fondoForm" id="showDetail">
                               <br/>  
                   <div class="fondoForm" id="showDetailbt" style="width:100%; overflow:auto;">
                
                    <s:if test="sol.guiaid != null && !sol.guiaid.equals(\"\")">
                        <style>
                            @media screen and (max-device-width: 767px) {
                                table#tblEstatus td:nth-of-type(1):before { content: "Estatus ID"; }
                                table#tblEstatus td:nth-of-type(2):before { content: "Estatus 3PL"; }
                                table#tblEstatus td:nth-of-type(3):before { content: "Estatus Liv"; }
                                table#tblEstatus td:nth-of-type(4):before { content: "Fecha y Hora"; }
                                table#tblEstatus td:nth-of-type(5):before { content: "D\00edas"; }
                                table#tblEstatus td:nth-of-type(6):before { content: "Motivo"; }
                                table#tblEstatus td:nth-of-type(7):before { content: "Usuario"; }
                                table#tblEstatus td:nth-of-type(8):before { content: "Codigo SOMS"; }
                                table#tblEstatus td:nth-of-type(9):before { content: "Desc. SOMS"; }
                                .imgDomic{
                                    max-width:300px;
                                }
                            }
                        </style>
                        
                        <s:if test="#attr.sol.lstest != null">
                        
                            <table id="tblEstatus" role="table" class="tablaResp">
                                <thead role="rowgroup">
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">Estatus ID</th>
                                    <th role="columnheader">Estatus 3PL</th>
                                    <th role="columnheader">Estatus Liv</th>
                                    <th role="columnheader">Estatus GMDE</th>
                                    <th role="columnheader">Estatus OMS</th>
                                    <th role="columnheader">Fecha y Hora Proveedor</th>
                                    <th role="columnheader">Fecha y Hora Sistema</th>
                                    <th role="columnheader">D&iacute;as</th>
                                    <th role="columnheader">Motivo</th>
                                    <th role="columnheader">Usuario</th>
                                    <th role="columnheader">C&oacute;digo SOMS</th>
                                    <th role="columnheader">Desc. SOMS</th>
                                </tr>
                                </thead>
                                <tbody role="rowgroup">
                                <s:iterator id="est" value="#attr.sol.lstest" status="i">
 												<tr role="row" class="renglonRegistro">
 													<td role="cell" class="renglonCelda"><s:text
 															name="#est.guiaEstatusID" /></td>
 													<td role="cell" class="renglonCelda ${not empty listaImgs[est.guiaEstatusID] ? 'lt13rosa' : ''}">
   														<s:text name="#est.guiaEstatus3PL" /></td>
 													<td role="cell" class="renglonCelda"><s:if
 															test="#est.guiaEstatus4PL != null">
 															<s:text name="#est.guiaEstatus4PL" />
 														</s:if></td>
 													<td role="cell" class="renglonCelda"><s:if
 															test="#est.guiaEstatusGmde != null">
 															<s:text name="#est.guiaEstatusGmde" />
 														</s:if></td>
 													<td role="cell" class="renglonCelda"><s:if
 															test="#est.guiaEstatusOms != null">
 															<s:text name="#est.guiaEstatusOms" />
 														</s:if></td>
 													<td role="cell" class="renglonCelda"><s:text
 															name="#est.strEstatusFecha" /></td>
 													<td role="cell" class="renglonCelda"><s:text
 															name="#est.strEstatusFechaSistema" /></td>
 													<td role="cell" class="renglonCelda"><s:if
 															test="#est.dias != null">
 															<s:text name="#est.dias" />
 														</s:if>&nbsp;</td>
 													<td role="cell" class="renglonCelda"><s:if
 															test="#est.guiaMotivo != null">
 															<s:text name="#est.guiaMotivo" />
 														</s:if>&nbsp;</td>
 													<td role="cell" class="renglonCelda"><s:if
 															test="#est.guiaUsuario != null">
 															<s:text name="#est.guiaUsuario" />
 														</s:if>&nbsp;</td>
 													<td role="cell" class="renglonCelda"><s:if
 															test="#est.codSOMS != null">
 															<!--   <s:text name="#est.codSOMS"/>  -->
 															<s:a action="guia-muestraBitacoraEstatus"
 																cssClass="lt13rosa" namespace="/Guia"
 																onclick="showLoader();">
 																<s:text name="#est.codSOMS" />
 																<s:param name="bitEstatus.guiaID"
 																	value="#attr.guiaRow.guiaID" />
 															</s:a>
 														</s:if>&nbsp;</td>
 													<td role="cell" class="renglonCelda"><s:if
 															test="#est.resSOMS != null">
 															<s:text name="#est.resSOMS" />
 														</s:if>&nbsp;</td>
 													<td role="cell" class="renglonCelda"><s:a
 															id="centroInt" class="lt13rosa"
 															action="center-centroInitGet.action">
 															<s:property value="centroId" />
 
 														</s:a></td>
 												</tr>
 												<s:if test="#est.guiaEstatus3PL == 'ENTREGADA' || #est.guiaEstatus3PL == 'NOENTREGADA' || #est.guiaEstatus3PL == 'DEVUELTA'">
 													<tr class="dropdown-row" style="display: none;">
 														<td colspan="12">
 															<div class="flex-container">
 																<c:forEach var="imgVal" items="${listaImgs[est.guiaEstatusID]}">
 																<img src="data:image/png;base64,${imgVal}" class="imagen-estatus" />																</c:forEach>
 															</div>
 														</td>
 													</tr>
 												</s:if>
 											</s:iterator>
 										</tbody>
                            </table>
                        
                        </s:if>
                        <br/>
                        <s:if test="#attr.sol.articulos != null">
                            <style>
                                @media screen and (max-device-width: 767px) {
                                    table#tblArticulosShow td:nth-of-type(1):before { content: "LP"; }
                                    table#tblArticulosShow td:nth-of-type(2):before { content: "U. Med Peso"; }
                                    table#tblArticulosShow td:nth-of-type(3):before { content: "U. Med Long"; }
                                    table#tblArticulosShow td:nth-of-type(4):before { content: "Peso"; }
                                    table#tblArticulosShow td:nth-of-type(5):before { content: "Largo"; }
                                    table#tblArticulosShow td:nth-of-type(6):before { content: "Ancho"; }
                                    table#tblArticulosShow td:nth-of-type(7):before { content: "Alto"; }
                                }
                            </style>
                            <table id="tblArticulosShow" role="table" class="tablaResp">
                                <thead role="rowgroup">
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">LP</th>
                                    <th role="columnheader">Unidad Peso</th>
                                    <th role="columnheader">Unidad Longitud</th>
                                    <th role="columnheader">Peso</th>
                                    <th role="columnheader">Largo</th>
                                    <th role="columnheader">Ancho</th>
                                    <th role="columnheader">Alto</th>
                                </tr>
                                </thead>
                                <tbody role="rowgroup">
                                <s:iterator id="art" value="#attr.sol.articulos" status="i">
                                    <tr role="row" class="renglonRegistro">
                                        <td role="cell" class="renglonCelda"><s:text name="#art.lp"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#art.unidad_medida_peso"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#art.unidad_medida_dimension"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#art.peso"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#art.largo"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#art.ancho"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#art.alto"/></td>
                                    </tr>
                                </s:iterator>
                                </tbody>
                            </table>
                        </s:if>
                        <br/>
                        &nbsp;<a class="lt13rosa">Persona que recibe:</a>&nbsp;<a class="lt14ngro">${sol.hdr.destinatario.persona_recibe}</a>
                        <br/>
                        <br/>
                        &nbsp;<a class="lt13rosa">Parentesco:</a>&nbsp;<a class="lt14ngro">${sol.hdr.destinatario.parentesco}</a>
                        <br/>
                        <br/>
                        &nbsp;<a class="lt13rosa">Firma recibido</a>
                        <br/>
                        <div id="imgFirma">
                            &nbsp;&nbsp;<img src="data:image/png;base64,${sol.firma}"/>
                        </div>
                        <br/>
                       <%-- &nbsp;<a class="lt13rosa">Evidencia visita</a>
                         <br/>
                        <div id="imgDomic">
                            &nbsp;&nbsp;<img src="data:image/png;base64,${sol.imagen}" style="max-width: 500px;"/>
                        </div> --%>
                        <br/><br/>

                        <style>
                            @media screen and (max-device-width: 767px) {
                                table#tblDir td:nth-of-type(1):before { content: "Calle"; }
                                table#tblDir td:nth-of-type(2):before { content: "No. Ext"; }
                                table#tblDir td:nth-of-type(3):before { content: "Entre calles"; }
                                table#tblDir td:nth-of-type(4):before { content: "Asentamiento"; }
                                table#tblDir td:nth-of-type(5):before { content: "CP"; }
                                table#tblDir td:nth-of-type(6):before { content: "Municipio"; }
                                table#tblDir td:nth-of-type(6):before { content: "Estado"; }
                                table#tblDir td:nth-of-type(6):before { content: "Fecha Entrega"; }
                                .imgDomic{
                                    max-width:300px;
                                }
                            }
                        </style>
                        <s:if test="#attr.sol.lstdes != null && #attr.sol.lstdes.size()>0">
                            <table id="tblDir" role="table" class="tablaResp">
                                <thead role="rowgroup">
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">Calle</th>
                                    <th role="columnheader">No. Ext</th>
                                    <th role="columnheader">Entre calles</th>
                                    <th role="columnheader">Asentamiento</th>
                                    <th role="columnheader">CP</th>
                                    <th role="columnheader">Municipio</th>
                                    <th role="columnheader">Estado</th>
                                    <th role="columnheader">Fecha Entrega</th>
                                </tr>
                                </thead>
                                <tbody role="rowgroup">
                                <s:iterator id="dir" value="#attr.sol.lstdes" status="i">
                                    <tr role="row" class="renglonRegistro">
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="#dir.calle_cliente != null">
                                                <s:text name="#dir.calle_cliente"/>
                                            </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="#dir.num_ext_cliente != null">
                                                <s:text name="#dir.num_ext_cliente"/>
                                            </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="#dir.entre_calles != null">
                                                <s:text name="#dir.entre_calles"/>
                                            </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="#dir.colonia_cliente != null">
                                                <s:text name="#dir.colonia_cliente"/>
                                            </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="#dir.cp_cliente != null">
                                                <s:text name="#dir.cp_cliente"/>
                                            </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="#dir.delegacion_municipio_cliente != null">
                                                <s:text name="#dir.delegacion_municipio_cliente"/>
                                            </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="#dir.estado_cliente != null">
                                                <s:text name="#dir.estado_cliente"/>
                                            </s:if>
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="#dir.des_fecha_entrega != null">
                                                <s:text name="#dir.des_fecha_entrega"/>
                                            </s:if>
                                        </td>
                                    </tr>
                                </s:iterator>
                                </tbody>
                            </table>
                        </s:if>
                    </s:if>
                    <s:else>
                        <ul class="renglonForma">
                            <li class="lt14ngro"><span class="lt13rojo">*</span>LP:</li>
                            <li class="rformaTexto">
                                <input type="text" name="ar.lp" class="campo" maxlength="10" id="_lp" value="${ar.lp}"
                                       onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_lp') != null"><s:property value="getFieldErrors().get('err_lp')[0]"/><script>document.getElementById('_lp').focus();</script></s:if>
                            </li>
                        </ul>
                     <ul class="renglonForma">
-                            <li class="lt14ngro"><span class="lt13rojo">*</span>Unidad de medida peso:</li>
-                            <li class="rformaTexto">
-                                <input type="text" name="ar.unidad_medida_peso" class="campo" maxlength="2" id="_medpeso" value="${ar.unidad_medida_peso}"
-                                       onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,2);" onkeypress="return onlyAlfaNumerics(event);" readOnly/>
-                            </li>
-                            <li class="lt13rojo">
-                                <s:if test="getFieldErrors().get('err_medpeso') != null"><s:property value="getFieldErrors().get('err_medpeso')[0]"/><script>document.getElementById('_medpeso').focus();</script></s:if>
-                            </li>
-                        </ul>

                        <ul class="renglonForma">
                            <li class="lt14ngro"><span class="lt13rojo">*</span>Unidad de medida long:</li>
                            <li class="rformaTexto">
                                <input type="text" name="ar.unidad_medida_dimension" class="campo" maxlength="2" id="_meddim" value="${ar.unidad_medida_dimension}"
                                       onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,2);" onkeypress="return onlyAlfaNumerics(event);" readOnly/>
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_meddim') != null"><s:property value="getFieldErrors().get('err_meddim')[0]"/><script>document.getElementById('_meddim').focus();</script></s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
-                            <li class="lt14ngro"><span class="lt13rojo">*</span>Peso:</li>
-                            <li class="rformaTexto">
-                                <input type="text" name="ar.peso" class="campo" maxlength="10" id="_peso" value="${ar.peso}"
-                                       oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" readOnly/>
-                            </li>
-                            <li class="lt13rojo">
-                                <s:if test="getFieldErrors().get('err_peso') != null"><s:property value="getFieldErrors().get('err_peso')[0]"/><script>document.getElementById('_peso').focus();</script></s:if>
-                            </li>
-                        </ul>

                        <ul class="renglonForma">
                            <li class="lt14ngro"><span class="lt13rojo">*</span>Largo:</li>
                            <li class="rformaTexto">
                                <input type="text" name="ar.largo" class="campo" maxlength="10" id="_largo" value="${ar.largo}"
                                       oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" readOnly/>
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_largo') != null"><s:property value="getFieldErrors().get('err_largo')[0]"/><script>document.getElementById('_largo').focus();</script></s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro"><span class="lt13rojo">*</span>Ancho:</li>
                            <li class="rformaTexto">
                                <input type="text" name="ar.ancho" class="campo" maxlength="10" id="_ancho" value="${ar.ancho}"
                                       oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" readOnly/>
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_ancho') != null"><s:property value="getFieldErrors().get('err_ancho')[0]"/><script>document.getElementById('_ancho').focus();</script></s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro"><span class="lt13rojo">*</span>Alto:</li>
                            <li class="rformaTexto">
                                <input type="text" name="ar.alto" class="campo" maxlength="10" id="_alto" value="${ar.alto}"
                                       oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" readOnly/>
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_alto') != null"><s:property value="getFieldErrors().get('err_alto')[0]"/><script>document.getElementById('_alto').focus();</script></s:if>
                            </li>
                        </ul>
                        <br/>
                        <style>
                            @media screen and (max-device-width: 767px) {
                                table#tblArticulosChange td:nth-of-type(1):before { content: "LP"; }
                                table#tblArticulosChange td:nth-of-type(2):before { content: "U. Med Peso"; }
                                table#tblArticulosChange td:nth-of-type(3):before { content: "U. Med Long"; }
                                table#tblArticulosChange td:nth-of-type(4):before { content: "Peso"; }
                                table#tblArticulosChange td:nth-of-type(5):before { content: "Largo"; }
                                table#tblArticulosChange td:nth-of-type(6):before { content: "Ancho"; }
                                table#tblArticulosChange td:nth-of-type(7):before { content: "Alto"; }
                                table#tblArticulosChange td:nth-of-type(8):before { content: "Eliminar"; }
                            }
                        </style>
                        <s:if test="#attr.SESION_ARTICULOS != null">
                            <table id="tblArticulosChange" role="table" class="tablaResp">
                                <thead role="rowgroup">
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">LP</th>
                                    <th role="columnheader">U. Med Peso</th>
                                    <th role="columnheader">U. Med Long</th>
                                    <th role="columnheader">Peso</th>
                                    <th role="columnheader">Largo</th>
                                    <th role="columnheader">Ancho</th>
                                    <th role="columnheader">Alto</th>
                                    <th role="columnheader">Eliminar</th>
                                </tr>
                                </thead>
                                <tbody role="rowgroup">
                                <s:iterator id="artic" value="#attr.SESION_ARTICULOS" status="i">
                                    <tr role="row" class="renglonRegistro">
                                        <td role="cell" class="renglonCelda"><s:text name="#artic.lp"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#artic.unidad_medida_peso"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#artic.unidad_medida_dimension"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#artic.peso"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#artic.largo"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#artic.ancho"/></td>
                                        <td role="cell" class="renglonCelda"><s:text name="#artic.alto"/></td>
                                        <td role="cell" class="renglonCelda"><input type="button" value="Eliminar" class="botonGris03DescargaM" onclick="eliminar('${artic.lp}');"/></td>
                                    </tr>
                                </s:iterator>
                                </tbody>
                            </table>
                        </s:if>
                    </s:else>
                    <s:if test="sol.guiaid != null && !sol.guiaid.equals(\"\")">
                        <ul class="renglonForma">
                            <li class="lt14ngro">Gu&iacute;a:</li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.guiaid" class="campo" id="_guia1" value="${sol.guiaid}" readonly>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">3PL:</li>
                            <s:if test="sol.hdr.destinatario.centroIDEntrega != null && !sol.hdr.destinatario.centroIDEntrega.equals(\"\")">
                                <li class="lt14ngro">
                                    <s:text name="sol.pl3.pl3Desc"></s:text>
                                </li>
                            </s:if>
                            <s:else>
                                <li class="rformaTexto">
                                    <s:select name="sol.pl3.id" id="_pl3id" cssClass="campo"
                                              listKey="_3PLID" listValue="_3PLNombre" list="#session.SESION_3PL"/>
                                </li>
                            </s:else>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_pl3id') != null">
                                    <s:property value="getFieldErrors().get('err_pl3id')[0]"/>
                                    <script>document.getElementById('_pl3id').focus();</script>
                                </s:if>
                            </li>
                        </ul>
                    </s:if>
                    <s:else>
                        <ul class="renglonForma">
                            <li class="lt14ngro"><span class="lt13rojo">*</span>Tipo Gui&iacute;a:</li>
                            <li class="rformaTexto">
                                <s:select name="sol.tipoEntrega" id="_tipoEntrega" class="campo" list="listEntrega"
                                          listKey="id" listValue="value"/>
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_tipoEntrega') != null">
                                    <s:property value="getFieldErrors().get('err_tipoEntrega')[0]" />
                                    <script>
                                        document.getElementById('_tipoEntrega').focus();
                                    </script>
                                </s:if></li>
                        </ul>
                    </s:else>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Remisi&oacute;n:</li>
                        <li class="rformaTexto">
                            <s:if test="sol.guiaid != null && !sol.guiaid.equals(\"\")">
                                <input type="text" name="sol.hdr.remitente.remision" class="campo" id="_remision" value="${sol.hdr.remitente.remision}"
                                       maxlength="10" oninput="myMaxLength(this,10);"/>
                            </s:if>
                            <s:else>
                                <input type="text" name="sol.hdr.remitente.remision" class="campo" id="_remision" value="${sol.hdr.remitente.remision}"
                                       maxlength="10" onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,10);"
                                       onblur="consultaTrazabilidad();"/>
                            </s:else>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_remision') != null">
                                <s:property value="getFieldErrors().get('err_remision')[0]" />
                                <script>
                                    document.getElementById('_remision').focus();
                                </script>
                            </s:if></li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Referencia:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.remitente.referencia" class="campo" id="_referencia" value="${sol.hdr.remitente.referencia}"
                                   maxlength="20" onkeypress="return onlyAlfaNumerics(event);" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
                                   oninput="myMaxLength(this,20);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_referencia') != null"><s:property value="getFieldErrors().get('err_referencia')[0]" /><script>document.getElementById('_referencia').focus();</script>
                            </s:if></li>
                    </ul>
                    <s:if test="isAdmin()">
                        <ul class="renglonForma">
                            <li class="lt14ngro">Empresa:</li>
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
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
                        <li class="rformaTexto">
                            <input type="text" id="_milista" class="campo" name="sol.hdr.remitente.idcompuesto" autocomplete="off"
                                   value="${sol.hdr.remitente.idcompuesto}" list="_centros" placeholder="-- SELECCIONA --">
                            <datalist id="_centros">
                                <s:iterator id="lcen" value="#session.SESION_CENTROS" status="i">
                                <option value="<s:text name="#lcen.centroNombre"/>">
                                    </s:iterator>
                            </datalist>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_centro') != null">
                                <s:property value="getFieldErrors().get('err_centro')[0]"/>
                            </s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Destinatario:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.nombre_cliente" class="campo" maxlength="40" id="_nombre" value="${sol.hdr.destinatario.nombre_cliente }"
                                   onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_nombre') != null"><s:property value="getFieldErrors().get('err_nombre')[0]"/><script>document.getElementById('_nombre').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Correo:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.email_cliente" class="campo" maxlength="40" id="_correo" value="${sol.hdr.destinatario.email_cliente}"
                                   onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onblur="validarPatron(this, 'E');"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_correo') != null"><s:property value="getFieldErrors().get('err_correo')[0]"/><script>document.getElementById('_correo').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Tel&eacute;fono:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.tel_cliente" class="campo" maxlength="15" id="_telefono" value="${sol.hdr.destinatario.tel_cliente}"
                                   onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_telefono') != null"><s:property value="getFieldErrors().get('err_telefono')[0]"/><script>document.getElementById('_telefono').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Calle:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.calle_cliente" class="campo" maxlength="90" id="_calle" value="${sol.hdr.destinatario.calle_cliente}"
                                   onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,90);" onkeypress="return onlyAlfaNumerics(event);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_calle') != null"><s:property value="getFieldErrors().get('err_calle')[0]"/><script>document.getElementById('_calle').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Num exterior:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.num_ext_cliente" class="campo" id="_ext" value="${sol.hdr.destinatario.num_ext_cliente}"
                                   maxlength="5" onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,5);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_ext') != null"><s:property value="getFieldErrors().get('err_ext')[0]"/><script>document.getElementById('_ext').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro">&nbsp;Num interior:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.num_int_cliente" class="campo" maxlength="20" id="_int" value="${sol.hdr.destinatario.num_int_cliente}"
                                   onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,20);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_int') != null"><s:property value="getFieldErrors().get('err_int')[0]"/><script>document.getElementById('_int').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro">&nbsp;Entre calles:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.entre_calles" class="campo" maxlength="40" id="_entre" value="${sol.hdr.destinatario.entre_calles}"
                                   onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_entre') != null"><s:property value="getFieldErrors().get('err_entre')[0]"/><script>document.getElementById('_entre').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Asentamiento:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.colonia_cliente" class="campo" maxlength="60" id="_asentamiento" value="${sol.hdr.destinatario.colonia_cliente}"
                                   onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,60);" onkeypress="return onlyAlfaNumerics(event);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_asentamiento') != null"><s:property value="getFieldErrors().get('err_asentamiento')[0]"/><script>document.getElementById('_asentamiento').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>CP:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.cp_cliente" class="campo" maxlength="5" id="_cp" value="${sol.hdr.destinatario.cp_cliente}"
                                   onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,5);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_cp') != null"><s:property value="getFieldErrors().get('err_cp')[0]"/><script>document.getElementById('_cp').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Municipio:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.delegacion_municipio_cliente" class="campo" maxlength="40" id="_municipio" value="${sol.hdr.destinatario.delegacion_municipio_cliente}"
                                   onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_municipio') != null"><s:property value="getFieldErrors().get('err_municipio')[0]"/><script>document.getElementById('_municipio').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Ciudad:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.ciudad_cliente" class="campo" maxlength="40" id="_ciudad" value="${sol.hdr.destinatario.ciudad_cliente}"
                                   onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_ciudad') != null"><s:property value="getFieldErrors().get('err_ciudad')[0]"/><script>document.getElementById('_ciudad').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Estado:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.estado_cliente" class="campo" maxlength="40" id="_estado" value="${sol.hdr.destinatario.estado_cliente}"
                                   onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_estado') != null"><s:property value="getFieldErrors().get('err_estado')[0]"/><script>document.getElementById('_estado').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Pa&iacute;s:</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.hdr.destinatario.pais_cliente" class="campo" maxlength="40" id="_pais" value="${sol.hdr.destinatario.pais_cliente}"
                                   onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_pais') != null"><s:property value="getFieldErrors().get('err_pais')[0]"/><script>document.getElementById('_pais').focus();</script></s:if>
                        </li>
                    </ul>
                    <s:if test="sol.hdr.destinatario.centroIDEntrega != null && !sol.hdr.destinatario.centroIDEntrega.equals(\"\")">
                        <ul class="renglonForma">
                            <li class="lt14ngro"><span class="lt13rojo">*</span>Empresa Destino:</li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.hdr.destinatario.centroEmpresa" class="campo" id="_destino" value="${sol.hdr.destinatario.centroEmpresa}"/>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro"><span class="lt13rojo">*</span>Centro Destino:</li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.hdr.destinatario.centroIDEntrega" class="campo" id="_destino" value="${sol.hdr.destinatario.centroIDEntrega}"/>
                            </li>
                        </ul>
                    </s:if>
                    <s:if test="sol.guiaid != null && !sol.guiaid.equals(\"\")">
                        <ul class="renglonForma">
                            <li class="lt14ngro">Geoposici&oacute;n:</li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.hdr.destinatario.lat_cliente" class="campo" id="_lat" value="${sol.hdr.destinatario.lat_cliente}, ${sol.hdr.destinatario.lng_cliente}"/>
                            </li>
                            <li class="lt13rojo">
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">Tipo de Env&iacute;o:</li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.hdr.remitente.tipo_envio" class="campo" id="_lat" value="${sol.hdr.remitente.tipo_envio}"/>
                            </li>
                            <li class="lt13rojo">
                            </li>
                        </ul>
                       <!--   <ul class="renglonForma">
                            <li class="lt14ngro">Tipo 3PL:</li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.extraFields.guia_tipo_3pl" class="campo" id="_lat" value="${sol.extraFields.guia_tipo_3pl}"/>
                            </li>
                            <li class="lt13rojo">
                            </li>
                        </ul> -->
                        <ul class="renglonForma">
                            <li class="lt14ngro">C&oacute;digo SOMS</li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.codSOMS" class="campo" id="_codsoms" value="${sol.codSOMS}" readonly>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">Desc. SOMS</li>
                            <li class="lt14ngro">
                                <s:if test="sol.resSOMS != null">
                                    <s:text name="sol.resSOMS"/>
                                </s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">C&oacute;digo EWM</li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.codEWM" class="campo" id="_codewm" value="${sol.codEWM}" readonly>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">Desc. EWM</li>
                            <li class="lt14ngro">
                                <s:if test="sol.resEWM != null">
                                    <s:text name="sol.resEWM"/>
                                </s:if>
                            </li>
                        </ul>    
                    </s:if>
                     <!--CAMPOS DE VOLUMETRIA Y CARTA PORTE--> 
                          <s:if test="#attr.sol.articulos != null && !#attr.sol.articulos.equals(\"\")">              
                        <ul class="renglonForma">
                            <li class="lt14ngro">SKU</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.producto_sku" class="campo" maxlength="15" id="_sku" value="${sol.producto_sku}"
                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_sku') != null"><s:property value="getFieldErrors().get('err_sku')[0]"/><script>document.getElementById('_sku').focus();</script></s:if>
                        </li>
                        </ul>
                       <ul class="renglonForma">
                            <li class="lt14ngro">Desc. SKU</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.producto_name" class="campo" maxlength="15" id="_descripcion" value="${sol.producto_name}"
                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_descripcion') != null"><s:property value="getFieldErrors().get('err_descripcion')[0]"/><script>document.getElementById('_descripcion').focus();</script></s:if>
                        </li>
                        </ul>   
                       <ul class="renglonForma">
                            <li class="lt14ngro">Empaque sugerido</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.sugerencia_empaque_name" class="campo" maxlength="15" id="_sugerenciaE" value="${sol.sugerencia_empaque_name}"
                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_sugerenciaE') != null"><s:property value="getFieldErrors().get('err_sugerenciaE')[0]"/><script>document.getElementById('_sugerenciaE').focus();</script></s:if>
                        </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">Empaque utilizado</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.empaque_utilizado_name " class="campo" maxlength="15" id="_sugerenciaEU" value="${sol.empaque_utilizado_name }"
                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_sugerenciaEU') != null"><s:property value="getFieldErrors().get('err_sugerenciaEU')[0]"/><script>document.getElementById('_sugerenciaEU').focus();</script></s:if>
                        </li>
                        </ul>
                         <ul class="renglonForma">
                            <li class="lt14ngro">Talla</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.talla " class="campo" maxlength="15" id="_talla" value="${sol.talla }"
                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_talla') != null"><s:property value="getFieldErrors().get('err_talla')[0]"/><script>document.getElementById('_talla').focus();</script></s:if>
                        </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">Articulo SAT</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.artSAT " class="campo" maxlength="15" id="_art" value="${sol.artSAT }"
                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_art') != null"><s:property value="getFieldErrors().get('err_art')[0]"/><script>document.getElementById('_art').focus();</script></s:if>
                        </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">Desc. SAT</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.descripcionSAT " class="campo" maxlength="15" id="_descripcion" value="${sol.descripcionSAT }"
                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_descripcion') != null"><s:property value="getFieldErrors().get('err_descripcion')[0]"/><script>document.getElementById('_descripcion').focus();</script></s:if>
                        </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">No. Pedimento</li>
                        <li class="rformaTexto">
                            <input type="text" name="sol.noPedimento" class="campo" maxlength="15" id="_pedimento" value="${sol.noPedimento }"
                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_pedimento') != null"><s:property value="getFieldErrors().get('err_pedimento')[0]"/><script>document.getElementById('_pedimento').focus();</script></s:if>
                        </li>
                        </ul>
                 </s:if>
                </div>
              <br/>
            </div>
            <br/>
            </div>
        </s:if>
 <!-- Fin Consulta detalles de la guia  -->
        

    </div>
    <script type="text/javascript">
        setup();
    </script>
</s:form>
</body>
</html>
