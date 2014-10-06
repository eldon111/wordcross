package com.emathias.wordcross.states;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.BlurMaskFilter.Blur;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

import com.emathias.wordcross.game.Letter;
import com.emathias.wordcross.game.Socket;
import com.emathias.wordcross.game.Sprite;
import com.emathias.wordcross.tools.ArcadeLevels;
import com.emathias.wordcross.tools.Data;
import com.emathias.wordcross.tools.FreeSettings;
import com.emathias.wordcross.tools.Images;
import com.emathias.wordcross.tools.Keys;
import com.emathias.wordcross.tools.Prefs;
import com.emathias.wordcross.tools.PuzzleLoader;
import com.emathias.wordcross.tools.Sounds;
import com.emathias.wordcross.tools.Stats;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.Queue;

public class StatePlaying implements State, Serializable, Storable {
	private static final long serialVersionUID = -642666962407791884L;
	
	private boolean initialized = false;
	
	private int removePercent;
	
	public int state;
	public static final int STATE_NEW = 0; // just created
	public static final int STATE_PLAYING = 1; // now ready to run
	public static final int STATE_MOVING = 2;
	public static final int STATE_COMPLETE = 3;
	public static final int STATE_FINISHING = 4;
	
	transient Paint blackPaint;
	transient Paint whitePaint;
//	transient Paint letterPaint;
	transient Paint finishPaint;
	transient Paint maskPaint;
	transient Paint blackMaskPaint;
	transient Paint flashMask;
	transient Matrix matrix;
	
	public Socket[][] puzzle;
	public Socket[][] cache;
	public Letter[] letters;
	
	// these are for moving cells from one place to another
	private Socket source;
	private Socket target;
	private float dragOffsetX;
	private float dragOffsetY;
	private boolean dragged = false;
	
	// these are for detecting amount of movement on screen touch
	int startX = -1;
	int startY = -1;
	
	/*
	 * variables for puzzle size and position
	 */
	private int offsetX = 0;
	private int offsetY = 0;
	
	private int width; // width of screen
	private int height; // height of screen
	private int minDimension; // the smaller of width and height
	private int puzzleContWidth;
	private int puzzleContHeight;
	private int cacheContX;
	private int cacheContY;
	private int cacheContainerWidth;
	private int cacheContainerHeight;
	private int puzzleSize; // number of cells in each row/col
//	private int puzzleX; // xpos of puzzle grid
//	private int puzzleY; // ypos of puzzle grid
	private int cacheX;
	private int cacheY;
	private int cacheWidth; // the width of the cache in sockets
	private int cellSize; // dimension of each letter
	private int cacheSize; // total number of letters starting in cache
	
	/*
	 * vars for timer positioning
	 */
	private int timerX;
	private int timerY;
	private int timerTextX;
	private int timerTextY;
	private int timerWidth;
	private int timerHeight;
	private float timerRotatePercent = 0;
	private float timerDegreesPerSecond = 20f;
	
	/*
	 * position for symmetric indicator
	 */
	private int symmetricX;
	private int symmetricY;
	private int symmetricTextX;
	private int symmetricTextY;
	private int symmetricWidth;
	private int symmetricHeight;
	
	// the percentage is based on the bitmap, so we need a hard coded number
	private static final float puzzlePaddingPercentage = .12f;
	private int puzzlePadding;
	private int cacheMinDimension;
	
	// vars for complete icon position
	private int completeX;
	private int completeY;
	private int completeWidth;
	
	private int seconds;
	private int minutes;
	private long currentTime = 0;
	private int timerTextSize;
	
	private Sprite bg;
	private Sprite puzzleBg;
	private Sprite cacheBg;
	
	private Sprite timerGear;
	private Sprite timerHolder;
	private Sprite symmetricHolder;
	
	private Sprite completeIcon;
	private Sprite completeContinue;
	private Sprite completeNext;
	private Sprite completeMenu;
	private Sprite statsHolder;
	private Sprite medalBronze;
	private Sprite medalSilver;
	private Sprite medalGold;

    private Sprite letterFixed;
    private Sprite letterCorrect;
    private Sprite letterIncorrect;
    private Sprite letterPartial;

    private Bitmap puzzleSocket;
    private Bitmap cacheSocket;

    private Matrix timerMatrix = new Matrix();

	// count puzzles for ad screen
	private int puzzleCount;
	private boolean adDisplayed = false;

	private String name = "StatePlaying";
	
	private boolean skipLetterUpdate = false;
	
	private long showPuzzleTimer;
	private static final long SHOW_PUZZLE_TIME = 1600;
	
	private int flashCount = 0;
	private static final int FLASH_COUNT = 12;
	
	private long bt; // to store current best time at puzzle start
	
	public StatePlaying() {
		this("StatePlaying");
	}
	
	public StatePlaying(String newName) {
		name = newName;
		state = STATE_NEW;
		setPaints();
	}
	
