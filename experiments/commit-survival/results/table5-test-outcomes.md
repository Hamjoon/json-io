# Table 5. Test outcomes

Always pass: passes at every evaluated commit. Recovered: did not pass at one or more evaluated commits and passes at the last one. Broken at end: does not pass at the last evaluated commit, split by its state there. Broken commits: evaluated commits where a method did not pass, over methods with at least one.

| Group | Methods | Always pass | Recovered | Broken at end | Compile failure | Run failure | Absent | Broken commits: median | min | max |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 1015 | 434 (42.8%) | 290 (28.6%) | 291 (28.7%) | 254 | 37 | 0 | 87 | 1 | 149 |
| Ouédraogo | 1114 | 727 (65.3%) | 0 (0.0%) | 387 (34.7%) | 334 | 53 | 0 | 119 | 6 | 149 |
| KTester | 2105 | 1454 (69.1%) | 44 (2.1%) | 607 (28.8%) | 472 | 135 | 0 | 126 | 2 | 150 |
| TestPilot | 1097 | 902 (82.2%) | 17 (1.5%) | 178 (16.2%) | 83 | 95 | 0 | 119 | 2 | 150 |
