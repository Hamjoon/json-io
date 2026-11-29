package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_STest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a fresh builder using the public constructor (the static builder() method
        // does not exist in the version of WriteOptionsBuilder that is on the class‑path).
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.removeAliasTypeNamesMatching("com\\.example\\..*");

        // Assert – the builder should be returned for fluent usage
        assertSame("Method should return the same builder instance", builder, returned);

        // Assert – locate the internal collection that stores the patterns.
        // The exact field name may differ between library versions, so we search for any
        // Collection<String> field that contains the supplied regex.
        Field matchingField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value instanceof Collection) {
                    @SuppressWarnings("unchecked")
                    Collection<String> coll = (Collection<String>) value;
                    if (coll.contains("com\\.example\\..*")) {
                        matchingField = f;
                        break;
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal pattern collection that stores the regex", matchingField);

        // Finally, double‑check that the collection is not null and really contains the pattern.
        Object fieldValue = matchingField.get(builder);
        assertNotNull("Internal pattern collection must not be null", fieldValue);
        assertTrue("Internal pattern collection must be a Collection", fieldValue instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<String> patterns = (Collection<String>) fieldValue;
        assertTrue("Pattern collection must contain the supplied regex", patterns.contains("com\\.example\\..*"));
    }
}
