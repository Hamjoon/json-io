package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_42_SBTest {

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange: create a builder and a dummy class whose field we will exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        class Dummy {}

        // Act: add an excluded field name for Dummy
        builder.addExcludedField(Dummy.class, "secret");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'excludedFieldNames' map
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert: the map contains the Dummy class and the correct field name
        assertTrue("Map should contain the Dummy class as a key", excludedMap.containsKey(Dummy.class));
        Set<String> fields = excludedMap.get(Dummy.class);
        assertNotNull("Field set for Dummy should not be null", fields);
        assertTrue("Field set should contain 'secret'", fields.contains("secret"));
        assertEquals("Field set should contain exactly one entry", 1, fields.size());

        // Act again: add a second excluded field for the same class
        builder.addExcludedField(Dummy.class, "hidden");

        // Re‑fetch the set (the map reference is the same, but we read again for clarity)
        fields = excludedMap.get(Dummy.class);

        // Assert: both field names are now present
        assertEquals("Field set should now contain two entries", 2, fields.size());
        assertTrue("Field set should contain 'secret'", fields.contains("secret"));
        assertTrue("Field set should contain 'hidden'", fields.contains("hidden"));
        assertTrue("Field set should contain exactly the expected names",
                fields.containsAll(Arrays.asList("secret", "hidden")));
    }
}
