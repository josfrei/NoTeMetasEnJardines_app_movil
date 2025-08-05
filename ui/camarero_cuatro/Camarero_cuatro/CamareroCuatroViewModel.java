package com.example.appmelocomoto.ui.camarero_cuatro.Camarero_cuatro;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CamareroCuatroViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public CamareroCuatroViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Cerrar sesión");
    }

    public LiveData<String> getText() {
        return mText;
    }
}