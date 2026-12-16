package com.miempresaxyz.vehiculos;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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

public class CatalogoConsumo extends AppCompatActivity {

    Spinner marca, modelo;
    EditText kmMin, kmMax;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_catalogo_consumo);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        marca = findViewById(R.id.spnMarca);
        modelo = findViewById(R.id.spnModelo);
        kmMin = findViewById(R.id.edtKmMin);
        kmMax = findViewById(R.id.edtKmMax);

        ArrayAdapter<CharSequence> adapMarcas =
                ArrayAdapter.createFromResource(this, R.array.opc_marcas, android.R.layout.simple_spinner_item);
        adapMarcas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        marca.setAdapter(adapMarcas);

        ArrayAdapter<CharSequence> adapModelos =
                ArrayAdapter.createFromResource(this, R.array.opc_modelos, android.R.layout.simple_spinner_item);
        adapModelos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modelo.setAdapter(adapModelos);
    }

    public void guardarConsumo(View v) {
        try {
            String txtMarca = marca.getSelectedItem().toString();
            String txtModelo = modelo.getSelectedItem().toString();

            if (txtMarca.contains("Seleccione") || txtModelo.contains("Seleccione")) {
                Toast.makeText(this, getString(R.string.msg_error_seleccione_opcion), Toast.LENGTH_LONG).show();
                return;
            }

            if (kmMin.getText().toString().trim().isEmpty() || kmMax.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, getString(R.string.msg_error_campos_obligatorios), Toast.LENGTH_LONG).show();
                return;
            }

            int nMin = Integer.parseInt(kmMin.getText().toString());
            int nMax = Integer.parseInt(kmMax.getText().toString());

            if (nMin > nMax) {
                Toast.makeText(this, getString(R.string.msg_error_porcentajes), Toast.LENGTH_LONG).show();
                return;
            }

            SharedPreferences shp = getSharedPreferences("consumosVehiculos", Context.MODE_PRIVATE);
            String catalogoActual = shp.getString("Catalogo_Consumos", "0");

            JSONArray jsa;
            if (catalogoActual.equals("0")) jsa = new JSONArray();
            else jsa = new JSONArray(catalogoActual);

            for (int i = 0; i < jsa.length(); i++) {
                JSONObject c = jsa.getJSONObject(i);
                if (txtMarca.equals(c.getString("marca")) && txtModelo.equals(c.getString("modelo"))) {
                    Toast.makeText(this, "ERROR: ya existe consumo para esa marca y modelo", Toast.LENGTH_LONG).show();
                    return;
                }
            }

            JSONObject obj = new JSONObject();
            obj.put("marca", txtMarca);
            obj.put("modelo", txtModelo);
            obj.put("kmMin", nMin);
            obj.put("kmMax", nMax);
            jsa.put(obj);

            SharedPreferences.Editor edt = shp.edit();
            edt.putString("Catalogo_Consumos", jsa.toString(0));
            edt.apply();

            Toast.makeText(this, getString(R.string.msg_consumo_guardado), Toast.LENGTH_LONG).show();
            limpiar(null);

        } catch (Exception e) {
            Toast.makeText(this, "ERROR GUARDANDO CONSUMO->" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void limpiar(View v) {
        marca.setSelection(0);
        modelo.setSelection(0);
        kmMin.setText("");
        kmMax.setText("");
    }

    public void salirMenu(View v) {
        Intent menu   = new Intent(this, MainActivity.class);
        startActivity(menu);
    }
}