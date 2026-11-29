package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_16_SBTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // first map – will be cleared later
        JsonReader.JsonClassReader dummyReader1 = (json, type, options) -> null;
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, dummyReader1);

        // second map – the one we expect to remain after replacement
        JsonReader.JsonClassReader dummyReader2 = (json, type, options) -> null;
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, dummyReader2);

        // Build a builder and set the first map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);

        // Now replace with the second map
        builder.replaceCustomReaderClasses(secondMap);

        // Use reflection to obtain the internal customReaderClasses map
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customMapField = options.getClass().getDeclaredField("customReaderClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> actualMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) customMapField.get(options);

        // Verify that the map now contains only the entries from secondMap
        assertEquals("customReaderClasses should contain exactly one entry after replacement",
                1, actualMap.size());
        assertTrue("customReaderClasses should contain the Integer key",
                actualMap.containsKey(Integer.class));
        assertSame("The stored reader should be the one from secondMap",
                dummyReader2, actualMap.get(Integer.class));

        // Ensure the previous entry (String.class) has been removed
        assertFalse("customReaderClasses should no longer contain the String key",
                actualMap.containsKey(String.class));
    }
}
