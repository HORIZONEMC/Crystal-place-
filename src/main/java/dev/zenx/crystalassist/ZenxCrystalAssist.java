package dev.zenx.crystalassist;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class ZenxCrystalAssist implements ClientModInitializer {
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("crystalplace")
                        .then(ClientCommandManager.literal("on").executes(context -> {
                            enabled = true;
                            context.getSource().sendFeedback(Text.literal("§a[ZENX] CrystalPlace enabled."));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("off").executes(context -> {
                            enabled = false;
                            context.getSource().sendFeedback(Text.literal("§c[ZENX] CrystalPlace disabled."));
                            return 1;
                        }))
                )
        );

        AttackEntityCallback.EVENT.register((player, world, hand, target, hitResult) -> {
            if (!enabled || !world.isClient() || player != MinecraftClient.getInstance().player) {
                return ActionResult.PASS;
            }

            if (!(target instanceof PlayerEntity)) {
                return ActionResult.PASS;
            }

            MinecraftClient client = MinecraftClient.getInstance();
            int crystalSlot = findHotbarItem(client, Items.END_CRYSTAL);

            if (crystalSlot == -1) {
                player.sendMessage(Text.literal("§c[ZENX] No End Crystal in hotbar."), true);
                return ActionResult.PASS;
            }

            BlockPos placement = findSuggestedObsidianPosition(world, target);
            if (placement == null) {
                player.sendMessage(Text.literal("§e[ZENX] No clear Obsidian position near target."), true);
                return ActionResult.PASS;
            }

            client.player.getInventory().setSelectedSlot(crystalSlot);
            player.sendMessage(
                    Text.literal("§5[ZENX] Crystal selected • Obsidian position: "
                            + placement.getX() + ", " + placement.getY() + ", " + placement.getZ()),
                    true
            );
            return ActionResult.PASS;
        });

        // When a Wind Charge is used while grounded, look upward and select a pearl.
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!enabled || !world.isClient() || player != MinecraftClient.getInstance().player
                    || !player.isOnGround() || !player.getStackInHand(hand).isOf(Items.WIND_CHARGE)) {
                return ActionResult.PASS;
            }

            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> {
                if (client.player != player) return;

                player.setPitch(-80.0F);
                int pearlSlot = findHotbarItem(client, Items.ENDER_PEARL);
                if (pearlSlot >= 0) {
                    player.getInventory().setSelectedSlot(pearlSlot);
                    player.sendMessage(Text.literal("§b[ZENX] Looking upward • Ender Pearl selected."), true);
                } else {
                    player.sendMessage(Text.literal("§e[ZENX] Looking upward • No Ender Pearl in hotbar."), true);
                }
            });

            return ActionResult.PASS;
        });
    }

    private static int findHotbarItem(MinecraftClient client, Item item) {
        if (client.player == null) return -1;

        for (int slot = 0; slot < 9; slot++) {
            if (client.player.getInventory().getStack(slot).isOf(item)) {
                return slot;
            }
        }
        return -1;
    }

    private static BlockPos findSuggestedObsidianPosition(World world, Entity target) {
        BlockPos feet = target.getBlockPos();

        for (Direction direction : Direction.Type.HORIZONTAL) {
            BlockPos candidate = feet.offset(direction);
            BlockPos support = candidate.down();

            if (world.getBlockState(candidate).isReplaceable()
                    && !world.getBlockState(support).isReplaceable()) {
                return candidate;
            }
        }
        return null;
    }
}
