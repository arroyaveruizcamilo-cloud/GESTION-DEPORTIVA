package com.clubfutbol.servidor;

import com.clubfutbol.CuerpoTecnico;
import com.clubfutbol.IntegranteClub;
import com.clubfutbol.Jugador;
import com.clubfutbol.persistencia.ClubRepository;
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

    public ApiHandler(ClubRepository repositorio) {
        this.repositorio = repositorio;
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
