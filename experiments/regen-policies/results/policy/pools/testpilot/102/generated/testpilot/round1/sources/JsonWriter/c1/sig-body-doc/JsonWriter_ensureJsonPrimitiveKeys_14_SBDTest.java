package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class JsonWriter_ensureJsonPrimitiveKeys_14_SBDTest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Case 1: All keys are Strings -> should return true
        Map<String, Object> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", "second");
        assertTrue("Map with only String keys should be considered primitive",
                JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // Case 2: Contains a non‑String key -> should return false
        Map<Object, Object> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("alpha", 100);
        mixedKeyMap.put(42, "answer"); // Integer key
        assertFalse("Map containing a non‑String key should not be considered primitive",
                JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));
    }
}
