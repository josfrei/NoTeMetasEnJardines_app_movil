package com.example.appmelocomoto.ui.Camarero_dos;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.appmelocomoto.databinding.FragmentCamareroDosBinding;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.appmelocomoto.VerComandas;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;


/**
 * Clase para la modificación de los rangos o tener los datos de rangos ideales.
 * Si baja de cierta humedad, o de nivel d eagua, o sube calor, o lo que sea, echa más agua o menos.
 */
public class Modificar_datos_fragment extends Fragment {

    private FragmentCamareroDosBinding binding;


    Button btnMenosHumAmb, btnMenosTemp, btnMenosHumTierra, btnMenosNivelAgua, btnCerrarGrifo;
    Button btnMasHumAmb, btnMasTemp, btnMasHumTierra, btnMasNivelAgua, btnAbrirGrifo;
    Button btnAceptar;

    TextView txtHumAmb, txtTemp, txtHumTierra, txtNivelAgua, txtGrifo;
    String API_URL = "http://dam2.colexio-karbo.com:6170/umbrales";
    String tokenUsuario = "5MaF6yxRHFPUjuprijfX0R72TEv2";

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentCamareroDosBinding.inflate(inflater, container, false);
        View root = binding.getRoot();


        btnMenosHumAmb = binding.btnMenosHumAmb;
        btnMenosHumTierra = binding.btnMenosHumTierra;
        btnMenosNivelAgua = binding.btnMenosNivAgua;
        btnMenosTemp = binding.btnMenosTemp;
        btnCerrarGrifo = binding.btnMenosRiego;

        btnMasHumTierra = binding.btnMasHumTierra;
        btnMasTemp = binding.btnMasTemp;
        btnMasNivelAgua = binding.btnMasNivAgua;
        btnMasHumAmb = binding.btnMasHumAmb;
        btnAbrirGrifo = binding.btnMasRiego;

        btnAceptar = binding.btnAceptarModRangos;

        txtHumAmb = binding.txtModDatoHumAmb;
        txtGrifo = binding.txtModDatoRiego;
        txtTemp = binding.txtModDatoTemp;
        txtNivelAgua = binding.txtModDatoNivAgua;
        txtHumTierra = binding.txtModDatoHumTierra;

        obtenerUmbrales();
        accionesBotones();

