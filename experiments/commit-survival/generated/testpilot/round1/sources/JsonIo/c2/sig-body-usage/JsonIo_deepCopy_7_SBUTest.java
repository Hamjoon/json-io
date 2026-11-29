package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SBUTest {

    @Test
    public void testDeepCopy() {
        // 1) Null source should return null
        assertNull("deepCopy(null) must return null", JsonIo.deepCopy(null, null, null));

        // 2) Deep copy a mutable structure and verify independence
        Map<String, Object> original = new HashMap<>();
        original.put("name", "Alice");
        original.put("age", 30);
        List<String> tags = new ArrayList<>(Arrays.asList("engineer", "team-lead"));
        original.put("tags", tags);

        @SuppressWarnings("unchecked")
        Map<String, Object> copy = (Map<String, Object>) JsonIo.deepCopy(original, null, null);

        // The copy must be equal in content
        assertEquals("Copy should be equal to original", original, copy);
        // But must be a different instance
        assertNotSame("Copy must be a different instance", original, copy);
        // Nested mutable objects must also be deep‑copied
        assertNotSame("Nested list must be a different instance", tags, copy.get("tags"));

        // Mutate the copy and ensure original is unchanged
        ((List<String>) copy.get("tags")).add("new-tag");
        ((Map<String, Object>) copy).put("age", 31);
        assertEquals("Original tags list size should remain unchanged", 2,
                ((List<String>) original.get("tags")).size());
        assertEquals("Original age should remain unchanged", 30, original.get("age"));
    }
}
