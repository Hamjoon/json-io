package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#loadResourceAsString(String)}.
 */
public class MetaUtils_loadResourceAsString_24_STest {

    @Test
    public void testLoadResourceAsString() {
        // -----------------------------------------------------------------
        // Positive case: load a known class file as a resource.
        // The class file is binary, but the method returns a String with the
        // raw bytes interpreted as UTF‑8 (or the platform default charset).  The
        // exact content is not important – we only need to verify that something
        // was read and that the result is non‑empty.
        // -----------------------------------------------------------------
        String classResource = MetaUtils.class.getName().replace('.', '/') + ".class";
        String classContent = MetaUtils.loadResourceAsString(classResource);
        assertNotNull("Resource should be found for " + classResource, classContent);
        assertThat("Loaded class resource should not be empty", classContent.length(),
                Matchers.greaterThan(0));

        // -----------------------------------------------------------------
        // Negative case: request a resource that does not exist.
        // The contract of loadResourceAsString is to throw a JsonIoException
        // when the resource cannot be located.
        // -----------------------------------------------------------------
        String missingResource = "this/does/not/exist/NoSuchFile.txt";
        assertThrows("Missing resource should cause JsonIoException",
                JsonIoException.class,
                () -> MetaUtils.loadResourceAsString(missingResource));
    }
}
