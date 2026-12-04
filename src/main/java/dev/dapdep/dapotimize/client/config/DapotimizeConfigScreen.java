package dev.dapdep.dapotimize.client.config;

import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.DapotimizeConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class DapotimizeConfigScreen extends Screen {
    private static final int BUTTON_HEIGHT = 19;
    private static final int ROW_SPACING = 21;
    private static final int[] BLOCK_ENTITY_DISTANCES = {16, 24, 32, 40, 48, 64, 96, 128};
    private static final int[] ENTITY_OCCLUSION_DISTANCES = {16, 24, 32, 40, 48, 56, 64};
    private static final int[] ENTITY_CHECK_BUDGETS = {1, 2, 3, 4, 6, 8};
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
        int top = Math.max(26, (this.height - 10 * ROW_SPACING) / 2);

        addOption(left, top, blockEntityCullingText(config), button -> {
            config.blockEntityCullingEnabled = !config.blockEntityCullingEnabled;
            saveAndUpdate(button, blockEntityCullingText(config));
        });
        addOption(left, top + ROW_SPACING, blockEntityDistanceText(config), button -> {
            config.blockEntityRenderDistance = nextValue(config.blockEntityRenderDistance, BLOCK_ENTITY_DISTANCES);
            saveAndUpdate(button, blockEntityDistanceText(config));
        });
        addOption(left, top + ROW_SPACING * 2, entityCullingText(config), button -> {
            config.entityOcclusionCullingEnabled = !config.entityOcclusionCullingEnabled;
            saveAndUpdate(button, entityCullingText(config));
        });
        addOption(left, top + ROW_SPACING * 3, entityDistanceText(config), button -> {
            config.entityOcclusionMaxDistance = nextValue(config.entityOcclusionMaxDistance, ENTITY_OCCLUSION_DISTANCES);
            saveAndUpdate(button, entityDistanceText(config));
        });
        addOption(left, top + ROW_SPACING * 4, entityChecksText(config), button -> {
            config.entityOcclusionChecksPerTick = nextValue(config.entityOcclusionChecksPerTick, ENTITY_CHECK_BUDGETS);
            saveAndUpdate(button, entityChecksText(config));
        });
        addOption(left, top + ROW_SPACING * 5, frustumCacheText(config), button -> {
            config.frustumCacheEnabled = !config.frustumCacheEnabled;
            saveAndUpdate(button, frustumCacheText(config));
        });
        addOption(left, top + ROW_SPACING * 6, skyColorCacheText(config), button -> {
            config.skyColorCacheEnabled = !config.skyColorCacheEnabled;
            saveAndUpdate(button, skyColorCacheText(config));
        });
        addOption(left, top + ROW_SPACING * 7, particleBudgetEnabledText(config), button -> {
            config.particleBudgetEnabled = !config.particleBudgetEnabled;
            saveAndUpdate(button, particleBudgetEnabledText(config));
        });
        addOption(left, top + ROW_SPACING * 8, particleBudgetText(config), button -> {
            config.particleBudgetPerTick = nextValue(config.particleBudgetPerTick, PARTICLE_BUDGETS);
            saveAndUpdate(button, particleBudgetText(config));
        });
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Simpan dan Tutup"), button -> this.close())
            .dimensions(left, top + ROW_SPACING * 9, buttonWidth, BUTTON_HEIGHT)
            .build());
    }

    private void addOption(int left, int top, Text label, java.util.function.Consumer<ButtonWidget> action) {
        this.addDrawableChild(ButtonWidget.builder(label, action::accept)
            .dimensions(left, top, Math.min(340, Math.max(160, this.width - 32)), BUTTON_HEIGHT)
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
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFF);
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

    private static Text entityCullingText(DapotimizeConfig config) {
        return Text.literal("Entity Occlusion Culling: " + enabledState(config.entityOcclusionCullingEnabled));
    }

    private static Text entityDistanceText(DapotimizeConfig config) {
        return Text.literal("Jarak Entity Occlusion: " + config.entityOcclusionMaxDistance + " blok");
    }

    private static Text entityChecksText(DapotimizeConfig config) {
        return Text.literal("Pemeriksaan Entity per Tick: " + config.entityOcclusionChecksPerTick);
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
