package me.wheeler_shigley.www.dandelion_auctions.api.configuration;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Type;

public class ItemStackAdapter implements JsonSerializer<ItemStack>, JsonDeserializer<ItemStack> {
    private final RegistryOps<JsonElement> ops;

    public ItemStackAdapter(RegistryAccess registryAccess) {
        this.ops = RegistryOps.create(
            JsonOps.INSTANCE,
            registryAccess
        );
    }

    @Override
    public JsonElement serialize(
        ItemStack stack,
        Type type,
        JsonSerializationContext context
    ) {
        return ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();
    }

    @Override
    public ItemStack deserialize(
        JsonElement json,
        Type type,
        JsonDeserializationContext context
    ) throws JsonParseException {
        return ItemStack.CODEC.parse(ops, json).getOrThrow();
    }
}