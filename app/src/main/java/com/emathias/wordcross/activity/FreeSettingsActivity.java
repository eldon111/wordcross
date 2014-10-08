package com.emathias.wordcross.activity;

import com.emathias.wordcross.R;
import com.emathias.wordcross.tools.FreeSettings;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;

import butterknife.ButterKnife;
import butterknife.InjectView;
import butterknife.OnClick;

public class FreeSettingsActivity extends Activity {
    
    @InjectView(R.id.chkSize3)
    CheckBox chkSize3;
    @InjectView(R.id.chkSize4)
    CheckBox chkSize4;
    @InjectView(R.id.chkSize5)
    CheckBox chkSize5;
    @InjectView(R.id.chkSize6)
    CheckBox chkSize6;

    @InjectView(R.id.chkDiffEasy)
    CheckBox chkDiffEasy;
    @InjectView(R.id.chkDiffMedium)
    CheckBox chkDiffMedium;
    @InjectView(R.id.chkDiffHard)
    CheckBox chkDiffHard;

    @InjectView(R.id.chkTypeSymmetric)
    CheckBox chkTypeSymmetric;
    @InjectView(R.id.chkTypeAsymmetric)
    CheckBox chkTypeAsymmetric;
    
    @OnClick(R.id.chkSize3)
    public void onClickSize3() {
        chkSize3.setChecked(!chkSize3.isChecked());
        FreeSettings.setPuzzleSize(3, chkSize3.isChecked());
    }

    @OnClick(R.id.chkSize4)
    public void onClickSize4() {
        chkSize4.setChecked(!chkSize4.isChecked());
        FreeSettings.setPuzzleSize(4, chkSize4.isChecked());
    }

    @OnClick(R.id.chkSize5)
    public void onClickSize5() {
        chkSize5.setChecked(!chkSize5.isChecked());
        FreeSettings.setPuzzleSize(5, chkSize5.isChecked());
    }

    @OnClick(R.id.chkSize6)
    public void onClickSize6() {
        chkSize6.setChecked(!chkSize6.isChecked());
        FreeSettings.setPuzzleSize(6, chkSize6.isChecked());
    }

    @OnClick(R.id.chkDiffEasy)
    public void onClickDiffEasy() {
        chkDiffEasy.setChecked(!chkDiffEasy.isChecked());
        FreeSettings.setDifficulty(FreeSettings.EASY, chkDiffEasy.isChecked());
    }

    @OnClick(R.id.chkDiffMedium)
    public void onClickDiffMedium() {
        chkDiffMedium.setChecked(!chkDiffMedium.isChecked());
        FreeSettings.setDifficulty(FreeSettings.MEDIUM, chkDiffMedium.isChecked());
    }

    @OnClick(R.id.chkDiffHard)
    public void onClickDiffHard() {
        chkDiffHard.setChecked(!chkDiffHard.isChecked());
        FreeSettings.setDifficulty(FreeSettings.HARD, chkDiffHard.isChecked());
    }

    @OnClick(R.id.chkTypeSymmetric)
    public void onClickTypeSymmetric() {
        chkTypeSymmetric.setChecked(!chkTypeSymmetric.isChecked());
        FreeSettings.setSymmetric(chkTypeSymmetric.isChecked());
    }

    @OnClick(R.id.chkTypeAsymmetric)
    public void onClickTypeAsymmetric() {
        chkTypeAsymmetric.setChecked(!chkTypeAsymmetric.isChecked());
        FreeSettings.setAsymmetric(chkTypeAsymmetric.isChecked());
    }
    
	@Override
	protected void onPause() {
		super.onPause();
		
		Log.d("puzzler", "saving freeplay setings...");
//		saveSettings();
	}

	@Override
	protected void onResume() {
		super.onResume();
		
		Log.d("puzzler", "reading freeplay setings...");
//		readSettings();
//		setCheckBoxes();
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.freesettings);
        ButterKnife.inject(this);

        chkSize3.setChecked(FreeSettings.getPuzzleSize(3));
        chkSize4.setChecked(FreeSettings.getPuzzleSize(4));
        chkSize5.setChecked(FreeSettings.getPuzzleSize(5));
        chkSize6.setChecked(FreeSettings.getPuzzleSize(6));

        chkDiffEasy.setChecked(FreeSettings.getDifficulty(FreeSettings.EASY));
        chkDiffMedium.setChecked(FreeSettings.getDifficulty(FreeSettings.MEDIUM));
        chkDiffHard.setChecked(FreeSettings.getDifficulty(FreeSettings.HARD));

        chkTypeSymmetric.setChecked(FreeSettings.getSymmetric());
        chkTypeAsymmetric.setChecked(FreeSettings.getAsymmetric());
	}
}
