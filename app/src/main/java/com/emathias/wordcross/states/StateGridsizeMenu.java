package com.emathias.wordcross.states;

import android.graphics.Canvas;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

import com.emathias.wordcross.game.Sprite;
import com.emathias.wordcross.tools.Images;
import com.emathias.wordcross.tools.Keys;
import com.emathias.wordcross.tools.Prefs;
import com.emathias.wordcross.tools.Sounds;

public class StateGridsizeMenu extends State implements Storable {
	
	private Sprite[] grids = new Sprite[4];
	private Sprite title;
	private Sprite bg;
	
	private boolean initialized = false;

    public StateGridsizeMenu(StateChangeListener listener) {
        super(listener);
    }
	
	private void init(int width, int height) {
		if (width > height) {
            bg = new Sprite(Images.getAssetImage("menubackground.jpg", width), 0, 0);
            title = new Sprite(Images.getAssetImage("choosegrid.png", width * 3 / 4), width / 8, 0);

			int w = (int) Math.min(width * .23f, height * .45f);
			float x = ((width - (4 * w)) / 2);
			float y = (height * .55f);
			for (int i = 0; i < 4; i++) {
                grids[i] = new Sprite(Images.getAssetImage(Images.IMAGES_GRID_SIZE[i], w),
                        x + (w * i), y);
			}
		} else {
            bg = new Sprite(Images.getAssetImage("menubackgroundvert.jpg", height), 0, 0);
            title = new Sprite(Images.getAssetImage("choosegrid.png", width), 0, height / 10);
			
			int w = (int) Math.min(height * .28f, width * .40f);
			float x = ((width - (2 * w)) / 2);
			float y = (height * .40f);
			for (int i = 0; i < 4; i++) {
                grids[i] = new Sprite(Images.getAssetImage(Images.IMAGES_GRID_SIZE[i], w),
                        x + (w * (i % 2)), y + (w * (i / 2)));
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

        bg.draw(c);
        title.draw(c);

		for (int i = 0; i < 4; i++) {
            grids[i].draw(c);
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
					if (Prefs.getBoolean(Keys.SOUND_ON)) {
						Sounds.playButton();
					}
                    Bundle args = new Bundle();
                    args.putInt(Keys.CURRENT_PUZZLE_SIZE, i + 3);
                    requestStateChange("StateLevelMenu", args);
//					Data.puzzleSize = i + 3;
//					nextState = "StateLevelMenu";
                    return;
				}
			}
		}
	}

//	@Override
//	public String checkForStateChange(Bundle args) {
//		return nextState;
//	}

	@Override
	public String getName() {
		return "StateGridsizeMenu";
	}

	@Override
	public void start(Bundle args) {
		if (!Sounds.isMusicPlaying() && Prefs.getBoolean(Keys.SOUND_ON)) {
			Sounds.startThemeMusic();
		}
	}

	@Override
	public void stop() {
		// do nothing
	}

}