	/**
	 * this method must be called from an activity when the screen is
	 * ready to draw, so we can get the actual screen dimensions in pixels
	 * @param width Screen width in pixels
	 * @param height Screen height in pixels
	 */
	public void setScreenSize(int width, int height) {
		this.width = width;
		this.height = height;
				
//		int larger = Math.max(width, height);
//		int smaller = Math.min(width, height);
		
		minDimension = Math.min(width, height);
		
		// update font size based on screen size
//		timerTextSize = minDimension / 24;
//		whitePaint.setTextSize(timerTextSize);
		
		/*
		 * this represents the portionof the puzzle background image
		 * that is the border around the puzzle, and should not be drawn
		 * over by letter cells
		 */
		puzzlePadding = (int) (minDimension * puzzlePaddingPercentage);
		
		/*
		 * this isn't necessarily the width, but will always be the smaller
		 * of the two dimensions of the cache
		 */
		cacheMinDimension = (minDimension * 2 / 3);
		
		timerWidth = (cacheMinDimension * 7 / 16);
//		float ratio = (float) timerWidth / (float) Images.timerHolder.getWidth();
//		timerHeight = (int) (Images.timerHolder.getHeight() * ratio);
        timerHeight = timerWidth * 3 / 8;
		
		timerTextSize = timerHeight / 3;
		whitePaint.setTextSize(timerTextSize);
		finishPaint.setTextSize(timerTextSize * 7 / 4);
		
		symmetricWidth = minDimension / 3;
//		ratio = (float)symmetricWidth / (float)Images.symmetricHolder.getWidth();
//		symmetricHeight = (int) (Images.symmetricHolder.getHeight() * ratio);
        symmetricHeight = symmetricWidth * 3 / 10;
		
//		puzzleContX = puzzleContY = 0;
		puzzleContHeight = puzzleContWidth = minDimension;
//		puzzleX = puzzlePadding + offsetX;
//		puzzleY = puzzlePadding + offsetY;
		
//		timerGear = new Sprite(Images.timerGear);

//		timerHolder = new Sprite(Images.timerHolder);
		
//		symmetricHolder = new Sprite(Images.symmetricHolder);
		
//		symmetricX = (puzzleContWidth - symmetricWidth) / 2 + offsetX;
//		symmetricY = puzzleContY + offsetY - (minDimension / 60);
//		symmetricTextX = symmetricX + symmetricWidth * 27 / 200;
//		symmetricTextY = symmetricY + symmetricHeight * 37 / 60;

//        symmetricTextX = (puzzleContWidth + symmetricWidth) * 27 / 400;
//        symmetricTextY = - (minDimension / 60) + symmetricHeight * 37 / 60;
        symmetricTextX = (puzzleContWidth - symmetricWidth) / 2 + (symmetricWidth * 27 / 200);
        symmetricTextY = (-minDimension / 60) + (symmetricHeight * 37 / 60);

//		puzzleBg = new Sprite(Images.puzzleBackground);
//		puzzleBg.destRect = new RectF(puzzleContX + offsetX, puzzleContY + offsetY,
//				puzzleContX + offsetX + puzzleContWidth, puzzleContY + offsetY + puzzleContHeight);

		/*
		 * set container dimensions based on the now known screen
		 * width and height.  There are two different possibilties
		 * based on screen orientation.
		 */
		if (width > height) {
			bg = new Sprite(Images.getAssetImage("gamebackground.jpg", width, height), 0, 0);
//			bg.destRect = new RectF(offsetX, offsetY, offsetX + this.width, offsetY + this.height);
			
//			cacheBg = new Sprite(Images.cacheBackground);
			
			cacheContX = width - cacheMinDimension;
			cacheContY = 0;
			
			cacheX = cacheContX; // this should be replaced once cellSize is known
			cacheY = puzzlePadding;
			
			cacheContainerHeight = minDimension;
			cacheContainerWidth = cacheMinDimension;

            timerGear = new Sprite(Images.getAssetImage("timergear.png", timerHeight, timerHeight),
                    cacheContX + (cacheMinDimension - timerWidth) / 2,
                    cacheContY - (minDimension / 60));
//            timerGear.destRect = new RectF(timerX + offsetX, timerY + offsetY,
//                    timerX + timerHeight + offsetX, timerY + timerHeight + offsetY);
			timerX = cacheContX + (cacheMinDimension - timerWidth) / 2;
			timerY = cacheContY - (minDimension / 60);
			

//			completeX = (width - completeWidth) / 2;
//			completeY = (int) ((this.height - (completeWidth * 31 / 50)) / 3);
//			completeY = offsetY + 10;
			
//			completeIcon.destRect = new RectF(completeX, completeY,
//					completeX + completeWidth, completeY + (completeWidth * 31 / 50));
			
//			int w = this.width / 2;
//			int h = w / 2;
//			statsHolder.destRect.left = (this.width - w) / 2 + offsetX;
//			statsHolder.destRect.right = statsHolder.destRect.left + w;
//			statsHolder.destRect.top = this.height - h + offsetY;
//			statsHolder.destRect.bottom = statsHolder.destRect.top + h;
			
//			w = w / 3;
//			medalBronze.destRect.left = statsHolder.destRect.right - (w * 5 / 4);
//			medalSilver.destRect.left = statsHolder.destRect.right - (w * 5 / 4);
//			medalGold.destRect.left = statsHolder.destRect.right - (w * 5 / 4);
//			medalBronze.destRect.top = statsHolder.destRect.top + (h / 6);
//			medalSilver.destRect.top = statsHolder.destRect.top + (h / 6);
//			medalGold.destRect.top = statsHolder.destRect.top + (h / 6);
//			medalBronze.destRect.right = medalBronze.destRect.left + w;
//			medalSilver.destRect.right = medalSilver.destRect.left + w;
//			medalGold.destRect.right = medalGold.destRect.left + w;
//			medalBronze.destRect.bottom = medalBronze.destRect.top + w;
//			medalSilver.destRect.bottom = medalSilver.destRect.top + w;
//			medalGold.destRect.bottom = medalGold.destRect.top + w;

//            completeWidth = width * 3 / 4;
            int completeWidth = width * 3 / 4;
            int completeHeight = completeWidth * 31 / 50;
            completeIcon = new Sprite(Images.getAssetImage("winstuff.png", completeWidth, completeHeight),
                    (width - completeWidth) / 2, 10);

            int statsWidth = width / 2;
            int statsHeight = statsWidth / 2;
            int statsLeft = width / 4;
            int statsTop = height - statsHeight;
            statsHolder = new Sprite(Images.getAssetImage("statsholder.png", statsWidth, statsHeight),
                    statsLeft, statsTop);

            int medalSize = statsWidth / 3;
            int medalLeft = statsLeft + statsWidth - (medalSize * 5 / 4);
            int medalTop = statsTop + (statsHeight / 6);
            medalBronze = new Sprite(Images.getAssetImage("medalbronze.png", medalSize, medalSize),
                    medalLeft, medalTop);
            medalSilver = new Sprite(Images.getAssetImage("medalsilver.png", medalSize, medalSize),
                    medalLeft, medalTop);
            medalGold = new Sprite(Images.getAssetImage("medalgold.png", medalSize, medalSize),
                    medalLeft, medalTop);
		} else {
//			bg = new Sprite(Images.gameBackgroundVert);
            bg = new Sprite(Images.getAssetImage("gamebackgroundvert.jpg", width, height), 0, 0);
//            bg = new Sprite(Images.getAssetImage("vertbackground.jpg", width, height), 0, 0);


//			bg.destRect = new RectF(offsetX, offsetY, offsetX + this.width, offsetY + this.height);

//			cacheBg = new Sprite(Images.cacheBackgroundVert);
			
			cacheContX = 0;
			cacheContY = this.height - cacheMinDimension;
			
			cacheX = puzzlePadding;
			cacheY = cacheContY; // this should be replaced once cellSize is known
			
			cacheContainerHeight = cacheMinDimension;
			cacheContainerWidth = minDimension;

            timerGear = new Sprite(Images.getAssetImage("timergear.png", timerHeight, timerHeight),
                    (minDimension - timerWidth) / 2,
                    cacheContY - (minDimension / 16));
			timerX = (minDimension - timerWidth) / 2;
			timerY = cacheContY - (minDimension / 16);
			
//			completeWidth = this.width * 5 / 4;
//			completeX = (this.width - completeWidth) / 2 + offsetX;
			//completeY = this.height / 10 + offsetY;
//			completeY = offsetY + 10;
			
//			completeIcon.destRect = new RectF(completeX, completeY,
//					completeX + completeWidth, completeY + (completeWidth * 31 / 50));
			
//			int w = this.width * 5 / 6;
//			int h = w / 2;
//			statsHolder.destRect.left = (this.width - w) / 2 + offsetX;
//			statsHolder.destRect.right = statsHolder.destRect.left + w;
//			statsHolder.destRect.top = completeIcon.destRect.bottom + 10;
//			statsHolder.destRect.bottom = statsHolder.destRect.top + h;
			
//			medalBronze.destRect.left = statsHolder.destRect.right - (w * 5 / 4);
//			medalSilver.destRect.left = statsHolder.destRect.right - (w * 5 / 4);
//			medalGold.destRect.left = statsHolder.destRect.right - (w * 5 / 4);
//			medalBronze.destRect.top = statsHolder.destRect.top + (h / 6);
//			medalSilver.destRect.top = statsHolder.destRect.top + (h / 6);
//			medalGold.destRect.top = statsHolder.destRect.top + (h / 6);
//			medalBronze.destRect.right = medalBronze.destRect.left + w;
//			medalSilver.destRect.right = medalSilver.destRect.left + w;
//			medalGold.destRect.right = medalGold.destRect.left + w;
//			medalBronze.destRect.bottom = medalBronze.destRect.top + w;
//			medalSilver.destRect.bottom = medalSilver.destRect.top + w;
//			medalGold.destRect.bottom = medalGold.destRect.top + w;

            int completeWidth = this.width * 5 / 4;
            int completeHeight = completeWidth * 31 / 50;
            completeIcon = new Sprite(Images.getAssetImage("winstuff.png", completeWidth, completeHeight),
                    (width - completeWidth) / 2, 10);

            int statsLeft = width / 12;
            int statsTop = completeHeight + 20;
            int statsWidth = width * 5 / 6;
            int statsHeight = statsWidth / 2;
            statsHolder = new Sprite(Images.getAssetImage("statsholder.png", statsWidth, statsHeight),
                    statsLeft, statsTop);

			int medalSize = statsWidth / 3;
            int medalLeft = statsLeft + statsWidth - (medalSize * 5 / 4);
            int medalTop = statsTop + (statsHeight / 6);
            medalBronze = new Sprite(Images.getAssetImage("medalbronze.png", medalSize, medalSize),
                    medalLeft, medalTop);
            medalSilver = new Sprite(Images.getAssetImage("medalsilver.png", medalSize, medalSize),
                    medalLeft, medalTop);
            medalGold = new Sprite(Images.getAssetImage("medalgold.png", medalSize, medalSize),
                    medalLeft, medalTop);
		}
        timerGear.animate = true;
		
//		cacheBg.destRect = new RectF(cacheContX + offsetX, cacheContY + offsetY,
//				cacheContX + offsetX + cacheContainerWidth, cacheContY + offsetY + cacheContainerHeight);
		
//		timerGear.destRect = new RectF(timerX + offsetX, timerY + offsetY,
//				timerX + timerHeight + offsetX, timerY + timerHeight + offsetY);
		
//		timerHolder.destRect = new RectF(timerX + offsetX, timerY + offsetY,
//				timerX + timerWidth + offsetX, timerY + timerHeight + offsetY);

        timerHolder = new Sprite(Images.getAssetImage("timerholder.png", timerWidth, timerHeight),
                timerX, timerY);
		
		timerTextX = timerX + (timerWidth * 23 / 48);
		timerTextY = timerY + (timerHeight * 15 / 24);
		
//		symmetricHolder.destRect = new RectF(symmetricX, symmetricY,
//				symmetricX + symmetricWidth, symmetricY + symmetricHeight);
		
		//int completeIconSize = this.width / 4;
		int completeIconSize = minDimension * 2 / 5;
        completeContinue = new Sprite(Images.getAssetImage("wincontinue.png", completeIconSize, completeIconSize),
                width - completeIconSize, height - completeIconSize);
        completeNext = new Sprite(Images.getAssetImage("winnext.png", completeIconSize, completeIconSize),
                width - completeIconSize, height - completeIconSize);
//		completeNext.destRect = new RectF(this.width + offsetX - completeIconSize,
//				this.height + offsetY - completeIconSize,
//				this.width + offsetX, this.height + offsetY);
        completeMenu = new Sprite(Images.getAssetImage("winmenu.png", completeIconSize, completeIconSize),
                0, height - completeIconSize);
//		completeMenu.destRect = new RectF(offsetX, this.height + offsetY - completeIconSize,
//				offsetX + completeIconSize, this.height + offsetY);
	}
	
