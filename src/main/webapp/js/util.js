
var intervalo;

function idleLogout(contexto) {
    
	//antes 900,000
	var t = setTimeout(logout, 3600000);
    
    window.onload = resetTimer;
    window.onclick = resetTimer;     // catches touchpad clicks
    window.onscroll = resetTimer;    // catches scrolling with arrow keys
    window.onkeypress = resetTimer;

    function logout() {
    	window.location.href = contexto+'/Login/login-closeSession.action';
    }

    function resetTimer() {
    	clearTimeout(t);
        t = setTimeout(logout, 3600000);  // time is in milliseconds
    }
}

function idleFunGeoLoc(contexto,userObj,perfilObj, trackingObj){			
	
	getGeoLoc();
	
	function getGeoLoc(){
		if(perfilObj != null && perfilObj == '06'){
			console.log("Entra a geo perfil 06");
			var lon;
			var lat;
			if (navigator.geolocation)
	      	{
				navigator.geolocation.getCurrentPosition(function(objPosition)
	      		{
	            console.log("obtiene de nuevo geo");
	      			lon = objPosition.coords.longitude;
	      			lat = objPosition.coords.latitude;
					/*fetch(trackingObj+'/moto/geoloc', {
			            method: 'POST',
			            body: JSON.stringify([userObj,lat,lon]),
			            headers: {
			                "Content-type": "application/json"
			            }
					})
			      .then(response => response.json())
			      .then(json => console.log(json));*/	
	      			$.ajax({
	      			    url: contexto + "/Login/geo-setGeoLoc.action?strLat=" + lat + "&strLng=" + lon ,
	      			    async : true,
	      			    success: function(respuesta) {
	      			    	console.log("ejecucion correcta");
	      			    },
	      			    error: function() {
	      			      console.log("No se ha podido obtener la informaci�n");
	      			    }
	      			  });
	      			
	      		}, function(objPositionError)
	      		{
	      			switch (objPositionError.code)
	      			{
	      				case objPositionError.PERMISSION_DENIED:
	      					console.log("No se ha permitido el acceso a la posici�n del usuario.");
	      				break;
	      				case objPositionError.POSITION_UNAVAILABLE:
	      					console.log("No se ha podido acceder a la informaci�n de su posici�n.");
	      				break;
	      				case objPositionError.TIMEOUT:
	      					console.log("El servicio ha tardado demasiado tiempo en responder.");
	      				break;
	      				default:
	      					console.log("Error desconocido.");
	      			}
	      		}, {
	      			maximumAge: 75000,
	      			timeout: 15000
	      		});
	      	}
	      	else
	      	{
	      		console.log("Su navegador no soporta la API de geolocalizaci�n.");
	      	}
			setTimeout(getGeoLoc,120000);
		}
	}
}

function idleNewNotif(contexto){			
	
	getNewNotif();
	
	function getNewNotif(){
		$.ajax({
				type: "POST",
				url: contexto + "/Notificacion/notifNews.action",
				dataType : 'json',
				processData : true,
			    async : true,
			    success: function(respuesta) {
			    	$('#_countAlert').text(respuesta);
			    },
			    error: function() {
			      console.log("No se ha podido obtener la informaci�n count");
			    }
			  });
		
		setTimeout(getNewNotif,120000);		
	}
}


function abrirAyuda(event,capa) {
	
	document.getElementById(capa).style.position = 'absolute';
	
	posicion_x=(screen.width/2)-(270/2); 
	posicion_y=(screen.height/2)-(320/2);
	
	if (screen.width > 1366) {
		document.getElementById(capa).style.left = posicion_x + 'px';
		document.getElementById(capa).style.top = posicion_y-200 + 'px';
	} else {
		document.getElementById(capa).style.left = posicion_x + 'px';
		document.getElementById(capa).style.top = posicion_y + 'px';
	}
	document.getElementById(capa).style.display = 'inline';
	return false;
}

