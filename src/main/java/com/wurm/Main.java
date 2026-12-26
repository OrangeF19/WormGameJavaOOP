package com.wurm;

import com.wurm.view.MainApp;

/**
 * Entry point. Starts the JavaFX game by default, or the console UI with
 * {@code --console}.
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--console".equals(args[0])) {
            ConsoleMain.main(args);
            return;
        }
        MainApp.launchApp(args);
    }
}
