package com.dandusnehith.morepaintings.client.gui;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.network.CreateGiftBoxPacket;
import com.dandusnehith.morepaintings.network.MorePaintingsNetwork;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GiftBoxSendScreen extends Screen {
    private final InteractionHand hand;
    private float animationProgress = 0.0F;

    private EditBox recipientBox;
    private EditBox messageBox;
    private Button giftTypeButton;
    private Button boxImageButton;
    private Button giftImageButton;
    private Button sendButton;

    private boolean physicalGift = true;
    private String boxImageFileName = "None";
    private String giftImageFileName = "None";
    private String statusText = "Upload a box PNG and a gift preview PNG before sending.";
    private int boxImageWidth = 0;
    private int boxImageHeight = 0;
    private int giftImageWidth = 0;
    private int giftImageHeight = 0;
    private byte[] boxImageData = new byte[0];
    private byte[] giftImageData = new byte[0];

    public GiftBoxSendScreen(final InteractionHand hand) {
        super(Component.translatable("screen.morepaintings.giftbox_title"));
        this.hand = hand;
    }

    @Override
    public void tick() {
        super.tick();
        this.animationProgress = Mth.clamp(this.animationProgress + 0.06F, 0.0F, 1.0F);
    }

    @Override
    protected void init() {
        int panelWidth = 360;
        int panelHeight = 240;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        this.recipientBox = new EditBox(this.font, left + 12, top + 44, panelWidth - 24, 20, Component.translatable("screen.morepaintings.giftbox_recipient"));
        this.recipientBox.setMaxLength(64);
        this.recipientBox.setHint(Component.translatable("screen.morepaintings.giftbox_recipient"));
        this.addRenderableWidget(this.recipientBox);

        this.messageBox = new EditBox(this.font, left + 12, top + 72, panelWidth - 24, 20, Component.translatable("screen.morepaintings.giftbox_message"));
        this.messageBox.setMaxLength(256);
        this.messageBox.setHint(Component.translatable("screen.morepaintings.giftbox_message"));
        this.addRenderableWidget(this.messageBox);

        this.giftTypeButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.morepaintings.giftbox_type_physical"), button -> toggleGiftType())
                .bounds(left + 12, top + 104, panelWidth - 24, 20)
                .build());

        this.boxImageButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.morepaintings.giftbox_upload_box_image"), button -> openBoxImagePicker())
                .bounds(left + 12, top + 136, panelWidth - 24, 20)
                .build());

        this.giftImageButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.morepaintings.giftbox_upload_gift_image"), button -> openGiftImagePicker())
                .bounds(left + 12, top + 168, panelWidth - 24, 20)
                .build());

        this.sendButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.morepaintings.giftbox_send"), button -> this.applyGift())
                .bounds(left + 12, top + 204, 168, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("screen.morepaintings.cancel"), button -> this.onClose())
                .bounds(left + panelWidth - 180, top + 204, 168, 20)
                .build());

        this.setInitialFocus(this.recipientBox);
        updateGiftTypeButton();
    }

    private void toggleGiftType() {
        this.physicalGift = !this.physicalGift;
        updateGiftTypeButton();
    }

    private void updateGiftTypeButton() {
        if (this.giftTypeButton != null) {
            this.giftTypeButton.setMessage(Component.translatable(this.physicalGift
                    ? "screen.morepaintings.giftbox_type_physical"
                    : "screen.morepaintings.giftbox_type_gui"));
        }
    }

    private void openBoxImagePicker() {
        this.statusText = openPngFilePicker(true);
    }

    private void openGiftImagePicker() {
        this.statusText = openPngFilePicker(false);
    }

    private String openPngFilePicker(final boolean boxImage) {
        String selectedPath;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer filters = stack.mallocPointer(1);
            filters.put(stack.UTF8("*.png"));
            filters.flip();
            selectedPath = TinyFileDialogs.tinyfd_openFileDialog(
                    boxImage ? "Select Gift Box Texture PNG" : "Select Gift Preview PNG",
                    null,
                    filters,
                    "PNG image",
                    false
            );
        }

        if (selectedPath == null || selectedPath.isBlank()) {
            return "No file selected.";
        }

        Path pngPath = Path.of(selectedPath);
        try {
            byte[] bytes = Files.readAllBytes(pngPath);
            if (bytes.length == 0) {
                return "The selected file is empty.";
            }
            if (bytes.length > MorePaintingsMod.MAX_IMAGE_BYTES) {
                return "PNG too large. Max size is " + MorePaintingsMod.MAX_IMAGE_BYTES + " bytes.";
            }

            try (NativeImage image = NativeImage.read(bytes)) {
                if (image.getWidth() <= 0 || image.getHeight() <= 0) {
                    return "Selected PNG has invalid dimensions.";
                }
                if (image.getWidth() > MorePaintingsMod.MAX_IMAGE_DIMENSION || image.getHeight() > MorePaintingsMod.MAX_IMAGE_DIMENSION) {
                    return "PNG dimensions exceed maximum " + MorePaintingsMod.MAX_IMAGE_DIMENSION + "x" + MorePaintingsMod.MAX_IMAGE_DIMENSION + ".";
                }

                if (boxImage) {
                    this.boxImageWidth = image.getWidth();
                    this.boxImageHeight = image.getHeight();
                    this.boxImageData = bytes;
                    this.boxImageFileName = pngPath.getFileName().toString();
                } else {
                    this.giftImageWidth = image.getWidth();
                    this.giftImageHeight = image.getHeight();
                    this.giftImageData = bytes;
                    this.giftImageFileName = pngPath.getFileName().toString();
                }
            }

            return "PNG loaded: " + pngPath.getFileName().toString();
        } catch (IOException exception) {
            return "Could not read PNG: " + exception.getMessage();
        }
    }

    private void applyGift() {
        String recipient = this.recipientBox.getValue().trim();
        if (recipient.isBlank()) {
            this.statusText = "Enter a recipient player name.";
            return;
        }
        if (this.boxImageData.length == 0) {
            this.statusText = "Upload a gift box texture PNG first.";
            return;
        }
        if (this.giftImageData.length == 0) {
            this.statusText = "Upload a gift preview PNG first.";
            return;
        }
        if (this.physicalGift) {
            ItemStack giftItem = Minecraft.getInstance().player.getItemInHand(InteractionHand.OFF_HAND);
            if (giftItem.isEmpty() || giftItem.is(MorePaintingsMod.GIFT_BOX_ITEM.get())) {
                this.statusText = "Hold the item you want to gift in your off-hand.";
                return;
            }
        }

        MorePaintingsNetwork.sendToServer(new CreateGiftBoxPacket(
                this.hand == InteractionHand.MAIN_HAND,
                recipient,
                this.messageBox.getValue(),
                this.physicalGift,
                this.boxImageFileName,
                this.boxImageWidth,
                this.boxImageHeight,
                this.boxImageData,
                this.giftImageFileName,
                this.giftImageWidth,
                this.giftImageHeight,
                this.giftImageData
        ));

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_started", recipient), true);
        }
        this.onClose();
    }

    @Override
    public void render(final GuiGraphics guiGraphics, final int mouseX, final int mouseY, final float partialTick) {
        this.renderBackground(guiGraphics);

        int panelWidth = 360;
        int panelHeight = 240;
        float eased = 1.0F - (float)Math.pow(1.0F - this.animationProgress, 3);
        int left = (int) ((this.width - panelWidth) / 2 + (1.0F - eased) * -40.0F);
        int top = (this.height - panelHeight) / 2;

        guiGraphics.fill(left, top, left + panelWidth, top + panelHeight, 0xCC111111);
        guiGraphics.fill(left + 1, top + 1, left + panelWidth - 1, top + panelHeight - 1, 0xEE1C1C1C);

        guiGraphics.drawString(this.font, this.title, left + 12, top + 12, 0xFFFFFF, false);
        guiGraphics.drawString(this.font, Component.translatable("screen.morepaintings.giftbox_byline"), left + 12, top + 26, 0x9CE6FF, false);

        guiGraphics.drawString(this.font, Component.translatable("screen.morepaintings.giftbox_selected_box_image", this.boxImageFileName), left + 12, top + 196, 0xE5E5E5, false);
        guiGraphics.drawString(this.font, Component.translatable("screen.morepaintings.giftbox_selected_gift_image", this.giftImageFileName), left + 12, top + 208, 0xE5E5E5, false);
        guiGraphics.drawString(this.font, Component.literal(this.statusText), left + 12, top + 222, this.statusText.contains("error") ? 0xFF7777 : 0xA8FFA8, false);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
