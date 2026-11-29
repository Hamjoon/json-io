package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SDTest {

    /**
     * Verify that {@link WriteOptionsBuilder#build()} returns a fully populated
     * {@link WriteOptions} instance reflecting the state of the builder at the
     * moment of the call and that the builder becomes sealed (no further
     * modifications are allowed) after the build.
     */
    @Test
    public void testBuild() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a builder and configure a handful of options.
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // The current API uses fluent “with…” methods rather than “set…”.
        builder.withIndent(2);
        builder.withVersion(7);
        builder.withEnumAsString(true);
        builder.withIncludeClassName(true);
        builder.withWriteRootElementName(false);

        // ------------------------------------------------------------
        // 2. Build the WriteOptions instance.
        // ------------------------------------------------------------
        WriteOptions options = builder.build();
        assertNotNull("build() must not return null", options);

        // ------------------------------------------------------------
        // 3. Verify that the produced WriteOptions contains the values
        //    supplied to the builder.  The WriteOptions class does not
        //    expose public getters for all fields, therefore we use
        //    reflection to read the private fields.
        // ------------------------------------------------------------
        assertEquals(2, (int) getPrivateField(options, "indent"));
        assertEquals(7, (int) getPrivateField(options, "version"));
        assertEquals(true, (boolean) getPrivateField(options, "enumAsString"));
        assertEquals(true, (boolean) getPrivateField(options, "includeClassName"));
        assertEquals(false, (boolean) getPrivateField(options, "writeRootElementName"));

        // ------------------------------------------------------------
        // 4. After a successful build the builder should be sealed – any
        //    further attempt to modify it must result in an
        //    IllegalStateException.
        // ------------------------------------------------------------
        try {
            builder.withIndent(3);
            fail("Expected IllegalStateException when modifying a sealed builder");
        } catch (IllegalStateException expected) {
            // expected behaviour
        }
    }

    /**
     * Utility method to read a private field from an object via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value (boxed if primitive)
     * @throws Exception if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
