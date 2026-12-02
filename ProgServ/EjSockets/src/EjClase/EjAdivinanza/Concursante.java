package EjClase.EjAdivinanza;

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

public class Concursante {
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
			
			boolean terminado = false;

			while (!terminado) {
				
			    System.out.println("Introduce un numero: ");
			    String linea = sc.nextLine();
			    wr.write(linea + "\n");
			    wr.flush();

			    boolean finTurno = false;
			    while (!finTurno) {
			        String respuesta = briStr.readLine();

			        if (respuesta == null || respuesta.equalsIgnoreCase("acertaste")) {
			        	System.out.println(respuesta);
			            terminado = true;     // el servidor ha terminado
			            finTurno = true;
			        } else if (respuesta.equalsIgnoreCase("mayor") || respuesta.equalsIgnoreCase("menor")) {
			        	System.out.println(respuesta);
			            finTurno = true;      // turno acabado, pedir otra fruta
			        } else {
			            System.out.println(respuesta);
			            
			        }
			    }
			}
			cliente.close();
			
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}
}
