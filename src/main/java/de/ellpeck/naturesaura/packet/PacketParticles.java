package de.ellpeck.naturesaura.packet;

import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.api.aura.type.IAuraType;
import de.ellpeck.naturesaura.blocks.multi.Multiblocks;
import de.ellpeck.naturesaura.entities.EntityStructureFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public record PacketParticles(float posX, float posY, float posZ, int particleType, List<Integer> data) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PacketParticles> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(NaturesAura.MOD_ID, "particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketParticles> CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT, PacketParticles::posX,
        ByteBufCodecs.FLOAT, PacketParticles::posY,
        ByteBufCodecs.FLOAT, PacketParticles::posZ,
        ByteBufCodecs.INT, PacketParticles::particleType,
        ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.INT), PacketParticles::data,
        PacketParticles::new);

    public PacketParticles(float posX, float posY, float posZ, Type particleType, int... data) {
        this(posX, posY, posZ, particleType.ordinal(), Arrays.stream(data).boxed().toList());
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return PacketParticles.TYPE;
    }

    public static void onMessage(PacketParticles message, IPayloadContext ctx) {
        var level = Minecraft.getInstance().level;
        if (level != null)
            Type.values()[message.particleType].action.accept(message, level, level.getRandom());
    }

    public enum Type {
        TR_GOLD_POWDER((message, level, random) -> {
            var pos = BlockPos.containing(message.posX, message.posY, message.posZ);
            Multiblocks.TREE_RITUAL.forEach(pos, 'G', (dustPos, matcher) -> {
                var state = level.getBlockState(dustPos);
                var box = state.getShape(level, dustPos).bounds();
                NaturesAuraAPI.instance().spawnMagicParticle(
                    dustPos.getX() + box.minX + (box.maxX - box.minX) * random.nextFloat(),
                    dustPos.getY() + 0.1F,
                    dustPos.getZ() + box.minZ + (box.maxZ - box.minZ) * random.nextFloat(),
                    (float) random.nextGaussian() * 0.02F,
                    random.nextFloat() * 0.01F + 0.02F,
                    (float) random.nextGaussian() * 0.02F,
                    0xf4cb42, 2F, 50, 0F, false, true);
                return true;
            });
        }),
        TR_CONSUME_ITEM((message, level, random) -> {
            for (var i = random.nextInt(20) + 10; i >= 0; i--) {
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 0.5F, message.posY + 0.9F, message.posZ + 0.5F,
                    (float) random.nextGaussian() * 0.04F, random.nextFloat() * 0.04F, (float) random.nextGaussian() * 0.04F,
                    0x89cc37, 1.5F, 25, 0F, false, true);
            }
        }),
        TR_DISAPPEAR((message, level, random) -> {
            for (var i = random.nextInt(5) + 3; i >= 0; i--) {
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextFloat(), message.posY + random.nextFloat(), message.posZ + random.nextFloat(),
                    0F, 0F, 0F,
                    0x33FF33, 1F, 50, 0F, false, true);
            }
        }),
        TR_SPAWN_RESULT((message, level, random) -> {
            for (var i = random.nextInt(10) + 10; i >= 0; i--) {
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX, message.posY, message.posZ,
                    random.nextGaussian() * 0.1F, random.nextGaussian() * 0.1F, random.nextGaussian() * 0.1F,
                    0x89cc37, 2F, 100, 0F, true, true);
            }
        }),
        ALTAR_CONVERSION((message, level, random) -> {
            var color = message.data.getFirst();
            for (var i = random.nextInt(5) + 2; i >= 0; i--) {
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 0.25F + random.nextFloat() * 0.5F,
                    message.posY + 0.9F + 0.25F * random.nextFloat(),
                    message.posZ + 0.25F + random.nextFloat() * 0.5F,
                    random.nextGaussian() * 0.02F, random.nextFloat() * 0.02F, random.nextGaussian() * 0.02F,
                    color, random.nextFloat() * 1.5F + 0.75F, 20, 0F, false, true);
            }
        }),
        POTION_GEN((message, level, random) -> {
            var color = message.data.getFirst();
            var releaseAura = message.data.get(1) > 0;
            for (var i = random.nextInt(5) + 5; i >= 0; i--) {
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextFloat(),
                    message.posY + 1.1F,
                    message.posZ + random.nextFloat(),
                    random.nextGaussian() * 0.01F, random.nextFloat() * 0.1F, random.nextGaussian() * 0.01F,
                    color, 2F + random.nextFloat(), 40, 0F, true, true);

                if (releaseAura)
                    for (var x = -1; x <= 1; x += 2)
                        for (var z = -1; z <= 1; z += 2) {
                            NaturesAuraAPI.instance().spawnMagicParticle(
                                message.posX + x * 3 + 0.5F,
                                message.posY + 2.5,
                                message.posZ + z * 3 + 0.5F,
                                random.nextGaussian() * 0.02F,
                                random.nextFloat() * 0.04F,
                                random.nextGaussian() * 0.02F,
                                0xd6340c, 1F + random.nextFloat() * 2F, 75, 0F, true, true);
                        }
            }
        }),
        PLANT_BOOST((message, level, random) -> {
            for (var i = random.nextInt(20) + 15; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextFloat(),
                    message.posY + 0.25F + random.nextFloat() * 0.5F,
                    message.posZ + random.nextFloat(),
                    0F, random.nextFloat() * 0.02F, 0F,
                    0x5ccc30, 1F + random.nextFloat() * 2F, 50, 0F, false, true);
        }),
        FLOWER_GEN_CONSUME((message, level, random) -> {
            var color = message.data.getFirst();
            for (var i = random.nextInt(10) + 10; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 0.25F + random.nextFloat() * 0.5F,
                    message.posY + 0.25F + random.nextFloat() * 0.5F,
                    message.posZ + 0.25F + random.nextFloat() * 0.5F,
                    random.nextGaussian() * 0.02F,
                    random.nextGaussian() * 0.02F,
                    random.nextGaussian() * 0.02F,
                    color, random.nextFloat() * 2F + 1F, 25, 0F, false, true);
        }),
        FLOWER_GEN_AURA_CREATION((message, level, random) -> {
            for (var i = random.nextInt(10) + 5; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 0.25F + random.nextFloat() * 0.5F,
                    message.posY + 1.01F,
                    message.posZ + 0.25F + random.nextFloat() * 0.5F,
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.04F + 0.02F,
                    random.nextGaussian() * 0.01F,
                    0x5ccc30, 1F + random.nextFloat() * 1.5F, 40, 0F, false, true);
        }),
        PLACER_PLACING((message, level, random) -> {
            for (var i = random.nextInt(20) + 20; i >= 0; i--) {
                var side = random.nextBoolean();
                var x = side ? random.nextFloat() : random.nextBoolean() ? 1.1F : -0.1F;
                var z = !side ? random.nextFloat() : random.nextBoolean() ? 1.1F : -0.1F;
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + x, message.posY + 0.1F + random.nextFloat() * 0.98F, message.posZ + z,
                    0F, 0F, 0F,
                    0xad7a37, random.nextFloat() + 1F, 50, 0F, true, true);
            }
        }),
        HOPPER_UPGRADE((message, level, random) -> {
            for (var i = random.nextInt(20) + 10; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX, message.posY + 0.45F, message.posZ,
                    random.nextGaussian() * 0.015F,
                    random.nextGaussian() * 0.015F,
                    random.nextGaussian() * 0.015F,
                    0xdde7ff, random.nextFloat() + 1F, 30, -0.06F, true, true);
        }),
        SHOCKWAVE_CREATOR((message, level, random) -> {
            for (var i = 0; i < 360; i += 2) {
                var rad = Math.toRadians(i);
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX, message.posY + 0.01F, message.posZ,
                    (float) Math.sin(rad) * 0.65F,
                    0F,
                    (float) Math.cos(rad) * 0.65F,
                    0x911b07, 3F, 10, 0F, false, true);
            }
        }),
        OAK_GENERATOR((message, level, random) -> {
            var sapX = message.data.getFirst();
            var sapY = message.data.get(1);
            var sapZ = message.data.get(2);
            var releaseAura = message.data.get(3) > 0;
            for (var i = random.nextInt(20) + 10; i >= 0; i--)
                NaturesAuraAPI.instance().spawnParticleStream(
                    sapX + 0.5F + (float) random.nextGaussian() * 3F,
                    sapY + 0.5F + random.nextFloat() * 4F,
                    sapZ + 0.5F + (float) random.nextGaussian() * 3F,
                    message.posX + 0.5F,
                    message.posY + 0.5F,
                    message.posZ + 0.5F,
                    0.6F, BiomeColors.getAverageGrassColor(level, new BlockPos(sapX, sapY, sapZ)), 1.5F);
            if (releaseAura)
                for (var i = random.nextInt(10) + 10; i >= 0; i--)
                    NaturesAuraAPI.instance().spawnMagicParticle(
                        message.posX + 0.25F + random.nextFloat() * 0.5F,
                        message.posY + 1.01F,
                        message.posZ + 0.25F + random.nextFloat() * 0.5F,
                        random.nextGaussian() * 0.03F,
                        random.nextFloat() * 0.04F + 0.04F,
                        random.nextGaussian() * 0.03F,
                        0x5ccc30, 1F + random.nextFloat() * 1.5F, 60, 0F, false, true);
        }),
        OFFERING_TABLE((message, level, random) -> {
            var genX = message.data.getFirst();
            var genY = message.data.get(1);
            var genZ = message.data.get(2);
            for (var i = random.nextInt(20) + 10; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX, message.posY + 0.5F, message.posZ,
                    random.nextGaussian() * 0.02F,
                    random.nextFloat() * 0.25F,
                    random.nextGaussian() * 0.02F,
                    0xffadfd, 1.5F, 40, 0F, false, true);
            for (var i = random.nextInt(50) + 30; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    genX + 0.5F + random.nextGaussian() * 2.5F,
                    genY + 0.1F,
                    genZ + 0.5F + random.nextGaussian() * 2.5F,
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.01F,
                    random.nextGaussian() * 0.01F,
                    0xd3e4ff, 1.5F, 150, 0F, false, true);
        }),
        PICKUP_STOPPER((message, level, random) -> NaturesAuraAPI.instance().spawnMagicParticle(
            message.posX, message.posY + 0.4F, message.posZ,
            random.nextGaussian() * 0.005F,
            random.nextFloat() * 0.005F,
            random.nextGaussian() * 0.005F,
            0xcc3116, 1.5F, 40, 0F, false, true)),
        SPAWN_LAMP((message, level, random) -> {
            for (var i = random.nextInt(5) + 5; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 0.3F + random.nextFloat() * 0.4F,
                    message.posY + 0.15F + random.nextFloat() * 0.5F,
                    message.posZ + 0.3F + random.nextFloat() * 0.4F,
                    0F, 0F, 0F,
                    0xf4a142, 1F, 30, 0F, false, true);
        }),
        ANIMAL_GEN_CREATE((message, level, random) -> {
            for (var i = random.nextInt(5) + 5; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 0.25F + random.nextFloat() * 0.5F,
                    message.posY + 1.01F,
                    message.posZ + 0.25F + random.nextFloat() * 0.5F,
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.04F + 0.02F,
                    random.nextGaussian() * 0.01F,
                    0xd13308, 1F + random.nextFloat() * 1.5F, 40, 0F, false, true);
        }),
        ANIMAL_GEN_CONSUME((message, level, random) -> {
            var child = message.data.getFirst() > 0;
            var height = message.data.get(1) / 10F;
            var genX = message.data.get(2);
            var genY = message.data.get(3);
            var genZ = message.data.get(4);
            for (var i = child ? random.nextInt(10) + 10 : random.nextInt(20) + 20; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextGaussian() * 0.25F,
                    message.posY + height * 0.75F + random.nextGaussian() * 0.25F,
                    message.posZ + random.nextGaussian() * 0.25F,
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.01F,
                    random.nextGaussian() * 0.01F,
                    0x42f4c8, random.nextFloat() * (child ? 0.5F : 2F) + 1F, random.nextInt(30) + 40, 0F, true, true);
            NaturesAuraAPI.instance().spawnParticleStream(
                message.posX, message.posY + height * 0.75F, message.posZ,
                genX + 0.5F, genY + 0.5F, genZ + 0.5F,
                0.15F, 0x41c4f4, child ? 1.5F : 3F);
        }),
        END_FLOWER_DECAY((message, level, random) -> {
            var color = message.data.getFirst();
            for (var i = random.nextInt(10) + 20; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextFloat(),
                    message.posY + random.nextFloat(),
                    message.posZ + random.nextFloat(),
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.01F,
                    random.nextGaussian() * 0.01F,
                    color, 1.5F, 80, 0F, true, true);
        }),
        ANIMAL_SPAWNER((message, level, random) -> {
            for (var i = random.nextInt(20) + 10; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX, message.posY + 0.5F, message.posZ,
                    random.nextGaussian() * 0.02F,
                    random.nextFloat() * 0.02F,
                    random.nextGaussian() * 0.02F,
                    0x16b7b2, 1.5F, 40, 0F, false, true);
        }),
        RF_CONVERTER((message, level, random) -> {
            for (var i = random.nextInt(5) + 2; i >= 0; i--)
                Multiblocks.RF_CONVERTER.forEach(BlockPos.containing(message.posX, message.posY, message.posZ), 'R', (blockPos, matcher) -> {
                    if (random.nextFloat() < 0.35F) {
                        NaturesAuraAPI.instance().spawnParticleStream(
                            blockPos.getX() + random.nextFloat(),
                            blockPos.getY() + random.nextFloat(),
                            blockPos.getZ() + random.nextFloat(),
                            message.posX + random.nextFloat(),
                            message.posY + random.nextFloat(),
                            message.posZ + random.nextFloat(),
                            0.05F, 0xff1a05, 1.5F);
                    }
                    return true;
                });
        }),
        END_FLOWER_CONSUME((message, level, random) -> {
            var color = message.data.getFirst();
            for (var i = random.nextInt(20) + 10; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX, message.posY + 0.5F, message.posZ,
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.01F,
                    random.nextGaussian() * 0.01F,
                    color, 1.5F, 40, 0F, false, true);
        }),
        MOVER_CART((message, level, random) -> {
            var motionX = message.data.getFirst() / 100F;
            var motionY = message.data.get(1) / 100F;
            var motionZ = message.data.get(2) / 100F;
            for (var i = random.nextInt(60) + 30; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextGaussian() * 10F,
                    message.posY + random.nextGaussian() * 10F,
                    message.posZ + random.nextGaussian() * 10F,
                    motionX * 0.2F, motionY * 0.2F, motionZ * 0.2F,
                    IAuraType.forLevel(level).getColor(), 2F, 30, 0F, false, true);
        }),
        MOSS_GENERATOR((message, level, random) -> {
            for (var i = random.nextInt(30) + 30; i >= 0; i--) {
                var side = random.nextInt(3);
                var x = side != 0 ? random.nextFloat() : random.nextBoolean() ? 1.1F : -0.1F;
                var y = side != 1 ? random.nextFloat() : random.nextBoolean() ? 1.1F : -0.1F;
                var z = side != 2 ? random.nextFloat() : random.nextBoolean() ? 1.1F : -0.1F;
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + x,
                    message.posY + y,
                    message.posZ + z,
                    0F, 0F, 0F,
                    0x184c0d, random.nextFloat() + 1F, 30, 0F, true, true);
            }
            for (var i = random.nextInt(20) + 10; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextFloat(),
                    message.posY + 1F,
                    message.posZ + random.nextFloat(),
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.04F + 0.02F,
                    random.nextGaussian() * 0.01F,
                    0x5ccc30, 1F + random.nextFloat() * 1.5F, 40, 0F, true, true);
        }),
        FIREWORK_GEN((message, level, random) -> {
            var goalX = message.data.getFirst();
            var goalY = message.data.get(1);
            var goalZ = message.data.get(2);
            NaturesAuraAPI.instance().setParticleSpawnRange(64);
            for (var i = random.nextInt(30) + 30; i >= 0; i--)
                NaturesAuraAPI.instance().spawnParticleStream(
                    message.posX + (float) random.nextGaussian(),
                    message.posY + (float) random.nextGaussian(),
                    message.posZ + (float) random.nextGaussian(),
                    goalX + 0.25F + random.nextFloat() * 0.5F,
                    goalY + 0.25F + random.nextFloat() * 0.5F,
                    goalZ + 0.25F + random.nextFloat() * 0.5F,
                    0.65F, message.data.get(3 + random.nextInt(message.data.size() - 3)), 1F);
            NaturesAuraAPI.instance().setParticleSpawnRange(32);
        }),
        DIMENSION_RAIL((message, level, random) -> {
            var width = message.data.getFirst() / 100F;
            var height = message.data.get(1) / 100F;
            var depth = message.data.get(2) / 100F;
            for (var i = random.nextInt(100) + 50; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextFloat() * width,
                    message.posY + random.nextFloat() * height,
                    message.posZ + random.nextFloat() * depth,
                    0F, 0F, 0F, 0xd60cff, 1F + random.nextFloat(), 60, 0F, false, true);
        }),
        PROJECTILE_GEN((message, level, random) -> {
            var x = message.data.getFirst();
            var y = message.data.get(1);
            var z = message.data.get(2);
            for (var i = random.nextInt(10) + 5; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    x + 0.25F + random.nextFloat() * 0.5F,
                    y + 1.01F,
                    z + 0.25F + random.nextFloat() * 0.5F,
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.04F + 0.02F,
                    random.nextGaussian() * 0.01F,
                    0x5ccc30, 1F + random.nextFloat() * 1.5F, 40, 0F, false, true);
            for (var i = random.nextInt(10) + 10; i >= 0; i--)
                level.addParticle(ParticleTypes.FIREWORK,
                    message.posX, message.posY, message.posZ,
                    random.nextGaussian() * 0.03F,
                    random.nextGaussian() * 0.03F,
                    random.nextGaussian() * 0.03F);
        }),
        BLAST_FURNACE_BOOSTER((message, level, random) -> {
            var worked = message.data.getFirst() > 0;
            for (var i = random.nextInt(10) + 5; i >= 0; i--)
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    message.posX + 5 / 16F + random.nextInt(6) / 16F,
                    message.posY + 0.6F,
                    message.posZ + 5 / 16F + random.nextInt(6) / 16F,
                    random.nextGaussian() * 0.005F,
                    random.nextFloat() * 0.02F + 0.01F,
                    random.nextGaussian() * 0.005F);

            if (worked) {
                var pos = BlockPos.containing(message.posX, message.posY, message.posZ);
                var color = IAuraChunk.getAuraChunk(level, pos).getType().getColor();
                for (var i = random.nextInt(10) + 10; i >= 0; i--)
                    NaturesAuraAPI.instance().spawnParticleStream(
                        message.posX + (float) random.nextGaussian() * 5,
                        message.posY + random.nextFloat() * 5,
                        message.posZ + (float) random.nextGaussian() * 5,
                        message.posX + 0.5F, message.posY + 0.5F, message.posZ + 0.5F,
                        0.25F, color, 0.5F + random.nextFloat()
                    );
            }
        }),
        ANIMAL_CONTAINER((message, level, random) -> {
            for (var i = random.nextInt(2) + 1; i > 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + random.nextGaussian() * 0.15F,
                    message.posY - random.nextFloat() * 0.5F,
                    message.posZ + random.nextGaussian() * 0.15F,
                    0, 0, 0, 0x42e9f5, 1 + random.nextFloat() * 2, 40, 0, false, true
                );
        }),
        SNOW_CREATOR((message, level, random) -> {
            var pos = BlockPos.containing(message.posX, message.posY, message.posZ);
            var color = IAuraChunk.getAuraChunk(level, pos).getType().getColor();
            for (var i = random.nextInt(3) + 1; i > 0; i--)
                NaturesAuraAPI.instance().spawnParticleStream(
                    message.posX + (float) random.nextGaussian() * 5,
                    message.posY + random.nextFloat() * 5,
                    message.posZ + (float) random.nextGaussian() * 5,
                    message.posX + 0.5F, message.posY + 0.5F, message.posZ + 0.5F,
                    0.25F, color, 0.5F + random.nextFloat()
                );
        }),
        CHORUS_GENERATOR((message, level, random) -> {
            var chorusX = message.data.getFirst();
            var chorusY = message.data.get(1);
            var chorusZ = message.data.get(2);
            for (var i = random.nextInt(5) + 3; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    chorusX + random.nextFloat(), chorusY + random.nextFloat(), chorusZ + random.nextFloat(),
                    0F, 0F, 0F,
                    0xbb0be3, 1F + random.nextFloat(), 50, 0F, false, true);
            for (var i = random.nextInt(5) + 5; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 0.25F + random.nextFloat() * 0.5F,
                    message.posY + 1.01F,
                    message.posZ + 0.25F + random.nextFloat() * 0.5F,
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.04F + 0.02F,
                    random.nextGaussian() * 0.01F,
                    IAuraType.forLevel(level).getColor(), 1F + random.nextFloat() * 1.5F, 40, 0F, false, true);
        }),
        TIMER_RESET((message, level, random) -> {
            var color = message.data.getFirst();
            for (var i = random.nextInt(10) + 15; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 5 / 16F + random.nextFloat() * 6 / 16F,
                    message.posY + 2 / 16F + random.nextFloat() * 8 / 16F,
                    message.posZ + 5 / 16F + random.nextFloat() * 6 / 16F,
                    0, 0, 0, color, 2, 40 + random.nextInt(20), 0, false, true);
        }),
        STRUCTURE_FINDER((message, level, random) -> {
            var entity = (EntityStructureFinder) level.getEntity(message.data.getFirst());

            var d0 = message.posX + 0.5D;
            double d13 = message.posY;
            var d18 = message.posZ + 0.5D;
            for (var j2 = 0; j2 < 8; ++j2)
                level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, entity.getItem().getItem()), d0, d13, d18, random.nextGaussian() * 0.15D, random.nextDouble() * 0.2D, random.nextGaussian() * 0.15D);

            int color = entity.getEntityData().get(EntityStructureFinder.COLOR);
            for (var d24 = 0.0D; d24 < Math.PI * 2D; d24 += 0.15707963267948966D) {
                NaturesAuraAPI.instance().spawnMagicParticle(d0 + Math.cos(d24) * 5.0D, d13 - 0.4D, d18 + Math.sin(d24) * 5.0D, Math.cos(d24) * -2, 0.0D, Math.sin(d24) * -2, color, 2, 60, 0, false, true);
                NaturesAuraAPI.instance().spawnMagicParticle(d0 + Math.cos(d24) * 5.0D, d13 - 0.4D, d18 + Math.sin(d24) * 5.0D, Math.cos(d24) * -2.5, 0.0D, Math.sin(d24) * -2.5, color, 2, 60, 0, false, true);
            }
        }),
        SLIME_SPLIT_GEN_CREATE((message, level, random) -> {
            for (var i = random.nextInt(5) + 5; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + 0.25F + random.nextFloat() * 0.5F,
                    message.posY + 1.01F,
                    message.posZ + 0.25F + random.nextFloat() * 0.5F,
                    random.nextGaussian() * 0.01F,
                    random.nextFloat() * 0.04F + 0.02F,
                    random.nextGaussian() * 0.01F,
                    message.data.getFirst(), 1F + random.nextFloat() * 1.5F, 40, 0F, false, true);
        }),
        SLIME_SPLIT_GEN_START((message, level, random) -> {
            var x = message.data.getFirst();
            var y = message.data.get(1);
            var z = message.data.get(2);
            var color = message.data.get(3);
            for (var i = random.nextInt(10) + 5; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + (float) random.nextGaussian() * 0.5F,
                    message.posY + (float) random.nextGaussian() * 0.5F,
                    message.posZ + (float) random.nextGaussian() * 0.5F,
                    random.nextGaussian() * 0.02F,
                    random.nextFloat() * 0.04F + 0.02F,
                    random.nextGaussian() * 0.02F,
                    color, random.nextFloat() + 1, random.nextInt(20) + 20, 0, false, true);
            for (var i = random.nextInt(10) + 5; i >= 0; i--)
                NaturesAuraAPI.instance().spawnParticleStream(
                    message.posX + (float) random.nextGaussian() * 0.5F,
                    message.posY + (float) random.nextGaussian() * 0.5F,
                    message.posZ + (float) random.nextGaussian() * 0.5F,
                    x + 0.5F, y + 0.5F, z + 0.5F, 0.2F, color, random.nextFloat() + 1);
        }),
        PET_REVIVER((message, level, random) -> {
            for (var i = random.nextInt(50) + 150; i >= 0; i--)
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + (float) random.nextGaussian() * 0.4F,
                    message.posY + (float) random.nextGaussian() * 0.4F,
                    message.posZ + (float) random.nextGaussian() * 0.4F,
                    random.nextGaussian() * 0.002F,
                    random.nextFloat() * 0.001F + 0.002F,
                    random.nextGaussian() * 0.002F,
                    message.data.getFirst(), random.nextFloat() * 2 + 1, random.nextInt(50) + 50, 0, false, true);
        }),
        CANNOT_GENERATE((message, level, random) -> {
            for (var i = random.nextInt(100) + 50; i >= 0; i--) {
                var side = random.nextBoolean();
                var x = side ? random.nextFloat() : random.nextBoolean() ? 1.05F : -0.05F;
                var z = !side ? random.nextFloat() : random.nextBoolean() ? 1.05F : -0.05F;
                NaturesAuraAPI.instance().spawnMagicParticle(
                    message.posX + x, message.posY + 0.1F + random.nextFloat() * 0.98F, message.posZ + z,
                    random.nextGaussian() * 0.001F, random.nextGaussian() * 0.001F, random.nextGaussian() * 0.001F,
                    0xe00b0f, random.nextFloat() + 0.25F, 50, 0F, true, true);
            }
        });

        public final TriConsumer<PacketParticles, ClientLevel, RandomSource> action;

        Type(TriConsumer<PacketParticles, ClientLevel, RandomSource> action) {
            this.action = action;
        }
    }

}
