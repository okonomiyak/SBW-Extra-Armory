# SBW Extra Armory 仕様書

最終更新: 2026-10-01 (mod_version 0.2.3、SuperbWarfare 0.8.9.0 / 0.8.9.1+ 両対応の単一jar)

HANDOVER.md(開発経緯・詰まった箇所のメモ)、README.md(利用者向け概要)とは別に、実装されている全アイテム/エンティティ/エフェクト/設定値を機能単位でまとめた技術仕様書。

---

## 1. 擲弾・投射武器

### 1.1 クラスター擲弾 (`cluster_grenade`)
- 手投げ。構えて離すと投げる(`UseAnim.SPEA`, `releaseUsing`)。
- `GunGrenadeEntity`継承。着弾約8tick前を検知して、通常のグレネード3発に分裂して着弾する。
- ランチャー専用弾薬版 `cluster_grenade_ammo` あり(手投げ不可、`grenade_carbine`のアンダースラング用)。

### 1.2 スモーククラスター擲弾 (`smoke_cluster_grenade`)
- クラスター擲弾と同じ分裂挙動。分裂先が`M18SmokeGrenadeEntity`(発煙弾)。
- ランチャー専用弾薬版 `cluster_smoke_ammo` あり。

### 1.3 スプリンググレネード (`spring_grenade`)
- `HandGrenadeEntity`継承。構えて離すと投げる。
- フューズ30tick。爆発4tick前に真上へ1.5ブロック瞬間移動してから起爆(S字地雷方式)。
- ダメージ/爆発ダメージはベース値の2/3。

### 1.4 投げナイフ (`throwing_knife`)
- SuperbWarfareの汎用弾`ProjectileEntity`継承。ヘッドショット倍率(`.headShot()`)・脚ショット倍率(`.legShot(1f)`)を明示設定。
- `.velocity()`を実際の投擲速度と一致させてあるため、速度依存ダメージ減衰の影響を受けない。
- 無重力(まっすぐ飛ぶ)。

### 1.5 昏睡グレネード (`coma_grenade`)
- `HandGrenadeEntity`継承。ダメージ・爆発ダメージともに0(非殺傷)。
- 着弾(`onHit`)時に半径5ブロック以内の`LivingEntity`全員に**昏睡効果を1秒(20tick)** 付与。
- `super.onHit()`は呼ばない — ダメージ0だとSBW側の爆発処理が「不発弾」扱いにして自壊しないため、`discard()`を自前で呼んでいる。
- 見た目はスモーククラスター擲弾のモデルを流用し、テクスチャ全体を青系に色相統一したもの(`textures/item/coma_grenade.png`)。専用の`GeoEntityRenderer`/`GeoModel`で描画(理由は1.6参照)。

### 1.6 実装上の注意: `HandGrenadeEntity`系のレンダリング
`HandGrenadeEntity`は`getModel()`/`getModelInstance()`等を自前でオーバーライドしており、SBW汎用の`BasicProjectileRenderer`(エンティティ登録名からモデルパスを自動導出する仕組み)を使うと**SBWの素の手榴弾モデルが表示されてしまう**(`GunGrenadeEntity`系にはこの問題はない)。`HandGrenadeEntity`を継承する自作エンティティ(`spring_grenade`, `coma_grenade`, `flashbang_grenade`, `stun_grenade`)は、GeckoLib純正の`GeoEntityRenderer`+専用`GeoModel`を使うこと。
- インベントリのアイコン: クラスター擲弾・スモーククラスター擲弾・スプリンググレネードと同じく、アイテムモデルは`forge:separate_transforms`で、手に持つと3Dモデル(`<id>_base`=`builtin/entity`のGeckoLib描画)、GUIでは128×128の立体風アイコン(`<id>_icon`)。昏睡・フラッシュバン・スタンのアイコンは、スモーククラスター擲弾のアイコンを各テクスチャの色に塗り替えて作った(テクスチャ同士がピクセル単位で同じ配置なので、色の対応表を作って置き換え)。

### 1.7 フラッシュバン (`flashbang_grenade`)
- `HandGrenadeEntity`継承。構えて離すと投げる。跳ねて転がり、フューズ30tick(1.5秒)で起爆。ダメージ・ブロック破壊なし。
- 起爆はSBWの`FastThrowableProjectile`が寿命切れで呼ぶ`causeExplode(Vec3)`をオーバーライドして、爆発の代わりに閃光を出す。
- 半径12ブロック以内で、閃光点との間に視線を遮るブロックがない(`ClipContext.Block.VISUAL`、ガラスは透過)`LivingEntity`に**フラッシュバン効果**(5.3節)を付与。
- 効果時間 = 最大140tick(7秒) × (1 − 距離/半径) × 向き係数、最低20tick。向き係数は閃光の方を向いていれば0.5〜1.0、背を向けていても0.35。
- 演出: `FLASH`/`END_ROD`/`CLOUD`パーティクル、高ピッチの爆発音+花火の破裂音。見た目はスモーククラスター擲弾のモデルに淡いグレーのテクスチャ。

### 1.8 スタングレネード (`stun_grenade`)
- フラッシュバンと同じ投擲・フューズ方式。起爆時、半径6ブロック以内で遮蔽(`ClipContext.Block.COLLIDER`)のない`LivingEntity`に**SBW本体のショック効果**(`superbwarfare:shock`、テーザー銃と同じ)を付与。
- ショックの中身はSBW側の仕様: 移動速度-10(その場から動けない)、付与時に電撃1.25ダメージ+感電音、以降1秒ごとに1.25ダメージ。
- 効果時間は中心80tick(4秒)〜端20tick。投げた本人を効果の発生源として渡すので、ダメージは投擲者のものとして扱われる。**投げた本人も範囲内なら被弾する**(仕様)。
- 演出: `ELECTRIC_SPARK`/`FLASH`パーティクル、SBWの`ELECTRIC`音+破裂音。テクスチャは黄色系。

### 1.8.1 RKG-3 対戦車手榴弾 (`rkg_3`)
- 構えて離すと投げる(初速1.2、他の手榴弾は1.5)。10tick後に傘が開き、水平速度を毎tick0.85倍、落下速度を最大0.6ブロック/tickに抑えて頭から落ちる。時限信管はなく、当たった瞬間に起爆。
- 威力は直撃に集中: 直撃450(SBWのRPG対戦車弾と同じ)、爆発は10・半径2だけ。至近弾ではほぼ効かない。直撃が乗り物に効く発数の目安は10.1.1節のRPG対戦車弾と同じ(AAV7は側面3発)で、最後の運転者が投げても直撃が通る(`OwnVehicleRpgDamage`)。
- `GunGrenadeEntity`を継承するので、アクティブ防御の`@gun_grenade`(既定)で迎撃される。同クラスの射手付きコンストラクタは種類が`superbwarfare:gun_grenade`に固定されるため使わず、自前の種類で作る。
- 描画はGeckoLibの`GeoEntityRenderer`(`geo/rkg_3.geo.json`、`animations/rkg_3.animation.json`)。向きは実際の移動方向から計算する(SBWの弾のヨー/ピッチは0.8.9.0と0.8.9.1で符号が逆のため)。傘は開くまで`chute`ボーンを隠す。手持ちはJavaモデル`models/item/rkg_3.json`。素材は`rkg-3-grenade-model`ブランチの`wip/rkg_3/`から。

### 1.9 実装上の注意: 閃光・電撃の遮蔽判定
地面に止まったグレネードは床ブロックの表面か、わずかに内側にある。バニラの`VoxelShape.clip`は光線の始点がブロック形状の内側にあると即「命中」を返すため、グレネード座標をそのまま使うと全員が遮蔽扱いになる。1.7/1.8は判定点を0.25ブロック持ち上げている(`CLEARANCE`)。

---

## 2. 銃火器

### 2.1 グレネードランチャー (`grenade_carbine`)
- データ駆動銃(`assets|data/sbwarmory/sbw/guns/grenade_carbine.json`)。
- 単発(`Magazine` 1)のグレネード専用。弾種は`AmmoType`の2つで、クラスター擲弾弾薬(`cluster_grenade_ammo`、爆発、枠`Explosive`)とスモーククラスター擲弾弾薬(`cluster_smoke_ammo`、煙、枠`Smoke`、ダメージ・爆発0)。ライフル弾は撃てない(以前の説明にあった「通常ライフル弾+アンダースラング枠」は古い記述)。
- モデル(2026-12-02差し替え): ユーザー提供の単発ランチャー型(元ファイル名`smoke_launcher`、テクスチャ256×256)。`geo/grenade_carbine.geo.json`とLOD`geo/lod/grenade_carbine.geo.json`を置き換え、`sbw/guns/grenade_carbine.json`の`LODModel`をLODに向けた。`GrenadeCarbineItemModel`が反動を`fireRootNormal`骨に掛けるので(無いとNPE)、`bone`と`0`の間に空の`fireRootNormal`(ピボット=引き金)を追加。リロードアニメは旧モデルの動きを新しい部品に当てはめた仮のもの: 前部の筒`qian`が前へ3.5px滑って開き、弾`bullet`を下から込めて閉じる。モデルで右手`Righthand`が`qian`の子になっているので、右手は逆向きに動かしてグリップに残す。覗き込み(ADS)の位置合わせ定数(`ADS_X`等)は旧モデルの値のままなので、実機でずれていれば要調整。アイコン2枚(インベントリ・HUD)はモデルから描き直した。
  - 2026-12-03: ユーザーが改良したLODモデル(立方体161個、テクスチャもLODの使う部分を描き直し)を本体モデルにも使うことにし、`geo/grenade_carbine.geo.json`をLODと同じ内容にした(識別子だけ`geometry.smoke_launcher`)。アイコンも描き直した。

