package com.skiron.wordcross.game;

import java.io.Serializable;
import java.util.ArrayList;

import android.graphics.Bitmap;

public class Animation {
	
	//private Queue<AnimFrame> frames;
	private ArrayList<AnimFrame> frames;
	private int currFrameIndex;
    private long animTime;
    private long totalDuration;
    public float speed = 1.0f;
	
	public Animation(Bitmap image) {
		this(new ArrayList<AnimFrame>(), 0);
		addFrame(image, 1);
	}
	
	public Animation() {
        this(new ArrayList<AnimFrame>(), 0);
    }


    private Animation(ArrayList<AnimFrame> frames, long totalDuration) {
        this.frames = frames;
        this.totalDuration = totalDuration;
        start();
    }
    
	public synchronized void addFrame(Bitmap image, long duration) {
		totalDuration += duration;
		frames.add(new AnimFrame(image, totalDuration));
	}

	/**
	 *  Starts this animation over from the beginning.
	 */
	public synchronized void start() {
		animTime = 0;
		currFrameIndex = 0;
	}
	
	/**
	 * Updates this animation's current image (frame), if neccesary.
	 */
	public synchronized void update(long elapsedTime) {
		if (frames.size() > 1) {
			animTime += (elapsedTime * speed);
			
			if (animTime >= totalDuration) {
				animTime = animTime % totalDuration;
				currFrameIndex = 0;
			}
			
			/*while (animTime > frames.peek().endTime) {
				currFrameIndex++;
				frames.push(frames.pop());
			}*/
			while (animTime > frames.get(currFrameIndex).endTime) {
				currFrameIndex++;
			}
		}
	}


	/**
	 * Gets this Animation's current image. Returns null if this
	 * animation has no images.
	 */
	public synchronized Bitmap getImage() {
		if (frames.size() == 0) {
			return null;
		} else {
			//return frames.peek().image;
			return frames.get(currFrameIndex).image;
		}
	}
	
	private class AnimFrame implements Serializable {
		private static final long serialVersionUID = -5360964640222901879L;
		
		Bitmap image;
        long endTime;

        public AnimFrame(Bitmap image, long endTime) {
            this.image = image;
            this.endTime = endTime;
        }
    }
}
