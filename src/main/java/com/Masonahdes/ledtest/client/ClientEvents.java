package com.Masonahdes.ledtest.client;

import com.Masonahdes.ledtest.MyUIs;
import com.lowdragmc.lowdraglib2.LDLib2;
import com.lowdragmc.lowdraglib2.networking.rpc.RPCPacketDistributor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "ledtest", value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (ClientKeybinds.OPEN_GUI.consumeClick()) {
            LDLib2.LOGGER.info("[ClientEvents] Key pressed, sending RPC to server");

            RPCPacketDistributor.rpcToServer("open_my_menu");
        }
    }
}
