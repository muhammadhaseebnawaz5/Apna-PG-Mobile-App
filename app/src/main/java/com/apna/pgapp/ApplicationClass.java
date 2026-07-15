package com.apna.pgapp;

import android.app.Application;
import androidx.multidex.MultiDex;
import com.google.firebase.FirebaseApp;

public class ApplicationClass extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        MultiDex.install(this);
        FirebaseApp.initializeApp(this);
    }
}