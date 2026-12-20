package com.futuretech.client;

import net.minecraft.client.Minecraft;

public class ClientHooks {
    public static void openGuideBook() {
        Minecraft.getInstance().setScreen(new GuideBookScreen());
    }
}
