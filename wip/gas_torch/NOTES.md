> **0.2.5 で実装済み。** 以下は素材を作った時点（2026-12-22）のメモで、「コードはない」「未決定」「`wip/` の中のファイル」などの記述は当時のもの。素材は `src/main/resources/assets/sbwarmory/` にある。実装は `GasTorchItem`。炎の板は、あとで 1.8 倍に広げてある。

# ガストーチ（手持ちのガスバーナー）

SBW の銃と同じ形式の geo モデル。73 キューブ、約 42 units/m、面ごとの UV、4 px/unit、テクスチャ 256×256。前（炎の向き）が -Z。

| ファイル（`assets/<modid>/` の下） | 内容 |
|---|---|
| `models/bedrock/gun/gas_torch.geo.json` | モデル |
| `textures/bedrock/gun/gas_torch.png` / `gas_torch_e.png` | テクスチャ／発光する部分（炎）だけ |
| `animations/bedrock/gun/gas_torch.animation.json` | 下の表 |
| `gas_torch_icon.png` | 128×128 のアイコン |

## ボーン

`root` > `move` > `bone` > `fireRootNormal` > `0` > `gun` の下に `head`（本体）、`canister`（ボンベ）、`Righthand`、`Lefthand`。
`head` の下に `trigger`、`valve`、`flare`、`flame` > `flame_0`〜`flame_7`（炎 8 コマ）。`camera` は独立。

`Righthand` / `Lefthand` の向きは sbwarmory の `grenade_carbine` に合わせた仮の値。ゲーム内で調整が必要。

## アニメーション（`animation.gas_torch.…`）

| 名前 | 内容 |
|---|---|
| `idle` | 炎を隠す。**必ず再生する**（しないと 8 コマの炎が全部重なって見える） |
| `fire` | 引き金を引いて点火（0.25 秒） |
| `fire_loop` | 炎が揺れ続ける（0.4 秒ループ） |
| `reload` | ボンベを外して付け替える（2.4 秒） |

- 炎のコマ送りは `fire_loop` がしている。SBW 開発版の `scripts/guns/repair_tool.js` も同じ名前の `flame_#` を切り替えるので、両方を同時に使わない
- 炎は透過で切り抜いた板なので、`entityCutout` 系（両面）で描画し、`_e` を重ねて光らせる

