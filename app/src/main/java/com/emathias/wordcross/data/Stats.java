package com.emathias.wordcross.data;

public class Stats {

    public static int gameMoves() {
        return Prefs.getInt(Keys.STATS_GAME_MOVES, 0);
    }

    public static int totalMoves() {
        return Prefs.getInt(Keys.STATS_TOTAL_MOVES, 0);
    }

    public static int gamesPlayed() {
        return Prefs.getInt(Keys.STATS_GAMES_PLAYED, 0);
    }

    public static int gamesFinished() {
        return Prefs.getInt(Keys.STATS_GAMES_FINISHED, 0);
    }

	public static void resetGameMoves() {
        Prefs.putInt(Keys.STATS_GAME_MOVES, 0);
	}

	public static void addMove() {
		Prefs.putInt(Keys.STATS_GAME_MOVES, gameMoves() + 1);
		Prefs.putInt(Keys.STATS_TOTAL_MOVES, totalMoves() + 1);
	}

    public static void addGamePlayed() {
        Prefs.putInt(Keys.STATS_GAMES_PLAYED, gamesPlayed() + 1);
    }

    public static void addGameFinished() {
        Prefs.putInt(Keys.STATS_GAMES_FINISHED, gamesFinished() + 1);
    }
}
