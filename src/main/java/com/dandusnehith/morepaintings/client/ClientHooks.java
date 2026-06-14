package com.dandusnehith.morepaintings.client;

import com.dandusnehith.morepaintings.client.gui.PaintingUploadScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

public final class ClientHooks {
    private ClientHooks() {
    }

    public static void openUploadScreen(final InteractionHand hand) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        minecraft.setScreen(new PaintingUploadScreen(hand));
    }
}