### 2.2 SRAW / SRAWミサイル (`sraw_launcher` / `sraw_missile`)
- `GunGrenadeEntity`継承、`GuidedMissile`マーカーインターフェース実装(3.4節参照)。
- 誘導方式: 発射5tick後から、毎tick撃った本人の視線方向(64ブロック先)へ8%(`TURN_FACTOR=0.08`)ずつ機体を曲げる。
- 描画は素のSBW `BasicProjectileRenderer`のまま(専用モデルは手持ちアイテムのみ)。
- **未解決の既知バグ**: GeckoLibの`GeoModel.getAnimation`で`NullPointerException`が発生することがある。再現条件未特定、調査は中断中。

---

## 3. 巡航ミサイル要請システム

### 3.1 巡航ミサイル指示機 (`laser_designator`, 表示名「巡航ミサイル指示機」)
- 右クリック: 照準トグル(ON/OFF、`Aiming`タグ)。`CONSUME`を返し腕振りモーションは出さない。
- 照準中: スクロールでズーム(1.5〜8.0倍、`ZOOM_STEP=0.5`)。スコープ演出は`superbwarfare:textures/overlay/spyglass/spyglass.png`(横長楕円ビネット、`SCOPE_SCALE=1.35`, `SCOPE_ASPECT=21:9`)+距離表示(`hud.sbwarmory.distance`)。
- 照準中に左クリック長押し(既定`LOCK_TICKS=30` = 1.5秒)で発射要求。長押し中は進捗バー(赤)を表示、左クリックの通常動作(採掘/攻撃)は照準中のみ無効化。
- 発射: サーバー側で再検証後、`CruiseMissileEntity`を着弾地点上空150ブロック(`SPAWN_HEIGHT_ABOVE_TARGET`)に生成。使用したスタックは1消費(クリエイティブ除く)。全プレイヤーへ`chat.sbwarmory.cruise_missile_inbound`(赤太字)をブロードキャスト。
- モデル: 独自3Dモデル(通称"soflam")。ネットワーク: `FireCruiseMissilePacket`(クライアント長押し完了→サーバーへ発射要求)。

### 3.2 巡航ミサイル (`cruise_missile`)
- 着弾地点上空150ブロックに出現 → `warmupSeconds`秒(既定5)待機 → `fallSpeed`(既定4.0ブロック/tick)で落下 → 着弾。
- `FastThrowableProjectile`が独自に毎tick raycastして`onHit()`を呼ぶため、`onHit`を直接オーバーライドして確実に起爆させている(`noPhysics`だけでは不十分)。水没・`VehicleEntity`/`LivingEntity`との接触でも即起爆。
- ダメージ判定: 着弾点中心に一辺`footprintSize`(既定30)×高さ`damageHeight`(既定24)の直方体。`LivingEntity`に`damage`(既定114514)、`VehicleEntity`(乗り物、LivingEntityではないので別枠)に`vehicleDamage`(既定114514)。
- ブロック破壊は`explosionRadius`(既定15)の別枠爆発。
- 空襲サイレン: 発射1.5秒後(`SIREN_DELAY_TICKS=30`)から`sirenLoopTicks()`(既定60tick=3秒)ごとに再生。音源は**着弾地点の地上**(待機中は上空150ブロックにいるため、そこを音源にすると距離減衰でほぼ聞こえない)。音量は`sirenVolume`(既定1.0、0でミュート)×16。
- 着弾演出: `MushroomCloudEntity`(6フレームのビルボードアニメ、80tick寿命)+`MUSHROOM_PUFF`パーティクル+爆発パーティクル群。

### 3.3 野獣ミサイル指示機 / 野獣ミサイル (`beast_missile_designator` / `beast_missile`)
- `LaserDesignatorItem`/`CruiseMissileEntity`のサブクラス。操作系・ダメージ設定は共通。
- 差分: サイレンがSuperbWarfareの「senpai」モブの唸り声(`growl.ogg`、約26秒)。`sirenLoopTicks()`を520(約26秒)にして基本1回しか鳴らないようにしてある。
- 飛来時間が2倍(`flightTimeScale()=2.0`、待機時間・落下速度の両方に効く)。
- 着弾演出: キノコ雲の代わりに岩の欠片(`rock_debris`パーティクル、重力あり、60個放射状)+`yarimasune.ogg`(SBWのsenpai待機ボイスの1つ、専用`SoundEvent`として再登録)。
- 見た目は巡航ミサイルと同一モデルの流用(専用アセットなし)。

### 3.4 誤爆防止: `GuidedMissile`マーカーインターフェース
`SrawMissileEntity`と`CruiseMissileEntity`(→`BeastMissileEntity`も継承で自動的に)は`GunGrenadeEntity`を継承しているため、グレネード判定を行う仕組み(3.5のアクティブ防御システム等)が誤って対象にしてしまう。個別クラス名での除外は今後増える missile 種類のたびに漏れるので、`GuidedMissile`インターフェースを実装させて一括除外する設計にしてある。

### 3.5 アクティブ防御システム (`active_defense_system`)
- 設置型(アイテムを地面に右クリック)。専用GeckoLibモデル(トライポッド+八角柱本体+迎撃弾クラスター6基)。
- 毎tick、`radius`(既定5ブロック)以内で**サーバー設定`activeDefenseSystem.targets`に載っているもの**を索敵し、即座に`discard()`で無力化(`ActiveDefenseTargets`)。リストの書き方:
  - エンティティID(例`superbwarfare:rgo_grenade`)、エンティティタグ(`#mod:tag`)
  - グループ(他アドオンの派生クラスもまとめて対象): `@gun_grenade`=SBWの40mm擲弾`GunGrenadeEntity`系(この MOD のクラスター擲弾も含む。`GuidedMissile`実装の自作誘導ミサイルは除外)、`@hand_grenade`=SBWの手榴弾`HandGrenadeEntity`系(スプリング/昏睡/閃光/スタンも含む)、`@lrtactical`=LesRaisinsの投擲物(下記)
  - 既定値は従来と同じ動き: `@gun_grenade`, `@hand_grenade`, `@lrtactical`, `superbwarfare:m18_smoke_grenade`, `minecraft:tnt`, `minecraft:creeper`
  - クリーパーはリストに入っていても**膨張中**(`getSwellDir() > 0`)のときだけ。プレイヤーは常に対象外。
  - リストは設定値が変わるたびに読み直すので、ゲーム中に`sbwarmory-server.toml`を書き換えて保存すると(Forgeがファイルの変更を検知して読み直す)設置済みの装置にもすぐ効く(半径・クールダウン・耐久は設置時に読む)。不明な`@グループ`は警告ログを出して無視、存在しないID・タグは単に何にも一致しない。
  - SBWの飛び道具で既定では対象外のもの(必要ならIDで追加): `rgo_grenade`(RGO手榴弾。SBWで`HandGrenadeEntity`を継承していないため`@hand_grenade`に入らない)、`mortar_shell`、`rpg_rocket_standard`/`rpg_rocket_tbg`、`small_rocket`、`cannon_shell`など(すべて`superbwarfare:`)。
- 迎撃は`cooldownSeconds`(既定5秒)に1回まで。
- 装置自体は`health`(既定1)で脆く、`isPickable`/`isAttackable`/`hurt`を実装して殴って壊せる。
- **ソフト依存対応**: 「LesRaisins Tactical Equipments」(`me.xjqsh.lrtactical`)導入時、そのMod製の投擲グレネード全種(通常/スモーク/スティッキー/スタン/エフェクトクラウド)も迎撃対象になる。`Class.forName("me.xjqsh.lrtactical.entity.ThrowableItemEntity")`(共通基底クラス)をリフレクションで解決する形で、build.gradleに依存追加はしていない(未導入でもクラッシュしない)。爆発後に残るガス雲エンティティ(`SpEffectCloudEntity`、バニラ`AreaEffectCloud`継承)はこの基底を継承しないため、対象から自然に除外される。

