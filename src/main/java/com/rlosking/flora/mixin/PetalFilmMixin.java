package com.rlosking.flora.mixin;

import com.rlosking.flora.effect.PetalWalkEffect;
import com.rlosking.flora.init.KSFEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 水面“花瓣薄膜”碰撞注入。
 * <p>
 * 带有 Petal Stride 效果的生灵可以踩在水面之上：把水面方块的碰撞形状换成一层贴着
 * 水面的薄板。角色处于骑乘、潜行、游泳、创造飞行，或下坠速度过快、水面下方已有碰撞
 * 等情况下不生效，避免影响正常入水与下落。
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class PetalFilmMixin {

    /**
     * 为水面方块提供可供踩踏的薄膜碰撞。
     * <p>
     * 只在流体为水、碰撞上下文来自实体、实体带有效果且满足全部前置条件时，
     * 把碰撞形状替换为高度等于水面高度的整格薄板。
     *
     * @param level   方块读取器
     * @param pos     方块坐标
     * @param context 碰撞上下文
     * @param cir     返回值回调
     */
    @Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("HEAD"), cancellable = true)
    private void flora$petalFilm(BlockGetter level, BlockPos pos, CollisionContext context,
                                 CallbackInfoReturnable<VoxelShape> cir) {
        FluidState fluid = ((BlockState) (Object) this).getFluidState();
        if (!fluid.is(FluidTags.WATER) || !(context instanceof EntityCollisionContext entityContext)) {
            return;
        }
        if (!(entityContext.getEntity() instanceof LivingEntity walker) || !walker.hasEffect(KSFEffects.PETALWALK.get())) {
            return;
        }
        if (walker.isPassenger() || walker.isShiftKeyDown() || walker.isInWater()
                || (walker instanceof Player pilot && pilot.getAbilities().flying)) {
            return;
        }
        if (walker.getDeltaMovement().y() < -PetalWalkEffect.PLUNGE_SPEED) {
            return;
        }
        float height = Math.max(fluid.getOwnHeight(), 0.05f);
        if (pos.getY() + height > walker.getY() + 0.05) {
            return;
        }
        if (!((BlockState) (Object) this).getCollisionShape(level, pos, CollisionContext.empty()).isEmpty()) {
            return;
        }
        cir.setReturnValue(Shapes.box(0.0, 0.0, 0.0, 1.0, height, 1.0));
    }
}
