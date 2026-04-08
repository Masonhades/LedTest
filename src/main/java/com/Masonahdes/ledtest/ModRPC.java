package com.Masonahdes.ledtest;

import com.lowdragmc.lowdraglib2.LDLib2;
import com.lowdragmc.lowdraglib2.networking.rpc.RPCPacket;
import com.lowdragmc.lowdraglib2.syncdata.rpc.RPCSender;
import net.minecraft.server.level.ServerPlayer;

public class ModRPC {

    @RPCPacket("open_my_menu")
    public static void openMyMenu(RPCSender sender) {
        LDLib2.LOGGER.info("[ModRPC] Received openMyMenu RPC");

        ServerPlayer player = sender.asPlayer();
        if (player != null) {
            LDLib2.LOGGER.info("[ModRPC] Opening menu for player: {}", player.getName().getString());
            MyUIs.openMenuUI(player);
        } else {
            LDLib2.LOGGER.error("[ModRPC] Player is null in RPC!");
        }
    }
}
