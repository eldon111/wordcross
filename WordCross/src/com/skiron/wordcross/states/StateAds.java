package com.skiron.wordcross.states;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;

import com.google.ads.Ad;
import com.google.ads.AdListener;
import com.google.ads.AdRequest;
import com.google.ads.AdRequest.ErrorCode;
import com.google.ads.AdSize;
import com.google.ads.AdView;
import com.skiron.wordcross.App;
import com.skiron.wordcross.tools.Images;

public class StateAds implements State, Storable, OnClickListener, AdListener {
	
	//AdView adView = new AdView((Activity) App.getContext(), AdSize.BANNER, "ad");
	AdView adView;
	
	boolean done = false;
	
	public StateAds() {
		//adView = new AdView((Activity) App.getContext(), AdSize.BANNER, "ad");
		//this((Activity) App.getContext());
	}
	
	public StateAds(Context c) {
		adView = new AdView((Activity) c, AdSize.BANNER, "ad");
}
	
	public StateAds(Activity a) {
			adView = new AdView(a, AdSize.BANNER, "ad");
	}

	@Override
	public void draw(Canvas c) {
		c.drawBitmap(Images.gameBackground, 0, 0, null);
		
		if (adView != null && adView.isReady()) {
			adView.draw(c);
		}
	}

	@Override
	public void update(long elapsedTime) {
		
	}

	@Override
	public void onTouch(MotionEvent event) {
		if (adView != null)
			adView.performClick();
	}

	@Override
	public String checkForStateChange() {
		if (done) {
			return "backState";
		}
		return null;
	}

	@Override
	public String getName() {
		return "StateAds";
	}

	@Override
	public void start() {
		AdRequest adRequest = new AdRequest();
		adRequest.addTestDevice(AdRequest.TEST_EMULATOR);	// Emulator
		adRequest.addTestDevice("35339B9D2B9800EC");		// Test Android Device
		
		//adView.loadAd(new AdRequest());
		adView.loadAd(adRequest);
	}

	@Override
	public void stop() {
		
	}

	@Override
	public void onClick(View v) {
		Log.d("puzzler", "onclick");
	}

	@Override
	public void onDismissScreen(Ad arg0) {
		Log.d("puzzler", "on dismiss screen");
	}

	@Override
	public void onFailedToReceiveAd(Ad arg0, ErrorCode arg1) {
		Log.d("puzzler", "ad failed");
	}

	@Override
	public void onLeaveApplication(Ad arg0) {
		Log.d("puzzler", "on leave application");
	}

	@Override
	public void onPresentScreen(Ad arg0) {
		Log.d("puzzler", "showing ad...");
	}

	@Override
	public void onReceiveAd(Ad arg0) {
		Log.d("puzzler", "ad received");
	}

	@Override
	public void store(Bundle sis) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void restore(Bundle sis) {
		// TODO Auto-generated method stub
		
	}

}
