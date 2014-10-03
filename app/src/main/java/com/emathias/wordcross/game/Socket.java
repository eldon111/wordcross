package com.emathias.wordcross.game;

public class Socket {
	
//	public RectF dstRect;// = new RectF();
    public Sprite sprite;
	
	public Letter letter = null;
	
	public void setLetter(Letter l) {
		letter = l;
		
		if (letter == null)
			return;
		
		l.setTarget(sprite.destRect.left, sprite.destRect.top);
	}
	
	public boolean contains(float x, float y) {
		return sprite.contains(x, y);
	}
}
