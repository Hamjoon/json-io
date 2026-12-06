package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReadOptionsBuilder#addCustomOption(String, Object)}.
 */
public class ReadOptionsBuilder_addCustomOption_45_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // -----------------------------------------------------------------
        // 1. Adding a custom option stores the value.
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomOption("myKey", "myValue");
        ReadOptions opts = builder.build();

        Map<String, Object> customMap = getCustomOptionsMap(opts);
        assertNotNull("customOptions map should not be null", customMap);
        assertEquals("myValue", customMap.get("myKey"));

        // -----------------------------------------------------------------
        // 2. Adding a null value removes the option.
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", null);
        ReadOptions optsAfterRemoval = builder.build();
        Map<String, Object> customMapAfterRemoval = getCustomOptionsMap(optsAfterRemoval);
        assertFalse("customOptions map should not contain the key after removal",
                customMapAfterRemoval.containsKey("myKey"));

        // -----------------------------------------------------------------
        // 3. Null key causes JsonIoException.
        // -----------------------------------------------------------------
        try {
            new ReadOptionsBuilder().addCustomOption(null, "any");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            // The exact message may vary between library versions; we only verify that it
            // mentions the null‑key problem.
            assertTrue(e.getMessage().contains("Custom option key"));
        }
    }

    /**
     * Retrieves the custom options map from a {@link ReadOptions} instance.
     * <p>
     * The library does not expose the map directly, so we first try a public
     * {@code getCustomOptions()} method (present in newer versions). If that
     * method is absent we fall back to reflection on the private field.
     * </p>
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getCustomOptionsMap(ReadOptions options) throws Exception {
        // Try the public accessor first (newer json‑io versions)
        try {
            Method accessor = ReadOptions.class.getMethod("getCustomOptions");
            Object result = accessor.invoke(options);
            return (Map<String, Object>) result;
        } catch (NoSuchMethodException ignored) {
            // Fall back to the private field (older json‑io versions)
        }

        Field field = ReadOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(options);
    }
}
