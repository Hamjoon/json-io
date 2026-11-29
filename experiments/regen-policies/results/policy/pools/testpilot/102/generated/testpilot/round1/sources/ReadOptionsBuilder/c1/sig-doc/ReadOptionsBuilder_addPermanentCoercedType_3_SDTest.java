package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SDTest {

    // Dummy classes used only for this test
    private static class SourceDummy {}
    private static class DestinationDummy {}

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Ensure the permanent map does not already contain our test entry
        // (clean up any leftover from previous runs)
        removePermanentEntryIfExists(SourceDummy.class);

        // Add the permanent coercion
        ReadOptionsBuilder.addPermanentCoercedType(SourceDummy.class, DestinationDummy.class);

        // Build a fresh ReadOptionsBuilder – it should copy the permanent map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private instance map that holds the coerced types
        Field coercedField = ReadOptionsBuilder.class.getDeclaredField("coercedTypes");
        coercedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedField.get(builder);

        // Verify that the map now contains the entry we added
        assertTrue("Coerced map should contain the source class after permanent registration",
                coercedMap.containsKey(SourceDummy.class));
        assertEquals("Destination class should be the one we registered",
                DestinationDummy.class, coercedMap.get(SourceDummy.class));

        // Clean up – remove the permanent entry so other tests are not affected
        removePermanentEntryIfExists(SourceDummy.class);
    }

    /**
     * Helper that removes a permanent coercion entry if it exists.
     */
    private void removePermanentEntryIfExists(Class<?> source) throws Exception {
        Field permanentField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_COERCED_TYPES");
        permanentField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> permanentMap = (Map<Class<?>, Class<?>>) permanentField.get(null);
        permanentMap.remove(source);
    }
}
