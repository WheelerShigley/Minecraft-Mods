package me.wheeler_shigley.www.dandelion_auctions.api;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

public class Translation {
    private final String translationKey;
    private final String[] stringArguments;
    private final Component[] componentArguments;
    private Style style = Style.EMPTY;

    public Translation(String translationKey) {
        this.translationKey = translationKey;
        this.stringArguments = null;
        this.componentArguments = null;
    }
    public Translation(String translationKey, String... arguments) {
        this.translationKey = translationKey;
        this.stringArguments = arguments;
        this.componentArguments = null;
    }
    public Translation(String translationKey, Component... arguments) {
        this.translationKey = translationKey;
        this.componentArguments = arguments;
        this.stringArguments = null;
    }

    public Translation withStyle(Style style) {
        if( this.style.equals(Style.EMPTY) ) {
            this.style = style;
        }
        return this;
    }

    public Component toComponent() {
        Object[] arguments;
        if( this.componentArguments == null ) {
            arguments = this.stringArguments;
        } else {
            arguments = this.componentArguments;
        }

        if(arguments == null ) {
            return Component.translatable(this.translationKey).withStyle(this.style);
        } else {
            return Component.translatable(this.translationKey, arguments).withStyle(this.style);
        }
    }
}
