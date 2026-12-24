package org.cyclops.cyclopscore;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;
import org.cyclops.cyclopscore.advancement.criterion.*;
import org.cyclops.cyclopscore.client.particle.ParticleBlurConfig;
import org.cyclops.cyclopscore.client.particle.ParticleDropColoredConfig;
import org.cyclops.cyclopscore.command.CommandDebug;
import org.cyclops.cyclopscore.command.CommandIgnite;
import org.cyclops.cyclopscore.command.CommandReloadResources;
import org.cyclops.cyclopscore.command.argument.ArgumentTypeConfigPropertyConfig;
import org.cyclops.cyclopscore.command.argument.ArgumentTypeDebugPacketConfig;
import org.cyclops.cyclopscore.command.argument.ArgumentTypeEnumConfig;
import org.cyclops.cyclopscore.component.DataComponentCapacityConfig;
import org.cyclops.cyclopscore.component.DataComponentEnergyStorageConfig;
import org.cyclops.cyclopscore.config.ConfigHandlerCommon;
import org.cyclops.cyclopscore.config.DeferredHolderCommon;
import org.cyclops.cyclopscore.gametest.DeferredHolderCommonTest;
import org.cyclops.cyclopscore.gametest.GameTestHelpersTest;
import org.cyclops.cyclopscore.gametest.MinecraftHelpersTest;
import org.cyclops.cyclopscore.gametest.GameTestsCraftingHelpers;
import org.cyclops.cyclopscore.gametest.GameTestsItemStackHelpers;
import org.cyclops.cyclopscore.gametest.MethodGameTestInstanceConfig;
import org.cyclops.cyclopscore.gametest.StartupTestForge;
import org.cyclops.cyclopscore.helper.CyclopsCoreInstance;
import org.cyclops.cyclopscore.init.ModBaseForge;
import org.cyclops.cyclopscore.inventory.IRegistryInventoryLocation;
import org.cyclops.cyclopscore.inventory.RegistryInventoryLocation;
import org.cyclops.cyclopscore.proxy.ClientProxyForge;
import org.cyclops.cyclopscore.proxy.CommonProxyForge;
import org.cyclops.cyclopscore.proxy.IClientProxyCommon;
import org.cyclops.cyclopscore.proxy.ICommonProxyCommon;
import org.cyclops.cyclopscore.tracking.ImportantUsers;

import java.util.Optional;

/**
 * The main mod class of CyclopsCore.
 * @author rubensworks
 *
 */
@Mod(Reference.MOD_ID)
public class CyclopsCoreForge extends ModBaseForge<CyclopsCoreForge> {

    /**
     * The unique instance of this mod.
     */
    public static CyclopsCoreForge _instance;

    public CyclopsCoreForge(FMLJavaModLoadingContext context) {
        super(Reference.MOD_ID, (instance) -> {
            _instance = instance;
            CyclopsCoreInstance.MOD = instance;
        }, context);

        getRegistryManager().addRegistry(IRegistryInventoryLocation.class, RegistryInventoryLocation.getInstance());

        // Make DeferredHolderCommon compatible with IForgeRegistry's.
        DeferredHolderCommon.BIND_OVERRIDE = (key) -> {
            ForgeRegistry<Object> registry = RegistryManager.ACTIVE.getRegistry(key.registry());
            if (registry != null) {
                // Prefer the registry's delegate, as only Holder.Reference can be serialized.
                Optional<Holder.Reference<Object>> delegate = registry.getDelegate(key.identifier());
                if (delegate.isPresent()) {
                    return delegate.get();
                }
                Object value = registry.getValue(key.identifier());
                if (value != null) {
                    return Holder.direct(value);
                }
            }
            return null;
        };
    }

    @Override
    protected void setup(FMLCommonSetupEvent event) {
        super.setup(event);

        new GuiContainerOpenTriggerEventHooksForge();
        new ItemCraftedTriggerTriggerEventHooksForge();
        new ModItemObtainedTriggerEventHooksForge();
    }

    @Override
    protected void onServerStarting(ServerStartingEvent event) {
        super.onServerStarting(event);

        // Handle metadata
        ImportantUsers.checkAll();
    }

    @Override
    protected IClientProxyCommon constructClientProxy() {
        return new ClientProxyForge();
    }

    @Override
    protected ICommonProxyCommon constructCommonProxy() {
        return new CommonProxyForge();
    }

    @Override
    protected LiteralArgumentBuilder<CommandSourceStack> constructBaseCommand(Commands.CommandSelection selection, CommandBuildContext context) {
        LiteralArgumentBuilder<CommandSourceStack> root = super.constructBaseCommand(selection, context);

        root.then(CommandIgnite.make());
        root.then(CommandDebug.make());
        root.then(CommandReloadResources.make());

        return root;
    }

    @Override
    protected void onConfigsRegister(ConfigHandlerCommon configHandler) {
        super.onConfigsRegister(configHandler);

        configHandler.addConfigurable(new GeneralConfig(this));

        // Particles
        configHandler.addConfigurable(new ParticleBlurConfig<>(this));
        configHandler.addConfigurable(new ParticleDropColoredConfig<>(this));

        // Argument types
        configHandler.addConfigurable(new ArgumentTypeConfigPropertyConfig<>(this));
        configHandler.addConfigurable(new ArgumentTypeDebugPacketConfig<>(this));
        configHandler.addConfigurable(new ArgumentTypeEnumConfig<>(this));

        // Triggers
        configHandler.addConfigurable(new GuiContainerOpenTriggerConfig<>(this));
        configHandler.addConfigurable(new ItemCraftedTriggerConfig<>(this));
        configHandler.addConfigurable(new ModItemObtainedTriggerConfig<>(this));

        // Data components
        configHandler.addConfigurable(new DataComponentCapacityConfig(this));
        configHandler.addConfigurable(new DataComponentEnergyStorageConfig(this));

        // Game test instance types
        configHandler.addConfigurable(new MethodGameTestInstanceConfig(this));
    }

    @Override
    public Class<?>[] getGameTestClasses() {
        return new Class[]{ StartupTestForge.class, DeferredHolderCommonTest.class, GameTestHelpersTest.class, MinecraftHelpersTest.class, GameTestsItemStackHelpers.class, GameTestsCraftingHelpers.class };
    }
}
