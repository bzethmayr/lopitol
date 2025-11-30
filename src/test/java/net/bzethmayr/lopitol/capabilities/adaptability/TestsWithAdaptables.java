package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.SelfRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import org.junit.jupiter.api.extension.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static java.util.Objects.isNull;
import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.hasArgs;

public class TestsWithAdaptables implements TestsAdaptable, Extension,
        ParameterResolver, BeforeEachCallback, AfterEachCallback, AfterAllCallback {

    private AdapterRegistry<?> adapterRegistry;

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {

    }

    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        RegisteringTestTrunk.resetTrunksForNextTest();
    }

    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        setAdapterRegistry(null);
    }

    @Override
    public boolean supportsParameter(
            final ParameterContext parameterContext, final ExtensionContext extensionContext
    ) throws ParameterResolutionException {
       return TestsWithAdaptables.class == parameterContext.getParameter().getType();
    }

    @Override
    public Object resolveParameter(
            final ParameterContext parameterContext, final ExtensionContext extensionContext
    ) throws ParameterResolutionException {
        return this;
    }

    public void setAdapterRegistry(final AdapterRegistry<?> adapterRegistry) {
        this.adapterRegistry = adapterRegistry;
    }

    public AdapterRegistry<?> getAdapterRegistry() {
        if (isNull(adapterRegistry)) {
            throw new IllegalStateException("adapterRegistry has not been set");
        }
        return adapterRegistry;
    }

    public record DynamicTestRoot(AdapterRegistry<?> getAdapterRegistry)
            implements DynamicallyRegisteringAdaptable<DynamicTestRoot> {
    }


    public DynamicTestRoot dynamicRoot(final AdapterRegistry<?> adapterRegistry) {
        return new DynamicTestRoot(adapterRegistry);
    }

    public DynamicTestRoot dynamicRoot() {
        return dynamicRoot(getAdapterRegistry());
    }

    public record DynamicTestTrunk(AdapterRegistry<?> getAdapterRegistry, String getName)
            implements DynamicallyRegisteringAdaptable<DynamicTestTrunk> {
    }

    public DynamicTestTrunk dynamicTrunk(final AdapterRegistry<?> adapterRegistry, final String name) {
        return new DynamicTestTrunk(adapterRegistry, name);
    }

    public DynamicTestTrunk dynamicTrunk(final String name) {
        return dynamicTrunk(getAdapterRegistry(), name);
    }

    public record RegisteringTestRoot(AdapterRegistry<?> getAdapterRegistry) implements SelfRegisteringAdaptable<RegisteringTestRoot> {
        @Override
        public void registerAdaptations() {
            registerSelfAdaptation(String.class, x -> ROOT_SYMBOL);
        }
    }

    public RegisteringTestRoot registeringRoot(final AdapterRegistry<?> adapterRegistry) {
        return new RegisteringTestRoot(adapterRegistry);
    }

    public RegisteringTestRoot registeringRoot() {
        return registeringRoot(getAdapterRegistry());
    }

    public record RegisteringTestTrunk(AdapterRegistry<?> getAdapterRegistry, String getName)
            implements SelfRegisteringAdaptable<RegisteringTestTrunk> {
        private static final Map<String, RegisteringTestTrunk> NAMED_TRUNKS = new HashMap<>();
        private static void resetTrunksForNextTest() {
            NAMED_TRUNKS.clear();
        }

        @Override
        public void registerAdaptations() {
            getAdapterRegistry().registerAdaptation(RegisteringTestRoot.class, RegisteringTestTrunk.class, hasArgs((s, a) ->
                            NAMED_TRUNKS.computeIfAbsent((String) a[1], k -> new RegisteringTestTrunk((AdapterRegistry<?>) a[0], k)),
                    AdapterRegistry.class, String.class)); // assumes registry injection and string provision
            getAdapterRegistry().registerAdaptation(RegisteringTestRoot.class, new TypeToken.TypeReference<Set<String>>() {}, s -> NAMED_TRUNKS.keySet());
            registerSelfAdaptation(RegisteringTestRoot.class, hasArgs((x, a) ->
                            (RegisteringTestRoot) a[0],
                    RegisteringTestRoot.class)); // assumes injection from context
            registerSelfAdaptation(String.class, hasArgs(
                    (s, a) ->
                            ((RegisteringTestRoot) a[0]).adaptTo(String.class) + s.getName(),
                    RegisteringTestRoot.class // assumes injection from context
            ));
        }
    }

    public RegisteringTestTrunk registeringTrunk(final AdapterRegistry<?> adapterRegistry, final String name) {
        return new RegisteringTestTrunk(adapterRegistry, name);
    }

    public RegisteringTestTrunk registeringTrunk(final String name) {
        return registeringTrunk(getAdapterRegistry(), name);
    }

    /**
     * This is a test class for which no adaptations are possible.
     */
    public record Nowhere() implements Adaptable<Nowhere> {
    }
}
