package com.emathias.wordcross.states;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Paint.Align;
import android.os.Bundle;
import android.view.MotionEvent;

import com.emathias.wordcross.data.ArcadeLevels;
import com.emathias.wordcross.data.Images;
import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.data.Prefs;
import com.emathias.wordcross.data.Sounds;
import com.emathias.wordcross.data.Utils;
import com.emathias.wordcross.game.Sprite;

public class StateLevelMenu extends State implements Storable {
	
	private Sprite bg;
	private Sprite title;
	private Sprite[] levels;
	private Sprite[] timeMedals;
	
	private float buttonWidth;
	
	private Paint translucentPaint;
	private Paint textPaint;
	
	private boolean initialized = false;
	
	private boolean buttonPressed = false;

    private ArcadeLevels arcadeLevels = ArcadeLevels.getArcadeLevels();
    private int puzzleSize;

    public StateLevelMenu(StateChangeListener listener) {
        super(listener);
    }

    private void init(int width, int height) {
        ArcadeLevels.Category category = arcadeLevels.getCategory(puzzleSize);

		levels = new Sprite[category.getNumOfLevels()];
		timeMedals = new Sprite[category.getNumOfLevels()];
		
		int numCols;
		int numRows;
		int iconWidth;
		float x;
		float y;
		
		if (width > height) {
			bg = new Sprite(Images.getAssetImage("menubackground.jpg", width, height), 0, 0);

            title = new Sprite(Images.getAssetImage("chooselevel.png", width * 3 / 4), width / 8, 0);

			numCols = (int) Math.ceil(Math.sqrt(levels.length * (width / (height * .48))));
			numRows = (int) Math.ceil((double) levels.length / (double) numCols);
			
			numCols = (numCols > levels.length ? levels.length : numCols);
			
			iconWidth = Math.min((width * 19 / 20) / numCols, height * 12 / 25 / numRows);
			x = ((width - (numCols * iconWidth)) / 2);
			y = (height * .48f);
		} else {
            bg = new Sprite(Images.getAssetImage("menubackgroundvert.jpg", width, height), 0, 0);

            title = new Sprite(Images.getAssetImage("chooselevel.png", width), 0, height / 10);

			int iconHeight = title.getImage().getHeight();
			numRows = (int) Math.ceil(Math.sqrt(levels.length * ((height * .86f - iconHeight) / (width * .95f))));
			numCols = (int) Math.ceil((double) levels.length / (double) numRows);

			iconWidth = Math.min((width * 19 / 20) / numCols, (height * 43 / 50 - iconHeight) / numRows);
			x = ((width - (numCols * iconWidth)) / 2);
			y = (height * .1f + iconHeight);
		}

		int medalWidth = iconWidth / 3;
        Bitmap imgLock = Images.getAssetImage("lock.png", medalWidth);
        Bitmap imgBlank = Images.getAssetImage("blank.png", medalWidth);
        Bitmap imgMedalGold = Images.getAssetImage("medalgold.png", medalWidth);
        Bitmap imgMedalSilver = Images.getAssetImage("medalsilver.png", medalWidth);
        Bitmap imgMedalBronze = Images.getAssetImage("medalbronze.png", medalWidth);
		
		for (int i = 0; i < numRows; i++) {
			for (int j = 0; j < numCols; j++) {
				int levelIndex = i * numCols + j;
				
				if (levelIndex < levels.length) {
                    levels[levelIndex] = new Sprite(Images.getAssetImage(Images.IMAGES_LEVELS[levelIndex], iconWidth),
                            x + (j * iconWidth), y + (i * iconWidth));

                    float iconX = x + (j * iconWidth) + (2 * medalWidth);
                    float iconY = y + (i * iconWidth) + (2 * medalWidth);

                    ArcadeLevels.Level level = arcadeLevels.getCategory(puzzleSize).getLevelByIndex(levelIndex);
					if (level.locked) {
						timeMedals[levelIndex] = new Sprite(imgLock, iconX, iconY);
					} else if (level.bestTime == 0) {
						timeMedals[levelIndex] = new Sprite(imgBlank, iconX, iconY);
					} else if (level.bestTime <= level.goldTimeLimit) {
						timeMedals[levelIndex] = new Sprite(imgMedalGold, iconX, iconY);
					} else if (level.bestTime <= level.silverTimeLimit) {
						timeMedals[levelIndex] = new Sprite(imgMedalSilver, iconX, iconY);
					} else {
						timeMedals[levelIndex] = new Sprite(imgMedalBronze, iconX, iconY);
					}
				}
			}
		}
		
		buttonWidth = iconWidth;
		
		translucentPaint = new Paint();
		translucentPaint.setAlpha(200);
		
		textPaint = new Paint();
		textPaint.setAntiAlias(true);
		textPaint.setTextSize(iconWidth / 9);
		textPaint.setColor(Color.WHITE);
		textPaint.setTextAlign(Align.RIGHT);
		
		initialized = true;
	}
	
