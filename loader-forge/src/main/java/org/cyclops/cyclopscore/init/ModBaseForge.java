package org.cyclops.cyclopscore.init;

import com.google.common.collect.Lists;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.NewRegistryEvent;
import net.minecraftforge.registries.RegisterEvent;
import org.apache.logging.log4j.Level;
import org.cyclops.cyclopscore.config.ConfigHandlerCommon;
import org.cyclops.cyclopscore.config.ConfigHandlerForge;
import org.cyclops.cyclopscore.config.ConfigurableTypesForge;
import org.cyclops.cyclopscore.event.RegisterGameTestsForgeEvent;
import org.cyclops.cyclopscore.gametest.GameTestLoaderHelpers;
import org.cyclops.cyclopscore.helper.IModHelpersForge;
import org.cyclops.cyclopscore.helper.ModBaseCommon;
import org.cyclops.cyclopscore.helper.ModHelpersForge;
import org.cyclops.cyclopscore.network.PacketHandlerForge;
import org.cyclops.cyclopscore.proxy.ICommonProxyCommon;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Base class for mods which adds a few convenience methods.
 * @author rubensworks
 */
public abstract class ModBaseForge<T extends ModBaseForge<T>> extends ModBaseCommon<T> {

    static {
        ConfigurableTypesForge.load();
    }

    private final ICommonProxyCommon proxy;
    private final ConfigHandlerCommon configHandler;
    private final FMLJavaModLoadingContext modLoadingContext;
    private final BusGroup modBusGroup;
    private final PacketHandlerForge packetHandler;

    private boolean loaded = false;

    public ModBaseForge(String modId, Consumer<T> instanceSetter, FMLJavaModLoadingContext context) {
        super(modId, instanceSetter);
        this.modLoadingContext = context;
        this.modBusGroup = context.getModBusGroup();
        this.proxy = getModHelpers().getMinecraftHelpers().isClientSide() ? this.constructClientProxy() : this.constructCommonProxy();
        this.configHandler = constructConfigHandler();
        this.packetHandler = constructPacketHandler();

        // Register listeners
        FMLCommonSetupEvent.getBus(getModBusGroup()).addListener(this::setup);
        NewRegistryEvent.BUS.addListener(Priority.LOWEST, this::afterRegistriesCreated);
        RegisterEvent.getBus(getModBusGroup()).addListener(Priority.HIGHEST, this::beforeRegistriedFilled);
        FMLLoadCompleteEvent.getBus(getModBusGroup()).addListener(this::loadComplete);
        if (getModHelpers().getMinecraftHelpers().isClientSide()) {
            FMLClientSetupEvent.getBus(getModBusGroup()).addListener(this::setupClient);
            RegisterEvent.getBus(getModBusGroup()).addListener(this::onRegisterBlockEntityRenderers);
        }
        RegisterCommandsEvent.BUS.addListener(this::onRegisterCommands);
        ServerStartingEvent.BUS.addListener(this::onServerStarting);
        RegisterGameTestsForgeEvent.BUS.addListener(this::registerGameTests);

        // Initialize config handler
        this.onConfigsRegister(getConfigHandler());
        getConfigHandler().initialize(Lists.newArrayList());
        getConfigHandler().loadModInit();

        loadModCompats(getModCompatLoader());
    }

    protected void registerGameTests(RegisterGameTestsForgeEvent event) {
        if (!GameTestLoaderHelpers.areGameTestsEnabled(getModId())) {
            return;
        }
        GameTestLoaderHelpers.registerCommonTests(getModId(), getGameTestClasses(), event.registerTest(), event.environmentsRegistry());
    }

    private void loadComplete(FMLLoadCompleteEvent event) {
        this.loaded = true;
    }

    /**
     * @return If this mod has been fully loaded. (The {@link FMLLoadCompleteEvent} has been called)
     */
    public boolean isLoaded() {
        return loaded;
    }

    protected ConfigHandlerCommon constructConfigHandler() {
        return new ConfigHandlerForge(this);
    }

    @Override
    public IModHelpersForge getModHelpers() {
        return ModHelpersForge.INSTANCE;
    }

    @Override
    public ICommonProxyCommon getProxy() {
        return proxy;
    }

    @Override
    public ConfigHandlerForge getConfigHandler() {
        return (ConfigHandlerForge) this.configHandler;
    }

    public FMLJavaModLoadingContext getModLoadingContext() {
        return modLoadingContext;
    }

    public BusGroup getModBusGroup() {
        return modBusGroup;
    }

    protected PacketHandlerForge constructPacketHandler() {
        return new PacketHandlerForge(this);
    }

    @Override
    public PacketHandlerForge getPacketHandler() {
        return this.packetHandler;
    }

    /**
     * Called on the Forge setup lifecycle event.
     * @param event The setup event.
     */
    protected void setup(FMLCommonSetupEvent event) {
        log(Level.TRACE, "setup()");

        // Iterate over all configs again
        getConfigHandler().loadSetup();

        // Register proxy things
        ICommonProxyCommon proxy = getProxy();
        if(proxy != null) {
            proxy.registerEventHooks();
            proxy.registerTickHandlers();
            proxy.registerPackets(getPacketHandler());
            getPacketHandler().init();
        }
    }

    /**
     * Called on the Forge client setup lifecycle event.
     * @param event The setup event.
     */
    protected void setupClient(FMLClientSetupEvent event) {
    }

    protected void onRegisterBlockEntityRenderers(RegisterEvent event) {
        if (event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER)) {
            ICommonProxyCommon proxy = getProxy();
            if (proxy != null) {
                proxy.registerRenderers();
            }
        }
    }

    /**
     * Load things after Forge registries have been created.
     * @param event The Forge registry creation event.
     */
    private void afterRegistriesCreated(NewRegistryEvent event) {
        getConfigHandler().loadRegistriesCreated();
    }

    /**
     * Load things before Forge registries are being filled.
     * @param event The Forge registry filling event.
     */
    private void beforeRegistriedFilled(RegisterEvent event) {
        if (event.getRegistryKey().equals(ForgeRegistries.SOUND_EVENTS.getRegistryKey())) {
            // We only need to call this once, and the SOUND_EVENTS event is emitted first.
            getConfigHandler().loadRegistriesFilled();
        }
    }

    protected void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(constructBaseCommand(event.getCommandSelection(), event.getBuildContext()));
    }

    protected void onServerStarting(ServerStartingEvent event) {

    }

    /**
     * Get the mod by id.
     * @param modId The mod id.
     * @return The mod instance or null.
     */
    @Nullable
    public static ModBaseForge get(String modId) {
        return (ModBaseForge) ModBaseCommon.getCommon(modId);
    }

    public static Map<String, ModBaseForge<?>> getMods() {
        return (Map) ModBaseCommon.getCommonMods();
    }

}
