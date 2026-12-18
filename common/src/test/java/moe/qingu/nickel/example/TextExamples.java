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

import moe.qingu.nickel.text.receiver.ConsoleTextReceiver;
import moe.qingu.nickel.text.style.ClickEvents;
import moe.qingu.nickel.text.style.TextColor;
import org.junit.jupiter.api.Test;

import static moe.qingu.nickel.text.Texts.plain;

public final class TextExamples {

    @Test
    public void helloworld(){
        plain("HelloWorld")
                .color(TextColor.of(0xFF, 0xFF, 0xFF))
                .bold(true)
                .clickTo(ClickEvents.OPEN_URL).then("https://qingu.moe")
                .sendTo(new ConsoleTextReceiver(ConsoleTextReceiver.ColorMode.RGB, System.out));
    }
}
