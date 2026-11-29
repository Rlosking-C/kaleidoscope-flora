package com.rlosking.flora.entity;

import com.rlosking.flora.init.KSFEntities;
import com.rlosking.flora.init.KSFItems;
import com.rlosking.flora.item.FlowerCakeItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/**
 * 投掷出去的鲜花饼。
 * <p>
 * 命中生物后延长其身上属于本模组的非瞬时效果，命中方块后直接消失。
 */
public class ThrownFlowerCake extends ThrowableItemProjectile {

    /**
     * 构造投掷物。
     *
     * @param entityType 实体类型
     * @param level      世界
     */
    public ThrownFlowerCake(EntityType<? extends ThrownFlowerCake> entityType, Level level) {
        super(entityType, level);
    }

    /**
     * 以指定投掷者构造投掷物。
     *
     * @param level  世界
     * @param shooter 投掷者
     */
    public ThrownFlowerCake(Level level, LivingEntity shooter) {
        super(KSFEntities.FLOWER_CAKE.get(), shooter, level);
    }

    /**
     * 投掷物默认显示与掉落的物品。
     *
     * @return 鲜花饼
     */
    @Override
    protected Item getDefaultItem() {
        return KSFItems.FLOWER_CAKE.get();
    }

    /**
     * 命中生物时延长其身上本模组的效果。
     *
     * @param result 命中结果
     */
    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (result.getEntity() instanceof LivingEntity target) {
            FlowerCakeItem.extendFloraEffects(target);
        }
        this.discard();
    }

    /**
     * 命中方块时直接消失。
     *
     * @param result 命中结果
     */
    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.discard();
    }
}
