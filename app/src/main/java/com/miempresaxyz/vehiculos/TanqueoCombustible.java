package com.miempresaxyz.vehiculos;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

public class TanqueoCombustible extends AppCompatActivity {
    Spinner marca, modelo;
    EditText kmAnterior, kmActual;
    TextView kmRecorridos, resultado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tanqueo_combustible);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        marca = findViewById(R.id.spnMarca);
        modelo = findViewById(R.id.spnModelo);
        kmAnterior = findViewById(R.id.edtKmAnterior);
        kmActual = findViewById(R.id.edtKmActual);
        kmRecorridos = findViewById(R.id.txvKmRecorridos);
        resultado = findViewById(R.id.txvResultado);

        ArrayAdapter<CharSequence> adapMarcas =
                ArrayAdapter.createFromResource(this, R.array.opc_marcas, android.R.layout.simple_spinner_item);
        adapMarcas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        marca.setAdapter(adapMarcas);

        ArrayAdapter<CharSequence> adapModelos =
                ArrayAdapter.createFromResource(this, R.array.opc_modelos, android.R.layout.simple_spinner_item);
        adapModelos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modelo.setAdapter(adapModelos);
    }
    public void calcularTanqueo(View v) {
        try {
            String txtMarca = marca.getSelectedItem().toString();
            String txtModelo = modelo.getSelectedItem().toString();

            if (txtMarca.contains("Seleccione") || txtModelo.contains("Seleccione")) {
                Toast.makeText(this, getString(R.string.msg_error_seleccione_opcion), Toast.LENGTH_LONG).show();
                return;
            }

            if (kmAnterior.getText().toString().trim().isEmpty() || kmActual.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, getString(R.string.msg_error_campos_obligatorios), Toast.LENGTH_LONG).show();
                return;
            }

            int nAnterior = Integer.parseInt(kmAnterior.getText().toString());
            int nActual = Integer.parseInt(kmActual.getText().toString());

            if (nActual < nAnterior) {
                Toast.makeText(this, getString(R.string.msg_error_km_actual_menor), Toast.LENGTH_LONG).show();
                return;
            }

            int recorridos = nActual - nAnterior;
            kmRecorridos.setText(String.valueOf(recorridos));

            SharedPreferences shp = getSharedPreferences("consumosVehiculos", Context.MODE_PRIVATE);
            String catalogo = shp.getString("Catalogo_Consumos", "0");

            if (catalogo.equals("0")) {
                Toast.makeText(this, getString(R.string.msg_error_no_catalogo_consumos), Toast.LENGTH_LONG).show();
                return;
            }

            JSONArray jsa = new JSONArray(catalogo);

            boolean encontrado = false;
            int rangoMin = 0;
            int rangoMax = 0;

            for (int i = 0; i < jsa.length(); i++) {
                JSONObject obj = jsa.getJSONObject(i);

                if (txtMarca.equals(obj.getString("marca")) &&
                        txtModelo.equals(obj.getString("modelo"))) {
                    rangoMin = obj.getInt("kmMin");
                    rangoMax = obj.getInt("kmMax");
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                Toast.makeText(this, getString(R.string.msg_error_no_rango_marca_modelo), Toast.LENGTH_LONG).show();
                return;
            }

            if (recorridos >= rangoMin && recorridos <= rangoMax) {
                resultado.setText(getString(R.string.msg_resultado_ok));
                resultado.setTextColor(Color.parseColor("#2E7D32")); // verde
            } else {
                resultado.setText(getString(R.string.msg_resultado_mal));
                resultado.setTextColor(Color.parseColor("#C62828")); // rojo
            }

        } catch (Exception e) {
            Toast.makeText(this, "ERROR CALCULANDO TANQUEO->" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void limpiar(View v) {
        marca.setSelection(0);
        modelo.setSelection(0);
        kmAnterior.setText("");
        kmActual.setText("");
        kmRecorridos.setText("");
        resultado.setText("");
        resultado.setTextColor(Color.BLACK);
    }

    public void salirMenu(View v) {
        Intent menu   = new Intent(this, MainActivity.class);
        startActivity(menu);
    }
}