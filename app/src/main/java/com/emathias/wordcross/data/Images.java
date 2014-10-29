package com.emathias.wordcross.data;

import android.graphics.Bitmap;
import android.util.Log;

import com.emathias.wordcross.App;
import com.squareup.picasso.Picasso;

import java.io.IOException;

public class Images {
	public static Bitmap blank = getAssetImage("blank.png", 1);
	
	private static final String[] letterImageResources = {
		"blank",
		"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m",
		"n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};
	
    public static final String[] IMAGES_GRID_SIZE = new String[4];
    public static final String[] IMAGES_LEVELS = new String[20];

    static {
        for (int i = 0; i < IMAGES_GRID_SIZE.length; i++) {
            IMAGES_GRID_SIZE[i] = "grid" + (i + 3) + ".png";
        }
        for (int i = 0; i < IMAGES_LEVELS.length; i++) {
            IMAGES_LEVELS[i] = "level" + (i + 1) + ".png";
        }
    }
	
    public static Bitmap getAssetImage(String filename, int maxDimension) {
        String path = "file:///android_asset/" + filename;
        try {
            return Picasso.with(App.getContext()).load(path).resize(maxDimension, maxDimension).centerInside().get();
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("wordcross", "error loading image: " + path);
            return blank;
        }
    }

    public static Bitmap getAssetImage(String filename, int width, int height) {
        String path = "file:///android_asset/" + filename;
        try {
            return Picasso.with(App.getContext()).load(path).resize(width, height).get();
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("wordcross", "error loading image: " + path);
            return blank;
        }
    }

    public static Bitmap getLetterImage(int letter, int size) {
        return getAssetImage(letterImageResources[letter] + ".png", size);
    }
}
