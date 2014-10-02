package com.emathias.wordcross;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

import com.emathias.wordcross.game.Game;

public class GLWordCrossView extends GLSurfaceView {
//    final SurfaceHolder holder;

//    private Thread t;

    Game g;

//    private Bitmap buffer;

//    boolean running = false;

    public GLWordCrossView(Context context) {
        super(context);

        if (g == null) {
            g = new Game(0, 0, context);
        }

//        holder = getHolder();
//        holder.addCallback(this);

        setRenderer(new WordCrossRenderer());
        getHolder().setFormat(PixelFormat.TRANSLUCENT);
    }



//    public void onBackPressed() {
//        g.onBackPressed();
//    }

//    public void loop() {
//        Canvas c = new Canvas(buffer);
//
//        long lastTime = SystemClock.elapsedRealtime();
//        long elapsedTime;
//
//        while (running) {
//            try {
////                Debug.startMethodTracing("wordcross");
//                c = holder.lockCanvas();
//                synchronized (holder) {
//                    if (g.done) {
//                        running = false;
//                    }
//
//                    elapsedTime = SystemClock.elapsedRealtime() - lastTime;
//                    lastTime += elapsedTime;
////                    Log.d("wordcross", "elapsed time: " + elapsedTime);
//
//                    g.update(elapsedTime);
//                    g.draw(c);
//                }
////                Debug.stopMethodTracing();
//            } catch (Exception e) {
//                e.printStackTrace();
//            } finally {
//                if (c != null) {
//                    holder.unlockCanvasAndPost(c);
//                }
//            }
//        }
//    }

//    @Override
//    public void run() {
//        running = true;
//        loop();
//    }
//
//    @Override
//    public boolean onTouchEvent(MotionEvent event) {
//        Log.v("testcanvas", "surface touched");
//
//        g.onTouch(event);
//
//        return true;
//    }
//
//    @Override
//    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
//        Log.d("testcanvas","surface changed");
//
//        buffer = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
//
//        t = new Thread(this);
//        t.start();
//    }
//
//    @Override
//    public void surfaceCreated(SurfaceHolder holder) {
//        Log.d("testcanvas","surface created");
//    }
//
//    @Override
//    public void surfaceDestroyed(SurfaceHolder holder) {
//        Log.d("testcanvas","surface destroyed");
//
//        running = false;
//
//        boolean retry = true;
//
//        while(retry) {
//            try {
//                t.join();
//                retry = false;
//            } catch(InterruptedException e) {
//                e.printStackTrace();
//            }
//        }
//    }
}
