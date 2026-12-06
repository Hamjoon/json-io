package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#replaceCustomReaderClasses(Map)}.
 *
 * The original test used {@code ReadOptions#getCustomReaderClasses()}, a method that
 * does not exist in the version of the library under test.  To keep the test
 * independent of the library's public API we retrieve the internal map via
 * reflection.  This approach works because the test resides in the same package
 * as the library classes, allowing us to access package‑private members if needed.
 */
public class ReadOptionsBuilder_replaceCustomReaderClasses_17_STest {

    /**
     * Helper that extracts the {@code customReaderClasses} map from a {@link ReadOptions}
     * instance using reflection.  If the field cannot be accessed the test will fail
     * with a clear message.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonReader.JsonClassReader> getCustomReaderClasses(ReadOptions opts) {
        try {
            Field f = ReadOptions.class.getDeclaredField("customReaderClasses");
            f.setAccessible(true);
            Object value = f.get(opts);
            return (Map<Class<?>, JsonReader.JsonClassReader>) value;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access customReaderClasses field via reflection: " + e);
            return null; // unreachable
        }
    }

    @Test
    public void testReplaceCustomReaderClasses() {
        // --------------------------------------------------------------------
        // First replacement – verify that the map supplied is stored correctly.
        // --------------------------------------------------------------------
        JsonReader.JsonClassReader reader1 = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, reader1);

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);

        ReadOptions optsAfterFirst = builder.build();
        Map<Class<?>, JsonReader.JsonClassReader> storedFirst = getCustomReaderClasses(optsAfterFirst);

        assertEquals("First map should contain exactly one entry", 1, storedFirst.size());
        assertSame("The stored reader for String must be the same instance supplied",
                reader1, storedFirst.get(String.class));

        // --------------------------------------------------------------------
        // Second replacement – verify that the previous map is completely
        // replaced and not merged.
        // --------------------------------------------------------------------
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, reader2);

        builder.replaceCustomReaderClasses(secondMap);

        ReadOptions optsAfterSecond = builder.build();
        Map<Class<?>, JsonReader.JsonClassReader> storedSecond = getCustomReaderClasses(optsAfterSecond);

        assertEquals("Second map should contain exactly one entry", 1, storedSecond.size());
        assertNull("String entry from the first map must no longer be present", storedSecond.get(String.class));
        assertSame("The stored reader for Integer must be the same instance supplied",
                reader2, storedSecond.get(Integer.class));
    }
}
