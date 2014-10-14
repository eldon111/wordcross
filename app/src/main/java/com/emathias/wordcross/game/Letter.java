package com.emathias.wordcross.game;

import com.emathias.wordcross.data.Images;

public class Letter { //extends Sprite {
//	private static final long serialVersionUID = -1591350562780358546L;

    public Sprite sprite;
//    public static Sprite fixed;

	public float targetX = -1;
	public float targetY = -1;
    private float maxDistance;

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
	
    public void loadLetterImage(int letterSize) {
		this.sprite = new Sprite(Images.getLetterImage(letterNum, letterSize, letterSize), 0, 0);
		
		// set an initial speed (reach dest in 'speed' ms) for letterNum movement
		this.sprite.speed = 170f;
        maxDistance = letterSize * 12;
//		this.sprite.speed = 150f / maxDistance;
	}
	
	public void setTarget(float destx, float desty) {
		float x = (destx - sprite.destRect.left);
		float y = (desty - sprite.destRect.top);
		float distance = (float) Math.sqrt(x*x + y*y);
		
		if (distance == 0) {
			return;
		}

        this.sprite.speed = 150f / maxDistance * distance + 100;
//		sprite.speed = distance / 1.8f;
        sprite.dx = x / sprite.speed;
        sprite.dy = y / sprite.speed;
		
		targetX = destx;
		targetY = desty;
	}
	
	public void update(long elapsedTime) {
		if (targetY >= 0) {
			if (Math.abs(targetX - sprite.destRect.left) <= Math.abs(sprite.dx * elapsedTime) &&
					Math.abs(targetY - sprite.destRect.top) <= Math.abs(sprite.dy * elapsedTime)) {
                sprite.destRect.offsetTo(targetX, targetY);
				targetX = targetY = -1;
			} else {
                sprite.destRect.offset(sprite.dx * elapsedTime, sprite.dy * elapsedTime);
			}
		}
    }
}
