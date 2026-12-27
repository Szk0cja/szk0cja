package pl.szkocja;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

public class Auras {
    public static final String[] NAMES = {"Fioletowa", "Płomienna", "Śnieżna", "Serduszka", "Gwiezdna", "Zielona"};
    private static final SimpleParticleType[] TYPES = {ParticleTypes.WITCH, ParticleTypes.FLAME,
            ParticleTypes.SNOWFLAKE, ParticleTypes.HEART, ParticleTypes.END_ROD, ParticleTypes.HAPPY_VILLAGER};
    public static int active = -1;
    private static int age = 0;

    public static void tick(Minecraft mc) {
        if (active < 0 || mc.player == null || mc.level == null || mc.isPaused()) return;
        age++;
        if (active == 3 && age % 5 != 0) return;
        double angle = age * 0.3;
        for (int i = 0; i < 2; i++) {
            double a = angle + i * Math.PI;
            mc.level.addParticle(TYPES[active],
                    mc.player.getX() + Math.cos(a) * 0.8,
                    mc.player.getY() + 0.2 + (age % 30) / 20.0,
                    mc.player.getZ() + Math.sin(a) * 0.8, 0, 0, 0);
        }
    }
}
