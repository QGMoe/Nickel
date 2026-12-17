/*
 * Written in 2026 by QGMoe
 *
 * To the extent possible under law, the author(s) have dedicated all copyright
 * and related and neighboring rights to this software to the public domain
 * worldwide. This software is distributed without any warranty.
 *
 * You should have received a copy of the CC0 Public Domain Dedication along
 * with this software. If not, see <https://creativecommons.org/publicdomain/zero/1.0/>.
 *
 * 2026 年由 QGMoe 编写
 *
 * 在法律允许的范围内，作者已将本软件的全部版权及相关权利与邻接权
 * 贡献至全球公有领域。本软件的分发不附带任何担保。
 *
 * 你应当已随本软件收到一份 CC0 公有领域贡献宣告的副本。
 * 如果没有，请参阅 <https://creativecommons.org/publicdomain/zero/1.0/>。
 * 中文为非官方译文，如有疑议请以英文原文为准
 */

package moe.qingu.nickel.example;

import moe.qingu.nickel.command.argument.Argument;
import moe.qingu.nickel.mc.command.argument.ArgumentEntities;
import moe.qingu.nickel.command.exception.NickelRuntimeException;
import moe.qingu.nickel.command.node.functional.PrinterNode;
import net.minecraft.command.ICommand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.server.permission.DefaultPermissionLevel;

import javax.annotation.Nonnull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

import static moe.qingu.nickel.mc.command.MinecraftNodes.Server.N;
import static moe.qingu.nickel.text.Texts.plain;
import static moe.qingu.nickel.text.Texts.translation;

@SuppressWarnings("unused")
public final class CommandExamples {

    public static void helloworld(final @Nonnull FMLServerStartingEvent event){
        N.command("helloworld")
                .require(0)
                .requirePlayer(true)
//              .usage("不需要，可以自动生成")
                .then(N.print(ctx -> plain("hello world ").append(ctx.source.getSenderAsPlayer().getName())))
                .register(event);
    }

    @Nonnull
    public static ICommand giveFluid(){
        return N.command("givefluid")
                .require(2)
                .require("command.givefluid").allow(DefaultPermissionLevel.OP).register() // 对接 Forge 权限 API
//              .usage("不需要，可以自动生成")
                .then(N.$fluid("fluid")
                        .translate("nickel.example.givefluid.fluid.name") // 节点名称国际化
                        .then(N.$players("target")
                                .comment("nickel.example.givefluid.target.comment") // 给参数添加注释
                                .translate("nickel.example.givefluid.target.name")
                                .asOptional() // 省略时默认为执行者自己
                                .then(N.$NBT("tag")
                                        .translate("nickel.example.givefluid.tag.name")
                                        .asOptional()
                                        .fallback((node, ctx) -> new NBTTagCompound())
                                        .then(N.execute(ctx -> {
                                            final Fluid fluid = ctx.get("fluid", N::$fluid); // 可选传入参数节点类对象，以保证返回类型正确
                                            final ItemStack bucket = FluidUtil.getFilledBucket(
                                                    new FluidStack(fluid, Fluid.BUCKET_VOLUME, ctx.get("tag")));
                                            if (bucket.isEmpty()) throw new NickelRuntimeException(translation("nickel.example.givefluid.no_bucket", fluid.getName())); // 富文本构建便捷方法和专门异常类
                                            for (final Entity player : ArgumentEntities.getEntities(ctx, "target"))
                                                ItemHandlerHelper.giveItemToPlayer((EntityPlayer) player, bucket.copy());
                                            ctx.source.notifyCommandListener("nickel.example.givefluid.success", fluid.getLocalizedName(null));
                                        })))))
                .build();
    }

    @Nonnull
    public static ICommand calculator(){
        final Argument<String> method = new Argument<>("method", String.class);
        final PrinterNode.Printer<Object> calculator = ctx -> {
            final BigDecimal a = ctx.get("a", N::$decimal);
            final BigDecimal b = ctx.get("b", N::$decimal);
            final String m = ctx.get(method);
            final BigDecimal res;
            switch (m) {
                case "+":
                    res = a.add(b);
                    break;
                case "-":
                    res = a.subtract(b);
                    break;
                case "*":
                    res = a.multiply(b);
                    break;
                default:
                    res = a.divide(b, RoundingMode.CEILING);
                    break;
            }
            return plain("Your result is ").append(res.toPlainString());
        };
        final Supplier<List<String>> suggestRandomNumber =
                ()-> Collections.singletonList(String.valueOf(ThreadLocalRandom.current().nextInt()));
        return N.command("calculator")
                .require(2)
                .then(N.$decimal("a")
                        .suggestRaw(suggestRandomNumber)
                        .then(method.of(N::$token)
                                .allow("+","-","*","/","x")
                                .decorate(s -> "x".equals(s)? "*": s)
                                .then(N.$decimal("b")
                                        .suggestRaw(suggestRandomNumber)
                                        .then(N.print(calculator)))))
                .build();
    }
}
