package dev.rosewood.roseloot.loot.item.component.v26_4_1;

import dev.rosewood.roseloot.loot.item.component.common.ParsingUtils;
import dev.rosewood.roseloot.provider.NumberProvider;
import dev.rosewood.roseloot.provider.StringProvider;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.key.Key;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class EffectParsingUtils {

    private EffectParsingUtils() { }

    public static List<EffectConfig> parseEffectConfigs(ConfigurationSection section, String propertyName) {
        List<EffectConfig> effects = new ArrayList<>();
        if (section == null)
            return effects;

        ConfigurationSection effectsSection = section.getConfigurationSection(propertyName);
        if (effectsSection == null)
            return effects;

        Registry<PotionEffectType> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.MOB_EFFECT);
        for (String effectKey : effectsSection.getKeys(false)) {
            ConfigurationSection effectSection = effectsSection.getConfigurationSection(effectKey);
            if (effectSection == null)
                continue;

            String type = effectSection.getString("type", "");
            switch (type.toLowerCase()) {
                case "teleport_randomly" -> {
                    NumberProvider diameter = NumberProvider.fromSection(effectSection, "diameter", 16.0);
                    effects.add(new EffectConfig.TeleportRandomlyConfig(diameter));
                }
                case "remove_effects" -> {
                    List<PotionEffectType> removeEffects = new ArrayList<>();
                    for (String effectType : effectSection.getStringList("effects")) {
                        try {
                            PotionEffectType potionEffectType = registry.get(Key.key(effectType.toLowerCase()));
                            if (potionEffectType != null)
                                removeEffects.add(potionEffectType);
                        } catch (IllegalArgumentException ignored) { }
                    }

                    if (!removeEffects.isEmpty())
                        effects.add(new EffectConfig.RemoveEffectsConfig(removeEffects));
                }
                case "play_sound" -> {
                    StringProvider soundKey = StringProvider.fromSection(effectSection, "sound", null);
                    if (soundKey != null)
                        effects.add(new EffectConfig.PlaySoundConfig(soundKey));
                }
                case "clear_all_effects" -> effects.add(new EffectConfig.ClearAllEffectsConfig());
                case "apply_effects" -> {
                    List<PotionEffect> potionEffects = ParsingUtils.parsePotionEffects(effectSection.getConfigurationSection("effects"), registry);
                    if (!potionEffects.isEmpty()) {
                        NumberProvider probability = NumberProvider.fromSection(effectSection, "probability", 1.0);
                        effects.add(new EffectConfig.ApplyEffectsConfig(potionEffects, probability));
                    }
                }
            }
        }
        return effects;
    }

    public static void applyEffectProperties(List<ConsumeEffect> effects, int indent, String propertyName, StringBuilder stringBuilder) {
        String padding = indent == 0 ? "" : " ".repeat(indent - 1);
        if (!effects.isEmpty()) {
            stringBuilder.append(padding).append(propertyName).append(":\n");
            int i = 0;
            for (ConsumeEffect effect : effects) {
                stringBuilder.append(padding).append("  ").append(i++).append(":\n");
                if (effect instanceof ConsumeEffect.TeleportRandomly teleport) {
                    stringBuilder.append(padding).append("    type: teleport_randomly\n");
                    stringBuilder.append(padding).append("    diameter: ").append(teleport.diameter()).append('\n');
                } else if (effect instanceof ConsumeEffect.RemoveStatusEffects remove) {
                    stringBuilder.append(padding).append("    type: remove-effects\n");
                    stringBuilder.append(padding).append("    effects:\n");
                    for (var type : remove.removeEffects()) {
                        stringBuilder.append(padding).append("      - ").append(type.key().asMinimalString()).append('\n');
                    }
                } else if (effect instanceof ConsumeEffect.PlaySound playSound) {
                    stringBuilder.append(padding).append("    type: play-sound\n");
                    stringBuilder.append(padding).append("    sound: '").append(SoundUtils.formatSound(playSound.sound())).append("'\n");
                } else if (effect instanceof ConsumeEffect.ClearAllStatusEffects) {
                    stringBuilder.append(padding).append("    type: clear-all-effects\n");
                } else if (effect instanceof ConsumeEffect.ApplyStatusEffects apply) {
                    stringBuilder.append(padding).append("    type: apply-effects\n");
                    stringBuilder.append(padding).append("    probability: ").append(apply.probability()).append('\n');
                    stringBuilder.append(padding).append("    effects:\n");
                    int j = 0;
                    for (PotionEffect potionEffect : apply.effects()) {
                        stringBuilder.append(padding).append("      ").append(j++).append(":\n");
                        stringBuilder.append(padding).append("        effect: ").append(potionEffect.getType().getKey().asMinimalString()).append('\n');
                        stringBuilder.append(padding).append("        duration: ").append(potionEffect.getDuration()).append('\n');
                        stringBuilder.append(padding).append("        amplifier: ").append(potionEffect.getAmplifier()).append('\n');
                        stringBuilder.append(padding).append("        ambient: ").append(potionEffect.isAmbient()).append('\n');
                        stringBuilder.append(padding).append("        particles: ").append(potionEffect.hasParticles()).append('\n');
                        stringBuilder.append(padding).append("        icon: ").append(potionEffect.hasIcon()).append('\n');
                    }
                }
            }
        }
    }

}
