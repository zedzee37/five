package zedzee.github.io.screen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.Window;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import zedzee.github.io.Five;
import zedzee.github.io.blockentity.FiveCoreBlockEntity;
import zedzee.github.io.networking.CoreScreenPayload;
import zedzee.github.io.screen.widget.ButtonList;

import java.util.ArrayList;

public class FiveCoreBlockScreen extends Screen {
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_SPACING = 10;

    private FiveCoreBlockEntity blockEntity;
    private ButtonWidget currentButton;

    public FiveCoreBlockScreen(FiveCoreBlockEntity fiveCoreBlock) {
        super(Text.literal("Team Selector"));
        this.blockEntity = fiveCoreBlock;
    }

    @Override
    protected void init() {
        if (client == null) {
            return;
        }

        Window window = client.getWindow();

        ArrayList<ButtonWidget> buttons = getButtons();
        if (buttons == null) {
            return;
        }

        ButtonList list = new ButtonList.Builder()
                .buttons(buttons)
                .buttonDimensions(BUTTON_WIDTH, BUTTON_HEIGHT, BUTTON_SPACING)
                .maxHeight(window.getScaledHeight() - 50)
                .create(client);

        list.setPosition((window.getScaledWidth() / 2) - (list.getWidth() / 2), (window.getScaledHeight() / 2) - (list.getHeight() / 2));
        this.addDrawableChild(list);
    }

    private ArrayList<ButtonWidget> getButtons() {
        ArrayList<ButtonWidget> buttons = new ArrayList<>();

        Scoreboard scoreboard = client.getServer().getScoreboard();

        for (Team team : scoreboard.getTeams()) {
            ButtonWidget button = new ButtonWidget.Builder(team.getDisplayName(), (widget) -> {
                if (currentButton != null) {
                    currentButton.active = true;
                }

                currentButton = widget;
                currentButton.active = false;
                blockEntity.setTeam(team);
                ClientPlayNetworking.send(new CoreScreenPayload(team.getName(), blockEntity.getPos(), blockEntity.getWorld().getRegistryKey()));
            })
                    .dimensions(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT)
                    .build();

            Team currentTeam = blockEntity.getTeam();
            if (currentTeam == team) {
                button.active = false;
                currentButton = button;
            }

            buttons.add(button);
        }

        return buttons;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
    }
}
