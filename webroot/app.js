const API = '/api';

let integrantes = [];
let editandoId = null;

const elementos = {
    estadoBackend: document.getElementById('estadoBackend'),
    puntoEstado: document.querySelector('.punto'),
    cuerpoTabla: document.getElementById('cuerpoTabla'),
    buscador: document.getElementById('buscador'),
    kpiIntegrantes: document.getElementById('kpiIntegrantes'),
    kJugadores: document.getElementById('kJugadores'),
    kpiTecnicos: document.getElementById('kpiTecnicos'),
    kpiNomina: document.getElementById('kpiNomina'),
    modalFormulario: document.getElementById('modalFormulario'),
    modalDetalle: document.getElementById('modalDetalle'),
    tituloModal: document.getElementById('tituloModal'),
    botonGuardar: document.getElementById('botonGuardar'),
    formulario: document.getElementById('formulario'),
    tipo: document.getElementById('tipo'),
    campoId: document.getElementById('campoId'),
    ayudaId: document.getElementById('ayudaId'),
    nombre: document.getElementById('nombre'),
    edad: document.getElementById('edad'),
    salarioBase: document.getElementById('salarioBase'),
    posicion: document.getElementById('posicion'),
    golesMarcados: document.getElementById('golesMarcados'),
    esTitular: document.getElementById('esTitular'),
    cargo: document.getElementById('cargo'),
    aniosExperiencia: document.getElementById('aniosExperiencia'),
    tieneLicenciaPro: document.getElementById('tieneLicenciaPro'),
    camposJugador: document.getElementById('camposJugador'),
    camposTecnico: document.getElementById('camposTecnico'),
    detalleContenido: document.getElementById('detalleContenido'),
    toast: document.getElementById('toast')
};

document.addEventListener('DOMContentLoaded', async () => {
    document.addEventListener('click', (evento) => {
        const boton = evento.target.closest('[data-accion]');
        if (boton) {
            manejarAccion(boton);
        }
    });

    elementos.buscador.addEventListener('input', renderizarTabla);
    elementos.tipo.addEventListener('change', alternarCampos);
    elementos.formulario.addEventListener('submit', guardarFormulario);

    [elementos.modalFormulario, elementos.modalDetalle].forEach((modal) => {
        modal.addEventListener('click', (evento) => {
            if (evento.target === modal) {
                modal.hidden = true;
            }
        });
    });

    await recargarTodo();
    await verificarBackend();
});

async function verificarBackend() {
    try {
        await peticion(`${API}/health`);
        elementos.estadoBackend.textContent = 'Backend conectado';
        elementos.puntoEstado.classList.add('conectado');
    } catch (error) {
        elementos.estadoBackend.textContent = 'Backend sin conexión';
        mostrarToast(error.message, true);
    }
}

async function recargarTodo() {
    try {
        await Promise.all([cargarResumen(), cargarIntegrantes()]);
    } catch (error) {
        mostrarToast(error.message, true);
    }
}

async function cargarResumen() {
    const datos = await peticion(`${API}/club`);
    elementos.kpiIntegrantes.textContent = datos.totalIntegrantes;
    elementos.kJugadores.textContent = datos.jugadores;
    elementos.kpiTecnicos.textContent = datos.cuerpoTecnico;
    elementos.kpiNomina.textContent = formatoMoneda(datos.nominaTotal);
}

async function cargarIntegrantes() {
    integrantes = await peticion(`${API}/integrantes`);
    renderizarTabla();
}

