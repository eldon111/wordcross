package com.emathias.wordcross.states;

import android.graphics.Canvas;
import android.os.Bundle;

import com.emathias.wordcross.data.ArcadeLevels;
import com.emathias.wordcross.data.Keys;

public class StatePlayingArcade extends StatePlaying {

    ArcadeLevels arcadeLevels = ArcadeLevels.getArcadeLevels();
    private int currentArcadeLevel;

    public StatePlayingArcade(StateChangeListener listener) {
        super(listener);
    }

    @Override
    void loadPuzzleParams(Bundle args) {
        // this method will throw a nullpointer exception if no args are passed
        // which is ... ok ..... for now
        currentArcadeLevel = args.getInt(Keys.CURRENT_ARCADE_LEVEL);
        currentPuzzleSize = args.getInt(Keys.CURRENT_PUZZLE_SIZE);
        currentPuzzleRemoveCount = args.getInt(Keys.CURRENT_PUZZLE_REMOVE_COUNT);
        currentPuzzleSymmetric = args.getBoolean(Keys.CURRENT_PUZZLE_SYMMETRIC);
    }

    @Override
    String completeNextImageName() {
        return "wincontinue.png";
    }

    @Override
    void completeNextAction() {
        state = STATE_COMPLETE;

        ArcadeLevels.Category category = arcadeLevels.getCategory(currentPuzzleSize);

        if (currentArcadeLevel >= category.getNumOfLevels()) {
            requestStateChange("backState", null);
            return;
        }

        currentArcadeLevel++;
        currentPuzzleRemoveCount = category.getLevel(currentArcadeLevel).removeCount;
        currentPuzzleSymmetric = category.getLevel(currentArcadeLevel).symmetric;
        state = STATE_NEW;
        initialized = false;
    }

    @Override
    void completeMenuAction() {
//        state = STATE_NEW;
//        initialized = false;
        requestStateChange("backState", null);
    }

    @Override
    void completeDraw(Canvas c) {
        long bt = arcadeLevels.getCategory(currentPuzzleSize).getLevel(currentArcadeLevel).bestTime;

        String timeForString = "Best time:";
        String timeString = "" + (bt / 60) + ":" + (bt % 60);

        if ((seconds + (minutes * 60)) <= arcadeLevels.getCategory(currentPuzzleSize).getLevel(currentArcadeLevel).goldTimeLimit) {
            medalGold.draw(c);
        } else if ((seconds + (minutes * 60)) <= arcadeLevels.getCategory(currentPuzzleSize).getLevel(currentArcadeLevel).silverTimeLimit) {
            medalSilver.draw(c);
            long gt = arcadeLevels.getCategory(currentPuzzleSize).getLevel(currentArcadeLevel).goldTimeLimit;
            timeForString = "Time for";
            timeString = "gold: " + (gt / 60) + ":" + (gt % 60);
        } else {
            medalBronze.draw(c);
            long st = arcadeLevels.getCategory(currentPuzzleSize).getLevel(currentArcadeLevel).silverTimeLimit;
            timeForString = "Time for";
            timeString = "silver: " + (st / 60) + ":" + (st % 60);
        }

        if (seconds + (minutes * 60) < bt) {
            c.drawText("New Record!",
                    statsHolder.destRect.left + timerTextSize * 2,
                    statsHolder.destRect.top + timerTextSize * 33 / 4, finishPaint);
        } else {
            c.drawText(timeForString,
                    statsHolder.destRect.left + timerTextSize * 2,
                    statsHolder.destRect.top + timerTextSize * 15 / 2, finishPaint);
            c.drawText(timeString,
                    statsHolder.destRect.left + timerTextSize * 2,
                    statsHolder.destRect.top + timerTextSize * 18 / 2, finishPaint);
        }
    }

    @Override
    void recordLevelCompletion() {
        long levelTime = minutes * 60 + seconds;
        ArcadeLevels.Category category = arcadeLevels.getCategory(currentPuzzleSize);
        ArcadeLevels.Level level = category.getLevel(currentArcadeLevel);
        level.complete = true;

        if (levelTime < level.bestTime || level.bestTime == 0) {
            level.bestTime = levelTime;
        }

        if (currentArcadeLevel < category.getNumOfLevels() - 1) {
            category.getLevel(currentArcadeLevel + 1).locked = false;
        }

        ArcadeLevels.saveArcadeLevels();
    }

    @Override
    public String getName() {
        return "StatePlayingArcade";
    }
}
