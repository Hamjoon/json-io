package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Map;
import java.lang.reflect.Field;

public class JsonObject_containsKey_22_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // --------------------------------------------------------------------
        // 1. Test the branch where the internal 'keys' array is present.
        // --------------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();                     // assume public no‑arg ctor
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        // keys array contains a String, an Integer and a null entry
        Object[] keys = new Object[] { "alpha", 42, null };
        keysField.set(jsonObject, keys);

        // When the key is present in the keys array
        assertTrue("Should find existing key in keys array", jsonObject.containsKey("alpha"));
        // When the key is not present in the keys array
        assertFalse("Should not find missing key in keys array", jsonObject.containsKey("beta"));
        // Null key should be found because the array contains a null entry
        assertTrue("Should find null key in keys array", jsonObject.containsKey(null));

        // --------------------------------------------------------------------
        // 2. Test the branch where 'keys' is null and the call is delegated to jsonStore.
        // --------------------------------------------------------------------
        // Set keys to null to force delegation
        keysField.set(jsonObject, null);

        // Mock the internal jsonStore map
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStore = Mockito.mock(Map.class);
        Mockito.when(mockStore.containsKey("storeKey")).thenReturn(true);
        Mockito.when(mockStore.containsKey("missingKey")).thenReturn(false);
        Mockito.when(mockStore.containsKey(null)).thenReturn(false);

        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, mockStore);

        // Delegated to jsonStore – present key
        assertTrue("Should delegate to jsonStore and find present key", jsonObject.containsKey("storeKey"));
        // Delegated to jsonStore – absent key
        assertFalse("Should delegate to jsonStore and not find missing key", jsonObject.containsKey("missingKey"));
        // Delegated to jsonStore – null key (store returns false)
        assertFalse("Should delegate to jsonStore and correctly handle null key", jsonObject.containsKey(null));
    }
}
