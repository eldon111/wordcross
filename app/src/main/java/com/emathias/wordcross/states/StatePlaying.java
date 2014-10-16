package com.emathias.wordcross.states;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.BlurMaskFilter.Blur;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

import com.emathias.wordcross.game.Letter;
import com.emathias.wordcross.game.Socket;
import com.emathias.wordcross.game.Sprite;
import com.emathias.wordcross.data.Images;
import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.data.Prefs;
import com.emathias.wordcross.data.Puzzles;
import com.emathias.wordcross.data.Sounds;
import com.emathias.wordcross.data.Stats;

import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

public abstract class StatePlaying extends State implements Serializable, Storable {
	static final long serialVersionUID = -642666962407791884L;
	
	boolean initialized = false;
	
	public int state;
	public static final int STATE_NEW = 0; // just created
	public static final int STATE_PLAYING = 1; // now ready to run
	public static final int STATE_MOVING = 2;
	public static final int STATE_COMPLETE = 3;
	public static final int STATE_FINISHING = 4;
	
	transient Paint blackPaint;
	transient Paint whitePaint;
	transient Paint finishPaint;
	transient Paint maskPaint;
	transient Paint blackMaskPaint;
	transient Paint flashMask;

	Socket[][] puzzle;
	Socket[][] cache;
	Letter[] letters;
    Map<Integer, Bitmap> letterImages;
	
	// these are for moving cells from one place to another
	Socket source;
	Socket target;
	float dragOffsetX;
	float dragOffsetY;
	boolean dragged = false;
	
	// these are for detecting amount of movement on screen touch
	int startX = -1;
	int startY = -1;
	
	/*
	 * variables for puzzle size and position
	 */
	int width; // width of screen
	int height; // height of screen
//	int minDimension; // the smaller of width and height
	int puzzleContainerSize;
	int cacheContX;
	int cacheContY;
	int cacheX;
	int cacheY;
//	int cacheWidth; // the width of the cache in sockets
	int cellSize; // dimension of each letterNum
//	int cacheSize; // total number of letters starting in cache

    float timerRotatePercent = 0;
	static final float TIMER_DEGREES_PER_SECOND = 20f;

    int timerTextX;
	int timerTextY;
	int symmetricTextX;
	int symmetricTextY;

    // the percentage is based on the bitmap, so we need a hard coded number
	static final float puzzlePaddingPercentage = .12f;
	int puzzlePadding;
	int cacheMinDimension;
	
	int seconds;
	int minutes;
	long currentTime = 0;
	int timerTextSize;
	
	Sprite bg;

	Sprite timerGear;
	Sprite timerHolder;

	Sprite completeIcon;
	Sprite completeNext;
	Sprite completeMenu;
	Sprite statsHolder;
	Sprite medalBronze;
	Sprite medalSilver;
	Sprite medalGold;

    Bitmap letterFixed;
    Bitmap letterCorrect;
    Bitmap letterIncorrect;
    Bitmap letterPartial;

    Matrix timerMatrix = new Matrix();

	String name = "StatePlaying";
	
	boolean skipLetterUpdate = false;
	
	long showPuzzleTimer;
	static final long SHOW_PUZZLE_TIME = 1600;
	
	int flashCount = 0;
	static final int FLASH_COUNT = 12;
	
//	long bt; // to store current best time at puzzle start

    int currentPuzzleSize;
    int currentPuzzleRemoveCount;
    boolean currentPuzzleSymmetric;

	public StatePlaying(StateChangeListener listener) {
        super(listener);
		state = STATE_NEW;
		setPaints();
	}
	
