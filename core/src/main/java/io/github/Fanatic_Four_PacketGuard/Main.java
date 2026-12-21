package io.github.Fanatic_Four_PacketGuard;

import com.badlogic.gdx.Game;

import io.github.Fanatic_Four_PacketGuard.screens.SplashScreen;

public class Main extends Game {
    @Override
    public void create() {
        setScreen(new SplashScreen(this));
    }
}
