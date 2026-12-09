package EjClase.ComeLetras;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {
	static int iPuerto = 20000;

	public static void main(String[] args) {
		try (Socket cliente = new Socket("127.0.0.1", iPuerto)) {
			BufferedReader briStr = new BufferedReader(
					new InputStreamReader(cliente.getInputStream(), "UTF-8"));
			Writer wr = new OutputStreamWriter(cliente.getOutputStream(), "UTF-8");
			Scanner sc = new Scanner(System.in);
			int numVuelta = 0;
			
			while (numVuelta < 5) {
				System.out.println("Introduce una letra: ");
				wr.write(sc.nextLine() + "\n");
				wr.flush();
				String lineaString = briStr.readLine();
				if(lineaString.equals("FINALIZASTE")) {
					System.out.println("Finalizaste! Cliente desconectado");
					cliente.close();
				}else {
					System.out.println(lineaString);
				}
				numVuelta++;
			}
			
			System.out.println("Numero de intentros agotado");
			cliente.close();
			

		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}