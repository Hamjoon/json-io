package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_38_SBTest {

    // simple class used for the test
    private static class Dummy {
        public String visible;
        public String secret;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act – add two excluded fields for the same class
        builder.addExcludedField(Dummy.class, "secret");
        builder.addExcludedField(Dummy.class, "visible");

        // use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // obtain the private 'excludedFieldNames' map from the options object
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // assert that the map contains an entry for Dummy.class
        assertNotNull("excludedFieldNames map should not be null", excludedMap);
        assertTrue("Map should contain key Dummy.class", excludedMap.containsKey(Dummy.class));

        // assert that both field names were recorded
        Set<String> fields = excludedMap.get(Dummy.class);
        assertNotNull("Set of excluded fields for Dummy should not be null", fields);
        assertTrue("Set should contain 'secret'", fields.contains("secret"));
        assertTrue("Set should contain 'visible'", fields.contains("visible"));
        assertEquals("Set should contain exactly 2 entries", 2, fields.size());
    }
}