	@Override
	public void store(Bundle sis) {
        sis.putInt(Keys.CURRENT_PUZZLE_SIZE, puzzleSize);
	}
	
	@Override
	public void restore(Bundle sis) {
        if (sis != null) {
            puzzleSize = sis.getInt(Keys.CURRENT_PUZZLE_SIZE);
        }
	}
	
	@Override
	public void draw(Canvas c) {
		if (!initialized) {
			init(c.getWidth(), c.getHeight());
		}
		
        bg.draw(c);
        title.draw(c);
		
		for (int i = 0; i < levels.length; i++) {
			if (arcadeLevels.getCategory(puzzleSize).getLevelByIndex(i).locked) {
                levels[i].draw(c, translucentPaint);
			} else {
                levels[i].draw(c);
				c.drawText("Best Time:", levels[i].destRect.left + (buttonWidth * 2 / 3),
						levels[i].destRect.bottom - (buttonWidth / 4), textPaint);
				c.drawText(Utils.formatTime(arcadeLevels.getCategory(puzzleSize).getLevelByIndex(i).bestTime),
						levels[i].destRect.left + (buttonWidth * 2 / 3),
						levels[i].destRect.bottom - (buttonWidth / 9), textPaint);
			}
			
			if (timeMedals[i].getImage() != null) {
                timeMedals[i].draw(c);
			}
		}
	}
	
	@Override
	public void update(long elapsedTime) {
		// do nothing
	}
	
	@Override
	public void onTouch(MotionEvent event) {
		if (buttonPressed) {
            return;
        }
		
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			for (int i = 0; i < levels.length; i++) {
				if (levels[i].contains(event.getX(), event.getY())) {
					ArcadeLevels.Level level = arcadeLevels.getCategory(puzzleSize).getLevelByIndex(i);

					if (level.locked) {
						return;
					}

					buttonPressed = true;

					if (Prefs.getBoolean(Keys.SOUND_ON)) {
						Sounds.playButton();
					}

                    final Bundle args = new Bundle();
                    args.putInt(Keys.CURRENT_ARCADE_LEVEL, level.levelNum);
                    args.putInt(Keys.CURRENT_PUZZLE_SIZE, puzzleSize);
                    args.putInt(Keys.CURRENT_PUZZLE_REMOVE_COUNT, level.removeCount);
                    args.putBoolean(Keys.CURRENT_PUZZLE_SYMMETRIC, level.symmetric);
                    requestStateChange("StatePlayingArcade", args);
				}
			}
		}
	}
	
	@Override
	public String getName() {
		return "StateLevelMenu";
	}
	
	@Override
	public void start(Bundle args) {
		initialized = false;
		buttonPressed = false;

        if (args != null) {
            puzzleSize = args.getInt(Keys.CURRENT_PUZZLE_SIZE);
        }
		
		if (!Sounds.isMusicPlaying() && Prefs.getBoolean(Keys.SOUND_ON)) {
			Sounds.startThemeMusic();
		}
	}
	
	@Override
	public void stop() {
		//do nothing
	}
}
