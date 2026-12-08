package me.wheeler_shigley.www.dandelion_auctions.api.helper;

import me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions;
import me.wheeler_shigley.www.dandelion_auctions.compatibilities.LuckPermsCompatibility;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.query.QueryMode;
import net.luckperms.api.query.QueryOptions;

import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;

public class LuckPermsHelper {
    public static OptionalInt getMaximumPermission(
        final UUID playerIdentifier,
        final String PREFIX
    ) {
        if( !DandelionAuctions.LUCK_PERMS_COMPATIBILITY.isLoaded() ) {
            return OptionalInt.empty();
        }

        LuckPerms luckPerms = LuckPermsProvider.get();
        User user = luckPerms.getUserManager().getUser(playerIdentifier);
        if(user == null) {
            return OptionalInt.empty();
        }

        return user
            .getCachedData()
            .getPermissionData(
                QueryOptions.builder(QueryMode.CONTEXTUAL).build()
            )
            .getPermissionMap()
            .entrySet()
            .stream()
            .filter(Map.Entry::getValue)
            .map(Map.Entry::getKey)
            .filter(
                permission -> permission.startsWith(PREFIX)
            )
            .map(
                permission -> permission.substring( PREFIX.length() )
            )
            .mapToInt(
                value -> {
                    try {
                        return Integer.parseInt(value);
                    } catch(NumberFormatException exception) {
                        return 0;
                    }
                }
            )
            .max()
        ;
    }
}
