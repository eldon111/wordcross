package com.emathias.wordcross.tools;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

import android.os.Environment;

public class Settings {
	protected static String path = "data" + File.separator + "WordCross";
	protected static String filename = "settings";
	
	// currently supported save file version, if the existing
	// save file is different, then a new file will be created
	private static int FILE_VERSION = 2;
	
	public static boolean soundOn = true;

	public static int puzzleSize;
	
	public static int removePercent;
	
//	public static int difficulty;
//	public static final int DIFFICULTY_EASY = 0;
//	public static final int DIFFICULTY_MEDIUM = 1;
//	public static final int DIFFICULTY_HARD = 2;
	
	public static boolean symmetric;
	
	// only used for arcade mode and only for updating stats
	public static int currentLevel;
	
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