### 3.6 高度な的 (`advanced_target_deployer` / `advanced_target`)
- SBWの的(`TargetEntity`)のサブクラス`AdvancedTargetEntity`。倒れ→復活、命中音、SBWのダメージ表示などはすべて`instanceof TargetEntity`で動くため継承で同じ挙動になる。見た目もSBWの`TargetRenderer`をそのまま流用。
- 設置: 展開アイテム(`advanced_target_deployer`)をブロックに右クリック。プレイヤーの方を向いて置かれる。
- 素手で右クリック: 的の向きをプレイヤーに合わせ、**設定画面**を開く(最大体力1〜1024 / 防御力0〜30 / 防具強度0〜20。バニラの属性上限)。「完了」でC2Sパケット`SetAdvancedTargetPacket`を送信、サーバーが距離8ブロック以内・的の種別を検証し、範囲にクランプして属性の基礎値へ設定、体力全快。属性はエンティティNBTに保存される。スニーク+素手右クリックで回収。
- 命中時はアクションバーに「ダメージ(防具前) → 防具後 | 残り体力 / 最大体力」を表示(`LivingHurtEvent`のLOWESTで防具前の値を控え、`LivingDamageEvent`で表示)。SBWの表示は防具前のダメージのみ。

---

## 4. 頭防具

### 4.1 暗視ゴーグル (`night_vision_goggles` / `night_vision_goggles_red`)
- **本物の`ArmorItem`(HEADスロット)**。素材はレザー相当(防御力1)を流用。
- GeckoLibの`GeoArmorRenderer`+`armorHead`ボーン(`pivot=[0,24,0]`必須、プレイヤーモデルの頭座標系に合わせる)で専用3Dモデルを描画。5%大きめにスケール(`withScale(1.05F)`)してバニラの頭とのZファイティングを回避。
- 装備中(頭スロットに入っている間)、`inventoryTick`でバニラ`NIGHT_VISION`効果を継続付与。残り210tick未満になったときだけ240tickに延長する(バニラは残り200tickで点滅し始めるので、その手前で延長。延長のたびに効果更新パケットが飛ぶため、毎tickは延長しない)。
- **Nキー**(`ModKeyMappings.TOGGLE_NIGHT_VISION`)でON/OFFトグル可能。NBTの`Active`フラグ(既定true)で管理、`ToggleNightVisionPacket`でサーバーに反映。
- 緑エフェクトは**一人称視点かつ効果ON**の時だけ有効。当初はバニラPostChain(`GameRenderer#loadEffect`)を使う専用シェーダーJSONだったが、Rubidium/Oculus系の軽量化Modを併用する実機環境でPostChainがシェーダーパック未選択でも黙って無効化される事例が確認されたため、**HUDレイヤーへのブレンド描画方式に切り替え済み**(`ClientForgeEvents#drawNightVisionOverlay`)。Sodium系Modの影響を受けない。`ClientModEvents#onRegisterGuiOverlays`で`RegisterGuiOverlaysEvent#registerBelowAll`(ID `night_vision`)として登録し、HUDの一番下に描くので、ホットバー・体力・照準などはゴーグルの色・ノイズ・視野の影響を受けずに上に表示される(以前は`RenderGuiEvent.Post`でHUDごと緑になっていた)。バニラの画面端の暗がり(vignette)と同じく、描く間は深度テストと深度書き込みを切る。HUDごと描かれないので、F1でHUDを消すと暗視の見た目も消える。旧`shaders/post/night_vision.json`は削除済み。
- 見た目はEscape from Tarkov風の暗視装置(明るい蛍光グリーン、ざらつき、楕円の視野)。画面全体に次の5層を順に描く(定数は`NVG_*`):
  1. 色: `(0.22, 1.0, 0.12)`を`DST_COLOR × ZERO`で乗算(明暗はほぼ緑チャンネルで残し、赤青をわずかに残して黄緑寄りに)。
  2. 増幅: 白を`DST_COLOR × ONE`(=dst×2)で描いて明るさを2倍。
  3. 黒の持ち上げ: `(0.01, 0.045, 0)`を加算(`ONE × ONE`)、真っ黒を避ける。
  4. ざらつき: `textures/overlay/nvg_noise.png`(256×256、128中心の灰色ノイズ、標準偏差17)を`DST_COLOR × SRC_COLOR`(=dst×src×2)で、画面1ピクセルに1テクセルのタイル貼り。毎フレーム位置と左右反転をランダムに変える。
  5. 視野: `textures/overlay/nvg_vignette.png`(512×256、楕円の外が黒、縁に向かってなだらかに暗くなるアルファ)を画面全体に引き伸ばして通常のアルファ合成。線形補間を有効にしてある。
- 2枚のテクスチャは手描きではなくスクリプトで生成したもの。見た目の調整は`NVG_*`定数と、この2枚を作り直して行う。
- `night_vision_goggles_red`は`NightVisionGogglesItem`のサブクラスで、`createRenderer()`だけオーバーライドしてモデル/テクスチャを差し替えている(ロジックは全部継承)。`createRenderer()`には`@OnlyIn(Dist.CLIENT)`が必須(付け忘れるとアイテム登録時に専用サーバーがクラッシュする、詳細は14章)。

### 4.2 ヘルメット (`helmet_blue` / `helmet_red`)
- ゴーグル無し、効果無しの見た目だけ版。汎用`HelmetItem`クラス1つでモデル/テクスチャだけコンストラクタ引数で差し替え。

---

## 5. ステータス効果・消費アイテム

### 5.1 昏睡 (`coma`)
- 移動速度 **-60%**(`MULTIPLY_TOTAL`)。攻撃力への影響なし。
- 画面はバニラ`Blindness`を付け続けることで暗闇状態を維持(専用の画面シェーダーは作っていない)。毎tick確認し(`isDurationEffectTick`を常時true)、残り30tick未満になったときだけ40tickに延長(バニラの暗闇の霧は残り20tickから薄れ始めるので、その手前で延長)。昏睡が切れた後も最大2秒は暗闇が残る。
- 効果アイコン: `textures/mob_effect/coma.png`(ユーザー提供、16x16)。

### 5.2 アイスティー (`iced_tea`)
- バニラの`FoodProperties`機構をそのまま使用(専用Itemクラス不要)。
- 食べると**確定で昏睡10秒(200tick)** を付与(`effect(..., 1.0F)`)。
- 早食い(`fast()`)。アイコンはユーザー提供の専用テクスチャ。

### 5.3 フラッシュバン (`flashbang`)
- プレイヤー: 画面全体を白で塗りつぶす(`ClientForgeEvents#onRenderFlashbang`。`RenderGuiEvent.Post`を`EventPriority.LOWEST`で購読し、スコープ/暗視ゴーグルの描画より上に重ねる)。残り40tick(`FADE_TICKS`)から線形にフェードアウト。
- F1でHUDを隠すとバニラはHUD描画自体を飛ばすため、効果中は`hideGui`を毎tick解除している(F1で回避できないように)。
- モブ: 効果中は毎tick`setTarget(null)`+ナビゲーション停止(見失って立ち止まる)。
- 効果アイコン: `textures/mob_effect/flashbang.png`(自作16x16)。

---

## 6. ブロック

### 6.1 コンクリートバリア (`concrete_barrier`)
- ジャージー型防護壁。1ブロックで2形状:
  - `top=false`(下が空気/他ブロック): 太い5段土台
  - `top=true`(下が同じバリア): 細い直線壁
- 向き(`axis`: x/z)は設置方向に追従、積むときは下と同じ向きを継承。下を壊すと自動で`top=false`に戻る。
- 当たり判定はJavaの`VoxelShape`とモデルJSONの`from`/`to`を手動で一致させてある。

### 6.2 コンクリートブロック (`concrete_block`)
- バリアと同じ風化コンクリートテクスチャを全面に貼った普通の立方体。バニラ`Block`クラスそのまま。

共通: 耐久5.0/爆発耐性30、`requiresCorrectToolForDrops`、石音、自身をドロップ。

---

## 7. 鍛冶台設計図 (現状クリエイティブのみ入手可)

| 設計図 | base | addition | 生成物 |
|---|---|---|---|
| `sraw_missile_blueprint` | `superbwarfare:epic_material_pack` | `superbwarfare:ancient_cpu` | `sraw_missile` |
| `grenade_carbine_blueprint` | `superbwarfare:rare_material_pack` | `minecraft:dispenser` | `grenade_carbine` |

いずれも`minecraft:smithing_transform`。設計図自体を入手するレシピは未設定。

---

## 8. クラフトレシピ一覧

