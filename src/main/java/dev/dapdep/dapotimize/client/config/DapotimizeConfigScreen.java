package dev.dapdep.dapotimize.client.config;

import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.DapotimizeConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class DapotimizeConfigScreen extends Screen {
    private static final int BUTTON_HEIGHT = 20;
    private static final int ROW_SPACING = 23;
    private static final int[] BLOCK_ENTITY_DISTANCES = {16, 24, 32, 40, 48, 64, 96, 128};
    private static final int[] PARTICLE_BUDGETS = {100, 150, 250, 350, 450, 650, 900, 1200, 1800, 2500, 3500, 5000};

    private final Screen parent;

    public DapotimizeConfigScreen(Screen parent) {
        super(Text.literal("Pengaturan Dapotimize"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        DapotimizeConfig config = ConfigManager.get();
        int buttonWidth = Math.min(340, Math.max(160, this.width - 32));
        int left = (this.width - buttonWidth) / 2;
        int top = Math.max(34, (this.height - 7 * ROW_SPACING) / 2);

        this.addDrawableChild(ButtonWidget.builder(blockEntityCullingText(config), button -> {
            config.blockEntityCullingEnabled = !config.blockEntityCullingEnabled;
            saveAndUpdate(button, blockEntityCullingText(config));
        }).dimensions(left, top, buttonWidth, BUTTON_HEIGHT).build());

        this.addDrawableChild(ButtonWidget.builder(blockEntityDistanceText(config), button -> {
            config.blockEntityRenderDistance = nextValue(config.blockEntityRenderDistance, BLOCK_ENTITY_DISTANCES);
            saveAndUpdate(button, blockEntityDistanceText(config));
        }).dimensions(left, top + ROW_SPACING, buttonWidth, BUTTON_HEIGHT).build());

        this.addDrawableChild(ButtonWidget.builder(frustumCacheText(config), button -> {
            config.frustumCacheEnabled = !config.frustumCacheEnabled;
            saveAndUpdate(button, frustumCacheText(config));
        }).dimensions(left, top + ROW_SPACING * 2, buttonWidth, BUTTON_HEIGHT).build());

        this.addDrawableChild(ButtonWidget.builder(skyColorCacheText(config), button -> {
            config.skyColorCacheEnabled = !config.skyColorCacheEnabled;
            saveAndUpdate(button, skyColorCacheText(config));
        }).dimensions(left, top + ROW_SPACING * 3, buttonWidth, BUTTON_HEIGHT).build());

        this.addDrawableChild(ButtonWidget.builder(particleBudgetEnabledText(config), button -> {
            config.particleBudgetEnabled = !config.particleBudgetEnabled;
            saveAndUpdate(button, particleBudgetEnabledText(config));
        }).dimensions(left, top + ROW_SPACING * 4, buttonWidth, BUTTON_HEIGHT).build());

        this.addDrawableChild(ButtonWidget.builder(particleBudgetText(config), button -> {
            config.particleBudgetPerTick = nextValue(config.particleBudgetPerTick, PARTICLE_BUDGETS);
            saveAndUpdate(button, particleBudgetText(config));
        }).dimensions(left, top + ROW_SPACING * 5, buttonWidth, BUTTON_HEIGHT).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Simpan dan Tutup"), button -> this.close())
            .dimensions(left, top + ROW_SPACING * 6, buttonWidth, BUTTON_HEIGHT)
            .build());
    }

    @Override
    public void close() {
        ConfigManager.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(
            this.textRenderer,
            Text.literal("Klik opsi untuk mengganti nilai. Perubahan disimpan otomatis."),
            this.width / 2,
            this.height - 14,
            0xA0A0A0
        );
    }

    private static void saveAndUpdate(ButtonWidget button, Text text) {
        ConfigManager.save();
        button.setMessage(text);
    }

    private static Text blockEntityCullingText(DapotimizeConfig config) {
        return Text.literal("Culling Block Entity: " + enabledState(config.blockEntityCullingEnabled));
    }

    private static Text blockEntityDistanceText(DapotimizeConfig config) {
        return Text.literal("Jarak Render Block Entity: " + config.blockEntityRenderDistance + " blok");
    }

    private static Text frustumCacheText(DapotimizeConfig config) {
        return Text.literal("Frustum Visibility Cache: " + enabledState(config.frustumCacheEnabled));
    }

    private static Text skyColorCacheText(DapotimizeConfig config) {
        return Text.literal("Sky Color Cache: " + enabledState(config.skyColorCacheEnabled));
    }

    private static Text particleBudgetEnabledText(DapotimizeConfig config) {
        return Text.literal("Pembatas Partikel: " + enabledState(config.particleBudgetEnabled));
    }

    private static Text particleBudgetText(DapotimizeConfig config) {
        return Text.literal("Batas Partikel per Tick: " + config.particleBudgetPerTick);
    }

    private static String enabledState(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    private static int nextValue(int current, int[] values) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }
}
