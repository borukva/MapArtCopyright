package net.somyk.mapartcopyright.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.commands.CommandBuildContext;

import static net.somyk.mapartcopyright.MapArtCopyright.MOD_ID;
import static net.somyk.mapartcopyright.util.AuthorMethods.*;
import static net.somyk.mapartcopyright.util.ModConfig.*;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.commands.Commands;
import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.somyk.mapartcopyright.util.AuthorMethods;

import java.util.regex.Pattern;

public class MapArtCommand {
    private static final Style STYLE_SUCCESS = Style.EMPTY.withColor(ChatFormatting.GREEN);
    private static final Style STYLE_FAIL = Style.EMPTY.withColor(ChatFormatting.RED);
    private static final Pattern VALID_NAME_PATTERN = Pattern.compile("^[a-z0-9_]{3,}$", Pattern.CASE_INSENSITIVE);

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, CommandSelection environment) {
        LiteralCommandNode<CommandSourceStack> mapArtNode = Commands.literal("map-art")
                .then(Commands.literal("add")
                        .then(Commands.argument("player", StringArgumentType.greedyString())
                                .executes(context -> modifyMapArt(context, StringArgumentType.getString(context, "player"), true))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", StringArgumentType.greedyString())
                                .executes(context -> modifyMapArt(context, StringArgumentType.getString(context, "player"), false))))
                .then(Commands.literal("change-accessibility")
                        .requires(source -> getBooleanValue(publicDomain) && getBooleanValue(disableCopy))
                        .executes(MapArtCommand::changeAccessibility))
                .build();

        dispatcher.getRoot().addChild(mapArtNode);
    }

    private static int changeAccessibility(CommandContext<CommandSourceStack> context) {
        return executeWithPlayerAndMapArt(context, (player, itemStack) -> {
            if (!isMainAuthor(itemStack, player)) {
                return sendFeedback(context, getStringValue(messageNotAllowedToModify, LANG_CONFIG), STYLE_FAIL);
            }
            if (AuthorMethods.changeAccessibility(itemStack)) {
                return sendFeedback(context, getStringValue(messageAddedToPublicDomain, LANG_CONFIG), STYLE_SUCCESS);
            } else {
                return sendFeedback(context, getStringValue(messageRemovedFromPublicDomain, LANG_CONFIG), STYLE_SUCCESS);
            }
        });
    }

    private static int modifyMapArt(CommandContext<CommandSourceStack> context, String playerName, boolean isAdding) {
        return executeWithPlayerAndMapArt(context, (player, itemStack) -> {
            if (!canModifyMapArt(player, itemStack, isAdding)) {
                return sendFeedback(context, getStringValue(messageNotAllowedToModify, LANG_CONFIG), STYLE_FAIL);
            }
            if (!VALID_NAME_PATTERN.matcher(playerName).matches()) {
                return sendFeedback(context, getStringValue(messageInvalidName, LANG_CONFIG), STYLE_FAIL);
            }
            boolean success = modifyAuthorNBT(itemStack, playerName, isAdding ? 1 : 0);
            if (!success) {
                String key = isAdding ? getStringValue(messageAuthorExists, LANG_CONFIG) : getStringValue(messageAuthorNotFound, LANG_CONFIG);
                return sendFeedback(context, key, STYLE_FAIL);
            }
            String playerName1 = (isAdding ? "§6" : "§c") + playerName + "§a";
            String key = isAdding ? getStringValue(messageAuthorAdded, LANG_CONFIG).formatted(playerName1) : getStringValue(messageAuthorRemoved, LANG_CONFIG).formatted(playerName1);
            return sendFeedback(context, key, null);
        });
    }

    private static int executeWithPlayerAndMapArt(CommandContext<CommandSourceStack> context, PlayerCanvasExecutor executor) {
        Player player = context.getSource().getPlayer();
        if (player == null) return -1;

        ItemStack itemStack = player.getMainHandItem();
        if (!itemStack.is(Items.FILLED_MAP)) {
            return sendFeedback(context, getStringValue(messageNoMapArt, LANG_CONFIG), STYLE_FAIL);
        }

        return executor.execute(player, itemStack);
    }

    private static boolean canModifyMapArt(Player player, ItemStack itemStack, boolean isAdding) {
        String permission = isAdding ? "add-author" : "remove-author";
        return isMainAuthor(itemStack, player) || Permissions.check(player, MOD_ID + "." + permission);
    }

    private static int sendFeedback(CommandContext<CommandSourceStack> context, String translationKey, Style style) {
        MutableComponent message = Component.literal(translationKey);
        if (style != null) {
            message.setStyle(style);
        }
        context.getSource().sendSuccess(() -> message, false);
        return (style == STYLE_FAIL) ? -1 : 1;
    }

    @FunctionalInterface
    private interface PlayerCanvasExecutor {
        int execute(Player player, ItemStack itemStack);
    }
}