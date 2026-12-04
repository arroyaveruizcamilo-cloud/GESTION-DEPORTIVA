package com.clubfutbol;

import java.util.Scanner;

public class Main {

    private static final int OPCION_SALIR = 7;
    private static final int EDAD_MINIMA = 16;
    private static final int EDAD_MAXIMA = 100;

    public static void main(String[] args) {
        PlantillaClub club = new PlantillaClub("Atlético Deportivo FC");
        GestionDeportiva gestion = new GestionDeportiva("Atlético Deportivo FC");
        cargarDatosIniciales(club);
        cargarDatosDeportivos(gestion);

        try (Scanner scanner = new Scanner(System.in)) {
            int opcion;
            do {
                mostrarMenu();
                opcion = leerEnteroEnRango(scanner, "Seleccione una opción (1-7): ", 1, 7);

                switch (opcion) {
                    case 1:
                        registrarJugador(scanner, club);
                        break;
                    case 2:
                        registrarCuerpoTecnico(scanner, club);
                        break;
                    case 3:
                        club.mostrarPlantilla();
                        break;
                    case 4:
                        mostrarNominaTotal(club);
                        break;
                    case 5:
                        registrarPartido(scanner, gestion);
                        break;
                    case 6:
                        gestion.mostrarCalendario();
                        break;
                    case 7:
                        System.out.println("\n¡Gracias por usar el sistema del " + club.getNombreClub() + "!");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } while (opcion != OPCION_SALIR);
        }
    }

    private static void cargarDatosIniciales(PlantillaClub club) {
        club.agregarIntegrante(new Jugador(
                "J001", "Carlos Andrés Rojas", 25, 2_500_000.0,
                "Delantero", 14, true
        ));
        club.agregarIntegrante(new Jugador(
                "J002", "Luis Fernando Díaz", 22, 1_800_000.0,
                "Extremo", 8, true
        ));
        club.agregarIntegrante(new Jugador(
                "J003", "Mateo Gómez", 19, 1_200_000.0,
                "Mediocampista", 2, false
        ));
        club.agregarIntegrante(new CuerpoTecnico(
                "C001", "Ricardo Peláez", 50, 4_500_000.0,
                "Director Técnico", 15, true
        ));
        club.agregarIntegrante(new CuerpoTecnico(
                "C002", "Andrés Felipe Mora", 38, 2_300_000.0,
                "Preparador Físico", 7, false
        ));
    }

    private static void cargarDatosDeportivos(GestionDeportiva gestion) {
        gestion.agregarEvento(new Partido("P001", "2026-04-05", "18:00", "Estadio Metropolitano",
                "Jornada de liga local", "FINALIZADO",
                "Deportivo Norte", "Liga Regional", true, 3, 1));
        gestion.agregarEvento(new Entrenamiento("E001", "2026-04-03", "09:00", "Campo de entrenamiento",
                "Preparación táctica previa al partido", "FINALIZADO",
                "Táctico", 90, "ALTA"));
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("       ATLÉTICO DEPORTIVO FC - GESTIÓN");
        System.out.println("==================================================");
        System.out.println("1. Registrar un nuevo jugador");
        System.out.println("2. Registrar un nuevo miembro del cuerpo técnico");
        System.out.println("3. Mostrar toda la plantilla del club");
        System.out.println("4. Calcular y mostrar la nómina total mensual");
        System.out.println("5. Registrar un nuevo partido");
        System.out.println("6. Mostrar calendario deportivo");
        System.out.println("7. Salir");
        System.out.println("==================================================");
    }

    private static void registrarJugador(Scanner scanner, PlantillaClub club) {
        System.out.println("\n--- REGISTRO DE JUGADOR ---");
        String id = leerIdUnico(scanner, club);
        String nombre = leerTexto(scanner, "Nombre completo: ");
        int edad = leerEnteroEnRango(scanner, "Edad: ", EDAD_MINIMA, EDAD_MAXIMA);
        double salarioBase = leerDoubleNoNegativo(
                scanner,
                "Salario base mensual (sin separadores de miles): $"
        );
        String posicion = leerTexto(scanner, "Posición: ");
        int goles = leerEnteroEnRango(scanner, "Goles marcados: ", 0, 1000);
        boolean titular = leerBooleano(scanner, "¿Es titular?");

        try {
            Jugador jugador = new Jugador(id, nombre, edad, salarioBase, posicion, goles, titular);
            club.agregarIntegrante(jugador);
            System.out.println("Jugador registrado correctamente: " + jugador.getNombre());
        } catch (IllegalArgumentException excepcion) {
            System.out.println("No se pudo registrar el jugador: " + excepcion.getMessage());
        }
    }

    private static void registrarCuerpoTecnico(Scanner scanner, PlantillaClub club) {
        System.out.println("\n--- REGISTRO DE CUERPO TÉCNICO ---");
        String id = leerIdUnico(scanner, club);
        String nombre = leerTexto(scanner, "Nombre completo: ");
        int edad = leerEnteroEnRango(scanner, "Edad: ", EDAD_MINIMA, EDAD_MAXIMA);
        double salarioBase = leerDoubleNoNegativo(
                scanner,
                "Salario base mensual (sin separadores de miles): $"
        );
        String cargo = leerTexto(scanner, "Cargo (ej. Director Técnico): ");
        int aniosExperiencia = leerEnteroEnRango(scanner, "Años de experiencia: ", 0, 60);
        boolean licenciaPro = leerBooleano(scanner, "¿Tiene licencia profesional?");

        try {
            CuerpoTecnico miembro = new CuerpoTecnico(
                    id, nombre, edad, salarioBase, cargo, aniosExperiencia, licenciaPro
            );
            club.agregarIntegrante(miembro);
            System.out.println("Miembro del cuerpo técnico registrado correctamente: " + miembro.getNombre());
        } catch (IllegalArgumentException excepcion) {
            System.out.println("No se pudo registrar el integrante: " + excepcion.getMessage());
        }
    }

    private static void registrarPartido(Scanner scanner, GestionDeportiva gestion) {
        System.out.println("\n--- REGISTRO DE PARTIDO ---");
        String id = leerIdEventoUnico(scanner, gestion);
        String fecha = leerTexto(scanner, "Fecha (AAAA-MM-DD): ");
        String hora = leerTexto(scanner, "Hora (HH:MM): ");
        String lugar = leerTexto(scanner, "Lugar: ");
        String descripcion = leerTexto(scanner, "Descripción: ");
        String estado = leerEstado(scanner);
        String rival = leerTexto(scanner, "Rival: ");
        String competicion = leerTexto(scanner, "Competición: ");
        boolean esLocal = leerBooleano(scanner, "¿Es local?");
        int golesFavor = 0;
        int golesContra = 0;
        if ("FINALIZADO".equalsIgnoreCase(estado)) {
            golesFavor = leerEnteroEnRango(scanner, "Goles a favor: ", 0, 99);
            golesContra = leerEnteroEnRango(scanner, "Goles en contra: ", 0, 99);
        }

        try {
            Partido partido = new Partido(id, fecha, hora, lugar, descripcion, estado,
                    rival, competicion, esLocal, golesFavor, golesContra);
            gestion.agregarEvento(partido);
            System.out.println("Partido registrado correctamente: " + partido.getId());
        } catch (IllegalArgumentException excepcion) {
            System.out.println("No se pudo registrar el partido: " + excepcion.getMessage());
        }
    }

    private static String leerEstado(Scanner scanner) {
        while (true) {
            String estado = leerTexto(scanner, "Estado (PROGRAMADO/FINALIZADO/CANCELADO): ").toUpperCase();
            if ("PROGRAMADO".equals(estado) || "FINALIZADO".equals(estado) || "CANCELADO".equals(estado)) {
                return estado;
            }
            System.out.println("Estado inválido. Use PROGRAMADO, FINALIZADO o CANCELADO.");
        }
    }

    private static void mostrarNominaTotal(PlantillaClub club) {
        double nomina = club.calcularNominaTotal();
        System.out.println("\nNómina total mensual del " + club.getNombreClub() + ": "
                + IntegranteClub.formatearMoneda(nomina));
        System.out.println("Integrantes registrados: " + club.getCantidadIntegrantes());
    }

    private static String leerIdUnico(Scanner scanner, PlantillaClub club) {
        while (true) {
            String id = leerTexto(scanner, "ID (ej. J004): ");
            if (!club.existeId(id)) {
                return id;
            }
            System.out.println("El ID " + id + " ya está registrado. Intente con otro.");
        }
    }

    private static String leerIdEventoUnico(Scanner scanner, GestionDeportiva gestion) {
        while (true) {
            String id = leerTexto(scanner, "ID del evento (ej. P003): ");
            if (!gestion.existeId(id)) {
                return id;
            }
            System.out.println("El ID " + id + " ya está registrado. Intente con otro.");
        }
    }

    private static String leerTexto(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El valor no puede estar vacío. Intente nuevamente.");
        }
    }

