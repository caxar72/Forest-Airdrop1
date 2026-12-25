package com.caxar72.forestdrop.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record HouseUpgradePayload(BlockPos pos, int level) implements CustomPayload {
    public static final Id<HouseUpgradePayload> ID = new Id<>(Identifier.of("forest_airdrop", "house_upgrade"));
    public static final PacketCodec<RegistryByteBuf, HouseUpgradePayload> CODEC = PacketCodec.tuple(
        BlockPos.PACKET_CODEC, HouseUpgradePayload::pos,
        net.minecraft.network.codec.PacketCodecs.VAR_INT, HouseUpgradePayload::level,
        HouseUpgradePayload::new
    );
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
