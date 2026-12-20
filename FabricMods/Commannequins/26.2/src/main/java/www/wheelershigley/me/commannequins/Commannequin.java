package www.wheelershigley.me.commannequins;

import com.mojang.datafixers.types.templates.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;
import www.wheelershigley.me.commannequins.data.Definition;

public class Commannequin {
    public static void summon(
        @NotNull ServerPlayer player,
        @NotNull Definition definition
    ) {
        Mannequin mannequin = new Mannequin(EntityTypes.MANNEQUIN, player.level() );
        mannequin.setPos( player.getPosition(0.0f) );

        mannequin.setCustomName(
            Component.literal( definition.getUsername() )
        );

        CustomData customData; {
            CompoundTag tag = new CompoundTag();
            tag.putString(
                Commannequins.MOD_ID,
                Commannequins.id( definition.getName() ).toString()
            );
            customData = CustomData.of(tag);
        }
        //TODO: add custom-data to entity

        player.level().addFreshEntity(mannequin);
    }
}
