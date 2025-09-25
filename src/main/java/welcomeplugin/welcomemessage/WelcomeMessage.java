package welcomeplugin.welcomemessage;

import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.HashMap;
import java.util.UUID;

public class WelcomeMessage implements ModInitializer {
	public static final String MOD_ID = "welcome-message";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

        GsonBuilder builder = new GsonBuilder();
        Gson gson = builder.create();
        if (!new File(FabricLoader.getInstance().getConfigDir().resolve("WelcomeMessageConfig.json").toUri()).exists()) {
            try {
                FileWriter writer = new FileWriter(FabricLoader.getInstance().getConfigDir().resolve("WelcomeMessageConfig.json").toFile());
                ConfigFile file = new ConfigFile();
                file.joinMessage = "";
                writer.write(gson.toJson(file));
                writer.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {

            ServerPlayerEntity player = handler.getPlayer();

            try {
                BufferedReader bufferedReader = new BufferedReader(
                        new FileReader(FabricLoader.getInstance().getConfigDir().resolve("WelcomeMessageConfig.json").toFile()));
                ConfigFile configFile = gson.fromJson(bufferedReader, ConfigFile.class);
                LOGGER.info(configFile.joinMessage);
                player.sendMessage(Text.of(configFile.joinMessage));
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            }


        });

	}


}

class ConfigFile {
    public ConfigFile()
    {

    }

    public String joinMessage = "";
}

//class StateSaverAndLoader extends PersistentState {
//
//    public Boolean hasJoinedBefore = true;
//
//    public HashMap<UUID, PlayerData> players = new HashMap<>();
//
//    private StateSaverAndLoader() {
//    }
//
//    private StateSaverAndLoader(boolean hasJoinedBefore) {
//        this.hasJoinedBefore = hasJoinedBefore;
//    }
//
//    @Override
//    public NbtCompound writeNbt(NbtCompound nbt) {
//        nbt.putBoolean("hasJoinedBefore", hasJoinedBefore);
//
//        NbtCompound playersNbt = new NbtCompound();
//        players.forEach((uuid, playerData) -> {
//            NbtCompound playerNbt = new NbtCompound();
//
//            playerNbt.putBoolean("hasJoinedBefore", playerData.hasJoinedBefore);
//
//            playersNbt.put(uuid.toString(), playerNbt);
//        });
//        nbt.put("players", playersNbt);
//
//        return nbt;
//    }
//
//    public static StateSaverAndLoader createFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
//        StateSaverAndLoader state = new StateSaverAndLoader();
//        state.hasJoinedBefore = tag.getBoolean("hasJoinedBefore", false);
//
//        NbtCompound playersNbt = tag.getCompoundOrEmpty("players");
//        playersNbt.getKeys().forEach(key -> {
//            PlayerData playerData = new PlayerData();
//
//            playerData.hasJoinedBefore = playersNbt.getCompound(key).get().getBoolean("hasJoinedBefore", false);
//
//            UUID uuid = UUID.fromString(key);
//            state.players.put(uuid, playerData);
//        });
//
//        return state;
//    }
//
//    public static StateSaverAndLoader createNew() {
//        StateSaverAndLoader state = new StateSaverAndLoader();
//        state.hasJoinedBefore = true;
//        state.players = new HashMap<>();
//        return state;
//    }
//
//    private boolean getHasJoinedBefore() {
//        return hasJoinedBefore;
//    }
//
//    private static final Codec<StateSaverAndLoader> CODEC = Codec.BOOL.fieldOf("hasJoinedBefore").codec().xmap(
//            StateSaverAndLoader::new, // create a new 'StateSaverAndLoader' from the stored number
//            StateSaverAndLoader::getHasJoinedBefore // return the number from the 'StateSaverAndLoader' to be saved
//    );
//
//    private static Type<StateSaverAndLoader> type = new Type<>(
//            StateSaverAndLoader::createNew, // If there's no 'StateSaverAndLoader' yet create one and refresh variables
//            StateSaverAndLoader::createFromNbt, // If there is a 'StateSaverAndLoader' NBT, parse it with 'createFromNbt'
//            null // Supposed to be an 'DataFixTypes' enum, but we can just pass null
//    );
//
//    public static StateSaverAndLoader getServerState(MinecraftServer server) {
//        // (Note: arbitrary choice to use 'World.OVERWORLD' instead of 'World.END' or 'World.NETHER'.  Any work)
//        ServerWorld serverWorld = server.getWorld(World.OVERWORLD);
//        assert serverWorld != null;
//
//        // The first time the following 'getOrCreate' function is called, it creates a brand new 'StateSaverAndLoader' and
//        // stores it inside the 'PersistentStateManager'. The subsequent calls to 'getOrCreate' pass in the saved
//        // 'StateSaverAndLoader' NBT on disk to the codec in our type, using the codec to decode the nbt into our state
//        StateSaverAndLoader state = serverWorld.getPersistentStateManager().getOrCreate(type);
//
//        // If state is not marked dirty, nothing will be saved when Minecraft closes.
//        // Technically it's 'cleaner' if you only mark state as dirty when there was actually a change, but the vast majority
//        // of mod writers are just going to be confused when their data isn't being saved, and so it's best just to 'markDirty' for them.
//        // Besides, it's literally just setting a bool to true, and the only time there's a 'cost' is when the file is written to disk when
//        // there were no actual change to any of the mods state (INCREDIBLY RARE).
//        state.markDirty();
//
//        return state;
//    }
//
//    public static PlayerData getPlayerState(LivingEntity player) {
//        StateSaverAndLoader serverState = getServerState(player.getWorld().getServer());
//
//        // Either get the player by the uuid, or we don't have data for him yet, make a new player state
//
//        return serverState.players.computeIfAbsent(player.getUuid(), uuid -> new PlayerData());
//    }
//
//
//}
//
//class PlayerData {
//    public boolean hasJoinedBefore = false;
//
//}

