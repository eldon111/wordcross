package com.emathias.wordcross.tools;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;

import android.os.Environment;

public class Stats {
//	private static Progress[] progress = new Progress[4];
//	private static String path = "data" + File.separator + "WordCross";
//	private static String filename = "progress";
//
//	public static int PUZZLES_PER_LEVEL = 1;
//
	public static long gameMoves = 0;
//	public static long totalMoves = 0;
//	public static long totalGamesPlayed = 0;
//	public static long totalGamesFinished = 0;
//
//	// currently supported save file version, if the existing
//	// save file is different, then a new file will be created
//	private static int FILE_VERSION = 2;
//
	public static void resetGameMoves() {
		gameMoves = 0;
	}
//
	// total moves will get saved when a game is finished
	public static void addMove() {
		gameMoves++;
//		totalMoves++;
	}
//
//	public static void addGamePlayed() {
//		totalGamesPlayed++;
//		saveProgress();
//	}
//
//	public static void addGameFinished() {
//		totalGamesFinished++;
//		saveProgress();
//	}
//
//	public static Progress getProgress(int size) {
//		if (size < 3 || size > 6)
//			return null;
//		return progress[size - 3];
//	}
//
//	public static void loadProgress() {
//		try {
//			File f = Environment.getExternalStorageDirectory();
//			f = new File(f, path + File.separator + filename);
//
//			/*
//			 * if progress file already exists, read data from it, otherwise
//			 * create a new file with default starting data
//			 */
//			if (f.exists()) {
//				InputStream is = new FileInputStream(f);
//				ObjectInputStream ois = new ObjectInputStream(is);
//
//				if (ois.readInt() == FILE_VERSION) {
//					for (int i = 0; i < 4; i++) {
//						progress[i] = (Progress) ois.readObject();
//					}
//
//					totalMoves = ois.readLong();
//					totalGamesPlayed = ois.readLong();
//					totalGamesFinished = ois.readLong();
//
//					return;
//				}
//			}
//
//			{
//				/*
//				 * create default stats (start over progress)
//				 */
//				for (int i = 0; i < 4; i++) {
//					progress[i] = new Progress(i + 3);
//
//					for (int j = 0; j < Data.arcadeLevels().getCategory(i + 3).getNumOfLevels(); j++) {
//						if (j == 0)
//							progress[i].addLevel(j, false, 0);
//						else
//							progress[i].addLevel(j, true, 0);
//					}
//				}
//
//				saveProgress();
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
//
//	protected static void saveProgress() {
//		OutputStream os;
//		try {
//			File f = Environment.getExternalStorageDirectory();
//			f = new File(f, path);
//			f.mkdirs();
//			f = new File(f, filename);
//			f.createNewFile();
//
//			os = new FileOutputStream(f);
//			ObjectOutputStream oos = new ObjectOutputStream(os);
//
//			oos.writeInt(FILE_VERSION);
//
//			for (int i = 0; i < 4; i++) {
//				oos.writeObject(progress[i]);
//			}
//
//			oos.writeLong(totalMoves);
//			oos.writeLong(totalGamesPlayed);
//			oos.writeLong(totalGamesFinished);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
//
//
//	/*
//	 * internal classes for tracking arcade mode progress
//	 */
//	public static class Progress implements Serializable {
//		private static final long serialVersionUID = 5776723245852077050L;
//
//		private Level[] levels;
//		private int size;
//
//		public Progress(int s) {
//			size = s;
//			levels = new Level[Data.arcadeLevels().getCategory(size).getNumOfLevels()];
//		}
//
//		public Level getLevel(int levelNum) {
//			if (levelNum < 0 || levelNum >= levels.length)
//				return null;
//			return levels[levelNum];
//		}
//
//		public int getNumOfLevels() {
//			return levels.length;
//		}
//
//		protected void addLevel(int num, boolean locked, int completed) {
//			levels[num] = new Level(num, locked, completed);
//		}
//	}
//
//	public static class Level implements Serializable {
//		private static final long serialVersionUID = -1433020040427766421L;
//
//		private int levelNum;
//		private int puzzlesCompleted = 0;
//		private boolean locked;
//		private long bestTime;
//
//		public Level(int num, boolean lock, int complete) {
//			levelNum = num;
//			locked = lock;
//			puzzlesCompleted = complete;
//		}
//
//		public int getLevelNum() {
//			return levelNum;
//		}
//
//		public void setLevelNum(int levelNum) {
//			this.levelNum = levelNum;
//			saveProgress();
//		}
//
//		public int getPuzzlesCompleted() {
//			return puzzlesCompleted;
//		}
//
//		public void setPuzzlesCompleted(int puzzlesCompleted) {
//			this.puzzlesCompleted = puzzlesCompleted;
//			saveProgress();
//		}
//
//		public boolean isLocked() {
//			return locked;
//		}
//
//		public void setLocked(boolean locked) {
//			this.locked = locked;
//			saveProgress();
//		}
//
//		public void completeNewPuzzle() {
//			if (puzzlesCompleted < PUZZLES_PER_LEVEL)
//				puzzlesCompleted++;
//
//			saveProgress();
//		}
//
//		public boolean isLevelComplete() {
//            return puzzlesCompleted >= PUZZLES_PER_LEVEL;
//        }
//
//		public long getBestTime() {
//			return bestTime;
//		}
//
//		public void setBestTime(long bestTime) {
//			this.bestTime = bestTime;
//			saveProgress();
//		}
//	}
}
