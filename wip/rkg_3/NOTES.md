> **0.2.5 で実装済み。** 以下は素材を作った時点（2026-12-22）のメモで、「コードはない」「未決定」「`wip/` の中のファイル」などの記述は当時のもの。素材は `src/main/resources/assets/sbwarmory/` にある。実装は `Rkg3GrenadeEntity`。

# 対戦車手榴弾（RKG-3 型）— 組み込み前の素材

モデル・テクスチャ・アニメーションだけ。投げる・傘を開く・装甲を抜くなどの動作コードはまだない。ゲーム内でも未確認。
作りは SuperbWarfare の M18・RGO と同じで、手に持つほうが Java モデル（elements）、投げたあとが geo モデル。

| ファイル | 内容 |
|---|---|
| `models/item/rkg_3.json` | 手に持つモデル（63 要素）。安全ピンの輪と柄のふた付き。テクスチャの参照は `sbwarmory:item/rkg_3` |
| `textures/item/rkg_3.png` | 128×128 |
| `models/bedrock/projectile/rkg_3.geo.json` | 投げたあと（78 キューブ）。ピンとふたが外れ、傘が付く。`geometry.rkg_3`、頭が -Z（進む向き） |
| `textures/bedrock/projectile/rkg_3.png` | `textures/item/rkg_3.png` と同じ画像 |
| `animations/bedrock/projectile/rkg_3.animation.json` | `animation.rkg_3.deploy`（0.45 秒で傘が開いて止まる）／`animation.rkg_3.fall`（揺れながら落ちる、ループ） |
| `rkg_3_icon.png` / `rkg_3_preview.png` | 128×128 のアイコン／確認用の画像 |

## 組み込むとき

- `models` / `textures` / `animations` は、`src/main/resources/assets/sbwarmory/` の下にそのままの階層で置ける
- 傘の布は透過で台形に切り抜いているので、`entityCutout` 系（両面を描くもの）で描画する
- アニメーションを再生しないと、傘は最初から開いた形で表示される
- 傘のボーンは `chute`（柄の端が中心、`deploy` で拡大する）、本体は `body`、全体を寝かせているのが `group`
- 縮尺は約 42 units/m（全長 362 mm = 15.2 unit、頭の直径 70 mm）。細部の形は実物の写真と照合していない
