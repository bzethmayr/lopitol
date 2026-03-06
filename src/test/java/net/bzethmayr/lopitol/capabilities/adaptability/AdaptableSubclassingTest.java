package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Adapts;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.AdaptsMethodRegistrar;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ConcurrentAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ResolvingAdapterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AdaptableSubclassingTest {

    public class Parent implements DynamicallyRegisteringAdaptable<Parent> {

        @Override
        public AdapterRegistry<?> getAdapterRegistry() {
            return registry;
        }

        @Adapts
        public String canonName() {
            return "top";
        }
    }

    public class GoodTwin extends Parent {

        @Adapts
        public String anotherName() {
            return "good";
        }
    }

    public class Charmed extends GoodTwin {
        private final long number;

        public Charmed(final long number) {
            this.number = number;
        }

        @Adapts
        public Long getNumber() {
            return number;
        }

        @Adapts
        public GoodTwin goodTwin() {
            return this;
        }

        @Adapts
        public Parent parent() {
            return this;
        }
    }

    public class EvilTwin extends Parent {

        @Adapts
        public Long secretNumber() {
            return 73L;
        }
    }

    public class Strange extends EvilTwin {

        @Adapts
        public EvilTwin evilTwin() {
            return this;
        }

        @Adapts
        public Parent parent() {
            return this;
        }

        @Adapts
        public String strangeness() {
            return "Strange";
        }
    }

    private final AdapterRegistry<?> registry = new ResolvingAdapterRegistry(new ConcurrentAdapterRegistry());

    @BeforeEach
    void wire() {
        Stream.of(Parent.class, GoodTwin.class, EvilTwin.class, Strange.class, Charmed.class)
                .forEach(c -> AdaptsMethodRegistrar.registerAdapterMethods(c, registry));
    }

    @Test
    void parent_adaptsOnlyToString() {
        final Parent underTest = new Parent();

        assertEquals("top", underTest.adaptTo(String.class));
        assertNull(underTest.adaptTo(Long.class));
        assertNull(underTest.adaptTo(Parent.class));
        assertNull(underTest.adaptTo(GoodTwin.class));
        assertNull(underTest.adaptTo(EvilTwin.class));
        assertNull(underTest.adaptTo(Charmed.class));
        assertNull(underTest.adaptTo(Strange.class));
    }

    @Test
    void evilTwin_adaptsToSameStringAndSecretNumber() {
        final EvilTwin underTest = new EvilTwin();

        assertEquals("top", underTest.adaptTo(String.class));
        assertEquals(73, underTest.adaptTo(Long.class));
        assertNull(underTest.adaptTo(Parent.class));
        assertNull(underTest.adaptTo(GoodTwin.class));
        assertNull(underTest.adaptTo(EvilTwin.class));
        assertNull(underTest.adaptTo(Charmed.class));
        assertNull(underTest.adaptTo(Strange.class));
    }

    @Test
    void goodTwin_adaptsToAnotherString() {
        final GoodTwin underTest = new GoodTwin();

        assertEquals("good", underTest.adaptTo(String.class));
        assertNull(underTest.adaptTo(Long.class));
        assertNull(underTest.adaptTo(Parent.class));
        assertNull(underTest.adaptTo(GoodTwin.class));
        assertNull(underTest.adaptTo(EvilTwin.class));
        assertNull(underTest.adaptTo(Charmed.class));
        assertNull(underTest.adaptTo(Strange.class));
    }

    @Test
    void charmed_adaptsToGoodTwinString() {
        final long expected = System.nanoTime();

        final Charmed underTest = new Charmed(expected);

        assertEquals("good", underTest.adaptTo(String.class));
        assertEquals(expected, underTest.adaptTo(Long.class));
        assertEquals(underTest, underTest.adaptTo(Parent.class));
        assertEquals(underTest, underTest.adaptTo(GoodTwin.class));
        assertNull(underTest.adaptTo(EvilTwin.class));
        assertNull(underTest.adaptTo(Charmed.class));
        assertNull(underTest.adaptTo(Strange.class));
    }

    @Test
    void strange_adaptsToStrangeString() {
        final Strange underTest = new Strange();

        assertEquals("Strange", underTest.adaptTo(String.class));
        assertEquals(73, underTest.adaptTo(Long.class));
        assertEquals(underTest, underTest.adaptTo(Parent.class));
        assertNull(underTest.adaptTo(GoodTwin.class));
        assertEquals(underTest, underTest.adaptTo(EvilTwin.class));
        assertNull(underTest.adaptTo(Charmed.class));
        assertNull(underTest.adaptTo(Strange.class));
    }
}
