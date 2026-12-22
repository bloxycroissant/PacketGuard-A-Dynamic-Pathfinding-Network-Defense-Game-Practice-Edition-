package io.github.Fanatic_Four_PacketGuard.lwjgl3;

import org.lwjgl.glfw.GLFW;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils;

import io.github.Fanatic_Four_PacketGuard.Main;

public class Lwjgl3Launcher {
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return;

        if (UIUtils.isLinux) {
            String display = System.getenv("DISPLAY");
            if (display != null && !display.isEmpty()) {
                GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11);
            }
        }

        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new Main(), getDefaultConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("PacketGuard");
        configuration.useVsync(true);
        configuration.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);

        // Resizable windowed mode (no fullscreen)
        configuration.setWindowedMode(1280, 720);
        configuration.setResizable(true);

        // PacketGuard Logo as window icon
        configuration.setWindowIcon("PacketGuardAssets/Logo & Assets/PacketGuard Logo.png");
        return configuration;
    }
}
