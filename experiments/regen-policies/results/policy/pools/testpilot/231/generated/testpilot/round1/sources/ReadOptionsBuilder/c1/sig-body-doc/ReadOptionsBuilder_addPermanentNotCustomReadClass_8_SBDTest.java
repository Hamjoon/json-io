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
     * from a ReadOptions instance. The field name is based on the current json‑io
     * implementation (private Set<Class<?>> notCustomReadClasses).
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomReadClasses(ReadOptions options) throws Exception {
        Field field = ReadOptions.class.getDeclaredField("notCustomReadClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(options);
    }
}
