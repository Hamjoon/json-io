package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_34_SDTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and two distinct custom writer maps
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // JsonClassWriter is not a functional interface in this version of the library,
        // so we must provide an anonymous implementation instead of a lambda.
        JsonWriter.JsonClassWriter writerA = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) {
                jsonWriter.writeString("A");
            }
        };

        JsonWriter.JsonClassWriter writerB = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) {
                jsonWriter.writeString("B");
            }
        };

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writerA);

        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writerB);

        // Act – set the first map
        builder.setCustomWrittenClasses(firstMap);

        // Assert – internal map reflects the first map
        Field field = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap1 =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        assertNotNull("Internal map should not be null after first set", internalMap1);
        assertEquals("Internal map should contain exactly one entry after first set", 1, internalMap1.size());
        assertTrue("Internal map should contain String.class key", internalMap1.containsKey(String.class));
        assertSame("Writer for String.class should be the one supplied", writerA, internalMap1.get(String.class));

        // Act – set the second map (should replace the first)
        builder.setCustomWrittenClasses(secondMap);

        // Assert – internal map now reflects the second map only
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap2 =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        assertNotNull("Internal map should not be null after second set", internalMap2);
        assertEquals("Internal map should contain exactly one entry after second set", 1, internalMap2.size());
        assertTrue("Internal map should contain Integer.class key", internalMap2.containsKey(Integer.class));
        assertSame("Writer for Integer.class should be the one supplied", writerB, internalMap2.get(Integer.class));
        assertFalse("Internal map should no longer contain String.class key", internalMap2.containsKey(String.class));
    }
}
