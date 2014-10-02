package com.emathias.wordcross.states;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;

import com.emathias.wordcross.AboutActivity;
import com.emathias.wordcross.App;
import com.emathias.wordcross.game.Sprite;
import com.emathias.wordcross.tools.FreeSettings;
import com.emathias.wordcross.tools.Images;
import com.emathias.wordcross.tools.Settings;
import com.emathias.wordcross.tools.Sounds;

public class StateMainMenu implements State, Storable {
	
	boolean initialized = false;
	
	int width;
	int height;
	
	Sprite btnSoundOn;
	Sprite btnSoundOff;
	Sprite btnAbout;
	Sprite arcadeGear;
//	Sprite arcadeText;
	Sprite freeGear;
//	Sprite freeText;
	Sprite arcadeProp;
	Sprite freeProp;
	Sprite bg;
	
	float arcadeRotatePercent = 0;
	float freeRotatePercent = 0;
	float degreesPerMs = .2f;
	float highSpeed = 3.5f; // multiply speed when prop clicked
	
	RectF dstRect = new RectF();
	RectF fullScreen = new RectF();
	
	Paint p;

    Matrix matrix = new Matrix();
	
	private boolean arcadeClicked = false;
	private boolean freeClicked = false;
	private boolean done = false;
	private String newState = "";
	
	private void init(int width, int height) {		
		this.width = width;
		this.height = height;
		
		/*
		 * create sprites
		 */
//		arcadeGear = new Sprite(Images.arcadeGear);
//		arcadeText = new Sprite(Images.arcadeText);
//		freeGear = new Sprite(Images.freeGear);
//		freeText = new Sprite(Images.freeText);

        String bgFilename = width > height ? "mainmenu.jpg" : "mainmenuvert.jpg";
        bg = new Sprite(Images.getAssetImage(bgFilename, width, height), 0, 0);
		
//		if (width > height) {
////			bg = new Sprite(Images.mainMenuBackground);
//            bg = new Sprite(Images.getAssetImage("mainmenu.jpg", 1920, 1080));
//		} else {
////			bg = new Sprite(Images.mainMenuVertBackground);
//            bg = new Sprite(Images.getAssetImage("mainmenuvert.jpg", 1080, 1920));
//		}
		
//		arcadeProp = new Sprite(Images.prop);
//		freeProp = new Sprite(Images.prop);
		
		int propSize = Math.max(width, height) / 4;
		
		/*
		 * set sizes for menu buttons and props
		 */
        Bitmap propImage = Images.getAssetImage("prop.png", propSize, propSize);

        float arcadeLeft = 0 - (propSize * 6 / 100);
        float freeLeft = width - (propSize * 94 / 100);
        float top = height + (propSize * 6 / 100) - propSize;

        arcadeGear = new Sprite(Images.getAssetImage("arcadegear.png", propSize, propSize),
                arcadeLeft, top);
//		arcadeGear.destRect.left = 0 - (propSize * 6 / 100);
//		arcadeGear.destRect.right = arcadeGear.destRect.left + propSize;
//		arcadeGear.destRect.bottom = height + (propSize * 6 / 100);
//		arcadeGear.destRect.top = arcadeGear.destRect.bottom - propSize;

//        arcadeText = new Sprite(Images.getAssetImage("arcadetext.png", propSize, propSize),
//                arcadeLeft, top);
//		arcadeText.destRect.left = 0 - (propSize * 6 / 100);
//		arcadeText.destRect.right = arcadeText.destRect.left + propSize;
//		arcadeText.destRect.bottom = height + (propSize * 6 / 100);
//		arcadeText.destRect.top = arcadeText.destRect.bottom - propSize;

        arcadeProp = new Sprite(propImage, arcadeLeft, top);
//		arcadeProp.destRect.left = 0 - (propSize * 6 / 100);
//      arcadeProp.destRect.right = arcadeProp.destRect.left + propSize;
//		arcadeProp.destRect.bottom = height + (propSize * 6 / 100);
//		arcadeProp.destRect.top = arcadeProp.destRect.bottom - propSize;

        freeGear = new Sprite(Images.getAssetImage("freegear.png", propSize, propSize),
                freeLeft, top);
//		freeGear.destRect.left = width - (propSize * 94 / 100);
//		freeGear.destRect.right = freeGear.destRect.left + propSize;
//		freeGear.destRect.bottom = height + (propSize * 6 / 100);
//		freeGear.destRect.top = freeGear.destRect.bottom - propSize;

//        freeText = new Sprite(Images.getAssetImage("freetext.png", propSize, propSize),
//                freeLeft, top);
//		freeText.destRect.left = width - (propSize * 94 / 100);
//		freeText.destRect.right = freeText.destRect.left + propSize;
//		freeText.destRect.bottom = height + (propSize * 6 / 100);
//		freeText.destRect.top = freeText.destRect.bottom - propSize;

        freeProp = new Sprite(propImage, freeLeft, top);
//		freeProp.destRect.left = width - (propSize * 94 / 100);
//		freeProp.destRect.right = freeProp.destRect.left + propSize;
//		freeProp.destRect.bottom = height + (propSize * 6 / 100);
//		freeProp.destRect.top = freeProp.destRect.bottom - propSize;
		
		// this will be used exclusively for sound buttons, so setup here
		btnSoundOn = new Sprite(Images.btnSoundOn);
		btnAbout = new Sprite(Images.btnAbout);

        int btnSize = Math.max(height, width) * 7 / 40;
		if (width > height) {
            btnSoundOn = new Sprite(Images.getAssetImage("btnsoundon.png", btnSize, btnSize),
                    width - (width * 24 / 100), height / 16);
            btnAbout = new Sprite(Images.getAssetImage("btnsoundoff.png", btnSize, btnSize),
                    (width * 22 / 100) - btnSize, height / 16);

//			btnSoundOn.destRect.left = width - (width * 24 / 100);
//			btnSoundOn.destRect.right = btnSoundOn.destRect.left + btnSize;
//			btnSoundOn.destRect.top = height / 16;
//			btnSoundOn.destRect.bottom = btnSoundOn.destRect.top + btnSize;
//
//			btnAbout.destRect.right = (width * 22 / 100);
//			btnAbout.destRect.left = btnAbout.destRect.right - btnSize;
//			btnAbout.destRect.top = height / 16;
//			btnAbout.destRect.bottom = btnAbout.destRect.top + btnSize;
		} else {
            btnSize = Math.max(height, width) * 7 / 50;
            btnSoundOn = new Sprite(Images.getAssetImage("btnsoundon.png", btnSize, btnSize),
                    (width * 49 / 50) - btnSize, height / 40);
            btnAbout = new Sprite(Images.getAssetImage("btnabout.png", btnSize, btnSize),
                    width / 50, height / 40);

//			btnSoundOn.destRect.right = width * 49 / 50;
//			btnSoundOn.destRect.left = btnSoundOn.destRect.right - (btnSize * 4 / 5);
//			btnSoundOn.destRect.top = height / 40;
//			btnSoundOn.destRect.bottom = btnSoundOn.destRect.top + (btnSize * 4 / 5);
//
//			btnAbout.destRect.left = width / 50;
//			btnAbout.destRect.right = btnAbout.destRect.left + (btnSize * 4 / 5);
//			btnAbout.destRect.top = height / 40;
//			btnAbout.destRect.bottom = btnAbout.destRect.top + (btnSize * 4 / 5);
		}
		
//		btnSoundOff = new Sprite(Images.btnSoundOff);
        btnSoundOff = new Sprite(Images.getAssetImage("btnsoundoff.png", btnSize, btnSize),
                btnSoundOn.destRect.left, btnSoundOn.destRect.top);
//		btnSoundOff.destRect = btnSoundOn.destRect;

//		bg.destRect.left = bg.destRect.top = 0;
//		bg.destRect.right = width;
//		bg.destRect.bottom = height;
		
		p = new Paint();
		p.setFilterBitmap(true);
        p = null;
		
		initialized = true;
	}

