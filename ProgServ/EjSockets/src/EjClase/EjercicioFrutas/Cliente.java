package EjClase.EjercicioFrutas;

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
				if(briStr.readLine().equalsIgnoreCase("fin")) {
					break;
				}
				System.out.println("Introduce la fruta que quieras comprobar: ");
				String linea = sc.nextLine();
				wr.write(linea + "\n");
				wr.flush();
				
				System.out.println(briStr.readLine());
			}
			
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}
}
