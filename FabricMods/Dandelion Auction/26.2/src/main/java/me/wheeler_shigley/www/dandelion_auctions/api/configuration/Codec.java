package me.wheeler_shigley.www.dandelion_auctions.api.configuration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public interface Codec< T extends Savable<D>, D > {
    T getDefaultCodec();
    T getEmptyData();
    T getInstanceData();
    Type getDataType();

    String getConfigName();
    default Path getDataPath() {
        return FabricLoader.getInstance()
            .getConfigDir()
            .resolve(DandelionAuctions.MOD_ID)
            .resolve( getConfigName() )
            .toAbsolutePath()
            .normalize()
        ;
    }

    default Gson getGson(@Nullable RegistryAccess registryAccess) {
        GsonBuilder builder = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(
                Instant.class,
                new InstantAdapter()
            )
            .registerTypeAdapter(
                Identifier.class,
                new IdentifierAdapter()
            )
            .registerTypeAdapterFactory(
                new OptionalTypeAdapterFactory()
            )
        ;
        if(registryAccess != null) {
            builder.registerTypeAdapter(
                ItemStack.class,
                new ItemStackAdapter(registryAccess)
            );
        }

        return builder.create();
    }

    default T load(RegistryAccess registryAccess) {
        Path path = getDataPath();
        if( !Files.exists(path) ) {
            return getDefaultCodec();
        }

        try( Reader reader = Files.newBufferedReader(path) ) {
            String json = reader.readAllAsString();
            D data = getGson(registryAccess).fromJson(
                json,
                getDataType()
            );
            if(data == null) {
                return getDefaultCodec();
            }

            DandelionAuctions.LOGGER.info( "Successfully loaded \"{}\"", path.toAbsolutePath() );
            T newData = getInstanceData();
            if(newData == null) {
                newData = getDefaultCodec();
            }
            newData.setData(data);
            return newData;
        } catch(IOException exception) {
            throw new RuntimeException(
                "Failed to load " + getConfigName(), exception
            );
        }
    }
    default boolean save(RegistryAccess registryAccess) {
        Path path = getDataPath();

        final T DATA_SOURCE = getInstanceData();
        if(DATA_SOURCE == null) {
            DandelionAuctions.LOGGER.warn("No instance data.");
            return false;
        }

        final D DATA = DATA_SOURCE.getData();
        if(DATA == null) {
            DandelionAuctions.LOGGER.warn("No data available.");
            return false;
        }

        try {
            Files.createDirectories( path.getParent() );

            try( BufferedWriter writer = Files.newBufferedWriter(path) ) {
                getGson(registryAccess).toJson(DATA, getDataType(), writer);
            }
            DandelionAuctions.LOGGER.info("Saved configuration: \"{}\"", path);
            return true;
        } catch(IOException exception) {
            throw new RuntimeException(
                "Failed to save " + getConfigName(), exception
            );
        }
    }
}
