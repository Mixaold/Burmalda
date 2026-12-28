package com.mixaold.burmalda.state;

import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
//? if >=26.1 {
/*import net.minecraft.world.level.storage.SavedDataStorage;
*///? } else {
import net.minecraft.world.level.storage.DimensionDataStorage;
//? }
//? if >=1.21.5 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.saveddata.SavedDataType;
*///? } elif >=1.20.5 {
import net.minecraft.core.HolderLookup;
//? }

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BurmaldaState extends SavedData {

    private static final String STATE_KEY = "burmalda_state";

    public boolean modActive = false;
    public int cycleCount = 0;
    public int ticksInCycle = 0;

    public final Map<UUID, String> playerDebuffMap = new HashMap<>();
    public String currentGroupDebuffId = null;
    public int groupDebuffTicks = 0;
    public final Map<UUID, UUID[]> obshchagaLinks = new HashMap<>();

    public BurmaldaState() {
        //? if <=1.16.5 {
        /*super(STATE_KEY);
        *///? }
    }

    //? if >=1.21.5 {
    /*private static final Codec<BurmaldaState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.optionalFieldOf("cycleCount", 0).forGetter(s -> s.cycleCount)
    ).apply(inst, cc -> {
        BurmaldaState s = new BurmaldaState();
        s.cycleCount = cc;
        return s;
    }));

    //? if >=26.1 {
    private static final SavedDataType<BurmaldaState> TYPE =
            new SavedDataType<>(BurmaldaCompat.id("burmalda", STATE_KEY), BurmaldaState::new, CODEC, null);
    //? } else {
    private static final SavedDataType<BurmaldaState> TYPE =
            new SavedDataType<>(STATE_KEY, BurmaldaState::new, CODEC, null);
    //? }

    public static BurmaldaState getServerState(MinecraftServer server) {
        //? if >=26.1 {
        SavedDataStorage manager = server.getLevel(Level.OVERWORLD).getDataStorage();
        //? } else {
        DimensionDataStorage manager = server.getLevel(Level.OVERWORLD).getDataStorage();
        //? }
        return manager.computeIfAbsent(TYPE);
    }
    *///? } elif >=1.20.5 {
    public static BurmaldaState getServerState(MinecraftServer server) {
        DimensionDataStorage manager = server.getLevel(Level.OVERWORLD).getDataStorage();
        return manager.computeIfAbsent(createType(), STATE_KEY);
    }

    private static SavedData.Factory<BurmaldaState> createType() {
        return new SavedData.Factory<>(BurmaldaState::new, BurmaldaState::fromNbt, null);
    }

    public static BurmaldaState fromNbt(CompoundTag nbt, HolderLookup.Provider lookup) {
        BurmaldaState state = new BurmaldaState();
        state.cycleCount = BurmaldaCompat.nbtGetInt(nbt, "cycleCount");
        return state;
    }

    @Override
    public CompoundTag save(CompoundTag nbt, HolderLookup.Provider lookup) {
        nbt.putInt("cycleCount", cycleCount);
        return nbt;
    }
    //? } elif >=1.20.2 {
    /*public static BurmaldaState getServerState(MinecraftServer server) {
        DimensionDataStorage manager = server.getLevel(Level.OVERWORLD).getDataStorage();
        return manager.computeIfAbsent(new SavedData.Factory<>(BurmaldaState::new, BurmaldaState::fromNbt, null), STATE_KEY);
    }

    public static BurmaldaState fromNbt(CompoundTag nbt) {
        BurmaldaState state = new BurmaldaState();
        state.cycleCount = nbt.getInt("cycleCount");
        return state;
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        nbt.putInt("cycleCount", cycleCount);
        return nbt;
    }
    *///? } elif >=1.18.2 {
    /*public static BurmaldaState getServerState(MinecraftServer server) {
        DimensionDataStorage manager = server.getLevel(Level.OVERWORLD).getDataStorage();
        return manager.computeIfAbsent(BurmaldaState::fromNbt, BurmaldaState::new, STATE_KEY);
    }

    public static BurmaldaState fromNbt(CompoundTag nbt) {
        BurmaldaState state = new BurmaldaState();
        state.cycleCount = nbt.getInt("cycleCount");
        return state;
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        nbt.putInt("cycleCount", cycleCount);
        return nbt;
    }
    *///? } else {
    /*public static BurmaldaState getServerState(MinecraftServer server) {
        DimensionDataStorage manager = server.getLevel(Level.OVERWORLD).getDataStorage();
        return manager.computeIfAbsent(BurmaldaState::new, STATE_KEY);
    }

    @Override
    public void load(CompoundTag nbt) {
        this.cycleCount = nbt.getInt("cycleCount");
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        nbt.putInt("cycleCount", cycleCount);
        return nbt;
    }
    *///? }
}
