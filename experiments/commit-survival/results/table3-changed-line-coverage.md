# Table 3. Changed-line coverage

Coverage uses methods alive entering each index. Changed-line coordinates are the post-image added/modified lines. Build failures and missing coverage remain unavailable.

## All files

| Index | Subject | Executable lines | Dev covered | TestPilot covered | Dev lost | TestPilot lost |
|---:|---|---:|---:|---:|---:|---:|
| 1 | - Updated to use ClassUtilities.classLoader(clazz.class) to be to choose the json-io module class loader. | 17 | 15 (88.2%) | 15 (88.2%) | 0 | 1 |
| 2 | Simplifying array processing in json-io | 62 | 52 (83.9%) | 25 (40.3%) | 103 | 2 |
| 3 | JsonParser - resolving [] after close array ] is processed. Working toward eliminating 2nd pass through graph. | 15 | 15 (100.0%) | 15 (100.0%) | 0 | 0 |
| 5 | Moving closer to complete resolution of Java objects during parsing | 23 | 20 (87.0%) | 10 (43.5%) | 0 | 0 |
| 6 | continuining toward resolution during parsing | 1 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 8 | - @id can be any Number type | 14 | 12 (85.7%) | 12 (85.7%) | 0 | 0 |
| 9 | @items, @keys, and @enum are no longer placed into the jsonStore - these are explicit fields on JsonObject now. | 242 | 190 (78.5%) | 123 (50.8%) | 7 | 10 |
| 10 | JsonObject improvements | 96 | 77 (80.2%) | 41 (42.7%) | 10 | 9 |
| 11 | JsonObject.size() is now the true size of the JsonObject, and getLength() has been deprecated and getLenientSize() has been removed. | 20 | 17 (85.0%) | 6 (30.0%) | 0 | 0 |
| 12 | simple clean ups | 9 | 8 (88.9%) | 4 (44.4%) | 0 | 0 |
| 13 | EnumSet creation moved to EnumSetFactory | 66 | 61 (92.4%) | 11 (16.7%) | 0 | 0 |
| 14 | Simplifying enum handling | 28 | 27 (96.4%) | 9 (32.1%) | 0 | 0 |
| 15 | simplify EnumSet factory instantiation | 1 | 1 (100.0%) | 0 (0.0%) | 0 | 0 |
| 16 | Enum and EnumSet handling improved: 1. JsonObject stores the EnumSet type (from @enum) into the JavaType, no longer a special enumType field. 2. Resolver.createInstance() now handles enum and enumSet creation using the Javatype, instance of the target type, and the the items being empty or having content to determine how to create.  In addition, old enum format is still supported. 3. Enums and EnumSets can be coerced now that they are stored in the JavaType field on JsonObject. | 24 | 23 (95.8%) | 4 (16.7%) | 0 | 0 |
| 18 | json-io now supports @type completely for enums and enum sets.  It will also still support reading the older @enum format. Next up - adding flag to writeOptions to write it out with older @enum (default) or @type (option).  Will switch this later. | 6 | 6 (100.0%) | 1 (16.7%) | 0 | 0 |
| 19 | Added WriteOption to allow EnumSets to be written with @enum or @type. The plan is to migrate away from using @enum for EnumSets. | 9 | 7 (77.8%) | 1 (11.1%) | 0 | 0 |
| 22 | - Write complex enums without the annonymous class name, but find the appropriate parent enough, because the annonymous class name .getClass().isEnum() is false. | 94 | 83 (88.3%) | 16 (17.0%) | 0 | 3 |
| 23 | Removed Optional from getClassIfEnum() | 30 | 23 (76.7%) | 15 (50.0%) | 33 | 4 |
| 24 | Removed Optional, not a fan of it. | 3 | 3 (100.0%) | 3 (100.0%) | 0 | 0 |
| 25 | 10 new categories of Enum tests added. Simplification to createInstance() w.r.t. Enum and EnumSet. | 5 | 5 (100.0%) | 3 (60.0%) | 0 | 0 |
| 27 | Ensure Enums can be aliases and coerced. | 8 | 3 (37.5%) | 1 (12.5%) | 0 | 0 |
| 28 | code cleanup for clarity | 39 | 35 (89.7%) | 22 (56.4%) | 0 | 0 |
| 39 | Simplified factory classes. | 48 | 40 (83.3%) | 13 (27.1%) | 55 | 77 |
| 45 | - Support Synchronized collections more accurately. - Support Checked collections getting loaded. | 43 | 23 (53.5%) | 3 (7.0%) | 0 | 0 |
| 46 |   * New custom `ClassFactory` classes are easier to write:     * See [examples](user-guide.md#classfactory-and-customwriter-examples)   * `ByteBuffer` and `CharBuffer` now natively supported.   * `CompactMap` supported added via `CompactMapFactory` and `CompactMapWriter`.   * `Sealable*` tests moved from `java-util` to `json-io` (and so have the `Sealable*` classes). | 300 | 118 (39.3%) | 72 (24.0%) | 3 | 0 |
| 47 | Time and Date classes compressed down to single String field | 30 | 14 (46.7%) | 1 (3.3%) | 67 | 0 |
| 48 | - All older Java date-time and newer temporal classes output in single String in Map format - Formatters default to more industry standard formats - Many new test cases added | 83 | 78 (94.0%) | 41 (49.4%) | 13 | 14 |
| 49 | Added support for Pattern and Currency | 23 | 8 (34.8%) | 4 (17.4%) | 0 | 0 |
| 50 | Uniformizing Writers ahead of making them data-driven (config-driven) | 83 | 74 (89.2%) | 38 (45.8%) | 0 | 0 |
| 55 | Replaced hintType (Class) with fullType (Type) in JsonValue. Now the full Generic information is kept | 238 | 186 (78.2%) | 133 (55.9%) | 0 | 2 |
| 56 | changing over to fullType instead of javaType | 4 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 57 | improved array handling | 17 | 8 (47.1%) | 7 (41.2%) | 0 | 0 |
| 58 | Migrating Class to Type | 14 | 6 (42.9%) | 5 (35.7%) | 0 | 1 |
| 59 | Migrating Class to Type | 6 | 6 (100.0%) | 1 (16.7%) | 0 | 0 |
| 60 | Migrating Class to Type | 7 | 7 (100.0%) | 5 (71.4%) | 0 | 0 |
| 61 | Migrating Class to Type | 6 | 6 (100.0%) | 5 (83.3%) | 0 | 0 |
| 62 | converting calls of jsonObj.getJavaType() to jsonObj.getType().  12 more to go.  Once we are no longer using javaType, we can remove that from JsonObject and all Type resolution will be based on Type (Class, GenericType, ParameterizedType, WildcardType, etc.) | 110 | 93 (84.5%) | 51 (46.4%) | 0 | 0 |
| 63 | Down to 10 calls to jsonObj.getJavaType left.  Still a few places Type not being set | 6 | 6 (100.0%) | 2 (33.3%) | 0 | 0 |
| 64 | No more discrepancies between type being Object.class and javaType being more refined. | 2 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 65 | - TypeUtilities added. - Down to 4 main uses of jsonValue.getJavaType() - need to eliminate those 4 then we can remove the javaType field. | 212 | 124 (58.5%) | 64 (30.2%) | 0 | 0 |
| 66 | 2 failing tests related to CompactMap - It is not locating the CustomReader for it. | 22 | 15 (68.2%) | 10 (45.5%) | 2 | 1 |
| 67 | javaType (and hintType) removed from JsonObject.  It now has Type (getType/setType). | 11 | 9 (81.8%) | 5 (45.5%) | 0 | 0 |
| 68 | Simplified code in markUntypedObjects() by utilizing code in TypeUtilities. | 4 | 4 (100.0%) | 0 (0.0%) | 0 | 0 |
| 69 | Improvements to the markUntypedObjects code. | 26 | 22 (84.6%) | 11 (42.3%) | 0 | 0 |
| 70 | ReadOptionsBuilder.returnAsNativeJsonObjects() changed to ReadOptionsBuilder.returnAsJsonObjects().  Both methods kept, but returnAsNativeJsonObjects() has been deprecated. | 9 | 5 (55.6%) | 3 (33.3%) | 0 | 0 |
| 71 | Generic type resolution improvements | 67 | 52 (77.6%) | 21 (31.3%) | 0 | 0 |
| 78 | minor performance tweak | 1 | 1 (100.0%) | 0 (0.0%) | 0 | 0 |
| 79 | #### 4.50 Major Improvements to Type Resolution and API Usability * **Enhanced Type System Support**   * `json-io` now leverages `java-util`'s sophisticated `TypeUtilities` framework to provide comprehensive resolution of complex Java generics:       * Full support for `ParameterizedTypes` (e.g., `Map<String, List<Person>>`)       * Proper handling of `GenericArrayTypes` for arrays with generic components       * Resolution of `TypeVariables` in generic class hierarchies       * Support for `WildcardTypes` (`? extends`, `? super`) in generic declarations       * These improvements enable more accurate field type inferencing during Java object resolution, particularly for complex nested generic structures. * **New Type-Aware API Capabilities**   * Added advanced type specification via the new `TypeHolder` class:       * Enables capturing and preserving full generic type information at runtime       * Allows specifying complex parameterized types as deserialization targets       * Example: `new TypeHolder<Map<String, List<Person>>>() {}`   * The `JsonIo` class now accepts `TypeHolder` instances, allowing precise type targeting beyond what's possible with raw `Class` references alone. * **Fluent Builder API for Improved Developer Experience**   * Introduced a new fluent builder pattern through the `JsonIo.toJava()` API family:       * More intuitive, chainable API that clearly separates the input source from the target type       * Provides dedicated methods for different input types (String, InputStream, JsonObject)       * Offers type-specific terminal operations:           * `asClass(Class<T>)` for simple class-based conversion           * `asType(TypeHolder<T>)` for generic type conversion       * Examples:         ```java         // Simple class conversion         Person person = JsonIo.toJava(jsonString, options).asClass(Person.class); | 79 | 54 (68.4%) | 51 (64.6%) | 0 | 0 |
| 80 | updated markdown and javadoc | 2 | 0 (0.0%) | 2 (100.0%) | 0 | 0 |
| 85 | small performance gain | 4 | 4 (100.0%) | 4 (100.0%) | 0 | 0 |
| 86 | remove folders that should not have been checked in. | 3 | 3 (100.0%) | 3 (100.0%) | 0 | 0 |
| 88 | More robust field injector and access | 98 | 50 (51.0%) | 47 (48.0%) | 0 | 0 |
| 97 | Better format for CompactMap | 97 | 11 (11.3%) | 10 (10.3%) | 0 | 0 |
| 98 | - Improved CompactMap and CompactSet JSON format. - Added many new tests. | 185 | 12 (6.5%) | 11 (5.9%) | 2 | 0 |
| 102 | - removed unused ClassFactories. - added ability to specify notCustmoRead/Written classes in notCustomRead.txt and notCustomWritten.txt | 116 | 93 (80.2%) | 93 (80.2%) | 8 | 14 |
| 112 | updated agents.md | 2 | 2 (100.0%) | 2 (100.0%) | 0 | 0 |
| 115 | Merge pull request #313 from jdereg/codex/fix-test-failures-in-json-io-build | 11 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 117 | Merge pull request #315 from jdereg/codex/investigate-jsonobject-type-resolution-during-parsing | 6 | 4 (66.7%) | 3 (50.0%) | 0 | 0 |
| 118 | Merge pull request #316 from jdereg/codex/check-if-gettype/settype-called-during-parsing | 30 | 16 (53.3%) | 10 (33.3%) | 276 | 3 |
| 119 | Merge pull request #317 from jdereg/codex/fix-type-resolution-in-jsonobject-parsing | 6 | 2 (33.3%) | 2 (33.3%) | 0 | 0 |
| 120 | Merge pull request #318 from jdereg/codex/fix-root-cause-of-174-test-errors | 6 | 6 (100.0%) | 4 (66.7%) | 0 | 0 |
| 123 | Merge pull request #321 from jdereg/codex/use-systemutilities.isjavaversionatleast-in-recordreader | 5 | 1 (20.0%) | 1 (20.0%) | 0 | 0 |
| 127 | Merge pull request #325 from jdereg/codex/add-junit-tests-for-namedmethodfilter | 2 | 0 (0.0%) | 2 (100.0%) | 0 | 0 |
| 128 | Merge pull request #326 from jdereg/codex/update-recordfactory-with-reflectionutils-and-add-recordread | 16 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 133 | Merge pull request #330 from jdereg/codex/fix-test-failure-with-varhandle-injection | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 134 | Merge pull request #331 from jdereg/codex/fix-injector-injectwithvarhandle-issue | 1 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 139 | fixes | 1 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 140 | fixes | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 142 | Merge pull request #339 from jdereg/codex/fix-test-failure-for-getuniquefieldname | 8 | 6 (75.0%) | 6 (75.0%) | 1 | 0 |
| 143 | Merge pull request #340 from jdereg/codex/fix-test-for-injectorgetuniquefieldname | 2 | 2 (100.0%) | 2 (100.0%) | 0 | 0 |
| 151 | Merge pull request #348 from jdereg/codex/fix-failing-testmutationmethods-test | 10 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 152 | Merge pull request #349 from jdereg/codex/fix-failing-testviewsets-assertion | 1 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 153 | Merge pull request #350 from jdereg/codex/fix-testsortedsetconstructor-failure | 2 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 154 | Merge pull request #351 from jdereg/codex/fix-testcollectionconstructormakescopy-failure | 2 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 155 | Merge pull request #352 from jdereg/codex/fix-failing-test-for-mutation-methods | 7 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 181 | Merge pull request #377 from jdereg/codex/fix-testwriteenumsasstring-failure | 9 | 8 (88.9%) | 8 (88.9%) | 0 | 0 |
| 186 | fixesfixes | 6 | 6 (100.0%) | 6 (100.0%) | 0 | 2 |
| 187 | Merge pull request #382 from jdereg/codex/fix-enum-aliasing-and-coercion-test-failure | 3 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 193 | Merge pull request #387 from jdereg/codex/fix-enum-round-trip-test-failure | 2 | 1 (50.0%) | 0 (0.0%) | 0 | 0 |
| 196 | Merge pull request #389 from jdereg/codex/fix-classcastexception-in-testenum_withfields | 5 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 203 | Merge pull request #393 from jdereg/codex/fix-test-for-primitive-array-conversion | 3 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 215 | Merge pull request #403 from jdereg/codex/fix-failing-testenumsetbranch-test | 7 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 225 | updated agents.md | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 233 | simplifying newInstance() API while adding more capability (respecting parameters if they exist - being developed) | 3 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 234 | simplifying newInstance() API while adding more capability (respecting parameters if they exist - being developed) | 3 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 235 | Generalized the convertArgs to work with both Methods or Constructors (Executale's) | 114 | 2 (1.8%) | 2 (1.8%) | 0 | 0 |
| 236 | minor fixes | 16 | 13 (81.2%) | 9 (56.2%) | 0 | 0 |
| 240 | updates | 15 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 242 | using ReflectionUtils reflection only | 6 | 3 (50.0%) | 3 (50.0%) | 0 | 0 |
| 243 | using ReflectionUtils reflection only | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 252 | making more efficient - less code doing more | 12 | 1 (8.3%) | 1 (8.3%) | 0 | 0 |
| 253 | Merge pull request #418 from jdereg/codex/fix-failing-testmultiparameterexceptionwithnullfields-test | 7 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 254 | making more efficient - less code doing more | 9 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 255 | Optimize JsonObject.get() with binary search for sorted keys | 35 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 257 | Cache keySet() and values() collections in JsonObject | 17 | 8 (47.1%) | 8 (47.1%) | 0 | 0 |
| 259 | Optimize containsKey() and containsValue() with early exit strategies | 27 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 261 | Optimize entrySet() with custom iterator to reduce object allocations | 40 | 1 (2.5%) | 1 (2.5%) | 0 | 0 |
| 263 | Optimize hashCode() calculation by avoiding IdentityHashMap when not needed | 15 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 265 | Add fast path for isEmpty() check to avoid size() calculation | 3 | 3 (100.0%) | 2 (66.7%) | 0 | 0 |
| 267 | Optimize putAll() with bulk operations and hash invalidation optimization | 11 | 7 (63.6%) | 11 (100.0%) | 0 | 1 |
| 269 | Optimize JsonObject sorted state caching | 10 | 3 (30.0%) | 3 (30.0%) | 0 | 0 |
| 270 | Optimize JsonObject array length caching | 31 | 13 (41.9%) | 8 (25.8%) | 0 | 0 |
| 272 | Replace size() == 0 with isEmpty() in JsonObject | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 274 | Optimize JsonParser skipWhitespaceRead() with lookup table | 7 | 7 (100.0%) | 7 (100.0%) | 0 | 0 |
| 275 | Add fast path for single-digit integer parsing in JsonParser | 18 | 18 (100.0%) | 17 (94.4%) | 0 | 0 |
| 276 | Optimize JsonParser.readValue() with improved switch statement | 3 | 2 (66.7%) | 1 (33.3%) | 0 | 0 |
| 277 | Optimize JsonParser.readToken() with fast ASCII case conversion | 17 | 13 (76.5%) | 6 (35.3%) | 0 | 0 |
| 278 | Optimize JsonParser string buffer management with size-based strategy | 34 | 2 (5.9%) | 2 (5.9%) | 0 | 0 |
| 279 | Optimize Resolver.patchUnresolvedReferences() with injector caching and reduced lookups | 23 | 11 (47.8%) | 3 (13.0%) | 0 | 0 |
| 280 | Optimize ObjectResolver.traverseCollection() with early null exits and reduced getClass() calls | 12 | 12 (100.0%) | 9 (75.0%) | 0 | 0 |
| 281 | Optimize MapResolver methods with early null exits and cached method lookups | 18 | 12 (66.7%) | 0 (0.0%) | 0 | 0 |
| 283 | Optimize Injector.inject() exception handling with cached field information | 6 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 286 | minor changes | 5 | 2 (40.0%) | 2 (40.0%) | 0 | 1 |
| 287 | Fix critical security vulnerabilities in type casting and validation | 13 | 6 (46.2%) | 12 (92.3%) | 0 | 3 |
| 288 | Fix critical security and stability issues in JsonReader | 18 | 9 (50.0%) | 2 (11.1%) | 0 | 0 |
| 289 | Security: Add permanent security limits for ReadOptions | 639 | 209 (32.7%) | 185 (29.0%) | 0 | 4 |
| 290 | added configuration for all security settings, removed hard-coded constants, all readOption/writeOptions have their global "addPermanent" versions. | 463 | 207 (44.7%) | 200 (43.2%) | 0 | 7 |
| 291 | ENHANCEMENT: Modernize public API generics and fix exception deserialization | 8 | 2 (25.0%) | 2 (25.0%) | 0 | 0 |
| 292 | Enhancement: Add automatic DTO support via enhanced Converter integration | 60 | 27 (45.0%) | 23 (38.3%) | 0 | 0 |
| 293 | Reduce APU surface area | 2 | 2 (100.0%) | 2 (100.0%) | 0 | 0 |
| 294 | ENHANCEMENT: Add comprehensive test suite for automatic Insets support | 11 | 4 (36.4%) | 6 (54.5%) | 0 | 0 |
| 299 | Updated for 4.57.0 | 18 | 5 (27.8%) | 5 (27.8%) | 0 | 0 |
| Total | Common measured commits | 4675 | 2478 (53.0%) | 1636 (35.0%) | 580 | 159 |

## Scope files

| Index | Subject | Executable lines | Dev covered | TestPilot covered | Dev lost | TestPilot lost |
|---:|---|---:|---:|---:|---:|---:|
| 1 | - Updated to use ClassUtilities.classLoader(clazz.class) to be to choose the json-io module class loader. | 17 | 15 (88.2%) | 15 (88.2%) | 0 | 1 |
| 2 | Simplifying array processing in json-io | 62 | 52 (83.9%) | 25 (40.3%) | 103 | 2 |
| 3 | JsonParser - resolving [] after close array ] is processed. Working toward eliminating 2nd pass through graph. | 15 | 15 (100.0%) | 15 (100.0%) | 0 | 0 |
| 5 | Moving closer to complete resolution of Java objects during parsing | 23 | 20 (87.0%) | 10 (43.5%) | 0 | 0 |
| 6 | continuining toward resolution during parsing | 1 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 8 | - @id can be any Number type | 14 | 12 (85.7%) | 12 (85.7%) | 0 | 0 |
| 9 | @items, @keys, and @enum are no longer placed into the jsonStore - these are explicit fields on JsonObject now. | 242 | 190 (78.5%) | 123 (50.8%) | 7 | 10 |
| 10 | JsonObject improvements | 96 | 77 (80.2%) | 41 (42.7%) | 10 | 9 |
| 11 | JsonObject.size() is now the true size of the JsonObject, and getLength() has been deprecated and getLenientSize() has been removed. | 20 | 17 (85.0%) | 6 (30.0%) | 0 | 0 |
| 12 | simple clean ups | 9 | 8 (88.9%) | 4 (44.4%) | 0 | 0 |
| 13 | EnumSet creation moved to EnumSetFactory | 31 | 30 (96.8%) | 10 (32.3%) | 0 | 0 |
| 14 | Simplifying enum handling | 23 | 22 (95.7%) | 9 (39.1%) | 0 | 0 |
| 15 | simplify EnumSet factory instantiation | 1 | 1 (100.0%) | 0 (0.0%) | 0 | 0 |
| 16 | Enum and EnumSet handling improved: 1. JsonObject stores the EnumSet type (from @enum) into the JavaType, no longer a special enumType field. 2. Resolver.createInstance() now handles enum and enumSet creation using the Javatype, instance of the target type, and the the items being empty or having content to determine how to create.  In addition, old enum format is still supported. 3. Enums and EnumSets can be coerced now that they are stored in the JavaType field on JsonObject. | 7 | 7 (100.0%) | 4 (57.1%) | 0 | 0 |
| 18 | json-io now supports @type completely for enums and enum sets.  It will also still support reading the older @enum format. Next up - adding flag to writeOptions to write it out with older @enum (default) or @type (option).  Will switch this later. | 6 | 6 (100.0%) | 1 (16.7%) | 0 | 0 |
| 19 | Added WriteOption to allow EnumSets to be written with @enum or @type. The plan is to migrate away from using @enum for EnumSets. | 9 | 7 (77.8%) | 1 (11.1%) | 0 | 0 |
| 22 | - Write complex enums without the annonymous class name, but find the appropriate parent enough, because the annonymous class name .getClass().isEnum() is false. | 72 | 64 (88.9%) | 16 (22.2%) | 0 | 3 |
| 23 | Removed Optional from getClassIfEnum() | 25 | 19 (76.0%) | 15 (60.0%) | 33 | 4 |
| 24 | Removed Optional, not a fan of it. | 2 | 2 (100.0%) | 2 (100.0%) | 0 | 0 |
| 25 | 10 new categories of Enum tests added. Simplification to createInstance() w.r.t. Enum and EnumSet. | 5 | 5 (100.0%) | 3 (60.0%) | 0 | 0 |
| 27 | Ensure Enums can be aliases and coerced. | 8 | 3 (37.5%) | 1 (12.5%) | 0 | 0 |
| 28 | code cleanup for clarity | 39 | 35 (89.7%) | 22 (56.4%) | 0 | 0 |
| 39 | Simplified factory classes. | 16 | 11 (68.8%) | 11 (68.8%) | 55 | 77 |
| 46 |   * New custom `ClassFactory` classes are easier to write:     * See [examples](user-guide.md#classfactory-and-customwriter-examples)   * `ByteBuffer` and `CharBuffer` now natively supported.   * `CompactMap` supported added via `CompactMapFactory` and `CompactMapWriter`.   * `Sealable*` tests moved from `java-util` to `json-io` (and so have the `Sealable*` classes). | 120 | 71 (59.2%) | 43 (35.8%) | 3 | 0 |
| 47 | Time and Date classes compressed down to single String field | 4 | 0 (0.0%) | 0 (0.0%) | 67 | 0 |
| 50 | Uniformizing Writers ahead of making them data-driven (config-driven) | 19 | 19 (100.0%) | 17 (89.5%) | 0 | 0 |
| 55 | Replaced hintType (Class) with fullType (Type) in JsonValue. Now the full Generic information is kept | 226 | 177 (78.3%) | 124 (54.9%) | 0 | 2 |
| 56 | changing over to fullType instead of javaType | 4 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 57 | improved array handling | 17 | 8 (47.1%) | 7 (41.2%) | 0 | 0 |
| 58 | Migrating Class to Type | 14 | 6 (42.9%) | 5 (35.7%) | 0 | 1 |
| 59 | Migrating Class to Type | 6 | 6 (100.0%) | 1 (16.7%) | 0 | 0 |
| 60 | Migrating Class to Type | 7 | 7 (100.0%) | 5 (71.4%) | 0 | 0 |
| 61 | Migrating Class to Type | 6 | 6 (100.0%) | 5 (83.3%) | 0 | 0 |
| 62 | converting calls of jsonObj.getJavaType() to jsonObj.getType().  12 more to go.  Once we are no longer using javaType, we can remove that from JsonObject and all Type resolution will be based on Type (Class, GenericType, ParameterizedType, WildcardType, etc.) | 110 | 93 (84.5%) | 51 (46.4%) | 0 | 0 |
| 63 | Down to 10 calls to jsonObj.getJavaType left.  Still a few places Type not being set | 3 | 3 (100.0%) | 2 (66.7%) | 0 | 0 |
| 64 | No more discrepancies between type being Object.class and javaType being more refined. | 2 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 65 | - TypeUtilities added. - Down to 4 main uses of jsonValue.getJavaType() - need to eliminate those 4 then we can remove the javaType field. | 38 | 32 (84.2%) | 20 (52.6%) | 0 | 0 |
| 66 | 2 failing tests related to CompactMap - It is not locating the CustomReader for it. | 21 | 14 (66.7%) | 10 (47.6%) | 2 | 1 |
| 67 | javaType (and hintType) removed from JsonObject.  It now has Type (getType/setType). | 11 | 9 (81.8%) | 5 (45.5%) | 0 | 0 |
| 68 | Simplified code in markUntypedObjects() by utilizing code in TypeUtilities. | 4 | 4 (100.0%) | 0 (0.0%) | 0 | 0 |
| 69 | Improvements to the markUntypedObjects code. | 24 | 21 (87.5%) | 11 (45.8%) | 0 | 0 |
| 70 | ReadOptionsBuilder.returnAsNativeJsonObjects() changed to ReadOptionsBuilder.returnAsJsonObjects().  Both methods kept, but returnAsNativeJsonObjects() has been deprecated. | 9 | 5 (55.6%) | 3 (33.3%) | 0 | 0 |
| 71 | Generic type resolution improvements | 31 | 24 (77.4%) | 10 (32.3%) | 0 | 0 |
| 78 | minor performance tweak | 1 | 1 (100.0%) | 0 (0.0%) | 0 | 0 |
| 79 | #### 4.50 Major Improvements to Type Resolution and API Usability * **Enhanced Type System Support**   * `json-io` now leverages `java-util`'s sophisticated `TypeUtilities` framework to provide comprehensive resolution of complex Java generics:       * Full support for `ParameterizedTypes` (e.g., `Map<String, List<Person>>`)       * Proper handling of `GenericArrayTypes` for arrays with generic components       * Resolution of `TypeVariables` in generic class hierarchies       * Support for `WildcardTypes` (`? extends`, `? super`) in generic declarations       * These improvements enable more accurate field type inferencing during Java object resolution, particularly for complex nested generic structures. * **New Type-Aware API Capabilities**   * Added advanced type specification via the new `TypeHolder` class:       * Enables capturing and preserving full generic type information at runtime       * Allows specifying complex parameterized types as deserialization targets       * Example: `new TypeHolder<Map<String, List<Person>>>() {}`   * The `JsonIo` class now accepts `TypeHolder` instances, allowing precise type targeting beyond what's possible with raw `Class` references alone. * **Fluent Builder API for Improved Developer Experience**   * Introduced a new fluent builder pattern through the `JsonIo.toJava()` API family:       * More intuitive, chainable API that clearly separates the input source from the target type       * Provides dedicated methods for different input types (String, InputStream, JsonObject)       * Offers type-specific terminal operations:           * `asClass(Class<T>)` for simple class-based conversion           * `asType(TypeHolder<T>)` for generic type conversion       * Examples:         ```java         // Simple class conversion         Person person = JsonIo.toJava(jsonString, options).asClass(Person.class); | 68 | 53 (77.9%) | 50 (73.5%) | 0 | 0 |
| 80 | updated markdown and javadoc | 2 | 0 (0.0%) | 2 (100.0%) | 0 | 0 |
| 85 | small performance gain | 4 | 4 (100.0%) | 4 (100.0%) | 0 | 0 |
| 86 | remove folders that should not have been checked in. | 3 | 3 (100.0%) | 3 (100.0%) | 0 | 0 |
| 88 | More robust field injector and access | 98 | 50 (51.0%) | 47 (48.0%) | 0 | 0 |
| 97 | Better format for CompactMap | 12 | 11 (91.7%) | 10 (83.3%) | 0 | 0 |
| 98 | - Improved CompactMap and CompactSet JSON format. - Added many new tests. | 46 | 10 (21.7%) | 9 (19.6%) | 2 | 0 |
| 102 | - removed unused ClassFactories. - added ability to specify notCustmoRead/Written classes in notCustomRead.txt and notCustomWritten.txt | 116 | 93 (80.2%) | 93 (80.2%) | 8 | 14 |
| 112 | updated agents.md | 2 | 2 (100.0%) | 2 (100.0%) | 0 | 0 |
| 117 | Merge pull request #315 from jdereg/codex/investigate-jsonobject-type-resolution-during-parsing | 6 | 4 (66.7%) | 3 (50.0%) | 0 | 0 |
| 118 | Merge pull request #316 from jdereg/codex/check-if-gettype/settype-called-during-parsing | 30 | 16 (53.3%) | 10 (33.3%) | 276 | 3 |
| 119 | Merge pull request #317 from jdereg/codex/fix-type-resolution-in-jsonobject-parsing | 6 | 2 (33.3%) | 2 (33.3%) | 0 | 0 |
| 120 | Merge pull request #318 from jdereg/codex/fix-root-cause-of-174-test-errors | 6 | 6 (100.0%) | 4 (66.7%) | 0 | 0 |
| 123 | Merge pull request #321 from jdereg/codex/use-systemutilities.isjavaversionatleast-in-recordreader | 5 | 1 (20.0%) | 1 (20.0%) | 0 | 0 |
| 127 | Merge pull request #325 from jdereg/codex/add-junit-tests-for-namedmethodfilter | 2 | 0 (0.0%) | 2 (100.0%) | 0 | 0 |
| 128 | Merge pull request #326 from jdereg/codex/update-recordfactory-with-reflectionutils-and-add-recordread | 16 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 133 | Merge pull request #330 from jdereg/codex/fix-test-failure-with-varhandle-injection | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 134 | Merge pull request #331 from jdereg/codex/fix-injector-injectwithvarhandle-issue | 1 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 139 | fixes | 1 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 140 | fixes | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 142 | Merge pull request #339 from jdereg/codex/fix-test-failure-for-getuniquefieldname | 8 | 6 (75.0%) | 6 (75.0%) | 1 | 0 |
| 143 | Merge pull request #340 from jdereg/codex/fix-test-for-injectorgetuniquefieldname | 2 | 2 (100.0%) | 2 (100.0%) | 0 | 0 |
| 181 | Merge pull request #377 from jdereg/codex/fix-testwriteenumsasstring-failure | 9 | 8 (88.9%) | 8 (88.9%) | 0 | 0 |
| 186 | fixesfixes | 6 | 6 (100.0%) | 6 (100.0%) | 0 | 2 |
| 187 | Merge pull request #382 from jdereg/codex/fix-enum-aliasing-and-coercion-test-failure | 3 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 193 | Merge pull request #387 from jdereg/codex/fix-enum-round-trip-test-failure | 2 | 1 (50.0%) | 0 (0.0%) | 0 | 0 |
| 196 | Merge pull request #389 from jdereg/codex/fix-classcastexception-in-testenum_withfields | 5 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 203 | Merge pull request #393 from jdereg/codex/fix-test-for-primitive-array-conversion | 3 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 215 | Merge pull request #403 from jdereg/codex/fix-failing-testenumsetbranch-test | 7 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 225 | updated agents.md | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 233 | simplifying newInstance() API while adding more capability (respecting parameters if they exist - being developed) | 3 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 234 | simplifying newInstance() API while adding more capability (respecting parameters if they exist - being developed) | 3 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 235 | Generalized the convertArgs to work with both Methods or Constructors (Executale's) | 114 | 2 (1.8%) | 2 (1.8%) | 0 | 0 |
| 236 | minor fixes | 16 | 13 (81.2%) | 9 (56.2%) | 0 | 0 |
| 240 | updates | 15 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 242 | using ReflectionUtils reflection only | 6 | 3 (50.0%) | 3 (50.0%) | 0 | 0 |
| 243 | using ReflectionUtils reflection only | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 252 | making more efficient - less code doing more | 12 | 1 (8.3%) | 1 (8.3%) | 0 | 0 |
| 253 | Merge pull request #418 from jdereg/codex/fix-failing-testmultiparameterexceptionwithnullfields-test | 7 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 254 | making more efficient - less code doing more | 9 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 255 | Optimize JsonObject.get() with binary search for sorted keys | 35 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 257 | Cache keySet() and values() collections in JsonObject | 17 | 8 (47.1%) | 8 (47.1%) | 0 | 0 |
| 259 | Optimize containsKey() and containsValue() with early exit strategies | 27 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 261 | Optimize entrySet() with custom iterator to reduce object allocations | 40 | 1 (2.5%) | 1 (2.5%) | 0 | 0 |
| 263 | Optimize hashCode() calculation by avoiding IdentityHashMap when not needed | 15 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 265 | Add fast path for isEmpty() check to avoid size() calculation | 3 | 3 (100.0%) | 2 (66.7%) | 0 | 0 |
| 267 | Optimize putAll() with bulk operations and hash invalidation optimization | 11 | 7 (63.6%) | 11 (100.0%) | 0 | 1 |
| 269 | Optimize JsonObject sorted state caching | 10 | 3 (30.0%) | 3 (30.0%) | 0 | 0 |
| 270 | Optimize JsonObject array length caching | 31 | 13 (41.9%) | 8 (25.8%) | 0 | 0 |
| 272 | Replace size() == 0 with isEmpty() in JsonObject | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 274 | Optimize JsonParser skipWhitespaceRead() with lookup table | 7 | 7 (100.0%) | 7 (100.0%) | 0 | 0 |
| 275 | Add fast path for single-digit integer parsing in JsonParser | 18 | 18 (100.0%) | 17 (94.4%) | 0 | 0 |
| 276 | Optimize JsonParser.readValue() with improved switch statement | 3 | 2 (66.7%) | 1 (33.3%) | 0 | 0 |
| 277 | Optimize JsonParser.readToken() with fast ASCII case conversion | 17 | 13 (76.5%) | 6 (35.3%) | 0 | 0 |
| 278 | Optimize JsonParser string buffer management with size-based strategy | 34 | 2 (5.9%) | 2 (5.9%) | 0 | 0 |
| 279 | Optimize Resolver.patchUnresolvedReferences() with injector caching and reduced lookups | 23 | 11 (47.8%) | 3 (13.0%) | 0 | 0 |
| 280 | Optimize ObjectResolver.traverseCollection() with early null exits and reduced getClass() calls | 12 | 12 (100.0%) | 9 (75.0%) | 0 | 0 |
| 281 | Optimize MapResolver methods with early null exits and cached method lookups | 18 | 12 (66.7%) | 0 (0.0%) | 0 | 0 |
| 283 | Optimize Injector.inject() exception handling with cached field information | 6 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 286 | minor changes | 5 | 2 (40.0%) | 2 (40.0%) | 0 | 1 |
| 287 | Fix critical security vulnerabilities in type casting and validation | 13 | 6 (46.2%) | 12 (92.3%) | 0 | 3 |
| 288 | Fix critical security and stability issues in JsonReader | 18 | 9 (50.0%) | 2 (11.1%) | 0 | 0 |
| 289 | Security: Add permanent security limits for ReadOptions | 487 | 209 (42.9%) | 185 (38.0%) | 0 | 4 |
| 290 | added configuration for all security settings, removed hard-coded constants, all readOption/writeOptions have their global "addPermanent" versions. | 463 | 207 (44.7%) | 200 (43.2%) | 0 | 7 |
| 291 | ENHANCEMENT: Modernize public API generics and fix exception deserialization | 8 | 2 (25.0%) | 2 (25.0%) | 0 | 0 |
| 292 | Enhancement: Add automatic DTO support via enhanced Converter integration | 60 | 27 (45.0%) | 23 (38.3%) | 0 | 0 |
| 293 | Reduce APU surface area | 2 | 2 (100.0%) | 2 (100.0%) | 0 | 0 |
| 294 | ENHANCEMENT: Add comprehensive test suite for automatic Insets support | 11 | 4 (36.4%) | 6 (54.5%) | 0 | 0 |
| 299 | Updated for 4.57.0 | 18 | 5 (27.8%) | 5 (27.8%) | 0 | 0 |
| Total | Common measured commits | 3491 | 2011 (57.6%) | 1466 (42.0%) | 567 | 145 |

## Other files

| Index | Subject | Executable lines | Dev covered | TestPilot covered | Dev lost | TestPilot lost |
|---:|---|---:|---:|---:|---:|---:|
| 13 | EnumSet creation moved to EnumSetFactory | 35 | 31 (88.6%) | 1 (2.9%) | 0 | 0 |
| 14 | Simplifying enum handling | 5 | 5 (100.0%) | 0 (0.0%) | 0 | 0 |
| 16 | Enum and EnumSet handling improved: 1. JsonObject stores the EnumSet type (from @enum) into the JavaType, no longer a special enumType field. 2. Resolver.createInstance() now handles enum and enumSet creation using the Javatype, instance of the target type, and the the items being empty or having content to determine how to create.  In addition, old enum format is still supported. 3. Enums and EnumSets can be coerced now that they are stored in the JavaType field on JsonObject. | 17 | 16 (94.1%) | 0 (0.0%) | 0 | 0 |
| 22 | - Write complex enums without the annonymous class name, but find the appropriate parent enough, because the annonymous class name .getClass().isEnum() is false. | 22 | 19 (86.4%) | 0 (0.0%) | 0 | 3 |
| 23 | Removed Optional from getClassIfEnum() | 5 | 4 (80.0%) | 0 (0.0%) | 33 | 4 |
| 24 | Removed Optional, not a fan of it. | 1 | 1 (100.0%) | 1 (100.0%) | 0 | 0 |
| 39 | Simplified factory classes. | 32 | 29 (90.6%) | 2 (6.2%) | 55 | 77 |
| 45 | - Support Synchronized collections more accurately. - Support Checked collections getting loaded. | 43 | 23 (53.5%) | 3 (7.0%) | 0 | 0 |
| 46 |   * New custom `ClassFactory` classes are easier to write:     * See [examples](user-guide.md#classfactory-and-customwriter-examples)   * `ByteBuffer` and `CharBuffer` now natively supported.   * `CompactMap` supported added via `CompactMapFactory` and `CompactMapWriter`.   * `Sealable*` tests moved from `java-util` to `json-io` (and so have the `Sealable*` classes). | 180 | 47 (26.1%) | 29 (16.1%) | 3 | 0 |
| 47 | Time and Date classes compressed down to single String field | 26 | 14 (53.8%) | 1 (3.8%) | 67 | 0 |
| 48 | - All older Java date-time and newer temporal classes output in single String in Map format - Formatters default to more industry standard formats - Many new test cases added | 83 | 78 (94.0%) | 41 (49.4%) | 13 | 14 |
| 49 | Added support for Pattern and Currency | 23 | 8 (34.8%) | 4 (17.4%) | 0 | 0 |
| 50 | Uniformizing Writers ahead of making them data-driven (config-driven) | 64 | 55 (85.9%) | 21 (32.8%) | 0 | 0 |
| 55 | Replaced hintType (Class) with fullType (Type) in JsonValue. Now the full Generic information is kept | 12 | 9 (75.0%) | 9 (75.0%) | 0 | 2 |
| 63 | Down to 10 calls to jsonObj.getJavaType left.  Still a few places Type not being set | 3 | 3 (100.0%) | 0 (0.0%) | 0 | 0 |
| 65 | - TypeUtilities added. - Down to 4 main uses of jsonValue.getJavaType() - need to eliminate those 4 then we can remove the javaType field. | 174 | 92 (52.9%) | 44 (25.3%) | 0 | 0 |
| 66 | 2 failing tests related to CompactMap - It is not locating the CustomReader for it. | 1 | 1 (100.0%) | 0 (0.0%) | 2 | 1 |
| 69 | Improvements to the markUntypedObjects code. | 2 | 1 (50.0%) | 0 (0.0%) | 0 | 0 |
| 71 | Generic type resolution improvements | 36 | 28 (77.8%) | 11 (30.6%) | 0 | 0 |
| 79 | #### 4.50 Major Improvements to Type Resolution and API Usability * **Enhanced Type System Support**   * `json-io` now leverages `java-util`'s sophisticated `TypeUtilities` framework to provide comprehensive resolution of complex Java generics:       * Full support for `ParameterizedTypes` (e.g., `Map<String, List<Person>>`)       * Proper handling of `GenericArrayTypes` for arrays with generic components       * Resolution of `TypeVariables` in generic class hierarchies       * Support for `WildcardTypes` (`? extends`, `? super`) in generic declarations       * These improvements enable more accurate field type inferencing during Java object resolution, particularly for complex nested generic structures. * **New Type-Aware API Capabilities**   * Added advanced type specification via the new `TypeHolder` class:       * Enables capturing and preserving full generic type information at runtime       * Allows specifying complex parameterized types as deserialization targets       * Example: `new TypeHolder<Map<String, List<Person>>>() {}`   * The `JsonIo` class now accepts `TypeHolder` instances, allowing precise type targeting beyond what's possible with raw `Class` references alone. * **Fluent Builder API for Improved Developer Experience**   * Introduced a new fluent builder pattern through the `JsonIo.toJava()` API family:       * More intuitive, chainable API that clearly separates the input source from the target type       * Provides dedicated methods for different input types (String, InputStream, JsonObject)       * Offers type-specific terminal operations:           * `asClass(Class<T>)` for simple class-based conversion           * `asType(TypeHolder<T>)` for generic type conversion       * Examples:         ```java         // Simple class conversion         Person person = JsonIo.toJava(jsonString, options).asClass(Person.class); | 11 | 1 (9.1%) | 1 (9.1%) | 0 | 0 |
| 97 | Better format for CompactMap | 85 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 98 | - Improved CompactMap and CompactSet JSON format. - Added many new tests. | 139 | 2 (1.4%) | 2 (1.4%) | 2 | 0 |
| 115 | Merge pull request #313 from jdereg/codex/fix-test-failures-in-json-io-build | 11 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 151 | Merge pull request #348 from jdereg/codex/fix-failing-testmutationmethods-test | 10 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 152 | Merge pull request #349 from jdereg/codex/fix-failing-testviewsets-assertion | 1 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 153 | Merge pull request #350 from jdereg/codex/fix-testsortedsetconstructor-failure | 2 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 154 | Merge pull request #351 from jdereg/codex/fix-testcollectionconstructormakescopy-failure | 2 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 155 | Merge pull request #352 from jdereg/codex/fix-failing-test-for-mutation-methods | 7 | 0 (0.0%) | 0 (0.0%) | 0 | 0 |
| 289 | Security: Add permanent security limits for ReadOptions | 152 | 0 (0.0%) | 0 (0.0%) | 0 | 4 |
| Total | Common measured commits | 1184 | 467 (39.4%) | 170 (14.4%) | 175 | 105 |

Production-change commits: 166. Commits with zero executable changed lines: 14. Commits without an executable-line measurement: 30.