	private void loadSettings() {
		/*
		 * grab puzzle settings
		 */
		puzzleSize = Data.puzzleSize;
		removePercent = Data.removePercent;
		
		// this seems to be a good standard
		cacheWidth = puzzleSize - 1;
	}
	
	private void initSockets() {
		// create new cells since none currently exist
		puzzle = new Socket[puzzleSize][puzzleSize];
		for (int i = 0; i < puzzleSize; i++) {
			for (int j = 0; j < puzzleSize; j++) {
				puzzle[i][j] = new Socket();
			}
		}
		
		cache = new Socket[cacheWidth][puzzleSize];
		
		for (int i = 0; i < cache.length; i++) {
			for (int j = 0; j < cache[0].length; j++) {
				cache[i][j] = new Socket();
			}
		}
		
		// holds all letters in puzzle
		letters = new Letter[puzzleSize * puzzleSize];
//		for (int i = 0; i < letters.length; i++) {
//			letters[i] = new Letter(null);
//		}
	}
	
	/**
	 * Start a new game with specified puzzle size and difficulty.
	 * This method will reset everything and load a new random puzzle.
	 */
	//public void newGame(int puzzleSize, int difficulty) {
	public void newGame() {
		
		Log.d("puzzler","starting new game...");
		
		/*
		 * the code in this section will only run if the puzzle is being
		 * created for the first time, otherwise the puzzle (and everything
		 * else really) has been loaded and does not need to be done again
		 */
		//if (puzzle == null) {
		if (state == STATE_NEW) {
			
			// load a random puzzle from file and input it into 'letters'
			PuzzleLoader.loadPuzzle(letters, Data.symmetric);
			
			Log.d("puzzler","puzzle loaded from file.");
			
			// function that chooses cache size based on factors
			// like difficulty rating and puzzle size
			determineCacheSize();
			
			Log.d("puzzler","cache size determined: " + cacheSize);
			
			// set letter sizes
			for (Letter l : letters) {
                l.loadLetterImage(cellSize);
//				l.destRect = new RectF(0, 0, cellSize, cellSize);
			}
			
			// sets letters in puzzle sockets
			for (int i = 0; i < puzzleSize; i++) {
				for (int j = 0; j < puzzleSize; j++) {
					puzzle[i][j].setLetter(letters[(puzzleSize * i) + j]);
					/*letters[(puzzleSize * i) + j].x = puzzle[i][j].x;
					letters[(puzzleSize * i) + j].y = puzzle[i][j].y;
					letters[(puzzleSize * i) + j].targetX = -1;
					letters[(puzzleSize * i) + j].targetY = -1;*/
				}
			}
			
			// remove random letters from puzzle into the cache
			removePuzzleLetters();
			
			Log.d("puzzler","letters removed to cache.");
			
			currentTime = 0;
			
			Stats.resetGameMoves();
//			Stats.addGamePlayed();
            Data.arcadeLevels().totalGamesPlayed++;
            Data.saveArcadeLevels();

//			bt = Stats.getProgress(puzzleSize).getLevel(Data.currentLevel).getBestTime();
			bt = Data.arcadeLevels().getCategory(puzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).bestTime;

			/*if (name.equals("StateArcade") && !adDisplayed) {
				adDisplayed = true;
				
				Intent myIntent = new Intent(App.getContext(), AdActivity.class);
				myIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
	            App.getContext().startActivity(myIntent);
	            //startActivityForResult(myIntent);
			}*/
            
			state = STATE_PLAYING;
		}
		
		Log.d("puzzler","done.");
		
		//state = STATE_PLAYING;		
		
		if (Prefs.getBoolean(Keys.SOUND_ON)) {
			Sounds.playPuzzleStart();
			Sounds.startGameplayMusic();
		}
	}
	
