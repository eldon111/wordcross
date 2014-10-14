package com.emathias.wordcross.game;

public class Socket {
	
    public Sprite sprite;
	
	private Letter letter = null;

    public Letter getLetter() {
        return letter;
    }

	public void setLetter(Letter letter) {
		this.letter = letter;
		
		if (this.letter != null) {
            letter.setTarget(sprite.destRect.left, sprite.destRect.top);
        }
	}

    public boolean hasLetter() {
        return letter != null;
    }
	
	public boolean contains(float x, float y) {
		return sprite.contains(x, y);
	}
}
