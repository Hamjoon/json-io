package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#replaceCustomReaderClasses(Map)}.
 */
public class ReadOptionsBuilder_replaceCustomReaderClasses_17_STest {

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
        Map<Class<?>, JsonReader.JsonClassReader> storedFirst = optsAfterFirst.getCustomReaderClasses();

        assertEquals("First map should contain exactly one entry", 1, storedFirst.size());
        assertSame("The stored reader for String must be the same instance supplied", reader1,
                storedFirst.get(String.class));

        // --------------------------------------------------------------------
        // Second replacement – verify that the previous map is completely
        // replaced and not merged.
        // --------------------------------------------------------------------
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, reader2);

        builder.replaceCustomReaderClasses(secondMap);

        ReadOptions optsAfterSecond = builder.build();
        Map<Class<?>, JsonReader.JsonClassReader> storedSecond = optsAfterSecond.getCustomReaderClasses();

        assertEquals("Second map should contain exactly one entry", 1, storedSecond.size());
        assertNull("String entry from the first map must no longer be present", storedSecond.get(String.class));
        assertSame("The stored reader for Integer must be the same instance supplied", reader2,
                storedSecond.get(Integer.class));
    }
}
