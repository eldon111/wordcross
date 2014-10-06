package com.emathias.wordcross;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class App extends Application {

    private static Context context;

//    private static SharedPreferences sharedPrefs;
//    private static final String PREFERENCES_NAME = "com.emathias.wordcross";

    @Override
    public void onCreate() {
    	Log.d("puzzler","app created");
        super.onCreate();
        context = this;
//        sharedPrefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static Context getContext(){
        return context;
    }

//    public static SharedPreferences getPrefs() {
//        return sharedPrefs;
//    }
}