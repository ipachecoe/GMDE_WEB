function imprimir(contexto){
	$(".loader").fadeIn();
	document.getElementById('guia').action = contexto+"/Guia/guia-imprimirGuias.action";
	document.getElementById('guia').submit();
}
function inicioAcuse(contexto){
	$(".loader").fadeIn();
	document.getElementById('guia').action = contexto+"/Guia/guia-acuseIni.action";
	document.getElementById('guia').submit();
}
function finAcuse(contexto){
	$(".loader").fadeIn();
	document.getElementById('guia').action = contexto+"/Guia/guia-acuseFin.action";
	document.getElementById('guia').submit();
}
function finAcuseAdministrador(evt,contexto){
	$(".loader").fadeIn();
	evt.preventDefault();
	var usuario = document.getElementById("_txtusuarios").value;
	var opcion = confirm("\u00BFDesea finalizar el escaneo del usuario: " + usuario + "?");
	if (opcion == true) {
		document.getElementById('guia').action = contexto+"/Guia/guia-acuseFinAdmin.action";
		document.getElementById('guia').submit();
	}else{
		return;
	}
}
function buscaUsuariosCombo(contexto){
	$(".loader").fadeIn();
	document.getElementById('guia').action = contexto+"/Guia/guia-buscaUsuariosCombo.action";
	document.getElementById('guia').submit();
}
function buscarFolios(contexto){
	$(".loader").fadeIn();
	document.getElementById('guia').action = contexto+"/Guia/guia-buscarFolios.action";
	document.getElementById('guia').submit();
}
function imprimirAcuse(folioid,contexto){
	$(".loader").fadeIn();
	document.getElementById('guia').action = contexto+"/Guia/guia-imprimirAcuse.action?folioIDImp="+folioid;
	document.getElementById('guia').submit();
}
