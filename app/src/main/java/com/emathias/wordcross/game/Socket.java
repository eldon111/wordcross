package com.emathias.wordcross.game;

import android.graphics.RectF;

public class Socket {
	
    public RectF position;

	private Letter letter = null;

    public Socket(RectF position) {
        this.position = position;
    }

    public Letter getLetter() {
        return letter;
    }

	public void setLetter(Letter letter) {
		this.letter = letter;
		
		if (this.letter != null) {
//            letter.setPosition(new RectF(0, 0, position.width(), position.height()));
            letter.setTarget(position.left, position.top);
        }
	}

    public boolean hasLetter() {
        return letter != null;
    }

//    public RectF getPosition() {
//        return position;
//    }
//
//    public void setPosition(RectF position) {
//        this.position = position;
//    }
	
	public boolean contains(float x, float y) {
		return position.contains(x, y);
	}
}
