package com.example.shootingstar;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.List;

public class ShootingStarMod implements ModInitializer {
    public static final String MOD_ID = "shootingstar";

    public static final Block STAR_ROCK = new Block(FabricBlockSettings.create()
            .strength(3.0f, 6.0f)
            .requiresTool()
            .luminance(state -> 10)
            .sounds(BlockSoundGroup.AMETHYST_BLOCK));

    public static EntityType<ShootingStarEntity> SHOOTING_STAR;
    public static StarConfig CONFIG;

    @Override
    public void onInitialize() {
        CONFIG = StarConfig.load();

        Identifier rockId = new Identifier(MOD_ID, "star_rock");
        Registry.register(Registries.BLOCK, rockId, STAR_ROCK);
        Item rockItem = Registry.register(Registries.ITEM, rockId, new BlockItem(STAR_ROCK, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> entries.add(rockItem));

        SHOOTING_STAR = Registry.register(Registries.ENTITY_TYPE, new Identifier(MOD_ID, "shooting_star"),
                FabricEntityTypeBuilder.<ShootingStarEntity>create(SpawnGroup.MISC, ShootingStarEntity::new)
                        .dimensions(EntityDimensions.fixed(1.0f, 1.0f))
                        .trackRangeChunks(16)
                        .trackedUpdateRate(1)
                        .build());

        ServerTickEvents.END_WORLD_TICK.register(ShootingStarMod::tickWorld);

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
                dispatcher.register(CommandManager.literal("shootingstar")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("small").executes(c -> summon(c, StarSize.SMALL)))
                        .then(CommandManager.literal("medium").executes(c -> summon(c, StarSize.MEDIUM)))
                        .then(CommandManager.literal("big").executes(c -> summon(c, StarSize.BIG)))));
    }

    private static void tickWorld(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD) return;
        if (world.getTime() % Math.max(1, CONFIG.checkEveryTicks) != 0) return;

        List<ServerPlayerEntity> players = world.getPlayers(p -> !p.isSpectator());
        if (players.isEmpty()) return;

        long time = world.getTimeOfDay() % 24000L;
        boolean night = time >= 13000L && time <= 23000L;
        double chance = night ? CONFIG.nightChance : CONFIG.dayChance;
        if (world.getRandom().nextDouble() >= chance) return;

        ServerPlayerEntity player = players.get(world.getRandom().nextInt(players.size()));
        ShootingStarEntity.spawnNear(world, player.getPos(), StarSize.random(world.getRandom()));
    }

    private static int summon(CommandContext<ServerCommandSource> context, StarSize size) {
        ServerCommandSource source = context.getSource();
        if (ShootingStarEntity.spawnNear(source.getWorld(), source.getPosition(), size)) {
            source.sendFeedback(() -> Text.literal("A shooting star is falling. Look up!"), false);
            return 1;
        }
        source.sendError(Text.literal("No loaded landing spot found. Try again."));
        return 0;
    }
}
