package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_32_SBTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – first map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writer1);

        // Act – set first map
        builder.setCustomWrittenClasses(firstMap);

        // Assert – internal map contains only the first entry
        Map<?, ?> internalMap = getInternalCustomWrittenClasses(builder);
        assertEquals("Should contain exactly one entry after first set", 1, internalMap.size());
        assertTrue("Should contain String.class key", internalMap.containsKey(String.class));
        assertSame("Value should be the writer we supplied", writer1, internalMap.get(String.class));

        // Arrange – second map (different entry)
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);

        // Act – replace with second map
        builder.setCustomWrittenClasses(secondMap);

        // Assert – internal map now contains only the second entry
        internalMap = getInternalCustomWrittenClasses(builder);
        assertEquals("Should contain exactly one entry after replacement", 1, internalMap.size());
        assertTrue("Should contain Integer.class key", internalMap.containsKey(Integer.class));
        assertFalse("Should no longer contain String.class key", internalMap.containsKey(String.class));
        assertSame("Value should be the second writer we supplied", writer2, internalMap.get(Integer.class));
    }

    /**
     * Uses reflection to obtain the private {@code customWrittenClasses} map from the builder.
     */
    @SuppressWarnings("unchecked")
    private Map<?, ?> getInternalCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder holds a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object holds a private field named "customWrittenClasses"
        Field mapField = options.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        return (Map<?, ?>) mapField.get(options);
    }
}
