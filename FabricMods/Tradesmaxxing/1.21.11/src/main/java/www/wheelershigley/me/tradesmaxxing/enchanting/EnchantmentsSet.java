package www.wheelershigley.me.tradesmaxxing.enchanting;

import org.jetbrains.annotations.Nullable;

import java.util.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.Enchantment;

public class EnchantmentsSet {
    private final Set< ResourceKey<Enchantment> > ENCHANTMENTS = new HashSet<>();

    public boolean add(ResourceKey<Enchantment> key) {
        return ENCHANTMENTS.add(key);
    }
    public boolean remove(ResourceKey<Enchantment> key) {
        return ENCHANTMENTS.remove(key);
    }

    public final Set< ResourceKey<Enchantment> > getEnchantments() {
        return ENCHANTMENTS;
    }
    public @Nullable ResourceKey<Enchantment> getRandomEnchantment(RandomSource randomSource) {
        if( ENCHANTMENTS.isEmpty() ) {
            return null;
        }

        int index = randomSource.nextInt( ENCHANTMENTS.size() );
        return ENCHANTMENTS.stream()
            .skip(index)
            .findFirst()
            .orElse(null)
        ;
    }

    public void addAll(EnchantmentsSet other) {
        ENCHANTMENTS.addAll( other.getEnchantments() );
    }
    public void removeAll(EnchantmentsSet other) {
        ENCHANTMENTS.removeAll( other.getEnchantments() );
    }

    public static EnchantmentsSet overlap(Collection<EnchantmentsSet> sets) {
        EnchantmentsSet result = new EnchantmentsSet();
        if( sets.isEmpty() ) {
            return result;
        }

        result.getEnchantments().addAll(
            sets.iterator().next().getEnchantments()
        );
        for(EnchantmentsSet set : sets) {
            result.getEnchantments().retainAll( set.getEnchantments() );
        }
        return result;
    }

    public boolean isEmpty() {
        return ENCHANTMENTS.isEmpty();
    }

    public boolean contains(ResourceKey<Enchantment> key) {
        return ENCHANTMENTS.contains(key);
    }
}
