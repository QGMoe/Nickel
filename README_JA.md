# Nickel

**言語を切り替え**: [简体中文](https://github.com/QGMoe/Nickel/blob/master/README.md) | [English](https://github.com/QGMoe/Nickel/blob/master/README_EN.md) | **日本語**

<img src="https://raw.githubusercontent.com/QGMoe/Nickel/refs/heads/master/icon/Nickel-4-1.png" alt=""/>

[![](https://raw.githubusercontent.com/intergrav/devins-badges/refs/heads/v3/assets/cozy/available/modrinth_64h.png)](https://modrinth.com/project/W1nLqj8j)
[![](https://raw.githubusercontent.com/intergrav/devins-badges/refs/heads/v3/assets/cozy/available/github_64h.png)](https://github.com/QGMoe/Nickel)

Nickel（ニッケル）は、Minecraft Java 1.12.2 の Forge/Cleanroom/Outlands ローダー環境向けに開発されたモダンなゲーム内コマンドライブラリです。Nickel は Brigadier のクローンや移植ではなく、Mod「OrbTellusCraft（天圆地方）」の開発過程で直面した実際の要件や課題に基づき、ゼロから設計・開発されたプロジェクトです。なお、Nickel はまだ初期開発段階にあり、API の安定性や各機能の動作は保証されません。

Nickel は設計面で Brigadier と多くの相違点がありますが、コードスタイルにおいては同様にフルーエントビルダーとネストされたインデント構造を採用しています。見た目のスタイルが似ている一方で内部設計は異なるため、類似した設計における Nickel と Brigadier の重要な違いに注意し、Brigadier の経験をそのまま当てはめて思わぬ問題を引き起こさないよう気をつけてください。AI Agent を用いた開発を行う場合も、AI は Nickel 全体の設計を把握しておらず Brigadier 流の書き方でコマンドを組んでしまいがちなため、あらかじめ AI に Nickel の仕様を把握させてから開発を進めることを推奨します。

## 機能

### コマンド構築

Nickel を使えば、開発者はスパゲッティコード（1.12.2 コミュニティにおける大きな悩みの種）を書く必要がなくなり、次のような洗練されたコードを書くことができます：

```java
@Nonnull
public static ICommand create(){
    return new CommandBuilder("givefluid")
            .require(2)
            .require("command.givefluid").allow(DefaultPermissionLevel.OP).register() // Forge Permission API との連携
//          .usage("不要（自動生成されます）")
            .then($fluid("fluid")
                    .translate("nickel.example.givefluid.fluid.name") // ノード名の国際化（i18n）
                    .then($players("target")
                            .comment("nickel.example.givefluid.target.comment") // パラメーターにコメントを追加
                            .translate("nickel.example.givefluid.target.name")
                            .asOptional() // 省略時はコマンド実行者自身がデフォルトになる
                            .then($NBT("tag")
                                    .translate("nickel.example.givefluid.tag.name")
                                    .asOptional()
                                    .defaultAs((node, ctx) -> new NBTTagCompound())
                                    .then(execute(ctx -> {
                                        final Fluid fluid = ctx.get("fluid", FluidSelectorNode.class); // パラメーターノードのクラスを渡すことで戻り値の型安全性を保証可能（任意）
                                        final ItemStack bucket = FluidUtil.getFilledBucket(
                                                new FluidStack(fluid, Fluid.BUCKET_VOLUME, ctx.get("tag")));
                                        if (bucket.isEmpty()) throw new NickelRuntimeException(translation("nickel.example.givefluid.no_bucket", fluid.getName())); // リッチテキスト構築用の便利メソッドと専用の例外クラス
                                        for (final Entity player : ctx.getEntities("target"))
                                            ItemHandlerHelper.giveItemToPlayer((EntityPlayer) player, bucket.copy());
                                        ctx.notifyCommandListener("nickel.example.givefluid.success", fluid.getLocalizedName(null));
                                    })))))
            .build();
}
```
上記はバニラの `/give` に似た、液体バケツを付与する `/givefluid` コマンドの実装例です。Nickel を使えば、わずか十数行のコードで Tab 補完、型チェック、構文チェック、国際化（i18n）などの機能がすべて揃います。まあ要するに、いろいろ楽ができるということです。

### NBT ライブラリ

Nickel は SNBT 構文解析、NBT パス、NBT マッチング機能を一通り備えたライブラリを実装しており、新しいバージョンの Minecraft から多くの構文をバックポートしています。さらに NBT パスの機能を独自に拡張し、NBT パス上でのメソッド呼び出しにも対応しています（なんだって！？）。

例えば、Nickel の SNBT パーサーでは以下のような SNBT を解析できます：

```snbt
{
    id: 'minecraft:leather_chestplate',
    Count: 1b,
    tag: {
        display: {
            Name: '\u00A7d镍 \N{SNOWFLAKE} Nickel',
            Lore: ["\U0001F338 にこにこに \U0001F338", 'Made with \N{BLACK HEART SUIT} \x26 Nickel',],
            color: 0xF2_5C_9A,
        },
        HideFlags: 0b0011_1111,
        Unbreakable: bool(1),
        ench: [{id: 34s, lvl: 0x7FFFs},],
        AttributeModifiers: [{
            AttributeName: "generic.movementSpeed",
            Name: "nickel",
            Amount: .15,
            Operation: 2,
            UUIDMost: 0x0123_4567_89AB_CDEFl,
            UUIDLeast: -1_000_000_000_000l,
        }],
        nickel: {
            owner: uuid("1f2e3d4c-5b6a-7980-1a2b-3c4d5e6f7a8b"),
            capacity: 2.5e3f,
            mask: 240ub,
            limit: 4_294_967_295u,
        },
    },
}
```

中でも SNBT オペレーション（SNBT Operation）機能は拡張可能です。適切なメソッドに `@SNBTFunction` アノテーションを付与するだけで、新しい SNBT オペレーションを直接追加できます！

例えば、OrbTellusCraft のテストコードでは、テストケースの可読性を高めるために次のようなオペレーションを登録しています（[ソースコード](https://raw.githubusercontent.com/QGMoe/GeoCraft/ac379f0b0614b50d2c69f4050a12bfc0b8b1eb82/common/src/test/java/moe/qingu/geocraft/world/scheduler/%E5%8F%AF%E6%B5%8B%E8%AF%95%E7%9A%84%E8%AE%A1%E5%88%92%E5%88%BB.java)）：

```java
@Nonnull
@SNBTFunction(name = "blockOf")
@SuppressWarnings("unused")
public static NBTTagInt 标签化方块(final @Nonnull NBTTagString block){
    return new NBTTagInt(Block.REGISTRY.getIDForObject(方块原料._全构造器_.进行映射(词块.of(block.getString())).getBlock()));
}
```

> <sub>**訳注:** 上記テストコード内の中国語識別子 — `标签化方块`: ブロックの NBT タグ化、`方块原料._全构造器_.进行映射(...)`: テスト用ブロック定義からのブロック状態マッピング取得、`词块`: ブロックを表す短縮トークン。</sub>

これにより、テストケースは次のように簡潔に記述できます（[ソースコード](https://raw.githubusercontent.com/QGMoe/GeoCraft/ac379f0b0614b50d2c69f4050a12bfc0b8b1eb82/common/src/test/resources/data/world/schedule/packed/%EF%BC%88%E5%8F%8D%EF%BC%89%E5%BA%8F%E5%88%97%E5%8C%96/%E6%B5%8B%E8%AF%95V1.in.snbt)）：

```
{
  "version": 1,
  "totalWorldTime": 1000L,
  "block_updating_entries": [
    {"id": blockOf("〇"), "pos": [I;1,1,1], "time": 1},
    {"id": blockOf("石"), "pos": [I;3,64,7], "time": 20},
    {"id": blockOf("圆"), "pos": [I;0,255,0], "time": 100},
    {"id": blockOf("基"), "pos": [I;15,0,15], "time": 0},
    {"id": blockOf("石"), "pos": [I;19,100,23], "time": 50},
    {"id": blockOf("〇"), "pos": [I;5,256,5], "time": 10}, #应丢弃
    {"id": blockOf("〇"), "pos": [I;5,-1,5], "time": 10} #应丢弃
  ]
}
```

> <sub>**訳注:** 上記テストデータ内の記号およびコメント — `"〇"`: 空気、`"石"`: 石、`"圆"`: 丸石、`"基"`: 岩盤、`#应丢弃`: `# 破棄対象`（Y 座標が範囲外のため）。</sub>

なお、Nickel のパーサー自体はコメント構文をサポートしておらず、上記のコメントはテストケース読み込み時に特別に処理されています。

また、Nickel は 1.14 以降で導入された NBT パス構文および関連機能を提供しており、さらに独自の NBT パスメソッド拡張も備えています。SNBT オペレーションと同様に、他の Mod もアノテーションを通じて独自のメソッドを追加できます。

### クライアント機能

Nickel は主にライブラリですが、Nickel で構築されたコマンドはいくつかのユニークな機能を自動的に備えます。その一つが簡易的なクライアント側ヒントおよびエラー表示システムです（クライアント側にも Nickel の導入が必要です）。他のクライアント補完 Mod ほど華やかな見た目ではないかもしれませんが、提供される情報は決して貧弱ではありません：

![チャット入力欄の上に表示されるクライアント側のコマンドパラメーターヒントと補完候補](https://files.seeusercontent.com/2026/12/04/W4nq/pasted-image-1796366918732.webp)

> <sub>**訳注:** 画像内の中国語テキスト — `<block_info|<工具名称:词元>>` は `<block_info|<ツール名:トークン>>` を意味し、現在のパラメーター名とその型（`Token`）および補完候補を表示しています。</sub>

![エラー箇所の特定とコマンドの使用法をホバーツールチップで表示するクライアント側の構文エラーメッセージ](https://files.seeusercontent.com/2026/12/04/a9Jc/pasted-image-1796367005239.webp)

> <sub>**訳注:** 画像内の中国語テキスト — 背後の赤字エラーメッセージ: *「コマンドノード `[NBT パス:NBT パス]` で構文エラーが発生しました：NBT パスメソッドの名前は空にできません」*、ホバーツールチップ: `...ry {}.abc./ <--` および *「使用法: `/atmosphere data query [NBT パス:NBT パス] [位置:BlockPos] [乗数:Double]`」*。</sub>

これに加えて、美しく整形・色分けされた SNBT 出力機能も備えています：

![チャット欄に出力された整形・色分け済みの SNBT クエリ結果](https://files.seeusercontent.com/2026/12/04/Egr8/pasted-image-1796367147486.webp)

> <sub>**訳注:** 画像内の中国語テキスト — *「現在の層 `ma`（Y=16.0 から Y=84.0 まで）」*／*「クエリで以下のデータを取得しました:」* に続けてハイライト表示された SNBT データが出力されています（最下部の *「時間を 1000 に設定しました」* はバニラのメッセージ）。</sub>

なお、Nickel は汎用的なコマンド補完／構文ハイライト Mod ではありません。上記のクライアント機能を利用できるのは、Nickel を用いて構築されたコマンドのみです。

## 注意事項

- Brigadier と混同しないでください。
- 「にこにこに～」と言うのを忘れないでください。
- より優れた汎用コマンド補完や構文ハイライト Mod を求めている場合、現時点の Nickel は適していません。
- Forge ユーザーは Cleanroom/Outlands 版を誤ってダウンロードしないよう注意してください（逆も同様です）。
- Nickel はまだ初期開発段階にあります。利用する場合は API の変更にご注意ください。
- `\N{}` エスケープなど、Nickel の一部の機能は Cleanroom/Outlands 環境でのみ有効になります。

## 本 Mod の開発に参加する

### 本体へのコード貢献

本 Mod の一部に改善したい点があれば、GitHub 上での **Pull Request** によるコード貢献を歓迎します。

現時点では、本 Mod の開発には **Java 25 JDK** 環境が必要です。本 Mod は RetroFuturaGradle と Cleanroom チームによるカスタム Unimined ツールチェーンを併用して開発されています。現在のビルドフローは [OrbTellusCraft](https://github.com/QGMoe/GeoCraft/blob/master/README_EN.md) からコピーしてきたものなので、詳しい手順はあちらを参照してください。

---

_本 Mod の翻訳へのご協力は大歓迎です。_

_**注:** このドキュメントは AI の補助を受けて翻訳されています。正確性には細心の注意を払っていますが、厳密な内容については[原文](https://github.com/QGMoe/Nickel/blob/master/README.md)をご参照ください。_
