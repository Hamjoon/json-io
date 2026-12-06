package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_30_SDTest {

    // simple class used as a key in the custom writer map
    private static class Dummy {}

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // -----------------------------------------------------------------
        // 1. First call – verify that the map is stored exactly as supplied
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // create a dummy writer
        JsonWriter.JsonClassWriter writer1 = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) throws IOException {
                // no‑op
            }
        };

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(Dummy.class, writer1);

        // invoke the method under test
        builder.setCustomWrittenClasses(firstMap);

        // obtain the private field that holds the map
        Field field = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> storedFirst = (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        // the stored map should be the exact same instance we passed in
        assertSame("The first map should be stored unchanged", firstMap, storedFirst);
        assertEquals("The stored map should contain exactly one entry", 1, storedFirst.size());
        assertTrue("The stored map should contain the Dummy key", storedFirst.containsKey(Dummy.class));
        assertSame("The stored writer should be the one we supplied", writer1, storedFirst.get(Dummy.class));

        // -----------------------------------------------------------------
        // 2. Second call – verify that the previous map is replaced
        // -----------------------------------------------------------------
        JsonWriter.JsonClassWriter writer2 = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) throws IOException {
                // no‑op
            }
        };

        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = Collections.singletonMap(String.class, writer2);

        // invoke the method a second time
        builder.setCustomWrittenClasses(secondMap);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> storedSecond = (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        // the stored map should now be the second map, not the first one
        assertSame("The second map should replace the first one", secondMap, storedSecond);
        assertFalse("The first map should no longer be stored", storedSecond.containsKey(Dummy.class));
        assertTrue("The new map should contain the String key", storedSecond.containsKey(String.class));
        assertSame("The stored writer should be the second writer", writer2, storedSecond.get(String.class));
    }
}
