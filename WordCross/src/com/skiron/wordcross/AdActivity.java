package com.skiron.wordcross;

import com.google.ads.Ad;
import com.google.ads.AdListener;
import com.google.ads.AdRequest;
import com.google.ads.AdRequest.ErrorCode;
import com.google.ads.AdSize;
import com.google.ads.AdView;
import com.skiron.wordcross.tools.Settings;
import com.skiron.wordcross.tools.Sounds;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class AdActivity extends Activity implements AdListener {
	AdView adView;
	AdRequest adRequest;
	ImageView btnContinue;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.adview);
		
		//adView = new AdView(this, AdSize.BANNER, getString(R.string.admob_unit_id));
		adView = (AdView) findViewById(R.id.adView);
		btnContinue = (ImageView) findViewById(R.id.btnContinue);
		
		adView.setAdListener(this);
		
		adRequest = new AdRequest();
		adRequest.addTestDevice(AdRequest.TEST_EMULATOR);				// Emulator
		adRequest.addTestDevice("C85865134D72E9D6E163CED2C2BBBC2A");	// Test Android Device
		
		//LinearLayout layout = (LinearLayout)findViewById(R.id.adlayout);
		
		//layout.addView(adView);
	}
	
	public void morePuzzles(View v) {
		if (Settings.soundOn)
			Sounds.playButton();
		Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.link_skiron)));
		startActivity(intent);
	}
	
	public void moreGames(View v) {
		if (Settings.soundOn)
			Sounds.playButton();
		Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.link_market_devpage)));
		startActivity(intent);
	}
	
	public void onBackPressed() {
		if (adView.isReady())
			finish();
	}
	
	public void clickContinue(View v) {
		if (Settings.soundOn)
			Sounds.playButton();
		
		finish();
	}

	@Override
	protected void onResume() {
		super.onResume();
		
		adView.loadAd(adRequest);
	}

	@Override
	public void onDismissScreen(Ad arg0) {
		// do nothing
		Log.d("puzzler", "onDismissScreen");
	}

	@Override
	public void onFailedToReceiveAd(Ad arg0, ErrorCode arg1) {
		Log.d("puzzler", "onFailedToReceiveAd");
		btnContinue.setVisibility(View.VISIBLE);
	}

	@Override
	public void onLeaveApplication(Ad arg0) {
		// do nothing
		Log.d("puzzler", "onLeaveApplication");
	}

	@Override
	public void onPresentScreen(Ad arg0) {
		// do nothing
		Log.d("puzzler", "onPresentScreen");
	}

	@Override
	public void onReceiveAd(Ad arg0) {
		Log.d("puzzler", "onReceiveAd");
		btnContinue.setVisibility(View.VISIBLE);
	}
}
