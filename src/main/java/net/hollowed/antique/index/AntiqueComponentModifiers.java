package net.hollowed.antique.index;

import com.google.common.base.Predicates;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.hollowed.antique.Antiquities;
import net.hollowed.antique.items.components.MyriadToolComponent;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.enchantment.Enchantable;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class AntiqueComponentModifiers {

    public static void initialize() {
        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                Predicate.isEqual(AntiqueItems.MIRAGE_SILK),
                (builder, item) -> builder.set(DataComponents.ITEM_NAME, Component.translatable(item.getDescriptionId()).withColor(0xc57dbe))
        ));
        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                Predicate.isEqual(AntiqueItems.BAG_OF_TRICKS),
                (builder, item) -> builder.set(DataComponents.ITEM_NAME, Component.translatable(item.getDescriptionId()).withColor(0xc57dbe))
        ));

        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                List.of(Items.WOODEN_SPEAR, Items.STONE_SPEAR, Items.IRON_SPEAR, Items.GOLDEN_SPEAR, Items.DIAMOND_SPEAR, Items.NETHERITE_SPEAR),
                (builder, _) -> builder.set(
                        DataComponents.ATTACK_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, (int)((1.0 / (getAttackSpeed(builder) + 4) - 0.1) * 20.0F))
                ).set(
                        DataComponents.ATTRIBUTE_MODIFIERS,
                        ItemAttributeModifiers.builder()
                                .add(
                                        Attributes.ATTACK_DAMAGE,
                                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, getAttackDamage(builder) + 2, AttributeModifier.Operation.ADD_VALUE),
                                        EquipmentSlotGroup.MAINHAND
                                )
                                .add(
                                        Attributes.ATTACK_SPEED,
                                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, 1 / (1.0 / (getAttackSpeed(builder) + 4) - 0.1) - 4, AttributeModifier.Operation.ADD_VALUE),
                                        EquipmentSlotGroup.MAINHAND
                                )
                                .build()
                )
        ));

        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                List.of(Items.COPPER_SPEAR),
                (builder, _) -> builder.set(
                        DataComponents.ATTACK_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, (int)((1.0 / (getAttackSpeed(builder) + 4) - 0.1) * 20.0F))
                ).set(
                        DataComponents.ATTRIBUTE_MODIFIERS,
                        ItemAttributeModifiers.builder()
                                .add(
                                        Attributes.ATTACK_DAMAGE,
                                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, getAttackDamage(builder) + 2, AttributeModifier.Operation.ADD_VALUE),
                                        EquipmentSlotGroup.MAINHAND
                                )
                                .add(
                                        Attributes.ATTACK_SPEED,
                                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.46, AttributeModifier.Operation.ADD_VALUE),
                                        EquipmentSlotGroup.MAINHAND
                                )
                                .build()
                )
        ));

        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                List.of(Items.TRIDENT),
                (builder, _) -> builder
                        .set(
                                DataComponents.ATTACK_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, 18)
                        ).set(
                                DataComponents.ATTRIBUTE_MODIFIERS,
                                ItemAttributeModifiers.builder()
                                        .add(
                                                Attributes.ATTACK_DAMAGE,
                                                new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 6, AttributeModifier.Operation.ADD_VALUE),
                                                EquipmentSlotGroup.MAINHAND
                                        )
                                        .add(
                                                Attributes.ATTACK_SPEED,
                                                new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.8, AttributeModifier.Operation.ADD_VALUE),
                                                EquipmentSlotGroup.MAINHAND
                                        )
                                        .build()
                        ).set(
                                DataComponents.ATTACK_RANGE, new AttackRange(1.5F, 4.0F, 1.5F, 5.0F, 0.3F, 1.0F)
                        ).set(
                                DataComponents.PIERCING_WEAPON, new PiercingWeapon(true, false, Optional.of(SoundEvents.SPEAR_ATTACK), Optional.of(SoundEvents.SPEAR_HIT))
                        ).set(
                                DataComponents.MINIMUM_ATTACK_CHARGE, 1.0F
                        )
        ));

        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                Predicates.equalTo(Items.BUNDLE).or(Predicates.equalTo(Items.DYED_BUNDLE)),
                (builder, _) -> builder.set(DataComponents.ENCHANTABLE, new Enchantable(10))
        ));

        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                List.of(
                        AntiqueItems.CLOTH
                ),
                (builder, _) -> builder.set(AntiqueDataComponentTypes.CLOTH_TYPE, ResourceKey.create(AntiqueRegistries.CLOTHS, Antiquities.id("cloth")))
        ));
        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                List.of(
                        AntiqueItems.MYRIAD_TOOL
                ),
                (builder, _) -> builder.set(AntiqueDataComponentTypes.MYRIAD_TOOL, MyriadToolComponent.DEFAULT_NO_CLOTH)
        ));
    }

    private static double getAttackDamage(DataComponentMap.Builder builder) {
        List<ItemAttributeModifiers.Entry> list = builder.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers();
        for (ItemAttributeModifiers.Entry entry : list) {
            if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) {
                return entry.modifier().amount();
            }
        }
        return 0;
    }

    private static double getAttackSpeed(DataComponentMap.Builder builder) {
        List<ItemAttributeModifiers.Entry> list = builder.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers();
        for (ItemAttributeModifiers.Entry entry : list) {
            if (entry.attribute().equals(Attributes.ATTACK_SPEED)) {
                return entry.modifier().amount();
            }
        }
        return 0;
    }
}
