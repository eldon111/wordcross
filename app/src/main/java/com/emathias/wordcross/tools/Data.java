package com.emathias.wordcross.tools;

import android.content.Context;

import com.emathias.wordcross.App;
import com.emathias.wordcross.R;
import com.google.gson.Gson;
import com.google.gson.stream.JsonWriter;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;

public class Data {
    private static Gson gson = new Gson();

    private static ArcadeLevels arcadeLevels;
    private static final String ARCADE_LEVELS_FILENAME = "arcadelevels.json";

//	public static int puzzleSize;
//	public static int removePercent;
//	public static boolean symmetric;
	
    private Data() {}

    public static ArcadeLevels arcadeLevels() {
        if (arcadeLevels == null) {
            loadArcadeLevels();
        }
        return arcadeLevels;
    }

    private static void loadArcadeLevels() {
        InputStream is;
        try {
            is = App.getContext().openFileInput(ARCADE_LEVELS_FILENAME);
            arcadeLevels = gson.fromJson(new InputStreamReader(is), ArcadeLevels.class);
            if (arcadeLevels == null) {
                loadDefaultArcadeLevels();
            }
        } catch (FileNotFoundException e) {
            loadDefaultArcadeLevels();
        }
    }

    private static void loadDefaultArcadeLevels() {
        InputStream is = App.getContext().getResources().openRawResource(R.raw.arcadelevels);
        arcadeLevels = gson.fromJson(new InputStreamReader(is), ArcadeLevels.class);
        saveArcadeLevels();
    }

    public static void saveArcadeLevels() {
        ArcadeLevels arcadeLevels = arcadeLevels();
        try {
            OutputStream os = App.getContext().openFileOutput(ARCADE_LEVELS_FILENAME, Context.MODE_PRIVATE);
            OutputStreamWriter writer = new OutputStreamWriter(os);
            gson.toJson(arcadeLevels, ArcadeLevels.class, writer);
            writer.close();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

//    public static SharedPreferences getSharedPrefs() {
//        if (sharedPrefs == null) {
//            sharedPrefs = App.getContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
//        }
//        return sharedPrefs;
//    }

//    public static boolean isSoundOn() {
//        return Prefs.getBoolean(PREF_SOUND_ON, true);
//        return false;
//    }

    public static int getPuzzleSize() {
//        return Prefs.getInt(PREF_CURRENT_PUZZLE_SIZE, 0);
        return 3;
    }
}
