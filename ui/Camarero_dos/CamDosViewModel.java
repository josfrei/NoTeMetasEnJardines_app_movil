package com.example.appmelocomoto.ui.Camarero_dos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CamDosViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public CamDosViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Modificar rangos");
    }

    public LiveData<String> getText() {
        return mText;
    }
}