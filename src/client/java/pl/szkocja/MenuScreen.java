package pl.szkocja;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Peleryny", "Skrzydła", "Aury"};
    private static final String[][] ITEMS = {
            {"Ametyst", "Nocne niebo", "Róża", "Galaktyka"},
            {"Anielskie", "Smocze", "Motyle", "Mroczne"},
            {"Fiolet", "Płomień", "Lód", "Toksyna"}};
    private static final int[] COLORS = {0xFF9B5CFF, 0xFF4B3AA8, 0xFFD25CC8, 0xFF6E2FB5};
    private static final String[] equipped = new String[TABS.length];
    private final float[] hover = new float[4];
    private int tab = 0, left, top;

    public MenuScreen() {
        super(Component.literal("Szk0cja Kosmetyki"));
    }

    @Override
    protected void init() {
        left = (width - 400) / 2;
        top = (height - 210) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int t = i;
            addRenderableWidget(Button.builder(Component.literal(TABS[i]), b -> tab = t)
                    .bounds(left + 8, top + 30 + i * 24, 80, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Zdejmij wszystko"),
                        b -> java.util.Arrays.fill(equipped, null))
                .bounds(left + 292, top + 180, 100, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x88000000);
        g.fill(left, top, left + 400, top + 210, 0xF01B102E);
        g.fill(left, top, left + 400, top + 2, 0xFF9B5CFF);
        g.fill(left + 288, top + 8, left + 394, top + 204, 0xFF261640);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawString(font, "Szk0cja Kosmetyki", left + 8, top + 10, 0xFFC9A3FF);
        for (int i = 0; i < 4; i++) {
            int x = cardX(i), y = top + 30;
            boolean over = inCard(i, mouseX, mouseY);
            hover[i] += ((over ? 1f : 0f) - hover[i]) * 0.25f;
            int lift = Math.round(hover[i] * 4);
            boolean on = ITEMS[tab][i].equals(equipped[tab]);
            g.fill(x, y - lift, x + 44, y + 90 - lift, on ? 0xFF6B3FB0 : over ? 0xFF43296B : 0xFF2E1C4C);
            g.fill(x + 10, y + 10 - lift, x + 34, y + 58 - lift, COLORS[i]);
            g.drawCenteredString(font, on ? "ON" : String.valueOf(i + 1), x + 22, y + 72 - lift, 0xFFFFFFFF);
        }
        if (minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + 292, top + 20,
                    left + 390, top + 170, 55, 0.0625f, mouseX, mouseY, minecraft.player);
        }
        for (int i = 0; i < 4; i++) {
            if (inCard(i, mouseX, mouseY)) {
                g.renderTooltip(font, Component.literal(ITEMS[tab][i]), mouseX, mouseY);
            }
        }
    }

    private int cardX(int i) {
        return left + 96 + i * 48;
    }

    private boolean inCard(int i, double mx, double my) {
        return mx >= cardX(i) && mx < cardX(i) + 44 && my >= top + 30 && my < top + 120;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < 4; i++) {
            if (button == 0 && inCard(i, mx, my)) {
                String item = ITEMS[tab][i];
                equipped[tab] = item.equals(equipped[tab]) ? null : item;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
