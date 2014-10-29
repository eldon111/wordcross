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

import com.emathias.wordcross.data.Images;
import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.data.Prefs;
import com.emathias.wordcross.data.Puzzles;
import com.emathias.wordcross.data.Sounds;
import com.emathias.wordcross.data.Stats;
import com.emathias.wordcross.data.Utils;
import com.emathias.wordcross.game.Letter;
import com.emathias.wordcross.game.Socket;
import com.emathias.wordcross.game.Sprite;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public abstract class StatePlaying extends State implements Serializable, Storable {
	static final long serialVersionUID = -642666962407791884L;
	
	boolean initialized = false;
	
	public int state;
//	public static final int STATE_NEW = 0; // just created
//	public static final int STATE_PLAYING = 1; // now ready to run
//	public static final int STATE_MOVING = 2;

//	public static final int STATE_COMPLETE = 3;
//	public static final int STATE_FINISHING = 4;
    boolean isComplete = false;
	
	transient Paint whitePaint;
	transient Paint finishPaint;
	transient Paint maskPaint;
	transient Paint blackMaskPaint;
	transient Paint flashMask;

	Socket[][] puzzle;
	Socket[][] cache;
//	Letter[] letters;
    Map<Integer, Bitmap> letterImages;
	
	// these are for moving letters from one place to another
	Socket source;
	Socket target;
	float dragOffsetX;
	float dragOffsetY;
	boolean dragged = false;
	
	// these are for detecting amount of movement on screen touch
	int startX = -1;
	int startY = -1;
	
	int width; // width of screen
	int height; // height of screen
//	int cellSize; // dimension of each letterNum
//	int cacheContX;
//	int cacheContY;
//	int cacheX;
//	int cacheY;

    float timerRotatePercent = 0;
	static final float TIMER_DEGREES_PER_SECOND = 20f;

    int timerTextX;
	int timerTextY;
	int symmetricTextX;
	int symmetricTextY;

    // this percentage is based on the bitmap, so we'll just use a hard coded number
	static final float puzzlePaddingPercentage = .12f;

	int levelTime;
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
	static final int NUM_OF_FLASHES = 12;
	
    int currentPuzzleSize;
    int currentPuzzleRemoveCount;
    boolean currentPuzzleSymmetric;

	public StatePlaying(StateChangeListener listener) {
        super(listener);
//		state = STATE_NEW;
		setPaints();
	}
	
	/**
	 * this method must be called from an activity when the screen is
	 * ready to draw, so we can get the actual screen dimensions in pixels
	 * @param width Screen width in pixels
	 * @param height Screen height in pixels
	 */
	public void initScreen(int width, int height) {
        this.width = width;
        this.height = height;
        initSprites(width, height);
//        initPuzzle();
    }

    private void initSprites(int width, int height) {
		int minDimension = Math.min(width, height);
		int cacheMinDimension = (minDimension * 2 / 3);

		/*
		 * this represents the portion of the puzzle background image
		 * that is the border around the puzzle, and should not be drawn
		 * over by letterNum cells
		 */
		int puzzlePadding = (int) (minDimension * puzzlePaddingPercentage);

        int cellSize = (minDimension - (2 * puzzlePadding)) / currentPuzzleSize;

        loadLetterImages(cellSize);

        // letter background images
        letterFixed = Images.getAssetImage("fixed.png", cellSize);
        letterCorrect = Images.getAssetImage("movablecorrect.png", cellSize);
        letterIncorrect = Images.getAssetImage("movableincorrect.png", cellSize);
        letterPartial = Images.getAssetImage("movablepartial.png", cellSize);

        int timerWidth = (cacheMinDimension * 7 / 16);
        int timerHeight = timerWidth * 3 / 8;

		timerTextSize = timerHeight / 3;
		whitePaint.setTextSize(timerTextSize);
		finishPaint.setTextSize(timerTextSize * 7 / 4);

        int symmetricWidth = minDimension / 3;
        int symmetricHeight = symmetricWidth * 3 / 10;

        symmetricTextX = (minDimension - symmetricWidth) / 2 + (symmetricWidth * 27 / 200);
        symmetricTextY = (-minDimension / 60) + (symmetricHeight * 37 / 60);

		/*
		 * set container dimensions based on the now known screen
		 * width and height.  There are two different possibilties
		 * based on screen orientation.
		 */
        int timerX;
        int timerY;
        int cacheX;
        int cacheY;
//        int cacheOffset = (cacheMinDimension - (cellSize * getCacheWidth())) / 2
//                + (cacheMinDimension * 3 / 160);
        int cacheOffset = (cacheMinDimension * 83 - cellSize * getCacheWidth() * 80) / 160;
        if (width > height) {
			bg = new Sprite(Images.getAssetImage("gamebackground.jpg", width, height), 0, 0);

			int cacheContX = width - cacheMinDimension;
//			int cacheContY = 0;
			
//			cacheX = cacheContX; // this should be replaced once cellSize is known
//            cacheX = cacheContX + ((width - cacheContX) - (cellSize * getCacheWidth())) / 2 + currentPuzzleSize;
            cacheX = cacheContX + cacheOffset;
			cacheY = puzzlePadding;
			
            timerGear = new Sprite(Images.getAssetImage("timergear.png", timerHeight),
                    cacheContX + (cacheMinDimension - timerWidth) / 2,
                    -(minDimension / 60));
			timerX = cacheContX + (cacheMinDimension - timerWidth) / 2;
			timerY = -(minDimension / 60);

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

//			int cacheContX = 0;
			int cacheContY = this.height - cacheMinDimension;
			
			cacheX = puzzlePadding;
//            cacheY = cacheContY + ((height - cacheContY) - (cellSize * getCacheWidth())) / 2 + (cacheMinDimension * 3 / 160);
            cacheY = cacheContY + cacheOffset;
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

        timerHolder = new Sprite(Images.getAssetImage("timerholder.png", timerWidth, timerHeight),
                timerX, timerY);

		timerTextX = timerX + (timerWidth * 23 / 48);
		timerTextY = timerY + (timerHeight * 15 / 24);

		int completeIconSize = minDimension * 2 / 5;
        completeNext = new Sprite(Images.getAssetImage(completeNextImageName(), completeIconSize, completeIconSize),
                width - completeIconSize, height - completeIconSize);
        completeMenu = new Sprite(Images.getAssetImage("winmenu.png", completeIconSize, completeIconSize),
                0, height - completeIconSize);

        setInitialLetterPositions(cellSize);
        setSocketPositions(puzzlePadding, cacheX, cacheY, cellSize);
        drawSockets(cellSize);
	}
	
    abstract String completeNextImageName();

//    private void initPuzzle() {
////        initSockets();
//
////        letters = Puzzles.loadPuzzle(currentPuzzleSize, currentPuzzleSymmetric);
//        List<Letter> letters = allLetters();
//        letterImages = new HashMap<>();
//
//        // load all letters into puzzle sockets
//        for (int i = 0; i < currentPuzzleSize; i++) {
//            for (int j = 0; j < currentPuzzleSize; j++) {
//                Letter letter = letters.get((currentPuzzleSize * i) + j);
//                int l = letter.letterNum;
//                if (letterImages.get(l) == null) {
//                    letterImages.put(l, Images.getLetterImage(l, cellSize));
//                }
//                letter.setPosition(new RectF(0, 0, cellSize, cellSize));
//                puzzle[i][j].setLetter(letter);
//            }
//        }
//
//        // remove some letters from the puzzle into the cache
//        // these will be the movable letters
//        populateCacheFromPuzzle();
//
//        Stats.resetGameMoves();
//        Stats.addGamePlayed();
//
//        currentTime = 0;
//
//        if (Prefs.getBoolean(Keys.SOUND_ON)) {
//            Sounds.playPuzzleStart();
//            Sounds.startGameplayMusic();
//        }
//    }

    private void setInitialLetterPositions(int cellSize) {
        for (Letter letter : allLetters()) {
            letter.setPosition(new RectF(0, 0, cellSize, cellSize));
        }
    }
    
	private void initSockets() {
		puzzle = new Socket[currentPuzzleSize][currentPuzzleSize];
		for (int i = 0; i < currentPuzzleSize; i++) {
			for (int j = 0; j < currentPuzzleSize; j++) {
				puzzle[i][j] = new Socket();
			}
		}

//        if (isLandscape) {
            cache = new Socket[getCacheWidth()][currentPuzzleSize];
//        } else {
//            cache = new Socket[currentPuzzleSize][getCacheWidth()];
//        }
		for (int i = 0; i < cache.length; i++) {
			for (int j = 0; j < cache[0].length; j++) {
				cache[i][j] = new Socket();
			}
		}
	}
    
    private void setSocketPositions(int puzzlePadding, int cacheX, int cacheY, int cellSize) {
        for (int i = 0; i < currentPuzzleSize; i++) {
            for (int j = 0; j < currentPuzzleSize; j++) {
                int x = puzzlePadding + (cellSize * i);
                int y = puzzlePadding + (cellSize * j);
                puzzle[i][j].setPosition(new RectF(x, y, x + cellSize, y + cellSize));
            }
        }

        for (int i = 0; i < cache.length; i++) {
            for (int j = 0; j < cache[0].length; j++) {
                int x = (cacheX > cacheY ?
                        cacheX + (cellSize * i) :
                        cacheX + (cellSize * j));
                int y = (cacheX > cacheY ?
                        cacheY + (cellSize * j) :
                        cacheY + (cellSize * i));
                cache[i][j].setPosition(new RectF(x, y, x + cellSize, y + cellSize));
            }
        }
    }

    private void drawSockets(int cellSize) {
        Bitmap puzzleSocket = Images.getAssetImage("puzzlesocket.png", cellSize);
        Bitmap cacheSocket = Images.getAssetImage("cachesocket.png", cellSize);
        Canvas c = new Canvas(bg.getImage());

        for (Socket socket : puzzleSockets()) {
            c.drawBitmap(puzzleSocket, socket.getPosition().left , socket.getPosition().top, null);
        }

        for (Socket socket : cacheSockets()) {
            c.drawBitmap(cacheSocket, socket.getPosition().left , socket.getPosition().top, null);
        }
    }
	
    private int getCacheWidth() {
        return currentPuzzleSize - 1;
    }
	
	/**
	 * This function determines cache size based on factors like puzzle
	 * size and selected difficulty.
	 */
	private int getCacheSize() {
        int cacheSize = currentPuzzleRemoveCount;
		if (cacheSize > (getCacheWidth() * currentPuzzleSize))
			cacheSize = (getCacheWidth() * currentPuzzleSize);
        return cacheSize;
	}
	
	/**
	 * This function removes letters from the puzzle to fill the cache
	 * trying to spread the letterNum removal somewhat evenly across the puzzle.
	 */
	private void populateCacheFromPuzzle() {
		int r;

		// TODO: remove letters more evenly across board
		for (int i = 0; i < getCacheSize(); i++) {
			r = (int) (Math.random() * (currentPuzzleSize * currentPuzzleSize));
            Socket puzzleSocket = puzzle[r / currentPuzzleSize][r % currentPuzzleSize];
            Socket cacheSocket = cache[i % cache.length][i / cache.length];
			if (puzzleSocket.hasLetter()) {
                cacheSocket.setLetter(puzzleSocket.getLetter());
				puzzleSocket.setLetter(null);
                cacheSocket.getLetter().movable = true;
			} else {
				i--;
			}
		}
	}
	
	private void setPaints() {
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
        if (!initialized) {
            return;
        }

		if (currentTime == 0) {
            if (timerGear != null) {
                timerGear.update(10); // offset gear rotation for smoothness
            }
        }
		
		currentTime += elapsedTime;
		
		if (!skipLetterUpdate) {
			for (Letter letter : allLetters()) {
                if (letter != null) {
                    letter.update(elapsedTime);
                }
			}
		}
		
//		if (state == STATE_FINISHING || state == STATE_COMPLETE) {
		if (isComplete) {
			showPuzzleTimer += elapsedTime;
            return;
		}
		
		// if level is complete, stop updating timer
		//if (state == STATE_FINISHING || state == STATE_COMPLETE || state == STATE_NEW)
//		if (state != STATE_PLAYING) {
//            return;
//        }
		
		if (timerGear != null) {
			if ((currentTime / 1000) != ((currentTime - elapsedTime) / 1000)) {
				timerRotatePercent += TIMER_DEGREES_PER_SECOND;
				timerRotatePercent %= 360;
			}
		}
		
		levelTime = (int) (currentTime / 1000);
//		minutes = seconds / 60;
//		seconds -= minutes * 60;
	}
	
	public void draw(Canvas c) {
		if (c == null) { return; }
		if (!initialized) {
			initScreen(c.getWidth(), c.getHeight());
			initialized = true;
		}
		
//		if (state == STATE_NEW) { // vars not ready for drawing yet
//            return;
//        }
		
        bg.draw(c);

        // flashing background when level is complete
		if (flashCount > 0) {
            if (flashCount % 2 == 1) {
                c.drawPaint(flashMask);
            }
			flashCount--;
		}
			
        timerMatrix.reset();
        timerGear.rotateAtCenter(timerMatrix, timerRotatePercent);
        timerGear.draw(c, timerMatrix, null);
        timerHolder.draw(c);
		
		//draw time
        String timeText = Utils.formatTime(levelTime);
//		String time = "";
//		if (minutes < 10)
//			time += "0";
//		time += minutes + ":";
//		if (seconds < 10)
//			time += "0";
//		time += seconds;
		c.drawText(timeText, timerTextX, timerTextY, whitePaint);

		// draw symmetric indicator
		if (currentPuzzleSymmetric)
			c.drawText("Symmetric", symmetricTextX, symmetricTextY, whitePaint);
		else
			c.drawText("Non-Symmetric", symmetricTextX, symmetricTextY, whitePaint);
		
		// draw letters, making sure the moving letters are drawn on top
		Queue<Letter> movingLetters = new LinkedList<>();
        Queue<Letter> movableLetters = new LinkedList<>();
        for (Letter letter : allLetters()) {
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
		
		if (isComplete && showPuzzleTimer >= SHOW_PUZZLE_TIME) {
			c.drawPaint(blackMaskPaint);
            completeIcon.draw(c);

            statsHolder.draw(c);

			// draw stats
//			String s = (seconds < 10 ? "0" : "") + seconds;
//			c.drawText("Time: " + minutes + ":" + s, statsHolder.destRect.left + timerTextSize * 2,
//					statsHolder.destRect.top + timerTextSize * 7 / 2, finishPaint);
            c.drawText("Time: " + timeText, statsHolder.destRect.left + timerTextSize * 2,
                    statsHolder.destRect.top + timerTextSize * 7 / 2, finishPaint);
			c.drawText("Moves: " + Stats.gameMoves(), statsHolder.destRect.left + timerTextSize * 2,
					statsHolder.destRect.top + timerTextSize * 11 / 2, finishPaint);
			
            completeDraw(c);
			
            completeNext.draw(c);
            completeMenu.draw(c);
		}
	}

    abstract void completeDraw(Canvas c);
	
	private void drawLetter(Letter letter, Canvas c) {
        Bitmap letterImage = letterImages.get(letter.letterNum);
        if (letterImage == null) {
            return;
        }

		if (!letter.movable) {
			c.drawBitmap(letterFixed, letter.position.left, letter.position.top, null);
		} else {
			if (source != null && source.getLetter() == letter) {
				c.drawCircle(
                        letter.position.centerX(),
                        letter.position.centerY(),
                        letter.position.width() / 1.8f,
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
        c.drawBitmap(letterImage, letter.position.left, letter.position.top, null);
	}
	
	public void onTouch(MotionEvent event) {
		int x = (int)event.getX();
		int y = (int)event.getY();
		
		Socket touched;
		
		Log.v("puzzler","game got touch: ["+x+","+y+"]");
		
		if (isComplete) {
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
		
//		if (state != STATE_PLAYING) {
		if (!initialized) {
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
					dragOffsetX = (source.getPosition().left - x);
					dragOffsetY = (source.getPosition().top - y);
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
			touched = findSocketAt(source.getLetter().position.centerX(),
					source.getLetter().position.centerY());
			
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
				
					if (!puzzle[i][j].getLetter().movable) {
                        continue;
                    }
				}
				
				if (puzzle[i][j].contains(x, y)) {
					// set touched letterNum variable
					Log.d("puzzler","socket touched");
					tmp = puzzle[i][j];
				}
			}
		}
		
        for (Socket[] sockets : cache) {
            for (int j = 0; j < cache[0].length; j++) {
                if (sockets[j].hasLetter()) {
                    sockets[j].getLetter().selected = false;

                    if (!sockets[j].getLetter().movable) {
                        continue;
                    }
                }

                if (sockets[j].contains(x, y)) {
                    // set touched letterNum variable
                    Log.d("puzzler", "socket touched");
                    tmp = sockets[j];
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
        for (Letter letter : allLetters()) {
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
//			state = STATE_FINISHING; // this stops the clock
            isComplete = true;
			
			showPuzzleTimer = 0;
			flashCount = NUM_OF_FLASHES;
			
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
		}
	}

    abstract void recordLevelCompletion();
	
	public void resetPuzzle() {
		Sounds.stopLoopingMusic();
		
		skipLetterUpdate = true;
		
		Letter[] l = new Letter[getCacheSize()];
		
		/*
		 * grab all letters that are movable
		 */
		int cachePos = 0;
        for (Letter letter : allLetters()) {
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
		
		if (Prefs.getBoolean(Keys.SOUND_ON)) {
            Sounds.startGameplayMusic();
        }
		
		skipLetterUpdate = false;
	}

	@Override
	public void start(Bundle args) {
//		state = STATE_NEW;
        isComplete = false;

        // loads the three main puzzle attributes:
        // currentPuzzleSize, currentPuzzleRemoveCount, & currentPuzzleSymmetric
        loadPuzzleParams(args);

        Letter[] letters = loadNewPuzzle();
        initSockets();
        populatePuzzleGrid(letters);
        populateCacheFromPuzzle();

        Stats.resetGameMoves();
        Stats.addGamePlayed();
        currentTime = 0;

        if (Prefs.getBoolean(Keys.SOUND_ON)) {
            Sounds.playPuzzleStart();
            Sounds.startGameplayMusic();
        }


		initialized = false;
//        initPuzzle();

//        puzzleSize = currentPuzzleSize;
//        cacheWidth = currentPuzzleSize - 1;
//		loadSettings();
		
//		if (Settings.soundOn) {
//			Sounds.startGameplayMusic();
//		}
	}

    private Letter[] loadNewPuzzle() {
        return Puzzles.loadPuzzle(currentPuzzleSize, currentPuzzleSymmetric);
    }

    private void loadLetterImages(int cellSize) {
        letterImages = new HashMap<>();
        for (Letter letter : allLetters()) {
            int l = letter.letterNum;
            if (letterImages.get(l) == null) {
                letterImages.put(l, Images.getLetterImage(l, cellSize));
            }
        }
    }

    // load all letters into puzzle sockets
    private void populatePuzzleGrid(Letter[] letters) {
        for (int i = 0; i < currentPuzzleSize; i++) {
            for (int j = 0; j < currentPuzzleSize; j++) {
                Letter letter = letters[(currentPuzzleSize * i) + j];
//                letter.setPosition(new RectF(0, 0, cellSize, cellSize));
                puzzle[i][j].setLetter(letter);
            }
        }
    }

    private List<Letter> lettersInPuzzle() {
        return lettersInSockets(puzzle);
    }

    private List<Letter> lettersInCache() {
        return lettersInSockets(cache);
    }

    private List<Letter> allLetters() {
        List<Letter> letters = lettersInPuzzle();
        letters.addAll(lettersInCache());
        return letters;
    }

    private List<Letter> lettersInSockets(Socket[][] socketGrid) {
        List<Letter> letters = new ArrayList<>(36);
        for (Socket[] sockets : socketGrid) {
            for (Socket socket : sockets) {
                if (socket.hasLetter()) {
                    letters.add(socket.getLetter());
                }
            }
        }
        return letters;
    }
    
    private List<Socket> puzzleSockets() {
        return socketsToList(puzzle);
    }

    private List<Socket> cacheSockets() {
        return socketsToList(cache);
    }

    private List<Socket> allSockets() {
        List<Socket> sockets = puzzleSockets();
        sockets.addAll(cacheSockets());
        return sockets;
    }

    private List<Socket> socketsToList(Socket[][] socketGrid) {
        List<Socket> socketList = new ArrayList<>(36);
        for (Socket[] sockets : socketGrid) {
            Collections.addAll(socketList, sockets);
        }
        return socketList;
    }

    abstract void loadPuzzleParams(Bundle args);

	@Override
	public void stop() {
		Sounds.stopLoopingMusic();
	}

	@Override
	public void store(Bundle sis) {
		//HashMap<String, Object> m = new HashMap<String, Object>();
		
		sis.putInt("width", width);
		sis.putInt("height", height);
		
		Log.d("puzzler", "storing StatePlaying...");
		
		sis.putString("name", name);
		sis.putInt("size", currentPuzzleSize);
		sis.putInt("state", state);
//		sis.putInt("cellSize", cellSize);

		sis.putSerializable("puzzle", puzzle);
		sis.putSerializable("cache", cache);
		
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
		
		//sis.putSerializable("letters", letters);
		//sis.putSerializable("timerGear", timerGear);
		
		sis.putLong("currentTime", currentTime);
//		sis.putInt("minutes", minutes);
		sis.putInt("levelTime", levelTime);
		
		//return m;
	}

	@Override
	public void restore(Bundle sis) {
		if (sis == null) {
            return;
        }
		
		Log.d("puzzler", "restoring StatePlaying...");
		
//		try {
			width = sis.getInt("width");
			height = sis.getInt("height");
			name = sis.getString("name");
			state = sis.getInt("state");
			
			currentPuzzleSize = sis.getInt("size");
//			cacheSize = sis.getInt("cacheSize");
			
			//initialized = sis.getBoolean("initialized");
			puzzle = (Socket[][]) sis.getSerializable("puzzle");
			cache = (Socket[][]) sis.getSerializable("cache");
//			letters = (Letter[]) sis.get("letters");
			//timerGear = (Sprite) sis.get("timerGear");
			
//			initSockets();
//			setLetterPositions();
			
//			cellSize = sis.getInt("cellSize");
			
//			int count = 0;
//
//			for (int i = 0; i < puzzle.length; i++) {
//				for (int j = 0; j < puzzle.length; j++) {
//					/*if (puzzle[i][j].letterNum != null) {
//						sis.putInt("puzzle" + i + j, puzzle[i][j].letterNum.letterNum);
//					} else {
//						sis.putInt("puzzle" + i + j, 0);
//					}*/
//					int l = sis.getInt("puzzle" + i + j);
//					if (l > 0) {
////						letters[count] = new Letter(Images.letterImages[l]);
//						letters[count] = new Letter(l);
////						letters[count].letterNum = l;
//						letters[count].movable = sis.getBoolean("puzzleletter" + i + j);
////                        letters[count].loadLetterImage(cellSize);
////						letters[count].sprite.destRect = new RectF(0, 0, cellSize, cellSize);
//						puzzle[i][j].setLetter(letters[count++]);
//					}
//				}
//			}
//
//			for (int i = 0; i < cache.length; i++) {
//				for (int j = 0; j < cache[0].length; j++) {
////					if (cache[i][j].letterNum != null) {
////						sis.putInt("cache" + i + j, cache[i][j].letterNum.letterNum);
////					} else {
////						sis.putInt("cache" + i + j, 0);
////					}
//					int l = sis.getInt("cache" + i + j);
//					if (l > 0) {
////						letters[count] = new Letter(Images.letterImages[l]);
//						letters[count] = new Letter(l);
//						letters[count].letterNum = l;
//						letters[count].movable = sis.getBoolean("cacheletter" + i + j);
////                        letters[count].loadLetterImage(cellSize);
////						letters[count].sprite.destRect = new RectF(0, 0, cellSize, cellSize);
//						cache[i][j].setLetter(letters[count++]);
////						cache[i][j].letterNum.letterNum = l;
////						cache[i][j].letterNum.movable = sis.getBoolean("cacheletter" + i + j);
//					}
//				}
//			}
			
			currentTime = sis.getLong("currentTime");
//			minutes = sis.getInt("minutes");
			levelTime = sis.getInt("levelTime");
			
			checkPuzzle();

//            initSprites(width, height);
			
			initialized = false;
//			initialized = true;
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
		
		/*loadSettings();
		initScreen(width, height);
		setLetterPositions();*/
		
//		if (Settings.soundOn) {
//			Sounds.startGameplayMusic();
//		}
	}
}
