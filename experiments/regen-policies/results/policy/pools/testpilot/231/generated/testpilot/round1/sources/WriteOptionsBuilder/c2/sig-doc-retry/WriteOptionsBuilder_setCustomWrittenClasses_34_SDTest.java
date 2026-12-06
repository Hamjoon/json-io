package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class WriteOptionsBuilder_setCustomWrittenClasses_34_SDTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a first custom writer map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter stringWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, stringWriter);

        // Act – set the first map
        builder.setCustomWrittenClasses(firstMap);

        // -----------------------------------------------------------------
        // The WriteOptionsBuilder does not hold the map directly; it delegates
        // to an internal WriteOptions instance.  We therefore need to reach
        // through that instance via reflection.
        // -----------------------------------------------------------------
        // 1. Get the private WriteOptions field inside the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // 2. Get the private customWrittenClasses field inside WriteOptions.
        Field customField = writeOptions.getClass().getDeclaredField("customWrittenClasses");
        customField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap1 =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customField.get(writeOptions);

        // Assert – internal map should be exactly the first map
        assertSame("The internal map should be the same instance as the one supplied",
                firstMap, internalMap1);
        assertEquals(1, internalMap1.size());
        assertTrue(internalMap1.containsKey(String.class));
        assertSame(stringWriter, internalMap1.get(String.class));

        // Arrange – create a second custom writer map
        JsonWriter.JsonClassWriter integerWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, integerWriter);

        // Act – set the second map (should replace the first)
        builder.setCustomWrittenClasses(secondMap);

        // Retrieve the map again after the second call
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap2 =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customField.get(writeOptions);

        // Assert – internal map should now be the second map, not the first
        assertSame("The internal map should be replaced by the second map",
                secondMap, internalMap2);
        assertEquals(1, internalMap2.size());
        assertTrue(internalMap2.containsKey(Integer.class));
        assertSame(integerWriter, internalMap2.get(Integer.class));
        assertFalse("The previous entry should no longer be present",
                internalMap2.containsKey(String.class));
    }
}