        return root;
    }


    private void accionesBotones() {
        btnMenosHumAmb.setOnClickListener(v -> disminuirDatos(txtHumAmb, 50, "%"));
        btnMenosHumTierra.setOnClickListener(v -> disminuirDatos(txtHumTierra, 50, "%"));
        btnMenosNivelAgua.setOnClickListener(v -> disminuirDatos(txtNivelAgua, 50, "%"));
        btnMenosTemp.setOnClickListener(v -> disminuirDatos(txtTemp, 1, "ºC"));
        btnCerrarGrifo.setOnClickListener(v -> disminuirDatos(txtGrifo, 45, ""));

        btnMasHumTierra.setOnClickListener(v -> aumentarDatos(txtHumTierra, 50, "%"));
        btnMasTemp.setOnClickListener(v -> aumentarDatos(txtTemp, 1, "ºC"));
        btnMasNivelAgua.setOnClickListener(v -> aumentarDatos(txtNivelAgua, 50, "%"));
        btnMasHumAmb.setOnClickListener(v -> aumentarDatos(txtHumAmb, 50, "%"));
        btnAbrirGrifo.setOnClickListener(v -> aumentarDatos(txtGrifo, 45, ""));

        btnAceptar.setOnClickListener(v -> aceptarCambios());
    }

    /**
     * Obtiene los umbrales deseados de firestore a traés de la api
     */
    private void obtenerUmbrales() {
        RequestQueue queue = Volley.newRequestQueue(getContext());
        String url = API_URL + "?id=" + tokenUsuario;  // Pasar el token como parámetro en la URL

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            if (response.getBoolean("success")) {
                                JSONObject umbrales = response.getJSONObject("umbrales");

                                int humedad = umbrales.getInt("humedad");
                                int temperatura = umbrales.getInt("temperatura");
                                int calor = umbrales.getInt("calor");
                                int agua = umbrales.getInt("agua");
                                int grifo = umbrales.getInt("grifo");

                                txtGrifo.setText(String.valueOf(grifo));
                                txtHumAmb.setText(String.valueOf(humedad) + "%");
                                txtTemp.setText(String.valueOf(temperatura) + "ºC");
                                txtHumTierra.setText(String.valueOf(humedad) + "%");
                                txtNivelAgua.setText(String.valueOf(agua) + "%");


                           /*     Log.d("API", "✅ Humedad: " + humedad);
                                Log.d("API", "✅ Temperatura: " + temperatura);
                                Log.d("API", "✅ Calor: " + calor);
                                Log.d("API", "✅ Agua: " + agua);
                                Log.d("API", "✅ Grifo: " + grifo);*/

                                Toast.makeText(getContext(), "Datos recibidos correctamente", Toast.LENGTH_SHORT).show();
                            } else {
                                Log.e("jfc", " Error en la respuesta: " + response.toString());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e("jfc", "Error procesando JSON");
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("jfc", " Error en la petición: " + error.toString());
            }
        });

        queue.add(request);
    }

    /**
     * Acción para los botones de aumentar datos, obteniendo del contenido del txtview.
     *
     * @param textview
     * @param valorAumentar
     * @param texto
     */
    private void aumentarDatos(TextView textview, int valorAumentar, String texto) {

        // elimino caracteres no numéricos (como % o ºC)
        String valorTexto = textview.getText().toString().replaceAll("[^0-9]", "");

        // obtengo datos,con control de errores en caso de que el txtview esté vacío
        int valorActual = valorTexto.isEmpty() ? 0 : Integer.parseInt(valorTexto);

        int nuevoValor = valorActual + valorAumentar;

        textview.setText(nuevoValor + texto);
    }

    /**
     * Acción para los botones de disminuir datos, obteniendo del contenido del txtview.
     *
     * @param textview
     * @param valorDisminuir
     * @param texto
     */
    private void disminuirDatos(TextView textview, int valorDisminuir, String texto) {

        // elimino caracteres no numéricos (como % o ºC)
        String valorTexto = textview.getText().toString().replaceAll("[^0-9]", "");

        // obtengo datos,con control de errores en caso de que el txtview esté vacío
        int valorActual = valorTexto.isEmpty() ? 0 : Integer.parseInt(valorTexto);

        int nuevoValor = valorActual - valorDisminuir;

        textview.setText(nuevoValor + texto);

    }

    /**
     * Acción para el botón de aceptar cambios. Obtiene los datos de los txtview
     */
    private void aceptarCambios() {
        int nuevaHumedad = obtenerNuevosRangos(txtHumAmb);
        int nuevaTemperatura = obtenerNuevosRangos(txtTemp);
        int nuevoCalor = obtenerNuevosRangos(txtTemp);
        int nuevaAgua = obtenerNuevosRangos(txtNivelAgua);
        int nuevoGrifo = obtenerNuevosRangos(txtGrifo);

        modificarUmbrales(nuevaHumedad, nuevaTemperatura, nuevoCalor, nuevaAgua, nuevoGrifo);
    }

    /**
     * Obtiene los datos del textview que se le indica.
     *
     * @param textview
     * @return
     */
    private int obtenerNuevosRangos(TextView textview) {
        // elimino caracteres no numéricos (como % o ºC)
        String valorTexto = textview.getText().toString().replaceAll("[^0-9]", "");

        // obtengo datos,con control de errores en caso de que el txtview esté vacío
        return valorTexto.isEmpty() ? 0 : Integer.parseInt(valorTexto);
    }

    /**
     * Función para modificar datos en firestore.
     *
     * @param nuevaHumedad
     * @param nuevaTemperatura
     * @param nuevoCalor
     * @param nuevaAgua
     * @param nuevoGrifo
     */
    private void modificarUmbrales(int nuevaHumedad, int nuevaTemperatura, int nuevoCalor, int nuevaAgua, int nuevoGrifo) {
        RequestQueue queue = Volley.newRequestQueue(getContext());
        String url = API_URL;

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("id", tokenUsuario);
            jsonBody.put("humedad", nuevaHumedad);
            jsonBody.put("temperatura", nuevaTemperatura);
            jsonBody.put("calor", nuevoCalor);
            jsonBody.put("agua", nuevaAgua);
            jsonBody.put("grifo", nuevoGrifo);
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e("jfc", " Error al crear JSON");
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            if (response.getBoolean("success")) {
                                Toast.makeText(getContext(), "Umbrales actualizados correctamente", Toast.LENGTH_SHORT).show();
                            } else {
                                Log.e("jfc", "Error en la respuesta: " + response.toString());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e("jfc", "Error procesando JSON");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("jfc", "Error en la petición: " + error.toString());
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");  // Asegura que el servidor reciba JSON
                return headers;
            }
        };

        queue.add(request);
    }
}