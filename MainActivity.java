package com.example.appmelocomoto;
import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    Button btnAcceder, btnRegistrar, btnGoogle;
    EditText etUsu, etPass;
    TextView txtOlvide;
    final private int GOOGLE_SIGN_IN = 100;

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

        btnAcceder = findViewById(R.id.btnAcceder);
        btnRegistrar = findViewById(R.id.btnRegistar);
        btnGoogle = findViewById(R.id.btnGoogle);
        etUsu = findViewById(R.id.etMail);
        etPass = findViewById(R.id.etPass);
        txtOlvide = findViewById(R.id.txtOlvidePass);

        askNotificationPermission();
        registrar();
        acceder();
        olvideContrasena();
        accionBotonGoogle();
        sesion();
    }

    private void olvideContrasena() {
        txtOlvide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, ResetearContrasena.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void accionBotonGoogle() {
        btnGoogle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GoogleSignInOptions googleConf = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(getString(R.string.default_web_client_id))
                        .requestEmail() // Solicita el correo del usuario
                        .build();

                GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(MainActivity.this, googleConf);
                googleSignInClient.signOut();
                startActivityForResult(googleSignInClient.getSignInIntent(), GOOGLE_SIGN_IN);
            }
        });
    }

    private void sesion() {
        SharedPreferences prefs = getSharedPreferences(getString(R.string.prefs_file), Context.MODE_PRIVATE);
        String emailGuardado = prefs.getString("email", null);
        String proveedorGuardado = prefs.getString("proveedor", null);

        if (emailGuardado != null & proveedorGuardado != null) {

            guardarDatosSesion(emailGuardado, "BASIC");

            // obtengo el token para el id
            obtenerTokenUsuario();

            // Si tenemos guardados los datos de sesión...
            Intent intent = new Intent(MainActivity.this, Clientes.class);
            intent.putExtra("usuario", emailGuardado);
            intent.putExtra("proveedor", ProviderType.BASIC.name());
            startActivity(intent);
            finish();

        }
    }

    private void registrar() {
        btnRegistrar.setOnClickListener(view -> {

            Intent intent = new Intent(MainActivity.this, Registro.class);
            startActivity(intent);
            finish();
        });
    }

    /**
     * Para acceder por email.
     */
    private void acceder() {
        btnAcceder.setOnClickListener(view -> {
            String usuario = etUsu.getText().toString().trim();
            String contrasena = etPass.getText().toString().trim();

            if (!usuario.isEmpty() && !contrasena.isEmpty()) {
                FirebaseAuth.getInstance().signInWithEmailAndPassword(usuario, contrasena)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d("jfc", "Usuario accedió");

                                guardarDatosSesion(usuario, "BASIC");

                                obtenerTokenUsuario();

                                // Pasar datos a la siguiente actividad
                                Intent intent = new Intent(MainActivity.this, Clientes.class);
                                intent.putExtra("usuario", usuario);
                                intent.putExtra("proveedor", ProviderType.BASIC.name());
                                startActivity(intent);
                                finish();

                            } else {
                                alerta(view, "iniciar sesión");
                            }
                        });
            }
        });
    }

    /**
     * Ventana alerta para cuando falla algo
     *
     * @param view
     * @param tipoAccion
     */
    private void alerta(View view, String tipoAccion) {
        Context context = view != null ? view.getContext() : MainActivity.this;

        new AlertDialog.Builder(context)
                .setTitle("Error")
                .setMessage("Error al " + tipoAccion)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * PAra método de conexión por google.
     *
     * @param requestCode
     * @param resultCode
     * @param data
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == GOOGLE_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null) {
                    AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);

                    FirebaseAuth.getInstance().signInWithCredential(credential)
                            .addOnCompleteListener(this, task1 -> {
                                if (task1.isSuccessful()) {
                                    Log.d("jfc", "Sign in successful");
                                    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                                    // Aquí puedes redirigir a la siguiente actividad o guardar datos

                                    if (task.isSuccessful()) {
                                        Log.d("jfc", "Usuario accedió con google");

                                        String emailGoogle = user.getEmail();
                                        guardarDatosSesion(emailGoogle, "GOOGLE");

                                        obtenerTokenUsuario();

                                        // Pasar datos a la siguiente actividad
                                        Intent intent = new Intent(MainActivity.this, Clientes.class);
                                        intent.putExtra("usuario", user);
                                        intent.putExtra("proveedor", ProviderType.GOOGLE.name());
                                        startActivity(intent);
                                        finish();

                                    } else {
                                        alerta(null, "iniciar sesión");
                                    }


                                } else {
                                    Log.w("jfc", "Sign in failed", task1.getException());
                                }
                            });
                }
            } catch (ApiException e) {
                Log.e("jfc", "Google sign in failed", e);
            }
        }
    }

    private void guardarDatosSesion(String email, String proveedor) {
// Guardamos los datos
        SharedPreferences prefs = getSharedPreferences(getString(R.string.prefs_file), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("email", email);
        editor.putString("proveedor", proveedor);
        editor.apply();
    }

    /**
     * Obtengo el token para notificaciones
     */
    private void obtenerTokenUsuario() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w("jfc", "No se pudo obtener el token", task.getException());
                        return;
                    }

                    // Obtiene el nuevo token de registro
                    String nuevoToken = task.getResult();
                    Log.d("jfc", "Nuevo Token: " + nuevoToken);

                    FirebaseAuth auth = FirebaseAuth.getInstance();
                    FirebaseUser user = auth.getCurrentUser();
                    if (user == null) {
                        Log.e("jfc", "No hay usuario autenticado, no se puede guardar el token");
                        return;
                    }

                    String userId = user.getUid();
                    FirebaseFirestore db = FirebaseFirestore.getInstance();

                    // Verificar si el token ha cambiado antes de actualizarlo en Firestore
                    db.collection("usuarios").document(userId).get()
                            .addOnSuccessListener(documentSnapshot -> {
                                if (documentSnapshot.exists()) {
                                    String tokenGuardado = documentSnapshot.getString("fcmToken");

                                    if (tokenGuardado == null || !tokenGuardado.equals(nuevoToken)) {
                                        // Solo actualiza si el token es nuevo o diferente
                                        actualizarTokenEnFirestore(userId, nuevoToken);
                                    } else {
                                        Log.d("jfc", "El token ya estaba actualizado");
                                    }
                                } else {
                                    // Si el documento no existe, lo crea
                                    actualizarTokenEnFirestore(userId, nuevoToken);
                                }
                            })
                            .addOnFailureListener(e -> Log.e("jfc", "Error al obtener el token desde Firestore", e));
                });
    }

    // Función para actualizar el token en Firestore
    private void actualizarTokenEnFirestore(String userId, String token) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> data = new HashMap<>();
        data.put("fcmToken", token);

        db.collection("usuarios").document(userId)
                .set(data, SetOptions.merge()) // Usa merge para no sobrescribir otros datos
                .addOnSuccessListener(aVoid -> Log.d("jfc", "Token actualizado correctamente en Firestore"))
                .addOnFailureListener(e -> Log.e("jfc", "Error al actualizar el token", e));
    }



    // notificaciones

    // Declare the launcher at the top of your Activity/Fragment:
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    // FCM SDK (and your app) can post notifications.
                } else {
                    // TODO: Inform user that that your app will not show notifications.
                }
            });

    private void askNotificationPermission() {
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED) {
                // FCM SDK (and your app) can post notifications.
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                // TODO: display an educational UI explaining to the user the features that will be enabled
                //       by them granting the POST_NOTIFICATION permission. This UI should provide the user
                //       "OK" and "No thanks" buttons. If the user selects "OK," directly request the permission.
                //       If the user selects "No thanks," allow the user to continue without notifications.
            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}
