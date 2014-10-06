package com.emathias.wordcross.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Debug;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.emathias.wordcross.game.Game;

public class WordCrossView extends SurfaceView implements Runnable, SurfaceHolder.Callback {
	
	final SurfaceHolder holder;
	
	private Thread t;
	
	public Game g;

    private Bitmap buffer;
    private int canvasOffsetX;
    private int canvasOffsetY;
    private static final float TARGET_RATIO = 16f / 9f;

	boolean running = false;
	
	public WordCrossView(Context context) {
		super(context);

		if (g == null) {
            g = new Game();
        }
		
		holder = getHolder();
		holder.addCallback(this);
	}

	public void onBackPressed() {
		g.onBackPressed();
	}

	public void loop() {
		Canvas c = new Canvas(buffer);
		Canvas screen = null;

		long lastTime = System.currentTimeMillis(); //SystemClock.elapsedRealtime();
		long elapsedTime;

    	while (running) {
    		try {
                if (g.done) {
                    running = false;
                }

                elapsedTime = System.currentTimeMillis() - lastTime; //SystemClock.elapsedRealtime() - lastTime;
                lastTime += elapsedTime;
//                Log.d("wordcross", "elapsed time: " + elapsedTime);

                g.update(elapsedTime);
                g.draw(c);

                screen = holder.lockCanvas();
                synchronized (holder) {
                    if (screen != null) {
                        screen.drawBitmap(buffer, canvasOffsetX, canvasOffsetY, null);
                    }
                }
	        } catch (InterruptedException e) {
	        	e.printStackTrace();
	        } finally {
	            if (screen != null) {
	                holder.unlockCanvasAndPost(screen);
                    screen = null;
	            } 
	        }
    	}
    }
	
	@Override
	public void run() {
		running = true;
		loop();
	}
	
	@Override
	public boolean onTouchEvent(MotionEvent event) {
		Log.v("testcanvas","surface touched");	
		
		g.onTouch(event);
		
		return true;
	}

	@Override
	public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
		Log.d("testcanvas","surface changed");

        int larger = Math.max(width, height);
        int smaller = Math.min(width, height);

        float actualRatio = (float) larger / (float) smaller;

        if (actualRatio > TARGET_RATIO) { // longer
            larger = (int) (smaller * TARGET_RATIO);
        } else if (actualRatio < TARGET_RATIO) { // shorter
            smaller = (int) (larger / TARGET_RATIO);
        }

        if (width > height) {
            canvasOffsetX = (width - larger) / 2;
            canvasOffsetY = (height - smaller) / 2;
            buffer = Bitmap.createBitmap(larger, smaller, Bitmap.Config.ARGB_8888);
        } else {
            canvasOffsetX = (width - smaller) / 2;
            canvasOffsetY = (height - larger) / 2;
            buffer = Bitmap.createBitmap(smaller, larger, Bitmap.Config.ARGB_8888);
        }

		t = new Thread(this);
		t.start();
	}

	@Override
	public void surfaceCreated(SurfaceHolder holder) {
		Log.d("testcanvas", "surface created");
	}

	@Override
	public void surfaceDestroyed(SurfaceHolder holder) {
		Log.d("testcanvas", "surface destroyed");
		
		running = false;
		
		boolean retry = true;
		
		while(retry) {
			try {
				t.join();
				retry = false;
			} catch(InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
}
