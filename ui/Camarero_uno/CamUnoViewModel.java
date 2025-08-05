package com.example.appmelocomoto.ui.Camarero_uno;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CamUnoViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public CamUnoViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Datos de tu jardín");
    }

    public LiveData<String> getText() {
        return mText;
    }
}