| 生成物 | レシピ内容 |
|---|---|
| `cluster_grenade_ammo` | 形状(XYX): `superbwarfare:hand_grenade` + `superbwarfare:grenade_40mm` |
| `cluster_smoke_ammo` | 形状(XYX): `superbwarfare:m18_smoke_grenade` + `superbwarfare:grenade_40mm` |
| `cluster_grenade`(手投げ版) | 無形: `cluster_grenade_ammo` + `minecraft:gunpowder` |
| `smoke_cluster_grenade`(手投げ版) | 無形: `cluster_smoke_ammo` + `minecraft:gunpowder` |
| `spring_grenade` | 無形: `superbwarfare:hand_grenade` + `minecraft:gunpowder` |
| `throwing_knife` | 無形: `minecraft:diamond_sword` 単品 |
| `laser_designator` | 無形: `minecraft:spyglass` + `superbwarfare:large_anti_ground_missile` |
| `sraw_missile` | 鍛冶台(7章参照) |
| `grenade_carbine` | 鍛冶台(7章参照) |
| `helmet_blue` | 無形: `minecraft:leather_helmet` + `minecraft:blue_dye`、または`helmet_red` + `minecraft:blue_dye` |
| `helmet_red` | 無形: `minecraft:leather_helmet` + `minecraft:red_dye`、または`helmet_blue` + `minecraft:red_dye` |
| `night_vision_goggles` | 無形: `helmet_blue` + `superbwarfare:thermal_imaging_goggles` |
| `night_vision_goggles_red` | 無形: `helmet_red` + `superbwarfare:thermal_imaging_goggles` |
| `concrete_block` | 形状(XXX/X_Y/YYY): `minecraft:sand`×4 + `minecraft:gravel`×4 |
| `concrete_barrier` | 無形: `concrete_block` 単品 → **2個** |
| `iced_tea` | 無形: `minecraft:glass_bottle` + `minecraft:ice` + `minecraft:sugar` + `minecraft:poppy`(ケシ=眠り薬のネタ) |
| `coma_grenade` | 無形: `superbwarfare:m18_smoke_grenade` + `iced_tea` |
| `flashbang_grenade` | 形状(\_A\_/BCB/BDB、SBWのM18発煙弾と同じ形): A=`minecraft:tripwire_hook`, B=`minecraft:iron_nugget`×4, C=`minecraft:glowstone_dust`, D=`minecraft:gunpowder` → **2個** |
| `stun_grenade` | 形状(\_A\_/BCB/BDB): A=`minecraft:tripwire_hook`, B=`minecraft:iron_nugget`×4, C=`superbwarfare:taser_electrode`, D=`superbwarfare:cell` → **2個** |
| `rkg_3` | 形状(ACA/ACA/WTW): A=鉄インゴット×4, C=`superbwarfare:high_energy_explosives`×2, W=`minecraft:white_wool`×2, T=`minecraft:tripwire_hook` → **2個** |
| `beast_missile_designator` | 無形: `laser_designator` + `iced_tea` |
| `active_defense_system` | 形状(HSH/PCP/T\_T): H=`superbwarfare:hand_grenade`×2, S=`superbwarfare:seeker`, P=`superbwarfare:steel_ingot`×2, C=`superbwarfare:ancient_cpu`, T=`superbwarfare:steel_pipe`×2(グレネード・TNT・クリーパーを封じる強さなので、古代CPUを要求する高価なレシピ) |
| `advanced_target_deployer` | 無形: `superbwarfare:target_deployer` + `minecraft:comparator` + `minecraft:iron_ingot` |

車両(10章)はSBWの車両組立台レシピ(`superbwarfare:vehicle_assembling`)。材料は10.1節の表を参照。

未設定(クリエイティブのみ入手可): 9章の無限弾薬・給電アイテム3種(管理用)、`tab_icon`(タブのアイコン用)、設計図2種、`sraw_launcher`(2.2節のNPEが未解決のため保留)。SBWでは設計図は戦利品からしか出ない(SBWのレシピは設計図の複製だけ)が、本Modは設計図を戦利品テーブルに追加していないため、**サバイバルでは設計図が手に入らず、それを使う`grenade_carbine`と`sraw_missile`も事実上クリエイティブ専用**。

---

## 9. 無限弾薬・給電アイテム (すべてクリエイティブ専用、レシピ未設定)

SuperbWarfareの弾薬/乗り物系リソースを「持っているだけ」で無限化する管理者/検証用アイテム群。SBW本体のCreative Ammo Boxと同じ「携帯するだけで効く」思想だが、対象を用途別に3アイテムへ分割してある。

見た目: 弾薬箱2つ(9.1/9.2)はSBWのCreative Ammo Boxの立体モデル(`superbwarfare:item/creative_ammo_box`、0.8.9.0と0.8.9.1+で同一)を親にして、テクスチャのキー`2`だけ自前に差し替えている。テクスチャはSBWのものの紫(色相300°付近)だけを置き換えた色違いで、一種類無限弾薬箱がシアン、ビークル無限弾薬箱が緑。バッテリーパック(9.3)は平らなスプライトのまま。

### 9.1 一種類無限弾薬箱 (`infinite_ammo_box`)
- 対象: プレイヤー自身の持ち弾プール(SBWの`Ammo`列挙型: `HANDGUN`/`RIFLE`/`SHOTGUN`/`SNIPER`/`HEAVY`のうち**選択した1種類のみ**)。
- `inventoryTick`で毎tick、選択中の弾種が上限(`Ammo#getLimit()`)未満なら上限まで補充(`Ammo#set`)。手に持っていなくてもインベントリのどこかにあれば効く。
- 弾種選択: TACZの単一種弾薬箱と同じUX。アイテムをカーソルで持ち上げ、インベントリ内のSBW弾薬/弾薬箱アイテム(`AmmoSupplierItem`のインスタンス)をクリック(`overrideStackedOnOther`)すると、そのアイテムの弾種(`AmmoSupplierItem#getType()`)に設定される。**クリエイティブモードのプレイヤーのみ**この切り替えが効く(サバイバルプレイヤーがクリックしても無反応)。
- 選択中の弾種はNBT `AmmoType`(文字列)で保持。ツールチップに現在の弾種名(該当色)を表示。

### 9.2 ビークル無限弾薬箱 (`vehicle_ammo_box`)
- 対象: 現在騎乗中のSuperbWarfare `VehicleEntity`が持つ**全武器スロット**+デコイ(スモーク/チャフ)。弾種選択UIは無し(無条件で全部補充)。
- 武器: `VehicleEntity#getGunDataMap()`の全キーに対し`modifyGunData`で`GunData.ammo`(弾倉、`GunProp.MAGAZINE`が上限)と`GunData.backupAmmoCount`(予備弾、上限プロパティが無いため`999999`固定)の両方を補充。`VehicleEntity#getAmmo(GunData)`は弾倉が無い武器(`MAGAZINE<=0`)だと`backupAmmoCount`だけを表示/判定に使うため、両方触らないと「補充されない」ように見える(実際にハマった箇所)。`modifyGunData`は呼ぶたびに武器データ全体を保存し、強制フラグ付きで全員に同期するため、先に読み取りで確認して減っている武器にだけ呼ぶ(以前は毎tick全武器に呼んでいた)。
- デコイ: `VehicleEntity#getDecoyCount()`/`setDecoyCount()`(乗り物本体の同期int値、GunDataとは別管理)を`DefaultVehicleData#getDecoyMagazineSize()`まで補充。デコイ非搭載の乗り物は上限0のため自動的に何もしない。

### 9.3 無限給電バッテリーパック (`vehicle_battery_pack`)
- 対象: 現在騎乗中の乗り物のエネルギー残量。`VehicleEntity#hasEnergyStorage()`で対応乗り物か判定し、`getEnergy() < getMaxEnergy()`なら`setEnergy(getMaxEnergy())`。

いずれも実装はリフレクション不要の通常のSBW公開APIで完結しており、`build.gradle`の追加依存も不要(既存のSBW `modImplementation`のみで完結)。

---

## 10. 車両

すべてSBWのデータ駆動車両。性能・座席・当たり判定は`data/sbwarmory/sbw/vehicles/<id>.json`、モデル/テクスチャは`assets/sbwarmory/sbw/vehicles/<id>.json`(0.8.9.1+用の`Models`と0.8.9.0用の`Model`を併記、11章)。モデルは`models/bedrock/vehicle/<id>.geo.json`(1.1倍スケール=22unit/m基準のBedrock形式、ユーザー提供)。
入手はSBWのコンテナアイテム(設置で展開)。`RegisterContainersEvent`でSBW側のコンテナ一覧にも載せている。

### 10.1 車両一覧

