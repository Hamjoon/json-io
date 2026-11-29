package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_33_STest {

    // a simple dummy class to use as a key in the custom writer map
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // arrange – create a mock JsonClassWriter and a map containing it
        @SuppressWarnings("unchecked")
        JsonWriter.JsonClassWriter<Dummy> writerMock = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(Dummy.class, writerMock);

        // act – add the map to a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addCustomWrittenClasses(customMap);

        // assert – the builder should be returned (fluent API)
        assertSame("addCustomWrittenClasses should return the same builder instance", builder, returned);

        // locate the internal map that stores custom writers via reflection
        Field targetField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // we expect a map whose generic key is Class and value is JsonClassWriter
                // there may be several maps; pick the first that contains our entry after the call
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Class<?>, JsonWriter.JsonClassWriter> map = (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(builder);
                if (map != null && map.containsKey(Dummy.class)) {
                    targetField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the internal customWrittenClasses map via reflection", targetField);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) targetField.get(builder);

        // verify that the map now contains the entry we added
        assertTrue("Internal custom writer map should contain the Dummy class key",
                internalMap.containsKey(Dummy.class));
        assertSame("The stored writer should be the same mock that was supplied",
                writerMock, internalMap.get(Dummy.class));
    }
}
