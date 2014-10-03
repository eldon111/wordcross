package com.emathias.wordcross.tools;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

import com.emathias.wordcross.App;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.util.Log;

public class Images {
	private static Context context;
	
	public static Bitmap blank;
	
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
	public static Bitmap btnAbout;
	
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
	 * medals
	 */
	public static Bitmap medalBronze;
	public static Bitmap medalSilver;
	public static Bitmap medalGold;
	
	/*
	 * arcade menu images, probably two separate states
	 */
	public static Bitmap[] gridSizeImages = new Bitmap[4];
	public static Bitmap[] levelImages = new Bitmap[15];
	public static Bitmap chooseGrid;
	public static Bitmap chooseLevel;
	public static Bitmap lock;

    public static final String[] IMAGES_GRID_SIZE = new String[4];
    public static final String[] IMAGES_LEVELS = new String[20];

    static {
        for (int i = 0; i < IMAGES_GRID_SIZE.length; i++) {
            IMAGES_GRID_SIZE[i] = "grid" + (i + 3) + ".png";
        }
        for (int i = 0; i < IMAGES_LEVELS.length; i++) {
            IMAGES_LEVELS[i] = "level" + (i + 1) + ".png";
        }
    }
	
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

    public static Bitmap getAssetImage(String filename, int maxDimension) {
        String path = "file:///android_asset/" + filename;
        try {
            return Picasso.with(App.getContext()).load(path).resize(maxDimension, maxDimension).centerInside().get();
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("wordcross", "error loading image: " + path);
            return blank;
//            return null;
        }
    }

    public static Bitmap getAssetImage(String filename, int width, int height) {
        String path = "file:///android_asset/" + filename;
        try {
            return Picasso.with(App.getContext()).load(path).resize(width, height).get();
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("wordcross", "error loading image: " + path);
            return blank;
//            return null;
        }
    }

    public static Bitmap getLetterImage(int letter, int width, int height) {
        return getAssetImage(imgResources[letter] + ".png", width, height);
    }
	
	public static void loadImages() {
		context = App.getContext();
		
		options = new BitmapFactory.Options();
		options.inPurgeable = true;
		
		p = new Paint();
		p.setFilterBitmap(true);
		
		blank = getAssetImage("blank.png");
		
		/*
		 * load splash image	
		 */
		splashImage = getAssetImage("splashbg.jpg");
		
		/*
		 * load main menu images
		 */
//        try {
//            mainMenuBackground = Picasso.with(App.getContext()).load("file:///android_asset/mainmenu.jpg").resize(1920, 1080).get();
//        } catch (IOException e) {
//            e.printStackTrace();
            mainMenuBackground = getAssetImage("mainmenu.jpg");
//        }
        Picasso.with(App.getContext()).load("file:///android_asset/mainmenuvert.jpg").resize(1080, 1920).into(new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                mainMenuVertBackground = bitmap;
            }

            @Override
            public void onBitmapFailed(Drawable errorDrawable) {

            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {

            }
        });
//        try {
//            mainMenuVertBackground = Picasso.with(App.getContext()).load("file:///android_asset/mainmenuvert.jpg").resize(1080, 1920).get();
//        } catch (IOException e) {
//            e.printStackTrace();
//            mainMenuVertBackground = getAssetImage("mainmenuvert.jpg");
//        }
		arcadeGear = getAssetImage("arcadegear.png");
		arcadeText = getAssetImage("arcadetext.png");
		freeGear = getAssetImage("freegear.png");
		freeText = getAssetImage("freetext.png");
		prop = getAssetImage("prop.png");
		
		btnSoundOff = getAssetImage("btnsoundoff.png");
		btnSoundOn = getAssetImage("btnsoundon.png");
		btnAbout = getAssetImage("btnabout.png");
		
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
		 * load medal images
		 */
		medalBronze = getAssetImage("medalbronze.png");
		medalSilver = getAssetImage("medalsilver.png");
		medalGold = getAssetImage("medalgold.png");
		
		/*
		 * load arcade menu images
		 */
		for (int i = 0; i < 4; i++) {
			gridSizeImages[i] = getAssetImage("grid" + (i + 3) + ".png");
		}
		for (int i = 0; i < levelImages.length; i++) {
			levelImages[i] = getAssetImage("level" + (i + 1) + ".png");
		}
		chooseGrid = getAssetImage("choosegrid.png");
		chooseLevel = getAssetImage("chooselevel.png");
		lock = getAssetImage("lock.png");
		
		/*
		 * load ads
		 */
//		adBomb13 = getAssetImage("ad_bomb_13.png");
//		adMoreGames = getAssetImage("ad_more_games.png");
//		adMorePuzzles = getAssetImage("ad_more_puzzles.png");
		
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

    class ImageTarget implements Target {

        public Bitmap targetBitmap;

        public ImageTarget(Bitmap targetBitmap) {
            this.targetBitmap = targetBitmap;
        }

        @Override
        public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
            targetBitmap = bitmap;
        }

        @Override
        public void onBitmapFailed(Drawable errorDrawable) {

        }

        @Override
        public void onPrepareLoad(Drawable placeHolderDrawable) {

        }
    }
}
