package br.lucas.jadetransmutavel.client.transmutation;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public interface TransmutationHud {
   String id();

   Component title();

   int accent();

   boolean supports(ItemStack var1);

   Screen createScreen(ItemStack var1);
}
