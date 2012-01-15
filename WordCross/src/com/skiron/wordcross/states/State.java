package com.skiron.wordcross.states;

import android.graphics.Canvas;
import android.view.MotionEvent;

public interface State {
	public void draw(Canvas c);
	public void update(long elapsedTime);
	public void onTouch(MotionEvent event);
	public String checkForStateChange();
	public String getName();
	
	public void start();
	public void stop();
}
