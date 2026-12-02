package EjClase.EjAdivinanza;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Servidor {
	static ServerSocket servidor;
	static Socket conexion;
	static int iPuerto = 20000;
	static Writer wr = null;
	static InputStream iStr = null;
	static InputStreamReader riStr = null;
	static BufferedReader briStr = null;
	
	
	
	public static void main(String[] args) {
		
		try {
			servidor = new ServerSocket(iPuerto);
		} catch (IOException e) {
			e.printStackTrace();
		}
		System.out.println("Esperando conexion desde cliente");
		try {
			conexion = servidor.accept();
		} catch (IOException e) {
			e.printStackTrace();
		}
		System.out.println("Cliente conectado en " + conexion.getInetAddress());
//
		System.out.println("Cliente conectado en " + conexion.getInetAddress().getHostName());
		try {
// Activa flujo para lectura de informacion
			iStr = conexion.getInputStream();
			riStr = new InputStreamReader(iStr);
			briStr = new BufferedReader(riStr);
			wr = new OutputStreamWriter (conexion.getOutputStream(), "UTF-8");
			
			int numRandom = (int) (Math.random() * 100);
			int intentos = 0;
			String sLinea;
			boolean contiene = false;
			
			
				while((sLinea = briStr.readLine()) != null) {
					if(Integer.parseInt(sLinea) != numRandom) {
						if(Integer.parseInt(sLinea) < numRandom) {
							wr.write("Mayor" + "\n");
							wr.flush();
							intentos++;
						}else {
							wr.write("Menor" + "\n");
							wr.flush();
							intentos++;
						}
					}else {
						wr.write("Acertaste" + "\n");
						wr.flush();
						intentos++;
						break;
					}
				}
			
			
			
			
			
			wr.write("Despues de " + intentos + " intentos has acertado" + "\n");
			wr.write("fin" + "\n");
			wr.flush();
			
			
			System.out.println("Cliente desconectado" + "\n");
			
			//System.out.println("Despues de 3 intentos has acertado: " + aciertos + "/3");
			//System.out.println("Cliente desconectado");
			conexion.close();
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
