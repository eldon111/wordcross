package com.emathias.wordcross.game;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Stack;

import android.graphics.Canvas;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

import com.emathias.wordcross.data.FreeSettings;
import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.states.State;
import com.emathias.wordcross.states.StateChangeListener;
import com.emathias.wordcross.states.StateGridsizeMenu;
import com.emathias.wordcross.states.StateLevelMenu;
import com.emathias.wordcross.states.StateMainMenu;
import com.emathias.wordcross.states.StatePlaying;
import com.emathias.wordcross.states.StatePlayingArcade;
import com.emathias.wordcross.states.StatePlayingFree;
import com.emathias.wordcross.states.StateSplash;
import com.emathias.wordcross.states.Storable;
import com.emathias.wordcross.data.Sounds;

public class Game implements StateChangeListener, Serializable, Storable {
	private static final long serialVersionUID = 5221918436429905162L;

    private State state;
    private HashMap<String, State> states = new HashMap<>();

    private Stack<String> stateList = new Stack<>();

	public boolean done = false;
	
	public Game() {
		states.put("StateSplash", new StateSplash(this));
		states.put("StateMainMenu", new StateMainMenu(this));
		states.put("StateGridsizeMenu", new StateGridsizeMenu(this));
		states.put("StateLevelMenu", new StateLevelMenu(this));
		states.put("StatePlayingFree", new StatePlayingFree(this));
		states.put("StatePlayingArcade", new StatePlayingArcade(this));

		setState("StateSplash", null);
	}

    @Override
    public void onStateChangeRequested(String stateName, Bundle args) {
        if (stateName.equals("backState")) {
            backState();
        } else {
            setState(stateName, args);
        }
    }
	
	public void onBackPressed() {
		backState();
	}
	
	public String getstateName() {
		return state.getName();
	}
	
	public void skipPuzzle() {
		if (state.getName().equals("StatePlayingFree")) {
            StatePlayingFree sp = (StatePlayingFree)state;
			
//			Data.puzzleSize = FreeSettings.getRandomPuzzleSize();
//			Data.removePercent = FreeSettings.getRandomRemovePercent();
//			Data.symmetric = FreeSettings.getRandomSymmetric();

            final Bundle args = new Bundle();
            args.putInt(Keys.CURRENT_PUZZLE_SIZE, FreeSettings.getRandomPuzzleSize());
            args.putInt(Keys.CURRENT_PUZZLE_REMOVE_COUNT, FreeSettings.getRandomRemovePercent());
            args.putBoolean(Keys.CURRENT_PUZZLE_SYMMETRIC, FreeSettings.getRandomSymmetric());
			
			sp.start(args);
		}
	}
	
	/**
	 * If the current state is a puzzle state, the puzzle will be
	 * reset, otherwise nothing happens
	 */
	public void resetPuzzle() {
		if (state.getName().equals("StatePlayingFree") ||
				state.getName().equals("StatePlayingArcade") ||
				state.getName().equals("StatePlaying")) {
			StatePlaying sp = (StatePlaying)state;
			sp.resetPuzzle();
		}
	}
	
	public void update(long elapsedTime) throws InterruptedException {
		if (state == null) {
            Thread.sleep(100);
		} else {
//			String nextState = state.checkForStateChange(args);
			
//			if (nextState == null) {
				state.update(elapsedTime);
//			} else if (nextState.equals("backState")) {
//				backState();
//			} else {
//				setState(nextState);
//			}
		}
	}
	
	private void backState() {
		Log.d("puzzler", "backState");
		Log.d("puzzler", "  stack size: " + stateList.size());
		if (stateList.size() > 1) {
			Log.d("puzzler", "  state: " + state.getName());
			if (state != null) {
				state.stop();
			}
			
			stateList.pop(); // pop current (now old) state
			
			Log.d("puzzler", "  new State: " + stateList.peek());
			
			// if backed to the splash screen, quit instead
			if (stateList.peek().equals("StateSplash")) {
				Log.d("puzzler", "  game finishing");
				done = true;
				Sounds.stopLoopingMusic();
				return;
			}
			
			Log.d("puzzler", "  setting new state: " + stateList.peek());
			state = states.get(stateList.peek()); // set new state
			
			if (state != null) {
				state.start(null);
			}
		}
	}

//    public void setState(String nextState) {
//        setState(nextState, null);
//    }
	
	public void setState(String nextState, Bundle args) {
		Log.d("puzzler", "setting new state...");
		if (state != null) {
			Log.d("puzzler", "stopping" + state + "...");
			state.stop(); //cleanup after current state
			//stateList.push(state.getName());
		}
		
		State state = states.get(nextState);

		if (state != null) {
		    Log.d("puzzler", "starting" + state + "...");
			stateList.push(nextState);
			state.start(args);
            this.state = state;
		}
	}
	
	public void startMusic() {
		if (state.getName().equals("StatePlayingFree") ||
				state.getName().equals("StatePlayingArcade") ||
				state.getName().equals("StatePlaying")) {
			Sounds.startGameplayMusic();
		} else {
			Sounds.startThemeMusic();
		}
	}
	
	public void draw(Canvas c) {
		state.draw(c);
	}
	
	public void onTouch(MotionEvent event) {
		state.onTouch(event);
	}

	@Override
	public void store(Bundle sis) {
		Storable s = (Storable) state;
		
		Log.d("puzzler", "  " + state);
		
		// first store what's in the current state
		if (s != null) {
            s.store(sis);
        }
		
		sis.putSerializable("stateList", stateList);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void restore(Bundle sis) {
		if (sis == null) {
            return;
        }
		
		try {
			// first restore the state stack
			stateList = (Stack<String>) sis.getSerializable("stateList");
			
			// then restore last used state to current state
			setState(stateList.pop(), null);
			
			// then restore what's in the now current state
			Storable s = (Storable) state;
			if (s != null) {
                s.restore(sis);
            }
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
