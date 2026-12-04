const API = '/api';

let integrantes = [];
let eventos = [];
let transacciones = [];
let editandoId = null;
let editandoEventoId = null;
let editandoFinanzaId = null;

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
    toast: document.getElementById('toast'),

    buscadorEventos: document.getElementById('buscadorEventos'),
    cuerpoTablaEventos: document.getElementById('cuerpoTablaEventos'),
    kpiEventos: document.getElementById('kpiEventos'),
    kpiPartidos: document.getElementById('kpiPartidos'),
    kpiEntrenamientos: document.getElementById('kpiEntrenamientos'),
    kpiPuntos: document.getElementById('kpiPuntos'),
    modalEvento: document.getElementById('modalEvento'),
    modalDetalleEvento: document.getElementById('modalDetalleEvento'),
    tituloModalEvento: document.getElementById('tituloModalEvento'),
    botonGuardarEvento: document.getElementById('botonGuardarEvento'),
    formularioEvento: document.getElementById('formularioEvento'),
    tipoEvento: document.getElementById('tipoEvento'),
    idEvento: document.getElementById('idEvento'),
    ayudaIdEvento: document.getElementById('ayudaIdEvento'),
    fechaEvento: document.getElementById('fechaEvento'),
    horaEvento: document.getElementById('horaEvento'),
    lugarEvento: document.getElementById('lugarEvento'),
    estadoEvento: document.getElementById('estadoEvento'),
    descripcionEvento: document.getElementById('descripcionEvento'),
    rival: document.getElementById('rival'),
    competicion: document.getElementById('competicion'),
    golesFavor: document.getElementById('golesFavor'),
    golesContra: document.getElementById('golesContra'),
    esLocal: document.getElementById('esLocal'),
    tipoEntrenamiento: document.getElementById('tipoEntrenamiento'),
    duracionMinutos: document.getElementById('duracionMinutos'),
    intensidad: document.getElementById('intensidad'),
    camposPartido: document.getElementById('camposPartido'),
    camposEntrenamiento: document.getElementById('camposEntrenamiento'),
    detalleContenidoEvento: document.getElementById('detalleContenidoEvento'),

    buscadorFinanzas: document.getElementById('buscadorFinanzas'),
    cuerpoTablaFinanzas: document.getElementById('cuerpoTablaFinanzas'),
    kpiTransacciones: document.getElementById('kpiTransacciones'),
    kpiIngresos: document.getElementById('kpiIngresos'),
    kpiGastos: document.getElementById('kpiGastos'),
    kpiBalance: document.getElementById('kpiBalance'),
    modalFinanza: document.getElementById('modalFinanza'),
    modalDetalleFinanza: document.getElementById('modalDetalleFinanza'),
    tituloModalFinanza: document.getElementById('tituloModalFinanza'),
    botonGuardarFinanza: document.getElementById('botonGuardarFinanza'),
    formularioFinanza: document.getElementById('formularioFinanza'),
    tipoTransaccion: document.getElementById('tipoTransaccion'),
    idFinanza: document.getElementById('idFinanza'),
    ayudaIdFinanza: document.getElementById('ayudaIdFinanza'),
    fechaFinanza: document.getElementById('fechaFinanza'),
    montoFinanza: document.getElementById('montoFinanza'),
    categoriaFinanza: document.getElementById('categoriaFinanza'),
    descripcionFinanza: document.getElementById('descripcionFinanza'),
    fuenteIngreso: document.getElementById('fuenteIngreso'),
    metodoPagoIngreso: document.getElementById('metodoPagoIngreso'),
    proveedorGasto: document.getElementById('proveedorGasto'),
    esOperativoGasto: document.getElementById('esOperativoGasto'),
    camposIngreso: document.getElementById('camposIngreso'),
    camposGasto: document.getElementById('camposGasto'),
    detalleContenidoFinanza: document.getElementById('detalleContenidoFinanza')
};

