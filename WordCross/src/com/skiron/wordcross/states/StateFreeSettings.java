package com.skiron.wordcross.states;

import com.skiron.wordcross.game.Sprite;

import android.graphics.Canvas;
import android.view.MotionEvent;

public class StateFreeSettings implements State {
	
	Sprite[] sizes = new Sprite[5];
	Sprite[] difficulty = new Sprite[4];
	Sprite[] symmetric = new Sprite[2];
	
	private boolean initialized = false;
	
	private void init() {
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
			init();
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
