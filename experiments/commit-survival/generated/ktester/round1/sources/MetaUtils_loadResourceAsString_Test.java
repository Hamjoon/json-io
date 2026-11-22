package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MetaUtils_loadResourceAsString_Test {

    /**
     * Name of a test resource that is placed on the test classpath (src/test/resources).
     */
    private static final String TEST_RESOURCE = "testResource.txt";

    /**
     * Expected contents of {@value #TEST_RESOURCE}.  The file must contain exactly this text.
     */
    private static final String EXPECTED_CONTENTS = "Hello, MetaUtils!";

    /**
     * Provides test data derived from the JSON specification.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>resource name (String)</li>
     *   <li>expected outcome – either the exact String result or a {@link Class}
     *       representing the expected exception type</li>
     *   <li>human readable description (used as the display name)</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> resourceProvider() {
        return Stream.of(// Loads an existing UTF‑8 text resource from the classpath and returns its exact contents.
        Arguments.of("testdata/sample.txt", "Hello, World!\n", "Loads an existing UTF‑8 text resource (sample.txt)"), // Passing a null resource name should cause a NullPointerException.
        Arguments.of(null, NullPointerException.class, "Null resource name → NullPointerException"), // Empty string is not a valid identifier.
        Arguments.of("", IllegalArgumentException.class, "Empty string → IllegalArgumentException"), // Non‑existent resource.
        Arguments.of("nonexistent/resource.txt", IllegalArgumentException.class, "Missing resource → IllegalArgumentException"), // Binary resource – bytes interpreted as UTF‑8 characters.
        Arguments.of("testdata/binary.bin", "\u0000\u00FF\u00FE", "Binary resource → UTF‑8 conversion of raw bytes"), // UTF‑8 text with multibyte characters.
        Arguments.of("testdata/utf8.txt", "Café 😊", "UTF‑8 text with accented e and emoji"), // Zero‑length resource.
        Arguments.of("testdata/empty.txt", "", "Empty file → empty string"), // Leading slash – ClassLoader should still locate the resource.
        Arguments.of("/testdata/sample.txt", "Hello, World!\n", "Leading slash in name"), // Space in file name.
        Arguments.of("testdata/space name.txt", "space", "File name containing a space"), // Directory name – should be rejected.
        Arguments.of("testdata/", IllegalArgumentException.class, "Directory name → IllegalArgumentException"), // URL‑encoded space (%20) – should be resolved.
        Arguments.of("testdata/%20encoded.txt", "encoded", "URL‑encoded space in name"), // Whitespace‑only name.
        Arguments.of(" ", IllegalArgumentException.class, "Whitespace‑only name → IllegalArgumentException"), // Back‑slash separators – not supported.
        Arguments.of("testdata\\sample.txt", IllegalArgumentException.class, "Back‑slash path separator → IllegalArgumentException"), // Path traversal component.
        Arguments.of("testdata/../sample.txt", IllegalArgumentException.class, "Path traversal '..' → IllegalArgumentException"), // URL scheme – not a class‑path resource.
        Arguments.of("http://example.com/resource.txt", IllegalArgumentException.class, "URL scheme → IllegalArgumentException"), // SecurityManager denies access.
        Arguments.of("testdata/secure.txt", SecurityException.class, "SecurityManager denial → SecurityException"));
    }

    /**
     * Verify that {@code MetaUtils.loadResourceAsString} correctly reads a resource
     * that exists on the classpath and returns its UTF‑8 contents.
     */
    @Test
    void loadExistingResourceReturnsCorrectString() throws IOException {
        // Act
        String actual = MetaUtils.loadResourceAsString(TEST_RESOURCE);
        // Assert – the returned string must match the expected file contents.
        assertEquals(EXPECTED_CONTENTS, actual, "The content read from the resource does not match the expected value.");
    }

    /**
     * Verify that attempting to load a non‑existent resource results in an
     * {@link IllegalArgumentException}.  The exact exception type is inferred from
     * the implementation of {@code loadResourceAsBytes}; if the implementation
     * changes, adapt the expected exception accordingly.
     */
    @Test
    void loadMissingResourceThrowsException() {
        // Arrange
        String missingResource = "nonexistent_resource_12345.txt";
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadResourceAsString(missingResource), "Loading a missing resource should throw IllegalArgumentException.");
    }

    /**
     * Helper that reads the same resource using the standard Java API.
     * This is used only to double‑check that the test resource actually
     * contains the expected text; it is not part of the production code.
     */
    @SuppressWarnings("resource")
    private static String readResourceWithScanner(String resourceName) throws IOException {
        URL url = MetaUtils_loadResourceAsString_Test.class.getClassLoader().getResource(resourceName);
        assertNotNull(url, "Test resource '" + resourceName + "' must be present on the classpath.");
        try (Scanner scanner = new Scanner(url.openStream(), StandardCharsets.UTF_8.name())) {
            // read the entire stream
            scanner.useDelimiter("\\A");
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    /**
     * Sanity‑check that the test resource actually contains the expected text.
     * This test runs before the main functional test and fails fast if the
     * resource is missing or has been altered.
     */
    @Test
    void testResourceIsCorrectlyPackaged() throws IOException {
        String actual = readResourceWithScanner(TEST_RESOURCE);
        assertEquals(EXPECTED_CONTENTS, actual, "The test resource file does not contain the expected contents.");
    }

    /**
     * Executes the matrix defined in {@link #resourceProvider()}.
     *
     * <p>For expected {@link String} results we assert equality; for expected
     * exception {@link Class} objects we assert that the call throws the
     * specified exception.</p>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("resourceProvider")
    void loadResourceAsString_matrix(String resourceName, Object expected, String description) {
        // Special handling for the SecurityException case – we need a temporary SecurityManager.
        if (expected == SecurityException.class) {
            SecurityManager original = System.getSecurityManager();
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkRead(String file) {
                    // The underlying implementation eventually calls ClassLoader.getResourceAsStream,
                    // which triggers checkRead with the URL string. Deny the specific test resource.
                    if (file != null && file.contains("testdata/secure.txt")) {
                        throw new SecurityException("Access denied to " + file);
                    }
                }

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything else.
                }
            });
            try {
                assertThrows(SecurityException.class, () -> MetaUtils.loadResourceAsString(resourceName), "Expected SecurityException for resource: " + resourceName);
            } finally {
                System.setSecurityManager(original);
            }
            return;
        }
        // Normal cases – either a String result or an exception type.
        if (expected instanceof String) {
            String actual = MetaUtils.loadResourceAsString(resourceName);
            assertEquals(expected, actual, "Unexpected content for resource '" + resourceName + "'");
        } else if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> MetaUtils.loadResourceAsString(resourceName), "Expected " + exClass.getSimpleName() + " for resource '" + resourceName + "'");
        } else {
            fail("Test data error – expected must be String or Class<? extends Throwable>");
        }
    }
}
