# Element Space · 空间元素周期表

![Element Space](docs/screenshots/poster.jpg)

**English** · [中文](#中文)

A spatial periodic table for PICO OS 6. All 118 elements sit on a glass window in your room.
Tap an element and its atom opens in front of you as a 3D model; go further to watch the
reactions it takes part in, electron by electron, or try them on a lab bench. Built for
self-study: eye and pinch, hands or controller, no voice-over and no course to follow.

Current release: **v1.103.0** ([release notes](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.103.0)), a pre-release: emulator QA passed, not yet tested on a headset.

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

Screenshots and the demo video come from the PICO emulator, driven by debug input:
**they are not recordings of real hand gestures.**

## What it does

- **Atoms**: shells, nucleus, electron cloud, single hydrogen-like s / p / d / f orbitals
  (phase, nodes, axes) and allotropes. Take or add an electron to make an ion.
- **Reactions**: common reactions for every element, balanced and shown step by step:
  electrons moving, bonds breaking and forming, conditions (ignite, heat, light) drawn in 3D,
  each with its textbook source.
- **Organic mechanisms**: 28 of them (esterification, aldol, nitration, additions, E1, imine formation,
  Grignard addition, conjugate addition, Friedel-Crafts alkylation, bromonium ion, hydride reduction,
  keto-enol tautomerism, nucleophilic aromatic substitution, hydroboration, addition to a conjugated diene,
  benzyne, decarboxylation ...), drawn bond by bond.
- **Collide**: pick two or three elements from the table and learn whether they react, why,
  and what forms; open its molecule, unit cell or a real-world sample (75 textured sample models). Pairs without a library
  equation are answered by the textbook's family rule (172 pairs), quoting the section it is from.
- **Molecules and crystals**: organic and inorganic molecules as ball-and-stick or
  space-filling models (bond lengths and angles with sources), 27 coordination complexes (aqua ions, ammines,
  cyanides, chloro and fluoro complexes, ferrioxalate ...) with metal–ligand distances measured in crystals,
  the common polyatomic ions (nitrate, sulfate, permanganate ...) with bond lengths measured in their salts,
  unit cells of 83 solids, most drawn from measured atom positions in the Crystallography Open Database.
- **Everyday things**: 64 objects as textured 3D models.
- **Lab bench**: 42 experiments (flame tests, cells, electrolysis, silver mirror, titration)
  with flames, bubbles, precipitates and sound (CC0 recordings).
- **Frontier**: 117 research topics (every element has one), each written from its paper's abstract; some open the 3D model of what
  they are about (YBa₂Cu₃O₇, LiFePO₄, pentacene, the DNA bases and more). An atom's card lists its topics.
- **Learn step by step**: short guided paths; content depth Intro / School / University.
- Settings: language (Chinese / English), how to use, exit app. Fully offline, no account.

New windows open in front of you and the previous one moves aside, so nothing stacks or
opens outside your view.

## Install

Download `ElementSpace-v1.103.0.apk` from the
[release](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.103.0). It is the
unsigned `assembleRelease` build (the store re-signs it). To try it on a device or emulator,
sign it with your own debug key first, then:

```bash
adb install -r ElementSpace-v1.103.0.apk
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

- Emulator QA round 20 passed on v1.103.0 (the five new mechanisms checked step by step in Chinese and English
  against McMurry; about 310 step switches without a crash; empty space at most 21% of a card; 15 cold starts
  with the main thread at most 453 ms, actions at most 349 ms).
  **Not yet tested on a headset.**
- Known minor issues (QA round 20):
  - q20-1: in step 6 of the Friedel-Crafts alkylation the H of HCl almost overlaps an H on the ring, so HCl
    looks attached to the ring.
  - q20-2: the hydride reduction opened from the acetaldehyde card shows butanal → 1-butanol (the textbook's
    example).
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

当前版本：**v1.103.0**（[版本说明](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.103.0)，预发布：模拟器 QA 通过，真机未验证）。截图和演示视频都来自 PICO 模拟器，用调试输入驱动，**非真实手势录像**。

### 能做什么

- **看原子**：壳层、原子核、电子云、单个 s / p / d / f 轨道（相位、节面、坐标轴）、同素异形体；一点就拿走或加上一个电子，变成离子。
- **看反应**：每个元素都有常用反应，配平的方程式一步步演示电子得失、断键和成键，点燃 / 加热 / 光照画在 3D 里，每条写教材出处。
- **有机反应机理**：28 个（酯化、羟醛缩合、硝化、加成、E1 消除、亚胺生成、格氏加成、共轭加成、傅–克烷基化、溴鎓离子、氢负离子还原、酮–烯醇互变、芳香亲核取代、硼氢化、共轭二烯加成、苯炔、β-酮酸脱羧等），逐键画出。
- **碰一碰**：在周期表里选两三种元素，告诉你会不会反应、为什么、生成什么；可以看它的分子、晶胞或实物（75 个带贴图的实物模型）。库里没有方程式的，按教材里的族规律回答（172 对），并写出处。
- **分子和晶体**：有机 / 无机分子的球棍 / 比例模型（键长键角注明出处）、27 种配合物（水合离子、氨配合物、氰配合物、三草酸合铁等，金属—配体距离取自晶体实测）、83 种固体的晶胞（大多按 Crystallography Open Database 里实测的原子坐标画）。
- **生活里的它**：64 样常见物品的 3D 模型，带贴图。
- **实验台**：42 个实验（焰色、原电池、电解、银镜、酸碱滴定等），有火焰、气泡、沉淀和声音（CC0 录音）。
- **前沿**：117 个研究专题（每个元素都有），每篇按论文摘要写、附出处；不少能直接打开所讲物质的 3D 模型（钇钡铜氧、磷酸铁锂、并五苯、DNA 碱基等）；原子卡上有「前沿」页。
- **跟我学**：短路线；内容分入门 / 中学 / 大学三档。
- 设置里有语言（中文 / 英文）、怎么操作、退出应用；全部本机运行，不联网、不需要账号。

### 安装

从 [Release](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.103.0) 下载 `ElementSpace-v1.103.0.apk`（assembleRelease 未签名包，由平台重签名；自己装机前先用调试密钥签名）：

```bash
adb install -r ElementSpace-v1.103.0.apk
pico-cli app launch com.example.elementspace.p7c3a91e4 --activity .platform.LaunchActivity
```

### 状态

- v1.103.0 通过模拟器 QA 第 20 轮（五个新机理每一步中英对照 McMurry 核过；连续切换约 310 步没有崩溃；卡片空白最大 21%；15 次冷启动主线程最大 453 ms，动作段最大 349 ms）。**还没在头显上验证。**
- 已知小问题（QA 第 20 轮）：q20-1 傅–克烷基化第 6 步 HCl 的 H 和环上一个 H 几乎重合，看上去像连在环上；q20-2 乙醛卡上的氢负离子还原机理点开是丁醛 → 1-丁醇（教材的例子）；模型停放时卡片按钮可点性待真机确认。
- 元素数据（质量、半径、电负性等）还没逐条对照权威资料核对。
- 模型是教学示意，不是实测比例。
