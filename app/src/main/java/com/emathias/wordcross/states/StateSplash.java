package com.emathias.wordcross.states;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.os.Bundle;
import android.view.MotionEvent;

import com.emathias.wordcross.game.Sprite;
import com.emathias.wordcross.tools.Images;

public class StateSplash implements State, Storable {
	
	private static final int SPLASH_TIME = 3000;
	private int elapsedTime = 0;
	private boolean done = false;
	
	private boolean initialized = false;
	
	private Sprite splash; // = new Sprite(Images.splashImage);

    private void init(int width, int height) {
        Bitmap b = Images.getAssetImage("splashbg.jpg", Math.max(width, height));
        if (width > height) {
            splash = new Sprite(b, 0, 0);
        } else {
            Matrix matrix = new Matrix();
            matrix.postRotate(90, width / 2f, width / 2f);
            splash = new Sprite(Bitmap.createBitmap(b, 0, 0, height, width, matrix, false), 0, 0);
        }
	}

	@Override
	public void draw(Canvas c) {
		if (!initialized) {
			init(c.getWidth(), c.getHeight());
			initialized = true;
		}
		
        splash.draw(c);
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
