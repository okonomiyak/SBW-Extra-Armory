> **0.2.5 で実装済み。** 以下は素材を作った時点（2026-12-22）のメモで、「コードはない」「未決定」「`wip/` の中のファイル」などの記述は当時のもの。素材は `src/main/resources/assets/sbwarmory/` にある。実装は `EodRobotEntity`。

# EOD ロボット（爆発物処理ロボット）

SBW のドローン（遠隔操作の車両）と同じ形式の geo モデル。263 キューブ、面ごとの UV、4 px/unit、テクスチャ 256×256。前が -Z、y = 0 が地面。
特定の実機の再現ではなく、履帯式の処理ロボットに共通する構成をまとめたもの。

| ファイル（`assets/<modid>/` の下） | 内容 |
|---|---|
| `models/bedrock/vehicle/eod_robot.geo.json` | モデル |
| `textures/bedrock/vehicle/eod_robot.png` | テクスチャ |
| `textures/bedrock/vehicle/eod_robot_e.png` | 発光する部分だけ（前照灯・カメラの LED・動作ランプ） |
| `animations/bedrock/vehicle/eod_robot.animation.json` | 下の表 |

## ボーン

- `turret`（アームの旋回）> `barrel`（アーム全体の上下）> `arm_lower` > `arm_upper` > `wrist` > `claw_l` / `claw_r`
- `arm_upper` > `disruptor`（水圧銃）> `muzzle_disruptor`（発射位置）
- `camera_yaw` > `camera_pitch` > `driver_camera`（操縦カメラの位置）
- `flipper` > `flipper_arms`（前の補助履帯。段差を越えるときに下ろす）
- `wheelL0`〜`wheelL5` / `wheelR0`〜（SBW のコードが回す名前）、`linkL0`〜`linkL31` / `linkR0`〜（履板）
- `driver_3p_camera`、`seat_1`

## アニメーション（`animation.eod_robot.…`）

| 名前 | 内容 |
|---|---|
| `idle` | カメラが見回す（6 秒ループ） |
| `drive` | 車輪と履帯（1 秒ループ、約 13.6 unit 進む） |
| `reach` | アームを前の地面へ伸ばす（1.2 秒） |
| `grab` / `release` | 爪を閉じる／開く（0.4 秒） |
| `disruptor_fire` | 水圧銃の反動（0.35 秒） |
| `climb` | 補助履帯を下ろす（0.6 秒） |

履板（`link…`）は SBW のコードでは動かない。動かすには `drive` を再生する。
