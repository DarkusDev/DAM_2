package EjClase.MensajesSimples;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class Cliente {

	static Socket cliente;
	static int iPuerto = 20000;
	static Writer wr = null;
	static InputStream iStr = null;
	static InputStreamReader riStr = null;
	static BufferedReader briStr = null;
	static Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		try {
			cliente = new Socket("127.0.0.1", 20000);
		} catch (UnknownHostException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
// Activa flujo para lectura de informacion
		try {
			iStr = cliente.getInputStream();
		} catch (IOException e) {
			e.printStackTrace();
		}
		riStr = new InputStreamReader(iStr);
		briStr = new BufferedReader(riStr);
		String devolucionServidorString = "";
		try {
			wr = new OutputStreamWriter(cliente.getOutputStream(), "UTF-8");
			
			while(true) {
				System.out.println("Introduce lo que quieras mandar al servidor: ");
				String linea = sc.nextLine();
				wr.write(linea + "\n");
				wr.flush();
				
				if (linea.equalsIgnoreCase("fin")) {
			        break;
			    }

			    // El servidor responde siempre con 2 líneas
			    for (int i = 0; i < 2; i++) {
			        String respuesta = briStr.readLine();
			        if (respuesta == null) {   // el servidor cerró
			            return;
			        }
			        System.out.println(respuesta);
			    }
			}
			
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}
}
