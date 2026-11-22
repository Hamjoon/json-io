package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentAccessorFactory_Test {

    /**
     * The private static map that stores permanent accessor factories.
     */
    private static Map<String, AccessorFactory> baseAccessorFactories;

    /**
     * Simple {@link AccessorFactory} implementation used in the tests.
     */
    private static final class DummyAccessorFactory implements AccessorFactory {

        private final String id;

        DummyAccessorFactory(String id) {
            this.id = id;
        }

        /**
         * The current {@code AccessorFactory} contract requires a {@code buildAccessor}
         * method.  For the purposes of these tests the implementation can simply
         * return {@code null} because the accessor is never actually used – the
         * factory is only stored in a static map and later retrieved for identity
         * checks.
         */
        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> classToFieldMap, String something) {
            // No real accessor needed for the tests.
            return null;
        }

        @Override
        public String toString() {
            return "DummyAccessorFactory@" + id;
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test class.
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        f.setAccessible(true);
        // The field is static, so pass null as the instance.
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) f.get(null);
        baseAccessorFactories = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseAccessorFactories.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid side‑effects.
        baseAccessorFactories.clear();
    }

    @Test
    void addPermanentAccessorFactoryAddsEntry(@Mock AccessorFactory mockFactory) {
        String name = "myFactory";
        AccessorFactory factory = new DummyAccessorFactory("v1");
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        assertTrue(baseAccessorFactories.containsKey(name), "BASE_ACCESSOR_FACTORIES should contain the supplied name");
        assertSame(factory, baseAccessorFactories.get(name), "The stored factory should be the same instance that was supplied");
    }

    @Test
    void addPermanentAccessorFactoryReplacesExisting(@Mock AccessorFactory firstFactory, @Mock AccessorFactory secondFactory) {
        String name = "replaceFactory";
        AccessorFactory first = new DummyAccessorFactory("first");
        AccessorFactory second = new DummyAccessorFactory("second");
        WriteOptionsBuilder.addPermanentAccessorFactory(name, first);
        assertSame(first, baseAccessorFactories.get(name), "Pre‑condition: first factory should be stored");
        WriteOptionsBuilder.addPermanentAccessorFactory(name, second);
        assertEquals(1, baseAccessorFactories.size(), "Map should still contain only one entry for the same name");
        assertSame(second, baseAccessorFactories.get(name), "Second factory should have replaced the first one");
    }

    @Test
    void addPermanentAccessorFactory_nullName_throwsNPE() {
        AccessorFactory factory = new DummyAccessorFactory("v");
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAccessorFactory(null, factory), "Passing a null name must result in NullPointerException");
    }

    @Test
    void addPermanentAccessorFactory_nullFactory_throwsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAccessorFactory("nullFactory", null), "Passing a null factory must result in NullPointerException");
    }

    @Test
    void addPermanentAccessorFactory_emptyName_storesEntry() {
        String name = "";
        AccessorFactory factory = new DummyAccessorFactory("empty");
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        assertTrue(baseAccessorFactories.containsKey(name), "Empty string should be accepted as a map key");
        assertSame(factory, baseAccessorFactories.get(name));
    }

    @Test
    void addPermanentAccessorFactory_whitespaceName_storesEntry() {
        String name = "  factory  ";
        AccessorFactory factory = new DummyAccessorFactory("whitespace");
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        assertTrue(baseAccessorFactories.containsKey(name), "Name with leading/trailing whitespace should be stored as‑is");
        assertSame(factory, baseAccessorFactories.get(name));
    }

    @Test
    void addPermanentAccessorFactory_specialCharsName_storesEntry() {
        String name = "!@#$%&*()_+";
        AccessorFactory factory = new DummyAccessorFactory("special");
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        assertTrue(baseAccessorFactories.containsKey(name), "Name containing special characters should be stored");
        assertSame(factory, baseAccessorFactories.get(name));
    }

    @Test
    void addPermanentAccessorFactory_unicodeName_storesEntry() {
        String name = "фабрика";
        AccessorFactory factory = new DummyAccessorFactory("unicode");
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        assertTrue(baseAccessorFactories.containsKey(name), "Unicode characters in the name should be supported");
        assertSame(factory, baseAccessorFactories.get(name));
    }

    @Test
    void addPermanentAccessorFactory_sameInstanceOverwrite_noChange() {
        String name = "sameInstance";
        AccessorFactory factory = new DummyAccessorFactory("instance1");
        // first insertion
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        assertEquals(1, baseAccessorFactories.size(), "Map should contain exactly one entry after first insertion");
        assertSame(factory, baseAccessorFactories.get(name));
        // second insertion with the same instance
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        assertEquals(1, baseAccessorFactories.size(), "Map size should remain 1 when the same instance is added again");
        assertSame(factory, baseAccessorFactories.get(name), "The stored instance must remain unchanged");
    }

    @Test
    void addPermanentAccessorFactory_multipleDistinctEntries() {
        AccessorFactory aFactory = new DummyAccessorFactory("A");
        AccessorFactory bFactory = new DummyAccessorFactory("B");
        WriteOptionsBuilder.addPermanentAccessorFactory("factoryA", aFactory);
        WriteOptionsBuilder.addPermanentAccessorFactory("factoryB", bFactory);
        assertEquals(2, baseAccessorFactories.size(), "Map should contain two distinct entries");
        assertSame(aFactory, baseAccessorFactories.get("factoryA"));
        assertSame(bFactory, baseAccessorFactories.get("factoryB"));
    }

    @Test
    void addPermanentAccessorFactory_longName_storesEntry() {
        // Build a 1000‑character string.
        String longName = "x".repeat(1000);
        AccessorFactory factory = new DummyAccessorFactory("long");
        WriteOptionsBuilder.addPermanentAccessorFactory(longName, factory);
        assertTrue(baseAccessorFactories.containsKey(longName), "A very long string should be accepted as a key");
        assertSame(factory, baseAccessorFactories.get(longName));
        assertEquals(1, baseAccessorFactories.size(), "Map size should reflect the single long‑key entry");
    }
}
