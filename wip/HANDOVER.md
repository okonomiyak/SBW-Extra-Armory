> **0.2.5 で実装済み。** 以下は素材を作った時点（2026-12-22）のメモで、「コードはない」「未決定」「`wip/` の中のファイル」などの記述は当時のもの。素材は `src/main/resources/assets/sbwarmory/` にある。

# 引継書：EODロボットとガストーチの組み込み

作成 2026-12-22。モデル担当から実装担当へ。**素材だけで、ゲーム側のコードは何もない。** ゲーム内では一度も表示していない。

| 素材 | 場所 | 状態 |
|---|---|---|
| EODロボット（遠隔操作の車両） | `wip/eod_robot/` | 素材のみ。実装はこれから |
| ガストーチ（銃と同じ形式の道具） | `wip/gas_torch/` | 素材のみ。実装はこれから |
| RKG-3 対戦車手榴弾 | `rkg-3-grenade-model` ブランチ | `ccr-cdc30ba5-ckvanw` ブランチで実装済み（SPEC 1.8.1）。ここでは扱わない |

ボーンとアニメーションの一覧は、それぞれの `NOTES.md` にある。見た目は `*_preview.png`。

## 先に決めること（ユーザーに確認）

どちらも「モデルを作って」という依頼だけで、**何をする道具かは決まっていない**。

- EODロボット：操縦方法（SBW のモニターのような遠隔操作か）、できること（爆発物の除去、地雷・C4 の回収、水圧銃での破壊、車両の修理など）、体力、回収方法
- ガストーチ：用途（車両の修理、攻撃、着火など）、燃料（ボンベをアイテムにするか、耐久かエネルギーか）、SBW の `repair_tool` との違い

## 共通の注意

- モデルの前は -Z、ゲーム内の右は geo の -X。`wheelL*` は geo の +X 側
- テクスチャは 256×256、4 px/unit、UV は面ごと。`_e.png` は光る部分だけの画像
- `tools/fix_zfighting.py scan` はかけてある。EODロボットは 0 組。ガストーチは `flame_0`〜`flame_7` どうし（同時に 1 枚しか見せない）と `head`・`trigger` の 2 組（描かない面どうし）が出るが、どちらも問題ない。**ガストーチに `fix` をかけないこと**（炎の板が互いにずれる）
- 形を変えたいときはモデル担当へ。geo を直接直すと、作り直したときに消える（生成スクリプトはこのリポジトリに入っていない）

## ガストーチ

### 置き場所（`grenade_carbine` と同じ GeckoLib の銃にする場合）

| `wip/gas_torch/` の中 | `src/main/resources/assets/sbwarmory/` の中 |
|---|---|
| `models/bedrock/gun/gas_torch.geo.json` | `geo/gas_torch.geo.json` |
| `animations/bedrock/gun/gas_torch.animation.json` | `animations/gas_torch.animation.json` |
| `textures/bedrock/gun/gas_torch.png`、`gas_torch_e.png` | `textures/item/` |
| `gas_torch_icon.png`（128×128） | `textures/item/` など。インベントリや HUD 用 |

### 手がかり

- `GrenadeCarbineItemModel` が名前で取り出すボーン（`bone`、`fireRootNormal`、`0`、`camera`）は全部ある。同じ作りのクラスで動くはず
- **`idle` を必ず再生する。** 何も再生しないと、8 コマの炎が全部重なって見える。炎を出さない場面では、いつも `idle` か `reload` を再生しておく
- 流れは `fire`（点火 0.25 秒、最後のコマで止まる）→ `fire_loop`（押している間、0.4 秒ループ）→ `idle`
- 炎のコマ送りは `fire_loop` がしている（大きさ 0 と 1 の切り替え）。SBW 開発版の `scripts/guns/repair_tool.js` も同じ名前の `flame_#` を切り替えるので、両方は使わない
- 炎は透過で切り抜いた板。両面を描く cutout 系で描き、`_e` を重ねて光らせる
- 使い続ける道具の動作は、SBW の `RepairToolItem` が一番近い
- 炎の出口は geo 座標 `[0, 1.1, -8.9]`（`flame` ボーンの中心）、`flare` は `[0, 1.1, -10]`

