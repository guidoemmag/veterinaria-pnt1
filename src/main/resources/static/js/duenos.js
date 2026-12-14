protegerPagina(['ADMIN', 'RECEPCION']);

let duenos = [];

function cargarDuenos() {
    fetch('/api/duenos')
        .then(response => response.json())
        .then(datos => {
            duenos = datos;
            const tabla = document.getElementById('tabla');
            tabla.innerHTML = '';
            duenos.forEach(dueno => {
                tabla.innerHTML += '<tr>' +
                    '<td>' + dueno.apellido + '</td>' +
                    '<td>' + dueno.nombre + '</td>' +
                    '<td>' + dueno.dni + '</td>' +
                    '<td>' + dueno.telefono + '</td>' +
                    '<td>' + (dueno.email || '') + '</td>' +
                    '<td>' +
                    botonIcono('✏️', 'Editar', 'mostrarFormulario(' + dueno.id + ')') +
                    botonIcono('🗑️', 'Eliminar', 'eliminar(' + dueno.id + ')', 'boton-rojo') +
                    '</td>' +
                    '</tr>';
            });
        });
}

// id null = alta; id con valor = modificación (cargo los datos en el formulario).
function mostrarFormulario(id) {
    const campos = ['nombre', 'apellido', 'dni', 'telefono', 'email'];
    if (id === null) {
        document.getElementById('tituloFormulario').textContent = 'Nuevo dueño';
        document.getElementById('id').value = '';
        campos.forEach(campo => document.getElementById(campo).value = '');
    } else {
        const dueno = duenos.find(d => d.id === id);
        document.getElementById('tituloFormulario').textContent = 'Editar dueño';
        document.getElementById('id').value = dueno.id;
        campos.forEach(campo => document.getElementById(campo).value = dueno[campo] || '');
    }
    document.getElementById('formulario').style.display = 'block';
}

function ocultarFormulario() {
    document.getElementById('formulario').style.display = 'none';
}

function guardar() {
    const dueno = {
        nombre: document.getElementById('nombre').value,
        apellido: document.getElementById('apellido').value,
        dni: document.getElementById('dni').value,
        telefono: document.getElementById('telefono').value,
        email: document.getElementById('email').value
    };

    // Validación del lado del cliente: no vamos al servidor con datos obligatorios vacíos.
    if (dueno.nombre === '' || dueno.apellido === '' || dueno.dni === '' || dueno.telefono === '') {
        mostrarMensaje('Completá nombre, apellido, DNI y teléfono', true);
        return;
    }

    // Sin id es un alta (POST); con id es una modificación (PUT).
    const id = document.getElementById('id').value;
    if (id === '') {
        enviar('/api/duenos', 'POST', dueno, despuesDeGuardar);
    } else {
        dueno.id = Number(id);
        enviar('/api/duenos', 'PUT', dueno, despuesDeGuardar);
    }
}

function despuesDeGuardar() {
    ocultarFormulario();
    cargarDuenos(); // vuelvo a pedir la lista para ver el cambio
}

function eliminar(id) {
    if (confirm('¿Seguro que querés eliminar este dueño?')) {
        enviar('/api/duenos', 'DELETE', { id: id }, cargarDuenos);
    }
}

cargarDuenos();
