# Table 6. Per-test changed-line coverage

A pair is one test method at one evaluated commit with at least one executable changed line, where the method ran (passing or failing). A pair touches when the method executes at least one of that commit's changed lines.

| Group | Union covered / executable | Pairs | Pairs touching | Mean coverage, all pairs | Mean coverage, touching pairs | Best single test, mean over commits | Methods with pairs, none touching | Methods without a pair |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 2518 / 4675 (53.86%) | 96469 | 37147 (38.5%) | 10.90% | 28.32% | 47.45% | 118 / 1015 | 0 / 1015 |
| Ouédraogo | 1225 / 4675 (26.20%) | 102018 | 1295 (1.3%) | 0.19% | 14.84% | 23.58% | 690 / 1114 | 0 / 1114 |
| KTester | 1790 / 4675 (38.29%) | 207324 | 8198 (4.0%) | 0.62% | 15.56% | 38.00% | 956 / 2105 | 0 / 2105 |
| TestPilot | 1775 / 4675 (37.97%) | 125454 | 13257 (10.6%) | 2.75% | 26.03% | 38.30% | 361 / 1097 | 0 / 1097 |

The union is line-weighted over all commits. The per-test means are pair-weighted. A method without a pair was not observed at any commit with executable changed lines (its group's coverage was unavailable there, or the method did not run): whether it touches changed lines is unknown.
