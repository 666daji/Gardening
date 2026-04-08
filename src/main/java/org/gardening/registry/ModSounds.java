package org.gardening.registry;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;

public class ModSounds {
    public static final SoundEvent POTTERY_TABLE_ROTATION = registerSoundEvent("pottery_table_rotation");

    private static SoundEvent registerSoundEvent(String name) {
        Identifier id = new Identifier(Gardening.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void registerAll() {}
}
