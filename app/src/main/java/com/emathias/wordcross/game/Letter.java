package com.emathias.wordcross.game;

import android.graphics.RectF;

import java.io.Serializable;

public class Letter implements Serializable {

    public RectF position = new RectF(0, 0, 0, 0);
    private float dx;
    private float dy;

	public float targetX = -1;
	public float targetY = -1;

	public int letterNum = 0;
	public boolean selected = false;
	public boolean movable = false;
	public boolean isMoving = false;
	public boolean correct = false;
	public boolean rowCorrect = false;
	public boolean colCorrect = false;
	public boolean rowComplete = false;
	public boolean colComplete = false;

    public Letter(int letterNum) {
        this.letterNum = letterNum;
    }
	
    public void setPosition(RectF position) {
        this.position = position;
    }
	
	public void setTarget(float destx, float desty) {
		float x = (destx - position.left);
		float y = (desty - position.top);
		float distance = (float) Math.sqrt(x*x + y*y);
		
		if (distance == 0) {
			return;
		}

        float speed = 150f / (position.width() * 12) * distance + 100;
        dx = x / speed;
        dy = y / speed;
		
		targetX = destx;
		targetY = desty;
	}
	
	public void update(long elapsedTime) {
		if (targetY >= 0) {
			if (Math.abs(targetX - position.left) <= Math.abs(dx * elapsedTime) &&
					Math.abs(targetY - position.top) <= Math.abs(dy * elapsedTime)) {
                position.offsetTo(targetX, targetY);
				targetX = targetY = -1;
			} else {
                position.offset(dx * elapsedTime, dy * elapsedTime);
			}
		}
    }
}
