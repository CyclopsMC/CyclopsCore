package org.cyclops.cyclopscore.config;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.cyclops.cyclopscore.config.configurabletypeaction.ConfigurableTypeActionCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ExtendedConfigCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ExtendedConfigRegistry;
import org.cyclops.cyclopscore.init.IModBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.annotation.Nullable;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author rubensworks
 */
public class TestConfigHandlerCommon {

    private List<String> modInitCalls;
    private ConfigHandlerCommon handler;
    private IModBase mod;
    private ConfigurableTypeCommon type;

    @BeforeEach
    public void beforeEach() {
        modInitCalls = new ArrayList<>();
        mod = (IModBase) Proxy.newProxyInstance(IModBase.class.getClassLoader(), new Class<?>[]{IModBase.class},
                (proxy, method, args) -> method.getName().equals("getConfigHandler") ? handler : null);
        handler = new ConfigHandlerCommon(mod) {
            @Override
            public <V> void registerToRegistry(Registry<? super V> registry, ExtendedConfigRegistry<?, V, ?> config, @Nullable Callable<?> callback) {

            }

            @Override
            public <V> void registerToRegistry(Registry<? super V> registry, Identifier id, Supplier<? extends V> value) {

            }
        };
        type = new ConfigurableTypeCommon(false, DummyConfig.class, new RecordingAction(), "test");
    }

    @Test
    public void testModInitForConfigAddedBefore() {
        handler.addConfigurable(new DummyConfig("a"));
        assertEquals(List.of(), modInitCalls);
        handler.loadModInit();
        assertEquals(List.of("a"), modInitCalls);
    }

    @Test
    public void testModInitForConfigAddedAfter() {
        handler.addConfigurable(new DummyConfig("a"));
        handler.loadModInit();
        handler.addConfigurable(new DummyConfig("b"));
        assertEquals(List.of("a", "b"), modInitCalls);
    }

    @Test
    public void testModInitNotRepeatedForDuplicateConfig() {
        DummyConfig config = new DummyConfig("a");
        handler.addConfigurable(config);
        handler.loadModInit();
        handler.addConfigurable(config);
        assertEquals(List.of("a"), modInitCalls);
    }

    public class DummyConfig extends ExtendedConfigCommon<DummyConfig, Object, IModBase> {
        public DummyConfig(String namedId) {
            super(mod, namedId, c -> new Object());
        }

        @Override
        public ConfigurableTypeCommon getConfigurableType() {
            return type;
        }

        @Override
        public String getTranslationKey() {
            return getNamedId();
        }
    }

    public class RecordingAction extends ConfigurableTypeActionCommon<DummyConfig, Object, IModBase> {
        @Override
        public void onRegisterModInit(DummyConfig eConfig) {
            modInitCalls.add(eConfig.getNamedId());
        }
    }

}
