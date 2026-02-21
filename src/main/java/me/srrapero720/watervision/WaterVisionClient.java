package me.srrapero720.watervision;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import me.srrapero720.watervision.client.render.TextureWrapper;
import me.srrapero720.watervision.client.screens.VisionScreen;
import me.srrapero720.watervision.common.commands.VisionCommands;
import me.srrapero720.watervision.common.network.VisionNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.watermedia.api.image.ImageAPI;

import java.net.URI;
import java.util.Objects;

public class WaterVisionClient implements ClientModInitializer {
    public static final int DEF_VOLUME = 100;
    public static final float DEF_SPEED = 1.0f;
    public static final boolean DEF_STRETCH = false;
    public static final float DEF_GAME_FADE_DURATION = 20.0f;
    public static final float DEF_VIDEO_FADE_DURATION = 20.0f;
    public static final boolean DEF_CONTROLS = true;
    public static final boolean DEF_EXIT = true;

    @Override
    public void onInitializeClient() {

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            client.getTextureManager().register(WaterVision.LOADING_ANIM_TEXTURE, new TextureWrapper.Renderer(ImageAPI.loadingGif("watervision")));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (WaterVision.ticks == Integer.MAX_VALUE) WaterVision.ticks = 0;
            WaterVision.ticks++;
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                VisionCommands.registerClient(dispatcher)
        );

        VisionNetwork.initClient();
    }


    @Environment(EnvType.CLIENT)
    public static void openScreen(final URI uri, final int volume, final float speed, final boolean stretchVideo, final float gameFadeDuration, final float videoFadeDuration, final boolean controls, final boolean exit) {
        Minecraft.getInstance().setScreen(new VisionScreen(uri, volume, speed, stretchVideo, gameFadeDuration, videoFadeDuration, controls, exit));
    }

    @Environment(EnvType.CLIENT)
    public static void closeScreen() {
        if (Minecraft.getInstance().screen instanceof VisionScreen) {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Environment(EnvType.CLIENT)
    public static void openOverlay(final URI uri) {
        VisionOverlay.uri = uri;
    }

    @Environment(EnvType.CLIENT)
    public static void closeOverlay() {
        VisionOverlay.uri = null;
    }

    @Environment(EnvType.CLIENT)
    public static void internal$blit(final GuiGraphics graphics, final ResourceLocation texture, final float alpha, final int x, final int y, final int offsetX, final int offsetY, final int width, final int height) {
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
        RenderSystem.enableBlend();
        graphics.blit(RenderType::guiTextured, texture, x, y, offsetX, offsetY, width, height, width, height);
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f); // 색상 초기화
    }
}
