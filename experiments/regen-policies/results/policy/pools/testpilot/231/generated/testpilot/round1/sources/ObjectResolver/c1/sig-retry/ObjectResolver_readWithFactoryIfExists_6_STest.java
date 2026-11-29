package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for the protected {@code readWithFactoryIfExists(Object, Type)} method of {@link ObjectResolver}.
 * The test creates a synthetic JSON‑like map that contains the "$factory" metadata used by json‑io
 * to invoke a static factory method. It also verifies the fallback behaviour when no factory
 * information is present.
 */
public class ObjectResolver_readWithFactoryIfExists_6_STest {

    /** Simple POJO with a static factory method used by the test. */
    public static class Dummy {
        private final String value;

        private Dummy(String value) {
            this.value = value;
        }

        /** Factory method that json‑io can discover via "$factory". */
        public static Dummy create(String v) {
            return new Dummy(v);
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // -------------------------------------------------
        // Arrange – create the ObjectResolver with minimal viable collaborators
        // -------------------------------------------------
        // The ObjectResolver constructor expects a ReadOptions, a ReferenceTracker and a Converter.
        // For the purpose of this unit test the default implementations are sufficient.
        ReadOptions readOptions = new ReadOptions();               // default options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // tracks object references
        Converter converter = new Converter();                     // handles type conversion

        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // -------------------------------------------------
        // 1) Scenario: a map that describes a factory call
        // -------------------------------------------------
        Map<String, Object> factoryMap = new HashMap<>();
        factoryMap.put("$type", Dummy.class.getName());   // tells the resolver which class to load
        factoryMap.put("$factory", "create");             // static factory method name
        factoryMap.put("$args", Collections.singletonList("hello")); // arguments for the factory

        // Act
        Object created = resolver.readWithFactoryIfExists(factoryMap, Dummy.class);

        // Assert – the returned object must be a Dummy created via the factory
        assertTrue("Result should be an instance of Dummy", created instanceof Dummy);
        Dummy dummy = (Dummy) created;
        assertEquals("Factory argument should be propagated to the created object",
                     "hello", dummy.getValue());

        // -------------------------------------------------
        // 2) Scenario: a regular object without factory metadata
        // -------------------------------------------------
        Map<String, Object> plainMap = new HashMap<>();
        plainMap.put("key", "value");

        Object untouched = resolver.readWithFactoryIfExists(plainMap, Map.class);

        // Assert – the resolver must return the original object unchanged
        assertSame("When no factory metadata is present the original object must be returned",
                   plainMap, untouched);
    }
}
