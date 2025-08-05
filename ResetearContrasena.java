package com.example.appmelocomoto;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

/**+
 * Esta clase resetea la contraseña.
 * Si hay un email registrado se envía un correo electrónico con el enlace para
 * modificarla.
 */
public class ResetearContrasena extends AppCompatActivity {

    EditText etMailReseteo;
    Button btnResetear, btnVolverReseteo;
    private String emailReseteo = "";
    private FirebaseAuth emailAuth;
    private ProgressDialog emailDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_resetear_contrasena);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        emailDialog = new ProgressDialog(this);
        emailAuth = FirebaseAuth.getInstance();
        etMailReseteo = findViewById(R.id.etMailReseteo);
        btnResetear = findViewById(R.id.btnAceptarReseteo);
        btnVolverReseteo = findViewById(R.id.btnVolverReseteo);

        btnResetear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                emailReseteo = etMailReseteo.getText().toString().trim();

                if (emailReseteo != null) {
                    emailDialog.setMessage("Espere un momento...");
                    resetearPass();
                    emailDialog.setCanceledOnTouchOutside(false);
                    emailDialog.show();
                } else {
                    Toast.makeText(ResetearContrasena.this,"Ingresa el email",Toast.LENGTH_LONG).show();
                }
            }
        });

        btnVolverReseteo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                volverAlMenu();
            }
        });

    }

    private void volverAlMenu() {
        Intent intent = new Intent(ResetearContrasena.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void resetearPass() {
        emailAuth.setLanguageCode("es");
        emailAuth.sendPasswordResetEmail(emailReseteo).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if(task.isSuccessful()){
                    Toast.makeText(ResetearContrasena.this, "Se ha enviado un correo para restablecer la contraseña", Toast.LENGTH_SHORT).show();
                    etMailReseteo.setText("");
                }else{
                    Toast.makeText(ResetearContrasena.this,"No se pudo restablecer contraseña.",Toast.LENGTH_LONG).show();
                }
                emailDialog.dismiss();
            }
        });

    }
}