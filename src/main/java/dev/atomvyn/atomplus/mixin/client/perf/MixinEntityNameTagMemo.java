package dev.atomvyn.atomplus.mixin.client.perf;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import dev.atomvyn.atomplus.client.perf.NameTagReuse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class MixinEntityNameTagMemo implements NameTagReuse.Memo {
    @Unique
    private Component atomplus$nameTag;

    @Unique
    private Component atomplus$scoreText;

    @Override
    public Component atomplus$reuseNameTag(Component nameTag) {
        if (NameTagReuse.matches(this.atomplus$nameTag, nameTag)) {
            return this.atomplus$nameTag;
        }
        this.atomplus$nameTag = NameTagReuse.remembered(nameTag);
        return this.atomplus$nameTag != null ? this.atomplus$nameTag : nameTag;
    }

    @Override
    public Component atomplus$reuseScoreText(Component scoreText) {
        if (NameTagReuse.matches(this.atomplus$scoreText, scoreText)) {
            return this.atomplus$scoreText;
        }
        this.atomplus$scoreText = NameTagReuse.remembered(scoreText);
        return this.atomplus$scoreText != null ? this.atomplus$scoreText : scoreText;
    }
}
