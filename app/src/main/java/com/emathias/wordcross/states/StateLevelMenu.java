package com.emathias.wordcross.states;

import com.emathias.wordcross.data.FreeSettings;
import com.emathias.wordcross.game.Sprite;
import com.emathias.wordcross.data.ArcadeLevels;
import com.emathias.wordcross.data.Images;
import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.data.Prefs;
import com.emathias.wordcross.data.Sounds;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Paint.Align;
import android.os.Bundle;
import android.view.MotionEvent;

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

//    private ArcadeLevels.Category category;
    private ArcadeLevels arcadeLevels = ArcadeLevels.loadArcadeLevels();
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
//			bg = new Sprite(Images.gameBackground);
			bg = new Sprite(Images.getAssetImage("menubackground.jpg", width, height), 0, 0);
//			bg.destRect = new RectF(0, 0, width, height);

            title = new Sprite(Images.getAssetImage("chooselevel.png", width * 3 / 4), width / 8, 0);
//			title.destRect = new RectF(width * .125f, 0, width * .875f,
//					(float) (height * .48));
			
			numCols = (int) Math.ceil(Math.sqrt(levels.length * (width / (height * .48))));
			numRows = (int) Math.ceil((double) levels.length / (double) numCols);
			
			numCols = (numCols > levels.length ? levels.length : numCols);
			
			iconWidth = Math.min((width * 19 / 20) / numCols, height * 12 / 25 / numRows);
			x = ((width - (numCols * iconWidth)) / 2);
			y = (height * .48f);
		} else {
//			bg = new Sprite(Images.gameBackgroundVert);
            bg = new Sprite(Images.getAssetImage("menubackgroundvert.jpg", width, height), 0, 0);
//			bg.destRect = new RectF(0, 0, width, height);

            title = new Sprite(Images.getAssetImage("chooselevel.png", width), 0, height / 10);
//			float ratio = (float) title.getImage().getHeight() / (float) title.getImage().getWidth();
//			float h = width * ratio;
//			title.destRect = new RectF(0, height * .1f, width, height * .1f + h);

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
				int l = i * numCols + j;
				
				if (l < levels.length) {
                    levels[l] = new Sprite(Images.getAssetImage(Images.IMAGES_LEVELS[l], iconWidth),
                            x + (j * iconWidth), y + (i * iconWidth));
//					levels[l] = new Sprite(Images.levelImages[l]);
//					levels[l].destRect = new RectF(x + (j * iconWidth), y + (i * iconWidth),
//							x + (j * iconWidth + iconWidth), y + (i * iconWidth + iconWidth));
                    
                    float iconX = x + (j * iconWidth) + (2 * medalWidth);
                    float iconY = y + (i * iconWidth) + (2 * medalWidth);

                    long t = arcadeLevels.getCategory(puzzleSize).levels.get(l).bestTime;
//					long t = Stats.getProgress(Data.puzzleSize).getLevel(l).getBestTime();
					if (arcadeLevels.getCategory(puzzleSize).levels.get(l).locked) {
						timeMedals[l] = new Sprite(imgLock, iconX, iconY);
					} else if (t == 0) {
						timeMedals[l] = new Sprite(imgBlank, iconX, iconY);
					} else if (t <= arcadeLevels.getCategory(puzzleSize).levels.get(l).goldTimeLimit) {
						timeMedals[l] = new Sprite(imgMedalGold, iconX, iconY);
					} else if (t <= arcadeLevels.getCategory(puzzleSize).levels.get(l).silverTimeLimit) {
						timeMedals[l] = new Sprite(imgMedalSilver, iconX, iconY);
					} else {
						timeMedals[l] = new Sprite(imgMedalBronze, iconX, iconY);
					}
					
//					timeMedals[l].destRect = new RectF(x + (j * iconWidth) + (2 * medalWidth), y + (i * iconWidth) + (2 * medalWidth),
//							x + (j * iconWidth + iconWidth), y + (i * iconWidth + iconWidth));
				}
			}
		}
		
		buttonWidth = iconWidth;
		
//		p = new Paint();
//		p.setFilterBitmap(true);
		
		translucentPaint = new Paint();
//		translucentPaint.setFilterBitmap(true);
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
		// do nothing
	}
	
	@Override
	public void restore(Bundle sis) {
		// do nothing
	}
	
	@Override
	public void draw(Canvas c) {
		if (!initialized) {
			init(c.getWidth(), c.getHeight());
		}
		
//		c.drawBitmap(bg.getImage(), null, bg.destRect, null);
        bg.draw(c);
		
//		c.drawBitmap(title.getImage(), null, title.destRect, null);
        title.draw(c);
		
//		Stats.Progress stat = Stats.getProgress(Data.puzzleSize);
		
		for (int i = 0; i < levels.length; i++) {
			if (arcadeLevels.getCategory(puzzleSize).levels.get(i).locked) {
//				c.drawBitmap(levels[i].getImage(), null, levels[i].destRect, translucentPaint);
                levels[i].draw(c, translucentPaint);
			} else {
//				c.drawBitmap(levels[i].getImage(), null, levels[i].destRect, p);
                levels[i].draw(c);
				c.drawText("Best Time:", levels[i].destRect.left + (buttonWidth * 2 / 3),
						levels[i].destRect.bottom - (buttonWidth / 4), textPaint);
				long time = arcadeLevels.getCategory(puzzleSize).levels.get(i).bestTime;
				c.drawText(""+(time / 60) + ":" + (time % 60 < 10 ? "0" + (time % 60) : (time % 60)),
						levels[i].destRect.left + (buttonWidth * 2 / 3),
						levels[i].destRect.bottom - (buttonWidth / 9), textPaint);
			}
			
			if (timeMedals[i].getImage() != null) {
//				c.drawBitmap(timeMedals[i].getImage(), null, timeMedals[i].destRect, p);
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
		if (buttonPressed)
			return;
		
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			for (int i = 0; i < levels.length; i++) {
				if (levels[i].contains(event.getX(), event.getY())) {
					if (arcadeLevels.getCategory(puzzleSize).levels.get(i).locked) {
						return;
					}
					
					buttonPressed = true;

					if (Prefs.getBoolean(Keys.SOUND_ON)) {
						Sounds.playButton();
					}

//					Data.removePercent = level.removeCount;
//					Data.symmetric = level.symmetric;
//                    Prefs.putInt(Keys.CURRENT_ARCADE_LEVEL, i);


					ArcadeLevels.Level level = arcadeLevels.getCategory(puzzleSize).levels.get(i);
                    final Bundle args = new Bundle();
                    args.putInt(Keys.CURRENT_ARCADE_LEVEL, level.levelNum);
                    args.putInt(Keys.CURRENT_PUZZLE_SIZE, puzzleSize);
                    args.putInt(Keys.CURRENT_PUZZLE_REMOVE_COUNT, level.removeCount);
                    args.putBoolean(Keys.CURRENT_PUZZLE_SYMMETRIC, level.symmetric);
                    requestStateChange("StatePlayingArcade", args);
//                    nextState = "StatePlayingArcade";
				}
			}
		}
	}
	
//	@Override
//	public String checkForStateChange() {
//		return nextState;
//	}
	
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
