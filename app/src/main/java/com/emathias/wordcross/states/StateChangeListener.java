package com.emathias.wordcross.states;

import android.os.Bundle;

public interface StateChangeListener {
    public void onStateChangeRequested(String stateName, Bundle args);
}
