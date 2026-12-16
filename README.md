# Element Space · 空间元素周期表

![Element Space](docs/screenshots/poster.jpg)

**English** · [中文](#中文)

A spatial periodic table for PICO OS 6. All 118 elements sit on a glass window in your room.
Tap an element and its atom opens in front of you as a 3D model; go further to watch the
reactions it takes part in, electron by electron, or try them on a lab bench. Built for
self-study: eye and pinch, hands or controller, no voice-over and no course to follow.

Current release: **v1.115.0** ([release notes](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.115.0)), a pre-release: emulator QA passed, not yet tested on a headset.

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

Screenshots and the demo video come from the PICO emulator, driven by debug input:
**they are not recordings of real hand gestures.**

## What it does

- **Atoms**: shells, nucleus, electron cloud, single hydrogen-like s / p / d / f orbitals
  (phase, nodes, axes) and allotropes. Take or add an electron to make an ion.
- **Reactions**: common reactions for every element, balanced and shown step by step:
  electrons moving, bonds breaking and forming, conditions (ignite, heat, light) drawn in 3D,
  each with its textbook source.
- **Organic mechanisms**: 33 of them (esterification, aldol, nitration, additions, E1, imine formation,
  Grignard addition, conjugate addition, Friedel-Crafts alkylation, bromonium ion, hydride reduction,
  keto-enol tautomerism, nucleophilic aromatic substitution, hydroboration, addition to a conjugated diene,
  benzyne, decarboxylation, acid-catalysed epoxide opening, Claisen condensation, acetal formation, the Wittig reaction, an acid chloride with ammonia ...), drawn bond by bond.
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

Download `ElementSpace-v1.115.0.apk` from the
[release](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.115.0). It is the
unsigned `assembleRelease` build (the store re-signs it). To try it on a device or emulator,
sign it with your own debug key first, then:

```bash
adb install -r ElementSpace-v1.115.0.apk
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

- Emulator QA round 32 passed on v1.115.0, which adds molecular orbital diagrams to the Properties page of
  H₂, N₂, O₂ and F₂: energy levels with electrons, bond order, unpaired electrons and para- or diamagnetism
  (OpenStax, Chemistry 2e, section 8.4). In N₂ π2p lies below σ2p; in O₂ the two π* orbitals each hold one unpaired
  electron, which explains why liquid oxygen sticks to a magnet. The book states that N₂ is diamagnetic and O₂
  paramagnetic; for H₂ and F₂ the label follows from its definition (all electrons paired). The Wittig and
  aminolysis "What and why" pages now head their industrial-use section "Uses". Both languages were opened by real
  taps; no crash in 268 switches of the crash-repro run; empty space at most 21% of a card; cold start at most
  342 ms, actions at most 368 ms. **Not yet tested on a headset.**
- Known minor issues (QA round 32):
  - q32-1: the subscripts of the energy-level labels are small; readability on a headset is still to be checked.
  - q32-2: the screen reader reads identical boxes in the same row only once.
  - q31-2 / q30-1: seen from other angles, a few H atoms are half hidden behind neighbouring atoms.
  - Whether the card's buttons can be tapped while a model is parked is still to be checked on a headset.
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

当前版本：**v1.115.0**（[版本说明](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.115.0)，预发布：模拟器 QA 通过，真机未验证）。截图和演示视频都来自 PICO 模拟器，用调试输入驱动，**非真实手势录像**。

### 能做什么

- **看原子**：壳层、原子核、电子云、单个 s / p / d / f 轨道（相位、节面、坐标轴）、同素异形体；一点就拿走或加上一个电子，变成离子。
- **看反应**：每个元素都有常用反应，配平的方程式一步步演示电子得失、断键和成键，点燃 / 加热 / 光照画在 3D 里，每条写教材出处。
- **有机反应机理**：33 个（酯化、羟醛缩合、硝化、加成、E1 消除、亚胺生成、格氏加成、共轭加成、傅–克烷基化、溴鎓离子、氢负离子还原、酮–烯醇互变、芳香亲核取代、硼氢化、共轭二烯加成、苯炔、β-酮酸脱羧、环氧化物酸催化开环、克莱森缩合、缩醛生成、维蒂希反应、酰氯氨解等），逐键画出。
- **碰一碰**：在周期表里选两到四种元素，告诉你会不会反应、为什么、生成什么；可以看它的分子、晶胞或实物（75 个带贴图的实物模型）。库里没有方程式的，按教材里的族规律回答（172 对），并写出处。
- **分子和晶体**：有机 / 无机分子的球棍 / 比例模型（键长键角注明出处；H₂、N₂、O₂、F₂ 还画出分子轨道能级图、键级，讲 O₂ 为什么能被磁铁吸住）、27 种配合物（水合离子、氨配合物、氰配合物、三草酸合铁等，金属—配体距离取自晶体实测；五种八面体配合物还画出 d 轨道分裂和高 / 低自旋、光谱化学序列，并讲配合物为什么有颜色；四面体的 [CoCl₄]²⁻ 和平面正方形的 [PtCl₄]²⁻ 画出它们不同的分裂方式）、83 种固体的晶胞（大多按 Crystallography Open Database 里实测的原子坐标画）。
- **生活里的它**：64 样常见物品的 3D 模型，带贴图。
- **实验台**：42 个实验（焰色、原电池、电解、银镜、酸碱滴定等），有火焰、气泡、沉淀和声音（CC0 录音）。
- **前沿**：122 个研究专题（每个元素都有），每篇按论文摘要写、附出处；不少能直接打开所讲物质的 3D 模型（钇钡铜氧、磷酸铁锂、并五苯、DNA 碱基等）；原子卡上有「前沿」页。
- **跟我学**：短路线；内容分入门 / 中学 / 大学三档。
- 设置里有语言（中文 / 英文）、怎么操作、退出应用；全部本机运行，不联网、不需要账号。

### 安装

从 [Release](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.115.0) 下载 `ElementSpace-v1.115.0.apk`（assembleRelease 未签名包，由平台重签名；自己装机前先用调试密钥签名）：

```bash
adb install -r ElementSpace-v1.115.0.apk
pico-cli app launch com.example.elementspace.p7c3a91e4 --activity .platform.LaunchActivity
```

### 状态

- v1.115.0 通过模拟器 QA 第 32 轮（这一版给 H₂、N₂、O₂、F₂ 四张分子卡的「性质」页加了「分子轨道」能级图：电子、键级、未成对电子、顺磁 / 抗磁，出处 OpenStax《Chemistry 2e》8.4；N₂ 的 π2p 在 σ2p 下面，O₂ 两个 π* 各一个未成对电子，解释了液氧被磁铁吸住；书上直接说了 N₂ 抗磁、O₂ 顺磁，H₂、F₂ 的抗磁性按书上的定义（电子全部成对）推出、书上没直说。另外维蒂希、氨解「现象与原理」第一节标题改为「用途 / Uses」。中英都真点打开；崩溃复现 268 次切换没有崩溃；卡片空白最大 21%；冷启动最大 342 ms，动作段最大 368 ms）。**还没在头显上验证。**
- 已知小问题：q32-1 能级标签下标偏小、真机可读性待确认；q32-2 读屏对同一行相同格子只念一次；q31-2 / q30-1 换角度时个别 H 半藏在相邻原子后面；模型停放时卡片按钮可点性待真机确认。
- 元素数据（质量、半径、电负性等）还没逐条对照权威资料核对。
- 模型是教学示意，不是实测比例。
