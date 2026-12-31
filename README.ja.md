[English](README.md)

# DominoMod

色付きのドミノを並べて、連鎖して倒れる様子を楽しむ MOD です。

<img src="https://raw.githubusercontent.com/TACOWASA059/DominoMod/master/figure/rainbow-wave.gif" alt="虹色の 7 列のドミノが倒れる様子" width="640">

## 対応バージョン

| Minecraft | ローダー |
|---|---|
| 1.20.1 | Fabric、Forge |
| 1.20.4、1.20.6、1.21.1、1.21.4、1.21.11 | Fabric、Forge、NeoForge |
| 26.1.2、26.2、26.3、26.4、26.4.1 | Fabric、NeoForge |

- Fabric 版は [Fabric API](https://modrinth.com/mod/fabric-api) が必須です。

## 特徴

- **148 色** — CSS の色名ごとに 1 種類のドミノがあります。
- **連鎖して倒れる** — 1 つ倒すと、前にあるドミノが順に倒れます。
- **16 方向に設置** — 向いている方向に置かれます。置く前に枠でプレビューが出ます。
- **なめらかな倒れるアニメーション** — 倒れながら次のドミノにもたれます。
- **起こし直せる** — 倒れた列を 1 つずつ起こせます。
- **重力** — 支えがなくなると真下に落ちます。

<img src="https://raw.githubusercontent.com/TACOWASA059/DominoMod/master/figure/curve.gif" alt="曲がった列が倒れる様子" width="640">

## 入手方法

- **作業台** — 石を縦に 3 個並べると、白のドミノが 6 個できます。

  <img src="https://raw.githubusercontent.com/TACOWASA059/DominoMod/master/figure/recipe-crafting.png" alt="作業台のレシピ: 石を縦に3個で白のドミノ6個" width="420">

- **石切台** — どの色のドミノからでも、148 色の好きな色に 1 個ずつ変えられます。

  <img src="https://raw.githubusercontent.com/TACOWASA059/DominoMod/master/figure/recipe-stonecutter.png" alt="石切台: 好きな色のドミノを選ぶ" width="420">

- クリエイティブでは **ドミノMOD** タブから入手できます。

<img src="https://raw.githubusercontent.com/TACOWASA059/DominoMod/master/figure/all-148-colors.png" alt="全 148 色のドミノ" width="640">

## 操作

- **置く** — ドミノを持って面を右クリックします。視線の向きに置かれ、置かれる位置が枠で表示されます。
- **倒す** — 立っているドミノに歩いてぶつかると、連鎖が始まります。
- **起こす** — 倒れたドミノを右クリックします。最初に倒れたものから順に起こします。別のドミノがもたれているものは、上のドミノを起こすまで起こせません。
- **支えがなくなる** — もたれられているドミノを壊すと、もたれていたドミノは平らに倒れます。
- **壊す** — 左クリックで掘ります(立っていても倒れていても壊せます)。

<img src="https://raw.githubusercontent.com/TACOWASA059/DominoMod/master/figure/first-person-preview.png" alt="一人称での設置プレビュー" width="640">
