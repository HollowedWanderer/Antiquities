package net.hollowed.antique.index;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.hollowed.antique.networking.*;

public class AntiquePackets {

    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(PedestalPacketPayload.ID, PedestalPacketPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SatchelPacketPayload.ID, SatchelPacketPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WallJumpPacketPayload.ID, WallJumpPacketPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(WallJumpParticlePacketPayload.ID, WallJumpParticlePacketPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CrawlPacketPayload.ID, CrawlPacketPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DyePacketPayload.ID, DyePacketPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(IllusionerParticlePacketPayload.ID, IllusionerParticlePacketPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(AddClothItemsPayload.ID, AddClothItemsPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ShockwaveParticlesPayload.ID, ShockwaveParticlesPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TuneAmethystForkPayload.ID, TuneAmethystForkPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PouncePacketPayload.ID, PouncePacketPayload.CODEC);

        SatchelPacketReceiver.registerServerPacket();
        WallJumpPacketReceiver.registerServerPacket();
        CrawlPacketReceiver.registerServerPacket();
        DyePacketReceiver.registerServerPacket();
        TuneAmethystForkReceiver.registerServerPacket();
        PouncePacketReceiver.registerServerPacket();
    }

    public static void initializeClient() {
        PedestalPacketReceiver.registerClientPacket();
        WallJumpParticlePacketReceiver.registerClientPacket();
        IllusionerParticlePacketReceiver.registerClientPacket();
        AddClothItemsPacketReceiver.registerClientPacket();
        ShockwaveParticlesReceiver.registerClientPacket();
    }
}
