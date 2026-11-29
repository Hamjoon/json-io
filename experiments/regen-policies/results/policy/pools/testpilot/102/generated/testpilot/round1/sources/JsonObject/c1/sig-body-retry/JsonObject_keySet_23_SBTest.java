package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.Map;

/**
 * Tests for {@link JsonObject#keySet()}.
 */
public class JsonObject_keySet_23_SBTest {

    @Test
    public void testKeySet() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a JsonObject and inject a non‑null "keys" array.
        // -----------------------------------------------------------------
        JsonObject jsonObj = new JsonObject();

        // Use reflection to set the private "keys" field.
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObj, new Object[]{"alpha", "beta"});

        // Mock the internal jsonStore (a Map) – it should NOT be consulted
        // when the "keys" array is present.
        @SuppressWarnings("unchecked")
        Map<String, Object> mockStore = Mockito.mock(Map.class);
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObj, mockStore);

        // -----------------------------------------------------------------
        // Act – call keySet() while "keys" is non‑null.
        // -----------------------------------------------------------------
        Set<Object> resultWithKeys = jsonObj.keySet();

        // -----------------------------------------------------------------
        // Assert – result should reflect the "keys" array, not the mock store.
        // -----------------------------------------------------------------
        assertThat(resultWithKeys, Matchers.containsInAnyOrder("alpha", "beta"));
        assertEquals(2, resultWithKeys.size());

        // Verify that the mock store's keySet() was never invoked.
        Mockito.verify(mockStore, Mockito.never()).keySet();

        // -----------------------------------------------------------------
        // Arrange – now clear the "keys" array and configure the mock store.
        // -----------------------------------------------------------------
        keysField.set(jsonObj, null);

        // Reset interaction history *before* stubbing.
        Mockito.reset(mockStore);

        Set<String> storeKeys = new LinkedHashSet<>(Arrays.asList("gamma", "delta"));
        Mockito.when(mockStore.keySet()).thenReturn(storeKeys);

        // -----------------------------------------------------------------
        // Act – call keySet() when "keys" is null.
        // -----------------------------------------------------------------
        Set<Object> resultFromStore = jsonObj.keySet();

        // -----------------------------------------------------------------
        // Assert – result should be exactly the set returned by the mock store.
        // -----------------------------------------------------------------
        assertEquals(storeKeys, resultFromStore);
        Mockito.verify(mockStore, Mockito.times(1)).keySet();
    }
}
