package com.emathias.wordcross.activity;

import com.emathias.wordcross.R;
import com.emathias.wordcross.tools.FreeSettings;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;

public class FreeSettingsActivity extends Activity {
	
	boolean[] size = new boolean[5];
	boolean[] difficulty = new boolean[4];
	boolean[] symmetric = new boolean[2];
	
	private void readSettings() {
		int sizeCount = 0;
		for (int i = 0; i < 4; i++) {
			size[i] = FreeSettings.puzzleSize[i];
			if (size[i]) {
				sizeCount++;
			}
		}
		if (sizeCount == 4) {
			size[4] = true;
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
	}
	
	private void setCheckBoxes() {
		if (size[4]) {
			((CheckBox) findViewById(R.id.chkSize3)).setChecked(size[4]);
			((CheckBox) findViewById(R.id.chkSize3)).setEnabled(false);
			((CheckBox) findViewById(R.id.chkSize4)).setChecked(size[4]);
			((CheckBox) findViewById(R.id.chkSize4)).setEnabled(false);
			((CheckBox) findViewById(R.id.chkSize5)).setChecked(size[4]);
			((CheckBox) findViewById(R.id.chkSize5)).setEnabled(false);
			((CheckBox) findViewById(R.id.chkSize6)).setChecked(size[4]);
			((CheckBox) findViewById(R.id.chkSize6)).setEnabled(false);
			((CheckBox) findViewById(R.id.chkSizeAll)).setChecked(size[4]);
		} else {
			((CheckBox) findViewById(R.id.chkSize3)).setChecked(size[0]);
			((CheckBox) findViewById(R.id.chkSize3)).setEnabled(true);
			((CheckBox) findViewById(R.id.chkSize4)).setChecked(size[1]);
			((CheckBox) findViewById(R.id.chkSize4)).setEnabled(true);
			((CheckBox) findViewById(R.id.chkSize5)).setChecked(size[2]);
			((CheckBox) findViewById(R.id.chkSize5)).setEnabled(true);
			((CheckBox) findViewById(R.id.chkSize6)).setChecked(size[3]);
			((CheckBox) findViewById(R.id.chkSize6)).setEnabled(true);
			((CheckBox) findViewById(R.id.chkSizeAll)).setChecked(size[4]);
		}
		
		if (difficulty[3]) {
			((CheckBox) findViewById(R.id.chkDiffEasy)).setChecked(difficulty[3]);
			((CheckBox) findViewById(R.id.chkDiffEasy)).setEnabled(false);
			((CheckBox) findViewById(R.id.chkDiffMedium)).setChecked(difficulty[3]);
			((CheckBox) findViewById(R.id.chkDiffMedium)).setEnabled(false);
			((CheckBox) findViewById(R.id.chkDiffHard)).setChecked(difficulty[3]);
			((CheckBox) findViewById(R.id.chkDiffHard)).setEnabled(false);
			((CheckBox) findViewById(R.id.chkDiffAll)).setChecked(difficulty[3]);
		} else {
			((CheckBox) findViewById(R.id.chkDiffEasy)).setChecked(difficulty[0]);
			((CheckBox) findViewById(R.id.chkDiffEasy)).setEnabled(true);
			((CheckBox) findViewById(R.id.chkDiffMedium)).setChecked(difficulty[1]);
			((CheckBox) findViewById(R.id.chkDiffMedium)).setEnabled(true);
			((CheckBox) findViewById(R.id.chkDiffHard)).setChecked(difficulty[2]);
			((CheckBox) findViewById(R.id.chkDiffHard)).setEnabled(true);
			((CheckBox) findViewById(R.id.chkDiffAll)).setChecked(difficulty[3]);
		}
		
		((CheckBox) findViewById(R.id.chkTypeSymmetric)).setChecked(symmetric[0]);
		((CheckBox) findViewById(R.id.chkTypeAsymmetric)).setChecked(symmetric[1]);
	}
	
	public void setOption(View v) {
		CheckBox cb = (CheckBox)v;
		
		switch (v.getId()) {
		case R.id.chkSize3 :
			size[0] = cb.isChecked();
			break;
		case R.id.chkSize4 :
			size[1] = cb.isChecked();
			break;
		case R.id.chkSize5 :
			size[2] = cb.isChecked();
			break;
		case R.id.chkSize6 :
			size[3] = cb.isChecked();
			break;
		case R.id.chkDiffEasy :
			difficulty[0] = cb.isChecked();
			break;
		case R.id.chkDiffMedium :
			difficulty[1] = cb.isChecked();
			break;
		case R.id.chkDiffHard :
			difficulty[2] = cb.isChecked();
			break;
		case R.id.chkTypeSymmetric :
			symmetric[0] = cb.isChecked();
			break;
		case R.id.chkTypeAsymmetric :
			symmetric[1] = cb.isChecked();
			break;
		case R.id.chkSizeAll :
			for (int i = 0; i < 5; i++) {
				size[i] = cb.isChecked();
			}
			setCheckBoxes();
			break;
		case R.id.chkDiffAll :
			for (int i = 0; i < 4; i++) {
				difficulty[i] = cb.isChecked();
			}
			setCheckBoxes();
			break;
		}
	}
	
	private void saveSettings() {
		for (int i = 0; i < 4; i++) {
			if (size[i] || size[4]) {
				FreeSettings.enablePuzzleSize(i + 3);
			}
		}
		
		for (int i = 0; i < 4; i++) {
			if (!size[i] && !size[4]) {
				FreeSettings.disablePuzzleSize(i + 3);
			}
		}
		
		for (int i = 0; i < 3; i++) {
			if (difficulty[i] || difficulty[3]) {
				FreeSettings.enableDifficulty(i);
			}
		}
		
		for (int i = 0; i < 3; i++) {
			if (!difficulty[i] && !difficulty[3]) {
				FreeSettings.disableDifficulty(i);
			}
		}
		
		if (symmetric[0]) {
			FreeSettings.enableSymmetric();
		}
		
		if (symmetric[1]) {
			FreeSettings.enableAsymmetric();
		}
		
		if (!symmetric[0]) {
			FreeSettings.disableSymmetric();
		}
		
		if (!symmetric[1]) {
			FreeSettings.disableAsymmetric();
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
		
		Log.d("puzzler", "saving freeplay setings...");
		saveSettings();
	}

	@Override
	protected void onResume() {
		super.onResume();
		
		Log.d("puzzler", "reading freeplay setings...");
		readSettings();
		setCheckBoxes();
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.freesettings);
	}
}
