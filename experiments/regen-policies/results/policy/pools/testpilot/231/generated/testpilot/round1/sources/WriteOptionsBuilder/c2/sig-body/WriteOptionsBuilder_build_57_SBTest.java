package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Build a fresh WriteOptions instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        assertNotNull("build() must not return null", options);

        // Helper to assert that a field is an unmodifiable view (Collections.unmodifiable* returns a class whose name contains "Unmodifiable")
        java.util.function.BiConsumer<String, Class<?>> assertUnmodifiable = (fieldName, expectedType) -> {
            try {
                Field f = WriteOptions.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                Object value = f.get(options);
                assertNotNull("Field '" + fieldName + "' should not be null", value);
                assertTrue("Field '" + fieldName + "' should be of type " + expectedType.getSimpleName(),
                        expectedType.isInstance(value));
                // The class name of the unmodifiable wrapper contains "Unmodifiable"
                assertTrue("Field '" + fieldName + "' should be an unmodifiable view",
                        value.getClass().getName().contains("Unmodifiable"));
            } catch (NoSuchFieldException e) {
                fail("Field '" + fieldName + "' does not exist in WriteOptions");
            } catch (IllegalAccessException e) {
                fail("Unable to access field '" + fieldName + "': " + e.getMessage());
            }
        };

        // Verify a representative set of fields that the builder makes unmodifiable
        assertUnmodifiable.accept("aliasTypeNames", Map.class);
        assertUnmodifiable.accept("fieldFilters", Map.class);
        assertUnmodifiable.accept("methodFilters", Map.class);
        assertUnmodifiable.accept("accessorFactories", Map.class);
        assertUnmodifiable.accept("customOptions", Map.class);
        assertUnmodifiable.accept("includedFieldNames", Map.class);
        assertUnmodifiable.accept("excludedFieldNames", Map.class);
        assertUnmodifiable.accept("nonStandardGetters", Map.class);
        assertUnmodifiable.accept("notCustomWrittenClasses", java.util.Set.class);
        assertUnmodifiable.accept("nonRefClasses", java.util.Set.class);
        assertUnmodifiable.accept("customWrittenClasses", java.util.Map.class);

        // Additionally, ensure that attempting to modify one of the maps throws UnsupportedOperationException
        Field aliasMapField = WriteOptions.class.getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);
        try {
            aliasMap.put("dummyKey", "dummyValue");
            fail("Modifying the unmodifiable aliasTypeNames map should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
