package com.emathias.wordcross.game;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;

public class Sprite {
	protected Animation anim;
    	
//	public float x;
//	public float y;
	public float dx;
	public float dy;
	
	public float speed = 0;
	
	public boolean animate = false;
	
	public RectF destRect; // = new RectF(0, 0, 0, 0);
	
	public Sprite(Bitmap image) {
		this(new Animation(image), 0, 0);
	}

    public Sprite(Bitmap image, float x, float y) {
        this(new Animation(image), x, y);
    }
	
	public Sprite(Animation anim, float x, float y) {
		this.anim = anim;
		
		if (anim.getImage() != null) {
			destRect = new RectF(x, y, x + anim.getImage().getWidth(), y + anim.getImage().getHeight());
		} else {
			destRect = new RectF(0, 0, 0, 0);
		}
	}
	
	public void setAnimationSpeed(float newSpeed) {
		anim.speed = newSpeed;
	}
	
	public Bitmap getImage() {
		return anim.getImage();
	}

    public void draw(Canvas c) {
//        c.drawBitmap(anim.getImage(), null, destRect, p);
        c.drawBitmap(anim.getImage(), destRect.left, destRect.top, null);
    }

    public void draw(Canvas c, Paint p) {
//        c.drawBitmap(anim.getImage(), null, destRect, p);
        c.drawBitmap(anim.getImage(), destRect.left, destRect.top, p);
    }

    public void draw(Canvas c, Matrix m, Paint p) {
//        c.drawBitmap(anim.getImage(), null, destRect, p);
//        c.drawBitmap(anim.getImage(), destRect.left, destRect.top, p);
        m.preTranslate(destRect.left, destRect.top);
        c.drawBitmap(anim.getImage(), m, p);
    }

    public void rotateAtCenter(Matrix m, float deg) {
        m.postRotate(deg, destRect.centerX(), destRect.centerY());
    }
	
	public void update(long elapsedTime) {
		destRect.offset(dx * elapsedTime, dy * elapsedTime);
//        x += dx * elapsedTime;
//        y += dy * elapsedTime;

        if (animate) {
            anim.update(elapsedTime);
        }
    }
	
	public boolean contains(float x, float y) {
		return destRect.contains(x, y);
	}
}
