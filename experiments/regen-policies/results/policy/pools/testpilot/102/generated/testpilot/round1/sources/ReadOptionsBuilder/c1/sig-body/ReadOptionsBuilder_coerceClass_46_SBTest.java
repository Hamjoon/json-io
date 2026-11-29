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
        assertEquals("Coerced map should contain exactly one entry", 1, coercedMap.size());
        assertTrue("Coerced map should contain key java.lang.String", coercedMap.containsKey(String.class));
        assertEquals("Destination class for java.lang.String should be Integer", Integer.class,
                coercedMap.get(String.class));

        // ----- negative path: unknown source class name -----
        ReadOptionsBuilder builder2 = new ReadOptionsBuilder();
        assertSame(builder2, builder2.coerceClass("non.existent.ClassName", Double.class));

        Map<Class<?>, Class<?>> coercedMap2 = getCoercedTypesMap(builder2);
        assertTrue("Coerced map should be empty when source class cannot be resolved", coercedMap2.isEmpty());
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
