package com.skiron.wordcross.states;

import com.skiron.wordcross.AboutActivity;
import com.skiron.wordcross.App;
import com.skiron.wordcross.game.Sprite;
import com.skiron.wordcross.tools.FreeSettings;
import com.skiron.wordcross.tools.Images;
import com.skiron.wordcross.tools.Settings;
import com.skiron.wordcross.tools.Sounds;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.MotionEvent;

public class StateMainMenu implements State, Storable {
	
	boolean initialized = false;
	
	int width;
	int height;
	
	Sprite btnSoundOn;
	Sprite btnSoundOff;
	Sprite btnAbout;
	Sprite arcadeGear;
	Sprite arcadeText;
	Sprite freeGear;
	Sprite freeText;
	Sprite arcadeProp;
	Sprite freeProp;
	Sprite bg;
	
	float arcadeRotatePercent = 0;
	float freeRotatePercent = 0;
	float degreesPerMs = .3f;
	float highSpeed = 2.5f; // multiply speed when prop clicked
	
	RectF dstRect = new RectF();
	RectF fullScreen = new RectF();
	
	Paint p;
	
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
		arcadeGear = new Sprite(Images.arcadeGear);
		arcadeText = new Sprite(Images.arcadeText);
		freeGear = new Sprite(Images.freeGear);
		freeText = new Sprite(Images.freeText);
		
		if (width > height) {
			bg = new Sprite(Images.mainMenuBackground);
		} else {
			bg = new Sprite(Images.mainMenuVertBackground);
		}
		
		arcadeProp = new Sprite(Images.prop);
		freeProp = new Sprite(Images.prop);
		
		int propSize = Math.max(width, height) / 3;
		
		/*
		 * set sizes for menu buttons and props
		 */
		arcadeGear.dstRect.left = 0 - (propSize * 6 / 100);
		arcadeGear.dstRect.right = arcadeGear.dstRect.left + propSize;
		arcadeGear.dstRect.bottom = height + (propSize * 6 / 100);
		arcadeGear.dstRect.top = arcadeGear.dstRect.bottom - propSize;
		
		arcadeText.dstRect.left = 0 - (propSize * 6 / 100);
		arcadeText.dstRect.right = arcadeText.dstRect.left + propSize;
		arcadeText.dstRect.bottom = height + (propSize * 6 / 100);
		arcadeText.dstRect.top = arcadeText.dstRect.bottom - propSize;
		
		arcadeProp.dstRect.left = 0 - (propSize * 6 / 100);
		arcadeProp.dstRect.right = arcadeProp.dstRect.left + propSize;
		arcadeProp.dstRect.bottom = height + (propSize * 6 / 100);
		arcadeProp.dstRect.top = arcadeProp.dstRect.bottom - propSize;
		
		freeGear.dstRect.left = width - (propSize * 94 / 100);
		freeGear.dstRect.right = freeGear.dstRect.left + propSize;
		freeGear.dstRect.bottom = height + (propSize * 6 / 100);
		freeGear.dstRect.top = freeGear.dstRect.bottom - propSize;
		
		freeText.dstRect.left = width - (propSize * 94 / 100);
		freeText.dstRect.right = freeText.dstRect.left + propSize;
		freeText.dstRect.bottom = height + (propSize * 6 / 100);
		freeText.dstRect.top = freeText.dstRect.bottom - propSize;
		
		freeProp.dstRect.left = width - (propSize * 94 / 100);
		freeProp.dstRect.right = freeProp.dstRect.left + propSize;
		freeProp.dstRect.bottom = height + (propSize * 6 / 100);
		freeProp.dstRect.top = freeProp.dstRect.bottom - propSize;
		
		// this will be used exclusively for sound buttons, so setup here
		btnSoundOn = new Sprite(Images.btnSoundOn);
		btnAbout = new Sprite(Images.btnAbout);
		int btnWidth = Math.max(height, width) * 7 / 40;
		
