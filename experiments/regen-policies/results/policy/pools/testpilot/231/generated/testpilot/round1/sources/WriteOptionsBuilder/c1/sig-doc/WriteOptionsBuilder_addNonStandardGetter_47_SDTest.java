package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_47_SDTest {

    // Simple class used for the non‑standard getter test
    public static class MyClass {
        public int myMethod() {
            return 42;
        }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a builder and register a non‑standard getter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNonStandardGetter(MyClass.class, "myField", "myMethod");

        // Act – obtain the internal map that stores the registrations.
        // The field name in WriteOptionsBuilder is "nonStandardGetters"
        // (a Map<Class<?>, Map<String, String>>).  Use reflection to read it.
        java.lang.reflect.Field field = WriteOptionsBuilder.class
                .getDeclaredField("nonStandardGetters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) field.get(builder);

        // Assert – the map contains an entry for MyClass with the expected mapping.
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        Map<String, String> classMap = nonStandardGetters.get(MyClass.class);
        assertNotNull("Mapping for MyClass should be present", classMap);
        assertEquals("myMethod", classMap.get("myField"));
    }
}
