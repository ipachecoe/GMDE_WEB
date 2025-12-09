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