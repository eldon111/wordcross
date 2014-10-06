package com.emathias.wordcross.tools;

import java.io.Serializable;
import java.util.List;

public class ArcadeLevels {
	public List<Category> categories; // = new Category[4];

    public long totalMoves;
    public long totalGamesPlayed;
    public long totalGamesFinished;
	
//	public static void loadSettings() {
//		Context context = App.getContext();
//
//		for (int i = 0; i < 4; i++) {
//			categories[i] = new Category();
//		}
//
////        ArcadeSettings settings = (new Gson()).fromJson(new InputStreamReader(context.getResources().openRawResource(R.raw.arcadelevels)), ArcadeSettings.class);
//
//		SAXBuilder builder = new SAXBuilder();
//		try {
//			Document doc = builder.build(
//					context.getResources().openRawResource(R.raw.arcadesettings));
//
//			Element root = doc.getRootElement();
//
//			@SuppressWarnings("unchecked")
//			List<Element> cats = root.getChildren("category");
//			for (int i = 0; i < cats.size(); i++) {
//				Element cat = cats.get(i);
//
//				int size = cat.getAttribute("size").getIntValue();
//
//				if (size < 3 || size > 6)
//					return;
//
//				categories[i] = new Category();
//
//				@SuppressWarnings("unchecked")
//				List<Element> levels = cat.getChildren("level");
//
//                for (Element level : levels) {
//                    int num = level.getAttribute("num").getIntValue();
//                    int percent = Integer.parseInt(level.getChild("removepercent").getText());
//                    int sym = Integer.parseInt(level.getChild("symmetric").getText());
//                    boolean symmetric = (sym == 1);
//
//                    categories[i].addLevel(num, size, percent, symmetric);
//                    categories[i].getLevel(num).goldTime =
//                            Integer.parseInt(level.getChild("goldtime").getText());
//                    categories[i].getLevel(num).silverTime =
//                            Integer.parseInt(level.getChild("silvertime").getText());
//                    categories[i].getLevel(num).bronzeTime =
//                            Integer.parseInt(level.getChild("bronzetime").getText());
//                }
//
//				//getCategory(context, size);
//			}
//
//
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
	
	public Category getCategory(int size) {
//		if (categories[size - 3] == null) {
//			loadSettings();
//      }
		return categories.get(size - 3);
	}
	
	public static class Category {
        public int size;
//		private HashMap<Integer, Level> levels = new HashMap<>();
        public List<Level> levels;
//		public int numOfLevels = 0;
		
//		public void addLevel(int levelNum, int percent, boolean sym) {
//			levels.put(num, new Level(size, percent, sym));
//            levels.add(levelNum, new Level(size, percent, sym));
//			numOfLevels++;
//		}
		
//		public Level getLevel(int levelNum) {
//			return levels.get(levelNum);
//		}
//
		public int getNumOfLevels() {
			return levels.size();
		}
	}
	
	public static class Level implements Serializable {
        // attributes
        public int levelNum;
        public int removeCount;
        public boolean symmetric;
        
        // stats w/ defaults
        public boolean complete = false;
        public boolean locked = true;
        public long bestTime = 0;

		public long bronzeTimeLimit = 30;
		public long silverTimeLimit = 20;
		public long goldTimeLimit = 10;
	}
}
