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
    private static ArcadeLevels arcadeLevels;
    private static Gson gson = new Gson();
    private static final String ARCADE_LEVELS_FILENAME = "arcadelevels.json";

	public List<Category> categories;

    public static ArcadeLevels getArcadeLevels() {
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
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    OutputStream os = App.getContext().openFileOutput(ARCADE_LEVELS_FILENAME, Context.MODE_PRIVATE);
                    OutputStreamWriter writer = new OutputStreamWriter(os);
                    gson.toJson(arcadeLevels, ArcadeLevels.class, writer);
                    writer.close();
                } catch (java.io.IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

	public Category getCategory(int size) {
		return categories.get(size - 3);
	}
	
	public static class Category {
        int size;
        List<Level> levels;

		public int getNumOfLevels() {
			return levels.size();
		}

        public Level getLevelByIndex(int index) {
            return levels.get(index);
        }

        public Level getLevelByNum(int levelNum) {
            for (Level level : levels) {
                if (level.levelNum == levelNum) {
                    return level;
                }
            }
            return null;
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
