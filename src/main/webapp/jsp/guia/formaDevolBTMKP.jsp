<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags"%>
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
        <script type="text/javascript">
            $(window).load(function() {
                $(".loader").fadeOut("slow");
            });
        </script>
        <script type="text/javascript">
            function guardaGuia() {
                $(".loader").fadeIn();
                document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-guardaGuiaDevolBTMKP.action";
                document.getElementById('guia').submit();
            }
            function eliminar(lp) {
                $(".loader").fadeIn();
                document.getElementById('lpBTMKP').value = lp;
                document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-eliminaBTMKPArticulo.action";
                document.getElementById('guia').submit();
            }
            function consultaGuiaBTMKP() {
                $(".loader").fadeIn();
                document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-consultaGuiaBTMKP.action";
                document.getElementById('guia').submit();
            }
        </script>
    </head>
    <body>
        <div class="loader"></div>
        <%@include file="/jsp/menu.jsp"%>
        <s:form name="guia" id="guia" namespace="/Guia" method="post" onsubmit="showLoader();">
            <s:hidden id="lpBTMKP" name="lpBTMKP"></s:hidden>
            <!--section id="content" -->
            <div class="area">
                <!-- notificaciones -->
                <s:if test="getFieldErrors().get('errors') != null">
                    <div class="cuadroRojo" id="mi_msj_err">
                        <p>
                            <s:text name="getFieldErrors().get('errors')"></s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
                    </div>
                </s:if>
                <s:if test="getFieldErrors().get('ok') != null">
                    <div class="cuadroVerde" id="mi_msj_ok">
                        <p>
                            <s:text name="getFieldErrors().get('ok')"></s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
                    </div>
                </s:if>
                <s:if test="getFieldErrors().get('warning') != null">
                    <div class="cuadroAmarillo" id="mi_msj_war">
                        <p>
                            <s:text name="getFieldErrors().get('warning')"></s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');">
                    </div>
                </s:if>
                <s:if test="getFieldErrors().get('contraguia') != null">
                    <div class="cuadroVerde" id="mi_msj_war">
                        <p>
                            <s:text name="getFieldErrors().get('contraguia')"></s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_war');">
                    </div>
                </s:if>
                <!-- titulo desktop -->
                <div class="lt11grisD">
                    <ul class="tituloDesktop">
                        <li>Gu&iacute;as
                        <li>
                        <li>&nbsp;&gt;&nbsp;</li>
                        <li class="tituloDesktopRosa">Devoluciones BT MKP</li>
                    </ul>
                </div>
                <!-- titulo movile -->
                <div class="botonGris02M">Generaci&oacute;n de devoluciones BT MKP</div>
                <!-- titulo tabla formulario -->
                <div class="area2">
                    <div class="botonGris02">Generaci&oacute;n de devoluciones BT MKP</div>
                    <div class="obliga">
                        <span>* Datos obligatorios</span>
                    </div>
                    <div class="fondoForm">
                        <br />
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                <span class="lt13rojo">*</span>N&uacute;mero de pedido:
                            </li>
                            <li class="rformaTexto"> 
                                <input id="_numOrd" value="${sol.bigTicketMKP.numOrd}" maxlength="10" name="sol.bigTicketMKP.numOrd" type="text" onkeypress="return onlyAlfaNumerics(event);" 
                                onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,10);" onblur="consultaGuiaBTMKP();" class="campo" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_numOrd') != null">
                                    <s:property value="getFieldErrors().get('err_numOrd')[0]" />
                                    <script>
                                        document.getElementById('_numOrd').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                <span class="lt13rojo">*</span>Num Piezas/Bultos:
                            </li>
                            <li class="rformaTexto"> 
                                <input id="_numPzs" value="${sol.bigTicketMKP.numPzs}" name="sol.bigTicketMKP.numPzs" type="text" class="campo" maxlength="3" oninput="myMaxLength(this,3);" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_numPzs') != null">
                                    <s:property value="getFieldErrors().get('err_numPzs')[0]" />
                                    <script>
                                        document.getElementById('_numPzs').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                <span class="lt13rojo">*</span>Remisi&oacute;n:
                            </li>
                            <li class="rformaTexto">
                                <input type="text" name="sol.bigTicketMKP.remision" class="campo" id="_remision" value="${sol.bigTicketMKP.remision}" maxlength="10" oninput="myMaxLength(this,10);" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_remision') != null">
                                    <s:property value="getFieldErrors().get('err_remision')[0]" />
                                    <script>
                                        document.getElementById('_remision').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <hr class="sepLineHor" />
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                Origen:
                            </li>
                            <li class="rformaTexto"> 
                                <input id="_origen" value="${sol.bigTicketMKP.origen}" name="sol.bigTicketMKP.origen" type="text" class="campo-disabled" readonly="readonly" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_origen') != null">
                                    <s:property value="getFieldErrors().get('err_origen')[0]" />
                                    <script>
                                        document.getElementById('_origen').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                Destino:
                            </li>
                            <li class="rformaTexto"> 
                                <input id="_destino" value="${sol.bigTicketMKP.destino}" name="sol.bigTicketMKP.destino" type="text" class="campo-disabled" readonly="readonly" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_destino') != null">
                                    <s:property value="getFieldErrors().get('err_destino')[0]" />
                                    <script>
                                        document.getElementById('_destino').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <hr class="sepLineHor" />
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                N&uacute;mero Id Seller:
                            </li>
                            <li class="rformaTexto"> 
                                <input id="_idSeller" value="${sol.bigTicketMKP.idSeller}" name="sol.bigTicketMKP.idSeller" type="text" class="campo-disabled" readonly="readonly" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_idSeller') != null">
                                    <s:property value="getFieldErrors().get('err_idSeller')[0]" />
                                    <script>
                                        document.getElementById('_idSeller').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                Nombre Seller:
                            </li>
                            <li class="rformaTexto"> 
                                <input id="_nomSeller" value="${sol.bigTicketMKP.nomSeller}" name="sol.bigTicketMKP.nomSeller" type="text" class="campo-disabled" readonly="readonly" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_nomSeller') != null">
                                    <s:property value="getFieldErrors().get('err_nomSeller')[0]" />
                                    <script>
                                        document.getElementById('_nomSeller').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                Tipo producto:
                            </li>
                            <li class="rformaTexto"> 
                                <input id="_tipoProducto" value="${sol.bigTicketMKP.tipoProducto}" name="sol.bigTicketMKP.tipoProducto" type="text" class="campo-disabled" readonly="readonly" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_tipoProducto') != null">
                                    <s:property value="getFieldErrors().get('err_tipoProducto')[0]" />
                                    <script>
                                        document.getElementById('_tipoProducto').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <ul class="renglonForma">
                            <li class="lt14ngro">
                                Fecha de impresi&oacute;n:
                            </li>
                            <li class="rformaTexto"> 
                                <input id="_fechaImpr" value="${sol.bigTicketMKP.fechaImpr}" name="sol.bigTicketMKP.fechaImpr" type="text" class="campo-disabled" readonly="readonly" />
                            </li>
                            <li class="lt13rojo">
                                <s:if test="getFieldErrors().get('err_fechaImpr') != null">
                                    <s:property value="getFieldErrors().get('err_fechaImpr')[0]" />
                                    <script>
                                        document.getElementById('_fechaImpr').focus();
                                    </script>
                                </s:if>
                            </li>
                        </ul>
                        <s:if test="#attr.SESION_ARTICULOS != null">
                            <hr class="sepLineHor" />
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
                                        <th role="columnheader">Precio</th>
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
                                            <td role="cell" class="renglonCelda"><s:text name="#artic.precio"/></td>
                                            <td role="cell" class="renglonCelda"><input type="button" value="Eliminar" class="botonGris03DescargaM" onclick="eliminar('${artic.lp}');"/></td>
                                        </tr>
                                    </s:iterator>
                                </tbody>
                            </table>
                        </s:if>
                        <br />
                    </div>
                    <br />
                </div>
                <br />
                <div class="secBotones">
                    <button class="botonRosaM" id="benviar" type="button" onclick="guardaGuia();">Generar</button>
                </div>
            </div>
        </s:form>
    </body>
</html>