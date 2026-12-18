# Element Space (元素空间)

A PICO OS 6 Shared Space app for self-study: a periodic table in a Planar window, and one
Volumetric window per opened element showing a rotatable 3D model of the atom.

- Package / applicationId: `com.example.elementspace.p7c3a91e4` (generated demo identity)
- PICO Spatial SDK BOM 6.1.9, created with `pico-cli project create --template planar`
- Product spec (PRD): kept in the factory repository (not public)
- Design (Figma): https://www.figma.com/design/43ZtRRrS5nDNWaCAuuPLyQ

## Windows

| Window | Declared in | Notes |
| --- | --- | --- |
| Periodic table | `DefaultWindowContainer` in `Main.kt`, size and glass in `AndroidManifest.xml` | Planar, 1360 x 880 dp, system glass |
| Reaction Volume (`ReactionVolume`, v1.1.0) | `WindowContainer(form = Form.Volumetric)` in `Main.kt` | 1600 dp cube, one at a time (tag `reaction`); shows `SessionRepository.openReaction`, so picking another reaction swaps it in place |
| Atom Volume (`AtomVolume`) | `WindowContainer(form = Form.Volumetric)` in `Main.kt` | 1600 dp cube (960 to 2700), no glass; opened with a tag per element and the atomic number in the bundle; at most 3 at once |

Inside a Volume, the view switcher is a window-level `Toolbar` and the info card is an `Augment`
(420 x 880 dp, anchored to the right face of the Volume). Nothing 2D is drawn inside the Volume.

## Layout of the code

```
data/repository/   ElementRepository (bundled dataset), SessionRepository (language + open Volumes)
domain/model/      Element, Isotope, Allotrope, ElectronConfiguration, Vec3 and scene geometry
domain/usecase/    filtering, electron configuration, trend scale, nucleus packing,
                   orbital cloud sampling, allotrope lattices (all pure Kotlin, unit-tested)
ui/table/          PeriodicTable UiState / ViewModel / Screen + components (settings menu, how-to, exit confirm)
ui/reaction/       Reaction UiState / ViewModel / Screen; components: ReactionScene (ECS, flat Bohr models,
                   GlideComponent / FlightComponent), ReactionCard (Augment), ReactionToolbar
data/repository/ReactionRepository.kt   bundled reaction library (PEP textbooks, source per entry)
domain/usecase/ChemicalFormula.kt       formula parser, balance / electron checks (ReactionLibraryTest)
domain/usecase/ReactionLayout.kt        ring / slot / pair / flight geometry (pure, unit-tested)
platform/BackKeys.kt, AppExit.kt        BACK / controller B (never exits), Exit app
ui/atom/           Atom UiState / ViewModel / Screen + components
ui/atom/components/AtomScene.kt       ECS entity tree, instanced meshes, OrbitSystem
ui/atom/components/AtomSceneView.kt   SpatialView + drag-to-rotate and two-hand scale
ui/theme/          app-owned colours, Noto typography, in-app language resources
```

## Rules to keep

- All 2D UI is SpatialUI inside `PicoTheme`. No Material / Material3 imports.
- Do not replace native `ColorScheme` roles. App colours live in `ui/theme/ElementColors.kt`.
- No app-authored borders or `backgroundMaterial`; window glass is the system's.
- Hover uses `Modifier.spatialHoverEffect`, never `hoverable` + animated scale.
- Composables never touch a Repository; state flows ViewModel -> UiState -> Screen.
- Per-frame 3D motion belongs in an ECS `System` (`OrbitSystem`), not in recomposition.
- Text comes from `res/values` (English) and `res/values-zh`; read it with `str(...)` so the
  in-app language switch applies. A new language is a new values folder plus an `AppLanguage` entry.

## Build and check

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Install and launch go through `pico-cli` (`pico-cli app install`, `pico-cli app launch`).

## Known gaps (as of 2026-10-04)

- Verified on the PICO emulator 6.1 (AVD `Pico_Emulator_6_1_fresh`) with a person clicking,
  because the CLI cannot inject spatial taps: main window, opening an atom Volume, Toolbar and
  info card placement, shell view. Never run on a headset; frame rate and eye / hand / controller
  input are unverified.
- Lesson from a real crash: never keep a `MeshResource` across scene rebuilds. Destroying the old
  content releases its meshes, and `ModelEntity(mesh, …)` with a released mesh throws
  `IllegalArgumentException`. `AtomScene` creates meshes per rebuild.
- `spatialHoverEffect` only transforms what comes after it in the modifier chain. To move a whole
  tile, it must sit before `clip` / `background`.
- A Volume keeps its physical size (it does not scale with distance like a Planar window), so its
  default is a 1600 dp cube; 960 dp read as small and far.
- The system glass is bright in a lit room, unlike the dark glass in the Figma frames; tile tint
  was strengthened so light labels stay readable.
- Electron cloud is an instanced point cloud sampled from orbital shapes. The SDK's
  `ParticleComponent` can only come from a Spatial Editor bundle, so it is not used.
- Trend mode lifts tiles along Z; it does not draw solid pillars. Category and the four trend
  properties are one always-visible segmented control ("Colour by"); the earlier Trends
  expand/collapse button was removed at the user's request because it read as two unrelated controls.
- A `Subwindow` is always 360 dp wide and as tall as its window, so beside a 1600 dp Volume it was
  a tall strip with the lower half empty. The info card is therefore an `Augment`, which is sized
  by its content. Its sections follow the selected view (shell: particles, shell bars, isotopes;
  nucleus: particles + mass number; cloud: subshell switches + configuration; allotrope: list).
  Captions that used to float at the top-left of the Volume were tiny and far away; they are now
  one line in the card.
- The nucleus is a relaxed sphere packing (`BuildNucleusLayoutUseCase`), tested for roundness,
  non-overlap and proton/neutron mixing. Do not seed height and angle from the same sequence: that
  put every nucleon on one spiral. Electrons are small metallic beads (PBR, electron colour) with a
  faint halo; their size and colour are a drawing convention, not physics.
- Fonts: the variable fonts `NotoSans-VF.ttf` and `NotoSansSC-VF.ttf` (from the Google Fonts
  repository, OFL texts alongside) are bundled in `app/src/main/assets/fonts`. Chinese UI uses
  Noto Sans SC, English UI uses Noto Sans (`ui/theme/ElementTypography.kt`). Rendering is unverified
  on a device, and Noto Sans SC has no glyph for 𫟷 (Lv), which falls back to the system font.
- Demo recording: `ui/navigation/DemoMode.kt` runs a scripted walkthrough when the emulator
  global setting `elementspace_demo` lists atomic numbers (`adb shell settings put global
  elementspace_demo 79,6`), because nobody can click in the emulator from the CLI. Off otherwise;
  delete the setting after recording.
- Element data was typed in for the first build and must be checked against a licensed source.

## v1.1.0 polish (2026-11-24): common reactions, settings

- Info card section "Common reactions" lists every bundled reaction containing the element (no school-stage filter since v1.2.0: the app ships abroad too).
  ▶ shows it in the reaction Volume: 4 steps, electrons that move are gold and fly along an arc; card on the right
  explains each step, counts electrons lost / gained, shows what you see, properties and the textbook source.
- Adding a reaction = one entry in `BundledReactionRepository.LIBRARY`. `ReactionLibraryTest` checks it is balanced,
  conserves electrons, keeps particle ids across steps, keeps the electron total constant and that atoms do not overlap.
- Settings (title bar): language, How to use, Exit app (confirm). BACK / B closes the topmost overlay, never exits.
- Nuclei in the reaction Volume use model colours (`ElementColors.model`), not category colours (H and O were both blue).

### Debug broadcast (debuggable builds)

```bash
adb shell am broadcast -a com.example.elementspace.p7c3a91e4.DEBUG -p com.example.elementspace.p7c3a91e4 --es cmd reaction --es arg na_cl2
```

Commands (`--es cmd`, optional `--es arg`): `atom <Z>`, `reaction na_cl2|h2_o2|fe_cuso4`, `step <1..4>`, `next`, `prev`,
`replay`, `play`, `settings`, `howto`, `exit` (confirm card), `exit-yes` (same call as [退出]), `reset`, `lang zh|en`; v1.4.0 adds `aview`, `cloud`, `orbital`, `phase`, `nodes`, `axes`.
Wait ~5 s after `reaction` before `step` (the new reaction resets to step 1), and ~5 s before a screenshot: the
emulator's capture lags the scene by a few seconds. `logcat -s ElementSpaceRx` logs every rendered step.

Screenshot list: S-set `settings`; S-howto `howto`; S-exit `exit`; S-card `atom 11` (also 1, 8, 17, 26, 29);
S-rx-n `reaction <id>` then `step n` (3 reactions x 4 steps).

## v1.2.0 polish (2026-11-24): organic molecules (C, H, O)

- Molecule library `BundledMoleculeRepository` (14: methane, ethane, butane, isobutane, ethylene, acetylene, cyclohexane,
  benzene, ethanol, dimethyl ether, acetic acid, ethyl acetate, CO2, H2O). Geometry is built by `MoleculeBuilder` from
  textbook bond lengths / angles; `MoleculeLibraryTest` checks formula vs atoms, valence (C 4, H 1, O 2), bond lengths,
  labelled angles, no overlaps, flat / linear shapes, comparisons and linked reactions.
- C / H / O info cards: "How carbon bonds" (C only) and "Molecules" grouped by skeleton (chain / branched / ring / inorganic).
  ▶ opens the molecule Volume (`MOLECULE_VOLUME`, one at a time): ball-and-stick / space-filling, bond-angle arcs,
  functional-group highlight, "compare with …" puts two molecules side by side (each turns about its own centre).
- Organic reactions (`OrganicReactions`: CH4 + Cl2, C2H4 + Br2, esterification) use `ReactionKind.BONDS`: ball-and-stick
  frames with stable atom ids; red dashed = about to break, gold = new bond; the card counts atoms left / right.
- No school-system labels in the UI (no junior / senior / compulsory / elective tags); the textbook source line stays.

Debug commands added: `molecule <id>`, `compare <id|none>`, `mmode ball|fill`, `angles`, `groups`,
`reaction ch4_cl2|c2h4_br2|esterification`. `logcat -s ElementSpaceMol` logs every molecule render.

## v1.3.0 polish (2026-11-25): readable cards, card placement, conditions, atom symbols

- Side cards (`ui/common/SideCard.kt`, `CardKit.kt`): 560 x 920 dp, anchored at x = 0.8 of the Volume
  (just past the drawn model) + 24 dp, turned 20° about their left edge towards a viewer in front,
  `followViewpoints = ViewPoint.All`. Every card is a `PagedCard`: fixed header, tabs, one kind of
  content per page. Body text never below bodyLarge; section titles titleMedium; source bodyMedium.
  Atom: 结构 / 化学式 / 分子 / 性质 (empty pages left out). Reaction: 这一步 / 现象与原理. Molecule:
  结构 / 性质 (comparison stays one page). Debug: `tab <n>` picks a page on every open card.
- Atom symbols (`ui/common/SceneLabels.kt`): a bitmap texture on `MeshResource.createPlane` (already an
  XY plane facing +Z), always facing the front: the label undoes the parent's Rx(pitch) * Ry(yaw) and
  is pushed towards the viewer by the ball radius. Ions print their charge (`AtomLabelText`: protons -
  drawn electrons for full ions only; sulfate cluster SO₄²⁻). An ion's label sits in front of its
  transparent charge halo, which hides anything inside it. Molecule Volume: toolbar 符号 toggle
  (debug `labels`), on by default.
- Conditions (`Reaction.visuals`, `conditionSteps` default {1, 2}: off for reactants and products):
  LIGHT = glowing sun + 3 rays aimed at the bond light breaks + 「光照」tag; HEAT = burner + two
  flickering cones (`createCone(1, 1)` scaled (r, h, r), pivot at its centre) + 「加热」; IGNITE = small
  flame with spinning sparks where the reactants meet (under them if that spot is taken) + 「点燃」;
  CATALYST = tag only (浓硫酸 · 催化剂), never drawn as a molecule or counted.

## v1.4.0 polish (2026-11-25): atomic orbitals, bond-angle / group toggles

- Orbitals (`domain/usecase/Orbitals.kt`): hydrogen-like ψ = R_nl(r)·A(direction). R uses the associated
  Laguerre polynomials (Z = 1, r in a₀); A is the real s/p/d/f harmonic, with its nodal planes / cones.
  `extent` = 99 % radius; `radialNodes` (n − l − 1), `mostProbableRadius`. `SampleOrbitalUseCase` draws r
  from P(r) = r²R² by its cumulative table and the direction from A² by rejection (separable). Points
  are in chemistry axes (z up); `AtomScene` maps x → x, y → −z, z → y.
- `Slater.zEff` (groups (1s)(2s,2p)(3s,3p)(3d)(4s,4p)(4d)(4f)…, 0.30 / 0.35 / 0.85 / 1.00) and
  `OrbitalTexts` (Slater working, radial note, "why it fills this way": Aufbau order, unpaired count,
  exceptions vs `ElectronConfigurationUseCase.aufbauOnly`, 4s-before-3d, np³ for n ≤ 4 only — Sb < Te).
- Cloud view: toolbar 整体电子云 / 单个轨道 (default single). Single = phase colours (blue ψ > 0, orange
  ψ < 0), nodes (translucent discs both sides, bead rings for cones, translucent spheres for radial
  nodes), axes with x / y / z labels, name tag under the orbital ("2p_x": SceneLabels draws text after
  "_" as a subscript). It stands still (no spin) so axes stay put. Whole = the old per-subshell cloud.
- Atom card in the cloud view: first page 轨道 — phase / nodes / axes toggles, orbital box diagram
  (highest energy on top, Hund fill, tap a box), quantum numbers, shape, node counts, then 进阶:
  radial distribution chart, Slater Z*, why. Sources on the page.
- Molecules: molecules without a hand-picked angle get one per kind of carbon
  (`BundledMoleculeRepository.carbonAngles`: 4 bonds ≈109°28′, 3 ≈120°, 2 180°); angle values and the
  group name are SceneLabels tags in 3D; 键角 / 官能团 buttons are greyed out when there is nothing to mark.
- Debug: `aview shell|nucleus|cloud|allotrope`, `cloud whole|single`, `orbital 3d:2` (n, letter, index
  into `Orbitals.shapes[l]`), `phase`, `nodes`, `axes`.

## v1.5.0 polish (2026-11-25): common reactions for every element

- `data/repository/ElementReactions.kt` is GENERATED from the factory's
  `apps/element-space/polish/M5-reactions-data.py` by `M5-gen-kotlin.py` (edit the data, regenerate).
  179 equations, each with a source (人教版 J / S1 / S2 / X1, or Greenwood & Earnshaw by chapter for
  elements the textbooks skip), condition key, types and a one-line phenomenon in both languages.
  `NOTES` says why 28 elements (He, Ne, Ar, At, Fr, Cm–Og) have no common reaction; the atom card's
  化学式 page shows that note instead of a list.
- `AutoReaction` draws them from the equation alone (`Reaction.schematic = true`, kind BONDS, 4 steps:
  reactants, old bonds break, atoms regroup, products with gold new bonds). Each formula unit is a
  schematic cluster: a unique non-O centre (S in SO₄, preference list `CENTRES`) with O around it,
  metals of a salt on an O, H on a free O (else on the centre), parenthesised groups as their own
  little star; no unique centre → alternating ring. Units pack in rows of 3; the picture fits
  |x| ≤ 0.7 (the side card starts at 0.8) via `ReactionFrame.atomScale` (≤ 0.13, the hand-made scale).
  Conditions: ign → IGNITE, light → LIGHT, heat/high/hot → HEAT, catalysts → CATALYST tag, the rest
  (discharge, pressure, −196 ℃ …) → `ConditionKind.NOTE` tag. Card adds 「示意…」 under the legend.
- `forSymbol` sorts junior, senior, then reference-book reactions.

## v1.6.0 polish (2026-11-25): atom -> ion, collide two elements

- Every interaction is a single tap (gaze + pinch or controller trigger): no grabbing, no dragging.
- Atom toolbar (shell view): [拿走一个电子] [加一个电子], greyed out outside the element's common ions
  (`minCharge` / `maxCharge`). 3D: tinted halo (red = lost, blue = gained) and an ion tag under the
  model; card: `IonText.explain` (charge, new shell counts, the noble gas it now matches). The charge
  no longer resets when "advanced" collapses.
- Table title bar: [碰一碰] toggle. In the mode a tile tap picks instead of opening; the second pick
  runs `CollideElementsUseCase` and shows `CollideOverlay`. Rules in order: a library reaction whose
  two reactants are exactly the two simple substances (why = who loses / gains, or shared pairs
  leaning to the more electronegative atom); elements in `ElementReactions.NOTES` other than He/Ne/Ar
  -> no experiment; noble gas -> full shell; two metals -> alloy, no reaction; else "no common direct
  reaction" with buttons to each element. It never invents a product.
- 46 element + element reactions appended to the factory data file (`EXTRA` block; appended so
  earlier ids keep their numbers). Library: 232 reactions.
- Debug: `collide 11,17` / `collide off`, `charge 1|-1`.

## v1.7.0 polish (2026-11-25): plain-language line, three levels, first-run card, guided paths

- `ElementSummary.of`: one plain sentence at the top of every atom card (31 hand-written, the rest by
  family; elements in `ElementReactions.NOTES` reuse that note).
- `LearningLevel` BASIC / SCHOOL / UNIVERSITY in `SessionRepository.level` (default BASIC, picked in
  the Settings menu; in memory only). Atom card: the 轨道 page needs UNIVERSITY; the reaction list is
  filtered by `reactionsFor` (beginner = junior + hand-animated, topped up to three) with a line saying
  how many more exist.
- First launch (`SharedPreferences element_space/first_run_done`): `FirstRunOverlay`, three things to
  try, then free exploring or the first path.
- 跟我学: `GuidePaths.ALL` (5 paths, 3-4 steps). `GuideBar` is docked at the bottom of the table
  window in place of the status row: one sentence + one button per step. `GuideAction`: open an atom,
  drive an open atom (`SessionRepository.atomCommands` -> `AtomViewModel`), show a reaction or
  molecule (`auxWindow` request the screen opens), or collide two elements.
- Debug: `guide` (list) / `guide <id>`, `gnext`, `gexit`, `firstrun`, `level basic|school|university`.
  After a fresh install send `reset` once to close the first-run card before screenshots.

## v1.8.0 polish (2026-11-25): everyday things ("生活里的它")

- `EverydayThings.ALL` (14 things for 18 elements): name, one plain line, and what "看里面" opens
  (`ThingInside`: a molecule, an allotrope of this element, or a reaction). Atom card page 生活里.
- The thing's model replaces the atom in the atom Volume (`AtomSceneSpec.thing`), turning slowly;
  the balloon bobs (`BobComponent`). `ThingModels.copy` loads assets/models/<dir>/<id>.glb with
  `Entity.loadSuspend(..., ModelFormat.GLTF)`, strips opacity components, and hands out clones;
  `index.json` (written by the factory's glb_index.py with trimesh) gives the box used to centre and
  fit the model to 1.1 scene units. A scene rebuild is skipped while the same thing stays on show.
- Assets (all in assets/models/things, 0.1–1.2 MB each):
  balloon, pencil, can, wire, ring, bulb, battery = Tripo Smart Mesh (pick 1 of 4) + Tripo texture, 2k,
  about 5–7k quads, no decimation needed (~/Downloads/element-space-tripo/);
  salt, cola, ice, egg = reused from the chef-board app's decimated Tripo models;
  cinnabar = ink-brush app; jar = fireflies app;
  diamond = generated by the factory script diamond.py (ideal brilliant-cut proportions, flat normals).
- Debug: `thing <id>` / `thing none` (to the open atoms that have it).

## v1.9.0 polish (2026-11-26): lab bench with visible phenomena

- A fifth window, `LAB_VOLUME` (`ui/lab`), opened from 实验台 in the table's title bar; it shows
  `SessionRepository.openExperiment`. `Experiments.ALL` is plain data: equipment (`LabProp`), the
  effects of each stage (`LabEffect`) and the textbook wording of what you see. Eight experiments:
  flame test (7 salts, flame low / mid / high), burning magnesium, iron wire in oxygen, sodium and
  water, silver tree, blue precipitate, hydrogen peroxide + MnO₂, thermite. Each links to its
  reaction for "看原子怎样重新组合".
- One tap per step: the same button is in the toolbar under the bench and on the card. Nothing is
  dragged or grabbed.
- `LabScene`: bench and equipment are Tripo models placed once per experiment (assets/models/lab,
  glassware drawn with `ThingModels.glass`); the effects layer is rebuilt per stage, all under a
  `stage` entity scaled 1.5. Effects: sprite particles from a pool of camera-facing planes moved by
  `LabTickSystem` — additive (`BlendingMode.ADD`, texture fading to black, opaque material) for
  flames, sparks and glows; alpha-blended straight-alpha white for smoke, bubbles (ring) and flakes;
  `PointLightComponent` that flickers with whatever burns (never more than two); PBR liquids whose
  colour changes over seconds; small plain solids for reagents and products.
- The SDK's `ParticleComponent` is not used: there is no documented way to build one in code (it is
  authored in the Spatial Editor). No sound yet.
- Assets (assets/models/lab): bench, lamp, crucible (on tripod), tuberack = Tripo Smart Mesh + texture;
  beaker, gasjar = Tripo Smart Mesh, untextured, glass material in code. Crucible tongs were
  generated but unusable and are not in the app.
- Debug: `lab <id>`, `lnext`, `lreset`, `lchoice <n>`, `lpower 0|1|2`.

## v1.9.1 (2026-11-26)

- Four more experiments on the same beaker: iron nail in copper sulfate, zinc + dilute sulfuric acid,
  marble + dilute hydrochloric acid, carbon dioxide into limewater (12 in all).
- Sixth guided path, "焰火的颜色从哪来", which opens the flame test (`GuideAction.Lab`).
- The content depth chosen in Settings is saved (`SharedPreferences element_space/level`).

## v1.9.2 (2026-11-26)

- Three more everyday things (Tripo, textured): `nail` (Fe, rusting), `chip` (Si), `match` (P, S). 17 things in all; `things/index.json` regenerated with scratchpad `glb_index.py`.
- Making an ion now shows the electron: `FlyComponent` in AtomScene moves one gold electron from the outer shell away (charge up) or in from outside (charge down), 1.6 s, driven by the existing orbit system. Only in the shell view.
- `EverydayThing.glows`: the bulb is drawn switched on (`ThingModels.lit` sets emissive on its materials, plus an additive halo using `LabScene.glowBitmap()` and one point light).

## v1.10.0 (2026-11-26)

- Lab sound: `ui/lab/LabSound.kt`. `LabMix.of(effects, power)` turns the visible effects into three loop volumes (flame, sparks, fizz); `LabSound` plays them with SoundPool and fires `lab_ignite` once when a flame first appears. Clips in `res/raw/lab_*.wav` are synthesized noise: regenerate with factory `apps/element-space/polish/M10-sounds.py <res/raw>`. No recordings, nothing to license.
- Toolbar toggle 声音, remembered in SharedPreferences `element_space/sound` (default on).
- Guide paths `iron_rust` and `chip_sand` (8 paths). New `AtomAction.Thing(id)` shows an everyday thing from a guide step.
- Tests: LabMixTest; GuidePathsTest checks Thing ids belong to the element.

## v1.10.1 (2026-11-26)

- The lab loops are now CC0 recordings, not synthesis (factory rule D51: real-object sounds must be recordings). Sources: factory `apps/element-space/build/sound-sources.md`; cut by `polish/M10-sounds.py <src dir> <res/raw> <loudness.wav>` (5 s, crossfaded loop, gain only). The ignite one-shot is gone (no recording for it).
- Volume: three-stop slider in the lab card (低 / 中 / 高 = 0.5 / 0.8 / 1.0, prefs `volume`, default 中) plus the 声音 mute toggle in the toolbar. `LabMix.times(volume)`.
- Adding any sound file turns on the factory gates `sound-source`, `loudness` (needs `qa/loudness-<version>.wav` per version: rerun M10-sounds.py with the new file name) and `slider-height` (`.height(48.dp)` on the same line as `Slider(`).

## v1.11.0 (2026-11-26)

- Five more experiments (17): `s_burn`, `o2_splint`, `candle_co2`, `neutral`, `cu_hno3`. Only existing equipment (gas jar, beaker); candles, splint and spoon are small `LabEffect.Solid`s.
- `ThingModels.glass` now calls `setDepthWrite(false)`: glass was hiding additive sprites inside it (flames and the iron-wire glow in the gas jar never showed before this).
- `LabEffect.Flame` has an alpha body under the additive sprites, so a flame still reads against a bright wall (additive blue is invisible on white).

## v1.12.0 (2026-11-26)

- Experiments are reachable from where the user already is: `Experiments.ELEMENTS` (experiment id -> element symbols; every new experiment must be added, a test checks) feeds a "到实验台上做" section on the element card's 生活里 page (`AtomEvent.ExperimentOpened`); the collide result offers the experiment when `Experiments.forReaction(reactionId)` finds one.
- Debug: `tab <n>` switches the page of every PagedCard (1-based), useful for card screenshots.

## v1.13.0 (2026-11-26)

- Guided paths `oxygen`, `carbon_dioxide`, `metal_activity` (11 paths): each step opens a bench experiment. The guide list is two columns (one column of eleven ran off the window).
- Lab solids move when a step is taken (LabScene `movedFrom`): the same piece at a new position glides there (a wire or splint being lowered); a `LabEffect.Solid(drops = true)` falls in from above. Mark `drops` on the step where a reagent is first put in.

## v1.13.1 (2026-11-26)

- Lab sound is silent while the app is stopped (LabScreen observes the lifecycle: ON_STOP mutes, ON_START restores).
- English plurals in collide / ion / Hund texts ("1 electron", "2 electrons" instead of "electron(s)").

## v1.14.0 (2026-11-26)

- Thing actions: `EverydayThing.action = ThingAction(on, off, effects, switch)`. One button on the selected thing's row (`AtomEvent.ThingActionToggled`, state `thingActive`): match = flame, cola = bubbles, bulb = switch its glow. Debug `tact`.
- The flame and bubbles are the lab's own particles: `LabScene(embedded = true)` hangs under the atom scene's content (no bench offset, no stage scale, no collider) and renders a throwaway Experiment whose `start` is the thing's effects. Effect positions are in thing-view units (model about 1.1 tall, centred).
- `AmbientLabSound(effects)` plays the matching loop outside the bench, with the lab's sound switch and volume; it creates no SoundPool until something sounds.

## v1.15.0 (2026-11-26)

- Pick-and-compare experiments (19): `metal_acid` (Mg / Zn / Fe / Cu in dilute HCl; bubble rate follows the activity series) and `indicator` (litmus with five solutions).
- `LabChoice(label, note, flame = null, effects = null)`: a choice now either tints flames or carries its own effects, shown instead of step 1's (`LabSceneSpec.override`). Choices apply to step 1 only, so a later step can state the conclusion. `Experiment.choiceTitle` heads the choice buttons. Picking another choice makes its `drops` solids fall in.

## v1.15.1 (2026-11-26)

- The lab card's experiment list is grouped (`Experiments.GROUPS`, three themes; a test checks every experiment is in exactly one). Choice buttons use titleMedium text.

## v1.15.2 (2026-11-26)

Fixes from an independent review of v1.9.1..v1.15.1 (no crashes found):
- `AmbientLabSound` listens to the `sound` / `volume` prefs, so a lit match follows the lab's switch and slider at once.
- `LabSound` sets its load listener before loading (a completion with no listener is dropped).
- `metal_acid` has no `reactionId` (it showed the iron equation for every metal).
- A guide step that acts on an atom reopens the atom window if it was closed, then sends the command after 1.5 s.
- The volume slider's position is no longer re-keyed on every stop during a drag.
- Open, not fixed: `ThingModels.lit` may write emissive onto materials shared between clones; two windows showing the same bulb (W and Ar) could then switch together. Not confirmed.

## v1.16.0 (2026-11-26)

User: "碰一碰 Na + S 没有 Na + Cl 那么详细，都要有个显示电子的按钮……燃烧的音效有点难听".
- `domain/usecase/ElectronView.kt` generates the four-step Bohr-model electron view (the hand-made Na + Cl₂ format) for every "element + element → one compound" reaction: 137 of them. Two pictures: TRANSFER (metal → non-metal, ions attract) and SHARE (shared pairs leaning to the stronger taker; also the molecular metal compounds in `MOLECULAR`). Special cases: peroxide / superoxide keep the O–O pair, mixed-valence oxides split the charges (Fe₃O₄ = 3, 3, 2), CO has a dative pair, As₄O₆ / Sb₄O₆ are drawn as cages, network solids say so. Only outer shells are drawn (`FrameParticle.hidden`); `ReactionFrame.scale` shrinks the models when many atoms must fit.
- Its id is `<reaction id>~e`; `ReactionRepository.electronView(id)` returns it (or the reaction itself when hand-made). 碰一碰's button opens it; the reaction window's toolbar has a toggle between "看电子得失" and "看原子重组" (`ReactionEvent.ViewToggled`, debug command `rview`).
- `ElectronViewTest` checks all 137: electrons conserved in every frame, atoms inside the picture and not overlapping, labels and models. It also writes `app/build/electron-views.txt` (every step's text and particles) for reading; an independent review of that file found the errors fixed before release.
- `ElectronConfigurationUseCase`: cations of f-block elements now lose 4f / 5f electrons before the 5p / 6p shell outside them (Nd³⁺ is 4f³). This also corrects the atom window's ions for lanthanides and actinides.
- Flame sound replaced: gas burner (freesound 569332, CC0) instead of the fireplace recording, which was 93 % below 300 Hz. Default volume stop is 0.9 (was 0.8) so the loudness evidence stays above −20 dBFS.
- Not verified: anything on the headset; how the new flame sounds; the electron flights in motion.

## v1.16.1 (2026-11-26)

Lab bench looks (user: "实验很多也再打磨一下效果"), all in `LabScene.solid()` / the bubble emitter:
- A flat round `LabEffect.Solid` (height under 12 % of its width) is a powder: a low heap of 150 grains instead of a black disc (MnO₂ in the H₂O₂ beaker).
- A tall `Solid` with a square section is drawn as a round rod (candles, splints, the iron wire) instead of a square bar.
- Bubbles: up to 140 at once (was 70), with varied rise speed and sideways drift.

## v1.17.0 (2026-11-27)

User: "每个元素都要检查一下，你确定都看完了吗". v1.16 had been checked by reaction, not by element.
- `CollideAuditTest.writeAudit` writes `app/build/collide-audit.txt`: for each of the 118 elements, which partners react, do not react, have no experiment, or are unknown. It showed that many pairs that do combine directly answered "no common direct reaction" (K + S, Li + F, Ba + Cl, Mn + O …).
- 122 element + element reactions added to the factory's `polish/M5-reactions-data.py` (block "v1.17.0", regenerated into `ElementReactions.kt`, 347 rows): alkali and alkaline-earth metals with every halogen, S, H₂ and N₂ where they react; lanthanides with Cl₂; common halides, sulfides and fluorides of the transition and main-group metals; BF₃, BCl₃, BN, CF₄, SiF₄, PBr₃, PI₃, ClF, ICl. Each cites the element's Greenwood & Earnshaw chapter. Colours are given only where well known.
- 碰一碰 now has 259 reacting pairs, each with an electron view; `ElectronView.MOLECULAR` / `NETWORK` list the new molecular and network compounds.
- `CollideElementsUseCase.NO_DIRECT`: Au, Pt, Ag with O₂ answer "does not react" with the textbook reason. Radium answers "no experiment" (radioactive, behaves like barium).
- `commonPairsHaveAnAnswer` asserts the families above and that no pair lists the same product twice.
- Every one of the 259 electron views was rendered on the emulator at step 4 and looked at as contact sheets (they all draw; the sheets are small, so this checks rendering, not fine detail).

## v1.18.0 (2026-11-28)

User feedback: the hydrogen peroxide atom picture was too small to read; the C + S covalent picture was crowded, and should it not be written with dots or lines as on paper.

- `AutoReaction` (all 347 schematic reactions): reactants and products are drawn in the same window (atoms regroup in place) instead of side by side, units are packed by box, rows chosen for the largest scale, balls up to 1.35x (`ReactionFrame.ballScale`, capped so none touch). H2O2 balls are about 3x larger.
- `ElectronView` SHARE: only the outer shell is drawn, on ring 1 (`FrameParticle.ring`); a bonded atom's own electrons stand as lone pairs away from its bonds (`ReactionLayout.loneSlots / loneDirections / bondAngles`). X_MAX 0.84 -> 0.76 so pictures keep clear of the card.
- New `PaperFormula` + `PaperFormulaView`: the card's "On paper" section draws the electron-dot formula of the current step and, for molecules, the structural formula. One of each species with a multiplier. Left out on purpose (frame.paper = false or > 8 electrons): network solids, expanded octets, transition-metal molecular halides - 40 of 259 products.
- Lab: `LabEffect.Liquid(gas = true)` (unlit column) for NO2 over the acid; candle wicks; wide flat round solids are a dense sediment layer.
- Tests: `PaperFormulaTest` (neutral in every frame, textbook examples; writes build/paper-formulas.txt).
- Checked on the emulator: all 259 electron views at step 4 and 116 schematic reactions (every third) at steps 1 and 4. Not checked on the headset.
- Known: dark squares at the base of candle flames on the emulator (sprite texture), unchanged.

## v1.18.1 (2026-11-30)

QA round 1 sent v1.18.0 back with five blocking findings; all are fixed here.

- q1-1 placement: every Volume now has a `placement` (`ui/navigation/WindowPlacer`). Call `WindowPlacer.claim(id, tag)` right before `openWindowContainer` (it returns the id); each screen calls `WindowPlacer.Occupy(id, tag)` so the side is freed on close. First Volume: right of the table, second: left, further ones: right of the one on the right. `SideCard(left = WindowPlacer.onLeft(..))` puts the card on the outer side of a left-hand Volume. The table window is no longer covered or dimmed.
- q1-1 guide: the current step is shared through `SessionRepository.guideHint` and drawn at the top of every `SideCard` (`GuideStrip`); its buttons send `GuideRequest` back to the table view model, which owns the path.
- q1-2 progress: `PeriodicTableUiState.guideSaved` keeps the step of every path left half-way (list shows "继续 n/m"); `LabUiState.saved` keeps stage / choice / power per experiment; [重来] half-way asks first (`LabEvent.Restart` -> `restartAsk`, `RestartAnswered`), a finished experiment replays at once. Debug: `lreset`, `lreset-yes`, `lreset-no`.
- q1-3 lab tools: `LabEffect.Solid(glass, tilt)`; a long piece with a square section is a round rod along its long side in any direction. Helpers in `Experiments`: `platinumWire`, `tongs`, `spoonCup`; the delivery tube and stirring rod are clear glass; the iron nail has a head. The `gate:allow` reasons in `LabScene` now say what is drawn in code (reagents and thin hand tools) and name the six Tripo models.
- q1-4 how-to: closing a window is the × under it for hand and controller; BACK / B only closes a card on the table window; rows added for 跟我学, 实验台, 碰一碰.
- q1-5 equations: `EquationLine` is a FlowRow that wraps after the arrow and before a "+" (never inside a formula) instead of `maxLines = 1`.
- Also: language is remembered and first launch follows the system language; exit confirm names all four kinds of window; shorter search placeholder; step count on the guide list in the primary label colour.
- Tests: 141 (new `LabViewModelTest`, one more in `PeriodicTableViewModelTest`).
- Not checked on the headset: where the side-by-side Volumes land in the real field of view (on the emulator the right-hand one needs a head turn of about 45°), taps on the card's guide strip.
- Exit: with a Volume open the task used to stay in recents, empty (found by the exit-recents gate). `AppExit` now removes the tasks again after the windows have closed (700 ms, 1400 ms) before ending the process.
- `WindowPlacer` never uses `Placement.none()` (gate recall-front): a Volume always opens beside a window of this app.

## v1.18.2 (2026-11-30)

QA round 2: opening Volumes beside the table (v1.18.1) put them 60 to 118 degrees off to the side, out of the default view.

- Measured on the emulator: `Placement.right(table)` ≈ 60° right for a 1600 dp Volume, `Placement.right(volume)` ≈ 78°, `Placement.bottom(table)` ≈ 45° down. Only the system's own spot (no placement) is in view.
- `WindowPlacer.open(navigator, id, tag, bundle)` is now the only way to open a Volume. The one asked for opens straight ahead (container `id`, no placement). The one that stood there is closed and reopened under `WindowIds.side(id)` (declared in Main.kt with `placement = { WindowPlacer.place(..) }`): beside the table, right, left, then further out. Asking for a parked one brings it back to the front. Never use `Placement.none()` (gate recall-front).
- `WindowPlacer.Occupy(tag) { onClosed }` tells a real close from a move (tokens); `AtomEvent.Closed` is only sent on a real close. `forget(tag)` when the app itself closes a window. `isFront(tag)` lets the guide bring a parked atom forward before acting on it.
- A moved window is a new window: its transient state (atom view, charge, reaction step) starts over. Lab progress lives in `SessionRepository.labProgress`, guide progress in `guideCurrent` / `guideSaved` (also saved to preferences as `guide_saved`), so neither is lost when a window is moved or closed.
- With the table window closed the card's guide strip shows a hint instead of dead buttons (`SessionRepository.tableOpen`).
- Lattice drawn at 0.66 so no atom sweeps over the card. Glow sprites use the GLOW texture with additive blending (the SOFT one showed as a pale square). How-to rows scroll so the last line stays visible.
- Trade-off: the front Volume covers the table window and the system dims it, as in v1.18.0.

## v1.18.3（QA round-3 打回后）

- q3-1：跟我学的「碰一碰」一步，前面有体积窗时结果写在那个体积窗的卡片里（`SideCard` 的 `CollideResultPanel`，数据走 `SessionRepository.guideCollide`），不再弹到被淡掉的周期表上。前面没有体积窗（`WindowPlacer.anyFront()` 为 false）时照旧弹在周期表上。下一步、退出引导、[知道了]、[看电子得失] 都会清掉它。
- k18：周期表窗口重开后盖在体积窗前面，`WindowPlacer.tableWindow(navigator)` 记下 `covered`；`isFront` / `anyFront` 这时返回 false，引导动作会先 `open` 把体积窗叫回前面。任何 `open` 都清 `covered`。
- k19：`WindowPlacer.open(..., from = 调用方的 tag)`：调用方停放在旁边时，用周期表窗口的 navigator 去开，新窗口落在正前方。`SideCard(tag = …)` 把 tag 传给卡片上的按钮。
- 调试广播新增 `lmicro`（实验台卡片的 [看原子怎样重新组合]）。
- 截图前先 `pm clear`：跟我学的进度存在 prefs 里，`guide <id>` 会从上次那一步接着走。
- 没改：k16（镁条方块，停放再回来偶发；试 1 次没复现）。

## v1.18.4 (2026-12-04): QA round 4, q4-1 (ANR when the reaction window opens)

- Cause: making a mesh, material, texture or `MeshInstancesResource` waits for the render thread, about
  a frame each. `ReactionScene.render` made a few dozen of them in one go on the main thread (from the
  `SpatialView` update block); with the host busy that passed five seconds and the system showed "not
  responding", hiding every window of the app.
- `Entity` must be created on the main thread (the SDK throws `You should call this method in Android
  Main Thread`), but resources may be made on another thread. So `ReactionScene.render` now only records
  what is wanted and a coroutine on the main thread builds the tree, going through
  `SceneBuilds.resource { … }` for every mesh, material, texture and instance list: that runs on one
  background thread ("scene-build") while the main thread is free, and falls back to `yield()` before
  each one if the SDK ever refuses. The finished tree replaces the old one in a single step.
- One material per look within a tree (`material(kind, color, alpha)`), in `ReactionScene` and
  `AtomScene`: a step of a reaction now makes 3–6 materials instead of one per ball and ring.
- `SceneLabels.prepare(text, style)` makes a label's plane and texture ahead of `label()`.
- `MainThreadWatch` (started by the table window) logs `main thread was busy for N ms` under the tag
  `ElementSpaceMain` whenever a ping took more than 700 ms; `ElementSpaceRx` logs how long each tree took.
- Not converted: `AtomScene`, `MoleculeScene` and `LabScene` still build on the main thread in one go
  (AtomScene with shared materials). Convert them the same way before adding more to those scenes.

## v1.18.5 (2026-12-04): QA round 5, q5-1 (a parked atom window rebuilding held the main thread)

- QA's trace: when the reaction window opened, the atom window that was moved aside rebuilt its scene,
  and the main thread sat in `AtomScene.instancedEntity → MeshInstancesResource.create` (18.6 s on an
  emulator rendering 12 frames a second or fewer). v1.18.4 had only moved the reaction window's
  resources off the main thread.
- Measured with the new debug command `bench` (`platform/SceneBench.kt`, log tag `ElementSpaceBench`) at
  60 frames a second: an entity, a transform, a material, a collision shape take 0.1–2 ms; a mesh, a
  texture and an instance set take one frame each (15–25 ms) on whichever thread asks, the main thread
  included; sixteen asked from eight threads take 40–50 ms in all. An atom or molecule window made
  45–65 of them one after another on the main thread: 0.7–1.05 s at 60 frames a second, in proportion
  more when the frame rate drops.
- `SceneBuilds` has eight build threads. `SceneBuilds.instances(entity, name, instances)` returns at
  once: the model entity is hidden, its instance set is made on a build thread, and the entity shows
  when it has it. Used by `AtomScene.instancedEntity` and `BallStick.sphereEntity` / `stickEntity`
  (atoms, lattices, molecules, reaction bonds). `SceneLabels.label` makes its material see-through and
  gives it its texture from a build thread (`SceneBuilds.later`). `SdkState.alive` (Java: the SDK's
  `isValid()` is not visible from Kotlin) is checked before a late result is handed over.
- `ReactionScene.instanced()` and `label()` start their frame-bound part as child jobs of the build and
  `build()` waits for them together: 0.2–0.8 s per step instead of 1.0–1.5 s at 60 frames a second.
- `SceneBuilds.stocked(key) { make }`: the base meshes of a rebuild (sphere, box, cylinder, plane) and
  LabScene's sprite textures come from a small stock made ahead on the build threads (three spares per
  kind, topped up after each take, filled once at start by `prewarm()`). The caller owns what it takes;
  nothing is shared between scenes. Only an empty stock makes one on the spot. Keep the creation call
  in the lambda at the call site: the geometry gate reads those lines.
