package com.emathias.wordcross.states;

import android.graphics.Canvas;

import com.emathias.wordcross.data.FreeSettings;

public class StatePlayingFree extends StatePlaying {

    public StatePlayingFree(StateChangeListener listener) {
        super(listener);
    }

    @Override
    String completeNextImageName() {
        return "winnext.png";
    }

    @Override
    void completeNextAction() {
        currentPuzzleSize = FreeSettings.getRandomPuzzleSize();
        currentPuzzleRemoveCount = currentPuzzleSize * currentPuzzleSize
                * FreeSettings.getRandomRemovePercent() / 100;
        currentPuzzleSymmetric = FreeSettings.getRandomSymmetric();

        state = STATE_NEW;
        initialized = false;
    }

    @Override
    void completeMenuAction() {
        state = STATE_COMPLETE;
    }

    @Override
    void completeDraw(Canvas c) {}

    @Override
    void recordLevelCompletion() {}

    @Override
    public String getName() {
        return "StatePlayingFree";
    }
}