    private static int leerEntero(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException excepcion) {
                System.out.println("Entrada inválida. Debe ingresar un número entero.");
            }
        }
    }

    private static int leerEnteroEnRango(Scanner scanner, String mensaje, int minimo, int maximo) {
        while (true) {
            int valor = leerEntero(scanner, mensaje);
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
            System.out.println("El valor debe estar entre " + minimo + " y " + maximo + ".");
        }
    }

    private static double leerDoubleNoNegativo(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim().replace("$", "").replace(" ", "");
            try {
                double valor = Double.parseDouble(entrada);
                if (Double.isFinite(valor) && valor >= 0) {
                    return valor;
                }
                System.out.println("El valor debe ser un número mayor o igual a cero.");
            } catch (NumberFormatException excepcion) {
                System.out.println("Entrada inválida. Ingrese solo números, por ejemplo 2500000.");
            }
        }
    }

    private static boolean leerBooleano(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje + " (S/N): ");
            String respuesta = scanner.nextLine().trim();
            if (respuesta.equalsIgnoreCase("S")
                    || respuesta.equalsIgnoreCase("SI")
                    || respuesta.equalsIgnoreCase("SÍ")) {
                return true;
            }
            if (respuesta.equalsIgnoreCase("N") || respuesta.equalsIgnoreCase("NO")) {
                return false;
            }
            System.out.println("Respuesta inválida. Escriba S para sí o N para no.");
        }
    }
}
