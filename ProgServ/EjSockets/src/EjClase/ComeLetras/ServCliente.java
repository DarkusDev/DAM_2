package EjClase.ComeLetras;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;
import java.util.ArrayList;

public class ServCliente extends Thread {
	private Socket miSock;
	private ArrayList<String> listaLetras;
	private Monitor monitor;

	public ServCliente(Socket miSock, Monitor monitor) {
		this.miSock = miSock;
		this.monitor = monitor;
	}

	@Override
	public void run() {
	    try {
	        BufferedReader briStr = new BufferedReader(
	                new InputStreamReader(miSock.getInputStream(), "UTF-8"));
	        Writer wr = new OutputStreamWriter(miSock.getOutputStream(), "UTF-8");

	        String linea;
	        while ((linea = briStr.readLine()) != null) {
	        	
	        	if (monitor.comprobarLista()) {
	                wr.write("FINALIZASTE\n");
	                wr.flush();
	                break;
	            }
	        	
	            if (monitor.comerLetra(linea)) {
	                wr.write("Acertaste\n");
	                if (monitor.comprobarLista()) {
	                    wr.write("FINALIZASTE\n");
	                    wr.flush();
	                    break;
	                }
	            } else {
	                wr.write("Fallaste\n");
	            }
	            wr.flush();
	        }

	        miSock.close();
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}
}