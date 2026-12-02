package com.example.sharedpreferencesbanco;

import android.content.Context;import android.content.SharedPreferences;import android.os.Bundle;
import android.view.View;
import android.widget.Button;import android.widget.EditText;import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvSaldo;
    private TextView tvUltimoMovimiento;

    private EditText etMovimiento;
    private Button btGuardarMovimiento;

    SharedPreferences preferences;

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

        tvSaldo = findViewById(R.id.tvSaldo);
        tvUltimoMovimiento = findViewById(R.id.tvUltimoMovimiento);
        etMovimiento = findViewById(R.id.etCantidad);
        btGuardarMovimiento = findViewById(R.id.btGuardarMovimiento);

        preferences = this.getSharedPreferences("datos", Context.MODE_PRIVATE);

        String saldo = preferences.getString("saldo", "100");
        String ultimoMovimiento = preferences.getString("ultimoMovimiento", "no hay ningun movimiento");
        etMovimiento.setHint("Introduce cantidad");
        tvSaldo.setText(saldo);
        tvUltimoMovimiento.setText(ultimoMovimiento);

        btGuardarMovimiento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = preferences.edit();

                editor.putString("saldo", Integer.parseInt(etMovimiento.getText().toString()) + Integer.parseInt(tvSaldo.getText().toString()) + "");
                editor.putString("ultimoMovimiento", etMovimiento.getText().toString());
                tvUltimoMovimiento.setText(etMovimiento.getText().toString() + "");
                tvSaldo.setText(Integer.parseInt(etMovimiento.getText().toString()) + Integer.parseInt(tvSaldo.getText().toString()) + "");
                editor.apply();
            }
        });
    }
}