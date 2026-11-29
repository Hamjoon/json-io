package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_41_SDTest {

    // Simple POJO used only as a key for the excluded‑fields map.
    private static class Dummy {
        public String a;
        public int b;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a WriteOptionsBuilder and add a collection of fields to be
        //    excluded for the Dummy class.
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .addExcludedFields(Dummy.class, Arrays.asList("a", "b"));

        // -----------------------------------------------------------------
        // 2. Use reflection to obtain the internal map that stores the
        //    excluded fields.  The field name in the current json‑io source
        //    is "excludedFields".  If the implementation changes, the test
        //    will fail – which is appropriate because the contract of the
        //    public API is being verified.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(builder);

        // -----------------------------------------------------------------
        // 3. Verify that the map contains an entry for Dummy and that the
        //    set contains exactly the two field names we supplied.
        // -----------------------------------------------------------------
        assertNotNull("The excluded‑fields map must not be null", excludedMap);
        Set<String> dummySet = excludedMap.get(Dummy.class);
        assertNotNull("The map must contain an entry for Dummy.class", dummySet);
        assertEquals("Exactly two fields should be excluded for Dummy", 2, dummySet.size());
        assertTrue("Field 'a' must be excluded", dummySet.contains("a"));
        assertTrue("Field 'b' must be excluded", dummySet.contains("b"));

        // -----------------------------------------------------------------
        // 4. Add another collection of fields for the same class and verify
        //    that the new fields are merged (no duplicates, union of sets).
        // -----------------------------------------------------------------
        builder.addExcludedFields(Dummy.class, Collections.singletonList("c"));
        // Re‑read the map (the same reference is still valid)
        dummySet = excludedMap.get(Dummy.class);
        assertEquals("Three fields should now be excluded for Dummy", 3, dummySet.size());
        assertTrue("Field 'c' must be added to the excluded set", dummySet.contains("c"));
    }
}