	private void setLetterPositions() {
		/*
		 * Set letter size and positions based on puzzle size and container
		 * dimensions.  The puzzle container should be square with equal
		 * padding areas on all sides, making letter sizing easy.
		 */
		cellSize = (puzzleContWidth - (2 * puzzlePadding)) / puzzleSize;
        letterFixed = new Sprite(Images.getAssetImage("fixed.png", cellSize));
        letterCorrect = new Sprite(Images.getAssetImage("movablecorrect.png", cellSize));
        letterIncorrect = new Sprite(Images.getAssetImage("movableincorrect.png", cellSize));
        letterPartial = new Sprite(Images.getAssetImage("movablepartial.png", cellSize));

        puzzleSocket = Images.getAssetImage("puzzlesocket.png", cellSize);
        cacheSocket = Images.getAssetImage("cachesocket.png", cellSize);

		//destRect = new RectF(0, 0, cellSize, cellSize);
		
		/*
		 *  set the positions of each letter in both puzzle and cache.
		 *  These will be used mainly for detecting screen touches.  This
		 *  needs to be done every time the orientation changes because
		 *  of differences in the positions of the containers, so we
		 *  leave it out of the preceding 'if' block
		 */
		for (int i = 0; i < puzzleSize; i++) {
			for (int j = 0; j < puzzleSize; j++) {
				/*puzzle[i][j].x = puzzleX + (cellSize * j);
				puzzle[i][j].y = puzzleY + (cellSize * i);*/
                puzzle[i][j].sprite = new Sprite(puzzleSocket, puzzlePadding + (cellSize * j), puzzlePadding + (cellSize * i));
//				puzzle[i][j].dstRect = new RectF(puzzlePadding + (cellSize * j), puzzlePadding + (cellSize * i),
//                        puzzlePadding + (cellSize * j) + cellSize, puzzlePadding + (cellSize * i) + cellSize);
				//puzzle[i][j].size = cellSize;
				puzzle[i][j].setLetter(puzzle[i][j].letter);
			}
		}
		
		//Queue<Letter> cachedLetters = new Queue<Letter>();
		if (width > height) {
			cacheX = cacheContX + ((width - cacheContX) - (cellSize * cacheWidth)) / 2 + puzzleSize;
			cacheY = puzzlePadding;
			for (int i = 0; i < cache.length; i++) {
				for (int j = 0; j < cache[0].length; j++) {
					/*cache[i][j].x = cacheX + (cellSize * i);
					cache[i][j].y = cacheY + (cellSize * j);
					cache[i][j].size = cellSize;*/
                    cache[i][j].sprite = new Sprite(cacheSocket, cacheX + (cellSize * i), cacheY + (cellSize * j));
//					cache[i][j].dstRect = new RectF(cacheX + (cellSize * i), cacheY + (cellSize * j),
//							cacheX + (cellSize * i) + cellSize, cacheY + (cellSize * j) + cellSize);
					cache[i][j].setLetter(cache[i][j].letter);
					//if (cache[i][j].letter != null)
						//cachedLetters.push(cache[i][j].letter);
				}
			}
		} else {
			cacheX = puzzlePadding;
			cacheY = cacheContY + ((height - cacheContY) - (cellSize * cacheWidth)) / 2 + (cacheMinDimension * 3 / 160); // + puzzleSize;
			for (int i = 0; i < cache[0].length; i++) {
				for (int j = 0; j < cache.length; j++) {
					/*cache[j][i].x = cacheX + (cellSize * i);
					cache[j][i].y = cacheY + (cellSize * j);
					cache[j][i].size = cellSize;*/

                    cache[j][i].sprite = new Sprite(cacheSocket, cacheX + (cellSize * i), cacheY + (cellSize * j));
//					cache[j][i].dstRect = new RectF(cacheX + (cellSize * i), cacheY + (cellSize * j),
//							cacheX + (cellSize * i) + cellSize, cacheY + (cellSize * j) + cellSize);
					
					// TODO change x and y for each cache socket for portrait
					//cache[j][i].setLetter(cache[j][i].letter);
					cache[j][i].setLetter(cache[j][i].letter);
					
					//if (cache[i][j].letter != null)
						//cachedLetters.push(cache[i][j].letter);
					/*int tot = (i * cache.length + j);
					cache[tot / cache[0].length][tot % cache[0].length].setLetter(
							cache[j][i].letter);*/
				}
			}
		}
	}
	
	/**
	 * This function determines cache size based on factors like puzzle
	 * size and selected difficulty.
	 */
	private void determineCacheSize() {
		cacheSize = ((puzzleSize * puzzleSize) * removePercent) / 100;
		if (cacheSize > (cacheWidth * puzzleSize))
			cacheSize = (cacheWidth * puzzleSize);
	}
	
	/**
	 * This function removes letters from the puzzle to fill the cache
	 * trying to spread the letter removal somewhat evenly across the puzzle.
	 */
	private void removePuzzleLetters() {
		int r;
		/*int cr = 0;
		int cc = 0;
		int count = 0;*/
		
		// TODO: remove letters more evenly across board
		
		for (int i = 0; i < cacheSize; i++) {
			r = (int) (Math.random() * (puzzleSize * puzzleSize));
			if (puzzle[r / puzzleSize][r % puzzleSize].letter != null) {
				cache[i % cache.length][i / cache.length].setLetter(
						puzzle[r / puzzleSize][r % puzzleSize].letter);
				puzzle[r / puzzleSize][r % puzzleSize].letter = null;
				cache[i % cache.length][i / cache.length].letter.movable = true;
			} else {
				i--;
			}
		}

		/*for (int i = 0; i < cacheSize; i++) {
			r = (int) (Math.random() * (puzzleSize * puzzleSize));
			cr = 0;
			cc = 0;
			count++;
			if (puzzle[r / puzzleSize][r % puzzleSize].letter == null) {
				i--;
				continue;
			}
			if (puzzle[r / puzzleSize][r % puzzleSize].letter.letter != 0) {
				for (int j = 0; j < puzzleSize; j++) {
					if (puzzle[r / puzzleSize][j].letter.letter == 0)
						cr++;
					if (puzzle[j][r % puzzleSize].letter.letter == 0)
						cc++;
				}
				if ((cr < cacheWidth && cc < puzzleSize - 1) || count > cacheSize * 4) {
					cache[i % cacheWidth][i / cacheWidth].letter
							= puzzle[r / puzzleSize][r % puzzleSize].letter;
					cache[i % cacheWidth][i / cacheWidth].letter.movable = true;
					puzzle[r / puzzleSize][r % puzzleSize].letter = null;
				} else {
					i--;
				}
			} else {
				i--;
			}
		}*/
	}
	
	private void setPaints() {
//		letterPaint = new Paint();
		//letterPaint.setAntiAlias(true);
//		letterPaint.setFilterBitmap(true);
		
		blackPaint = new Paint();
		blackPaint.setARGB(255, 0, 0, 0);
		
		whitePaint = new Paint();
		//whitePaint.setFilterBitmap(true);
		whitePaint.setAntiAlias(true);
		whitePaint.setARGB(255, 255, 255, 255);
		whitePaint.setTextSize(20);
		
		finishPaint = new Paint();
		finishPaint.setARGB(255, 255, 255, 255);
		finishPaint.setAntiAlias(true);

		maskPaint = new Paint();
		maskPaint.setARGB(200, 255, 255, 255);
		maskPaint.setMaskFilter(new BlurMaskFilter(10, Blur.NORMAL));
		
		flashMask = new Paint();
		flashMask.setARGB(100, 255, 255, 255);
		
		blackMaskPaint = new Paint();
		blackMaskPaint.setARGB(180, 0, 0, 0);
	}
	
