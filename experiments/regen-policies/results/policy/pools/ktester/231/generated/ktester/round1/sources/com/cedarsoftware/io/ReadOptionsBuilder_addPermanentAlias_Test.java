import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentAlias_Test {

    /**
     * Alias used for the test – must be unique to avoid clashes with other tests.
     */
    private static final String TEST_ALIAS = "TestAliasForPermanent";

    class AnotherSourceClass {
    }

    /**
     * Simple class used as the source for the generic test.
     */
    private static class TestSourceClass {
    }

    private static class ArgumentsHolder {

        final Class<?> sourceClass;

        final String alias;

        ArgumentsHolder(Class<?> sourceClass, String alias) {
            this.sourceClass = sourceClass;
            this.alias = alias;
        }
    }

//     class AnotherSourceClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test by removing any lingering alias that might
        // have been left by a previous execution (e.g. when tests are run in a forked JVM).
//         ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(TEST_ALIAS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the static map again to avoid side effects between tests.
        clearBaseAliasMappings();
//         ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(TEST_ALIAS);
    }

    /**
     * Helper that clears the static {@code BASE_ALIAS_MAPPINGS} map via reflection.
     */
//     private static void clearBaseAliasMappings() {
//         try {
//             Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
//             f.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map<String, String> map = (Map<String, String>) f.get(null);
//             map.clear();
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    private static Stream<ArgumentsHolder> standardAndFirstInsertionProvider() {
        return Stream.of(new ArgumentsHolder(String.class, "StringAlias"), new ArgumentsHolder(Integer.class, "IntAliasV1"));
    }

//     @Test
//     void testAddPermanentAlias_isVisibleInNewReadOptions() {
//         // Verify that the alias is not present before we add it.
//         ReadOptions before = new ReadOptionsBuilder().build();
//         assertFalse(before.isAlias(TEST_ALIAS), "Alias should not be present before calling addPermanentAlias");
//         // Add the permanent alias.
//         ReadOptionsBuilder.addPermanentAlias(TestSourceClass.class, TEST_ALIAS);
//         // Build a fresh ReadOptions instance – the constructor copies the static map.
//         ReadOptions after = new ReadOptionsBuilder().build();
//         // The alias should now be recognised.
//         assertTrue(after.isAlias(TEST_ALIAS), "Alias should be recognised after calling addPermanentAlias");
//         // The mapping should resolve to the fully‑qualified class name of TestSourceClass.
//         assertEquals(TestSourceClass.class.getName(), after.getAlias(TEST_ALIAS), "Alias should map to the source class name");
//     }

//     @Test
//     void testAddPermanentAlias_overwritesExistingAlias() {
//         // First alias registration.
//         ReadOptionsBuilder.addPermanentAlias(TestSourceClass.class, TEST_ALIAS);
//         ReadOptions first = new ReadOptionsBuilder().build();
//         assertEquals(TestSourceClass.class.getName(), first.getAlias(TEST_ALIAS));
//         // Register a different class with the same alias.
//         class AnotherSourceClass {
//         }
//         ReadOptionsBuilder.addPermanentAlias(AnotherSourceClass.class, TEST_ALIAS);
//         ReadOptions second = new ReadOptionsBuilder().build();
//         // The alias should now point to the second class.
//         assertEquals(AnotherSourceClass.class.getName(), second.getAlias(TEST_ALIAS));
//     }

//     @Test
//     void testAddPermanentAlias_nullArguments() {
//         // Null class argument – should throw a NullPointerException.
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentAlias(null, TEST_ALIAS));
//         // Null alias argument – should also throw a NullPointerException.
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentAlias(TestSourceClass.class, null));
//     }

    /**
     * Helper that returns the current content of {@code BASE_ALIAS_MAPPINGS}.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, String> getBaseAliasMappings() {
//         try {
//             Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
//             f.setAccessible(true);
//             return (Map<String, String>) f.get(null);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    @ParameterizedTest
    @MethodSource("standardAndFirstInsertionProvider")
    void testAddPermanentAlias_standardAndFirstInsertion(ArgumentsHolder args) {
        // GIVEN – a clean state (handled by @BeforeEach)
        // WHEN
//         ReadOptionsBuilder.addPermanentAlias(args.sourceClass, args.alias);
        // THEN – the static map contains the expected entry
        Map<String, String> map = getBaseAliasMappings();
        assertEquals(args.alias, map.get(args.sourceClass.getName()), "BASE_ALIAS_MAPPINGS should contain the alias for class " + args.sourceClass.getName());
        // AND – a newly built ReadOptions instance recognises the alias
//         ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isAlias(args.alias), "ReadOptions should report the alias as known");
        assertEquals(args.sourceClass.getName(), options.getAlias(args.alias), "Alias should resolve to the fully‑qualified class name");
    }

//     @Test
//     void testAddPermanentAlias_overrideExistingAlias() {
//         // First registration
//         ReadOptionsBuilder.addPermanentAlias(Integer.class, "IntAliasV1");
//         assertEquals("IntAliasV1", getBaseAliasMappings().get(Integer.class.getName()));
//         // Override with a new alias
//         ReadOptionsBuilder.addPermanentAlias(Integer.class, "IntAliasV2");
//         assertEquals("IntAliasV2", getBaseAliasMappings().get(Integer.class.getName()));
//         // Verify the new alias is the one visible in ReadOptions
//         ReadOptions options = new ReadOptionsBuilder().build();
//         assertTrue(options.isAlias("IntAliasV2"));
//         assertFalse(options.isAlias("IntAliasV1"));
//         assertEquals(Integer.class.getName(), options.getAlias("IntAliasV2"));
//     }

//     @Test
//     void testAddPermanentAlias_emptyStringAlias() {
//         ReadOptionsBuilder.addPermanentAlias(Float.class, "");
//         Map<String, String> map = getBaseAliasMappings();
//         assertTrue(map.containsKey(Float.class.getName()));
//         assertEquals("", map.get(Float.class.getName()), "Empty string alias must be stored as‑is");
//         ReadOptions options = new ReadOptionsBuilder().build();
//         assertTrue(options.isAlias(""), "ReadOptions should recognise the empty‑string alias");
//         assertEquals(Float.class.getName(), options.getAlias(""));
//     }

//     @Test
//     void testAddPermanentAlias_nullAlias_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentAlias(Double.class, null), "Adding a null alias should throw NullPointerException");
//     }

//     @Test
//     void testAddPermanentAlias_nullSourceClass_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentAlias(null, "NullClassAlias"), "Calling addPermanentAlias with a null sourceClass should throw NullPointerException");
//     }
}