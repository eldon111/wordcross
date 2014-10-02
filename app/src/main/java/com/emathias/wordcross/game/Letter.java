package com.emathias.wordcross.game;

import android.graphics.Bitmap;

public class Letter extends Sprite {
	//private static final long serialVersionUID = -1591350562780358546L;
	
	public float targetX = -1;
	public float targetY = -1;

	public int letter = 0;
	public boolean selected = false;
	public boolean movable = false;
	public boolean isMoving = false;
	public boolean correct = false;
	public boolean rowCorrect = false;
	public boolean colCorrect = false;
	public boolean rowComplete = false;
	public boolean colComplete = false;
	
	public Letter(Bitmap image) {
		super(image);
		
		// set an overall speed (reach dest in 'speed' ms) for letter movement
		speed = 170f;
	}
	
	public void setTarget(float destx, float desty) {
		float x = (destx - destRect.left);
		float y = (desty - destRect.top);
		float distance = (float) Math.sqrt(x*x + y*y);
		
		if (distance == 0) {
			return;
		}
		
		speed = distance / 1.8f;
		dx = x / speed;
		dy = y / speed;
		
		targetX = destx;
		targetY = desty;
	}
	
	public void update(long elapsedTime) {
		//super.update(elapsedTime);
		
		if (targetY >= 0) {
			if (Math.abs(targetX - destRect.left) <= Math.abs(dx * elapsedTime) &&
					Math.abs(targetY - destRect.top) <= Math.abs(dy * elapsedTime)) {
				destRect.offsetTo(targetX, targetY);
				targetX = targetY = -1;
			} else {
				destRect.offset(dx * elapsedTime, dy * elapsedTime);
			}
		}
        
        //if (animate)
        	//anim.update(elapsedTime);
    }

	public boolean contains(float x, float y) {
		return this.destRect.contains(x, y);
	}
	
//	private void writeObject(java.io.ObjectOutputStream out)
//			throws IOException {
//	public void store(Bundle sis) {
//		sis.putFloat("dstrectleft"+serialVersionUID, destRect.left);
//		sis.putFloat("dstrecttop"+serialVersionUID, destRect.top);
//		sis.putFloat("dstrectright"+serialVersionUID, destRect.right);
//		sis.putFloat("dstrectleft"+serialVersionUID, destRect.bottom);
//		out.writeInt(this.letter);
//		//out.writeObject(this.anim);
//		out.writeBoolean(this.animate);
//		out.writeBoolean(this.colComplete);
//		out.writeBoolean(this.colCorrect);
//		out.writeBoolean(this.correct);
//		out.writeBoolean(this.isMoving);
//		out.writeBoolean(this.movable);
//		out.writeBoolean(this.rowComplete);
//		out.writeBoolean(this.rowCorrect);
//		out.writeBoolean(this.selected);
//		sis.putFloat("dstrectleft", this.dx);
//		sis.putFloat("dstrectleft", this.dy);
//		sis.putFloat("dstrectleft", this.speed);
//		sis.putFloat("dstrectleft", this.targetX);
//		sis.putFloat("dstrectleft", this.targetY);
//		sis.putFloat("dstrectleft", this.x);
//		sis.putFloat("dstrectleft", this.y);
//	}
//	private void readObject(java.io.ObjectInputStream in)
//			throws IOException, ClassNotFoundException {
//		destRect.left = in.readFloat();
//		destRect.top = in.readFloat();
//		destRect.right = in.readFloat();
//		destRect.bottom = in.readFloat();
//		this.letter = in.readInt();
//		//this.anim = (Animation) in.readObject();
//		this.animate = in.readBoolean();
//		this.colComplete = in.readBoolean();
//		this.colCorrect = in.readBoolean();
//		this.correct = in.readBoolean();
//		this.isMoving = in.readBoolean();
//		this.movable = in.readBoolean();
//		this.rowComplete = in.readBoolean();
//		this.rowCorrect = in.readBoolean();
//		this.selected = in.readBoolean();
//		this.dx = in.readFloat();
//		this.dy = in.readFloat();
//		this.speed = in.readFloat();
//		this.targetX = in.readFloat();
//		this.targetY = in.readFloat();
//		this.x = in.readFloat();
//		this.y = in.readFloat();
//		
//		this.anim = new Animation(Images.letterImages[this.letter]);
//	}
//	private void readObjectNoData() 
//			throws ObjectStreamException {
//		
//	}
}
