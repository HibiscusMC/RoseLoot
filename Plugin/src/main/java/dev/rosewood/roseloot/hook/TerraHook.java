package dev.rosewood.roseloot.hook;

import com.dfsek.terra.api.world.World;
import com.dfsek.terra.api.world.biome.Biome;
import dev.rosewood.roseloot.hook.biomes.TerraBiomeProvider;
import java.lang.reflect.Method;
import org.bukkit.Location;

/**
 * This exists for the {@link TerraBiomeProvider} class to not throw a NoClassDefFoundError on initialization.
 * BukkitAdapter is looked up reflectively because Terra no longer publishes its Bukkit classes to maven.
 */
public class TerraHook {

    private static Method adaptWorldMethod;

    public static String getBiomeID(org.bukkit.World world, Location location) {
        World terraWorld = adaptWorld(world);
        if (terraWorld == null || terraWorld.getGenerator() == null || terraWorld.getBiomeProvider() == null)
            return null;

        Biome terraBiome = terraWorld.getBiomeProvider().getBiome(location.getBlockX(), location.getBlockY(), location.getBlockZ(), terraWorld.getSeed());
        if (terraBiome == null)
            return null;

        return terraBiome.getID();
    }

    private static World adaptWorld(org.bukkit.World world) {
        try {
            if (adaptWorldMethod == null)
                adaptWorldMethod = Class.forName("com.dfsek.terra.bukkit.world.BukkitAdapter").getMethod("adapt", org.bukkit.World.class);
            return (World) adaptWorldMethod.invoke(null, world);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

}
