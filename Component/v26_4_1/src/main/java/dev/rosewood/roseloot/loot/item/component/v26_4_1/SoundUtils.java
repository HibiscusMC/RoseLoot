package dev.rosewood.roseloot.loot.item.component.v26_4_1;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Registry;
import org.bukkit.Sound;

public final class SoundUtils {

    private SoundUtils() { }

    public static Sound parseSound(String value) {
        Key key = Key.key(value.toLowerCase());
        Registry<Sound> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.SOUND_EVENT);
        Sound sound = registry.get(key);
        if (sound != null)
            return sound;

        return Sound.create(key, null);
    }

    public static String formatSound(Sound sound) {
        return sound.key().asMinimalString();
    }

}
