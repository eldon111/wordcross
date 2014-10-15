package com.emathias.wordcross.game;

import android.graphics.RectF;

public class Letter { //extends Sprite {
//	private static final long serialVersionUID = -1591350562780358546L;

//    public Sprite sprite;
//    public static Sprite fixed;
    public RectF position = new RectF(0, 0, 0, 0);
    public float speed = 0;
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
	
//    public void loadLetterImage(int letterSize) {
//		this.sprite = new Sprite(Images.getLetterImage(letterNum, letterSize, letterSize), 0, 0);
//
//		// set an initial speed (reach dest in 'speed' ms) for letterNum movement
//		this.sprite.speed = 170f;
//        maxDistance = letterSize * 12;
////		this.sprite.speed = 150f / maxDistance;
//	}

    public void setPosition(RectF position) {
        this.position = position;
//        speed = 170f;
//        maxDistance = position.width() * 12;
    }
	
	public void setTarget(float destx, float desty) {
		float x = (destx - position.left);
		float y = (desty - position.top);
		float distance = (float) Math.sqrt(x*x + y*y);
		
		if (distance == 0) {
			return;
		}

        speed = 150f / (position.width() * 12) * distance + 100;
//		sprite.speed = distance / 1.8f;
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
