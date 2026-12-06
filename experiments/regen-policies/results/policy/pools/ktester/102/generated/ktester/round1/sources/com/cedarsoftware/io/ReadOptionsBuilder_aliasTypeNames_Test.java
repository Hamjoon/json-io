import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_aliasTypeNames_Test {

    class Sample {

        public int value;

        // default constructor required by json‑io
        public Sample() {
        }
    }

    /**
     * Simple container describing one test scenario.
     */
    private static final class Scenario {

        // description for the test case
        final String name;

        // input map (may be null)
        final Map<String, String> map;

        // null if success
        final Class<? extends Throwable> expectedException;

        // how many times addUniqueAlias should be called
        final int expectedInvocations;

        Scenario(String name, Map<String, String> map, Class<? extends Throwable> expectedException, int expectedInvocations) {
            this.name = name;
            this.map = map;
            this.expectedException = expectedException;
            this.expectedInvocations = expectedInvocations;
        }

        @Override
        public String toString() {
            return name;
        }
    }

//     class Sample {

        public int value;

        // default constructor required by json‑io
        public Sample() {
        }
    }

    /**
     * Supplies all scenarios defined in the JSON specification.
     */
    private static Stream<Scenario> scenarios() {
        return Stream.of(new Scenario("Standard non‑empty map (3 entries)", mapOf("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias", "com.example.Baz", "BazAlias"), null, 3), new Scenario("Empty map", Collections.emptyMap(), null, 0), new Scenario("Null map argument", null, NullPointerException.class, 0), new Scenario("Duplicate alias for different types", mapOf("com.example.Dup", "SameAlias", "com.example.OtherDup", "SameAlias"), IllegalArgumentException.class, 2), new Scenario("Single entry map", mapOf("com.example.Single", "SingleAlias"), null, 1), new Scenario("Empty alias value", mapOf("com.example.EmptyAlias", ""), IllegalArgumentException.class, 1), new Scenario("Empty type name key", mapOf("", "NoClassNameAlias"), IllegalArgumentException.class, 1), new Scenario("Null alias value", mapOf("com.example.NullAlias", null), NullPointerException.class, 1), new Scenario("Null key in map", mapOf(null, "NullKeyAlias"), NullPointerException.class, 1), new Scenario("Special characters in identifiers", mapOf("com.example.Special$Chars", "Alias$With$Dollar"), null, 1), new Scenario("Duplicate keys (last entry wins)", mapOf("com.example.Foo", "FooAliasDuplicateKey", "com.example.Foo", "FooAliasFinal"), null, 1), new Scenario("Alias already registered via prior call", mapOf("com.example.New", "ExistingAlias"), IllegalArgumentException.class, 1), new Scenario("Non‑existent class name", mapOf("com.nonexistent.Class", "SomeAlias"), IllegalArgumentException.class, 1), new Scenario("Blank alias (whitespace only)", mapOf("com.example.Foo", "   "), IllegalArgumentException.class, 1), new Scenario("Blank key (whitespace only)", mapOf("   ", "ValidAlias"), IllegalArgumentException.class, 1));
    }

    /**
     * Verify that {@code aliasTypeNames} returns the same builder instance,
     * allowing method‑chaining.
     */
//     @Test
//     void aliasTypeNames_returnsSameBuilder() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         Map<String, String> aliasMap = new HashMap<>();
//         aliasMap.put("ignored", "java.lang.String");
//         ReadOptionsBuilder returned = builder.aliasTypeNames(aliasMap);
//         assertSame(builder, returned, "aliasTypeNames should return the same builder instance");
//     }

    /**
     * Verify that an alias defined via {@code aliasTypeNames} is actually used
     * during deserialization.
     *
     * <p>The test defines a simple POJO {@code Sample} and registers an alias
     * {@code SampleAlias} for its fully‑qualified class name.  The JSON string
     * contains the alias in the {@code class} field.  When deserialized with the
     * {@link ReadOptions} built from the builder, the resulting object must be an
     * instance of {@code Sample} with the expected field values.</p>
     */
