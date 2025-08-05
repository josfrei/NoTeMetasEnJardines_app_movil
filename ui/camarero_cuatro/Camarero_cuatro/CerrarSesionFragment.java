package com.example.appmelocomoto.ui.camarero_cuatro.Camarero_cuatro;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.appmelocomoto.MainActivity;
import com.example.appmelocomoto.R;
import com.example.appmelocomoto.databinding.FragmentCamareroCuatroBinding;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Clase para la gestión de cerrar sesión.
 */
public class CerrarSesionFragment extends Fragment {
    TextView etEmail;
    Button btnCerrarSesion;

    private FragmentCamareroCuatroBinding binding;
    private Runnable actualizarRunnable;


    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        CamareroCuatroViewModel slideshowViewModel =
                new ViewModelProvider(this).get(CamareroCuatroViewModel.class);

        binding = FragmentCamareroCuatroBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        btnCerrarSesion = root.findViewById(R.id.btnCerrarSesion);
        etEmail = root.findViewById(R.id.etMailCerrarSesion);

        SharedPreferences prefs = getActivity().getSharedPreferences(getString(R.string.prefs_file), Context.MODE_PRIVATE);
        String emailGuardado = prefs.getString("email", "No hay usuario en sesión");

        etEmail.setText(emailGuardado);

        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //borramos las preferencias
                SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.prefs_file), Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.clear();
                editor.apply();

                FirebaseAuth.getInstance().signOut();
                volverAlMenu();
            }
        });


        return root;
    }

private void volverAlMenu() {
    Intent intent = new Intent(requireActivity(), MainActivity.class);
    startActivity(intent);
    requireActivity().finish();

}

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}