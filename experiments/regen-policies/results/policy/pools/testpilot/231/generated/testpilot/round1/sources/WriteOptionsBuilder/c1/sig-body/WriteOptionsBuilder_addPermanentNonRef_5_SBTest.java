package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBTest {

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Arrange: pick a class to add
        Class<?> testClass = String.class;

        // Act: invoke the static method under test
        WriteOptionsBuilder.addPermanentNonRef(testClass);

        // Use reflection to obtain the internal set that stores permanent non‑ref classes
        Field baseNonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Assert: the set contains the class we added
        assertTrue("BASE_NON_REFS should contain the class added via addPermanentNonRef",
                baseNonRefs.contains(testClass));

        // Cleanup: remove the class to avoid side‑effects for other tests
        baseNonRefs.remove(testClass);
    }
}
