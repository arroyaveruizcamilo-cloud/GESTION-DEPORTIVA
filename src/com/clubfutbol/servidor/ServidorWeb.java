package com.clubfutbol.servidor;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ServidorWeb {

    private static final Map<String, String> TIPOS_CONTENIDO = new HashMap<>();

    static {
        TIPOS_CONTENIDO.put(".html", "text/html; charset=utf-8");
        TIPOS_CONTENIDO.put(".css", "text/css; charset=utf-8");
        TIPOS_CONTENIDO.put(".js", "text/javascript; charset=utf-8");
        TIPOS_CONTENIDO.put(".json", "application/json; charset=utf-8");
        TIPOS_CONTENIDO.put(".png", "image/png");
        TIPOS_CONTENIDO.put(".jpg", "image/jpeg");
        TIPOS_CONTENIDO.put(".svg", "image/svg+xml");
        TIPOS_CONTENIDO.put(".ico", "image/x-icon");
    }

    private final HttpServer servidor;
    private final Path raizWeb;

    public ServidorWeb(int puerto, Path raizWeb) throws IOException {
        this.raizWeb = raizWeb.toAbsolutePath().normalize();
        this.servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
        this.servidor.createContext("/api", new ApiHandler(
                new com.clubfutbol.persistencia.ClubRepository(),
                new com.clubfutbol.persistencia.GestionDeportivaRepository(),
                new com.clubfutbol.persistencia.FinanzasRepository()));
        this.servidor.createContext("/", this::servirArchivoEstatico);
        this.servidor.setExecutor(null);
    }

    public void iniciar() {
        servidor.start();
    }

    public void detener() {
        servidor.stop(0);
    }

    private void servirArchivoEstatico(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        String ruta = exchange.getRequestURI().getPath();
        if ("/".equals(ruta)) {
            ruta = "/index.html";
        }

        Path archivo = raizWeb.resolve(ruta.substring(1)).normalize().toAbsolutePath();
        if (!archivo.startsWith(raizWeb) || !Files.exists(archivo) || Files.isDirectory(archivo)) {
            responderNoEncontrado(exchange);
            return;
        }

        byte[] contenido = Files.readAllBytes(archivo);
        String extension = obtenerExtension(archivo.getFileName().toString());
        String tipo = TIPOS_CONTENIDO.get(extension);
        exchange.getResponseHeaders().set("Content-Type",
                tipo != null ? tipo : "application/octet-stream");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, contenido.length);
        try (OutputStream salida = exchange.getResponseBody()) {
            salida.write(contenido);
        }
        exchange.close();
    }

    private void responderNoEncontrado(HttpExchange exchange) throws IOException {
        byte[] cuerpo = "{\"ok\":false,\"mensaje\":\"Archivo no encontrado.\"}"
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(404, cuerpo.length);
        try (OutputStream salida = exchange.getResponseBody()) {
            salida.write(cuerpo);
        }
        exchange.close();
    }

    private String obtenerExtension(String nombreArchivo) {
        int punto = nombreArchivo.lastIndexOf('.');
        if (punto < 0) {
            return "";
        }
        return nombreArchivo.substring(punto).toLowerCase(Locale.ROOT);
    }
}
