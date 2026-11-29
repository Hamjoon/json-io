package com.cedarsoftware.io;

import com.cedarsoftware.util.Convert;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_SDTest {

    @Test
    public void testAddConverterOverride() {
        // Arrange – create a builder and a mock Convert implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        Convert<Object> mockConvert = (Convert<Object>) Mockito.mock(Convert.class);

        // Act – add a converter override and capture the returned builder
        ReadOptionsBuilder returned = builder.addConverterOverride(String.class, Integer.class, mockConvert);

        // Assert – the method must return the same builder (for chaining)
        assertSame("addConverterOverride should return the same builder for chaining", builder, returned);

        // Use reflection to inspect the internal map that stores the overrides
        try {
            Field overridesField = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
            overridesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Object> overrides = (Map<Object, Object>) overridesField.get(builder);

            assertNotNull("converterOverrides map should not be null", overrides);
            assertEquals("Map should contain exactly one entry after adding a converter", 1, overrides.size());

            // Retrieve the sole entry
            Object key = overrides.keySet().iterator().next();
            Object value = overrides.get(key);

            // Verify that the stored value is the mock we supplied
            assertSame("Stored converter should be the same instance that was added", mockConvert, value);

            // The key is expected to hold the source and target classes.
            // Different versions of json‑io use different key types; we try a few reflective approaches.
            // 1. If the key has 'source' and 'target' fields, check them.
            try {
                Field sourceField = key.getClass().getDeclaredField("source");
                Field targetField = key.getClass().getDeclaredField("target");
                sourceField.setAccessible(true);
                targetField.setAccessible(true);
                assertEquals("Key should contain the source class", String.class, sourceField.get(key));
                assertEquals("Key should contain the target class", Integer.class, targetField.get(key));
                return; // success – no further checks needed
            } catch (NoSuchFieldException ignored) {
                // fall through to alternative checks
            }

            // 2. If the key is an array or a List, inspect its elements.
            if (key instanceof Object[]) {
                Object[] arr = (Object[]) key;
                assertEquals("Array key should have two elements", 2, arr.length);
                assertEquals("First element should be source class", String.class, arr[0]);
                assertEquals("Second element should be target class", Integer.class, arr[1]);
                return;
            }
            if (key instanceof java.util.List) {
                java.util.List<?> list = (java.util.List<?>) key;
                assertEquals("List key should have two elements", 2, list.size());
                assertEquals("First element should be source class", String.class, list.get(0));
                assertEquals("Second element should be target class", Integer.class, list.get(1));
                return;
            }

            // 3. As a last resort, just ensure the key is not null (the map entry exists).
            assertNotNull("Converter override key should not be null", key);
        } catch (Exception e) {
            fail("Reflection on ReadOptionsBuilder failed: " + e);
        }
    }
}
