package com.emathias.wordcross.data;

public class Utils {

    private Utils() {}

    public static String formatTime(long seconds) {
        return
                (seconds / 60 < 10 ? "0" : "") + (seconds / 60) +
                (seconds % 60 < 10 ? ":0" : ":") + (seconds % 60);
    }
}
