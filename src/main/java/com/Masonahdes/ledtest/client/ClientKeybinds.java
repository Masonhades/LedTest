package com.Masonahdes.ledtest.client;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
public class ClientKeybinds {
    public static final KeyMapping OPEN_GUI = new KeyMapping(
            "key.my_mod.open_gui",
            GLFW.GLFW_KEY_G,
            "key.categories.my_mod"
    );

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_GUI);
    }
}
