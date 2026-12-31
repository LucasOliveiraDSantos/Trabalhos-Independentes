package br.lucas.jadetransmutavel.client;

public final class JadeQuality {
   private JadeQuality() {
   }

   public static JadeQuality.Level get() {
      return JadeQuality.Level.NORMAL;
   }

   public static int[] auraColor() {
      return new int[]{215, 0, 255};
   }

   public static int auraSaturation() {
      return 150;
   }

   public static int auraBrightness() {
      return 150;
   }

   public static int scale(int var0) {
      return Math.max(0, Math.round(var0 * get().particleScale));
   }

   public static enum Level {
      NORMAL(1.0F, 6, 1, false, 0.45F, 80);

      public final float particleScale;
      public final int auraBubbles;
      public final int auraLayers;
      public final boolean auraExtras;
      public final float auraScale;
      public final int auraAlpha;

      private Level(float nullxx, int nullxxx, int nullxxxx, boolean nullxxxxx, float nullxxxxxx, int nullxxxxxxx) {
         this.particleScale = nullxx;
         this.auraBubbles = nullxxx;
         this.auraLayers = nullxxxx;
         this.auraExtras = nullxxxxx;
         this.auraScale = nullxxxxxx;
         this.auraAlpha = nullxxxxxxx;
      }
   }
}
