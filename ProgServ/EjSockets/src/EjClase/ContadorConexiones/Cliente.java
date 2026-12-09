package EjClase.ContadorConexiones;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;

public class Cliente {
	static int iPuerto = 20000;

	public static void main(String[] args) {
		try (Socket cliente = new Socket("127.0.0.1", iPuerto)) {
			BufferedReader briStr = new BufferedReader(
					new InputStreamReader(cliente.getInputStream(), "UTF-8"));
			Writer wr = new OutputStreamWriter(cliente.getOutputStream(), "UTF-8");

			//Recibe su número de conexión
			String numConexion = briStr.readLine();
			System.out.println("Eres el cliente número " + numConexion);

			//Recibe los 5 números y los va sumando
			int suma = 0;
			for (int i = 0; i < 5; i++) {
				int n = Integer.parseInt(briStr.readLine());
				System.out.println("Número recibido: " + n);
				suma += n;
			}

			//Envía la suma al servidor
			System.out.println("Suma total: " + suma);
			wr.write(suma + "\n");
			wr.flush();

		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}