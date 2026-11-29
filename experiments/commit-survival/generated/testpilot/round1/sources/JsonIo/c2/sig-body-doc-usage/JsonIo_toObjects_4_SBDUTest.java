package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@code JsonIo.toObjects(InputStream, ReadOptions, Class<T>)} method.
 */
public class JsonIo_toObjects_4_SBDUTest {

    /** Simple POJO used for (de)serialization. */
    public static class Employee {
        public String name;
        public int id;

        // No‑arg constructor required for JsonIo
        public Employee() { }

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare JSON that includes the @type meta‑property so that
        //    JsonIo knows which class to instantiate.
        // ------------------------------------------------------------
        String json = "{\"@type\":\"" + Employee.class.getName() + "\"," +
                      "\"name\":\"Alice\",\"id\":123}";

        // ------------------------------------------------------------
        // 2. Create a spy around a real InputStream so we can verify that
        //    JsonIo closes the stream when the default ReadOptions are used.
        // ------------------------------------------------------------
        InputStream real = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        InputStream spy = Mockito.spy(real);

        // ------------------------------------------------------------
        // 3. Use the default ReadOptions (closeStream == true) and invoke
        //    the method under test.
        // ------------------------------------------------------------
        ReadOptions options = new ReadOptionsBuilder().build(); // defaults, closeStream = true
        Employee result = JsonIo.toObjects(spy, options, Employee.class);

        // ------------------------------------------------------------
        // 4. Verify the deserialized object.
        // ------------------------------------------------------------
        assertNotNull("Resulting Employee should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(123, result.id);

        // ------------------------------------------------------------
        // 5. Verify that the InputStream was closed exactly once.
        // ------------------------------------------------------------
        verify(spy, times(1)).close();
    }
}
