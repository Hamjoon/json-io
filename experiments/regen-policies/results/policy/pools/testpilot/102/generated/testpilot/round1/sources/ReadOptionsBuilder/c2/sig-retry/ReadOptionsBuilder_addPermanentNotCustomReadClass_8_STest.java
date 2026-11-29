package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_STest {

    // a dummy class used only for this test
    private static final class DummyClass {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Locate the private static Set that holds the permanent not‑custom‑read classes
        Field setField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                    && Set.class.isAssignableFrom(f.getType())) {
                setField = f;
                break;
            }
        }
        assertNotNull("Could not locate the static Set field in ReadOptionsBuilder", setField);
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) setField.get(null);

        // Ensure a clean start: remove the test class if it was left over from a previous run
        permanentSet.remove(DummyClass.class);
        int sizeBefore = permanentSet.size();

        // First addition – the class should be added
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyClass.class);
        assertTrue("Set should contain the class after first addition", permanentSet.contains(DummyClass.class));
        assertEquals("Set size should increase by one after first addition", sizeBefore + 1, permanentSet.size());

        // Second addition – the set should not grow (idempotent operation)
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyClass.class);
        assertTrue("Set should still contain the class after second addition", permanentSet.contains(DummyClass.class));
        assertEquals("Set size should remain unchanged after duplicate addition", sizeBefore + 1, permanentSet.size());

        // Clean up so the test does not affect other tests
        permanentSet.remove(DummyClass.class);
        assertFalse("Set should be clean after removal", permanentSet.contains(DummyClass.class));
    }
}
