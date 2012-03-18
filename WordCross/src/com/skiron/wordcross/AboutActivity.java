package com.skiron.wordcross;

import java.util.regex.Pattern;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.text.util.Linkify;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.ScrollView;
import android.widget.TextView;

public class AboutActivity extends Activity implements OnTouchListener {
	
	ScrollView scroll;
	ScrollUpdate scrollUpdate;
	Handler handler;
	
	final long POST_DELAY = 500; // Delay to start the auto-scrolling	
	
	final int SCROLL_Y_INC = 1; // How far to scroll the view in each increment

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.about);
		
		handler = new Handler();
		scrollUpdate = new ScrollUpdate();
		
		scroll = (ScrollView)findViewById(R.id.about_scrollview);		
		scroll.setHorizontalScrollBarEnabled(false);
		scroll.setVerticalScrollBarEnabled(false);
		scroll.setOnTouchListener(this);
		
		/*ImageView image1 = (ImageView)findViewById(R.id.about_imageview_1);
		ImageView image2 = (ImageView)findViewById(R.id.about_imageview_2);
		
		image1.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
		image1.setAdjustViewBounds(true);
		image2.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
		image2.setAdjustViewBounds(true);*/
		
		TextView copyright = (TextView)findViewById(R.id.about_copyright);
		TextView skironLink = (TextView)findViewById(R.id.text_link_skiron);
		TextView skironLinkFacebook = (TextView)findViewById(R.id.text_link_skiron_facebook);
		TextView skironLinkMarket = (TextView)findViewById(R.id.text_link_skiron_market);
		
		copyright.setText(Html.fromHtml("Copyright &copy;2012 by Skiron Studios, LLC"));
		
		Pattern skironLinkPattern = Pattern.compile((String)skironLink.getText());
		Linkify.addLinks(skironLink, skironLinkPattern, "http://");
		
		//String facebookLink = (String)skironLinkFacebook.getText();
		String facebookLink = this.getString(R.string.link_skiron_facebook);
		String html = "<a href=\"" + facebookLink + "\">Facebook</a>";
		String text = "Visit us on " + html;
		
		skironLinkFacebook.setMovementMethod(LinkMovementMethod.getInstance());
		skironLinkFacebook.setText(Html.fromHtml(text));
		
		skironLink.setLinkTextColor(Color.YELLOW);
		skironLinkFacebook.setLinkTextColor(Color.YELLOW);
		
		String marketLink = this.getString(R.string.link_market_devpage);
		html = "<a href=\"" + marketLink + "\">More Games</a>";
		//text = "Visit us on " + html;
		
		skironLinkMarket.setMovementMethod(LinkMovementMethod.getInstance());
		skironLinkMarket.setText(Html.fromHtml(html));
		skironLinkMarket.setLinkTextColor(Color.YELLOW);
	}

	@Override
	protected void onStart() {
		super.onStart();
	}

	@Override
	protected void onResume() {
		super.onResume();
		
		handler.postDelayed(scrollUpdate, POST_DELAY);		
	}
	
	@Override
	protected void onPause() {
		super.onPause();
		
		handler.removeCallbacks(scrollUpdate);
	}
	
	@Override
	protected void onStop() {
		super.onStop();
	}

	public boolean onTouch(View v, MotionEvent event) {
		if(event.getAction() == MotionEvent.ACTION_UP) {
			handler.postDelayed(scrollUpdate, POST_DELAY);
		} else {
			handler.removeCallbacks(scrollUpdate);			
		}
		
		scroll.onTouchEvent(event);
		
		return true;
	}
	
	class ScrollUpdate implements Runnable {
		public void run() {
			scroll.smoothScrollBy(0, SCROLL_Y_INC);
			
			handler.removeCallbacks(scrollUpdate);
			handler.post(scrollUpdate);			
		}
	}
}