	/**
	 * this method must be called from an activity when the screen is
	 * ready to draw, so we can get the actual screen dimensions in pixels
	 * @param width Screen width in pixels
	 * @param height Screen height in pixels
	 */
	public void initGame(int width, int height) {
		this.width = width;
		this.height = height;
				
		int minDimension = Math.min(width, height);
		
		/*
		 * this represents the portionof the puzzle background image
		 * that is the border around the puzzle, and should not be drawn
		 * over by letterNum cells
		 */
		puzzlePadding = (int) (minDimension * puzzlePaddingPercentage);

        puzzleContainerSize = minDimension;
        cellSize = (puzzleContainerSize - (2 * puzzlePadding)) / currentPuzzleSize;
//        for (Letter l : letters) {
//            l.loadLetterImage(cellSize);
//        }

        letterFixed = Images.getAssetImage("fixed.png", cellSize);
        letterCorrect = Images.getAssetImage("movablecorrect.png", cellSize);
        letterIncorrect = Images.getAssetImage("movableincorrect.png", cellSize);
        letterPartial = Images.getAssetImage("movablepartial.png", cellSize);

		/*
		 * this isn't necessarily the width, but will always be the smaller
		 * of the two dimensions of the cache
		 */
		cacheMinDimension = (minDimension * 2 / 3);

        int timerWidth = (cacheMinDimension * 7 / 16);
        int timerHeight = timerWidth * 3 / 8;

		timerTextSize = timerHeight / 3;
		whitePaint.setTextSize(timerTextSize);
		finishPaint.setTextSize(timerTextSize * 7 / 4);

        int symmetricWidth = minDimension / 3;
        int symmetricHeight = symmetricWidth * 3 / 10;

        symmetricTextX = (puzzleContainerSize - symmetricWidth) / 2 + (symmetricWidth * 27 / 200);
        symmetricTextY = (-minDimension / 60) + (symmetricHeight * 37 / 60);

		/*
		 * set container dimensions based on the now known screen
		 * width and height.  There are two different possibilties
		 * based on screen orientation.
		 */
        int timerX;
        int timerY;
        if (width > height) {
			bg = new Sprite(Images.getAssetImage("gamebackground.jpg", width, height), 0, 0);

			cacheContX = width - cacheMinDimension;
			cacheContY = 0;
			
//			cacheX = cacheContX; // this should be replaced once cellSize is known
            cacheX = cacheContX + ((width - cacheContX) - (cellSize * getCacheWidth())) / 2 + currentPuzzleSize;
			cacheY = puzzlePadding;
			
            timerGear = new Sprite(Images.getAssetImage("timergear.png", timerHeight),
                    cacheContX + (cacheMinDimension - timerWidth) / 2,
                    cacheContY - (minDimension / 60));
			timerX = cacheContX + (cacheMinDimension - timerWidth) / 2;
			timerY = cacheContY - (minDimension / 60);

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
            bg = new Sprite(Images.getAssetImage("gamebackgroundvert.jpg", width, height), 0, 0);

			cacheContX = 0;
			cacheContY = this.height - cacheMinDimension;
			
			cacheX = puzzlePadding;
            cacheY = cacheContY + ((height - cacheContY) - (cellSize * getCacheWidth())) / 2 + (cacheMinDimension * 3 / 160);
//			cacheY = cacheContY; // this should be replaced once cellSize is known
			
            timerGear = new Sprite(Images.getAssetImage("timergear.png", timerHeight),
                    (minDimension - timerWidth) / 2,
                    cacheContY - (minDimension / 16));
			timerX = (minDimension - timerWidth) / 2;
			timerY = cacheContY - (minDimension / 16);
			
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

        // draw the sockets onto the background
//        Bitmap puzzleSocket = Images.getAssetImage("puzzlesocket.png", cellSize);
//        Bitmap cacheSocket = Images.getAssetImage("cachesocket.png", cellSize);
//        Canvas c = new Canvas(bg.getImage());
//        for (int i = 0; i < currentPuzzleSize; i++) {
//            for (int j = 0; j < currentPuzzleSize; j++) {
//                c.drawBitmap(puzzleSocket, puzzlePadding + (cellSize * j), puzzlePadding + (cellSize * i), null);
//            }
//        }
//        for (int i = 0; i < cache.length; i++) {
//            for (int j = 0; j < cache[0].length; j++) {
//                c.drawBitmap(cacheSocket, cacheX + (cellSize * i), cacheY + (cellSize * j), null);
//            }
//        }

        timerHolder = new Sprite(Images.getAssetImage("timerholder.png", timerWidth, timerHeight),
                timerX, timerY);

		timerTextX = timerX + (timerWidth * 23 / 48);
		timerTextY = timerY + (timerHeight * 15 / 24);

		int completeIconSize = minDimension * 2 / 5;
        completeNext = new Sprite(Images.getAssetImage(completeNextImageName(), completeIconSize, completeIconSize),
                width - completeIconSize, height - completeIconSize);
        completeMenu = new Sprite(Images.getAssetImage("winmenu.png", completeIconSize, completeIconSize),
                0, height - completeIconSize);

        initSockets();
        initPuzzle();
	}
	
    abstract String completeNextImageName();

    private void initPuzzle() {
//        initSockets();

        letters = Puzzles.loadPuzzle(currentPuzzleSize, currentPuzzleSymmetric);
        letterImages = new HashMap<>();

        // load all letters into puzzle sockets
        for (int i = 0; i < currentPuzzleSize; i++) {
            for (int j = 0; j < currentPuzzleSize; j++) {
                int l = letters[(currentPuzzleSize * i) + j].letterNum;
                if (letterImages.get(l) == null) {
                    letterImages.put(l, Images.getLetterImage(l, cellSize));
                }
                letters[(currentPuzzleSize * i) + j].setPosition(new RectF(0, 0, cellSize, cellSize));
                puzzle[i][j].setLetter(letters[(currentPuzzleSize * i) + j]);
            }
        }

        // remove some letters from the puzzle into the cache
        // these will be the movable letters
        removePuzzleLetters();

        Stats.resetGameMoves();
        Stats.addGamePlayed();

        currentTime = 0;

        if (Prefs.getBoolean(Keys.SOUND_ON)) {
            Sounds.playPuzzleStart();
            Sounds.startGameplayMusic();
        }
    }
	
	private void initSockets() {
        Bitmap puzzleSocket = Images.getAssetImage("puzzlesocket.png", cellSize);
        Bitmap cacheSocket = Images.getAssetImage("cachesocket.png", cellSize);
        Canvas c = new Canvas(bg.getImage());

		puzzle = new Socket[currentPuzzleSize][currentPuzzleSize];
		for (int i = 0; i < currentPuzzleSize; i++) {
			for (int j = 0; j < currentPuzzleSize; j++) {
                int x = puzzlePadding + (cellSize * j);
                int y = puzzlePadding + (cellSize * i);
                RectF position = new RectF(x, y, x + cellSize, y + cellSize);
				puzzle[i][j] = new Socket(position);
                c.drawBitmap(puzzleSocket, puzzlePadding + (cellSize * j), puzzlePadding + (cellSize * i), null);
			}
		}

        if (width > height) {
            cache = new Socket[getCacheWidth()][currentPuzzleSize];
        } else {
            cache = new Socket[currentPuzzleSize][getCacheWidth()];
        }
		for (int i = 0; i < cache.length; i++) {
			for (int j = 0; j < cache[0].length; j++) {
                int x = cacheX + (cellSize * i);
                int y = cacheY + (cellSize * j);
                RectF position = new RectF(x, y, x + cellSize, y + cellSize);
				cache[i][j] = new Socket(position);
                c.drawBitmap(cacheSocket, cacheX + (cellSize * i), cacheY + (cellSize * j), null);
			}
		}
	}
	
	/**
	 * Start a new game with specified puzzle size and difficulty.
	 * This method will reset everything and load a new random puzzle.
	 */
	//public void newGame(int currentPuzzleSize, int difficulty) {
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
//			letters = Puzzles.loadPuzzle(currentPuzzleSize, currentPuzzleSymmetric);
			
			Log.d("puzzler","puzzle loaded from file.");
			
			// function that chooses cache size based on factors
			// like difficulty rating and puzzle size
//			getCacheSize();
			
//			Log.d("puzzler","cache size determined: " + getCacheSize());
			
			// set letterNum sizes
//			for (Letter l : letters) {
//                l.loadLetterImage(cellSize);
////				l.destRect = new RectF(0, 0, cellSize, cellSize);
//			}
			
			// sets letters in puzzle sockets
//			for (int i = 0; i < currentPuzzleSize; i++) {
//				for (int j = 0; j < currentPuzzleSize; j++) {
//					puzzle[i][j].setLetter(letters[(currentPuzzleSize * i) + j]);
//					/*letters[(currentPuzzleSize * i) + j].x = puzzle[i][j].x;
//					letters[(currentPuzzleSize * i) + j].y = puzzle[i][j].y;
//					letters[(currentPuzzleSize * i) + j].targetX = -1;
//					letters[(currentPuzzleSize * i) + j].targetY = -1;*/
//				}
//			}
			
			// remove random letters from puzzle into the cache
//			removePuzzleLetters();
			
//			Log.d("puzzler","letters removed to cache.");
			
//			currentTime = 0;
			
//			Stats.resetGameMoves();
//            Stats.addGamePlayed();
//            Data.saveArcadeLevels();

//			bt = Stats.getProgress(currentPuzzleSize).getLevelByNum(Data.currentLevel).getBestTime();
//			bt = arcadeLevels.getCategory(currentPuzzleSize).levels.get(Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL)).bestTime;

			/*if (name.equals("StatePlayingArcade") && !adDisplayed) {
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
		
//		if (Prefs.getBoolean(Keys.SOUND_ON)) {
//			Sounds.playPuzzleStart();
//			Sounds.startGameplayMusic();
//		}
	}
	
//	private void setLetterPositions() {
//		/*
//		 * Set letter size and positions based on puzzle size and container
//		 * dimensions.  The puzzle container should be square with equal
//		 * padding areas on all sides, making letterNum sizing easy.
//		 */
////		cellSize = (puzzleContainerSize - (2 * puzzlePadding)) / currentPuzzleSize;
////        letterFixed = new Sprite(Images.getAssetImage("fixed.png", cellSize));
////        letterCorrect = new Sprite(Images.getAssetImage("movablecorrect.png", cellSize));
////        letterIncorrect = new Sprite(Images.getAssetImage("movableincorrect.png", cellSize));
////        letterPartial = new Sprite(Images.getAssetImage("movablepartial.png", cellSize));
////
////        puzzleSocket = Images.getAssetImage("puzzlesocket.png", cellSize);
////        cacheSocket = Images.getAssetImage("cachesocket.png", cellSize);
//
//		//destRect = new RectF(0, 0, cellSize, cellSize);
//
//		/*
//		 *  set the positions of each letter in both puzzle and cache.
//		 *  These will be used mainly for detecting screen touches.  This
//		 *  needs to be done every time the orientation changes because
//		 *  of differences in the positions of the containers
//		 */
//		for (int i = 0; i < currentPuzzleSize; i++) {
//			for (int j = 0; j < currentPuzzleSize; j++) {
//				/*puzzle[i][j].x = puzzleX + (cellSize * j);
//				puzzle[i][j].y = puzzleY + (cellSize * i);*/
//                puzzle[i][j].sprite = new Sprite(puzzleSocket, puzzlePadding + (cellSize * j), puzzlePadding + (cellSize * i));
////				puzzle[i][j].dstRect = new RectF(puzzlePadding + (cellSize * j), puzzlePadding + (cellSize * i),
////                        puzzlePadding + (cellSize * j) + cellSize, puzzlePadding + (cellSize * i) + cellSize);
//				//puzzle[i][j].size = cellSize;
//				puzzle[i][j].setLetter(puzzle[i][j].getLetter());
//			}
//		}
//
//		//Queue<Letter> cachedLetters = new Queue<Letter>();
//		if (width > height) {
//			cacheX = cacheContX + ((width - cacheContX) - (cellSize * getCacheWidth())) / 2 + currentPuzzleSize;
//			cacheY = puzzlePadding;
//			for (int i = 0; i < cache.length; i++) {
//				for (int j = 0; j < cache[0].length; j++) {
//					/*cache[i][j].x = cacheX + (cellSize * i);
//					cache[i][j].y = cacheY + (cellSize * j);
//					cache[i][j].size = cellSize;*/
//                    cache[i][j].sprite = new Sprite(cacheSocket, cacheX + (cellSize * i), cacheY + (cellSize * j));
////					cache[i][j].dstRect = new RectF(cacheX + (cellSize * i), cacheY + (cellSize * j),
////							cacheX + (cellSize * i) + cellSize, cacheY + (cellSize * j) + cellSize);
//					cache[i][j].setLetter(cache[i][j].getLetter());
//					//if (cache[i][j].letterNum != null)
//						//cachedLetters.push(cache[i][j].letterNum);
//				}
//			}
//		} else {
//			cacheX = puzzlePadding;
//			cacheY = cacheContY + ((height - cacheContY) - (cellSize * getCacheWidth())) / 2 + (cacheMinDimension * 3 / 160); // + currentPuzzleSize;
//			for (int i = 0; i < cache[0].length; i++) {
//				for (int j = 0; j < cache.length; j++) {
//					/*cache[j][i].x = cacheX + (cellSize * i);
//					cache[j][i].y = cacheY + (cellSize * j);
//					cache[j][i].size = cellSize;*/
//
//                    cache[j][i].sprite = new Sprite(cacheSocket, cacheX + (cellSize * i), cacheY + (cellSize * j));
////					cache[j][i].dstRect = new RectF(cacheX + (cellSize * i), cacheY + (cellSize * j),
////							cacheX + (cellSize * i) + cellSize, cacheY + (cellSize * j) + cellSize);
//
//					// TODO change x and y for each cache socket for portrait
//					//cache[j][i].setLetter(cache[j][i].letterNum);
//					cache[j][i].setLetter(cache[j][i].getLetter());
//
//					//if (cache[i][j].letterNum != null)
//						//cachedLetters.push(cache[i][j].letterNum);
//					/*int tot = (i * cache.length + j);
//					cache[tot / cache[0].length][tot % cache[0].length].setLetter(
//							cache[j][i].letterNum);*/
//				}
//			}
//		}
//	}

    private int getCacheWidth() {
        return currentPuzzleSize - 1;
    }
	
	/**
	 * This function determines cache size based on factors like puzzle
	 * size and selected difficulty.
	 */
	private int getCacheSize() {
//		cacheSize = ((currentPuzzleSize * currentPuzzleSize) * removePercent) / 100;
        int cacheSize = currentPuzzleRemoveCount;
		if (cacheSize > (getCacheWidth() * currentPuzzleSize))
			cacheSize = (getCacheWidth() * currentPuzzleSize);
        return cacheSize;
	}
	
	/**
	 * This function removes letters from the puzzle to fill the cache
	 * trying to spread the letterNum removal somewhat evenly across the puzzle.
	 */
	private void removePuzzleLetters() {
		int r;
		/*int cr = 0;
		int cc = 0;
		int count = 0;*/
		
		// TODO: remove letters more evenly across board
		
		for (int i = 0; i < getCacheSize(); i++) {
			r = (int) (Math.random() * (currentPuzzleSize * currentPuzzleSize));
			if (puzzle[r / currentPuzzleSize][r % currentPuzzleSize].hasLetter()) {
				cache[i % cache.length][i / cache.length].setLetter(
						puzzle[r / currentPuzzleSize][r % currentPuzzleSize].getLetter());
				puzzle[r / currentPuzzleSize][r % currentPuzzleSize].setLetter(null);
				cache[i % cache.length][i / cache.length].getLetter().movable = true;
			} else {
				i--;
			}
		}

		/*for (int i = 0; i < cacheSize; i++) {
			r = (int) (Math.random() * (currentPuzzleSize * currentPuzzleSize));
			cr = 0;
			cc = 0;
			count++;
			if (puzzle[r / currentPuzzleSize][r % currentPuzzleSize].letterNum == null) {
				i--;
				continue;
			}
			if (puzzle[r / currentPuzzleSize][r % currentPuzzleSize].letterNum.letterNum != 0) {
				for (int j = 0; j < currentPuzzleSize; j++) {
					if (puzzle[r / currentPuzzleSize][j].letterNum.letterNum == 0)
						cr++;
					if (puzzle[j][r % currentPuzzleSize].letterNum.letterNum == 0)
						cc++;
				}
				if ((cr < cacheWidth && cc < currentPuzzleSize - 1) || count > cacheSize * 4) {
					cache[i % cacheWidth][i / cacheWidth].letterNum
							= puzzle[r / currentPuzzleSize][r % currentPuzzleSize].letterNum;
					cache[i % cacheWidth][i / cacheWidth].letterNum.movable = true;
					puzzle[r / currentPuzzleSize][r % currentPuzzleSize].letterNum = null;
				} else {
					i--;
				}
			} else {
				i--;
			}
		}*/
	}
	
	private void setPaints() {
		blackPaint = new Paint();
		blackPaint.setARGB(255, 0, 0, 0);
		
		whitePaint = new Paint();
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
		
		if (!skipLetterUpdate && letters != null) {
			for (Letter letter : letters) {
                if (letter != null) {
                    letter.update(elapsedTime);
                }
			}
		}
		
		if (state == STATE_FINISHING || state == STATE_COMPLETE) {
			showPuzzleTimer += elapsedTime;
		}
		
		// if level is complete, stop updating timer
		//if (state == STATE_FINISHING || state == STATE_COMPLETE || state == STATE_NEW)
		if (state != STATE_PLAYING) {
            return;
        }
		
		if (timerGear != null) {
			if ((currentTime / 1000) != ((currentTime - elapsedTime) / 1000)) {
				timerRotatePercent += TIMER_DEGREES_PER_SECOND;
				timerRotatePercent %= 360;
			}
		}
		
		seconds = (int) (currentTime / 1000);
		minutes = seconds / 60;
		seconds -= minutes * 60;
	}
	
	public void draw(Canvas c) {
		if (c == null) { return; }
		if (!initialized) {
			initGame(c.getWidth(), c.getHeight());
//			if (puzzle == null || state == STATE_NEW) {
//				initSockets();
//			}
//			setLetterPositions();
//            removePuzzleLetters();
			newGame();
			initialized = true;
		}
		
		if (state == STATE_NEW) { // vars not ready for drawing yet
            return;
        }
		
        bg.draw(c);

        // flashing background when level is complete
		if (flashCount > 0) {
            if (flashCount % 2 == 1) {
                c.drawPaint(flashMask);
            }
			flashCount--;
		}
			
        timerMatrix.reset();
//        timerMatrix.postRotate(timerRotatePercent, timerGear.destRect.centerX(), timerGear.destRect.centerY());
        timerGear.rotateAtCenter(timerMatrix, timerRotatePercent);
        timerGear.draw(c, timerMatrix, null);

//		// draw puzzle sockets
//		for (int i = 0; i < currentPuzzleSize; i++) {
//			for (int j = 0; j < currentPuzzleSize; j++) {
//                puzzle[i][j].sprite.draw(c);
//			}
//		}
//
//		// draw cache sockets
//		for (int i = 0; i < getCacheWidth(); i++) {
//			for (int j = 0; j < currentPuzzleSize; j++) {
//                cache[i][j].sprite.draw(c);
//			}
//		}
		
        timerHolder.draw(c);
		
		//draw time
		String time = "";
		if (minutes < 10)
			time += "0";
		time += minutes + ":";
		if (seconds < 10)
			time += "0";
		time += seconds;
		c.drawText(time, timerTextX, timerTextY, whitePaint);

		// draw symmetric indicator
		if (currentPuzzleSymmetric)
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

            statsHolder.draw(c);

			// draw stats
			String s = "" + seconds;
			if (seconds < 10)
				s = "0" + s;
			c.drawText("Time: "+minutes+":"+s, statsHolder.destRect.left + timerTextSize * 2,
					statsHolder.destRect.top + timerTextSize * 7 / 2, finishPaint);
			c.drawText("Moves: "+Stats.gameMoves(), statsHolder.destRect.left + timerTextSize * 2,
					statsHolder.destRect.top + timerTextSize * 11 / 2, finishPaint);
			
            completeDraw(c);
			
            completeNext.draw(c);
            completeMenu.draw(c);
		}
	}

