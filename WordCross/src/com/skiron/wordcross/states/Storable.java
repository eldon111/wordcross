package com.skiron.wordcross.states;

import android.os.Bundle;

public interface Storable {
	public void store(Bundle sis);
	public void restore(Bundle sis);
}
