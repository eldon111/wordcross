package com.skiron.wordcross.states;

import com.skiron.wordcross.App;
import com.skiron.wordcross.game.Sprite;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.widget.TextView;

public class StateFreeSettings implements State {
	
	Sprite[] sizes = new Sprite[5];
	Sprite[] difficulty = new Sprite[4];
	Sprite[] symmetric = new Sprite[2];
	
	private boolean initialized = false;
	
	private void init(final int width, final int height) {
		
		float correctRatio = 15/9;
		float ratio;
		int offsetX, offsetY;
		int optionHeight;
		
		if (width > height) {
			ratio = width / height;
			
		} else {
			ratio = height / width;
		}
		
		for (int i = 0; i < 5; i++) {
			//sizes[i] = new Sprite(null);
		}
		
		for (int i = 0; i < 4; i++) {
					
		}
		
		for (int i = 0; i < 2; i++) {
			
		}
	}

	@Override
	public void draw(Canvas c) {
		if (!initialized) {
			init(c.getWidth(), c.getHeight());
			initialized = true;
		}
	}

	@Override
	public void update(long elapsedTime) {
		// do nothing
	}

	@Override
	public void onTouch(MotionEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String checkForStateChange() {
		return null;
	}

	@Override
	public String getName() {
		return "StateFreeSettings";
	}

	@Override
	public void start() {
		initialized = false;
	}

	@Override
	public void stop() {
		// do nothing
	}

}
