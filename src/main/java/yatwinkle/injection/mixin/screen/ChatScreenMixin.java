package yatwinkle.injection.mixin.screen;

import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yatwinkle.ClientMain;
import yatwinkle.client.feature.module.misc.ModuleAuthMask;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// я походу уже передумал насчет выноса логики во врапперы, поэтому пока логика будет тут, потом чет решу
@Mixin(ChatScreen.class)
public class ChatScreenMixin {

    @Shadow protected TextFieldWidget chatField;

    @Unique private static final Pattern AUTH_PATTERN =
            Pattern.compile("^(/l|/login|/reg|/register)(\\s+)(.*)", Pattern.CASE_INSENSITIVE);

    @Inject(method = "init", at = @At("RETURN"))
    private void onInit(CallbackInfo ci) {
        ModuleAuthMask authMask = ClientMain.instance().modules().get(ModuleAuthMask.class);

        this.chatField.setRenderTextProvider((text, firstCharIndex) -> {
            if (!authMask.isActive()) {
                return OrderedText.styledForwardsVisitedString(text, Style.EMPTY);
            }

            String fullText = this.chatField.getText();
            Matcher matcher = AUTH_PATTERN.matcher(fullText);

            if (matcher.find()) {
                int stopIndex = matcher.group(1).length() + matcher.group(2).length();

                StringBuilder masked = new StringBuilder(text);

                for (int i = 0; i < text.length(); i++) {
                    int globalIndex = firstCharIndex + i;
                    if (globalIndex >= stopIndex) {
                        masked.setCharAt(i, '*');
                    }
                }

                return OrderedText.styledForwardsVisitedString(masked.toString(), Style.EMPTY);
            }

            return OrderedText.styledForwardsVisitedString(text, Style.EMPTY);
        });
    }
}