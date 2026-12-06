package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_41_SBDTest {

    // simple dummy class used only for the test
    private static class Dummy {
        public String a;
        public int b;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> excluded = Arrays.asList("a", "b");

        // act
        builder.addExcludedFields(Dummy.class, excluded);

        // use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // the WriteOptions class holds a private Map<Class<?>, Set<String>> called 'excludedFieldNames'
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // assert that the map contains the Dummy class key
        assertTrue("Map should contain the Dummy class as a key", excludedMap.containsKey(Dummy.class));

        // assert that the set for Dummy contains exactly the fields we added
        Set<String> fieldSet = excludedMap.get(Dummy.class);
        assertNotNull("Field set for Dummy should not be null", fieldSet);
        assertEquals("Field set should contain exactly the two excluded fields", 2, fieldSet.size());
        assertTrue("Field set should contain 'a'", fieldSet.contains("a"));
        assertTrue("Field set should contain 'b'", fieldSet.contains("b"));
    }
}
