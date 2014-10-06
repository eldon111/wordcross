package com.emathias.wordcross.tools;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;

import com.emathias.wordcross.App;
import com.emathias.wordcross.R;
import com.google.gson.Gson;

public class Data {
    private static Gson gson = new Gson();

    private static ArcadeLevels arcadeLevels;

	protected static String path = "data" + File.separator + "WordCross";
	protected static String filename = "settings";
	
	// currently supported save file version, if the existing
	// save file is different, then a new file will be created
	private static int FILE_VERSION = 2;
	
	public static boolean soundOn = true;
	public static int puzzleSize;
	public static int removePercent;
	public static boolean symmetric;
	
	// only used for arcade mode and only for updating stats
	public static int currentLevel;

    private static SharedPreferences sharedPrefs;

    private static final String PREFERENCES_NAME = "com.emathias.wordcross";

    public static final String PREF_SOUND_ON = "isSoundOn";
    public static final String PREF_CURRENT_PUZZLE_SIZE = "getPuzzleSize";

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
            is = App.getContext().openFileInput("arcadeLevels.json");
        } catch (FileNotFoundException e) {
            is = App.getContext().getResources().openRawResource(R.raw.arcadelevels);
        }

        arcadeLevels = gson.fromJson(new InputStreamReader(is), ArcadeLevels.class);
    }

    public static SharedPreferences getSharedPrefs() {
        if (sharedPrefs == null) {
            sharedPrefs = App.getContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        }
        return sharedPrefs;
    }

    public static boolean isSoundOn() {
        return getSharedPrefs().getBoolean(PREF_SOUND_ON, true);
    }

    public static int getPuzzleSize() {
        return getSharedPrefs().getInt(PREF_CURRENT_PUZZLE_SIZE, 0);
    }

	public static void loadSettings() {
		try {
			File f = Environment.getExternalStorageDirectory();
			f = new File(f, path + File.separator + filename);

			/*
			 * if progress file already exists, read data from it, otherwise
			 * create a new file with default starting data
			 */
			if (f.exists()) {
				InputStream is = new FileInputStream(f);
				ObjectInputStream ois = new ObjectInputStream(is);

				if (ois.readInt() == FILE_VERSION) {
					soundOn = ois.readBoolean();

					ois.close();
					is.close();

					return;
				}

				ois.close();
				is.close();
			}

			saveSettings();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void saveSettings() {
		OutputStream os;
		try {
			File f = Environment.getExternalStorageDirectory();
			f = new File(f, path);
			f.mkdirs();
			f = new File(f, filename);
			f.createNewFile();

			os = new FileOutputStream(f);
			ObjectOutputStream oos = new ObjectOutputStream(os);

			oos.writeInt(FILE_VERSION);

			oos.writeBoolean(soundOn);

			oos.close();
			os.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
