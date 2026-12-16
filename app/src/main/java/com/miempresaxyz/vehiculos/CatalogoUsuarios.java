package com.miempresaxyz.vehiculos;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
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

public class CatalogoUsuarios extends AppCompatActivity {

    EditText nom, ape, login, clave1, clave2;
    Spinner tipo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_catalogo_usuarios);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nom = findViewById(R.id.edtNombres);
        ape = findViewById(R.id.edtApellidos);
        login = findViewById(R.id.edtLogin);
        clave1 = findViewById(R.id.edtClave1);
        clave2 = findViewById(R.id.edtClave2);
        tipo = findViewById(R.id.spnTipo);

        // Filtro para permitir solo letras (y espacios)
        InputFilter soloLetrasFilter = new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                for (int i = start; i < end; i++) {
                    if (!Character.isLetter(source.charAt(i)) && !Character.isSpaceChar(source.charAt(i))) {
                        return "";
                    }
                }
                return null;
            }
        };

        // Filtro para permitir solo letras y números
        InputFilter letrasNumerosFilter = new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                for (int i = start; i < end; i++) {
                    if (!Character.isLetterOrDigit(source.charAt(i))) {
                        return "";
                    }
                }
                return null;
            }
        };

        // Nombre y Apellido: Solo letras + Mayúsculas
        nom.setFilters(new InputFilter[]{soloLetrasFilter, new InputFilter.AllCaps()});
        ape.setFilters(new InputFilter[]{soloLetrasFilter, new InputFilter.AllCaps()});
        
        // Login: Letras y números + Mayúsculas
        login.setFilters(new InputFilter[]{letrasNumerosFilter, new InputFilter.AllCaps()});

        ArrayAdapter<CharSequence> adaptadorTipo =
                ArrayAdapter.createFromResource(this, R.array.opc_tipo_usuario, android.R.layout.simple_spinner_item);
        adaptadorTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tipo.setAdapter(adaptadorTipo);
    }

    public String convertirSHA256(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void almacenaUsuario(View v) {
        JSONArray jsaArreglo;

        // Se crea el archivo dentro del dispositivo
        SharedPreferences shp = getSharedPreferences("usuariosVehiculos", Context.MODE_PRIVATE);
        // Se lee el catálogo de usuarios existente, y si no hay, se carga un cero
        String catalogoActual = shp.getString("Catalogo_Usuarios", "0");

        try {
            String txtNom = nom.getText().toString().trim();
            String txtApe = ape.getText().toString().trim();
            String txtLogin = login.getText().toString().trim();
            String txtClave1 = clave1.getText().toString();
            String txtClave2 = clave2.getText().toString();
            String txtTipo = tipo.getSelectedItem().toString();

            if (txtNom.isEmpty() || txtApe.isEmpty() || txtLogin.isEmpty() || txtClave1.isEmpty() || txtClave2.isEmpty()) {
                Toast.makeText(this, getString(R.string.msg_error_campos_obligatorios), Toast.LENGTH_LONG).show();
                return;
            }

            if (txtTipo.contains("Seleccione")) {
                Toast.makeText(this, getString(R.string.msg_error_seleccione_opcion), Toast.LENGTH_LONG).show();
                return;
            }

            if (!txtClave1.equals(txtClave2)) {
                Toast.makeText(this, getString(R.string.msg_error_password_no_coincide), Toast.LENGTH_LONG).show();
                return;
            }
            // NO hay usuarios dentro del archivo, se crea el primero
            if (catalogoActual.equals("0")) jsaArreglo = new JSONArray();
            else jsaArreglo = new JSONArray(catalogoActual);

            for (int i = 0; i < jsaArreglo.length(); i++) {
                JSONObject u = jsaArreglo.getJSONObject(i);
                if (txtLogin.equals(u.getString("login"))) {
                    Toast.makeText(this, getString(R.string.msg_error_login_existe), Toast.LENGTH_LONG).show();
                    return;
                }
            }
            String claveCifrada = convertirSHA256(txtClave1);

            // Se agrega el usuario de la pantalla dentro del arreglo JSON
            JSONObject obj = new JSONObject();
            obj.put("nombres", txtNom);
            obj.put("apellidos", txtApe);
            obj.put("login", txtLogin);
            obj.put("clave", claveCifrada);
            obj.put("tipo", txtTipo);
            jsaArreglo.put(obj);

            // Se guarda el arreglo JSON en formato cadena, dentro del archivo
            SharedPreferences.Editor edt = shp.edit();
            edt.putString("Catalogo_Usuarios", jsaArreglo.toString(0));
            // Se guardan los cambios de forma permanente
            edt.apply();

            Toast.makeText(this, "USUARIO ALMACENADO EXITOSAMENTE!", Toast.LENGTH_LONG).show();
            limpiaPantalla(null);

        } catch (Exception e) {
            Toast.makeText(this, "ERROR PROCESANDO ARCHIVO->" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void limpiaPantalla(View v) {
        nom.setText("");
        ape.setText("");
        login.setText("");
        clave1.setText("");
        clave2.setText("");
        tipo.setSelection(0);
    }

    public void salirMenu(View v) {
        Intent menu   = new Intent(this, MainActivity.class);
        startActivity(menu);
    }
}