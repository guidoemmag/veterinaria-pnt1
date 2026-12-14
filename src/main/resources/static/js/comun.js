// Funciones que usan todas las páginas.

// Muestra un mensaje arriba de la página: en rojo si es error, en verde si salió bien.
function mostrarMensaje(texto, esError) {
    const mensaje = document.getElementById('mensaje');
    mensaje.textContent = texto;
    if (esError) {
        mensaje.className = 'mensaje-error';
    } else {
        mensaje.className = 'mensaje-ok';
    }
}

// Manda datos al backend (POST, PUT, PATCH o DELETE).
// Si el backend responde con error (400, 401...), muestra el mensaje que mandó.
// Si salió bien, muestra el mensaje y ejecuta la función "despues".
function enviar(url, metodo, datos, despues) {
    fetch(url, {
        method: metodo,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(datos)
    })
        .then(response => response.text().then(texto => {
            if (!response.ok) {
                mostrarMensaje(texto, true);
            } else {
                mostrarMensaje(texto, false);
                despues();
            }
        }))
        .catch(error => mostrarMensaje('No se pudo conectar con el servidor', true));
}

// "2026-12-03T10:00:00" -> "03/12/2026"
function formatearFecha(texto) {
    if (!texto) {
        return '';
    }
    const partes = texto.substring(0, 10).split('-');
    return partes[2] + '/' + partes[1] + '/' + partes[0];
}

// "2026-12-03T10:00:00" -> "10:00"
function formatearHora(texto) {
    return texto.substring(11, 16);
}

// La fecha de hoy en formato "2026-12-02" (el que usan los input type="date").
function hoy() {
    const fecha = new Date();
    const mes = String(fecha.getMonth() + 1).padStart(2, '0');
    const dia = String(fecha.getDate()).padStart(2, '0');
    return fecha.getFullYear() + '-' + mes + '-' + dia;
}

// ================= Sesión y roles =================
// Al loguearse, el backend devuelve el rol y se guarda en sessionStorage:
// es como una variable que no se pierde al pasar de una página a otra (se borra al cerrar la pestaña).
// Roles: ADMIN (todo), RECEPCION (turnos, mascotas, dueños) y VETERINARIO (atender y estudios).

// El rol del usuario logueado, o null si nadie inició sesión.
function rolActual() {
    return sessionStorage.getItem('rol');
}

// ¿El rol del usuario está en esta lista?  Ej: puede(['ADMIN', 'RECEPCION'])
function puede(roles) {
    return roles.includes(rolActual());
}

// Cada pantalla lo llama al principio con los roles que pueden entrar.
// Sin sesión -> al login. Con un rol que no puede -> al inicio. Si puede, arma el menú.
function protegerPagina(roles) {
    if (rolActual() === null) {
        window.location.href = 'login.html';
    } else if (!puede(roles)) {
        window.location.href = 'home.html';
    } else {
        armarMenu();
    }
}

// Dibuja el menú sólo con las opciones que puede ver el rol, más el rol y "Salir".
function armarMenu() {
    let html = '<a href="home.html">🏠 Inicio</a>' +
               '<a href="turnos.html">📅 Turnos</a>' +
               '<a href="mascotas.html">🐾 Mascotas</a>' +
               '<a href="estudios.html">🧪 Estudios</a>';
    if (puede(['ADMIN', 'RECEPCION'])) {
        html += '<a href="duenos.html">👤 Dueños</a>';
    }
    if (puede(['ADMIN'])) {
        html += '<a href="veterinarios.html">🩺 Veterinarios</a>';
    }
    html += '<span class="usuario">' + rolActual() +
            ' <a href="#" onclick="salir()" title="Salir">🚪</a></span>';
    document.getElementById('menu').innerHTML = html;
}

function salir() {
    sessionStorage.removeItem('rol');
    window.location.href = 'index.html';
}

// Esconde un elemento (por ejemplo el botón "+ Nuevo") si el rol no lo puede usar.
function ocultarSiNoPuede(idElemento, roles) {
    if (!puede(roles)) {
        document.getElementById(idElemento).style.display = 'none';
    }
}

// ================= Íconos =================

// Botón con ícono en vez de texto. El "title" es el cartelito que aparece al pasar el mouse.
function botonIcono(icono, titulo, accion, clase) {
    return '<button class="boton-icono ' + (clase || '') + '" title="' + titulo + '" onclick="' + accion + '">' +
           icono + '</button>';
}

function iconoEstudio(tipo) {
    if (tipo === 'SANGRE') return '🩸';
    if (tipo === 'ORINA') return '🧪';
    if (tipo === 'RADIOGRAFIA') return '🦴';
    return '📡'; // ECOGRAFIA
}

function iconoEspecie(especie) {
    if (especie === 'PERRO') return '🐶';
    if (especie === 'GATO') return '🐱';
    if (especie === 'AVE') return '🐦';
    if (especie === 'CONEJO') return '🐰';
    return '🐾';
}

// Estado con color: verde si está terminado, amarillo si está pendiente, rojo si se canceló.
function etiquetaEstado(estado) {
    let clase = 'estado-pendiente';
    if (estado === 'ATENDIDO' || estado === 'CON_RESULTADO') {
        clase = 'estado-ok';
    } else if (estado === 'CANCELADO') {
        clase = 'estado-cancelado';
    }
    return '<span class="estado ' + clase + '">' + estado.replace('_', ' ') + '</span>';
}
