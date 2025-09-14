package zedzee.github.io.attachment;


import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import zedzee.github.io.CacheInventory;
import zedzee.github.io.Five;

public class FiveAttachmentTypes {
    public static final AttachmentType<CacheInventory> cacheAttachmentType = AttachmentRegistry.create(
            Five.identifier("cache_data"),
            builder -> builder
                    .initializer(CacheInventory::new)
                    .persistent(CacheInventory.CODEC)
                    .syncWith(
                            CacheInventory.PACKET_CODEC,
                            AttachmentSyncPredicate.all()
                    )

    );

    public static void init() {

    }
}
