package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.List;

public class JsonIo_toJava_3_SUTest {

    @Test
    public void testToJava() {
        // JSON containing simple fields and a list
        String json = "{\"name\":\"Alice\",\"age\":30,\"list\":[1,2,3]}";

        // Build default read options (no special features enabled)
        ReadOptions opts = new ReadOptionsBuilder().build();

        // Convert JSON to a generic Map using JsonIo
        Map<String, Object> result = JsonIo.toJava(json, opts).asClass(Map.class);

        // Verify simple scalar values
        assertEquals("Alice", result.get("name"));
        assertEquals(30, ((Number) result.get("age")).intValue());

        // Verify the list was deserialized correctly
        assertTrue(result.get("list") instanceof List);
        @SuppressWarnings("unchecked")
        List<Integer> list = (List<Integer>) result.get("list");
        assertThat(list, Matchers.contains(1, 2, 3));
    }
}
