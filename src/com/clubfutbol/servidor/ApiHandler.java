package com.clubfutbol.servidor;

import com.clubfutbol.Competitivo;
import com.clubfutbol.CuerpoTecnico;
import com.clubfutbol.Entrenamiento;
import com.clubfutbol.EventoDeportivo;
import com.clubfutbol.Gasto;
import com.clubfutbol.Ingreso;
import com.clubfutbol.IntegranteClub;
import com.clubfutbol.Jugador;
import com.clubfutbol.Partido;
import com.clubfutbol.TransaccionFinanciera;
import com.clubfutbol.persistencia.ClubRepository;
import com.clubfutbol.persistencia.FinanzasRepository;
import com.clubfutbol.persistencia.GestionDeportivaRepository;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ApiHandler implements HttpHandler {

    private static final String NOMBRE_CLUB = "Atlético Deportivo FC";

    private final ClubRepository repositorio;
    private final GestionDeportivaRepository gestionRepository;
    private final FinanzasRepository finanzasRepository;

    public ApiHandler(ClubRepository repositorio, GestionDeportivaRepository gestionRepository,
                      FinanzasRepository finanzasRepository) {
        this.repositorio = repositorio;
        this.gestionRepository = gestionRepository;
        this.finanzasRepository = finanzasRepository;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        agregarCabecerasComunes(exchange);

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        String metodo = exchange.getRequestMethod().toUpperCase(Locale.ROOT);
        String ruta = exchange.getRequestURI().getPath();

        try {
            if ("/api/health".equals(ruta)) {
                responder(exchange, 200, "{\"ok\":true,\"servicio\":\"activo\"}");
                return;
            }

            if ("/api/club".equals(ruta) && "GET".equals(metodo)) {
                responder(exchange, 200, construirJsonClub());
                return;
            }

            if ("/api/nomina".equals(ruta) && "GET".equals(metodo)) {
                responder(exchange, 200,
                        "{\"nominaTotal\":" + numero(repositorio.calcularNominaTotal()) + "}");
                return;
            }

            if ("/api/integrantes".equals(ruta)) {
                if ("GET".equals(metodo)) {
                    responder(exchange, 200, construirJsonIntegrantes(repositorio.listarTodos()));
                } else {
                    responderErrorMetodo(exchange);
                }
                return;
            }

            if ("/api/integrantes/jugador".equals(ruta) && "POST".equals(metodo)) {
                Map<String, String> datos = leerFormulario(exchange);
                IntegranteClub jugador = construirJugador(datos, null);
                repositorio.guardar(jugador);
                responder(exchange, 201, mensajeExito("Jugador registrado correctamente."));
                return;
            }

            if ("/api/integrantes/cuerpo-tecnico".equals(ruta) && "POST".equals(metodo)) {
                Map<String, String> datos = leerFormulario(exchange);
                IntegranteClub tecnico = construirCuerpoTecnico(datos, null);
                repositorio.guardar(tecnico);
                responder(exchange, 201,
                        mensajeExito("Miembro del cuerpo técnico registrado correctamente."));
                return;
            }

            if (ruta.startsWith("/api/integrantes/")) {
                String id = decodificar(ruta.substring("/api/integrantes/".length()));

                if ("GET".equals(metodo)) {
                    IntegranteClub integrante = repositorio.buscarPorId(id);
                    if (integrante == null) {
                        responder(exchange, 404, mensajeError("No existe un integrante con ese ID."));
                    } else {
                        responder(exchange, 200, construirJsonIntegrante(integrante));
                    }
                    return;
                }

                if ("PUT".equals(metodo)) {
                    Map<String, String> datos = leerFormulario(exchange);
                    IntegranteClub existente = repositorio.buscarPorId(id);
                    if (existente == null) {
                        responder(exchange, 404, mensajeError("No existe un integrante con ese ID."));
                        return;
                    }
                    IntegranteClub actualizado = construirSegunTipo(datos, existente);
                    repositorio.actualizar(actualizado);
                    responder(exchange, 200, mensajeExito("Integrante actualizado correctamente."));
                    return;
                }

                if ("DELETE".equals(metodo)) {
                    if (!repositorio.existeId(id)) {
                        responder(exchange, 404, mensajeError("No existe un integrante con ese ID."));
                        return;
                    }
                    repositorio.eliminar(id);
                    responder(exchange, 200, mensajeExito("Integrante eliminado correctamente."));
                    return;
                }

                responderErrorMetodo(exchange);
                return;
            }

            if ("/api/gestion-deportiva".equals(ruta) && "GET".equals(metodo)) {
                responder(exchange, 200, construirJsonGestionDeportiva());
                return;
            }

            if ("/api/eventos".equals(ruta)) {
                if ("GET".equals(metodo)) {
                    responder(exchange, 200, construirJsonEventos(gestionRepository.listarTodos()));
                } else {
                    responderErrorMetodo(exchange);
                }
                return;
            }

            if ("/api/eventos/partido".equals(ruta) && "POST".equals(metodo)) {
                Map<String, String> datos = leerFormulario(exchange);
                EventoDeportivo partido = construirPartido(datos, null);
                gestionRepository.guardar(partido);
                responder(exchange, 201, mensajeExito("Partido registrado correctamente."));
                return;
            }

            if ("/api/eventos/entrenamiento".equals(ruta) && "POST".equals(metodo)) {
                Map<String, String> datos = leerFormulario(exchange);
                EventoDeportivo entrenamiento = construirEntrenamiento(datos, null);
                gestionRepository.guardar(entrenamiento);
                responder(exchange, 201, mensajeExito("Entrenamiento registrado correctamente."));
                return;
            }

            if (ruta.startsWith("/api/eventos/")) {
                String id = decodificar(ruta.substring("/api/eventos/".length()));

                if ("GET".equals(metodo)) {
                    EventoDeportivo evento = gestionRepository.buscarPorId(id);
                    if (evento == null) {
                        responder(exchange, 404, mensajeError("No existe un evento con ese ID."));
                    } else {
                        responder(exchange, 200, construirJsonEvento(evento));
                    }
                    return;
                }

                if ("PUT".equals(metodo)) {
                    Map<String, String> datos = leerFormulario(exchange);
                    EventoDeportivo existente = gestionRepository.buscarPorId(id);
                    if (existente == null) {
                        responder(exchange, 404, mensajeError("No existe un evento con ese ID."));
                        return;
                    }
                    EventoDeportivo actualizado = construirEventoSegunTipo(datos, existente);
                    gestionRepository.actualizar(actualizado);
                    responder(exchange, 200, mensajeExito("Evento deportivo actualizado correctamente."));
                    return;
                }

                if ("DELETE".equals(metodo)) {
                    if (!gestionRepository.existeId(id)) {
                        responder(exchange, 404, mensajeError("No existe un evento con ese ID."));
                        return;
                    }
                    gestionRepository.eliminar(id);
                    responder(exchange, 200, mensajeExito("Evento deportivo eliminado correctamente."));
                    return;
                }

                responderErrorMetodo(exchange);
                return;
            }

            if ("/api/finanzas".equals(ruta) && "GET".equals(metodo)) {
                responder(exchange, 200, construirJsonFinanzas());
                return;
            }

            if ("/api/transacciones".equals(ruta)) {
                if ("GET".equals(metodo)) {
                    responder(exchange, 200, construirJsonTransacciones(finanzasRepository.listarTodas()));
                } else {
                    responderErrorMetodo(exchange);
                }
                return;
            }

            if ("/api/transacciones/ingreso".equals(ruta) && "POST".equals(metodo)) {
                Map<String, String> datos = leerFormulario(exchange);
                TransaccionFinanciera ingreso = construirIngreso(datos, null);
                finanzasRepository.guardar(ingreso);
                responder(exchange, 201, mensajeExito("Ingreso registrado correctamente."));
                return;
            }

            if ("/api/transacciones/gasto".equals(ruta) && "POST".equals(metodo)) {
                Map<String, String> datos = leerFormulario(exchange);
                TransaccionFinanciera gasto = construirGasto(datos, null);
                finanzasRepository.guardar(gasto);
                responder(exchange, 201, mensajeExito("Gasto registrado correctamente."));
                return;
            }

            if (ruta.startsWith("/api/transacciones/")) {
                String id = decodificar(ruta.substring("/api/transacciones/".length()));

                if ("GET".equals(metodo)) {
                    TransaccionFinanciera t = finanzasRepository.buscarPorId(id);
                    if (t == null) {
                        responder(exchange, 404, mensajeError("No existe una transacción con ese ID."));
                    } else {
                        responder(exchange, 200, construirJsonTransaccion(t));
                    }
                    return;
                }

                if ("PUT".equals(metodo)) {
                    Map<String, String> datos = leerFormulario(exchange);
                    TransaccionFinanciera existente = finanzasRepository.buscarPorId(id);
                    if (existente == null) {
                        responder(exchange, 404, mensajeError("No existe una transacción con ese ID."));
                        return;
                    }
                    TransaccionFinanciera actualizada = construirTransaccionSegunTipo(datos, existente);
                    finanzasRepository.actualizar(actualizada);
                    responder(exchange, 200, mensajeExito("Transacción actualizada correctamente."));
                    return;
                }

                if ("DELETE".equals(metodo)) {
                    if (!finanzasRepository.existeId(id)) {
                        responder(exchange, 404, mensajeError("No existe una transacción con ese ID."));
                        return;
                    }
                    finanzasRepository.eliminar(id);
                    responder(exchange, 200, mensajeExito("Transacción eliminada correctamente."));
                    return;
                }

                responderErrorMetodo(exchange);
                return;
            }

            responder(exchange, 404, mensajeError("Ruta no encontrada."));
        } catch (IllegalArgumentException excepcion) {
            responder(exchange, 400, mensajeError(excepcion.getMessage()));
        } catch (Exception excepcion) {
            System.err.println("Error interno del servidor: " + excepcion.getMessage());
            excepcion.printStackTrace(System.err);
            responder(exchange, 500, mensajeError("Error interno del servidor."));
        }
    }

    private IntegranteClub construirSegunTipo(Map<String, String> datos,
                                              IntegranteClub existente) {
        String tipo = datos.get("tipo");
        if (tipo == null || tipo.trim().isEmpty()) {
            tipo = existente instanceof Jugador ? "JUGADOR" : "CUERPO_TECNICO";
        }
        if ("JUGADOR".equalsIgnoreCase(tipo)) {
            return construirJugador(datos, existente.getId());
        }
        if ("CUERPO_TECNICO".equalsIgnoreCase(tipo)) {
            return construirCuerpoTecnico(datos, existente.getId());
        }
        throw new IllegalArgumentException("Tipo de integrante no válido.");
    }

    private IntegranteClub construirJugador(Map<String, String> datos, String idExistente) {
        String id = idExistente != null ? idExistente : requerir(datos, "id");
        return new Jugador(
                id,
                requerir(datos, "nombre"),
                requerirEntero(datos, "edad", 16, 100),
                requerirDecimal(datos, "salarioBase", 0),
                requerir(datos, "posicion"),
                requerirEntero(datos, "golesMarcados", 0, 1000),
                requerirBooleano(datos, "esTitular")
        );
    }

    private IntegranteClub construirCuerpoTecnico(Map<String, String> datos, String idExistente) {
        String id = idExistente != null ? idExistente : requerir(datos, "id");
        return new CuerpoTecnico(
                id,
                requerir(datos, "nombre"),
                requerirEntero(datos, "edad", 16, 100),
                requerirDecimal(datos, "salarioBase", 0),
                requerir(datos, "cargo"),
                requerirEntero(datos, "aniosExperiencia", 0, 60),
                requerirBooleano(datos, "tieneLicenciaPro")
        );
    }

    private String construirJsonClub() {
        List<IntegranteClub> integrantes = repositorio.listarTodos();
        return "{"
                + "\"nombre\":" + comillas(NOMBRE_CLUB) + ","
                + "\"totalIntegrantes\":" + integrantes.size() + ","
                + "\"jugadores\":" + repositorio.contarPorTipo("JUGADOR") + ","
                + "\"cuerpoTecnico\":" + repositorio.contarPorTipo("CUERPO_TECNICO") + ","
                + "\"nominaTotal\":" + numero(repositorio.calcularNominaTotal())
                + "}";
    }

    private String construirJsonIntegrantes(List<IntegranteClub> integrantes) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < integrantes.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(construirJsonIntegrante(integrantes.get(i)));
        }
        return json.append(']').toString();
    }

    private String construirJsonIntegrante(IntegranteClub integrante) {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(comillas(integrante.getId())).append(',');
        json.append("\"nombre\":").append(comillas(integrante.getNombre())).append(',');
        json.append("\"edad\":").append(integrante.getEdad()).append(',');
        json.append("\"salarioBase\":").append(numero(integrante.getSalarioBase())).append(',');

        if (integrante instanceof Jugador) {
            Jugador jugador = (Jugador) integrante;
            json.append("\"tipo\":\"JUGADOR\",");
            json.append("\"detalle\":").append(comillas(jugador.getPosicion())).append(',');
            json.append("\"posicion\":").append(comillas(jugador.getPosicion())).append(',');
            json.append("\"golesMarcados\":").append(jugador.getGolesMarcados()).append(',');
            json.append("\"esTitular\":").append(jugador.isTitular()).append(',');
            json.append("\"bono\":").append(numero(jugador.calcularBonoRendimiento())).append(',');
            json.append("\"salarioTotal\":").append(numero(jugador.calcularSalarioTotal()));
        } else {
            CuerpoTecnico tecnico = (CuerpoTecnico) integrante;
            json.append("\"tipo\":\"CUERPO_TECNICO\",");
            json.append("\"detalle\":").append(comillas(tecnico.getCargo())).append(',');
            json.append("\"cargo\":").append(comillas(tecnico.getCargo())).append(',');
            json.append("\"aniosExperiencia\":").append(tecnico.getAniosExperiencia()).append(',');
            json.append("\"tieneLicenciaPro\":").append(tecnico.isTieneLicenciaPro()).append(',');
            json.append("\"bono\":")
                    .append(numero(tecnico.calcularSalarioTotal() - tecnico.getSalarioBase())).append(',');
            json.append("\"salarioTotal\":").append(numero(tecnico.calcularSalarioTotal()));
        }

        return json.append('}').toString();
    }

    private EventoDeportivo construirEventoSegunTipo(Map<String, String> datos,
                                                     EventoDeportivo existente) {
        String tipo = datos.get("tipoEvento");
        if (tipo == null || tipo.trim().isEmpty()) {
            tipo = existente.getTipo();
        }
        if ("PARTIDO".equalsIgnoreCase(tipo)) {
            return construirPartido(datos, existente.getId());
        }
        if ("ENTRENAMIENTO".equalsIgnoreCase(tipo)) {
            return construirEntrenamiento(datos, existente.getId());
        }
        throw new IllegalArgumentException("Tipo de evento deportivo no válido.");
    }

    private EventoDeportivo construirPartido(Map<String, String> datos, String idExistente) {
        String id = idExistente != null ? idExistente : requerir(datos, "id");
        String estado = requerir(datos, "estado").toUpperCase(Locale.ROOT);
        int golesFavor = requerirEnteroOpcional(datos, "golesFavor", 0, 99, 0);
        int golesContra = requerirEnteroOpcional(datos, "golesContra", 0, 99, 0);
        if (!"FINALIZADO".equals(estado)) {
            golesFavor = 0;
            golesContra = 0;
        }
        return new Partido(
                id,
                requerir(datos, "fecha"),
                requerir(datos, "hora"),
                requerir(datos, "lugar"),
                requerir(datos, "descripcion"),
                estado,
                requerir(datos, "rival"),
                requerir(datos, "competicion"),
                requerirBooleano(datos, "esLocal"),
                golesFavor,
                golesContra
        );
    }

    private EventoDeportivo construirEntrenamiento(Map<String, String> datos, String idExistente) {
        String id = idExistente != null ? idExistente : requerir(datos, "id");
        return new Entrenamiento(
                id,
                requerir(datos, "fecha"),
                requerir(datos, "hora"),
                requerir(datos, "lugar"),
                requerir(datos, "descripcion"),
                requerir(datos, "estado"),
                requerir(datos, "tipoEntrenamiento"),
                requerirEntero(datos, "duracionMinutos", 1, 600),
                requerir(datos, "intensidad")
        );
    }

    private String construirJsonGestionDeportiva() {
        List<EventoDeportivo> eventos = gestionRepository.listarTodos();
        int partidos = 0;
        int entrenamientos = 0;
        int programados = 0;
        int finalizados = 0;
        int puntos = 0;

        for (EventoDeportivo evento : eventos) {
            if (evento instanceof Partido) {
                partidos++;
                puntos += ((Partido) evento).calcularPuntosObtenidos();
            } else if (evento instanceof Entrenamiento) {
                entrenamientos++;
            }
            if ("PROGRAMADO".equals(evento.getEstado())) {
                programados++;
            } else if ("FINALIZADO".equals(evento.getEstado())) {
                finalizados++;
            }
        }

        return "{"
                + "\"nombre\":" + comillas(NOMBRE_CLUB) + ","
                + "\"totalEventos\":" + eventos.size() + ","
                + "\"partidos\":" + partidos + ","
                + "\"entrenamientos\":" + entrenamientos + ","
                + "\"programados\":" + programados + ","
                + "\"finalizados\":" + finalizados + ","
                + "\"puntosCompetitivos\":" + puntos
                + "}";
    }

    private String construirJsonEventos(List<EventoDeportivo> eventos) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < eventos.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(construirJsonEvento(eventos.get(i)));
        }
        return json.append(']').toString();
    }

    private String construirJsonEvento(EventoDeportivo evento) {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(comillas(evento.getId())).append(',');
        json.append("\"tipoEvento\":").append(comillas(evento.getTipo())).append(',');
        json.append("\"fecha\":").append(comillas(evento.getFecha())).append(',');
        json.append("\"hora\":").append(comillas(evento.getHora())).append(',');
        json.append("\"lugar\":").append(comillas(evento.getLugar())).append(',');
        json.append("\"descripcion\":").append(comillas(evento.getDescripcion())).append(',');
        json.append("\"estado\":").append(comillas(evento.getEstado())).append(',');
        json.append("\"detalle\":").append(comillas(evento.getDetalle())).append(',');

        if (evento instanceof Partido) {
            Partido partido = (Partido) evento;
            json.append("\"rival\":").append(comillas(partido.getRival())).append(',');
            json.append("\"competicion\":").append(comillas(partido.getCompeticion())).append(',');
            json.append("\"esLocal\":").append(partido.isEsLocal()).append(',');
            json.append("\"golesFavor\":").append(partido.getGolesFavor()).append(',');
            json.append("\"golesContra\":").append(partido.getGolesContra()).append(',');
            json.append("\"resultado\":").append(comillas(partido.obtenerResultado())).append(',');
            json.append("\"puntos\":").append(partido.calcularPuntosObtenidos());
        } else {
            Entrenamiento entrenamiento = (Entrenamiento) evento;
            json.append("\"tipoEntrenamiento\":")
                    .append(comillas(entrenamiento.getTipoEntrenamiento())).append(',');
            json.append("\"duracionMinutos\":").append(entrenamiento.getDuracionMinutos()).append(',');
            json.append("\"intensidad\":").append(comillas(entrenamiento.getIntensidad())).append(',');
            json.append("\"resultado\":\"N/A\",");
            json.append("\"puntos\":0");
        }

        return json.append('}').toString();
    }

    private int requerirEnteroOpcional(Map<String, String> datos, String clave,
                                       int minimo, int maximo, int valorPorDefecto) {
        String valor = datos.get(clave);
        if (valor == null || valor.trim().isEmpty()) {
            return valorPorDefecto;
        }
        try {
            int numero = Integer.parseInt(valor.trim());
            if (numero < minimo || numero > maximo) {
                throw new IllegalArgumentException(
                        "El campo " + clave + " debe estar entre " + minimo + " y " + maximo + ".");
            }
            return numero;
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException("El campo " + clave + " debe ser un número entero.");
        }
    }

    private TransaccionFinanciera construirTransaccionSegunTipo(Map<String, String> datos,
                                                                 TransaccionFinanciera existente) {
        String tipo = datos.get("tipoTransaccion");
        if (tipo == null || tipo.trim().isEmpty()) {
            tipo = existente.getTipoTransaccion();
        }
        if ("INGRESO".equalsIgnoreCase(tipo)) {
            return construirIngreso(datos, existente.getId());
        }
        if ("GASTO".equalsIgnoreCase(tipo)) {
            return construirGasto(datos, existente.getId());
        }
        throw new IllegalArgumentException("Tipo de transacción no válido.");
    }

    private TransaccionFinanciera construirIngreso(Map<String, String> datos, String idExistente) {
        String id = idExistente != null ? idExistente : requerir(datos, "id");
        return new Ingreso(
                id,
                requerir(datos, "fecha"),
                requerir(datos, "descripcion"),
                requerirDecimal(datos, "monto", 0.01),
                requerir(datos, "categoria"),
                requerir(datos, "fuente"),
                requerir(datos, "metodoPago")
        );
    }

    private TransaccionFinanciera construirGasto(Map<String, String> datos, String idExistente) {
        String id = idExistente != null ? idExistente : requerir(datos, "id");
        return new Gasto(
                id,
                requerir(datos, "fecha"),
                requerir(datos, "descripcion"),
                requerirDecimal(datos, "monto", 0.01),
                requerir(datos, "categoria"),
                requerir(datos, "proveedor"),
                requerirBooleano(datos, "esOperativo")
        );
    }

    private String construirJsonFinanzas() {
        List<TransaccionFinanciera> transacciones = finanzasRepository.listarTodas();
        double ingresos = 0.0;
        double gastos = 0.0;
        for (TransaccionFinanciera t : transacciones) {
            if (t instanceof Ingreso) {
                ingresos += t.getMonto();
            } else if (t instanceof Gasto) {
                gastos += t.getMonto();
            }
        }
        return "{"
                + "\"nombre\":" + comillas(NOMBRE_CLUB) + ","
                + "\"totalTransacciones\":" + transacciones.size() + ","
                + "\"ingresos\":" + numero(ingresos) + ","
                + "\"gastos\":" + numero(gastos) + ","
                + "\"balance\":" + numero(ingresos - gastos)
                + "}";
    }

    private String construirJsonTransacciones(List<TransaccionFinanciera> transacciones) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < transacciones.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(construirJsonTransaccion(transacciones.get(i)));
        }
        return json.append(']').toString();
    }

    private String construirJsonTransaccion(TransaccionFinanciera t) {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(comillas(t.getId())).append(',');
        json.append("\"tipoTransaccion\":").append(comillas(t.getTipoTransaccion())).append(',');
        json.append("\"fecha\":").append(comillas(t.getFecha())).append(',');
        json.append("\"descripcion\":").append(comillas(t.getDescripcion())).append(',');
        json.append("\"monto\":").append(numero(t.getMonto())).append(',');
        json.append("\"categoria\":").append(comillas(t.getCategoria())).append(',');
        json.append("\"detalle\":").append(comillas(t.getDetalleFinanciero())).append(',');
        if (t instanceof Ingreso) {
            Ingreso ingreso = (Ingreso) t;
            json.append("\"fuente\":").append(comillas(ingreso.getFuente())).append(',');
            json.append("\"metodoPago\":").append(comillas(ingreso.getMetodoPago())).append(',');
            json.append("\"impacto\":").append(numero(ingreso.calcularImpacto()));
        } else {
            Gasto gasto = (Gasto) t;
            json.append("\"proveedor\":").append(comillas(gasto.getProveedor())).append(',');
            json.append("\"esOperativo\":").append(gasto.isEsOperativo()).append(',');
            json.append("\"impacto\":").append(numero(gasto.calcularImpacto()));
        }
        return json.append('}').toString();
    }

    private Map<String, String> leerFormulario(HttpExchange exchange) throws IOException {
        byte[] cuerpo = leerBytes(exchange.getRequestBody());
        String texto = new String(cuerpo, StandardCharsets.UTF_8);
        Map<String, String> datos = new LinkedHashMap<>();

        if (texto.isEmpty()) {
            return datos;
        }

        for (String pareja : texto.split("&")) {
            int indiceIgual = pareja.indexOf('=');
            String clave;
            String valor;
            if (indiceIgual >= 0) {
                clave = decodificar(pareja.substring(0, indiceIgual));
                valor = decodificar(pareja.substring(indiceIgual + 1));
            } else {
                clave = decodificar(pareja);
                valor = "";
            }
            datos.put(clave, valor);
        }
        return datos;
    }

    private byte[] leerBytes(InputStream entrada) throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int leidos;
        while ((leidos = entrada.read(buffer)) != -1) {
            salida.write(buffer, 0, leidos);
        }
        return salida.toByteArray();
    }

    private String requerir(Map<String, String> datos, String clave) {
        String valor = datos.get(clave);
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + clave + " es obligatorio.");
        }
        return valor.trim();
    }

    private int requerirEntero(Map<String, String> datos, String clave, int minimo, int maximo) {
        int valor;
        try {
            valor = Integer.parseInt(requerir(datos, clave));
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException("El campo " + clave + " debe ser un número entero.");
        }
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(
                    "El campo " + clave + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    private double requerirDecimal(Map<String, String> datos, String clave, double minimo) {
        double valor;
        try {
            valor = Double.parseDouble(requerir(datos, clave));
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException("El campo " + clave + " debe ser un número válido.");
        }
        if (!Double.isFinite(valor) || valor < minimo) {
            throw new IllegalArgumentException("El campo " + clave + " no puede ser negativo.");
        }
        return valor;
    }

    private boolean requerirBooleano(Map<String, String> datos, String clave) {
        String valor = requerir(datos, clave).toLowerCase(Locale.ROOT);
        if ("true".equals(valor) || "1".equals(valor) || "on".equals(valor)
                || "si".equals(valor) || "sí".equals(valor)) {
            return true;
        }
        if ("false".equals(valor) || "0".equals(valor) || "off".equals(valor)
                || "no".equals(valor)) {
            return false;
        }
        throw new IllegalArgumentException("El campo " + clave + " debe ser verdadero o falso.");
    }

    private void responderErrorMetodo(HttpExchange exchange) throws IOException {
        responder(exchange, 405, mensajeError("Método HTTP no permitido."));
    }

    private void agregarCabecerasComunes(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private void responder(HttpExchange exchange, int codigo, String cuerpo) throws IOException {
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream salida = exchange.getResponseBody()) {
            salida.write(bytes);
        }
        exchange.close();
    }

    private String mensajeExito(String mensaje) {
        return "{\"ok\":true,\"mensaje\":" + comillas(mensaje) + "}";
    }

    private String mensajeError(String mensaje) {
        return "{\"ok\":false,\"mensaje\":" + comillas(mensaje) + "}";
    }

    private String numero(double valor) {
        return String.format(Locale.ROOT, "%.2f", valor);
    }

    private String comillas(String texto) {
        if (texto == null) {
            return "null";
        }
        StringBuilder resultado = new StringBuilder("\"");
        for (int i = 0; i < texto.length(); i++) {
            char caracter = texto.charAt(i);
            switch (caracter) {
                case '\\':
                    resultado.append("\\\\");
                    break;
                case '"':
                    resultado.append("\\\"");
                    break;
                case '\n':
                    resultado.append("\\n");
                    break;
                case '\r':
                    resultado.append("\\r");
                    break;
                case '\t':
                    resultado.append("\\t");
                    break;
                case '\b':
                    resultado.append("\\b");
                    break;
                case '\f':
                    resultado.append("\\f");
                    break;
                default:
                    if (caracter < 0x20) {
                        resultado.append(String.format("\\u%04x", (int) caracter));
                    } else {
                        resultado.append(caracter);
                    }
            }
        }
        return resultado.append('"').toString();
    }

    private String decodificar(String valor) {
        try {
            return URLDecoder.decode(valor, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException excepcion) {
            throw new IllegalStateException("UTF-8 no está disponible.", excepcion);
        }
    }
}
