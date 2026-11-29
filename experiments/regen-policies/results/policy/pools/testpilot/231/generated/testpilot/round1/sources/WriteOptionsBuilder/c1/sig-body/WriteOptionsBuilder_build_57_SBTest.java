package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@link WriteOptionsBuilder#build()} method to ensure that the
 * returned {@link WriteOptions} contains unmodifiable collections as documented.
 */
public class WriteOptionsBuilder_build_57_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – build the WriteOptions instance
        Object options = builder.build();   // the concrete type is WriteOptions (package‑private)

        // Assert – the returned object is not null
        assertNotNull("build() must not return null", options);

        // The implementation makes several internal maps unmodifiable.
        // Verify one of them (fieldFilters) throws UnsupportedOperationException on mutation.
        Class<?> optClass = options.getClass();

        // Access the private field named "fieldFilters"
        Field fieldFiltersField = optClass.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        Object fieldFiltersObj = fieldFiltersField.get(options);
        assertNotNull("fieldFilters should be initialized", fieldFiltersObj);
        assertTrue("fieldFilters should be a Map", fieldFiltersObj instanceof Map);

        @SuppressWarnings("unchecked")
        Map<Object, Object> fieldFilters = (Map<Object, Object>) fieldFiltersObj;

        // Attempt to modify the map – it must be unmodifiable
        try {
            fieldFilters.put("dummyKey", new Object());
            fail("fieldFilters map should be unmodifiable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Repeat the same check for methodFilters to increase confidence
        Field methodFiltersField = optClass.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        Object methodFiltersObj = methodFiltersField.get(options);
        assertNotNull("methodFilters should be initialized", methodFiltersObj);
        assertTrue("methodFilters should be a Map", methodFiltersObj instanceof Map);

        @SuppressWarnings("unchecked")
        Map<Object, Object> methodFilters = (Map<Object, Object>) methodFiltersObj;

        try {
            methodFilters.put("dummyKey", new Object());
            fail("methodFilters map should be unmodifiable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