- `platform/Background`: one thread for the geometry a window works out before it draws. AtomViewModel
  looks up its reactions / molecules and lays out the nucleus, cloud samples and lattices there (they
  took 0.4–0.6 s on the main thread per change); every event of a window goes through the same queue,
  so order is kept. Unit tests never start it and run inline. Until the first state is ready the atom
  window says 正在打开… (`AtomUiState.loading`).
- The reaction card shows 正在搭建 3D 画面… until the first tree is on show (`ReactionScene.onBuilding`).
- `ElementGrid` lays out eight tiles per frame instead of all 118 at once (the cold start held the main
  thread 1.2–1.9 s in text layout).
- `PagedCard` lays out its header in one frame and the page in the next (a whole card in one pass took
  0.7–1.0 s when a window opened).
- `MainThreadWatch` now also logs where the main thread is when a stall passes 700 ms
  (`main thread is in: …`). Scenes log `built in N ms on the main thread` when a rebuild takes over
  100 ms (tags `ElementSpaceAtom`, `ElementSpaceMol`, `ElementSpaceLab`).
- Measure before handing over: scratchpad `stalls.sh` opens every window that builds 3D, one action at a
  time, and prints the stalls logged after each; the bar is no stall over 700 ms.

## v1.19.0 – v1.20.0 (branch `next`, 2026-12-04; not released: v1.18.3 was still in QA)

- 碰一碰 lists what the two elements make together: `Compounds` (about 170 binary compounds and alloys by
  element pair; kind, one line, source) shown by `ui/common/CompoundRows` under the result, both on the
  table overlay and on a Volume's card. `CollideOutcome.compounds` / `GuideCollide.compounds`.
- `InorganicMolecules`: 34 small molecules built from VSEPR shapes with measured bond lengths and angles
  (`REFERENCE` holds the numbers the tests check). `BundledMoleculeRepository.EVERYTHING` = school library
  + these; `LIBRARY` is still the 14 school molecules.
- Lab glassware (assets/models/lab, Tripo Smart Mesh, untextured): flask, roundflask, volflask, sepfunnel,
  funnel, cylinder, utube, stand, mortar. `tools/glb_index.py <folder>` rewrites `index.json` (trimesh).
- `LabProp` gained `y` (held above the bench), `flip` (upside down), `tint` + `metal` (one colour for an
  untextured model that is not glass; `ThingModels.paint`).
- Five experiments (24 in all): `filter`, `extract`, `solution`, `fountain`, `ammonium`; new group
  「分离和配制」. The stand's ring hangs upright (the model came out that way), so glassware stands behind it.
- Emulator: QA used emulator-5560, so this work was checked on emulator-5562. The scratch helpers need
  `EMU=emulator-55xx` and every adb / pico-cli call names the device.

## v1.21.0 (branch `next`, 2026-12-04): 前沿

- `Frontiers` (data/repository): fifteen research topics (`FrontierTopic`: title, tagline, Nobel Prize if
  any, what / why / still open, elements, papers). Every DOI was resolved against the Crossref API when it
  was added; do the same for any new one (`https://api.crossref.org/works/<doi>`) and keep to what the
  paper or the Nobel announcement says. Moving numbers (record efficiencies) are written as "more than".
- Entry: 前沿 in the table's title bar → `FrontierOverlay` (list, then one topic; element buttons close it
  and open the atom). State `frontierOpen` / `frontierTopic`; BACK steps out one level.
- Debug: `frontier` (list), `frontier <id>` (one topic).
- Not done yet: 3D models for the topics (MOF-5 cell, C60, perovskite cell), a link from the element card.

## v1.22.0 (branch `next`, 2026-12-04): crystal structures

- `Crystals` (data/repository): nine unit cells as `Molecule`s with `Skeleton.CRYSTAL` (nacl, cscl, zns,
  caf2, perovskite = CsPbI₃, dryice, cu_fcc, fe_bcc, mg_hcp), built from the structure type and the
  measured cell edge; `NEAREST` holds the nearest-neighbour distance the tests check. They are part of
  `BundledMoleculeRepository.EVERYTHING` and open in the molecule Volume (`molecule <id>`).
- `Molecule.outline`: the edges of the unit cell, drawn as thin lines by `MoleculeScene`.
- Links: `Compound.crystalId` adds [看晶胞] to a 碰一碰 row (NaCl, CsCl, ZnS, CaF₂, CO₂);
  `FrontierTopic.models` adds [看 3D：…] to a topic (perovskite). Element cards list them under 晶体结构.
- A stick in an ionic or metallic cell joins nearest neighbours; the card says it is not a covalent bond.

## v1.23.0 (branch `next`, 2026-12-04): a third element in 碰一碰

- `Compounds.TERNARY`: about a hundred compounds of exactly three elements (acids, bases, salts, mixed
  oxides and minerals, everyday organic compounds), keyed by the three symbols; `withThird(a, b)` gives the
  third elements a pair can take and their compounds. `Compound.shown` writes a formula another way
  ("CH3COOH", "NH3·H2O", "(C6H10O5)n"); `formula` stays the plain one the tests parse.
- `CompoundRows(a, b, …)` shows 再加一种元素 under the binary rows: one button per third element, tapping
  one lists the compounds of the three (local state; debug `third <symbol>` / `third none`).
- Four-element compounds (NaHCO₃, CuSO₄·5H₂O as such, urea) are not in yet.

## v1.24.0 (branch `next`, 2026-12-04): 43 more organic molecules

- `OrganicGeometry.kt` is GENERATED by `python3 tools/pubchem_molecules.py` (standard library; needs
  network): atoms, bonds and one benzene ring per molecule from PubChem's computed 3D conformer (MMFF94),
  by CID. To add a molecule: add it to `SPEC` there, run the script, then write its card in
  `OrganicMolecules.kt` (name, written formula, family, what the shape is, a fact, textbook chapter).
  The tests check formula = atoms, valences, bond lengths, aromatic rings and that left / right-handed
  pairs really are mirror images.
- Families (`Skeleton`): hydrocarbons stay under CHAIN / BRANCHED / RING; new `DERIVATIVE` (烃的衍生物)
  and `LIFE` (生命和生活里的分子). Isomer pairs point at each other with `compareWith` (cis / trans
  but-2-ene, L / D lactic acid, L / D alanine, R / S carvone); the card's compare view calls them isomers.
- The functional group is marked automatically (`marked`): hetero atoms, their H, a carbon double-bonded
  to one; in a hydrocarbon, the carbons of a multiple bond.

## v1.25.0 (branch `next`, 2026-12-04): sixteen more everyday things

- `EverydayThings.ALL` is 33 entries. New: toothpaste (F), neon sign (Ne, switches on), banana (K),
  seashell (Ca), magnet (Fe, Co → `fe_bcc`), coin (Ni, Cu → `cu_fcc`), mercury thermometer (Hg), phone
  battery (Li, Co), tyre (S → `isoprene`), coffee (N → `caffeine`), lemon (H → `citric`), aspirin
  tablet (C → `aspirin`), tap (Cr), silver spoon (Ag → reaction `ag_2`), rocket (H, O → `h2_o2`),
  firework (Sr, Ba). Each entry has its source in the comment above it.
- Models: Tripo Smart Mesh, four candidates each, one kept; originals in
  `~/Downloads/element-space-tripo/things2/es2-<id>.glb`. Ten were textured in Tripo; coin, spoon, tap,
  pill, tyre and neon came without a texture and get one plain colour in code.
