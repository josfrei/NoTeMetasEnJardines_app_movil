package com.example.appmelocomoto.ui.Camarero_tres;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CamTresViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public CamTresViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Ajustes");
    }

    public LiveData<String> getText() {
        return mText;
    }
}