	public void update(long elapsedTime) {
		if (currentTime == 0)
			if (timerGear != null)
				timerGear.update(10); // offset gear rotation for smoothness
		
		currentTime += elapsedTime;
		
		if (!skipLetterUpdate) {
			for (Letter l : letters) {
                if (l != null) {
                    l.update(elapsedTime);
                }
			}
		}
		
		if (state == STATE_FINISHING || state == STATE_COMPLETE) {
			showPuzzleTimer += elapsedTime;
		}
		
		// if level is complete, stop updating timer
		//if (state == STATE_FINISHING || state == STATE_COMPLETE || state == STATE_NEW)
		if (state != STATE_PLAYING)
			return;
		
		if (timerGear != null) {
			if ((currentTime / 1000) != ((currentTime - elapsedTime) / 1000)) {
				timerRotatePercent += timerDegreesPerSecond;
				timerRotatePercent %= 360;
			}
		}
		
		seconds = (int) (currentTime / 1000);
		minutes = seconds / 60;
		seconds -= minutes * 60;
	}
	
	public void draw(Canvas c) {
		if (c == null)
			return;
		if (!initialized) {
			setScreenSize(c.getWidth(), c.getHeight());
//            long t = System.currentTimeMillis();
//            Log.d("wordcross", "load time: " + (System.currentTimeMillis() - t));
			if (puzzle == null || state == STATE_NEW) {
				initSockets();
			}
			setLetterPositions();
			newGame();
			initialized = true;
		}
		
		if (state == STATE_NEW) { // vars not ready for drawing yet
            return;
        }
		
		// clear screen
//		c.drawPaint(blackPaint);
		
		/*destRect.left = 0;
		destRect.top = 0;
		destRect.right = width;
		destRect.bottom = height;*/
		
		// draw game and cache backgrounds, which can change with screen
		// orientation change
		//if (width > height) {
			//destRect.offset(offsetX, offsetY);
        bg.draw(c);
//		c.drawBitmap(bg.getImage(), null, bg.destRect, null);

        // flashing background when level is complete
		if (flashCount > 0) {
            if (flashCount % 2 == 1) {
                c.drawPaint(flashMask);
            }
			flashCount--;
		}
			
			// want the timer gear to be under the cache
//			c.save();
//			c.rotate(timerRotatePercent, timerGear.destRect.centerX(), timerGear.destRect.centerY());
//					(timerGear.destRect.left + timerGear.destRect.right) / 2,
//					(timerGear.destRect.top + timerGear.destRect.bottom) / 2);
            timerMatrix.reset();
            timerMatrix.postRotate(timerRotatePercent, timerGear.destRect.centerX(), timerGear.destRect.centerY());
            timerGear.draw(c, timerMatrix, null);
//			c.drawBitmap(timerGear.getImage(), null, timerGear.destRect, letterPaint);
//			c.restore();
						
			/*destRect.left = cacheContX;
			destRect.top = cacheContY;
			destRect.right = cacheContX + cacheMinDimension;
			destRect.bottom = cacheContY + minDimension;
			destRect.offset(offsetX, offsetY);*/
//			c.drawBitmap(cacheBg.getImage(), null, cacheBg.destRect, null);
		/*} else {
			//destRect.offset(offsetX, offsetY);
			c.drawBitmap(bg.getImage(), null, bg.destRect, null);
			
			// want the timer gear to be under the cache
			c.drawBitmap(timerGear.getImage(), null, timerGear.destRect, letterPaint);
			
			int offset = (height - width) / 2;
			c.save();
			
			c.rotate(90, width / 2f, height / 2f);
			
			destRect.left = cacheContY - offset;
			destRect.top = cacheContX + offset;
			destRect.right = destRect.left + cacheMinDimension;
			destRect.bottom = destRect.top + minDimension;
			destRect.offset(offsetY, -offsetX);
			c.drawBitmap(Images.cacheBackground, null, destRect, null);
			
			c.restore();
		}*/
		
		//draw puzzle background which will always be the same
		/*destRect.left = puzzleContX;
		destRect.top = puzzleContY;
		destRect.right = destRect.left + puzzleContWidth;
		destRect.bottom = destRect.top + puzzleContHeight;
		destRect.offset(offsetX, offsetY);*/
//		c.drawBitmap(puzzleBg.getImage(), null, puzzleBg.destRect, null);
		
		// draw puzzle sockets
		for (int i = 0; i < puzzleSize; i++) {
			for (int j = 0; j < puzzleSize; j++) {
				/*destRect.left = puzzle[i][j].x;
				destRect.top = puzzle[i][j].y;
				destRect.right = destRect.left + cellSize;
				destRect.bottom = destRect.top + cellSize;
				destRect.offset(offsetX, offsetY);*/
				
//				c.drawBitmap(Images.puzzleSocket, null, puzzle[i][j].dstRect, letterPaint);
                puzzle[i][j].sprite.draw(c);
			}	
		}
		
		// draw cache sockets
		for (int i = 0; i < cacheWidth; i++) {
			for (int j = 0; j < puzzleSize; j++) {
				/*destRect.left = cache[i][j].x;
				destRect.top = cache[i][j].y;
				destRect.right = destRect.left + cellSize;
				destRect.bottom = destRect.top + cellSize;
				destRect.offset(offsetX, offsetY);*/
				
//				c.drawBitmap(Images.cacheSocket, null, cache[i][j].dstRect, letterPaint);
                cache[i][j].sprite.draw(c);
			}
		}
		
		// draw timer
		/*destRect.left = timerX;
		destRect.top = timerY;
		destRect.right = timerX + timerWidth;
		destRect.bottom = timerY + timerHeight;
		destRect.offset(offsetX, offsetY);*/
//		c.drawBitmap(timerHolder.getImage(), null, timerHolder.destRect, letterPaint);
        timerHolder.draw(c);
		
		//draw time
		String time = "";
		if (minutes < 10)
			time += "0";
		time += minutes + ":";
		if (seconds < 10)
			time += "0";
		time += seconds;
		c.drawText(time, timerTextX + offsetX, timerTextY + offsetY, whitePaint);
		
		// draw symmetric indicator
		//c.drawRect(puzzleX + 50, 0, puzzleX + 240, 20, blackPaint);
//		c.drawBitmap(symmetricHolder.getImage(), null, symmetricHolder.destRect, letterPaint);
		if (Data.symmetric)
			c.drawText("Symmetric", symmetricTextX, symmetricTextY, whitePaint);
		else
			c.drawText("Non-Symmetric", symmetricTextX, symmetricTextY, whitePaint);
		
		// draw letters, making sure the moving letters are drawn on top
		Queue<Letter> movingLetters = new LinkedList<>();
        Queue<Letter> movableLetters = new LinkedList<>();
        for (Letter letter : letters) {
            if (letter.isMoving) {
                movingLetters.offer(letter);
            } else if (letter.movable) {
                movableLetters.offer(letter);
            } else {
                drawLetter(letter, c);
            }
        }
		while (movableLetters.size() != 0) {
			drawLetter(movableLetters.remove(), c);
		}
		while (movingLetters.size() != 0) {
			drawLetter(movingLetters.remove(), c);
		}
		
		if (state == STATE_FINISHING && showPuzzleTimer >= SHOW_PUZZLE_TIME) {
			c.drawPaint(blackMaskPaint);
            completeIcon.draw(c);
//			c.drawBitmap(completeIcon.getImage(), null, completeIcon.destRect, letterPaint);

            statsHolder.draw(c);
//			c.drawBitmap(statsHolder.getImage(), null, statsHolder.destRect, letterPaint);
			
			// draw stats
			String s = "" + seconds;
			if (seconds < 10)
				s = "0" + s;
			c.drawText("Time: "+minutes+":"+s, statsHolder.destRect.left + timerTextSize * 2,
					statsHolder.destRect.top + timerTextSize * 7 / 2, finishPaint);
			c.drawText("Moves: "+Stats.gameMoves, statsHolder.destRect.left + timerTextSize * 2,
					statsHolder.destRect.top + timerTextSize * 11 / 2, finishPaint);
			
			if (name.equals("StateArcade")) {
				if ((seconds + (minutes * 60)) <= Data.arcadeLevels().getCategory(Data.puzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).goldTimeLimit) {
                    medalGold.draw(c);
//					c.drawBitmap(medalGold.getImage(), null, medalGold.destRect, letterPaint);
					//long bt = Stats.getProgress(puzzleSize).getLevel(Settings.currentLevel).getBestTime();
					String bts = "" + (bt / 60) + ":" + (bt % 60);
					if (seconds + (minutes * 60) < bt) {
						c.drawText("New Record!",
								statsHolder.destRect.left + timerTextSize * 2,
								statsHolder.destRect.top + timerTextSize * 33 / 4, finishPaint);
					} else {
						c.drawText("Best time:",
								statsHolder.destRect.left + timerTextSize * 2,
								statsHolder.destRect.top + timerTextSize * 15 / 2, finishPaint);
						c.drawText(bts,
								statsHolder.destRect.left + timerTextSize * 2,
								statsHolder.destRect.top + timerTextSize * 18 / 2, finishPaint);
					}
				} else if ((seconds + (minutes * 60)) <= Data.arcadeLevels().getCategory(Data.puzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).silverTimeLimit) {
                    medalSilver.draw(c);
//					c.drawBitmap(medalSilver.getImage(), null, medalSilver.destRect, letterPaint);
					long gt = Data.arcadeLevels().getCategory(puzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).goldTimeLimit;
					String gts = "" + (gt / 60) + ":" + (gt % 60);
					c.drawText("Time for",
							statsHolder.destRect.left + timerTextSize * 2,
							statsHolder.destRect.top + timerTextSize * 15 / 2, finishPaint);
					c.drawText("gold: " + gts,
							statsHolder.destRect.left + timerTextSize * 2,
							statsHolder.destRect.top + timerTextSize * 18 / 2, finishPaint);
				} else {
                    medalBronze.draw(c);
//					c.drawBitmap(medalBronze.getImage(), null, medalBronze.destRect, letterPaint);
					long st = Data.arcadeLevels().getCategory(puzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).silverTimeLimit;
					String sts = "" + (st / 60) + ":" + (st % 60);
					c.drawText("Time for",
							statsHolder.destRect.left + timerTextSize * 2,
							statsHolder.destRect.top + timerTextSize * 15 / 2, finishPaint);
					c.drawText("silver: " + sts,
							statsHolder.destRect.left + timerTextSize * 2,
							statsHolder.destRect.top + timerTextSize * 18 / 2, finishPaint);
				}
			}
			
			if (name.equals("StateFree")) {
//				c.drawBitmap(completeNext.getImage(), null, completeNext.destRect, letterPaint);
                completeNext.draw(c);
			} else {
//				c.drawBitmap(completeContinue.getImage(), null, completeNext.destRect, letterPaint);
                completeContinue.draw(c);
			}
//			c.drawBitmap(completeMenu.getImage(), null, completeMenu.destRect, letterPaint);
            completeMenu.draw(c);
		}
	}
	
