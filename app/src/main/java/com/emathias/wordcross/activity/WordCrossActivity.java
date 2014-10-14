package com.emathias.wordcross.activity;

import com.emathias.wordcross.data.Keys;
import com.emathias.wordcross.data.Prefs;
import com.emathias.wordcross.view.GLWordCrossView;
import com.emathias.wordcross.R;
import com.emathias.wordcross.view.WordCrossView;
import com.emathias.wordcross.states.Storable;
import com.emathias.wordcross.data.Sounds;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

public class WordCrossActivity extends Activity {
	
	WordCrossView view;
    GLWordCrossView glView;
	
	@Override
	public void onCreate(Bundle sis) {
		super.onCreate(sis);
		
		Log.d("puzzler", "begin loading");
		
//		if (!Images.loaded)
//			Images.loadImages();
		
		if (!Sounds.loaded) {
			Sounds.init();
			Sounds.loadSounds();
		}
		
//		Stats.loadProgress();
//		Data.loadSettings();
//        Settings.loadArcadeLevels();
//		ArcadeSettings.loadSettings();
//        JsonReader reader = new JsonReader(new InputStreamReader(getResources().openRawResource(R.raw.arcadelevels)));
//        InputStreamReader reader = new InputStreamReader(getResources().openRawResource(R.raw.arcadelevels));
//        BufferedReader reader = new BufferedReader(new InputStreamReader(getResources().openRawResource(R.raw.arcadelevels)));
//        char[] json = new char[11000];
//        CharBuffer buf = CharBuffer.wrap(json);
//        try {
//            reader.read(buf);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        buf.reset();
//        ArcadeSettings settings = (new Gson()).fromJson(new InputStreamReader(getResources().openRawResource(R.raw.arcadelevels)), ArcadeSettings.class);
//        buf.rewind();
//        buf.flip();
//        String str = buf.toString();
//        Log.d("wordcross", buf.toString());
//        Settings.arcadeLevels = (new Gson()).fromJson(new InputStreamReader(getResources().openRawResource(R.raw.arcadelevels)), ArcadeLevels.class);
//		FreeSettings.loadSettings();

		Log.d("puzzler", "done loading");
		
		view = new WordCrossView(this);
//        glView = new GLWordCrossView(this);
		
		setContentView(view);
//		setContentView(glView);
	}
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		MenuInflater inflater = getMenuInflater();
	    inflater.inflate(R.menu.menu, menu);
	    
	    return true;
	}
	
	@Override
	public boolean onMenuItemSelected(int featureId, MenuItem item) {
		
		switch(item.getItemId()) {
		case R.id.mSoundOn :
			Prefs.putBoolean(Keys.SOUND_ON, true);
			view.game.startMusic();
			break;
		case R.id.mSoundOff :
			Prefs.putBoolean(Keys.SOUND_ON, false);
			Sounds.stopLoopingMusic();
			break;
		case R.id.mResetPuzzle :
			view.game.resetPuzzle();
			break;
		case R.id.mFreeSettings :
			Intent myIntent = new Intent(view.getContext(), FreeSettingsActivity.class);
            startActivity(myIntent);
			break;
		case R.id.mExit :
			Sounds.stopLoopingMusic();
			finish();
			break;
		case R.id.mSkip :
			view.game.skipPuzzle();
			break;
		case R.id.mAbout :
			Intent aboutIntent = new Intent(view.getContext(), AboutActivity.class);
            startActivity(aboutIntent);
			break;
		}

		return super.onMenuItemSelected(featureId, item);
	}

	@Override
	public boolean onPrepareOptionsMenu(Menu menu) {

	    if (Prefs.getBoolean(Keys.SOUND_ON)) {
	    	menu.findItem(R.id.mSoundOn).setVisible(false);
	    	menu.findItem(R.id.mSoundOff).setVisible(true);
	    } else {
	    	menu.findItem(R.id.mSoundOn).setVisible(true);
	    	menu.findItem(R.id.mSoundOff).setVisible(false);
	    }

	    if (view.game.getstateName().equals("StatePlayingFree")) {
	    	menu.findItem(R.id.mSkip).setVisible(true);
	    } else {
	    	menu.findItem(R.id.mSkip).setVisible(false);
	    }

	    if (view.game.getstateName().equals("StatePlayingFree") ||
	    		view.game.getstateName().equals("StatePlayingArcade") ||
	    		view.game.getstateName().equals("StatePlaying")) {
	    	menu.findItem(R.id.mResetPuzzle).setVisible(true);
	    } else {
	    	menu.findItem(R.id.mResetPuzzle).setVisible(false);
	    }

	    return true;
	}

	@Override
	protected void onRestoreInstanceState(Bundle sis) {
		super.onRestoreInstanceState(sis);

		Log.d("puzzler", "restore instance state");

		Storable s = view.game;
		if (s != null) {
            s.restore(sis);
        }
		/*if (sis != null)
			view.game = (Game) sis.getSerializable("game");*/
	}

	@Override
	protected void onSaveInstanceState(Bundle outState) {
		super.onSaveInstanceState(outState);

		Log.d("puzzler", "save instance state");
		Log.d("puzzler", "  " + view.game);

		Storable s = view.game;
		if (s != null) {
			Log.d("puzzler", "  going to store state...");
			s.store(outState);
			Log.d("puzzler", "  back from storing state");
		}
			//outState.putSerializable("game", view.game);
	}

	@Override
	public void onBackPressed() {
		view.onBackPressed();
		if (view.game.done) {
            finish();
        }
	}


	@Override
	protected void onResume() {
		super.onResume();
//        glView.onResume();

		Log.d("puzzler", "onresume");

		if (Prefs.getBoolean(Keys.SOUND_ON)) {
			Sounds.restartMusic();
		}
	}
	
	@Override
	public void onPause() {
		super.onPause();
//        glView.onPause();
		
		Log.d("puzzler", "onpause");
		
//		Data.saveArcadeLevels();
		
		Sounds.pauseMusic();
	}
}