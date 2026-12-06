package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code JsonObject#put(Object, Object)} method.
 * The test replaces the internal {@code jsonStore} map with a Mockito mock
 * to verify that the method delegates correctly and that the internal {@code hash}
 * field is cleared after the call.
 */
public class JsonObject_put_17_SBTest {

    @Test
    public void testPut() throws Exception {
        // Arrange: create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Use reflection to replace the private 'jsonStore' field with a mock Map
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStore = (Map<Object, Object>) Mockito.mock(Map.class);
        jsonStoreField.set(jsonObject, mockStore);

        // Also set the private 'hash' field to a non‑null Integer value so we can verify it is cleared
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(jsonObject, Integer.valueOf(123));   // any non‑null Integer works

        // Define test key/value and stub the mock's behavior
        Object testKey = "myKey";
        Object oldValue = "oldValue";
        Object newValue = "newValue";
        Mockito.when(mockStore.put(testKey, newValue)).thenReturn(oldValue);

        // Act: invoke the method under test
        Object returned = jsonObject.put(testKey, newValue);

        // Assert: the returned value should be the one supplied by the mock
        assertEquals("The put method should return the previous value from the underlying map",
                oldValue, returned);

        // Verify that the mock's put method was called exactly once with the correct arguments
        Mockito.verify(mockStore, Mockito.times(1)).put(testKey, newValue);

        // Verify that the internal 'hash' field has been cleared (set to null)
        Object hashAfter = hashField.get(jsonObject);
        assertNull("The 'hash' field should be cleared (set to null) after a put operation", hashAfter);
    }
}