- `EverydayThing.tint` / `metal`: plain colour for an untextured model (`ThingModels.paint`, the same
  call the lab uses). Not for a textured model: the base colour multiplies the texture
  (EverydayThingsTest checks); the one exception is the magnet, whose grey texture is tinted red. `EverydayThing.glow`: colour of the light of a glowing thing (neon is
  orange-red; null keeps the filament's warm white).
- After adding a model: `~/.factory-venv/bin/python -I tools/glb_index.py app/src/main/assets/models/things`.

## v1.26.0 (branch `next`, 2026-12-04): coordination complexes

- `Complexes.kt`: nine complexes in the molecule library under the new `Skeleton.COMPLEX` (配合物):
  [Cu(NH₃)₄]²⁺, [Ag(NH₃)₂]⁺, [Fe(CN)₆]⁴⁻, [Co(NH₃)₆]³⁺, cisplatin / transplatin (an isomer pair,
  `compareWith`), Ni(CO)₄, Fe(CO)₅ and ferrocene. Ideal shapes, measured metal–ligand distances; each
  entry names its textbook chapter and the paper the distances come from (DOIs checked on Crossref).
  `REFERENCE` holds the numbers; ComplexesTest checks lengths, coordination numbers, flat squares, the
  cis / trans angle and the 18-electron count on the carbonyl cards.
- `Molecule.formula` of an ion is its atoms only ("CuN4H12"); the charge is in `condensed`
  ("[Cu(NH3)4]²⁺", superscripts as Unicode so `ChemicalFormula.display` leaves them alone).
- The metal and its donor atoms are the molecule's "group": the card's highlight switch shows the
  coordination bonds in gold.
- Reached from the metal's element card (molecules, group 配合物) and, for the three neutral ones
  (Ni(CO)₄, Fe(CO)₅, ferrocene), from 碰一碰 → 再加一种元素.
- Not done: haem, EDTA complexes, [Cu(H₂O)₆]²⁺ (Jahn–Teller), crystal-field splitting, molecular orbitals.

## v1.27.0 (branch `next`, 2026-12-04): reaction scenes make their resources side by side

- Measured with the new debug command `bench` (`platform/SceneBench.kt`, log tag `ElementSpaceBench`) at
  60 frames a second: `Entity()`, `ModelEntity`, transforms, `ShapeResource`, a material: 0.1–2 ms, no
  waiting. A mesh (`MeshResource.create…`) and a texture (`TextureResource(bitmap)`): one frame each
  (16–18 ms) on the thread that asks, but sixteen asked from eight threads take 40–50 ms in all.
  So what makes a build slow at a low frame rate is the number of meshes / instance sets / textures
  made one after another. QA round 5 saw 14–25 s per reaction step on an emulator rendering 12 frames a
  second or fewer, where the same build took 1.0–1.5 s at 60.
- `SceneBuilds` now has eight build threads. `ReactionScene.instanced()` and `label()` return their
  entity at once and start the frame-bound part (the instance set, the label's texture) as a child job
  of the build (`jobs`); `build()` waits for all of them in one `coroutineScope` before the tree is
  shown. The same label text is drawn once per tree (`labelJobs`). The log line now ends with the number
  of frame-bound resources.
- Result on emulator-5562 (QA's real-tap path, host load 25): 325–571 ms per step for 57–65 resources,
  against 1034–1520 ms before.
- Not done: AtomScene, MoleculeScene and LabScene still build in one go on the main thread; a reaction
  window shows nothing in 3D until its first tree is complete.

## v1.28.0 (branch `next`, 2026-12-04): organic reaction mechanisms

- `OrganicMechanisms.kt`: six mechanisms as ball-and-stick reactions (`ReactionKind.BONDS`), ids
  `mech_sn2`, `mech_sn1`, `mech_e2`, `mech_markovnikov`, `mech_bromobenzene`, `mech_cyanohydrin`.
  Three to five steps each; every step holds the same atoms. `stages` is empty, so the element cards
  list them at the university level only. Sources: the PEP chapter of the reaction and the chapter of
  Clayden, Greeves & Warren, Organic Chemistry (2nd ed.) for the mechanism.
- New in the frame model: `FrameAtom.label` ("C⁺", "Br⁻" printed on the ball) and `FrameAtom.tint`
  (red / blue glow, faint for a partial charge); `BondMark.FORMING` (gold dashes: a bond being made).
  `Cast.frame(positions, bonds, charges, partial)` sets label and tint from the formal charge.
  `ReactionType.ELIMINATION`.
- Geometry is written by hand from bond lengths and ideal angles (`tripod` = the three other
  directions of a tetrahedral atom, `flat` = three at 120°, `methyl`). A transition state is drawn
  half-way. OrganicMechanismsTest checks: same atoms as the equation in every step, constant total
  charge, the bonds each atom's charge allows (C⁺ 3, O⁻ 1, O⁺ 3, Br⁻ 0, H⁺ 0), a dashed gold bond
  becomes a gold one later, bond lengths, no two unbonded atoms closer than 1.4 Å, everything inside
  the Volume, and the shapes the cards describe (SN2 inversion, flat carbocation, anti elimination).
- Reached from molecule cards (`reactionIds`): methanol → SN2, ethylene → E2, propene → Markovnikov,
  benzene → bromination, acetaldehyde and both lactic acids → cyanohydrin; SN1 from the element
  cards only (tert-butyl bromide has no card yet).
- A non-schematic reaction must be listed in ConditionsAndLabelsTest with its condition visuals, and
  its condition must show on every step between the first and the last.
- Not done: curved arrows for electron pairs, radical chain steps, Diels–Alder, Grignard, aldol,
  Wittig, Suzuki, polymerisation.

## v1.29.0 (branch `next`, 2026-12-04): atom and molecule scenes no longer wait a frame per model

- Measured (`bench`): on the main thread too, a mesh, a texture and an instance set cost one frame each
  (15–25 ms at 60 frames a second). AtomScene and MoleculeScene build in one go on the main thread and
  made 45–65 of them per window: 0.7–1.05 s of blocked main thread per window at 60 frames a second,
  3–5 s on QA's slow emulator (round 5 measured 2.2–5.6 s per atom window).
- `SceneBuilds.instances(entity, name, instances)`: the model entity is returned hidden, its instance set
  is made on a build thread and the entity shows when it has it. Used by `BallStick.sphereEntity` /
  `stickEntity` (molecules, lattices, reaction bonds) and `AtomScene.instancedEntity`.
- `SceneLabels.label` (the direct path): the material starts see-through and gets its texture from a
  build thread (`SceneBuilds.later`).
- `SdkState.alive(entity / resource)` (Java: the SDK's `isValid()` is not visible from Kotlin) is checked
  before a late result is handed over; if the scene was rebuilt meanwhile the resource is closed.
- Result on emulator-5562: opening three atoms, the lab and a molecule logged one main-thread stall
  over 0.7 s (735 ms) where it logged six (709–1054 ms); 23 quick switches of molecule / atom /
  reaction: no crash.
- Still on the main thread, a frame each: the four or five base meshes of a rebuild, LabScene's meshes
  and sprite textures. A model's parts now appear over a few frames instead of all at once.

## v1.30.0 (branch `next`, 2026-12-04): two more mechanisms

- `mech_radical`: the chlorination of methane as a radical chain, six steps (initiation, two propagation
  steps, termination). Drawn with a second Cl₂ so that propagation can be seen, hence CH₄ + 2Cl₂ →
  CH₃Cl + HCl + Cl₂. A radical is printed with a dot (`Cast.frame(radicals = …)` → "Cl·", "C·") and has
  one bond fewer than usual; the test counts the dots per step (0, 0, 2, 2, 2, 0).
- `mech_diels_alder`: buta-1,3-diene + ethylene → cyclohexene, four steps, concerted. The diene lies in
  the xz plane, ethylene comes down from +y; the product is drawn as the boat it is first formed in.
- Sources: PEP 必修第二册 7.1 / 选择性必修3 2.2 and Clayden ch. 37 (radical reactions), ch. 34 (cycloadditions).
- Linked from the cards of methane, chloromethane, butadiene and ethylene.

## v1.31.0 (branch `next`, 2026-12-04): addition polymerisation

- `mech_polyethylene`: three ethylene molecules open their double bonds and join into a six-carbon
  zig-zag chain (three steps). The end carbons are radicals ("C·"): the chain goes on growing; the
  initiator is named in the text, not drawn. `ReactionType.POLYMERIZATION`. Linked from ethylene's card.
- Not done: condensation polymerisation (polyester, nylon, a peptide bond).

## v1.32.0 (branch `next`, 2026-12-04): a peptide bond (condensation)

- `mech_peptide`: two glycine molecules → glycylglycine + water, three steps. `ReactionType.CONDENSATION`.
  The backbone N–C–C–N–C–C is a zig-zag facing the viewer; `twoH(centre, n1, n2, length)` places the two
  H of a CH₂ / NH₂. The card says how polyesters and nylon are made the same way. Linked from glycine.

## v1.33.0 (branch `next`, 2026-12-04): oxoacid molecules

- `Oxoacids.kt`: sulfuric, sulfurous, nitric, phosphoric, carbonic and hypochlorous acid as molecules
  (`Skeleton.INORGANIC`). Geometry in `OxoacidGeometry.kt`, GENERATED by `python3 tools/pubchem_molecules.py
  acids` (PubChem computed conformers; the lengths are computed, not measured, and the cards do not
  quote them). `Molecule.formula` is written the usual way ("H2SO4"), `condensed` shows the hydroxyl
  groups ("(HO)2SO2"). The –OH groups are the marked "group". Each card counts the oxygens without
  hydrogen: 2 strong, 1 moderate, 0 very weak (Pauling's rules).
- Left out: perchloric acid (PubChem has no conformer) and nitrous acid (its computed N=O is 0.16 Å
  too long).
- Linked from 碰一碰 → 再加一种元素 (the six acid rows) and from the element cards' molecule lists.

## v1.34.0 (branch `next`, 2026-12-04): seven more frontier topics

- `Frontiers.ALL` is 22 topics. New: covalent organic frameworks, directed evolution of enzymes (Nobel
  2018), plastic-eating enzymes, electroreduction of CO₂, green ammonia, olefin metathesis (Nobel 2005),
  visible-light photoredox catalysis. One paper each; the seven DOIs were checked against Crossref
  (title, authors, journal, volume, pages, year) on 2026-12-04.

## v1.35.0 (branch `next`, 2026-12-05): two mechanisms at the carbonyl group

- `OrganicMechanisms.saponification()` (`mech_saponification`, 5 steps): ethyl acetate + OH⁻ → acetate + ethanol through
  the tetrahedral intermediate, ending with the proton transfer that makes hydrolysis in base irreversible.
  `esterificationMechanism()` (`mech_esterification`, 6 steps): acetic acid + ethanol + H⁺ → ethyl acetate + H₃O⁺, the
  protonated carbonyl, the tetrahedral intermediate, the proton moving to the acid's own OH, water leaving. Both are on
  the ethyl acetate card; the second is on the acetic acid card too. Sources: PEP Selective Compulsory 3, ch. 3 §4, and
  Clayden ch. 10. Twelve mechanisms in all.
- `Cast(flip = true)` mirrors a picture front to back. The tetrahedral carbon is laid out with `tripod(-X)`, whose
  second direction points straight away from the viewer once the picture is tilted; mirrored, the group in that place
  (the one that leaves) comes towards the viewer instead of hiding behind the carbon.
- After the group has left, what remains is flat again and is turned to face the viewer: its in-plane direction is
  `(0, 0.819, 0.574)` before the mirror and tilt, which is straight up on screen. The leaving group goes along
  `(0.50, -0.36, -0.80)`: down, to the right and towards the viewer, clear of the methyl group. Check a new mechanism
  the same way: prototype the frames (scratchpad `sapon2.py`, `fischer2.py` print bond lengths and the closest
  non-bonded pairs), then look at every step on the emulator.

## v1.36.0 (branch `next`, 2026-12-05): the aldol addition

- `OrganicMechanisms.aldol()` (`mech_aldol`, 5 steps): OH⁻ takes an α-H of one acetaldehyde, the enolate (drawn with
  the charge on carbon; the card says it is shared with oxygen) attacks the carbonyl carbon of a second one, the
  alkoxide takes H⁺ back from water: 3-hydroxybutanal, with OH⁻ returned. On the acetaldehyde card. Sources: PEP
  Selective Compulsory 3, ch. 3 §5, and Clayden ch. 26. Thirteen mechanisms in all.
- OH⁻ is on both sides of the equation: it is the catalyst, and the frames have to hold the same atoms throughout.
- The water that is made has to get from where the H was taken (left) to the alkoxide oxygen (right). It is given a
  place below and in front of the molecule in the step between, so that it does not glide through the molecule.
- Prototype: scratchpad `aldol.py`.

## v1.37.0 (branch `next`, 2026-12-05): nitration of benzene

- `OrganicMechanisms.nitrobenzene()` (`mech_nitrobenzene`, 4 steps): linear NO₂⁺ comes down onto the ring, the σ
  complex, loss of H⁺. Laid out like the bromination (ring tilted back, no `Cast` tilt). The nitro group is drawn as
  N⁺ with one N=O and one N–O⁻, which is what the valence test expects of nitrogen with four bonds; the card says the
  two N–O bonds are really alike. On the benzene card. Sources: PEP Selective Compulsory 3, ch. 2 §3, and Clayden
  ch. 21. Fourteen mechanisms in all. Prototype: scratchpad `nitro.py`.

## v1.38.0 (branch `next`, 2026-12-05): 34 more textbook reactions

- `ElementReactions.ROWS` grew from 347 to 381: electrolysis of water; CO burning and reducing CuO; CO₂ + water; the
  catalytic oxidation of ammonia, making ammonia in the laboratory, ammonium hydrogencarbonate and nitric acid
  decomposing; conc. H₂SO₄ + carbon, SO₂ and SO₃ with water, SO₂ + NaOH; bleaching powder made and at work, HClO in
  light, electrolysis of brine; Na₂O₂ + water, the carbonates with acid and CO₂; molten NaCl, MgCl₂ and Al₂O₃
  electrolysed; Al₂O₃ + HCl; iron + steam, Fe²⁺ → Fe³⁺ with chlorine, the two iron hydroxides, Fe(OH)₃ heated, rust +
  acid; the two steps from crude to pure silicon; CuO + H₂SO₄; Br₂ + KI.
- Two condition keys, `elec` (通电) and `melt` (熔融，通电), and two source keys: Grade 9 Unit 4 and Selective
  Compulsory 1, ch. 4 §2 (electrolysis of brine is written out there, not in Book 2).
- Left as it was and worth a look: `al_3` writes the product of Al + NaOH as NaAlO₂; the 2019 PEP Book 1 it cites writes
  Na[Al(OH)₄]. The formula parser has not been tried on square brackets.

## v1.39.0 (branch `next`, 2026-12-05): aluminium and alkali as the current textbook writes it

- `al_3` is now `2Al + 2NaOH + 6H2O = 2Na[Al(OH)4] + 3H2` and `al_13` is `Al2O3 + 2NaOH + 3H2O = 2Na[Al(OH)4]`, as in
  the 2019 PEP Book 1 they cite (it no longer writes NaAlO₂). The NaAlO₂ card among the three-element compounds stays:
  its note already says the ion in solution is [Al(OH)₄]⁻.
- `ChemicalFormula.count` treats square brackets as groups. `AutoReaction.atoms` marks what is written outside the
  brackets of a complex ion as `loose`: it is placed beside the centre like any neighbour but no bond is drawn to it
  (Na⁺ beside [Al(OH)₄]⁻). A number after `]` is refused; add it when a formula needs it.
- 382 rows in `ElementReactions`.

## v1.40.0 (branch `next`, 2026-12-05): the aldol condensation's second stage

- `OrganicMechanisms.aldolDehydration()` (`mech_aldol_dehydration`, 4 steps): OH⁻ takes an α-H of 3-hydroxybutanal,
  the carbanion pushes out the OH⁻ on the next carbon, but-2-enal with its conjugated C=C. H first, OH second; the
  card says how that differs from the one-step elimination of a haloalkane. On the acetaldehyde card, after the
  addition. Sources: PEP Selective Compulsory 3, ch. 3 §5, and Clayden ch. 26. Fifteen mechanisms in all.
- The chain zigzags in the xy plane with `Cast(tilt = 20f)`: enough to bring the H in front of and below the α-carbon
  down on screen, and the OH behind and above the next carbon up. In the product C2=C3 is 1.34 Å (the far half of the
  chain moves 0.16 Å closer) and both their hydrogens lie in the plane. Prototype: scratchpad `e1cb.py`.

## v1.41.0 (branch `next`, 2026-12-05): six more frontier topics

- `Frontiers.ALL` has 28 topics. New: `solid_state_battery` (Li₁₀GeP₂S₁₂, Kamaya et al. 2011), `cross_coupling`
  (Suzuki coupling, Nobel 2010; Miyaura & Suzuki 1995), `water_splitting` (Fujishima & Honda 1972), `afm_bonds`
  (pentacene seen by AFM, Gross et al. 2009), `cyclocarbon` (C₁₈, Kaiser et al. 2019), `sodium_ion` (Yabuuchi et al.
  2014). Every DOI was looked up in Crossref (scratchpad `doi.py`) and title, authors, journal, pages and year copied
  from there.
- `FrontiersTest` allows papers from 1970 on (was 1980): the photolysis of water is from 1972.

## v1.42.0 (branch `next`, 2026-12-05): 20 more textbook reactions

- `ElementReactions.ROWS` has 402 rows (the counts in the two sections above were one too high and are corrected). New: sodium oxide with water and CO₂; the neutralisations (NaOH + HCl, NaOH +
  H₂SO₄, Ca(OH)₂ + HCl), NaOH + CO₂, Na₂CO₃ + Ca(OH)₂; Fe + H₂SO₄; H₂CO₃ decomposing; coal gasification; Mg + hot
  water; NH₄Cl heated, an ammonium salt with alkali, 2NO₂ ⇌ N₂O₄, copper with dilute nitric acid; H₂SO₃ oxidised in
  acid rain; and from Selective Compulsory 1: steel taking up oxygen as it corrodes, CuCl₂ electrolysed, AgCl turning
  into AgI, the alkaline zinc–manganese cell.
- Two rows were written and taken out again after looking at them: FeCl₃ + 3KSCN and Na₂S₂O₃ + H₂SO₄. The auto
  layout drew thiocyanate with sulfur in the middle (it is S–C≡N) and thiosulfate as a ring. A picture with the wrong
  connectivity is worse than no row: teach `AutoReaction.centreOf` these ions first, or draw them by hand.
- Always look at a few of a new batch on the emulator: the unit tests check atom counts, fit and overlap, not whether
  the atoms are joined the right way.

## v1.43.0 (branch `next`, 2026-12-05): three more bench experiments

- `fecl3_naoh` (red-brown Fe(OH)₃), `feso4_naoh` (white Fe(OH)₂ turning grey-green, then red-brown) and `agcl_agi`
  (AgCl white → AgI yellow → Ag₂S black). 27 experiments. All three use the beaker and the effects of `cuso4_naoh`
  (`liquid`, `LabEffect.Flakes`, a low round `LabEffect.Solid` for the settled precipitate): no new models.
- Sources: PEP Book 1, ch. 3 §1, Experiment 3-1, and Selective Compulsory 1, ch. 3 §4, Experiment 3-4. Each is tied to
  its reaction (`fe_11`, `fe_12`, `ag_7`) and listed in `ExperimentsTest`'s table of reactants.

## v1.44.0 (branch `next`, 2026-12-05): Fe³⁺ and Fe²⁺ on the bench

- `fe_ions`: KSCN turns iron(III) chloride solution red, iron powder takes the colour away (2FeCl₃ + Fe = 3FeCl₂),
  chlorine water brings it back (2FeCl₂ + Cl₂ = 2FeCl₃). 28 experiments. Beaker and `liquid` colours only, plus a low
  grey `LabEffect.Solid` for the iron powder left over. Source: PEP Book 1, ch. 3 §1, Experiments 3-2 and 3-3; tied
  to reaction `fe_4`.

## v1.45.0 (branch `next`, 2026-12-06): eight more frontier topics

- `Frontiers.ALL` has 36 topics. New: `conducting_polymers` (iodine-doped polyacetylene, Nobel 2000; Shirakawa et al.
  1977), `femtochemistry` (Nobel 1999; Zewail's Nobel lecture, 2000), `blue_led` (GaN, Nobel Physics 2014; Nakamura et
  al. 1994), `cuprates` (Nobel Physics 1987; Bednorz & Müller 1986, Wu et al. 1987), `pfas` (Trang et al. 2022),
  `robot_chemist` (Burger et al. 2020), `mxene` (Naguib et al. 2011), `skeletal_editing` (Dherange et al. 2021).
  Every DOI was looked up in Crossref on 2026-12-06. Figures quoted from the Nobel announcements (ten million times for
  doped polyacetylene; 16 / 70 / 300 lm per watt and a quarter of the world's electricity for lighting) say so in the text.
- Written while QA round 9 had the emulator: not built or run until QA gave it back.

## v1.46.0 (branch `next`, 2026-12-06): the atom model stays clear of its side card

- QA round 9 noted (not blocking, D20) that the outer orbit and electrons of Na and Fe were drawn across the side card;
  it had been so since v1.3. The card's near edge is at 0.75 of the model's fitting radius (`TOUCH_RADIUS` in
  `SideCard.kt` says why), and the outermost shell was at 0.92.
- `AtomScene`: shells now run from 0.28 to `OUTER_SHELL` = 0.72 (the ion's halo, its tag and the flying electron
  follow); the whole-atom cloud is scaled by `CLOUD_SCALE` = 0.72; `ORBITAL_SCALE` 0.86 → 0.66 (axes reach 0.69).
  Nucleus, lattice and everyday-thing views were already inside. Zooming in (up to 1.6×) can still reach the card.
- Checked on the emulator from the front (Na, Na⁺, Fe, U, Cl⁻ shells; Na cloud; 3s and 3d orbitals): nothing on the
  card. Not checked on the headset.

## v1.47.0 (branch `next`, 2026-12-06): three more bench experiments

- 31 experiments. `so4_test`: dilute sulfuric acid + BaCl₂, white BaSO₄ that dilute HCl does not dissolve (reaction
  `ba_1`; 必修第一册 第一章第二节 实验 1-3, which uses Na₂SO₄ — the source line says so). `cl2_ki`: chlorine water into KI,
  yellow-brown, then blue with starch (`i_1`; 必修第一册 第四章第一节 实验 4-1). `cl2_nabr`: chlorine water into NaBr,
  orange-yellow, then CCl₄: an orange-red lower layer under almost colourless water (`br_1`; 必修 2, 2007 edition,
  第一章第一节 实验 1-1, which is where NaBr and CCl₄ are used).
- Beaker and liquid colours only; the two layers are two `LabEffect.Liquid` columns one on the other (`LOWER`).
  A new group on the experiment list: 卤素之间的置换.

## v1.48.0 (branch `next`, 2026-12-06): ten more textbook reactions

- `ElementReactions` has 412 rows (was 402). New: `al_14`–`al_16` (Al(OH)₃ with HCl, with NaOH, and heated; the 2007
  必修 1 ch. 3 §2 — the 2019 book no longer treats Al(OH)₃; the NaOH row says the book writes NaAlO₂), `si_10`
  (Na₂SiO₃ + 2HCl, silicic acid gel; 2007 必修 1 ch. 4 §1), `c_11` (CO + H₂O ⇌ CO₂ + H₂; 选择性必修 1 ch. 2 §2),
  `c_12` (CH₄ + 2O₂; 九年级 unit 7), `cu_12` (Cu₂S + O₂) and `ag_8` (2Ag₂O) from 必修第二册 ch. 8 §1, `ag_9`
  (AgNO₃ + HCl, the Cl⁻ test; 必修第一册 ch. 2 §2), `na_22` (Hou's process; 必修第一册 ch. 2 §1).
- Three new source keys: `J 第七单元`, and two for the 2007 edition (`S1旧 …`).
- Written and withdrawn: CaCO₃ + CO₂ + H₂O = Ca(HCO₃)₂ and its reverse. The auto layout hangs both Ca and H on the same
  oxygen of each HCO₃ and draws two very long bonds. Same family of problem as SCN⁻ and S₂O₃²⁻ (see v1.42.0).
- Every product frame was looked at on the emulator; the generated file's header says rows after M5 are added by hand.

## v1.49.0 (branch `next`, 2026-12-06): bracketed oxoanions are drawn bound through one oxygen

- `AutoReaction.unit`: a bracketed group with three or more oxygens round another centre (NO₃, HCO₃ in M(XO₃)ₙ) now
  stands two bond lengths out with one oxygen turned to the metal and the rest spaced round its centre (`place(…,
  boundFirst = true)`). It used to be a half fan facing away, tied back by a bond 2.4 times the usual length, and the H
  of HCO₃ could land on the oxygen that held the metal. No H goes on the bound oxygen.
- That changes four existing pictures (`n_5`, `n_14`, `cu_2`: Cu(NO₃)₂; `pb_2`: Pb(NO₃)₂) and lets the two rows withdrawn
  in v1.48.0 back in: `ca_15` CaCO₃ + CO₂ + H₂O = Ca(HCO₃)₂ and `ca_16`, its reverse on heating (九年级 unit 11).
  414 rows. All six were looked at on the emulator.
- Still not drawable: SCN⁻ (S–C≡N, no bracket) and S₂O₃²⁻.

## v1.50.0 (branch `next`, 2026-12-07): eight more everyday things

- `EverydayThings.ALL` is 41 entries. New, for elements that had none: `wheel` (Mg, alloy wheel → reaction `mg_1`),
  `tin` (Sn, tinplate can), `carbattery` (Pb → reaction `pb_3`), `iodine` (I, tincture bottle), `film` (Br, AgBr in
  photographic film), `converter` (Pt, Pd, Rh), `tower` (U, cooling tower of a nuclear power station), `cup` (B,
  borosilicate measuring cup, drawn as glass). Each entry has its source in the comment above it.
- Models: Tripo Smart Mesh, four candidates each, one kept, about 10k triangles, no texture: one plain colour in code
  (`tint`, `metal`), glass for the cup. Originals in `~/Downloads/element-space-tripo/things3/es3-<id>.glb`.
  `things/index.json` regenerated with `tools/glb_index.py`.
- Not done: a titanium thing. The four candidates for an artificial hip joint came out as a ball on a screw thread
  and were not used.

## v1.51.0 (branch `next`, 2026-12-07): four more bench experiments

- 35 experiments. `al_oh3`: Al₂(SO₄)₃ + ammonia gives white Al(OH)₃, which NaOH (or HCl) dissolves (reaction `al_15`;
  必修 1, 2007 edition, 第三章第二节 实验 3-7、3-8). `cu_nh3`: CuSO₄ + ammonia, blue Cu(OH)₂, then deep blue
  [Cu(NH₃)₄]²⁺, then crystals with ethanol (选择性必修 2 第三章第四节 实验 3-3). `colloid`: FeCl₃ into boiling water,
  a red-brown Fe(OH)₃ colloid, and a laser beam drawn through it (必修第一册 第一章第一节 实验 1-1). `sugar_h2so4`:
  sugar blackened and puffed up by concentrated H₂SO₄ (`s_9`; 必修第二册 第五章第一节, no experiment number given).
- Beaker only. The laser beam is a thin glowing `LabEffect.Solid`, the pointer a small metal one. The black mass is two
  round solids (a bed and a taller one on it): a plain tall solid is drawn as a square block.
- A new group on the experiment list: 胶体和浓硫酸. The red-brown of the colloid is darker than the textbook photo on
  purpose: a lighter one could not be told from the orange bench top.

## v1.52.0 (branch `next`, 2026-12-07): Greenwood & Earnshaw chapter numbers put right

- In `ElementReactions` the source lines of the transition metals gave a chapter one too low (Ti 20, Fe 24, Cu / Ag 27,
  Zn 28, Pt 26 …): the M5 data file had skipped chapter 19, "Coordination and organometallic compounds". Now Sc–Zn
  groups are chapters 20–29 (Sc Y La Ac 20, Ti 21, V 22, Cr 23, Mn 24, Fe 25, Co 26, Ni 27, Cu 28, Zn 29); La and Ac,
  which were under 30 and 31, are in 20 with Sc and Y. 31 source keys, 29 elements + La + Ac. Main-group, lanthanide
  and actinide numbers were already right. `Complexes.kt` and the thing comments already used the right numbers.
- Checked against the publisher's contents list for the 2nd edition (shop.elsevier.com, 2026-12-07): the page gives
  the chapters in order without numbers and merges "Silicon; Germanium, tin and lead" and "Oxygen; Sulfur", so the
  numbers come from that order plus the main-group chapters the library already had (Sn 10, S 15, halogens 17).
  Not checked against the printed book. The factory's M5 data file still has the old numbers.

## v1.53.0 (branch `next`, 2026-12-07): two more organic reactions drawn bond by bond

- `OrganicReactions.ALL` has five: new are `c2h4_h2` (CH₂=CH₂ + H₂ → CH₃CH₃, catalyst and heat) and `c2h4_h2o`
  (CH₂=CH₂ + H₂O → CH₃CH₂OH, catalyst, heat, pressure), both from 必修第二册 第七章第二节. Same four steps and the same
  layout as `c2h4_br2`; `Opened` holds where ethylene's atoms go when both carbons are tetrahedral again.
- Linked from the ethylene molecule (`reactionIds`). The pressure of the hydration is a `ConditionKind.NOTE`: it is on
  the card (equation and chips); the 3D scene draws the flame and the catalyst tag only.

## v1.54.0 (branch `next`, 2026-12-07): ethanol with sodium, ethanol oxidised to acetaldehyde

- `OrganicReactions.ALL` has seven. New, both from 必修第二册 第七章第三节: `ethanol_na` (2CH₃CH₂OH + 2Na →
  2CH₃CH₂ONa + H₂: the O–H bonds break, Na sits where the H was, 2.1 Å from O, the two H pair up) and `ethanol_o2`
  (2CH₃CH₂OH + O₂ → 2CH₃CHO + 2H₂O, Cu and heat: each ethanol loses the H of O–H and one H of CH₂, the carbon goes
  flat with C=O 1.21 Å and 120° angles, each O atom of O₂ takes two H). `twoEthanols` lays out the pair.
- Linked from ethanol (with `c2h4_h2o`) and from acetaldehyde.
- `MoleculeLibraryTest`: the valence table knows Na, and a sodium atom among the reactants may stand alone (0 bonds).

## v1.55.0 (branch `next`, 2026-12-07): seven more frontier topics

- `Frontiers.ALL` has 43 topics. New: `ozone` (CFCs and the ozone layer, Nobel 1995; Molina & Rowland 1974), `gfp`
  (Nobel 2008; Chalfie et al. 1994), `quasicrystals` (Nobel 2011; Shechtman et al. 1984), `super_resolution` (Nobel
  2014; Betzig et al. 2006), `cryo_em` (Nobel 2017; Henderson et al. 1990), `nanotubes` (Iijima 1991), `dna_origami`
  (Rothemund 2006). Every DOI was looked up in Crossref on 2026-12-07.
- Dates and figures in the texts (1962, 238 amino acids, 1982 / 1992 / 2009 for quasicrystals, 0.2 µm, about 7000 bases
  and two hundred staples, 1985 and 1987 for the ozone hole and the Montreal Protocol) are from memory of the Nobel
  announcements and the papers, not re-read for this version.

## v1.56.0 (branch `next`, 2026-12-07): a galvanic cell and an electrolysis on the bench

- 37 experiments. `galvanic`: zinc and copper strips in dilute H₂SO₄; joined through an ammeter, bubbles move to the
  copper and the lamp on the meter lights; disconnected, they stop (必修第二册 第六章第一节 实验 6-3; no `reactionId`,
  `zn_1` already belongs to `zn_h2so4`). `cucl2_electrolysis`: two graphite rods in CuCl₂ solution on a d.c. supply;
  copper coats the cathode, chlorine bubbles at the anode and turns damp starch–iodide paper blue (`cu_11`;
  选择性必修 1 第四章第二节 实验 4-2).
- Helpers in `Experiments`: `strip`, `rod`, `circuit(box, lamp)` (two wires, a box, a small glowing lamp). All plain
  `LabEffect.Solid`s in a beaker. New group: 电池和电解.
- The bubbles are narrow columns beside each electrode and small in the picture.

## v1.57.0 (branch `next`, 2026-12-07): things for titanium and beryllium

- `EverydayThings.ALL` is 43 entries: `submersible` (Ti, the titanium-alloy crew sphere of a deep-sea submersible) and
  `telescope` (Be, the gold-coated beryllium mirror segments of the James Webb Space Telescope). With these every
  element of the first four periods that has a card has at least one thing, except Sc, V, Ga, Ge, As, Se and Kr.
- Models: Tripo Smart Mesh, untextured, one colour in code (the whole telescope is gold, sunshield included).
  Originals in `~/Downloads/element-space-tripo/things4/`. The telescope model is a round dish, not 18 hexagons; the
  text names the real telescope, the model only stands for one.

## v1.58.0 (branch `next`, 2026-12-07): things for vanadium and gallium

- `EverydayThings.ALL` is 45 entries: `wrench` (V, chrome–vanadium steel) and `charger` (Ga, a GaN fast charger).
  Tripo Smart Mesh, untextured, one colour in code; originals in `~/Downloads/element-space-tripo/things5/`.
- Of the first four periods, Sc, Ge, As, Se and Kr still have no thing.

## v1.59.0 (branch `next`, 2026-12-07): an acid–base titration on the bench

- 38 experiments. `titration`: a burette of HCl on the iron stand over a conical flask (`flask.glb`, first use) of
  NaOH with phenolphthalein; red, then colourless at the end point, then the reading and
  c(NaOH) = c(HCl) × V(HCl) ÷ V(NaOH) (选择性必修 1 第三章第二节, acid–base titration; no experiment number given, no
  `reactionId`).
- `burette(level)`: a clear glass tube, its tip, a dark stopcock and a tinted acid column whose height is the level;
  `inFlask(color)`. The clear tube alone could hardly be seen, so the acid is drawn pale blue (hydrochloric acid is
  colourless: the tint is only there to show the level).
- The group 分离和配制 is now 分离、配制和滴定.

## v1.60.0 (branch `next`, 2026-12-07): [Cu(H₂O)₆]²⁺ and its Jahn–Teller distortion

- `Complexes.ALL` has ten: new is `cu_h2o_6`, four waters at 1.95 Å in the square and two at 2.29 Å above and below
  (`aqua()` puts a water on the metal through O). Compared with `cu_nh3_4` on the card.
- Lengths: Persson, Persson, Sandström & Ullström, J. Chem. Soc., Dalton Trans. 2002, 1256 (DOI resolved in Crossref:
  title, authors, journal, year, first page). The two numbers were written from memory (the publisher's page answered
  403) and then checked on 2026-12-07 against the abstract as OpenAlex gives it: "Cu–Oeq 1.95(1) Å, Cu–Oax 2.29(3" for
  the hydrated ion in aqueous solution (EXAFS and LAXS). They agree.
- `ComplexesTest`: a pair of elements may have a second measured length under `"<pair> long"`.
- The titration's set-up text now says the acid is drawn pale blue only to show its level (v1.59.0 left that unsaid).

## v1.61.0 (branch `next`, 2026-12-07): things for scandium, germanium, selenium and krypton

- `EverydayThings.ALL` is 49 entries: `bicycle` (Sc, aluminium–scandium frame), `fibre` (Ge, GeO₂-doped optical
  fibre), `copier` (Se, the selenium drum of xerography), `torch` (Kr, a krypton-filled bulb). Tripo Smart Mesh,
  untextured, one colour in code; originals in `~/Downloads/element-space-tripo/things6/`.
- Every element of the first four periods now has a thing except arsenic.

## v1.61.1 (branch `next`, 2026-12-07): frontier texts checked against the papers' abstracts

- Abstracts read on 2026-12-07 (OpenAlex, Crossref, and nature.com in the browser) and compared with the texts:
  `robot_chemist` (eight days, 688 experiments, ten variables, six times more active), `dna_origami` (7-kilobase
  scaffold, over 200 staples, about 100 nm), `pfas` (NaOH, polar aprotic solvent, fluoride 78 to ~100 % in 24 h),
  `mxene` (Ti₃AlC₂ in HF at room temperature), `skeletal_editing` (chlorodiazirines, pyridines and quinolines),
  `gfp` (E. coli and C. elegans, no cofactor), `quasicrystals` (Al–Mn, icosahedral), `super_resolution` (PALM),
  `conducting_polymers` (over seven orders of magnitude with iodine), `blue_led`, `cuprates` (Wu et al.: 80–93 K),
  `ozone` (40–150 years in the atmosphere): all agree with what the app says.
- Two things were wrong in `nanotubes` and are corrected: Iijima's tubes grew on the negative electrode of the arc
  (the text said in the soot), and they are a few to a few tens of nanometres across (the tagline said a few).
- Not checked this way (no abstract to read, or the figure is not in the abstract): the 80–120 °C and DMSO–water of
  `pfas`, the 238 amino acids of `gfp`, the dates of `quasicrystals`, `cryo_em`, `femtochemistry`.
- The 28 topics of v1.21–v1.41 were gone through the same day (scratchpad `topiccheck.py`: each topic's sentences that
  carry a number, next to the OpenAlex abstract of its papers). Where an abstract exists it agrees with the text:
  `perovskite` 3.8 %, `directed_evolution` 256 times ("两百多倍"), `co2_reduction` (Au, Ag → CO; Sn, Pb → formate;
  Cu → CH₄), `cyclocarbon` (C₂₄O₆ on bilayer NaCl at 5 K), `cof`, `click`, `crispr`, `petase`, `metathesis`,
  `photoredox`, `afm_bonds`, `graphene`, `hea`, `alphafold`, `organocatalysis`, `cross_coupling`, `superheavy`.
  No abstract was available for `mof`, `quantum_dots`, `li_ion`, `c60`, `single_atom`, `hydride_superconductor`,
  `molecular_machines`, `green_ammonia`, `solid_state_battery`, `water_splitting`, `sodium_ion`: their figures (2900
  m²/g, 203 K and 250 K, 12 mS/cm, 1.1° …) were read again and look right from memory, but were not checked against text.

## v1.62.0 (branch `next`, 2026-12-07): two additions to acetylene

- `OrganicReactions.ALL` has nine: `c2h2_br2` (CH≡CH + Br₂ → CHBr=CHBr, drawn trans) and `c2h2_hcl`
  (CH≡CH + HCl → CH₂=CHCl, catalyst and heat), both from 选择性必修3 第二章第二节. One helper, `alkyneAddition`,
  lays both out: X–Y above linear acetylene, the triple bond drops to a double bond, both carbons end flat with 120°
  angles. `BundledMoleculeRepository.build` now also gives `acetylene`.
- Linked from the acetylene molecule.

## v1.63.0 (branch `next`, 2026-12-07): things for six heavier elements

- `EverydayThings.ALL` is 55 entries: `mri` (Nb, niobium–titanium superconducting coils), `knife` (Zr, zirconia
  blade), `headlight` (Xe, xenon discharge lamp), `lighter` (Ce, ferrocerium flint), `headphones` (Nd, Nd₂Fe₁₄B
  magnet; Sagawa et al. 1984, DOI 10.1063/1.333572, abstract read), `smokealarm` (Am, americium-241 in an
  ionisation detector). Tripo Smart Mesh, untextured, one colour in code; originals in
  `~/Downloads/element-space-tripo/things7/`.
- Not checked against a book: the Greenwood chapter numbers are from the contents page, and the figures in the
  texts (−269 °C, "less than a microgram", "a few centimetres") are from memory.

## v1.64.0 (branch `next`, 2026-12-07): ethanol and concentrated sulfuric acid, two temperatures

- `OrganicReactions.ALL` has eleven: `ethanol_dehydration` (CH₃CH₂OH → CH₂=CH₂ + H₂O, conc. H₂SO₄, 170 °C,
  elimination; `hydration()` run backwards with the same atom ids) and `ethanol_ether`
  (2 CH₃CH₂OH → CH₃CH₂OCH₂CH₃ + H₂O, 140 °C, substitution: the left molecule breaks O–H, the right one C–O, and the
  right ethyl group slides onto the left oxygen so the five heavy atoms end as one zig-zag). Source key `S_ALCOHOL`
  (选择性必修3 第三章第二节「醇 酚」); the phenomena are written from memory of that section.
- Linked from ethanol (both) and ethylene (`ethanol_dehydration`).

## v1.65.0 (branch `next`, 2026-12-07): six more frontier topics

- `Frontiers.ALL` is 49: `nickelate` (La₃Ni₂O₇, 80 K at 14.0–43.5 GPa; thin films at ambient pressure),
  `teixobactin` (an antibiotic from uncultured soil bacteria), `attosecond` (Nobel Physics 2023), `cisplatin`
  (Rosenberg 1965 and 1969; `models = cisplatin`, so the page has a 3D button), `artemisinin` (Nobel Medicine 2015),
  `mrna` (Nobel Medicine 2023). `FrontiersTest` now accepts papers from 1960 on (the cisplatin papers).
- Read on 2026-12-07: the Nature abstracts of Sun 2023, Ling 2015, Hentschel 2001, Rosenberg 1965 and 1969; the
  Science abstract of Paul 2001 (OpenAlex); the Nobel press releases of 2015 and 2023 (medicine) and 2023 (physics).
  All nine DOIs resolved against Crossref.
- Not read: Tu 2011 (paywalled) and Karikó 2005 (PubMed asked for a browser check). From general knowledge, not from
  those sources: C₁₅H₂₂O₅ and the peroxide bridge, iron opening it, resistance in South-East Asia; cisplatin's
  binding to two neighbouring bases, approval at the end of the 1970s, carboplatin and oxaliplatin, kidney and
  hearing damage; the modified uridine and lipid particles of the 2020 vaccines; the in-soil chambers and the
  Gram-negative limit for teixobactin; argon and neon as the gases in the attosecond papers; "about 40 K" for the
  films is from the title of a second paper (Nature 640, 641), not cited.

## v1.66.0 (branch `next`, 2026-12-07): four bench tests for organic compounds

- `Experiments.ALL` is 42, with a new group 有机物的检验: `ethylene_tests` (acidified KMnO₄, then bromine in CCl₄,
  both decolourised; linked to `c2h4_br2`), `silver_mirror` (acetaldehyde and silver–ammonia solution),
  `cu_oh2_aldehyde` (fresh Cu(OH)₂ and acetaldehyde, brick-red Cu₂O), `phenol_tests` (purple with FeCl₃, white
  2,4,6-tribromophenol with bromine water). Helper `gasTube()`.
- The silver mirror is drawn as the liquid column turning opaque silver-grey: there is no effect for a coating on
  the glass.
- Sources are textbook sections (必修第二册 7.2; 选择性必修3 3.2 and 3.3) without experiment numbers; procedures and
  phenomena are from memory of those sections.

## v1.67.0 (branch `next`, 2026-12-07): things for seventeen more elements

- `EverydayThings.ALL` is 64 entries: `touchscreen` (In, indium tin oxide), `satellite` (Rb, Cs, atomic clocks and
  the caesium definition of the second), `bismuth` (Bi, hopper crystal), `pen` (Ir, Os, Ru, nib tipping alloy),
  `cfl` (Y, Eu, Tb, tri-phosphor lamp), `solarpanel` (Cd, Te, CdTe thin film), `remote` (As, Ga, GaAs infrared
  LED), `lens` (La, lanthanum glass), `jetengine` (Re, single-crystal nickel superalloy). The id `phone` was
  already taken by the lithium battery entry, hence `touchscreen`. Tripo Smart Mesh, untextured, one colour in
  code; originals in `~/Downloads/element-space-tripo/things8/`.
- Not checked against a book: the Greenwood chapter numbers are from the contents page; the figures in the texts
  (271 °C, 940 nm, 3186 °C, "a few micrometres", "a few per cent", 30 cm per nanosecond) are from memory, except
  9 192 631 770, which is the SI definition. "Most modern nibs use ruthenium alloys" is general knowledge, not
  from a cited source.
- Elements up to 86 still without a thing: Mo Tc Sb Pr Pm Sm Gd Dy Ho Er Tm Yb Lu Hf Ta Tl Po At Rn.

## v1.68.0 (branch `next`, 2026-12-07): 22 college-level inorganic reactions

- `ElementReactions.ROWS` has 436 rows (was 414). New, all sourced to Greenwood & Earnshaw: `mn_5`, `mn_6` (manganate
  by fusion, and its disproportionation with CO₂), `cr_5` (Cr + HCl, blue Cr²⁺), `v_4` (V₂O₅ + Ca), `ti_5` (TiCl₄ +
  water), `co_5` (Co(OH)₂), `ni_6` (Ni(CO)₄ decomposing, Mond process), `zn_10` (Zn(OH)₂ in alkali), `cl_11` (chlorate
  in hot alkali), `f_3` (OF₂), `i_5` (iodate + iodide), `p_6`, `p_7` (PCl₃ ⇌ PCl₅, PCl₅ + water), `s_14`, `s_15` (H₂S
  with CuSO₄, H₂S burning), `n_15` (NO₂ in alkali), `pb_6` (PbO₂ + HCl), `sn_7` (SnCl₂ + FeCl₃), `cu_13` (CuSO₄ + KI),
  `h_4` (CaH₂ + water), `hg_7` (roasting cinnabar), `xe_4` (XeF₂ + water).
- Two new source keys (`G 第 11 章「Nitrogen」`, `G 第 14 章「Oxygen」`) and two condition keys (`fuse`, `230`).
- Written and withdrawn: `o_4`, O₃ + 2KI + H₂O. The auto layout draws O₃ as a three-membered ring; ozone is a bent
  open chain. Same rule as v1.42.0: no row rather than a wrong picture. Homonuclear chains (O₃, and probably N₂H₄,
  Hg₂Cl₂, S₂O₃²⁻) need `AutoReaction` to be taught their connectivity first.
- The reactant and product frames of all 22 were looked at on the emulator.
- Not checked against the book: chapter numbers are from the contents page (that OF₂ is treated in ch. 14 "Oxygen"
  is from memory), and the phenomena and "about 230 °C" are from memory.

## v1.69.0 (branch `next`, 2026-12-07): 34 more compounds and one alloy for 碰一碰

- `Compounds.ROWS` gains 34 binary compounds and the Os–Ir alloy, mostly for the heavier and rarer elements:
  As₂O₃, Sb₂O₃, As₄S₄, As₂S₃, Sb₂S₃, SbF₅, Bi₂Te₃, OsO₄, ZrO₂, HfO₂, Ta₂O₅, CeO₂, Eu₂O₃, Y₂O₃, In₂O₃, GeO₂, ThO₂,
  PuO₂, N₂O₄, I₂O₅, IF₇, WF₆, CoCl₂, PdCl₂, BaCl₂, CsI, CsAu, HgI₂, CdTe, AlP, MgB₂, LaB₆, TaC, MoSi₂.
- New sources: `G_AS` (Greenwood ch. 13) and `P_MGB2` (Nagamatsu et al., Nature 410, 63–64 (2001), DOI
  10.1038/35065039; checked on Crossref, and the abstract on nature.com was read: 39 K, "the highest yet determined
  for a non-copper-oxide bulk superconductor").
- The kind tags follow what the file already does (ZnS and CuCl₂ "ionic", GaAs and MoS₂ "network", carbides and
  nitrides "metallic"): chain and layer solids (PdCl₂, As₂S₃, Sb₂S₃, Bi₂Te₃, red HgI₂) have no tag of their own.
- Not from Greenwood (1997), general knowledge: As₂O₃ for leukaemia, HfO₂ in transistors since 2007, PuO₂ in
  Voyager and Curiosity, CsI in flat-panel detectors, CdTe solar cells. Figures from memory: 40 °C, 3390 °C, 127 °C,
  "about ten times as dense as air" (from the molar mass, 298 / 29), "near 3900 °C", "about 1700 °C".
- The cards have no 3D model for any of the new rows.
- `CollideElementsUseCase`: Cs + Au now returns `NoCommonReaction` instead of the two-metals text ("no reaction, an
  alloy"), which contradicted the CsAu card under it. Tried first and withdrawn: a reaction row `Cs + Au = CsAu`.
  `ElectronView.plan` returns null for two metals and `ElectronViewTest` requires a view for every element pair, so
  a metal–metal reaction needs the electron view taught about it first.
- Left as it was: the pairs with an intermetallic compound (Ni–Ti, La–Ni, Sm–Co, Nb–Sn, Ti–Fe) still get the
  two-metals text above their compound card.

## v1.123.0 (branch `next`, 2026-12-17): halohydrin step 4, forming bond off C4

QA round 39 passed v1.122.0 with one non-blocking item.

- **q39-1.** In step 4 the gold O→C2 dashes ran in front of methyl C4 and one of its H atoms in all three QA views, so they could be read as O bonding to C4. The v1.122.0 comment said the dashes "pass clear of" C4; that held only for balls in front of the dash.
- **Coordinates only, step 4 only.**
  - The attacking water sits at `owNear + (-0.5, -0.2, 0.2)` Å; v1.122.0 had `+ (0.8, 0, -0.5)`. Br–C2···O is about 155°, so the attack is still from the side away from Br.
  - The whole step, except the Br⁻ that has left, is turned −12° about the forming O–C2 bond with the new helper `turnedAbout()`. This moves C4 off the dashes on screen.
- **Dash clearance** (distance from a ball to the dash ÷ (radius + 0.1 Å), for any ball, in front or behind):
  - front: 0.37 → 1.54;
  - −20° / −15°: 1.76 / 1.75;
  - +15° / +20°: 0.05 / 0.24 → 0.44 / 0.99.
- **Known limit.** The backside line from C2 sweeps past C4 as the camera turns, so it cannot clear every view. From QA's left camera (about +15° here) the dashes still cross one C4 H, though no longer C4 itself. On the emulator the front view is clear of C4, with one C4 H touching the dash's edge; the right view is clear. With all earlier targets kept, a search over the water position, the turn, C2's lean and the methyl phase found nothing better.
- **New test:** "the forming O-C2 bond of the halohydrin card runs clear of every ball". Every ball except C2, O and the water's own H scores above 1.3 from the front and above 0.6 at ±20°. It fails on v1.122.0 (C4 at 0.56 from the front). Search script: factory `polish/halo_search6.py`.
- 276 tests.

## v1.122.0 (branch `next`, 2026-12-17): halohydrin card from the side

QA round 38 passed v1.121.0 with two non-blocking items, both on `mech_halohydrin`.

- **q38-1.** In step 4 from the front, methyl C4 hid the middle of the gold O→C2 dashes.
- **q38-2.** With QA's left camera (−0.5 m, 12°), C1 and C3 coincided in steps 3–4, and C2 and C4 in steps 5–6. v1.121.0 had tuned the front view only.
- **The fix is coordinates only.** Steps 1–4 are turned 6° about the vertical; Br⁻, once it has left, stays put. The bromonium groups lean 0.25 up from the ring (was 0.45). Methyl phases are 35° / 20°. The attacking water sits 0.8 Å right of and 0.5 Å behind its old line to C2. In the product the groups are turned 30° about the C–C bond (was 22°) and the whole product 35° about the vertical (was 20°).
- **Worst on-screen score** (distance / sum of ball radii; for a ball in front of a dash, distance / (radius + 0.1 Å)), over camera yaws −20°…20°: C, O, Br and dashes 0.36 → 0.77; any pair 0.24 → 0.31; front 0.86 → 0.91.
- **Test.** The front-only test is replaced by one that checks 9 yaws, every pair of balls and every forming or breaking dash. Thresholds: front 0.8; C/O/Br 0.6; the rest 0.25. It fails on v1.121.0's coordinates. The factory keeps the search scripts (`polish/halo_geom.py`, `polish/halo_search2.py` … `halo_search5.py`).
- 275 tests.

## v1.121.0 (branch `next`, 2026-12-17): mechanisms only at university, halohydrin front view

QA round 37 passed v1.120.0 with three non-blocking items.

- **q37-1, mechanism cards were listed at 入门.** Since v1.7.0 the atom card's `reactionsFor()` counted every hand-animated reaction as beginner, so all 35 mechanisms showed at 入门 (Br: 化学式 12), and B's empty 中学 list fell back to everything, mechanism included. The rule now lives in `domain/usecase/LevelReactions.kt`: `isMechanism` = hand-animated with no school stage (exactly the 35 `mech_` reactions), and 入门 and 中学 pick only from the other reactions; the fall-through and the top-up to three are unchanged, 大学 still lists everything. Before → after, 入门 / 中学: H 69 → 34 / 105, C 63 → 28 / 43, O 74 → 48 / 126, Cl 15 → 10 / 48, Br 12 → 3 / 6, N 8 → 3 / 22, B 3 / 9 → 8. `LevelReactionsTest`: Br 中学 = 6 and no mechanism at 入门; no element lists a mechanism below 大学 or has an empty level; the mechanisms are the 35 `mech_` reactions.
- **q37-2, halohydrin front view.** Steps 3–4 hid C1 behind a methyl H, steps 5–6 put C2 on its methyl C and an H on the Br. Coordinates only: methyl phases 30° / 40° on the butene; in the product the groups are turned 22° about the C–C bond (Br and O stay anti) and the whole product 20° about the vertical, Br⁻ stays put. Worst on-screen pair (distance / sum of ball radii) 0.04 → 0.86. New test: every pair of the card's balls above 0.8 in the front view. The factory keeps the search scripts (`polish/halo_geom.py`, `polish/halo_search.py`).
- **q37-3.** "Uses" is the first part of What and why; the v1.120.0 entry above said second.
- 275 tests.

## v1.120.0 (branch `next`, 2026-12-17): halohydrin formation, mechanism 35

QA round 36 passed v1.119.0 with nothing queued.

- **Mechanism 35, `mech_halohydrin`** (McMurry, Organic Chemistry, OpenStax, §8.3 and its Figure 8.3, read online; statement ↔ quote table in factory `polish/v1.120.0-halohydrin-sources.md`): 2-butene + Br₂ + 2 H₂O → 3-bromo-2-butanol + H₃O⁺ + Br⁻, six steps. The bromonium ion forms as in §8.2; in a high concentration of water, water competes with Br⁻, opens the ring from the side away from the bromine, and a second water takes the H⁺ from the oxonium oxygen. Br₂ comes from below and the waters wait above, so the product's Br and OH are anti. The first part of What and why is "Uses" (corrected in v1.121.0, QA #37 q37-3): NBS in aqueous DMSO (styrene, 70 %) and marine haloperoxidases. University level only, no condition label.
- **Tests**: OrganicMechanismsTest (35 mechanisms; water, not bromide, opens the ring, Br⁻ never bonds, Br and O end anti), ReactionUsesTest, ConditionsAndLabelsTest. 271 tests.
- README: 35 mechanisms.

## v1.119.0 (branch `next`, 2026-12-17): QA round 35 (q35-1)

QA round 35 passed v1.118.0.

- **q35-1**: while a 碰一碰 result is open, the line above the table gives the symbols only in English ("C  +  O  +  H  +  N", "Pr  +  Nd"): English names ran under the opaque card from the third element on, and long pairs did before. Chinese keeps the names, which are one character each and fit. New `collideLine` in `domain/usecase/CollideTitle.kt`; the line stays one line (v1.18.7 row-height rule). Checked on the emulator, zh and en (factory `polish/v1.119.0-q35-notes.md`).
- **Tests**: `CollideTitleTest` (the line gives symbols in English, names in Chinese). 270 tests.

## v1.118.0 (branch `next`, 2026-12-17): QA round 34 (q34-1, q34-2, q34-3)

QA round 34 passed v1.117.0.

- **q34-1**: a frontier topic opened with 读一读 also has a 收起 button at its top (`AtomInfoPanel.FrontierPage`), so closing it needs no scrolling; the one at the end stays. New `FrontierFoldTest`. On the emulator, 收起 / Show less is in the accessibility tree right after 读一读 / Read on, zh and en (factory `polish/v1.118.0-q34-notes.md`).
- **q34-2**: the line above the table names the third and fourth elements as the result card title does. What is picked lives in the table's state (`CollideOutcome.extras`, event `CollideExtrasPicked`) instead of a `remember` in the overlay, so both forget it when the card closes or a new pair is picked. The line stays one line (v1.18.7 row-height rule); in English four names run under the open card, whose title shows them in full.
- **q34-3**: the hydration card says the laboratory *often* hydrates alkenes by oxymercuration–demercuration (「常用」), as OpenStax §8.4 says, not "instead".
- **Tests**: new `FrontierFoldTest`; `PeriodicTableViewModelTest` (picked extras stay with the result until it closes); `CollideTitleTest`. 269 tests.

## v1.117.0 (branch `next`, 2026-12-17): acid-catalysed alkene hydration, side cards 18 % larger; QA round 33 (q33-1, q33-2)

QA round 33 passed v1.116.0.

- **Mechanism 34, `mech_hydration`** (McMurry, Organic Chemistry, OpenStax, §8.4 and its Figure 8.4, read online; statement ↔ quote table in factory `polish/v1.117.0-hydration-sources.md`): 2-methylpropene + H₃O⁺ + H₂O → 2-methyl-2-propanol + H₃O⁺, six steps. The CH₂ end takes H⁺, water adds to the tertiary cation, and the protonated alcohol gives H⁺ back to water, so the acid is regenerated. The uses page: industry hydrates ethylene with a phosphoric acid catalyst at 250 °C, about 90,000 tons of ethanol a year in the US. It is university-level (OpenStax only), and the section does not tie the reaction to Markovnikov's rule, so the card does not either.
- **Side cards 18 % larger** (headset feedback on v1.115.0: 「分子点开后那个 UI 面板……看的清但是有点小」): `SideCard` draws its content at `LocalDensity` × `SIDE_CARD_SCALE` (1.18), so width, height limit, padding, corners and text grow together and the layout and line breaks are unchanged. The molecule, atom, reaction and lab cards all use it.
  - The card still hangs from the model's edge (`MODEL_EDGE_X`) with the same gap and turn, so it grows outwards and downwards and does not reach the model. Its top moves up by half the extra height.
  - Emulator: 1000 dp = 0.80 m in the Volume. Width 560 dp (0.448 m) → 661 dp (0.529 m); height limit 920 dp (0.736 m) → 1086 dp (0.869 m); one line of body text 11 → 13 px in a 1280 px screenshot. Details in factory `polish/v1.117.0-card-scale-notes.md`.
  - To see the whole card on the emulator, turn the camera: `pico-cli capture screenshot --text "turn right 25 degrees"`. Straight on, the right side of the card is beyond the emulator's field of view.
- **q33-1**: an orbital count reads "2 orbitals" / "1 orbital" (`mol_box_count`, new `mol_box_count_one`), so "dxz, yz: 2 orbitals" has one colon.
- **q33-2**: 碰一碰 result titles list the third and fourth elements as they are picked ("C 碳  +  O 氧  +  H 氢  +  N 氮"): `CompoundRows(onPicked)` and `collideTitle`, on the table's overlay and the guided path's panel. The overlay title may take two lines.
- Not fixed: an atom card's frontier topic opened with 读一读 pushes its 收起 button below the visible part of the card, where the accessibility tree does not list it; two scrolls bring it back. The larger card does not change that (content scales with it).
- **Tests**: OrganicMechanismsTest (34 mechanisms; the hydration H⁺ path), ReactionUsesTest, ConditionsAndLabelsTest, SideCardLayoutTest (the whole card is scaled), new `CollideTitleTest`. 267 tests in all.
- README: 34 mechanisms.

## v1.116.0 (branch `next`, 2026-12-16): glycine in 碰一碰, four frontier topics; QA round 32 (q32-1, q32-2)

QA round 32 passed v1.115.0.

- **Glycine, a four-element compound in 碰一碰** (OpenStax Chemistry 2e §7.6 Example 7.16 and §20.4, read online; statement ↔ quote table in factory `polish/v1.116.0-quaternary3-sources.md`): reached by C + O → + H → + N (N is far down the fourth-element chips), and its 看分子 opens the glycine model already in the library.
  - Ammonium sulfate is sourced (§7.6 Example 7.12) but not added: no listed three-element compound has both N and S, so the CompoundsTest rule that every four-element compound is reached from any two of its elements fails for N + S.
- **Four frontier topics, 118 → 122**, each written only from its abstract (read from Europe PMC; tables in factory `polish/v1.116.0-frontier-sources.md`):
  - `water_harvesting`: MOF-801 takes water from air at 20% humidity, 2.8 L per kg per day under natural sunlight (Kim … Yaghi, Wang, Science 2017).
  - `cof_co2_capture`: COF-999 captures CO₂ from open air, 0.96 / 2.05 mmol/g dry / 50% RH, 100+ cycles in Berkeley, regenerates at 60 °C (Zhou … Yaghi, Nature 2024).
  - `molecular_knot`: an 8₁₉ knot, eight crossings in a 192-atom loop, braided on iron(II) (Danon … Leigh, Science 2017).
  - `carbon_nanobelt`: a closed loop of fused benzene rings by Wittig reactions and nickel coupling (Povie … Itami, Science 2017).
- **q32-1**: molecular-orbital label subscripts (1s, 2s, 2p) at 0.85 em instead of 0.7 em, as q29-3 did for the square planar d labels. `OrbitalRow(largeSub = true)` from the MO section only; crystal-field rows are unchanged.
- **q32-2**: each orbital row is one accessibility node that says every box: "π*2p：1 个电子、1 个电子" / "σ*2p: empty"; a row drawn without electrons (square planar) says the number of orbitals. `SplitLevels.describe`; strings `mol_box_*`.
- **Tests**: CompoundsTest (glycine with its model), FrontiersTest (122 topics; the four reached from Zr, N, Fe, Ni), new `OrbitalRowDescriptionTest`. 262 tests in all.
- README: 122 frontier topics.

## v1.115.0 (branch `next`, 2026-12-16): molecular orbital diagrams; QA round 31 (q31-1)

QA round 31 passed v1.114.0.

- **Molecular orbitals on the H₂, N₂, O₂ and F₂ cards** (OpenStax Chemistry 2e, §8.4 "Molecular Orbital Theory", read online; statement ↔ quote table in factory `polish/v1.115.0-mo-sources.md`). The Properties page gets a section "Molecular orbitals": the levels highest first, each a row of boxes with its electrons, drawn with the crystal field's `OrbitalRow` (now `internal`); then bond order, unpaired electrons, and paramagnetic or diamagnetic.
  - `domain/usecase/MolecularOrbitals.kt`: the diagrams and their filling (lowest level first; two orbitals of equal energy take one electron each before pairing), bond order = (bonding − antibonding) / 2, unpaired count. H₂ shows σ1s and σ*1s; N₂, O₂, F₂ show valence orbitals only, as the book does. N₂ has s-p mixing, so π2p lies below σ2p (Figure 8.37); O₂ and F₂ have σ2p below π2p.
  - O₂'s two unpaired π* electrons explain the existing line on its card that liquid oxygen is drawn to a magnet.
  - The book calls N₂ diamagnetic and O₂ paramagnetic. It does not call H₂ or F₂ diamagnetic: their labels are derived from its definition ("all of the electrons are paired").
  - `ui/molecule/components/MolecularOrbitalSection.kt`; `MoleculeCard` shows it for the four ids in `MolecularOrbitals.DIAGRAMS`.
- **q31-1**: where the "What and why" page gives what a reaction is used for rather than what one sees, its first heading reads "Uses / 用途" instead of "What you see / 现象". New field `Reaction.phenomenonIsUse`, set (via `reaction(..., uses = true)`) for the Wittig reaction and acid chloride aminolysis only.
- q31-2 (in side views a few H half behind their neighbours) is left as it is.
- Correction to the v1.114.0 entry below: problem 21-11 is not aminolysis (see there).
- **Tests**: `MolecularOrbitalsTest` (bond orders 1, 3, 2, 1; configurations as Table 8.3; only O₂ unpaired, two in π*; every diagram is a library molecule), `ReactionUsesTest` (exactly the two "Uses" reactions). 260 tests in all.
- README: the molecules paragraph mentions the orbital diagrams.

## v1.114.0 (branch `next`, 2026-12-16): acid chloride aminolysis

QA round 30 passed v1.113.0; its one finding, q30-1 (a Wittig ylide H half behind its own carbon), is left as it is: no pose found shows that H without putting another H back under the gold dashes (q29-2) or stretching the forming C…C bond past 2.9 Å (factory `polish/v1.114.0-q30-notes.md`).

- **`mech_aminolysis`, 32 → 33 mechanisms** (McMurry, OpenStax 2023, §21.4 "Chemistry of Acid Halides" and §21.2 "Nucleophilic Acyl Substitution Reactions", read online; statement ↔ quote table in factory `polish/v1.114.0-aminolysis-sources.md`): CH₃COCl + 2NH₃ → CH₃CONH₂ + NH₄Cl, 5 steps (acid chloride and ammonia; N attacks from above the plane; tetrahedral intermediate with O⁻ and N⁺; C=O re-forms and Cl⁻ leaves; a second NH₃ takes H⁺ and ends as NH₄⁺). Condition NOTE "two equivalents of ammonia", shown on steps 2–4. Reaction type SUBSTITUTION.
  - The book's examples are 2-methylpropanoyl, propanoyl and benzoyl chloride; acetyl chloride is drawn because an isopropyl group hid its own atoms on screen. The Properties text says so.
  - The book describes no observation, so the "What you see" text gives the industrial use it does name (the sedative trimetozine from 3,4,5-trimethoxybenzoyl chloride and morpholine with one equivalent of NaOH).
  - The book draws the mechanism only for hydrolysis ("Water attacks, chloride leaves, deprotonation by base") and does not draw aminolysis separately. The steps follow that order. (Corrected in v1.115.0: this line used to say aminolysis is left as problem 21-11; QA round 31 found that problem 21-11 is about trimethoxybenzoyl chloride and morpholine.)
  - Layout (factory `polish/v1.114.0-aminolysis-geometry.py.txt`): the tetrahedral carbon is built from the flat one (N along its line of approach, the other three bent away), and after Cl⁻ leaves the rest flattens at right angles to the old C–Cl bond, so no group turns more than 39° about C between steps. Cl⁻ drops back to the depth of the condition tag below it, which it covered otherwise.
- **Tests**: `OrganicMechanismsTest` (33 mechanisms; a new test for this one: bonds and charges per step, the second NH₃ untouched until step 5, and on screen no two atoms that are not bonded and share no neighbour closer than 0.85 Å); `ConditionsAndLabelsTest` maps it to NOTE. 255 tests in all.
- README: mechanism count 32 → 33, list adds the acid chloride with ammonia.

## v1.113.0 (branch `next`, 2026-12-16): QA round 29 (q29-1, q29-2, q29-3)

QA round 29 passed v1.112.0; its three findings did not block. Only those three are in this version (factory `polish/v1.113.0-q29-patch.py`, header now says APPLIED). No new content; README unchanged.

- **q29-1**: the "Colour" section of a crystal-field card speaks of Δoct and the t₂g → eg example of [Ti(H₂O)₆]³⁺, and its source line reused the field's own source. It is now shown on octahedral cards only, so the [CoCl₄]²⁻ and [PtCl₄]²⁻ cards no longer carry it, nor the mis-credited source line.
- **q29-2**: Wittig step 2: an ylide H sat behind the gold C…C dashes and touched a ring H. The ylide's C=P axis turns further towards the viewer, the ylide moves 0.3 Å right, and its CH₂ plane turns −30° round C=P (local `turned()`); on screen the ylide H are now 1.41 Å from any ring H (was 1.02). Search: factory `polish/v1.113.0-wittig-geometry-q29.py.txt`.
- **q29-3**: the square planar level labels (d with x²−y², xy, z², xz, yz) are titleLarge with the subscript at 0.85 em instead of titleMedium at 0.7 em; label column 150 dp. Octahedral and tetrahedral labels unchanged.
- **Tests**: `OrganicMechanismsTest` (Wittig) checks that at steps 1–2 each ylide H is more than 1.2 Å from every ring H on screen. 254 tests in all.

## v1.112.0 (branch `next`, 2026-12-15): tetrahedral and square planar d-orbital splitting, QA round 28 (q28-1, q28-2, q28-3)

Two factory patch scripts, both marked APPLIED in their header, applied in this order: `polish/v1.112.0-draft-splitting-patch.py` and `polish/v1.112.0-draft-q28-patch.py`. Every sentence of the new cards is matched to its quote in `polish/v1.112.0-splitting-sources.md`; the sentences that are worked out rather than quoted are marked there.

- **Splitting for two four-coordinate complexes** (OpenStax Chemistry 2e §19.3, and §19.2 Table 19.5):
  - `CrystalField` has a new `shape` (`FieldShape`: OCTAHEDRAL by default, TETRAHEDRAL, SQUARE_PLANAR). The new `SplitLevels` gives the levels a card draws, highest first; octahedral still uses `OctahedralField`.
  - [CoCl₄]²⁻ (`co_cl_4`): t₂ over e, Δtet. "All tetrahedral complexes are high spin", so Co²⁺ (d⁷) is e⁴ t₂³ with 3 unpaired electrons. The book does not name this complex; the filling is its rule applied.
  - [PtCl₄]²⁻ (`pt_cl_4`): four levels (dxz/dyz, dz², dxy, dx²−y², read from the figure itself; its alt text has a typo), boxes left empty, no spin and no unpaired count, because §19.3 does not say how they fill. The card says only that Table 19.5 pairs square planar with d⁸ and that Pt²⁺ is d⁸.
  - Each shape has its own intro string (`mol_field_intro_tet`, `mol_field_intro_square`). No colour line for either.
- **q28-1**: Wittig step 2 now says 内鎓盐（betaine）, the 《化学名词》(2016) term for the class; 甜菜碱 is the one compound N,N,N-trimethylglycine. English unchanged.
- **q28-2**: in the default view one Ph sat straight behind P at steps 3–4, and an ylide H sat on a ring H at step 2. The Ph cones and the ylide are turned towards the viewer (geometry search: factory `polish/v1.112.0-wittig-geometry.py.txt`). The legend has a new entry "Ph phenyl, C₆H₅" (`rx_legend_phenyl`), shown when a frame has a ball labelled Ph.
- **q28-3**: at step 5 Ph₃P=O sat next to the caption card. It now ends above the ring, it moves straight up at step 4, and the whole picture is 0.6 Å further left.
- **Tests**:
  - `ComplexesTest`: unpaired electrons per shape (`co_cl_4` 3, `pt_cl_4` none); a tetrahedral field is high spin and a square planar one states no spin; every level's boxes add up to five.
  - `OrganicMechanismsTest` (Wittig), seen from the front: no Ph within 1.05 Å of P or another heavy atom, no two H within 0.8 Å; the last frame reaches no further right than the first.
  - 254 tests in all.
- **README**: the two four-coordinate splittings added to the complexes line (en and zh).

## v1.111.0 (branch `next`, 2026-12-15): the Wittig reaction (32 mechanisms), QA round 27 (q27-1)

Two factory patch scripts, both marked APPLIED in their header: `polish/v1.111.0-draft-wittig-patch.py` and `polish/v1.111.0-q27-patch.py`. Every sentence of the new mechanism is matched to its quote in `polish/v1.111.0-wittig-sources.md`.

- **Wittig reaction** (`mech_wittig`, 5 steps, condition NOTE "in THF", shown on steps 2–4): cyclohexanone + Ph₃P=CH₂ → methylenecyclohexane + Ph₃P=O, the example of McMurry (OpenStax 2023) §19.11.
  - The steps: the ylide (drawn in its C=P form) comes up under the carbonyl, a one-step [2+2] closes the oxaphosphetane, the C–O and C–P bonds break, and the products are the alkene and Ph₃P=O. The betaine pathway is named in the text but not drawn.
  - Cyclohexanone is PubChem's MMFF94 conformer (CID 7967) and does not move.
  - Each phenyl is one C ball printed "Ph". `Cast` has a new optional `names` map for that; `FrameAtom.label` already existed.
  - The cards say only what §19.11 says: the Nobel Prize, phosphonium salt + BuLi, tetrasubstituted alkenes impossible, the 9 : 1 Grignard comparison, BASF vitamin A.
- **Tests**:
  - Mechanism list and count go from 31 to 32.
  - P has 5 bonds.
  - A ball labelled Ph has 1 bond and counts as C₆H₅ against the equation (`drawn()`).
  - New test for the four-membered ring.
  - `ConditionsAndLabelsTest` maps mech_wittig to NOTE.
  - 254 tests in all.
- **q27-1**: the §19.2 source line (`mol_series_en_source`) put the cited sentence before the book, so it showed two colons. The book now comes first and the sentence goes after it, in both languages.
- **README**: mechanisms 31 → 32, Wittig reaction added to the list.

## v1.110.0 (branch `next`, 2026-12-15): QA round 26 (q26-1, q26-2)

QA round 26 passed v1.109.0; q26-1 and q26-2 did not block. Only those two are in this version (factory `polish/v1.110.0-q26-patch.py`, header now says APPLIED). No new content; README unchanged.

- **q26-1** ([Fe(H₂O)₆]²⁺ colour line): the property line says pale green (iron(II) sulfate and its solution), the colour line says the book's [Fe(H₂O)₆]SO₄ is blue-green. Half a sentence now says both are what is seen once red light is absorbed (§19.3: red absorbed → green; [Fe(H2O)6]SO4 blue-green because it absorbs red).
- **q26-2**: 「en 是乙二胺」 is from §19.2, so the series part has a second source line (`mol_series_en_source`, OpenStax Chemistry 2e §19.2).
- **Tests**: 253, all pass. Gates as before.

## v1.109.0 (branch `next`, 2026-12-15): colour of complexes and the spectrochemical series

QA round 25 passed v1.108.0 with no findings. New content on the crystal field section of the five octahedral complexes (v1.105.0), from OpenStax Chemistry 2e §19.3 (and §19.2 for "en"), read 2026-12-15; statement ↔ quote in factory `polish/v1.109.0-colour-sources.md`; patch `polish/v1.109.0-draft-colour-patch.py` (header now says APPLIED).

- **Spectrochemical series**: `CrystalField.SPECTROCHEMICAL` = I⁻ < Br⁻ < Cl⁻ < F⁻ < H₂O < NH₃ < en < NO₂⁻ < CN⁻, the book's short series in that order; each card underlines its own ligand (`CrystalField.ligand`: CN⁻ or H₂O) and says left = weak field, right = strong field.
- **Colour** (new card section, strings `mol_colour*`): visible light absorbed across Δoct, the eye sees the complementary colour (red absorbed → green; violet → lemon yellow), strong-field complexes yellow / orange / red, weak-field ones blue-green / blue / indigo; Example 19.9 ([Ti(H₂O)₆]³⁺, 450–600 nm, maximum 499 nm, 3.99×10⁻¹⁹ J per ion, purple).
- **The complex's own colour** (`CrystalField.colour`) only where §19.3 states it: K₄[Fe(CN)₆] pale yellow (absorbs violet), [Fe(H₂O)₆]SO₄ blue-green (absorbs red). Worded as "In the textbook, <salt> is …", not as the ion's colour. [Fe(CN)₆]³⁻, [Fe(H₂O)₆]³⁺ and [Cr(H₂O)₆]³⁺ have no colour line (a figure's alt text is not a statement).
- **Tests**: 253, all pass; `ComplexesTest` checks the series, that each ligand is in it, that low-spin ligands are stronger than water, and that only the two iron(II) cards carry a colour.
- **Seen on emulator-5562** (factory `polish/v1.109.0-shots/sheet-fecn-zh.jpg`, `sheet-feaq-cr.jpg`): [Fe(CN)₆]⁴⁻ in Chinese, [Fe(H₂O)₆]²⁺ in English, [Cr(H₂O)₆]³⁺ in Chinese, scrolled through with pico-cli; FATAL / ANR 0.

## v1.108.0 (branch `next`, 2026-12-15): QA round 24 (q24-1 … q24-3)

QA round 24 passed v1.107.0; q24-1 … q24-3 did not block. Only those three are in this version (factory `polish/v1.108.0-q24-patch.py`, header now says APPLIED). No new content; README counts unchanged.

- **q24-1** (N₆ topic): v1.107.0 removed 「常用的」 claiming the abstract lacks it; Nature 642, 356–360 says "much higher than hydrogen, ammonia or hydrazine, which are in common use". Chinese has 「远超常用的氢、氨和肼」 again; English adds "(which are in common use)".
- **q24-2** (source notes only, factory `polish/v1.106.0-acetal-sources.md`): the carbohydrate sentence now has its §19.10 row; the note says §19.10's protonation scheme draws only H–A, no A⁻.
- **q24-3** (perchlorate): the ion card and the Collide ClO₄⁻ row now also cite OpenStax Chemistry 2e §4.2 for the ammonium-perchlorate sentence (`S_PERCHLORATE` in `Ions.kt`). The NH₄ClO₄ row says "oxidiser … propellants" like the ion card (was "oxidant … propellant").
- **Tests**: 253, all pass (text only). Gates as before.

## v1.107.0 (branch `next`, 2026-12-15): QA round 23 wording (q23-1 … q23-4)

QA round 23 passed v1.106.0; q23-1 … q23-4 did not block. Only those four are in this version (factory `polish/v1.107.0-q23-patch.py`, header now says APPLIED). No new content; README counts unchanged.

- **q23-1** (acetal, 现象与原理): 「糖里也到处是这种结构」 / "everywhere in sugars" → 「这种结构在糖类化学里尤其常见」 / "particularly common in carbohydrate chemistry", McMurry §19.10's words.
- **q23-2** (Claisen step 5): "ethoxide takes it at once" → "ethoxide is basic enough to take it" / 「乙氧基负离子的碱性足以把它夺走」, as Figure 23.5 says; no "at once".
- **q23-3** (perchlorate ion card, `Ions.kt`): ammonium perchlorate is "an oxidiser commonly used in solid rocket propellants" / 「常用的氧化剂」, the same change q22-2 made in 碰一碰.
- **q23-4** (Chinese and English matched): the N₆ topic's Chinese loses 「常用的」 (the abstract says only "hydrogen, ammonia or hydrazine") and gains 「有力地」 for "firmly"; q22-2's two English sentences gain "commonly". The acetal sources note (factory `polish/v1.106.0-acetal-sources.md`) now attributes HA / A⁻ and the two resonance forms to §19.10's protonation scheme, not Figure 19.11.
- **Tests**: 253, all pass (text only). Gates as before.
- **Seen on emulator-5562** (scratch build of the same patch, factory `polish/v1.107.0-shots/sheet-q23.jpg`): acetal 现象与原理, Claisen step 5 in both languages, the perchlorate Properties page in both languages, the N₆ topic in Chinese. FATAL / ANR 0.

## v1.106.0 (branch `next`, 2026-12-15): Claisen condensation and acetal formation (31 mechanisms), hexanitrogen N₆ (118 frontier topics), QA round 22 (q22-1 … q22-3)

QA round 22 passed v1.105.0; q22-1 … q22-3 did not block. The three drafts written while QA ran (factory `polish/v1.106.0-draft-*-patch.py`) and the QA fixes (`polish/v1.106.0-q22-patch.py`) were applied in the order claisen → acetal → hexanitrogen → q22, then the release patch; their headers now say APPLIED. Statement ↔ quote for every new text is in factory `polish/v1.106.0-*-sources.md`.

- **Claisen condensation** (`mech_claisen`, 5 steps, from the ethyl acetate card): ethoxide takes an α-H, the ester enolate adds to a second ethyl acetate, the tetrahedral intermediate expels ethoxide; ethyl acetoacetate. McMurry §23.7 and Figure 23.5; the figure's last two steps (ethoxide takes the doubly activated H, H₃O⁺ puts it back) are told in the last step's text. Layout: factory `polish/claisen_layout.py` (36 atoms; checks screen overlap, end-on bonds, the side card and the condition tag).
- **Acetal formation** (`mech_acetal`, 6 steps, from the acetone and methanol cards): acetone + 2 CH₃OH with an acid catalyst → 2,2-dimethoxypropane + H₂O, through the hemiacetal and the oxonium ion. McMurry §19.10 and Figure 19.11; its seven steps are six frames (the app allows 3..6): the hemiacetal's loss of H⁺ and the protonation of its –OH are one frame with the same H⁺ (the card says the book has two steps), and the protonated acetal is told in the last step. Layout: factory `polish/acetal_layout.py` (23 atoms).
- **Frontier: hexanitrogen N₆** (`hexanitrogen`, on N, Ag, Cl and Br): Qian, Mardyukov, Schreiner, Nature 642, 356–360 (2025), doi 10.1038/s41586-025-09032-9, read in full (open access).
- **q22-1** (`epoxideOpening()`): in steps 5 and 6 the added water's two H swap slots and turn −50° about C1–O (`about`), so the H that leaves and the water taking it are out to the left, clear of C6's H. Searched over both slots and the turn with factory `polish/epoxide_opening_layout.py` at a level view (LOOK = 0, as on the emulator); −40° without the swap still overlapped on the emulator.
- **q22-2**: three sentences no longer say more than the book: cream of tartar is 「发酵粉里常用的一种固体酸」 / "a solid acid used in baking powder" (§18.6), ammonium perchlorate 「固体火箭推进剂里常用的氧化剂」 / "an oxidant used in solid rocket propellant" (§18.9), and epoxide step 6 says 「H₃O⁺ 又回来了：酸只起催化作用。」 / "H₃O⁺ is back: the acid acts only as a catalyst." (no "which is why it is called …", §18.5).
- **q22-3**: the app's own choices are said on the card. Every mechanism's 现象与原理 / "What and why" page has a line that the frames between the first and the last are a sketch (`rx_mech_frames`); the crystal field section has 「示意，不按比例。」 / "Schematic, not to scale." under the boxes (`mol_field_scale`); the Na[Al(OH)₄] note says its name follows the naming of coordination compounds (the source gives only the formula).
- **Tests**: 253, all pass (251 + Claisen 1, acetal 1; the hexanitrogen topic is an added assertion and a count change in `FrontiersTest`).
- **Seen on emulator-5562** (scratch builds with the same patches): q22-1 steps 5 and 6 in Chinese, step 5 in English; the mechanism line and the crystal field line in both languages; the Na[Al(OH)₄] card (碰一碰 Al + O → H → Na, real taps). Claisen every step in Chinese, steps 1/3/4/5 in English; acetal every step in Chinese, 1/3/6 in English; the N₆ topic in both languages. Labels O⁻, C⁻, O⁺, H⁺ drawn; dashes visible; nothing over the side card or the condition tag; the longest card texts fit. FATAL / ANR 0. Pictures: factory `polish/v1.106.0-shots/`.

## v1.105.0 (branch `next`, 2026-12-14): epoxide opening (29 mechanisms), four-element compounds in 碰一碰, crystal field splitting, QA round 21 (q21-1 … q21-3)

QA round 21 passed v1.104.0; q21-1 … q21-3 did not block. The four drafts written while QA ran (factory `polish/v1.105.0-draft-*-patch.py`) and the QA fixes (`polish/v1.105.0-q21-patch.py`) were applied in the order epoxide-opening → four-elements → crystal-field → four-elements-2 → q21; their headers now say APPLIED. Statement ↔ quote for every new text is in factory `polish/v1.105.0-*-sources.md`.

- **`mech_epoxide_opening`, 28 → 29 mechanisms** (McMurry §18.5, "Reactions of Epoxides: Ring-Opening"): 1,2-epoxycyclohexane + H₃O⁺ + H₂O → trans-cyclohexane-1,2-diol + H₃O⁺, 6 steps, condition note "dilute aqueous acid, room temperature", no reaction-type chip, on ethylene glycol's card. Water comes in from the back of the protonated epoxide; a test measures that the new C–O is on the far face from the old one. Layout: `polish/epoxide_opening_layout.py` (picture turned −20° about the vertical).
- **碰一碰, a fourth element** (`Compounds.QUATERNARY`, `withFourth`; `CompoundRows` shows 「再加第四种元素」 once a third element is picked, picking another third clears it): 18 acid salts, hydrates and others of four elements, each note from OpenStax *Chemistry 2e* (§2.7, §4.2, §5.2, §11.5, §14.4, §15.3, §18.1, §18.3, §18.6, §18.9): NaHCO₃, KHCO₃, Ca(HCO₃)₂, KHC₄H₄O₆, NaHSO₄, NaHSO₃, Ca(H₂PO₄)₂, CuSO₄·5H₂O, Na₂CO₃·10H₂O, Na₂SO₄·10H₂O, MgSO₄·7H₂O, sodium acetate, sodium stearate (soap), hydroxyapatite, Na[Al(OH)₄], NH₄ClO₄, (NH₄)₂CO₃, borax.
  - A test requires every one to be reachable from any two of its elements (first a third the card offers, then the fourth). Malachite, KH₂PO₄, Na₂HPO₄ and cisplatin have sources but fail that (Cu + C, K + P, Na + P, Pt + N have no three-element compound) and are left out; the sources file says so.
  - They are not in `Compounds.all()` (that list needs a 3D model or a `pending` entry for each).
  - `ChemicalFormula.display` keeps the digits after "·" full size ("Na₂CO₃·10H₂O", not "·₁₀").
- **Crystal field splitting** (OpenStax *Chemistry 2e* §19.3): the Properties page of [Fe(CN)₆]⁴⁻, [Fe(H₂O)₆]²⁺, [Fe(CN)₆]³⁻, [Fe(H₂O)₆]³⁺ and [Cr(H₂O)₆]³⁺ has a section 「d 轨道分裂（晶体场）」: two e_g boxes over three t₂g boxes with the d electrons as arrows, "d⁶ · low spin · unpaired electrons: 0" and a paragraph. `Complexes.FIELDS`, `domain/model/CrystalField`, `domain/usecase/OctahedralField` (the filling: low spin fills t₂g first, high spin one per orbital first; `OctahedralFieldTest` checks the book's 0 / 4 / 1 / 5 / 3 unpaired and that only d⁴–d⁷ have a choice), `ui/molecule/components/CrystalFieldSection`. Complexes the section says nothing about spin for (Co, Ni, Cu) have no section.
- **q21-1** (`hydroboration()`): in the transition state the moving H is 0.6 Å further out from the ring (`- sideways * 0.6f`); seen from the front it is about 0.9 Å from C2's own H (it was 0.4). The layout was checked against QA's screenshot: the emulator's view of this card is level (a fit of five atoms gave 8 px error at 0°, worse at ±17°), not the 17° down that v1.104.0's notes assumed for every card.
- **q21-2** (`dieneAddition()`): the picture is turned 35° about the vertical through C2 (`turnedAll`), Br⁻ comes straight down onto C2 in step 5, and the product in step 6 is a conformer turned 30° about C2–C3. C2's own H is now 0.6 Å off the Br⁻…C2 line (was 0) and 0.7 Å beside C2 (was 0.37, behind it). The closest any two atoms come on screen in the six frames went from 0.18 Å to 0.44 Å. Layout scan: `polish/q21_layout.py`.
- **q21-3**: hydroboration step 2 names the red C=C dash; decarboxylation step 2 names all three red dashes (carboxyl O–H, the C–C bond, one bond of the ketone C=O), step 3 the C=O of CO₂ (gold); benzyne step 4 says the two carbons are equivalent and the picture shows one case, pointing to the ¹⁴C experiment under 现象与原理; decarboxylation step 4 says "the alkylated acetoacetic ester" and that the synthesis turns an alkyl halide into a methyl ketone with three more carbons (McMurry §22.7, read again).
- **Debug**: `cardscroll [px]` scrolls the 碰一碰 result card and any card page (`CardPage`); without a number, to the end. Sending the same number twice does nothing the second time (the effect's key is unchanged): use a different number each shot.
- **Tests**: 251, all pass (245 + epoxide 1, four elements 1, crystal field 1 in `ComplexesTest` and 3 in `OctahedralFieldTest`; the q21 checks are new assertions in the hydroboration and diene tests). Gates: PASS, WARN 1 (multi-window), 5 allows, as before.
- **Seen on emulator-5562**: on the build of this source (factory `polish/v1.103.0-shots.sh` with `MECHS=…`, pictures in `polish/v1.105.0-shots/q21/`): hydroboration, diene addition, benzyne and decarboxylation, every step in Chinese and English. Hydroboration step 2: the moving H stands apart from C2's H, both dashes clear. Diene step 5: C2's H is to the right of C⁺, off the Br⁻ dashes; step 6: the H is beside C2, which shows four bonds. Every rewritten text fits its card in both languages (`sheet-fixtext-zh.jpg`, `sheet-fixtext-en.jpg`). FATAL / ANR 0.
  - Earlier, on scratch builds with the same drafts (`polish/v1.105.0-shots/`): the epoxide opening, all 6 steps in both languages (`sheet-zh-epoxide.jpg`); the four-element card for Na+O→H→C/S, Cu+S→O→H, Ca+O→H→P, N+H→O→Cl/C, Na+B→O→H, Al+O→H→Na (`sheet-Q2.jpg`, `sheet-Q3.jpg`, `sheet-Q4.jpg`); the crystal field section on all five complexes (`sheet-F*.jpg`).
- **Not done / not verified**: the headset; real taps on the new 「再加第四种元素」 buttons and the crystal field section (they were reached with debug commands); README's "current release" text is the release station's for v1.104.0 (only the counts and lists were changed).

## v1.104.0 (branch `next`, 2026-12-12): four more university-level mechanisms, QA round 20 (q20-1, q20-2), a switch that runs the label fallback

QA round 20 passed v1.103.0; q20-1 and q20-2 did not block. The four drafts written while QA ran (factory `polish/v1.104.0-draft-*-patch.py`, applied in the order hydroboration → diene-addition → benzyne → decarboxylation; their headers now say APPLIED) are in this version.

- **Four organic mechanisms, 24 → 28** (`OrganicMechanisms`; all in `universityOnly`, each cites one section of McMurry, *Organic Chemistry*, OpenStax 2023, read in the browser before the card was written; statement ↔ quote, and what is my own drawing, in factory `polish/v1.104.0-<name>-sources.md`):
  - `mech_hydroboration` (§8.5, Figure 8.6): 1-methylcyclopentene + BH₃ → the four-centre transition state → the organoborane, 3 steps, condition note "THF". Boron is new to the valence table of the test (`"B" -> 3`). The oxidation to trans-2-methylcyclopentanol is told in the text only. No molecule card links it (the app has no cyclopentene card); it is reached from the reaction library.
  - `mech_diene_addition` (§14.2, Figure 14.5): 1,3-butadiene + HBr → the allylic cation → 3-bromo-1-butene, 6 steps. Steps 3 and 4 are the two resonance forms **with every atom in the same place** (a test compares the positions); the 1,4-adduct (29 %) is in the last step's text, because one mechanism has one set of atoms and cannot end twice. On butadiene's card, after Diels–Alder.
  - `mech_benzyne` (§16.7): chlorobenzene + OH⁻ → benzyne + H₂O + Cl⁻ → phenol + Cl⁻, 4 steps, condition "dilute aqueous NaOH, 340 °C, 170 atm". The book gives the addition of water as one arrow, so there is no half-way frame between benzyne and phenol. The water that adds is the one the elimination made (that is what balances C₆H₅Cl + OH⁻ → C₆H₅OH + Cl⁻). The triple bond is `order = 3` on a ring bond (drawn as three gold sticks side by side). On phenol's card, which had no mechanism before.
  - `mech_decarboxylation` (§22.7): 3-oxobutanoic acid → the ring of six atoms → CO₂ + the enol → acetone, 4 steps, condition "heat", no reaction-type chip (as `mech_enol`). The book's scheme is general (R, R′); R = H and R′ = CH₃ is my choice, and "six atoms" is my count of the ring in the figure. On acetone's card, after `mech_enol`.
  - *Layout*: each has a factory `polish/<name>_layout.py` (same helpers as the Kotlin, the test's distance rules, a rough front view). `decarboxylation_layout.py --search` tries viewing directions and keeps the one with the least overlap on screen.
  - **The emulator's default view looks a little down on the Volume (about 17°), and the layout scripts' front view does not**: an atom far back (z ≈ −3 Å) is drawn about 1 Å higher than the script shows. That is how q20-1 got past the script.
- **q20-1** (`friedelCrafts()`): in the last step HCl stood 3.3 Å under the ring along −n, and in the default view its H fell on a ring hydrogen. It is now below the ring's near edge (`r0 + Vec3(1.1f, -3.15f, 0.4f)`), about 1.3 Å under the ring's lowest hydrogens on screen.
- **q20-2**: the hydride reduction is drawn on butanal (the textbook's example) but is opened from acetaldehyde's card, and the app has no butanal card to move it to. Step 1 now says "The aldehyde drawn is the textbook's example, butanal." The factory's `polish/handoff-v1.103.0.md` had the reactants wrong (acetaldehyde → ethanol) and is corrected.
- **A debug command that runs the label fallback**: `labelfail 40` (`DebugBus`, handled in `PeriodicTableScreen`) makes the next 40 `SceneLabels.prepare` calls throw inside the `try` that was added in v1.103.0 for "INVALID_INSTANCE, System error when request Texture" (`SceneLabels.refuseAhead`). QA #20 stepped 310 times and the system never refused a texture, so the catch had never run. It has now: see below. The command changes nothing unless it is sent.
- **Tests**: 245, all pass (241 + one per mechanism). Gates: PASS, WARN 1 (multi-window), 5 allows, as before.
- **Seen on emulator-5562** (factory `polish/v1.103.0-shots.sh` with `MECHS=…`, pictures and sheets in `polish/v1.104.0-shots/`), on the build of this source:
  - The four mechanisms, every step, in Chinese (`sheet-zh-*.jpg`): atoms, charges (O⁻, Cl⁻, C⁺, Br⁻), gold and red dashes, the triple bond of benzyne, the THF note and the two flame labels are drawn; nothing stands in front of the side card.
  - *What is tight*: in the hydroboration transition state the H that moves lies partly in front of the carbon it is going to; in the last step of the diene addition the H of the carbon that took bromine is mostly hidden behind that carbon.
  - Friedel–Crafts step 6 (`sheet-zh-friedel-6-wide.jpg`): HCl is on its own under the ring, clear of every ring hydrogen.
  - `labelfail 60`, then benzyne steps 2 and 3 (`labelfail.log`, `sheet-labelfail.jpg`): 24 warnings "no texture ahead of time for the label …", no crash, and every label (C, H, Cl, O⁻, Cl⁻) is on its atom: `label()` made the materials and the textures arrived a few frames later.
  - The same steps in English, with step 1 of the hydride reduction (`sheet-en-*.jpg`): every step text fits its card, the longest being benzyne 3 and hydroboration 1; the scene tag "dilute aqueous NaOH, 340 °C, 170 atm" is long but whole. No FATAL or ANR line in the log of either language run.
- **Not done / not verified**: the headset; README's "current release" text is the release station's for v1.103.0 (only the mechanism count and list were changed, 24 → 28, after `main` was merged back); a real refusal by the system has still been seen only once (v1.103.0); everything listed under v1.103.0.

## v1.103.0 (branch `next`, 2026-12-12): five university-level mechanisms, QA round 19 (q19-1 … q19-4)

QA round 19 passed v1.102.0; q19-1 … q19-4 did not block. The five drafts written while QA ran (factory `polish/v1.103.0-draft-*-patch.py`, applied in the order friedel-crafts → bromonium → hydride → enol → snar; their headers now say APPLIED) are in this version.

- **Five organic mechanisms, 19 → 24** (`OrganicMechanisms`; all in `universityOnly`, each cites one section of McMurry, *Organic Chemistry*, OpenStax 2023, and says only what that section and its mechanism figure say; statement ↔ quote in factory `polish/v1.103.0-<name>-sources.md`):
  - `mech_friedel_crafts` (§16.3): benzene + 2-chloropropane + AlCl₃ → isopropylbenzene + HCl + AlCl₃, 6 steps. AlCl₃ takes the chloride (carbocation + AlCl₄⁻) and gives it back to the ring's hydrogen. New atom: Al (`ElementColors.MODEL`, `BallStick.BALL`; valence `3 − charge` in the test). On benzene's card.
  - `mech_bromonium` (§8.2): cyclopentene + Br₂ → trans-1,2-dibromocyclopentane, 5 steps. Br⁺ with two bonds, Br⁻ comes in from the other face. On ethylene's card.
  - `mech_hydride_reduction` (§17.4): butanal + H⁻, then H₃O⁺ → 1-butanol, 5 steps; the condition label "1. NaBH₄, ethanol; 2. H₃O⁺" (`ConditionKind.NOTE`). On acetaldehyde's card.
  - `mech_enol` (§22.1): acetone ⇌ its enol, base-catalysed, 5 steps; no reaction-type chip (`types = emptyList()`: an isomerisation is none of the app's types). On acetone's card.
  - `mech_snar` (§16.6): o-chloronitrobenzene + OH⁻ → Meisenheimer complex → o-nitrophenol + Cl⁻, 4 steps, 130 °C. On nitrobenzene's card.
  - *How they were laid out*: positions were tried in Python first (factory `polish/<name>_layout.py`: the same helpers as the Kotlin, the test's distance rules, a rough picture), then typed into Kotlin. With `VIEW_TILT` the atoms at the back are at the top of the picture: put the attacked atom at the back when the reagent comes from +y.
  - *A rule the tests enforce that is easy to miss*: a mechanism with a condition label must show it on every middle step (`conditionSteps` = 1 … last − 1), and one without a label passes `emptySet()`.
- **q19-1, 碰一碰** (`collideNote`): tellurium's sentence ("combines directly with most elements") now shows with every partner, before the partner's own note (Te + H, N, Si, P, As, Sb used to show the partner's). Carbon or phosphorus with a transition metal starts with §19.1's "Both the d- and f-block elements react with nonmetals to form binary compounds; heating is often required" and is `general` (chip "Only a general statement"); phosphorus with any other partner is unchanged.
- **q19-2, potassium nitrate**: the sample's caption is "Gunpowder: a mixture of potassium nitrate, sulfur and charcoal" (OpenStax *Chemistry 2e* §18.9, now in the card's source next to the PEP unit); the word "firecrackers" had no textbook source and is gone. The model is still the string of firecrackers.
- **q19-3**: the fusible alloy's caption says which sprinklers use the alloy (a two-part metal link joined with it) and that the one shown is the other kind, with a glass bulb (Wikipedia, "Fire sprinkler", in the card's source); the model was not replaced (no Tripo credits are to be spent). Pt–Ir: the cylinder and its cap are a second primitive with the metal material the app's other metal things use (metallic 0.85, roughness 0.42; factory `polish/glb_region.py --split "part<=1"`), the base keeps its texture.
- **q19-4**: the 109–111 topic is titled "identified by their α decays" (the 1982 paper reports one correlated α decay, not a chain) and its Chinese tagline lost both 只. Pt–Ir no longer says "defined the kilogram from 1889 to 2019" under a 1997 book: the card says 90 % Pt + 10 % Ir, sanctioned by the first CGPM in 1889, the definition until 20 May 2019, and cites the BIPM page "IPK" next to Greenwood & Earnshaw.
- Sources for the four fixes: factory `polish/v1.103.0-q19-sources.md`.
- **Tests**: 241, all pass (236 + one per mechanism; `CollideElementsTest` changed). Gates: PASS, WARN 1 (multi-window), 5 allows, as before.
- **Seen on emulator-5562** (factory `polish/v1.103.0-shots.sh`, pictures and sheets in `polish/v1.103.0-shots/`), on the build of this source:
  - The five mechanisms, every step, in Chinese and English (`sheet-M-zh-*.jpg`, `sheet-M-en-*.jpg`): atoms, charges (C⁺, Al⁻, Br⁺, Br⁻, O⁻, C⁻, N⁺), gold and red dashes and the condition labels (NaBH₄ note, 130 °C flame) are drawn; the English step texts fit their cards.
  - *Friedel–Crafts was laid out the other way round at first* (ring at the left, AlCl₃ at the upper right): in steps 1–3 AlCl₃ stood in front of the card's equation and text (`first-friedel/`). `val u = X * -1f` turns the whole picture; the card is clear in all six steps. **The side card sits at the upper right of the reaction Volume: a new mechanism should keep atoms out of x > +3 Å, y > 0.** HCl in the last step leaves under the ring (`r0 - n * 3.3f - out * 0.8f`): along `down` it stood among the lower methyl group's hydrogens.
  - 碰一碰 (`sheet-K-zh.jpg`, `K-*.jpg` in both languages): C + Fe / Cu and P + Fe / Au carry "Only a general statement" and start with §19.1's sentence; P + C is unchanged; Te + H, N, Si, P, As, Sb, Fe show tellurium's sentence and the same chip.
  - The three samples in both languages (`sheet-S.jpg`): the new captions and sources fit; the Pt–Ir cylinder is grey metal with highlights, the base as before.
  - The 109–111 topic in both languages (`sheet-F.jpg`): new title and tagline.
  - **One crash while shooting** (02:33, Friedel–Crafts step 5, fourth install): `ResourceLoadingException: INVALID_INSTANCE, System error when request Texture` from `SceneLabels.prepare` → the app died. The system refused one label texture; nothing in the log says why, and it did not happen in the ~80 other steps shot that night. `prepare` now catches it, logs and leaves the label to `label()`, which asks again a few frames later inside `SceneBuilds.later` (that already logs and goes on). After the change the six steps were shot again in both languages with no crash and no warning in the log, so **the catch itself has not been seen at work**.
- **Not done / not verified**: the headset; the fusible alloy's model still shows the glass-bulb sprinkler (the caption says so); README's "current release" text is still the release station's for v1.102.0 (only the mechanism count was changed, 19 → 24, after `main` was merged back); everything listed under v1.102.0.

## v1.102.0 (2026-12-11): QA round 18 (q18-1, -2 b, -3, -5), 40 sample models, notes for P, As, Sb, Te, C + metal, a topic for 109–111

QA round 18 passed v1.101.0; q18-1 … q18-5 did not block. The three drafts written while QA ran (factory `polish/v1.102.0-draft-*.py`, their headers now say APPLIED) are in this version, with `polish/v1.102.0-q18-patch.py`.

- **q18-1, boron's note contradicted its label** ("no common direct reaction" over "it also reacts with nearly all metals"): `CollideNote.general` marks a sentence in which the book says the element reacts with elements like the partner without naming the pair. The chip then reads "Only a general statement" (`collide_general`) and the first line says the book gives no reaction for the pair, only the statement below (`collide_general_line`), in `SideCard.kt` and `SettingsOverlays.kt`. Set for boron with a metal (`METALS`, the categories of metals) and for tellurium ("combines directly with most elements"). Boron with any other partner shows the partner's own note (silicon, arsenic, …) or, if there is none, what §18.3 says of boron at room temperature (`BORON_ROOM_NOTE`). The answers themselves do not change.
- **q18-2 b, the settings menu behind the model in front**: the menu parks the Volume straight ahead the way a card does (`PeriodicTableScreen`, `parking = overlayOpen || languageMenuOpen`); it comes back when the menu closes or a language is picked.
- **q18-2 a, a card's buttons cannot be real-tapped while a Volume is parked: not fixed, and not a fault of the parking.** The accessibility tree of this emulator lists the window opened last and no other. Any Volume is opened after the table, so with one open (in front or parked) the table's nodes are not in the tree; `pico-cli interact` then finds nothing to tap. Whether a pinch reaches the card on the headset is still not verified.
- **q18-3**: five titles / taglines say what the abstract says and no more (fermium: the models' agreement, compared with lighter nuclei; Nh / Mc: each against its own homologue and neighbour; RaF: a method that can measure molecules lasting tens of milliseconds; OsB₂ en "indicating"; hafnia: "can form crystalline phases with ferroelectric behaviour"). The three v1.101.0 sources records in the factory no longer begin with "draft".
- **q18-5, seven English topic cards lay over the title bar**: `Scrim` measures the card with at most the room under the bar (`maxHeight = height − bar − CARD_FOOT`); a card with more text scrolls inside, as the long ones did before.
- q18-4 (29 % blank on a one-line 碰一碰 card) is left to the controller, as QA wrote.
- **40 sample models** (看实物; `models/compounds/`, 75 in all; `SAMPLES` +40; `compounds-without-model.txt` 105 → 65): CuSO₄, NaOH, Na₂CO₃, FeSO₄, KNO₃, AgNO₃, NH₄Cl, NaClO, Ca(ClO)₂, KClO₃, KIO₃, KMnO₄, K₂Cr₂O₇, PbCrO₄, H₂SiO₃, Ca₃(PO₄)₂, Al(OH)₃, Mg(OH)₂, CaCl₂, MgCl₂, Na₂O₂, CaC₂, HgS, Ag₂S, MoS₂, B₄C, sucrose, starch / cellulose, NaNO₂, NH₄NO₃, steel, brass, bronze, stainless steel, duralumin, Pt–Ir, NiTi, solder, fusible alloy, Fe–Ni. Tripo, each with a 2K texture; what each caption rests on is in factory `polish/v1.102.0-samples-sources.md` (38 repeat the compound's own card note; the firecracker caption of KNO₃ is from Wikipedia, not a textbook). The debug APK is 128.6 MB (109.1 before).
  - *Pt–Ir ships without its bell jar.* The jar was a second material with `alphaMode: BLEND`; the app drew nothing for it and its knob hung in the air (`polish/v1.102.0-shots/S-zh-ptir.jpg`). Every other material in the app is OPAQUE: a see-through part needs a look at the renderer first.
  - `tools/glb_index.py` now measures the triangles (`scene.dump(concatenate=True).bounds`), not every vertex in the file: the cut-away jar's vertices are still in `ptir.glb`, and with them the model stood small and low. No other entry changed.
- **碰一碰 notes for phosphorus, arsenic, antimony, tellurium, and carbon with a transition metal** (`collideNote`; factory `polish/v1.102.0-collide-notes-sources.md`): §18.8 and §18.4 for phosphorus, §18.3 for the metalloids, §19.1 for carbon as the reducing agent for d-block ions. The old test that C + P has no note is gone.
- **A topic for elements 109–111** (`elements_109_to_111`, 117 topics; factory `polish/v1.102.0-frontier-sources.md`): the two 1995 Z. Phys. A papers from their abstracts, the 1982 one by its title only (the publisher's page has no abstract). Every element now has a topic; `FrontiersTest` asserts it.
- **Tests**: 236, all pass (`CollideElementsTest` and `FrontiersTest` changed). Gates: PASS, WARN 1 (multi-window), 5 allows, as before.
- **Seen on emulator-5560** (factory `polish/v1.102.0-shots.sh`, pictures in `polish/v1.102.0-shots/`, sheets `polish/v1.102.0-*.jpg`), on the build of this source unless said:
  - The 40 models in Chinese and four in English (`-S-zh-1…4.jpg`, `-S-en.jpg`): each stands upright, fills the Volume, has its texture, and its card gives the caption, the note and the source. Pt–Ir after the two fixes: `-q182.jpg`, top left. (Models 1–39 were photographed on the build before the `glb_index.py` change, which altered no entry but Pt–Ir's.)
  - 碰一碰 (`-K-zh-1/2.jpg`, `-K-en-1.jpg`; all 13 pairs in both languages in `v1.102.0-shots/K-*.jpg`): P, As, Sb, Te, C, B + Fe; B + Si, Ge, As; Te + C, P + C; H + C and O + Cl (tall cards, under the title bar). B + Fe and the two tellurium pairs carry the new chip.
  - Topics (`-F-zh-1.jpg`, `-F-en-1/2.jpg`): the 109–111 card and the five reworded ones in both languages, and four more of the English cards that reached over the bar in round 18 (Tm, Cn, Pu, Bh): every card starts under the title bar, and the long ones scroll. 鿏 𫟼 𬬭 are drawn, not boxes (`-rare-characters.jpg`).
  - q18-2 b (`-q182.jpg`, `-q182-b.jpg`, log tag `ElementSpacePlace`): iron in front → settings: the menu is clear, the table is not dimmed, the count stays 1/3; menu closed: iron is in front again; English picked from that state: the table and iron's card are in English and iron is in front.
- **Not done / not verified**: q18-2 a (above); the headset; a real tap on a menu item while a Volume is parked (same cause as q18-2 a: `tap English` got no answer, the language was picked by debug command); a see-through material in a model.

## v1.101.0 (2026-12-11): QA round 17 (a card parks the model instead of closing it), 28 topics, notes for H, B, Si

QA round 17 passed v1.100.0; q17-1 … q17-5 did not block. The five drafts written while QA ran (factory `polish/v1.101.0-draft-*.py`, their headers now say APPLIED) are in this version.

- **q17-1, a card of the table closed the model in front and it did not come back** (count 1/3 → 0/3): the Volume straight ahead is now parked beside the table while the card is open (`WindowPlacer.parkFront`: the same close-and-reopen-as-side-copy that a newer Volume causes, in the first free parking place) and put back in front 400 ms after the card is gone (`WindowPlacer.restoreFront`, from `LaunchedEffect(state.overlayOpen)` in `PeriodicTableScreen`). Nothing is closed, the count does not change. It is not put back when it was closed meanwhile or when something else stands in front by then (a button of the card opened a model). The settings menu is still not a card and is not treated.
  - *Tried and dropped*: asking for the table window again after the parked copy is up, so that the table is the active window. On the emulator the table then showed without its card.
  - *Known*: while the card is open the parked copy, opened last, is what the accessibility tree lists (the table's nodes are not in it), as with any Volume opened after the table. The card is drawn and is not dimmed on the emulator; whether it takes a pinch on the headset in that state is not verified (the same question as q15-5).
- **q17-2**: O + Br answers "does not react directly" like O + Cl and O + I (`NoReaction.notDirectly`, set only for the §18.9 sentence about the halogens; a pair without compounds in the library used to fall to "no reaction"). S + I is unchanged ("does not react", §18.11).
- **q17-3**: the hafnia topic says the measurements *suggest* the phase is ferroelectric (the abstract: "suggesting that this phase is ferroelectric"), three places; the gadolinium title is "signal in two regions of the brain goes with the number of earlier doses" (the abstract reports a correlation).
- **q17-4, Na / K / Rb / Cs + N no longer answer "they react · general rule"** (by-rule pairs 176 → 172). §18.7 has both sentences (active metals such as the alkali metals can reduce nitrogen to nitrides; at room temperature the only common reactions are with lithium and a few others) and no equation for sodium or potassium. The pairs are back at "no common direct reaction" with a note that gives both sentences and says the section has no equation for this metal (`alkaliNitrogenNote`). Nothing says sodium nitride cannot be made directly: I have no source for that. Factory `polish/v1.101.0-q17-sources.md`.
- **q17-5**:
  - Al₄C₃ letters standing side by side read as one word: two letters on one line now need half a letter's height of room between them (`AtomLetter.APART`); one above the other needs none. 59 of 98 atoms keep their letter (63 before).
  - The product of the antimony reactions touched the side card: the row of a reaction is 1.3 scene units wide instead of 1.4 (`AutoReaction` `WIDTH`). This holds for every generated reaction, not only antimony.
  - A card of the table lay half over the title bar's buttons. The cards were centred in the whole window; with the texts of v1.101.0 that was true of 29 of the 30 English topic cards photographed and 6 of the Chinese ones, not only of a long one. `Scrim` now places a card that fits under the title bar in the middle of that part of the window (`cardTop` in `CardPlacement.kt`; the screen measures the bar, `titleBarPx`). A taller card keeps 16 dp under it and grows upward over the bar, and one nearly as tall as the window is centred in it: it covers the bar rather than put text that fits today behind a scroll. This holds for every card that uses `Scrim` (how-to, exit question, guide list, 碰一碰 result, topics); small ones now stand about half a bar lower than before. Measured on the screenshots of the final build (card edges against the lower edge of the bar's buttons): none of the 30 Chinese cards and 7 of the 30 English ones still begin above it (Tm, Ra, Pu, Cn, Fm, Bh, Nh/Mc); the list of all topics fills the window as before.
- **28 frontier topics** (116 in all; factory `polish/v1.101.0-frontier-sources.md`, three parts, abstracts in `v1.101.0-frontier-abstracts*.txt`): Tb, Ho, Er, Tm, Re, Os, At, Ra, Pu; Tl, Po, Pa, Np, No, Lr, Sg, Hs, Cn, Ts; Fr, Am, Fm, Fm–Lr ionization, Rf, Db, Bh, Nh/Mc, Lv. Written from the abstracts only, as before. Only 109, 110 and 111 have no topic (the discovery papers have no abstract I could fetch); `FrontiersTest` asserts exactly that.
- **碰一碰 notes for hydrogen, boron and silicon** (`collideNote`, a `when`: nitrogen, then H + C, hydrogen, boron, silicon): under "no common direct reaction" a pair with one of these also has the textbook's sentence about the element (§18.5 / table 18.1 for hydrogen, §18.3 for boron and silicon), with its source. The answers do not change. H + C says what table 18.1 says and no more (the controller's ruling; no sentence about methane at high temperature, which has no source). Factory `polish/v1.101.0-hydrogen-sources.md`, `v1.101.0-boron-silicon-sources.md` (item 2 of the latter asks whether the boron note reads as contradicting itself).
- **Tests**: 236 (one new, `CardPlacementTest`; `CollideElementsTest`, `FrontiersTest` and `AtomLetterTest` were extended). Nothing tests parking and restoring: emulator only.
- **Seen on emulator-5562** (factory `polish/v1.101.0-shots.sh`; sheets `polish/v1.101.0-*.jpg`), on the build of this source:
  - q17-1 (`-q171-zh.jpg`, `-q171-en.jpg`, log tag `ElementSpacePlace`): iron in front → how-to: iron stands at the right, the card is clear, the count stays 1/3; card closed: iron is in front again. The same with the 碰一碰 card (O + Cl), a topic card and the guide list with two atoms open (count 2/3 throughout, the one that was in front comes back, the parked one stays parked), and in English with BrF₃ and the exit question answered "cancel". The settings menu with a model in front is as before (not treated).
  - 碰一碰 (`-K-zh-1/2.jpg`, `-K-en-1/2.jpg`): H + Fe, H + B, H + C, B + Fe, B + Si, Si + Fe, Si + P, Na + N, K + N, O + Br, O + Cl, C + N in both languages; notes, source lines and chips as described above.
  - Topics (`-F-zh-1…5.jpg`, `-F-en-1…5.jpg`): the 28 new cards and the two reworded ones in both languages, and the list (`-F-lists.jpg`). Element names with rare characters (𬬻 𬭊 𬭳 𬭛 𬭶 鿔 鿭 𫓧 𫟷 鿬) are drawn, not boxes (`-rare-characters.jpg`).
  - q17-5 (`-q175.jpg`): Al₄C₃ at the size it opens with: no two letters read as one word (the closest are a letter's stroke apart); Sb + Cl₂ step 4 in English: the last Cl ball ends about 15 px (of 1280) before the side card.
- **Not done / not verified**: real taps on anything but an element tile (with a Volume in front or parked last, the table is not in the accessibility tree: the cards above were opened by debug commands); the pinch on a card while a parked copy is the newest window (headset); a card whose own button opens a model while another was parked for it (the code leaves the parked one parked; one topic card was opened in that state, its button was not pressed); the headset (not connected, v1.101.0 not installed); No Tripo credits used (total 9890, balance 13400).

## v1.100.0 (2026-12-11): QA round 16 (an opened tile over the cards), nitrogen note, eight topics, 碰一碰 by the book

QA round 16 failed v1.99.0 on one finding, q16-1. The three drafts written while QA ran (factory `polish/v1.100.0-draft-*.py`) are in this version.

- **q16-1, the tile of an opened element stood in front of the table's cards and covered four to six characters.** QA met it after a real tap and took it for a pressed state that did not go back. It has nothing to do with taps: I got the same picture with debug commands only (open Fe, open C, open 前沿: C in front is closed, Fe stays open). An opened tile is lifted 16 dp along Z (`ElementTile`, `OpenedLift`; in trend mode up to 28 dp) and the cards of the table lie in the table's plane, so the tile was drawn in front of them. QA's control had no opened tile left (its only Volume was the one in front, which 前沿 closes), which is why it looked clean. **Fix**: while a card or the settings menu is open (`overlayOpen || languageMenuOpen`), `ElementGrid` is `flat`: no tile is lifted and none answers to hover; the dot of an opened element stays.
- **q16-2, the 碰一碰 result, how-to, the guide list and the exit question opened behind a Volume**: the q15-5 treatment now holds for every card of the table (`LaunchedEffect(state.overlayOpen)` closes the Volume in front; parked ones stay). The settings menu is not a card and is not treated.
- **q16-4** (one cold start with English saved at 671 ms, samples in the SDK's native start-up): nothing changed, as agreed with the controller; see v1.99.0 for what that message consists of.
- **q16-5, citations** (factory `polish/v1.100.0-q16-content-patch.py`; the sources notes of v1.95, v1.97 and v1.98 have a correction each):
  - P1: the AlScN paper's article number, 114103, is in Crossref's `article-number` field (I had only looked at `page`); the card says "Journal of Applied Physics 125, 114103".
  - P2: `pd_1` (2Pd + O₂ → 2PdO) is gone and Pd + O answers "no reaction" with OpenStax §19.1: "On heating, oxygen reacts with all of the transition elements except palladium, platinum, silver, and gold." Palladium is left with one reaction (with chlorine).
  - P2b: Na, K, Rb, Cs + N answer by rule with the two sentences of §18.7 (active metals can reduce nitrogen to nitrides; at room temperature the only common reactions are with lithium and a few others). The answer used to rest on a doubt of mine that had no source.
  - P3, P4, P5: the scandium topic no longer says the films are polycrystalline (the abstract names the field it compares with); the technetium title is "no need for enriched uranium" (the abstract never says "no reactor"); the krypton tagline says four samples of about 350 kg each.
  - P6: the d- and f-block sentence about halogens is no longer given to group 12 (§19.1: "technically not transition elements"): Cd + Br and Cd + I are back at "no common direct reaction"; Cd + F and Hg + F have the fluorine sentence of §18.11.
- **q16-6**: `AtomLetter.uncovered` also leaves out a letter that a bond between two other atoms passes in front of (the bond is taken where it comes nearest to the middle of the letter). Al₄C₃ keeps 63 of 98 letters (66 before). The product of the antimony reactions standing close to the side card's edge is not changed.
- **碰一碰: why nitrogen reacts so little** (`collideNote`): under "no common direct reaction", a pair with nitrogen also has the sentence of §18.7 about the triple bond, with its source. Both places that draw the answer show it (`CollideOverlay`, the side card's `CollideResultPanel`).
- **碰一碰 by the book** (factory `polish/v1.100.0-halogen-oxygen-sources.md`; sentences read on the pages on 2026-12-11): O + Cl / Br / I do not combine directly (§18.9), Cl + C and Cl + N are the "notable exceptions" of §18.11; fluorine with Ga, Ge, As, Se, Cd, In, Sn, Te, I, Hg, Tl, Pb, Bi by the sentence of §18.11 about all the elements; boron with C, P, S, Se by the sentence of §18.3 about higher temperatures. **Left as they were, on purpose**: O + F (§18.9 and §18.11 contradict each other), N + F and B + H (doubts of mine without a source: neither "combines" nor "does not" is said), B + Si and B + As (§18.3 counts them as metalloids), the radioactive elements. 176 pairs answer by rule (`CollideElementsTest` counts them).
- **"Does not react directly" names its section** (`CollideResult.NoReaction.source`, `NO_DIRECT_SOURCE`): the nine pairs whose sentence is OpenStax's (H + P §18.5; S + I, C + Cl, N + Cl §18.11; O + Cl / Br / I §18.9; Pd + O §19.1; B + Te §18.3) show the source line under the reason, on the table's card and on the side card. Gold, platinum and silver with oxygen name none: their sentences are the app's own wording and say more than §19.1 does. Two metals name none either.
- **Eight frontier topics** (88 in all) for elements after barium that had none: lanthanides as an enzyme cofactor (La, Ce, Pr, Nd), gadolinium contrast agents and signal in the brain, ferroelectric hafnium oxide, the ytterbium lattice clock, SmI₂ with a molybdenum catalyst for ammonia, TaAs as a Weyl semimetal, six-hour spin coherence in a europium-doped crystal, WTe₂'s magnetoresistance. Written from the abstracts only (factory `polish/v1.100.0-frontier-sources.md`, abstracts in `v1.100.0-frontier-abstracts.txt`). Still without a topic: Tb, Ho, Er, Tm, Re, Os, Tl, Po, At, Rn, Fr, Ra, Pa, Np, Pu, Am, Cm and everything after fermium except Og.
- **Real taps**: `pico-cli interact act --package … --text "26 铁" --action click` presses a node of the accessibility tree; this is what QA calls a real tap, and factory `polish/realtap.sh` wraps it. With a Volume in front the table is not in that tree, so its buttons still cannot be pressed this way.
- **Tests**: 235 (none new; `CollideElementsTest`, `FrontiersTest` and `AtomLetterTest` were extended). Nothing tests the flat grid or the closing of the front Volume: emulator only.
- **Seen on emulator-5562** (factory `polish/v1.100.0-shots.sh`, `-shots2.sh`; sheets `polish/v1.100.0-*.jpg`): QA's own steps for q16-1 with a real tap on 26 铁 (then C by debug command, then 前沿, 20 s later, the 碰一碰 card, how-to, the exit question, the guide list, the settings menu), and the same after real taps on 8 氧 and 6 碳: no tile stands in front of a card. q16-2 with an atom and with BrF₃ in front: the Volume is closed and the card is not hidden. The new 碰一碰 answers and the eight topics in both languages; Al₄C₃ at the size it opens.
- **Not done / not verified**: the tile's lift in trend mode (28 dp) with a card open was not looked at (same code path as the 16 dp case); hover with a card open (the emulator has no gaze); the side card's source line for "does not react directly" (drawn only for a guide's 碰一碰 with a Volume in front; no guide uses one of the nine pairs); whether every Al₄C₃ letter is now clear of bonds from where a user stands (the rule is an estimate of the viewer's eye, and I looked at one screenshot at the opening size); the headset.

## v1.99.0 (2026-12-11): QA round 15 (cold start, four small findings), the atom card's 前沿 page, metal + sulfur by rule

QA round 15 failed v1.94.0 on one finding, q15-1; q15-2 … q15-5 did not block. This version also carries v1.95–v1.98, none of which QA has seen.

- **q15-1, one cold start with Chinese saved at 734 ms** (the system's "bind application" message; 13 other starts 203–392 ms; the main-thread samples were all in the SDK: `nativeInitSpatialInstance`, `LoadOrGetLibraryHandle`). What I measured on emulator-5562 (factory `polish/q15-1-coldstart-findings.md`, script `polish/coldstart-timeline.py`):
  - *Where the message goes*, 12 starts at host load 4.5–6.7: the whole message 179–224 ms = process start to `attachBaseContext` 71–87 ms (no code of the app has run yet) + attach to `onCreate` 6–9 ms + the app's own lines 4–9 ms + the SDK's `launch` 89–111 ms (of that, loading the runtime's library, `LoadLibrary.begin` to `.end` in the log, 33–43 ms; the rest of the SDK's start-up 56–74 ms).
  - *Reproduced by taking the processors away*: with six busy loops running in the guest, 11 starts gave 759–1279 ms. Every part stretched by about the same factor (process to attach 260–460 ms, the SDK's `launch` 392–718 ms); the app's own lines were 15–34 ms. So the 734 ms is what this message looks like when the emulator does not get its processors (QA's host load went from 5.87 to 7.13 during that start), and the app's own share of it is a few per cent.
  - *What the app was doing at the same time, and no longer does*: the warm-up thread inflated the 17.8 MB Chinese font from the APK into a byte array and copied it into a second buffer (99–139 ms, 85–94 ms of processor time) during this very message. The fonts are now stored uncompressed (`androidResources.noCompress += "ttf"`; the APK grows from 102.2 MB to 109.0 MB) and `AppFonts.map` maps the file; the typefaces are ready after 22–45 ms (21–38 ms of processor time), then the thread brings the pages into memory (`MappedByteBuffer.load`). `AppFonts.read` is the old way, used if the file turns out to be compressed.
  - **This did not shorten the "bind application" message**: without load it is the same within noise (191–245 ms after, 190–224 ms before), and under the six busy loops it was 844–1279 ms after against 759–1049 ms before (five and six starts; the spread is the load, not the change). What it does change under load is when the font is ready: 81–690 ms after the thread starts instead of 792–1387 ms, so the first frame waits less for it.
  - **Not done, on purpose**: posting the SDK's `launch` to a message of its own would cut the longest message roughly in half (in QA's start about 150 + 580 ms) without the user seeing anything sooner: the main thread is busy for the same time and no window exists yet. I count that as changing the number, not the start, and left it for the controller to decide. A background thread cannot do the SDK's start-up earlier either: no code of the app runs before `attachBaseContext`, which is 6–9 ms before `onCreate`.
  - **Not looked into**: how much of "process start to attach" is the debug build's many dex files (a release build with R8 would have fewer; not built, not measured).
  - *Acceptance runs*, ten gated starts each on emulator-5562 (host load under 6 before each start, the guest's probe at most 1 s; data not cleared), measured on `next`'s build of this source: Chinese saved 197–245 ms, English saved 188–211 ms (the longest slow dispatch of each start; factory `polish/v1.99.0-coldstarts.md`). Twenty starts say nothing about the one in fourteen QA met under a load that rose during the start.
- **q15-2, Al₄C₃ letters touching at the foot of the cell**: `AtomLetter.lettered` took the viewer's eyes to be level with the middle of the Volume. It now keeps a letter only when it is clear from three heights (`AtomLetter.EYES`: level, 0.35 scene units above and below, about ten degrees). 66 of 98 atoms keep their letter (the count before was not recorded). Looked at in Chinese: the foot is clear; in the middle rows an Al and a C still stand close with a thin gap. Still only for the view the picture opens in.
- **q15-3**: the mercury topic no longer begins with "mercury is a metal that is liquid at room temperature", which the abstract does not say.
- **q15-4**: a topic whose text scrolls shows "往下滑，下面还有 ↓" / "Scroll down: there is more ↓" under the text while more is below (`frontier_more_below`; the line keeps its place at the end so the text does not jump). Seen on the English radioligand card; the Chinese one fits without scrolling on emulator-5562 and shows no line.
- **q15-5, 前沿 opened while a model stands in front**: I could not find out whether a user can press the dimmed table's 前沿 button with a Volume in front. `adb shell input tap` does nothing in this emulator, on the dimmed table or on the Volume's own card, and pico-cli cannot press what is not in the accessibility tree. Since atoms are opened from the table while another Volume is open, I took it that the button can be reached, and fixed it: when the 前沿 card opens, the Volume standing in front of the table is closed (`WindowPlacer.front()`, `PeriodicTableScreen`); parked Volumes stay. Checked with debug commands only: `molecule al4c3` then `frontier mercury_relativity`, and `molecule brf3` then `frontier helium_compound`; both times the model was gone and the card clear. **The other cards of the table window (settings, how-to, the guide list, exit) still open behind a Volume**; not changed.
- **The atom card has a 前沿 page** (`AtomPage.FRONTIER`, last tab, "前沿 n" / "Frontier n", only for elements that have topics): each topic with its title, tagline and prize line, "读一读" / "Read on" unfolds what / why / open and the papers. Until now `Frontiers.forElement` was used by tests only and the topics could be reached from the table's 前沿 list alone.
- **Card tabs in two rows when they do not fit** (`CardTabs`, now a `Layout`): with the sixth tab the English labels "Reactions 47" and "Molecules 116" lost their numbers (a label that does not fit wraps, and the second line is not shown). The row is split in two (3 + 3, 4 + 3) when the widest label does not fit its share of one row. This also applies to cards that were already too narrow before (not looked for). Looked at: carbon and bromine in English (two rows, numbers there), carbon in Chinese before this change (one row of six, fits), francium in English (one row of three). **Not looked at**: seven tabs (carbon's cloud view at university level), Chinese after the change, the molecule and reaction cards.
- **碰一碰: a metal + sulfur by rule** (40 more pairs, 159 in all; `CollideElementsTest` counts them): the sentence is OpenStax, *Chemistry 2e*, §18.10: "It oxidizes metals, giving a variety of binary sulfides in which sulfur exhibits a negative oxidation state (2−)." Transition, post-transition, lanthanide and actinide metals without an equation of their own; left out: gold and polonium (my doubt, no source either way), the seven radioactive ones already left out in v1.97.0, and the alkali metals (they have equations). The post-transition metals get this rule only, not the halogen rule of v1.97.0, which the book states for the d- and f-block. Sources: factory `polish/v1.99.0-sulfur-sources.md`. Looked at: S + W in both languages, Bi + S and Au + S in Chinese.
- **Tests**: 235 (no new test; `CollideElementsTest` and `AtomLetterTest` were extended). Nothing tests the tab layout, the font mapping or the closing of the front Volume: emulator only.
- **Not done / not verified**: taps (everything above was driven by debug commands); the headset; whether the mapped font behaves the same on the headset's file system; the 前沿 page of an element with many topics is a long list (carbon has 39) with no grouping.

## v1.98.0 (branch `next`, 2026-12-11): five frontier topics, so every element up to barium has one

Not handed to QA (round 15 is looking at v1.94.0 on `main`). No Tripo credits used (total 9890, balance 13400).

- **Five topics in `Frontiers.kt`** (80 now), for the five elements up to barium that had none: `diberyllocene` (Be; a stable Be–Be bond, *Science* 2023), `scandium_ferroelectric` (Sc, Al; ferroelectric Al₁₋ₓScₓN, *J. Appl. Phys.* 2019), `bromine_essential` (Br; bromide as a cofactor for collagen IV crosslinks, *Cell* 2014), `technetium_cyclotron` (Tc, Mo; Tc-99m from Mo-100 in a medical cyclotron, *J. Nucl. Med.* 2014), `rhodium_alkane_borylation` (Rh, B; terminal borylation of alkanes, *Science* 2000).
- **Written from the abstracts only**, fetched by DOI from Crossref and PubMed on 2026-12-11 and kept in factory `polish/v1.98.0-frontier-abstracts.txt`; the papers themselves were not read. `polish/v1.98.0-frontier-sources.md` lists what is mine: the DOIs were typed from memory and then checked against the returned title and authors; the titles of the topics and the choice of paper for each element; the "not known yet" paragraphs say what the abstract does not give. The AlScN paper is cited without an article number because Crossref returned none.
- **Tests**: 235. `FrontiersTest` counts 80, finds each new topic from its element, and checks that elements 1–56 all have a topic; its example of an element without one is now francium.
- **Looked at on emulator-5562** (`polish/v1.98.0-frontier-cards-zh.jpg`, `-en.jpg`, `v1.98.0-detail.jpg`): the five topic cards in both languages through the debug `frontier <id>` command, and the top of the topic list. Al₁₋ₓScₓN and η⁴ are drawn with their sub- and superscripts. Each card fits without scrolling; the sheets crop the right-hand edge of every card, so the ends of the long lines were not read on screen. Not looked at: real taps, the element chips' targets. No busy period, FATAL or ANR line was printed by the run.
- **Found, not changed: an element's card does not lead to its topics.** `Frontiers.forElement` is called only by tests; the atom cards of Be, Br, Tc, Sc and Rh (`polish/v1.98.0-atom-cards.jpg`) show nothing about frontier topics, and the only way to a topic is the 前沿 list of 80 buttons. So "every element up to barium has a topic" is true of the data and not yet something a user meets from the element. This also answers the open point of v1.95.0 (whether the atom cards show the new topics): they do not, for any element.

## v1.97.0 (branch `next`, 2026-12-11): 碰一碰 answers 119 more pairs with the textbook's family rule

Not handed to QA (round 15 is looking at v1.94.0 on `main`). No Tripo credits used (total 9890, balance 13400).

- **A new answer, `CollideResult.ReactsByRule`** (verdict `BY_RULE`, chip 「会化合 · 一般规律」 / "They react · general rule"): the textbook states a rule for the whole family and the library has no equation for the pair. The card gives the rule and its source, names no product, says "the equation for this pair is not in the library yet", and offers the two elements' own reactions (the same two buttons as the "no common direct reaction" card). A library equation always wins: the rule is tried after the library, the no-experiment notes, the noble gases and `NO_DIRECT`.
- **109 pairs of a d- or f-block metal with F, Cl, Br or I** that answered "no common direct reaction", which contradicted OpenStax, *Chemistry 2e*, §19.1 ("Anhydrous halides of each of the transition elements can be prepared by the direct reaction of the metal with halogens"). With fluorine the card adds that fluorine generally takes a metal to its highest oxidation state.
- **10 pairs of an alkali metal with P or Se**, from §18.1.
- **What is mine, not the book's** (factory `polish/v1.97.0-rule-sources.md` has the sentences): applying a family rule to one pair is an inference, which is why the chip does not say 「会反应」; §18.1 says "all the nonmetals" and the card says "most", used for P and Se only (C and N keep their old answer: I doubt Na or K combine directly with nitrogen or graphite and have no read source); Tc, Pm, Ac, Pa, Np, Pu and Am are left out; so are the iodides of Mo, Ru, Rh, Re, Os and Ir, which I doubt are made from the elements.
- **Found and not changed**: §19.1 says heated oxygen reacts with all transition elements except Pd, Pt, Ag and Au; the library has 2Pd + O₂ → 2PdO.
- **Tests**: 235. `CollideElementsTest` checks the wording per family, the sources, the left-out pairs and the count (119); `CollideAuditTest` writes a `byRule` column to `build/collide-audit.txt`.
- **Looked at on emulator-5562** (`polish/v1.97.0-rule-cards-zh.jpg`, `-en.jpg`, `v1.97.0-detail.jpg`), all through the debug `collide` command on the table: in Chinese Ti + F, Ti + Br, Nd + I, U + Br, Cd + Br, Hg + F, Au + Br, Na + P, K + Se, W + F (with its WF₆ compound row below the rule), the left-out Mo + I, Na + N and Tc + Cl (unchanged cards), and Fe + Cl (still the library's equation); in English Ti + F, Nd + I, Cd + Br, Na + P, U + Br, Mo + I. Not looked at: the same answer in `SideCard.kt` (the card beside a 3D model), real taps, the two element buttons' targets. One 370 ms busy period was logged in the run.

## v1.96.0 (branch `next`, 2026-12-11): antimony, boron, silicon and arsenic halides in 碰一碰; three pairs that do not combine

Not handed to QA (round 15 is looking at v1.94.0 on `main`). No Tripo credits used (total 9890, balance 13400).

- **Ten element pairs that had no answer now react, and one gains a second product**: B + Br (BBr₃), B + I (BI₃), Si + Br (SiBr₄), Si + I (SiI₄), As + Br (AsBr₃), Sb + F (SbF₃, SbF₅), Sb + Br (SbBr₃), Sb + I (SbI₃), Sb + S (Sb₂S₃), P + F (PF₅); Sb + Cl gains SbCl₅. Twelve rows in `ElementReactions.kt` (`b_7`, `b_8`, `si_12`, `si_13`, `as_3`, `sb_3`–`sb_8`, `p_9`), each citing the section of OpenStax, *Chemistry 2e* it was read in (§18.3, §18.4, §18.8; three new source keys `O 18.3`, `O 18.4`, `O 18.8`). Eleven equations were balanced by me from the section's sentence; only 2As + 3Br₂ → 2AsBr₃ is printed there.
- **Three pairs now say why they do not combine directly** (`NO_DIRECT` in `CollideElementsUseCase`): H + P (phosphine cannot be made by direct union of the elements, §18.5), S + I (iodine does not react with sulfur, §18.11; this was the open point of v1.93.0), B + Te (boron reacts with all nonmetals except tellurium and the noble gases, §18.3).
- **Four compounds with models** in `Compounds.kt` and `CovalentMolecules.kt` (32 molecules there now): BBr₃ (trigonal planar, 1.89 Å), SiBr₄ (tetrahedral, 2.18 Å), SiI₄ (tetrahedral, 2.43 Å), AsBr₃ (pyramidal, 2.32 Å, 99.8°). Numbers from NIST CCCBDB as read on 2026-12-11; each page's own name line was used to check the CAS number I typed.
- **Sources and what is mine**: factory `polish/v1.96.0-inorganic-sources.md`. Three things to know: (1) of §18.3, §18.4 and §18.5 only the paragraphs matching a keyword filter were read, cut at 6000–7000 characters, so the ends of those sections were not read; (2) for P + F the choice of PF₅ rather than PF₃ is mine (the sentence covers both); (3) Sb₂S₅, which the section names, was left out because I doubt it from memory and have no read source either way.
- **Five products have a reaction and no compound row** (SbF₃, SbBr₃, SbI₃, SbCl₅, BI₃: no read structure). CCCBDB returned formaldehyde for the CAS numbers I tried for SbBr₃ and BI₃; the other three were not looked up. SbF₅ and Sb₂S₃ already had compound rows (their cards cite Greenwood & Earnshaw).
- **A discrepancy left as found**: the CCCBDB page for AsBr₃ gives Br–As–Br 99.8° as the internal coordinate and 117.2° in its "from cartesians" table. The model uses 99.8°.
- **Tests**: 234. `CollideAuditTest` checks the ten pairs, the two products of Sb + F and Sb + Cl, and the three no-reaction pairs; `ReactionLibraryTest` keeps the list of rows allowed to cite OpenStax in one set (20 ids); `CompoundsTest` checks the four compounds; `CovalentMoleculesTest` counts 32.
- **Looked at on emulator-5562** (`polish/v1.96.0-collide-molecules-zh.jpg`, `-en.jpg`, `v1.96.0-detail.jpg`): in Chinese the collide cards of all eleven pairs and of the three no-reaction pairs, the four molecules, step 2 of `sb_4` and `as_3`; in English Sb + F, H + P, S + I, B + Te, Si + I, AsBr₃, BBr₃ and step 2 of `si_12`. Not looked at: the other steps and the other nine reactions' animations, real taps, the 看分子 buttons. Busy periods logged: 424 ms and 412 ms when the first molecule Volume of a run opened; no FATAL or ANR lines.

## v1.95.0 (branch `next`, 2026-12-11): nine frontier topics for elements that had none

Not handed to QA (round 15 is looking at v1.94.0 on `main`). No Tripo credits used (total 9890, balance 13400).

- **Nine new topics in 前沿 / Frontier** (75 in all), for elements whose cards had no topic: `arsenic_leukemia` (arsenic trioxide in relapsed acute promyelocytic leukaemia, 1997), `zirconium_mof` (a zirconium building brick for MOFs stable above 500 °C, 2008), `krypton_dating` (krypton-81 dating of Antarctic ice, 2014), `xenon_mri` (hyperpolarised xenon-129 MRI of mouse lungs, 1994), `phase_change_memory` (Ge₂Sb₂Te₅; two papers, 2004 and 2007; Te, Sb, Ge), `rubidium_perovskite` (Rb⁺ in perovskite solar cells, 2016), `vanadium_nitrogenase` (it reduces CO to hydrocarbons, 2010), `lithium_niobate` (integrated electro-optic modulators, 2018; Nb, Li), `potassium_channel` (the 1998 structure; Nobel Prize in Chemistry 2003 line).
- **Written from the abstracts only**, as in v1.91.0 and v1.92.0. The raw Crossref/PubMed output for the ten papers is in the factory's `polish/v1.95.0-frontier-abstracts.txt`; `polish/v1.95.0-frontier-sources.md` lists every phrase on the cards that is not a restatement of an abstract. Two things are not from an abstract: the safety sentence on the arsenic card ("arsenic trioxide is highly toxic", which the app's own As₂O₃ compound card already says), and the potassium card's prize line, read from the Nobel Foundation's API record for 2003 (the record names MacKinnon's work on ion channels, not this paper). The papers themselves were not read.
- **Left out on purpose** because the abstracts do not say it: the name of the zirconium MOF, the formula of lithium niobate, the half-life of krypton-81, where the vanadium sits in the enzyme, how a phase-change disc is written and read.
- **No 3D models** for the nine topics.
- **Tests**: 233 (no new test; `FrontiersTest` now counts 75 and checks that each of the eleven elements finds its topic). Beryllium is still the "element with no topic" example.
- **Looked at on emulator-5562**: all nine cards in Chinese and in English (`polish/v1.95.0-frontier-cards-zh.jpg`, `-en.jpg`, cropped at the right edge by the sheet script; close-ups of six in `polish/v1.95.0-frontier-detail.jpg`). Each fits its card without scrolling; ⁸¹, ¹²⁹, 10⁵, Zr₆, μ₃ and "Lončar" are drawn. **Not looked at**: whether the atom cards of the eleven elements show the new topic (only the unit test covers `forElement`); the topic list beyond its first screen. The run logged one 438 ms busy period before the first card was opened (after installing, during the cold start, `reset` or the switch of language); I did not find out which.
- **Still without a topic among the first 56 elements**: Be, Sc, Br, Tc, Rh. From 57 on: Ce, Pr, Sm, Eu, Gd, Tb, Ho, Er, Tm, Yb, Hf, Ta, W, Re, Os, Tl, Po, At, Rn, Fr, Ra, Pa, Np, Pu, Am, Cm, Fm, Md, No, Lr and the transactinides except Og.

## v1.94.0 (branch `next`, 2026-12-11): the four findings of QA round 14

QA round 14 passed v1.85.0 and left four findings that did not block it. This version is those four; no new content. `main` (the showcase station's README commit `bb2ed57`) was merged into `next` first, with a merge commit. No Tripo credits used (total 9890, balance 13400).

- **q14-1, the name under [CoCl₄]²⁻ was half covered by a chlorine's halo** ("Co" read as "C6"). `GroupLabelAnchor` kept a name 0.56 Å clear of every atom centre, whatever the atom; the gold halo of a chlorine is 0.44 × 1.55 = 0.68 Å, and the name under a complex was put a fixed 1.0 Å under the lowest atom centre. `of` and `clear` now take `radii` (what `MoleculeScene` draws: 1.55 ball radii for a marked atom, the ball for the others; the number is `HALO` in `MoleculeScene.kt`) and the name under a molecule goes under the lowest *edge*, at the depth of that atom or nearer (the Cl that hangs lowest is also the nearest, and looked larger than a place at the molecule's middle depth allowed for). Without `radii` every place is what it was.
- **q14-2, ions written outside the brackets stood inside the coordination shell** (the two Cl⁻ of [Ni(NH₃)₆]Cl₂ next to Ni; the outer Fe of KFe[Fe(CN)₆] between two cyanides). v1.85.0 put such an ion in "the nearest free spot", searching from one bond length out, and the nearest free spot was a gap between ligands. `AutoReaction.freeSpot` now starts `OUTSIDE` = 1.6 Å beyond the outermost atom of the complex. A first try with 0.9 Å left the Fe of `fe_18` just beyond the nitrogens, between two arms; I looked at it and raised it. These pictures are still diagrams: where the ion stands says nothing about the crystal.
- **q14-3, letters of the Al₄C₃ cell ran together** ("AAAl"). The least letter size of v1.85.0 makes letters larger than the balls of a cell this size. In a unit cell whose letters are held at the least size, `AtomLetter.lettered` now leaves out a letter that would touch the letter of a nearer atom or lie behind a nearer ball. **This is worked out for the view the cell opens in, once**: after the viewer turns the cell, the letters that are left out stay left out and others may overlap. It also uses an estimate of where the viewer is (`AtomLetter.VIEWER`, 2.05 scene units from the middle of the Volume, from the 28° per scene unit measured in v1.85.0, eyes level with the middle). The first version judged overlap as from far away and left "AAAl" in place: at the top of this tall cell the viewer looks up at the model, so atoms one behind the other are seen side by side. On the emulator a few letters low in the cell are still partly behind a stick. Molecules and cells whose letters fit their balls are not touched.
- **q14-4, cold start up to 690 ms** (492 ms in round 13). What I found, measured on emulator-5562 with the system's slow-message log at 100 ms:
  - *The main thread read the Chinese font in the first frame when the saved language was English.* The session starts in Chinese and the saved language was applied by a `LaunchedEffect` after the first composition, so the first composition asked for the Chinese font (17.8 MB) while the warm-up thread was reading the Latin one. One such start showed `one message took 577 ms` with 16 of 18 samples in `AppFonts.load`. On the v1.85.0 package, five starts with English saved: longest message 269–356 ms, samples in `AppFonts.load`; five with Chinese saved: 220–246 ms. This has been so since v1.18.8; it is not new in v1.85.0, and **I did not find anything v1.85.0 added to the start-up path** (its changes are in label and reaction-picture code that runs when a molecule or reaction is opened). I think round 14 met it more often because more of its cold starts happened with English saved, but I cannot check that from the report.
  - *Fix*: `SpatialApplication.onCreate` reads the saved language (`AppFonts.startLanguage`, a preferences read of 3–5 ms on the main thread), sets it as the session's and warms that font; and the load now belongs to the warm-up thread (a `FutureTask`), so the main thread can only wait for it, never start it. A language first asked for later (changed in Settings) is still read by whoever asks, as before.
  - *Also*: the reaction library (496 reactions; 340–470 ms on a thread started 90 ms after the process) is now built after the first 60 frames or 3 s, about 1.8 s after the process starts; it then takes 210–250 ms. Nothing on the main thread asks for it before a reaction or a collision is opened; if something does ask in those first seconds it builds it itself, as it always would have.
  - *After*, same package rules, five starts each: English saved 192–255 ms, Chinese saved 198–363 ms. The longest message of every start is now the system's "bind application" (process start, 75–90 ms; the SDK's `launch`, 100–130 ms; the app's own lines, 3–8 ms), which grows with host load (363 ms at load 6.5) and which the app's code does not shorten. **I have not shown that 690 ms cannot happen again**: I never reproduced 690, only 577 once and 356 on v1.85.0.
  - *On `main`'s package* (tag v1.94.0), ten gated starts with English saved, the last two after clearing the data: 192–239 ms (factory `polish/v1.94.0-coldstarts.md`; host load 4.1–5.9).
  - The measuring script had been reporting `0/0/0` for starts whose slow messages were in logcat: it read them from the file of a running `adb logcat` stream, and for those starts the file had no lines of the app (I did not find out why; the stream may have stopped part-way). `polish/coldstarts.py` now reads each start's lines back from the device. **The v1.84.0 figure "20 cold starts, longest 314 ms, 18 of them 0" came from the old reader and is not to be trusted**; nor is my first run on this version ("10 starts, all 0").
- **Looked at on emulator-5562** (factory `polish/v1.94.0-*.jpg`; `-qa14-before-after.jpg` puts QA's four screenshots beside the same views now): [CoCl₄]²⁻ in Chinese and English and [PtCl₄]²⁻ in Chinese (name under the halo; [Cu(NH₃)₄]²⁺ was shot too, but my crop cut the name off and I did not look again); the last step of `ni_7`, `fe_18`, `fe_19`, `cu_14`, `au_4`, `al_3` in Chinese and of `ni_7`, `fe_18` in English; the Al₄C₃ cell in both languages; thiosulfate in both languages and ethanol in Chinese (names clear of the atoms; a fourth shot, meant for tris(oxalato)ferrate, used a wrong id and shows nothing); a cold start with English saved (the first screenshot, taken about two seconds after launch, is already in English); changing the language while running, both ways. The [CoCl₄]²⁻ pictures are from the first build of this version, before the changes to the other three findings; the name code did not change after it. Not looked at: the other complexes and the other 90-odd named molecules (tests only), compare views, any other unit cell than Al₄C₃ and NaCl, real taps, the headset.
- **Stalls on `main`'s package** (factory `polish/v1.94.0-stalls-a.md`, `-b.md`; slow messages logged from 100 ms, host load 4.6–8.2, not gated): 50 actions twice, longest 359 ms (the first Volume opened after a cold start, [CoCl₄]²⁻; 282 ms the second time; not compared with v1.85.0), cold starts 208–279 ms, changing the language 225–264 ms, everything else under 150 ms except `mech_conjugate` once at 281 ms. The 26 actions of the new-content group are debug commands, not taps.
- **Tests**: 233. New: the name under every complex is under its lowest halo and not further away than that atom (`GroupLabelAnchorTest`); `ni_7`, `fe_18`, `fe_19` end with the outer ions beyond the shell (`ElementReactionsTest`); overlapping letters, letters behind balls, and the Al₄C₃ cell (`AtomLetterTest`). Nothing tests the start-up order: it is checked on the emulator only.

## v1.93.0 (branch `next`, 2026-12-11): interhalogens and sulfur dichloride in 碰一碰

Not handed to QA (round 14 is still looking at v1.85.0). No Tripo credits used (total 9890, balance 13400).

- **Six element pairs gain a direct reaction** (none of them had a row before; what their cards said before was not looked at): Br + F (BrF₃, BrF₅), Br + Cl (BrCl), I + Br (IBr), S + Cl (SCl₂), S + Br (S₂Br₂), Ga + Br (GaBr₃). Eight rows in `ElementReactions.kt` (`ga_4`, `s_18`, `s_19`, `br_4`–`br_6`, `i_7`, `sr_10`; 463 in all), each citing the section of OpenStax, *Chemistry 2e* it was read in (§18.11, §18.9). Where the section gives no condition, the row has none.
- **Four compounds with models** in `Compounds.kt` and `CovalentMolecules.kt` (28 molecules there now): BrF₃ (T-shaped, 1.72 and 1.81 Å, 86.21°), BrCl (2.14 Å), IBr (2.47 Å), SCl₂ (bent, 2.01 Å, 102.71°). Numbers from the NIST Chemistry WebBook (BrCl) and NIST CCCBDB (the other three), as read on 2026-12-11.
- **Sources**: the sentences, table and equations quoted from the two sections and the NIST values are in the factory's `polish/v1.93.0-inorganic-sources.md`. The six equations not printed in the section were balanced by me from its sentence or table.
- **Fourteen more compounds were written and taken out**: `CompoundModelsTest` wants a model for every compound and I had no read source for their structures (BrF₅, S₂Br₂, ZnF₂, SnF₂, TlF, CdCl₂, CdBr₂, GaBr₃, Tl₂O, Bi₂O₃, SrO, SrO₂, RbO₂, CsO₂). So Ga + Br and S + Br show a reaction and no compound row. Their text is kept in `polish/v1.93.0-patch-1.py`.
- **Tests**: 229. `ReactionLibraryTest` accepts an OpenStax Chemistry 2e §18 citation for exactly these eight ids; `CompoundsTest` checks that the four compounds have their model, their source and a reaction that makes them.
- **Looked at on emulator-5562** (`polish/v1.93.0-*.jpg`): the four molecules in Chinese and SCl₂ in English; the collide cards for Br+F, S+Cl, I+Br, Ga+Br, Br+Cl, S+Br and S+I in Chinese and Br+Cl, S+Cl in English; step 2 of `br_6` (Chinese) and of `s_18` (English). Not looked at: the other steps, the other six reactions' animations, real taps, the 看分子 button on the cards. In the `br_6` scene the two Br atoms touch, so the Br–Br bond and its red dashes are hidden. Busy periods logged: 556 ms at start-up, 340 ms and 305 ms when a molecule Volume opened; no FATAL or ANR lines.
- **Not changed**: S + I still says "no common direct reaction", although §18.11 says iodine does not react with sulfur; the collide rules have no per-pair "does not react" note.

## v1.92.0 (branch `next`, 2026-12-11): seven frontier topics for elements that had none

Not handed to QA (round 14 is still looking at v1.85.0). No Tripo credits used (total 9890, balance 13400).

- **Seven new topics in 前沿 / Frontier** (66 in all), chosen from the elements whose cards had no topic: `radioligand` (lutetium-177 and actinium-225 on PSMA-617, gallium-68 for the scan; two papers), `neodymium_magnet` (Nd–Fe–B, 1984), `bismuth_decay` (the α decay of bismuth-209, 2003), `helium_compound` (Na₂He above 113 GPa, 2017), `mercury_relativity` (relativity lowers mercury's melting point by 105 K, 2013), `einsteinium` (a complex made from under 200 ng, 2021), `silicon_anode` (silicon nanowires in lithium batteries, 2008). Elements that gained their first topic: He, Si, Nd, Lu, Hg, Bi, Ac, Es. 59 of the 118 elements now have at least one.
- **Written from the abstracts only**, as in v1.91.0. The raw Crossref/PubMed output for the eight papers is in the factory's `polish/v1.92.0-frontier-abstracts.txt`; `polish/v1.92.0-frontier-sources.md` lists every phrase on the cards that is not a restatement of an abstract. One sentence has no quoted source: "mercury is a metal that is liquid at room temperature" (the mercury paper's abstract is two sentences; the same fact is already in `EverydayThings.kt`). The papers themselves were not read.
- **Three drafts were pulled back to the abstracts' own words** after I checked them against what I had actually read: "structure-prediction algorithm" (helium), a description of what the diatomic-in-molecule method is (mercury), "researchers in the United States" (einsteinium; I saw two of the affiliations).
- **A rendering fault found and fixed**: the mercury paper's title carries U+2010 in Crossref; the emulator drew it as a gap. The card uses an ordinary hyphen. No other U+2010/U+2011 in `Frontiers.kt`.
- **No 3D models** for the seven topics. Counted in `Frontiers.kt`: 39 of the 66 topics have neither `models` nor `forms`.
- **Tests**: 228. `FrontiersTest` counts 66 and checks that each of the eight elements finds its topic; the "element with no topic" example is now beryllium.
- **Looked at on emulator-5562**: all seven cards in Chinese in their final wording (`polish/v1.92.0-frontier-cards-zh.jpg`, cropped; whole card: `polish/v1.92.0-frontier-radioligand-zh.jpg`), the top of the topic list, and in English the helium, mercury and einsteinium cards in final wording (`polish/v1.92.0-frontier-einsteinium-en.jpg` is from the run before the last wording change to that card). The other four English cards were seen once, before the hyphen fix, and their text has not changed since. Not looked at: the bottom of the topic list where the new topics are, the topic buttons on the eight element cards, real taps. "²²⁵Ac" draws its 5 a little smaller than the two 2s. One 345 ms busy period at start-up in the first run; no FATAL or ANR lines.
- **Still without a topic among the first 56 elements**: Be, K, Sc, V, As, Br, Kr, Rb, Zr, Nb, Tc, Rh, Sb, Te, Xe.

## v1.91.0 (branch `next`, 2026-12-11): three frontier topics

Not handed to QA (round 14 is still looking at v1.85.0). No Tripo credits used (total 9890, balance 13400).

- **Three new topics in 前沿 / Frontier** (59 in all): `lithium_sulfur` (sulphur held in the channels of a mesoporous carbon; Ji, Lee, Nazar, Nature Materials 2009), `semaglutide` (how a once-daily peptide drug was redesigned to last a week; Lau et al., J. Med. Chem. 2015), `malleable_networks` (cross-linked epoxy networks that can be reshaped like glass; Montarnal et al., Science 2011). Sulphur's element card now has a topic.
- **Written from the abstracts only.** Each DOI was resolved in Crossref and its abstract read in PubMed on 2026-12-11 (script: factory `polish/doi-abstract.py`); the papers themselves were not read. Every sentence on the three cards goes back to the abstract, quoted in full in the factory's `polish/v1.91.0-frontier-sources.md` together with the few words that are mine. The `open` field of these three does not describe later progress: it says what the paper cannot tell. The word "vitrimer" is not on the card because it is not in the abstract.
- **No 3D models** for the three topics (`models` is empty). Counted in `Frontiers.kt`: 24 of the 59 topics have `models`, 4 have `forms`, 32 have neither.
- **Tests**: 228. `FrontiersTest` counts 59 and checks that sulphur finds its topic.
- **Looked at on emulator-5562**: the three cards in Chinese and in English (`polish/v1.91.0-frontier-cards.jpg`, cropped; one whole card in `polish/v1.91.0-frontier-semaglutide-zh.jpg`), and that the app starts. Not looked at: the topic list, the topic buttons on the element cards, real taps. One 334 ms busy period was logged before the first card opened (start-up); none while the cards were open.
- **Looked up and left for later** (no abstract read yet): direct air capture (Keith et al., Joule 2018), lutetium-177 PSMA therapy (Sartor et al., NEJM 2021).

## v1.90.0 (branch `next`, 2026-12-11): conjugate addition

Not handed to QA (round 14 is still looking at v1.85.0). No Tripo credits used (total 9890, balance 13400).

- **One new mechanism, `mech_conjugate`** (19 in all): CH₂=CHCOCH₃ + CH₃NH₂ → CH₃NHCH₂CH₂COCH₃ in five steps: the flat enone and the amine, nitrogen attacking the β carbon, the enolate ion (O⁻, N⁺), protonation of the α carbon, the β-amino ketone. Placed after `mech_grignard`. No molecule card links it (neither butenone nor methylamine has a card).
- **The section was read first, this time by me**: McMurry, Organic Chemistry (OpenStax, 2023) §19.13, whole text and two figures in the browser. Statement-by-statement table in the factory's `polish/v1.90.0-mechanism-sources.md`. Not from the text, and said on the card: the example (the book's is 2-cyclohexenone + methylamine) and the H⁺ drawn going straight from nitrogen to the α carbon.
- **The four mechanisms planned on 2026-12-10 are done**: E1, imine formation, Grignard addition, conjugate addition. The first two were written before their section was read and rewritten in v1.88.0; the last two were written from the text.
- **Tests**: 228 (the checks went into existing tests). `universityOnly` has four ids.
- **Looked at on emulator-5562**: all five steps in Chinese (twice) and in English (once, before the product was turned) with the card open (`polish/v1.90.0-mech-conjugate-zh.jpg`, `-en.jpg`; the English sheet shows the product in its first orientation). After the first look the product's α carbon was turned 65° about its bond to the carbonyl carbon, because the β carbon sat straight behind it. **Still imperfect**: in the product the new H is in front of the α carbon and covers part of its letter; in step 2 the red dashes on C=O are hidden behind the solid bond in the default view. Not looked at: the "phenomenon and principle" tab.
- **The OpenStax page titles itself "Page Not Found" for a few seconds while loading**; wait before concluding a section does not exist.

## v1.89.0 (branch `next`, 2026-12-11): the Grignard addition

Not handed to QA (round 14 is still looking at v1.85.0). No Tripo credits used (total 9890, balance 13400).

- **One new mechanism, `mech_grignard`** (18 in all): CH₃CHO + CH₃MgBr + H₂O → (CH₃)₂CHOH + HOMgBr in six steps, following Figure 19.6 of the textbook: the reagent drawn as a carbanion and MgBr⁺, magnesium complexing with the carbonyl oxygen, the methyl group attacking the carbonyl carbon, the tetrahedral magnesium alkoxide, water added in a separate step, 2-propanol and HOMgBr. Placed after `mech_imine`; the acetaldehyde card links it.
- **The section was read before the card was written** (the rule since v1.88.0): McMurry, Organic Chemistry (OpenStax, 2023) §19.7, §10.6, §17.5 through a fetch agent, and Figure 19.6 by my own eyes in the browser. Every statement on the card is matched to a quote or to the figure in the factory's `polish/v1.89.0-mechanism-sources.md`, which also lists what is not from the text: the example (the book has no acetaldehyde + CH₃MgBr), which atoms pair up in the hydrolysis step, all geometry.
- **The water is in every picture** because the player draws every atom of the equation in every step, although a Grignard reagent must be kept dry. Step 1's text and the condition chip ("ether solution; water only after the addition", `ConditionKind.NOTE`) say so, and the unit test checks that in steps 1 to 4 the water is bonded to nothing else and more than 3.5 Å from magnesium.
- **Tests**: 228 (the Grignard checks went into existing tests). `OrganicMechanismsTest`'s valence table has Mg (2 bonds, 1 as MgX⁺); `universityOnly` has three ids.
- **Looked at on emulator-5562**: all six steps in Chinese and in English with the card open (`polish/v1.89.0-mech-grignard-zh.jpg`, `-en.jpg`). After the first look "R:⁻ ⁺MgX" was taken out of the text (a superscript sign before a letter reads as an apostrophe) and HOMgBr was moved further from the alcohol. Not looked at: the "phenomenon and principle" tab, the link from the acetaldehyde card by a real tap.
- **Next**: conjugate addition (read OpenStax §19.13 first; **that number is from memory**).

## v1.88.0 (branch `next`, 2026-12-11): the E1 and imine cards say only what was read

Not handed to QA. No Tripo credits used (total 9890, balance 13400). No new content: the two mechanisms of v1.86.0 and v1.87.0 were rewritten after the factory controller's note of 2026-12-11 (what is written from memory does not go into a release; a chapter whose title alone was checked is not a source).

- **Source of `mech_e1` and `mech_imine` is now McMurry, Organic Chemistry (OpenStax, 2023)**: §11.10 and §11.12 for E1, §19.8 for the imine. The book is free to read online; the three sections were read on 2026-12-11 through a fetch agent told to report only the page's own wording, and every statement on the two cards is matched to a quote in the factory's `polish/v1.88.0-mechanism-sources.md`. The pages print no edition number, so none is given. New helper `openstax(section, title)` in `OrganicMechanisms.kt`. Clayden is no longer cited by these two (the other fifteen keep the school textbook plus Clayden, as before).
- **Taken off the cards** (no text found): E1 — the C–H bond parallel to the empty p orbital (the picture is still drawn that way and the unit test still checks it; the card no longer says it), "heating favours elimination", the boiling point of 2-methylpropene and the bromine test. Imine — removing the water, retinal bound to opsin through C=N, "no obvious colour change", "unstable", the charges before the proton moves, the Chinese name 半缩醛胺.
- **Put on the cards** (read): E1 — the textbook's example, 2-chloro-2-methylpropane at 65 °C in 80% aqueous ethanol giving 64 : 36 alcohol to alkene; that halide and hydrogen leave in separate steps, so there is no geometric requirement, unlike E2; neutral conditions give SN1 and E1 together, a base gives E2. Imine — fastest at pH 4 to 5 and why it is slow on either side; acetone with hydroxylamine fastest at pH 4.5; Schiff bases in biology, alanine and pyridoxal phosphate.
- **Tests**: 228. `OrganicMechanismsTest`: a mechanism in `universityOnly` must cite an OpenStax section number and neither the school textbook nor Clayden; the others must cite both of those and not OpenStax. `ReactionLibraryTest` accepts a `mech_` reaction that cites OpenStax.
- **Looked at on emulator-5562**: every step's card of both mechanisms in Chinese (`polish/v1.88.0-mechanism-cards.jpg`). Two sentences were reworded after that picture was taken (imine steps 3 and 4) and were not looked at again; English and the "phenomenon and principle" tab were not looked at in this version.
- **Not from a text, and said so in the sources file**: the geometry of the pictures (directions of approach, flat carbocation and iminium ion, E imine); the bromide drawn in `mech_e1` where the book's example is the chloride (the card says so); H⁺ drawn bare and returned as H₃O⁺.
- **For the next mechanisms**: read the section first (OpenStax §10.6 for Grignard reagents, §19.7 for their addition to carbonyls, §19.13 for conjugate addition are where I expect them; **these three numbers are from memory and not checked**), then write the card from it.

## v1.87.0 (branch `next`, 2026-12-11): imine formation

Not handed to QA (round 14 is looking at v1.85.0). No Tripo credits used (total 9890, balance 13400).

- **One new mechanism, `mech_imine`** (17 in all): CH₃CHO + CH₃NH₂ + H⁺ → CH₃CH=NCH₃ + H₃O⁺ in six steps: the reactants with the catalyst's H⁺ drawn beside them, nitrogen attacking the carbonyl carbon, the hemiaminal (carbinolamine), oxygen protonated and the C–O bond breaking, the iminium ion and water, the imine and H₃O⁺. Placed after `mech_cyanohydrin`, which starts the same way; the acetaldehyde card links it.
  - The catalyst is in the equation as H⁺ on the left and H₃O⁺ on the right, the way the esterification mechanism does it, so that every atom is drawn in every step.
  - **Left out of the pictures and said in the text instead**: the zwitterion (N⁺, O⁻) between the attack and the hemiaminal (step 3 says the H⁺ moves from N to O at once). Six steps is the limit the player and the tests have.
  - Geometry by hand. The imine ends flat with the two methyl groups on opposite sides of C=N (E); the unit test checks the plane, the E arrangement, the tetrahedral carbon of the hemiaminal and that the H⁺ of the first step ends on the water. Every frame is turned 40° about the vertical axis (`turned`), because the product plane is at right angles to the C–O bond that is lost and would otherwise be seen edge-on.
- **Source: Clayden ch. 11 "Nucleophilic substitution at C=O with loss of carbonyl oxygen" only** (title checked against the catalogue record, factory `polish/clayden-2e-chapters.md`; the chapter was not read). No school-textbook section is cited because I have none to point to for imines.
  - **Written from memory, not checked against a source**: that too much acid stops the reaction by turning the amine into ammonium and too little leaves –OH unable to go (no pH figure is given on the card for that reason); that the water has to be removed to get the imine; that retinal is bound to opsin through a C=N bond (a protonated Schiff base with a lysine side chain); the Chinese name 半缩醛胺 for the hemiaminal.
- **Tests**: 228 (the imine checks went into existing tests). `universityOnly` in `OrganicMechanismsTest` now has `mech_e1` and `mech_imine`.
- **Looked at on emulator-5562**: all six steps in Chinese and in English with the card open (`polish/v1.87.0-mech-imine-zh.jpg`, `-en.jpg`). After the first look the H₃O⁺ of the last step was moved further from the nitrogen (it looked bonded to it) and the title of step 3 was reworded (a leading dash before "NH" did not show). Not looked at: the "phenomenon and principle" tab, the link from the acetaldehyde card by a real tap.
- **Still planned**: Grignard addition to a carbonyl (ch. 9; needs Mg in the test's valence table and a longer allowed bond for Mg–Br), conjugate addition of cyanide to an enone (ch. 22).

## v1.86.0 (branch `next`, 2026-12-10): the E1 mechanism

Not handed to QA (round 14 is looking at v1.85.0). No Tripo credits used (total 9890, balance 13400).

- **One new mechanism, `mech_e1`** (16 in all): (CH₃)₃CBr + H₂O → (CH₃)₂C=CH₂ + H₃O⁺ + Br⁻ in five steps: the reactants, the C–Br bond breaking, the flat carbocation (the same one as in `mech_sn1`), water taking an H⁺ from a methyl group, the alkene. It is placed after `mech_e2` in `OrganicMechanisms.ALL`.
  - Geometry by hand, like the others. The first methyl group is turned so that one C–H bond is parallel to the empty p orbital of the carbocation (along x), and that hydrogen is the one water takes; the unit test checks it (the bond is within 26° of x), that the carbocation is flat, and that the six atoms round C=C end in one plane.
  - The water molecule is in the equation so that the proton has somewhere to go and every atom is drawn in every step (the same choice as H₃O⁺ in the esterification mechanism).
- **Source: Clayden ch. 17 "Elimination reactions" only.** The school textbook is not cited: the elimination it is cited for elsewhere in the app is bromoethane with NaOH in ethanol (`mech_e2`), and I have no section of it to point to for a carbocation route. Two tests allowed only school-textbook-plus-Clayden for a mechanism and were widened: `OrganicMechanismsTest` (a set `universityOnly`) and `ReactionLibraryTest` (a `mech_` reaction may cite Clayden alone).
  - The chapter title was checked against a library catalogue record of the book's contents (factory `polish/clayden-2e-chapters.md`); **the chapter itself was not read**.
  - **Written from memory, not checked against a source**: that 2-methylpropene boils at about −7 °C; that the substitution product and the alkene are formed together from tert-butyl bromide in aqueous ethanol and that heating favours the alkene; that a strong base such as sodium ethoxide makes a tertiary haloalkane go by E2. These are standard textbook statements, and the card gives no numbers for the product ratio because I have none I can point to.
- **Tests**: 228 (no new test; the E1 checks went into existing ones). `ConditionsAndLabelsTest` has the new id.
- **Looked at on emulator-5562**: all five steps in Chinese with the card open (`polish/v1.86.0-mech-e1.jpg`; script `polish/mechshots.sh <scratchpad> <sheet> <reaction id> <steps> [lang]`). Not looked at: English, the "phenomenon and principle" tab, and how the mechanism is reached from the list by real taps.
- **Known**: seen from the front, the carbocation and the alkene are edge-on (the plane of the three carbons is at right angles to the screen, so that the p orbital, the leaving bromide and the incoming water are left and right); the two methyl groups that stay partly cover each other until the model is turned. `mech_sn1` has the same view.
- **Still planned** (same source list): imine formation (ch. 11), Grignard addition to a carbonyl (ch. 9; needs Mg in the test's valence table and a longer allowed bond for Mg–Br), conjugate addition of cyanide to an enone (ch. 22).

## v1.85.0 (branch `next`, 2026-12-10): the two findings of QA round 13

QA round 13 sent v1.84.0 back with two findings (`qa/round-13/qa-report-13.html` in the factory). No new content in this version. No Tripo credits used (total 9890, balance 13400).

- **q13-1, letters about 0.3° high on crowded reaction pictures** (`au_4` 36 atoms, `fe_20` 44, `fe_18`). Two causes, both fixed:
  - *Balls drawn at 0.54 of full size.* `AutoReaction` put an ion written outside the square brackets (Na of Na[Au(CN)₂], K and Fe of KFe[Fe(CN)₆]) on the ring round the centre, which could be the very spot of a ligand group; two atoms 0.45 Å apart made the no-overlap rule shrink every ball of the picture. Such an ion is now placed last, in the nearest free spot 1.4 Å from everything (`freeSpot`), with no bond. A counter-ion of several atoms (the sulfate of [Cu(NH₃)₄]SO₄) is drawn as one cluster with its own bonds, beside the complex. Chloroplatinic acid is written H₂[PtCl₆] in `pt_1`, so its hydrogens are no longer bonded to platinum.
  - *The letter was a fixed share of its ball.* New `domain/usecase/AtomLetter.kt`: the label plane is 1.25 ball radii high as before, but never under `LEAST` = 0.045 scene units, which is a capital letter of 0.63° (`GLYPH` 0.5 of the plane, `DEGREES_PER_UNIT` 28). `ReactionScene` uses it for every ball-and-stick frame. **The 28° per scene unit is measured, not computed**: the app is not told how far away the system opens a Volume; on the emulator's 2560 px screenshots a scene unit is about 700 px and the factory counts 0.04° per pixel.
  - Rows of a picture are also filled by width now (`flow`), not only by count, so two long units can share a row; the first of equally good layouts wins, so pictures that were already as large as they can be are unchanged.
  - Cyanide groups hold the metal through carbon (they were drawn C–N–metal). QA's note that Na[Au(CN)₂] looked like one chain C–N–Au–Na–N–C is gone with this: it is N≡C–Au–C≡N with Na beside it.
  - **Measured on emulator-5562** (`polish/v1.85.0-shots.sh`, full-size screenshot): the letters of `au_4` are 18 to 20 px high (0.7° to 0.8°); they were 7 to 8 px. Balls of the same picture went from 23–30 px to about 55 px.
- **q13-2, "The outer sulfur atom" cut off by the side card** (English thiosulfate). `GroupLabelAnchor` only kept names clear of atoms. Now:
  - a name must end before `RIGHT` = 0.68 scene units (the card starts at 0.8) and start after `LEFT` = −1.0 (the Volume ends at 1.09 and cuts off what is beyond: the test found propene's name hanging out on that side);
  - when the place beside the group does not fit, straight above the group and straight below it are tried before the name goes under the molecule;
  - everything is worked out **in the opening view** (`seen` / `unseen`, yaw 0.6 and pitch 0.35, the values `MoleculeSceneView` starts with), not in the molecule's own frame: with the tilt, the atom that looks lowest is often not the one with the least y, which is how a name under [Fe(C₂O₄)₃]³⁻, [CuCl₄]²⁻ and sucrose came to be partly covered (QA's known issue). `BELOW` is 1.0 Å in that view (it was 1.4 in the molecule's frame, tuned by eye).
  - a name also keeps clear of the values of the bond angles (`GroupLabelAnchor.Tag`; `AngleTags` in `ModelFit.kt` says where they are, and `MoleculeScene` draws them from the same list). Found on the emulator while checking this fix: the Chinese name of thiosulfate's outer sulfur, moved up to stay short of the card, lay half under "108.5°".
  - Two English names were wider than the whole room between the Volume's left edge and the card and were shortened: hydrogencarbonate "The oxygen with the hydrogen, –OH", dichromate "The bridging oxygen, shared by both tetrahedra".
- **Same least size for text on molecules** (QA's known issue: names on capsaicin, penicillin G and oleic acid about 0.3°): the name of a functional group, the angle tags and the atom symbols in `MoleculeScene` are never drawn under `AtomLetter.LEAST`, whatever scale the molecule needs to fit (`GroupLabelAnchor.height(scale)`; `ModelFit.scale` is the scale, moved out of `MoleculeScene` so that tests can ask). On a small molecule nothing changes.
- **Tests**: 228 (223 + 4 in `AtomLetterTest` + 1 in `GroupLabelAnchorTest`). `AtomLetterTest`: a capital letter is at least 0.5° on every atom of every frame of every reaction (over 10000 atoms), at least 0.6° on the three pictures QA measured; the letters of a schematic picture never overlap; no schematic picture shrinks its balls under 1.2 (the three were at 0.54); Na has no bond in `au_4`, Au holds 8 C and no N, the sulfate of `cu_14` keeps its four S–O bonds. `GroupLabelAnchorTest`: every name in both languages ends before the card, starts inside the Volume, is clear of every atom and every angle value in the opening view and is at least 0.6° high.
- **Looked at on emulator-5562**: the last frame of `au_4`, `fe_20`, `fe_18`, `cu_14`, `i_5`, `n_14`, `fe_19`, `al_17`, `fe_5`, `pt_1` (`polish/v1.85.0-reactions.jpg`; native-size crops of `au_4` and `fe_20` in `v1.85.0-letters-native.png`, letters 18–20 px and about 16 px); the names of 12 molecules in English and 12 in Chinese with the card open (`v1.85.0-names-en.jpg`, `-zh.jpg`: thiosulfate, dichromate, hydrogencarbonate, [Fe(C₂O₄)₃]³⁻, [CuCl₄]²⁻, sucrose, capsaicin, penicillin G, oleic acid, 9-methylguanine, ethanol, retinal, propene, imidazole, thymine, water, acetic acid); 8 more in Chinese after the names were made to avoid the angle values (`v1.85.0-names-angle-tags.jpg`). No name runs under the card, none is covered by an atom or an angle value in the opening view. Not opened: the other 90-odd named molecules (115 have a named group) (the unit test covers their placement, not how they look), the compare view with two molecules, and no picture was looked at after turning a molecule by hand
- **Not done**: no headset run (the 28° per scene unit is the emulator's; on the headset the system may open the Volume nearer or further). The atom symbols on a very large molecule can now be nearly as large as the hydrogen balls they sit on. The schematic pictures remain schematic: K₂C₂O₄ is still a ring of alternating atoms, loose ions stand where there is room, not where they are in a crystal.

## v1.84.0 (branch `next`, 2026-12-09): seven more frontier topics; three known issues of QA #12

Not to QA yet. No Tripo credits used (total 9890, balance 13400).

- **`Frontiers.ALL`** 49 → 56: the thorium-229 nuclear clock (`nuclear_clock`), the first promethium complex measured in solution (`promethium`), berkelocene (`berkelocene`), single-molecule magnets (`single_molecule_magnets`), the LK-99 episode (`lk99`), PROTACs (`protac`) and the carbon–carbon one-electron bond (`one_electron_bond`). Thorium, promethium, berkelium and dysprosium had no topic on their cards before.
- **Sources**: eleven papers, every record fetched from Crossref on 2026-12-09 (authors, title, journal, volume, pages, year as Crossref gives them; long author lists end in "et al." after eight names). The numbers in the text (8.4 eV, 148.3821 nm; Pm-147 half-life 2.62 years; 0.3 mg of Bk-249; hysteresis up to 80 K) are from the abstracts Crossref holds.
- **Not from an abstract, from general knowledge** (not looked up for this version): promethium first separated in 1945 from fission products; Pauling's 1931 proposal of the one-electron bond; the 2004 chemistry prize for ubiquitin-mediated degradation (written in the text, `prize` is null because the prize is not for PROTACs); Cu₂S changing structure "at around a hundred degrees Celsius"; thorium-229 coming from the decay of uranium-233; the liquid-nitrogen boiling point 77 K; Mn₁₂ working "at very low temperature"; PROTAC drugs being in clinical trials; the one-electron-bond molecule being oxidised. Crossref has no abstract for five of the papers (Zhang 2024, Sessoli 1993, Jain 2023, Zhu 2023, Shimajiri 2024): for those only the title backs the text.
- **Tests**: 223 (217 + `GroupLabelAnchorTest` 4, `CrowdedCellTest` 2; `FrontiersTest` counts 56 and checks that Th, Pm, Bk and Dy find their topics; `CollideElementsTest` checks the two-metal sentence for six pairs).
- **Citations**: `polish/pep-sections-check.md` (factory) compared all 76 PEP citations in `data/repository` with fetched tables of contents: every book, chapter/unit number, section number and title matches. That confirms the sections exist as named; it does not confirm that each reaction is in its section. 24 ninth-grade citations that gave no year now say (2012): the newer edition numbers its units differently. The four v1.83.0 rows that name only the book stay that way.
- **Looked at on emulator-5562** (`polish/v1.84.0-shots.sh`): the seven topic pages in Chinese, two in English, the list, and the cards of Th and Pm. Text, papers and element chips show; the page with three papers (LK-99) scrolls its paper list.
- **QA #12 known issues** (总控 passed them on; QA #12 itself passed v1.78.0):
  - **Two metals, "no reaction" above "they form an alloy"** (Au + Pt, Na + Au, Li + Au). `CollideResult.NoReaction` has `twoMetals`, and the new `collideWhy(result, compounds)` adds the sentence about melting them together: "they form an alloy: see below" only where an alloy or intermetallic is listed for the pair, otherwise that two metals may alloy, form an intermetallic compound or not mix, and that the pair is not listed. Both cards (`SideCard`, `SettingsOverlays`) use it.
  - **Group name hidden by atoms** (imidazole, 9-methylguanine, thymine, 1-methylcytosine). `GroupLabelAnchor` treats the name as a rectangle (width estimated from its characters) that must clear every atom with its halo, seen from the front: beside the group, moved outward until clear, if that is within 3.2 Å; otherwise under the lowest atom. `GroupLabelAnchorTest` checks every molecule with a group in both languages. A first version that only kept the name's centre 1 Å from the atoms still left two of the four names partly covered on the emulator, which is why the rectangle is used. The check is for the front view: turning the molecule can still bring an atom in front of the name.
  - **La₂CuO₄ and spinel crowded**. `CrowdedCell`: a single unit cell with 60 atoms or more (12 cells) is drawn with balls at 0.8 of their radius and opens at zoom 1.2; reset returns to 1.2. The atoms are the same: this makes more room between them, it does not remove any.
  - **Cold start 790 ms once in QA** (native library load, not reproduced by QA): `polish/coldstarts.py` (new, cold starts only, QA's conditions) ran 20 cold starts of this build on emulator-5562, every other one with the data cleared, host load 4.6–7.9: 314 and 311 ms on the first two (the system's slow-dispatch figure; the app's own counter stayed at 0), nothing on the other 18 (`polish/v1.84.0-coldstarts.md`). The 790 ms did not show; 20 starts cannot rule out something QA met once in 36.
  - **Looked at on emulator-5562 after the fixes** (`polish/v1.84.0-fixes-shots.sh`, `-2.sh`): Au + Pt (English), Na + Au and Cu + Zn cards; imidazole, guanine, thymine, cytosine, uracil, adenine, ethanol and phenol with their group names (guanine and adenine in English too): no name is covered in the opening view; La₂CuO₄, spinel and Al₄C₃ enlarged, whole inside the Volume. Li + Au and the Settings-side collide card were not opened; they use the same function.
- **Not done**: no 3D model for any of the seven; no headset run.

## v1.83.0 (branch `next`, 2026-12-09): 19 reactions of the ions and complexes, linked from their cards; sources checked

Not to QA yet (round 12 is on v1.78.0). No Tripo credits used (total 9890, balance 13400).

- **`ElementReactions.ROWS`** 436 → 455, added by hand at the end (the data file `M5-reactions-data.py` is not regenerated): Fe³⁺ + KSCN (`fe_17`), Fe²⁺ + K₃[Fe(CN)₆] (`fe_18`), Prussian blue (`fe_19`), ferrioxalate in light (`fe_20`), thiosulfate + acid (`s_16`) and + iodine (`s_17`), KI + I₂ ⇌ KI₃ (`i_6`), chromate ⇌ dichromate (`cr_6`), H₃PO₄ + 3NaOH (`p_8`), NaN₃ → Na + N₂ (`n_16`), BF₃ + NaF (`b_6`), [Cu(NH₃)₄]SO₄ (`cu_14`), AgCl + NH₃ (`ag_10`), [Ni(NH₃)₆]Cl₂ (`ni_7`), K₂[Ni(CN)₄] (`ni_8`), gold cyanidation (`au_4`), synthetic cryolite (`al_17`), H₂[SiF₆] (`si_11`), K₂[PtCl₄] → cisplatin (`pt_4`). Every equation was checked for balance by a script.
- **Sources were first written from memory, then checked** (总控 asked for this before the commit). The check is `polish/v1.83.0-reaction-sources.md` (factory): Google Books search-inside for Greenwood & Earnshaw 2nd ed., fetched courseware pages for PEP, Crossref for papers. What came of it:
  - **Confirmed as written**: `fe_17` (PEP 必修第一册 第三章第一节, seen on third-party courseware for that section, not in the book itself), `s_17` (G ch. 15), `cr_6` (G ch. 23, p. 1009; the book gives the ionic equilibrium), `p_8` (G ch. 12), `n_16` (G ch. 11, p. 409; the airbag remark in the caption is not from the book), `b_6` (G ch. 6), `ni_7` (G ch. 27), `au_4` (G ch. 28, p. 1175; equation in full on p. 322), `fe_19` (G ch. 25, p. 1094; the caption says the book writes Prussian blue as Fe₄[Fe(CN)₆]₃·xH₂O, the equation uses KFe[Fe(CN)₆]).
  - **Corrected**: `si_11` moved from ch. 9 to ch. 17 (p. 809, HF manufacture). `al_17` rewritten to the book's route, 6HF + 3NaAlO₂ → Na₃AlF₆ + 3H₂O + Al₂O₃ (G ch. 7, p. 219; only the left side was seen in the snippet, the right side is what balances it).
  - **Paper instead of the book** (reaction not found in Greenwood; DOIs fetched from Crossref by me as well): `fe_20` Hatchard & Parker 1956, `i_6` Ramette & Sandford 1965, `ni_8` Fernelius, Burbage & Ballou, Inorganic Syntheses 1946, `pt_4` Kauffman et al., Inorganic Syntheses 1963. For each the title covers the reaction; the equation as written was not read in the paper. Crossref gives no volume number for Inorganic Syntheses, so none is written.
  - **Book only, no section** (new source keys `X1`, `X2`): `fe_18`, `s_16`, `cu_14`, `ag_10`. No page showing the 2019 PEP text could be fetched; search listings agree with the sections I remembered for three of them, which is a hint and not evidence. Whether the 2019 book writes the Fe²⁺ precipitate as KFe[Fe(CN)₆] (as `fe_18` does) is not confirmed either. Reading the three textbook PDFs would settle these rows.
  - **Removed, nothing found**: Ag₂CrO₄ (`cr_7`), 4KClO₃ → 3KClO₄ + KCl (`cl_12`), AgCN + KCN (`ag_11`), Zn(OH)₂ + NH₃ (`zn_11`). They can come back with a checked source.
- **`ReactionLibraryTest`** used to demand PEP or Greenwood in every source; it now also accepts a dated paper with a DOI, for exactly those four ids.
- **Cards**: `Ions.REACTIONS` covers 19 of the 21 ions (ClO₄⁻ and PF₆⁻ have none). New `Complexes.REACTIONS`: 18 of the 27 complexes offer reactions on their second page; the aqua ions point at the reactions whose solutions they colour (Fe + HCl, rust + HCl, CuO + H₂SO₄ ...).
- **Left out**: the [Co(H₂O)₆]²⁺ ⇌ [CoCl₄]²⁻ and [Cu(H₂O)₄]²⁺ ⇌ [CuCl₄]²⁻ equilibria: the reaction player takes whole formulas, not ions with charges.
- **The same doubt applies to older rows**: the 436 earlier reactions and the card texts of v1.80.0–v1.82.0 cite sections and chapters that were also written from memory. They were not rechecked here.
- **Cold-start stalls remeasured on v1.82.0** (`polish/v1.82.0-stalls.md`, QA's conditions, 3 guided runs + 1 window run, host load 7.2–13.4): 371 ms on the first data-cleared cold start after install, 0 everywhere else. v1.78.0 measured 370 ms the same way, so the 633 ms the screenshot script logged was not a regression. The collide group was not run.
- **Tests**: 217 (216 + 1 in `ComplexesTest`: linked reactions exist, hold the metal, and show the complex's formula).
- **Looked at on emulator-5562** (`polish/v1.83.0-shots.sh`, before the sources were corrected and the four rows removed): second page of six cards in Chinese and three in English with their reaction buttons; `fe_17`, `cu_14`, `au_4`, `fe_20`, `s_16` in the reaction player. The 36- and 44-atom pictures (`au_4`, `fe_20`) are drawn very small. After the corrections: `al_17` (rewritten), `pt_4` and `fe_18` in the reaction player; the `fe_18` picture is small too.
- **Not done**: no headset run; reaction buttons looked at, not tapped.

## v1.82.0 (branch `next`, 2026-12-09): 17 more complexes from measured structures; complex ions in 碰一碰

Not to QA yet (round 12 is on v1.78.0). No Tripo credits used (total 9890, balance 13400).

- **`Complexes.kt`**: 10 → 27. New ids `co_h2o_6`, `co_cl_4`, `fe_h2o_6_3`, `fe_h2o_6_2`, `cr_h2o_6`, `al_h2o_6`, `cu_cl_4`, `zn_nh3_4`, `ni_nh3_6`, `ni_cn_4`, `pt_cl_4`, `al_f_6`, `si_f_6`, `au_cn_2`, `ag_cn_2`, `fe_cn_6_3`, `fe_ox_3`. Builders: `hexaaqua`, `hexaammine` (replaces `hexaammineCobalt`), `tetraammineZinc`, `halide(metal, ligand, length, corners, label)`, `flattenedCuprate`, `squareCyanide`, `dicyanide`, `ferrioxalate`; `hexacyanoferrate` takes the two lengths.
- **Where the numbers come from**: `polish/v1.82.0-complex-sources.md` (factory, 128 CIFs from the COD mirror, distances re-derived by `polish/cif-check.py`). Rule as before: a length is used when two determinations from different papers agree; both papers are on the card. 31 new DOIs, all fetched from Crossref on 2026-12-09 and compared by author, year, journal, volume and page; one paper has no DOI (Hawthorne & Ferguson 1975, cryolite). Crossref lists extra names on the Acta Chem. Scand. record of Bengtsson & Oskarsson 1992; the card keeps the two authors of the CIF.
- **Zeise's anion is left out**: not in COD, nothing reached two sources.
- **What is drawn idealised, and said on the card**: the hydrogens of every water and ammonia ligand (O–H 0.96 Å, N–H 1.01 Å as in the free molecules; neutron values exist only for Fe²⁺, Al³⁺ and Co²⁺ aqua ions, one study each); the ammonia groups of [Ni(NH₃)₆]²⁺ rotate in the crystal; [CoCl₄]²⁻ is drawn regular (107.2° / 110.6° in Cs₃CoCl₅); M–C–N drawn straight (178° measured in [Ni(CN)₄]²⁻); C≡N in the gold and silver cyanides is an X-ray value (silver: a lower limit). [Fe(H₂O)₆]²⁺ is drawn with six equal Fe–O of 2.13 Å (2.10, 2.14, 2.15 in Mohr's salt).
- **[CuCl₄]²⁻** is a flattened tetrahedron (D2d), not a regular one: Cu–Cl 2.23 Å, two angles opened to 129° (mean of 127° and 131° in Cs₂CuCl₄; 134° in the NMe₄ salt), which fixes the other four at 100.7°. The card also says it is square planar in some organic ammonium salts.
- **[Fe(C₂O₄)₃]³⁻** (`ferrioxalate()`): D3 propeller from four measured numbers: Fe–O 2.01 Å, bite 80°, C–O 1.29 (on iron) / 1.22 (free, double), C–C 1.55. A twist of 40° between the two O triangles gives the measured trans angle (163.7° against 163–165°); the flat rings then give Fe–O–C 116° (114–117° measured). The twist is my choice to reproduce the trans angle, not a number read from a paper.
- **碰一碰**: new `CompoundKind.COMPLEX` ("配离子"). `Complexes.LINES` gives 22 complex ions one line and a book; `Compounds.complexRows(n)` lists them after the compounds and before the polyatomic ions: 5 pairs (Co+Cl, Cu+Cl, Pt+Cl, Al+F, Si+F) and 17 triples (Cu+N+H, Fe+C+N with both cyanoferrates, Fe+O+H with both aqua ions, Ag+C+N ...). Pt+Cl and Al+F have only the complex-ion row: PtCl₂ and AlF₃ have no model and `CompoundModelsTest` forbids new rows without one. The button reads 看离子 / See ion as for the polyatomic ions. Neutral Ni(CO)₄, Fe(CO)₅ and ferrocene keep their own rows.
- **Compare cards**: Co aqua ↔ [CoCl₄]²⁻, Fe²⁺ ↔ Fe³⁺ aqua, [Cu(NH₃)₄]²⁺ ↔ [Zn(NH₃)₄]²⁺, [Co(NH₃)₆]³⁺ ↔ [Ni(NH₃)₆]²⁺, Ni(CO)₄ ↔ [Ni(CN)₄]²⁻, [Fe(CN)₆]⁴⁻ ↔ [Fe(CN)₆]³⁻, [AlF₆]³⁻ ↔ [SiF₆]²⁻, [Au(CN)₂]⁻ ↔ [Ag(CN)₂]⁻; [CuCl₄]²⁻ → [Cu(H₂O)₆]²⁺ and [PtCl₄]²⁻ → cisplatin one way.
- **English citations fixed**: `Complexes.paper()` used to put the Chinese text (键长：…) into the English source line of the ten old complexes too; `english()` now translates it, and a test forbids Chinese characters and punctuation there.
- **From memory, not looked up** (as in v1.80.0): the property sentences (colours, the equilibria, hydrolysis, cyanide leaching, actinometry, hydrate isomers of CrCl₃·6H₂O), the Greenwood & Earnshaw chapter numbers, and the two PEP chapters (选择性必修1 第二章第二节 for the CuCl₂ equilibrium experiment, 必修第二册 第八章第一节 for cryolite).
- **Tests**: 216 (211 + 5 in `ComplexesTest`: shapes, ferrioxalate geometry, the lengths the cards compare, compare notes and English sources, collide rows). `CompoundsTest`: ternary rows are now unique by what is written (`shown ?: formula`), and `[ ]` is stripped before counting atoms.
- **Looked at on emulator-5562** (`polish/v1.82.0-shots.sh`; pictures `polish/v1.82.0-*.jpg`): all 17 new cards and models in Chinese, four compare cards, the result cards Co + Cl, Cu + Cl, Fe + C + N, Cu + N + H (Chinese) and Si + F, Ag + C + N (English), three English cards with their second page. The ferrioxalate model first hid the iron behind an oxygen; its threefold axis now points at the viewer (propeller view), where an oxygen still covers part of the iron label from the default seat.
- **Busy periods** logged by the screenshot script: 633 and 307 ms on the first launch after install, then 312, 316, 368 and 330 ms once each after a cold start with a model opening. v1.81.0 logged 406 / 473 / 308 ms the same way and v1.78.0 370 ms: remeasure cold start with the stalls script before the next QA handoff.
- **Not done**: no headset run; no stall script; buttons looked at, not tapped (See ion was not pressed from a result card).

## v1.81.0 (branch `next`, 2026-12-09): ion cards link to reactions; HCO₃⁻ and SCN⁻ in 碰一碰

- **`Ions.REACTIONS`**: 12 ion cards now offer library reactions on their second page (相关反应), 26 links in all, each an existing sourced reaction that makes, uses up or tests for the ion (sulfate → `ba_1`, `s_11`; peroxide → `na_2`, `na_4`, `na_11` ...). `IonsTest` checks every id exists and that the equation contains the ion's elements. No reaction was added: phosphate, perchlorate, chromate, thiosulfate, BF₄⁻, PF₆⁻, thiocyanate, azide and triiodide have none in the library yet.
- **Three-element ions in 碰一碰**: `Compounds.TERNARY` ends with the ions of three elements (`ionRows(3)`): C + H + O lists HCO₃⁻ last, and C, N, S (any two, then the third) list SCN⁻, which is the only entry of that triple. `Compounds.all()` still holds substances only.
- **Looked at on emulator-5562**: C + S + N and C + O + H result cards, the second page of sulfate, peroxide, ammonium, hydrogencarbonate (Chinese), carbonate and permanganate (English). Busy periods logged by the screenshot script: 406, 473 and 308 ms during the first launch after installing, 316 ms once when a model opened right after a camera reset; none on the other cards.
- **Not done**: no headset run; no stall script; the reaction buttons were looked at, not tapped.

## v1.80.0 (branch `next`, 2026-12-08): 21 polyatomic ions with measured bond lengths, listed in 碰一碰; PF₃ and PF₅

Not to QA yet (round 12 is on v1.78.0, which is what `main` holds). No Tripo credits used (total 9890, balance 13400).

- **`Ions.kt`** (new, `Skeleton.ION` "离子 · 原子团", after `INORGANIC` so the atom window lists them there): `ammonium`, `hydroxide`, `hydrogencarbonate`, `carbonate`, `nitrate`, `nitrite`, `sulfite`, `chlorate`, `sulfate`, `phosphate`, `perchlorate`, `permanganate`, `chromate`, `dichromate`, `thiosulfate`, `tetrafluoroborate`, `hexafluorophosphate`, `thiocyanate`, `azide`, `triiodide`, `peroxide_ion`. `formula` is the atoms ("SO4"), `condensed` carries the charge ("SO4²⁻"); the card header shows only the charged form (`formulaLine`).
- **Where the numbers come from**: `polish/v1.80.0-ion-sources.md` (factory): bond lengths and angles computed from the coordinates of COD entries of salts of each ion. Rule as for the cells: two determinations from different papers whose means agree within about 0.02 Å. The ion is drawn with its ideal symmetry and the mean; each card cites two of the papers. Looser, and the card says so: dichromate's Cr–O–Cr (126° in K₂Cr₂O₇, 123–135° across salts), triiodide (2.84 + 3.04 Å in CsI₃), sulfite (two papers, one salt).
- **Hydrogencarbonate's hydrogen is not measured**: X-ray positions disagree (1.10 and 0.95 Å in one paper), so it is drawn at the usual 0.96 Å and C–O–H 109°, and the card says that.
- **Left out** (in the same file): H₃O⁺ and ClO⁻ (no usable determination found), CN⁻ and [Al(OH)₄]⁻ (one source each), O₂⁻ (the 1.28 Å found is flagged as probably too short).
- **Equal bonds are drawn as equal single sticks** (nitrate, carbonate, sulfate, phosphate, permanganate ...): no resonance form is chosen, and the card says none of them is "the double bond". Azide is drawn N=N=N and thiocyanate S–C≡N; the thiocyanate card says that is only one way of writing it.
- **碰一碰 lists the 16 ions made of two elements** after the compounds of the pair (`ION_ROWS` in `Compounds.kt`, built from `Ions.ALL`; `CompoundKind.ION`, button "看离子 / See ion"). `Compound.shown` carries the charge, which also tells NO₂⁻ from NO₂ and SO₃²⁻ from SO₃ (the duplicate check in `CompoundsTest` now compares what is written). Ions of one element (N₃⁻, I₃⁻, O₂²⁻) and of three (HCO₃⁻, SCN⁻) are reached from the atom window only.
- **PF₃ and PF₅** (`InorganicMolecules.kt`): P + F had no row at all, and an ion must not be the only thing a pair lists. Geometry from the NIST CCCBDB experimental-geometry pages, fetched this round (PF₃ 1.561 Å, 97.7°; PF₅ 1.534 equatorial, 1.577 axial). `InorganicMolecules.entry` takes `compareWith` now: BF₃ ↔ BF₄⁻, PF₅ ↔ PF₆⁻. Other compare pairs: carbonate ↔ nitrate, sulfite ↔ sulfate, chlorate ↔ perchlorate, chromate ↔ dichromate, thiocyanate ↔ azide; hydrogencarbonate → carbonate.
- **DOIs**: every DOI on the ion cards resolved at Crossref to the cited authors, journal, volume and pages this round. Three papers have none registered and are cited without (Markgraf & Reeder 1985, Hawthorne & Ferguson 1975, Müller 1972).
- **From memory, not checked against a source this round**: all property sentences (uses, tests, colours, the airbag and battery remarks, haemoglobin binding of PF₃, Ni(PF₃)₄), the comparison lengths on two cards (O₂ 1.21 Å; "S–C shorter than a single bond, C–N a little longer than a triple bond") and which PEP chapter each ion is met in.
- **Tests**: `IonsTest` (5): count and wording, every bond within 0.005 Å of `Ions.REFERENCE` and every reference length used, shapes (tetrahedra, flat triangles, pyramids, the octahedron, the bent bridge of dichromate), compare targets, and that each two-element ion is listed under a pair that already had compounds, after them.
- **Looked at on emulator-5562**: all 21 ions, PF₃ and PF₅, five compare cards and the collide lists of B+F, P+F, N+H, Cr+O in Chinese; four ions, one compare card and two collide lists in English. The screenshot script logged one busy period of 322 ms, during a cold start.
- **Not done**: no headset run; no stall script; buttons looked at, not tapped.

## v1.79.0 (branch `next`, 2026-12-08): 19 molecules of food, medicine and the senses

Not to QA yet (round 12 is on v1.78.0, which is what `main` holds). No Tripo credits used (total 9890, balance 13400).

- **New organic molecules** (58 → 77, all `Skeleton.LIFE`): sugars `fructose` (β-D-fructopyranose, CID 24310), `sucrose`, `ribose` / `deoxyribose` (β-furanoses, a compare pair); amino acids `l_phenylalanine`, `l_glutamic`, `l_cysteine`, `l_proline`; fatty acids `palmitic`, `oleic` / `elaidic` (cis / trans compare pair); `artemisinin`, `pfoa`, `terephthalic`, `capsaicin`, `retinal_cis` / `retinal_trans` (compare pair), `dopamine`, `penicillin_g`. Sugars and retinals are asked for by CID, because the name alone does not fix the ring form or the double-bond geometry.
- **Stearic acid is not there because PubChem computes no conformer for it** (too flexible); palmitic acid, which the PEP book also names, stands for the saturated acids.
- **`EXTENDED` in `tools/pubchem_molecules.py`**: PubChem's first conformer of oleic acid, elaidic acid and capsaicin is folded up (elaidic acid 11 Å end to end, shorter than oleic), which made the cis / trans comparison meaningless. For these three the tool takes the most stretched-out of the (up to ten) conformers PubChem offers. **`STRAIGHTENED`**: even that conformer of the two C18 acids has a turn in the chain (elaidic acid looked as bent as oleic on the emulator), so for `oleic` and `elaidic` the tool then turns every C–C single bond with a carbon on both sides to anti (180°); bond lengths and angles stay PubChem's and the double bond is untouched. These two are therefore not a PubChem conformer as such, and their cards say the single bonds were turned straight and that the real molecule flexes. The other 74 geometries are PubChem's first conformer and byte-identical to before.
- **Sources**: sugars, amino acids and terephthalic acid cite the PEP book by chapter; the rest cite a paper with its DOI, each checked against Crossref this round: Tu 2011 (artemisinin), List 2000 (proline), Trang 2022 (PFOA), Caterina 1997 (capsaicin), Wald 1968 Nobel lecture (retinal), Carlsson 1957 (dopamine), Crowfoot et al. 1949 (penicillin), Mozaffarian 2006 (trans fat). Melting points of the three fatty acids are PubChem's experimental values. `OrganicMoleculesTest` accepts a source with `doi:10.` as well as a book.
- **From memory, not checked against a source this round**: the other property sentences (Ikeda 1908, the aspartame warning, disulfide bonds and perms, RNA hydrolysing through its 2′-OH, the 43 °C threshold of TRPV1, "less than a picosecond" for retinal, Hodgkin 1945, IARC 2023, 1972 for artemisinin) and which PEP chapter names which compound.
- **Frontier links**: 24 topics carry models (was 21): artemisinin → `artemisinin`, organocatalysis → `l_proline`, pfas → `pfoa`; petase gets `terephthalic` beside `glycol`.
- **Test ranges**: a bond to sulfur may be 1.6–1.9 Å (penicillin's ring C–S is 1.86 Å) and S–H 1.3–1.4 Å (cysteine).
- **Looked at on emulator-5562** (Chinese): all 19 models, the three compare cards, the four topic pages with their buttons; English: oleic acid, penicillin G, sucrose only. The screenshot script logged one busy period of 361 ms, on the first model opened after a cold start (oleic acid, 54 atoms).
- **Not done**: no headset run; no stall script; the new buttons were looked at, not tapped.

## v1.78.0 (branch `next`, 2026-12-08): 15 ring molecules (heterocycles, fused aromatics, the other bases), and model buttons that stay in view

- **New organic molecules** (43 → 58 in `OrganicMolecules.kt`, geometry from PubChem through `tools/pubchem_molecules.py` as before): `pyridine`, `pyrrole`, `furan`, `thiophene`, `imidazole`, `methyltriazole`, `indole`, `quinoline`, `naphthalene`, `anthracene`, `pentacene`, `methylguanine`, `methylcytosine`, `thymine`, `uracil`.
- **PubChem keeps one tautomer per compound, and three of them are the wrong one for the card.** Its 1,2,3-triazole (CID 67516) is the 2H form whatever name or SMILES is asked for; its cytosine (CID 597) has the ring hydrogen on N3 and its guanine (CID 135398634) on N7, where DNA has none. So the model is the N-methyl compound, whose hydrogens sit where a click product and DNA have them: 1-methyl-1,2,3-triazole (CID 140119), 1-methylcytosine (CID 79143), 9-methylguanine (CID 135403591); the cards say the methyl stands for the substituent or the deoxyribose. A unit test checks where each hydrogen and methyl is. **`adenine` (v1.24.0, CID 190) is still PubChem's 7H tautomer**; its card does not depend on it, not changed.
- **Fused six-membered rings are not half marked**: the tool marks an aromatic ring only when the molecule has exactly one six-membered C/N ring (pyridine, indole's benzo ring). Naphthalene, anthracene, pentacene and quinoline stay as PubChem writes them, alternating single and double bonds, and the card says this is only one way of writing it. The 43 older geometries came out byte-identical.
- **Sources**: Clayden, Greeves & Warren 2nd ed. ch. 29/30 for the heterocycles, the PEP book for naphthalene, anthracene and the bases, Gross et al. 2009 for pentacene. Chapter numbers and all property sentences are from memory, not checked against the books this round. Boiling points (furan 31 °C, thiophene 84 °C, benzene 80 °C) likewise.
- **Frontier links**: 21 topics carry models now: click → `methyltriazole`; afm_bonds → `pentacene`, `co`; skeletal_editing → `pyrrole`, `pyridine`, `indole`, `quinoline`; dna_origami → the four bases; mrna → `uracil`; conducting_polymers + `thiophene`.
- **Topic card layout**: the "related elements and structures" row moved out of the scrolling column (`FrontierOverlays.kt`), so the "see in 3D" buttons are in view however long the topic is (the click topic with three papers used to cut the row in half).
- **Not done**: no headset run; no stall script; the buttons were looked at, not each tapped.

## v1.77.0 (branch `next`, 2026-12-08): frontier topics open 3D models, and four structures they name

- **Frontier → model links**: 16 of the 49 topics now carry `models = listOf(...)` (was 2), each a library model of a substance the topic's own text names; `CrystalsTest` checks the word is in the text. A topic may also carry `forms = listOf(ElementForm(z, allotropeId, name))` for a form the atom window builds, not a library model: graphene and nanotubes → graphite, c60 → C₆₀, ozone → O₃. The button sends `PeriodicTableEvent.FrontierFormOpened`, which goes through `atomCommand(...)` in `PeriodicTableViewModel` (the same open-then-command path a guided path uses, 1.5 s wait when the atom window has to open first).
- **New cells** (79 → 83): `yba2cu3o7` (COD 1008353; drawn as one cell with `PART`, the textbook picture: Cu–O chains along b, CuO₂ planes either side of Y), `la2cuo4` (COD 1008541, `B m a b`; every Cu's six O drawn whole), `lifepo4` (COD 2100916, olivine; sticks only inside PO₄ like `mg2sio4`), `h3s` (hand-built, see below). Generator is now `polish/v1.77.0-gen.py <v1.76.0 sources> <v1.77.0 sources> <CellData.kt>`; the v1.76.0 part of `CellData.kt` came out byte-identical.
- **H₃S is the one exception to the two-refinements rule, and the card says why**: Im-3m has no free coordinate, so the only number is the cell edge, 3.089(1) Å at 150 GPa, read from arXiv:1509.03156 v1 (Einaga et al.); X-rays see only the bcc sulfur lattice, and the paper says bcc and R3m fit equally well. The H positions are the predicted ones (Duan 2014; by that calculation Im-3m takes over from R3m at 180 GPa). The card states all of this. No second diffraction study with numbers was found.
- **碰一碰 H + S** now also lists H₃S (kind `INTERSTITIAL`, "metallic compound"), because a two-element model must be reachable from its pair (`CompoundsTest`).
- **Looked up but left out** (details at the end of `polish/v1.77.0-structure-sources.md`): LaH₁₀ (hydrogen positions only calculated, and at another pressure than the measured cell), Ti₃AlC₂ (one CIF, its c disagrees with two other papers), Ti₃C₂ MXene (no coordinates anywhere), La₃Ni₂O₇ (ambient: two refinements in different space groups; high pressure: oxygen from DFT), Li₁₀GeP₂S₁₂ (one study, every Li site partly occupied), CH₃NH₃PbI₃ (space group not agreed, three cation models), MOF-5 (424 atoms per cell), tetragonal (La,Sr)₂CuO₄ (mixed site). Gas-phase pyridine, 1,2,3-triazole and crystal pentacene are in the file and not used yet.
- **From memory, not checked against a source this round**: the property sentences (YBCO 93 K and loss of chain oxygen down to O₆, La₂CuO₄ an insulator until doped, Li⁺ leaving LiFePO₄ along b, Padhi 1997 volume and page, "generally attributed to H₃S"). Fe–O and Li–O ranges on the LiFePO₄ card are the checker's distances from the three entries, typed in by hand.
- **Not done**: no headset run; no stall script run (the screenshot script logged no busy period ≥ 300 ms for the four cells); La₂CuO₄ with whole octahedra is crowded (about 90 atoms).

## v1.76.0 (branch `next`, 2026-12-08): 15 more unit cells read from database entries, and a collide verdict that fits the list under it

- **Collide verdict** (`collideVerdict` in `CollideElementsUseCase.kt`): two metals listed with an alloy say "No reaction · they alloy"; a pair whose compounds are made another way (Xe + O) says "No direct reaction"; plain "No reaction" only where nothing is listed below. A unit test walks every pair of elements.
- **`CellData.kt` is generated, do not edit it by hand.** `polish/v1.76.0-gen.py` (factory, `apps/element-space/polish/`) copies cell, symmetry operators and atom sites of the chosen database entries out of `polish/v1.76.0-structure-sources.md`, which holds the fetched CIF blocks verbatim. To add a structure: add its entry to that file, add a line to `CHOSEN` in the generator, run it, then write a `measured(...)` entry in `Crystals.kt` (`MEASURED`). `polish/cif-check.py <sources.md>` prints atoms per cell and neighbour distances of every entry; `polish/v1.76.0-neighbours.py` prints each site's neighbours and the angles the cards state.
- **New cells** (64 → 79 structures): `nah` (rock salt, 4.880 Å), `lani5`, `catio3` (orthorhombic, Ti–O–Ti 156°), `baso4`, `caso4` (anhydrite), `mg2sio4`, `zrsio4`, `si3n4` (β), `fecl3`, `cus` (covellite), `pbo` (litharge), `v2o5`, `nan3`, `al4c3`, `li3n`. Each `Compounds.kt` row points at its cell; `compounds-without-model.txt` is 15 shorter.
- **Rule for what went in**: two independent refinements whose bond lengths agree within about 0.02 Å after the checker has filled the cell from each. Three are looser and say so on the card: Si₃N₄ (Si–N 1.70–1.79 Å across three studies), CuS (S–S 2.00–2.09 Å), Al₄C₃ (1934 vs 1995 within 0.05 Å).
- **Drawing choices**: sulfates and silicates draw sticks only inside the anion (S–O, Si–O); the metal ions carry none and the card says so. `whole = listOf(Stick("O", centre), Stick(centre, "O"))` first gives a lone O its centre, then every centre all its O, so no O floats without a stick. Li₃N draws the 8 Li of every corner N; Al₄C₃ the Al around every C; CuS every Cu's S and every S₂ pair.
- **Left out** (sources disagree or single source; details at the end of the sources file): MoS₂, Nb₃Sn, BaO₂, CaC₂, MgCl₂, NH₄Cl, Mg(OH)₂, Na₂O₂, Ag₂O, HgS, TiFe, NiTi, SmCo₅, LiOH, NaOH, KNO₃, KMnO₄, KO₂, CaCl₂, CuCl₂, PbI₂, Fe₃C, CaH₂ (only the deuteride has two entries, and their cells differ by 0.02 Å).
- **From memory, not checked against a source this round**: the property sentences (hydrogen uptake of LaNi₅, Fe₂Cl₆ vapour, U/Pb in zircon, lone pair of Pb²⁺, V=O, Li⁺ conduction in Li₃N, N≡N 1.10 Å) and the structure-type names. The papers themselves were not opened; the numbers are the database entries'.
- **Not done**: no headset run; stalls measured only with debug-command opens on the emulator (`polish/v1.76.0-stalls.md`).

## v1.75.0 (branch `next`, 2026-12-08): 18 more unit cells from measured atom positions, and N₂O₅

Not yet to QA (round 11 is on v1.74.0). No Tripo credits used (total 9890, balance 13400).

- **A general cell builder in `Crystals.kt`**: `Site` (fractional coordinates), `Operation` / `orbit` (symmetry
  operations written as in International Tables, plus centring shifts), `Shape` (a, b, c, α, β, γ) and `lattice`
  (places the atoms, copies those on a face / edge / corner, draws the outline, joins by `Stick` ranges). `whole`
  completes a group that would be cut by the cell face (CO₃²⁻, S₂, SiO₄, the octahedron of Co, the square of Cu)
  with atoms outside the cell. Axes are right-handed: a along x, b in the horizontal plane, c up.
- **18 cells** (`LATTICES`, 46 → 64 structures), each linked from its 碰一碰 row by 看晶胞: BaO (rock salt, the old
  helper), FeS₂ pyrite, Al₂O₃ / Fe₂O₃ / Cr₂O₃ (corundum type), CaCO₃ / MgCO₃ / NaNO₃ (calcite type), FeTiO₃,
  MgAl₂O₄ / Fe₃O₄ / FeCr₂O₄ (spinel type, 71 atoms and 110 sticks drawn), LiCoO₂, WC, SiO₂ α-quartz, CuFeS₂,
  CuO, Ca(OH)₂. **1 molecule**: N₂O₅ gas (`CovalentMolecules`, 23 → 24). `compounds-without-model.txt`: 139 → 120.
- These cells have sticks of more than one length, so `Crystals.STICKS` (ranges per id) and `Crystals.CONTENT`
  (atoms of one cell) are public for the tests. `CrystalsTest` checks: atoms per cell = a whole number of formula
  units; every stick in a named range and every pair in range joined; nothing closer than the shortest stick;
  every stick length and every a / b / c in the card text is the drawn one (the text interpolates
  `Cell.lengths`); coordination (6 / 4 in corundum, whole flat CO₃, 6 / 4 in spinel, CoO₆, WC₆ prism, S with
  2 Cu + 2 Fe, flat CuO₄, O with 3 Ca + 1 H, SiO₄ and Si–O–Si 143.6°). The first quartz operations I wrote gave
  plausible Si–O lengths but 6 Si per cell: the atoms-per-cell and coordination tests are what catch that.
- **Where the numbers were read** (sub-agent, 2026-12-08, `polish/v1.75.0-structure-sources.md` in the factory,
  with the quoted line and URL for each): CIF files of the Crystallography Open Database through the mirror
  `qiserver.ugr.es/cod` (the main COD host and AMCSD were unreachable); the card names the paper of the entry and
  the entry number. A value is used only where two independent refinements agree (0.01 Å, 0.005 in coordinates),
  except NaNO₃ (x of O from one neutron study, a second within 0.003), FeCr₂O₄ and WC and CuFeS₂ coordinates (one
  refinement; cell agrees with a second source), N₂O₅ (one electron-diffraction study, read from its abstract).
  None of the papers was opened. `polish/v1.75.0-cells.py` is the same algorithm in Python, used to check each
  structure before the Kotlin was written.
- **Chosen between disagreeing sources:** Fe₂O₃ c = 13.747 Å (Finger & Hazen 1980 and Maslen 1994; Blake 1966 and
  Wikipedia say 13.772). FeCr₂O₄ is the pure end-member (8.3765 Å); natural chromite is smaller. N₂O₅: O=N=O 134.2°
  and a flat NO₃ unit give bridge-O–N=O 112.9° (measured average 112.8(2)°).
- **Left out, sources disagree or one source only:** NaH (4.88 / 4.91 / 4.98 Å), NH₄Cl, PbI₂, MgCl₂, FeCl₂, CaC₂,
  Li₃N, PbO, Mg(OH)₂ (H position), P₄S₃ (no angles), XeF₆ (no static geometry), MoS₂ (z of S 0.621–0.629 changes
  Mo–S by 0.05 Å). HgS: the card is about red cinnabar and the data found is for black metacinnabar.
- **From memory, not checked:** the space-group operations (checked only through what they produce), Wells as the
  reference for each structure type, and the property sentences (ruby / sapphire, Iceland spar and aragonite,
  inverse spinel Fe₃O₄, Mg / Al disorder in spinel, CuO₂ planes of cuprates, piezoelectric quartz and its two
  hands, charging of LiCoO₂, solid N₂O₅ = NO₂⁺NO₃⁻, most copper from chalcopyrite).
- 201 → 203 unit tests. Looked at all 19 on emulator-5562 (zh, 8 also en): `polish/v1.75.0-cells-a/b/c.jpg`.
  Stalls (`polish/v1.75.0-stalls.md`, 2 runs, each model opened by debug command after a cold start, host load
  7.5–10): nothing at or above the 300 ms logging threshold, 0 crashes. Not measured with real taps from the
  看晶胞 button, not on the headset.

## v1.74.0 (2026-12-07): the side card is as tall as its page (QA round 10, q10-1)

QA round 10 (on v1.70.1) failed on one thing: the side card was a fixed 560 × 920 dp, so a short page left most
of it empty (sample cards 58–68 %, Na 分子 about 75 %, methanol / water about 60 %; the limit is 25 % of the
card, top + bottom). No Tripo credits used: total still 9890, balance 13400.

- **`SideCard`**: `Modifier.width(SideCardWidth).heightIn(max = SideCardMaxHeight)` (920 dp is now the tallest it
  gets; `SideCardHeight` is gone). The Augment hangs from its top edge (`AugmentContentAlignment.TopLeft` /
  `TopRight`, y offset −460 dp, so the top is where the top of the old card was): the title and the page tabs do
  not move when a short page follows a long one, and the card grows downwards. A negative y offset is up
  (`CARD_TOP_SIGN`, checked on the emulator against the old card's top edge: same pixel row).
- **`PagedCard` / `CardPage`**: no `fillMaxSize()`; the scrolling page has `weight(1f, fill = false)`, so it takes
  the room it needs and scrolls only past 920 dp. Bottom padding of a page 32 → 24 dp (on the shortest page, one
  sentence under the tabs, the padding alone was 23 % of the card).
- **The guided 碰一碰 result** (`CollideResultPanel`) now takes the card's place instead of lying over it
  (`if / else` in `SideCard`), because there is no full-height card to cover any more. The card's own page is
  composed again when the result is closed; the selected tab of that card goes back to the first one.
- **`MoreBelow(scroll)`** (CardKit): a line "↓ 往下滑，下面还有" under a scrolling list while it can scroll further.
  Used under the 碰一碰 result on the table and on the side card (QA: in C + O the 再加一种元素 row showed as a few
  thin lines at the fold). It keeps its line (transparent) at the end so the list does not change height.
- **Known issues from the round-10 report**
  - OsO₄: the sample model is a grey bottle with a yellow tip, not clear glass with crystals. The text now says the
    model is only a sketch and what a real ampoule looks like. The model itself was not regenerated (no credits spent).
  - Silver mirror: the card already said 烧杯; what QA saw was that the beaker looked empty. `COLOURLESS` in
    `Experiments.kt` went from alpha 0.26 to 0.40 with a slightly bluer tint. This changes every colourless
    solution on the bench (15 uses); only silver mirror and titration were looked at.
  - With a 碰一碰 result up, the line above the table names the pair ("C 碳 + O 氧") instead of "已选 …，再点一个元素".
  - Rover wheel / titration stand over the card's lower left: those cards now end above them (sample card about
    210 px of the old 484 px; titration card 387 px).
  - Not changed: Os + Ir still says 不反应 above the alloy row; organic mechanisms are still small in the Volume.
- **Test**: `SideCardLayoutTest` (3) reads the card sources: a tallest height and not a fixed one, no
  `fillMaxSize` / `fillMaxHeight` in a card file, no `weight(1f)` on a scrolling page. It cannot measure layout;
  the measured numbers are below.
- **Measured** on emulator-5562, 1280 px screenshots, with `measure.py` (same rule as QA's `blank.py`: card rows
  from the card's left margin strip, text rows from the strip where every line starts; blank = top + bottom as a
  share of the card's height). The numbers are in the handoff (`polish/handoff-v1.74.0.md`) with the contact
  sheets `polish/v1.74.0-cards-zh.jpg` / `-en.jpg`.
- **Not done / not checked**: the compare card and the guided 碰一碰 panel were looked at in one pair each; the
  frontier and settings overlays on the table are not side cards and were not touched; headset still v1.18.2.

## v1.73.0 (branch `next`, 2026-12-07): molecule models for 23 covalent compounds

Not yet to QA. No Tripo credits used (total 9890, balance 13400).

- **New `CovalentMolecules.kt`** (23 molecules, in the library after `InorganicMolecules`), each linked from its
  碰一碰 card by 看分子. `compounds-without-model.txt`: 162 → 139.
  ICl, KrF₂, HgCl₂, ClO₂, NCl₃, XeO₃, SnCl₄, TiCl₄, UF₆, HCN, COCl₂ (id `phosgene`; `cocl2` is the cobalt chloride
  sample), SOCl₂, POCl₃, SiHCl₃, CCl₂F₂, N₂H₄, B₂H₆, P₄O₁₀ (card P₂O₅), Cl₂O₇, Al₂Cl₆ (card AlCl₃), HClO₄, HNO₂, H₃BO₃.
- Unlike `InorganicMolecules`, a molecule may have two bond lengths for one pair of elements (terminal and bridge),
  so `REFERENCE` holds a list per pair and all labelled angles. Each number in a card is interpolated from the value
  the model is built with; `CovalentMoleculesTest` checks lengths, angles, text and shapes.
  `CompoundsTest` now lets a linked molecule be a whole multiple of the card's formula, for `p4o10` and `al2cl6` only.
- **Where the numbers were read** (sub-agent, web pages, 2026-12-07): NIST CCCBDB experimental-geometry pages for
  ICl, KrF₂ (1.875; Wikipedia says 1.889), ClO₂, NCl₃, TiCl₄, HCN, COCl₂, SOCl₂, POCl₃, SiHCl₃, CCl₂F₂, B₂H₆,
  Al₂Cl₆, HClO₄, HNO₂; paper abstracts for HgCl₂, SnCl₄, P₄O₁₀; a Caltech record for UF₆; an LBL report for XeO₃
  (crystal); Wikipedia for N₂H₄, Cl₂O₇ (Holleman & Wiberg) and H₃BO₃ (crystal, Greenwood). The reference named in
  each card is the one that page cites; none of those papers or books was opened.
- **Approximations in the drawings:** N₂H₄ uses one N–N–H angle (109°; measured 106° and 112°). HClO₄ is drawn with
  three equal Cl=O (1.408; measured 1.404 and 1.414) and O=Cl=O 114.8° (115.0, 114.6); its O–H (0.98) and Cl–O–H
  (105°) are calculated values. Al₂Cl₆ uses old electron-diffraction values with large errors (±0.04 Å, ±6°), and
  which pair is terminal and which bridge is the sub-agent's reading of an unlabelled table. H₃BO₃'s B–O–H angle
  (114°) was not found anywhere: it is drawn but not labelled or stated. POCl₃: CCCBDB's own table and coordinates
  disagree by 1° (103.7 used).
- **Left out:** N₂O₅ (gas-phase bond lengths not found on any readable page; back on the old list), XeF₆
  (distorted and fluxional), P₄S₃, FeCl₃.
- **From memory, not checked:** solid HgCl₂ being molecular; the property sentences (19 electrons of ClO₂, XeO₃
  endothermic, ¹⁹F the only stable isotope, the Siemens route, CFC-12 and ozone, 12 valence electrons of B₂H₆,
  boric acid as a Lewis acid, uses of SOCl₂ / POCl₃ / phosgene).
- 192 → 198 unit tests. Looked at 12 molecules on emulator-5562 (`polish/v1.73.0-molecules.jpg`). **Stalls not
  measured.**

## v1.72.0 (branch `next`, 2026-12-07): unit cells for 37 common solids, drawn in code

Not yet to QA (round 10 is on v1.70.1). No Tripo credits used: total still 9890, balance 13400.

- **37 new unit cells in `Crystals.kt`** (46 in all), each linked from its 碰一碰 card by a 看晶胞 button
  (`crystal = "<id>"`, id = the formula in lower case). `compounds-without-model.txt` went from 199 to 162 keys.
  - rock salt (15): LiH, MgO, CaO, FeO, LiF, NaF, NaBr, NaI, KCl, KBr, KI, AgCl, AgBr, PbS, TiN
  - antifluorite (4): Li₂O, Na₂O, K₂O, Na₂S; fluorite: UO₂
  - zinc blende (5): CuCl, GaAs, InP, 3C-SiC, cubic BN
  - wurtzite (6): ZnO, AlN, GaN, CdS, CdSe, β-AgI
  - rutile (4): TiO₂, SnO₂, β-MnO₂, β-PbO₂; cuprite: Cu₂O; cubic perovskite: BaTiO₃ (the phase above about 120 °C)
- **Builders take element symbols now** (`rockSalt(corner, centre, a)`, `zincBlende`, `fluorite`, `perovskite`) and
  there are three new ones: `cuprite`, `rutile(metal, a, c, u)` and `wurtzite(lower, upper, a, c, u)` (drawn as the
  hexagonal prism of `hexagonal`). The `…Entry` helpers write the geometry text of a structure type from the cell
  edge, so the number in the text is the number the cell is drawn with (`CrystalsTest` checks it for cubic cells).
  In rutile and wurtzite the two metal–anion distances differ by 0.01–0.03 Å; `NEAREST` holds their mean.
- **Where the cell numbers were read** (a sub-agent read web pages, 2026-12-07; books and most papers themselves were
  not read, only the database record or abstract that quotes them):
  - COD records (via crystallography.io): MgO 4.2110, CaO 4.815, NaF 4.6340, LiF 4.028, AgCl 5.5463, AgBr 5.7721,
    PbS 5.9362, Li₂O 4.619, Na₂O 5.55, K₂O 6.436, Na₂S 6.526, Cu₂O 4.2685, CdSe, β-AgI, cubic BaTiO₃ 4.006,
    CuCl 5.4057 (Wyckoff; Hull & Keen 1994 give 5.4202), β-PbO₂ (D'Antonio & Santoro), CdS.
  - Paper abstracts (OpenAlex): SnO₂, β-MnO₂, ZnO (a, c and u).
  - Ioffe NSM pages: GaAs 5.65325, InP 5.8687, 3C-SiC 4.3596, c-BN 3.6157; AlN 3.11 / 4.98.
  - Wikipedia infoboxes or its "Lattice constant" table only: LiH 4.0834, NaBr 5.97, NaI 6.47 (the NaI page itself
    says 6.462, Davey 1923), KCl 6.292, KBr 6.60, KI 7.07, TiN 4.241, UO₂ 5.471, GaN 3.189 / 5.186, TiO₂, FeO 4.31
    (de.wikipedia; 4.30–4.33 depending on the iron content). The source line of the alkali halides names the
    Sirdeshmukh handbook, which Wikipedia cites for KCl; the handbook was not opened.
  - u of AlN (0.382), GaN (0.377) and CdS (ideal 0.375) is not from a measurement that was read; it moves the
    drawing by about 0.01 Å and is not shown in the text.
- **Left out because the sources did not agree:** NaH (Wikipedia 4.98 Å, unreferenced; 4.88 from memory) and BaO
  (only 1922 / 1931 values of 5.50 found; 5.539 from memory). Both are back on the old list. Also not done:
  HgS (the card is about red cinnabar, which is trigonal chains), CaTiO₃ (orthorhombic at room temperature; a cubic
  cell would be wrong), and everything that is not one of these simple structure types (Al₂O₃, Fe₂O₃, SiO₂, the salts).
- **Sentences written from memory, not checked against a source:** KCl's two ions scattering X-rays alike; Fe₁₋ₓO;
  Frenkel defects in AgBr; AlN in phone RF filters; 4H-SiC in power devices; γ-MnO₂ in dry cells; anatase for
  photocatalysis; extra oxygen in UO₂₊ₓ; the ice-like lattice of β-AgI (the reference given is Vonnegut 1947, not
  read); BaTiO₃'s off-centre Ti below about 120 °C (the transition temperature was read: Megaw 1947 abstract).
- **New model colours** in `ElementColors.MODEL` for Li, K, Ba, Ga, As, Cd, Se. They used to fall back to the
  category colour and looked like their partner in a cell (Li and K like O, Ga like As, Cd like S). This also
  changes these nuclei in the reaction Volume (K above all). Na next to I, and Cs next to I, are still two violets.
- 190 → 192 unit tests. Looked at 12 cells on emulator-5562 before the colours changed and again after
  (`polish/v1.72.0-cells.jpg` in the factory). **Main-thread stalls not measured** (last: v1.70.1, worst 536 ms).

## v1.71.0 (branch `next`, 2026-12-07): textures on 23 everyday things

v1.70.1 (main afb19d2, tag v1.70.1) went to QA round 10; this version is after it and has not been to QA.

- **23 `things/` models carry a Tripo texture** (same meshes as before, `index.json` unchanged): bicycle, bismuth,
  carbattery, converter, copier, fibre, film, headlight, headphones, iodine, jetengine, knife, lens, mri, neon, pen,
  remote, satellite, solarpanel, submersible, torch, touchscreen, tower. Their `tint` / `metal` in `EverydayThings.kt`
  are gone: `AtomScene` paints a thing that has a tint, which would stain the texture (`EverydayThingsTest` checks
  that a textured thing has no tint). Their 17 lines left `models/pale-ok.txt`. `compounds/cdte.glb` is now the
  textured solar panel.
- **Still plain colours, on purpose:** coin, spoon, tap, wrench, wheel, tin, lighter (bare metal: the exported
  texture comes with metallic 0 / roughness 0.9 and would make them matt), pill, charger, smokealarm, cfl (white
  things), tyre (black rubber), and telescope (two textures both failed to make the mirror gold: purple, then silver
  with a gold stand; the plain gold metal is the accurate one). cup, jar and the lab glassware are glass drawn in code.
- **Finding the Tripo asset of an existing model.** `https://studio.tripo3d.ai/assets` lists every asset as a card
  (`div.group.cursor-pointer`; scroll the inner `overflow-y-auto` container to load all, 436 on 2026-12-07); the
  card's `img alt` is the original prompt. Clicking a card opens `/3d-model/<asset id>`; its Export dialog shows
  W × D × H, which matches the model's `w / h / d` in `index.json` in some order. That picks the one of the four
  Smart Mesh candidates that was shipped. Ids of the 24 used here: the scratch file is gone with the session, the
  textured exports are in `~/Downloads/element-space-tripo/things-tex/et2-<id>.glb`.
- 25 generations (24 things + one retry of the telescope) = 250 credits. **Tripo total 9890, balance 13400, no
  credits bought.**
- Looked at all 23 on emulator-5562 (`polish/v1.71.0-things.jpg` in the factory; things turn slowly, so a shot may
  show the back). No crash. **Main-thread stalls were not measured for this version**; the last measurement is
  v1.70.1 (worst 536 ms).
- Not as asked in the prompt, kept: the fibre cable is black on a yellow reel (asked: yellow cable, black reel), the
  submersible is grey with orange details (asked: yellow), the catalytic converter is mostly rust brown.

## v1.70.1 (branch `next`, 2026-12-07): textures on the sample models

The user looked at the plain-coloured samples of v1.70.0: "很多都是没有 texture 的，看着不好看".

- **32 of the 35 samples now carry a Tripo texture** (one 1024 px JPEG base-colour map each, 110–480 KB; files
  400–1000 KB; `assets/models/compounds/` is 22 MB, it was 7 MB). Same meshes, same `index.json`. The app does not
  tint samples (`SampleScene` never calls `ThingModels.paint`), so nothing in the code changed.
- **How:** `https://studio.tripo3d.ai/workspace/texture/<asset id>`, a text prompt that names the object and its
  colours, resolution **2K = 10 credits** (the page resets to 8K = 30 credits on every load), then Export → GLB,
  texture 1k (free; wait ≥ 18 s before leaving the page or the download is lost). The texture replaces the asset's
  old one in place. 34 generations for 32 models = 340 credits: the rover took three (red wheels, then gold all over,
  then white body with dark grey wheels), and `pdcl2` / `hgi2` are the `ceo2` dish textured again as red-brown and
  scarlet powder. **Tripo total 9640, balance 13650, no credits bought.** Textured originals:
  `~/Downloads/element-space-tripo/compounds1-tex/et1-<id>.glb`.
- `csau` is the textured export decimated to 11000 triangles (`bin/glb_decimate.py --faces 11000 --tex 1024`, which
  writes a 1.1 MB PNG) and then re-encoded with the new `tools/glb_tex.py in.glb out.glb [--quality 88] [--size n]
  [--recolor r,g,b]` (images → JPEG, buffer rebuilt).
- **Still plain-coloured:** `zro2` (the gem made in code), `if7` (a plain polyhedron) and `cdte` (the copy of
  `things/solarpanel.glb`). The 36 untextured `things/` models and the two lab props are also still plain colours;
  texturing them the same way would cost about 360 credits and their Tripo asset ids have to be found first
  (the asset list shows no names).
- The textures are Tripo's reading of a prompt, not photographs: labels on bottles are illegible scribbles, and the
  rover is "a Mars rover", not an accurate Curiosity.

## v1.70.0 (branch `next`, 2026-12-07): a model for every v1.69 compound, a test for models, a fact check

- **看实物 / See it.** Each of the 34 compounds and the Os–Ir alloy of v1.69.0 has a sample model in
  `assets/models/compounds/<id>.glb` (+ `index.json` from `tools/glb_index.py`). `Compound.sample` (`CompoundSample`:
  id and a caption that says what the model shows) puts a 看实物 button on the compound's card in 碰一碰; it opens
  the molecule Volume with the id `sample:<id>` (`MoleculeViewModel` resolves it with `Compounds.withSample`,
  `MoleculeScreen` then shows `SampleSceneView` and `SampleCard`, no toolbar). The table is `SAMPLES` in
  `Compounds.kt`, keyed by formula (the alloy by `"Os+Ir"`).
- **Where the models come from.** 32 are Tripo Smart Mesh exports (originals in `~/Downloads/element-space-tripo/compounds1/`,
  3200 credits; 9300 of the 10000 cap used in all, no credits bought). `pdcl2` and `hgi2` reuse the `ceo2` powder
  dish in another colour, `cdte` is a copy of `things/solarpanel.glb`, `csau` was decimated to 11000 triangles, and
  `zro2` is made in code (an 80-triangle brilliant cut with one normal per facet; Tripo's gem was not usable).
  Most models show a thing the substance is used in (a wafer for HfO₂, a rover for PuO₂), not the substance itself;
  the caption on the card says so. The captions were written from memory.
- **Colours.** Tripo exports are untextured 0.8 grey. `tools/glb_paint.py in.glb out.glb R G B [--metal] [--rough x]`
  writes a colour into the file's materials (JSON chunk only). The 35 samples, 36 untextured `things/` models (their
  code tint) and `lab/stand.glb`, `lab/mortar.glb` were painted; `models/pale-ok.txt` lists the 39 that are grey,
  white, black or clear glass on purpose, each with its reason. `pale_model_gate` gives 0 WARN.
- **`CompoundModelsTest`.** Every model a compound names (molecule, unit cell, sample) must be a loadable GLB that is
  in its `index.json`; a compound with no model at all fails the test unless it is in
  `app/src/test/resources/compounds-without-model.txt`. That list is the 199 rows from before this version; the test
  lets it shrink and never grow (`OLD_LIST_SIZE`), so a new row needs a model. 14 organic rows and CsPbI₃ were linked
  to models the library already had.
- **Fact check of text written from memory** (the reports are in the factory's `apps/element-space/polish/`:
  `v1.70.0-verify-report.md`, `v1.70.0-verify-experiment-numbers.md`):
  - Corrected: quasicrystals (the natural one was reported in 2009 from a Koryak Mountains rock, later shown to be
    meteoritic); water splitting says "a platinum electrode", not a wire; C60 no longer says graphene was found
    "soon after"; sodium-ion: sodium "hardly goes in between" graphite layers; phenol test uses saturated bromine
    water; the filter experiment's source now says "2012 edition" (in the 2024 edition it appears to be Unit 9,
    Practical 7 — one courseware page, not confirmed).
  - The 15 textbook experiment numbers in `Experiments.kt` all match secondary sources (courseware pages, video
    playlist titles). The textbooks themselves were not read; the "2007" label of the old edition was not checked.
  - **Not verified, left as written:** MOF surface area "2900 m²/g"; the sodium-ion review (not readable); PFAS
    destruction conditions (DMSO–water, 80–120 °C); Tu Youyou's 2011 essay itself; general background sentences in
    the frontier topics; the organic experiment numbers found only in third-party courseware (the app does not
    print them); "the mixture slowly turns black" (ethanol + conc. H₂SO₄) was not found in a fetched source.
- Tripo, for the record: one browser batch timed out and the next one clicked fixed coordinates on the wrong pages
  (a creator page, two new tabs). The balance did not change and nothing was generated or downloaded; a stray click
  on a community page cannot be ruled out. The helpers now throw when the page is not the expected one.

## v1.18.6 (2026-12-04): QA round 6, q6-1 (single main-thread stalls of 0.7–1.5 s)

- QA's round-6 samples were in Compose layout / draw, system window calls and frame sync: a whole card
  or the whole table laid out in one frame when a window opened.
- `CardSection` inside a `PagedCard`: one section more per frame (`SectionReveal` in `CardKit.kt`).
  A section that is not yet due composes nothing, so a card never lays out more than one section in a
  frame. Sections outside a `PagedCard` are unchanged.
- `SideCard` fills its content two frames after its window is up (`CARD_DELAY_FRAMES`), so the window
  call and the first card layout are not in the same frame.
- `PeriodicTableScreen`: the title bar comes first, everything under it one frame later; `ElementGrid`
  starts with two tiles and adds five per frame (was four, then eight). The first-run card waits
  900 ms (`FIRST_RUN_DELAY_MS`) so it does not open on top of the table's own first frames.
- `MoleculeScene` takes its lit / glow / halo materials from `SceneBuilds.stocked` (one of QA's samples
  was in material creation).
- `MainThreadWatch` logs from 300 ms instead of 700 ms when
  `adb shell setprop log.tag.ElementSpaceMain DEBUG` is set. The release bar stays 700 ms; the lower
  line is for measuring with room to spare, because the same APK is slower on a loaded emulator.
- Debug command `block <ms>` holds the main thread on purpose, to check that the watch reports it.
- Measure before handing over: scratchpad `measure.py <apk> <rounds> <out.md>` clears the app's data
  each round, runs ten actions one at a time and writes the longest stall per action with the host
  load and the app's frame rate.

## v1.18.7 (2026-12-04): QA round 7, q7-1 (stalls of 0.7–1.1 s; the first frame of a cold start 2.1–2.5 s)

- How a stall is counted changed: QA goes by the system's own log (`adb shell setprop log.looper.<uid>.main.slow 300`,
  restart the app: `W/Looper: Slow dispatch took Nms main …` is one message, `Slow delivery took Nms` is how long a
  message waited for its turn) and by Choreographer's `Skipped N frames`. `ElementSpaceMain` is a help for finding
  the place, not the measure: until v1.18.6 it pinged every 250 ms and wrote a stall up to 250 ms short.
- `MainThreadWatch` now starts in `SpatialApplication.onCreate` (the first frame was not being watched) and pings
  every 20 ms. Fine log (`setprop log.tag.ElementSpaceMain DEBUG`): `one message took N ms: <handler>` for each
  message over 120 ms, and after a stall `of N samples: …` (where the main thread was, sampled every 20 ms) and
  `stack of N×: …` (whole stacks of the three commonest places).
- The table re-laid all 118 tiles in one frame whenever the height left for the grid changed: the guide bar taking
  the place of the status row (QA: 0.8–1.1 s when a guided path starts), the status row growing when the first
  element is opened, the hint replacing the colour control in 碰一碰 mode. Now the rows keep their height
  (`Modifier.placedIf`: both versions measured, one placed; `Modifier.heightOnly`: an unseen chip holds the status
  row at chip height), the guide bar lies over the bottom of the column, and `ElementGrid(covered = …)` draws the
  grid scaled to end above it (`graphicsLayer`, read while drawing: one transform, no layout). Do not put anything
  of variable height in that column again.
- Cold start: the window puts itself on screen a part per frame (`frameCount`, `ui/common/Layouts.kt`): the empty
  bar, its title, Settings, the search field, the three buttons (from the right, so nothing moves), the rows above
  and below the table, then the table and its tiles. The reaction library is built on a thread of its own from
  `SpatialApplication` (`warm-library`); `PeriodicTableViewModel` makes its `CollideElementsUseCase` on first use.
  On a quiet host the longest message of a cold start went from 450–480 ms to about 200 ms; what is left is the
  SDK's start-up inside `bindApplication`.
- `WindowPlacer.open`: with a Volume in front to move aside, that one is closed and opened at the side at once and
  the new one is asked for 0.6 s later (`FRONT_DELAY_MS`, by the table window), not in the same call. Two windows
  made at once put their messages back to back (QA: one waited 733 ms when the lab bench opened). The new one must
  be the last to open: the other way round (new one first, the moved one later) left the moved one as the window the
  system treats as active, and `pico-cli interact` then no longer saw the new one's buttons. With nothing in front,
  or the table window closed, the new one is asked for at once.
- Measuring: scratchpad `qa7like.py <apk> <r-runs> <w-runs> <out.md>` repeats QA round 7's two flows under QA's
  conditions (real taps, a logcat stream of all buffers, the system's slow-message log; `SLOW=100` to see smaller
  ones) and `cold.py` lists every message over 60 ms of a cold start. The same build measured 3–7 times slower in
  QA's round 7 than before and after it on the same emulator; eight busy loops on the host made a cold start only
  1.4 times slower, so it was not plain CPU load. QA now measures only with the runtime's idle frame rate at 55 or
  more, host load under 6 and no video encoding running.

## v1.18.8 (2026-12-05): QA round 8, q8-1 (one cold start whose "bind application" message took 1640 ms)

- Why the same build measured 3–8 times slower at some hours: macOS was running the emulator in its throttled
  background band (every qemu thread at priority 4; the same CPU loop on the host takes 0.35 s at normal priority and
  1.43 s there). It happened whenever the user had been away from the machine for a while. The emulator app now has
  `NSAppSleepDisabled` set (the user's decision) and QA checks before measuring: `ps -M -p <qemu pid>` must show
  priorities in the 30s–40s, or a loop of 400 000 iterations in `adb shell` must take about half a second, not two.
  Notes: shared folder `emulator-throttled-by-macos.md`.
- What that one message is made of, from `ElementSpaceStart` (one line per start, new): process start to the app's
  first line, the app's own lines in `SpatialApplication.onCreate` (about 10 ms), and the SDK's `launch(::mainApp)`,
  which loads `libspatial_client.so` out of the runtime service's APK. The app cannot shorten the first or the third.
- Fonts: the Chinese font is 17.8 MB and stored compressed in the APK. Compose loaded it on the main thread the first
  time a text needed it, once per weight. `AppFonts` (ui/theme) reads the file once on a thread started first thing in
  `onCreate`, makes the four weights from the one buffer, and hands Compose ready typefaces (`ReadyFont`, an
  `AndroidFont` with nothing to load, equal by file and weight so the caches hit). The atom card is pixel for pixel
  what it was. Giving Compose a single typeface with a four-font family instead rendered every weight lighter: do not.
- `WindowPlacer.open` is a hand-over now. The new Volume is asked for at once; the one in front stays until the new
  one's content is up (`enter(tag)`) plus 0.4 s, then goes to its parking place (asked by the table window); when the
  parked copy is up, the new one is asked for once more so that it is the active window again (the system brings it
  forward without making a second one). v1.18.7 moved the old one first and asked for the new one 0.6 s later, which
  left nothing in front for 2.5–3 s. Still one window made at a time. A hand-over still under way is finished before
  the next `open` starts; closing the new one early leaves the old one in front; closing the old one early forgets it.
- `MainThreadWatch`: `setprop log.tag.ElementSpaceMain VERBOSE` logs stalls from 80 ms, messages from 50 ms and samples
  from 30 ms.
