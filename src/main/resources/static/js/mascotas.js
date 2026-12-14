protegerPagina(['ADMIN', 'RECEPCION', 'VETERINARIO']);
// Alta, modificación y baja: admin y recepción. La historia clínica la ven todos.
ocultarSiNoPuede('botonNuevo', ['ADMIN', 'RECEPCION']);

let mascotas = [];
let duenos = [];

// Primero traigo los dueños (para mostrar el nombre y llenar el combo) y después las mascotas.
function cargarMascotas() {
    fetch('/api/duenos')
        .then(response => response.json())
        .then(datos => {
            duenos = datos;
            const combo = document.getElementById('duenoId');
            combo.innerHTML = '<option value="">Elegí...</option>';
            duenos.forEach(dueno => {
                combo.innerHTML += '<option value="' + dueno.id + '">' +
                    dueno.apellido + ', ' + dueno.nombre + '</option>';
            });
            return fetch('/api/mascotas');
        })
        .then(response => response.json())
        .then(datos => {
            mascotas = datos;
            const tabla = document.getElementById('tabla');
            tabla.innerHTML = '';
            mascotas.forEach(mascota => {
                const dueno = duenos.find(d => d.id === mascota.duenoId);
                let botones = botonIcono('📋', 'Historia clínica', 'verHistoria(' + mascota.id + ')', 'boton-gris');
                if (puede(['ADMIN', 'RECEPCION'])) {
                    botones += botonIcono('✏️', 'Editar', 'mostrarFormulario(' + mascota.id + ')') +
                               botonIcono('🗑️', 'Eliminar', 'eliminar(' + mascota.id + ')', 'boton-rojo');
                }
                tabla.innerHTML += '<tr>' +
                    '<td>' + mascota.nombre + '</td>' +
                    '<td>' + iconoEspecie(mascota.especie) + ' ' + mascota.especie + '</td>' +
                    '<td>' + (mascota.raza || '') + '</td>' +
                    '<td>' + formatearFecha(mascota.fechaNacimiento) + '</td>' +
                    '<td>' + dueno.apellido + ', ' + dueno.nombre + '</td>' +
                    '<td>' + botones + '</td>' +
                    '</tr>';
            });
        });
}

function mostrarFormulario(id) {
    if (id === null) {
        document.getElementById('tituloFormulario').textContent = 'Nueva mascota';
        document.getElementById('id').value = '';
        document.getElementById('nombre').value = '';
        document.getElementById('especie').value = '';
        document.getElementById('raza').value = '';
        document.getElementById('fechaNacimiento').value = '';
        document.getElementById('duenoId').value = '';
    } else {
        const mascota = mascotas.find(m => m.id === id);
        document.getElementById('tituloFormulario').textContent = 'Editar mascota';
        document.getElementById('id').value = mascota.id;
        document.getElementById('nombre').value = mascota.nombre;
        document.getElementById('especie').value = mascota.especie;
        document.getElementById('raza').value = mascota.raza || '';
        document.getElementById('fechaNacimiento').value = mascota.fechaNacimiento || '';
        document.getElementById('duenoId').value = mascota.duenoId;
    }
    document.getElementById('formulario').style.display = 'block';
}

function ocultarFormulario() {
    document.getElementById('formulario').style.display = 'none';
}

function guardar() {
    const mascota = {
        nombre: document.getElementById('nombre').value,
        especie: document.getElementById('especie').value,
        raza: document.getElementById('raza').value,
        fechaNacimiento: document.getElementById('fechaNacimiento').value || null,
        duenoId: document.getElementById('duenoId').value
    };

    if (mascota.nombre === '' || mascota.especie === '' || mascota.duenoId === '') {
        mostrarMensaje('Completá nombre, especie y dueño', true);
        return;
    }
    if (mascota.fechaNacimiento !== null && mascota.fechaNacimiento > hoy()) {
        mostrarMensaje('La fecha de nacimiento no puede ser futura', true);
        return;
    }
    mascota.duenoId = Number(mascota.duenoId);

    const id = document.getElementById('id').value;
    if (id === '') {
        enviar('/api/mascotas', 'POST', mascota, despuesDeGuardar);
    } else {
        mascota.id = Number(id);
        enviar('/api/mascotas', 'PUT', mascota, despuesDeGuardar);
    }
}

function despuesDeGuardar() {
    ocultarFormulario();
    cargarMascotas();
}

function eliminar(id) {
    if (confirm('¿Seguro que querés eliminar esta mascota?')) {
        enviar('/api/mascotas', 'DELETE', { id: id }, cargarMascotas);
    }
}

// Historia clínica: los turnos ATENDIDOS de la mascota, con su diagnóstico, y sus estudios.
function verHistoria(id) {
    const mascota = mascotas.find(m => m.id === id);
    document.getElementById('tituloHistoria').textContent = 'Historia clínica de ' + mascota.nombre;

    let veterinarios = [];
    fetch('/api/veterinarios')
        .then(response => response.json())
        .then(datos => {
            veterinarios = datos;
            return fetch('/api/turnos');
        })
        .then(response => response.json())
        .then(turnos => {
            const tabla = document.getElementById('tablaHistoria');
            tabla.innerHTML = '';
            turnos.forEach(turno => {
                if (turno.mascotaId === id && turno.estado === 'ATENDIDO') {
                    const veterinario = veterinarios.find(v => v.id === turno.veterinarioId);
                    tabla.innerHTML += '<tr>' +
                        '<td>' + formatearFecha(turno.fechaHora) + '</td>' +
                        '<td>' + veterinario.apellido + '</td>' +
                        '<td>' + turno.motivo + '</td>' +
                        '<td>' + turno.diagnostico + '</td>' +
                        '</tr>';
                }
            });
            if (tabla.innerHTML === '') {
                tabla.innerHTML = '<tr><td colspan="4">Todavía no tiene atenciones</td></tr>';
            }
            return fetch('/api/estudios');
        })
        .then(response => response.json())
        .then(estudios => {
            const tabla = document.getElementById('tablaEstudios');
            tabla.innerHTML = '';
            estudios.forEach(estudio => {
                if (estudio.mascotaId === id) {
                    tabla.innerHTML += '<tr>' +
                        '<td>' + formatearFecha(estudio.fechaSolicitud) + '</td>' +
                        '<td>' + estudio.tipo + '</td>' +
                        '<td>' + etiquetaEstado(estudio.estado) + '</td>' +
                        '<td>' + (estudio.resultado || '') + '</td>' +
                        '</tr>';
                }
            });
            if (tabla.innerHTML === '') {
                tabla.innerHTML = '<tr><td colspan="4">No tiene estudios</td></tr>';
            }
            document.getElementById('historia').style.display = 'block';
        });
}

cargarMascotas();