| ID | 表示名 | クラス | エンジン | 座席 | 武装 | 組立レシピ(主な材料) |
|---|---|---|---|---|---|---|
| `probox_wagon` | 商用ワゴン | `CivilianCarEntity` | Wheel | 4 | なし | 鋼鉄ブロック2/チェスト/中型バッテリー/タイヤ4/大型モーター |
| `hiace_van` | 大型バン | `CivilianCarEntity` | Wheel | 9(前2・2列目3・荷室4) | なし | 同上 |
| `luxury_sedan` | 黒塗りの高級車 | `CivilianCarEntity` | Wheel | 4 | なし | 同上 |
| `probox_mg` | 商用ワゴン 7.62mm機銃搭載型 | `CivilianCarEntity` | Wheel | 5(席2=射手) | 7.62mm機銃 | 鋼鉄ブロック2/中型バッテリー/タイヤ4/大型モーター/軽武装モジュール |
| `motorcycle` | オフロードバイク | `MotorcycleEntity` | Wheel | 2 | なし | 鋼鉄ブロック/小型バッテリー/タイヤ2/モーター |
| `hovercraft` | 武装ホバークラフト | `HovercraftEntity` | Ship(+陸上走行) | 5(席1=射手) | 7.62mm機銃 | SBWスピードボートと同じ |
| `assault_boat` | 密閉式アサルトボート | `CivilianCarEntity` | Ship | 5 | 前部RWS重機関銃+後部機銃 | SBWスピードボートと同じ |
| `aav7` | AAV7 水陸両用強襲車 | `ArmoredVehicleEntity` | Track(浮力あり) | 8(席0=操縦兼砲手、席1=車長、2〜7=兵員) | 40mm自動擲弾銃+12.7mm重機関銃(砲塔)、煙幕 | 鋼鉄ブロック8/中型武装モジュール/中型バッテリー/履帯2/大型モーター/大型プロペラ |
| `lav` | 軽装甲機動車 | `ArmoredVehicleEntity` | Wheel | 5(席0=操縦(右ハンドル)、席1=助手席、席2=屋根の銃座の射手、3・4=後席) | 7.62mm機銃(屋根のリング銃座)、煙幕 | 鋼鉄ブロック3/中型バッテリー/タイヤ4/大型モーター/軽武装モジュール |
| `lav_nogun` | 軽装甲機動車(非武装) | `ArmoredVehicleEntity` | Wheel | 4(席0=操縦(右ハンドル)、席1=助手席、2・3=後席) | なし(煙幕のみ) | 鋼鉄ブロック3/中型バッテリー/タイヤ4/大型モーター |

- 共通: 全車`GeoVehicleEntity`継承(0.8.9.0のGeckoLib描画に必要、11章)。民間車(`CivilianCarEntity`系)はデコイキーでクラクション、武装車両(`ArmoredVehicleEntity`、中身は空)はデコイキーで本物の煙幕を出す。登録は`ModRegistry#vehicle()`/`civilianCar()`(SBW自身の`ModEntities.vehicle()`と同じBuilder設定)。
- 描画: 0.8.9.1+は車が`BasicVehicleRenderer`、ホバークラフト/アサルトボートは`SpeedBoatRenderer`(`move_propeller`/`move_rudder`ボーンを回す)。0.8.9.0は全車`LegacyVehicleRenderer`。
- 発砲炎の仕組み(0.8.9.1+): SBWは名前が`^flare.*`の骨すべてに発砲炎のモデルを描き、大きさはアニメで付けた骨のscaleで決まる(idleで0、fireで一瞬大きくする)。撃つと`animation.<武器名をsnake_caseにしたもの>.fire`が武器ごとに再生され(`HeavyMachineGun`→`heavy_machine_gun`)、終わると同じ武器のidleに戻る。**アニメのキーは武器名と一致させる**こと(一致しないと黙って何も起きない)。
- ホバークラフトと機銃搭載ワゴンは武器名が`MachineGun`なので、自作の`animations/bedrock/vehicle/machine_gun_flare.animation.json`(`animation.machine_gun.*`、`flare`ボーンのみ)を使う。アサルトボートは`animations/bedrock/vehicle/assault_boat.animation.json`で、前部RWS(`heavy_machine_gun`)が`flare`、後部機銃(`aft_machine_gun`)が`flareAft`(旧`aftFlare`、パターンに合わず畳み込まれていた)だけを動かすので、2つの発砲炎は別々に出る。以前は前部RWSも`machine_gun_flare`を流用していて、キーが合わず発砲炎が出ていなかった。SBW本体のHMG/スピードボート用アニメを流用すると、存在しないボーン指定(`gun`/`action`/`m2hb`等)が別のボーンに当たり、撃つとタイヤが巨大化するバグがあった。
- アイコン: `textures/vehicle_icon/<id>_icon.png`(256x64、白線画)。コンテナ用は`assets/superbwarfare/textures/vehicle_icon/container/<id>.png`(SBWが`superbwarfare`名前空間からしか読まないため)。
- アサルトボートの後部機銃: 専用レンダラ`client/AssaultBoatRenderer`(0.8.9.1+のみ、`BasicVehicleRenderer`継承)で、毎フレーム席2(後部機銃手)の視線から`move_aftYaw`/`move_aftPitch`を直接回す。**骨名は`move_`で始める必要がある**: SBW 0.8.9.1+のモデル読み込み(`VehicleModelReloadListener`)は名前が決まったパターン(`^move_.*`、`^w_.*`、`turret`、`barrel`、`^flare.*`、`passengerWeaponStationYaw`/`Pitch`など)に一致する骨とアニメが参照する骨だけを動かせる骨として残し、それ以外は静的メッシュに畳み込む(`getBone`がnullを返す)。最初は`aftYaw`/`aftPitch`という名前だったため、レンダラも`BoundBones`も実機で何も動かなかった。符号はSBWの砲塔と同じ(`turretYRot`は「船のヨー − 狙う向きのヨー」で、右を狙うと減る。これを`rotationY`。ピッチは`-xRot`で`rotationX`)。SBWの砲塔は1台に1つで前部RWSが使っているため、2つ目の機銃はこの方式にした(SBWの乗員用ウェポンステーションは砲塔に載る前提で、船尾には使えない)。銃の部品は前向きに作り、親の固定ボーン`aftFlip`(Y軸180°)で普段は後ろ向き。ピッチは席2の`MinPitch`/`MaxPitch`(-20/50)で制限。射手がいないときは後ろ向きで静止。先に試したデータ駆動の追従(武器データの`BoundBonesYaw`/`BoundBonesPitch`)は実機で動かなかったため削除した(上記の骨名の畳み込みが原因だった可能性が高い)。`SpeedBoatRenderer`はKotlinのfinalクラスで継承できないので、プロペラ・舵の回転とズーム中のRWS非表示はこのクラスで同じ処理を書き直している。0.8.9.0のGeckoLib描画(`LegacyVehicleRenderer`)では後部機銃は動かない。部品の型`BoneState`はSBWがjar-in-jarで同梱するSimple Bedrock Model(2.5.1)のものなので、`build.gradle`にJitPackの`com.github.mcmodderanchor:simplebedrockmodel:2.5.1-forge-mc1.20.1`を`modCompileOnly`で追加している(SBW自身と同じ座標。実行時はSBW同梱のものが使われる)。
- アサルトボートの座席(機銃手以外の4席): 操縦室は床1.75・横窓2.27〜2.75・フロントガラス2.13〜2.89・天井下面2.82と高さが約1ブロックしかなく、以前の高さ1.52〜1.72では目線(座席+1.62)が天井より上、頭が屋根を突き抜けていた。防具を着けた頭(座席+1.95)が天井に収まる上限の0.87にそろえた(目線2.49=窓のほぼ中央)。その分、腰は座面より少し沈み、前に伸ばした脚は床下(船体内)に隠れる。後席2つは腕が側壁から出ていたので、座席とベンチ(`interior`の座面)を横位置±1.134→±0.86へ内側に寄せた。前部RWSの射手(席1)は`CameraPos`が銃身固定なので座席高さの影響なし。後部機銃手(席2)は立ち姿勢で甲板上のまま(変更なし)。

