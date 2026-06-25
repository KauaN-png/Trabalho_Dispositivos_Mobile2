package com.example.trabalho1;

import android.app.Application;

import com.parse.Parse;
import com.parse.ParseObject;

public class ParseApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Register custom Parse subclass
        ParseObject.registerSubclass(ChamadoParse.class);

        // Initialize Parse (Back4App) usando BuildConfig
        Parse.initialize(new Parse.Configuration.Builder(this)
                .applicationId(BuildConfig.PARSE_APP_ID)
                .clientKey(BuildConfig.PARSE_CLIENT_KEY)
                .server(BuildConfig.PARSE_SERVER_URL)
                .build()
        );
    }
}
