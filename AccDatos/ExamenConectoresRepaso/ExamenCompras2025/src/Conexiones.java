import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Datos de conexión a la base de datos del examen. Cambia aquí la URL, el usuario y la clave
 * para que coincidan con tu instalación (XAMPP: root sin clave).
 */
public class Conexiones {

    // ---- MySQL (XAMPP) ----
    public static final String MYSQL_URL = "jdbc:mysql://localhost/compras2025";
    public static final String MYSQL_USUARIO = "root";
    public static final String MYSQL_CLAVE = "";

    public static Connection mysql() throws SQLException {
        return DriverManager.getConnection(MYSQL_URL, MYSQL_USUARIO, MYSQL_CLAVE);
    }
}
