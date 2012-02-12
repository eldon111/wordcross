package com.skiron.wordcross;

import com.skiron.wordcross.game.Game;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class WordCrossView extends SurfaceView implements Runnable, SurfaceHolder.Callback {
	
	SurfaceHolder holder;
	
	Thread t;
	
	Game g;
	
	boolean running = false;
	
	public WordCrossView(Context context) {
		super(context);
		
		if (g == null)
			g = new Game(0, 0, context);
		
		holder = getHolder();
		holder.addCallback(this);
	}

	public WordCrossView(Context context, AttributeSet attrs) {
		super(context, attrs);
		
		if (g == null)
			g = new Game(0, 0, context);
		
		holder = getHolder();
		holder.addCallback(this);
	}
	
	public void onBackPressed() {
		g.onBackPressed();
	}

	public void loop() {
		Canvas c = null;
		
		long lastTime = SystemClock.elapsedRealtime();
		long elapsedTime = 0;
		
    	while (running) {
    		try {
	            c = holder.lockCanvas();
	            
	            synchronized (holder) {
	            	if (g.done) {
	            		running = false;
	            	}
	            	
	            	elapsedTime = SystemClock.elapsedRealtime() - lastTime;
	            	g.update(elapsedTime);
	            	lastTime += elapsedTime;
	            	
	            	g.draw(c);
	            }
	        } catch (Exception e) {
	        	e.printStackTrace();
	        } finally {
	            if (c != null) { 
	                holder.unlockCanvasAndPost(c); 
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

		t = new Thread(this);
		t.start();
	}

	@Override
	public void surfaceCreated(SurfaceHolder holder) {
		Log.d("testcanvas","surface created");
	}

	@Override
	public void surfaceDestroyed(SurfaceHolder holder) {
		Log.d("testcanvas","surface destroyed");
		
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
