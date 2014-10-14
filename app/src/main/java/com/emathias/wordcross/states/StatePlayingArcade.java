package com.emathias.wordcross.states;

import android.graphics.Canvas;

import com.emathias.wordcross.data.ArcadeLevels;
import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.data.Prefs;

public class StatePlayingArcade extends StatePlaying {

    ArcadeLevels arcadeLevels = ArcadeLevels.loadArcadeLevels();

    public StatePlayingArcade(StateChangeListener listener) {
        super(listener);
    }

    @Override
    String completeNextImageName() {
        return "wincontinue.png";
    }

    @Override
    void completeNextAction() {
        state = STATE_COMPLETE;
    }

    @Override
    void completeMenuAction() {
        state = STATE_NEW;
        initialized = false;
    }

    @Override
    void completeDraw(Canvas c) {
        long bt = arcadeLevels.getCategory(currentPuzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).bestTime;

        String timeForString = "Best time:";
        String timeString = "" + (bt / 60) + ":" + (bt % 60);

        if ((seconds + (minutes * 60)) <= arcadeLevels.getCategory(currentPuzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).goldTimeLimit) {
            medalGold.draw(c);
        } else if ((seconds + (minutes * 60)) <= arcadeLevels.getCategory(currentPuzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).silverTimeLimit) {
            medalSilver.draw(c);
            long gt = arcadeLevels.getCategory(currentPuzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).goldTimeLimit;
            timeForString = "Time for";
            timeString = "gold: " + (gt / 60) + ":" + (gt % 60);
        } else {
            medalBronze.draw(c);
            long st = arcadeLevels.getCategory(currentPuzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).silverTimeLimit;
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
        int s = currentPuzzleSize;
        int l = Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL);
        long t = minutes * 60 + seconds;
        ArcadeLevels.Level level = arcadeLevels.getCategory(s).levels.get(l);
//		Stats.getProgress(s).getLevel(l).completeNewPuzzle();
        level.complete = true;

        if (t < level.bestTime || level.bestTime == 0) {
            level.bestTime = t;
        }

//		if (Stats.getProgress(s).getLevel(l).isLevelComplete()) {
        if (l < arcadeLevels.getCategory(s).getNumOfLevels()) {
            arcadeLevels.getCategory(s).levels.get(l + 1).locked = false;
//			Stats.getProgress(s).getLevel(++l).setLocked(false);
        }
//		}
    }

    @Override
    public String getName() {
        return "StatePlayingArcade";
    }
}
