function getRepartidores() {
	$(".loader").fadeIn();
	if(document.getElementById('_strReAsig').value == 'ASIG'){
		document.getElementById('asignar').action = 'asignar-getRepartidores.action';
		document.getElementById('asignar').submit();
	}else{
		document.getElementById('asignar').action = 'reasignar-getRepartidores.action';
		document.getElementById('asignar').submit();
	}
	
}

function terminar() {
	$(".loader").fadeIn();
	document.getElementById('asignar').action = 'asignar-terminarAsig.action';
	document.getElementById('asignar').submit();
}

function exeSubmit() {
	$(".loader").fadeIn();
	if(document.getElementById('_strReAsig').value != 'ASIG'){
		document.getElementById('asignar').action = 'reasignar-reasignar.action';
		document.getElementById('asignar').submit();
		return false;
	}
	return true;
}