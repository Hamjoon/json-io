package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Test for {@link WriteOptionsBuilder#addNonStandardGetter(Class, String, String)}.
 *
 * The original test accessed a field that does not exist on {@link WriteOptionsBuilder}
 * (the map is stored inside the {@link WriteOptions} instance created by the builder).
 * This fixed version retrieves the map from the built {@link WriteOptions} object.
 */
public class WriteOptionsBuilder_addNonStandardGetter_47_STest {

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a builder and a dummy class with a custom getter method
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy {
            public String customGetter() {
                return "hello";
            }
        }

        // Act – register the non‑standard getter
        builder.addNonStandardGetter(Dummy.class, "myField", "customGetter");

        // Build the WriteOptions instance that actually holds the mapping
        WriteOptions options = builder.build();

        // Assert – the builder must have stored the mapping internally.
        // The internal field name used by WriteOptions is "nonStandardGetters".
        Field mapField = WriteOptions.class.getDeclaredField("nonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> outerMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(options);
        assertNotNull("The nonStandardGetters map should be created", outerMap);

        Map<String, String> innerMap = outerMap.get(Dummy.class);
        assertNotNull("An entry for Dummy.class should exist in the map", innerMap);
        assertEquals("The method name should be stored under the given field name",
                "customGetter", innerMap.get("myField"));
    }
}
