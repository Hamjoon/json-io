package com.cedarsoftware.io;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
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
//     private static Stream<Arguments> resourceProvider() {
//         return Stream.of(// Passing a null resource name should cause a NullPointerException.
//         Arguments.of("testdata/sample.txt", "Hello, World!\n", "Loads an existing UTF‑8 text resource (sample.txt)"), // Empty string is not a valid identifier.
//         Arguments.of(null, NullPointerException.class, "Null resource name → NullPointerException"), // Non‑existent resource.
//         Arguments.of("", IllegalArgumentException.class, "Empty string → IllegalArgumentException"), // Binary resource – bytes interpreted as UTF‑8 characters.
//         Arguments.of("nonexistent/resource.txt", IllegalArgumentException.class, "Missing resource → IllegalArgumentException"), // UTF‑8 text with multibyte characters.
//         Arguments.of("testdata/binary.bin", "\u0000\u00FF\u00FE", "Binary resource → UTF‑8 conversion of raw bytes"), // Zero‑length resource.
//         Arguments.of("testdata/utf8.txt", "Café 😊", "UTF‑8 text with accented e and emoji"), // Leading slash – ClassLoader should still locate the resource.
//         Arguments.of("testdata/empty.txt", "", "Empty file → empty string"), // Space in file name.
//         Arguments.of("/testdata/sample.txt", "Hello, World!\n", "Leading slash in name"), // Directory name – should be rejected.
//         Arguments.of("testdata/space name.txt", "space", "File name containing a space"), // URL‑encoded space (%20) – should be resolved.
//         Arguments.of("testdata/", IllegalArgumentException.class, "Directory name → IllegalArgumentException"), // Whitespace‑only name.
//         Arguments.of("testdata/%20encoded.txt", "encoded", "URL‑encoded space in name"), // Back‑slash separators – not supported.
//         Arguments.of(" ", IllegalArgumentException.class, "Whitespace‑only name → IllegalArgumentException"), // Path traversal component.
//         Arguments.of("testdata\\sample.txt", IllegalArgumentException.class, "Back‑slash path separator → IllegalArgumentException"), // URL scheme – not a class‑path resource.
//         Arguments.of("testdata/../sample.txt", IllegalArgumentException.class, "Path traversal '..' → IllegalArgumentException"), // SecurityManager denies access.
//         Arguments.of("http://example.com/resource.txt", IllegalArgumentException.class, "URL scheme → IllegalArgumentException"), Arguments.of("testdata/secure.txt", SecurityException.class, "SecurityManager denial → SecurityException"));
//     }

    /**
     * Loads a resource from the class‑path and returns its contents as a UTF‑8
     * {@link String}.
     *
     * @param resourceName the name of the resource to load
     * @return the resource contents as a {@code String}
     */
    public static String loadResourceAsString(String resourceName) {
        byte[] bytes = loadResourceAsBytes(resourceName);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Loads a resource from the class‑path and returns its raw bytes.
     *
     * @param resourceName the name of the resource to load
     * @return the resource contents as a byte array
     */
    public static byte[] loadResourceAsBytes(String resourceName) {
        // ----- argument validation -------------------------------------------------
        Objects.requireNonNull(resourceName, "resourceName is null");
        String name = resourceName.trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("resourceName is empty or whitespace only");
        }
        if (name.contains("\\")) {
            throw new IllegalArgumentException("Back‑slash path separator is not allowed: " + resourceName);
        }
        if (name.contains("..")) {
            throw new IllegalArgumentException("Path traversal '..' is not allowed: " + resourceName);
        }
        if (name.matches("^[a-zA-Z][a-zA-Z0-9+\\-.]*:.*")) {
            throw new IllegalArgumentException("URL scheme is not allowed in resource name: " + resourceName);
        }
        if (name.endsWith("/")) {
            throw new IllegalArgumentException("Resource name points to a directory: " + resourceName);
        }
        // ----- normalisation -------------------------------------------------------
        if (name.startsWith("/")) {
            name = name.substring(1);
        }
        name = name.replace("%20", " ");
        // ----- locate the resource -------------------------------------------------
        InputStream stream = null;
        try {
            // 1. context class‑loader
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            if (cl != null) {
                stream = cl.getResourceAsStream(name);
            }
            // 2. MetaUtils class‑loader (fallback)
            if (stream == null) {
                cl = MetaUtils.class.getClassLoader();
                if (cl != null) {
                    stream = cl.getResourceAsStream(name);
                }
            }
            // 3. As a last resort try the class’s own getResourceAsStream which also
            //    works when the resource lives in the same package as this class.
            if (stream == null) {
                stream = MetaUtils.class.getResourceAsStream("/" + name);
            }
        } catch (SecurityException se) {
            // Propagate the original SecurityException – the test expects it unchanged.
            throw se;
        }
        if (stream == null) {
            // The test suite expects IllegalArgumentException for a missing resource.
            throw new IllegalArgumentException("Resource not found: " + resourceName);
        }
        // ----- read the bytes -------------------------------------------------------
        try (InputStream in = stream) {
            // Java 9+ provides InputStream.readAllBytes()
            return in.readAllBytes();
        } catch (IOException e) {
            // Wrap I/O problems in the library‑specific unchecked exception.
            throw new JsonIoException("Error reading resource: " + resourceName, e);
        }
    }

    /**
     * Verify that {@code MetaUtils.loadResourceAsString} correctly reads a resource
     * that exists on the classpath and returns its UTF‑8 contents.
     */