- AAV7(`aav7`、2026-12-02追加): ユーザー提供のモデル(ボックスUV)・テクスチャ(1024×1024)・アニメのみで、READMEと車両データの下書きは無し。データはSBWのBMP-2(同じ水陸両用の装軌車両)を手本に作った。
  - 骨名をSBWの決まりに合わせて変えた: 転輪`wheel_L1`〜`6`→`wheelL1`〜`6`、起動輪`sprocket_L`→`wheelL0`、誘導輪`idler_L`→`wheelL7`(右も同様。SBWが`^wheel[LR].*`を走行に合わせて回す)、`gun`→`barrel`(砲塔の上下)。銃口に発砲炎用の骨`flareGL`(擲弾銃)と`flareHMG`(重機関銃)を追加し、`aav7.animation.json`で武器ごとに出す。
  - 提供アニメの`animation.aav7.drive`(車輪の回転)と`ramp_open`(後部ランプの開閉)はSBWが再生しないので使っていない。車輪はSBWが名前で回す。ランプは閉じたまま。履帯はモデルが一枚板なので流れない。
  - 座標の対応(BMP-2の砲塔位置と左履帯の当たり判定で確認): データのx = モデルのx/16(左が+)、z = −モデルのz/16(前が+)、y = モデルのy/16。砲塔はモデルのx=−18にあるので車体の右寄り(`TurretPos` [−1.125, 3.625, 1.625])。
  - 40mm擲弾銃はSBWに相当する車両武器が無いので、`small_cannon_shell`+`small_shell_he`(20〜30mm機関砲のHE弾)を遅い弾速8・爆発半径4・毎分300発で撃つ形にした。音はSBWのM79。重機関銃はアサルトボートの前部RWSと同じ。弾薬はどちらもSBWの既存品。
  - 兵員席(2〜7)は車内の左右に3席ずつ、内向き。乗員は全員隠れる(`HidePassenger`)。降車は後部ランプの外。
  - 兵員席(2〜7)の一人称視点は、BMP-2の乗員席と同じく屋根のすぐ上(y 3.75、各席のx/z)に固定した(`CameraPos`の`UseFixedCameraPos`)。SBWは車両の面を裏面カリング無しで描くので、車体の中にカメラがあると裏返った壁しか見えないため。BMP-2と同様、AAV7にも車内のモデルは無い。
  - アイコン2枚はモデルからスクリプトで描いた(横向きの白いシルエット、斜め上からのテクスチャ付き)。
  - スキン(SBWのスキンスプレーで切り替え): `data/sbwarmory/sbw/vehicle_skins/aav7.json`。標準(緑と砂色の迷彩)、オリーブドラブ(`od`)、USMCウッドランド(`usmc_woodland`)、砂漠(`desert`)、冬季迷彩(`winter`)の5種。テクスチャは`textures/bedrock/vehicle/aav7_<id>.png`で、標準と同じ配置(1024×1024)。SBWはエンティティの登録IDでスキンを引くので、他Modの名前空間でもこの置き場所で読まれる。説明文は`skin.sbwarmory.aav7.<id>`(en/ja)。

- 軽装甲機動車(`lav`、2026-12-02追加): ユーザー提供のモデル(ボックスUV、22単位=1m)・テクスチャ(512×512、窓はアルファ120で最初から半透明)のみ。データは機銃搭載ワゴン(`probox_mg`)を手本に作った。
  - 骨名をSBWの決まりに合わせて変えた: 前輪`wheel_FL`/`wheel_FR`→`wheelL0Turn`/`wheelR0Turn`(ハンドルで向きが変わる)、後輪`wheel_RL`/`wheel_RR`→`wheelL1`/`wheelR1`、屋根のリング`ring`→`turret`、機銃`gun`→`barrel`。銃口に発砲炎の骨`flare`を追加し、機銃搭載ワゴンと同じ`machine_gun_flare`アニメで光らせる。前輪の親`steer_FL`/`steer_FR`、`steering`(ハンドル)は動かない。
  - 座席(乗員の足元)は0.395。最初は座面の上端に合わせて0.645にしたが、実機で目線(座席+1.62=2.27)がフロントガラス(ダッシュボード上端1.875〜屋根下面2.44)の上端近くで前が見えず、ヘルメット(座席+約2.08)が屋根の上面(2.56)から出たため、4px下げた。目線2.015(ダッシュボード上端から窓の約25%)、ヘルメット上端2.475(屋根板の中に収まる)。座席モデル(`interior`の土台・座面・背もたれ・ヘッドレスト14個)も同じ4px下げ、土台の下端は床の中に隠した(移動だけでサイズは変えていないのでボックスUVはずれない)。運転席はハンドルのある右側(データx −0.75)。射手(席2、`TurretControllerIndex`)はリングの真下に立ち姿勢(`MachineGunStand`)で、上半身がハッチから出る高さ。
  - Zファイティング263組(車輪の22.5°刻みの複製が大半)を`fix`で0組に。ボックスUVのサイズ整数部分の変化なし。アイコン2枚はモデルから描いた。

- 軽装甲機動車(非武装)(`lav_nogun`): ユーザーが`lav`から屋根の銃座を外して作ったモデル(`models/bedrock/vehicle/lav-nogun.geo.json`、テクスチャ`lav-nogun.png`。ファイル名はユーザーのまま、エンティティIDは`lav_nogun`)。骨名・座席の高さ・Zファイティング対策は`lav`と同じ。データは`lav`から射手席・武器・砲塔関係を除いたもの(4席)。

### 10.1.1 RPGでの破壊
- SBWの`VehicleEntity#hurt`は、最後に運転した本人(`getLastDriver`)からのダメージを爆発・衝突以外すべて無効にする。そのため、自分で乗った直後の車両を自分のRPGで撃つと直撃が消えて爆発だけになり、対戦車弾(`rpg_rocket_standard`、直撃450/爆発40)では車で10発以上、AAV7で約50発かかっていた。
- 自作車両はすべて`hurt`で`OwnVehicleRpgDamage.unblock`を通し、RPG(`rpg_rocket_standard`/`rpg_rocket_tbg`)の直撃だけは攻撃者を外したソースに差し替えて通す。乗車中の本人の弾、他の武器、チームの同士討ち設定は元のまま。副作用: 本人が自分の車両に当てたとき、直撃の命中音・命中表示は出ない。
- 目安(側面、計算値): 車・LAV・ホバークラフト・バイクは1発(LAV等は真正面だと2発のことがある)、アサルトボートは1〜2発、AAV7は3発で残骸になる。残骸は累計で最大耐久の2倍を受けると消える(SBWの仕様。放置でも自然に減る)。耐久値と`DamageModifiers`は変更していない。

### 10.2 データ作成上の注意(実際にハマった点)
- **`Collision`パーツのOBBは底面をタイヤ接地面(y=0)まで伸ばすこと。** SBW 0.8.9.1+の`VehicleEntity.move()`は車体をこの箱の底面で地面に載せるため、底を浮かせるとその分だけ車体ごと沈む(当初0.22〜0.29ブロック沈んでいた)。
- 座席の高さ: 座面上端 − 0.73ブロック ≈ `Seats[].Position.y`(プロボックスで実機調整した値。SBWピックアップからの逆算値0.53だと視点が高すぎる)。
- `TerrainCompat`(接地点)を書くとSBWが地形に合わせて車体を傾ける(飛行機/ヘリ/飛行船以外。船タイプにも効く)。
- **窓ガラスはほぼ不透明(アルファ238〜254)にすること。** SBWは車両全体を`entityTranslucent`(深度を書き込む)で描くため、透けるガラスだと後から描かれた他の車両がガラスの奥で消える。SBW本体のピックアップも223〜253。当初0.6前後で、ガラス越しに他の車両が見えなくなっていた。
- データJSON上の座標: 前方+Z、+Xが車両の左。モデルファイル上は前方−Z、`wheelL*`がx正。

### 10.3 ホバークラフト・バイクの独自処理
- **ホバークラフト**: SBWの`Ship`エンジンは船体が液体中のときしか旋回・推進しない(接地中は速度を毎tick0.75倍にするだけ)。`HovercraftEntity#travel`で、液体外かつ接地中ならSBWの`shipEngine`と同じ式(旋回: yaw −= 20×水平速度×deltaRot×sign(power)、推進: view×0.11×targetSpeed×power×min(|power|,1))を自前で掛ける。陸上推進は`LAND_THRUST_SCALE`=0.9倍(陸上最高速は水上の約半分)。`UpStep`1.1で浜辺の段差を越える。座席(機銃手以外)は高さ0.88: 操縦室は床1.21・横窓2.19〜2.69・天井下面2.82と低く、以前の1.01〜1.21では目線(座席+1.62)が窓の上端より上になり、防具を着けた頭(座席+1.95)が天井を突き抜けていた。0.88は座面上端1.58に腰が来る高さで、目線2.50(窓の中ほど)、頭の上端2.83(天井下面とほぼ同じ)。最高速は`MaxForwardSpeedRate`1.125/`MaxBackwardSpeedRate`0.75(当初値の0.75倍。推進力はこの値に比例するので水上・陸上とも効く)。
- **バイク**: SBWの`Wheel`エンジンは四輪前提で傾かないため、`MotorcycleEntity#baseTick`で旋回に応じてロール角を付ける。傾き = atan(水平速度×ヨー角速度/重力0.08)、最大40°、毎tick 3割ずつ追従。SBWは`Axis.ZP`でロール(正=右へ傾く)、右旋回でyRotが増えるので符号は正。SBWの地形追従も毎tickロールを書き換えるため、SBWの処理の前に前回の傾きを外し、後で足し直す(`prevRoll`も補正して描画補間を連続に保つ)。ハンドル/フォークは静止(前輪のみ操舵)。

### 10.4 クリエイティブタブ
- 「SBW Extra Armory」(`itemGroup.sbwarmory`): 車両以外。以前はタイトルキーが`itemGroup.smokelauncher`で未翻訳だったのを修正。
- 「SBW Extra Armory: 車両」(`itemGroup.sbwarmory.vehicles`): 車両10種のコンテナ+`vehicle_ammo_box`+`vehicle_battery_pack`。アイコンはプロボックスのコンテナ。

