package EjClase.ComeLetras;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {
	static int iPuerto = 20000;

	public static void main(String[] args) {
		Monitor monitor = new Monitor();

		try (ServerSocket servidor = new ServerSocket(iPuerto)) {
			System.out.println("Esperando conexiones de clientes...");
			monitor.CrearArrayList();
			while (true) {
				Socket conexion = servidor.accept();
				
				System.out.println("Cliente conectado desde " + conexion.getInetAddress());

				ServCliente hilo = new ServCliente(conexion, monitor);
				hilo.start();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}