    abstract void completeDraw(Canvas c);
	
	private void drawLetter(Letter letter, Canvas c) {
		if (!letter.movable) {
			c.drawBitmap(letterFixed, letter.position.left, letter.position.top, null);
		} else {
			if (source != null && source.getLetter() == letter) {
				c.drawCircle(
						letter.position.left + (cellSize / 2),
						letter.position.top + (cellSize / 2),
						cellSize / 1.8f,
						maskPaint);
			}
			if (letter.rowComplete && letter.colComplete &&
					letter.rowCorrect ^ letter.colCorrect) {
                c.drawBitmap(letterPartial, letter.position.left, letter.position.top, null);
			} else if (letter.rowCorrect || letter.colCorrect) {
                c.drawBitmap(letterCorrect, letter.position.left, letter.position.top, null);
			} else {
                c.drawBitmap(letterIncorrect, letter.position.left, letter.position.top, null);
			}
		}
        c.drawBitmap(letterImages.get(letter.letterNum), letter.position.left, letter.position.top, null);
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
                    completeNextAction();
				} else if (completeMenu.contains(x, y)) {
					if (Prefs.getBoolean(Keys.SOUND_ON)) {
						Sounds.playButton();
					}
                    completeMenuAction();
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
				if (touched.hasLetter() && touched.getLetter().movable) {
					touched.getLetter().selected = true;
					source = touched;
					dragOffsetX = (source.position.left - x);
					dragOffsetY = (source.position.top - y);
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
			}
		}
		
