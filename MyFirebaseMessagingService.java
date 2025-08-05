package com.example.appmelocomoto;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        // Si estamos en un hilo de fondo, necesitamos enviar un mensaje al hilo principal para actualizar la UI
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Handler para postear algo en el hilo principal
                Handler mainHandler = new Handler(Looper.getMainLooper());
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        // Aquí actualizas la UI
                        Toast.makeText(getApplicationContext(), remoteMessage.getNotification().getTitle(), Toast.LENGTH_SHORT).show();
                        Log.i("jfc","mensaje primer plano " + remoteMessage.getNotification().getTitle());
                    }
                });
            }
        }).start();
    }
}