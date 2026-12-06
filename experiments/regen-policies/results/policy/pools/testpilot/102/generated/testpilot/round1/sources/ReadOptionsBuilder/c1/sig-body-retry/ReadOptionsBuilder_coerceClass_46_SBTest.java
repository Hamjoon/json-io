package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SBTest {

    @Test
    public void testCoerceClass() throws Exception {
        // ----- happy path: valid source class name -----
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // method should return the same builder (fluent API)
        assertSame(builder, builder.coerceClass("java.lang.String", Integer.class));

        Map<Class<?>, Class<?>> coercedMap = getCoercedTypesMap(builder);

        // The builder may contain a number of default coercions; we only care that our
        // specific entry has been added.
        assertTrue("Coerced map should contain key java.lang.String", coercedMap.containsKey(String.class));
        assertEquals("Destination class for java.lang.String should be Integer",
                Integer.class, coercedMap.get(String.class));

        // ----- negative path: unknown source class name -----
        ReadOptionsBuilder builder2 = new ReadOptionsBuilder();

        // capture the size before invoking the method (default entries)
        int sizeBefore = getCoercedTypesMap(builder2).size();

        // method should still return the same builder
        assertSame(builder2, builder2.coerceClass("non.existent.ClassName", Double.class));

        Map<Class<?>, Class<?>> coercedMap2 = getCoercedTypesMap(builder2);
        int sizeAfter = coercedMap2.size();

        // No new entry should have been added because the source class cannot be resolved
        assertEquals("Coerced map size should be unchanged when source class cannot be resolved",
                sizeBefore, sizeAfter);
    }

    /**
     * Uses reflection to obtain the internal {@code coercedTypes} map from the
     * {@code ReadOptionsBuilder}'s {@code options} field.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getCoercedTypesMap(ReadOptionsBuilder builder) throws Exception {
        // ReadOptionsBuilder has a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object (likely ReadOptions) has a private field named "coercedTypes"
        Field coercedField = options.getClass().getDeclaredField("coercedTypes");
        coercedField.setAccessible(true);
        return (Map<Class<?>, Class<?>>) coercedField.get(options);
    }
}