		if (event.getAction() == MotionEvent.ACTION_MOVE) {
			if (source == null || !source.hasLetter()) {
                return;
            }
			
			Log.v("puzzler", "dx: " + Math.abs(startX - x));
			Log.v("puzzler", "dy: " + Math.abs(startY - y));

			if (!dragged &&
                    (startX >= 0 || startY >= 0) &&
					Math.abs(startX - x) < 100 &&
					Math.abs(startY - y) < 100) {
                return;
            }
			
			dragged = true;
			source.getLetter().isMoving = true;
			
			source.getLetter().position.offsetTo(x + dragOffsetX, y + dragOffsetY);
		}
		
		if (event.getAction() == MotionEvent.ACTION_UP) {
			if (!dragged)
				return;
			
			dragged = false;
			source.getLetter().isMoving = false;
			
			if (source == null || !source.hasLetter()) {
				if (Prefs.getBoolean(Keys.SOUND_ON))
					Sounds.playTileError();
				
				return;
			}
				
			// find socket at center point of dragged letterNum
			touched = findSocketAt(source.getLetter().position.left + (cellSize / 2),
					source.getLetter().position.top + (cellSize / 2));
			
			if (touched == null || touched == source) {
				source.setLetter(source.getLetter()); // resets letter's target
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

    abstract void completeNextAction();
    abstract void completeMenuAction();

	private void swapLetters(Socket source, Socket target) {
		// TODO: more code to set up animated moves
		Letter tmp = source.getLetter();
		source.setLetter(target.getLetter());
		target.setLetter(tmp);

		//try{Thread.sleep(170);}catch(Exception e){e.printStackTrace();}
		while (target.getLetter().targetX != -1) {
			try{Thread.sleep(10);}catch(Exception e){e.printStackTrace();}
		}

		Stats.addMove();
		
		checkPuzzle();
	}
	
	private Socket findSocketAt(float x, float y) {
		Socket tmp = null;
		
		for (int i = 0; i < currentPuzzleSize; i++) {
			for (int j = 0; j < currentPuzzleSize; j++) {
				if (puzzle[i][j].hasLetter()) {
					puzzle[i][j].getLetter().selected = false;
				
					if (!puzzle[i][j].getLetter().movable)
						continue;
				}
				
				if (puzzle[i][j].contains(x, y)) {
					// set touched letterNum variable
					Log.d("puzzler","socket touched");
					tmp = puzzle[i][j];
				}
			}
		}
		
//		for (int i = 0; i < getCacheWidth(); i++) {
		for (int i = 0; i < cache.length; i++) {
//			for (int j = 0; j < currentPuzzleSize; j++) {
			for (int j = 0; j < cache[0].length; j++) {
				if (cache[i][j].hasLetter()) {
					cache[i][j].getLetter().selected = false;
				
					if (!cache[i][j].getLetter().movable)
						continue;
				}
				
				if (cache[i][j].contains(x, y)) {
					// set touched letterNum variable
					Log.d("puzzler","socket touched");
					tmp = cache[i][j];
				}
			}
		}
		
		return tmp;
	}
	
	/**
	 * checks each column and row for correct words and sets
	 * the correct flag on each letterNum.  This should be called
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
		
		for (int i = 0; i < currentPuzzleSize; i++) {
			int[] tmp = new int[currentPuzzleSize];
			
			// check i^th row
			rowComplete = true;
			for (int j = 0; j < currentPuzzleSize; j++) {
				if (puzzle[i][j].hasLetter()) {
					tmp[j] = puzzle[i][j].getLetter().letterNum;
				} else {
					tmp[j] = 0;
					rowComplete = false;
				}
			}
			
			if (rowComplete) {
				for (int j = 0; j < currentPuzzleSize; j++)
					puzzle[i][j].getLetter().rowComplete = true;
			}
			
			if (Puzzles.checkWord(tmp)) {
				for (int j = 0; j < currentPuzzleSize; j++) {
					puzzle[i][j].getLetter().correct = true;
					puzzle[i][j].getLetter().rowCorrect = true;
				}
			} else {
				complete = false;
			}

			// check i^th col
			colComplete = true;
			for (int j = 0; j < currentPuzzleSize; j++) {
				if (puzzle[j][i].hasLetter()) {
					tmp[j] = puzzle[j][i].getLetter().letterNum;
				} else {
					tmp[j] = 0;
					colComplete = false;
				}
			}
			
			if (colComplete) {
				for (int j = 0; j < currentPuzzleSize; j++)
					puzzle[j][i].getLetter().colComplete = true;
			}
			
			if (Puzzles.checkWord(tmp)) {
				for (int j = 0; j < currentPuzzleSize; j++) {
					puzzle[j][i].getLetter().correct = true;
					puzzle[j][i].getLetter().colCorrect = true;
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
//            Data.saveArcadeLevels();
			
			Sounds.stopLoopingMusic();
			
			if (Prefs.getBoolean(Keys.SOUND_ON)) {
				Sounds.playPuzzleComplete();
			}
			
//			if (getName().equals("StatePlayingArcade")) {
//				int s = currentPuzzleSize;
//				int l = Prefs.getInt(Keys.CURRENT_ARCADE_LEVEL);
//				long t = minutes * 60 + seconds;
//                ArcadeLevels.Level level = Data.arcadeLevels().getCategory(s).levels.get(l);
////				Stats.getProgress(s).getLevelByNum(l).completeNewPuzzle();
//                level.complete = true;
//
//				if (t < level.bestTime || level.bestTime == 0) {
//                    level.bestTime = t;
//				}
//
////				if (Stats.getProgress(s).getLevelByNum(l).isLevelComplete()) {
//					if (l < Data.arcadeLevels().getCategory(s).getNumOfLevels()) {
//                        Data.arcadeLevels().getCategory(s).levels.get(l + 1).locked = false;
////						Stats.getProgress(s).getLevelByNum(++l).setLocked(false);
//					}
////				}
//			}
            recordLevelCompletion();
			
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

    abstract void recordLevelCompletion();
	
//	public void addPuzzleListener(PuzzleListener l) {
//		listener = l;
//	}
	
	public void resetPuzzle() {
		Sounds.stopLoopingMusic();
		
		skipLetterUpdate = true;
		
		Letter[] l = new Letter[getCacheSize()];
		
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
			int s = (int) (Math.random() * getCacheSize());
			int d = (int) (Math.random() * getCacheSize());
			
			Letter tmp = l[s];
			l[s] = l[d];
			l[d] = tmp;
		}
		
		/*
		 * put letters into cache
		 */
		for (int i = 0; i < getCacheSize(); i++) {
			cache[i % cache.length][i / cache.length].setLetter(l[i]);
		}
		
		/*
		 * make sure the puzzle knows that letters are gone
		 */
        for (Socket[] aPuzzle : puzzle) {
            for (int j = 0; j < puzzle[0].length; j++) {
                if (aPuzzle[j].hasLetter() && aPuzzle[j].getLetter().movable)
                    aPuzzle[j].setLetter(null);
            }
        }
		
		if (Prefs.getBoolean(Keys.SOUND_ON))
			Sounds.startGameplayMusic();
		
		skipLetterUpdate = false;
	}

	@Override
	public void start(Bundle args) {
		state = STATE_NEW;
		initialized = false;

//        // this method will throw a nullpointer exception if no args are passed
//        // which is ... ok ..... for now
//        currentPuzzleSize = args.getInt(Keys.CURRENT_PUZZLE_SIZE);
//        currentPuzzleRemoveCount = args.getInt(Keys.CURRENT_PUZZLE_REMOVE_COUNT);
//        currentPuzzleSymmetric = args.getBoolean(Keys.CURRENT_PUZZLE_SYMMETRIC);
        loadPuzzleParams(args);

//        initPuzzle();

//        puzzleSize = currentPuzzleSize;
//        cacheWidth = currentPuzzleSize - 1;
//		loadSettings();
		
//		if (Settings.soundOn) {
//			Sounds.startGameplayMusic();
//		}
	}

    abstract void loadPuzzleParams(Bundle args);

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
		sis.putInt("size", currentPuzzleSize);
		sis.putInt("state", state);
		sis.putInt("cellSize", cellSize);
//		sis.putInt("cacheSize", getCacheSize());
		
		//sis.putBoolean("initialized", initialized);
		//sis.putSerializable("puzzle", puzzle);
		//sis.putSerializable("cache", cache);
		
		for (int i = 0; i < puzzle.length; i++) {
			for (int j = 0; j < puzzle.length; j++) {
				if (puzzle[i][j].hasLetter()) {
					sis.putInt("puzzle" + i + j, puzzle[i][j].getLetter().letterNum);
					sis.putBoolean("puzzleletter" + i + j, puzzle[i][j].getLetter().movable);
				} else {
					sis.putInt("puzzle" + i + j, 0);
				}
			}
		}
		
		for (int i = 0; i < cache.length; i++) {
			for (int j = 0; j < cache[0].length; j++) {
				if (cache[i][j].hasLetter()) {
					sis.putInt("cache" + i + j, cache[i][j].getLetter().letterNum);
					sis.putBoolean("cacheletter" + i + j, cache[i][j].getLetter().movable);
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
			state = sis.getInt("state");
			
			currentPuzzleSize = sis.getInt("size");
//			cacheSize = sis.getInt("cacheSize");
			
			//initialized = sis.getBoolean("initialized");
//			puzzle = (Socket[][]) sis.get("puzzle");
//			cache = (Socket[][]) sis.get("cache");
//			letters = (Letter[]) sis.get("letters");
			//timerGear = (Sprite) sis.get("timerGear");
			
//			initSockets();
//			setLetterPositions();
			
			cellSize = sis.getInt("cellSize");
			
			int count = 0;
			
			for (int i = 0; i < puzzle.length; i++) {
				for (int j = 0; j < puzzle.length; j++) {
					/*if (puzzle[i][j].letterNum != null) {
						sis.putInt("puzzle" + i + j, puzzle[i][j].letterNum.letterNum);
					} else {
						sis.putInt("puzzle" + i + j, 0);
					}*/
					int l = sis.getInt("puzzle" + i + j);
					if (l > 0) {
//						letters[count] = new Letter(Images.letterImages[l]);
						letters[count] = new Letter(l);
//						letters[count].letterNum = l;
						letters[count].movable = sis.getBoolean("puzzleletter" + i + j);
//                        letters[count].loadLetterImage(cellSize);
//						letters[count].sprite.destRect = new RectF(0, 0, cellSize, cellSize);
						puzzle[i][j].setLetter(letters[count++]);
					}
				}
			}
			
			for (int i = 0; i < cache.length; i++) {
				for (int j = 0; j < cache[0].length; j++) {
//					if (cache[i][j].letterNum != null) {
//						sis.putInt("cache" + i + j, cache[i][j].letterNum.letterNum);
//					} else {
//						sis.putInt("cache" + i + j, 0);
//					}
					int l = sis.getInt("cache" + i + j);
					if (l > 0) {
//						letters[count] = new Letter(Images.letterImages[l]);
						letters[count] = new Letter(l);
						letters[count].letterNum = l;
						letters[count].movable = sis.getBoolean("cacheletter" + i + j);
//                        letters[count].loadLetterImage(cellSize);
//						letters[count].sprite.destRect = new RectF(0, 0, cellSize, cellSize);
						cache[i][j].setLetter(letters[count++]);
//						cache[i][j].letterNum.letterNum = l;
//						cache[i][j].letterNum.movable = sis.getBoolean("cacheletter" + i + j);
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
		initGame(width, height);
		setLetterPositions();*/
		
//		if (Settings.soundOn) {
//			Sounds.startGameplayMusic();
//		}
	}
}
