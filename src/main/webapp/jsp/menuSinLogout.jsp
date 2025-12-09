<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html >
<html lang="es">
<head>
	<meta charset="UTF-8">
	<meta http-equiv="X-UA-Compatible" content="IE=edge">
	<meta http-equiv="Expires" content="never">
	<meta http-equiv="CACHE-CONTROL" content="Private">
	<title>4PL Liverpool</title>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movilalert.css" media="(max-device-width:767px)">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktopalert.css" media="(min-device-width:768px)">	
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
	
	<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">

	<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>	
	
	<script type="text/javascript">
		document.addEventListener("contextmenu", function(e){
		    e.preventDefault();
		}, false);
		/* $(document).ready(function () {
		    $('body').bind('cut copy paste', function (e) {
		        e.preventDefault();
		    });	   
		}); */
		function idleGeoLoc(context){
			var userObj = '<%= session.getAttribute("SESION_USUARIOID")%>';
			var perfilObj = '<%= session.getAttribute("SESION_PERFILID")%>';
			var trackingObj = '<%= session.getAttribute("SESION_TRACKING_URL")%>';
						
			idleFunGeoLoc(context,userObj,perfilObj, trackingObj);
		}
	</script>
</head>
<body>

	<div class="menu">
		<input id="toggle" type="checkbox"/>
	   	<label for="toggle" class="drop">
	    	<svg width="36px" height="36px" viewBox="0 0 48 48"><path d="M6 36h36v-4H6v4zm0-10h36v-4H6v4zm0-14v4h36v-4H6z"></path></svg>
	   	</label >
	   	<nav>
	   		<%=request.getSession().getAttribute("SESION_MENU") %>   		
	   	</nav>  
	</div>
	<div class="titulo">
		<span class="lt16grisM01">&nbsp;</span>
		<span class="lt14grisM02"><s:text name="#session.SESION_USUARIO.usuarioNombre" /></span><br>
		<s:hidden id="_hNumAlert" value="0"></s:hidden>
		<a href="${pageContext.request.contextPath}/Alertas/alertas-initAlertas.action" class="notification">	
			<img src="${pageContext.request.contextPath}/img/notificacion.png" width="30" height="30">
			<span class="badge" id="_countAlert" name="_countAlert">0</span>
		</a>	
		<a href="${pageContext.request.contextPath}/Login/login-closeSession.action"><span class="lt16grisM01">Salir</span></a>
	</div>

</body>
</html>