	@Override
	public void draw(Canvas c) {
		if (!initialized) {
			init(c.getWidth(), c.getHeight());
		}
		
//		c.drawBitmap(bg.getImage(), 0, 0, p);
        bg.draw(c, p);

//        long t = SystemClock.currentThreadTimeMillis();
//		c.save();
//		c.rotate(arcadeRotatePercent, arcadeProp.destRect.centerX(), arcadeProp.destRect.centerY());
//        arcadeProp.draw(c, p);
//		c.restore();
        matrix.reset();
        arcadeProp.rotateAtCenter(matrix, arcadeRotatePercent);
//        matrix.postRotate(arcadeRotatePercent);
        arcadeProp.draw(c, matrix, p);
//        Log.d("wordcross", "elapsed time: " + (SystemClock.currentThreadTimeMillis() - t));

//		c.drawBitmap(arcadeProp.getImage(), null, arcadeProp.destRect, p);
//		c.drawBitmap(arcadeGear.getImage(), null, arcadeGear.destRect, p);
//		c.drawBitmap(arcadeText.getImage(), null, arcadeText.destRect, p);
//		c.drawBitmap(arcadeGear.getImage(), arcadeGear.destRect.left, arcadeGear.destRect.top, p);
//		c.drawBitmap(arcadeText.getImage(), arcadeText.destRect.left, arcadeText.destRect.top, p);
        arcadeGear.draw(c, p);
//        arcadeText.draw(c, p);

//		c.save();
//		c.rotate(freeRotatePercent, freeProp.destRect.centerX(), freeProp.destRect.centerY());
//        freeProp.draw(c, p);
//		c.restore();
        matrix.reset();
        freeProp.rotateAtCenter(matrix, freeRotatePercent);
        freeProp.draw(c, matrix, p);

//		c.drawBitmap(freeProp.getImage(), null, freeProp.destRect, p);
//		c.drawBitmap(freeGear.getImage(), null, freeGear.destRect, p);
//		c.drawBitmap(freeText.getImage(), null, freeText.destRect, p);
//		c.drawBitmap(freeGear.getImage(), freeGear.destRect.left, freeGear.destRect.top, p);
//		c.drawBitmap(freeText.getImage(), freeText.destRect.left, freeText.destRect.top, p);
        freeGear.draw(c, p);
//        freeText.draw(c, p);

//		c.drawBitmap(btnAbout.getImage(), null, btnAbout.destRect, p);
        btnAbout.draw(c, p);
		
		if (Settings.soundOn) {
//			c.drawBitmap(btnSoundOn.getImage(), null, btnSoundOff.destRect, p);
            btnSoundOn.draw(c, p);
		} else {
//			c.drawBitmap(btnSoundOff.getImage(), null, btnSoundOn.destRect, p);
            btnSoundOff.draw(c, p);
		}
	}

