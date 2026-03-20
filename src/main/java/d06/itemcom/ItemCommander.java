package d06.itemcom;

import d06.itemcom.register.CommandRegister;
import d06.itemcom.util.CommanderHelper;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ItemCommander implements ModInitializer {

	public static final String MOD_ID = "itemcom";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static int frequency = 0;
	@Override
	public void onInitialize() {
        Config.HANDLER.load();
        CommandRegistrationCallback.EVENT.register(CommandRegister::init);
        initUse();
        LOGGER.info("Custom ItemCommander is initialized!");
    }

    public static void initUse() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> customUse(world, player, hand));
        UseItemCallback.EVENT.register((player, world, hand) -> customUse(world, player, hand));
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> customUse(world, player, hand));
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (frequency > 0) {
                frequency--;
            } else if (frequency == 0) {
                for (ServerPlayerEntity player : world.getPlayers()) {
                    for (EquipmentSlot slot : EquipmentSlot.values()) {
                        ItemStack stack = player.getEquippedStack(slot);
                        if (!stack.isEmpty() && !player.getItemCooldownManager().isCoolingDown(stack)) {
                            NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
                            if (nbtComponent != null) {
                                NbtCompound nbt = nbtComponent.copyNbt();
                                if (nbt.contains("TickCommands") && nbt.contains("TickSlot") && nbt.get("TickSlot").asString().get().equals(slot.asString())) {
                                    CommanderHelper.tryExecuteTickCommands(world, player, stack);
                                }
                            }
                        }
                    }
                }
                frequency = Config.HANDLER.instance().itemsTickFrequency;
            }
        });
    }

    public static ActionResult customUse(World world, PlayerEntity player, Hand hand) {
        if (!world.isClient()) {
            if (world instanceof ServerWorld serverWorld) {
                return CommanderHelper.tryExecuteUseCommands(serverWorld, player, hand);
            }
        }
        return ActionResult.PASS;
    }
}