package net.hollowed.antique;

import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.hollowed.antique.config.AntiquitiesConfig;
import net.hollowed.antique.index.*;
import net.hollowed.antique.items.MyriadToolItem;
import net.hollowed.antique.items.components.MyriadToolComponent;
import net.hollowed.antique.networking.*;
import net.hollowed.antique.util.resources.*;
import net.hollowed.antique.util.delay.TickDelayScheduler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Antiquities implements ModInitializer {

	public static final String MOD_ID = "antique";

	public static Identifier id(String string) {
		return Identifier.fromNamespaceAndPath(MOD_ID, string);
	}

	public static boolean isAirOrWater(BlockState state) {
		return state.isAir() || state.getFluidState().getType().equals(Fluids.WATER);
	}

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		LOGGER.info("\"Adventure!\" - Ivor");

		/*
			Initializers
		 */

		AntiqueBlocks.initialize();
		AntiqueScreenHandlerType.initialize();
		AntiqueStats.initialize();
		AntiqueEnchantments.initialize();
		AntiqueBlockEntities.initialize();
		AntiqueLootTableModifiers.initialize();
		AntiqueEntities.initialize();
		AntiqueDataComponentTypes.initialize();
		AntiqueParticles.initialize();
		AntiqueItems.initialize();
		AntiqueSounds.initialize();
		AntiqueEffects.initialize();
		AntiqueDispenserBehaviors.initialize();
		AntiqueRecipeSerializer.initialize();
		AntiquePlacedFeatures.initialize();
		AntiqueFeatures.initialize();
		AntiqueTrackedData.initialize();
		AntiqueRegistries.initialize();
		AntiquePoiTypes.initialize();
		AntiquePackets.initialize();
		AntiqueComponentModifiers.initialize();

		MidnightConfig.init(MOD_ID, AntiquitiesConfig.class);

		ServerTickEvents.END_SERVER_TICK.register(_ -> TickDelayScheduler.tick());

		/*
			Resource Pack
		 */

		FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent((container) ->
				ResourceLoader.registerBuiltinPack(id("antique"), container, Component.translatable("resourcePack.hmi.name"), PackActivationType.NORMAL));

		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id("staff_transforms"), new MyriadStaffTransformResourceReloadListener());
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id("pedestal_transforms"), new PedestalDisplayListener());
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id("cloth_models"), new ClothModelListener());
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id("cloth_pattern_models"), new ClothPatternModelListener());

		/*
			Item Group
		 */

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ANTIQUITIES_ITEMS_GROUP_KEY, ANTIQUITIES_ITEMS_GROUP);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ANTIQUITIES_BLOCKS_GROUP_KEY, ANTIQUITIES_BLOCKS_GROUP);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ANTIQUITIES_CLOTHS_GROUP_KEY, ANTIQUITIES_CLOTHS_GROUP);
		addItems();

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(group ->
				group.insertAfter(Items.WITCH_SPAWN_EGG, AntiqueItems.ILLUSIONER_SPAWN_EGG));
	}

	public static final ResourceKey<CreativeModeTab> ANTIQUITIES_ITEMS_GROUP_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.fromNamespaceAndPath(MOD_ID, "antiquities_items_group"));
	public static final CreativeModeTab ANTIQUITIES_ITEMS_GROUP = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(AntiqueItems.FUR_BOOTS))
			.title(Component.translatable("itemGroup.antique.antiquities_items").withColor(0xFFAA2F54))
			.build();

	public static final ResourceKey<CreativeModeTab> ANTIQUITIES_BLOCKS_GROUP_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.fromNamespaceAndPath(MOD_ID, "antiquities_blocks_group"));
	public static final CreativeModeTab ANTIQUITIES_BLOCKS_GROUP = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(AntiqueBlocks.HOLLOW_CORE))
			.title(Component.translatable("itemGroup.antique.antiquities_blocks").withColor(0xFFAA2F54))
			.build();

	public static final ResourceKey<CreativeModeTab> ANTIQUITIES_CLOTHS_GROUP_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.fromNamespaceAndPath(MOD_ID, "antiquities_cloths_group"));
	public static final CreativeModeTab ANTIQUITIES_CLOTHS_GROUP = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(AntiqueItems.CLOTH))
			.title(Component.translatable("itemGroup.antique.antiquities_cloths").withColor(0xFFAA2F54))
			.build();

	private void addItems() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.OP_BLOCKS).register(itemGroup -> itemGroup.accept(AntiqueItems.CRYOSCYTHE));

		CreativeModeTabEvents.modifyOutputEvent(ANTIQUITIES_BLOCKS_GROUP_KEY).register(itemGroup -> {
			itemGroup.accept(AntiqueBlocks.MYRIAD_ORE);
			itemGroup.accept(AntiqueBlocks.DEEPSLATE_MYRIAD_ORE);
			itemGroup.accept(AntiqueBlocks.MYRIAD_CLUSTER);
			itemGroup.accept(AntiqueBlocks.DEEPSLATE_MYRIAD_CLUSTER);
			itemGroup.accept(AntiqueBlocks.RAW_MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.EXPOSED_MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.WEATHERED_MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.TARNISHED_MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.COATED_MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.COATED_EXPOSED_MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.COATED_WEATHERED_MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.COATED_TARNISHED_MYRIAD_BLOCK);
			itemGroup.accept(AntiqueBlocks.HOLLOW_CORE);
			itemGroup.accept(AntiqueBlocks.PEDESTAL);
			itemGroup.accept(AntiqueBlocks.DYE_TABLE);
			itemGroup.accept(AntiqueBlocks.JAR);
			itemGroup.accept(AntiqueBlocks.IVY);
			itemGroup.accept(AntiqueBlocks.RESONATOR);
			itemGroup.accept(AntiqueBlocks.ORNATE_BELL);
			itemGroup.accept(AntiqueBlocks.EMBLAZONED_BELL);
			itemGroup.accept(AntiqueBlocks.MARBLED_CALCITE);
			itemGroup.accept(AntiqueBlocks.MARBLED_SHAMANITE);
			itemGroup.accept(AntiqueBlocks.SHAMANITE);
			itemGroup.accept(AntiqueBlocks.SALTY_CALCITE);
			itemGroup.accept(AntiqueBlocks.SALT_BLOCK);
		});

		CreativeModeTabEvents.modifyOutputEvent(ANTIQUITIES_ITEMS_GROUP_KEY).register(itemGroup -> {
			ItemStack myriadTool = AntiqueItems.MYRIAD_TOOL.getDefaultInstance();
			myriadTool.set(AntiqueDataComponentTypes.MYRIAD_TOOL, MyriadToolComponent.getDefaultWithCloth());
			itemGroup.accept(myriadTool);

			ItemStack myriadMattock = AntiqueItems.MYRIAD_TOOL.getDefaultInstance();
			myriadMattock.set(AntiqueDataComponentTypes.MYRIAD_TOOL, MyriadToolComponent.getDefaultWithCloth());
			MyriadToolItem.setToolBit(myriadMattock, AntiqueItems.MYRIAD_PICK_HEAD.getDefaultInstance(), Minecraft.getInstance().level);
			itemGroup.accept(myriadMattock);

			ItemStack myriadAxe = AntiqueItems.MYRIAD_TOOL.getDefaultInstance();
			myriadAxe.set(AntiqueDataComponentTypes.MYRIAD_TOOL, MyriadToolComponent.getDefaultWithCloth());
			MyriadToolItem.setToolBit(myriadAxe, AntiqueItems.MYRIAD_AXE_HEAD.getDefaultInstance(), Minecraft.getInstance().level);
			itemGroup.accept(myriadAxe);

			itemGroup.accept(getMyriadShovelStack());

			ItemStack myriadCleaver = AntiqueItems.MYRIAD_TOOL.getDefaultInstance();
			myriadCleaver.set(AntiqueDataComponentTypes.MYRIAD_TOOL, MyriadToolComponent.getDefaultWithCloth());
			MyriadToolItem.setToolBit(myriadCleaver, AntiqueItems.MYRIAD_CLEAVER_BLADE.getDefaultInstance(), Minecraft.getInstance().level);
			itemGroup.accept(myriadCleaver);

			itemGroup.accept(AntiqueItems.MYRIAD_PICK_HEAD);
			itemGroup.accept(AntiqueItems.MYRIAD_AXE_HEAD);
			itemGroup.accept(AntiqueItems.MYRIAD_SHOVEL_HEAD);
			itemGroup.accept(AntiqueItems.MYRIAD_CLEAVER_BLADE);
			itemGroup.accept(AntiqueItems.RAW_MYRIAD);
			itemGroup.accept(AntiqueItems.MYRIAD_INGOT);
			itemGroup.accept(AntiqueItems.MIRAGE_SILK);
			itemGroup.accept(AntiqueItems.BAG_OF_TRICKS);
			itemGroup.accept(AntiqueItems.SMOKE_BOMB);
			itemGroup.accept(AntiqueItems.MYRIAD_PAULDRONS);
			itemGroup.accept(AntiqueItems.SATCHEL);
			itemGroup.accept(AntiqueItems.FUR_BOOTS);
			itemGroup.accept(AntiqueItems.BILLET_ROD);
			itemGroup.accept(AntiqueItems.AMETHYST_FORK);
			//itemGroup.accept(AntiqueItems.SCEPTER);
			itemGroup.accept(AntiqueItems.WARHORN);
			itemGroup.accept(AntiqueItems.BILLET_SPAWN_EGG);
		});
	}

	public static void addClothItems() {
		CreativeModeTabEvents.modifyOutputEvent(ANTIQUITIES_CLOTHS_GROUP_KEY).register(group -> {
			group.getContext()
					.holders()
					.lookupOrThrow(AntiqueRegistries.CLOTHS)
					.getOrThrow(AntiqueClothTags.CREATIVE_TAB_ORDER)
					.forEach(skin -> {
                        ItemStack stack = AntiqueItems.CLOTH.getDefaultInstance();

						stack.set(AntiqueDataComponentTypes.CLOTH_TYPE, skin.unwrapKey().orElseThrow());

						if (!skin.value().dyeable()) {
							stack.remove(DataComponents.DYED_COLOR);
						}

						if (!group.getDisplayStacks().contains(stack)) {
							group.accept(stack);
						}
					});
			group.getContext()
					.holders()
					.lookupOrThrow(AntiqueRegistries.CLOTH_PATTERNS)
					.getOrThrow(AntiqueClothPatternTags.CREATIVE_TAB_ORDER)
					.forEach(pattern -> {
                        ItemStack stack = AntiqueItems.CLOTH_PATTERN.getDefaultInstance();

						stack.set(AntiqueDataComponentTypes.CLOTH_PATTERN_TYPE, pattern.unwrapKey().orElseThrow());
						stack.set(DataComponents.DYED_COLOR, new DyedItemColor(0xFFFFFF));

						if (!group.getDisplayStacks().contains(stack)) {
							group.accept(stack);
						}
					});
		});
	}

	public static ItemStack getMyriadShovelStack() {
		ItemStack myriadShovel = AntiqueItems.MYRIAD_TOOL.getDefaultInstance();
		myriadShovel.set(AntiqueDataComponentTypes.MYRIAD_TOOL, MyriadToolComponent.getDefaultWithCloth());
		MyriadToolItem.setToolBit(myriadShovel, AntiqueItems.MYRIAD_SHOVEL_HEAD.getDefaultInstance(), Minecraft.getInstance().level);
		return myriadShovel;
	}

	public static ItemStack getMyriadShovelStack(Level level) {
		ItemStack myriadShovel = AntiqueItems.MYRIAD_TOOL.getDefaultInstance();
		myriadShovel.set(AntiqueDataComponentTypes.MYRIAD_TOOL, MyriadToolComponent.getDefaultWithCloth());
		MyriadToolItem.setToolBit(myriadShovel, AntiqueItems.MYRIAD_SHOVEL_HEAD.getDefaultInstance(), level);
		return myriadShovel;
	}
}