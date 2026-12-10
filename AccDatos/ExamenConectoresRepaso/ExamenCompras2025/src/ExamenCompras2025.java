import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Examen Conectores 2025 (MySQL): gestión de compras sobre la base de datos compras2025.
 *
 * Tablas: articulos, inventario, pedidos y envios (script sql/compras2025.sql).
 *
 * Menú:
 *  1. Muestra los artículos disponibles, su stock y valor total del stock   (1p)
 *  2. Realizar un pedido (con transacciones)                                (3,5p)
 *       - se genera un pedido (1p) y un envío (1p)
 *       - el stock del artículo disminuye la cantidad indicada (1p)
 *       - solo se confirma si no hay ningún error; si lo hay, rollback (0,5p)
 *  3. Consultar un pedido y su envío
 *  4. Consultar los metadatos de la base de datos
 *  5. Salir
 */
public class ExamenCompras2025 {

    // Formato español: 456,00 (como en el ejemplo del enunciado)
    private static final DecimalFormat DINERO =
            new DecimalFormat("0.00", new DecimalFormatSymbols(Locale.forLanguageTag("es-ES")));

    // Días que se tarda en enviar un pedido desde que se hace
    private static final int DIAS_ENVIO = 2;

    public static void main(String[] args) {
        boolean menuActivo = true;

        while (menuActivo) {
            int opcion = menu();

            switch (opcion) {
                case 1:
                    mostrarArticulos();
                    break;
                case 2:
                    realizarPedido();
                    break;
                case 3:
                    consultarPedido();
                    break;
                case 4:
                    consultarMetadatos();
                    break;
                case 5:
                    System.out.println("Saliendo...");
                    menuActivo = false;
                    break;
                default:
                    System.out.println("Opción no válida, introduce un número entre 1 y 5.");
                    break;
            }
        }
    }

    // =====================================================================
    // MENÚ (0,5p)
    // =====================================================================
    private static int menu() {
        String linea = "--------------------------------------------------------------------";
        System.out.println();
        System.out.println(linea);
        System.out.println("Gestión de compras");
        System.out.println(linea);
        System.out.println("1.Muestra los artículos disponibles, su stock y valor total del stock");
        System.out.println("2.Realizar un pedido");
        System.out.println("3.Consultar un pedido y su envío");
        System.out.println("4.Consultar los metadatos de la base de datos");
        System.out.println("5.Salir");
        System.out.println(linea);
        return Teclado.entero("Introduzca opción: ");
    }

    // =====================================================================
    // OPCIÓN 1: artículos, stock y valor total del stock (1p)
    // =====================================================================
    private static void mostrarArticulos() {
        String sql = "SELECT a.idArticulo, a.nombreArticulo, a.precio, i.stock, "
                + "(a.precio * i.stock) AS precioTotal "
                + "FROM articulos a JOIN inventario i ON a.idArticulo = i.idArticulo "
                + "ORDER BY a.idArticulo";

        try (Connection conexion = Conexiones.mysql();
             Statement sentencia = conexion.createStatement();
             ResultSet rs = sentencia.executeQuery(sql)) {

            String linea = "---------------------------------------------------------------------";
            System.out.println("Artículos disponibles:");
            System.out.printf("%-10s %-22s %10s %8s %14s%n",
                    "idarticulo", "nombrearticulo", "precio", "stock", "precioTotal");
            System.out.println(linea);

            double valorTotal = 0;
            while (rs.next()) {
                double precioTotal = rs.getDouble("precioTotal");
                System.out.printf("%10d %-22s %10s %8d %14s%n",
                        rs.getInt("idArticulo"),
                        rs.getString("nombreArticulo"),
                        DINERO.format(rs.getDouble("precio")),
                        rs.getInt("stock"),
                        DINERO.format(precioTotal));
                valorTotal += precioTotal;
            }

            System.out.println(linea);
            System.out.printf("Valor total del stock: %s%n", DINERO.format(valorTotal));

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    // =====================================================================
    // OPCIÓN 2: realizar un pedido usando transacciones (3,5p)
    // =====================================================================
    private static void realizarPedido() {
        // ---------- 1. Pedir los datos ----------
        int idArticulo = Teclado.entero("Id del artículo que desea pedir: ");
        int cantidad = Teclado.entero("Cantidad: ");
        String observaciones = Teclado.texto("Observaciones del envío (vacío = ninguna): ");

        if (cantidad <= 0) {
            System.out.println("NO SE REALIZA EL PEDIDO: la cantidad debe ser mayor que 0.");
            return;
        }

        try (Connection conexion = Conexiones.mysql()) {

            // ---------- 2. Comprobar que el artículo existe y hay stock ----------
            String nombre;
            double precio;
            int stock;
            String sqlArticulo = "SELECT a.nombreArticulo, a.precio, i.stock "
                    + "FROM articulos a JOIN inventario i ON a.idArticulo = i.idArticulo "
                    + "WHERE a.idArticulo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sqlArticulo)) {
                ps.setInt(1, idArticulo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.printf("NO SE REALIZA EL PEDIDO: el artículo %d no existe.%n", idArticulo);
                        return;
                    }
                    nombre = rs.getString("nombreArticulo");
                    precio = rs.getDouble("precio");
                    stock = rs.getInt("stock");
                }
            }

            if (cantidad > stock) {
                System.out.printf("NO SE REALIZA EL PEDIDO: solo quedan %d unidades de %s.%n", stock, nombre);
                return;
            }

            double precioTotal = precio * cantidad;
            Date fechaPedido = Date.valueOf(LocalDate.now());
            Date fechaEnvio = Date.valueOf(LocalDate.now().plusDays(DIAS_ENVIO));

            // ---------- 3. Transacción: pedido + envío + stock ----------
            conexion.setAutoCommit(false); // a partir de aquí nada es definitivo hasta el commit
            try {
                // a) Se genera el pedido (1p). idPedido es AUTO_INCREMENT: recuperamos la clave generada
                int idPedido;
                String sqlPedido = "INSERT INTO pedidos (idArticulo, cantidad, fechaPedido) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conexion.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idArticulo);
                    ps.setInt(2, cantidad);
                    ps.setDate(3, fechaPedido);
                    ps.executeUpdate();

                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("No se ha podido obtener el id del pedido generado.");
                        }
                        idPedido = claves.getInt(1);
                    }
                }

