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
    private static final Style NAME_STYLE, LORE_STYLE, SEPERATOR_STYLE;

    private ItemStack menuItem;
    private Style forcedStyle = null;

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

        if( !menuItem.has(DataComponents.CUSTOM_NAME) ) {
            sanitized.set(
                DataComponents.CUSTOM_NAME,
                Component.translatable( menuItem.getItem().getDescriptionId() ).withStyle(NAME_STYLE)
            );
        }

        menuItem = sanitized;
        return this;
    }

    public MenuItemBuilder name(Translation translation) {
        return name(translation, NAME_STYLE);
    }
    public MenuItemBuilder name(Translation translation, Style style) {
        translation.withStyle(style);
        menuItem.set(
            DataComponents.CUSTOM_NAME,
            translation.toComponent()
        );
        return this;
    }

    public MenuItemBuilder translationLore(Translation translation) {
        return translationsLore( List.of(translation), false );
    }
    public MenuItemBuilder translationLore(Translation translation, boolean withSeparator) {
        return translationsLore( List.of(translation), withSeparator );
    }
    public MenuItemBuilder translationsLore(List<Translation> translations) {
        return translationsLore(translations, false);
    }
    public MenuItemBuilder translationsLore(List<Translation> translations, boolean withSeparator) {
        LinkedList<Component> lore = new LinkedList<>();
        for(Translation translation : translations) {
            lore.add( translation.toComponent() );
        }

        return componentsLore(lore, withSeparator);
    }

    public MenuItemBuilder componentLore(Component component) {
        return componentsLore( List.of(component), false );
    }
    public MenuItemBuilder componentLore(Component component, boolean withSeparator) {
        return componentsLore( List.of(component), withSeparator );
    }
    public MenuItemBuilder componentsLore(List<Component> components) {
        return componentsLore(components, false);
    }
    public MenuItemBuilder componentsLore(List<Component> components, boolean withSeparator) {
        LinkedList<Component> newComponents = new LinkedList<>();
        if(withSeparator) {
            newComponents.add(
                Component
                    .translatable("menu_item.dandelion_auctions.listing.separator")
                    .withStyle(SEPERATOR_STYLE)
            );
        }
        for(Component component : components) {
            if( component.getStyle().equals(Style.EMPTY) ) {
                newComponents.add( component.copy().withStyle(LORE_STYLE) );
            } else {
                newComponents.add(component);
            }
        }

        menuItem.set(
            DataComponents.LORE,
            new ItemLore(newComponents)
        );
        return this;
    }

    static {
        NAME_STYLE = Style.EMPTY.withColor(TextColor.WHITE).withItalic(false);
        LORE_STYLE = Style.EMPTY.withColor(TextColor.GRAY ).withItalic(false);
        SEPERATOR_STYLE = Style.EMPTY.withColor(TextColor.GRAY).withItalic(false).withStrikethrough(true);
    }
}
