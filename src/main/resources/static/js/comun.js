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
