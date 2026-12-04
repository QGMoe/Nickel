# Nickel

**Switch Language**: [简体中文](https://github.com/QGMoe/Nickel/blob/master/README.md) | **English** | [日本語](https://github.com/QGMoe/Nickel/blob/master/README_JA.md)

<img src="https://raw.githubusercontent.com/QGMoe/Nickel/refs/heads/master/icon/Nickel-4-1.png" alt=""/>

[![](https://raw.githubusercontent.com/intergrav/devins-badges/refs/heads/v3/assets/cozy/available/modrinth_64h.png)](https://modrinth.com/project/W1nLqj8j)
[![](https://raw.githubusercontent.com/intergrav/devins-badges/refs/heads/v3/assets/cozy/available/github_64h.png)](https://github.com/QGMoe/Nickel)

Nickel (镍) is a modern in-game command library developed for the Forge/Cleanroom/Outlands loader platforms on Minecraft Java 1.12.2. Nickel is neither a clone nor a port of Brigadier; rather, it was designed and built from scratch based on real-world needs and pain points encountered during the development of OrbTellusCraft (天圆地方). Nickel is still in early development, with no guarantees regarding API stability or feature availability.

Nickel differs from Brigadier in many aspects of its design, though both adopt fluent builders and nested indentation in code style. Because the style looks similar while the underlying design differs, please pay close attention to the key divergences between Nickel and Brigadier where their designs overlap, so you don't run into bizarre issues from blindly carrying over Brigadier habits. If you use AI Agents to drive development, since AI is unfamiliar with Nickel's overall design, writing commands the Brigadier way is prone to issues—it is recommended to let the AI familiarise itself with Nickel first before starting development.

## Features

### Command Building

With Nickel, developers no longer have to write spaghetti code (a notorious pain point in the 1.12.2 community), and can instead write clean, expressive code like this:

```java
@Nonnull
public static ICommand create(){
    return new CommandBuilder("givefluid")
            .require(2)
            .require("command.givefluid").allow(DefaultPermissionLevel.OP).register() // Integrates with the Forge Permission API
//          .usage("Not needed; generated automatically")
            .then($fluid("fluid")
                    .translate("nickel.example.givefluid.fluid.name") // Internationalise node name
                    .then($players("target")
                            .comment("nickel.example.givefluid.target.comment") // Attach a comment to the parameter
                            .translate("nickel.example.givefluid.target.name")
                            .asOptional() // Defaults to the command sender when omitted
                            .then($NBT("tag")
                                    .translate("nickel.example.givefluid.tag.name")
                                    .asOptional()
                                    .defaultAs((node, ctx) -> new NBTTagCompound())
                                    .then(execute(ctx -> {
                                        final Fluid fluid = ctx.get("fluid", FluidSelectorNode.class); // Optionally pass the parameter node class to ensure type-safe return
                                        final ItemStack bucket = FluidUtil.getFilledBucket(
                                                new FluidStack(fluid, Fluid.BUCKET_VOLUME, ctx.get("tag")));
                                        if (bucket.isEmpty()) throw new NickelRuntimeException(translation("nickel.example.givefluid.no_bucket", fluid.getName())); // Convenient rich-text builder utilities and dedicated exception class
                                        for (final Entity player : ctx.getEntities("target"))
                                            ItemHandlerHelper.giveItemToPlayer((EntityPlayer) player, bucket.copy());
                                        ctx.notifyCommandListener("nickel.example.givefluid.success", fluid.getLocalizedName(null));
                                    })))))
            .build();
}
```
The example above implements a `/givefluid` command—much like vanilla `/give`, except it hands out fluid buckets. With Nickel, it only takes a dozen or so lines of code to get Tab completion, type checking, syntax validation, internationalisation, and more, saving you a ton of hassle.

### NBT Library

Nickel implements a complete library for SNBT parsing, NBT paths, and NBT matching, with many syntax features backported from newer Minecraft versions. Nickel even extends NBT paths to support method calls (wait, what?!).

For example, Nickel's SNBT parser can parse SNBT like this:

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

Notably, the SNBT Operation feature is extensible. Simply annotate a suitable method with `@SNBTFunction` to register a new SNBT operation right away!

For instance, OrbTellusCraft's test suite registers an operation as follows to make its test cases much more readable ([source](https://raw.githubusercontent.com/QGMoe/GeoCraft/ac379f0b0614b50d2c69f4050a12bfc0b8b1eb82/common/src/test/java/moe/qingu/geocraft/world/scheduler/%E5%8F%AF%E6%B5%8B%E8%AF%95%E7%9A%84%E8%AE%A1%E5%88%92%E5%88%BB.java)):

```java
@Nonnull
@SNBTFunction(name = "blockOf")
@SuppressWarnings("unused")
public static NBTTagInt 标签化方块(final @Nonnull NBTTagString block){
    return new NBTTagInt(Block.REGISTRY.getIDForObject(方块原料._全构造器_.进行映射(词块.of(block.getString())).getBlock()));
}
```

> <sub>**Translator's Note:** Chinese identifiers in the test code above — `标签化方块`: convert block to NBT tag; `方块原料._全构造器_.进行映射(...)`: resolve a block state from the test block registry; `词块`: shorthand block token.</sub>

With that in place, the test case only needs to be written like this ([source](https://raw.githubusercontent.com/QGMoe/GeoCraft/ac379f0b0614b50d2c69f4050a12bfc0b8b1eb82/common/src/test/resources/data/world/schedule/packed/%EF%BC%88%E5%8F%8D%EF%BC%89%E5%BA%8F%E5%88%97%E5%8C%96/%E6%B5%8B%E8%AF%95V1.in.snbt)):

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

> <sub>**Translator's Note:** Shorthand tokens & comments in the test data above — `"〇"`: air, `"石"`: stone, `"圆"`: cobblestone, `"基"`: bedrock; `#应丢弃`: `# should be discarded` (out-of-bounds Y coordinates).</sub>

Note that Nickel's parser does not support comments; the comments here are stripped specially when the test cases are read.

Nickel also provides the NBT path syntax and related functionality introduced in 1.14+, along with its own NBT path method extensions. Just like SNBT operations, other mods can register their own methods via annotations.

### Client-Side Features

Although Nickel is primarily a library, commands built with Nickel automatically gain several distinctive features, including a lightweight client-side hint and error reporting system (requires Nickel to be installed on the client). While it may not look as flashy as dedicated client-side completion mods, the information it provides is far from barebones:

![Client-side command parameter hint and completion candidates displayed above the chat input.](https://files.seeusercontent.com/2026/12/04/W4nq/pasted-image-1796366918732.webp)

> <sub>**Translator's Note:** Text in the screenshot — `<block_info|<工具名称:词元>>` means `<block_info|<tool_name:Token>>`, showing the current literal/parameter node name and its type (`Token`) alongside available completions.</sub>

![Client-side syntax error message in chat with a hover tooltip pinpointing the error location and showing command usage.](https://files.seeusercontent.com/2026/12/04/a9Jc/pasted-image-1796367005239.webp)

> <sub>**Translator's Note:** Text in the screenshot — Background error message: *"Syntax error occurred in command node `[NBT Path:NBT Path]`: NBT path method name cannot be empty"*; Hover tooltip: `...ry {}.abc./ <--` followed by *"Usage: `/atmosphere data query [nbt_path:NBT Path] [pos:BlockPos] [scale:Double]`"*.</sub>

On top of that, it also features nicely formatted, syntax-highlighted SNBT output:

![Formatted and colour-highlighted SNBT query output in the chat box.](https://files.seeusercontent.com/2026/12/04/Egr8/pasted-image-1796367147486.webp)

> <sub>**Translator's Note:** Text in the screenshot — *"Current layer `ma` from Y=16.0 to Y=84.0"* / *"Queried the following data:"*, followed by the highlighted SNBT output (and *"Set the time to 1000"* at the bottom).</sub>

Please note that Nickel is not a general-purpose command completion or syntax highlighting mod; only commands built with Nickel get the client-side features shown above.

## Notes

- Do not confuse Nickel with Brigadier;
- Remember to say にこにこに～ (*Nico Nico Nii~*);
- If you are looking for a general command completion or syntax highlighting mod, Nickel is currently not for you;
- Forge users should be careful not to download the Cleanroom/Outlands build, and vice versa;
- Nickel is still in early development—if you choose to use it, watch out for API changes;
- Some features of Nickel only take effect on Cleanroom/Outlands, such as `\N{}` Unicode name escapes.

## Writing Code for This Mod

### Contributing to the Mod Itself

If some part of this mod doesn't satisfy you and needs improvement, you are welcome to contribute code on GitHub via **Pull Request**.

As of now, developing this mod requires a **Java 25 JDK**. The mod is developed with both RetroFuturaGradle and the Cleanroom team's customised Unimined toolchain. The current build setup is copied over from [OrbTellusCraft](https://github.com/QGMoe/GeoCraft/blob/master/README_EN.md)—head over there for the detailed build workflow.

---

_Translation assistance for this mod is welcome and appreciated._

_**Note:** This documentation has been translated with the assistance of AI. While every effort has been made to ensure accuracy, please refer to [the original source](https://github.com/QGMoe/Nickel/blob/master/README.md) for absolute precision._
