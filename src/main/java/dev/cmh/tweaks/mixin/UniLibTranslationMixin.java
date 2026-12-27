package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.UniLibTranslations;
import org.spongepowered.asm.mixin.Mixin;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** UniLib 1.2.1: compact empty locale values must not abort the entire locale scan. */
@Pseudo
@Mixin(targets = "io.github.cdagaming.unicore.utils.TranslationUtils", remap = false)
public abstract class UniLibTranslationMixin {
    @Unique
    private static boolean cmh$logged;

    @Redirect(
        method = "getTranslationMapFrom(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)Ljava/util/Map;",
        at = @At(value = "INVOKE", target = "Ljava/lang/String;substring(II)Ljava/lang/String;", ordinal = 1),
        require = 0
    )
    private String cmh$readCompactLocaleValue(String text, int start, int end) {
        // require = 0 fails silently: this line in latest.log proves the fix runs.
        if (!cmh$logged) {
            cmh$logged = true;
            LoggerFactory.getLogger("CMH Tweaks").info("UniLib translation fix active");
        }
        return UniLibTranslations.value(text, start, end);
    }
}
