package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_37_SDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange – create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a class to the not‑custom‑written list and capture the returned builder
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert – the method should return the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal Set that stores the classes.
        // The exact field name may vary between library versions, so we locate the first
        // Set<Class<?>> field we can find.
        Set<Class<?>> notCustomSet = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<Class<?>> candidate = (Set<Class<?>>) f.get(builder);
                // Heuristic: the set should be non‑null and contain the class we just added.
                if (candidate != null && candidate.contains(String.class)) {
                    notCustomSet = candidate;
                    break;
                }
            }
        }

        // Verify that we successfully located the internal set.
        assertNotNull("Could not locate the internal not‑custom‑written classes Set via reflection", notCustomSet);
        assertTrue("Set should contain the class that was added", notCustomSet.contains(String.class));

        // Adding another class should simply enlarge the set
        builder.addNotCustomWrittenClass(Integer.class);
        assertTrue("Set should contain the second class that was added", notCustomSet.contains(Integer.class));
        assertEquals("Set size should be 2 after adding two distinct classes", 2, notCustomSet.size());
    }
}
