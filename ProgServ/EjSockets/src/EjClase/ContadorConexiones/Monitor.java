package EjClase.ContadorConexiones;

import java.util.Scanner;

public class Monitor {
	private int numConexiones = 0;
	private Scanner sc = new Scanner(System.in);

	
	public synchronized int nuevaConexion() {
		numConexiones++;
		return numConexiones;
	}

	
	public synchronized int[] pedirNumeros(int numCliente) {
		int[] numeros = new int[5];
		System.out.println("--- Números para el cliente " + numCliente + " ---");
		for (int i = 0; i < 5; i++) {
			boolean valido = false;
			while (!valido) {
				System.out.print("Número " + (i + 1) + ": ");
				try {
					numeros[i] = Integer.parseInt(sc.nextLine().trim());
					valido = true;
				} catch (NumberFormatException e) {
					System.out.println("Eso no es un número, prueba otra vez");
				}
			}
		}
		return numeros;
	}
}