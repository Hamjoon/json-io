package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_STest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and populate it with some initial "not‑custom" classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNotCustomReaderClass(String.class);
        builder.addNotCustomReaderClass(Double.class);

        // Prepare a new collection that will replace the previous one
        List<Class<?>> replacement = Arrays.asList(Integer.class, java.util.ArrayList.class);

        // Invoke the method under test
        builder.replaceNotCustomReaderClasses(replacement);

        // Build the final ReadOptions instance
        ReadOptions options = builder.build();

        // Retrieve the internal set of not‑custom reader classes via reflection
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustom = (Set<Class<?>>) getPrivateField(options, "notCustomReaderClasses");

        // Verify that the set now contains exactly the replacement collection
        assertEquals("The not‑custom set should contain exactly two classes", 2, notCustom.size());
        assertTrue("Integer.class should be present", notCustom.contains(Integer.class));
        assertTrue("ArrayList.class should be present", notCustom.contains(java.util.ArrayList.class));

        // Verify that the original classes have been removed
        assertFalse("String.class should have been removed", notCustom.contains(String.class));
        assertFalse("Double.class should have been removed", notCustom.contains(Double.class));
    }

    /**
     * Utility method to read a private field from an object using reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws NoSuchFieldException   if the field does not exist
     * @throws IllegalAccessException if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
