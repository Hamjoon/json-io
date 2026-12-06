package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code getObjVisited()} method of {@link JsonWriter}.
 * The test uses reflection to instantiate {@code JsonWriter} and to invoke the
 * protected method. It verifies that the visited‑object map is initially empty,
 * and that after writing the root object the map contains an entry for the
 * root with a non‑negative identity value.
 */
public class JsonWriter_getObjVisited_2_STest {

    @Test
    public void testGetObjVisited() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a simple root object – using a distinct instance makes the map entry obvious
        Object root = new Object();

        // obtain the (non‑public) JsonWriter constructor that matches the library's signature
        Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor(
                Object.class, java.io.Writer.class,
                boolean.class, boolean.class, boolean.class,
                boolean.class, boolean.class, boolean.class);
        ctor.setAccessible(true);

        // create the writer with a dummy StringWriter; all boolean flags are false
        JsonWriter writer = ctor.newInstance(root, new StringWriter(),
                false, false, false, false, false, false);

        // obtain the protected getObjVisited() method
        Method getObjVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getObjVisited.setAccessible(true);

        // ----- act & assert (pre‑write) ---------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Long> visitedBefore = (Map<Object, Long>) getObjVisited.invoke(writer);
        assertNotNull("Visited map should never be null", visitedBefore);
        assertTrue("Visited map should be empty before any write", visitedBefore.isEmpty());

        // ----- act (write root) -----------------------------------------------
        // JsonWriter writes the supplied root via the protected writeRoot() method
        Method writeRoot = JsonWriter.class.getDeclaredMethod("writeRoot");
        writeRoot.setAccessible(true);
        writeRoot.invoke(writer);

        // ----- assert (post‑write) ---------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Long> visitedAfter = (Map<Object, Long>) getObjVisited.invoke(writer);
        assertNotNull("Visited map should still be non‑null after write", visitedAfter);
        assertFalse("Visited map should contain entries after writing the root", visitedAfter.isEmpty());

        // the root object must be present with a non‑negative identity value
        assertTrue("Visited map must contain the root object", visitedAfter.containsKey(root));
        Long id = visitedAfter.get(root);
        assertNotNull("Identity value for root must not be null", id);
        assertThat("Identity value should be non‑negative", id, Matchers.greaterThanOrEqualTo(0L));
    }
}
