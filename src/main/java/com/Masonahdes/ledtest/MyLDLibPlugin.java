package com.Masonahdes.ledtest;

import com.lowdragmc.lowdraglib2.plugin.ILDLibPlugin;
import com.lowdragmc.lowdraglib2.plugin.LDLibPlugin;

@LDLibPlugin
public class MyLDLibPlugin  implements ILDLibPlugin {
    @Override
    public void onLoad() {
        // Do your register or setup for LDLib2 here.
        Ledtest.LOGGER.info("LDLib2 initialized");
    }
}
