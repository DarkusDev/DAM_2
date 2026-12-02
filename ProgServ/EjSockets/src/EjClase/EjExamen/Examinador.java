package EjClase.EjExamen;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Examinador {
	static ServerSocket servidor;
	static Socket conexion;
	static int iPuerto = 20000;
	static Writer wr = null;
	static InputStream iStr = null;
	static InputStreamReader riStr = null;
	static BufferedReader briStr = null;
	
	
	
	public static void main(String[] args) {
		
		String[] preguntas = {
				"Elementos de los que esta compuesto un byte",
				"Nombre del metodo que inicia un programa java",
				"Interfaz de la que hereda ArrayList",
				"Tipo primitivo para almacenar un entero lo mas grande posible",
				"Clase para arrancar un servidor de sockets",
				"Tipo de sockets que no pierden la conexion"
				};
		
		String[] respuestas = {
				"bit",
				"main",
				"List",
				"long",
				"ServerSocket",
				"TCP"
				};
		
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
			int posicion;
			ArrayList<Integer> listaAciertos = new ArrayList<>();
			
			while(intentos > 0) {
				posicion = NumRandom(listaAciertos);
				listaAciertos.add(posicion);
				wr.write(preguntas[posicion] + "\n");
				wr.flush();
				
				while((sLinea = briStr.readLine()) != null) {
					
					contiene = false;

					if(sLinea.equalsIgnoreCase(respuestas[posicion])) {
						contiene = true;
					}
					
					if(contiene) {
						wr.write("Acertaste!" + "\n");
						aciertos++;
						listaAciertos.add(posicion);
					}else {
						wr.write("Fallaste!" + "\n");
						//System.out.println("Intentos: " + intentos);
					}
					intentos--;
					
					if (intentos > 0) {
				        wr.write("ok\n");            // sigue el examen
				        wr.flush();
				    }
					break;
					
				}
			}
			
			wr.write("Despues de 3 intentos has acertado: " + aciertos + "/3" + "\n");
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
	
	public static int NumRandom(ArrayList<Integer> lista) {
		int devolucion = 0;
		devolucion = (int) (Math.random() * 6);
		
		for(int i : lista) {
			if(devolucion == i) {
				NumRandom(lista);
			}
		}
		return devolucion;
	}
}
