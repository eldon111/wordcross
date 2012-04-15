package com.skiron.wordcross.states;

import java.io.Serializable;

import com.skiron.wordcross.AdActivity;
import com.skiron.wordcross.App;
import com.skiron.wordcross.game.Letter;
import com.skiron.wordcross.game.Socket;
import com.skiron.wordcross.game.Sprite;
import com.skiron.wordcross.tools.FreeSettings;
import com.skiron.wordcross.tools.Images;
import com.skiron.wordcross.tools.PuzzleListener;
import com.skiron.wordcross.tools.PuzzleLoader;
import com.skiron.wordcross.tools.Settings;
import com.skiron.wordcross.tools.Sounds;
import com.emathias.data.Queue;
import com.skiron.wordcross.tools.ArcadeSettings;
import com.skiron.wordcross.tools.Stats;

import android.content.Intent;
import android.graphics.BlurMaskFilter;
import android.graphics.BlurMaskFilter.Blur;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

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
	transient Paint letterPaint;
	transient Paint finishPaint;
	transient Paint maskPaint;
	transient Paint blackMaskPaint;
	transient Paint flashMask;
	transient Matrix matrix;
	
	public Socket[][] puzzle;
	public Socket[][] cache;
	public Letter[] letters;
	
	private transient PuzzleListener listener;
	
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
	private int puzzleContX;
	private int puzzleContY;
	private int puzzleContWidth;
	private int puzzleContHeight;
	private int cacheContX;
	private int cacheContY;
	private int cacheContainerWidth;
	private int cacheContainerHeight;
	private int puzzleSize; // number of cells in each row/col
	private int puzzleX; // xpos of puzzle grid
	private int puzzleY; // ypos of puzzle grid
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
	private int cacheDim;
	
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
				
		int larger = Math.max(width, height);
		int smaller = Math.min(width, height);
		
		float actualRatio = (float)larger / (float)smaller;
		float correctRatio = (800f / 480f);
		if (actualRatio > correctRatio) { // longer
			if (width > height) {
				this.width = (int) (height * correctRatio);
				offsetX = (width - this.width) / 2;
			} else {
				this.height = (int) (width * correctRatio);
				offsetY = (height - this.height) / 2;
			}
		} else if (actualRatio < correctRatio) { // shorter
			if (width > height) {
				this.height = (int) (width / correctRatio);
				offsetY = (height - this.height) / 2;
			} else {
				this.width = (int) (height / correctRatio);
				offsetX = (width - this.width) / 2;
			}
		}
		
		larger = Math.max(this.width, this.height);
		smaller = Math.min(this.width, this.height);
		
		minDimension = smaller;
		
		// update font size based on screen size
		timerTextSize = smaller / 24;
		whitePaint.setTextSize(timerTextSize);
		
		/*
		 * this represents the portionof the puzzle background image
		 * that is the border around the puzzle, and should not be drawn
		 * over by letter cells
		 */
		puzzlePadding = (int) (smaller * puzzlePaddingPercentage);
		
		/*
		 * this isn't necessarily the width, but will always be the smaller
		 * of the two dimensions of the cache
		 */
		cacheDim = (int) (smaller * (2.0f / 3.0f));
		
		timerWidth = ((cacheDim * 7) / 16);
		float ratio = (float)timerWidth / (float)Images.timerHolder.getWidth();
		timerHeight = (int) (Images.timerHolder.getHeight() * ratio);
		
		timerTextSize = timerHeight / 3;
		whitePaint.setTextSize(timerTextSize);
		finishPaint.setTextSize(timerTextSize * 7 / 4);
		
		symmetricWidth = smaller * 1 / 3;
		ratio = (float)symmetricWidth / (float)Images.symmetricHolder.getWidth();
		symmetricHeight = (int) (Images.symmetricHolder.getHeight() * ratio);
		
		puzzleContX = puzzleContY = 0;
		puzzleContHeight = puzzleContWidth = minDimension;
		puzzleX = puzzlePadding + offsetX;
		puzzleY = puzzlePadding + offsetY;
		
		timerGear = new Sprite(Images.timerGear);
		timerGear.animate = true;
		
		timerHolder = new Sprite(Images.timerHolder);
		
		symmetricHolder = new Sprite(Images.symmetricHolder);
		
		symmetricX = (puzzleContWidth - symmetricWidth) / 2 + offsetX;
		symmetricY = puzzleContY + offsetY - (smaller / 60);
		symmetricTextX = symmetricX + symmetricWidth * 27 / 200;
		symmetricTextY = symmetricY + symmetricHeight * 37 / 60;
		
		completeIcon = new Sprite(Images.completeIcon);
		completeContinue = new Sprite(Images.completeContinue);
		completeNext = new Sprite(Images.completeNext);
		completeMenu = new Sprite(Images.completeMenu);
		statsHolder = new Sprite(Images.statsHolder);
		medalBronze = new Sprite(Images.medalBronze);
		medalSilver = new Sprite(Images.medalSilver);
		medalGold = new Sprite(Images.medalGold);
		
		puzzleBg = new Sprite(Images.puzzleBackground);
		puzzleBg.dstRect = new RectF(puzzleContX + offsetX, puzzleContY + offsetY,
				puzzleContX + offsetX + puzzleContWidth, puzzleContY + offsetY + puzzleContHeight);

		/*
		 * set container dimensions based on the now known screen
		 * width and height.  There are two different possibilties
		 * based on screen orientation.
		 */
		if (this.width > this.height) {
			bg = new Sprite(Images.gameBackground);
			bg.dstRect = new RectF(offsetX, offsetY, offsetX + this.width, offsetY + this.height);
			
			cacheBg = new Sprite(Images.cacheBackground);
			
			cacheContX = this.width - cacheDim;
			cacheContY = 0;
			
			cacheX = cacheContX; // this should be replaced once cellSize is known
			cacheY = puzzleY;
			
			cacheContainerHeight = smaller;
			cacheContainerWidth = cacheDim;
			
			timerX = cacheContX + (cacheDim - timerWidth) / 2;
			timerY = cacheContY - (smaller / 60);
			
			completeWidth = this.width * 3 / 4;
			completeX = (this.width - completeWidth) / 2;
			//completeY = (int) ((this.height - (completeWidth * 31 / 50)) / 3);
			completeY = offsetY + 10;
			
			completeIcon.dstRect = new RectF(completeX, completeY,
					completeX + completeWidth, completeY + (completeWidth * 31 / 50));
			
			int w = this.width / 2;
			int h = w / 2;
			statsHolder.dstRect.left = (this.width - w) / 2 + offsetX;
			statsHolder.dstRect.right = statsHolder.dstRect.left + w;
			statsHolder.dstRect.top = this.height - h + offsetY;
			statsHolder.dstRect.bottom = statsHolder.dstRect.top + h;
			
			w = w  * 1 / 3;
			medalBronze.dstRect.left = statsHolder.dstRect.right - (w * 5 / 4);
			medalSilver.dstRect.left = statsHolder.dstRect.right - (w * 5 / 4);
			medalGold.dstRect.left = statsHolder.dstRect.right - (w * 5 / 4);
			medalBronze.dstRect.top = statsHolder.dstRect.top + (h * 1 / 6);
			medalSilver.dstRect.top = statsHolder.dstRect.top + (h * 1 / 6);
			medalGold.dstRect.top = statsHolder.dstRect.top + (h * 1 / 6);
			medalBronze.dstRect.right = medalBronze.dstRect.left + w;
			medalSilver.dstRect.right = medalSilver.dstRect.left + w;
			medalGold.dstRect.right = medalGold.dstRect.left + w;
			medalBronze.dstRect.bottom = medalBronze.dstRect.top + w;
			medalSilver.dstRect.bottom = medalSilver.dstRect.top + w;
			medalGold.dstRect.bottom = medalGold.dstRect.top + w;
		} else {
			bg = new Sprite(Images.gameBackgroundVert);
			bg.dstRect = new RectF(offsetX, offsetY, offsetX + this.width, offsetY + this.height);
			
			cacheBg = new Sprite(Images.cacheBackgroundVert);
			
			cacheContX = 0;
			cacheContY = this.height - cacheDim;
			
			cacheX = puzzleX;
			cacheY = cacheContY; // this should be replaced once cellSize is known
			
			cacheContainerHeight = cacheDim;
			cacheContainerWidth = smaller;
			
			timerX = (smaller - timerWidth) / 2;
			timerY = cacheContY - (smaller / 16);
			
			completeWidth = this.width * 5 / 4;
			completeX = (this.width - completeWidth) / 2 + offsetX;
			//completeY = this.height / 10 + offsetY;
			completeY = offsetY + 10;
			
			completeIcon.dstRect = new RectF(completeX, completeY,
					completeX + completeWidth, completeY + (completeWidth * 31 / 50));
			
			int w = this.width * 5 / 6;
			int h = w / 2;
			statsHolder.dstRect.left = (this.width - w) / 2 + offsetX;
			statsHolder.dstRect.right = statsHolder.dstRect.left + w;
			statsHolder.dstRect.top = completeIcon.dstRect.bottom + 10;
			statsHolder.dstRect.bottom = statsHolder.dstRect.top + h;
			
			w = w  * 1 / 3;
			medalBronze.dstRect.left = statsHolder.dstRect.right - (w * 5 / 4);
			medalSilver.dstRect.left = statsHolder.dstRect.right - (w * 5 / 4);
			medalGold.dstRect.left = statsHolder.dstRect.right - (w * 5 / 4);
			medalBronze.dstRect.top = statsHolder.dstRect.top + (h * 1 / 6);
			medalSilver.dstRect.top = statsHolder.dstRect.top + (h * 1 / 6);
			medalGold.dstRect.top = statsHolder.dstRect.top + (h * 1 / 6);
			medalBronze.dstRect.right = medalBronze.dstRect.left + w;
			medalSilver.dstRect.right = medalSilver.dstRect.left + w;
			medalGold.dstRect.right = medalGold.dstRect.left + w;
			medalBronze.dstRect.bottom = medalBronze.dstRect.top + w;
			medalSilver.dstRect.bottom = medalSilver.dstRect.top + w;
			medalGold.dstRect.bottom = medalGold.dstRect.top + w;
		}
		
		cacheBg.dstRect = new RectF(cacheContX + offsetX, cacheContY + offsetY,
				cacheContX + offsetX + cacheContainerWidth, cacheContY + offsetY + cacheContainerHeight);
		
		timerGear.dstRect = new RectF(timerX + offsetX, timerY + offsetY,
				timerX + timerHeight + offsetX, timerY + timerHeight + offsetY);
		
		timerHolder.dstRect = new RectF(timerX + offsetX, timerY + offsetY,
				timerX + timerWidth + offsetX, timerY + timerHeight + offsetY);
		
		timerTextX = timerX + (timerWidth * 23 / 48);
		timerTextY = timerY + (timerHeight * 15 / 24);
		
		symmetricHolder.dstRect = new RectF(symmetricX, symmetricY,
				symmetricX + symmetricWidth, symmetricY + symmetricHeight);
		
		//int completeIconSize = this.width / 4;
		int completeIconSize = smaller * 2 / 5;
		completeNext.dstRect = new RectF(this.width + offsetX - completeIconSize,
				this.height + offsetY - completeIconSize,
				this.width + offsetX, this.height + offsetY);
		completeMenu.dstRect = new RectF(offsetX, this.height + offsetY - completeIconSize,
				offsetX + completeIconSize, this.height + offsetY);
	}
	
	private void loadSettings() {
		/*
		 * grab puzzle settings
		 */
		puzzleSize = Settings.puzzleSize;
		removePercent = Settings.removePercent;
		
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
		for (int i = 0; i < letters.length; i++) {
			letters[i] = new Letter(null);
		}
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
			PuzzleLoader.loadPuzzle(letters, Settings.symmetric);
			
			Log.d("puzzler","puzzle loaded from file.");
			
			// function that chooses cache size based on factors
			// like difficulty rating and puzzle size
			determineCacheSize();
			
			Log.d("puzzler","cache size determined: " + cacheSize);
			
			// set letter sizes
			for (Letter l : letters) {
				l.dstRect = new RectF(0, 0, cellSize, cellSize);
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
			Stats.addGamePlayed();
			
			bt = Stats.getProgress(puzzleSize).getLevel(Settings.currentLevel).getBestTime();
			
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
		
		if (Settings.soundOn) {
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
		
		//dstRect = new RectF(0, 0, cellSize, cellSize);
		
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
				puzzle[i][j].dstRect = new RectF(puzzleX + (cellSize * j), puzzleY + (cellSize * i),
						puzzleX + (cellSize * j) + cellSize, puzzleY + (cellSize * i) + cellSize);
				//puzzle[i][j].size = cellSize;
				puzzle[i][j].setLetter(puzzle[i][j].letter);
			}
		}
		
		//Queue<Letter> cachedLetters = new Queue<Letter>();
		if (width > height) {
			cacheX = cacheContX + ((width - cacheContX) - (cellSize * cacheWidth)) / 2 + puzzleSize;
			cacheY = puzzleY;
			for (int i = 0; i < cache.length; i++) {
				for (int j = 0; j < cache[0].length; j++) {
					/*cache[i][j].x = cacheX + (cellSize * i);
					cache[i][j].y = cacheY + (cellSize * j);
					cache[i][j].size = cellSize;*/
					cache[i][j].dstRect = new RectF(cacheX + (cellSize * i), cacheY + (cellSize * j),
							cacheX + (cellSize * i) + cellSize, cacheY + (cellSize * j) + cellSize);
					cache[i][j].setLetter(cache[i][j].letter);
					//if (cache[i][j].letter != null)
						//cachedLetters.push(cache[i][j].letter);
				}
			}
		} else {
			cacheX = puzzleX;
			cacheY = cacheContY + ((height - cacheContY) - (cellSize * cacheWidth)) / 2 + puzzleSize;
			for (int i = 0; i < cache[0].length; i++) {
				for (int j = 0; j < cache.length; j++) {
					/*cache[j][i].x = cacheX + (cellSize * i);
					cache[j][i].y = cacheY + (cellSize * j);
					cache[j][i].size = cellSize;*/
					
					cache[j][i].dstRect = new RectF(cacheX + (cellSize * i), cacheY + (cellSize * j),
							cacheX + (cellSize * i) + cellSize, cacheY + (cellSize * j) + cellSize);
					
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
				continue;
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
		letterPaint = new Paint();
		//letterPaint.setAntiAlias(true);
		letterPaint.setFilterBitmap(true);
		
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
				l.update(elapsedTime);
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
			if (puzzle == null || state == STATE_NEW) {
				initSockets();
			}
			setLetterPositions();
			newGame();
			initialized = true;
		}
		
		if (state == STATE_NEW) // vars not ready for drawing yet
			return;
		
		// clear screen
		c.drawPaint(blackPaint);
		
		/*dstRect.left = 0;
		dstRect.top = 0;
		dstRect.right = width;
		dstRect.bottom = height;*/
		
		// draw game and cache backgrounds, which can change with screen
		// orientation change
		//if (width > height) {
			//dstRect.offset(offsetX, offsetY);
		c.drawBitmap(bg.getImage(), null, bg.dstRect, null);
		
		if (flashCount > 0 && flashCount % 2 == 1) {
			c.drawPaint(flashMask);
			flashCount--;
		} else {
			if (flashCount > 0)
				flashCount--;
		}
			
			// want the timer gear to be under the cache
			c.save();
			c.rotate(timerRotatePercent,
					(timerGear.dstRect.left + timerGear.dstRect.right) / 2,
					(timerGear.dstRect.top + timerGear.dstRect.bottom) / 2);
			c.drawBitmap(timerGear.getImage(), null, timerGear.dstRect, letterPaint);
			c.restore();
						
			/*dstRect.left = cacheContX;
			dstRect.top = cacheContY;
			dstRect.right = cacheContX + cacheDim;
			dstRect.bottom = cacheContY + minDimension;
			dstRect.offset(offsetX, offsetY);*/
			c.drawBitmap(cacheBg.getImage(), null, cacheBg.dstRect, null);
		/*} else {
			//dstRect.offset(offsetX, offsetY);
			c.drawBitmap(bg.getImage(), null, bg.dstRect, null);
			
			// want the timer gear to be under the cache
			c.drawBitmap(timerGear.getImage(), null, timerGear.dstRect, letterPaint);
			
			int offset = (height - width) / 2;
			c.save();
			
			c.rotate(90, width / 2f, height / 2f);
			
			dstRect.left = cacheContY - offset;
			dstRect.top = cacheContX + offset;
			dstRect.right = dstRect.left + cacheDim;
			dstRect.bottom = dstRect.top + minDimension;
			dstRect.offset(offsetY, -offsetX);
			c.drawBitmap(Images.cacheBackground, null, dstRect, null);
			
			c.restore();
		}*/
		
		//draw puzzle background which will always be the same
		/*dstRect.left = puzzleContX;
		dstRect.top = puzzleContY;
		dstRect.right = dstRect.left + puzzleContWidth;
		dstRect.bottom = dstRect.top + puzzleContHeight;
		dstRect.offset(offsetX, offsetY);*/
		c.drawBitmap(puzzleBg.getImage(), null, puzzleBg.dstRect, null);
		
		// draw puzzle sockets
		for (int i = 0; i < puzzleSize; i++) {
			for (int j = 0; j < puzzleSize; j++) {
				/*dstRect.left = puzzle[i][j].x;
				dstRect.top = puzzle[i][j].y;
				dstRect.right = dstRect.left + cellSize;
				dstRect.bottom = dstRect.top + cellSize;
				dstRect.offset(offsetX, offsetY);*/
				
				c.drawBitmap(Images.puzzleSocket, null, puzzle[i][j].dstRect, letterPaint);
			}	
		}
		
		// draw cache sockets
		for (int i = 0; i < cacheWidth; i++) {
			for (int j = 0; j < puzzleSize; j++) {
				/*dstRect.left = cache[i][j].x;
				dstRect.top = cache[i][j].y;
				dstRect.right = dstRect.left + cellSize;
				dstRect.bottom = dstRect.top + cellSize;
				dstRect.offset(offsetX, offsetY);*/
				
				c.drawBitmap(Images.cacheSocket, null, cache[i][j].dstRect, letterPaint);
			}
		}
		
		// draw timer
		/*dstRect.left = timerX;
		dstRect.top = timerY;
		dstRect.right = timerX + timerWidth;
		dstRect.bottom = timerY + timerHeight;
		dstRect.offset(offsetX, offsetY);*/
		c.drawBitmap(timerHolder.getImage(), null, timerHolder.dstRect, letterPaint);
		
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
		c.drawBitmap(symmetricHolder.getImage(), null, symmetricHolder.dstRect, letterPaint);
		if (Settings.symmetric)
			c.drawText("Symmetric", symmetricTextX, symmetricTextY, whitePaint);
		else
			c.drawText("Non-Symmetric", symmetricTextX, symmetricTextY, whitePaint);
		
		// draw letters, making sure the moving letters are drawn on top
		Queue<Letter> movingLetters = new Queue<Letter>();
		Queue<Letter> movableLetters = new Queue<Letter>();
		for (int i = 0; i < letters.length; i++) {
			if (letters[i].isMoving) {
				movingLetters.push(letters[i]);
			} else if (letters[i].movable) {
				movableLetters.push(letters[i]);
			} else {
				drawLetter(letters[i], c);
			}
		}
		while (movableLetters.size() != 0) {
			drawLetter(movableLetters.pop(), c);
		}
		while (movingLetters.size() != 0) {
			drawLetter(movingLetters.pop(), c);
		}
		
		if (state == STATE_FINISHING && showPuzzleTimer >= SHOW_PUZZLE_TIME) {
			c.drawPaint(blackMaskPaint);
			c.drawBitmap(completeIcon.getImage(), null, completeIcon.dstRect, letterPaint);
			
			c.drawBitmap(statsHolder.getImage(), null, statsHolder.dstRect, letterPaint);
			
			// draw stats
			String s = "" + seconds;
			if (seconds < 10)
				s = "0" + s;
			c.drawText("Time: "+minutes+":"+s, statsHolder.dstRect.left + timerTextSize * 2,
					statsHolder.dstRect.top + timerTextSize * 7 / 2, finishPaint);
			c.drawText("Moves: "+Stats.gameMoves, statsHolder.dstRect.left + timerTextSize * 2,
					statsHolder.dstRect.top + timerTextSize * 11 / 2, finishPaint);
			
			if (name.equals("StateArcade")) {
				if ((seconds + (minutes * 60)) <= ArcadeSettings.getCategory(Settings.puzzleSize).getLevel(Settings.currentLevel).goldTime) {
					c.drawBitmap(medalGold.getImage(), null, medalGold.dstRect, letterPaint);
					//long bt = Stats.getProgress(puzzleSize).getLevel(Settings.currentLevel).getBestTime();
					String bts = "" + (bt / 60) + ":" + (bt % 60);
					if (seconds + (minutes * 60) < bt) {
						c.drawText("New Record!",
								statsHolder.dstRect.left + timerTextSize * 2,
								statsHolder.dstRect.top + timerTextSize * 33 / 4, finishPaint);
					} else {
						c.drawText("Best time:",
								statsHolder.dstRect.left + timerTextSize * 2,
								statsHolder.dstRect.top + timerTextSize * 15 / 2, finishPaint);
						c.drawText(bts,
								statsHolder.dstRect.left + timerTextSize * 2,
								statsHolder.dstRect.top + timerTextSize * 18 / 2, finishPaint);
					}
				} else if ((seconds + (minutes * 60)) <= ArcadeSettings.getCategory(Settings.puzzleSize).getLevel(Settings.currentLevel).silverTime) {
					c.drawBitmap(medalSilver.getImage(), null, medalSilver.dstRect, letterPaint);
					long gt = ArcadeSettings.getCategory(puzzleSize).getLevel(Settings.currentLevel).goldTime;
					String gts = "" + (gt / 60) + ":" + (gt % 60);
					c.drawText("Time for",
							statsHolder.dstRect.left + timerTextSize * 2,
							statsHolder.dstRect.top + timerTextSize * 15 / 2, finishPaint);
					c.drawText("gold: " + gts,
							statsHolder.dstRect.left + timerTextSize * 2,
							statsHolder.dstRect.top + timerTextSize * 18 / 2, finishPaint);
				} else {
					c.drawBitmap(medalBronze.getImage(), null, medalBronze.dstRect, letterPaint);
					long st = ArcadeSettings.getCategory(puzzleSize).getLevel(Settings.currentLevel).silverTime;
					String sts = "" + (st / 60) + ":" + (st % 60);
					c.drawText("Time for",
							statsHolder.dstRect.left + timerTextSize * 2,
							statsHolder.dstRect.top + timerTextSize * 15 / 2, finishPaint);
					c.drawText("silver: " + sts,
							statsHolder.dstRect.left + timerTextSize * 2,
							statsHolder.dstRect.top + timerTextSize * 18 / 2, finishPaint);
				}
			}
			
			if (name.equals("StateFree")) {
				c.drawBitmap(completeNext.getImage(), null, completeNext.dstRect, letterPaint);
			} else {
				c.drawBitmap(completeContinue.getImage(), null, completeNext.dstRect, letterPaint);
			}
			c.drawBitmap(completeMenu.getImage(), null, completeMenu.dstRect, letterPaint);
		}
	}
	
	private void drawLetter(Letter letter, Canvas c) {
		if (!letter.movable) {
			c.drawBitmap(Images.fixed, null, letter.dstRect, letterPaint);
		} else {
			if (source != null && source.letter == letter) {
				c.drawCircle(
						letter.dstRect.left + (cellSize / 2),
						letter.dstRect.top + (cellSize / 2),
						cellSize / 1.8f,
						maskPaint);
			}
			if (letter.rowComplete && letter.colComplete &&
					letter.rowCorrect ^ letter.colCorrect) {
				c.drawBitmap(Images.movablePartial, null, letter.dstRect, letterPaint);
			} else if (letter.rowCorrect || letter.colCorrect) {
				c.drawBitmap(Images.movableCorrect, null, letter.dstRect, letterPaint);
			} else {
				c.drawBitmap(Images.movableIncorrect, null, letter.dstRect, letterPaint);
			}
		}
		c.drawBitmap(Images.letterImages[letter.letter], null, letter.dstRect, letterPaint);
	}
	
	public void onTouch(MotionEvent event) {
		int x = (int)event.getX();
		int y = (int)event.getY();
		
		Socket touched = null;
		
		Log.v("puzzler","game got touch: ["+x+","+y+"]");
		
		if (state == STATE_FINISHING) {
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				if (completeNext.contains(x, y)) {
					if (Settings.soundOn) {
						Sounds.playButton();
					}
					
					// if this is freeplay, choose new random settings and
					// start new puzzle
					if (name.equals("StateFree")) {
						Settings.puzzleSize = FreeSettings.getPuzzleSize();
						Settings.removePercent = FreeSettings.getRemovePercent();
						Settings.symmetric = FreeSettings.getSymmetric();
						
						//state = STATE_NEW;
						//initialized = false;
						start();
					} else {
						state = STATE_COMPLETE;
					}
				} else if (completeMenu.contains(x, y)) {
					if (Settings.soundOn) {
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
			
			Log.v("puzzler", "dx: " + Math.abs(startX - x));
			Log.v("puzzler", "dy: " + Math.abs(startY - y));
			
			touched = findSocketAt(x, y);
			
			if (touched == null) {
				// this means an error sound should be played
				if (source != null) {
					if (Settings.soundOn)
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
					dragOffsetX = (source.dstRect.left - x);
					dragOffsetY = (source.dstRect.top - y);
					Log.v("puzzler","source set");
					
					if (Settings.soundOn)
						Sounds.playTileSelect();
				}
			} else {
				target = touched;
				
				Socket s = source;
				Socket t = target;
				source = target = null;
				
				if (Settings.soundOn)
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
			
			source.letter.dstRect.offsetTo(x + dragOffsetX, y + dragOffsetY);
			/*source.letter.x = x + dragOffsetX;
			source.letter.y = y + dragOffsetY;*/
		}
		
		if (event.getAction() == MotionEvent.ACTION_UP) {
			if (!dragged)
				return;
			
			dragged = false;
			source.letter.isMoving = false;
			
			if (source == null || source.letter == null) {
				if (Settings.soundOn)
					Sounds.playTileError();
				
				return;
			}
				
			// find socket at center point of dragged letter
			touched = findSocketAt(source.letter.dstRect.left + (cellSize / 2),
					source.letter.dstRect.top + (cellSize / 2));
			
			if (touched == null || touched == source) {
				source.setLetter(source.letter);
				source = target = null;
				
				if (Settings.soundOn)
					Sounds.playTileError();
			} else {
				target = touched;
				
				if (Settings.soundOn)
					Sounds.playTileDrop();
				
				swapLetters(source, target);
				source = target = null;
			}
			
			return;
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
				
					if (puzzle[i][j].letter.movable == false)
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
				
					if (cache[i][j].letter.movable == false)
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
		for (int i = 0; i < letters.length; i++) {
			letters[i].correct = false;
			letters[i].rowCorrect = false;
			letters[i].colCorrect = false;
			letters[i].colComplete = false;
			letters[i].rowComplete = false;
		}

		boolean rowComplete = true;
		boolean colComplete = true;
		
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
			
			Stats.addGameFinished();
			
			Sounds.stopLoopingMusic();
			
			if (Settings.soundOn) {	
				Sounds.playPuzzleComplete();
			}
			
			if (listener != null)
				listener.onPuzzleSolved();
			
			if (getName().equals("StateArcade")) {
				int s = Settings.puzzleSize;
				int l = Settings.currentLevel;
				long t = minutes * 60 + seconds;
				Stats.getProgress(s).getLevel(l).completeNewPuzzle();
				
				if (t < Stats.getProgress(s).getLevel(l).getBestTime() ||
						Stats.getProgress(s).getLevel(l).getBestTime() == 0) {
					Stats.getProgress(s).getLevel(l).setBestTime(t);
				}
				
				if (Stats.getProgress(s).getLevel(l).isLevelComplete()) {
					if (l < ArcadeSettings.getCategory(s).numOfLevels) {
						Stats.getProgress(s).getLevel(++l).setLocked(false);
					}
				}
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
	
	public void addPuzzleListener(PuzzleListener l) {
		listener = l;
	}
	
	public void resetPuzzle() {
		Sounds.stopLoopingMusic();
		
		skipLetterUpdate = true;
		
		Letter[] l = new Letter[cacheSize];
		
		/*
		 * grab all letters that are movable
		 */
		int cachePos = 0;
		for (int i = 0; i < letters.length; i++) {
			if (letters[i].movable) {
				letters[i].colComplete = false;
				letters[i].colCorrect = false;
				letters[i].rowComplete = false;
				letters[i].rowCorrect = false;
				l[cachePos++] = letters[i];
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
		for (int i = 0; i < puzzle.length; i++) {
			for (int j = 0; j < puzzle[0].length; j++) {
				if (puzzle[i][j].letter != null && puzzle[i][j].letter.movable)
					puzzle[i][j].setLetter(null);
			}
		}
		
		if (Settings.soundOn)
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
		
		/*
		 * only count for ad display when freeplaying
		 */
		if (name.equals("StateFree")) {
			if (++puzzleCount > 3) {
				Intent myIntent = new Intent(App.getContext(), AdActivity.class);
				myIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				App.getContext().startActivity(myIntent);
				puzzleCount = 0;
			}
		}
		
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
						letters[count] = new Letter(Images.letterImages[l]);
						letters[count].letter = l;
						letters[count].movable = sis.getBoolean("puzzleletter" + i + j);
						letters[count].dstRect = new RectF(0, 0, cellSize, cellSize);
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
						letters[count] = new Letter(Images.letterImages[l]);
						letters[count].letter = l;
						letters[count].movable = sis.getBoolean("cacheletter" + i + j);
						letters[count].dstRect = new RectF(0, 0, cellSize, cellSize);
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