//     @Test
//     void aliasTypeNames_isHonouredDuringDeserialization() {
//         // ----- arrange -------------------------------------------------------
//         class Sample {
// 
//             public int value;
// 
//             // default constructor required by json‑io
//             public Sample() {
//             }
//         }
//         Map<String, String> aliasMap = new HashMap<>();
//         aliasMap.put("SampleAlias", Sample.class.getName());
//         // build the ReadOptions with the alias mapping
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeNames(aliasMap);
//         ReadOptions options = builder.build();
//         // JSON that uses the alias instead of the real class name
//         String json = "{\"class\":\"SampleAlias\",\"value\":42}";
//         // ----- act -----------------------------------------------------------
//         Object result = JsonReader.jsonToJava(json, options);
//         // ----- assert --------------------------------------------------------
//         assertNotNull(result, "Deserialization should not return null");
//         assertTrue(result instanceof Sample, "Result should be an instance of Sample");
//         assertEquals(42, ((Sample) result).value, "Field 'value' should be populated from JSON");
//     }

    /**
     * Helper method to build a mutable map from var‑args.
     * The arguments must appear in key/value pairs.
     */
    @SafeVarargs
    private static Map<String, String> mapOf(Object... entries) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            String key = (String) entries[i];
            String value = (String) entries[i + 1];
            map.put(key, value);
        }
        return map;
    }

    /**
     * Parameterised test that drives all scenarios defined above.
     *
     * <p>For successful scenarios we stub {@code addUniqueAlias} to do nothing
     * and verify that it is invoked exactly {@code expectedInvocations} times.
     * For error scenarios we configure the spy to throw the appropriate
     * exception when the problematic entry is processed, then assert that the
     * same exception propagates from {@code aliasTypeNames}.</p>
     */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("scenarios")
//     void aliasTypeNames_behaviour(Scenario scenario) {
//         // -----------------------------------------------------------------
//         // Arrange – create a spy and set up stubbing based on the scenario
//         // -----------------------------------------------------------------
//         ReadOptionsBuilder realBuilder = new ReadOptionsBuilder();
//         ReadOptionsBuilder builder = spy(realBuilder);
//         // By default, make addUniqueAlias a no‑op to avoid side effects.
//         doNothing().when(builder).addUniqueAlias(anyString(), anyString());
//         // If the scenario expects an exception, configure the spy to throw it
//         // when the offending key/value pair is encountered.
//         if (scenario.expectedException != null && scenario.map != null) {
//             scenario.map.forEach((k, v) -> {
//                 try {
//                     doAnswer(invocation -> {
//                         throw scenario.expectedException.getDeclaredConstructor().newInstance();
//                     }).when(builder).addUniqueAlias(eq(k), eq(v));
//                 } catch (Exception ignored) {
//                     // Should never happen; test will fail later if it does.
//                 }
//             });
//         }
//         // -----------------------------------------------------------------
//         // Act & Assert
//         // -----------------------------------------------------------------
//         if (scenario.expectedException != null) {
//             // Expect the exception to bubble up from aliasTypeNames
//             assertThrows(scenario.expectedException, () -> builder.aliasTypeNames(scenario.map), "Expected exception for scenario: " + scenario.name);
//         } else {
//             // No exception expected – method should return the same builder
//             ReadOptionsBuilder returned = builder.aliasTypeNames(scenario.map);
//             assertSame(builder, returned, "Method should return the same builder for scenario: " + scenario.name);
//         }
//         // Verify invocation count only when a map is supplied (null map never calls the method)
//         if (scenario.map != null) {
//             verify(builder, times(scenario.expectedInvocations)).addUniqueAlias(anyString(), anyString());
//         } else {
//             // Null map – ensure addUniqueAlias was never called
//             verify(builder, never()).addUniqueAlias(anyString(), anyString());
//         }
//     }
}