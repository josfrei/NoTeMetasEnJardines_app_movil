package com.example.appmelocomoto.ui.Camarero_uno;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.StyleSpan;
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

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.appmelocomoto.BaseDeDatos;
import com.example.appmelocomoto.R;
import com.example.appmelocomoto.databinding.FragmentCamareroUnoBinding;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.ScatterChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.ScatterData;
import com.github.mikephil.charting.data.ScatterDataSet;

import java.util.ArrayList;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Clase para la obtención de los datos actualizados.
 */
public class Ver_datos_fragment extends Fragment {

    private final Handler handler = new Handler();
    private FragmentCamareroUnoBinding binding;
    private TextView txtFecha, txtHumedad, txtTemperatura, txtCalor, txtAgua;
    private Button btnHTemp, btnHAgua, btnHCalor, btnHHumedad;
    FloatingActionButton floatingActionButton;
    private final int INTERVALO = 10000;
    private LineChart grafica;
    private ArrayList<Entry> puntosTemperatura = new ArrayList<>();
    private ArrayList<Entry> puntosHumedad = new ArrayList<>();
    private ArrayList<Entry> puntosCalor = new ArrayList<>();
    private ArrayList<Entry> puntosAgua = new ArrayList<>();
    private FirebaseUser emailAuth;
    private String email;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        CamUnoViewModel homeViewModel =
                new ViewModelProvider(this).get(CamUnoViewModel.class);

        binding = FragmentCamareroUnoBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        txtFecha = root.findViewById(R.id.txtHora);
        txtHumedad = root.findViewById(R.id.txtHumedad);
        txtTemperatura = root.findViewById(R.id.txtTemperatura);
        txtCalor = root.findViewById(R.id.txtCalor);
        txtAgua = root.findViewById(R.id.txtAgua);
        floatingActionButton = root.findViewById(R.id.floatingActionButton);
        grafica = root.findViewById(R.id.grafica);

        btnHAgua = root.findViewById(R.id.btnHAgua);
        btnHHumedad = root.findViewById(R.id.btnHHum);
        btnHCalor = root.findViewById(R.id.btnHCalor);
        btnHTemp = root.findViewById(R.id.btnHTemp);

        btnHTemp.setOnClickListener(v -> consultaDatosHistoricos("temperatura"));
        btnHHumedad.setOnClickListener(v -> consultaDatosHistoricos("humedad"));
        btnHCalor.setOnClickListener(v -> consultaDatosHistoricos("calor"));
        btnHAgua.setOnClickListener(v -> consultaDatosHistoricos("agua"));

        obtenerEmailAuth();
        guardarMailEnDb();