function renderizarTabla() {
    const filtro = elementos.buscador.value.trim().toLowerCase();
    const visibles = integrantes.filter((integrante) => {
        const texto = [integrante.id, integrante.nombre, integrante.detalle, integrante.tipo]
            .join(' ')
            .toLowerCase();
        return texto.includes(filtro);
    });

    if (visibles.length === 0) {
        elementos.cuerpoTabla.innerHTML =
            '<tr><td colspan="9" class="vacio">No hay integrantes que coincidan con la búsqueda.</td></tr>';
        return;
    }

    elementos.cuerpoTabla.innerHTML = visibles.map((integrante) => {
        const esJugador = integrante.tipo === 'JUGADOR';
        const tipoTexto = esJugador ? 'Jugador' : 'Cuerpo técnico';
        const claseTipo = esJugador ? 'jugador' : 'tecnico';
        const id = escapar(integrante.id);

        return `
            <tr>
                <td><strong>${id}</strong></td>
                <td class="nombre-celda">
                    <strong>${escapar(integrante.nombre)}</strong>
                    <small>${integrante.esTitular || integrante.tieneLicenciaPro ? 'Perfil especial' : 'Plantilla'}</small>
                </td>
                <td><span class="pill ${claseTipo}">${tipoTexto}</span></td>
                <td>${escapar(integrante.detalle)}</td>
                <td>${integrante.edad}</td>
                <td class="monto">${formatoMoneda(integrante.salarioBase)}</td>
                <td class="monto">${formatoMoneda(integrante.bono)}</td>
                <td class="monto total">${formatoMoneda(integrante.salarioTotal)}</td>
                <td>
                    <div class="acciones-tabla">
                        <button class="boton-chico" data-accion="ver" data-id="${id}">Ver</button>
                        <button class="boton-chico" data-accion="editar" data-id="${id}">Editar</button>
                        <button class="boton-chico eliminar" data-accion="eliminar" data-id="${id}">Eliminar</button>
                    </div>
                </td>
            </tr>`;
    }).join('');
}

async function manejarAccion(boton) {
    const accion = boton.dataset.accion;
    const id = boton.dataset.id;

    switch (accion) {
        case 'nuevo-jugador':
            abrirFormulario('JUGADOR');
            break;
        case 'nuevo-tecnico':
            abrirFormulario('CUERPO_TECNICO');
            break;
        case 'cerrar-modal-formulario':
            elementos.modalFormulario.hidden = true;
            break;
        case 'cerrar-modal-detalle':
            elementos.modalDetalle.hidden = true;
            break;
        case 'ver':
            await verDetalle(id);
            break;
        case 'editar': {
            const integrante = integrantes.find((item) => item.id === id);
            if (integrante) {
                abrirFormulario(integrante.tipo, integrante);
            }
            break;
        }
        case 'eliminar':
            await eliminarIntegrante(id);
            break;
        default:
            break;
    }
}

function abrirFormulario(tipo, integrante) {
    elementos.formulario.reset();
    editandoId = integrante ? integrante.id : null;

    elementos.tituloModal.textContent = integrante
        ? `Editar integrante ${integrante.id}`
        : (tipo === 'JUGADOR' ? 'Registrar nuevo jugador' : 'Registrar cuerpo técnico');
    elementos.botonGuardar.textContent = integrante ? 'Actualizar' : 'Guardar';

    elementos.tipo.value = tipo;
    elementos.campoId.disabled = Boolean(integrante);
    elementos.ayudaId.hidden = !integrante;

    if (integrante) {
        elementos.campoId.value = integrante.id;
        elementos.nombre.value = integrante.nombre;
        elementos.edad.value = integrante.edad;
        elementos.salarioBase.value = integrante.salarioBase;

        if (integrante.tipo === 'JUGADOR') {
            elementos.posicion.value = integrante.posicion;
            elementos.golesMarcados.value = integrante.golesMarcados;
            elementos.esTitular.checked = integrante.esTitular;
        } else {
            elementos.cargo.value = integrante.cargo;
            elementos.aniosExperiencia.value = integrante.aniosExperiencia;
            elementos.tieneLicenciaPro.checked = integrante.tieneLicenciaPro;
        }
    }

    alternarCampos();
    elementos.modalFormulario.hidden = false;
    elementos.nombre.focus();
}

function alternarCampos() {
    const esJugador = elementos.tipo.value === 'JUGADOR';
    elementos.camposJugador.hidden = !esJugador;
    elementos.camposTecnico.hidden = esJugador;

    elementos.posicion.required = esJugador;
    elementos.golesMarcados.required = esJugador;
    elementos.cargo.required = !esJugador;
    elementos.aniosExperiencia.required = !esJugador;
}

