package com.example.appmelocomoto;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;


public class CerrarSesion extends AppCompatActivity {

    TextView etEmail, etProveedor;
    Button btnCerrarSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cerrar_sesion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Obtenemos los intent
        String email = getIntent().getStringExtra("usuario");
        String proveedor = getIntent().getStringExtra("proveedor");

        etEmail = findViewById(R.id.etMailCerrarSesion);
        etProveedor = findViewById(R.id.etProveedorCerrarSesion);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        // Guardamos los datos
        SharedPreferences prefs = getSharedPreferences(getString(R.string.prefs_file), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("email", email);
        editor.putString("proveedor", proveedor);
        editor.apply();



        ponerDatos(email,proveedor);
    }


    private void ponerDatos(String email, String proveedor){
        etEmail.setText(email);
        etProveedor.setText(proveedor);

        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //borramos las preferencias
                SharedPreferences prefs = getSharedPreferences(getString(R.string.prefs_file), Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.clear();
                editor.apply();

                FirebaseAuth.getInstance().signOut();
                volverAlMenu();
            }
        });
    }
    private void volverAlMenu() {
        Intent intent = new Intent(CerrarSesion.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}