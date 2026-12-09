package EjClase.ContadorConexiones;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;

public class ServCliente extends Thread {
	private Socket miSock;
	private int numCliente;
	private Monitor monitor;

	public ServCliente(Socket miSock, int numCliente, Monitor monitor) {
		this.miSock = miSock;
		this.numCliente = numCliente;
		this.monitor = monitor;
	}

	@Override
	public void run() {
		try {
			BufferedReader briStr = new BufferedReader(
					new InputStreamReader(miSock.getInputStream(), "UTF-8"));
			Writer wr = new OutputStreamWriter(miSock.getOutputStream(), "UTF-8");

			//Le dice al cliente qué número de conexión es
			wr.write(numCliente + "\n");
			wr.flush();

			//Pide 5 números por consola y se los envía
			int[] numeros = monitor.pedirNumeros(numCliente);
			for (int n : numeros) {
				wr.write(n + "\n");
			}
			wr.flush();

			//Espera la suma que calcula el cliente
			String suma = briStr.readLine();
			System.out.println("El cliente " + numCliente + " dice que la suma es: " + suma);

			miSock.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}