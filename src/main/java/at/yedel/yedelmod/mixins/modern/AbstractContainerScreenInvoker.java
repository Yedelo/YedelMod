//? if modern {
package at.yedel.yedelmod.mixins.modern;



//? if >=26.4 {
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
//?}
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;



@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenInvoker {
    //? if >= 26.4 {
    @Accessor("slotGroups")
    List<SlotGroup> yedelmod$slotGroups();
    //?}

    @Invoker("slotClicked")
    //~ if >=26.4 'Slot' -> 'SlotWidget'
    void yedelmod$slotClicked(SlotWidget slot, int slotId, int buttonNum, ContainerInput containerInput);
}
//?}
