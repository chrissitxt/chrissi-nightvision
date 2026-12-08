package chrissi.nightvision;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class NightVisionConfigScreen extends Screen {
    private static final int CONTENT_WIDTH = 200;

    private final Screen parent;
    private final NightVisionConfig config;
    private HeaderAndFooterLayout layout;
    private ScrollableLayout scrollableLayout;

    protected NightVisionConfigScreen(Screen parent) {
        super(Component.translatable("screen.chrissi-nightvision.config.title"));
        this.parent = parent;
        this.config = NightVisionClient.config;
    }

    @Override
    protected void init() {
        this.layout = new HeaderAndFooterLayout(this);
        this.layout.addTitleHeader(this.title, this.font);

        LinearLayout content = LinearLayout.vertical().spacing(4);
        content.defaultCellSetting().alignHorizontallyCenter();

        content.addChild(new StringWidget(
                Component.translatable("screen.chrissi-nightvision.config.presets"), this.font));

        LinearLayout presetsRow = LinearLayout.horizontal().spacing(6);
        presetsRow.addChild(Button.builder(
                        Component.translatable("screen.chrissi-nightvision.config.preset.default"),
                        button -> applyDefaultPreset())
                .width(97)
                .tooltip(Tooltip.create(Component.translatable(
                        "screen.chrissi-nightvision.config.preset.default.tooltip")))
                .build());
        presetsRow.addChild(Button.builder(
                        Component.translatable("screen.chrissi-nightvision.config.preset.subtle"),
                        button -> applySubtlePreset())
                .width(97)
                .tooltip(Tooltip.create(Component.translatable(
                        "screen.chrissi-nightvision.config.preset.subtle.tooltip")))
                .build());
        content.addChild(presetsRow);
        content.addChild(SpacerElement.height(4));

        content.addChild(CycleButton.onOffBuilder(config.resetOnDeath)
                .withTooltip(value -> Tooltip.create(Component.translatable(
                        "screen.chrissi-nightvision.config.reset_on_death.tooltip")))
                .create(0, 0, CONTENT_WIDTH, 20,
                        Component.translatable("screen.chrissi-nightvision.config.reset_on_death"),
                        (button, value) -> config.resetOnDeath = value));

        content.addChild(CycleButton.onOffBuilder(config.playSound)
                .withTooltip(value -> Tooltip.create(Component.translatable(
                        "screen.chrissi-nightvision.config.play_sound.tooltip")))
                .create(0, 0, CONTENT_WIDTH, 20,
                        Component.translatable("screen.chrissi-nightvision.config.play_sound"),
                        (button, value) -> config.playSound = value));

        content.addChild(CycleButton.onOffBuilder(config.showStatusEffect)
                .withTooltip(value -> Tooltip.create(Component.translatable(
                        "screen.chrissi-nightvision.config.show_status_effect.tooltip")))
                .create(0, 0, CONTENT_WIDTH, 20,
                        Component.translatable("screen.chrissi-nightvision.config.show_status_effect"),
                        (button, value) -> {
                            config.showStatusEffect = value;
                            refreshActiveEffect();
                        }));

        content.addChild(CycleButton.onOffBuilder(config.showToggleMessage)
                .withTooltip(value -> Tooltip.create(Component.translatable(
                        "screen.chrissi-nightvision.config.show_toggle_message.tooltip")))
                .create(0, 0, CONTENT_WIDTH, 20,
                        Component.translatable("screen.chrissi-nightvision.config.show_toggle_message"),
                        (button, value) -> config.showToggleMessage = value));

        content.addChild(CycleButton.onOffBuilder(config.persistState)
                .withTooltip(value -> Tooltip.create(Component.translatable(
                        "screen.chrissi-nightvision.config.persist_state.tooltip")))
                .create(0, 0, CONTENT_WIDTH, 20,
                        Component.translatable("screen.chrissi-nightvision.config.persist_state"),
                        (button, value) -> config.persistState = value));

        SoundVolumeSlider volumeSlider = new SoundVolumeSlider(0, 0, CONTENT_WIDTH, 20, config);
        volumeSlider.setTooltip(Tooltip.create(Component.translatable(
                "screen.chrissi-nightvision.config.sound_volume.tooltip")));
        content.addChild(volumeSlider);

        this.scrollableLayout = new ScrollableLayout(this.minecraft, content, this.layout.getContentHeight());
        this.layout.addToContents(this.scrollableLayout);

        this.layout.addToFooter(Button.builder(
                        Component.translatable("gui.done"),
                        button -> this.onClose())
                .width(CONTENT_WIDTH)
                .build());

        this.layout.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }

    @Override
    protected void repositionElements() {
        if (this.layout == null) return;
        if (this.scrollableLayout != null) {
            this.scrollableLayout.arrangeElements();
            this.scrollableLayout.setMaxHeight(this.layout.getContentHeight());
        }
        this.layout.arrangeElements();
    }

    private static class SoundVolumeSlider extends AbstractSliderButton {
        private final NightVisionConfig config;

        protected SoundVolumeSlider(int x, int y, int width, int height, NightVisionConfig config) {
            super(x, y, width, height, Component.translatable(
                    "screen.chrissi-nightvision.config.sound_volume",
                    Math.round(config.soundVolume * 100)), config.soundVolume);
            this.config = config;
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable(
                    "screen.chrissi-nightvision.config.sound_volume",
                    Math.round(this.value * 100)));
        }

        @Override
        protected void applyValue() {
            config.soundVolume = (float) this.value;
        }
    }

    private void applyDefaultPreset() {
        config.resetOnDeath = false;
        config.playSound = false;
        config.showStatusEffect = true;
        config.showToggleMessage = true;
        config.persistState = true;
        config.soundVolume = 0.3f;
        refreshActiveEffect();
        refresh();
    }

    private void applySubtlePreset() {
        config.playSound = true;
        config.showStatusEffect = false;
        config.showToggleMessage = false;
        refreshActiveEffect();
        refresh();
    }

    private void refreshActiveEffect() {
        NightVisionClient clientMod = NightVisionClient.getInstance();
        if (clientMod != null && this.minecraft != null) {
            clientMod.refreshNightVision(this.minecraft);
        }
    }

    private void refresh() {
        this.minecraft.gui.setScreen(new NightVisionConfigScreen(parent));
    }

    @Override
    public void onClose() {
        config.save();
        refreshActiveEffect();
        this.minecraft.gui.setScreen(parent);
    }
}