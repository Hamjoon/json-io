package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        assertNotNull("ReadOptions should not be null", options);

        // -----------------------------------------------------------------
        // Verify that all mutable collections inside ReadOptions are now
        // unmodifiable.  The implementation of build() wraps each collection
        // with an unmodifiable view, so any attempt to modify them must throw
        // UnsupportedOperationException.
        // -----------------------------------------------------------------

        // Map‑type fields that must be unmodifiable
        String[] mapFieldNames = {
                "aliasTypeNames",
                "coercedTypes",
                "customReaderClasses",
                "classFactoryMap",
                "converterOverrides",
                "customOptions"
        };

        for (String fieldName : mapFieldNames) {
            Field f = options.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object value = f.get(options);
            assertTrue(fieldName + " should be a Map", value instanceof Map);
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) value;
            expectUnsupported(() -> map.put(new Object(), new Object()));
        }

        // Set‑type fields that must be unmodifiable
        String[] setFieldNames = {
                "notCustomReadClasses",
                "nonRefClasses",
                "excludedFieldNames",
                "fieldsNotImported"
        };

        for (String fieldName : setFieldNames) {
            Field f = options.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object value = f.get(options);
            assertTrue(fieldName + " should be a Set", value instanceof Set);
            @SuppressWarnings("unchecked")
            Set<Object> set = (Set<Object>) value;
            expectUnsupported(() -> set.add(new Object()));
        }

        // List‑type fields that must be unmodifiable
        String[] listFieldNames = {
                "fieldFilters",
                "injectorFactories"
        };

        for (String fieldName : listFieldNames) {
            Field f = options.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object value = f.get(options);
            assertTrue(fieldName + " should be a List", value instanceof List);
            @SuppressWarnings("unchecked")
            List<Object> list = (List<Object>) value;
            expectUnsupported(() -> list.add(new Object()));
        }
    }

    /**
     * Helper that runs a runnable and expects an {@link UnsupportedOperationException}.
     */
    private void expectUnsupported(Runnable r) {
        try {
            r.run();
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ignored) {
            // expected – the collection is unmodifiable
        }
    }
}
