protegerPagina(['ADMIN', 'RECEPCION', 'VETERINARIO']);
// Dar turno: admin y recepción. Atender: admin y veterinario.
ocultarSiNoPuede('botonNuevo', ['ADMIN', 'RECEPCION']);

let turnos = [];
let mascotas = [];
let veterinarios = [];

// Trae mascotas, veterinarios y turnos, y llena los combos del formulario.
function cargarDatos() {
    fetch('/api/mascotas')
        .then(response => response.json())
        .then(datos => {
            mascotas = datos;
            const combo = document.getElementById('mascotaId');
            combo.innerHTML = '<option value="">Elegí...</option>';
            mascotas.forEach(m => combo.innerHTML += '<option value="' + m.id + '">' + m.nombre + ' (' + m.especie + ')</option>');
            return fetch('/api/veterinarios');
        })
        .then(response => response.json())
        .then(datos => {
            veterinarios = datos;
            const combo = document.getElementById('veterinarioId');
            combo.innerHTML = '<option value="">Elegí...</option>';
            veterinarios.forEach(v => combo.innerHTML += '<option value="' + v.id + '">' + v.apellido + ', ' + v.nombre + '</option>');
            return fetch('/api/turnos');
        })
        .then(response => response.json())
        .then(datos => {
            turnos = datos;
            mostrarTurnos();
        });
}

// Muestra en la tabla sólo los turnos del día elegido.
function mostrarTurnos() {
    const dia = document.getElementById('filtroFecha').value;
    const tabla = document.getElementById('tabla');
    tabla.innerHTML = '';

    turnos.forEach(turno => {
        if (turno.fechaHora.substring(0, 10) === dia) {
            const mascota = mascotas.find(m => m.id === turno.mascotaId);
            const veterinario = veterinarios.find(v => v.id === turno.veterinarioId);

            // Sólo los turnos pendientes se pueden atender o cancelar, y cada botón según el rol.
            let botones = '';
            if (turno.estado === 'PENDIENTE') {
                if (puede(['ADMIN', 'VETERINARIO'])) {
                    botones += botonIcono('🩺', 'Atender', 'mostrarFormularioAtencion(' + turno.id + ')');
                }
                if (puede(['ADMIN', 'RECEPCION'])) {
                    botones += botonIcono('❌', 'Cancelar turno', 'cancelar(' + turno.id + ')', 'boton-rojo');
                }
            }

            tabla.innerHTML += '<tr>' +
                '<td>' + formatearHora(turno.fechaHora) + '</td>' +
                '<td>' + iconoEspecie(mascota.especie) + ' ' + mascota.nombre + '</td>' +
                '<td>' + veterinario.apellido + '</td>' +
                '<td>' + turno.motivo + '</td>' +
                '<td>' + etiquetaEstado(turno.estado) + '</td>' +
                '<td>' + botones + '</td>' +
                '</tr>';
        }
    });

    if (tabla.innerHTML === '') {
        tabla.innerHTML = '<tr><td colspan="6">No hay turnos ese día</td></tr>';
    }
}

function mostrarFormularioTurno() {
    document.getElementById('mascotaId').value = '';
    document.getElementById('veterinarioId').value = '';
    document.getElementById('fecha').value = '';
    document.getElementById('fecha').min = hoy(); // no deja elegir días pasados
    document.getElementById('motivo').value = '';

    // Horarios de 9:00 a 17:30, cada 30 minutos.
    const combo = document.getElementById('hora');
    combo.innerHTML = '<option value="">Elegí...</option>';
    for (let h = 9; h < 18; h++) {
        const hora = String(h).padStart(2, '0');
        combo.innerHTML += '<option value="' + hora + ':00">' + hora + ':00</option>';
        combo.innerHTML += '<option value="' + hora + ':30">' + hora + ':30</option>';
    }
    document.getElementById('formularioTurno').style.display = 'block';
}

function darTurno() {
    const mascotaId = document.getElementById('mascotaId').value;
    const veterinarioId = document.getElementById('veterinarioId').value;
    const fecha = document.getElementById('fecha').value;
    const hora = document.getElementById('hora').value;
    const motivo = document.getElementById('motivo').value;

    if (mascotaId === '' || veterinarioId === '' || fecha === '' || hora === '' || motivo === '') {
        mostrarMensaje('Completá todos los campos del turno', true);
        return;
    }

    const turno = {
        mascotaId: Number(mascotaId),
        veterinarioId: Number(veterinarioId),
        fechaHora: fecha + 'T' + hora + ':00',
        motivo: motivo
    };

    enviar('/api/turnos', 'POST', turno, () => {
        document.getElementById('formularioTurno').style.display = 'none';
        document.getElementById('filtroFecha').value = fecha; // muestro el día del turno nuevo
        cargarDatos();
    });
}

function mostrarFormularioAtencion(id) {
    const turno = turnos.find(t => t.id === id);
    const mascota = mascotas.find(m => m.id === turno.mascotaId);
    document.getElementById('tituloAtencion').textContent = 'Atender a ' + mascota.nombre;
    document.getElementById('turnoId').value = id;
    document.getElementById('diagnostico').value = '';
    document.getElementById('formularioAtencion').style.display = 'block';
}

function atender() {
    const diagnostico = document.getElementById('diagnostico').value;
    if (diagnostico === '') {
        mostrarMensaje('El diagnóstico es obligatorio', true);
        return;
    }
    const datos = {
        id: Number(document.getElementById('turnoId').value),
        diagnostico: diagnostico
    };
    enviar('/api/turnos/atender', 'PATCH', datos, () => {
        document.getElementById('formularioAtencion').style.display = 'none';
        cargarDatos();
    });
}

function cancelar(id) {
    if (confirm('¿Seguro que querés cancelar este turno?')) {
        enviar('/api/turnos/cancelar', 'PATCH', { id: id }, cargarDatos);
    }
}

document.getElementById('filtroFecha').value = hoy();
cargarDatos();
