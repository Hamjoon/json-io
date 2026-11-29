package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#setCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_34_STest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a map with a single custom writer
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();

        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            // No @Override to stay compatible with all library versions
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // no‑op implementation – we only need a concrete instance
            }
        };
        customMap.put(String.class, dummyWriter);

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ----- act -----------------------------------------------------------
        builder.setCustomWrittenClasses(customMap);
        WriteOptions options = builder.build();

        // ----- assert ---------------------------------------------------------
        assertNotNull("WriteOptions should not be null", options);

        // Obtain the map from WriteOptions – try the public accessor first,
        // fall back to reflection if the accessor name changed between versions.
        Map<Class<?>, JsonWriter.JsonClassWriter> resultMap;
        try {
            Method accessor = WriteOptions.class.getMethod("getCustomWrittenClasses");
            //noinspection unchecked
            resultMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) accessor.invoke(options);
        } catch (NoSuchMethodException e) {
            // Older versions expose the map via a differently‑named method or field.
            try {
                Method accessor = WriteOptions.class.getMethod("getCustomWrittenClassMap");
                //noinspection unchecked
                resultMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) accessor.invoke(options);
            } catch (NoSuchMethodException ex) {
                // Finally, try to read the private field directly.
                Field field = WriteOptions.class.getDeclaredField("customWrittenClasses");
                field.setAccessible(true);
                //noinspection unchecked
                resultMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(options);
            }
        }

        assertNotNull("Custom written classes map should not be null", resultMap);
        // the map should contain the entry we supplied
        assertThat(resultMap, Matchers.hasEntry((Class<?>) String.class, dummyWriter));
        // the map returned should be the same instance (builder does not copy)
        assertSame(
                "The map returned by WriteOptions should be the same instance supplied to the builder",
                customMap,
                resultMap
        );
    }
}
