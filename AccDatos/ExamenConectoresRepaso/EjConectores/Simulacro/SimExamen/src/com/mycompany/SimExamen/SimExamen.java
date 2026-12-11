/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Project/Maven2/JavaApp/src/main/java/${packagePath}/${mainClassName}.java to edit this template
 */
package com.mycompany.SimExamen;

import java.util.Scanner;
import java.util.Date;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.DatabaseMetaData;
import java.time.LocalDate;
import java.sql.PreparedStatement;

/**
 *
 * @author profesor
 */
public class SimExamen {
    private static final Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) {
        boolean menuActivo = true;

        while (menuActivo) {
            System.out.println("Menu de opciones");
            System.out.println("1- Informacion sobre las tablas");
            System.out.println("2- Registros de carreras");
            System.out.println("3- Registros de inscripciones");
            System.out.println("4- Info participante");
            System.out.println("5- Insertar Carrera");
            System.out.println("6- Borrar carrera");
            System.out.println("7- Actualizar fecha carrera");
            System.out.println("8- Salir");

            Scanner sc = new Scanner(System.in);
            String opcion = "";

            System.out.println("Elige una opcion: ");
            opcion = sc.nextLine();

            switch (opcion) {
                case "1":
                    Caso1();
                    break;

                case "2":
                    Caso2();
                    break;

                case "3":
                    Caso3();
                    break;

                case "4":
                    Caso4();
                    break;

                case "5":
                    Caso5();
                    break;

                case "6":
                    Caso6();
                    break;

                case "7":
                    Caso7();
                    break;

                case "8":
                    menuActivo = false;
                    break;

                default:
                    System.out.println("Valor invalido");
                    break;
            }

        }

    }

    public static void Caso1() {
        String tipo = "mysql";

        try (Connection conexion = Conexiones.porNombre(tipo)) {
            DatabaseMetaData dbmd = conexion.getMetaData();

            System.out.println("INFORMACIÓN SOBRE LA BASE DE DATOS:");
            System.out.println("===================================");

            String catalogo = tipo.equalsIgnoreCase("mysql") ? conexion.getCatalog() : null;
            String esquema = tipo.equalsIgnoreCase("oracle") ? dbmd.getUserName() : null;
            String[] tipos = { "TABLE", "VIEW" };

            System.out.println("TABLAS Y VISTAS:");
            try (ResultSet resul = dbmd.getTables(catalogo, esquema, null, tipos)) {
                while (resul.next()) {
                    System.out.printf("Tipo: %s - Catalogo: %s, Esquema: %s, Nombre: %s %n",
                            resul.getString("TABLE_TYPE"), resul.getString("TABLE_CAT"),
                            resul.getString("TABLE_SCHEM"), resul.getString("TABLE_NAME"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void Caso2() {
        try (Connection conexion = Conexiones.mysql(); Statement sentencia = conexion.createStatement()) {

            System.out.println("Carreras: ");
            String sqlA = "SELECT id_carrera, nom_carrera, fecha_carrera, kilometros, max_participantes FROM carrera";
            try (ResultSet rs = sentencia.executeQuery(sqlA)) {
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("id_carrera") + " Nombre: " + rs.getString("nom_carrera")
                            + " Fecha: " + rs.getDate("fecha_carrera") + " Distancia: " + rs.getInt("kilometros")
                            + "KM " + " MaxParticipantes: " + rs.getInt("max_participantes"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void Caso3() {
        try (Connection conexion = Conexiones.mysql(); Statement sentencia = conexion.createStatement()) {

            System.out.println("Inscripciones: ");
            String sqlA = "SELECT id_inscripcion, nom_usuario, id_carrera, fecha_nacimiento, categoria, dorsal FROM inscripcion";
            try (ResultSet rs = sentencia.executeQuery(sqlA)) {
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("id_inscripcion") + " Nombre: " + rs.getString("nom_usuario")
                            + " Carrera: " + rs.getInt("id_carrera") + " Fecha_NAC: " + rs.getDate("fecha_nacimiento")
                            + " Categoria: " + rs.getString("categoria") + " Dorsal: " + rs.getInt("dorsal"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void Caso4() {
        try (Connection conexion = Conexiones.mysql();
                Statement sentencia = conexion.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE,
                        ResultSet.CONCUR_UPDATABLE);
                ResultSet rs = sentencia.executeQuery("SELECT * FROM inscripcion")) {

            Scanner sc = new Scanner(System.in);
            System.out.println("Introduce el codigo de inscripcion del participante que desees consultar: ");
            int codigoIntroducido = sc.nextInt();
            boolean noExiste = false;
            while (rs.next()) {

                int codigoInscripcion = rs.getInt("id_inscripcion");

                if (codigoInscripcion == codigoIntroducido) {
                    noExiste = false;
                    System.out.println("ID: " + rs.getInt("id_inscripcion") + " Nombre: " + rs.getString("nom_usuario")
                            + " Carrera: " + rs.getInt("id_carrera") + " Fecha_NAC: " + rs.getDate("fecha_nacimiento")
                            + " Categoria: " + rs.getString("categoria") + " Dorsal: " + rs.getInt("dorsal"));
                    break;
                }
                noExiste = true;
            }

            if (noExiste) {
                System.out.println("El codigo introducido no existe");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    // ===================== CASO 5: INSERTAR CARRERA =====================
    // Lee los datos por consola y se los pasa como parametros a insertarCarrera
    public static void Caso5() {
        Integer idCarrera = leerEntero("Id de la carrera: ", false);
        String nomCarrera = leerString("Nombre de la carrera: ", false);
        java.sql.Date fechaCarrera = leerFechaSQL("Fecha de la carrera (dd/mm/aaaa): ", false);
        Integer km = leerEntero("Km de la carrera: ", false);
        Integer maxParticipantes = leerEntero("Maximos participantes de la carrera: ", false);

        insertarCarrera(idCarrera, nomCarrera, fechaCarrera, km, maxParticipantes);
    }

    public static void insertarCarrera(int idCarrera, String nomCarrera, java.sql.Date fechaCarrera, int km,
            int maxParticipantes) {
        try (Connection conexion = Conexiones.mysql()) {
            String sqlCarrera = "INSERT INTO carrera (id_carrera, nom_carrera, fecha_carrera, kilometros, max_participantes) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sqlCarrera)) {
                ps.setInt(1, idCarrera);
                ps.setString(2, nomCarrera);
                ps.setDate(3, fechaCarrera);
                ps.setInt(4, km);
                ps.setInt(5, maxParticipantes);
                ps.executeUpdate();
                System.out.printf("Carrera %d (%s) insertada.%n", idCarrera, nomCarrera);
            }
        } catch (SQLException e) {
            System.out.println("No se ha podido insertar la carrera: " + e.getMessage());
        }
    }

    // ===================== CASO 6: BORRAR CARRERA =====================
    // Lee el nombre por consola y se lo pasa como parametro a borrarCarrera
    public static void Caso6() {
        String nomCarrera = leerString("Nombre de la carrera que quieres borrar: ", false);

        borrarCarrera(nomCarrera);
    }

    public static void borrarCarrera(String nomCarrera) {
        try (Connection conexion = Conexiones.mysql()) {

            // 1. Comprobamos que la carrera existe y sacamos su id
            int idCarrera = -1;
            String sqlBuscar = "SELECT id_carrera FROM carrera WHERE nom_carrera = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sqlBuscar)) {
                ps.setString(1, nomCarrera);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idCarrera = rs.getInt("id_carrera");
                    }
                }
            }

            if (idCarrera == -1) {
                System.out.println("No existe ninguna carrera con el nombre " + nomCarrera);
                return;
            }

            // 2. Comprobamos si tiene inscritos
            int inscritos = 0;
            String sqlInscritos = "SELECT COUNT(*) FROM inscripcion WHERE id_carrera = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sqlInscritos)) {
                ps.setInt(1, idCarrera);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        inscritos = rs.getInt(1);
                    }
                }
            }

            if (inscritos > 0) {
                System.out.println(
                        "No se puede borrar la carrera " + nomCarrera + " porque tiene " + inscritos + " inscrito/s.");
                return;
            }

            // 3. Si no tiene inscritos la borramos
            String sqlBorrar = "DELETE FROM carrera WHERE id_carrera = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sqlBorrar)) {
                ps.setInt(1, idCarrera);
                ps.executeUpdate();
                System.out.printf("Carrera %d (%s) borrada.%n", idCarrera, nomCarrera);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===================== CASO 7: ACTUALIZAR FECHA CARRERA =====================
    // Lee el id y la nueva fecha por consola y se los pasa a actualizarFechaCarrera
    public static void Caso7() {
        Integer idCarrera = leerEntero("Id de la carrera que quieres actualizar: ", false);
        java.sql.Date nuevaFecha = leerFechaSQL("Nueva fecha de la carrera (dd/mm/aaaa): ", false);

        actualizarFechaCarrera(idCarrera, nuevaFecha);
    }

    public static void actualizarFechaCarrera(int idCarrera, java.sql.Date nuevaFecha) {
        try (Connection conexion = Conexiones.mysql()) {
            String sqlActualizar = "UPDATE carrera SET fecha_carrera = ? WHERE id_carrera = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sqlActualizar)) {
                ps.setDate(1, nuevaFecha);
                ps.setInt(2, idCarrera);
                int filas = ps.executeUpdate();

                if (filas > 0) {
                    System.out.printf("Fecha de la carrera %d actualizada a %s.%n", idCarrera, nuevaFecha);
                } else {
                    System.out.println("No existe ninguna carrera con el id " + idCarrera);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return teclado.nextLine().trim();
    }

    private static Integer leerEntero(String mensaje, boolean opcional) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty() && opcional) {
                return null;
            }
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("  Valor no válido, escribe un número entero.");
            }
        }
    }

    private static Double leerDecimal(String mensaje, boolean opcional) {
        while (true) {
            String texto = leerTexto(mensaje).replace(',', '.');
            if (texto.isEmpty() && opcional) {
                return null;
            }
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("  Valor no válido, escribe un número (ej. 1500.50).");
            }
        }
    }

    private static String leerString(String mensaje, boolean opcional) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty() && opcional) {
                return null;
            }
            try {
                return texto;
            } catch (Exception e) {
                System.out.println("  Valor no válido, escribe un número (ej. 1500.50).");
            }
        }
    }

    private static Date leerFecha(String mensaje, boolean opcional) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty() && opcional) {
                return null;
            }
            try {
                String[] fecha = texto.trim().split("/");
                Date fechaRe = new Date(Integer.parseInt(fecha[0]), Integer.parseInt(fecha[1]),
                        Integer.parseInt(fecha[2]));

                return fechaRe;
            } catch (Exception e) {
                System.out.println("  Valor no válido, escribe un número (ej. 1500.50).");
            }
        }
    }

    // Lee una fecha con formato dd/mm/aaaa y la devuelve como java.sql.Date
    // (que es el tipo que necesita ps.setDate)
    private static java.sql.Date leerFechaSQL(String mensaje, boolean opcional) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty() && opcional) {
                return null;
            }
            try {
                String[] fecha = texto.trim().split("/");
                int dia = Integer.parseInt(fecha[0]);
                int mes = Integer.parseInt(fecha[1]);
                int anio = Integer.parseInt(fecha[2]);
                LocalDate fechaLocal = LocalDate.of(anio, mes, dia);

                return java.sql.Date.valueOf(fechaLocal);
            } catch (Exception e) {
                System.out.println("  Fecha no válida, escribe la fecha con formato dd/mm/aaaa (ej. 25/12/2026).");
            }
        }
    }
}