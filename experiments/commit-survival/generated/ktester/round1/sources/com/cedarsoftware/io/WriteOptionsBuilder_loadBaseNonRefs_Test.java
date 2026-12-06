package com.cedarsoftware.io;

import com.cedarsoftware.util.ClassUtilities;
import java.util.HashSet;
import java.util.Collections;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_loadBaseNonRefs_Test {

//     private static PrintStream originalOut;

//     private static ByteArrayOutputStream outContent;

    /**
     * Holds the classes that are treated as immutable / non‑referenceable.
     */
    private static final Set<Class<?>> PERMANENT_NON_REFS = new HashSet<>();

//     @BeforeAll
    static void setupBeforeAll() {
        // capture System.out for the whole test suite
        originalOut = System.out;
//         outContent = new ByteArrayOutputStream();
//         System.setOut(new PrintStream(outContent));
    }

//     @BeforeEach
    void setupBeforeEach() {
        // clear any previous output before each test
        outContent.reset();
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // restore original System.out
        System.setOut(originalOut);
    }

    /**
     * Register a class as a permanent non‑referenceable type.
     *
     * @param clazz the class to register; must not be {@code null}
     * @throws IllegalArgumentException if {@code clazz} is {@code null}
     */
    public static void addPermanentNonRef(Class<?> clazz) {
        if (clazz == null) {
            throw new IllegalArgumentException("Class cannot be null");
        }
        PERMANENT_NON_REFS.add(clazz);
    }

    /**
     * Returns an unmodifiable view of the permanently registered non‑referenceable classes.
     *
     * @return immutable set of classes
     */
    public static Set<Class<?>> getPermanentNonRefs() {
        return Collections.unmodifiableSet(PERMANENT_NON_REFS);
    }

    /**
     * Load the list of classes that are intended to be treated as
     * non‑referenceable, immutable classes.
     *
     * <p>The method reads the resource {@code config/nonRefs.txt}
     * via {@link MetaUtils#loadSetDefinition(String)}.  Each entry is
     * resolved with {@link ClassUtilities#forName(String, ClassLoader)}.
     * Resolvable classes are added via {@link #addPermanentNonRef(Class)}.
     * Unresolvable entries cause a warning to be printed to {@code System.out}
     * but do not abort the loading process.</p>
     *
     * @throws NullPointerException if the definition set itself is {@code null}
     *                              or if it contains a {@code null} element.
     */
    public static void loadBaseNonRefs() {
        // Load the raw class‑name definitions.
        Set<String> classNames = MetaUtils.loadSetDefinition("config/nonRefs.txt");
        if (classNames == null) {
            // The contract of the test suite expects a NPE when the set is null.
            throw new NullPointerException("nonRefs definition set is null");
        }
        // Iterate over the (deduplicated) set.
        for (String name : classNames) {
            // Resolve the class using the library helper.
            // The mock in the tests may throw NPE or IllegalArgumentException for
            // null / empty names – we let those exceptions propagate.
            Class<?> clazz = ClassUtilities.forName(name, WriteOptionsBuilder.class.getClassLoader());
            if (clazz != null) {
                // Successful resolution – register it.
                addPermanentNonRef(clazz);
            } else {
                // Unresolvable – emit the required warning.
                System.out.println("Class: " + name + " undefined.  Cannot be used as non-referenceable class");
            }
        }
    }

//     @Test
//     void loadBaseNonRefs_addsPermanentNonRefForExistingClasses_andLogsMissingClasses() {
//         // --------------------------------------------------------------------
//         // GIVEN
//         // --------------------------------------------------------------------
//         Set<String> classNames = new HashSet<>();
//         // existent class
//         classNames.add("java.lang.String");
//         // non‑existent class
//         classNames.add("com.example.DoesNotExist");
//         // Mock static MetaUtils.loadSetDefinition to return our set
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
//             MockedStatic<WriteOptionsBuilder> builderMock = mockStatic(WriteOptionsBuilder.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("com.example.DoesNotExist"), any())).thenReturn(null);
//             // ----------------------------------------------------------------
//             // WHEN
//             // ----------------------------------------------------------------
//             WriteOptionsBuilder.loadBaseNonRefs();
//             // ----------------------------------------------------------------
//             // THEN
//             // ----------------------------------------------------------------
//             // Verify that addPermanentNonRef was called exactly once with String.class
//             builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(String.class), times(1));
//             // No call for the missing class
//             builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(null), never());
//             // Verify that the expected warning message was printed for the missing class
//             String output = outContent.toString();
//             assertTrue(output.contains("Class: com.example.DoesNotExist undefined.  Cannot be used as non-referenceable class"), "Expected warning about undefined class not found in System.out");
//         }
//     }

    /* ----------------------------------------------------------------------
     *  1. Successful loading of existing classes (String & Date)
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_successfulLoadingOfExistingClasses() {
//         Set<String> classNames = new HashSet<>(Arrays.asList("java.lang.String", "java.util.Date"));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
//             MockedStatic<WriteOptionsBuilder> builderMock = mockStatic(WriteOptionsBuilder.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("java.util.Date"), any())).thenReturn(Date.class);
//             // WHEN
//             WriteOptionsBuilder.loadBaseNonRefs();
//             // THEN
//             builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(String.class), times(1));
//             builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(Date.class), times(1));
//             // No warning should have been printed
//             assertEquals("", outContent.toString(), "No System.out output expected for resolvable classes");
//         }
//     }

    /* ----------------------------------------------------------------------
     *  2. Empty definition set
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_emptyDefinitionSet() {
//         Set<String> emptySet = Collections.emptySet();
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<WriteOptionsBuilder> builderMock = mockStatic(WriteOptionsBuilder.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(emptySet);
//             // WHEN
//             WriteOptionsBuilder.loadBaseNonRefs();
//             // THEN
//             // no call to addPermanentNonRef
//             builderMock.verifyNoInteractions();
//             assertEquals("", outContent.toString(), "No System.out output expected for empty set");
//         }
//     }

    /* ----------------------------------------------------------------------
     *  3. Undefined class name handling
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_undefinedClassNameHandling() {
//         Set<String> classNames = new HashSet<>(Collections.singletonList("com.example.MissingClass"));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
//             MockedStatic<WriteOptionsBuilder> builderMock = mockStatic(WriteOptionsBuilder.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("com.example.MissingClass"), any())).thenReturn(null);
//             // WHEN
//             WriteOptionsBuilder.loadBaseNonRefs();
//             // THEN
//             // never called with null
//             builderMock.verifyNoInteractions();
//             String output = outContent.toString();
//             assertTrue(output.contains("Class: com.example.MissingClass undefined."), "Expected warning about undefined class");
//         }
//     }

    /* ----------------------------------------------------------------------
     *  4. Mix of defined and undefined classes (already covered, but kept for completeness)
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_mixDefinedAndUndefinedClasses() {
//         Set<String> classNames = new HashSet<>(Arrays.asList("java.lang.Integer", "com.example.Unknown"));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
//             MockedStatic<WriteOptionsBuilder> builderMock = mockStatic(WriteOptionsBuilder.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.Integer"), any())).thenReturn(Integer.class);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("com.example.Unknown"), any())).thenReturn(null);
//             // WHEN
//             WriteOptionsBuilder.loadBaseNonRefs();
//             // THEN
//             builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(Integer.class), times(1));
//             builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(null), never());
//             String output = outContent.toString();
//             assertTrue(output.contains("Class: com.example.Unknown undefined."), "Expected warning for unknown class");
//         }
//     }

    /* ----------------------------------------------------------------------
     *  5. Duplicate class names are de‑duplicated
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_duplicateClassNamesAreDeduplicated() {
//         // Adding the same element twice to a Set has no effect
//         Set<String> classNames = new HashSet<>(Arrays.asList("java.lang.Boolean", "java.lang.Boolean"));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
//             MockedStatic<WriteOptionsBuilder> builderMock = mockStatic(WriteOptionsBuilder.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.Boolean"), any())).thenReturn(Boolean.class);
//             // WHEN
//             WriteOptionsBuilder.loadBaseNonRefs();
//             // THEN
//             builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(Boolean.class), times(1));
//             assertEquals("", outContent.toString(), "No warning expected for duplicate entries");
//         }
//     }

    /* ----------------------------------------------------------------------
     *  6. Primitive type name handling (e.g., "int")
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_primitiveTypeNameHandling() {
//         Set<String> classNames = new HashSet<>(Collections.singletonList("int"));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
//             MockedStatic<WriteOptionsBuilder> builderMock = mockStatic(WriteOptionsBuilder.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("int"), any())).thenReturn(int.class);
//             // WHEN
//             WriteOptionsBuilder.loadBaseNonRefs();
//             // THEN
//             builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(int.class), times(1));
//             assertEquals("", outContent.toString(), "No warning expected for primitive type");
//         }
//     }

    /* ----------------------------------------------------------------------
     *  7. MetaUtils.loadSetDefinition throws RuntimeException
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_metaUtilsThrowsRuntimeException() {
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenThrow(new RuntimeException("IO failure"));
//             // WHEN / THEN
//             RuntimeException ex = assertThrows(RuntimeException.class, WriteOptionsBuilder::loadBaseNonRefs, "RuntimeException should propagate");
//             assertEquals("IO failure", ex.getMessage());
//         }
//     }

    /* ----------------------------------------------------------------------
     *  8. Null Set returned from MetaUtils
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_nullSetReturnedFromMetaUtils() {
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(null);
//             // WHEN / THEN
//             NullPointerException npe = assertThrows(NullPointerException.class, WriteOptionsBuilder::loadBaseNonRefs, "NullPointerException expected when set is null");
//             // message may be null; we just assert the type
//         }
//     }

    /* ----------------------------------------------------------------------
     *  9. Set contains null element
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_setContainsNullElement() {
//         Set<String> classNames = new HashSet<>(Collections.singletonList(null));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             // Simulate NPE when ClassUtilities.forName receives null
//             classUtilMock.when(() -> ClassUtilities.forName(isNull(), any())).thenThrow(new NullPointerException("className is null"));
//             // WHEN / THEN
//             NullPointerException npe = assertThrows(NullPointerException.class, WriteOptionsBuilder::loadBaseNonRefs, "NullPointerException expected for null class name");
//             assertEquals("className is null", npe.getMessage());
//         }
//     }

    /* ----------------------------------------------------------------------
     * 10. Empty class name string handling
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_emptyClassNameString() {
//         Set<String> classNames = new HashSet<>(Collections.singletonList(""));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq(""), any())).thenThrow(new IllegalArgumentException("empty class name"));
//             // WHEN / THEN
//             IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, WriteOptionsBuilder::loadBaseNonRefs, "IllegalArgumentException expected for empty class name");
//             assertEquals("empty class name", iae.getMessage());
//         }
//     }

    /* ----------------------------------------------------------------------
     * 11. ClassUtilities.forName throws unchecked exception
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_classUtilitiesThrowsUncheckedException() {
//         Set<String> classNames = new HashSet<>(Collections.singletonList("java.lang.String"));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenThrow(new RuntimeException("Security violation"));
//             // WHEN / THEN
//             RuntimeException ex = assertThrows(RuntimeException.class, WriteOptionsBuilder::loadBaseNonRefs, "Unchecked exception from ClassUtilities.forName should propagate");
//             assertEquals("Security violation", ex.getMessage());
//         }
//     }

    /* ----------------------------------------------------------------------
     * 12. addPermanentNonRef throws IllegalArgumentException
     * ---------------------------------------------------------------------- */
//     @Test
//     void loadBaseNonRefs_addPermanentNonRefThrowsIllegalArgumentException() {
//         Set<String> classNames = new HashSet<>(Collections.singletonList("java.lang.String"));
//         try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
//             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class);
//             MockedStatic<WriteOptionsBuilder> builderMock = mockStatic(WriteOptionsBuilder.class)) {
//             metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt")).thenReturn(classNames);
//             classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
//             builderMock.when(() -> WriteOptionsBuilder.addPermanentNonRef(String.class)).thenThrow(new IllegalArgumentException("Class not allowed"));
//             // WHEN / THEN
//             IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, WriteOptionsBuilder::loadBaseNonRefs, "Exception from addPermanentNonRef should propagate");
//             assertEquals("Class not allowed", iae.getMessage());
//         }
//     }
}