### 10.5 バイクのモデル・テクスチャ差し替え
- バイク(`motorcycle`)の見た目を作り直し、本番の`assets/sbwarmory/models/bedrock/vehicle/motorcycle.geo.json`と`textures/bedrock/vehicle/motorcycle.png`を新版に差し替えた。テクスチャは512×512→128×128(geo.jsonの`texture_width`/`texture_height`も128)。車体寸法・ボーン名・車輪/ハンドルのpivotは旧版と同じなので、データJSON(座席・`OBB`)は変更なし。作業用コピーは`wip/motorcycle/`(jarに含まれない)。
- `wip/motorcycle/`の中身: 新版モデル/テクスチャの編集元(Zファイティング修正前のまま)、`NOTES.md`(戻し先と守るべき点)、使用色パレット(`palette.md`、`motorcycle.gpl`/`.hex`の20色、`motorcycle_extended.*`の89色)。
- 差し替え時の制約: ボーン名`root`/`body`/`steering`/`engine`/`rear`/`lights`/`Wheel`/`wheelL0Turn`/`wheelL1`は変えない、identifierは`geometry.motorcycle`のまま、テクスチャサイズを変えたらgeo.jsonの`texture_width`/`texture_height`も合わせる。車体寸法や座る位置を大きく変えたら`data/sbwarmory/sbw/vehicles/motorcycle.json`の`OBB`/`Seats`も調整。
- 円形パーツ(タイヤ等)は同じ直方体をpivot=円の中心で回転複製して作る(現行タイヤは12個×30°、開始角15°)。
- 差し替えたら`python3 tools/fix_zfighting.py fix`で重なり点滅を消すこと(10.8節)。新版は11組の重なりがあり、本番ファイルにだけ適用済み(`wip/`の編集元は未適用なので、次に編集して戻すときも最後に掛ける)。パレット(`palette.md`等)は旧512×512テクスチャから作ったもの。

### 10.6 窓の透過
- 窓のある6車種(`probox_wagon`/`probox_mg`/`hiace_van`/`luxury_sedan`/`hovercraft`/`assault_boat`)は、geo.jsonの`glass`ボーンが参照するテクスチャ領域のアルファを元の約45%(243〜251→107〜114)に下げ、窓越しに`interior`が見えるようにした。RGBはそのまま(色付きガラス)。`glass`の領域は他のボーンと共有していないので、窓以外には影響しない。
- 0.8.9.1+のSBWは車両本体を`RenderType.entityTranslucent`で描くので、テクスチャのアルファがそのまま半透明になる(SBW本体の`sodayo_pick_up`等も同じ方式)。0.8.9.0の旧描画(`LegacyVehicleRenderer`→SBWの`VehicleRenderer`)が半透明に対応しているかは未確認。
- 透明度を変えたいときは、`glass`ボーンのUV領域のアルファだけを書き換える(新しい窓を足すときも`glass`ボーンに入れる)。

### 10.7 乗用車の1.25倍拡大と座席調整
- 乗っているプレイヤー(特に防具・暗視ゴーグル着用時)の頭や腕が車体から出ていたため、`probox_wagon`/`probox_mg`/`hiace_van`/`luxury_sedan`を一律1.25倍にした。ボート・ホバークラフト・バイクは対象外。
- 拡大は車両原点(地面)基準。geo.jsonは`origin`/`size`/`pivot`/`inflate`/`visible_bounds_*`、データJSONは座標系の値(`OBB`の`Size`/`Position`、`Seats`の`Position`・`DismountInfo`・`CameraPos`、`ShootPos`、`TurretPos`、`BarrelPos`、`ThirdPersonCameraPos`、`TerrainCompat`、`RotateOffsetHeight`)をすべて同率で掛けた。UV・テクスチャはそのまま(ピクセルが大きく見えるだけ)。性能値(速度・`UpStep`・`Mass`等)は変更なし。`ModRegistry`のエンティティ当たり判定(`civilianCar`の幅・高さ)も1.25倍。
- 確認方法: 防具+暗視ゴーグル着用の座った状態(頭の上+1.3px、横+1.2px、ゴーグルが顔の前へ7.7px)を各座席に置いて描画し、車体から出ないことを見た。乗員は座席`Position`=足元、SBW既定の座り姿勢(脚を前に伸ばす)で描かれる。
- 拡大すると車体だけ高くなり、座席(高さ≈0)の目線(座席+1.62)がフロントガラス下端より下になって前が見えなくなったため、座席を上げた。目安は「運転席の目線がフロントガラスの下から約3割」。上げると傾いたフロントガラスからゴーグルが出るので、前席は後ろへずらしている。現在の座席(拡大後の値):
  - `probox_wagon`/`probox_mg`: 前席(±0.6875, 0.48125, 0.1625)/(0.15)、後席(±0.61875, 0.46875, −0.6875)/(−0.795)。機銃手席は変更なし。目線はフロントガラスの33%。
  - `hiace_van`: 運転席列(±0.725, 0.92, 1.7125)、2列目(±0.75/0, 0.68, 0.2875)、3列目(±0.775, 0.68, −1.25)、4列目(±0.68, 0.68, −3.15)。後部は車体側面・後輪タイヤハウスから腕と足が出ないよう内側・後ろへ寄せてある。目線38%。
  - `luxury_sedan`: 前席(±0.775, 0.4625, −0.45)、後席(±0.675, 0.4875, −1.5125)。目線28%(フロントガラスの傾斜がきつく、これ以上上げるとヘルメットが屋根の前縁に当たる)。
- 座席モデル(`interior`ボーンの座面・背もたれ・ヘッドレスト)も乗員の座席と一緒に動かした。前後方向は乗員と同じだけ(ずれていると、一人称では自分の体が描かれないため足元に座面が塊のように見える)。高さ方向は「ヘッドレスト上端が屋根の下面より0.5px下」までに抑えた(乗員と同じだけ上げると背もたれ・ヘッドレストが屋根を突き抜ける)。乗員の頭は屋根下面のすぐ下(`probox`で約0.01、`luxury_sedan`で約0.02の余裕)なので、座席はこれ以上上げられない。ダッシュボード・ハンドルは動かしていない。
- 各タイヤハウスの車内側に内張り(`interior`ボーン、1px厚の内壁・天井・前後の壁)を追加した。タイヤハウスの車内側に壁がなく、足元の隙間から車輪が見えていたため。前輪の内壁は35°操舵してもタイヤが当たらない位置まで内側に離してある(SBWの実際の最大舵角は未確認)。下端は車体の下端に合わせ、外から地面際に板が見えないようにした。テクスチャはダッシュボードと同じ濃いグレー(`luxury_sedan`は黒)の2×2px領域。
- 別の車を拡大するときも、上の項目を同じ倍率で掛けること(どれか1つでも漏れると座席・当たり判定・カメラがモデルとずれる)。

### 10.8 モデルの重なり点滅(Zファイティング)対策
- 同じ平面上(0.02px未満のずれも含む)で同じ向きの面が重なると、描画のたびにどちらが手前か入れ替わって点滅する。全車両モデル(7種)でこれを解消した。
- 判定は各キューブの回転と、動かないボーン自体の回転(アサルトボートの船首`bow`の−14°など)を適用したモデル空間で行う(船首と船体の重なり14組はこれで初めて検出できた)。回転の違う部品どうし(円形タイヤの回転複製した棒・リム、ホバークラフトのスカート・ダクト・プロペラ等)の重なりもここで拾う。当初は回転なし・同じ回転の部品しか見ていなかったため、タイヤ側面(車輪1つあたり72〜90組)やホバークラフト(123組)を見逃していた。
- 直し方: 重なり合う面のまとまりごとに段数を割り振る(一番大きい面が0段、各面は重なる相手が使っていない最小の段)。L段の面は外側へ、まとまりの一番手前の面+0.04px×Lまでずらす。タイヤの棒は6本が中心で全部重なるので最大5段(約0.42px=0.026ブロック)、それ以外はほぼ0.04〜0.24px。UVは面ごと指定なので、サイズが変わってもテクスチャはずれない。
- 一緒に動く部品どうしだけ比べる(車輪・ハンドル・砲塔など動くボーンはその中だけ)。`waterMask`は水を消すために奥行きだけ書き込む部品(色は塗らない)なので対象外。
- ツール: `python3 tools/fix_zfighting.py scan <geo.json>`で検出、`fix`で修正(インデントは元の形式を保つ)。モデルを作り直したら(10.5節のバイク差し替えも)最後にこれを掛けること。
- AAV7(`aav7`)にも`fix`を適用。重なり252組(履帯の回転セグメントの継ぎ目が左右24組ずつ、転輪の45°複製が12組×16輪、船首の傾斜板と車体側面7組、後部の箱2組、砲塔の小ブロック3組)→0組。
- AAV7はボックスUV。SBW 0.8.9.1+(Simple Bedrock Model)もGeckoLibも、ボックスUVの展開には立方体サイズの切り捨て値を使うので、元が整数サイズなら0.04〜0.24px大きくしてもUVはずれない(テクスチャが3%未満伸びるだけ)。
- ただし整数でないサイズの立方体を大きくして整数をまたぐと、切り捨て値が変わってボックスUVが1pxずれる(2026-12-02のAAV7銃身の作り直しで`bone`の奥行き0.8→1.04、`bone2`の13.59→14.0になった)。その立方体だけは、同じ量だけ面を内側へ引っ込めて離す(ちらつきは面が離れれば消えるので外でも内でもよい)。`fix`の後に、ボックスUVの立方体でサイズの整数部分が変わっていないか確かめること。

