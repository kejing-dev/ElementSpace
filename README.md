# Element Space · 空间元素周期表

![Element Space](docs/screenshots/poster.jpg)

**English** · [中文](#中文)

A spatial periodic table for PICO OS 6. All 118 elements sit on a glass window in your room.
Tap an element and its atom opens in front of you as a 3D model; go further to watch the
reactions it takes part in, electron by electron, or try them on a lab bench. Built for
self-study: eye and pinch, hands or controller, no voice-over and no course to follow.

Current release: **v1.18.8** ([release notes](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.18.8)).

| | |
| --- | --- |
| ![Periodic table](docs/screenshots/table.jpg) | ![Atom with guided path](docs/screenshots/atom-guide.jpg) |
| Periodic table window | An atom opened from a guided path |
| ![Reaction](docs/screenshots/reaction.jpg) | ![Collide](docs/screenshots/collide.jpg) |
| Reaction window: 3Fe + 2O₂ → Fe₃O₄, electrons in gold | Collide two elements: will they react, and why |
| ![Lab bench](docs/screenshots/lab.jpg) | ![Molecule](docs/screenshots/molecule.jpg) |
| Lab bench: iron wire burning in oxygen | Molecule window: ethanol, hydroxyl highlighted |

Screenshots and the demo video come from the PICO emulator, driven by debug input:
**they are not recordings of real hand gestures.**

## What it does

- **Atoms**: shells, nucleus, electron cloud, single hydrogen-like s / p / d / f orbitals
  (phase, nodes, axes) and allotropes. Take or add an electron to make an ion.
- **Reactions**: common reactions for every element, balanced and shown step by step:
  electrons moving, bonds breaking and forming, conditions (ignite, heat, light) drawn in 3D,
  each with its textbook source.
- **Collide**: pick two elements from the table and learn whether they react and why.
- **Molecules**: 14 organic molecules (chains, branches, rings) as ball-and-stick or
  space-filling models, with bond angles, functional groups and side-by-side comparison.
- **Everyday things**: 17 objects as 3D models; light the match, open the soda, switch the bulb.
- **Lab bench**: 19 experiments with flames, bubbles, precipitates and sound (CC0 recordings).
- **Learn step by step**: 11 short guided paths; content depth Intro / School / University.
- Settings: language (Chinese / English), how to use, exit app. Fully offline, no account.

New windows open in front of you and the previous one moves aside, so nothing stacks or
opens outside your view.

## Install

Download `ElementSpace-v1.18.8.apk` from the
[release](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.18.8). It is the
unsigned `assembleRelease` build (the store re-signs it). To try it on a device or emulator,
sign it with your own debug key first, then:

```bash
adb install -r ElementSpace-v1.18.8.apk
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

- Emulator QA round 9 passed on v1.18.8 (cold starts and window opening measured 15 times,
  longest main-thread stall 295 ms, no ANR or crash). **Not yet tested on a headset.**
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

当前版本：**v1.18.8**（[版本说明](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.18.8)）。截图和演示视频都来自 PICO 模拟器，用调试输入驱动，**非真实手势录像**。

### 能做什么

- **看原子**：壳层、原子核、电子云、单个 s / p / d / f 轨道（相位、节面、坐标轴）、同素异形体；一点就拿走或加上一个电子，变成离子。
- **看反应**：每个元素都有常用反应，配平的方程式一步步演示电子得失、断键和成键，点燃 / 加热 / 光照画在 3D 里，每条写教材出处。
- **碰一碰**：在周期表里选两个元素，告诉你会不会反应、为什么。
- **分子**：14 个有机分子（链、支链、环），球棍 / 比例模型，键角、官能团，可并排对比。
- **生活里的它**：17 样常见物品的 3D 模型，火柴能划着、汽水能开盖、灯泡能开关。
- **实验台**：19 个实验，有火焰、气泡、沉淀和声音（CC0 录音）。
- **跟我学**：11 条短路线；内容分入门 / 中学 / 大学三档。
- 设置里有语言（中文 / 英文）、怎么操作、退出应用；全部本机运行，不联网、不需要账号。

### 安装

从 [Release](https://github.com/kejing-dev/ElementSpace/releases/tag/v1.18.8) 下载 `ElementSpace-v1.18.8.apk`（assembleRelease 未签名包，由平台重签名；自己装机前先用调试密钥签名）：

```bash
adb install -r ElementSpace-v1.18.8.apk
pico-cli app launch com.example.elementspace.p7c3a91e4 --activity .platform.LaunchActivity
```

### 状态

- v1.18.8 通过模拟器 QA 第 9 轮（冷启动和开窗测 15 遍，主线程最长停顿 295 ms，0 ANR / 崩溃）。**还没在头显上验证。**
- 元素数据（质量、半径、电负性等）还没逐条对照权威资料核对。
- 模型是教学示意，不是实测比例。