async function guardarFormulario(evento) {
    evento.preventDefault();

    const datos = new URLSearchParams();
    datos.set('tipo', elementos.tipo.value);
    datos.set('nombre', elementos.nombre.value.trim());
    datos.set('edad', elementos.edad.value);
    datos.set('salarioBase', elementos.salarioBase.value);

    if (!editandoId) {
        datos.set('id', elementos.campoId.value.trim());
    }

    if (elementos.tipo.value === 'JUGADOR') {
        datos.set('posicion', elementos.posicion.value.trim());
        datos.set('golesMarcados', elementos.golesMarcados.value);
        datos.set('esTitular', String(elementos.esTitular.checked));
    } else {
        datos.set('cargo', elementos.cargo.value.trim());
        datos.set('aniosExperiencia', elementos.aniosExperiencia.value);
        datos.set('tieneLicenciaPro', String(elementos.tieneLicenciaPro.checked));
    }

    const url = editandoId
        ? `${API}/integrantes/${encodeURIComponent(editandoId)}`
        : (elementos.tipo.value === 'JUGADOR'
            ? `${API}/integrantes/jugador`
            : `${API}/integrantes/cuerpo-tecnico`);

    try {
        await peticion(url, {
            method: editandoId ? 'PUT' : 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
            body: datos.toString()
        });

        elementos.modalFormulario.hidden = true;
        await recargarTodo();
        mostrarToast(editandoId
            ? 'Integrante actualizado correctamente.'
            : 'Integrante registrado correctamente.');
    } catch (error) {
        mostrarToast(error.message, true);
    }
}

async function verDetalle(id) {
    try {
        const integrante = await peticion(`${API}/integrantes/${encodeURIComponent(id)}`);
        const filas = [
            ['ID', integrante.id],
            ['Nombre', integrante.nombre],
            ['Tipo', integrante.tipo === 'JUGADOR' ? 'Jugador' : 'Cuerpo técnico'],
            ['Detalle', integrante.detalle],
            ['Edad', `${integrante.edad} años`],
            ['Salario base', formatoMoneda(integrante.salarioBase)],
            ['Bono / ajuste', formatoMoneda(integrante.bono)],
            ['Salario total', formatoMoneda(integrante.salarioTotal)]
        ];

        elementos.detalleContenido.innerHTML = filas.map(([etiqueta, valor]) => `
            <div class="detalle-fila">
                <span>${escapar(etiqueta)}</span>
                <strong>${escapar(valor)}</strong>
            </div>
        `).join('');

        elementos.modalDetalle.hidden = false;
    } catch (error) {
        mostrarToast(error.message, true);
    }
}

async function eliminarIntegrante(id) {
    if (!window.confirm(`¿Eliminar al integrante ${id}? Esta acción no se puede deshacer.`)) {
        return;
    }

    try {
        await peticion(`${API}/integrantes/${encodeURIComponent(id)}`, {method: 'DELETE'});
        await recargarTodo();
        mostrarToast(`Integrante ${id} eliminado correctamente.`);
    } catch (error) {
        mostrarToast(error.message, true);
    }
}

async function peticion(url, opciones) {
    const respuesta = await fetch(url, opciones);
    let datos;

    try {
        datos = await respuesta.json();
    } catch (error) {
        datos = {};
    }

    if (!respuesta.ok) {
        throw new Error(datos.mensaje || `Error ${respuesta.status} en la petición.`);
    }
    return datos;
}

function formatoMoneda(valor) {
    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 2
    }).format(Number(valor));
}

function escapar(valor) {
    return String(valor)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

let temporizadorToast;
function mostrarToast(mensaje, esError = false) {
    clearTimeout(temporizadorToast);
    elementos.toast.textContent = mensaje;
    elementos.toast.classList.toggle('error', esError);
    elementos.toast.classList.add('visible');
    temporizadorToast = setTimeout(() => {
        elementos.toast.classList.remove('visible');
    }, 3500);
}
