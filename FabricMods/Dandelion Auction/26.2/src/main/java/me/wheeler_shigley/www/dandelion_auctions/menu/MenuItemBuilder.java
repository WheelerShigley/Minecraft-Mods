package me.wheeler_shigley.www.dandelion_auctions.menu;

import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public class MenuItemBuilder {
    private static final Style NAME_STYLE;
    private static final Style LORE_STYLE;

    private ItemStack menuItem;

    public MenuItemBuilder(ItemStack itemStack) {
        menuItem = Objects.requireNonNullElse(itemStack, ItemStack.EMPTY);
        sanitize();
    }
    public MenuItemBuilder(Item item) {
        menuItem = Objects.requireNonNullElse(new ItemStack(item), ItemStack.EMPTY);
        sanitize();
    }

    public final ItemStack build() {
        return menuItem;
    }

    private MenuItemBuilder sanitize() {
        ItemStack sanitized = new ItemStack(Items.PAPER);
        sanitized.setCount( menuItem.getCount() );
        sanitized.setDamageValue( menuItem.getDamageValue() );
        sanitized.applyComponents( menuItem.getComponents() );

        final Identifier MODEL = menuItem.getOrDefault(
            DataComponents.ITEM_MODEL,
            Identifier.parse( menuItem.getItem().getDescriptionId() )
        );
        sanitized.set(DataComponents.ITEM_MODEL, MODEL);

        menuItem = sanitized;
        return this;
    }

    public MenuItemBuilder name(Translation translation) {
        translation.withStyle(NAME_STYLE);
        menuItem.set(
            DataComponents.CUSTOM_NAME,
            translation.toComponent()
        );
        return this;
    }

    public MenuItemBuilder lore(Translation translation) {
        return lore( List.of(translation) );
    }
    public MenuItemBuilder lore(List<Translation> translations) {
        LinkedList<Component> lore = new LinkedList<>();
        for(Translation translation : translations) {
            translation.withStyle(LORE_STYLE);
            lore.add( translation.toComponent() );
        }

        menuItem.set(
            DataComponents.LORE,
            new ItemLore(lore)
        );
        return this;
    }

    static {
        NAME_STYLE = Style.EMPTY.withColor(TextColor.WHITE).withItalic(false);
        LORE_STYLE = Style.EMPTY.withColor(TextColor.GRAY ).withItalic(false);
    }
}
