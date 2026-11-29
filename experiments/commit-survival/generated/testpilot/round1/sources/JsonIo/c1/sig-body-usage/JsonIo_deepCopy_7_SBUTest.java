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

        // 2) Deep copy a mutable object (Map) and verify independence
        Map<String, Object> original = new HashMap<>();
        original.put("name", "Alice");
        original.put("age", 30);
        List<String> tags = new ArrayList<>(Arrays.asList("engineer", "team-lead"));
        original.put("tags", tags);

        @SuppressWarnings("unchecked")
        Map<String, Object> copy = (Map<String, Object>) JsonIo.deepCopy(original, null, null);

        // The copy must be a different instance
        assertNotSame("The copy should be a different object", original, copy);
        // The content must be equal
        assertEquals("The copy should be equal in content to the original", original, copy);

        // Mutate the copy and ensure original is unchanged
        ((List<String>) copy.get("tags")).add("mentor");
        copy.put("age", 31);
        assertEquals("Original age must stay unchanged", 30, original.get("age"));
        assertEquals("Original tags list must stay unchanged size", 2, ((List<?>) original.get("tags")).size());
        assertFalse("Original tags must not contain the new element",
                ((List<?>) original.get("tags")).contains("mentor"));
    }
}
