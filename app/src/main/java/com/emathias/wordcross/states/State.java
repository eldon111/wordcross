package com.emathias.wordcross.states;

import android.graphics.Canvas;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.MotionEvent;

public abstract class State {

//    private String requestedState;
//    private Bundle args;
    private StateChangeListener listener;

    public State(StateChangeListener listener) {
        this.listener = listener;
    }

    protected void requestStateChange(String requestedState, Bundle args) {
//        this.requestedState = requestedState;
//        this.args = args;
        listener.onStateChangeRequested(requestedState, args);
    }

//    public String checkForStateChange(Bundle args) {
//        String requestedState = this.requestedState;
//        if (requestedState != null) {
//            args.putAll(this.args);
//            this.args.clear();
//            this.requestedState = null;
//            return requestedState;
//        }
//        return null;
//    }

	public abstract void draw(Canvas c);
	public abstract void update(long elapsedTime);
	public abstract void onTouch(MotionEvent event);
//	public abstract String checkForStateChange(Bundle args);
	public abstract String getName();
	
	public abstract void start(Bundle args);
	public abstract void stop();
}
