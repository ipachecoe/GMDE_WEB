<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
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
        <script type="text/javascript">
            $(window).load(function () {
                $(".loader").fadeOut("slow");
            });
        </script>
        <script type="text/javascript">
            function consultar() {
                $(".loader").fadeIn();
                document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-consutarGuias.action";
                document.getElementById('guia').submit();
            }
            function obtenerCentros3PL() {
                $(".loader").fadeIn();
                document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-obtenerCentros3PL.action?regreso=consultaGuia";
                document.getElementById('guia').submit();
            }
        </script>
        <style>
            @media screen and (max-device-width: 767px) {
                td:nth-of-type(1):before {content: "Guia";}
                td:nth-of-type(2):before {content: "3PL";}
                td:nth-of-type(3):before {content: "Destino";}
                td:nth-of-type(4):before {content: "Estatus";}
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
			
        </style>
    </head>
    <body>
    <div class="loader"></div>
    <%@include file="/jsp/menu.jsp" %>
    <s:form name="guia" id="guia" action="guia-consutarGuias" namespace="/Guia" method="post" onsubmit="showLoader();">
        <!--section id="content" -->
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
                <div class="cuadroRojo" id="mi_msj_err"><p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img
                        src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
                </div>
            </s:if>
            <s:if test="getFieldErrors().get('ok') != null">
                <div class="cuadroVerde" id="mi_msj_ok"><p><s:text name="getFieldErrors().get('ok')"></s:text></p> <img
                        src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
                </div>
            </s:if>
            <s:if test="getFieldErrors().get('warning') != null">
                <div class="cuadroAmarillo" id="mi_msj_war"><p><s:text name="getFieldErrors().get('warning')"></s:text></p>
                    <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');">
                </div>
            </s:if>

            <div class="area2">
                <div class="botonGris02">Consulta de Gu&iacute;as</div>
                <div class="obliga"><span>* Datos obligatorios</span></div>

                <div class="fondoForm">
                  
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
                        <!-- <li class="rformaTexto" ><nobr>
                            <input type="radio" name="tipoBusqueda" class="campoRadio" value="lp" checked/>LP&nbsp;&nbsp;
                        </nobr></li>
                        <li class="rformaTexto" ><nobr>
                            <input type="radio" name="tipoBusqueda" class="campoRadio" value="guia"/>Gu&iacute;a&nbsp;&nbsp;
                        </nobr></li></nobr>
                        <li class="rformaTexto" ><nobr>
                            <input type="radio" name="tipoBusqueda" class="campoRadio" value="referencia"/>Referencia&nbsp;&nbsp;
                        </br></li>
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
                                <br><br>
                            </div>
                        </li> 
                        </ul>
                    </ul>
                    <hr/>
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
                        <li class="lt14ngro"><span class="lt13rojo"></span>Centro:</li>
                        <li class="rformaTexto">
                            <input type="text" id="idcompuesto" name="idcompuesto" value="${idcompuesto}" autocomplete="off"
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
                            </s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro">3PL:</li>
                        <li class="rformaTexto">
                            <s:select name="pl3id" id="_pl3id" cssClass="campo" headerKey="" headerValue="-- SELECCIONA --"
                                      listKey="_3PLID" listValue="_3PLNombre" list="#session.SESION_3PL"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_pl3id') != null">
                                <s:property value="getFieldErrors().get('err_pl3id')[0]"/>
                                <script>document.getElementById('_pl3id').focus();</script>
                            </s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Fecha inicio:</li>
                        <li class="rformaTexto">
                            <input type="text" name="fecini" id="_fecini" class="campo" placeholder="YYYYMMDD"
                                   maxlength="8" onkeypress="return onlyNumbers(event);"
                                   onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);"
                                   value="${fecini}"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_fecini') != null">
                                <s:property value="getFieldErrors().get('err_fecini')[0]"/>
                                <script>
                                    document.getElementById('_fecini').focus();
                                </script>
                            </s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Fecha Fin:</li>
                        <li class="rformaTexto">
                            <input type="text" name="fecfin" id="_fecfin" class="campo" placeholder="YYYYMMDD"
                                   maxlength="8" onkeypress="return onlyNumbers(event);"
                                   onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);"
                                   value="${fecfin}"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_fecfin') != null">
                                <s:property value="getFieldErrors().get('err_fecfin')[0]"/>
                                <script>
                                    document.getElementById('_fecfin').focus();
                                </script>
                            </s:if>
                        </li>
                    </ul>
                </div>
                <br/>
            </div>
        </div>
    </s:form>
    </body>
</html>