                // b) Se genera el envío del pedido (1p)
                String sqlEnvio = "INSERT INTO envios (idPedido, fechaEnvio, precioTotal, observaciones) "
                        + "VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conexion.prepareStatement(sqlEnvio)) {
                    ps.setInt(1, idPedido);
                    ps.setDate(2, fechaEnvio);
                    ps.setDouble(3, precioTotal);
                    if (observaciones.isEmpty()) {
                        ps.setNull(4, java.sql.Types.VARCHAR);
                    } else {
                        ps.setString(4, observaciones);
                    }
                    ps.executeUpdate();
                }

                // c) Disminuye el stock (1p). El "stock >= ?" evita dejar stock negativo
                //    si otro pedido se ha llevado las unidades mientras tanto.
                String sqlStock = "UPDATE inventario SET stock = stock - ? WHERE idArticulo = ? AND stock >= ?";
                try (PreparedStatement ps = conexion.prepareStatement(sqlStock)) {
                    ps.setInt(1, cantidad);
                    ps.setInt(2, idArticulo);
                    ps.setInt(3, cantidad);
                    int filas = ps.executeUpdate();
                    if (filas != 1) {
                        throw new SQLException("No hay stock suficiente para el artículo " + idArticulo + ".");
                    }
                }

                // d) Todo correcto: los cambios son definitivos (0,5p)
                conexion.commit();

                System.out.println("PEDIDO REALIZADO CORRECTAMENTE:");
                System.out.printf("  Id pedido   : %d%n", idPedido);
                System.out.printf("  Artículo    : %s x %d%n", nombre, cantidad);
                System.out.printf("  Precio total: %s%n", DINERO.format(precioTotal));
                System.out.printf("  Fecha envío : %s%n", fechaEnvio);

            } catch (SQLException e) {
                // Algo ha fallado: se deshace todo para que los datos sigan siendo coherentes (0,5p)
                conexion.rollback();
                System.out.println("ERROR EN EL PEDIDO: se deshacen todos los cambios (rollback).");
                mostrarError(e);
            } finally {
                conexion.setAutoCommit(true);
            }

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    // =====================================================================
    // OPCIÓN 3: consultar un pedido y su envío
    // =====================================================================
    private static void consultarPedido() {
        int idPedido = Teclado.entero("Id del pedido que desea consultar: ");

        // LEFT JOIN para que el pedido salga aunque (por algún motivo) no tuviera envío
        String sql = "SELECT p.idPedido, p.idArticulo, a.nombreArticulo, p.cantidad, p.fechaPedido, "
                + "e.fechaEnvio, e.precioTotal, e.observaciones "
                + "FROM pedidos p "
                + "JOIN articulos a ON p.idArticulo = a.idArticulo "
                + "LEFT JOIN envios e ON p.idPedido = e.idPedido "
                + "WHERE p.idPedido = ?";

        try (Connection conexion = Conexiones.mysql();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.printf("No existe ningún pedido con id %d.%n", idPedido);
                    return;
                }

                String linea = "======================================";
                System.out.println(linea);
                System.out.printf("PEDIDO: %d%n", rs.getInt("idPedido"));
                System.out.println(linea);
                System.out.printf("Artículo     : %d - %s%n", rs.getInt("idArticulo"), rs.getString("nombreArticulo"));
                System.out.printf("Cantidad     : %d%n", rs.getInt("cantidad"));
                System.out.printf("Fecha pedido : %s%n", rs.getDate("fechaPedido"));
                System.out.println("--------------------------------------");
                System.out.println("ENVÍO:");

                Date fechaEnvio = rs.getDate("fechaEnvio");
                double precioTotal = rs.getDouble("precioTotal");
                if (rs.wasNull()) {
                    System.out.println("  El pedido no tiene envío.");
                } else {
                    String observaciones = rs.getString("observaciones");
                    System.out.printf("Fecha envío  : %s%n", fechaEnvio);
                    System.out.printf("Precio total : %s%n", DINERO.format(precioTotal));
                    System.out.printf("Observaciones: %s%n", observaciones == null ? "(ninguna)" : observaciones);
                }
                System.out.println(linea);
            }

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    // =====================================================================
    // OPCIÓN 4: metadatos de la base de datos
    // =====================================================================
    private static void consultarMetadatos() {
        try (Connection conexion = Conexiones.mysql()) {
            DatabaseMetaData dbmd = conexion.getMetaData();
            String catalogo = conexion.getCatalog(); // MySQL: base de datos actual (compras2025)

            System.out.println("INFORMACIÓN SOBRE LA BASE DE DATOS:");
            System.out.println("===================================");
            System.out.printf("Nombre : %s %n", dbmd.getDatabaseProductName());
            System.out.printf("Versión: %s %n", dbmd.getDatabaseProductVersion());
            System.out.printf("Driver : %s %n", dbmd.getDriverName());
            System.out.printf("URL    : %s %n", dbmd.getURL());
            System.out.printf("Usuario: %s %n", dbmd.getUserName());
            System.out.println();

            String[] tipos = {"TABLE", "VIEW"};
            System.out.println("TABLAS Y VISTAS:");
            try (ResultSet tablas = dbmd.getTables(catalogo, null, null, tipos)) {
                while (tablas.next()) {
                    String nombreTabla = tablas.getString("TABLE_NAME");
                    System.out.printf("Tipo: %s - Catalogo: %s, Nombre: %s %n",
                            tablas.getString("TABLE_TYPE"), tablas.getString("TABLE_CAT"), nombreTabla);

                    // Columnas de cada tabla
                    try (ResultSet columnas = dbmd.getColumns(catalogo, null, nombreTabla, null)) {
                        while (columnas.next()) {
                            System.out.printf("   Columna: %s, Tipo: %s, Tamaño: %d, ¿Puede ser Nula:? %s%n",
                                    columnas.getString("COLUMN_NAME"),
                                    columnas.getString("TYPE_NAME"),
                                    columnas.getInt("COLUMN_SIZE"),
                                    columnas.getString("IS_NULLABLE"));
                        }
                    }

                    // Clave primaria
                    try (ResultSet pk = dbmd.getPrimaryKeys(catalogo, null, nombreTabla)) {
                        while (pk.next()) {
                            System.out.printf("   Clave primaria: %s%n", pk.getString("COLUMN_NAME"));
                        }
                    }

                    // Claves ajenas
                    try (ResultSet fk = dbmd.getImportedKeys(catalogo, null, nombreTabla)) {
                        while (fk.next()) {
                            System.out.printf("   Clave ajena: %s -> %s.%s%n",
                                    fk.getString("FKCOLUMN_NAME"),
                                    fk.getString("PKTABLE_NAME"),
                                    fk.getString("PKCOLUMN_NAME"));
                        }
                    }
                    System.out.println();
                }
            }

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    // ---------- Errores ----------

    private static void mostrarError(SQLException e) {
        System.out.println("HA OCURRIDO UNA EXCEPCIÓN:");
        System.out.printf("Mensaje   : %s%n", e.getMessage());
        System.out.printf("SQL estado: %s%n", e.getSQLState());
        System.out.printf("Cod error : %d%n", e.getErrorCode());
    }
}
