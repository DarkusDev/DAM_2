package EjRepaso;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;
import java.util.Scanner;

public class NavegadorConsola {

	static String sIp = "";
	static String sUsu = "";
	static String sPass = "";
	static Socket cliente;
	static int iPuerto = 80;
	static Writer wr = null;
	static InputStream iStr = null;
	static InputStreamReader riStr = null;
	static BufferedReader briStr = null;
	
	public static void main (String [] args)
	{
		Scanner sc = new Scanner(System.in);
		System.out.println("Introduce la pagina que quieras consultar: ");
		String paginaLeer = sc.nextLine();
		// IP del servidor. Suponemos servidor en el mismo equipo
		sIp = "127.0.0.1";		 
		
		// Estableciendo las conexiones con el servidor http
		EstabCon();			
		LeerListado(paginaLeer);	// Pide la pagina pasada por parametro
	}

	// Establece conexion con el servidor http
	static public void EstabCon()
	{
		try {
			cliente = new Socket(sIp,iPuerto);
			iStr = cliente.getInputStream();
			riStr = new InputStreamReader(iStr);
			briStr = new BufferedReader(riStr);
			wr = new OutputStreamWriter (cliente.getOutputStream(), "UTF-8");
		} catch (IOException e) {
			System.out.println("Servidor http " + sIp + " no accesible");
		}
	}
	
	// Lectura del listado en el servidor
	static public void LeerListado(String sPagina) {
	    if (!sPagina.startsWith("/")) {
	        sPagina = "/" + sPagina;
	    }
	    try {
	        wr.write("GET " + sPagina + " HTTP/1.1\r\n"
	               + "Host: localhost\r\n"
	               + "Connection: close\r\n"
	               + "\r\n");
	        wr.flush();

	        String sInfo;
	        while ((sInfo = briStr.readLine()) != null) {
	            System.out.println(sInfo);
	        }
	        cliente.close();
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}
}
