package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SDTest {

    // a simple class that is not part of the library's defaults
    private static class DummyClass {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // -----------------------------------------------------------------
        // 1. Clean any previous registration of DummyClass (test isolation)
        // -----------------------------------------------------------------
        Field permField = ReadOptionsBuilder.class.getDeclaredField("permanentNotCustomReadClasses");
        permField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) permField.get(null);
        permanentSet.remove(DummyClass.class);   // ensure a clean start

        // -----------------------------------------------------------------
        // 2. Call the static method under test
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyClass.class);

        // -----------------------------------------------------------------
        // 3. Verify that the class is now present in the permanent set
        // -----------------------------------------------------------------
        assertTrue("DummyClass should be in the permanent not‑custom set",
                permanentSet.contains(DummyClass.class));

        // -----------------------------------------------------------------
        // 4. Verify that a newly created builder inherits the permanent entry
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Field builderField = ReadOptionsBuilder.class.getDeclaredField("notCustomReadClasses");
        builderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> builderSet = (Set<Class<?>>) builderField.get(builder);

        assertNotNull("Builder's not‑custom set must not be null", builderSet);
        assertTrue("Builder should contain DummyClass from the permanent list",
                builderSet.contains(DummyClass.class));

        // -----------------------------------------------------------------
        // 5. Clean up – remove the test class from the permanent set so it
        //    does not affect other tests.
        // -----------------------------------------------------------------
        permanentSet.remove(DummyClass.class);
    }
}