		if (width > height) {
			btnSoundOn.dstRect.left = width - (width * 24 / 100);
			btnSoundOn.dstRect.right = btnSoundOn.dstRect.left + btnWidth;
			btnSoundOn.dstRect.top = height / 16;
			btnSoundOn.dstRect.bottom = btnSoundOn.dstRect.top + btnWidth;
			
			btnAbout.dstRect.right = (width * 22 / 100);
			btnAbout.dstRect.left = btnAbout.dstRect.right - btnWidth;
			btnAbout.dstRect.top = height / 16;
			btnAbout.dstRect.bottom = btnAbout.dstRect.top + btnWidth;
		} else {
			btnSoundOn.dstRect.right = width * 49 / 50;
			btnSoundOn.dstRect.left = btnSoundOn.dstRect.right - (btnWidth * 4 / 5);
			btnSoundOn.dstRect.top = height * 1 / 40;
			btnSoundOn.dstRect.bottom = btnSoundOn.dstRect.top + (btnWidth * 4 / 5);
			
			btnAbout.dstRect.left = width / 50;
			btnAbout.dstRect.right = btnAbout.dstRect.left + (btnWidth * 4 / 5);
			btnAbout.dstRect.top = height * 1 / 40;
			btnAbout.dstRect.bottom = btnAbout.dstRect.top + (btnWidth * 4 / 5);
		}
		
		btnSoundOff = new Sprite(Images.btnSoundOff);
		btnSoundOff.dstRect = btnSoundOn.dstRect;
		
		
		
		
		bg.dstRect.left = bg.dstRect.top = 0;
		bg.dstRect.right = width;
		bg.dstRect.bottom = height;
		
		p = new Paint();
		p.setFilterBitmap(true);
		
		initialized = true;
	}

	@Override
	public void draw(Canvas c) {
		if (!initialized) {
			init(c.getWidth(), c.getHeight());
		}
		
		c.drawBitmap(bg.getImage(), null, bg.dstRect, p);
		
		c.save();
		c.rotate(arcadeRotatePercent,
				(arcadeProp.dstRect.right + arcadeProp.dstRect.left) / 2,
				(arcadeProp.dstRect.bottom + arcadeProp.dstRect.top) / 2);
		
		c.drawBitmap(arcadeProp.getImage(), null, arcadeProp.dstRect, p);
		
		c.restore();
		
//		c.drawBitmap(arcadeProp.getImage(), null, arcadeProp.dstRect, p);
		c.drawBitmap(arcadeGear.getImage(), null, arcadeGear.dstRect, p);
		c.drawBitmap(arcadeText.getImage(), null, arcadeText.dstRect, p);
		
		c.save();
		c.rotate(freeRotatePercent,
				(freeProp.dstRect.right + freeProp.dstRect.left) / 2,
				(freeProp.dstRect.bottom + freeProp.dstRect.top) / 2);
		
		c.drawBitmap(freeProp.getImage(), null, freeProp.dstRect, p);
		
		c.restore();
		
//		c.drawBitmap(freeProp.getImage(), null, freeProp.dstRect, p);
		c.drawBitmap(freeGear.getImage(), null, freeGear.dstRect, p);
		c.drawBitmap(freeText.getImage(), null, freeText.dstRect, p);
		
		c.drawBitmap(btnAbout.getImage(), null, btnAbout.dstRect, p);
		
		if (Settings.soundOn) {
			c.drawBitmap(btnSoundOn.getImage(), null, btnSoundOff.dstRect, p);
		} else {
			c.drawBitmap(btnSoundOff.getImage(), null, btnSoundOn.dstRect, p);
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
		arcadeRotatePercent %= 360;
		
		if (freeClicked) {
			freeRotatePercent += (elapsedTime * degreesPerMs * highSpeed);
		} else {
			freeRotatePercent += (elapsedTime * degreesPerMs);
		}
		freeRotatePercent %= 360;
		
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
				
				return;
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
