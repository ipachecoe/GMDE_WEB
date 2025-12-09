
function showLiverpoolLoader() {
    document.getElementById("loader").classList.toggle('loader-show');
}

function hideLiverpoolLoader() {
    document.getElementById("loader").classList.remove('loader-show');
}

function castDecimal(wholesNumbers, decimalNumbers, strValue){
    let pattern = new RegExp('\\d{1,'+wholesNumbers+'}(\\.\\d{0,'+decimalNumbers+'})?', "g");
    let m = strValue.match(pattern);
    return m ? m[0] : '';
}

function castInteger(wholesNumbers, strValue){
    let pattern = new RegExp('\\d{1,'+wholesNumbers+'}', "g");
    let m = strValue.match(pattern);
    return m ? m[0] : '';
}

function allowDecimal(wholesNumbers, decimalNumbers, e) {
    
    let value = e.target.value;
    let decValue = castDecimal(wholesNumbers, decimalNumbers, value)
    if(!decValue){
        e.target.value = '';
        return false;
    }else{
        e.target.value = decValue
    }
    return true;
}

function allowInteger(wholesNumbers, e) {
    
    let value = e.target.value;
    let intValue = castInteger(wholesNumbers, value)
    if(!intValue){
        e.target.value = '';
        return false;
    }else{
        e.target.value = intValue
    }
    return true;
}

function capitalizeStr(str){
    return str.charAt(0).toUpperCase() + str.substring(1);
}