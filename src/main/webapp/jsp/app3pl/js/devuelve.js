function isCheckGuia(elemento) {
	
	var count = document.getElementById("_guiasSelected").textContent;
	var nCount = new Number(count);
	if(elemento.checked == true){
		nCount = nCount + 1;
	}else{
		nCount = nCount - 1;
	}
	$('.classGuiasSel').text(nCount);
}
function regresarDev(){
	$(".loader").fadeIn();
	document.getElementById('formRetornar').action = 'retornar-initBack.action';
	document.getElementById('formRetornar').submit();
}