        cargarDatosTemporales();
        consultaDatosSensor();
        consultaDatosHistoricos("temperatura");

        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                consultaDatosSensor();
                consultaDatosHistoricos("temperatura");
            }
        });


        return root;
    }

    private void cargarDatosTemporales() {
        SQLiteDatabase db = new BaseDeDatos(getContext()).getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT fecha, humedad,temperatura,calor, agua, grifo FROM datos WHERE email='" + email + "'", null);

        if (cursor.moveToFirst()) {
            String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"));
            int humedad = cursor.getInt(cursor.getColumnIndexOrThrow("humedad"));
            int temperatura = cursor.getInt(cursor.getColumnIndexOrThrow("temperatura"));
            int calor = cursor.getInt(cursor.getColumnIndexOrThrow("calor"));
            int agua = cursor.getInt(cursor.getColumnIndexOrThrow("agua"));
            int grifo = cursor.getInt(cursor.getColumnIndexOrThrow("grifo"));

          //  Log.i("jfc", "Humedad: " + humedad + ", Temperatura: " + temperatura + ", Calor: " + calor + ", Agua: " + agua + ", Grifo: " + grifo);

            palabrasNegrita(txtFecha, "Última actualización guardada", fecha);
            palabrasNegrita(txtHumedad, "Humedad: ", String.valueOf(humedad) + "%");
            palabrasNegrita(txtTemperatura, "Temperatura: ", String.valueOf(temperatura) + "ºC");
            palabrasNegrita(txtCalor, "Calor: ", String.valueOf(calor) + "ºC");
            String aguaTraducido = traducirNivelAgua(String.valueOf(agua));
            palabrasNegrita(txtAgua, "Nivel de agua: ", aguaTraducido);


        } else {
            Log.e("jfc", "No se encontraron datos: " + email);
        }

        cursor.close();
        db.close();

    }

    private void obtenerEmailAuth() {
        emailAuth = FirebaseAuth.getInstance().getCurrentUser();

        email = emailAuth.getEmail();
        //Log.i("jfc", "email auth: " + email);
    }


    private void actualizarGrafica(ArrayList<Entry> puntos, String sensor) {
        grafica.clear();
        if (puntos.isEmpty()) {
            Toast.makeText(getContext(), "No hay histórico aún", Toast.LENGTH_SHORT).show();
        }

        // Configurar el conjunto de datos
        LineDataSet lineDataSet = new LineDataSet(puntos, "Últimos 3 días de " + sensor);

        int color = Color.BLACK;  // Puedes personalizar según la variable
        switch (sensor) {
            case "temperatura":
                color = Color.RED;
                break;
            case "humedad":
                color = Color.BLUE;
                break;
            case "calor":
                color = Color.GREEN;
                break;
            case "agua":
                color = Color.MAGENTA;
                break;
        }


        lineDataSet.setColor(color); // Color de la línea
        lineDataSet.setCircleColor(color); // Color de los puntos
        lineDataSet.setLineWidth(2f); // Grosor de la línea
        lineDataSet.setCircleRadius(5f); // Tamaño de los puntos
        lineDataSet.setDrawValues(false); // Ocultar valores de los puntos

        LineData lineData = new LineData(lineDataSet);
        grafica.setData(lineData);

        // Refrescar la gráfica
        grafica.invalidate();
    }

    private final Runnable actualizarDatos = new Runnable() {
        @Override
        public void run() {
            consultaDatosSensor();
            handler.postDelayed(this, INTERVALO);
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        handler.postDelayed(actualizarDatos, 0);
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(actualizarDatos);
    }

    private void consultaDatosSensor() {
        String url = "http://dam2.colexio-karbo.com:6175/datos";
        RequestQueue requestQueue = Volley.newRequestQueue(getContext());

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        // Log.i("jfc", "Respuesta del servidor: " + response.toString()); // json completo

                        try {
                            if (response.has("data")) {
                                JSONObject sensorData = response.getJSONObject("data");

                                String humedad = sensorData.getString("humedad");
                                String temperatura = sensorData.getString("temperatura");
                                String calor = sensorData.getString("calor");
                                String agua = sensorData.getString("agua");

                                //    Log.i("jfc", "Datos sensores: humedad-" + humedad + ", temperatura- " + temperatura + ", calor- " + calor + ", agua- " + agua);
                                ponemosDatosEnTxt(humedad, temperatura, calor, agua);
                            } else {
                                Log.e("jfc", "No se encontró la clave 'data' en el JSON.");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Error al procesar la respuesta", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley_Error", "Error en la solicitud: " + error.toString());
                        Toast.makeText(getContext(), "Error al obtener los datos de los sensores", Toast.LENGTH_SHORT).show();
                    }
                });

        requestQueue.add(jsonObjectRequest);
    }

    private void consultaDatosHistoricos(String sensor) {
        String url = "http://dam2.colexio-karbo.com:6170/historico";
        RequestQueue requestQueue = Volley.newRequestQueue(getContext());

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        //  Log.i("jfc", "Respuesta del servidor historico: " + response.toString());

                        try {
                            if (response.has("data")) {
                                JSONArray datosArray = response.getJSONArray("data"); // Obtiene el array
                                ArrayList<Entry> puntos = new ArrayList<>();

                                // Recorremos los datos del histórico
                                for (int i = 0; i < datosArray.length(); i++) {
                                    JSONObject sensorData = datosArray.getJSONObject(i);

                                    int humedad = sensorData.getInt("humedad");
                                    double temperatura = sensorData.getDouble("temperatura");
                                    double calor = sensorData.getDouble("calor");
                                    int agua = sensorData.getInt("agua");

                                    switch (sensor) {
                                        case "temperatura":
                                            puntos.add(new Entry(i, (float) temperatura));
                                            break;
                                        case "humedad":
                                            puntos.add(new Entry(i, humedad));
                                            break;
                                        case "calor":
                                            puntos.add(new Entry(i, (float) calor));
                                            break;
                                        case "agua":
                                            puntos.add(new Entry(i, agua));
                                            break;
                                        default:
                                            Log.e("jfc", "Sensor no válido: " + sensor);
                                            break;
                                    }
                                }

                                actualizarGrafica(puntos, sensor);
                                //   Log.i("jfc", "Dato #" + (i + 1) + " -> " + "Fecha: " + fecha + " " + hora + ", " + "Humedad: " + humedad + "%, " + "Temperatura: " + temperatura + "ºC, " + "Calor: " + calor + "ºC, " + "Agua: " + agua);

                            } else {
                                Log.e("jfc", "No se encontró la clave 'data' en el JSON.");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Error al procesar la respuesta", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley_Error", "Error en la solicitud: " + error.toString());
                        Toast.makeText(getContext(), "Error al obtener los datos históricos", Toast.LENGTH_SHORT).show();
                    }
                });

        requestQueue.add(jsonObjectRequest);
    }

    private void ponemosDatosEnTxt(String humedad, String temperatura, String calor, String agua) {
        String fechaHora = obtenerFechaHora();
        palabrasNegrita(txtFecha, "Última actualización: ", fechaHora);
        palabrasNegrita(txtHumedad, "Humedad: ", humedad + "%");
        palabrasNegrita(txtTemperatura, "Temperatura: ", temperatura + "ºC");
        palabrasNegrita(txtCalor, "Calor: ", calor + "ºC");
        String aguaTraducido = traducirNivelAgua(agua);
        palabrasNegrita(txtAgua, "Nivel de agua: ", aguaTraducido);

        insertarDatos(fechaHora, humedad,temperatura,calor,agua);
    }

    private void insertarDatos(String fecha, String humedad, String temperatura, String calor, String agua) {

        SQLiteDatabase db = new BaseDeDatos(getContext()).getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put("fecha", fecha);
        valores.put("humedad", humedad);
        valores.put("temperatura", temperatura);
        valores.put("calor", calor);
        valores.put("agua", agua);

        int filasAfectadas = db.update("datos", valores, "email = ?", new String[]{email});

        if (filasAfectadas > 0) {
            Log.i("jfc", "Datos actualizados correctamente para: " + email);
        } else {
            Log.e("jfc", "No se encontró el email en la base de datos: " + email);
        }
        db.close();
    }

    public void palabrasNegrita(TextView textView, String textoFijo, String valorVariable) {
        SpannableString spannable = new SpannableString(textoFijo + valorVariable);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), 0, textoFijo.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(spannable);
    }

    private String traducirNivelAgua(String agua) {
        String nivelAguaTraducido = "";
        try {
            int aguaInt = Integer.parseInt(agua);
            if (aguaInt > 600) {
                nivelAguaTraducido = "elevado";
            } else if (aguaInt >= 200 && aguaInt <= 600) {
                nivelAguaTraducido = "correcto";
            } else {
                nivelAguaTraducido = "bajo";
            }
        } catch (NumberFormatException e) {
            nivelAguaTraducido = "Error: valor no válido";
        }
        return nivelAguaTraducido;
    }

    private String obtenerFechaHora() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * Guardamos el email en la bbdd para el backup
     */
    private void guardarMailEnDb() {

        SQLiteDatabase db = new BaseDeDatos(getContext()).getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put("email", email);

        if (!emailExiste(db, email, "datos")) {
            ContentValues values = new ContentValues();
            values.put("email", email);
            db.insert("datos", null, values);
        }
        if (!emailExiste(db, email, "datosPersonales")) {
            ContentValues values = new ContentValues();
            values.put("email", email);
            db.insert("datosPersonales", null, values);
        }
        if (!emailExiste(db, email, "rangos")) {
            ContentValues values = new ContentValues();
            values.put("email", email);
            db.insert("rangos", null, values);
        }
        db.close();


    }

    /**
     * Comprobamos si existe el email para que no de error.
     *
     * @param db
     * @param email
     * @param tableName
     * @return
     */
    public boolean emailExiste(SQLiteDatabase db, String email, String tableName) {
        Cursor cursor = db.rawQuery("SELECT email FROM " + tableName + " WHERE email=?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

}