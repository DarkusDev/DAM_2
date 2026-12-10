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
                    //No he acabado pero tampoco me iba por que no sabia como insertar fechas
                    
                case "8":
                    menuActivo= false;
                    break;
                    
                default:
                    System.out.println("Valor invalido");
                    break;
            }

        }

    }

    public static void Caso1() {
        String tipo = "mysql";

        try ( Connection conexion = Conexiones.porNombre(tipo)) {
            DatabaseMetaData dbmd = conexion.getMetaData();

            System.out.println("INFORMACIÓN SOBRE LA BASE DE DATOS:");
            System.out.println("===================================");

            String catalogo = tipo.equalsIgnoreCase("mysql") ? conexion.getCatalog() : null;
            String esquema = tipo.equalsIgnoreCase("oracle") ? dbmd.getUserName() : null;
            String[] tipos = {"TABLE", "VIEW"};

            System.out.println("TABLAS Y VISTAS:");
            try ( ResultSet resul = dbmd.getTables(catalogo, esquema, null, tipos)) {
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
        try ( Connection conexion = Conexiones.mysql();  Statement sentencia = conexion.createStatement()) {

            System.out.println("Carreras: ");
            String sqlA = "SELECT id_carrera, nom_carrera, fecha_carrera, kilometros, max_participantes FROM carrera";
            try ( ResultSet rs = sentencia.executeQuery(sqlA)) {
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("id_carrera") + " Nombre: " + rs.getString("nom_carrera") + " Fecha: " + rs.getDate("fecha_carrera") + " Distancia: " + rs.getInt("kilometros") + "KM " + " MaxParticipantes: " + rs.getInt("max_participantes"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void Caso3() {
        try ( Connection conexion = Conexiones.mysql();  Statement sentencia = conexion.createStatement()) {

            System.out.println("Inscripciones: ");
            String sqlA = "SELECT id_inscripcion, nom_usuario, id_carrera, fecha_nacimiento, categoria, dorsal FROM inscripcion";
            try ( ResultSet rs = sentencia.executeQuery(sqlA)) {
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("id_inscripcion") + " Nombre: " + rs.getString("nom_usuario") + " Carrera: " + rs.getInt("id_carrera") + " Fecha_NAC: " + rs.getDate("fecha_nacimiento") + " Categoria: " + rs.getString("categoria") + " Dorsal: " + rs.getInt("dorsal"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void Caso4() {
        try ( Connection conexion = Conexiones.mysql();  Statement sentencia = conexion.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);  ResultSet rs = sentencia.executeQuery("SELECT * FROM inscripcion")) {

            Scanner sc = new Scanner(System.in);
            System.out.println("Introduce el codigo de inscripcion del participante que desees consultar: ");
            int codigoIntroducido = sc.nextInt();
            boolean noExiste = false;
            while (rs.next()) {

                int codigoInscripcion = rs.getInt("id_inscripcion");

                if(codigoInscripcion == codigoIntroducido){
                    noExiste = false;
                    System.out.println("ID: " + rs.getInt("id_inscripcion") + " Nombre: " + rs.getString("nom_usuario") + " Carrera: " + rs.getInt("id_carrera") + " Fecha_NAC: " + rs.getDate("fecha_nacimiento") + " Categoria: " + rs.getString("categoria") + " Dorsal: " + rs.getInt("dorsal"));
                    break;
                }
                noExiste = true;
            }
            
            if(noExiste){
                System.out.println("El codigo introducido no existe");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        
    }
    /* 
    public static void Caso5(){
        Integer idCarrera = leerEntero("id de la carrera: ", false);
        String nomCarrera = leerString("Nombre de la carrera: ", false);
        Date fechaCarrera;
        fechaCarrera = leerFecha("Fecha de la carrera", false);
        Integer km = leerEntero("Km de la carrera: ", false);
        Integer maxParticipantes = leerEntero("Maximos participantes de la carrera: ", false);
        
        try(Connection conexion = Conexiones.mysql()){
            String sqlDep = "INSERT INTO carrera VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conexion.prepareStatement(sqlDep)) {
                    ps.setInt(1, idCarrera);
                    ps.setString(2, nomCarrera);
                    ps.setDate(3, fechaCarrera);
                    ps.executeUpdate();
                    System.out.printf("Departamento %d (%s) insertado.%n", deptNo, dnombre);
                }
        }catch (SQLException e) {
            e.printStackTrace();
        }
        
    }
    */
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
                String[]fecha = texto.trim().split("/");
                Date fechaRe = new Date(Integer.parseInt(fecha[0]), Integer.parseInt(fecha[1]), Integer.parseInt(fecha[2]));
                
                return fechaRe;
            } catch (Exception e) {
                System.out.println("  Valor no válido, escribe un número (ej. 1500.50).");
            }
        }
    }
}

