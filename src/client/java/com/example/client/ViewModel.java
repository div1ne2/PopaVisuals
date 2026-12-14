package com.example.client;

public class ViewModel extends Module {
    // Смещения (в блоках)
    public float offsetX = 0.0f;
    public float offsetY = 0.0f;
    public float offsetZ = 0.0f;

    // Масштаб
    public float scale = 1.0f;

    // Повороты (в градусах)
    public float rotX = 0.0f;
    public float rotY = 0.0f;
    public float rotZ = 0.0f;

    public ViewModel() {
        super("ViewModel");
    }
}
