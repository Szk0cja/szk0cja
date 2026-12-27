package pl.szkocja;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Peleryny", "Skrzydła", "Czapki", "Twarz", "Plecaki", "Ręce",
            "Buty", "Zwierzaki", "Aury", "Emotki", "Tarcze"};
    private static final int AURAS = 8;
    private static int tab = AURAS;
    private final float[] hover = new float[12];
    private int left, top;
    private float yaw = 0;
    private boolean dragging = false;

    public MenuScreen() {
        super(Component.literal("Szk0cja Kosmetyki"));
    }

    @Override
    protected void init() {
        left = (width - 400) / 2;
        top = (height - 220) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int t = i;
            addRenderableWidget(Button.builder(Component.literal(TABS[i]), b -> tab = t)
                    .bounds(left + 8, top + 26 + i * 17, 80, 16).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Zdejmij wszystko"), b -> Auras.active = -1)
                .bounds(left + 292, top + 192, 100, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
        g.fill(left, top, left + 400, top + 220, 0xE01B102E);
        g.fill(left, top, left + 400, top + 2, 0xFF9B5CFF);
        g.fill(left + 288, top + 8, left + 394, top + 216, 0xFF261640);
        long time = System.currentTimeMillis();
        for (int i = 0; i < 60; i++) {
            int x = left + (i * 67) % 398;
            int y = top + 2 + (int) ((i * 41 + time / (30 + i % 4 * 10)) % 216);
            g.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, 0x88FFFFFF);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawString(font, "SZK0CJA", left + 8, top + 10, 0xFFC9A3FF);
        for (int i = 0; i < 12; i++) {
            int x = cardX(i), y = cardY(i);
            boolean over = inCard(i, mouseX, mouseY);
            hover[i] += ((over ? 1f : 0f) - hover[i]) * 0.25f;
            int lift = Math.round(hover[i] * 3);
            boolean ready = tab == AURAS && i < Auras.NAMES.length;
            boolean on = ready && Auras.active == i;
            g.fill(x, y - lift, x + 44, y + 58 - lift, on ? 0xFF6B3FB0 : over ? 0xFF43296B : 0xFF2E1C4C);
            g.drawCenteredString(font, on ? "ON" : ready ? "✦" : "?", x + 22, y + 25 - lift,
                    ready ? 0xFFE3CCFF : 0xFF77668F);
        }
        if (minecraft.player != null) {
            drawPlayer(g, minecraft.player);
        }
        for (int i = 0; i < 12; i++) {
            if (inCard(i, mouseX, mouseY)) {
                String name = tab == AURAS && i < Auras.NAMES.length ? Auras.NAMES[i] : "Wkrótce";
                g.renderTooltip(font, Component.literal(name), mouseX, mouseY);
            }
        }
    }

    private void drawPlayer(GuiGraphics g, LivingEntity p) {
        float body = p.yBodyRot, rot = p.getYRot(), pitch = p.getXRot();
        float head = p.yHeadRot, headOld = p.yHeadRotO;
        p.yBodyRot = 180 + yaw;
        p.setYRot(180 + yaw);
        p.setXRot(0);
        p.yHeadRot = 180 + yaw;
        p.yHeadRotO = 180 + yaw;
        InventoryScreen.renderEntityInInventory(g, left + 341, top + 105, 60,
                new Vector3f(0, p.getBbHeight() / 2, 0),
                new Quaternionf().rotateZ((float) Math.PI), null, p);
        p.yBodyRot = body;
        p.setYRot(rot);
        p.setXRot(pitch);
        p.yHeadRot = head;
        p.yHeadRotO = headOld;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            yaw += (float) dx * 1.5f;
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    private int cardX(int i) {
        return left + 96 + (i % 4) * 48;
    }

    private int cardY(int i) {
        return top + 26 + (i / 4) * 62;
    }

    private boolean inCard(int i, double mx, double my) {
        return mx >= cardX(i) && mx < cardX(i) + 44 && my >= cardY(i) && my < cardY(i) + 58;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && mx >= left + 288 && mx < left + 394 && my >= top + 8 && my < top + 188) {
            dragging = true;
            return true;
        }
        if (button == 0 && tab == AURAS) {
            for (int i = 0; i < Auras.NAMES.length; i++) {
                if (inCard(i, mx, my)) {
                    Auras.active = Auras.active == i ? -1 : i;
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
