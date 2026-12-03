package com.clubfutbol;

import com.clubfutbol.servidor.ServidorWeb;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CountDownLatch;

public class WebMain {

    public static void main(String[] args) throws Exception {
        int puerto = 8080;
        if (args.length > 0) {
            try {
                puerto = Integer.parseInt(args[0]);
            } catch (NumberFormatException excepcion) {
                System.err.println("El puerto debe ser un número entero. Se usará 8080.");
            }
        }
        if (puerto < 1 || puerto > 65535) {
            throw new IllegalArgumentException("El puerto debe estar entre 1 y 65535.");
        }

        Path raizWeb = Paths.get("webroot").toAbsolutePath().normalize();
        ServidorWeb servidor = new ServidorWeb(puerto, raizWeb);
        servidor.iniciar();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nDeteniendo el servidor del " + "Atlético Deportivo FC...");
            servidor.detener();
        }));

        System.out.println("==================================================");
        System.out.println("  ATLÉTICO DEPORTIVO FC - APLICACIÓN WEB");
        System.out.println("==================================================");
        System.out.println("Backend y frontend disponibles en:");
        System.out.println("  http://localhost:" + puerto);
        System.out.println("API REST:");
        System.out.println("  http://localhost:" + puerto + "/api/health");
        System.out.println("Base de datos H2:");
        System.out.println("  data/club.mv.db");
        System.out.println("Presione Ctrl+C para detener el servidor.");

        new CountDownLatch(1).await();
    }
}
