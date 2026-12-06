package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import java.util.Map;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class WriteOptionsBuilder_addCustomWrittenClasses_31_SDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a fresh builder and two dummy classes with mock writers
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy1 {}
        class Dummy2 {}

        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(Dummy1.class, writer1);

        // Act – add the first map
        builder.addCustomWrittenClasses(firstMap);

        // Assert – the internal map contains the first entry
        Map<Class<?>, JsonWriter.JsonClassWriter> internal = getCustomWrittenClassesMap(builder);
        assertEquals("Should contain exactly one custom writer after first addition", 1, internal.size());
        assertSame("Writer for Dummy1 should be the one supplied", writer1, internal.get(Dummy1.class));

        // Act – add a second map
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Dummy2.class, writer2);
        builder.addCustomWrittenClasses(secondMap);

        // Assert – the internal map now contains both entries
        internal = getCustomWrittenClassesMap(builder);
        assertEquals("Should contain two custom writers after second addition", 2, internal.size());
        assertSame("Writer for Dummy1 should still be the original one", writer1, internal.get(Dummy1.class));
        assertSame("Writer for Dummy2 should be the newly added one", writer2, internal.get(Dummy2.class));
    }

    /**
     * Uses reflection to obtain the private map that stores custom class writers inside
     * {@link WriteOptionsBuilder}. The field name differs between library versions, so we
     * try the known possibilities.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWrittenClassesMap(WriteOptionsBuilder builder) throws Exception {
        try {
            java.lang.reflect.Field f = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
            f.setAccessible(true);
            return (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(builder);
        } catch (NoSuchFieldException ignored) {
            java.lang.reflect.Field f = WriteOptionsBuilder.class.getDeclaredField("customWriters");
            f.setAccessible(true);
            return (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(builder);
        }
    }
}
