package EjClase.ComeLetras;

import java.util.ArrayList;
import java.util.Scanner;


public class Monitor {
	private ArrayList<String> listaLetras = new ArrayList<>();
	private String[] abecedario = {
		    "A", "B", "C", "D", "E", "F", "G", "H", "I",
		    "J", "K", "L", "M", "N", "Ñ", "O", "P", "Q",
		    "R", "S", "T", "U", "V", "W", "X", "Y", "Z"
		};

	
	public synchronized void CrearArrayList() {
		for (String letra : abecedario) {
			int probabilidad = probabilidades();
			if(probabilidad > 35) {
				if(listaLetras.size() < 10) {
					listaLetras.add(letra);
				}
				
			}
		}
	}
	
	public synchronized ArrayList<String> getListaLetras(){
		return listaLetras;
	}
	
	public synchronized boolean comerLetra(String letra) {
	    return listaLetras.remove(letra.trim().toUpperCase());
	}
	
	public synchronized boolean comprobarLista() {
	    return listaLetras.isEmpty();
	}
	
	public int probabilidades() {
		return (int) (Math.random() * 100);
	}

}