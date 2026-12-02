package EjClase.EjercicioFrutas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.io.Writer;

public class Servidor {
	static String[] listaFruta = new String[] {"Manzana", "Pera", "Platano", "Uva", "Melocoton"};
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
			
			int intentos = 3;
			int aciertos = 0;
			String sLinea;
			boolean contiene = false;
			ArrayList<String> listaAciertos = new ArrayList<>();
			
			while((sLinea = briStr.readLine()) != null) {
				
				contiene = false;
				for(String fruta : listaFruta) {
					if(sLinea.equalsIgnoreCase(fruta) && !ComprobarAciertos(sLinea, listaAciertos)) {
						contiene = true;
						break;
					}
				}
				
				if(contiene) {
					wr.write("Acertaste!" + "\n");
					aciertos++;
					listaAciertos.add(sLinea);
				}else {
					wr.write("Fallaste!" + "\n");
					//System.out.println("Intentos: " + intentos);
				}
				intentos--;
				
				if(intentos == 0) {
					wr.write("Despues de 3 intentos has acertado: " + aciertos + "/3" + "\n");
					wr.write("fin" + "\n");
					wr.flush();
					break;
					
				}
				
				wr.write("ok" + "\n");
				wr.flush();
				
			}
			
			
			System.out.println("Cliente desconectado" + "\n");
			
			//System.out.println("Despues de 3 intentos has acertado: " + aciertos + "/3");
			//System.out.println("Cliente desconectado");
			conexion.close();
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static boolean ComprobarAciertos(String linea, ArrayList<String> lista) {
		boolean devolucion = false;
		for(String e : lista) {
			if(linea.equalsIgnoreCase(e)) {
				devolucion = true;
			}
		}
		return devolucion;
	}
}