document.addEventListener('DOMContentLoaded', async () => {
    document.addEventListener('click', (evento) => {
        const boton = evento.target.closest('[data-accion]');
        if (boton) {
            manejarAccion(boton);
        }
    });

    elementos.buscador.addEventListener('input', renderizarTabla);
    elementos.buscadorEventos.addEventListener('input', renderizarTablaEventos);
    elementos.buscadorFinanzas.addEventListener('input', renderizarTablaFinanzas);
    elementos.tipo.addEventListener('change', alternarCampos);
    elementos.tipoEvento.addEventListener('change', alternarCamposEvento);
    elementos.estadoEvento.addEventListener('change', alternarMarcadorPartido);
    elementos.tipoTransaccion.addEventListener('change', alternarCamposFinanza);
    elementos.formulario.addEventListener('submit', guardarFormulario);
    elementos.formularioEvento.addEventListener('submit', guardarEvento);
    elementos.formularioFinanza.addEventListener('submit', guardarFinanza);

    [elementos.modalFormulario, elementos.modalDetalle, elementos.modalEvento, elementos.modalDetalleEvento, elementos.modalFinanza, elementos.modalDetalleFinanza]
        .forEach((modal) => {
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
        await Promise.all([
            cargarResumen(), cargarIntegrantes(),
            cargarResumenDeportivo(), cargarEventos(),
            cargarResumenFinanzas(), cargarTransacciones()
        ]);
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

async function cargarResumenDeportivo() {
    const datos = await peticion(`${API}/gestion-deportiva`);
    elementos.kpiEventos.textContent = datos.totalEventos;
    elementos.kpiPartidos.textContent = datos.partidos;
    elementos.kpiEntrenamientos.textContent = datos.entrenamientos;
    elementos.kpiPuntos.textContent = datos.puntosCompetitivos;
}

async function cargarEventos() {
    eventos = await peticion(`${API}/eventos`);
    renderizarTablaEventos();
}

async function cargarResumenFinanzas() {
    const datos = await peticion(`${API}/finanzas`);
    elementos.kpiTransacciones.textContent = datos.totalTransacciones;
    elementos.kpiIngresos.textContent = formatoMoneda(datos.ingresos);
    elementos.kpiGastos.textContent = formatoMoneda(datos.gastos);
    elementos.kpiBalance.textContent = formatoMoneda(datos.balance);
}

async function cargarTransacciones() {
    transacciones = await peticion(`${API}/transacciones`);
    renderizarTablaFinanzas();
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

function renderizarTablaEventos() {
    const filtro = elementos.buscadorEventos.value.trim().toLowerCase();
    const visibles = eventos.filter((evento) => {
        const texto = [
            evento.id, evento.tipoEvento, evento.fecha, evento.lugar,
            evento.estado, evento.detalle, evento.rival, evento.competicion, evento.descripcion
        ].join(' ').toLowerCase();
        return texto.includes(filtro);
    });

    if (visibles.length === 0) {
        elementos.cuerpoTablaEventos.innerHTML =
            '<tr><td colspan="8" class="vacio">No hay eventos que coincidan con la búsqueda.</td></tr>';
        return;
    }

    elementos.cuerpoTablaEventos.innerHTML = visibles.map((evento) => {
        const esPartido = evento.tipoEvento === 'PARTIDO';
        const tipoTexto = esPartido ? 'Partido' : 'Entrenamiento';
        const claseTipo = esPartido ? 'partido' : 'entrenamiento';
        const claseEstado = (evento.estado || '').toLowerCase();
        const resultado = esPartido
            ? `${evento.resultado}${evento.estado === 'FINALIZADO' ? ` (${evento.golesFavor}-${evento.golesContra})` : ''}`
            : 'N/A';
        const id = escapar(evento.id);

        return `
            <tr>
                <td><strong>${id}</strong></td>
                <td class="nombre-celda">
                    <strong>${escapar(evento.descripcion)}</strong>
                    <small>${escapar(evento.lugar)}</small>
                </td>
                <td><span class="pill ${claseTipo}">${tipoTexto}</span></td>
                <td>${escapar(evento.fecha)} ${escapar(evento.hora)}</td>
                <td><span class="pill estado-${claseEstado}">${escapar(evento.estado)}</span></td>
                <td>${escapar(evento.detalle)}</td>
                <td class="monto ${evento.resultado === 'VICTORIA' ? 'total' : ''}">${escapar(resultado)}</td>
                <td>
                    <div class="acciones-tabla">
                        <button class="boton-chico" data-accion="ver-evento" data-id="${id}">Ver</button>
                        <button class="boton-chico" data-accion="editar-evento" data-id="${id}">Editar</button>
                        <button class="boton-chico eliminar" data-accion="eliminar-evento" data-id="${id}">Eliminar</button>
                    </div>
                </td>
            </tr>`;
    }).join('');
}

function renderizarTablaFinanzas() {
    const filtro = elementos.buscadorFinanzas.value.trim().toLowerCase();
    const visibles = transacciones.filter((t) => {
        const texto = [t.id, t.tipoTransaccion, t.fecha, t.categoria, t.descripcion, t.detalle].join(' ').toLowerCase();
        return texto.includes(filtro);
    });

    if (visibles.length === 0) {
        elementos.cuerpoTablaFinanzas.innerHTML =
            '<tr><td colspan="8" class="vacio">No hay transacciones que coincidan con la búsqueda.</td></tr>';
        return;
    }

    elementos.cuerpoTablaFinanzas.innerHTML = visibles.map((t) => {
        const esIngreso = t.tipoTransaccion === 'INGRESO';
        const tipoTexto = esIngreso ? 'Ingreso' : 'Gasto';
        const claseTipo = esIngreso ? 'ingreso' : 'gasto';
        const id = escapar(t.id);
        const monto = formatoMoneda(t.monto);
        return `
            <tr>
                <td><strong>${id}</strong></td>
                <td class="nombre-celda">
                    <strong>${escapar(t.descripcion)}</strong>
                    <small>${escapar(t.detalle)}</small>
                </td>
                <td><span class="pill ${claseTipo}">${tipoTexto}</span></td>
                <td>${escapar(t.fecha)}</td>
                <td>${escapar(t.categoria)}</td>
                <td class="monto ${esIngreso ? 'total' : ''}">${esIngreso ? '+' : '-'}${monto}</td>
                <td>${escapar(t.detalle)}</td>
                <td>
                    <div class="acciones-tabla">
                        <button class="boton-chico" data-accion="ver-finanza" data-id="${id}">Ver</button>
                        <button class="boton-chico" data-accion="editar-finanza" data-id="${id}">Editar</button>
                        <button class="boton-chico eliminar" data-accion="eliminar-finanza" data-id="${id}">Eliminar</button>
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
        case 'nuevo-partido':
            abrirFormularioEvento('PARTIDO');
            break;
        case 'nuevo-entrenamiento':
            abrirFormularioEvento('ENTRENAMIENTO');
            break;
        case 'cerrar-modal-formulario':
            elementos.modalFormulario.hidden = true;
            break;
        case 'cerrar-modal-detalle':
            elementos.modalDetalle.hidden = true;
            break;
        case 'cerrar-modal-evento':
            elementos.modalEvento.hidden = true;
            break;
        case 'cerrar-modal-detalle-evento':
            elementos.modalDetalleEvento.hidden = true;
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
        case 'ver-evento':
            await verDetalleEvento(id);
            break;
        case 'editar-evento': {
            const evento = eventos.find((item) => item.id === id);
            if (evento) {
                abrirFormularioEvento(evento.tipoEvento, evento);
            }
            break;
        }
        case 'eliminar-evento':
            await eliminarEvento(id);
            break;
        case 'nuevo-ingreso':
            abrirFormularioFinanza('INGRESO');
            break;
        case 'nuevo-gasto':
            abrirFormularioFinanza('GASTO');
            break;
        case 'cerrar-modal-finanza':
            elementos.modalFinanza.hidden = true;
            break;
        case 'cerrar-modal-detalle-finanza':
            elementos.modalDetalleFinanza.hidden = true;
            break;
        case 'ver-finanza':
            await verDetalleFinanza(id);
            break;
        case 'editar-finanza': {
            const t = transacciones.find((item) => item.id === id);
            if (t) abrirFormularioFinanza(t.tipoTransaccion, t);
            break;
        }
        case 'eliminar-finanza':
            await eliminarFinanza(id);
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

function abrirFormularioEvento(tipoEvento, evento) {
    elementos.formularioEvento.reset();
    editandoEventoId = evento ? evento.id : null;

    elementos.tituloModalEvento.textContent = evento
        ? `Editar evento ${evento.id}`
        : (tipoEvento === 'PARTIDO' ? 'Registrar nuevo partido' : 'Registrar nuevo entrenamiento');
    elementos.botonGuardarEvento.textContent = evento ? 'Actualizar' : 'Guardar';

    elementos.tipoEvento.value = tipoEvento;
    elementos.idEvento.disabled = Boolean(evento);
    elementos.ayudaIdEvento.hidden = !evento;
    elementos.estadoEvento.value = 'PROGRAMADO';
    elementos.golesFavor.value = 0;
    elementos.golesContra.value = 0;
    elementos.duracionMinutos.value = 60;
    elementos.intensidad.value = 'MEDIA';

    if (evento) {
        elementos.idEvento.value = evento.id;
        elementos.fechaEvento.value = evento.fecha;
        elementos.horaEvento.value = evento.hora;
        elementos.lugarEvento.value = evento.lugar;
        elementos.estadoEvento.value = evento.estado;
        elementos.descripcionEvento.value = evento.descripcion;

        if (evento.tipoEvento === 'PARTIDO') {
            elementos.rival.value = evento.rival || '';
            elementos.competicion.value = evento.competicion || '';
            elementos.golesFavor.value = evento.golesFavor ?? 0;
            elementos.golesContra.value = evento.golesContra ?? 0;
            elementos.esLocal.checked = Boolean(evento.esLocal);
        } else {
            elementos.tipoEntrenamiento.value = evento.tipoEntrenamiento || '';
            elementos.duracionMinutos.value = evento.duracionMinutos ?? 60;
            elementos.intensidad.value = evento.intensidad || 'MEDIA';
        }
    }

    alternarCamposEvento();
    alternarMarcadorPartido();
    elementos.modalEvento.hidden = false;
    elementos.fechaEvento.focus();
}

function alternarCamposEvento() {
    const esPartido = elementos.tipoEvento.value === 'PARTIDO';
    elementos.camposPartido.hidden = !esPartido;
    elementos.camposEntrenamiento.hidden = esPartido;

    elementos.rival.required = esPartido;
    elementos.competicion.required = esPartido;
    elementos.tipoEntrenamiento.required = !esPartido;
    elementos.duracionMinutos.required = !esPartido;
    alternarMarcadorPartido();
}

function alternarMarcadorPartido() {
    const esPartido = elementos.tipoEvento.value === 'PARTIDO';
    const finalizado = elementos.estadoEvento.value === 'FINALIZADO';
    const habilitarMarcador = esPartido && finalizado;
    elementos.golesFavor.disabled = !habilitarMarcador;
    elementos.golesContra.disabled = !habilitarMarcador;
    if (!habilitarMarcador) {
        elementos.golesFavor.value = 0;
        elementos.golesContra.value = 0;
    }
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

async function guardarEvento(evento) {
    evento.preventDefault();

    const datos = new URLSearchParams();
    datos.set('tipoEvento', elementos.tipoEvento.value);
    datos.set('fecha', elementos.fechaEvento.value);
    datos.set('hora', elementos.horaEvento.value);
    datos.set('lugar', elementos.lugarEvento.value.trim());
    datos.set('estado', elementos.estadoEvento.value);
    datos.set('descripcion', elementos.descripcionEvento.value.trim());

    if (!editandoEventoId) {
        datos.set('id', elementos.idEvento.value.trim());
    }

    if (elementos.tipoEvento.value === 'PARTIDO') {
        datos.set('rival', elementos.rival.value.trim());
        datos.set('competicion', elementos.competicion.value.trim());
        datos.set('esLocal', String(elementos.esLocal.checked));
        datos.set('golesFavor', elementos.golesFavor.value || '0');
        datos.set('golesContra', elementos.golesContra.value || '0');
    } else {
        datos.set('tipoEntrenamiento', elementos.tipoEntrenamiento.value.trim());
        datos.set('duracionMinutos', elementos.duracionMinutos.value);
        datos.set('intensidad', elementos.intensidad.value);
    }

    const url = editandoEventoId
        ? `${API}/eventos/${encodeURIComponent(editandoEventoId)}`
        : (elementos.tipoEvento.value === 'PARTIDO'
            ? `${API}/eventos/partido`
            : `${API}/eventos/entrenamiento`);

    try {
        await peticion(url, {
            method: editandoEventoId ? 'PUT' : 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
            body: datos.toString()
        });

        elementos.modalEvento.hidden = true;
        await recargarTodo();
        mostrarToast(editandoEventoId
            ? 'Evento deportivo actualizado correctamente.'
            : 'Evento deportivo registrado correctamente.');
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

async function verDetalleEvento(id) {
    try {
        const evento = await peticion(`${API}/eventos/${encodeURIComponent(id)}`);
        const filas = [
            ['ID', evento.id],
            ['Tipo', evento.tipoEvento === 'PARTIDO' ? 'Partido' : 'Entrenamiento'],
            ['Fecha', `${evento.fecha} ${evento.hora}`],
            ['Lugar', evento.lugar],
            ['Estado', evento.estado],
            ['Descripción', evento.descripcion],
            ['Detalle', evento.detalle]
        ];

        if (evento.tipoEvento === 'PARTIDO') {
            filas.push(['Resultado', evento.resultado]);
            filas.push(['Marcador', `${evento.golesFavor} - ${evento.golesContra}`]);
            filas.push(['Puntos obtenidos', String(evento.puntos)]);
        } else {
            filas.push(['Tipo entrenamiento', evento.tipoEntrenamiento]);
            filas.push(['Duración', `${evento.duracionMinutos} minutos`]);
            filas.push(['Intensidad', evento.intensidad]);
        }

        elementos.detalleContenidoEvento.innerHTML = filas.map(([etiqueta, valor]) => `
            <div class="detalle-fila">
                <span>${escapar(etiqueta)}</span>
                <strong>${escapar(valor)}</strong>
            </div>
        `).join('');

        elementos.modalDetalleEvento.hidden = false;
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

async function eliminarEvento(id) {
    if (!window.confirm(`¿Eliminar el evento ${id}? Esta acción no se puede deshacer.`)) {
        return;
    }

    try {
        await peticion(`${API}/eventos/${encodeURIComponent(id)}`, {method: 'DELETE'});
        await recargarTodo();
        mostrarToast(`Evento ${id} eliminado correctamente.`);
    } catch (error) {
        mostrarToast(error.message, true);
    }
}

function abrirFormularioFinanza(tipo, transaccion) {
    elementos.formularioFinanza.reset();
    editandoFinanzaId = transaccion ? transaccion.id : null;
    elementos.tituloModalFinanza.textContent = transaccion
        ? `Editar transacción ${transaccion.id}`
        : (tipo === 'INGRESO' ? 'Registrar nuevo ingreso' : 'Registrar nuevo gasto');
    elementos.botonGuardarFinanza.textContent = transaccion ? 'Actualizar' : 'Guardar';
    elementos.tipoTransaccion.value = tipo;
    elementos.idFinanza.disabled = Boolean(transaccion);
    elementos.ayudaIdFinanza.hidden = !transaccion;
    elementos.esOperativoGasto.checked = true;

    if (transaccion) {
        elementos.idFinanza.value = transaccion.id;
        elementos.fechaFinanza.value = transaccion.fecha;
        elementos.montoFinanza.value = transaccion.monto;
        elementos.categoriaFinanza.value = transaccion.categoria;
        elementos.descripcionFinanza.value = transaccion.descripcion;
        if (transaccion.tipoTransaccion === 'INGRESO') {
            elementos.fuenteIngreso.value = transaccion.fuente || '';
            elementos.metodoPagoIngreso.value = transaccion.metodoPago || '';
        } else {
            elementos.proveedorGasto.value = transaccion.proveedor || '';
            elementos.esOperativoGasto.checked = Boolean(transaccion.esOperativo);
        }
    }

    alternarCamposFinanza();
    elementos.modalFinanza.hidden = false;
    elementos.fechaFinanza.focus();
}

function alternarCamposFinanza() {
    const esIngreso = elementos.tipoTransaccion.value === 'INGRESO';
    elementos.camposIngreso.hidden = !esIngreso;
    elementos.camposGasto.hidden = esIngreso;
    elementos.fuenteIngreso.required = esIngreso;
    elementos.metodoPagoIngreso.required = esIngreso;
    elementos.proveedorGasto.required = !esIngreso;
}

async function guardarFinanza(evento) {
    evento.preventDefault();
    const datos = new URLSearchParams();
    datos.set('tipoTransaccion', elementos.tipoTransaccion.value);
    datos.set('fecha', elementos.fechaFinanza.value);
    datos.set('monto', elementos.montoFinanza.value);
    datos.set('categoria', elementos.categoriaFinanza.value.trim());
    datos.set('descripcion', elementos.descripcionFinanza.value.trim());
    if (!editandoFinanzaId) datos.set('id', elementos.idFinanza.value.trim());

    if (elementos.tipoTransaccion.value === 'INGRESO') {
        datos.set('fuente', elementos.fuenteIngreso.value.trim());
        datos.set('metodoPago', elementos.metodoPagoIngreso.value.trim());
    } else {
        datos.set('proveedor', elementos.proveedorGasto.value.trim());
        datos.set('esOperativo', String(elementos.esOperativoGasto.checked));
    }

    const url = editandoFinanzaId
        ? `${API}/transacciones/${encodeURIComponent(editandoFinanzaId)}`
        : (elementos.tipoTransaccion.value === 'INGRESO'
            ? `${API}/transacciones/ingreso`
            : `${API}/transacciones/gasto`);

    try {
        await peticion(url, {
            method: editandoFinanzaId ? 'PUT' : 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
            body: datos.toString()
        });
        elementos.modalFinanza.hidden = true;
        await recargarTodo();
        mostrarToast(editandoFinanzaId ? 'Transacción actualizada correctamente.' : 'Transacción registrada correctamente.');
    } catch (error) {
        mostrarToast(error.message, true);
    }
}

async function verDetalleFinanza(id) {
    try {
        const t = await peticion(`${API}/transacciones/${encodeURIComponent(id)}`);
        const filas = [
            ['ID', t.id],
            ['Tipo', t.tipoTransaccion === 'INGRESO' ? 'Ingreso' : 'Gasto'],
            ['Fecha', t.fecha],
            ['Categoría', t.categoria],
            ['Descripción', t.descripcion],
            ['Monto', formatoMoneda(t.monto)],
            ['Detalle', t.detalle],
            ['Impacto', formatoMoneda(t.impacto)]
        ];
        elementos.detalleContenidoFinanza.innerHTML = filas.map(([etiqueta, valor]) => `
            <div class="detalle-fila">
                <span>${escapar(etiqueta)}</span>
                <strong>${escapar(valor)}</strong>
            </div>
        `).join('');
        elementos.modalDetalleFinanza.hidden = false;
    } catch (error) {
        mostrarToast(error.message, true);
    }
}

async function eliminarFinanza(id) {
    if (!window.confirm(`¿Eliminar la transacción ${id}? Esta acción no se puede deshacer.`)) return;
    try {
        await peticion(`${API}/transacciones/${encodeURIComponent(id)}`, {method: 'DELETE'});
        await recargarTodo();
        mostrarToast(`Transacción ${id} eliminada correctamente.`);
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
