package com.emathias.wordcross.states;

import android.graphics.Canvas;
import android.os.Bundle;

import com.emathias.wordcross.data.FreeSettings;

public class StatePlayingFree extends StatePlaying {

    public StatePlayingFree(StateChangeListener listener) {
        super(listener);
    }

    @Override
    void loadPuzzleParams(Bundle args) {
        generateRandomParams();
    }

    @Override
    String completeNextImageName() {
        return "winnext.png";
    }

    @Override
    void completeNextAction() {
//        generateRandomParams();
//        state = STATE_NEW;
//        state = 0;
//        initialized = false;
        start(null);
    }

    @Override
    void completeMenuAction() {
//        state = STATE_COMPLETE;
        requestStateChange("backState", null);
    }

    @Override
    void completeDraw(Canvas c) {}

    @Override
    void recordLevelCompletion() {}

    @Override
    public String getName() {
        return "StatePlayingFree";
    }

    private void generateRandomParams() {
        currentPuzzleSize = FreeSettings.getRandomPuzzleSize();
        currentPuzzleRemoveCount = currentPuzzleSize * currentPuzzleSize
                * FreeSettings.getRandomRemovePercent() / 100;
        currentPuzzleSymmetric = FreeSettings.getRandomSymmetric();
    }
}
