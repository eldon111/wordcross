package com.emathias.wordcross.game;

import android.graphics.RectF;

public class Socket {
	
	public RectF dstRect;// = new RectF();
	
	//public boolean fixed;

	public Letter letter = null;
	
	public void setLetter(Letter l) {
		letter = l;
		
		if (letter == null)
			return;
		
		l.setTarget(dstRect.left, dstRect.top);
	}
	
	public boolean contains(float x, float y) {
		return dstRect.contains(x, y);
	}
}
