package com.emathias.wordcross.tools;

import java.util.HashMap;
import java.util.List;

import org.jdom.Document;
import org.jdom.Element;
import org.jdom.input.SAXBuilder;

import com.emathias.wordcross.App;
import com.emathias.wordcross.R;

import android.content.Context;

public class ArcadeSettings {
	private static Category[] categories = new Category[4];
	
	public static void loadSettings() {
		Context context = App.getContext();
		
		for (int i = 0; i < 4; i++) {
			categories[i] = new Category();
		}
		
		
		SAXBuilder builder = new SAXBuilder();
		try {
			Document doc = builder.build(
					context.getResources().openRawResource(R.raw.arcadesettings));
			
			Element root = doc.getRootElement();
			
			@SuppressWarnings("unchecked")
			List<Element> cats = root.getChildren("category");
			for (int i = 0; i < cats.size(); i++) {
				Element cat = cats.get(i);
				
				int size = cat.getAttribute("size").getIntValue();
				
				if (size < 3 || size > 6)
					return;
				
				categories[i] = new Category();
				
				@SuppressWarnings("unchecked")
				List<Element> levels = cat.getChildren("level");
				
				for (int j = 0; j < levels.size(); j++) {
					Element level = levels.get(j);
					int num = level.getAttribute("num").getIntValue();
					int percent = Integer.parseInt(level.getChild("removepercent").getText());
					int sym = Integer.parseInt(level.getChild("symmetric").getText());
					boolean symmetric = (sym == 1);
					
					categories[i].addLevel(num, size, percent, symmetric);
					categories[i].getLevel(num).goldTime =
							Integer.parseInt(level.getChild("goldtime").getText());
					categories[i].getLevel(num).silverTime =
							Integer.parseInt(level.getChild("silvertime").getText());
					categories[i].getLevel(num).bronzeTime =
							Integer.parseInt(level.getChild("bronzetime").getText());
				}
				
				//getCategory(context, size);
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static Category getCategory(int size) {
		if (categories[size - 3] == null)
			loadSettings();
		return categories[size - 3];
	}
	
	public static class Category {
		private HashMap<Integer, Level> levels = new HashMap<Integer, Level>();
		public int numOfLevels = 0;
		
		public void addLevel(int num, int size, int percent, boolean sym) {
			levels.put(num, new Level(size, percent, sym));
			numOfLevels++;
		}
		
		public Level getLevel(int levelNum) {
			return levels.get(levelNum);
		}
		
		public int getNumOfLevels() {
			return levels.size();
		}
	}
	
	public static class Level {
		public int puzzleSize;
		public int removePercent;
		public boolean symmetric;
		
		public long bronzeTime = 30;
		public long silverTime = 20;
		public long goldTime = 10;
		
		public Level(int s, int percent, boolean sym) {
			puzzleSize = s;
			removePercent = percent;
			symmetric = sym;
		}
	}
}
