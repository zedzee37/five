package zedzee.github.io.screen.widget;

import net.minecraft.client.MinecraftClient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ElementListWidget;

import java.util.List;


public class ButtonList extends ElementListWidget<ButtonList.ButtonEntry> {
//   MinecraftClient client, int width, int height, int y, int itemHeight, int headerHeight
    private int buttonSpacing;

    public ButtonList(
            MinecraftClient client,
            List<ButtonWidget> buttons,
            int buttonWidth,
            int buttonHeight,
            int buttonSpacing,
            int maxHeight
    ) {
        super(client, buttonWidth, Math.min(buttons.size() * (buttonHeight + buttonSpacing), maxHeight), 0, buttonHeight, 1);
        this.buttonSpacing = buttonSpacing;
        for (ButtonWidget widget : buttons) {
            addEntry(new ButtonEntry(widget));
        }
    }

    public static class Builder {
        private List<ButtonWidget> buttons;
        private int buttonWidth;
        private int buttonHeight;
        private int buttonSpacing;
        private int maxHeight;

        public Builder buttons(List<ButtonWidget> buttons) {
            this.buttons = buttons;
            return this;
        }

        public Builder buttonDimensions(int width, int height, int spacing) {
            this.buttonWidth = width;
            this.buttonHeight = height;
            this.buttonSpacing = spacing;
            return this;
        }

        public Builder maxHeight(int maxHeight) {
            this.maxHeight = maxHeight;
            return this;
        }

        public ButtonList create(MinecraftClient client) {
            return new ButtonList(
                    client,
                    this.buttons,
                    this.buttonWidth,
                    this.buttonHeight,
                    this.buttonSpacing,
                    this.maxHeight
            );
        }
    }

    class ButtonEntry extends ElementListWidget.Entry<ButtonEntry> {
        private ButtonWidget buttonWidget;

        public ButtonEntry(ButtonWidget widget) {
            buttonWidget = widget;
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return List.of(buttonWidget);
        }

        @Override
        public List<? extends Element> children() {
            return List.of(buttonWidget);
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
            buttonWidget.setPosition(ButtonList.this.getScrollbarX() - buttonWidget.getWidth() - 20, y);
            buttonWidget.render(context, mouseX, mouseY, tickDelta);
        }
    }
}
