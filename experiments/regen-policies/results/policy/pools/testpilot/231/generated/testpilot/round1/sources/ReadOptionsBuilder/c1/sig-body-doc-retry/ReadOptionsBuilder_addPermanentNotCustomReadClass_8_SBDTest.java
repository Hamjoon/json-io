package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SBDTest {

    // Simple class used only for this test
    private static class DummyClass {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Ensure the class is not already present in a freshly built ReadOptions instance
        ReadOptions freshOptions = new ReadOptionsBuilder().build();
        Set<Class<?>> freshSet = getNotCustomReadClasses(freshOptions);
        assertFalse("DummyClass should not be present before adding it permanently",
                freshSet.contains(DummyClass.class));

        // Add the class permanently
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyClass.class);

        // Build a new ReadOptions instance – it should now contain DummyClass
        ReadOptions afterAddOptions = new ReadOptionsBuilder().build();
        Set<Class<?>> afterAddSet = getNotCustomReadClasses(afterAddOptions);
        assertTrue("DummyClass should be present after permanent addition",
                afterAddSet.contains(DummyClass.class));
    }

    /**
     * Helper that uses reflection to obtain the internal Set of not‑custom‑read classes
     * from a ReadOptions instance. The exact field name may vary between library versions,
     * so this method looks for the first {@code Set<Class<?>>} field it can find.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomReadClasses(ReadOptions options) throws Exception {
        for (Field field : ReadOptions.class.getDeclaredFields()) {
            // Look for a field whose type is a Set (the generic type is erased at runtime)
            if (Set.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                Object value = field.get(options);
                if (value instanceof Set) {
                    return (Set<Class<?>>) value;
                }
            }
        }
        throw new NoSuchFieldException("Unable to locate a Set field in ReadOptions");
    }
}
