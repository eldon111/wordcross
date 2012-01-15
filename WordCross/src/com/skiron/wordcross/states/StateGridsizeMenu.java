package com.skiron.wordcross.states;

import com.skiron.wordcross.game.Sprite;
import com.skiron.wordcross.tools.Images;
import com.skiron.wordcross.tools.Settings;
import com.skiron.wordcross.tools.Sounds;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

public class StateGridsizeMenu implements State, Storable {
	
	String nextState = null;
	
	private int width = 0;
	private int height = 0;
	
	private Sprite[] grids = new Sprite[4];
	private Sprite title = new Sprite(Images.chooseGrid);
	private Sprite bg;
	
	private Paint p;
	
	private boolean initialized = false;
	
	private void init(int width, int height) {
		this.width = width;
		this.height = height;
		
		p = new Paint();
		p.setFilterBitmap(true);
		
		if (width > height) {
			bg = new Sprite(Images.gameBackground);
			bg.dstRect = new RectF(0, 0, width, height);
				
			title.dstRect = new RectF(width * .125f, 0, width * .875f,
					(float) (height * .48));
			
			float w = Math.min(width * .23f, height * .45f);
			float x = ((width - (4 * w)) / 2);
			float y = (height * .55f);
			for (int i = 0; i < 4; i++) {
				grids[i] = new Sprite(Images.gridSizeImages[i]);
				grids[i].dstRect = new RectF(x + (w * i), y, x + (w * (i + 1)), y + w);
			}
		} else {
			bg = new Sprite(Images.gameBackgroundVert);
			bg.dstRect = new RectF(0, 0, width, height);
			
			float ratio = (float) title.getImage().getHeight() / (float) title.getImage().getWidth();
			title.dstRect = new RectF(0, height * .1f, width, height * .1f + width * ratio);
			
			float w = Math.min(height * .28f, width * .40f);
			float x = ((width - (2 * w)) / 2);
			float y = (height * .40f);
			for (int i = 0; i < 4; i++) {
				grids[i] = new Sprite(Images.gridSizeImages[i]);
				grids[i].dstRect = new RectF(x + (w * (i % 2)), y + (w * (i / 2)),
						x + (w * (i % 2 + 1)), y + (w * (i / 2 + 1)));
			}
		}
		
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
		
		c.drawBitmap(bg.getImage(), null, bg.dstRect, p);
		
		c.drawBitmap(title.getImage(), null, title.dstRect, p);
		
		for (int i = 0; i < 4; i++) {
			c.drawBitmap(grids[i].getImage(), null, grids[i].dstRect, p);
		}
	}

	@Override
	public void update(long elapsedTime) {
		// do nothing (nothing changes or animates)
	}

	@Override
	public void onTouch(MotionEvent event) {
		if (!initialized) {
			return;
		}
		
		Log.d("puzzler",""+event.getAction());
		
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			for (int i = 0; i < 4; i++) {
				if (grids[i].contains(event.getX(), event.getY())) {
					if (Settings.soundOn) {
						Sounds.playButton();
					}
					Settings.puzzleSize = i + 3;
					nextState = "StateLevelMenu";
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
		return "StateGridsizeMenu";
	}

	@Override
	public void start() {
		nextState = null;
		
		if (!Sounds.isMusicPlaying() && Settings.soundOn) {
			Sounds.startThemeMusic();
		}
	}

	@Override
	public void stop() {
		// do nothing
	}

}
