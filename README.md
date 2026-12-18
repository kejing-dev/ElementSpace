# Element Space · 空间元素周期表

![Element Space](docs/screenshots/poster.jpg)

**English** · [中文](#中文)

A spatial periodic table for PICO OS 6. All 118 elements sit on a glass window in your room.
Tap an element and its atom opens in front of you as a 3D model; go further to watch the
reactions it takes part in, electron by electron, or try them on a lab bench. Built for
self-study: eye and pinch, hands or controller, no voice-over and no course to follow.

Current release: **v1.121.0** ([release notes](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.121.0)), a pre-release: emulator QA passed, not yet tested on a headset.

| | |
| --- | --- |
| ![Periodic table](docs/screenshots/table.jpg) | ![Atom with guided path](docs/screenshots/atom-guide.jpg) |
| Periodic table window | An atom opened from a guided path |
| ![Reaction](docs/screenshots/reaction.jpg) | ![Collide](docs/screenshots/collide.jpg) |
| Reaction window: 3Fe + 2O₂ → Fe₃O₄, electrons in gold | Sodium and chlorine: Na⁺ and Cl⁻ form NaCl |
| ![Molecule](docs/screenshots/molecule.jpg) | ![Unit cell](docs/screenshots/crystal.jpg) |
| Diborane B₂H₆ with its bond angles | Magnesium oxide unit cell (rock salt) |
| ![Lab bench](docs/screenshots/lab.jpg) | ![Frontier topic](docs/screenshots/frontier-3d.jpg) |
| Lab bench: acid-base titration | Frontier topic with See in 3D buttons (new in v1.77) |
| ![YBCO unit cell](docs/screenshots/cell-ybco.jpg) | ![Pentacene](docs/screenshots/pentacene.jpg) |
| YBa₂Cu₃O₇ unit cell (new in v1.77) | Pentacene, one of 15 ring molecules (new in v1.78) |
| ![Capsaicin](docs/screenshots/capsaicin.jpg) | ![Gold cyanidation](docs/screenshots/gold-cyanidation.jpg) |
| Capsaicin with its groups labelled (new in v1.79) | Gold cyanidation, step 3 (new in v1.83) |
| ![Grignard mechanism](docs/screenshots/mechanism-grignard.jpg) | ![Frontier: SmI2 ammonia](docs/screenshots/frontier-smi2.jpg) |
| Grignard addition, step 1 (new in v1.89) | Frontier topic: SmI₂ and a molybdenum catalyst make ammonia (new in v1.100) |
| ![Collide by rule](docs/screenshots/collide-rule.jpg) | ![Electron cloud](docs/screenshots/electron-cloud.jpg) |
| Collide C + Cl: no direct reaction, with the textbook section (v1.100) | Carbon's 2p electron cloud, card tabs in two rows (v1.99) |
| ![Frontier: PuCoGa5](docs/screenshots/frontier-pucoga5.jpg) | ![Collide H + C](docs/screenshots/collide-h-c.jpg) |
| Frontier topic: PuCoGa₅, a plutonium superconductor (new in v1.101) | Collide H + C: the line of OpenStax Table 18.1, then molecules the two make (new in v1.101) |
| ![Sample: brass trumpet](docs/screenshots/sample-brass.jpg) | ![Collide Te + Fe](docs/screenshots/collide-te-fe.jpg) |
| Sample model: a brass trumpet, one of 40 new textured models (new in v1.102) | Collide Te + Fe: only a general statement in the textbook, quoted with its section (new in v1.102) |
| ![Friedel-Crafts mechanism](docs/screenshots/mechanism-friedel-crafts.jpg) | ![SNAr mechanism](docs/screenshots/mechanism-snar.jpg) |
| Friedel-Crafts alkylation, step 4: the ring attacks the carbocation (new in v1.103) | Nucleophilic aromatic substitution, step 3: the Meisenheimer complex (new in v1.103) |
| ![Benzyne mechanism](docs/screenshots/mechanism-benzyne.jpg) | ![Decarboxylation mechanism](docs/screenshots/mechanism-decarboxylation.jpg) |
| Benzyne, step 3: an extra bond between two neighbouring carbons (new in v1.104) | Decarboxylation of a beta-keto acid, step 2: six atoms in a ring (new in v1.104) |
| ![Epoxide opening mechanism](docs/screenshots/mechanism-epoxide-opening.jpg) | ![Collide: a fourth element](docs/screenshots/collide-fourth-element.jpg) |
| Acid-catalysed epoxide opening, step 4: water attacks from the back side (new in v1.105) | Collide: sodium + oxygen, hydrogen as the third element, carbon as the fourth (new in v1.105) |
| ![Crystal field splitting](docs/screenshots/crystal-field.jpg) | ![Claisen condensation mechanism](docs/screenshots/mechanism-claisen.jpg) |
| [Fe(H₂O)₆]²⁺: d-orbital splitting on the Properties page, high spin, 4 unpaired electrons; schematic, not to scale (new in v1.105) | Claisen condensation, step 3: the enolate attacks the carbonyl carbon of a second ester (new in v1.106) |
| ![Acetal formation mechanism](docs/screenshots/mechanism-acetal.jpg) | ![Frontier: hexanitrogen](docs/screenshots/frontier-hexanitrogen.jpg) |
| Acetal formation, step 3: the hemiacetal's H⁺ moves to the other oxygen; two steps in the book, one frame here (new in v1.106) | Frontier: neutral hexanitrogen N₆ (Nature, 2025), from nitrogen's Frontier page (new in v1.106) |
| ![Collide: calcium hydrogen carbonate](docs/screenshots/collide-calcium-bicarbonate.jpg) | ![Colour of complexes](docs/screenshots/complex-colour.jpg) |
| Collide: calcium + oxygen, then hydrogen, then carbon: Ca(HCO₃)₂, the compound behind caves and stalactites | [Fe(CN)₆]⁴⁻ Properties page: the spectrochemical series with CN⁻ underlined, then the Colour section (OpenStax Chemistry 2e 19.3; new in v1.109) |
| ![Wittig reaction mechanism](docs/screenshots/mechanism-wittig.jpg) | ![Tetrahedral d-orbital splitting](docs/screenshots/crystal-field-tetrahedral.jpg) |
| Wittig reaction, step 3: the four-membered oxaphosphetane; each phenyl is one ball labelled Ph (new in v1.111) | Tetrahedral [CoCl₄]²⁻ Properties page: t₂ above e with Δtet between, filled e⁴t₂³, d⁷ high spin with 3 unpaired electrons (OpenStax Chemistry 2e 19.3; new in v1.112) |
| ![Acid chloride aminolysis, step 2](docs/screenshots/mechanism-aminolysis.jpg) | ![Acid chloride aminolysis, step 5](docs/screenshots/mechanism-aminolysis-s5.jpg) |
| Acid chloride aminolysis, step 2: ammonia attacks the carbonyl carbon from above the plane (gold dashes), with the condition label "two equivalents of ammonia" (McMurry, Organic Chemistry, sections 21.4 and 21.2; new in v1.114) | Step 5: a second ammonia takes H⁺, giving acetamide and ammonium chloride; atom counts C 2/2, H 9/9, Cl 1/1, N 2/2, O 1/1 |
| ![O₂ molecular orbital diagram](docs/screenshots/molecular-orbitals-o2.jpg) | ![N₂ molecular orbital diagram](docs/screenshots/molecular-orbitals-n2.jpg) |
| O₂ Properties page, Molecular orbitals: each of the two π*2p boxes holds one electron, bond order 2, paramagnetic, which is why liquid oxygen sticks to a magnet (OpenStax Chemistry 2e 8.4; new in v1.115) | N₂: s–p mixing puts π2p below σ2p; 10 valence electrons all paired, bond order 3, diamagnetic (new in v1.115) |
| ![Collide: glycine molecule](docs/screenshots/collide-glycine.jpg) | ![Frontier: a molecular knot](docs/screenshots/frontier-molecular-knot.jpg) |
| Collide C + O, add H, then N as a fourth element: glycine, H₂NCH₂COOH, the simplest amino acid; the molecule opens with its amino and carboxyl groups (OpenStax Chemistry 2e 7.6, 20.4; new in v1.116) | Frontier: a molecular knot with eight crossings tied in 192 atoms, written from the abstract (Science 2017; one of four new topics in v1.116) |
| ![Acid-catalysed alkene hydration, step 4](docs/screenshots/mechanism-hydration.jpg) | ![Ethanol molecule card, 18% larger](docs/screenshots/side-card-ethanol.jpg) |
| Acid-catalysed hydration of 2-methylpropene, step 4: water bonds to the carbocation with a lone pair on its oxygen (gold dashes), with the label "a strong acid catalyst such as H₂SO₄" (McMurry, Organic Chemistry, OpenStax, section 8.4; new in v1.117) | The side cards are 18% larger as a whole (0.45 → 0.53 m wide): the ethanol card with its structural formula, bond angle and hydroxyl group, beside the model and not covering it (new in v1.117) |
| ![Frontier topic with Show less at the top](docs/screenshots/frontier-show-less.jpg) | ![Collide hint naming all four elements](docs/screenshots/collide-hint-four.jpg) |
| Frontier: right after "Read on", a "Show less" button sits under the topic title and summary, so you can fold the topic without scrolling to its end (new in v1.118) | Collide C + O, then H and N: the hint at the top left of the table now lists every chosen element, the same as the result card title (new in v1.118) |
| ![English Collide hint with symbols only](docs/screenshots/collide-hint-symbols-en.jpg) | ![English Collide hint for Pr + Nd](docs/screenshots/collide-hint-prnd-en.jpg) |
| Collide in English, C + O, then H and N: while the result card is open, the hint at the top left gives the symbols only, "C + O + H + N", so it stays clear of the card; the card title keeps the full names (new in v1.119) | The same for a pair with long names: "Pr + Nd" at the top left, "Praseodymium + Neodymium" on the card (new in v1.119) |
| ![Halohydrin formation, step 4](docs/screenshots/mechanism-halohydrin.jpg) | ![Halohydrin formation, step 6](docs/screenshots/mechanism-halohydrin-s6.jpg) |
| Halohydrin formation, step 4: water attacks the bromonium ion from the side away from the bromine and bonds to carbon (gold dashes) as the C–Br bond breaks (red dashes); Br⁻ stays apart (McMurry, Organic Chemistry, OpenStax, section 8.3 and Figure 8.3; new in v1.120) | Step 6: 3-bromo-2-butanol, Br below and OH above (anti addition), plus H₃O⁺ and Br⁻; atom counts Br 2/2, C 4/4, H 12/12, O 2/2 |

Screenshots and the demo video come from the PICO emulator, driven by debug input:
**they are not recordings of real hand gestures.**

## What it does

- **Atoms**: shells, nucleus, electron cloud, single hydrogen-like s / p / d / f orbitals
  (phase, nodes, axes) and allotropes. Take or add an electron to make an ion.
- **Reactions**: common reactions for every element, balanced and shown step by step:
  electrons moving, bonds breaking and forming, conditions (ignite, heat, light) drawn in 3D,
  each with its textbook source.
- **Organic mechanisms**: 35 of them (esterification, aldol, nitration, additions, E1, imine formation,
  Grignard addition, conjugate addition, Friedel-Crafts alkylation, bromonium ion, hydride reduction,
  keto-enol tautomerism, nucleophilic aromatic substitution, hydroboration, addition to a conjugated diene,
  benzyne, decarboxylation, acid-catalysed epoxide opening, Claisen condensation, acetal formation, the Wittig reaction, an acid chloride with ammonia, acid-catalysed hydration of an alkene, halohydrin formation ...), drawn bond by bond.
- **Collide**: pick two, three or four elements from the table and learn whether they react, why,
  and what forms; open its molecule, unit cell or a real-world sample (75 textured sample models). Pairs without a library
  equation are answered by the textbook's family rule (172 pairs), quoting the section it is from.
- **Molecules and crystals**: organic and inorganic molecules as ball-and-stick or
  space-filling models (bond lengths and angles with sources; H₂, N₂, O₂ and F₂ also show their molecular orbital diagram, bond order and why O₂ is magnetic), 27 coordination complexes (aqua ions, ammines,
  cyanides, chloro and fluoro complexes, ferrioxalate ...) with metal–ligand distances measured in crystals
  (five octahedral ones also show their d-orbital splitting, high or low spin, the spectrochemical series and why
  complexes are coloured; tetrahedral [CoCl₄]²⁻ and square planar [PtCl₄]²⁻ show how their splitting differs),
  the common polyatomic ions (nitrate, sulfate, permanganate ...) with bond lengths measured in their salts,
  unit cells of 83 solids, most drawn from measured atom positions in the Crystallography Open Database.
- **Everyday things**: 64 objects as textured 3D models.
- **Lab bench**: 42 experiments (flame tests, cells, electrolysis, silver mirror, titration)
  with flames, bubbles, precipitates and sound (CC0 recordings).
- **Frontier**: 122 research topics (every element has one), each written from its paper's abstract; some open the 3D model of what
  they are about (YBa₂Cu₃O₇, LiFePO₄, pentacene, the DNA bases and more). An atom's card lists its topics.
- **Learn step by step**: short guided paths; content depth Intro / School / University.
- Settings: language (Chinese / English), how to use, exit app. Fully offline, no account.

New windows open in front of you and the previous one moves aside, so nothing stacks or
opens outside your view.

## Install

Download `ElementSpace-v1.121.0.apk` from the
[release](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.121.0). It is the
unsigned `assembleRelease` build (the store re-signs it). To try it on a device or emulator,
sign it with your own debug key first, then:

```bash
adb install -r ElementSpace-v1.121.0.apk
pico-cli app launch com.example.elementspace.p7c3a91e4 --activity .platform.LaunchActivity
```

## Build

Requirements: JDK 17, the PICO Spatial SDK 6.1 toolchain and
[`pico-cli`](https://developer.picoxr.com/) for the emulator.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease   # unsigned release APK
```

## Status and caveats

- Emulator QA round 38 passed on v1.121.0, which fixes two issues from round 37: the 35 organic mechanisms now
  appear only at the University level (bromine's equation list shows 3 at Basic, 6 at School and 44 at University;
  Basic used to show 12), and in the default front view the atoms of the halohydrin formation card no longer
  overlap. v1.120.0 added that mechanism (number 35): 2-butene + Br₂ + 2H₂O → 3-bromo-2-butanol + H₃O⁺ + Br⁻ in
  6 steps, anti addition. No crash; empty space at most 21% of a card; cold start at most 332 ms, actions at most
  315 ms. **Not yet tested on a headset.**
- Known minor issues (QA round 38): q38-1, in step 4 of halohydrin formation (front view) the methyl carbon hides
  the middle of the forming O–C2 bond; q38-2, viewed from a little to the left, a few carbons overlap in steps 3–6;
  q31-2 / q30-1, seen from other angles, a few H atoms are half hidden behind neighbouring atoms.
- The element dataset was typed in for the first build and still needs checking against a
  reference source before being trusted for study.
- Models are teaching pictures, not measurements: the nucleus is drawn far too large, and the
  automatic reaction layouts show atoms regrouping, not real geometry.

See `AGENTS.md` for the architecture rules and lessons learned while building the app.

## License

MIT, see [LICENSE](LICENSE). The bundled Noto fonts are under the SIL Open Font License 1.1
(`app/src/main/assets/fonts/OFL-*.txt`); lab sounds are CC0 recordings.

---

## 中文

PICO OS 6 上的空间元素周期表。118 个元素的玻璃周期表摆在房间里：点一个元素，它的原子在面前变成能转的 3D 模型；再往下点，看它参加的反应怎么一步步得失电子，或者到实验台上做一遍。适合自学，眼手、手势、手柄都能用，没有旁白、不用跟课。

当前版本：**v1.121.0**（[版本说明](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.121.0)，预发布：模拟器 QA 通过，真机未验证）。截图和演示视频都来自 PICO 模拟器，用调试输入驱动，**非真实手势录像**。

### 能做什么

- **看原子**：壳层、原子核、电子云、单个 s / p / d / f 轨道（相位、节面、坐标轴）、同素异形体；一点就拿走或加上一个电子，变成离子。
- **看反应**：每个元素都有常用反应，配平的方程式一步步演示电子得失、断键和成键，点燃 / 加热 / 光照画在 3D 里，每条写教材出处。
- **有机反应机理**：35 个（酯化、羟醛缩合、硝化、加成、E1 消除、亚胺生成、格氏加成、共轭加成、傅–克烷基化、溴鎓离子、氢负离子还原、酮–烯醇互变、芳香亲核取代、硼氢化、共轭二烯加成、苯炔、β-酮酸脱羧、环氧化物酸催化开环、克莱森缩合、缩醛生成、维蒂希反应、酰氯氨解、烯烃酸催化水合、卤代醇的生成等），逐键画出。
- **碰一碰**：在周期表里选两到四种元素，告诉你会不会反应、为什么、生成什么；可以看它的分子、晶胞或实物（75 个带贴图的实物模型）。库里没有方程式的，按教材里的族规律回答（172 对），并写出处。
- **分子和晶体**：有机 / 无机分子的球棍 / 比例模型（键长键角注明出处；H₂、N₂、O₂、F₂ 还画出分子轨道能级图、键级，讲 O₂ 为什么能被磁铁吸住）、27 种配合物（水合离子、氨配合物、氰配合物、三草酸合铁等，金属—配体距离取自晶体实测；五种八面体配合物还画出 d 轨道分裂和高 / 低自旋、光谱化学序列，并讲配合物为什么有颜色；四面体的 [CoCl₄]²⁻ 和平面正方形的 [PtCl₄]²⁻ 画出它们不同的分裂方式）、83 种固体的晶胞（大多按 Crystallography Open Database 里实测的原子坐标画）。
- **生活里的它**：64 样常见物品的 3D 模型，带贴图。
- **实验台**：42 个实验（焰色、原电池、电解、银镜、酸碱滴定等），有火焰、气泡、沉淀和声音（CC0 录音）。
- **前沿**：122 个研究专题（每个元素都有），每篇按论文摘要写、附出处；不少能直接打开所讲物质的 3D 模型（钇钡铜氧、磷酸铁锂、并五苯、DNA 碱基等）；原子卡上有「前沿」页。
- **跟我学**：短路线；内容分入门 / 中学 / 大学三档。
- 设置里有语言（中文 / 英文）、怎么操作、退出应用；全部本机运行，不联网、不需要账号。

### 安装

从 [Release](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.121.0) 下载 `ElementSpace-v1.121.0.apk`（assembleRelease 未签名包，由平台重签名；自己装机前先用调试密钥签名）：

```bash
adb install -r ElementSpace-v1.121.0.apk
pico-cli app launch com.example.elementspace.p7c3a91e4 --activity .platform.LaunchActivity
```

### 状态

- v1.121.0 通过模拟器 QA 第 38 轮。这一版修第 37 轮的两条：35 个有机反应机理现在只在大学档出现，入门、中学档不再列出（如溴的「化学式」条数：入门 3、中学 6、大学 44，此前入门 12）；「卤代醇的生成」默认正面视角原子不再相叠。卤代醇是 v1.120.0 加的第 35 个机理：CH₃CH=CHCH₃ + Br₂ + 2H₂O → CH₃CHBrCH(OH)CH₃ + H₃O⁺ + Br⁻，6 步，反式加成，出处 OpenStax 版 McMurry《Organic Chemistry》§8.3。崩溃 0；卡片空白最大 21%；冷启动最大 332 ms，动作段最大 315 ms。**还没在头显上验证。**
- 已知小问题：q38-1 卤代醇第 4 步正面视角，正在形成的 O→C2 虚线中段被甲基碳挡住一截；q38-2 左移视角第 3–6 步个别碳前后叠；q31-2 / q30-1 换角度时个别 H 半藏在相邻原子后面。
- 元素数据（质量、半径、电负性等）还没逐条对照权威资料核对。
- 模型是教学示意，不是实测比例。