	private void drawLetter(Letter letter, Canvas c) {
		if (!letter.movable) {
			c.drawBitmap(letterFixed.getImage(), letter.sprite.destRect.left, letter.sprite.destRect.top, null);
		} else {
			if (source != null && source.letter == letter) {
				c.drawCircle(
						letter.sprite.destRect.left + (cellSize / 2),
						letter.sprite.destRect.top + (cellSize / 2),
						cellSize / 1.8f,
						maskPaint);
			}
			if (letter.rowComplete && letter.colComplete &&
					letter.rowCorrect ^ letter.colCorrect) {
//				c.drawBitmap(letterPartial.getImage(), null, letter.sprite.destRect, letterPaint);
                c.drawBitmap(letterPartial.getImage(), letter.sprite.destRect.left, letter.sprite.destRect.top, null);
			} else if (letter.rowCorrect || letter.colCorrect) {
//				c.drawBitmap(letterCorrect.getImage(), null, letter.sprite.destRect, letterPaint);
                c.drawBitmap(letterCorrect.getImage(), letter.sprite.destRect.left, letter.sprite.destRect.top, null);
			} else {
//				c.drawBitmap(letterIncorrect.getImage(), null, letter.sprite.destRect, letterPaint);
                c.drawBitmap(letterIncorrect.getImage(), letter.sprite.destRect.left, letter.sprite.destRect.top, null);
			}
		}
        letter.sprite.draw(c);
//		c.drawBitmap(Images.letterImages[letter.letter], null, letter.sprite.destRect, letterPaint);
	}
	
	public void onTouch(MotionEvent event) {
		int x = (int)event.getX();
		int y = (int)event.getY();
		
		Socket touched;
		
		Log.v("puzzler","game got touch: ["+x+","+y+"]");
		
		if (state == STATE_FINISHING) {
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				if (completeNext.contains(x, y)) {
					if (Prefs.getBoolean(Keys.SOUND_ON)) {
						Sounds.playButton();
					}
					
					// if this is freeplay, choose new random settings and
					// start new puzzle
					if (name.equals("StateFree")) {
						Data.puzzleSize = FreeSettings.getPuzzleSize();
						Data.removePercent = FreeSettings.getRemovePercent();
						Data.symmetric = FreeSettings.getSymmetric();
						
						//state = STATE_NEW;
						//initialized = false;
						start();
					} else {
						state = STATE_COMPLETE;
					}
				} else if (completeMenu.contains(x, y)) {
					if (Prefs.getBoolean(Keys.SOUND_ON)) {
						Sounds.playButton();
					}
					if (name.equals("StateArcade")) {
						start();
					} else {
						state = STATE_COMPLETE;
					}
				}
				
				return;
			}
		}
		
		if (state != STATE_PLAYING) {
			return;
		}
		
		/*
		 * this block is for a screen touch
		 */
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			startX = x;
			startY = y;
			
			touched = findSocketAt(x, y);
			
			if (touched == null) {
				// this means an error sound should be played
				if (source != null) {
					if (Prefs.getBoolean(Keys.SOUND_ON))
						Sounds.playTileError();
				}
				
				source = null;
				target = null;
				Log.v("puzzler","reset touch vars");
				return;
			}
			
