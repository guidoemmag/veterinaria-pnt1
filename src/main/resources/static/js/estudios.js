protegerPagina(['ADMIN', 'RECEPCION', 'VETERINARIO']);
// Pedir estudios y cargar resultados: admin y veterinario. Recepción sólo los ve.
ocultarSiNoPuede('botonNuevo', ['ADMIN', 'VETERINARIO']);

let estudios = [];
let mascotas = [];
let veterinarios = [];

// Trae mascotas, veterinarios y estudios, y llena los combos del formulario.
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
            return fetch('/api/estudios');
        })
        .then(response => response.json())
        .then(datos => {
            estudios = datos;
            mostrarEstudios();
        });
}

function mostrarEstudios() {
    const tabla = document.getElementById('tabla');
    tabla.innerHTML = '';
    estudios.forEach(estudio => {
        const mascota = mascotas.find(m => m.id === estudio.mascotaId);
        const veterinario = veterinarios.find(v => v.id === estudio.veterinarioId);

        // Sólo a un estudio SOLICITADO se le puede cargar el resultado.
        let botones = '';
        if (estudio.estado === 'SOLICITADO' && puede(['ADMIN', 'VETERINARIO'])) {
            botones = botonIcono('📝', 'Cargar resultado', 'mostrarFormularioResultado(' + estudio.id + ')');
        }

        tabla.innerHTML += '<tr>' +
            '<td>' + formatearFecha(estudio.fechaSolicitud) + '</td>' +
            '<td>' + iconoEspecie(mascota.especie) + ' ' + mascota.nombre + '</td>' +
            '<td>' + iconoEstudio(estudio.tipo) + ' ' + estudio.tipo + '</td>' +
            '<td>' + veterinario.apellido + '</td>' +
            '<td>' + etiquetaEstado(estudio.estado) + '</td>' +
            '<td>' + (estudio.resultado || '') + '</td>' +
            '<td>' + botones + '</td>' +
            '</tr>';
    });
    if (tabla.innerHTML === '') {
        tabla.innerHTML = '<tr><td colspan="7">Todavía no hay estudios</td></tr>';
    }
}

function mostrarFormularioEstudio() {
    document.getElementById('mascotaId').value = '';
    document.getElementById('veterinarioId').value = '';
    document.getElementById('tipo').value = '';
    document.getElementById('formularioEstudio').style.display = 'block';
}

function pedirEstudio() {
    const mascotaId = document.getElementById('mascotaId').value;
    const veterinarioId = document.getElementById('veterinarioId').value;
    const tipo = document.getElementById('tipo').value;

    if (mascotaId === '' || veterinarioId === '' || tipo === '') {
        mostrarMensaje('Completá mascota, veterinario y tipo de estudio', true);
        return;
    }
    const estudio = {
        mascotaId: Number(mascotaId),
        veterinarioId: Number(veterinarioId),
        tipo: tipo
    };
    enviar('/api/estudios', 'POST', estudio, () => {
        document.getElementById('formularioEstudio').style.display = 'none';
        cargarDatos();
    });
}

function mostrarFormularioResultado(id) {
    const estudio = estudios.find(e => e.id === id);
    const mascota = mascotas.find(m => m.id === estudio.mascotaId);
    document.getElementById('tituloResultado').textContent = 'Resultado de ' + estudio.tipo + ' de ' + mascota.nombre;
    document.getElementById('estudioId').value = id;
    document.getElementById('resultado').value = '';
    document.getElementById('formularioResultado').style.display = 'block';
}

function cargarResultado() {
    const resultado = document.getElementById('resultado').value;
    if (resultado === '') {
        mostrarMensaje('El resultado es obligatorio', true);
        return;
    }
    const datos = {
        id: Number(document.getElementById('estudioId').value),
        resultado: resultado
    };
    enviar('/api/estudios/resultado', 'PATCH', datos, () => {
        document.getElementById('formularioResultado').style.display = 'none';
        cargarDatos();
    });
}

cargarDatos();
