package com.dandusnehith.morepaintings;

import com.dandusnehith.morepaintings.block.CustomPaintingBlock;
import com.dandusnehith.morepaintings.block.entity.CustomPaintingBlockEntity;
import com.dandusnehith.morepaintings.client.render.CustomPaintingBlockEntityRenderer;
import com.dandusnehith.morepaintings.item.CustomPaintingItem;
import com.dandusnehith.morepaintings.item.GiftBoxItem;
import com.dandusnehith.morepaintings.network.MorePaintingsNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(MorePaintingsMod.MODID)
public class MorePaintingsMod {
    public static final String MODID = "morepaintings";
    public static final int MAX_IMAGE_BYTES = 16 * 1024 * 1024;
    public static final int MAX_IMAGE_DIMENSION = 8192;

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Block> CUSTOM_PAINTING_BLOCK = BLOCKS.register("custom_painting", CustomPaintingBlock::new);

    public static final RegistryObject<Item> CUSTOM_PAINTING_ITEM = ITEMS.register(
            "custom_painting",
            () -> new CustomPaintingItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> GIFT_BOX_ITEM = ITEMS.register(
            "gift_box",
            () -> new GiftBoxItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<BlockEntityType<CustomPaintingBlockEntity>> CUSTOM_PAINTING_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register(
                    "custom_painting",
                    () -> BlockEntityType.Builder.of(CustomPaintingBlockEntity::new, CUSTOM_PAINTING_BLOCK.get()).build(null)
            );

    public static final RegistryObject<CreativeModeTab> MORE_PAINTINGS_TAB = CREATIVE_TABS.register(
            "more_paintings",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.morepaintings.tab"))
                    .icon(() -> new ItemStack(CUSTOM_PAINTING_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(CUSTOM_PAINTING_ITEM.get());
                        output.accept(GIFT_BOX_ITEM.get());
                    })
                    .build()
    );

    public MorePaintingsMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(MorePaintingsNetwork::register);
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(CUSTOM_PAINTING_BLOCK_ENTITY.get(), CustomPaintingBlockEntityRenderer::new);
        }
    }
}
