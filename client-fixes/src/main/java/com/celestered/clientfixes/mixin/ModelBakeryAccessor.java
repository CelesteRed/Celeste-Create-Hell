package com.celestered.clientfixes.mixin;

import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(ModelBakery.class)
public interface ModelBakeryAccessor {
    @Accessor("unbakedCache")
    Map<?, ?> celeste$unbakedCache();

    @Accessor("bakedCache")
    Map<?, ?> celeste$bakedCache();

    @Accessor("topLevelModels")
    Map<?, ?> celeste$topLevelModels();

    @Mutable
    @Accessor("modelResources")
    void celeste$setModelResources(Map<ResourceLocation, BlockModel> models);
}
