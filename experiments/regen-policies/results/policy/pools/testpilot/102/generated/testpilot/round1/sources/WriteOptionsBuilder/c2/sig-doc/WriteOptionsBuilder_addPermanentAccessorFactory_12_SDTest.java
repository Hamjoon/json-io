package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasEntry;

/**
 * Tests that a permanent {@link AccessorFactory} added via
 * {@link WriteOptionsBuilder#addPermanentAccessorFactory(String, AccessorFactory)}
 * is present in subsequently built {@link WriteOptions} instances.
 */
public class WriteOptionsBuilder_addPermanentAccessorFactory_12_SDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange: create a mock AccessorFactory and register it permanently
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "testFactory";

        // Act: add the factory and build a new WriteOptions instance
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);
        // The builder API provides a static entry point to obtain a fresh WriteOptions instance
        WriteOptions options = WriteOptionsBuilder.builder().build();

        // Assert: the resulting WriteOptions must contain the factory under the given name
        Map<String, AccessorFactory> accessorMap = extractAccessorMap(options);
        assertThat(accessorMap, hasEntry(factoryName, mockFactory));
    }

    /**
     * Helper that extracts the accessor‑factory map from a {@link WriteOptions} instance.
     * Tries a public getter first; if none exists, falls back to direct field access.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> extractAccessorMap(WriteOptions options) throws Exception {
        // Prefer a public accessor if the library provides one
        try {
            Method getter = options.getClass().getMethod("getAccessorFactories");
            return (Map<String, AccessorFactory>) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // Fall back to the private field name used by json‑io
            Field field = options.getClass().getDeclaredField("accessorFactories");
            field.setAccessible(true);
            return (Map<String, AccessorFactory>) field.get(options);
        }
    }
}
