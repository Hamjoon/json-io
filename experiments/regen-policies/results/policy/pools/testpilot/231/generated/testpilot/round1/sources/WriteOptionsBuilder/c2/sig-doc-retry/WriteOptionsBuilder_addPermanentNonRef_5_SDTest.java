package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonRef(Class)}.
 */
public class WriteOptionsBuilder_addPermanentNonRef_5_SDTest {

    // Simple immutable class used for the test
    public static class SimpleBean {
        public int value = 42;
        public SimpleBean() {}
    }

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Ensure the class is not already registered
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentNonRefClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(null);
        permanentSet.remove(SimpleBean.class); // clean any prior state

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(SimpleBean.class);

        // Verify that the class was added to the internal permanent set
        assertTrue("SimpleBean should be in permanentNonRefClasses set",
                permanentSet.contains(SimpleBean.class));

        // Serialize an instance of the class and verify no @id/@ref appear
        SimpleBean bean = new SimpleBean();
        // Use the overload that accepts WriteOptions (the default options are sufficient)
        String json = JsonWriter.objectToJson(bean, new WriteOptionsBuilder().build());
        assertThat("JSON output should not contain reference metadata", json,
                not(containsString("@id")));
        assertThat("JSON output should not contain reference metadata", json,
                not(containsString("@ref")));

        // Clean up: remove the class from the permanent set to avoid side‑effects for other tests
        permanentSet.remove(SimpleBean.class);
    }
}
