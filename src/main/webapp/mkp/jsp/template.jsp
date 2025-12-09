<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ taglib  uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es" id="LivPage">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta http-equiv="Expires" content="never">
    <meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
    <title>4PL MKP Liverpool</title>
    <link rel="icon" href= "${pageContext.request.contextPath}/mkp/img/gmde4pl-icon.svg" type="image/x-icon" />
    
    <!-- Bootstrap CSS  -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.5/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-SgOJa3DmI69IUzQ2PVdRZhwQ+dy64/BUtbMJw1MZ8t5HZApcHrRKUc4W0kG879m7" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    
    <!-- Liverpool CSS  -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/mkp/css/basicos.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/mkp/css/bootstrap-color.css">
</head>

<body>
    <div class="loader" id="loader">
        <div class="spinner-border" role="status">
        </div>
    </div>
    <div class="livTemplt">
        <div class="livTemplt-titulo">
            <div class="livTitulo-menuBtnOpen">
                <a data-bs-toggle="offcanvas" href="#mkp-liver-menu" aria-controls="liverpoolCanvas">
                    <i class="bi bi-list"></i>
                </a>
            </div>
            <a href="${pageContext.request.contextPath}/" class="livTitulo-icon">
                <img src="${pageContext.request.contextPath}/mkp/img/mkp-icon.svg" />
            </a>
            <div class="livTitulo-search"></div>
            <div class="livTitulo-username">
                BIENVENIDO 
                <s:text name="#attr.SESION_USUARIO.usuarioNombre" />
            </div>
            <div class="livTitulo-btnLogout">
                <a href="${pageContext.request.contextPath}/Login/login-closeSession.action" onclick="showLiverpoolLoader();">
                    <i class="bi bi-box-arrow-left" title="Salir"></i>
                </a>
            </div>
        </div>
        <hr style="margin: 0; padding: 0;"/>
        <div>
            <%@include file="/mkp/jsp/menu.jsp"%>
        </div>
        <div class="livTemplt-navigation">
            <div style="width: 10%"></div>
            <div><i class="bi bi-arrow-bar-right"></i></div>
            <div class="livBa-c3">4PL</div>
            <s:if test="!getNavigation().isEmpty()">
                <s:iterator value="navigation" var="page" status="rowStatus">
                    <div>&nbsp;&gt;&nbsp;</div>
                    <c:if test="${rowStatus.getIndex() ==  navigation.size()-1}">
                        <div class="livBa-c1">${page}</div>
                    </c:if>
                    <c:if test="${rowStatus.getIndex() <  navigation.size()-1}">
                        <div class="livBa-c3">${page}</div>
                    </c:if>
                    
                </s:iterator>
            </s:if>
            <s:else>
                <div>&nbsp;&gt;&nbsp;</div>
                <div class="livBa-c1">Bienvenido al sistema Gestor Medodos De Entrega 4PL para Marketplace</div>
            </s:else>
        </div>
        <div class="livTemplt-notifications">
            <!-- notificaciones -->
            <div class="livAlert-container">
                <s:if test="!getFieldErrors().isEmpty()">
                    <s:iterator value="getFieldErrors()" var="field" status="rowStatus">
                        <div class="alert livAlert-${field.key}" role="alert" id="mi_msj_ok">
                            <div class="livAlert-alert">
                                <c:forEach var="message" items="${field.value}">
                                    <div class="livAlert-message">
                                        <i class="bi bi-caret-right" ></i>
                                        ${message}
                                        <br/>
                                    </div>
                                </c:forEach>
                            </div> 
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    </s:iterator>
                </s:if>
            </div>
        </div>
        <div class="livTemplt-body">
            <div class="livTemplt-bodyContent">
                <s:set name="linkValue" value="%{currentJspPage}"/>
                <s:include value="%{#linkValue}" />
            </div>
        </div>
    </div>

    <!--section id="content" -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.5/dist/js/bootstrap.bundle.min.js" integrity="sha384-k6d4wzSIapyDyv1kpU366/PK5hCdSbCRGRCMv+eplOQJWyd1fbcAu9OCUj5zNLiq" crossorigin="anonymous"></script>
    <%-- <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-3.7.1.min.js"></script> --%>
    <!-- Liverpool JS Utility  -->
    <script type="text/javascript" src="${pageContext.request.contextPath}/mkp/js/util.js"></script>
    <script>
    window.onload = function() {
        // Codigo ejecutado despues de cargar html y descargar todos los assets
    	hideLiverpoolLoader();
    };
    document.addEventListener('DOMContentLoaded', function() {
        if('${actionName}' != '' ){
        	window.history.pushState({}, '', document.URL.substring(0, document.URL.lastIndexOf('/')) + '/${actionName}');
        }
    });
    </script>
</body>
</html>