package com.dandusnehith.morepaintings.client.gui;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.network.MorePaintingsNetwork;
import com.dandusnehith.morepaintings.network.UploadPaintingPacket;
import com.dandusnehith.morepaintings.util.PaintingDataHelper;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PaintingUploadScreen extends Screen {
    private final InteractionHand hand;

    private EditBox nameBox;
    private Button applyButton;

    private String selectedFileName = "None";
    private String statusText = "Select a PNG to create your custom painting.";
    private int imageWidth = 0;
    private int imageHeight = 0;
    private byte[] uploadedPng = new byte[0];

    public PaintingUploadScreen(final InteractionHand hand) {
        super(Component.translatable("screen.morepaintings.title"));
        this.hand = hand;
    }

    @Override
    protected void init() {
        int panelWidth = 320;
        int panelHeight = 176;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        this.nameBox = new EditBox(this.font, left + 12, top + 44, panelWidth - 24, 20, Component.translatable("screen.morepaintings.image_name"));
        this.nameBox.setMaxLength(64);
        this.nameBox.setHint(Component.translatable("screen.morepaintings.image_name"));

        this.addRenderableWidget(this.nameBox);

        this.addRenderableWidget(Button.builder(Component.translatable("screen.morepaintings.upload_png"), button -> this.openPngFilePicker())
                .bounds(left + 12, top + 72, panelWidth - 24, 20)
                .build());

        this.applyButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.morepaintings.apply"), button -> this.applyUploadedImage())
                .bounds(left + 12, top + 124, 148, 20)
                .build());
        this.applyButton.active = false;

        this.addRenderableWidget(Button.builder(Component.translatable("screen.morepaintings.cancel"), button -> this.onClose())
                .bounds(left + panelWidth - 160, top + 124, 148, 20)
                .build());

        this.setInitialFocus(this.nameBox);
    }

    private void openPngFilePicker() {
        String selectedPath;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer filters = stack.mallocPointer(1);
            filters.put(stack.UTF8("*.png"));
            filters.flip();
            selectedPath = TinyFileDialogs.tinyfd_openFileDialog(
                    "Select PNG for More Paintings",
                    null,
                    filters,
                    "PNG image",
                    false
            );
        }

        if (selectedPath == null || selectedPath.isBlank()) {
            this.statusText = "No file selected.";
            return;
        }

        Path pngPath = Path.of(selectedPath);

        try {
            byte[] bytes = Files.readAllBytes(pngPath);
            if (bytes.length == 0) {
                this.statusText = "The selected file is empty.";
                return;
            }
            if (bytes.length > MorePaintingsMod.MAX_IMAGE_BYTES) {
                this.statusText = "PNG too large. Max size is " + (MorePaintingsMod.MAX_IMAGE_BYTES / 1024 / 1024) + " MB.";
                return;
            }

            try (NativeImage image = NativeImage.read(bytes)) {
                this.imageWidth = image.getWidth();
                this.imageHeight = image.getHeight();
                if (this.imageWidth <= 0 || this.imageHeight <= 0 || this.imageWidth > MorePaintingsMod.MAX_IMAGE_DIMENSION || this.imageHeight > MorePaintingsMod.MAX_IMAGE_DIMENSION) {
                    this.statusText = "PNG dimensions exceed maximum " + MorePaintingsMod.MAX_IMAGE_DIMENSION + "x" + MorePaintingsMod.MAX_IMAGE_DIMENSION + ".";
                    this.uploadedPng = new byte[0];
                    this.applyButton.active = false;
                    return;
                }
            }

            this.uploadedPng = bytes;
            this.selectedFileName = pngPath.getFileName().toString();

            if (this.nameBox.getValue().isBlank()) {
                this.nameBox.setValue(PaintingDataHelper.sanitizeImageName(this.selectedFileName));
            }

            this.statusText = "PNG loaded: " + this.imageWidth + "x" + this.imageHeight;
            this.applyButton.active = true;
        } catch (IOException exception) {
            this.statusText = "Could not read PNG: " + exception.getMessage();
            this.uploadedPng = new byte[0];
            this.applyButton.active = false;
        }
    }

    private void applyUploadedImage() {
        if (this.uploadedPng.length == 0 || this.imageWidth <= 0 || this.imageHeight <= 0) {
            this.statusText = "Upload a valid PNG first.";
            this.applyButton.active = false;
            return;
        }

        String imageName = PaintingDataHelper.sanitizeImageName(this.nameBox.getValue());
        MorePaintingsNetwork.sendToServer(new UploadPaintingPacket(this.hand == InteractionHand.MAIN_HAND, imageName, this.imageWidth, this.imageHeight, this.uploadedPng));

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            ItemStack held = minecraft.player.getItemInHand(this.hand);
            if (held.is(MorePaintingsMod.CUSTOM_PAINTING_ITEM.get())) {
                PaintingDataHelper.writeToStack(held, imageName, this.imageWidth, this.imageHeight, this.uploadedPng);
                held.setHoverName(Component.literal(imageName));
            }
            minecraft.player.displayClientMessage(Component.literal("Uploaded PNG. Place it on a wall."), true);
        }

        this.onClose();
    }

    @Override
    public void render(final GuiGraphics guiGraphics, final int mouseX, final int mouseY, final float partialTick) {
        this.renderBackground(guiGraphics);

        int panelWidth = 320;
        int panelHeight = 176;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        guiGraphics.fill(left, top, left + panelWidth, top + panelHeight, 0xCC111111);
        guiGraphics.fill(left + 1, top + 1, left + panelWidth - 1, top + panelHeight - 1, 0xEE1C1C1C);

        guiGraphics.drawString(this.font, this.title, left + 12, top + 12, 0xFFFFFF, false);
        guiGraphics.drawString(this.font, Component.translatable("screen.morepaintings.byline"), left + 12, top + 26, 0x9CE6FF, false);

        guiGraphics.drawString(this.font, Component.translatable("screen.morepaintings.selected_file", this.selectedFileName), left + 12, top + 98, 0xE5E5E5, false);
        guiGraphics.drawString(this.font, Component.translatable("screen.morepaintings.detected_size", this.imageWidth, this.imageHeight), left + 12, top + 110, 0xA8FFA8, false);

        int statusColor = this.uploadedPng.length > 0 ? 0xA8FFA8 : 0xFFB6A8;
        guiGraphics.drawString(this.font, Component.literal(this.statusText).withStyle(ChatFormatting.ITALIC), left + 12, top + 152, statusColor, false);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
