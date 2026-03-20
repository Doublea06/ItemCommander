package d06.itemcom.register;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import d06.itemcom.Config;
import d06.itemcom.ItemCommander;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class CommandRegister {

    public static void init(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess access, CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("itemCommander").requires(source -> source.hasPermissionLevel(4))
                        .then(CommandManager.literal("setItemTickFrequency")
                                .then(CommandManager.argument("int", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            Config.HANDLER.instance().itemsTickFrequency = IntegerArgumentType.getInteger(context, "int");
                                            Config.HANDLER.save();
                                            return 1;
                                        })))
                        .then(CommandManager.literal("bindUseCommands")
                                .then(CommandManager.argument("commands", StringArgumentType.string())
                                        .then(CommandManager.argument("commands", StringArgumentType.string())
                                                .then(CommandManager.argument("cooldown", IntegerArgumentType.integer())
                                                        .executes(context -> {
                                                            ServerCommandSource source = context.getSource();
                                                            String commandsStr = StringArgumentType.getString(context, "commands");
                                                            // Разделяем команды по запятой (удобно для перечисления)
                                                            String[] commandArray = commandsStr.split("\\s*,\\s*");

                                                            // Предмет в основной руке
                                                            ItemStack stack = source.getPlayer().getMainHandStack();
                                                            if (stack.isEmpty()) {
                                                                source.sendError(Text.literal("В основной руке нет предмета"));
                                                                return 0;
                                                            }

                                                            // Создаём NBT для хранения команд
                                                            NbtList commandList = new NbtList();
                                                            for (String cmd : commandArray) {
                                                                // Убираем начальный "/" если есть, чтобы не ломать выполнение
                                                                if (cmd.startsWith("/")) cmd = cmd.substring(1);
                                                                commandList.add(NbtString.of(cmd));
                                                            }
                                                            NbtInt cooldown = NbtInt.of(IntegerArgumentType.getInteger(context, "cooldown"));

                                                            NbtCompound nbt = new NbtCompound();
                                                            nbt.put("UseCommands", commandList);
                                                            nbt.put("UseCooldown", cooldown);

                                                            // Сохраняем в компонент CUSTOM_DATA
                                                            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));

                                                            boolean shouldLogCooldown = IntegerArgumentType.getInteger(context, "cooldown") > 0;
                                                            source.sendMessage(Text.literal(
                                                                    "Команды привязаны к предмету "
                                                                            + stack.getName().copyContentOnly().formatted(Formatting.UNDERLINE, Formatting.AQUA).getString() +
                                                                            (shouldLogCooldown
                                                                                    ? (" с задержкой " + IntegerArgumentType.getInteger(context, "cooldown"))
                                                                                    : " без задержки")));
                                                            return 1;
                                                        })))))
                        .then(CommandManager.literal("bindTickCommands")
                                .then(CommandManager.argument("commands", StringArgumentType.string())
                                                .then(CommandManager.argument("cooldown", IntegerArgumentType.integer(0))
                                                        .then(CommandManager.argument("slot", StringArgumentType.string())
                                                                .executes(context -> {
                                                                    ServerCommandSource source = context.getSource();
                                                                    String commandsStr = StringArgumentType.getString(context, "commands");
                                                                    // Разделяем команды по запятой (удобно для перечисления)
                                                                    String[] commandArray = commandsStr.split("\\s*,\\s*");

                                                                    // Предмет в основной руке
                                                                    ItemStack stack = source.getPlayer().getMainHandStack();
                                                                    if (stack.isEmpty()) {
                                                                        source.sendError(Text.literal("В основной руке нет предмета"));
                                                                        return 0;
                                                                    }

                                                                    // Создаём NBT для хранения команд
                                                                    NbtList commandList = new NbtList();
                                                                    for (String cmd : commandArray) {
                                                                        // Убираем начальный "/" если есть, чтобы не ломать выполнение
                                                                        if (cmd.startsWith("/")) cmd = cmd.substring(1);
                                                                        commandList.add(NbtString.of(cmd));
                                                                    }
                                                                    NbtInt cooldown = NbtInt.of(IntegerArgumentType.getInteger(context, "cooldown"));
                                                                    NbtString slot = NbtString.of(StringArgumentType.getString(context, "slot"));

                                                                    NbtCompound nbt = new NbtCompound();
                                                                    nbt.put("TickCommands", commandList);
                                                                    nbt.put("TickCooldown", cooldown);
                                                                    nbt.put("TickSlot", slot);

                                                                    // Сохраняем в компонент CUSTOM_DATA
                                                                    stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));

                                                                    boolean shouldLogCooldown = IntegerArgumentType.getInteger(context, "cooldown") > 0;
                                                                    String slot1 = StringArgumentType.getString(context, "slot");
                                                                    source.sendMessage(Text.literal(
                                                                            "Тик команды привязаны к предмету "
                                                                                    + stack.getName().getString() +
                                                                                    (shouldLogCooldown
                                                                                            ? (" с задержкой " + IntegerArgumentType.getInteger(context, "cooldown"))
                                                                                            : " без задержки") + " в слот " + slot1));
                                                                    return 1;
                                                                })))))
        );
    }
}
