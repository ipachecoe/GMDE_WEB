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
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
	
	<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
  
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
	<script type="text/javascript">
		$(window).load(function() {
		    $(".loader").fadeOut("slow");
		});
	</script>
	
	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "3PL"; }
		td:nth-of-type(2):before { content: "Tipo"; }
		td:nth-of-type(3):before { content: "Enero"; }
		td:nth-of-type(4):before { content: "Febrero"; }
		td:nth-of-type(5):before { content: "Diciembre"; }
		td:nth-of-type(6):before { content: "Pendientes"; }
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
					<li>4PL<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Bienvenido al Sistema Gestor 4PL</li>
				</ul>
			</div>			
				
	</div>
	
	

</body>
</html>