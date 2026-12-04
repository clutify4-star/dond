package com.donutgambler;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** Settings menu: open with /gl menu. Changes apply instantly and are saved. */
public class MenuScreen extends Screen {
    private final Screen parent;
    private int top;

    public MenuScreen(Screen parent) {
        super(Component.literal("Donut Gambler"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int bw = 150, gap = 6, rh = 24;
        int xl = this.width / 2 - bw - gap / 2;
        int xr = this.width / 2 + gap / 2;
        top = Math.max(30, this.height / 2 - 96);
        int y = top;

        // Row 0
        btn(xl, y, () -> "Aura: " + onOff(Cfg.INSTANCE.aura), () -> Cfg.INSTANCE.aura = !Cfg.INSTANCE.aura);
        btn(xr, y, () -> "Sky: " + Opt.SKY[Opt.clamp(Cfg.INSTANCE.skyStyle, Opt.SKY.length)],
                () -> Cfg.INSTANCE.skyStyle = (Cfg.INSTANCE.skyStyle + 1) % Opt.SKY.length);
        y += rh;

        // Row 1
        btn(xl, y, () -> "Shape: " + Opt.AURA_SHAPES[Opt.clamp(Cfg.INSTANCE.auraShape, Opt.AURA_SHAPES.length)],
                () -> Cfg.INSTANCE.auraShape = (Cfg.INSTANCE.auraShape + 1) % Opt.AURA_SHAPES.length);
        btn(xr, y, () -> "Sky colour: " + Opt.COLOR_NAMES[Opt.clamp(Cfg.INSTANCE.skyColor, Opt.COLOR_NAMES.length)],
                () -> Cfg.INSTANCE.skyColor = (Cfg.INSTANCE.skyColor + 1) % Opt.COLOR_NAMES.length);
        y += rh;

        // Row 2
        btn(xl, y, () -> "Particle: " + Opt.PARTICLES[Opt.clamp(Cfg.INSTANCE.auraParticle, Opt.PARTICLES.length)],
                () -> Cfg.INSTANCE.auraParticle = (Cfg.INSTANCE.auraParticle + 1) % Opt.PARTICLES.length);
        btn(xr, y, () -> "Sky speed: " + Opt.LEVELS[Opt.clamp(Cfg.INSTANCE.skySpeed, 3)],
                () -> Cfg.INSTANCE.skySpeed = (Cfg.INSTANCE.skySpeed + 1) % 3);
        y += rh;

        // Row 3
        btn(xl, y, () -> "Aura size: " + Opt.LEVELS[Opt.clamp(Cfg.INSTANCE.auraSize, 3)],
                () -> Cfg.INSTANCE.auraSize = (Cfg.INSTANCE.auraSize + 1) % 3);
        btn(xr, y, () -> "Sky brightness: " + Opt.LEVELS[Opt.clamp(Cfg.INSTANCE.skyIntensity, 3)],
                () -> Cfg.INSTANCE.skyIntensity = (Cfg.INSTANCE.skyIntensity + 1) % 3);
        y += rh;

        // Row 4
        btn(xl, y, () -> "Blue when losing: " + onOff(Cfg.INSTANCE.auraReactive),
                () -> Cfg.INSTANCE.auraReactive = !Cfg.INSTANCE.auraReactive);
        btn(xr, y, () -> "Stats panel: " + onOff(Cfg.INSTANCE.hud), () -> Cfg.INSTANCE.hud = !Cfg.INSTANCE.hud);
        y += rh;

        // Row 5
        btn(xl, y, () -> "Panel: " + Opt.CORNERS[Opt.clamp(Cfg.INSTANCE.corner, 4)],
                () -> Cfg.INSTANCE.corner = (Cfg.INSTANCE.corner + 1) % 4);
        btn(xr, y, () -> "Profit graph: " + onOff(Cfg.INSTANCE.graph), () -> Cfg.INSTANCE.graph = !Cfg.INSTANCE.graph);
        y += rh;

        // Row 6
        btn(xl, y, () -> "Chat feed: " + onOff(Cfg.INSTANCE.chatFeed), () -> Cfg.INSTANCE.chatFeed = !Cfg.INSTANCE.chatFeed);
        btn(xr, y, () -> "Auction feed: " + onOff(Cfg.INSTANCE.auctionFeed),
                () -> Cfg.INSTANCE.auctionFeed = !Cfg.INSTANCE.auctionFeed);
        y += rh;

        // Row 7
        btn(xl, y, () -> "Reset session", () -> {
            Cfg.INSTANCE.sessionNet = 0;
            Cfg.INSTANCE.sessionStart = System.currentTimeMillis();
        });
        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
                .bounds(xr, y, bw, 20).build());
    }

    private void btn(int x, int y, Supplier<String> label, Runnable action) {
        this.addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            action.run();
            Cfg.INSTANCE.save();
            b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, 150, 20).build());
    }

    private static String onOff(boolean v) {
        return v ? "ON" : "OFF";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        String title = "Donut Gambler Settings";
        graphics.text(this.font, title, this.width / 2 - this.font.width(title) / 2, top - 14, 0xFFFFFFFF, true);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
