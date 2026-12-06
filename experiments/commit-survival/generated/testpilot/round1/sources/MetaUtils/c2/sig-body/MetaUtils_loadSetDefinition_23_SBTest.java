package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.PrintWriter;
import java.net.URL;
import java.util.Iterator;
import java.util.Set;

/**
 * Tests for {@link MetaUtils#loadSetDefinition(String)}.
 */
public class MetaUtils_loadSetDefinition_23_SBTest {

    @Test
    public void testLoadSetDefinition() throws Exception {
        // -------------------------------------------------
        // 1) Create a temporary resource file on the classpath
        // -------------------------------------------------
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        URL rootUrl = cl.getResource("");
        assertNotNull("Unable to locate classpath root", rootUrl);
        File rootDir = new File(rootUrl.toURI());

        File tempFile = new File(rootDir, "tempSetDef.txt");
        try (PrintWriter pw = new PrintWriter(tempFile)) {
            pw.println("# this is a comment line");
            pw.println();                     // blank line
            pw.println("alpha");               // first entry
            pw.println("beta");                // second entry
            pw.println("alpha");               // duplicate – should be ignored
        }

        // -------------------------------------------------
        // 2) Invoke the method under test and verify result
        // -------------------------------------------------
        Set<String> result = MetaUtils.loadSetDefinition("tempSetDef.txt");
        assertEquals("Set should contain exactly two distinct entries", 2, result.size());

        Iterator<String> it = result.iterator();
        assertEquals("First element should be 'alpha' preserving insertion order", "alpha", it.next());
        assertEquals("Second element should be 'beta'", "beta", it.next());

        // -------------------------------------------------
        // 3) Verify that a missing resource triggers JsonIoException
        // -------------------------------------------------
        String missing = "nonexistent_file_12345.txt";
        try {
            MetaUtils.loadSetDefinition(missing);
            fail("Expected JsonIoException for missing resource");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Error reading in " + missing));
        } finally {
            // Clean up the temporary file
            assertTrue("Failed to delete temporary resource file", tempFile.delete());
        }
    }
}
