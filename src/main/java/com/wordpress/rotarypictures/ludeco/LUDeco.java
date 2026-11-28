package com.wordpress.rotarypictures.ludeco;

import com.mojang.logging.LogUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Material;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.CreativeModeTabEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import org.slf4j.Logger;

@Mod(LUDeco.MODID)
public class LUDeco {

    public static final String MODID = "lu_deco";

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);


    // =========================================================
    // BLOCK REGISTRATIONS
    // =========================================================

    // Buffer 1 currently has no diagonal model, so it remains four-way.
    public static final RegistryObject<Block> LU_BUFFER_1 =
            BLOCKS.register("lu_buffer_1", () ->
                    new FourWayFacingDecorativeBlock(
                            BlockBehaviour.Properties.of(Material.METAL)
                                    .noCollission()
                                    .noOcclusion()
                                    .strength(1.0F)
                    )
            );

    // Lights and Stop Markers support all eight horizontal directions.
    public static final RegistryObject<Block> LU_LIGHT_A =
            BLOCKS.register("lu_light_a", () ->
                    new EightWayFacingDecorativeBlock(
                            BlockBehaviour.Properties.of(Material.GLASS)
                                    .noCollission()
                                    .noOcclusion()
                                    .lightLevel(state -> 15)
                                    .strength(1.5F)
                    )
            );

    public static final RegistryObject<Block> LU_LIGHT_B1 =
            BLOCKS.register("lu_light_b1", () ->
                    new EightWayFacingDecorativeBlock(
                            BlockBehaviour.Properties.of(Material.METAL)
                                    .noCollission()
                                    .noOcclusion()
                                    .strength(1.5F)
                    )
            );

    public static final RegistryObject<Block> STOPMARKER_WALL =
            BLOCKS.register("stop-marker_wall", () ->
                    new EightWayFacingDecorativeBlock(
                            BlockBehaviour.Properties.of(Material.METAL)
                                    .noCollission()
                                    .noOcclusion()
                                    .strength(1.0F)
                    )
            );

    public static final RegistryObject<Block> STOPMARKER_FLOOR =
            BLOCKS.register("stop-marker_floor", () ->
                    new EightWayFacingDecorativeBlock(
                            BlockBehaviour.Properties.of(Material.METAL)
                                    .noCollission()
                                    .noOcclusion()
                                    .strength(1.0F)
                    )
            );

    public static final RegistryObject<Block> STOPMARKER_POLE =
            BLOCKS.register("stop-marker_pole", () ->
                    new EightWayFacingDecorativeBlock(
                            BlockBehaviour.Properties.of(Material.METAL)
                                    .noCollission()
                                    .noOcclusion()
                                    .strength(1.0F)
                    )
            );


    // =========================================================
    // BLOCK ITEMS
    // =========================================================

    public static final RegistryObject<Item> LU_BUFFER_1_ITEM =
            ITEMS.register("lu_buffer_1", () ->
                    new BlockItem(LU_BUFFER_1.get(), new Item.Properties())
            );

    public static final RegistryObject<Item> LU_LIGHT_A_ITEM =
            ITEMS.register("lu_light_a", () ->
                    new BlockItem(LU_LIGHT_A.get(), new Item.Properties())
            );

    public static final RegistryObject<Item> LU_LIGHT_B1_ITEM =
            ITEMS.register("lu_light_b1", () ->
                    new BlockItem(LU_LIGHT_B1.get(), new Item.Properties())
            );

    public static final RegistryObject<Item> STOPMARKER_WALL_ITEM =
            ITEMS.register("stop-marker_wall", () ->
                    new BlockItem(STOPMARKER_WALL.get(), new Item.Properties())
            );

    public static final RegistryObject<Item> STOPMARKER_FLOOR_ITEM =
            ITEMS.register("stop-marker_floor", () ->
                    new BlockItem(STOPMARKER_FLOOR.get(), new Item.Properties())
            );

    public static final RegistryObject<Item> STOPMARKER_POLE_ITEM =
            ITEMS.register("stop-marker_pole", () ->
                    new BlockItem(STOPMARKER_POLE.get(), new Item.Properties())
            );


    // =========================================================
    // MOD INITIALISATION
    // =========================================================

    public LUDeco(FMLJavaModLoadingContext context) {

        IEventBus modEventBus = context.getModEventBus();

        modEventBus.addListener(this::commonSetup);

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::registerCreativeTab);

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }


    // =========================================================
    // CREATIVE TAB
    // =========================================================

    private void registerCreativeTab(CreativeModeTabEvent.Register event) {

        event.registerCreativeModeTab(
                new ResourceLocation(MODID, "lu_deco"),

                builder -> builder
                        .title(Component.translatable(
                                "itemGroup." + MODID + ".lu_deco"
                        ))
                        .icon(() -> new ItemStack(LU_BUFFER_1_ITEM.get()))

                        .displayItems((parameters, output) -> {

                            output.accept(LU_BUFFER_1_ITEM.get());
                            output.accept(LU_LIGHT_A_ITEM.get());
                            output.accept(LU_LIGHT_B1_ITEM.get());

                            output.accept(STOPMARKER_WALL_ITEM.get());
                            output.accept(STOPMARKER_FLOOR_ITEM.get());
                            output.accept(STOPMARKER_POLE_ITEM.get());

                        })
        );
    }


    // =========================================================
    // COMMON SETUP
    // =========================================================

    private void commonSetup(final FMLCommonSetupEvent event) {

        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.logDirtBlock) {
            LOGGER.info(
                    "DIRT BLOCK >> {}",
                    ForgeRegistries.BLOCKS.getKey(Blocks.DIRT)
            );
        }

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);

        Config.items.forEach(item ->
                LOGGER.info("ITEM >> {}", item)
        );
    }


    // =========================================================
    // SERVER EVENTS
    // =========================================================

    @SubscribeEvent
    public void onServerStarting(final ServerStartingEvent event) {

        LOGGER.info("HELLO from server starting");
    }


    // =========================================================
    // CLIENT EVENTS
    // =========================================================

    @Mod.EventBusSubscriber(
            modid = MODID,
            bus = Mod.EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT
    )
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(final FMLClientSetupEvent event) {

            LOGGER.info("HELLO FROM CLIENT SETUP");

            LOGGER.info(
                    "MINECRAFT NAME >> {}",
                    Minecraft.getInstance().getUser().getName()
            );
        }
    }


    // =========================================================
    // EIGHT-WAY HORIZONTAL FACING
    // =========================================================

    public enum EightWayFacing implements StringRepresentable {

        NORTH("north"),
        NORTH_EAST("northeast"),
        EAST("east"),
        SOUTH_EAST("southeast"),
        SOUTH("south"),
        SOUTH_WEST("southwest"),
        WEST("west"),
        NORTH_WEST("northwest");

        private final String name;

        private static final EightWayFacing[] BY_INDEX = values();

        EightWayFacing(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        /**
         * Converts player yaw into one of eight horizontal directions.
         *
         * Minecraft yaw 0 faces south. The placed model should face back
         * towards the player, so yaw 0 maps to NORTH, matching the previous
         * four-way placement behaviour.
         */
        public static EightWayFacing fromYaw(float yaw) {

            int index = Math.floorMod(
                    (int) Math.floor((yaw + 22.5F) / 45.0F),
                    BY_INDEX.length
            );

            return BY_INDEX[index];
        }
    }


    // =========================================================
    // FOUR-WAY DECORATIVE BLOCK (BUFFER 1)
    // =========================================================

    public static class FourWayFacingDecorativeBlock extends HorizontalDirectionalBlock {

        public FourWayFacingDecorativeBlock(BlockBehaviour.Properties properties) {

            super(properties);

            this.registerDefaultState(
                    this.stateDefinition.any()
                            .setValue(FACING, Direction.NORTH)
            );
        }

        @Override
        protected void createBlockStateDefinition(
                StateDefinition.Builder<Block, BlockState> builder
        ) {

            super.createBlockStateDefinition(builder);
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {

            return this.defaultBlockState()
                    .setValue(FACING, context.getHorizontalDirection().getOpposite());
        }
    }


    // =========================================================
    // EIGHT-WAY DECORATIVE BLOCKS (LIGHTS + STOP MARKERS)
    // =========================================================

    public static class EightWayFacingDecorativeBlock extends Block {

        public static final EnumProperty<EightWayFacing> FACING =
                EnumProperty.create("facing", EightWayFacing.class);

        public EightWayFacingDecorativeBlock(BlockBehaviour.Properties properties) {

            super(properties);

            this.registerDefaultState(
                    this.stateDefinition.any()
                            .setValue(FACING, EightWayFacing.NORTH)
            );
        }

        @Override
        protected void createBlockStateDefinition(
                StateDefinition.Builder<Block, BlockState> builder
        ) {

            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {

            if (context.getPlayer() == null) {
                return this.defaultBlockState();
            }

            EightWayFacing facing =
                    EightWayFacing.fromYaw(context.getPlayer().getYRot());

            return this.defaultBlockState().setValue(FACING, facing);
        }
    }
}
