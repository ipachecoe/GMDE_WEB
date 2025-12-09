function obtenerIndCantidad() {
	document.getElementById('form_cantidad').action = 'indicador-initCantidades.action';
	document.getElementById('form_cantidad').submit();
}

function obtenerIndCostos() {
	document.getElementById('form_costos').action = 'indicador-initCostos.action';
	document.getElementById('form_costos').submit();
}

function obtenerIndEficiencia() {
	document.getElementById('form_eficiencia').action = 'indicador-initEficiencia.action';
	document.getElementById('form_eficiencia').submit();
}

function obtenerIndTiempo() {
	document.getElementById('form_tiempo').action = 'indicador-initTiempos.action';
	document.getElementById('form_tiempo').submit();
}

function atras() {
	document.getElementById('form_eficienciaGrafica').action = 'indicador-initEficiencia.action';
	document.getElementById('form_eficienciaGrafica').submit();
}

function getQueryVariable(variable) {
	   var query = window.location.search.substring(1);
	   var vars = query.split("&");
	   for (var i=0; i < vars.length; i++) {
	       var pair = vars[i].split("=");
	       if(pair[0] == variable) {
	    	   replaceAccent( pair[1] );
	       }
	   }
	   return false;
	}

function replaceAccent(tipo) {
	var rep;
	
	if(tipo.includes('%E1')) {
		rep = tipo.replace('%E1', '\u00e1');
	}
	if(tipo.includes('%E9')) {
		rep = tipo.replace('%E9', '\u00e9');
	}
	if(tipo.includes('%ED')) {
		rep = tipo.replace('%ED', '\u00ed');
	}
	if(tipo.includes('%F3')) {
		rep = tipo.replace('%F3', '\u00f3');
	}
	if(tipo.includes('%FA')) {
		rep = tipo.replace('%FA', '\u00fa');
	}
	if(tipo.includes('%F1')) {
		rep = tipo.replace('%F1', '\u00f1');
	}
	if(tipo.includes('%C1')) {
		rep = tipo.replace('%C1', '\u00c1');
	}
	if(tipo.includes('%C9')) {
		rep = tipo.replace('%C9', '\u00c9');
	}
	if(tipo.includes('%CD')) {
		rep = tipo.replace('%CD', '\u00cd');
	}
	if(tipo.includes('%D3')) {
		rep = tipo.replace('%D3', '\u00d3');
	}
	if(tipo.includes('%DA')) {
		rep = tipo.replace('%DA', '\u00da');
	}
	if(tipo.includes('%D1')) {
		rep = tipo.replace('%D1', '\u00d1');
	}
	document.getElementById('liTipo').innerText = rep;
	
}

function validateYear() {
	
	var date = new Date();
	var currentYear = date.getFullYear();
	var currentMonth = date.getMonth() + 1;
	var anioSelected = document.getElementById('anioID').value;
	
	if (currentYear == anioSelected) {
		for (var t = currentMonth + 1; t < 13; t++) {
			
			document.getElementById('th_' + t).style.display = "none";

			var elems = document.querySelectorAll("[id='td_"+ t + "']");
			var num = elems.length;
			for(var e = 0; e < num; e++) {
				elems[e].style.display='none';
			}
		}
	}
	
	var tdbody = document.getElementById('tdbody').childElementCount;
	if (tdbody < 1) {
		document.getElementById('secTabla').style.display = "none";
	}
}

function enviarInfo(fileName) {
	
	var anioSelected = document.getElementById("anioID").value;
	fileName = fileName + "-" + anioSelected + ".csv";
	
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