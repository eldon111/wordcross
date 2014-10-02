package com.emathias.wordcross.game;

import android.graphics.Bitmap;

import com.emathias.wordcross.App;
import com.squareup.picasso.Picasso;

import java.io.IOException;

public class AsyncImage {

    private Bitmap image;

    public AsyncImage(String path, int width, int height) {
//        Picasso.with(App.getContext()).load(path).resize(width, height).into(this);
        try {
            image = Picasso.with(App.getContext()).load(path).resize(width, height).get();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Bitmap getImage() {
        return image;
    }
}