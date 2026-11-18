package com.kipti.bnb.mixin.client.drag;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {

    @Accessor("xpos")
    void bits_n_bobs$setXpos(double xpos);

    @Accessor("ypos")
    void bits_n_bobs$setYpos(double ypos);
}
