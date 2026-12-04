package com.dorsz3000.enchantment_expansion.mixin;

import com.dorsz3000.enchantment_expansion.EnchantmentKeys;
import com.dorsz3000.enchantment_expansion.EnchantmentUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class LightStepCollisionMixin {

    private static final TagKey<Block> LIGHT_STEP_BLOCKS =
            TagKey.create(
                    Registries.BLOCK,
                    ResourceLocation.fromNamespaceAndPath(
                            "enchantment_expansion",
                            "light_step_blocks"
                    )
            );

    private static final VoxelShape LIGHT_STEP_PLATFORM =
            Shapes.box(0.0, 0.9375, 0.0, 1.0, 1.0, 1.0);

    @Inject(
            method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void enchantmentExpansion$lightStep(
            BlockGetter level,
            BlockPos pos,
            CollisionContext context,
            CallbackInfoReturnable<VoxelShape> cir
    ) {

        if (!(context instanceof EntityCollisionContext entityContext)) {
            return;
        }

        Entity entity = entityContext.getEntity();

        if (!(entity instanceof Player player)
                || player.isShiftKeyDown()
                || player.isSpectator()) {
            return;
        }

        int enchantment = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.FEET),
                EnchantmentKeys.LIGHT_STEP
        );

        if (enchantment <= 0) {
            return;
        }

        BlockState state = (BlockState) (Object) this;

        if (state.is(LIGHT_STEP_BLOCKS)) {
            cir.setReturnValue(LIGHT_STEP_PLATFORM);
        }
    }
}
