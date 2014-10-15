package com.emathias.wordcross.data;

import android.util.SparseArray;

public class Keys {

    public static final String SOUND_ON = "com.emathias.wordcross.soundOn";

    public static final String CURRENT_ARCADE_LEVEL = "com.emathias.wordcross.currentArcadeLevel";
    public static final String CURRENT_PUZZLE_SIZE = "com.emathias.wordcross.currentPuzzleSize";
    public static final String CURRENT_PUZZLE_REMOVE_COUNT = "com.emathias.wordcross.currentPuzzleRemoveCount";
    public static final String CURRENT_PUZZLE_SYMMETRIC = "com.emathias.wordcross.currentPuzzleSymmetric";

    // free play settings
    public static final SparseArray<String> FREE_PUZZLE_SIZE = new SparseArray<String>() {{
        put(3, "com.emathias.wordcross.puzzleSize3");
        put(4, "com.emathias.wordcross.puzzleSize4");
        put(5, "com.emathias.wordcross.puzzleSize5");
        put(6, "com.emathias.wordcross.puzzleSize6");
    }};

    public static final int EASY = 0;
    public static final int MEDIUM = 1;
    public static final int HARD = 2;
    public static final SparseArray<String> FREE_PUZZLE_DIFFICULTY = new SparseArray<String>() {{
        put(EASY, "com.emathias.wordcross.difficultyEasy");
        put(MEDIUM, "com.emathias.wordcross.difficultyMedium");
        put(HARD, "com.emathias.wordcross.difficultyHard");
    }};

    public static final String FREE_PUZZLE_SYMMETRIC = "com.emathias.wordcross.symmetric";
    public static final String FREE_PUZZLE_ASYMMETRIC = "com.emathias.wordcross.asymmetric";

    // stats
    public static final String STATS_GAME_MOVES = "com.emathias.wordcross.statsGameMoves";
	public static final String STATS_TOTAL_MOVES = "com.emathias.wordcross.statsTotalMoves";
	public static final String STATS_GAMES_PLAYED = "com.emathias.wordcross.statsGamePlayed";
	public static final String STATS_GAMES_FINISHED = "com.emathias.wordcross.statsGameFinished";

    private Keys() {}
}
