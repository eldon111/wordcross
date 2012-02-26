package com.skiron.wordcross.game;

import java.io.Serializable;
import java.util.HashMap;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

import com.emathias.data.DataStructure;
import com.emathias.data.Stack;
import com.skiron.wordcross.App;
import com.skiron.wordcross.states.State;
import com.skiron.wordcross.states.StateAds;
import com.skiron.wordcross.states.StateFreeSettings;
import com.skiron.wordcross.states.StateGridsizeMenu;
import com.skiron.wordcross.states.StateLevelMenu;
import com.skiron.wordcross.states.StateMainMenu;
import com.skiron.wordcross.states.StatePlaying;
import com.skiron.wordcross.states.StateSplash;
import com.skiron.wordcross.states.Storable;
import com.skiron.wordcross.tools.FreeSettings;
import com.skiron.wordcross.tools.Settings;
import com.skiron.wordcross.tools.Sounds;

public class Game implements Serializable, Storable {
	private static final long serialVersionUID = 5221918436429905162L;
	
	State state;
	HashMap<String, State> states = new HashMap<String, State>();
	
	DataStructure<String> stateList = new Stack<String>();
	
	public boolean done = false;
	
	public Game(int width, int height, Context context) {
		
		states.put("StateSplash", new StateSplash());
		states.put("StateMainMenu", new StateMainMenu());
		states.put("StateGridsizeMenu", new StateGridsizeMenu());
		states.put("StateLevelMenu", new StateLevelMenu());
		states.put("StatePlaying", new StatePlaying());
		states.put("StateFree", new StatePlaying("StateFree"));
		states.put("StateArcade", new StatePlaying("StateArcade"));
		states.put("StateFreeSettings", new StateFreeSettings());
		//states.put("StateAds", new StateAds(context));
		
		//state = new StateMainMenu();
		setState("StateSplash");
	}
	
	public Game() {
		this(0, 0, App.getContext());
	}
	
	public void onBackPressed() {
		backState();
	}
	
	public String getstateName() {
		return state.getName();
	}
	
	public void skipPuzzle() {
		if (state.getName().equals("StateFree")) {
			StatePlaying sp = (StatePlaying)state;
			
			Settings.puzzleSize = FreeSettings.getPuzzleSize();
			Settings.removePercent = FreeSettings.getRemovePercent();
			Settings.symmetric = FreeSettings.getSymmetric();
			
			sp.start();
		}
	}
	
	/**
	 * If the current state is a puzzle state, the puzzle will be
	 * reset, otherwise nothing happens
	 */
	public void resetPuzzle() {
		if (state.getName().equals("StateFree") ||
				state.getName().equals("StateArcade") ||
				state.getName().equals("StatePlaying")) {
			StatePlaying sp = (StatePlaying)state;
			sp.resetPuzzle();
		}
	}
	
	public void update(long elapsedTime) {
		if (state == null) {
			try {
				Thread.sleep(100);
			} catch (InterruptedException ex) { }
		} else {
			String nextState = state.checkForStateChange();
			
			if (nextState == null) {
				state.update(elapsedTime);
			} else if (nextState.equals("backState")) {
				backState();
			} else {
				setState(nextState);
			}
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
				state.start();
			}
		}
	}
	
	public void setState(String nextState) {
		Log.d("puzzler", "setting new state...");
		if (state != null) {
			Log.d("puzzler", "stopping"+state+"...");
			state.stop(); //cleanup after current state
			//stateList.push(state.getName());
		}
		
		state = states.get(nextState);
		
		Log.d("puzzler", "starting" + state + "...");
		
		if (state != null) {
			stateList.push(nextState);
			state.start();
		}
	}
	
	public void startMusic() {
		if (state.getName().equals("StateFree") ||
				state.getName().equals("StateArcade") ||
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
		if (s != null)
			s.store(sis);
		
		sis.putSerializable("stateList", (Serializable) stateList);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void restore(Bundle sis) {
		if (sis == null)
			return;
		
		try {
			// first restore the state stack
			stateList = (DataStructure<String>) sis.getSerializable("stateList");
			
			// then restore last used state to current state
			setState(stateList.pop()); 
			
			// then restore what's in the now current state
			Storable s = (Storable) state;
			if (s != null)
				s.restore(sis);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
