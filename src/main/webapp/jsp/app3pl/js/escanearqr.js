function onScanSuccess(qrCodeMessage) {
	evaluarDatos(qrCodeMessage);
	html5QrcodeScanner.clear();
}

function evaluarDatos(mensaje){
	console.log(mensaje);
	$(".loader").fadeIn();
	document.getElementById("_datosQR").value = mensaje;
	document.getElementById('scanqrform').action = "${pageContext.request.contextPath}/Paqueteria/scan-evaluarDatosQR.action";
	document.getElementById('scanqrform').submit();
}