function bloquea() {
	document.getElementById("capa_loading").style.display = 'inline';
}

function desbloquea() {
	document.getElementById("capa_loading").style.display = 'none';
}

function cerrar(elemento) {
	document.getElementById(elemento).style.display = 'none';
}

function cleanInput(ojb) {
	ojb.value = '';
}

function myMaxLength(ojb,length) {
    
    if (ojb.value.length > length) { 
        ojb.value = ojb.value.substring(0,length); 
    }   
}

function onlyNumbers(event) {
	if(((event.which>47)&&(event.which<58)) || event.which == 13 || event.which == 8 || event.which == 0) return true; 
	else if(((event.keycode>47) && (event.keycode<58)) || event.keycode == 13 || event.keycode == 8 || event.keycode == 0) return true;
	else return false;
}

function onlyDelete(event) {
    if(event.which == 8) return true;
    else if(event.keycode == 8) return true;
    else return false;
}

function numberMobile(e){
    e.target.value = e.target.value.replace(/[^\d]/g,'');
    return false;
}

function onlyAlfabetsSpace(event) {
	var returnFlag = false;

	if((((event.which>=65)&&(event.which<=90)) || ((event.which>=97)&&(event.which<=122))) || event.which == 13 || event.which == 8 || event.which == 0 ||event.which == 32) returnFlag=true;
	if((((event.keycode>=65)&&(event.keycode<=90)) || ((event.keycode>=97)&&(event.keycode<=122))) || event.keycode == 13 || event.keycode == 8 || event.keycode == 0 ||event.keycode == 32) returnFlag=true;
	
	return returnFlag;
}

function alfabetsSpaceMobile(e){
    e.target.value = e.target.value.replace(/[^\s|^\a-zA-Z]/g,'');
    return false;
}

function onlyAlfaNumericsBajo(event) {
	var returnFlag = false;

	if((  ((event.which>47)&&(event.which<58)) || ((event.which>=65)&&(event.which<=90)) || ((event.which>=97)&&(event.which<=122))) || event.which == 209 || event.which == 241 || event.which == 13 || event.which == 8 || event.which == 0 ||event.which == 32 ||event.which == 95) returnFlag=true;
	if((  ((event.keycode>47)&&(event.keycode<58)) || ((event.keycode>=65)&&(event.keycode<=90)) || ((event.keycode>=97)&&(event.keycode<=122))) || event.keycode == 209 || event.keycode == 241 || event.keycode == 13 || event.keycode == 8 || event.keycode == 0 ||event.which == 32 ||event.which == 95) returnFlag=true;
	return returnFlag;
	}

function alfaNumsMobileBajo(event){
   event.target.value = event.target.value.replace(/[^\s\a-zA-Z\_\u00f1\u00d1|^\d]/g,'');
   return false;
}

function onlyAlfaNumericsAcentos(event) {
	var returnFlag = false;

	if((  ((event.which>47)&&(event.which<58)) || ((event.which>=65)&&(event.which<=90)) || ((event.which>=97)&&(event.which<=122))) || event.which == 209 || event.which == 241 || event.which == 13 || event.which == 8 || event.which == 0 ||event.which == 32 ||event.which == 95 ||event.which == 222) returnFlag=true;
	if((  ((event.keycode>47)&&(event.keycode<58)) || ((event.keycode>=65)&&(event.keycode<=90)) || ((event.keycode>=97)&&(event.keycode<=122))) || event.keycode == 209 || event.keycode == 241 || event.keycode == 13 || event.keycode == 8 || event.keycode == 0 ||event.which == 32 ||event.which == 95 ||event.which == 222) returnFlag=true;
	return returnFlag;
}

function alfaNumsMobileAcentos(event){
   event.target.value = event.target.value.replace(/[^\s\a-zA-Z\_\u00C1\u00E1\u00C9\u00E9\u00CD\u00ED\u00D3\u00F3\u00DA\u00FA\u00DC\u00FC\u00f1\u00d1|^\d]/g,'');
   return false;
}

