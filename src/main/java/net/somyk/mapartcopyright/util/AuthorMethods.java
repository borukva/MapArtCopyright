package net.somyk.mapartcopyright.util;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.somyk.mapartcopyright.util.ModConfig.*;

public class AuthorMethods {
    public static final String AUTHORS_KEY = "authors";
    public static final String PUBLIC_KEY = "public";
    private static final Style TOOLTIP_STYLE = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false);

    public static boolean isAuthor(ItemStack itemStack, Player playerEntity) {
        return getAuthors(itemStack)
                .map(authors -> authors.contains(StringTag.valueOf(playerEntity.getName().getString())))
                .orElse(false);
    }

    public static boolean isMainAuthor(ItemStack itemStack, Player playerEntity) {
        return getAuthors(itemStack)
                .map(authors -> !authors.isEmpty() && authors.getString(0).orElse("").equals(playerEntity.getName().getString()))
                .orElse(false);
    }

    public static boolean canCopy(ItemStack itemStack, Player playerEntity) {
        if (!getBooleanValue(disableCopy)) return true;

        CompoundTag tag = getCustomData(itemStack);
        Optional<Boolean> bl = tag.getBoolean(PUBLIC_KEY);
        if (bl.isPresent() && bl.get()) return true;

        return getBooleanValue(authorsCopy) && playerEntity != null && isAuthor(itemStack, playerEntity);
    }

    public static boolean isPublic(ItemStack itemStack) {
        CompoundTag tag = getCustomData(itemStack);
        return tag.getBooleanOr(PUBLIC_KEY, false);
    }

    public static boolean changeAccessibility(ItemStack itemStack) {
        CompoundTag tag = getCustomData(itemStack);
        tag.putBoolean(PUBLIC_KEY, !isPublic(itemStack));
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        addLore(itemStack);
        return isPublic(itemStack);
    }

    public static void createAuthorNBT(ItemStack itemStack, Player playerEntity) {
        CompoundTag tag = getCustomData(itemStack);
        ListTag authors = new ListTag();
        authors.add(StringTag.valueOf(playerEntity.getName().getString()));
        tag.put(AUTHORS_KEY, authors);
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        addLore(itemStack);
    }

    public static boolean modifyAuthorNBT(ItemStack itemStack, String playerName, int operation) {
        CompoundTag tag = getCustomData(itemStack);
        Optional<ListTag> optAuthors = tag.getList(AUTHORS_KEY);
        ListTag authors = optAuthors.orElseGet(ListTag::new);

        int index = findAuthorIndex(authors, playerName);

        boolean modified = false;
        if (operation == 1 && index == -1) {
            authors.add(StringTag.valueOf(playerName));
            modified = true;
        } else if (operation == 0 && index != -1) {
            authors.remove(index);
            modified = true;
        }

        if (modified) {
            updateAuthorsTag(itemStack, tag, authors);
            addLore(itemStack);
        }

        return modified;
    }

    public static void addLore(ItemStack itemStack) {
        getAuthors(itemStack).ifPresent(authors -> {
            if (!authors.isEmpty()) {
                addAuthorsToLore(itemStack, authors);
            } else itemStack.remove(DataComponents.LORE);
        });

        CompoundTag tag = getCustomData(itemStack);
        Optional<Boolean> bl = tag.getBoolean(PUBLIC_KEY);
        if (bl.isPresent() && bl.get()) {
            //LoreComponent lore = (LoreComponent) itemStack.getOrDefault(DataComponentTypes.LORE, NbtComponent.DEFAULT);
            ItemLore lore = itemStack.getComponents().get(DataComponents.LORE);
            if(lore == null) lore = new ItemLore(new ArrayList<>());
            lore.lines().add(Component.literal(getStringValue(lorePublicDomain, LANG_CONFIG)).setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));
            itemStack.set(DataComponents.LORE, lore);
        } else {
            ItemLore lore = itemStack.getComponents().get(DataComponents.LORE);
            if (lore != null) {
                lore.lines().remove(Component.literal(getStringValue(lorePublicDomain, LANG_CONFIG)).setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));
                itemStack.set(DataComponents.LORE, lore);
            }
        }
    }

    private static Optional<ListTag> getAuthors(ItemStack itemStack) {
        CompoundTag tag = getCustomData(itemStack);
        return tag.getList(AUTHORS_KEY);
    }

    public static CompoundTag getCustomData(ItemStack itemStack) {
        return itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void addAuthorsToLore(ItemStack itemStack, ListTag authors) {
        int maxPlayers = getIntValue(maxPlayerLore);
        int authorCount = Math.min(authors.size(), maxPlayers);
        List<Component> loreLines = new ArrayList<>();
        loreLines.add(Component.translatable("book.byAuthor", authors.getString(0).orElse("") + (authorCount > 1 ? "," : "")).setStyle(TOOLTIP_STYLE));
        StringBuilder line;

        for (int i = 1; i < authorCount; i += 2) {
            line = new StringBuilder(authors.getString(i).orElse(""));

            if (i + 1 < authorCount && i + 1 < authors.size()) {
                line.append(", ").append(authors.getString(i + 1).orElse(""));
                if (i + 2 < authorCount && i + 2 < authors.size()) line.append(",");
                else if (i + 2 >= authorCount && i + 2 < authors.size()) line.append("...");
            } else if (i + 1 >= authorCount && i + 1 < authors.size()) line.append("...");

            loreLines.add(Component.literal(line.toString()).setStyle(TOOLTIP_STYLE));
        }

        itemStack.set(DataComponents.LORE, new ItemLore(loreLines));
    }

    private static int findAuthorIndex(ListTag authors, String playerName) {
        for (int i = 0; i < authors.size(); i++) {
            if (authors.getString(i).orElse("").equalsIgnoreCase(playerName)) {
                return i;
            }
        }
        return -1;
    }

    private static void updateAuthorsTag(ItemStack itemStack, CompoundTag tag, ListTag authors) {
        if (authors.isEmpty()) {
            tag.remove(AUTHORS_KEY);
        } else {
            tag.put(AUTHORS_KEY, authors);
        }
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}