package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SDTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add a class and verify the method returns the same builder (chaining)
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);
        assertSame("addNotCustomReaderClass should return the same builder for chaining", builder, returned);

        // Act – add another class
        builder.addNotCustomReaderClass(Integer.class);

        // Use reflection to locate the private Set that holds the not‑customized classes.
        // The exact field name may change across library versions, so we locate it
        // dynamically by looking for a Set field that contains the classes we added.
        Field notCustomField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<Class<?>> possibleSet = (Set<Class<?>>) f.get(builder);
                if (possibleSet != null &&
                    (possibleSet.contains(String.class) || possibleSet.contains(Integer.class))) {
                    notCustomField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the internal Set that stores not‑customized classes", notCustomField);

        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(builder);

        // Assert – both classes are present in the internal set
        assertNotNull("Internal not‑customized class set should not be null", notCustomSet);
        assertTrue("String.class should be recorded as not‑customized", notCustomSet.contains(String.class));
        assertTrue("Integer.class should be recorded as not‑customized", notCustomSet.contains(Integer.class));
        // Also assert that the set size matches the number of distinct classes added
        assertEquals("Set should contain exactly two entries", 2, notCustomSet.size());
    }
}
