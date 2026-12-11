package at.yedel.yedelmod.features;



import at.yedel.yedelmod.config.YedelConfig;
import org.polyfrost.oneconfig.api.event.v1.EventManager;
import org.polyfrost.oneconfig.api.event.v1.events.WorldEvent;
import org.polyfrost.oneconfig.api.platform.v1.Platform;
import net.hypixel.modapi.HypixelModAPI;
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket;
import net.minecraft.client.Minecraft;
//? if legacy {
//import net.minecraft.world.WorldSettings;
//?} else
import net.minecraft.world.level.GameType;


import java.util.Objects;

import static at.yedel.yedelmod.launch.YedelModConstants.yedelogo;



public class LimboGamemode {
    private static final LimboGamemode INSTANCE = new LimboGamemode();

    public static LimboGamemode getInstance() {
        return INSTANCE;
    }

    private boolean inLimboServer;

    // like it could be different for alpha and it actually is but alpha is closed now so i can't test it
    private boolean isInLimbo() {
        return inLimboServer;
    }

    private LimboGamemode() {
        HypixelModAPI.getInstance().registerHandler(ClientboundLocationPacket.class, this::handleLocationPacket);
        EventManager.register(WorldEvent.Unload.class, (event) -> inLimboServer = false);
    }

    private void handleLocationPacket(ClientboundLocationPacket packet) {
        inLimboServer = Objects.equals(packet.getServerName(), "limbo");
        if (YedelConfig.getInstance().enabled && YedelConfig.getInstance().limboCreativeMode && inLimboServer) {
            giveCreative();
        }
    }

    public void attemptCreative() {
        if (isInLimbo()) {
            giveCreative();
        }
        else {
            Platform.compatibility().displayChatMessage(yedelogo + " §cLimbo check failed, try again in a bit or rejoin!");
        }
    }

    public void attemptSurvival() {
        if (isInLimbo()) {
            giveSurvival();
        }
        else {
            Platform.compatibility().displayChatMessage(yedelogo + " §cLimbo check failed, try again in a bit or rejoin!");
        }
    }

    private void giveCreative() {
        //? if legacy {
        //Minecraft.getInstance().interactionManager.setGameMode(WorldSettings.GameMode.CREATIVE);
        //?} else
        Minecraft.getInstance().gameMode.setLocalMode(GameType.CREATIVE);
        Platform.compatibility().displayChatMessage(yedelogo + " §eSet gamemode to creative!");
    }

    private void giveSurvival() {
        //? if legacy {
        //Minecraft.getInstance().interactionManager.setGameMode(WorldSettings.GameMode.SURVIVAL);
        //?} else
        Minecraft.getInstance().gameMode.setLocalMode(GameType.SURVIVAL);
        Platform.compatibility().displayChatMessage(yedelogo + " §eSet gamemode to survival!");
    }
}
