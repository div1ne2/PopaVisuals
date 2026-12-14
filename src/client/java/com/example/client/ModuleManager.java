package com.example.client;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();

    public static void init() {
        MODULES.clear();
        MODULES.add(new JumpCircles());
        MODULES.add(new Trails());
        MODULES.add(new TargetESP());
        MODULES.add(new TargetHUD()); // <-- Добавили новый модуль
        MODULES.add(new WatermarkHUD());
    }

    public static void onTick() {
        for (Module m : MODULES) {
            if (m.isEnabled()) m.onTick();
        }
    }
}
