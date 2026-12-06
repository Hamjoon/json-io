package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_16_SBTest {

    // Dummy classes used as keys in the custom‑reader map
    private static class DummyClass1 {}
    private static class DummyClass2 {}

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare first map and apply it to the builder
        // -----------------------------------------------------------------
        JsonReader.JsonClassReader reader1 = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader, Map<String, Object> jsonObject) {
                return null;
            }
        };
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(DummyClass1.class, reader1);

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);

        // Build the options and verify the map contains only DummyClass1
        ReadOptions optsAfterFirst = builder.build();
        Map<?, ?> internalFirst = getCustomReaderClasses(optsAfterFirst);
        assertThat(internalFirst.keySet(), contains(DummyClass1.class));
        assertThat(internalFirst.get(DummyClass1.class), sameInstance(reader1));

        // -----------------------------------------------------------------
        // 2. Prepare second map and replace the previous map
        // -----------------------------------------------------------------
        JsonReader.JsonClassReader reader2 = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader, Map<String, Object> jsonObject) {
                return null;
            }
        };
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(DummyClass2.class, reader2);

        builder.replaceCustomReaderClasses(secondMap);

        // Build the options again and verify that the first entry has been cleared
        // and only the second entry is present.
        ReadOptions optsAfterSecond = builder.build();
        Map<?, ?> internalSecond = getCustomReaderClasses(optsAfterSecond);
        assertThat(internalSecond.keySet(), contains(DummyClass2.class));
        assertThat(internalSecond.get(DummyClass2.class), sameInstance(reader2));
        assertFalse("Old entry should have been removed", internalSecond.containsKey(DummyClass1.class));
    }

    /**
     * Helper that uses reflection to obtain the {@code customReaderClasses}
     * field from a {@link ReadOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> getCustomReaderClasses(ReadOptions options) throws Exception {
        Field f = ReadOptions.class.getDeclaredField("customReaderClasses");
        f.setAccessible(true);
        return (Map<?, ?>) f.get(options);
    }
}
