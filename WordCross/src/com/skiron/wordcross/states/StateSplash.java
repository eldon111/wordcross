package com.skiron.wordcross.states;

import com.skiron.wordcross.game.Sprite;
import com.skiron.wordcross.tools.Images;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.MotionEvent;

public class StateSplash implements State, Storable {
	
	private final int SPLASH_TIME = 3000;
	private int elapsedTime = 0;
	private boolean done = false;
	
	private boolean initialized = false;
	
	private Sprite splash = new Sprite(Images.splashImage);
	
	private void init(int width, int height) {
		splash.dstRect.left = splash.dstRect.top = 0;
		splash.dstRect.right = width;
		splash.dstRect.bottom = height;
	}

	@Override
	public void draw(Canvas c) {
		if (!initialized) {
			init(c.getWidth(), c.getHeight());
			initialized = true;
		}
		
		if (c.getWidth() > c.getHeight()) {
			c.drawBitmap(splash.getImage(), null, splash.dstRect, null);
		} else {
			c.save();
			c.rotate(90);
			
			RectF r = new RectF(0, -c.getWidth(), 0 + c.getHeight(), 0);
			c.drawBitmap(splash.getImage(), null, r, null);
			
			c.restore();
		}
	}

	@Override
	public void update(long elapsedTime) {
		this.elapsedTime += elapsedTime;
		
		if (this.elapsedTime >= SPLASH_TIME) {
			done = true;
		}
	}

	@Override
	public void onTouch(MotionEvent event) {
		// do nothing
	}

	@Override
	public String checkForStateChange() {
		return (done ? "StateMainMenu" : null);
	}

	@Override
	public void start() {
		done = false;
		elapsedTime = 0;
	}

	@Override
	public void stop() {
		// do nothing
	}

	@Override
	public String getName() {
		return "StateSplash";
	}

	@Override
	public void store(Bundle sis) {
		// do nothing
	}

	@Override
	public void restore(Bundle sis) {
		// do nothing
	}
}
