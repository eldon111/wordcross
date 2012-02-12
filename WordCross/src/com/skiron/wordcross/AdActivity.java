package com.skiron.wordcross;

import com.google.ads.AdRequest;
import com.google.ads.AdSize;
import com.google.ads.AdView;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;

public class AdActivity extends Activity {
	AdView adView;
	AdRequest adRequest;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.adview);
		
		adView = new AdView(this, AdSize.BANNER, "a14d94fa32d0f2c");
		
		adRequest = new AdRequest();
		adRequest.addTestDevice(AdRequest.TEST_EMULATOR);				// Emulator
		adRequest.addTestDevice("C85865134D72E9D6E163CED2C2BBBC2A");	// Test Android Device
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.adlayout);
		
		layout.addView(adView);
	}

	@Override
	protected void onResume() {
		super.onResume();
		
		adView.loadAd(adRequest);
	}
}
