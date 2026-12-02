package com.example.blockcounter;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class BlockCounterScreen extends Screen {
    private TextFieldWidget field;
    private boolean dragging = false;
    private int dragOffX, dragOffY;
    private boolean validId = true;

    public BlockCounterScreen() {
        super(Text.literal("Block Counter"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = height / 2 - 40;

        field = new TextFieldWidget(textRenderer, cx - 100, top + 14, 200, 20, Text.literal("Block ID"));
        field.setMaxLength(100);
        field.setText(Config.I.trackedBlock);
        field.setChangedListener(s -> {
            String t = s.trim();
            if (!t.contains(":")) t = "minecraft:" + t;
            Identifier id = Identifier.tryParse(t);
            validId = id != null && Registries.BLOCK.containsId(id);
            if (validId) {
                Config.I.trackedBlock = id.toString();
                Config.I.dirty = true;
            }
        });
        addDrawableChild(field);

        addDrawableChild(ButtonWidget.builder(visibleLabel(), b -> {
            Config.I.visible = !Config.I.visible;
            b.setMessage(visibleLabel());
            Config.I.dirty = true;
        }).dimensions(cx - 100, top + 42, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Reset count"), b -> {
            Config.I.counts.put(Config.I.trackedBlock, 0);
            Config.I.dirty = true;
        }).dimensions(cx + 2, top + 42, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(cx - 50, top + 70, 100, 20).build());
    }

    private Text visibleLabel() {
        return Text.literal("HUD: " + (Config.I.visible ? "Shown" : "Hidden"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Screen.render() already draws the background in 1.21.6+, so don't call renderBackground again.
        super.render(ctx, mouseX, mouseY, delta);

        int cx = width / 2;
        int top = height / 2 - 40;
        ctx.drawCenteredTextWithShadow(textRenderer, "Block Counter", cx, top - 10, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Block to track (e.g. minecraft:obsidian)", cx - 100, top + 3, 0xFFAAAAAA);
        if (!validId) {
            ctx.drawTextWithShadow(textRenderer, "Unknown block id", cx - 100, top + 96, 0xFFFF5555);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag the panel to move it", cx, height - 20, 0xFFFFFF55);

        HudRenderer.draw(ctx, true); // always shown while editing
    }

    private boolean overPanel(double mx, double my) {
        return mx >= Config.I.x && mx <= Config.I.x + HudRenderer.W
                && my >= Config.I.y && my <= Config.I.y + HudRenderer.H;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0 && overPanel(click.x(), click.y())) {
            dragging = true;
            dragOffX = (int) click.x() - Config.I.x;
            dragOffY = (int) click.y() - Config.I.y;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging) {
            Config.I.x = (int) click.x() - dragOffX;
            Config.I.y = (int) click.y() - dragOffY;
            HudRenderer.clamp(width, height);
            Config.I.dirty = true;
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging && click.button() == 0) {
            dragging = false;
            Config.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
