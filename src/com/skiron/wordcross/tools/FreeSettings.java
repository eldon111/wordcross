package com.skiron.wordcross.tools;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.util.LinkedList;

import android.os.Environment;

/*
 * variables are declared with default freeplay settings, but will be replaced
 * from settings file if one exists
 */
public class FreeSettings {
	
	protected static String path = "data" + File.separator + "WordCross";
	protected static String filename = "freesettings";
	
	// currently supported save file version, if the existing
	// save file is different, then a new file will be created
	private static int FILE_VERSION = 2;
	
	// all sizes but 6 enabled by default
	public static boolean[] puzzleSize = {true, true, true, false};
	
	// difficulty choices are simplified for users but will be
	// converted to removePercent
	public static final int EASY = 0;
	public static final int MEDIUM = 1;
	public static final int HARD = 2;
	public static boolean[] difficulty = {true, true, true};
		
	// users can choose a mixture of puzzle types
	// symmetric only by default
	public static boolean symmetric = true;
	public static boolean asymmetric = false;
	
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
					puzzleSize = (boolean[]) ois.readObject();
					difficulty = (boolean[]) ois.readObject();
					symmetric = ois.readBoolean();
					asymmetric = ois.readBoolean();
					
					ois.close();
					is.close();
					
					return;
				} else {
					ois.close();
					is.close();
				}
			} else {
				saveSettings();
			}
			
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
			
			oos.writeObject(puzzleSize);
			oos.writeObject(difficulty);
			oos.writeBoolean(symmetric);
			oos.writeBoolean(asymmetric);
			
			oos.close();
			os.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void enablePuzzleSize(int size) {
		if (size < 3 || size > 6)
			return;
		
		puzzleSize[size - 3] = true;
		
		saveSettings();
	}
	
	public static void enableDifficulty(int diff) {
		if (diff < EASY || diff > HARD)
			return;
		
		difficulty[diff] = true;
		
		saveSettings();
	}
	
	public static void enableSymmetric() {
		symmetric = true;
		
		saveSettings();
	}
	
	public static void enableAsymmetric() {
		asymmetric = true;
		
		saveSettings();
	}
	
	public static void disablePuzzleSize(int size) {
		if (size < 3 || size > 6)
			return;
		
		puzzleSize[size - 3] = false;
		
		int count = 0;
		for (int i = 0; i < 4; i++) {
			if (puzzleSize[i] == true)
				count++;
		}
		if (count == 0)
			puzzleSize[2] = true; // default to size 5 puzzles
		
		saveSettings();
	}
	
	public static void disableDifficulty(int diff) {
		if (diff < EASY || diff > HARD)
			return;
		
		difficulty[diff] = false;
		
		int count = 0;
		for (int i = EASY; i <= HARD; i++) {
			if (difficulty[i] == true)
				count++;
		}
		if (count == 0)
			difficulty[MEDIUM] = true; // default to medium difficulty
		
		saveSettings();
	}
	
	public static void disableSymmetric() {
		symmetric = false;
		
		if (!symmetric && !asymmetric)
			symmetric = true;
		
		saveSettings();
	}
	
	public static void disableAsymmetric() {
		asymmetric = false;
		
		if (!symmetric && !asymmetric)
			asymmetric = true;
		
		saveSettings();
	}
	
	public static int getPuzzleSize() {
		LinkedList<Integer> l = new LinkedList<Integer>();
		for (int i = 0; i < 4; i++) {
			if (puzzleSize[i])
				l.add(i + 3);
		}
		return getRandomChoice(l);
	}
	
	public static int getRemovePercent() {
		LinkedList<Integer> l = new LinkedList<Integer>();
		for (int i = 0; i < 3; i++) {
			if (difficulty[i])
				l.add(i);
		}
		int diff = getRandomChoice(l);
		
		if (diff == EASY) {
			return (1200/25);
		} else if (diff == MEDIUM) {
			return (1600/25);
		} else {
			return (2000/25);
		}
	}
	
	public static boolean getSymmetric() {
		LinkedList<Integer> l = new LinkedList<Integer>();
		if (symmetric)
			l.add(0);
		if (asymmetric)
			l.add(1);
		
		switch (getRandomChoice(l)) {
			case 1: return false;
			default: return true;
		}
	}
	
	private static int getRandomChoice(LinkedList<Integer> choices) {
		return choices.get((int) (Math.random() * choices.size()));
	}
}