			if (source == null) {
				if (touched.letter != null && touched.letter.movable) {
					touched.letter.selected = true;
					source = touched;
					dragOffsetX = (source.sprite.destRect.left - x);
					dragOffsetY = (source.sprite.destRect.top - y);
					Log.v("puzzler","source set");
					
					if (Prefs.getBoolean(Keys.SOUND_ON))
						Sounds.playTileSelect();
				}
			} else {
				target = touched;
				
				Socket s = source;
				Socket t = target;
				source = target = null;
				
				if (Prefs.getBoolean(Keys.SOUND_ON))
					Sounds.playTileDrop();
				
				swapLetters(s, t);
				//source = target = null;
			}
		}
		
		if (event.getAction() == MotionEvent.ACTION_MOVE) {
			if (source == null || source.letter == null)
				return;
			
			Log.v("puzzler", "dx: " + Math.abs(startX - x));
			Log.v("puzzler", "dy: " + Math.abs(startY - y));
			
			if ((startX >= 0 || startY >= 0) &&
					Math.abs(startX - x) < (minDimension / 9) &&
					Math.abs(startY - y) < (minDimension / 9))
				return;
			
			dragged = true;
			source.letter.isMoving = true;
			
			source.letter.sprite.destRect.offsetTo(x + dragOffsetX, y + dragOffsetY);
			/*source.letter.x = x + dragOffsetX;
			source.letter.y = y + dragOffsetY;*/
		}
		
		if (event.getAction() == MotionEvent.ACTION_UP) {
			if (!dragged)
				return;
			
			dragged = false;
			source.letter.isMoving = false;
			
			if (source == null || source.letter == null) {
				if (Prefs.getBoolean(Keys.SOUND_ON))
					Sounds.playTileError();
				
				return;
			}
				
			// find socket at center point of dragged letter
			touched = findSocketAt(source.letter.sprite.destRect.left + (cellSize / 2),
					source.letter.sprite.destRect.top + (cellSize / 2));
			
			if (touched == null || touched == source) {
				source.setLetter(source.letter);
				source = target = null;
				
				if (Prefs.getBoolean(Keys.SOUND_ON))
					Sounds.playTileError();
			} else {
				target = touched;
				
				if (Prefs.getBoolean(Keys.SOUND_ON))
					Sounds.playTileDrop();
				
				swapLetters(source, target);
				source = target = null;
			}
		}
	}
	
	private void swapLetters(Socket source, Socket target) {
		// TODO: more code to set up animated moves
		Letter tmp = source.letter;
		source.setLetter(target.letter);
		target.setLetter(tmp);

		//try{Thread.sleep(170);}catch(Exception e){e.printStackTrace();}
		while (target.letter.targetX != -1) {
			try{Thread.sleep(10);}catch(Exception e){e.printStackTrace();}
		}

		Stats.addMove();
		
		checkPuzzle();
	}
	
	private Socket findSocketAt(float x, float y) {
		Socket tmp = null;
		
		for (int i = 0; i < puzzleSize; i++) {
			for (int j = 0; j < puzzleSize; j++) {
				if (puzzle[i][j].letter != null) {
					puzzle[i][j].letter.selected = false;
				
					if (!puzzle[i][j].letter.movable)
						continue;
				}
				
				if (puzzle[i][j].contains(x, y)) {
					// set touched letter variable
					Log.d("puzzler","socket touched");
					tmp = puzzle[i][j];
				}
			}
		}
		
		for (int i = 0; i < cacheWidth; i++) {
			for (int j = 0; j < puzzleSize; j++) {
				if (cache[i][j].letter != null) {
					cache[i][j].letter.selected = false;
				
					if (!cache[i][j].letter.movable)
						continue;
				}
				
				if (cache[i][j].contains(x, y)) {
					// set touched letter variable
					Log.d("puzzler","socket touched");
					tmp = cache[i][j];
				}
			}
		}
		
		return tmp;
	}
	
	/**
	 * checks each column and row for correct words and sets
	 * the correct flag on each letter.  This should be called
	 * any time the swap() function is called.  Or at least when
	 * ever the swap involves sockets on the puzzle side.
	 */
	private void checkPuzzle() {
		
		Log.d("puzzler","checking puzzle...");
		
		boolean complete = true;

		// clear flags
        for (Letter letter : letters) {
            letter.correct = false;
            letter.rowCorrect = false;
            letter.colCorrect = false;
            letter.colComplete = false;
            letter.rowComplete = false;
        }

		boolean rowComplete;
		boolean colComplete;
		
		for (int i = 0; i < puzzleSize; i++) {
			int[] tmp = new int[puzzleSize];
			
			// check i^th row
			rowComplete = true;
			for (int j = 0; j < puzzleSize; j++) {
				if (puzzle[i][j].letter != null) {
					tmp[j] = puzzle[i][j].letter.letter;
				} else {
					tmp[j] = 0;
					rowComplete = false;
				}
			}
			
			if (rowComplete) {
				for (int j = 0; j < puzzleSize; j++)
					puzzle[i][j].letter.rowComplete = true;
			}
			
			if (PuzzleLoader.checkWord(tmp)) {
				for (int j = 0; j < puzzleSize; j++) {
					puzzle[i][j].letter.correct = true;
					puzzle[i][j].letter.rowCorrect = true;
				}
			} else {
				complete = false;
			}

			// check i^th col
			colComplete = true;
			for (int j = 0; j < puzzleSize; j++) {
				if (puzzle[j][i].letter != null) {
					tmp[j] = puzzle[j][i].letter.letter;
				} else {
					tmp[j] = 0;
					colComplete = false;
				}
			}
			
			if (colComplete) {
				for (int j = 0; j < puzzleSize; j++)
					puzzle[j][i].letter.colComplete = true;
			}
			
			if (PuzzleLoader.checkWord(tmp)) {
				for (int j = 0; j < puzzleSize; j++) {
					puzzle[j][i].letter.correct = true;
					puzzle[j][i].letter.colCorrect = true;
				}
			} else {
				complete = false;
			}
		}
		
		if (complete) {
			state = STATE_FINISHING; // this stops the clock
			
			showPuzzleTimer = 0;
			flashCount = FLASH_COUNT;
			
//			Stats.addGameFinished();
            Data.arcadeLevels().totalGamesFinished++;
            Data.saveArcadeLevels();
			
			Sounds.stopLoopingMusic();
			
			if (Prefs.getBoolean(Keys.SOUND_ON)) {
				Sounds.playPuzzleComplete();
			}
			
			if (getName().equals("StateArcade")) {
				int s = Data.puzzleSize;
				int l = Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL);
				long t = minutes * 60 + seconds;
                ArcadeLevels.Level level = Data.arcadeLevels().getCategory(s).levels.get(l);
//				Stats.getProgress(s).getLevel(l).completeNewPuzzle();
                level.complete = true;
				
				if (t < level.bestTime ||
                        level.bestTime == 0) {
                    level.bestTime = t;
				}
				
//				if (Stats.getProgress(s).getLevel(l).isLevelComplete()) {
					if (l < Data.arcadeLevels().getCategory(s).getNumOfLevels()) {
                        Data.arcadeLevels().getCategory(s).levels.get(l + 1).locked = false;
//						Stats.getProgress(s).getLevel(++l).setLocked(false);
					}
//				}
			}
			
			// TODO: take this out and only go to complete state when button
			// is pressed from congrats screen
			/*try {
				Thread.sleep(2200);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			state = STATE_COMPLETE;*/
		}
	}
	
