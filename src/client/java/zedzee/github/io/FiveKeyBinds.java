package zedzee.github.io;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class FiveKeyBinds {
    public static List<KeyBinding> keyBindings = new ArrayList<>();
    public static KeyBinding openCacheKeyBinding;

    public static void init() {
        openCacheKeyBinding = registerKeyBinding("key.five.open_cache", GLFW.GLFW_KEY_Y);
    }

    private static KeyBinding registerKeyBinding(String translationKey, int code) {
        KeyBinding keyBinding = new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                code,
                "category.five.five"
        );
        keyBindings.add(keyBinding);
        return keyBinding;
    }
}
