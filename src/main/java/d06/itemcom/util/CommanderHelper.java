package d06.itemcom.util;

import com.mojang.brigadier.ParseResults;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static d06.itemcom.ItemCommander.LOGGER;

public class CommanderHelper {

    public static List<String> getUseCommands(ItemStack stack) {
        List<String> commands = new ArrayList<>();
        NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (nbtComponent != null) {
            NbtCompound nbt = nbtComponent.copyNbt();
            if (nbt.contains("UseCommands")) {
                Optional<NbtList> list = nbt.getList("UseCommands");
                for (int i = 0; i < list.get().size(); i++) {
                    commands.add(list.get().getString(i).get());
                }
            }
        }
        return commands;
    }

    public static List<String> getTickCommands(ItemStack stack) {
        List<String> commands = new ArrayList<>();
        NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (nbtComponent != null) {
            NbtCompound nbt = nbtComponent.copyNbt();
            if (nbt.contains("TickCommands")) {
                Optional<NbtList> list = nbt.getList("TickCommands");
                for (int i = 0; i < list.get().size(); i++) {
                    commands.add(list.get().getString(i).get());
                }
            }
        }
        return commands;
    }

    public static void executeCommands(ServerWorld world, PlayerEntity player, List<String> commands) {
        for (String command : commands) {
            if (world.getServer() != null) {
                String prefix = "execute as * at * run ".replace("*", player.getDisplayName().getString());
                world.getServer().getCommandManager().parseAndExecute(world.getServer().getCommandSource(), prefix + command);
            } else {
            }
        }
    }

    public static ActionResult tryExecuteUseCommands(ServerWorld world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (player.getItemCooldownManager().isCoolingDown(stack)) {
            return ActionResult.CONSUME;
        }
        List<String> commands = getUseCommands(stack);
        if (commands.isEmpty()) {
            return ActionResult.PASS; // ничего не делаем, передаём дальше
        }
        // Выполняем команды
        executeCommands(world, player, commands);

        NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (nbtComponent != null) {
            NbtCompound nbt = nbtComponent.copyNbt();
            if (nbt.contains("UseCooldown")) {
                Optional<Integer> cooldown = nbt.getInt("UseCooldown");
                player.getItemCooldownManager().set(stack, cooldown.get());
            }
        }

        // Возвращаем SUCCESS, чтобы остановить стандартное использование предмета
        return ActionResult.SUCCESS;
    }
    public static void tryExecuteTickCommands(ServerWorld world, PlayerEntity player, ItemStack stack) {
        List<String> commands = getTickCommands(stack);
        if (!commands.isEmpty()) {
            executeCommands(world, player, commands);

            NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
            if (nbtComponent != null) {
                NbtCompound nbt = nbtComponent.copyNbt();
                if (nbt.contains("TickCooldown")) {
                    Optional<Integer> cooldown = nbt.getInt("TickCooldown");
                    player.getItemCooldownManager().set(stack, cooldown.get());
                }
            }
        }
    }
}