### 調整が要るところ

- `Righthand` / `Lefthand` の位置と向きは、`grenade_carbine` を参考にした**仮の値**。ボンベを握る形に合わせて直す
- 手に持つときの表示設定（`models/displaysettings/`）は作っていない。`grenade_carbine.item.json` を写して始めるとよい
- LOD モデルは無い

## EODロボット

### 置き場所

| `wip/eod_robot/` の中 | `src/main/resources/assets/sbwarmory/` の中 |
|---|---|
| `models/bedrock/vehicle/eod_robot.geo.json` | 同じ階層。`geo/vehicle/` へは `build.gradle` がコピーする |
| `textures/bedrock/vehicle/eod_robot.png`、`eod_robot_e.png` | 同じ階層 |
| `animations/bedrock/vehicle/eod_robot.animation.json` | 同じ階層。GeckoLib で再生するなら `animations/` |

### 作り方は 2 通り（未決定）

1. **SBW のデータ駆動車両**：他の車両と同じく JSON で書く。車輪・`turret`・`barrel` は SBW が動かす。ただし**履帯・爪・補助履帯・アームの関節は動かない**（下の注意を参照）
2. **自前のエンティティ＋GeckoLib**：全部のアニメーションが使える。操縦や当たり判定は自分で書く

アームや爪を動かすなら 2 が向いている。SBW の遠隔操作はドローンが手本になる。私が読んだのは SBW の**開発版**で、データの `"Type": "RC"` と `RemoteControl` で実装されていた。0.8.9.0 / 0.8.9.1 で同じように使えるかは確かめていない。

### 寸法（ブロック単位、前 +Z・左 +X に直した値）

| 項目 | 値 |
|---|---|
| 車体と履帯の大きさ | 幅 0.85 × 長さ 1.38 × 高さ 約 0.54（甲板 0.38、後ろの箱の上 0.54） |
| カメラの上まで / アンテナの上まで | 約 1.29 / 1.34 |
| 補助履帯とアームを含む全体 | 幅 1.03、前へ 0.95、後ろへ 0.69 |
| `driver_camera` | `[0.163, 1.238, -0.25]` |
| `turret`（アームの旋回） | `[0, 0.375, 0.094]` |
| `barrel`（アームの上下） | `[0, 0.563, 0.094]` |

- `Collision` の箱は底を y = 0 に合わせる（SPEC 10.2）

### 注意

- 履板は `linkL#` / `linkR#`。SBW の履帯の仕組み（`trackMovL#` / `trackRotL#`）とは別物で、SBW のコードでは動かない。`drive` アニメーションを再生すると動く
- `drive` は 1 秒で約 0.85 ブロック進む速さ。速度に合わせて再生速度を変える
- `grab` のあとに開くときは `release` を使う（閉じた形から始まる）
- `reach` に戻りのアニメーションは無い。逆再生するか、必要なら作るので言ってほしい
- `turret` と `barrel` は初期の回転が 0 なので、コードから回転を上書きしてよい。`arm_lower`、`arm_upper`、`claw_*`、`flipper_arms` は**初期の回転を持っている**ので、上書きすると形が崩れる

## 確認してほしいこと

- [ ] 前後左右の向きが合っているか（ロボットのカメラは車両の左後ろ、ガストーチの炎は前）
- [ ] ガストーチ：待機中に炎が見えないか、手の位置、ボンベ交換の動き
- [ ] ロボット：地面にめり込んだり浮いたりしないか、履帯の回る向き
- [ ] `_e.png` の部分が夜に光るか
- [ ] 0.8.9.0 と 0.8.9.1 以降の両方で表示されるか

## 参考元と権利

形は特定の製品の再現ではなく、一般的な構成を基に新しく作った。写真は見ていない。ボーン名・縮尺・塗りの密度は SuperbWarfare のドローンと `repair_tool`、このリポジトリの `grenade_carbine` に合わせた。データのコピーはしていない。
