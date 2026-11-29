package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBTest {

    // Dummy types used for the test
    private static class SourceClass {}
    private static class DestClass1 {}
    private static class DestClass2 {}

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static BASE_COERCED_TYPES map via reflection
        // -----------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Ensure a clean state for the test
        coercedMap.clear();

        // -----------------------------------------------------------------
        // First addition – verify that the mapping is stored correctly
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestClass1.class);
        assertEquals("Mapping should contain the first destination class",
                DestClass1.class, coercedMap.get(SourceClass.class));
        assertEquals("Map should contain exactly one entry after first addition",
                1, coercedMap.size());

        // -----------------------------------------------------------------
        // Second addition with the same source – verify that the value is
        // overwritten (the builder treats the map as a simple put operation)
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestClass2.class);
        assertEquals("Mapping should be overwritten with the second destination class",
                DestClass2.class, coercedMap.get(SourceClass.class));
        assertEquals("Map should still contain exactly one entry after overwrite",
                1, coercedMap.size());
    }
}
