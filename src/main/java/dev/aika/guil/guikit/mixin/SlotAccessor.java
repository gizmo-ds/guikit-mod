package dev.aika.guil.guikit.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Move the original client slot so vanilla rendering and hit testing share its coordinates. */
@Mixin(Slot.class)
public interface SlotAccessor {
    @Mutable
    @Accessor("x")
    void guikit$setX(int x);

    @Mutable
    @Accessor("y")
    void guikit$setY(int y);
}
