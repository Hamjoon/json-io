package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code JsonIo.toJava(String, ReadOptions)} method.
 */
public class JsonIo_toJava_3_STest {

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1) Simple round‑trip: serialize a Map and deserialize it using an
        //    explicit ReadOptions instance.
        // -----------------------------------------------------------------
        Map<String, Integer> original = new HashMap<>();
        original.put("one", 1);
        original.put("two", 2);

        // JsonIo requires a WriteOptions instance for serialization.
        WriteOptions writeOpts = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOpts);

        // Default read options (class loading allowed).
        ReadOptions opts = new ReadOptionsBuilder().build();

        Object deserialized = JsonIo.toJava(json, opts);
        assertTrue("Result should be a Map", deserialized instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Integer> result = (Map<String, Integer>) deserialized;
        assertEquals("Deserialized map must equal the original", original, result);

        // -----------------------------------------------------------------
        // 2) Verify that disabling class loading causes an exception when the
        //    payload contains a @type that cannot be resolved.
        // -----------------------------------------------------------------
        String badJson = "{\"@type\":\"com.nonexistent.Foo\",\"value\":123}";
        ReadOptions noClassLoad = new ReadOptionsBuilder()
                .allowClassLoading(false)
                .build();

        try {
            JsonIo.toJava(badJson, noClassLoad);
            fail("Expected an exception because class loading is disabled");
        } catch (Exception e) {
            // JsonIo throws IllegalArgumentException (or a subclass) when it cannot
            // resolve the @type while class loading is prohibited.
            assertThat(e.getMessage(),
                    Matchers.containsString("Class loading is not allowed"));
        }
    }
}
