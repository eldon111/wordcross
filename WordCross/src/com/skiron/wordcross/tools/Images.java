package com.skiron.wordcross.tools;

import java.io.BufferedInputStream;
import java.io.InputStream;

import com.skiron.wordcross.App;
import com.skiron.wordcross.game.Animation;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.util.Log;

public class Images {
	private static Context context;
	
	/*
	 * splash image	
	 */
	public static Bitmap splashImage;
	
	/*
	 * main menu images
	 */
	public static Bitmap mainMenuBackground;
	public static Bitmap mainMenuVertBackground;
	public static Bitmap arcadeGear;
	public static Bitmap arcadeText;
	public static Bitmap freeGear;
	public static Bitmap freeText;
	public static Bitmap prop;
	
//	public static Animation animArcadeProp;
//	public static Animation animFreeProp;
	
	public static Bitmap btnSoundOff;
	public static Bitmap btnSoundOn;
	
	/*
	 * gameplay images
	 */
	public static Bitmap[] letterImages = new Bitmap[27];
	public static Bitmap puzzleSocket;
	public static Bitmap cacheSocket;
	public static Bitmap fixed;
	public static Bitmap movableCorrect;
	public static Bitmap movableIncorrect;
	public static Bitmap movablePartial;
	public static Bitmap gameBackground;
	public static Bitmap gameBackgroundVert;
	public static Bitmap puzzleBackground;
	public static Bitmap cacheBackground;
	public static Bitmap cacheBackgroundVert;
	public static Bitmap timerHolder;
	public static Bitmap timerGear;
	public static Bitmap symmetricHolder;
	public static Bitmap statsHolder;
//	public static Animation animTimer;
	private static final String[] imgResources = {
		"a",
		"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m",
		"n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};
	
	/*
	 * win screen images
	 */
	public static Bitmap completeIcon;
	public static Bitmap completeContinue;
	public static Bitmap completeNext;
	public static Bitmap completeMenu;
	
	/*
	 * arcade menu images, probably two separate states
	 */
	public static Bitmap[] gridSizeImages = new Bitmap[4];
	public static Bitmap[] levelImages = new Bitmap[20];
	public static Bitmap chooseGrid;
	public static Bitmap chooseLevel;
	
	/*
	 * ads
	 */
	public static Bitmap adBomb13;
	public static Bitmap adMoreGames;
	public static Bitmap adMorePuzzles;
	
	private static BitmapFactory.Options options;
	
	public static boolean loaded = false;
	
	private static Paint p;
	
	public static Bitmap getAssetImage(String filename) {
		if (context == null)
			return null;
		
		Bitmap bitmap = null;
		
		try {
			AssetManager assets = context.getResources().getAssets();
			InputStream buffer = new BufferedInputStream((assets.open(filename)));
			bitmap = BitmapFactory.decodeStream(buffer, null, options);
		} catch (Exception e) {
			e.printStackTrace();
		}
	    
	    return bitmap;
	}
	
	public static void loadImages() {
		context = App.getContext();
		
		options = new BitmapFactory.Options();
		options.inPurgeable = true;
		
		p = new Paint();
		p.setFilterBitmap(true);
		
		/*
		 * load splash image	
		 */
		splashImage = getAssetImage("splashbg.jpg");
		
		/*
		 * load main menu images
		 */
		mainMenuBackground = getAssetImage("mainmenu.jpg");
		mainMenuVertBackground = getAssetImage("mainmenuvert.jpg");
		arcadeGear = getAssetImage("arcadegear.png");
		arcadeText = getAssetImage("arcadetext.png");
		freeGear = getAssetImage("freegear.png");
		freeText = getAssetImage("freetext.png");
		prop = getAssetImage("prop.png");
		
		/*
		 * prepare prop animations
		 */
//		animArcadeProp = new Animation();
//		animFreeProp = new Animation();
//		animArcadeProp.addFrame(Images.prop, 45);
//		animFreeProp.addFrame(Images.prop, 45);
//		int w = prop.getWidth();
//		int h = prop.getHeight();
//		
//		Bitmap targetBitmap;
//		
//		for (int i = 30; i < 360; i += 30) {
//			targetBitmap = Bitmap.createBitmap(w, h, Images.prop.getConfig());
//			Canvas canvas = new Canvas(targetBitmap);
//			
//			canvas.save();
//			canvas.rotate(i, w / 2 + 1, h / 2 + 1);
//			canvas.drawColor(Color.TRANSPARENT);
//			canvas.drawBitmap(Images.prop, 0, 0, p);
//			canvas.restore();
//			
//			animArcadeProp.addFrame(targetBitmap, 45);
//			animFreeProp.addFrame(targetBitmap, 45);
//		}
		
		btnSoundOff = getAssetImage("btnsoundoff.png");
		btnSoundOn = getAssetImage("btnsoundon.png");
		
		/*
		 * load gameplay images
		 */
		puzzleSocket = getAssetImage("puzzlesocket.png");
		cacheSocket = getAssetImage("cachesocket.png");
		fixed = getAssetImage("fixed.png");
		movableCorrect = getAssetImage("movablecorrect.png");
		movableIncorrect = getAssetImage("movableincorrect.png");
		movablePartial = getAssetImage("movablepartial.png");
		gameBackground = getAssetImage("gamebackground.jpg");
		//gameBackgroundVert = getAssetImage("arcadetext.png");
		puzzleBackground = getAssetImage("puzzle.png");
		cacheBackground = getAssetImage("cache.png");
		timerHolder = getAssetImage("timerholder.png");
		timerGear = getAssetImage("timergear.png");
		symmetricHolder = getAssetImage("symmetricholder.png");
		statsHolder = getAssetImage("statsholder.png");
		
//		animTimer = new Animation();
//		animTimer.addFrame(Images.timerGear, 1000);
//		int w = timerGear.getWidth();
//		int h = timerGear.getHeight();
//		
//		for (int i = 30; i < 360; i += 30) {
//			Bitmap targetBitmap = Bitmap.createBitmap(w, h, timerGear.getConfig());
//			Canvas canvas = new Canvas(targetBitmap);
//			
//			canvas.save();
//			canvas.rotate(i, w / 2 + 1, h / 2 + 1);
//			canvas.drawColor(Color.TRANSPARENT);
//			canvas.drawBitmap(timerGear, 0, 0, p);
//			canvas.restore();
//			
//			animTimer.addFrame(targetBitmap, 1000);
//		}
		
		for (int i = 0; i < letterImages.length; i++) {
			letterImages[i] = getAssetImage(imgResources[i] + ".png");
		}
		
		Matrix transform = new Matrix();
	    transform.setTranslate(gameBackground.getWidth() / 2, gameBackground.getHeight() / 2);
	    transform.preRotate(90, gameBackground.getWidth() / 2, gameBackground.getHeight() / 2);
	    gameBackgroundVert = Bitmap.createBitmap(gameBackground, 0, 0,
	    		gameBackground.getWidth(), gameBackground.getHeight(), transform, true);
	    
	    transform = new Matrix();
	    transform.setTranslate(cacheBackground.getWidth() / 2, cacheBackground.getHeight() / 2);
	    transform.preRotate(90, cacheBackground.getWidth() / 2, cacheBackground.getHeight() / 2);
	    cacheBackgroundVert = Bitmap.createBitmap(cacheBackground, 0, 0,
	    		cacheBackground.getWidth(), cacheBackground.getHeight(), transform, true);
		
		/*
		 * load win screen images
		 */
		completeIcon = getAssetImage("winstuff.png");
		completeContinue = getAssetImage("wincontinue.png");
		completeNext = getAssetImage("winnext.png");
		completeMenu = getAssetImage("winmenu.png");
		
		/*
		 * load arcade menu images
		 */
		for (int i = 0; i < 4; i++) {
			gridSizeImages[i] = getAssetImage("grid" + (i + 3) + ".png");
		}
		for (int i = 0; i < 20; i++) {
			levelImages[i] = getAssetImage("level" + (i + 1) + ".png");
		}
		chooseGrid = getAssetImage("choosegrid.png");
		chooseLevel = getAssetImage("chooselevel.png");
		
		/*
		 * load ads
		 */
		adBomb13 = getAssetImage("ad_bomb_13.png");
		adMoreGames = getAssetImage("ad_more_games.png");
		adMorePuzzles = getAssetImage("ad_more_puzzles.png");
		
		loaded = true;
		
		Log.d("testcanvas","images loaded");
	}
	
	public static void cleanup() {
		mainMenuBackground = null;
		arcadeGear = null;
		arcadeText = null;
		freeGear = null;
		freeText = null;
		prop = null;
		
		loaded = false;
		
		Log.d("testcanvas","images cleaned");
	}
}