---

## 11. SuperbWarfare 0.8.9.0 互換 (`SbwCompat`)

0.8.9.1+向けにコンパイルした1つのjarが0.8.9.0でも動く(旧`sbw-0.8.9.0-compat`ブランチ/`-sbw0.8.9.0`版jarは不要になった)。

| 0.8.9.0との差 | 対処 |
|---|---|
| 車両描画がGeckoLib方式(`VehicleRenderer`+`VehicleModel`) | `SbwCompat.LEGACY_VEHICLE_RENDERING`で描画クラスを切替。判定は0.8.9.1+にしかないデータクラス`resource.vehicle.VehicleModelPojo`の有無(バージョン文字列は"-hotfix"等の接尾辞でMaven比較が狂うため使わない)。新版専用レンダラへの参照は`ClientModEvents.ModernVehicleRenderers`に隔離。起動ログに選択結果を出力 |
| GeckoLibは`geo/`配下のモデルしか読まない | `build.gradle`の`processResources`で`models/bedrock/vehicle/*.geo.json`を`geo/vehicle/`へコピー。リソースJSONの`Model`ブロックがそちらを指す |
| OBBパーツ`Collision`が無く、車両JSON全体の解析に失敗する | `LoadingJsonEvent`(Forgeバス)で、0.8.9.0のときだけ自Modの車両JSONから`Collision`行を除去(debugログに記録) |
| `setGravity`→`setCustomGravity`改名 | `SbwCompat.disableProjectileGravity`がリフレクションで両方の名前を試す(巡航ミサイル/SRAW/投げナイフ) |
| デコイ残数APIが無い | `VehicleAmmoBoxItem`のデコイ補充は`NoSuchMethodError`を捕捉してスキップ |
| 0.8.9.0は自身を"0.8.9"と名乗る | `mods.toml`のSBW依存下限を`[0.8.9,)`に |

- 0.8.9.0で劣る点: 機銃の発砲炎・ファン・舵が動かない、`Collision`を外すので地形傾きは簡易判定、デコイ補充なし。
- 開発用: `gradlew runClient`/`runServer`に`-Psbw_runtime_file=8104849`を付けると0.8.9.0上で起動(コンパイルは常に0.8.9.1-hotfix)。`-Psbw_file=8104849`でのコンパイルは上記の隔離箇所でのみ失敗するのが正常。
- 互換の照合ツール: `python tools/sbw_compat_check.py <CurseForgeファイルID or jar>`(`compileJava`後)。参照の欠落とオーバーライドの消失を検出する。0.8.9.0では隔離箇所の5件だけが出るのが正常。

---

## 12. サーバー設定 (`config/sbwarmory-server.toml`)

| セクション | キー | 既定値 | 内容 |
|---|---|---|---|
| `cruiseMissile` | `footprintSize` | 30.0 | 確殺範囲の一辺(m) |
| | `damageHeight` | 24.0 | ダメージ判定の高さ(m) |
| | `damage` | 114514.0 | 対生物ダメージ |
| | `vehicleDamage` | 114514.0 | 対乗り物ダメージ |
| | `explosionRadius` | 15.0 | ブロック破壊半径 |
| | `warmupSeconds` | 5 | 着弾までの待機秒数 |
| | `fallSpeed` | 4.0 | 落下速度(ブロック/tick) |
| `activeDefenseSystem` | `radius` | 5.0 | 索敵半径(m) |
| | `cooldownSeconds` | 5 | 迎撃間隔(秒) |
| | `health` | 1 | 装置自体のHP |
| | `targets` | 下記 | 迎撃対象のリスト(ID・`#タグ`・`@gun_grenade`/`@hand_grenade`/`@lrtactical`)。既定は`@gun_grenade`,`@hand_grenade`,`@lrtactical`,`superbwarfare:m18_smoke_grenade`,`minecraft:tnt`,`minecraft:creeper`(3.5節) |
| (直下) | `sirenVolume` | 1.0 | 空襲サイレン音量倍率(0でミュート) |

`beast_missile_designator`は`cruiseMissile`の設定をそのまま継承する(`flightTimeScale`/サイレン内容だけ独自のJava定数)。

---

## 13. 既知の未解決事項

- SRAWランチャーの`GeoModel.getAnimation`NPEクラッシュ(2.2節参照、調査中断中)。
- 設計図2種が戦利品テーブルに入っていないので、`grenade_carbine`と`sraw_missile`はサバイバルで作れない(8章)。直すなら、SBWの設計図と同じく戦利品へ追加する(Forgeのloot modifierなど)。`sraw_launcher`にもレシピがない。
- 車両まわりで実機未確認の点: バイクの傾く向きと深く傾いたときの車高(`Collision`箱も傾くので浮く可能性)、0.8.9.0での車両の描画・乗車(起動とデータ読込のみ確認済み)、乗用車4種の1.25倍拡大(10.7節)後の走行・段差越え・乗り降り・三人称カメラ、窓の透過(10.6節)で乗員や車内が窓越しに正しく見えるか(半透明の描画順で乗員が消えないか、0.8.9.0で透けるか)。
- アサルトボートの実機未確認の点(10.1節): `AssaultBoatRenderer`はビルド未確認(SBW/Simple Bedrock Model 2.5.1のソースでAPI名は照合済み)。後部機銃のモデルが射手の向きに追従するか(左右・上下の向きが逆になっていないか)、プロペラ・舵・ズーム中のRWS非表示がSBWのスピードボートと同じに動くか、座席を下げた後の視界と乗員の見え方。
- RPGの直撃を最後の運転者にも通す変更(10.1.1節)は、ビルド・実機とも未確認。
- `rkg_3`(1.8.1節)はビルド・実機とも未確認。見る点: 飛んでいる間の向き、傘が開く動き、投げられる距離、乗り物への直撃。
- フラッシュバンに耳鳴り/聴覚低下の演出なし。
- `coma_grenade`のダメージ0仕様は意図的(スタン専用武器として設計)。ダメージも欲しい場合は要相談。
- ADSのLesRaisins Tactical Equipments対応(3.5節)は実装済みだがMDG(このプロジェクトのdevビルド環境)側で動作未確認 — TACZ+LesRaisinsをMDGのdevクライアント(`gradlew runClient`)に入れるとLesRaisins自身のmixin(`LivingEntityMixin`の`getUseItem`シャドウ)がMDGのrefmap再マッピングと噛み合わずクラッシュするため、実機(パッケージ済みjar+通常のForgeランチャー環境)での確認待ち。

## 14. 解決済みの既知バグ (参考)

- **probox_mgで撃つとタイヤが巨大化**: SBW本体のHMGアニメ流用が原因。閃光専用アニメに差し替え(10.1節)。ホバークラフトも予防的に同様。
- **ホバークラフトが空中で爆速になる**: 陸上用の推進を空中でも掛けていた。空中のSBWの減衰は0.99/tickしかないため加速し続けた。接地中のみに限定(10.3節)。
- **全車のタイヤが地面に埋まる**: `Collision`OBBの底が浮いていたのが原因(10.2節)。
- **フラッシュバン/スタンが効かないことがある**: 遮蔽判定の始点が床の内側にあった(1.9節)。
- **`NoSuchFieldError: CREATIVE_MODE_TAB`で起動失敗**: `build/devlibs/`の開発用jar(Mojang名のまま)を通常環境に入れていた。配布・実機には必ず`build/libs/`のjarを使う。

- **専用サーバー起動時クラッシュ**(v0.2.2で修正): `NightVisionGogglesItem.createRenderer()`が`@OnlyIn(Dist.CLIENT)`無しでクライアント専用の`GeoArmorRenderer`を返していたため、アイテム登録時(サーバーでも実行される)にForgeの`RuntimeDistCleaner`が検知してクラッシュしていた。メソッド本体に`@OnlyIn`を付与して解決(サブクラスのオーバーライド側だけでは不十分)。
- **暗視ゴーグルの緑エフェクトが実機の専用サーバーで掛からない**: 4.1節参照。PostChainベースの実装からHUD乗算ブレンド方式へ全面的に作り直して解決。
