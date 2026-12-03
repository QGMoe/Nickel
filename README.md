# 镍 Nickel

<img src="https://raw.githubusercontent.com/QGMoe/Nickel/refs/heads/master/icon/Nickel-4-1.png" alt=""/>

镍（Nickel）是针对 Minecraft Java 1.12.2 的 Forge/Cleanroom/Outlands 加载器平台开发的现代化游戏命令库。镍并非是 Brigadier 的翻版或移植，而是在模组天圆地方（OrbTellusCraft）开发过程中，基于实际需求和痛点，从零设计并开发的项目。镍仍然处于早期开发阶段，不保证 API 稳定性和功能的可用性。

镍与 Brigadier 在设计上有诸多不同之处，但在代码样式上均采用流式构建器和嵌套缩进模式。由于风格类似但设计不同，因此请注意镍和 Brigadier 在类似设计上的关键分歧，避免乱套经验导致的奇妙问题。若使用 AI Agent 驱动开发，由于 AI 并不熟悉镍整体的设计，按 Brigadier 方式编写命令容易出现问题，因此建议让 AI 先熟悉镍，再进行开发。

## 功能 Features

### 命令构建

使用镍，开发者不必编写面条式的代码（这在 1.12.2 社区是个十足的痛点），而是可以编写出下列优雅的代码：

```java
@Nonnull
public static ICommand create(){
    return new CommandBuilder("givefluid")
            .require(2)
            .require("command.givefluid").allow(DefaultPermissionLevel.OP).register() // 对接 Forge 权限 API
//              .usage("不需要，可以自动生成")
            .then($fluid("fluid")
                    .translate("nickel.example.givefluid.fluid.name") // 节点名称国际化
                    .then($players("target")
                            .comment("nickel.example.givefluid.target.comment") // 给参数添加注释
                            .translate("nickel.example.givefluid.target.name")
                            .asOptional() // 省略时默认为执行者自己
                            .then($NBT("tag")
                                    .translate("nickel.example.givefluid.tag.name")
                                    .asOptional()
                                    .defaultAs((node, ctx) -> new NBTTagCompound())
                                    .then(execute(ctx -> {
                                        final Fluid fluid = ctx.get("fluid", FluidSelectorNode.class); // 可选传入参数节点类对象，以保证返回类型正确
                                        final ItemStack bucket = FluidUtil.getFilledBucket(
                                                new FluidStack(fluid, Fluid.BUCKET_VOLUME, ctx.get("tag")));
                                        if (bucket.isEmpty()) throw new NickelRuntimeException(translation("nickel.example.givefluid.no_bucket", fluid.getName())); // 富文本构建便捷方法和专门异常类
                                        for (final Entity player : ctx.getEntities("target"))
                                            ItemHandlerHelper.giveItemToPlayer((EntityPlayer) player, bucket.copy());
                                        ctx.notifyCommandListener("nickel.example.givefluid.success", fluid.getLocalizedName(null));
                                    })))))
            .build();
}
```
上面展示了一个命令 /givefluid 的实现，类似原版的 /give，但给的是流体桶。使用 Nickel 实现，只需十几行代码，便拥有了 Tab 补全、类型校验、语法校验、国际化等功能，反正就是省很多事情啦。

### NBT 库

镍实现了一整套 SNBT 语法解析、NBT 路径功能和 NBT 匹配功能库，且向下迁移了许多高版本语法。镍还拓展了 NBT 路径的能力，让 NBT 路径支持方法调用（什么？！）