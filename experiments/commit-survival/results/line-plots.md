# Line plots: survival rate and coverage by commit

json-io, *t* = 4.30.0 (a6f9b6bb), 300 first-parent commits after *t*, four groups (Dev, Ouédraogo, KTester, TestPilot). Three measures are drawn under two regeneration policies: one-time generation, where the sets of *t* are kept for the whole range, and regeneration at each release, where every group is regenerated at 4.51.0 (#102, cc6bf54b) and 4.55.0 (#231, 32b011eb) and Dev becomes the developer tests of that commit.

Every plotted value is taken from the files of this branch listed below. A percentage is the count in the file divided by its denominator in the same file.

| Figure | Measure | Policy | Source file |
|---|---|---|---|
| 1 | Survival rate | One-time generation | [`survival.csv`](survival.csv) |
| 2 | Changed-line coverage, cumulative from *t* | One-time generation | [`changed-lines.csv`](changed-lines.csv) |
| 3 | Whole-project line coverage | One-time generation | [`coverage-total-by-commit.csv`](coverage-total-by-commit.csv) |
| 4 | Survival rate | Regeneration at each release | [`release-reset/survival.csv`](../../regen-policies/results/policy/release-reset/survival.csv) |
| 5 | Changed-line coverage, cumulative from *t* | Regeneration at each release | [`release-reset/coverage-commits.csv`](../../regen-policies/results/policy/release-reset/coverage-commits.csv) |
| 6 | Whole-project line coverage | Regeneration at each release | [`release-reset/coverage-total-by-commit.csv`](../../regen-policies/results/policy/release-reset/coverage-total-by-commit.csv) |

How to read the figures:

- The x axis is the commit number; #0 is *t*. Of the 300 commits 150 are evaluated. 120 change neither production code nor a build file and are skipped, and 30 do not build.
- Survival rate (figures 1 and 4): the tests of the current set that pass at a commit, divided by the size of that set. A commit that is skipped or does not build keeps the previous value.
- Changed-line coverage (figures 2 and 5): of all executable lines changed from *t* up to a commit, the share executed by the tests of the group that run, passing or failing. It has a value at the 122 evaluated commits that change executable lines (4,675 lines in total); the line joins these commits.
- Whole-project line coverage (figures 3 and 6): the share of a commit's executable production lines executed by the tests of the group that run, passing or failing. It has a value at *t* and at the 150 evaluated commits; the line joins these commits. The number of executable lines grows from 4,236 at *t* to 6,395 at #299.
- In figures 4 and 6 a line breaks where the set is replaced, and the value at the regeneration commit is that of the new set. Figure 5 is cumulative from *t*, so its lines continue; after a regeneration the lines counted are those executed by the new set.
- The y axes run from 20% to 100%. The lowest plotted value is 24.7%.
- The value printed at the right end of a line is the value at #299, the last evaluated commit.

## One-time generation

![Figure 1. Survival rate by commit, one-time generation](figures/fig1-survival-rate-one-time-generation.png)

![Figure 2. Changed-line coverage, cumulative from t, one-time generation](figures/fig2-changed-line-coverage-one-time-generation.png)

![Figure 3. Whole-project line coverage by commit, one-time generation](figures/fig3-whole-project-coverage-one-time-generation.png)

## Regeneration at each release

![Figure 4. Survival rate by commit, regeneration at each release](figures/fig4-survival-rate-release-regeneration.png)

![Figure 5. Changed-line coverage, cumulative from t, regeneration at each release](figures/fig5-changed-line-coverage-release-regeneration.png)

![Figure 6. Whole-project line coverage by commit, regeneration at each release](figures/fig6-whole-project-coverage-release-regeneration.png)
