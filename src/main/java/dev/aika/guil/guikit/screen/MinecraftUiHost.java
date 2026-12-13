package dev.aika.guil.guikit.screen;

import dev.aika.guil.Size;
import dev.aika.guil.ui.TextMeasurer;
import dev.aika.guil.ui.UiHost;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiTheme;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.Objects;

/** Host services backed by the running client: font metrics, sounds and the clipboard. */
public record MinecraftUiHost(Minecraft minecraft, UiTheme theme) implements UiHost {
    public MinecraftUiHost {
        Objects.requireNonNull(minecraft, "minecraft");
        Objects.requireNonNull(theme, "theme");
    }

    @Override
    public TextMeasurer textMeasurer() {
        return text -> new Size(this.minecraft.font.width(text), this.minecraft.font.lineHeight);
    }

    @Override
    public void onFeedback(Feedback feedback, UiNode node) {
        if (feedback == Feedback.BUTTON_CLICK || feedback == Feedback.CHECKBOX_TOGGLE || feedback == Feedback.TAB_SELECT) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    @Override
    public String clipboardText() {
        KeyboardHandler handler = this.minecraft.keyboardHandler;
        return handler == null ? null : handler.getClipboard();
    }

    @Override
    public void clipboardText(String value) {
        KeyboardHandler handler = this.minecraft.keyboardHandler;
        if (handler != null && value != null && !value.isEmpty()) {
            handler.setClipboard(value);
        }
    }
}
