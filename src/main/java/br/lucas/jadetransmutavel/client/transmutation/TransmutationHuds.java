package br.lucas.jadetransmutavel.client.transmutation;

import br.lucas.jadetransmutavel.client.FormWheelScreen;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class TransmutationHuds {
   private static final List<TransmutationHud> HUDS = new ArrayList<>();

   private TransmutationHuds() {
   }

   public static void register(TransmutationHud var0) {
      HUDS.removeIf(var1 -> var1.id().equals(var0.id()));
      HUDS.add(var0);
   }

   public static Optional<TransmutationHud> resolve(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         for (TransmutationHud var2 : HUDS) {
            if (var2.supports(var0)) {
               return Optional.of(var2);
            }
         }

         return Optional.empty();
      } else {
         return Optional.empty();
      }
   }

   static {
      register(new TransmutationHud() {
         @Override
         public String id() {
            return "transmutable_heart";
         }

         @Override
         public Component title() {
            return Component.translatable("screen.jadetransmutavel.form_wheel");
         }

         @Override
         public int accent() {
            return -45683;
         }

         @Override
         public boolean supports(ItemStack var1) {
            return var1.getItem() instanceof TransmutableItem;
         }

         @Override
         public Screen createScreen(ItemStack var1) {
            return new FormWheelScreen();
         }
      });
   }
}
