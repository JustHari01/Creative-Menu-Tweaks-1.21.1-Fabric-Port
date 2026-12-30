package com.goopswagger.creativemenutweaks.data;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.goopswagger.creativemenutweaks.CreativeMenuTweaks;
import com.goopswagger.creativemenutweaks.network.AddDataItemGroupS2CPayload;
import com.goopswagger.creativemenutweaks.network.ResetDataItemGroupsS2CPayload;
import com.goopswagger.creativemenutweaks.util.DummyItemGroup;
import com.goopswagger.creativemenutweaks.util.ItemGroupUtil;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.apache.commons.compress.utils.Lists;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

public class DataItemGroupManager {
    public static final String PATH = "itemgroup";
    public static final String PATH_SUFFIX = ".json";

    public static void init() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Identifier.of(CreativeMenuTweaks.MOD_ID, PATH);
            }

            @Override
            public void reload(ResourceManager manager) {
                var loaded = new java.util.LinkedHashMap<Identifier, DataItemGroup>();
                Predicate<Identifier> predicate = identifier -> identifier.toString().endsWith(PATH_SUFFIX);
                manager.findResources(PATH, predicate).forEach((identifier, resource) -> {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream())) ) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        DataResult<DataItemGroup> result = DataItemGroup.CODEC.parse(JsonOps.INSTANCE, json);
                        DataItemGroup groupOutput = result.getOrThrow();
                        Identifier path = trimPath(identifier);
                        loaded.put(path, groupOutput);
                    } catch (IOException | RuntimeException e) {
                        CreativeMenuTweaks.LOGGER.error("Error occurred while loading itemgroup json: {}", identifier.toString(), e);
                    }
                });

                serverGroups = java.util.Collections.unmodifiableMap(loaded);
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> serverGroups = Map.of());
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> DataItemGroupManager.sync(player));
    }

    private static volatile Map<Identifier, DataItemGroup> serverGroups = Map.of();
    public static Map<Identifier, DataItemGroup> serverSnapshot() { return serverGroups; }

    public static final HashMap<Identifier, DataItemGroup> dataGroups = new HashMap<>();
    public static final ArrayList<DummyItemGroup> itemGroups = new ArrayList<>();

    public static Map<Identifier, DataItemGroup> getDataGroups() {
        return dataGroups;
    }

    public static ArrayList<DummyItemGroup> getItemGroups() {
        return itemGroups;
    }

    public static boolean dirty = true;

    public static void clear() {
        dataGroups.clear();
        itemGroups.clear();

        dirty = true;
    }

    public static Identifier trimPath(Identifier identifier) {
        return Identifier.of(identifier.getNamespace(), identifier.getPath().substring(PATH.length() + 1, identifier.getPath().length() - PATH_SUFFIX.length()));
    }

    public static void sync(ServerPlayerEntity player) {
        if (!ServerPlayNetworking.canSend(player, ResetDataItemGroupsS2CPayload.ID) || !ServerPlayNetworking.canSend(player, AddDataItemGroupS2CPayload.ID)) return;
        ServerPlayNetworking.send(player, new ResetDataItemGroupsS2CPayload(true));
        serverSnapshot().forEach((identifier, dataItemGroup) -> ServerPlayNetworking.send(player, new AddDataItemGroupS2CPayload(identifier, dataItemGroup)));
    }
}
