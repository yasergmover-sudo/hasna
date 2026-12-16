package com.yasser.hasna;

import android.app.Application;

public class App extends Application {
    @Override public void onCreate() {
        super.onCreate();
        Core.init(this);
        Data.loadAsync(this);
    }
}
