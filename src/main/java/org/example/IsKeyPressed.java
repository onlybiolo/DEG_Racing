package org.example;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

public class IsKeyPressed
{
    private static boolean wPressed;
    private static boolean aPressed;
    private static boolean sPressed;
    private static boolean dPressed;

    public static boolean iswPressed() { return wPressed; }
    public static boolean isaPressed() { return aPressed; }
    public static boolean issPressed() { return sPressed; }
    public static boolean isdPressed() { return dPressed; }

    public static void registraTasti(Scene scena)
    {
        scena.setOnKeyPressed( event -> {
            if (event.getCode() == KeyCode.W ) wPressed = true;
            if (event.getCode() == KeyCode.A ) aPressed = true;
            if (event.getCode() == KeyCode.S ) sPressed = true;
            if (event.getCode() == KeyCode.D ) dPressed = true;
        });

        scena.setOnKeyReleased( event -> {
            if (event.getCode() == KeyCode.A ) aPressed = false;
            if (event.getCode() == KeyCode.S ) sPressed = false;
            if (event.getCode() == KeyCode.D ) dPressed = false;
            if (event.getCode() == KeyCode.W ) wPressed = false;
        });
    }
}