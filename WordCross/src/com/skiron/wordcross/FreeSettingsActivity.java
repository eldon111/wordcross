package com.skiron.wordcross;

import com.skiron.wordcross.tools.FreeSettings;

import android.app.Activity;
import android.os.Bundle;
import android.widget.CheckBox;

public class FreeSettingsActivity extends Activity {
	
	Boolean[] sizes = new Boolean[5];
	Boolean[] difficulty = new Boolean[4];
	Boolean[] symmetric = new Boolean[2];
	
	private void readSettings() {
		int sizeCount = 0;
		for (int i = 0; i < 4; i++) {
			sizes[i] = FreeSettings.puzzleSize[i];
			if (sizes[i]) {
				sizeCount++;
			}
		}
		if (sizeCount == 4) {
			sizes[4] = true;
		}
		
		int diffCount = 0;
		for (int i = 0; i < 3; i++) {
			difficulty[i] = FreeSettings.difficulty[i];
			if (difficulty[i]) {
				diffCount++;
			}
		}
		if (diffCount == 3) {
			difficulty[3] = true;
		}
		
		symmetric[0] = FreeSettings.symmetric;
		symmetric[1] = FreeSettings.asymmetric;
		
//		CheckBox cb;
		
//		cb = (CheckBox) findViewById(R.id.chkSize3);
//		cb.setChecked(FreeSettings.puzzleSize[0]);
//		cb = (CheckBox) findViewById(R.id.chkSize4);
//		cb.setChecked(FreeSettings.puzzleSize[1]);
//		cb = (CheckBox) findViewById(R.id.chkSize5);
//		cb.setChecked(FreeSettings.puzzleSize[2]);
//		cb = (CheckBox) findViewById(R.id.chkSize6);
//		cb.setChecked(FreeSettings.puzzleSize[3]);
//		
//		cb = (CheckBox) findViewById(R.id.chkDiffEasy);
//		cb.setChecked(FreeSettings.difficulty[0]);
//		cb = (CheckBox) findViewById(R.id.chkDiffMedium);
//		cb.setChecked(FreeSettings.difficulty[1]);
//		cb = (CheckBox) findViewById(R.id.chkDiffHard);
//		cb.setChecked(FreeSettings.difficulty[2]);
//		
//		cb = (CheckBox) findViewById(R.id.chkTypeSymmetric);
//		cb.setChecked(FreeSettings.difficulty[0]);
	}
	
	private void saveSettings() {
		for (int i = 0; i < 4; i++) {
			if (sizes[i] || sizes[4]) {
				FreeSettings.enablePuzzleSize(i + 3);
			} else {
				FreeSettings.disablePuzzleSize(i + 3);
			}
		}
		
		for (int i = 0; i < 3; i++) {
			if (difficulty[i] || difficulty[3]) {
				FreeSettings.enableDifficulty(i);
			} else {
				FreeSettings.disableDifficulty(i);
			}
		}
		
		if (symmetric[0]) {
			FreeSettings.enableSymmetric();
		} else {
			FreeSettings.disableSymmetric();
		}
		
		if (symmetric[1]) {
			FreeSettings.enableAsymmetric();
		} else {
			FreeSettings.disableAsymmetric();
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
		
		saveSettings();
	}

	@Override
	protected void onResume() {
		super.onResume();
		
		readSettings();
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.freesettings);
	}
	
//	@Override
//	public boolean onCreateOptionsMenu(Menu menu) {
//		MenuInflater inflater = getMenuInflater();
//	    inflater.inflate(R.menu.menu, menu);
//	    
//	    return true;
//	}
//	
//	@Override
//	public boolean onMenuItemSelected(int featureId, MenuItem item) {
//		
//		switch(item.getItemId()) {
//		case R.id.mSoundOn :
//			Settings.soundOn = true;
//			view.g.startMusic();
//			break;
//		case R.id.mSoundOff :
//			Settings.soundOn = false;
//			Sounds.stopLoopingMusic();
//			break;
//		case R.id.mResetPuzzle :
//			view.g.resetPuzzle();
//			break;
//		case R.id.mFreeSettings :
//			//view.g.setState("StateFreeSettings");
//			Intent myIntent = new Intent(view.getContext(), FreeSettingsActivity.class);
//            startActivityForResult(myIntent, 0);
//			break;
//		case R.id.mExit :
//			finish();
//			break;
//		case R.id.mSkip :
//			view.g.skipPuzzle();
//			break;
//		}
//		
//		return super.onMenuItemSelected(featureId, item);
//	}
//
//	@Override
//	public boolean onPrepareOptionsMenu(Menu menu) {
//	    
//	    if (Settings.soundOn) {
//	    	menu.findItem(R.id.mSoundOn).setVisible(false);
//	    	menu.findItem(R.id.mSoundOff).setVisible(true);
//	    } else {
//	    	menu.findItem(R.id.mSoundOn).setVisible(true);
//	    	menu.findItem(R.id.mSoundOff).setVisible(false);
//	    }
//	    
//	    menu.findItem(R.id.mSkip).setVisible(false);
//	    menu.findItem(R.id.mResetPuzzle).setVisible(false);
//	    menu.findItem(R.id.mFreeSettings).setVisible(false);
//	    
//	    return true;
//	}

}
