protegerPagina(['ADMIN']);

let veterinarios = [];

function cargarVeterinarios() {
    fetch('/api/veterinarios')
        .then(response => response.json())
        .then(datos => {
            veterinarios = datos;
            const tabla = document.getElementById('tabla');
            tabla.innerHTML = '';
            veterinarios.forEach(veterinario => {
                tabla.innerHTML += '<tr>' +
                    '<td>' + veterinario.apellido + '</td>' +
                    '<td>' + veterinario.nombre + '</td>' +
                    '<td>' + veterinario.matricula + '</td>' +
                    '<td>' + veterinario.especialidad + '</td>' +
                    '<td>' +
                    botonIcono('✏️', 'Editar', 'mostrarFormulario(' + veterinario.id + ')') +
                    botonIcono('🗑️', 'Eliminar', 'eliminar(' + veterinario.id + ')', 'boton-rojo') +
                    '</td>' +
                    '</tr>';
            });
        });
}

function mostrarFormulario(id) {
    const campos = ['nombre', 'apellido', 'matricula', 'especialidad'];
    if (id === null) {
        document.getElementById('tituloFormulario').textContent = 'Nuevo veterinario';
        document.getElementById('id').value = '';
        campos.forEach(campo => document.getElementById(campo).value = '');
    } else {
        const veterinario = veterinarios.find(v => v.id === id);
        document.getElementById('tituloFormulario').textContent = 'Editar veterinario';
        document.getElementById('id').value = veterinario.id;
        campos.forEach(campo => document.getElementById(campo).value = veterinario[campo]);
    }
    document.getElementById('formulario').style.display = 'block';
}

function ocultarFormulario() {
    document.getElementById('formulario').style.display = 'none';
}

function guardar() {
    const veterinario = {
        nombre: document.getElementById('nombre').value,
        apellido: document.getElementById('apellido').value,
        matricula: document.getElementById('matricula').value,
        especialidad: document.getElementById('especialidad').value
    };

    if (veterinario.nombre === '' || veterinario.apellido === '' ||
        veterinario.matricula === '' || veterinario.especialidad === '') {
        mostrarMensaje('Completá todos los campos', true);
        return;
    }

    const id = document.getElementById('id').value;
    if (id === '') {
        enviar('/api/veterinarios', 'POST', veterinario, despuesDeGuardar);
    } else {
        veterinario.id = Number(id);
        enviar('/api/veterinarios', 'PUT', veterinario, despuesDeGuardar);
    }
}

function despuesDeGuardar() {
    ocultarFormulario();
    cargarVeterinarios();
}

function eliminar(id) {
    if (confirm('¿Seguro que querés eliminar este veterinario?')) {
        enviar('/api/veterinarios', 'DELETE', { id: id }, cargarVeterinarios);
    }
}

cargarVeterinarios();
