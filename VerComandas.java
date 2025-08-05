package com.example.appmelocomoto;

import android.content.Context;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Clase para ver las comandas preparadas y marcarlas como servidas.
 */
public class VerComandas {

    private Context context;
    private TextView textView;
    private Button btnMesa;
    private TextView txtMesa_id;
    private String tipoPlato;

    public VerComandas(Context context, TextView textView, Button btnMesa, TextView txtMesa_id) {
        this.context = context;
        this.textView = textView;
        this.btnMesa = btnMesa;
        this.txtMesa_id = txtMesa_id;
    }

    /**
     * Método para buscar el primer plato cocinado según el camarero y la mesa.
     */
    public void buscarPrimerPlato(int nCamarero, int mesaLibre) {
        String url = "*************:6160/listacomandas";

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {

                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            int camareroId = nCamarero; 
                            int mesaId = mesaLibre;     

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject comanda = response.getJSONObject(i);

                                // Filtro por el número de camarero y por el número de la mesa.
                                if (comanda.has("nCamarero") && comanda.getInt("nCamarero") == camareroId &&
                                        comanda.has("mesaLibre") && comanda.getInt("mesaLibre") == mesaId) {

                                    String mesa_id=comanda.getString("_id");
                                    String nCliente=comanda.getString("nCliente");

                                    // Accedo a la lista.
                                    if (comanda.has("listaComanda")) {
                                        JSONObject listaComanda = comanda.getJSONObject("listaComanda");

                                        // Busco los platos que estén cocinados pero no entregados y obtengo el nombre, tipo e _id
                                        if (listaComanda.getBoolean("cocinado") && !listaComanda.getBoolean("entregado")) {
                                            String nombrePlato = listaComanda.getString("nombrePlato");
                                            tipoPlato = listaComanda.getString("tipoPlato");
                                            //Aquí paso a un String el _id y el tipo, lo separaré luego.
                                            String id_y_tipo_y_nCliente= mesa_id+","+tipoPlato+","+nCliente;

                                            if (textView != null) {
                                                textView.post(() -> textView.setText(nombrePlato));
                                            }

                                            if (txtMesa_id != null) {
                                                txtMesa_id.post(() -> txtMesa_id.setText(id_y_tipo_y_nCliente));
                                            }

                                            if (btnMesa != null) {
                                                btnMesa.post(() -> btnMesa.setBackgroundTintList(
                                                        ContextCompat.getColorStateList(context, R.color.verde)));
                                            }

    //                                        Log.d("Cliente", "Mesa: " + mesaId + ", Plato: " + nombrePlato);

                                            // Salgo del bucle después de encontrar el primero.
                                            break;
                                        }
                                    }
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e("JSON Error", "Error al procesar la respuesta JSON: " + e.getMessage());
                        }
                    }


                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Maneja errores
                        Toast.makeText(context, "No hay comandas", Toast.LENGTH_SHORT).show();
                        Log.e("VolleyError", "Error: " + error.getMessage());
                    }
                });

        // Añadoa la cola de Volley
        VolleySingleton.getInstance(context).addToRequestQueue(jsonArrayRequest);
    }


/**
 * Método para actualizar el estado a entregado en la bbdd usando la _id del plato.
 */
    public void actualizarEstado(String comandaId, String tipo, String servicio, String nCliente, Runnable onSuccess, Runnable onError) {
        String url = "*************:6160/servir/" + comandaId;

        try {
            JSONObject jsonUpdate = new JSONObject();
            jsonUpdate.put("tipoPlato", tipo);
            jsonUpdate.put("servicio", servicio);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, jsonUpdate,
                    response -> {
 //                       Log.d("ActualizaEstado", "Cliente actualizada exitosamente.");
                        if (onSuccess != null) onSuccess.run();
                    },
                    error -> {
//                        Log.e("ActualizaEstado", "Error al actualizar la comanda: " + error.getMessage());
                        if (onError != null) onError.run();
                    });

            // Añado a la cola de Volley
            VolleySingleton.getInstance(context).addToRequestQueue(request);


            if ("postre".equalsIgnoreCase(tipo)) {
                Log.i("Postre","El tipo de plato es postre para el cliente :"+nCliente);
                cobrarTicket(nCliente);
            }


        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void cobrarTicket(String nCliente){
        String url = "*************:6160/cobrar/" + nCliente;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    // Acción si la solicitud fue exitosa
                    Log.i("CobrarTicket", "Cliente cobrada exitosamente para el cliente: " + nCliente);
                },
                error -> {
                    // Acción si hubo un error al cobrar
                    Log.e("CobrarTicket", "Error al cobrar el ticket para el cliente: " + nCliente);
                });

        // Añade la solicitud a la cola de Volley
        VolleySingleton.getInstance(context).addToRequestQueue(request);

    }

/**
 * Método que uso en los camareros con el que pongo los colores corresponeidntes a los botones y
 * también reseteo la info a los txtview tras pulsar el botón conforme se "ha servido".
 */
    public void actualizarServido(TextView txtView_id, TextView txtMesa, Button btnMesa,TextView txtIdMesa){
        String mesa_id_y_tipo = txtView_id.getText().toString();
        String[] partes = mesa_id_y_tipo.split(",");
        String mesa_id = partes[0];
        String tipoPlato = partes[1];
        String nCliente = partes[2];


        actualizarEstado(mesa_id, tipoPlato, "entregado", nCliente,
                () -> {
                    // Cambia el color del botón al rojo, indicando que no hay nada que servir y resetea los txtview
                    btnMesa.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.rojo));
                    txtMesa.setText("");
                    txtView_id.setText("");
                },
                () -> {
                    // Cambia el color del botón al blanco e indica error en el txtview
                    btnMesa.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.white));
                    txtMesa.setText("Error");
                    txtView_id.setText("");

                });

    }

}
