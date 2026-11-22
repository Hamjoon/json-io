package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentAlias_Test{

    /** Holds a reference to the private static map inside {@link ReadOptionsBuilder}. */
    private static Map<String, String> baseAliasMappings;

    /** Simple class used as a source type for the alias tests. */
    private static class DummyClass {}

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field BASE_ALIAS_MAPPINGS via reflection.
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        // The field is static, so the target instance is null.
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) field.get(null);
        baseAliasMappings = map;
        // Ensure a clean state before any test runs.
        baseAliasMappings.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up after all tests – leave the static map empty for other test suites.
        baseAliasMappings.clear();
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test setup required.
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove any entries added by a test to avoid cross‑test contamination.
        baseAliasMappings.clear();
    }

    @Test
    void addPermanentAlias_ShouldStoreMapping() {
        // GIVEN
        String expectedAlias = "MyAlias";

        // WHEN
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, expectedAlias);

        // THEN
        assertEquals(1, baseAliasMappings.size(),
                "BASE_ALIAS_MAPPINGS should contain exactly one entry after adding an alias.");
        assertTrue(baseAliasMappings.containsKey(DummyClass.class.getName()),
                "The map should contain the fully‑qualified class name as the key.");
        assertEquals(expectedAlias, baseAliasMappings.get(DummyClass.class.getName()),
                "The alias stored in the map should match the supplied alias.");
    }

    @Test
    void addPermanentAlias_WhenCalledMultipleTimes_UpdatesExistingEntry() {
        // GIVEN
        String firstAlias = "FirstAlias";
        String secondAlias = "SecondAlias";

        // WHEN – first insertion
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, firstAlias);
        // THEN
        assertEquals(firstAlias, baseAliasMappings.get(DummyClass.class.getName()),
                "Initial alias should be stored.");

        // WHEN – second insertion with the same class but a different alias
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, secondAlias);
        // THEN
        assertEquals(1, baseAliasMappings.size(),
                "Map size should remain 1 because the same class key is overwritten.");
        assertEquals(secondAlias, baseAliasMappings.get(DummyClass.class.getName()),
                "Alias should be updated to the most recent value.");
    }
}