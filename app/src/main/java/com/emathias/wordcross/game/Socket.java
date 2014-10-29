package com.emathias.wordcross.game;

import android.graphics.RectF;

import java.io.Serializable;

public class Socket implements Serializable {
	
    private RectF position;

	private Letter letter = null;

    public Letter getLetter() {
        return letter;
    }

	public void setLetter(Letter letter) {
		this.letter = letter;
        setLetterTarget();
	}

    public boolean hasLetter() {
        return letter != null;
    }

    public RectF getPosition() {
        return position;
    }

    public void setPosition(RectF position) {
        this.position = position;
        setLetterTarget();
    }

    private void setLetterTarget() {
        if (letter != null && position != null) {
            letter.setTarget(position.left, position.top);
        }
    }
	
	public boolean contains(float x, float y) {
		return position.contains(x, y);
	}
}
