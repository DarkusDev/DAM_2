package com.example.sharedpreferenceslistacompra;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText etArticulo;
    private Button btnAnnadir;
    private Button btnFinalizar;
    private static ListView lvArticulos;

    private static ArrayList<String> listaCompra;
    private static Adaptador adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etArticulo=(EditText)findViewById(R.id.etArticulo);
        lvArticulos=(ListView) findViewById(R.id.lvArticulos);
        btnAnnadir = findViewById(R.id.bAnnadir);
        btnFinalizar = findViewById(R.id.bFinalizar);
        listaCompra=new ArrayList<String>();
        adaptador=new Adaptador(getApplicationContext(), listaCompra);
        recuperar();

        btnAnnadir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!etArticulo.getText().toString().equals("")){
                    String articulo = etArticulo.getText().toString();
                    listaCompra.add(articulo);
                    Toast.makeText(getApplicationContext(), "Articulo añadido", Toast.LENGTH_LONG).show();
                    dibujar();
                }
                else{
                    Toast.makeText(getApplicationContext(), "Debes introducir un articulo", Toast.LENGTH_LONG).show();
                }
            }
        });

        btnFinalizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                grabar();
                finish();
            }
        });

    }

    public void incorporar(View v){
        if(!etArticulo.getText().toString().equals("")){
            String articulo=etArticulo.getText().toString();
            listaCompra.add(articulo);
            Toast.makeText(this, "Articulo incorporado", Toast.LENGTH_LONG).show();
            etArticulo.setText("");
            dibujar();
        }


    }

    public void finalizar(View v){
        grabar();
        finish();
    }

    public void grabar() {
        SharedPreferences preferencias=getSharedPreferences("ficheroListaCompra", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor=preferencias.edit();
        for(int i=0; i<this.listaCompra.size(); i++)
            editor.putString("listaCompra"+i, listaCompra.get(i));
        editor.putInt("tam", listaCompra.size());
        editor.apply();
        Toast.makeText(this,"Datos grabados", Toast.LENGTH_LONG).show();
    }

    public void recuperar() {
        String cadenaListaCompra="";
        SharedPreferences prefe=getSharedPreferences("ficheroListaCompra", Context.MODE_PRIVATE); //Se debe almacenar en algún sitio en un fichero "ficherolistaCompra.xml"
        int tamanio=prefe.getInt("tam", 0);
        for(int i=0; i<tamanio; i++) {
            listaCompra.add(prefe.getString("listaCompra" + i, ""));
        }
        if(tamanio==0){ /*No hacer nada */}
        else {
            dibujar();
        }
    }

    private static void dibujar() {
        lvArticulos.setAdapter(adaptador);
        adaptador.notifyDataSetChanged();

    }

    public static void eliminar(int i) {
        listaCompra.remove(i);
        dibujar();

        new AlertDialog.Builder(lvArticulos.getContext())
                .setIcon(R.drawable.eliminar30)
                .setTitle("Eliminar dato")
                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        listaCompra.remove(i);
                        dibujar();
                        Toast.makeText(lvArticulos.getContext(),"Dato eliminado", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    public static void actualizar(int i){
        EditText edt = new EditText(lvArticulos.getContext());
        edt.setText(listaCompra.get(i));

        new AlertDialog.Builder(edt.getContext())
                .setIcon(R.drawable.editar30)
                .setTitle("Actualizar dato")
                .setView(edt)
                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        listaCompra.set(i, edt.getText().toString());
                        dibujar();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
















