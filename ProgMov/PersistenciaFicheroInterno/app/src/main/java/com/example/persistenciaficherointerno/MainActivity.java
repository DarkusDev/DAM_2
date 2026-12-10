package com.example.persistenciaficherointerno;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class MainActivity extends AppCompatActivity {

    private TextView tvRuta;
    private EditText etTExto;

    private Button btnGuardar;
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

        tvRuta = findViewById(R.id.tvRuta);
        etTExto = findViewById(R.id.etTexto);
        btnGuardar = findViewById(R.id.btnGuardar);

        File fichero = new File(getFilesDir(), "notas.txt");

        if(fichero.exists()){
            try {
                InputStreamReader archivo = new InputStreamReader(openFileInput(fichero.getName()));
                BufferedReader br = new BufferedReader(archivo);
                String linea = br.readLine();
                String todo = "";

                tvRuta.setText(fichero.getPath());

                while((linea != null)){
                    todo += linea + "\n";
                    linea = br.readLine();
                }

                br.close();
                archivo.close();
                etTExto.setText(todo);
            } catch (IOException e) {
                Log.e("Error", e.getMessage());
                throw new RuntimeException(e);
            }
        }


        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    OutputStreamWriter archivo = new OutputStreamWriter(openFileOutput("notas.txt", MODE_PRIVATE));
                    archivo.write(etTExto.getText().toString());
                    archivo.flush();
                    archivo.close();
                    Toast.makeText(getApplicationContext(), "Datos guardados", Toast.LENGTH_LONG).show();
                } catch (IOException e) {
                    Toast.makeText(getApplicationContext(), "Error de escritura: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    throw new RuntimeException(e);
                }
            }
        });
    }
}