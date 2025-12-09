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
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css"
            media="(min-device-width:768px)">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">

        <meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">

        <script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
        <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>

        <script type="text/javascript">
            $(window).load(function () {
                $(".loader").fadeOut("slow");
            });
            function obtenerCentros3PL() {
                $(".loader").fadeIn();
                document.getElementById('form_hub').action = "${pageContext.request.contextPath}/Config/hub-nuevo_hub.action";
                document.getElementById('form_hub').submit();
            }
        </script>
        <script type="text/javascript">

            function operacion(op) {
                if (op == 'A') {
                    $(".loader").fadeIn();
                    document.getElementById('form_hub').action = "hub-hub_Add.action";
                    document.getElementById('form_hub').submit();

                }
                if (op == 'D') {
                    $(".loader").fadeIn();
                    document.getElementById('form_hub').action = "hub-hub_Delete.action";
                    document.getElementById('form_hub').submit();
                    $(".loader").fadeOut("slow");
                }
                if (op == 'U') {
                    $(".loader").fadeIn();
                    document.getElementById('form_hub').action = "hub-hub_Update.action";
                    document.getElementById('form_hub').submit();
                    $(".loader").fadeOut("slow");
                }
                if (op == 'R') {
                    $(".loader").fadeIn();
                    document.getElementById('form_hub').action = "hub-initHub.action";
                    document.getElementById('form_hub').submit();
                    $(".loader").fadeOut("slow");
                }


            }
        </script>

    <body>
        <div class="loader"></div>
        <%@include file="/jsp/menu.jsp" %>
            <!--section id="content"-->

            <div class="area">

                <!-- titulo desktop -->
                <div class="lt11grisD">
                    <ul class="tituloDesktop">
                        <li>Configurar
                        <li>
                        <li>&nbsp;&gt;&nbsp;</li>
                        <li class="tituloDesktopRosa">Hub</li>
                    </ul>
                </div>

                <div class="botonGris02M">Configuraci&oacute;n de Hub</div>

                <!-- notificaciones -->
                <s:if test="getFieldErrors().get('OK') != null">
                    <div class="cuadroVerde" id="mi_msj_ok">
                        <p>
                            <s:text name="getFieldErrors().get('OK')">
                            </s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
                            onclick="cerrar('mi_msj_ok');">
                    </div>
                </s:if>

                <s:if test="getFieldErrors().get('errors') != null">
                    <div class="cuadroRojo" id="mi_msj_err">
                        <p>
                            <s:text name="getFieldErrors().get('errors')"></s:text>
                        </p>
                        <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
                            onclick="cerrar('mi_msj_err');">
                    </div>
                </s:if>

                <s:form id="form_hub" action="hub-hubAdd" namespace="/Config" onsubmit="showLoader();" method="post">
                    <div class="area2">
                        <div class="botonGris02">Configuraci&oacute;n de Hub</div>
                        <div class="obliga">
                            <span>* Datos obligatorios</span>
                        </div>
                        <div class="fondoForm">                            
                            <br />
                            <input type="hidden" id="hdnidhub" class="campo" name="hub.hubID" value="${hub.hubID}"/>
                           <!-- <ul class="renglonForma">
                                <li class="lt14ngro"><span class="lt13rojo">*</span>ID:</li>
                                <s:if test="bt_mostrar == true">
                                    <li class="rformaTexto">
                                        <input type="hidden" id="hdnidhub" class="campo" name="hub.hubID" 
										value="${hub.hubID}">
                                        <input id="_hubId" type="text" name="hub.hubID"
                                            value="${hub.hubID}" class="campo"  disabled maxlength="4"
                                            readonly="readonly" onkeypress="return onlyNumbers(event);"
                                            onkeyup="numberMobile(event);" oninput="myMaxLength(this,4);" />
                                    </li>
                                </s:if>
                                <s:else>
                                    <li class="rformaTexto">
                                        <input id="_hubId" type="text" name="hub.hubID"
                                            value="${hub.hubID}" class="campo" maxlength="4"
                                            onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);"
                                            oninput="myMaxLength(this,4);" />
                                    </li>
                                </s:else>

                                <li class="lt13rojo">
                                    <s:if test="getFieldErrors().get('err_hubId') != null">
                                        <s:property value="getFieldErrors().get('err_hubId')[0]" />
                                        <script>
                                            document.getElementById('_hubId').focus();
                                        </script>
                                    </s:if>
                                </li>
                            </ul>-->
                            <ul class="renglonForma">
                                <li class="lt14ngro"><span class="lt13rojo">*</span>Nombre:</li>
                                    
                                        <li class="rformaTexto">
                                            <input id="_hubNombre" type="text" name="hub.hubNombre"
                                                value="${hub.hubNombre}" class="campo" maxlength="25"
                                                onkeypress="return onlyAlfaNumerics(event);" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
                                                oninput="myMaxLength(this,40);" />
                                    </li>
               

                                <li class="lt13rojo">
                                    <s:if test="getFieldErrors().get('err_hubNombre') != null">
                                        <s:property value="getFieldErrors().get('err_hubNombre')[0]" />
                                        <script>
                                            document.getElementById('_hubNombre').focus();
                                        </script>
                                    </s:if>
                                </li>
                            </ul>
                            
                            <br />
                        </div>

                        <br>
                    </div>
                    <br />

                    <div class="secBotones">

                        <s:if test="bt_mostrar == true">
                            <s:if test="privAll == true || privUpdate == true">
                                <button class="botonRosaM" id="bt_Update" type="button"
                                    onclick="operacion('U');">Actualizar</button>
                            </s:if>
                            <s:if test="privAll == true || privDelete == true">
                                <button class="botonGris03DescargaM" id="bEliminar" type="button"
                                    onClick="operacion('D');">Eliminar</button>
                            </s:if>
                        </s:if>
                        <s:else>
                            <s:if test="privAll == true || privCreate == true">
                                <button class="botonRosaM" id="bt_Guardar" type="button"
                                    onClick="operacion('A');">Guardar</button>
                            </s:if>
                        </s:else>
                        
                                <button class="botonGris03DescargaM" id="bEliminar" type="button"
                                    onClick="operacion('R');">Regresar</button>
                            
                    </div>
                </s:form>
            </div>
    </body>

    </html>