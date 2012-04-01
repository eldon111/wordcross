package com.skiron.wordcross.states;

import com.skiron.wordcross.AdActivity;
import com.skiron.wordcross.App;
import com.skiron.wordcross.game.Sprite;
import com.skiron.wordcross.tools.ArcadeSettings;
import com.skiron.wordcross.tools.Images;
import com.skiron.wordcross.tools.Settings;
import com.skiron.wordcross.tools.Sounds;
import com.skiron.wordcross.tools.Stats;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Paint.Align;
import android.os.Bundle;
import android.view.MotionEvent;

public class StateLevelMenu implements State, Storable {
	
	private String nextState = null;
	
	private Sprite bg;
	private Sprite title = new Sprite(Images.chooseLevel);
	private Sprite[] levels;
	private Sprite[] timeMedals;
	
	private float buttonWidth;
	
	private Paint p;
	private Paint t;
	private Paint text;
	
	private boolean initialized = false;
	
	private boolean buttonPressed = false;
	
	private void init(int width, int height) {
		levels = new Sprite[ArcadeSettings.getCategory(Settings.puzzleSize).numOfLevels];
		timeMedals = new Sprite[ArcadeSettings.getCategory(Settings.puzzleSize).numOfLevels];
		
		int numCols = 0;
		int numRows = 0;
		float w;
		float x;
		float y;
		
		if (width > height) {
			bg = new Sprite(Images.gameBackground);
			bg.dstRect = new RectF(0, 0, width, height);
			
			title.dstRect = new RectF(width * .125f, 0, width * .875f,
					(float) (height * .48));
			
			numCols = (int) Math.ceil(Math.sqrt(levels.length * (width / (height * .48))));
			numRows = (int) Math.ceil((double) levels.length / (double) numCols);
			
			numCols = (numCols > levels.length ? levels.length : numCols);
			
			w = Math.min((width * .95f) / numCols, height * .48f / numRows);
			x = ((width - (numCols * w)) / 2);
			y = (height * .48f);
		} else {
			bg = new Sprite(Images.gameBackgroundVert);
			bg.dstRect = new RectF(0, 0, width, height);
			
			float ratio = (float) title.getImage().getHeight() / (float) title.getImage().getWidth();
			float h = width * ratio;
			title.dstRect = new RectF(0, height * .1f, width, height * .1f + h);
			
			numRows = (int) Math.ceil(Math.sqrt(levels.length * ((height * .86f - h) / (width * .95f))));
			numCols = (int) Math.ceil((double) levels.length / (double) numRows);
			
			w = Math.min((width * .95f) / numCols, (height * .86f - h) / numRows);
			x = ((width - (numCols * w)) / 2);
			y = (height * .1f + h);
		}
		
		float mw = w / 3;
		for (int i = 0; i < numRows; i++) {
			for (int j = 0; j < numCols; j++) {
				int l = i * numCols + j;
				
				if (l < levels.length) {
					levels[l] = new Sprite(Images.levelImages[l]);
					levels[l].dstRect = new RectF(x + (j * w), y + (i * w),
							x + (j * w + w), y + (i * w + w));
					
					long t = Stats.getProgress(Settings.puzzleSize).getLevel(l + 1).getBestTime();
					if (Stats.getProgress(Settings.puzzleSize).getLevel(l + 1).isLocked()) {
						timeMedals[l] = new Sprite(Images.lock);
					} else if (t == 0) {
						timeMedals[l] = new Sprite(Images.blank);
					} else if (t <= ArcadeSettings.getCategory(Settings.puzzleSize).getLevel(l + 1).goldTime) {
						timeMedals[l] = new Sprite(Images.medalGold);
					} else if (t <= ArcadeSettings.getCategory(Settings.puzzleSize).getLevel(l + 1).silverTime) {
						timeMedals[l] = new Sprite(Images.medalSilver);
					} else {
						timeMedals[l] = new Sprite(Images.medalBronze);
					}
					
					timeMedals[l].dstRect = new RectF(x + (j * w) + (2 * mw), y + (i * w) + (2 * mw),
							x + (j * w + w), y + (i * w + w));
				}
			}
		}
		
		buttonWidth = w;
		
		p = new Paint();
		p.setFilterBitmap(true);
		
		t = new Paint();
		t.setFilterBitmap(true);
		t.setAlpha(200);
		
		text = new Paint();
		text.setAntiAlias(true);
		text.setTextSize(w / 9);
		text.setColor(Color.WHITE);
		text.setTextAlign(Align.RIGHT);
		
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
		
		c.drawBitmap(bg.getImage(), null, bg.dstRect, null);
		
		c.drawBitmap(title.getImage(), null, title.dstRect, null);
		
		Stats.Progress stat = Stats.getProgress(Settings.puzzleSize);
		
		for (int i = 0; i < levels.length; i++) {
			if (stat.getLevel(i + 1).isLocked()) {
				c.drawBitmap(levels[i].getImage(), null, levels[i].dstRect, t);
			} else {
				c.drawBitmap(levels[i].getImage(), null, levels[i].dstRect, p);
				c.drawText("Best Time:", levels[i].dstRect.left + (buttonWidth * 2 / 3),
						levels[i].dstRect.bottom - (buttonWidth / 4), text);
				long time = stat.getLevel(i + 1).getBestTime();
				c.drawText(""+(time / 60) + ":" + (time % 60 < 10 ? "0" + (time % 60) : (time % 60)),
						levels[i].dstRect.left + (buttonWidth * 2 / 3),
						levels[i].dstRect.bottom - (buttonWidth / 9), text);
			}
			
			if (timeMedals[i].getImage() != null) {
				c.drawBitmap(timeMedals[i].getImage(), null, timeMedals[i].dstRect, p);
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
					Stats.Progress stat = Stats.getProgress(Settings.puzzleSize);
					
					if (stat.getLevel(i + 1).isLocked()) {
						return;
					}
					
					ArcadeSettings.Level l = ArcadeSettings.getCategory(Settings.puzzleSize).getLevel(i + 1);
					
					Settings.removePercent = l.removePercent;
					Settings.symmetric = l.symmetric;
					Settings.currentLevel = i + 1;
					
					buttonPressed = true;
					
					if (Settings.soundOn) {
						Sounds.playButton();
					}
					
					Intent myIntent = new Intent(App.getContext(), AdActivity.class);
					myIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					App.getContext().startActivity(myIntent);
					
					new Thread() {
						public void run() {
							try {
								Thread.sleep(2000);
							} catch (InterruptedException e) {
								e.printStackTrace();
							}
							
							nextState = "StateArcade";
						}
					}.start();
					
					return;
				}
			}
		}
	}
	
	@Override
	public String checkForStateChange() {
		return nextState;
	}
	
	@Override
	public String getName() {
		return "StateLevelMenu";
	}
	
	@Override
	public void start() {
		nextState = null;
		initialized = false;
		buttonPressed = false;
		
		if (!Sounds.isMusicPlaying() && Settings.soundOn) {
			Sounds.startThemeMusic();
		}
	}
	
	@Override
	public void stop() {
		//do nothing
	}
}
