//
var polylines = [];
var coorGeo = [];
var coorRut = [];
var rutaGeo = new Array();
var rutaRut = new Array();

//Marcadores
var arrMar = strMarcadores.split(';');

//Geolocalizaciones
var arrGeo = strGeolocalizacion.split(';');
var latMediaGeo, lngMediaGeo, centroLatGeo, centroLngGeo, motoLatGeo, motoLngGeo;

for (var i=0; i < arrGeo.length-1; i++) {
	var arrSep = arrGeo[i].split(',');
	var latitud = arrSep[0];
	var longitud = arrSep[1];
	
	rutaGeo[i] = latitud + "," + longitud;
	var objGeo = {lat: parseFloat(latitud), lng: parseFloat(longitud)};
	coorGeo.push(objGeo);
	
	if(i == arrGeo.length-2 ){
		motoLatGeo = parseFloat(latitud);
		motoLngGeo = parseFloat(longitud);
	}
}

//Mejor Ruta
//console.log(strRutasPoli);
var arrRutas = strRutasPoli.split(',');
var media = parseInt(arrRutas.length / 2);
var bMed = false;
for (var k=0; k < arrRutas.length; k++) {
	
	//console.log(arrRutas[k]);
	var deco = google.maps.geometry.encoding.decodePath(arrRutas[k]);
	var sdeco = deco.toString();
	sdeco = sdeco.substring(1,sdeco.length-1);
	var arrRut = sdeco.split('),(');
	
	if(k == media){
		bMed = true;
	}
	
	for (var i=0; i < arrRut.length; i++) {
		var arrSep = arrRut[i].split(',');
		var latitud = arrSep[0];
		var longitud = arrSep[1];
		
		if(i == 0 && k==0){
			centroLatGeo = parseFloat(latitud);
			centroLngGeo = parseFloat(longitud);
		}
		
		if(bMed){
			latMediaGeo = parseFloat(latitud);
			lngMediaGeo = parseFloat(longitud);
		}
		
		rutaRut[i] = latitud + "," + longitud;
		var objRut = {lat: parseFloat(latitud), lng: parseFloat(longitud)};
		coorRut.push(objRut);
	}
}


function initMap() {
	if(strRutasPoli!=""){
		var map = new google.maps.Map(document.getElementById('map'), {
	    	zoom: 14,
		    center: {lat: latMediaGeo, lng: lngMediaGeo}
	    });
	
		new google.maps.Marker({
			position: {lat: centroLatGeo, lng: centroLngGeo},
			map:map,
			icon: {
				url: "/Web4PL/img/acuadros.png"
			},
			draggable: false,
			animation: google.maps.Animation.DROP
		});
		
		new google.maps.Marker({
			position: {lat: motoLatGeo, lng: motoLngGeo},
			map:map,
			icon: {
				url: "/Web4PL/img/motorcycling.png"
			},
			draggable: false,
			animation: google.maps.Animation.DROP
		});
		
		//Marcadores guias
		for (var i=0; i < arrMar.length; i++) {
			var arrSepM = arrMar[i].split(',');
			var guiaM = arrSepM[0];
			var ordenM = arrSepM[1];
			var isColorM = arrSepM[2];
			var latM = parseFloat(arrSepM[3]);
			var lngM = parseFloat(arrSepM[4]);
			var latMCasa = parseFloat(arrSepM[5]); 
			var lngMCasa = parseFloat(arrSepM[6]);
			var link = "/Web4PL/img/pin"+isColorM+".png";
			var link2 = "/Web4PL/img/casa"+".png";

			new google.maps.Marker({
				position: {lat: latM, lng: lngM},
				map:map,
				icon: {
					url: link
				},
				label: ordenM,
				title: guiaM,
				draggable: false,
				animation: google.maps.Animation.DROP
			},
						new google.maps.Marker({
				position: {lat: latMCasa, lng: lngMCasa},
				map:map,
				icon: {
					url: link2
				},
				label: ordenM,
				title: guiaM,
				draggable: false,
				animation: google.maps.Animation.DROP
			})
			);
		}
	    
	    var routePath = new google.maps.Polyline({
	    	path: coorRut,
			geodesic: true,
			strokeColor: '#F59AF5',
			strokeOpacity: 1.0,
			strokeWeight: 3
	    });
	    
	    var geocoorPath = new google.maps.Polyline({
	    	path: coorGeo,
			geodesic: true,
			strokeColor: '#906CEF',
			strokeOpacity: 1.0,
			strokeWeight: 3
	    });
	    
	    //console.log(coorRut);
	    routePath.setMap(map);
	    geocoorPath.setMap(map);
    	//runSnapToRoadMod(rutaGeo, map, urlRoads);
	}
}

function runSnapToRoadMod(pathValues, map, urlRoads) {
	console.log(pathValues);
	$.get(urlRoads, {
		interpolate: true,
		key: apiKey,
		path: pathValues.join('|')
	}, function(data) {
		processSnapToRoadResponse(data);
		drawSnappedPolyline(map);
	});
}

function processSnapToRoadResponse(data) {
	snappedCoordinates = [];
	placeIdArray = [];
	for (var i = 0; i < data.snappedPoints.length; i++) {
		var latlng = new google.maps.LatLng(
	        data.snappedPoints[i].location.latitude,
	        data.snappedPoints[i].location.longitude);
	    snappedCoordinates.push(latlng);
	    placeIdArray.push(data.snappedPoints[i].placeId);
	}
}

// Draws the snapped polyline (after processing snap-to-road response).
function drawSnappedPolyline(map) {
	var snappedPolyline = new google.maps.Polyline({
	    path: snappedCoordinates,
	    strokeColor: '#906CEF',
	    strokeWeight: 3,
	    strokeOpacity: 1,
	});
	
	snappedPolyline.setMap(map);
	polylines.push(snappedPolyline);
}

function acomodaOrden(id){
	var cont = 0;
	$('input').each(function(index, value) {
		if(this.id.includes("orden")){
			cont = parseInt(cont) + 1;
			//console.log(this.id);
			$('#'+this.id).val(cont);
		}
	});
}
