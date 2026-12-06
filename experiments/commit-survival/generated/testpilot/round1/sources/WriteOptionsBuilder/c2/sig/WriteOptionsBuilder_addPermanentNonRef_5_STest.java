package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonRef(Class)}.
 */
public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // The class we will register as a permanent non‑reference type.
        Class<?> testClass = WriteOptionsBuilder_addPermanentNonRef_5_STest.class;

        // Access the (presumably) private static field that holds the permanent‑non‑ref set.
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentNonRef");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(null);

        // Ensure a clean start for this test – remove the test class if it was already present.
        permanentSet.remove(testClass);

        // Invoke the method under test.
        WriteOptionsBuilder.addPermanentNonRef(testClass);

        // Verify that the class was added to the internal set.
        assertTrue("The permanentNonRef set should contain the test class after addPermanentNonRef",
                permanentSet.contains(testClass));
    }
}
