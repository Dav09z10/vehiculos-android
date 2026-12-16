package com.miempresaxyz.vehiculos;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Login extends AppCompatActivity {

    EditText login, clave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        login = findViewById(R.id.edtLoginIngreso);
        clave = findViewById(R.id.edtClaveIngreso);
    }

    public String convertirSHA256(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuffer sb = new StringBuffer();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void ingresoSistema(View v) {
        JSONArray jsaArreglo;
        JSONObject jsoElemento;
        Intent intActDestino;

        boolean usuarioValido = false;
        String tipoUsuario = "";

        if (login.getText().toString().trim().isEmpty() || clave.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_error_campos_obligatorios), Toast.LENGTH_LONG).show();
            return;
        }

        SharedPreferences shp = getSharedPreferences("usuariosVehiculos", Context.MODE_PRIVATE);
        String catalogoUsuarios = shp.getString("Catalogo_Usuarios", "0");

        try {
            if (catalogoUsuarios.equals("0")) {
                Toast.makeText(this, getString(R.string.msg_error_login_clave), Toast.LENGTH_LONG).show();
                return;
            }

            jsaArreglo = new JSONArray(catalogoUsuarios);

            String cIngresada = convertirSHA256(clave.getText().toString());

            for (int i = 0; i < jsaArreglo.length(); i++) {
                jsoElemento = jsaArreglo.getJSONObject(i);

                if (login.getText().toString().equals(jsoElemento.getString("login")) &&
                        cIngresada.equals(jsoElemento.getString("clave"))) {
                    usuarioValido = true;

                    tipoUsuario = jsoElemento.getString("tipo");
                    break;
                }
            }

            if (usuarioValido) {
                Toast.makeText(this, "Bienvenido: " + login.getText().toString(), Toast.LENGTH_LONG).show();

                intActDestino = new Intent(this, MainActivity.class);
                intActDestino.putExtra("login", login.getText().toString());
                intActDestino.putExtra("tipo", tipoUsuario);
                startActivity(intActDestino);
            } else {
                Toast.makeText(this, getString(R.string.msg_error_login_clave), Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "ERROR PROCESANDO USUARIOS->" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void LimpiaPantalla(View v) {
        login.setText("");
        clave.setText("");
    }
}