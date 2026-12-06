package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_STest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Create a builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First custom reader map
        Map<Class<?>, JsonReader.JsonClassReader> map1 = new HashMap<>();
        map1.put(String.class, new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader reader, JsonReader.ReadContext ctx) {
                return "first";
            }
        });

        // Replace custom readers with map1
        ReadOptionsBuilder returned1 = builder.replaceCustomReaderClasses(map1);
        // The method should return the same builder instance
        assertSame("replaceCustomReaderClasses should return the same builder", builder, returned1);

        // Verify internal field now points to map1
        Field field = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> internalMap1 =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(builder);
        assertSame("Internal customReaderClasses map should be the one supplied (map1)", map1, internalMap1);

        // Second custom reader map – should replace the first one
        Map<Class<?>, JsonReader.JsonClassReader> map2 = new HashMap<>();
        map2.put(Integer.class, new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader reader, JsonReader.ReadContext ctx) {
                return 42;
            }
        });

        // Replace custom readers with map2
        ReadOptionsBuilder returned2 = builder.replaceCustomReaderClasses(map2);
        assertSame("replaceCustomReaderClasses should still return the same builder", builder, returned2);

        // Verify internal field now points to map2 and not map1
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> internalMap2 =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(builder);
        assertSame("Internal customReaderClasses map should be the new map (map2)", map2, internalMap2);
        assertNotSame("Internal map should have been replaced, not still map1", map1, internalMap2);
    }
}
