package com.example.appmelocomoto;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

import org.json.JSONException;
import org.json.JSONObject;

public class Registro extends AppCompatActivity {

    Button btnRegistrarme, btnVolverRegistro;
    EditText etNombreReg, etApellidosReg, etDniReg, etTelefonoReg, etMailReg, etMail2Reg, etContraReg, etContraReg2;

    private String nombreRegistro, apellidosRegistro, dniRegistro, telefonoRegistro, emailRegistro, email2Registro, contrasenaRegistro, contrasena2Registro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNombreReg = findViewById(R.id.etRegistNombre);
        etApellidosReg = findViewById(R.id.etRegistApellidos);
        etDniReg = findViewById(R.id.etRegistDni);
        etTelefonoReg = findViewById(R.id.etRegistTelefono);
        etMailReg = findViewById(R.id.etRegistEmail);
        etMail2Reg = findViewById(R.id.etRegistEmail2);
        etContraReg = findViewById(R.id.etRegistContrasena);
        etContraReg2 = findViewById(R.id.etRegistContrasena2);
        btnRegistrarme = findViewById(R.id.btnRegistRegistrarse);
        btnVolverRegistro = findViewById(R.id.btnVolverRegistro);


        btnRegistrarme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                obtenerDatos();
                comprobarEmailContrasenaIguales();
            }
        });

        btnVolverRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                volverAlMenu();
            }
        });

    }

    /**
     * Obtengo los datos de los textedit
     */
    private void obtenerDatos() {
        nombreRegistro = etNombreReg.getText().toString();
        apellidosRegistro = etApellidosReg.getText().toString();
        dniRegistro = etDniReg.getText().toString();
        telefonoRegistro = etTelefonoReg.getText().toString();

        emailRegistro = etMailReg.getText().toString();
        email2Registro = etMail2Reg.getText().toString();
        contrasenaRegistro = etContraReg.getText().toString();
        contrasena2Registro = etContraReg2.getText().toString();
    }

    /**
     * método para volver al menú
     */
    private void volverAlMenu() {
        Intent intent = new Intent(Registro.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    /**
     * Compruebo si el email1 y 2 son iguales, y lo mismo para la contraseña  1 y 2.
     * También si el email tiene formato válido y la contraseña tiene la longitud de 6 como mín
     */
    private void comprobarEmailContrasenaIguales() {
        // Verifico que los campos no estén vacíos
        if (nombreRegistro.isEmpty() || apellidosRegistro.isEmpty() || dniRegistro.isEmpty() || telefonoRegistro.isEmpty() || emailRegistro.isEmpty() || email2Registro.isEmpty() || contrasenaRegistro.isEmpty() || contrasena2Registro.isEmpty()) {
            Toast.makeText(this, "Error: Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        //Verifico que los emails coinciden
        if (!emailRegistro.equals(email2Registro)) {
            //    Log.e("jfc", "Emails no coinciden");
            Toast.makeText(this, "Emails no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        //Verifico que las contraseñas coinciden
        if (!contrasenaRegistro.equals(contrasena2Registro)) {
            //   Log.e("jfc", "Contraseñas no coinciden");
            Toast.makeText(this, "Contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        //Compruebo si el emailes válido
        if (!esEmailValido(emailRegistro)) {
            Toast.makeText(this, "El correo electrónico no es válido", Toast.LENGTH_SHORT).show();
            return;
        }
        //mín 6 caracteres
        if (contrasenaRegistro.length() < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        //Si va bien
        insertoDatos(nombreRegistro, apellidosRegistro, dniRegistro, telefonoRegistro,emailRegistro,contrasenaRegistro,
              () -> Toast.makeText(getApplicationContext(), "Error al crear el perfil, intente más tarde", Toast.LENGTH_SHORT).show()
       );
    }

    /**
     * Con este método inserto datos en la bbdd mysql a través del endpoint.
     * Vuelvo al menú principal.
     */
    private void insertoDatos(String nombre, String apellidos, String dni, String telefono, String email, String contrasena,  Runnable onError) {
        String url = "*************:6170/insertarClientes";
    Log.i("jfc","nombre: " + nombre +  " ,apellidos: " + apellidos +  " ,dni: " + dni + " ,telefono: " + telefono + " ,email: "+ email);
        try {
            JSONObject jsonCliente = new JSONObject();
            jsonCliente.put("nombre", nombre);
            jsonCliente.put("apellidos", apellidos);
            jsonCliente.put("dni", dni);
            jsonCliente.put("telefono", telefono);
            jsonCliente.put("mail", email);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonCliente,
                    response -> {
                        Log.d("jfc", "Respuesta del servidor: " + response.toString());
                        try {
                        //obtengo el id del cliente por si sale algo mal
                       int idCliente = response.getInt("id");

                        registroMailContrasena(email, contrasena, idCliente);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e("jfc", "Error al obtener el ID del cliente");
                        }

                    },
                    error -> {
                        Log.e("InsertarCliente", "Error al agregar cliente: " + error.getMessage());
                        if (onError != null) onError.run();
                    });

            // Agrega la solicitud a la cola de Volley
            VolleySingleton.getInstance(getBaseContext()).addToRequestQueue(request);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Registro del mail y contraseña en firebase. si no es válido porque existra o cualquier otro motivo se borran
     * los datos de mysql
     * @param email
     * @param contrasena
     * @param idClienteBorrar
     */
    private void registroMailContrasena(String email, String contrasena, int idClienteBorrar) {
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Verifico si el email ya está registrado
        auth.fetchSignInMethodsForEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                            // Si el email NO está en uso, proceder con el registro en Firebase
                            auth.createUserWithEmailAndPassword(email, contrasena)
                                    .addOnCompleteListener(task1 -> {
                                        if (task1.isSuccessful()) {
                                            Log.d("jfc", "Usuario creado en Firebase con éxito.");
                                            Toast.makeText(getApplicationContext(), "Perfil creado", Toast.LENGTH_SHORT).show();
                                            volverAlMenu();
                                        } else {
                                            Exception exception = task1.getException();
                                            // Verifico si el error es correo duplicado
                                            if (exception instanceof FirebaseAuthUserCollisionException) {
                                                Toast.makeText(getApplicationContext(), "Este correo ya está registrado", Toast.LENGTH_SHORT).show();
                                            } else {
                                                Log.e("jfc", "Error al registrar en Firebase: " + exception.getMessage());
                                                Toast.makeText(getApplicationContext(), "Error al registrar el usuario. Inténtalo nuevamente.", Toast.LENGTH_SHORT).show();
                                            }
                                            // Si falla, eliminar el usuario en MySQL
                                            borrarCliente(idClienteBorrar);
                                        }
                                    });

                    } else {
                        Log.e("jfc", "Error al verificar el email: " + task.getException().getMessage());
                        Toast.makeText(getApplicationContext(), "Error al verificar el email", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    /**
     * En caso de que no se cree la autentificación en firebase se borra de mysql
     * @param idClienteBorrar
     */
    private void borrarCliente(int idClienteBorrar) {
        if (idClienteBorrar == -1) return; // Evita eliminar si no hay ID válido

        String url = "*************:6170/clientes/" + idClienteBorrar;

        StringRequest request = new StringRequest(Request.Method.DELETE, url,
                response -> Log.d("jfc", "Clientes eliminado correctamente"),
                error -> Log.e("jfc", "Error al eliminar cliente: " + error.getMessage()));

        VolleySingleton.getInstance(getBaseContext()).addToRequestQueue(request);
    }

    /**
     * Compruebo si el email es válido.
     * @param email
     * @return
     */
    private boolean esEmailValido(String email) {
        String regex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(regex);
    }

}