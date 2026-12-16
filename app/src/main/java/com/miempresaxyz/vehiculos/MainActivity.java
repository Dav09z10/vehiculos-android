package com.miempresaxyz.vehiculos;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    TextView usuarioConectado;
    String loginActivo = "";
    String tipoActivo = "";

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

        usuarioConectado = findViewById(R.id.txvUsuarioConectado);

        loginActivo = getIntent().getStringExtra("login");
        tipoActivo = getIntent().getStringExtra("tipo");

        SharedPreferences session = getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE);
        
        if (loginActivo == null) {
            loginActivo = session.getString("login", "Anonimo");
            tipoActivo = session.getString("tipo", "");
        } else {
            SharedPreferences.Editor editor = session.edit();
            editor.putString("login", loginActivo);
            editor.putString("tipo", tipoActivo);
            editor.apply();
        }
        usuarioConectado.setText("Usuario: " + loginActivo);
    }

    public void invocaUsuarios(View v) {
        if (!tipoActivo.equals("Administrador")) {
            Toast.makeText(this, getString(R.string.msg_error_acceso_denegado), Toast.LENGTH_LONG).show();
            return;
        }
        startActivity(new Intent(this, CatalogoUsuarios.class));
    }

    public void invocaConsumos(View v) {
        startActivity(new Intent(this, CatalogoConsumo.class));
    }

    public void invocaTanqueo(View v) {
        if (!tipoActivo.equals("Regular")) {
            Toast.makeText(this, getString(R.string.msg_error_acceso_denegado), Toast.LENGTH_LONG).show();
            return;
        }
        startActivity(new Intent(this, TanqueoCombustible.class));
    }

    public void salirApp(View v) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.dlg_salir_titulo))
               .setMessage(getString(R.string.dlg_salir_mensaje))
               .setCancelable(false)
               .setPositiveButton(getString(R.string.dlg_salir_btn_salir), (dialog, which) -> {
                   // Al salir definitivamente, limpiamos la sesión
                   getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE).edit().clear().apply();
                   finishAffinity();
               })
               .setNegativeButton(getString(R.string.dlg_salir_btn_quedarse), (dialog, which) -> dialog.cancel())
               .show();
    }
}