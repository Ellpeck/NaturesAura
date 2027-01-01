package de.ellpeck.naturesaura.items.tools;

import de.ellpeck.naturesaura.items.ModItems;
import de.ellpeck.naturesaura.reg.ICustomItemModel;
import de.ellpeck.naturesaura.reg.IModItem;
import de.ellpeck.naturesaura.reg.ModRegistry;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public class ItemSword extends Item implements IModItem, ICustomItemModel {

    private final String baseName;

    public ItemSword(String baseName, ToolMaterial material, int damage, float speed) {
        super(new Item.Properties().sword(material, damage, speed));
        this.baseName = baseName;
        ModRegistry.ALL_ITEMS.add(this);
    }

    @Override
    public String getBaseName() {
        return this.baseName;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (this == ModItems.INFUSED_IRON_SWORD) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
        } else if (this == ModItems.SKY_SWORD) {
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 2));
        } else if (this == ModItems.DEPTH_SWORD && attacker instanceof Player player) {
            // this is just a modified copy of Player.attack's sweeping damage code
            var damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.75F;
            for (var other : player.level().getEntitiesOfClass(LivingEntity.class, stack.getSweepHitBox(player, target))) {
                if (other != player && other != target && !player.isAlliedTo(other) && (!(other instanceof ArmorStand stand) || !stand.isMarker()) && player.distanceToSqr(other) < Mth.square(player.entityInteractionRange())) {
                    other.knockback(0.4F, Mth.sin(player.getYRot() * (Mth.PI / 180)), -Mth.cos(player.getYRot() * (Mth.PI / 180)));
                    other.hurt(other.damageSources().playerAttack(player), damage);
                }
            }

            double dx = -Mth.sin(attacker.getYRot() * (float) (Math.PI / 180.0));
            double dz = Mth.cos(attacker.getYRot() * (float) (Math.PI / 180.0));
            ((ServerLevel) attacker.level()).sendParticles(ParticleTypes.SWEEP_ATTACK, attacker.getX() + dx, attacker.getY(0.5), attacker.getZ() + dz, 0, dx, 0.0, dz, 0.0);
            attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, attacker.getSoundSource(), 1.0F, 1.0F);
        }
    }

    @Override
    public @NotNull AABB getSweepHitBox(@NotNull ItemStack stack, @NotNull Player player, @NotNull Entity target) {
        if (this == ModItems.DEPTH_SWORD)
            return target.getBoundingBox().inflate(2, 1, 2);
        return super.getSweepHitBox(stack, player, target);
    }

    @Override
    public void generateCustomItemModel(ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(this, ModelTemplates.FLAT_HANDHELD_ITEM);
    }

}