//	public void addPuzzleListener(PuzzleListener l) {
//		listener = l;
//	}
	
	public void resetPuzzle() {
		Sounds.stopLoopingMusic();
		
		skipLetterUpdate = true;
		
		Letter[] l = new Letter[cacheSize];
		
		/*
		 * grab all letters that are movable
		 */
		int cachePos = 0;
        for (Letter letter : letters) {
            if (letter.movable) {
                letter.colComplete = false;
                letter.colCorrect = false;
                letter.rowComplete = false;
                letter.rowCorrect = false;
                l[cachePos++] = letter;
            }
        }
		
		/*
		 * randomize letters by making 50 swaps
		 */
		for (int i = 0; i < 50; i++) {
			int s = (int) (Math.random() * cacheSize);
			int d = (int) (Math.random() * cacheSize);
			
			Letter tmp = l[s];
			l[s] = l[d];
			l[d] = tmp;
		}
		
		/*
		 * put letters into cache
		 */
		for (int i = 0; i < cacheSize; i++) {
			cache[i % cache.length][i / cache.length].setLetter(l[i]);
		}
		
		/*
		 * make sure the puzzle knows that letters are gone
		 */
        for (Socket[] aPuzzle : puzzle) {
            for (int j = 0; j < puzzle[0].length; j++) {
                if (aPuzzle[j].letter != null && aPuzzle[j].letter.movable)
                    aPuzzle[j].setLetter(null);
            }
        }
		
		if (Prefs.getBoolean(Keys.SOUND_ON))
			Sounds.startGameplayMusic();
		
		skipLetterUpdate = false;
	}

	@Override
	public String checkForStateChange() {
		/*if (!adDisplayed) {
			if ((name.equals("StateFree") && puzzleCount > 3) ||
					name.equals("StateArcade")) {
				puzzleCount = 0;
				adDisplayed = true;
				//return "StateAds";
				Intent myIntent = new Intent(App.getContext(), AdActivity.class);
				myIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
	            App.getContext().startActivity(myIntent);
	            return null;
			}
		}*/
		if (state == STATE_COMPLETE)
			return "backState";
		return null;
	}

	@Override
	public void start() {
		state = STATE_NEW;
		
		initialized = false;
		adDisplayed = false;
		loadSettings();
		
//		if (Settings.soundOn) {
//			Sounds.startGameplayMusic();
//		}
	}

	@Override
	public void stop() {
		Sounds.stopLoopingMusic();
	}

	@Override
	public void store(Bundle sis) {
		//HashMap<String, Object> m = new HashMap<String, Object>();
		
//		sis.putInt("width", width);
//		sis.putInt("height", height);
		
		Log.d("puzzler", "storing StatePlaying...");
		
		sis.putString("name", name);
		sis.putBoolean("adDisplayed", adDisplayed);
		sis.putInt("puzzleCount", puzzleCount);
		sis.putInt("size", puzzleSize);
		sis.putInt("state", state);
		sis.putInt("cellSize", cellSize);
		sis.putInt("cacheSize", cacheSize);
		
		//sis.putBoolean("initialized", initialized);
		//sis.putSerializable("puzzle", puzzle);
		//sis.putSerializable("cache", cache);
		
		for (int i = 0; i < puzzle.length; i++) {
			for (int j = 0; j < puzzle.length; j++) {
				if (puzzle[i][j].letter != null) {
					sis.putInt("puzzle" + i + j, puzzle[i][j].letter.letter);
					sis.putBoolean("puzzleletter" + i + j, puzzle[i][j].letter.movable);
				} else {
					sis.putInt("puzzle" + i + j, 0);
				}
			}
		}
		
		for (int i = 0; i < cache.length; i++) {
			for (int j = 0; j < cache[0].length; j++) {
				if (cache[i][j].letter != null) {
					sis.putInt("cache" + i + j, cache[i][j].letter.letter);
					sis.putBoolean("cacheletter" + i + j, cache[i][j].letter.movable);
				} else {
					sis.putInt("cache" + i + j, 0);
				}
			}
		}
		
		/*for (int i = 0; i < letters.length; i++) {
			
		}*/
		
		//sis.putSerializable("letters", letters);
		//sis.putSerializable("timerGear", timerGear);
		
		sis.putLong("currentTime", currentTime);
		sis.putInt("minutes", minutes);
		sis.putInt("seconds", seconds);
		
		//return m;
	}

	@Override
	public void restore(Bundle sis) {
		if (sis == null)
			return;
		
		Log.d("puzzler", "restoring StatePlaying...");
		
		try {
//			width = sis.getInt("width");
//			height = sis.getInt("height");
			name = sis.getString("name");
			adDisplayed = sis.getBoolean("adDisplayed");
			puzzleCount = sis.getInt("puzzleCount");
			state = sis.getInt("state");
			
			puzzleSize = sis.getInt("size");
			cacheSize = sis.getInt("cacheSize");
			
			//initialized = sis.getBoolean("initialized");
//			puzzle = (Socket[][]) sis.get("puzzle");
//			cache = (Socket[][]) sis.get("cache");
//			letters = (Letter[]) sis.get("letters");
			//timerGear = (Sprite) sis.get("timerGear");
			
			initSockets();
			setLetterPositions();
			
			cellSize = sis.getInt("cellSize");
			
			int count = 0;
			
			for (int i = 0; i < puzzle.length; i++) {
				for (int j = 0; j < puzzle.length; j++) {
					/*if (puzzle[i][j].letter != null) {
						sis.putInt("puzzle" + i + j, puzzle[i][j].letter.letter);
					} else {
						sis.putInt("puzzle" + i + j, 0);
					}*/
					int l = sis.getInt("puzzle" + i + j);
					if (l > 0) {
//						letters[count] = new Letter(Images.letterImages[l]);
						letters[count] = new Letter(l);
//						letters[count].letter = l;
						letters[count].movable = sis.getBoolean("puzzleletter" + i + j);
                        letters[count].loadLetterImage(cellSize);
//						letters[count].sprite.destRect = new RectF(0, 0, cellSize, cellSize);
						puzzle[i][j].setLetter(letters[count++]);
					}
				}
			}
			
			for (int i = 0; i < cache.length; i++) {
				for (int j = 0; j < cache[0].length; j++) {
//					if (cache[i][j].letter != null) {
//						sis.putInt("cache" + i + j, cache[i][j].letter.letter);
//					} else {
//						sis.putInt("cache" + i + j, 0);
//					}
					int l = sis.getInt("cache" + i + j);
					if (l > 0) {
//						letters[count] = new Letter(Images.letterImages[l]);
						letters[count] = new Letter(l);
						letters[count].letter = l;
						letters[count].movable = sis.getBoolean("cacheletter" + i + j);
                        letters[count].loadLetterImage(cellSize);
//						letters[count].sprite.destRect = new RectF(0, 0, cellSize, cellSize);
						cache[i][j].setLetter(letters[count++]);
//						cache[i][j].letter.letter = l;
//						cache[i][j].letter.movable = sis.getBoolean("cacheletter" + i + j);
					}
				}
			}
			
			currentTime = sis.getLong("currentTime");
			minutes = sis.getInt("minutes");
			seconds = sis.getInt("seconds");
			
			checkPuzzle();
			
			initialized = false;
			//initialized = true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		/*loadSettings();
		setScreenSize(width, height);
		setLetterPositions();*/
		
//		if (Settings.soundOn) {
//			Sounds.startGameplayMusic();
//		}
	}

	@Override
	public String getName() {
		return name;
	}
}
