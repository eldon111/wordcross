package com.emathias.wordcross.tools;

import android.content.Context;
import android.content.res.AssetManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.util.Log;

import com.emathias.wordcross.App;
import com.emathias.wordcross.R;

import java.util.HashMap;

public class Sounds {
	private static SoundPool soundPool;
	private static HashMap<Integer, Integer> soundPoolMap;
	private static HashMap<Integer, Integer> streamIDs;
	private static AudioManager audioManager;
	private static Context context;
	
	private static MediaPlayer mp;
	//private static Context context;
	
	public static final int TILE_SELECT = 0;
	public static final int TILE_DROP = 1;
	public static final int TILE_ERROR = 2;
	public static final int BUTTON = 3;
	public static final int START_BUTTON = 4;
	public static final int PUZZLE_START = 5;
	public static final int PUZZLE_COMPLETE = 6;
	public static final int GAMEPLAY_MUSIC = 7;
	public static final int THEME_MUSIC = 8;
	
	public static boolean loaded = false;
	
	public static void init() {
		Sounds.context = App.getContext();
		
		soundPool = new SoundPool(4, AudioManager.STREAM_MUSIC, 0);
	    soundPoolMap = new HashMap<Integer, Integer>();
	    //streamIDs = new HashMap<Integer, Integer>();
	    audioManager = (AudioManager)App.getContext().getSystemService(Context.AUDIO_SERVICE);
	}
	
	public static void addSound(int index, String filename) {
		//soundPoolMap.put(index, soundPool.load(App.getContext(), soundID, 1));
		
		try {
			AssetManager assets = context.getResources().getAssets();
			soundPoolMap.put(index, soundPool.load(assets.openFd(filename), 1));
			//InputStream buffer = new BufferedInputStream((assets.open(filename)));
			//bitmap = BitmapFactory.decodeStream(buffer);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void loadSounds() {
		addSound(TILE_SELECT, "tile_select.ogg");
		addSound(TILE_DROP, "tile_drop.ogg");
		addSound(TILE_ERROR, "tile_error.ogg");
		addSound(BUTTON, "button.ogg");
		addSound(START_BUTTON, "start_button.ogg");
		addSound(PUZZLE_START, "puzzle_start.ogg");
		addSound(PUZZLE_COMPLETE, "puzzle_complete.ogg");
		//addSound(GAMEPLAY_MUSIC, "gameplay.ogg");
		//addSound(THEME_MUSIC, "theme.ogg");
		
		loaded = true;
	}
	
	// for program exit
	public static void stopAllSounds() {
		Log.d("puzzler", "stopping music...");
		stopLoopingMusic();
	}
	
	public static void playSound(int index) {
		if (!loaded)
			return;
		
		float streamVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
		streamVolume = streamVolume / audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
		//streamIDs.put(index,
				soundPool.play(soundPoolMap.get(index), streamVolume, streamVolume, 1, 0, 1f);//);
	}
	 
	public static void playLoopedSound(int index) {
		if (!loaded)
			return;
		
		float streamVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
	    streamVolume = streamVolume / audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
	    streamIDs.put(index,
	    		soundPool.play(soundPoolMap.get(index), streamVolume, streamVolume, 1, -1, 1f));
	}
	
	public static void stopLoopedSound(int index) {
		soundPool.stop(streamIDs.get(index));
		streamIDs.remove(index); // no longer needed
	}
	
	public static void playTileSelect() {
		playSound(TILE_SELECT);
	}
	
	public static void playTileDrop() {
		playSound(TILE_DROP);
	}
	
	public static void playTileError() {
		playSound(TILE_ERROR);
	}
	
	public static void playButton() {
		playSound(BUTTON);
	}
	
	public static void playStartButton() {
		playSound(START_BUTTON);
	}
	
	public static void playPuzzleStart() {
		playSound(PUZZLE_START);
	}
	
	public static void playPuzzleComplete() {
		playSound(PUZZLE_COMPLETE);
	}
	
	public static void startThemeMusic() {
		//playLoopedSound(GAMEPLAY_MUSIC);
		if (mp != null) {
			mp.stop();
			mp.release();
		}
		
		mp = MediaPlayer.create(App.getContext(), R.raw.theme);
		mp.setLooping(true);
		/*try {
			mp.prepareAsync();
		} catch (IllegalStateException e) {
			e.printStackTrace();
		}*/
		mp.start();
	}
	
	public static void stopGameplayMusic() {
		//stopLoopedSound(GAMEPLAY_MUSIC);
		mp.pause();
		mp.seekTo(0);
	}
	
	public static void startGameplayMusic() {
		//playLoopedSound(THEME_MUSIC);
		if (mp != null) {
			mp.stop();
			mp.release();
		}
		
		mp = MediaPlayer.create(App.getContext(), R.raw.gameplay);
		mp.setLooping(true);
		/*try {
			mp.prepareAsync();
		} catch (IllegalStateException e) {
			e.printStackTrace();
		}*/
		mp.start();
	}
	
	public static void stopThemeMusic() {
		//stopLoopedSound(THEME_MUSIC);
		mp.pause();
		mp.seekTo(0);
	}
	
	public static void stopLoopingMusic() {
		Log.d("puzzler", "stopping music...");
		if (mp != null) {
			mp.stop();
			mp.release();
			mp = null;
		}
	}
	
	public static void pauseMusic() {
		if (mp != null) {
			try {
				mp.pause();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	
	public static void restartMusic() {
		if (mp != null && !mp.isPlaying()) {
			mp.start();
		}
	}
	
	public static boolean isMusicPlaying() {
		if (mp != null) {
			return mp.isPlaying();
		} else {
			return false;
		}
	}
}