function onlyAlfaNumericsAcentosLLaves(event) {
	var returnFlag = false;

	if((  ((event.which>47)&&(event.which<58)) || ((event.which>=65)&&(event.which<=90)) || ((event.which>=97)&&(event.which<=122))) || event.which == 209 || event.which == 241 || event.which == 13 || event.which == 8 || event.which == 0 ||event.which == 32 ||event.which == 95 ||event.which == 222 ||event.which == 123 ||event.which == 125) returnFlag=true;
	if((  ((event.keycode>47)&&(event.keycode<58)) || ((event.keycode>=65)&&(event.keycode<=90)) || ((event.keycode>=97)&&(event.keycode<=122))) || event.keycode == 209 || event.keycode == 241 || event.keycode == 13 || event.keycode == 8 || event.keycode == 0 ||event.which == 32 ||event.which == 95 ||event.which == 222 || event.keycode == 123 || event.keycode == 125 ) returnFlag=true;
	return returnFlag;
}

function onlyAlfaNumerics(event) {
	var returnFlag = false;

	if((  ((event.which>47)&&(event.which<58)) || ((event.which>=65)&&(event.which<=90)) || ((event.which>=97)&&(event.which<=122))) || event.which == 209 || event.which == 241 || event.which == 13 || event.which == 8 || event.which == 0 ||event.which == 32) returnFlag=true;
	if((  ((event.keycode>47)&&(event.keycode<58)) || ((event.keycode>=65)&&(event.keycode<=90)) || ((event.keycode>=97)&&(event.keycode<=122))) || event.keycode == 209 || event.keycode == 241 || event.keycode == 13 || event.keycode == 8 || event.keycode == 0 ||event.which == 32) returnFlag=true;
	return returnFlag;
}

function onlyAlfaNumericsAndMiddleDash(event) {
	var returnFlag = false;

	if((  ((event.which>47)&&(event.which<58)) || ((event.which>=65)&&(event.which<=90)) || ((event.which>=97)&&(event.which<=122))) || event.which == 209 || event.which == 241 || event.which == 13 || event.which == 8 || event.which == 0 ||event.which == 32) returnFlag=true;
	if((  ((event.keycode>47)&&(event.keycode<58)) || ((event.keycode>=65)&&(event.keycode<=90)) || ((event.keycode>=97)&&(event.keycode<=122))) || event.keycode == 209 || event.keycode == 241 || event.keycode == 13 || event.keycode == 8 || event.keycode == 0 ||event.which == 32 || event.which == 45) returnFlag=true;
	return returnFlag;
}

function allExcept(event, ...args) {
    var returnFlag = true;
    for(var idx = 0; idx < args.length; idx++){
        if(event.key == args[idx]){
            return false;
        }
    }
    return returnFlag;
}

function alfaNumsMobile(event){
   event.target.value = event.target.value.replace(/[^\s\a-zA-Z\u00f1\u00d1|^\d]/g,'');
   return false;
}

function alfaNumsMobileMiddleDash(event){
   event.target.value = event.target.value.replace(/[^\-\s\a-zA-Z\u00f1\u00d1|^\d]/g,'');
   return false;
}

function onlyAlfabets(event) {
	var returnFlag = false;

	if((((event.which>=65)&&(event.which<=90)) || ((event.which>=97)&&(event.which<=122))) || event.which == 209 || event.which == 241 || event.which == 13 || event.which == 8 || event.which == 0) returnFlag=true;
	if((((event.keycode>=65)&&(event.keycode<=90)) || ((event.keycode>=97)&&(event.keycode<=122))) || event.keycode == 209 || event.keycode == 241 || event.keycode == 13 || event.keycode == 8 || event.keycode == 0) returnFlag=true;
	
	return returnFlag;
}

function alfabetsMobile(e){
    e.target.value = e.target.value.replace(/[^\s|^\a-zA-Z\u00f1\u00d1]/g,'');
    return false;
}

