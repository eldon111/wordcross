package com.emathias.wordcross.states;

import android.graphics.Canvas;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.MotionEvent;

public abstract class State implements Storable {

    private StateChangeListener listener;

    public State(StateChangeListener listener) {
        this.listener = listener;
    }

    protected void requestStateChange(String requestedState, Bundle args) {
        listener.onStateChangeRequested(requestedState, args);
    }

	public abstract void draw(Canvas c);
	public abstract void update(long elapsedTime);
	public abstract void onTouch(MotionEvent event);
	public abstract String getName();
	
	public abstract void start(Bundle args);
	public abstract void stop();
}
