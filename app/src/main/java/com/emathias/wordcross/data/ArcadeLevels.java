package com.emathias.wordcross.data;

import android.content.Context;

import com.emathias.wordcross.App;
import com.emathias.wordcross.R;
import com.google.gson.Gson;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.util.List;

public class ArcadeLevels {
    private static Gson gson = new Gson();
    private static final String ARCADE_LEVELS_FILENAME = "arcadelevels.json";

	public List<Category> categories; // = new Category[4];

    public static ArcadeLevels loadArcadeLevels() {
        InputStream is;
        try {
            is = App.getContext().openFileInput(ARCADE_LEVELS_FILENAME);
            ArcadeLevels arcadeLevels = gson.fromJson(new InputStreamReader(is), ArcadeLevels.class);
            if (arcadeLevels == null) {
                return loadDefaultArcadeLevels();
            }
            return arcadeLevels;
        } catch (FileNotFoundException e) {
            return loadDefaultArcadeLevels();
        }
    }

    private static ArcadeLevels loadDefaultArcadeLevels() {
        InputStream is = App.getContext().getResources().openRawResource(R.raw.arcadelevels);
        ArcadeLevels arcadeLevels = gson.fromJson(new InputStreamReader(is), ArcadeLevels.class);
        saveArcadeLevels(arcadeLevels);
        return arcadeLevels;
    }

    public static void saveArcadeLevels(ArcadeLevels arcadeLevels) {
        try {
            OutputStream os = App.getContext().openFileOutput(ARCADE_LEVELS_FILENAME, Context.MODE_PRIVATE);
            OutputStreamWriter writer = new OutputStreamWriter(os);
            gson.toJson(arcadeLevels, ArcadeLevels.class, writer);
            writer.close();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

	public Category getCategory(int size) {
		return categories.get(size - 3);
	}
	
	public static class Category {
        public int size;
        public List<Level> levels;

		public int getNumOfLevels() {
			return levels.size();
		}
	}
	
	public static class Level implements Serializable {
        // attributes
        public int levelNum;
        public int removeCount;
        public boolean symmetric;

		public long bronzeTimeLimit = 30;
		public long silverTimeLimit = 20;
		public long goldTimeLimit = 10;

        // stats w/ defaults
        public boolean complete = false;
        public boolean locked = true;
        public long bestTime = 0;
	}
}
