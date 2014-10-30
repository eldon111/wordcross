package com.emathias.wordcross.data;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

import com.emathias.wordcross.App;
import com.emathias.wordcross.R;
import com.emathias.wordcross.game.Letter;

import android.util.Log;

public class Puzzles {
	
	public static int[][] dictionary;
	private static int loadedSize = 0;
	
	public static void loadDictionary(int size) {
		if (size == loadedSize) {
            return;
        }
		
		InputStream is;
		switch (size) {
			case 3 :
				is = App.getContext().getResources().openRawResource(R.raw.dict3);
				break;
			case 4 :
				is = App.getContext().getResources().openRawResource(R.raw.dict4);
				break;
			case 5 : 
				is = App.getContext().getResources().openRawResource(R.raw.dict5);
				break;
			case 6 :
				is = App.getContext().getResources().openRawResource(R.raw.dict6);
				break;
			default :
				return; // can't find file
		}
		BufferedInputStream bis = new BufferedInputStream(is);
		
		try {
			int numOfChars = bis.available();
			
			dictionary = new int[numOfChars / size][size];
			
			for (int i = 0; i < numOfChars; i++) {
				dictionary[i / size][i % size] = bis.read();
			}
			bis.close();
			is.close();
		} catch (IOException e) {
			Log.d("puzzler","error reading from dictionary file");
			e.printStackTrace();
		}
		
		loadedSize = size;
	}
	
	public static boolean checkWord(int[] word) {
		// make sure proper dictionary is loaded
		if (dictionary == null || dictionary[0].length != word.length)
			loadDictionary(word.length);

        for (int[] aDictionary : dictionary) {
            for (int j = 0; j < word.length; j++) {
                // if one letterNum doesn't match go to next word
                if (aDictionary[j] != word[j])
                    break;

                // all letters have been checked and not invalidated
                if (j == word.length - 1)
                    return true;
            }
        }
		
		// all words failed
		return false;
	}
	
	public static Letter[] loadPuzzle(int size, boolean symmetric) {
        int letterCount = size * size;
        Letter[] letters = new Letter[letterCount];
		
		InputStream is;
		
		if (symmetric) {
			switch (size) {
				case 3 :
					is = App.getContext().getResources().openRawResource(R.raw.size3);
					break;
				case 4 :
					is = App.getContext().getResources().openRawResource(R.raw.size4);
					break;
				case 5 : 
					is = App.getContext().getResources().openRawResource(R.raw.size5);
					break;
				case 6 :
					is = App.getContext().getResources().openRawResource(R.raw.size6);
					break;
				default :
					return null; // can't find file
			}
		} else {
			switch (size) {
				case 3 :
					is = App.getContext().getResources().openRawResource(R.raw.size3asym);
					break;
				case 4 :
					is = App.getContext().getResources().openRawResource(R.raw.size4asym);
					break;
				case 5 : 
					is = App.getContext().getResources().openRawResource(R.raw.size5asym);
					break;
				case 6 :
					is = App.getContext().getResources().openRawResource(R.raw.size6asym);
					break;
				default :
					return null; // can't find file
			}
		}
		
		BufferedInputStream bis = new BufferedInputStream(is);
		
		// this includes all the characters in each puzzle plus a pipe delimiter
		int bytesPerPuzzle = letterCount + 1;
		Log.v("puzzler","bytes per: " + bytesPerPuzzle);
		
		try {
			int numOfPuzzles = bis.available() / bytesPerPuzzle;
            long bytesToSkip = (long) (Math.random() * numOfPuzzles) * bytesPerPuzzle;

			if (bytesToSkip != bis.skip(bytesToSkip)) {
                // we've probably overshot the end of the file
                return null;
            }

			for (int i = 0; i < letterCount; i++) {
				int l = bis.read();
				letters[i] = new Letter(l);
				letters[i].letterNum = l;
			}
			bis.close();
			is.close();
		} catch (IOException e) {
			Log.d("puzzler","error reading from puzzle file");
			e.printStackTrace();
		}
		
		return letters;
	}
}