package com.skiron.wordcross.game;

import java.io.IOException;
import java.io.ObjectStreamException;
import java.io.Serializable;

import android.graphics.RectF;

public class Socket implements Serializable {
	/**
	 * this is needed in a serializable class
	 */
	private static final long serialVersionUID = 4118419503921890825L;
	
	//public float x;
	//public float y;
	//public int size;
	
	public RectF dstRect;// = new RectF();
	
	//public boolean fixed;

	public Letter letter = null;
	
	public void setLetter(Letter l) {
		letter = l;
		
		if (letter == null)
			return;
		
		/*l.targetX = dstRect.left;
		l.targetY = dstRect.top;*/
		l.setTarget(dstRect.left, dstRect.top);
		
		//l.dstRect.set(dstRect);
	}
	
	public boolean contains(float x, float y) {
		//Log.d("puzzler", "does: [" + this.x + "," + this.y + "]x" + size
		//		+ " contain [" + x + "," + y + "]");

//		return (x >= this.x && y >= this.y && x < this.x + size
//				&& y < this.y + size);
		
		return dstRect.contains(x, y);
		
		/*{
			return true;
		}

		return false;*/
	}
	
	private void writeObject(java.io.ObjectOutputStream out)
			throws IOException {
//		out.writeFloat(dstRect.left);
//		out.writeFloat(dstRect.top);
//		out.writeFloat(dstRect.right);
//		out.writeFloat(dstRect.bottom);
//		out.writeObject(letter);
	}
	private void readObject(java.io.ObjectInputStream in)
			throws IOException, ClassNotFoundException {
//		dstRect.left = in.readFloat();
//		dstRect.top = in.readFloat();
//		dstRect.right = in.readFloat();
//		dstRect.bottom = in.readFloat();
//		letter = (Letter) in.readObject();
	}
	private void readObjectNoData() 
			throws ObjectStreamException {
		
	}
}
