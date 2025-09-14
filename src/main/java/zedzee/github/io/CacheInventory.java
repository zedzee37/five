package zedzee.github.io;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.screen.ScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import zedzee.github.io.attachment.FiveAttachmentTypes;
import zedzee.github.io.screen.GenericNoInsertScreenHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CacheInventory implements Inventory {
    public static final int cacheSize = 27;
    public static final Codec<CacheInventory> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            NumberedItemStack.CODEC.listOf().fieldOf("items").forGetter(CacheInventory::getOrderedStacks)
            ).apply(instance, CacheInventory::new)
    );
    public static final PacketCodec<ByteBuf, CacheInventory> PACKET_CODEC = PacketCodecs.codec(CODEC);
    private final MutableText containerTitle;
    private final ScreenHandlerFactory screenHandlerFactory;
    private final DefaultedList<ItemStack> cache;

    public CacheInventory() {
        this.containerTitle = Text.literal("Items Cache");
        this.screenHandlerFactory = (i, playerInventory, playerEntity) -> new GenericNoInsertScreenHandler(
                ScreenHandlerType.GENERIC_9X3, i, playerInventory, this, 3
        );
        this.cache = DefaultedList.ofSize(cacheSize, ItemStack.EMPTY);
    }

    public CacheInventory(List<NumberedItemStack> cache) {
        this.containerTitle = Text.literal("Items Cache");
        this.screenHandlerFactory = (i, playerInventory, playerEntity) -> new GenericNoInsertScreenHandler(
                ScreenHandlerType.GENERIC_9X3, i, playerInventory, this, 3
        );

        this.cache = DefaultedList.ofSize(cacheSize, ItemStack.EMPTY);

        for (NumberedItemStack item : cache) {
            this.cache.set(item.slot, item.stack);
        }
    }

    public void openInventory(PlayerEntity player) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(screenHandlerFactory, containerTitle));
    }

    @Override
    public int size() {
        return this.cache.size();
    }

    @Override
    public boolean isEmpty() {
        return this.cache.isEmpty();
    }

    @Override
    public ItemStack getStack(int slot) {
        return this.cache.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack stack = Inventories.splitStack(this.cache, slot, amount);
        if (!stack.isEmpty()) {
            this.markDirty();
        }

        return stack;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack prevStack = this.cache.get(slot);
        this.cache.set(slot, ItemStack.EMPTY);
        return prevStack;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        this.cache.set(slot, stack);
    }

    @Override
    public void markDirty() {

    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }

    @Override
    public void clear() {
        this.cache.clear();
        this.markDirty();
    }

    public void add(ItemStack stack) {
        int remainingItems = stack.getCount();

        for (int i = 0; i < cacheSize; i++) {
            ItemStack item = this.getStack(i);

            if (item.getItem() != stack.getItem()) {
                continue;
            }

            int remainingCapacity = item.getItem().getMaxCount() - item.getCount();
            int amountToAdd = Math.min(remainingItems, remainingCapacity);
            remainingItems -= amountToAdd;
            cache.get(i).setCount(item.getCount() + amountToAdd);

            if (remainingItems <= 0) {
                return;
            }
        }

        ItemStack remainingStack = stack.copy();
        remainingStack.setCount(remainingItems);
        for (int i = 0; i < cacheSize; i++) {
            if (cache.get(i).isEmpty()) {
                cache.set(i, remainingStack);
                return;
            }
        }
    }

    public List<ItemStack> getItems() {
        return this.cache.stream().filter(stack -> !stack.isEmpty()).collect(Collectors.toList());
    }

    public List<NumberedItemStack> getOrderedStacks() {
        List<NumberedItemStack> stacks = new ArrayList<>();

        for (int i = 0; i < cacheSize; i++) {
            if (cache.get(i).isEmpty()) {
                continue;
            }
            stacks.add(new NumberedItemStack(cache.get(i), i));
        }

        return stacks;
    }

    public static CacheInventory getCache(PlayerEntity entity) {
        return entity.getAttachedOrCreate(FiveAttachmentTypes.cacheAttachmentType);
    }

    public record NumberedItemStack(ItemStack stack, int slot) {
        public static Codec<NumberedItemStack> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            ItemStack.CODEC.fieldOf("stack").forGetter(NumberedItemStack::stack),
                Codec.INT.fieldOf("slot").forGetter(NumberedItemStack::slot)
        ).apply(instance, NumberedItemStack::new));
    }

}
