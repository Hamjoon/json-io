package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_41_STest {

    // simple POJO used only for the class argument
    private static class Dummy {
        public String a;
        public int b;
        private double c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> excluded = Arrays.asList("a", "c");

        // act
        builder.addExcludedFields(Dummy.class, excluded);

        // The WriteOptionsBuilder does not store the excluded fields directly.
        // They are stored inside the WriteOptions instance that the builder creates.
        // Build the WriteOptions and then use reflection to obtain the private map
        // called "excludedFields".
        Object writeOptions = builder.build();                     // <-- build the options
        Field mapField = writeOptions.getClass()
                                     .getDeclaredField("excludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) mapField.get(writeOptions);

        // assert
        assertNotNull("The excludedFields map should not be null", map);
        assertTrue("The map should contain the Dummy class as a key", map.containsKey(Dummy.class));

        Set<String> actualSet = map.get(Dummy.class);
        assertNotNull("The set of excluded field names for Dummy should not be null", actualSet);
        assertEquals("The set should contain exactly the two excluded field names", 2, actualSet.size());
        assertTrue("The set should contain field name 'a'", actualSet.contains("a"));
        assertTrue("The set should contain field name 'c'", actualSet.contains("c"));
    }
}
