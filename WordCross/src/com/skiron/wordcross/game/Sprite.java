package com.skiron.wordcross.game;

import java.io.Serializable;

import android.graphics.Bitmap;
import android.graphics.RectF;

public class Sprite implements Serializable {
	private static final long serialVersionUID = 3914680361646840884L;

	protected Animation anim;
    	
	public float x;
	public float y;
	public float dx;
	public float dy;
	
	public float speed = 0;
	
	public boolean animate = false;
	
	public RectF dstRect = new RectF(0, 0, 0, 0);
	
	public Sprite(Bitmap image) {
		this(new Animation(image));
	}
	
	public Sprite(Animation anim) {
		this.anim = anim;
		
		if (anim.getImage() != null) {
			dstRect = new RectF(0, 0, anim.getImage().getWidth(), anim.getImage().getHeight());
		} else {
			dstRect = new RectF(0, 0, 0, 0);
		}
	}
	
	public void setAnimationSpeed(float newSpeed) {
		anim.speed = newSpeed;
	}
	
	public Bitmap getImage() {
		return anim.getImage();
	}
	
	public void update(long elapsedTime) {
		dstRect.offset(dx * elapsedTime, dy * elapsedTime);
        
        if (animate)
        	anim.update(elapsedTime);
    }
	
	public boolean contains(float x, float y) {
		return dstRect.contains(x, y);
	}
}
