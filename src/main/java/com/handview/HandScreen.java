package com.handview;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.function.Consumer;

public class HandScreen extends Screen {
    private boolean offhand;

    public HandScreen() {
        super(Text.literal("HandView"));
    }

    @Override
    protected void init() {
        Config.HandSettings s = offhand ? Config.INSTANCE.off : Config.INSTANCE.main;
        int left = width / 2 - 132, right = width / 2 + 2, top = 20;

        button(left, top, 264, "Editing: " + (offhand ? "OFF HAND" : "MAIN HAND") + " (click to switch)",
                () -> offhand = !offhand);

        slider(left, top + 22, "Pos X", -1, 1, s.x, v -> s.x = v);
        slider(left, top + 44, "Pos Y", -1, 1, s.y, v -> s.y = v);
        slider(left, top + 66, "Pos Z", -1, 1, s.z, v -> s.z = v);
        slider(left, top + 88, "Scale", 0.1f, 2, s.scale, v -> s.scale = v);
        slider(right, top + 22, "Rot X", -180, 180, s.rotX, v -> s.rotX = v);
        slider(right, top + 44, "Rot Y", -180, 180, s.rotY, v -> s.rotY = v);
        slider(right, top + 66, "Rot Z", -180, 180, s.rotZ, v -> s.rotZ = v);

        button(right, top + 88, 130, "Hand: " + (s.hidden ? "Hidden" : "Shown"), () -> s.hidden = !s.hidden);
        button(left, top + 110, 130, "Swing anim: " + (s.noSwing ? "OFF" : "ON"), () -> s.noSwing = !s.noSwing);
        button(right, top + 110, 130, "Equip anim: " + (s.noEquip ? "OFF" : "ON"), () -> s.noEquip = !s.noEquip);

        button(left, top + 132, 130, "Reset this hand", () -> {
            if (offhand) Config.INSTANCE.off = new Config.HandSettings();
            else Config.INSTANCE.main = new Config.HandSettings();
        });
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(right, top + 132, 130, 20).build());
    }

    private void button(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    private void slider(int x, int y, String name, float min, float max, float current, Consumer<Float> setter) {
        double start = Math.max(0, Math.min(1, (current - min) / (max - min)));
        SliderWidget w = new SliderWidget(x, y, 130, 20, Text.empty(), start) {
            {
                updateMessage();
            }

            private float real() {
                return Math.round((min + (float) value * (max - min)) * 100f) / 100f;
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(name + ": " + real()));
            }

            @Override
            protected void applyValue() {
                setter.accept(real());
            }
        };
        addDrawableChild(w);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // No dark background, so you can see your hands while editing
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 7, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