function validarPatron(obj, tipo) {
	var res;
	
	switch(tipo){
		case 'E':
			res = /\w+([-+.']\w+)*@\w+([-.]\w+)*\.\w+([-.]\w+)*/.test(obj.value);
			break;
		case 'N':
			res = /\d+/.test(obj.value);
			break;
		case 'F':
			res = /^(\d*\.)?\d+$/.test(obj.value);
			break;
		case 'A':
			res = /\[A-Za-z]*/.test(obj.value);
			break;
		case 'R':
			res = /\[a-zA-Z|0-9]*/.test(obj.value);
			break;
	}
	
	if (!res) obj.value = '';
}


function ocultaMuestra(capa1, capa2) {
	var pag1 = 0;
	var pag2 = 0;
	
	if (capa1 != capa2) {
		document.getElementById(capa1).style.display = 'inline';
		document.getElementById(capa2).style.display = 'none';
		
		if (capa1.indexOf('pagd') > -1) {
			pag1 = capa1.replace('pagd','');
			pag2 = capa2.replace('pagd','');
			document.getElementById(pag1+'link'+pag1).className = "lt12pagGrisSel";
			document.getElementById(pag2+'link'+pag2).className = "lt12pagGris";
			
		} else {
			pag1 = capa1.replace('pag','');
			pag2 = capa2.replace('pag','');
			document.getElementById(pag1+'link'+pag1).className = "lt12pagGrisSel";
			document.getElementById(pag2+'link'+pag2).className = "lt12pagGris";
		}
		
		if(pag1 > 1 && pag2 > 1) {
			document.getElementById(pag1+'link1').className = "lt12pagGris";
		}
	}	
}

function ocultaMuestraPag(idCapa) {
	for (var i=1; i<=10; i++) {
		if (i == idCapa) document.getElementById('pag'+idCapa).style.display = 'inline'; 
		else document.getElementById('pag'+i).style.display = 'none';
	}
}

function ocultaMuestraPagD(idCapa,tpags) {
	for (var i=1; i<=tpags; i++) {
		if (i == idCapa) {
			document.getElementById('pagd'+idCapa).style.display = 'inline';
			document.getElementById(idCapa+'link'+idCapa).className = "lt12pagGrisSel";
		}
		else {
			document.getElementById('pagd'+i).style.display = 'none';
			document.getElementById(idCapa+'link'+i).className = "lt12pagGris";
		}
	}
}

function FunctionFiltro(sel, idinput) {
	var input, filter, table, tr, td, i, txtValue;
	input = document.getElementById(idinput);
	filter = input.value.toUpperCase();
	table = document.getElementById("genericTable");
	tr = table.getElementsByTagName("tr");
	for (i = 0; i < tr.length; i++) {
		td = tr[i].getElementsByTagName("td")[sel];
		if (td) {
			txtValue = td.textContent || td.innerText;
			if (txtValue.toUpperCase().indexOf(filter) > -1) {
				tr[i].style.display = "";
			} else {
				tr[i].style.display = "none";
			}
		}
	}
}

function filtroEspecifico(sel, idinput, tableid) {
	var input, filter, table, tr, td, i, txtValue;
	input = document.getElementById(tableid);
	filter = input.value.toUpperCase();
	table = document.getElementById(table);
	tr = table.getElementsByTagName("tr");
	for (i = 0; i < tr.length; i++) {
		td = tr[i].getElementsByTagName("td")[sel];
		if (td) {
			txtValue = td.textContent || td.innerText;
			if (txtValue.toUpperCase().indexOf(filter) > -1) {
				tr[i].style.display = "";
			} else {
				tr[i].style.display = "none";
			}
		}
	}
}

function functionFiltroSinEspecial(sel, idinput) {
	var input, filter, table, tr, td, i, txtValue;
	input = document.getElementById(idinput);
	filter = input.value;
	
	 // Expresión regular para permitir solo caracteres alfanuméricos y acentos
	 var validFilter = filter.match(/^[/^[a-zA-Z\u00E1\u00E9\u00ED\u00F3\u00FA\u00C1\u00C9\u00CD\u00D3\u00DA\u00FC\u00DC\u00F1\u00D1\s]*$/);
	 console.log('Filter value:', filter);
	 console.log('Valid Filter:', validFilter);
	if (validFilter) {

		filter = input.value.toUpperCase();
		table = document.getElementById("genericTable");
		tr = table.getElementsByTagName("tr");
		for (i = 0; i < tr.length; i++) {
			td = tr[i].getElementsByTagName("td")[sel];
			if (td) {
				txtValue = td.textContent || td.innerText;
				if (filter === "") {
					tr[i].style.display = "";
				}else if (txtValue.toUpperCase().indexOf(filter) > -1 && tr[i].style.display !== "none" ) {
						tr[i].style.display = "";
					} else {
						tr[i].style.display = "none";
					}
			}
		
		}
	}else {
	// Opcional: Puedes mostrar un mensaje de advertencia o limpiar el campo
	input.value = '';
	alert('Caracteres no permitidos. Solo se permiten caracteres alfanum\u00E9ricos y acentos.');
	}
}


function functionValidaSinEspecial(idinput) {
    var input, filter;
    input = document.getElementById(idinput);
    filter = input.value;

    // Expresión regular para permitir solo caracteres alfanuméricos y acentos
    var validFilter = filter.match(/^[a-zA-Z\u00E1\u00E9\u00ED\u00F3\u00FA\u00C1\u00C9\u00CD\u00D3\u00DA\u00FC\u00DC\u00F1\u00D1\s]*$/);

    if (validFilter) {
        // Solo validar el input, sin aplicar filtrado en la tabla HTML
        input.value = filter.toUpperCase(); // Convierte el valor a mayúsculas si es válido
    } else {
        // Opcional: Puedes mostrar un mensaje de advertencia o limpiar el campo
        input.value = '';
        alert('Caracteres no permitidos. Solo se permiten caracteres alfanuméricos y acentos.');
    }
}


function handleKeyPress(event) {
    // Permitir solo números y teclas especiales
    if (((event.which > 47 && event.which < 58) || 
         event.which === 13 || 
         event.which === 8 || 
         event.which === 0) && 
        !(event.ctrlKey || event.altKey || event.metaKey)) {
        // Si se presiona Enter (keyCode 13)
        if (event.which === 13) {
            // Ejecutar la función para aplicar filtros
            applyFilters();
            // Prevenir el comportamiento predeterminado del Enter (enviar formulario, etc.)
            event.preventDefault();
        }
        // Permitir la entrada
        return true;
    } else {
        // Prevenir la entrada de caracteres no permitidos
        event.preventDefault();
        return false;
    }
}


function regresar(){
	window.history.back();
}

function transformaB64toPDF(pdfB64, idFrame, applicationType){
	var pdfArray = convertDataURIToBinary(pdfB64);
	var binaryData = [];
	binaryData.push(pdfArray);
	var dataPdf = window.URL.createObjectURL(new Blob(binaryData, {type: applicationType}));
	document.getElementById(idFrame).setAttribute('src',dataPdf);
	


	setTimeout(function(){
	imprimirFrame(idFrame);
	}, 1000);
}

function imprimirGuia(){
	$(".loader").fadeIn();
	var i;
	var etiqueta="";
	var isUPS=false;
	var isBoce=false;
	var existe=false;
	try{
		if(document.guia.rdoEtiqueta.length>0){
		   	for (i=0;i<document.guia.rdoEtiqueta.length;i++){ 
		      	if (document.guia.rdoEtiqueta[i].checked) {
		      		etiqueta = document.guia.rdoEtiqueta[i].value;
		      		isUPS = document.guia.hdnUPS[i].value;
		      		isBoce = document.guia.hdnBoce[i].value;
		      		existe=true;
		         	break; 
		   		}
		   	}
		}else{
			if (document.guia.rdoEtiqueta.checked) {
	      		etiqueta = document.guia.rdoEtiqueta.value;
	      		isUPS = document.guia.hdnUPS.value;
	      		isBoce = document.guia.hdnBoce.value;
	      		existe=true;
	   		}
		}
	   	var applicationType = "application/pdf"; 
	   	if(isUPS=="true"){
	   		applicationType = "image/gif";
		}
	   	if(isBoce=="true"){   
	   		applicationType = "text/plain"
	   		//FOD2020
	   		//writeToSelectedPrinter(encodedString);    		
	   		transformaB64toPDF2(etiqueta, 'frmPrint',applicationType );
	   	}else {
	   		if(existe){
	   	   		transformaB64toPDF(etiqueta, 'frmPrint', applicationType);
	   		}
	   	}
	}catch(e){
		$(".loader").fadeOut("slow");
	}
   	$(".loader").fadeOut("slow");
}

function transformaB64toPDF2(base64Text, idFrame, applicationType) {
	 if (applicationType !== "text/plain") {
        console.error("Unsupported application type. Only 'text/plain' is supported.");
    }
    var utf8Text = convertBase64ToUtf8Text(base64Text);

    var iframe = document.getElementById(idFrame);
    var pdfDoc = iframe.contentWindow.document;
    pdfDoc.open();
	pdfDoc.write(`<pre style="width: 80%;word-wrap: break-word;white-space: pre-wrap;">${utf8Text}</pre>`);
    pdfDoc.close();

    setTimeout(function () {
        imprimirFrame(idFrame);
    }, 1000);
}

function convertBase64ToUtf8Text(base64) {
    var binaryString = atob(base64);

    var len = binaryString.length;
    var bytes = new Uint8Array(len);
    for (var i = 0; i < len; i++) {
        bytes[i] = binaryString.charCodeAt(i);
    }

    var textDecoder = new TextDecoder('utf-8');
    return textDecoder.decode(bytes);
}

function convertDataURIToBinary(base64) {
	var raw = window.atob(base64);
	var rawLength = raw.length;
	var array = new Uint8Array(new ArrayBuffer(rawLength));

	for(var i = 0; i < rawLength; i++) {
	array[i] = raw.charCodeAt(i);
	}
	return array;
	}

function imprimirFrame(idFrame){
	var PDF = document.getElementById(idFrame);
	PDF.focus();
	PDF.contentWindow.print();
}
	
function enviarInfo(fileName) {	

fileName = fileName + ".csv";

var csv = [];
   var rows = document.querySelectorAll("table tr");
   for (var i = 0; i < rows.length; i++) {
       var row = [], cols = rows[i].querySelectorAll("td, th");
       for (var j = 0; j < cols.length; j++)  {
       	row.push(cols[j].innerText);
       } 
       csv.push(row); 
   }
   
   // Download CSV file
   descargarCSV(csv.join('\n'), fileName);
}

function descargarCSV(csv, fileName) {
   var csvFile;
   var downloadLink;

   // CSV file
   csvFile = new Blob([csv], {type: "text/csv"});

   // Download link
   downloadLink = document.createElement("a");

   // File name
   downloadLink.download = fileName;

   // Create a link to the file
   downloadLink.href = window.URL.createObjectURL(csvFile);

   // Hide download link
   downloadLink.style.display = "none";

   // Add the link to DOM
   document.body.appendChild(downloadLink);

   // Click download link
   downloadLink.click();
}

function ocultaMuestra(id){
	var isDesplegado = document.getElementById(id).style.display;
	if(isDesplegado == "none"){
		document.getElementById(id).style.display = "block";
	}else{
		document.getElementById(id).style.display = "none";
	}
}

function showLoader(){
	$(".loader").fadeIn();
	return true;
}

function hideLoader(){
    $(".loader").fadeOut("slow");
    return true;
}
