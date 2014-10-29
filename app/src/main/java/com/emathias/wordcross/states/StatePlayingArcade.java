package com.emathias.wordcross.states;

import android.graphics.Canvas;
import android.os.Bundle;

import com.emathias.wordcross.data.ArcadeLevels;
import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.data.Utils;

public class StatePlayingArcade extends StatePlaying {

    private ArcadeLevels arcadeLevels = ArcadeLevels.getArcadeLevels();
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
//        state = STATE_COMPLETE;
//        isComplete = true;

        ArcadeLevels.Category category = arcadeLevels.getCategory(currentPuzzleSize);

        if (category.getLevelByNum(currentArcadeLevel + 1) == null) {
            requestStateChange("backState", null);
            return;
        }

        Bundle args = new Bundle();
        args.putInt(Keys.CURRENT_ARCADE_LEVEL, ++currentArcadeLevel);
        args.putInt(Keys.CURRENT_PUZZLE_REMOVE_COUNT,
                category.getLevelByNum(currentArcadeLevel).removeCount);
        args.putBoolean(Keys.CURRENT_PUZZLE_SYMMETRIC,
                category.getLevelByNum(currentArcadeLevel).symmetric);
        args.putInt(Keys.CURRENT_PUZZLE_SIZE, currentPuzzleSize);
//        currentPuzzleRemoveCount = category.getLevelByNum(currentArcadeLevel).removeCount;
//        currentPuzzleSymmetric = category.getLevelByNum(currentArcadeLevel).symmetric;
//        state = STATE_NEW;
//        initialized = false;

        start(args);
    }

    @Override
    void completeMenuAction() {
//        state = STATE_NEW;
//        initialized = false;
        requestStateChange("backState", null);
    }

    @Override
    void completeDraw(Canvas c) {
        ArcadeLevels.Level level = arcadeLevels.getCategory(currentPuzzleSize).getLevelByNum(currentArcadeLevel);

        String timeForString = "Best time:";
        String timeString = Utils.formatTime(level.bestTime);
//                "" + (level.bestTime / 60) +
//                (level.bestTime / 60 < 10 ? "0" : "") + (level.bestTime / 60) +
//                (level.bestTime % 60 < 10 ? ":0" : ":") + (level.bestTime % 60);

        if (levelTime <= level.goldTimeLimit) {
            medalGold.draw(c);
        } else if (levelTime <= level.silverTimeLimit) {
            medalSilver.draw(c);
            timeForString = "Time for";
            timeString = "gold: " + Utils.formatTime(level.goldTimeLimit);
//                    (level.goldTimeLimit / 60) + ":" + (level.goldTimeLimit % 60);
        } else {
            medalBronze.draw(c);
            timeForString = "Time for";
            timeString = "silver: " + Utils.formatTime(level.silverTimeLimit);
//            (level.silverTimeLimit / 60) + ":" + (level.silverTimeLimit % 60);
        }

        if (levelTime < level.bestTime) {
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
        ArcadeLevels.Category category = arcadeLevels.getCategory(currentPuzzleSize);
        ArcadeLevels.Level level = category.getLevelByNum(currentArcadeLevel);
        level.complete = true;

        if (levelTime < level.bestTime || level.bestTime == 0) {
            level.bestTime = levelTime;
        }

        if (category.getLevelByNum(currentArcadeLevel + 1) != null) {
            category.getLevelByNum(currentArcadeLevel + 1).locked = false;
        }

        ArcadeLevels.saveArcadeLevels();
    }

    @Override
    public String getName() {
        return "StatePlayingArcade";
    }
}
