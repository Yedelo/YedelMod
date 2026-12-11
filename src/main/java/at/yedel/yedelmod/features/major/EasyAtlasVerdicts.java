package at.yedel.yedelmod.features.major;



import at.yedel.yedelmod.config.YedelConfig;

import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.polyfrost.oneconfig.api.event.v1.events.ChatEvent;
import org.polyfrost.oneconfig.api.event.v1.events.PacketEvent;
import org.polyfrost.oneconfig.api.event.v1.events.WorldEvent;
import org.polyfrost.oneconfig.api.event.v1.invoke.impl.Subscribe;
import org.polyfrost.oneconfig.api.platform.v1.Platform;
import org.polyfrost.oneconfig.api.platform.v1.ScreenPlatform;
import org.polyfrost.oneconfig.utils.v1.Multithreading;
import net.minecraft.client.Minecraft;
//? if legacy {
/*import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import at.yedel.yedelmod.mixins.legacy.InvokerMinecraft;
*///?} else {

import at.yedel.yedelmod.mixins.modern.AbstractContainerScreenInvoker;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
//?}

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static at.yedel.yedelmod.launch.YedelModConstants.yedelogo;



public class EasyAtlasVerdicts {
    private static final EasyAtlasVerdicts INSTANCE = new EasyAtlasVerdicts();

    public static EasyAtlasVerdicts getInstance() {
        return INSTANCE;
    }

    private boolean inAtlas;
    private String verdict;

    private EasyAtlasVerdicts() {}

    @Subscribe
    public void onSuspectTeleport(ChatEvent.Receive event) {
        String text = event.getFullyUnformattedMessage();
        if (Objects.equals(text, "Teleporting you to Suspect")) {
            inAtlas = true;
        }
        else if (Objects.equals(text, "Atlas verdict submitted! Thank you :)")) {
            inAtlas = false;
        }
    }

    @Subscribe
    public void onLeaveAtlasPartTwo(WorldEvent.Unload event) {
        inAtlas = false;
    }

    public void submitInsufficientEvidenceVerdict() {
        if (YedelConfig.getInstance().enabled && YedelConfig.getInstance().easyAtlasVerdicts) {
            submitVerdict("Insufficient Evidence");
        }
    }

    public void submitEvidentWithoutDoubtVerdict() {
        if (YedelConfig.getInstance().enabled && YedelConfig.getInstance().easyAtlasVerdicts) {
            submitVerdict("Evident Without Doubt");
        }
    }
    private void submitVerdict(String name) {
        //~ if modern 'LocalClientPlayerEntity' -> 'LocalPlayer'
        LocalPlayer player = Minecraft.getInstance().player;
            if (inAtlas && player != null) {
                Platform.compatibility().displayChatMessage(yedelogo + " §eSubmitting an Atlas verdict for \"" + name + "\"...");
                // damn this would be easy with kotlin
                //~ if modern 'player.inventory.selectedSlot = 7' -> 'player.getInventory().setSelectedSlot(7)'
                player.getInventory().setSelectedSlot(7);
                Multithreading.schedule(() -> {
                    if (Platform.screen().current() == null) {
                        verdict = name;
                        //? if legacy
                        //((InvokerMinecraft) Minecraft.getInstance()).yedelmod$doUse();
                        //? else
                        Minecraft.getInstance().gameMode.useItem(Minecraft.getInstance().player, InteractionHand.MAIN_HAND);
                    }
                }, 250, TimeUnit.MILLISECONDS);
            }
    }

    @Subscribe
    public void reallyClickAtlasVerdict(PacketEvent.Receive event) {
        //~ if modern 'InventoryMenuSlotContentS2CPacket' -> 'ClientboundContainerSetSlotPacket'
        if (inAtlas && event.getPacket() instanceof ClientboundContainerSetSlotPacket) {
            //? if legacy {
            /*InventoryMenuSlotContentS2CPacket packet = (InventoryMenuSlotContentS2CPacket) event.getPacket();
            ItemStack item = packet.getItem();
            if (item == null) return;
            String itemName = Platform.i18n().getUnformattedText(item.getDisplayName());
            *///?} else {
            ClientboundContainerSetSlotPacket packet = (ClientboundContainerSetSlotPacket) event.getPacket();
            ItemStack item = packet.getItem();
            if (item == null) return;
            Component itemNameComponent = item.getCustomName();
            if (itemNameComponent == null) return;
            String itemName = itemNameComponent.getString();
            //?}
            if (Objects.equals(itemName, verdict)) {
                Multithreading.schedule(() -> {
                    Minecraft.getInstance().schedule(() -> {
                        //? if legacy {
                        /*if (Minecraft.getInstance().screen instanceof InventoryMenuScreen) {
                            int windowId = ((InventoryMenuScreen) Minecraft.getInstance().screen).menu.networkId;
                            Minecraft.getInstance().interactionManager.clickSlot(windowId, packet.getSlotId(), 0, 0, Minecraft.getInstance().player);
                            verdict = "";
                        }
                        *///?} else {
                        if (Platform.screen().current() instanceof AbstractContainerScreen screen) {
                            verdict = "";
                            // this is mad stupid
                            Slot slot = screen.getMenu().getSlot(packet.getSlot());
                            //? if >= 26.4 {
                            SlotWidget theWidget = null;
                            for (SlotGroup group : ((AbstractContainerScreenInvoker) screen).yedelmod$slotGroups()) {
                                for (SlotWidget widget : group.children()) {
                                    if (widget.slot() == slot) {
                                        theWidget = widget;
                                    }
                                }
                            }
                            //?}
                            if (theWidget == null) return;
                            ((AbstractContainerScreenInvoker) screen).yedelmod$slotClicked(/*? if >= 26.4 {*/ theWidget /*?} else {*//*slot*//*?}*/, packet.getSlot(), 0, ContainerInput.PICKUP);
                        }
                        //?}
                    });
                }, 250, TimeUnit.MILLISECONDS);
            }
        }
    }
}
