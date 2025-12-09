var optionsSelected = {};
function addSelectComponente(idSelect) {
    
    optionsSelected[idSelect] = [];
    
    const selectContainer = document.getElementById(idSelect);
    const inputHidden = selectContainer.querySelector('input[type="hidden"]');
    const selectHeader = selectContainer.querySelector('.select-header');
    const optionsContainer = selectContainer.querySelector('.options-container');
    const selectedLabel = selectContainer.querySelector('.selected-options-label');
    let isMultiselect = false;
    
    
    if(inputHidden.value){
        optionsSelected[idSelect] =inputHidden.value.split(",");
    }

    // Manejar el clic en el encabezado para mostrar/ocultar
    selectHeader.addEventListener('click', () => {
        const isHidden = optionsContainer.style.display === 'none' || optionsContainer.style.display === '';
        optionsContainer.style.display = isHidden ? 'block' : 'none';
    });
    
    const options= optionsContainer.querySelectorAll('.option');
    
    for(let option of options){
        
        let checkbox = option.querySelector('input[type="checkbox"]');
        let span = option.querySelector('span');
        isMultiselect = checkbox ? true : false;
        
        if(isMultiselect){
            checkbox.addEventListener('click', (e) =>{
                e.currentTarget.checked = !e.currentTarget.checked;
            });
            if(optionsSelected[idSelect].indexOf(checkbox.value) != -1){
                checkbox.checked = true;
            }
        }
        
        option.addEventListener("click", function(){
            
            if(checkbox){
                checkbox.checked = !checkbox.checked;
                
                if(checkbox.checked){
                    if(optionsSelected[idSelect].indexOf(checkbox.value) == -1){
                        optionsSelected[idSelect].push(checkbox.value);
                    }
                }else{
                    if(optionsSelected[idSelect].indexOf(checkbox.value) != -1){
                        optionsSelected[idSelect].splice(optionsSelected[idSelect].indexOf(checkbox.value), 1);
                    }   
                }
            }else{
                optionsSelected[idSelect] = [];
                optionsSelected[idSelect][0] = span.dataset.plid;
                optionsContainer.style.display = 'none';
            }
            
            if (optionsSelected[idSelect].length === 0) {
                if(!checkbox){
                    selectedLabel.textContent = 'Selecciona uno';
                }else{
                    selectedLabel.textContent = 'Selecciona opciones';
                }
            } else if (optionsSelected[idSelect].length === 1) {
                selectedLabel.textContent = optionsSelected[idSelect][0];
            } else {
                selectedLabel.textContent = `${optionsSelected[idSelect].length} opciones seleccionadas`;
            }
            
            if(optionsSelected[idSelect].length == 0){
                inputHidden.value = '';
            }else{
                inputHidden.value = optionsSelected[idSelect].join(',');
            }
            
            if(!checkbox){
                const event = new Event('input', {
                    bubbles: true, // Esto permite que el evento "suba" por el DOM
                    cancelable: true // Esto lo hace cancelable si es necesario
                });
                
                inputHidden.dispatchEvent(event);
            }
         });
    }
    
    if (optionsSelected[idSelect].length === 0) {
        selectedLabel.textContent = 'Selecciona';
    } else if (optionsSelected[idSelect].length === 1) {
        selectedLabel.textContent = optionsSelected[idSelect][0];
    } else {
        selectedLabel.textContent = `${optionsSelected[idSelect].length} opciones seleccionadas`;
    }

    // Cerrar el componente si se hace clic fuera de él
    document.addEventListener('click', (e) => {
        if (!selectContainer.contains(e.target)) {
            const isHidden = optionsContainer.style.display === 'none' || optionsContainer.style.display === '';
            if(!isHidden){
                optionsContainer.style.display = 'none';
                if(isMultiselect){
                    const event = new Event('input', {
                        bubbles: true, // Esto permite que el evento "suba" por el DOM
                        cancelable: true // Esto lo hace cancelable si es necesario
                    });
                    
                    inputHidden.dispatchEvent(event);
                }
            }
        }
    });
}