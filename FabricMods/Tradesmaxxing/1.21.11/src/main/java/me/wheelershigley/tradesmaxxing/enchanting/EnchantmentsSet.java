package me.wheelershigley.tradesmaxxing.enchanting;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.util.math.random.Random;
import net.minecraft.registry.RegistryKey;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class EnchantmentsSet {
    private final Set< RegistryKey<Enchantment> > ENCHANTMENTS = new HashSet<>();

    public boolean add(RegistryKey<Enchantment> key) {
        return ENCHANTMENTS.add(key);
    }
    public boolean remove(RegistryKey<Enchantment> key) {
        return ENCHANTMENTS.remove(key);
    }

    public final Set< RegistryKey<Enchantment> > getEnchantments() {
        return ENCHANTMENTS;
    }
    public @Nullable RegistryKey<Enchantment> getRandomEnchantment(Random randomSource) {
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

    public boolean contains(RegistryKey<Enchantment> key) {
        return ENCHANTMENTS.contains(key);
    }
}
