package com.emathias.wordcross.data;

import android.util.SparseBooleanArray;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/*
 * variables are declared with default freeplay settings, but will be replaced
 * from settings file if one exists
 */
public class FreeSettings {

    private static Random random = new Random();
	
	// all sizes but 6 enabled by default
    private static final SparseBooleanArray puzzleSizes = new SparseBooleanArray() {{
            put(3, Prefs.getBoolean(Keys.FREE_PUZZLE_SIZE_3, true));
            put(4, Prefs.getBoolean(Keys.FREE_PUZZLE_SIZE_4, true));
            put(5, Prefs.getBoolean(Keys.FREE_PUZZLE_SIZE_5, true));
            put(6, Prefs.getBoolean(Keys.FREE_PUZZLE_SIZE_6, false));
    }};

	// difficulties choices are simplified for users but will be
	// converted to removePercent
	public static final int EASY = 0;
	public static final int MEDIUM = 1;
	public static final int HARD = 2;
    private static final SparseBooleanArray difficulties = new SparseBooleanArray() {{
        put(EASY, Prefs.getBoolean(Keys.FREE_PUZZLE_DIFFICULTY_EASY, true));
        put(MEDIUM, Prefs.getBoolean(Keys.FREE_PUZZLE_DIFFICULTY_MEDIUM, true));
        put(HARD, Prefs.getBoolean(Keys.FREE_PUZZLE_DIFFICULTY_HARD, true));
    }};
		
	// users can choose a mixture of puzzle types
	// symmetric only by default
    private static boolean symmetric = Prefs.getBoolean(Keys.FREE_PUZZLE_SYMMETRIC, true);
    private static boolean asymmetric = Prefs.getBoolean(Keys.FREE_PUZZLE_ASYMMETRIC, false);
	
	public static void setPuzzleSize(int puzzleSize, boolean setting) {
        puzzleSizes.put(puzzleSize, setting);
        Prefs.putBoolean(Keys.FREE_PUZZLE_SIZE_3, setting);
	}

	public static void setDifficulty(int diff, boolean setting) {
        difficulties.put(diff, setting);
        Prefs.putBoolean(Keys.FREE_PUZZLE_DIFFICULTY_HARD, setting);
	}
	
	public static void setSymmetric(boolean setting) {
		symmetric = setting;
        Prefs.putBoolean(Keys.FREE_PUZZLE_SYMMETRIC, setting);
	}

    public static void setAsymmetric(boolean setting) {
        asymmetric = setting;
        Prefs.putBoolean(Keys.FREE_PUZZLE_ASYMMETRIC, setting);
    }

    public static boolean getPuzzleSize(int puzzleSize) {
        return puzzleSizes.get(puzzleSize);
    }

    public static boolean getDifficulty(int diff) {
        return difficulties.get(diff);
    }

    public static boolean getSymmetric() {
        return symmetric;
    }

    public static boolean getAsymmetric() {
        return asymmetric;
    }
	
	public static int getRandomPuzzleSize() {
		List<Integer> sizes = new ArrayList<>();
        for (int i = puzzleSizes.size() - 1; i >= 0; i--) {
            int key = puzzleSizes.keyAt(i);
            if (puzzleSizes.get(key)) {
                sizes.add(key);
            }
        }
		return getRandomChoice(sizes);
	}
	
	public static int getRandomRemovePercent() {
		List<Integer> removePercents = new LinkedList<>();
        if (difficulties.get(EASY)) {
            removePercents.add(1200 / 25);
        }
        if (difficulties.get(MEDIUM)) {
            removePercents.add(1600 / 25);
        }
        if (difficulties.get(HARD)) {
            removePercents.add(2000 / 25);
        }
		return getRandomChoice(removePercents);
	}
	
	public static boolean getRandomSymmetric() {
		List<Boolean> types = new LinkedList<>();
		if (symmetric) { types.add(true); }
		if (asymmetric) { types.add(false); }
        return getRandomChoice(types);
	}
	
	private static <T> T getRandomChoice(List<T> choices) {
        return choices.get(random.nextInt(choices.size()));
//		return choices.get((int) (Math.random() * choices.size()));
	}
}