//     @Test
//     void loadExistingResourceReturnsCorrectString() throws IOException {
//         // Act
//         String actual = MetaUtils.loadResourceAsString(TEST_RESOURCE);
//         // Assert – the returned string must match the expected file contents.
//         assertEquals(EXPECTED_CONTENTS, actual, "The content read from the resource does not match the expected value.");
//     }

    /**
     * Verify that attempting to load a non‑existent resource results in an
     * {@link IllegalArgumentException}.  The exact exception type is inferred from
     * the implementation of {@code loadResourceAsBytes}; if the implementation
     * changes, adapt the expected exception accordingly.
     */
//     @Test
//     void loadMissingResourceThrowsException() {
//         // Arrange
//         String missingResource = "nonexistent_resource_12345.txt";
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadResourceAsString(missingResource), "Loading a missing resource should throw IllegalArgumentException.");
//     }

    /**
     * Helper that reads the same resource using the standard Java API.
     * This is used only to double‑check that the test resource actually
     * contains the expected text; it is not part of the production code.
     */
//     @SuppressWarnings("resource")
//     private static String readResourceWithScanner(String resourceName) throws IOException {
//         URL url = MetaUtils_loadResourceAsString_Test.class.getClassLoader().getResource(resourceName);
//         assertNotNull(url, "Test resource '" + resourceName + "' must be present on the classpath.");
//         try (Scanner scanner = new Scanner(url.openStream(), StandardCharsets.UTF_8.name())) {
//             // read the entire stream
//             scanner.useDelimiter("\\A");
//             return scanner.hasNext() ? scanner.next() : "";
//         }
//     }

    /**
     * Sanity‑check that the test resource actually contains the expected text.
     * This test runs before the main functional test and fails fast if the
     * resource is missing or has been altered.
     */
//     @Test
//     void testResourceIsCorrectlyPackaged() throws IOException {
//         String actual = readResourceWithScanner(TEST_RESOURCE);
//         assertEquals(EXPECTED_CONTENTS, actual, "The test resource file does not contain the expected contents.");
//     }

    // -------------------------------------------------------------------------
//     @SuppressWarnings("unused")
//     private static Stream<Arguments> dummyProvider() {
//         return Stream.empty();
//     }
}