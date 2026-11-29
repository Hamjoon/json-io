package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_rehashMaps_26_STest {

    @Test
    public void testRehashMaps() {
        // Prepare a JsonObject and the parallel key/value arrays
        JsonObject jsonObject = new JsonObject();
        Object[] keys   = new Object[] { "alpha", "beta", "gamma" };
        Object[] values = new Object[] { 42, "delta", null };

        // Invoke the method under test with useMapsLocal = false
        jsonObject.rehashMaps(false, keys, values);

        // Verify that the JsonObject now contains the expected entries
        assertEquals("Expected three entries after rehash", 3, jsonObject.size());
        assertEquals("Value for key 'alpha' should be 42", 42, jsonObject.get("alpha"));
        assertEquals("Value for key 'beta' should be 'delta'", "delta", jsonObject.get("beta"));
        assertNull("Value for key 'gamma' should be null", jsonObject.get("gamma"));

        // Invoke the same method with useMapsLocal = true and verify identical behaviour
        JsonObject jsonObjectLocal = new JsonObject();
        jsonObjectLocal.rehashMaps(true, keys, values);

        assertEquals("Expected three entries after rehash with useMapsLocal=true", 3, jsonObjectLocal.size());
        assertEquals("Value for key 'alpha' should be 42 (local)", 42, jsonObjectLocal.get("alpha"));
        assertEquals("Value for key 'beta' should be 'delta' (local)", "delta", jsonObjectLocal.get("beta"));
        assertNull("Value for key 'gamma' should be null (local)", jsonObjectLocal.get("gamma"));
    }
}
