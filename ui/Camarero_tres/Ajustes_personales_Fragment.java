package com.example.appmelocomoto.ui.Camarero_tres;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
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
import com.example.appmelocomoto.Cliente;
import com.example.appmelocomoto.R;
import com.example.appmelocomoto.ResetearContrasena;
import com.example.appmelocomoto.databinding.FragmentCamareroTresBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Clase para la gestión de cambios en los datos del cliente
 */
public class Ajustes_personales_Fragment extends Fragment {

    private FragmentCamareroTresBinding binding;
    Button btnRegistrarme;
    EditText etNombreMod, etApellidosMod, etDniMod, etTelefonoMod, etMailMod, etMail2Mod;
    TextView txtModifResetearPass;
    private FirebaseAuth emailAuth;
    ProgressDialog emailDialog;

    private String nombreModificacion, apellidosModificacion, dniModificacion, telefonoModificacion, emailModificacion, email2Modificacion, contrasenaModificacion, contrasena2Modificacion;

    FloatingActionButton floatingActionButton;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        CamTresViewModel slideshowViewModel =
                new ViewModelProvider(this).get(CamTresViewModel.class);

        binding = FragmentCamareroTresBinding.inflate(inflater, container, false);
        View root = binding.getRoot();


        etNombreMod = root.findViewById(R.id.etModifNombre);
        etApellidosMod = root.findViewById(R.id.etModifApellidos);
        etDniMod = root.findViewById(R.id.etModifDni);
        etTelefonoMod = root.findViewById(R.id.etModifTelefono);
        etMailMod = root.findViewById(R.id.etModifEmail);
        etMail2Mod = root.findViewById(R.id.etModifEmail2);
        btnRegistrarme = root.findViewById(R.id.btnRegistRegistrarse);
        txtModifResetearPass = root.findViewById(R.id.txtModifResetearPass);
        emailDialog = new ProgressDialog(getActivity());
        emailAuth = FirebaseAuth.getInstance();

        SharedPreferences prefs = getActivity().getSharedPreferences(getString(R.string.prefs_file), Context.MODE_PRIVATE);
        String emailGuardado = prefs.getString("email", "No hay usuario en sesión");
        //Log.i("jfc", "email guardaddo: "+ emailGuardado);

        consultaDatosUsuario(emailGuardado);

        txtModifResetearPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetearContrasena(emailGuardado);
            }
        });

        return root;
    }


    private void consultaDatosUsuario(String emailGuardado) {
        String url = "http://dam2.colexio-karbo.com:6170/clientesemail/" + emailGuardado;
        RequestQueue requestQueue = Volley.newRequestQueue(getContext());

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                 //       Log.i("jfc", "Respuesta del servidor: " + response.toString());

                        try {
                            // Verificamos si el JSONArray tiene elementos
                            if (response.length() > 0) {
                                // Procesamos el primer cliente (o el adecuado si hay varios)
                                JSONObject clienteJson = response.getJSONObject(0);

                                String nombre = clienteJson.getString("nombre");
                                String apellidos = clienteJson.getString("apellidos");
                                String dni = clienteJson.getString("dni");
                                String telefono = clienteJson.getString("telefono");
                                String mail = clienteJson.getString("mail");

                                ponemosDatosEnTxt(nombre, apellidos,dni, telefono, mail);
                            } else {
                                Toast.makeText(getContext(), "No se encontraron datos para este cliente", Toast.LENGTH_SHORT).show();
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
                        // Mostrar el error completo en caso de problemas
                        Log.e("Volley_Error", error.toString());
                        Toast.makeText(getContext(), "Error al obtener los datos", Toast.LENGTH_SHORT).show();
                    }
                });

        // Agregar la solicitud a la cola de Volley
        requestQueue.add(jsonArrayRequest);
    }



    private void ponemosDatosEnTxt(String nombre,String apellidos,String dni,String telefono,String mail) {
        etNombreMod.setText(nombre);
        etApellidosMod.setText(apellidos);
        etDniMod.setText(dni);
        etTelefonoMod.setText(telefono);
        etMailMod.setText(mail);
        etMail2Mod.setText(mail);
    }

    /**
     * Para resetear la contraseña enviamos enlace al mail
     * @param emailGuardado
     */
    private void resetearContrasena(String emailGuardado) {
        txtModifResetearPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (emailGuardado != null) {
                    emailDialog.setMessage("Espere un momento...");
                    resetearPass(emailGuardado);
                    emailDialog.setCanceledOnTouchOutside(false);
                    emailDialog.show();
                }
            }
        });
    }

    /**
     * Acción para resetear la contraseña
     * @param emailGuardado
     */
    private void resetearPass(String emailGuardado) {
        emailAuth.setLanguageCode("es");
        emailAuth.sendPasswordResetEmail(emailGuardado).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if(task.isSuccessful()){
                    Toast.makeText(getActivity(), "Se ha enviado un correo para restablecer la contraseña", Toast.LENGTH_SHORT).show();
                }else{
                    Toast.makeText(getActivity(),"No se pudo restablecer contraseña.",Toast.LENGTH_LONG).show();
                }
                emailDialog.dismiss();
            }
        });

    }

}