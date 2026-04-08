package com.Masonahdes.ledtest;

import com.lowdragmc.lowdraglib2.LDLib2;
import com.lowdragmc.lowdraglib2.gui.factory.PlayerUIMenuType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class MyUIs {
    public static final ResourceLocation UI_ID = LDLib2.id("my_menu_ui");

    public static void register() {
        LDLib2.LOGGER.info("[MyUIs] Registering PlayerUIMenuType with ID: {}", UI_ID);
        PlayerUIMenuType.register(
                UI_ID,
                ignored -> player -> {
                    LDLib2.LOGGER.info("[MyUIs] Creating ModularUI for player: {}", player.getName().getString());
                    return MyGuiHelper.createModularUI(player);
                }
        );
    }

    public static void openMenuUI(Player player) {
        LDLib2.LOGGER.info("[MyUIs] Opening menu UI for player: {}", player.getName().getString());
        PlayerUIMenuType.openUI(player, UI_ID);
    }
}
