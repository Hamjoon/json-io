package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests the {@code hasId()} method of {@link JsonValue}.
 * The method should return {@code true} only when the internal {@code id}
 * field is greater than zero.
 */
public class JsonValue_hasId_17_SBDTest {

    @Test
    public void testHasId() throws Exception {
        // Create a JsonValue instance (the constructor sets id to -1)
        JsonValue jsonValue = new JsonValue(null);

        // Access the private 'id' field via reflection so we can manipulate it.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // 1. Default state: id == -1 → hasId() should be false.
        assertThat("Default id (-1) should not be considered a valid id", jsonValue.hasId(),
                Matchers.is(false));

        // 2. Explicitly set id to 0 → still false.
        idField.setLong(jsonValue, 0L);
        assertThat("Id 0 is not a valid id", jsonValue.hasId(),
                Matchers.is(false));

        // 3. Set id to a positive value (1) → true.
        idField.setLong(jsonValue, 1L);
        assertThat("Id 1 is a valid id", jsonValue.hasId(),
                Matchers.is(true));

        // 4. Set id to a larger positive value → true.
        idField.setLong(jsonValue, 12345L);
        assertThat("Any positive id should be considered valid", jsonValue.hasId(),
                Matchers.is(true));
    }
}
