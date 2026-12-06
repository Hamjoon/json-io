package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SBTest {

    // a simple dummy class to use as the key in the custom‑reader map
    private static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // arrange – create the builder and a mock JsonClassReader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // act – add the custom reader and build the options object
        builder.addCustomReaderClass(Dummy.class, mockReader);
        ReadOptions options = builder.build();

        // assert – locate the internal map that holds custom readers via reflection.
        // The exact field name may change between library versions, so we search
        // for any Map field that contains the Dummy class as a key.
        boolean entryFound = false;

        for (Field field : ReadOptions.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Class<?>, JsonReader.JsonClassReader> map =
                        (Map<Class<?>, JsonReader.JsonClassReader>) field.get(options);

                if (map != null && map.containsKey(Dummy.class)) {
                    assertSame("The stored reader must be the same instance we supplied",
                               mockReader, map.get(Dummy.class));
                    entryFound = true;
                    break;
                }
            }
        }

        assertTrue("customReaderClasses map should contain the Dummy class as a key", entryFound);
    }
}