	@Override
	public void update(long elapsedTime) {
		if (!initialized) {
			return;
		}
		
		if (arcadeClicked) {
			arcadeRotatePercent += (elapsedTime * degreesPerMs * highSpeed);
		} else {
			arcadeRotatePercent += (elapsedTime * degreesPerMs);
		}
		arcadeRotatePercent %= 360f;
		
		if (freeClicked) {
			freeRotatePercent += (elapsedTime * degreesPerMs * highSpeed);
		} else {
			freeRotatePercent += (elapsedTime * degreesPerMs);
		}
		freeRotatePercent %= 360f;
		
		/*
		 * update all sprites
		 */
//		arcadeGear.update(elapsedTime);
//		arcadeText.update(elapsedTime);
//		freeGear.update(elapsedTime);
//		freeText.update(elapsedTime);
//		arcadeProp.update(elapsedTime);
//		freeProp.update(elapsedTime);
	}

	@Override
	public void onTouch(MotionEvent event) {
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			// only allow one button to be clicked
			if (arcadeClicked || freeClicked)
				return;
			
			if (btnAbout.contains(event.getX(), event.getY())) {
				Intent aboutIntent = new Intent(App.getContext(), AboutActivity.class);
				aboutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				App.getContext().startActivity(aboutIntent);
			}
			
			if (btnSoundOn.contains(event.getX(), event.getY())) {
				Settings.soundOn = !Settings.soundOn;
				
				if (Settings.soundOn) {
					Sounds.startThemeMusic();
				} else {
					Sounds.stopLoopingMusic();
				}
			}
			
			if (arcadeProp.contains(event.getX(), event.getY())) {
				arcadeClicked = true;
				//arcadeProp.animate = !arcadeProp.animate;
				arcadeProp.setAnimationSpeed(.8f);
				
				if (Settings.soundOn) {
					Sounds.playStartButton();
				}
				
				/*
				 * separate thread to keep prop turning until after
				 * state change so user doesn't see it stop
				 */
				Thread t = new Thread() {
					public void run() {
						try {
							sleep(1000);
							newState = "StateGridsizeMenu";
							done = true;
							sleep(1000);
							//arcadeProp.animate = false;
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
					}
				};
				t.start();
				
				return;
			}
			
			if (freeProp.contains(event.getX(), event.getY())) {
				freeClicked = true;
				//freeProp.animate = !freeProp.animate;
				freeProp.setAnimationSpeed(.8f);
				
				if (Settings.soundOn) {
					Sounds.playStartButton();
				}
				
				Settings.puzzleSize = FreeSettings.getPuzzleSize();
				Settings.removePercent = FreeSettings.getRemovePercent();
				Settings.symmetric = FreeSettings.getSymmetric();
				
				/*
				 * separate thread to keep prop turning until after
				 * state change so user doesn't see it stop
				 */
				Thread t = new Thread() {
					public void run() {
						try {
							sleep(1000);
							newState = "StateFree";
							done = true;
							sleep(1000);
							//freeProp.animate = false;
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
					}
				};
				t.start();
			}
		}
	}

	@Override
	public String checkForStateChange() {
		return (done ? newState : null);
	}

	@Override
	public void start() {
		done = false;
		initialized = false;
		arcadeClicked = false;
		freeClicked = false;
		
		if (!Sounds.isMusicPlaying() && Settings.soundOn) {
			Sounds.startThemeMusic();
		}
	}

	@Override
	public void stop() {
	}

	@Override
	public String getName() {
		return "StateMainMenu";
	}

	@Override
	public void store(Bundle sis) {
		// do nothing
	}

	@Override
	public void restore(Bundle sis) {
		// do nothing
	}
}
