package com.emathias.wordcross.states;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.os.Bundle;
import android.view.MotionEvent;

import com.emathias.wordcross.activity.AboutActivity;
import com.emathias.wordcross.App;
import com.emathias.wordcross.data.FreeSettings;
import com.emathias.wordcross.game.Sprite;
import com.emathias.wordcross.data.Images;
import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.data.Prefs;
import com.emathias.wordcross.data.Sounds;

public class StateMainMenu extends State implements Storable {
	
	boolean initialized = false;
	
	int width;
	int height;
	
	Sprite btnSoundOn;
	Sprite btnSoundOff;
	Sprite btnAbout;
	Sprite arcadeGear;
	Sprite freeGear;
	Sprite arcadeProp;
	Sprite freeProp;
	Sprite bg;
	
	float arcadeRotatePercent = 0;
	float freeRotatePercent = 0;
	float degreesPerMs = .2f;
	float highSpeed = 3.5f; // multiply speed when prop clicked
	
    Matrix matrix = new Matrix();
	
	private boolean arcadeClicked = false;
	private boolean freeClicked = false;
    private boolean soundOn = true;

    public StateMainMenu(StateChangeListener listener) {
        super(listener);
    }

    private void init(int width, int height) {
		this.width = width;
		this.height = height;
		
        String bgFilename = width > height ? "mainmenu.jpg" : "mainmenuvert.jpg";
        bg = new Sprite(Images.getAssetImage(bgFilename, width, height), 0, 0);
		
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
        arcadeProp = new Sprite(propImage, arcadeLeft, top);

        freeGear = new Sprite(Images.getAssetImage("freegear.png", propSize, propSize),
                freeLeft, top);
        freeProp = new Sprite(propImage, freeLeft, top);

		// this will be used exclusively for sound buttons, so setup here
		btnSoundOn = new Sprite(Images.btnSoundOn);
		btnAbout = new Sprite(Images.btnAbout);

        int btnSize = Math.max(height, width) * 7 / 40;
		if (width > height) {
            btnSoundOn = new Sprite(Images.getAssetImage("btnsoundon.png", btnSize, btnSize),
                    width - (width * 24 / 100), height / 16);
            btnAbout = new Sprite(Images.getAssetImage("btnsoundoff.png", btnSize, btnSize),
                    (width * 22 / 100) - btnSize, height / 16);
		} else {
            btnSize = Math.max(height, width) * 7 / 50;
            btnSoundOn = new Sprite(Images.getAssetImage("btnsoundon.png", btnSize, btnSize),
                    (width * 49 / 50) - btnSize, height / 40);
            btnAbout = new Sprite(Images.getAssetImage("btnabout.png", btnSize, btnSize),
                    width / 50, height / 40);
		}
		
        btnSoundOff = new Sprite(Images.getAssetImage("btnsoundoff.png", btnSize, btnSize),
                btnSoundOn.destRect.left, btnSoundOn.destRect.top);

		initialized = true;
	}

	@Override
	public void draw(Canvas c) {
		if (!initialized) {
			init(c.getWidth(), c.getHeight());
		}
		
        bg.draw(c);

        matrix.reset();
        arcadeProp.rotateAtCenter(matrix, arcadeRotatePercent);
        arcadeProp.draw(c, matrix, null);
        arcadeGear.draw(c);

        matrix.reset();
        freeProp.rotateAtCenter(matrix, freeRotatePercent);
        freeProp.draw(c, matrix, null);
        freeGear.draw(c);

        btnAbout.draw(c);
		
		if (soundOn) {
            btnSoundOn.draw(c);
		} else {
            btnSoundOff.draw(c);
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
                Prefs.putBoolean(Keys.SOUND_ON, !soundOn);

				if (soundOn) {
					Sounds.startThemeMusic();
				} else {
					Sounds.stopLoopingMusic();
				}
			}
			
			if (arcadeProp.contains(event.getX(), event.getY())) {
				arcadeClicked = true;
				arcadeProp.setAnimationSpeed(.8f);
				
				if (soundOn) {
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
                            requestStateChange("StateGridsizeMenu", null);
							sleep(1000);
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
				
				if (soundOn) {
					Sounds.playStartButton();
				}
				
//				Data.puzzleSize = FreeSettings.getRandomPuzzleSize();
//				Data.removePercent = FreeSettings.getRandomRemovePercent();
//				Data.symmetric = FreeSettings.getRandomSymmetric();
                final Bundle args = new Bundle();
                int puzzleSize = FreeSettings.getRandomPuzzleSize();
                args.putInt(Keys.CURRENT_PUZZLE_SIZE, puzzleSize);
                args.putInt(Keys.CURRENT_PUZZLE_REMOVE_COUNT, puzzleSize * puzzleSize *
                        FreeSettings.getRandomRemovePercent() / 100);
                args.putBoolean(Keys.CURRENT_PUZZLE_SYMMETRIC, FreeSettings.getRandomSymmetric());

				/*
				 * separate thread to keep prop turning until after
				 * state change so user doesn't see it stop
				 */
				Thread t = new Thread() {
					public void run() {
						try {
							sleep(1000);
                            requestStateChange("StatePlayingFree", args);
							sleep(1000);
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
	public void start(Bundle args) {
		initialized = false;
		arcadeClicked = false;
		freeClicked = false;
        soundOn = Prefs.getBoolean(Keys.SOUND_ON);
		
		if (!Sounds.isMusicPlaying() && soundOn) {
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
