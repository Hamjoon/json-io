package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#setCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_30_STest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // arrange – create a dummy JsonClassWriter and a map containing it
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                writer.writeString("dummy");
            }
        };
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, dummyWriter);

        // act – set the map on a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setCustomWrittenClasses(customMap);

        // assert – the builder must retain the exact map instance we supplied
        Field builderField = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
        builderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> storedMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) builderField.get(builder);
        assertSame("The customWrittenClasses map should be the same instance that was supplied",
                customMap, storedMap);

        // also verify that the built WriteOptions exposes the same map (via reflection)
        WriteOptions options = builder.build();
        Field optionsField = WriteOptions.class.getDeclaredField("customWrittenClasses");
        optionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> optionsMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) optionsField.get(options);
        assertSame("WriteOptions should expose the same customWrittenClasses map",
                customMap, optionsMap);
    }
}
