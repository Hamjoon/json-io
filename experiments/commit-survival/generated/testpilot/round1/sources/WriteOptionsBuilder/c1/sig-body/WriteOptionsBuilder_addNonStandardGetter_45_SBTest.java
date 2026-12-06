package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code WriteOptionsBuilder#addNonStandardGetter(Class<?>, String, String)} method.
 */
public class WriteOptionsBuilder_addNonStandardGetter_45_SBTest {

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a builder and a dummy class to use as the target type
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy {}

        // Act – add a non‑standard getter mapping
        builder.addNonStandardGetter(Dummy.class, "myField", "myGetter");

        // Assert – use reflection to inspect the private state of the builder
        // 1. Get the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("options should not be null", options);

        // 2. From the options object, get the 'nonStandardGetters' map
        Field nsGettersField = options.getClass().getDeclaredField("nonStandardGetters");
        nsGettersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) nsGettersField.get(options);
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);

        // 3. Verify that the map contains the expected entry for Dummy.class
        assertTrue("Map should contain entry for Dummy class", nonStandardGetters.containsKey(Dummy.class));

        Map<String, String> innerMap = nonStandardGetters.get(Dummy.class);
        assertNotNull("Inner map for Dummy class should not be null", innerMap);
        assertEquals("Getter method name should be stored correctly", "myGetter", innerMap.get("myField"));
    }
}
