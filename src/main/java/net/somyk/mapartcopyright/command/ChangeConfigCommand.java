package net.somyk.mapartcopyright.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands;
import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.function.Function;

import static net.somyk.mapartcopyright.MapArtCopyright.MOD_ID;
import static net.somyk.mapartcopyright.util.ModConfig.*;

public class ChangeConfigCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, CommandSelection environment) {
        LiteralCommandNode<CommandSourceStack> mapartCopyrightNode = Commands
                .literal("map-art")
                .build();

        LiteralCommandNode<CommandSourceStack> configNode = Commands
                .literal("config")
                .requires(Permissions.require( MOD_ID + ".change-config"))
                .build();

        LiteralCommandNode<CommandSourceStack> maxPlayerLoreNode = buildIntegerCommand(maxPlayerLore);
        LiteralCommandNode<CommandSourceStack> disableCopyNode = buildBooleanCommand(disableCopy);
        LiteralCommandNode<CommandSourceStack> authorsCanCopyNode = buildBooleanCommand(authorsCopy);
        LiteralCommandNode<CommandSourceStack> publicDomainNode = buildBooleanCommand(publicDomain);
        LiteralCommandNode<CommandSourceStack> cleanMapNode = buildBooleanCommand(cleanMap);

        dispatcher.getRoot().addChild(mapartCopyrightNode);
        mapartCopyrightNode.addChild(configNode);
        configNode.addChild(maxPlayerLoreNode);
        configNode.addChild(disableCopyNode);
        configNode.addChild(authorsCanCopyNode);
        configNode.addChild(publicDomainNode);
        configNode.addChild(cleanMapNode);
    }

    private static final Style style = Style.EMPTY.withColor(ChatFormatting.GRAY);

    private static <T> LiteralCommandNode<CommandSourceStack> buildGenericCommand(
            String configKey,
            ArgumentType<T> argumentType,
            Function<CommandContext<CommandSourceStack>, T> valueGetter) {

        return Commands
                .literal(configKey)
                .executes(context -> {
                    context.getSource().sendSuccess(
                            () -> Component.literal(getStringValue(messageConfigValue, LANG_CONFIG)
                                            .formatted(configKey, getStringValue(configKey, CONFIG)))
                                    .setStyle(style),
                            false
                    );
                    return 1;
                })
                .then(Commands.argument("value", argumentType)
                        .executes(context -> {
                            final T value = valueGetter.apply(context);
                            setValue(configKey, value);
                            context.getSource().sendSuccess(
                                    () -> Component.literal(getStringValue(messageConfigValueUpdated, LANG_CONFIG)
                                                    .formatted(configKey, value))
                                            .setStyle(style),
                                    true
                            );
                            return 1;
                        }))
                .build();
    }

    private static LiteralCommandNode<CommandSourceStack> buildBooleanCommand(String configKey) {
        return buildGenericCommand(
                configKey,
                BoolArgumentType.bool(),
                context -> BoolArgumentType.getBool(context, "value")
        );
    }

    private static LiteralCommandNode<CommandSourceStack> buildIntegerCommand(String configKey) {
        return buildGenericCommand(
                configKey,
                IntegerArgumentType.integer(),
                context -> IntegerArgumentType.getInteger(context, "value")
        );
    }
}