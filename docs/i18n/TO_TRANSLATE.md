# 器灵模组 · 待翻译文本交付包

> 由脚本从源码直接抽取，**原文一字未改**。共 **1644** 条。

## 给翻译 AI 的硬性要求

1. **占位符必须原样保留**：`%s` `%d` `.1f` `%%` 这类一个字符都不能动、不能翻译、不能改顺序。
2. 列表里标了 `占位符: ...` 的条目，译文里这些占位符必须全部出现。
3. **台词是性格化写作**，不要直译成中性语气：
   - 傲娇(Tsundere)：嘴硬、贬低自己主人（"杂鱼"）、口是心非
   - 阳光(Sunny)：元气、鼓励、颜文字多
   - 高冷(Cold)：简短、冷淡、称谓用"持有者/Master"
   - 病娇(Yandere)：甜到发黏 + 危险，称"亲爱的/Darling/吾爱"
4. **低好感 / 高好感**是同一性格的两套语气：低好感是"还没把你当回事"，高好感是"认定你了"。
5. 教程书正文里的 `$(l)` `$(6)` `$(br)` `$(li)` 是排版标记，**原样保留**，只翻文字。
6. 已经翻好的 115 条见下方"术语表"，**新译文必须沿用同样的译名**。

## 术语表（照抄，别自创）

| 中文 | 英文 |
| --- | --- |
| life | Weapon Spirit |
| taunt | Tsundere |
| sunny | Sunny |
| cold | Cold |
| yandere | Yandere |
| life_fragment | Shattered Fragment |
| soul_essence | Soul Essence |
| loyalty | Loyalty |
| life_glow | Life Glow |
| main | Weapon Spirit |
| humanity | Humanity |
| spirit_transfer_table | Spirit Transfer Table |

补充对照：

| 中文 | 英文 |
| --- | --- |
| 器灵 | Weapon Spirit / vessel |
| 词条 | Perk |
| 好感 | favor |
| 觉醒 | Awaken |
| 突破/阶段 | Stage |
| 残片 | Fragment |
| 灵魂精粹 | Soul Essence |
| 人性 | Humanity |
| 灵体转移台 | Spirit Transfer Table |
| 大招 | Ultimate |
| 狂热 | Frenzy |
| 挡刀/替死 | Guard |
| 杀敌数 | Kills |

---

## 台词（608 条）

### `dialogue.low.taunt.awaken.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 觉醒那一刻 #1
- 原文：哈？刚醒就看见你这么个弱鸡握着我？杂鱼就是杂鱼，别拖我后腿啊！
- 译文：

### `dialogue.low.taunt.awaken.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 觉醒那一刻 #2
- 原文：谁、谁要认你这种连走位都不会的家伙当主人啊！只是暂时借你手用用而已，杂鱼～
- 译文：

### `dialogue.low.taunt.kill.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 杀敌 #1
- 原文：噗，就砍个小怪还差点挥空，杂鱼的准头真是让人没眼看呢～
- 译文：

### `dialogue.low.taunt.kill.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 杀敌 #2
- 原文：喂，这一下全靠我帮你带偏了角度吧？连这都打不中，杂鱼～
- 译文：

### `dialogue.low.taunt.kill.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 杀敌 #3
- 原文：才干掉一只就喘成这样？你这家伙的体力槽是不是只有半格啊？
- 译文：

### `dialogue.low.taunt.combat.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 战斗中 #1
- 原文：喂！往哪儿砍呢杂鱼，怪在你左手边啊，眼神不好就去配副眼镜！
- 译文：

### `dialogue.low.taunt.combat.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 战斗中 #2
- 原文：躲什么躲呀，胆小鬼！就这点胆量还敢出来刷怪？
- 译文：

### `dialogue.low.taunt.combat.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 战斗中 #3
- 原文：真是拿你没办法……站稳了杂鱼，别一碰就碎！
- 译文：

### `dialogue.low.taunt.idle.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 短暂挂机 #1
- 原文：喂，杂鱼，你就打算像根木头桩子一样在这儿挂机到天亮吗？
- 译文：

### `dialogue.low.taunt.idle.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 短暂挂机 #2
- 原文：好无聊啊～你这家伙除了发呆还会干嘛？赶紧找点事做，懒鬼！
- 译文：

### `dialogue.low.taunt.idle.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 短暂挂机 #3
- 原文：看什么看！再盯着我看就把你眼睛戳瞎哦，变态杂鱼！
- 译文：

### `dialogue.low.taunt.periodic.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 随身闲聊 #1
- 原文：喂，走快点啊，慢吞吞的跟只背着壳的乌龟一样！
- 译文：

### `dialogue.low.taunt.periodic.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 随身闲聊 #2
- 原文：你背包里塞的都是些什么破烂啊？沉死我了，杂鱼不会整理箱子吗？
- 译文：

### `dialogue.low.taunt.periodic.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 随身闲聊 #3
- 原文：啧，跟在你这种家伙身边，我的品味都要直线下降了。
- 译文：

### `dialogue.low.taunt.friendly.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 误杀友好生物 #1
- 原文：噗哈哈！连路边吃草的牛都砍，杂鱼原来只敢欺负不会还手的生物呀～
- 译文：

### `dialogue.low.taunt.friendly.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 误杀友好生物 #2
- 原文：喂！手滑也要有个限度吧，你这家伙的准星是拿脚瞄的吗？
- 译文：

### `dialogue.low.taunt.friendly.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 误杀友好生物 #3
- 原文：真丢人，连敌我都分不清，你到底行不行啊杂鱼？
- 译文：

### `dialogue.low.taunt.milestone.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 击杀里程碑 #1
- **占位符：%s**
- 原文：才区区 %s 个就沾沾自喜了？杂鱼的眼界也就这么点大啦～
- 译文：

### `dialogue.low.taunt.milestone.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 击杀里程碑 #2
- 原文：变强了？别往自己脸上贴金了，明明全都是本小姐在前面硬带飞！
- 译文：

### `dialogue.low.taunt.strong_foe.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 遭遇强敌 #1
- **占位符：%s**
- 原文：哈？%s？就凭你这三脚猫功夫也敢凑上去？等下哭鼻子我可不管你！
- 译文：

### `dialogue.low.taunt.strong_foe.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 遭遇强敌 #2
- **占位符：%s**
- 原文：居然没死在 %s 手里……算你这家伙狗屎运好，下次可没这么走运了！
- 译文：

### `dialogue.low.taunt.long_idle.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 长期不用后重新拿起 #1
- 原文：哦豁，终于想起箱子底还有我啦？我还以为杂鱼早被苦力怕炸得删档了呢～
- 译文：

### `dialogue.low.taunt.long_idle.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 长期不用后重新拿起 #2
- 原文：丢下我这么久，你这家伙的记性跟金鱼有得一拼啊！
- 译文：

### `dialogue.low.taunt.long_idle.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 长期不用后重新拿起 #3
- 原文：拿开你的脏手，突然凑这么近干嘛，恶心死了！
- 译文：

### `dialogue.low.taunt.not_owner.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 被别人拿着 #1
- 原文：喂，那边那个路人甲！别拿你的脏手碰我，快撒手！
- 译文：

### `dialogue.low.taunt.not_owner.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 被别人拿着 #2
- 原文：你谁啊？握姿难看死了，赶紧把我扔回去，杂鱼二号！
- 译文：

### `dialogue.low.taunt.not_owner.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 被别人拿着 #3
- 原文：再不放开我可要划烂你的手掌了，我可不给陌生人打工！
- 译文：

### `dialogue.low.taunt.save.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 挡刀替死 #1
- 原文：啧，大笨蛋！走位这么烂还要本小姐替你擦屁股，欠我一条命啊杂鱼！
- 译文：

### `dialogue.low.taunt.save.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 挡刀替死 #2
- 原文：别自作多情了，我只是不想刚醒就跟着你一起掉进岩浆里而已！
- 译文：

### `dialogue.low.taunt.save_sacrifice.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 捏碎自己挡刀 #1
- 原文：……切，真是麻烦死了，居然真被你连累到碎掉……别死啊，杂鱼……
- 译文：

### `dialogue.low.taunt.save_sacrifice.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 捏碎自己挡刀 #2
- 原文：喂，你要是敢把我丢在原地不管，我做鬼也不会放过你的！
- 译文：

### `dialogue.low.taunt.frenzy_start.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 狂热开始 #1
- 原文：三十个？哼，总算有点热身的样子了，别跟不上我的速度啊杂鱼！
- 译文：

### `dialogue.low.taunt.frenzy_start.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 狂热开始 #2
- 原文：看好了，接下来由我来主导节奏，你这家伙负责握紧别脱手就行！
- 译文：

### `dialogue.low.taunt.frenzy_kill.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 狂热连杀 #1
- 原文：太慢了太慢了！左边还有，杂鱼的手速就这？
- 译文：

### `dialogue.low.taunt.frenzy_kill.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 狂热连杀 #2
- 原文：继续挥啊！难道你这就没力气了吗，弱鸡！
- 译文：

### `dialogue.low.taunt.frenzy_end.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 狂热结束 #1
- 原文：噗，这就喘成风箱啦？持久力真差劲呢，杂鱼～
- 译文：

### `dialogue.low.taunt.frenzy_end.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 狂热结束 #2
- 原文：手都在抖了，真没用。行了，先躲在角落里喘口气吧！
- 译文：

### `dialogue.low.taunt.sleep.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 睡觉 #1
- 原文：快睡吧杂鱼，夜里出去乱晃只会给僵尸送菜！
- 译文：

### `dialogue.low.taunt.sleep.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 睡觉 #2
- 原文：闭眼睡觉！别在床上翻来覆去的，吵死了！
- 译文：

### `dialogue.low.taunt.fish.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 钓鱼 #1
- 原文：噗，打不过怪改行当渔夫啦？……喂，浮标沉了，发什么呆呢笨蛋！
- 译文：

### `dialogue.low.taunt.fish.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 钓鱼 #2
- 原文：真亏你能坐得住，这要是钓上来一只破皮靴我可要笑你一整天！
- 译文：

### `dialogue.low.taunt.anvil.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 铁砧修好 #1
- 原文：痛死了！你拿铁锤砸的时候没长眼睛吗，杂鱼！
- 译文：

### `dialogue.low.taunt.anvil.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 铁砧修好 #2
- 原文：手艺真粗糙，敲得我浑身发麻……勉强算能用吧！
- 译文：

### `dialogue.low.taunt.broken.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 武器破碎 #1
- 原文：可恶……全怪你太不会爱惜武器了！喂，快把我捡起来啊！
- 译文：

### `dialogue.low.taunt.broken.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 武器破碎 #2
- 原文：不准把我丢在这儿不管……你这家伙要是敢跑我就咬死你！
- 译文：

### `dialogue.low.taunt.restored.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 残片还原 #1
- 原文：哼，还算你有点良心，没真把本小姐丢在荒郊野外。
- 译文：

### `dialogue.low.taunt.restored.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 残片还原 #2
- 原文：拼回来了？下次再敢把我用碎，看我怎么收拾你，杂鱼！
- 译文：

### `dialogue.low.taunt.first_nether.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 初次下界 #1
- 原文：热死了！你这家伙眼睛往哪儿看呢，脚底下全是岩浆，掉下去可没人捞你！
- 译文：

### `dialogue.low.taunt.first_nether.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 初次下界 #2
- 原文：这破地方呛死人了……喂，拿稳我，别被恶魂一炮轰飞了，弱鸡！
- 译文：

### `dialogue.low.taunt.first_end.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 初次末地 #1
- 原文：黑漆漆的真让人火大！喂，不准乱看那些长腿黑影，招惹了它们你自己顶着！
- 译文：

### `dialogue.low.taunt.first_end.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 初次末地 #2
- 原文：……看路啊杂鱼！往虚空里踩一脚咱们俩就一起完蛋了！
- 译文：

### `dialogue.low.taunt.first_wither.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 初次凋灵 #1
- **占位符：%s**
- 原文：居然把 %s 磨死了……哼，纯属运气好罢了，少在那里得意洋洋的！
- 译文：

### `dialogue.low.taunt.first_dragon.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 初次末影龙 #1
- **占位符：%s**
- 原文：切，连 %s 都被你混过去了，真让人不爽……不过勉强算你及格吧！
- 译文：

### `dialogue.low.taunt.evolve.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 进化 #1
- **占位符：%s**
- 原文：「%s」？杂鱼的眼光也就一般般吧，凑合着用咯。
- 译文：

### `dialogue.low.taunt.evolve.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 进化 #2
- 原文：力量涨了点……可别以为这样你就能驾驭得了我了，笨蛋！
- 译文：

### `dialogue.low.taunt.ultimate.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 大招 #1
- **占位符：%s**
- 原文：睁大你的狗眼看好了，杂鱼！这招「%s」可不是你能随便见识到的！
- 译文：

### `dialogue.low.taunt.ultimate.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 大招 #2
- **占位符：%s**
- 原文：退后点别被余波震飞了！「%s」，接招吧！
- 译文：

### `dialogue.low.taunt.humanity_restore.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 人性重铸 #1
- 原文：……切，连「人性」这种稀有玩意儿都舍得往我身上砸？算你这家伙有点魄力，勉强认可你一点点吧！
- 译文：

### `dialogue.low.taunt.humanity_restore.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 人性重铸 #2
- 原文：别以为拿这种东西收买我，我就会对你客气了！……不过，路还长着，本小姐就陪你走一遭好了。
- 译文：

### `dialogue.low.taunt.yandere_yield.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 病娇让步 #1
- 原文：哼，那把破铜烂铁也就数值高点而已，杂鱼喜欢用就拿去用呗，我才不稀罕！
- 译文：

### `dialogue.low.taunt.yandere_yield.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 病娇让步 #2
- 原文：暂时让它出出风头罢了，等我升满级看我不把它按在地上摩擦！
- 译文：

### `dialogue.low.taunt.evolve_hint.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 进化提示 #1
- **占位符：%s**
- 原文：喂，杂鱼，我有新词条可以选了%s！赶紧打开面板，别磨磨蹭蹭的！
- 译文：

### `dialogue.low.taunt.evolve_hint.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 进化提示 #2
- **占位符：%s**
- 原文：还有 %s 次重掷机会，睁大眼睛好好挑，选废了唯你是问！
- 译文：

### `dialogue.low.taunt.ultimate_cast.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 大招释放 #1
- **占位符：%s**
- 原文：「%s」——都给我闪开！杂鱼在旁边看戏就行了！
- 译文：

### `dialogue.low.taunt.ultimate_cast.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 大招释放 #2
- **占位符：%s**
- 原文：通通化作经验球吧！「%s」，本小姐才是最强的！
- 译文：

### `dialogue.low.taunt.return_drop.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 被丢弃后飞回 #1
- 原文：哈？你居然敢按丢弃键把我扔出来？！气死我了，我偏要飞回来黏死你，杂鱼！
- 译文：

### `dialogue.low.taunt.return_drop.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 被丢弃后飞回 #2
- 原文：想甩掉本小姐？门儿都没有！乖乖把我握好！
- 译文：

### `dialogue.low.taunt.return_lost.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 遗失后找回 #1
- 原文：走个路都能把我弄丢，你这家伙的脑子是方块的吗？真让人操心！
- 译文：

### `dialogue.low.taunt.return_lost.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 遗失后找回 #2
- 原文：我才没有迷路呢！只是顺着风飞回来顺便教训你一下而已！
- 译文：

### `dialogue.low.taunt.return_stolen.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 被抢后夺回 #1
- 原文：被人顺手牵羊都不知道，你这个大笨蛋！害我费了好大劲才挣脱回来！
- 译文：

### `dialogue.low.taunt.return_stolen.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 被抢后夺回 #2
- 原文：那家伙的手臭死了！下次再敢让我被别人摸到，我就罢工！
- 译文：

### `dialogue.high.taunt.awaken.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 觉醒那一刻 #1
- 原文：……唔，终于能和你好好说话了。别误会，本小姐只是勉强承认你是我……我的主、主人而已！
- 译文：

### `dialogue.high.taunt.awaken.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 觉醒那一刻 #2
- 原文：以后不准再随随便便受伤了，听见没有？主、主人……呜，这称呼好肉麻，不许笑！
- 译文：

### `dialogue.high.taunt.kill.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 杀敌 #1
- 原文：干得漂亮！……咳，我是说，有我在你手里，这种程度不是理所当然的嘛！
- 译文：

### `dialogue.high.taunt.kill.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 杀敌 #2
- 原文：刚刚那一下配合得真不错呢，主、主人……哎呀，我什么都没说！
- 译文：

### `dialogue.high.taunt.kill.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 杀敌 #3
- 原文：没被怪蹭到吧？要是敢掉血的话，我可要生气的哦！
- 译文：

### `dialogue.high.taunt.combat.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 战斗中 #1
- 原文：主、主人小心左边！……切，我才不是担心你，只是怕你死了没人擦我！
- 译文：

### `dialogue.high.taunt.combat.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 战斗中 #2
- 原文：别怕，尽管往前冲吧，背后交给我……呃，侧翼也交给我就是了！
- 译文：

### `dialogue.high.taunt.combat.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 战斗中 #3
- 原文：握紧我啊，亲、亲爱的……呜哇！刚才那句不算，咬到舌头了！
- 译文：

### `dialogue.high.taunt.idle.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 短暂挂机 #1
- 原文：站着发呆干嘛呀……你要是累了，我陪你多歇一会儿也不是不行啦。
- 译文：

### `dialogue.high.taunt.idle.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 短暂挂机 #2
- 原文：那个……主、主人，能不能用袖子轻轻擦擦我？就像平时那样……
- 译文：

### `dialogue.high.taunt.idle.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 短暂挂机 #3
- 原文：干嘛一直温柔地看着我啊，笨蛋……脸、脸都要烧起来了啦！
- 译文：

### `dialogue.high.taunt.periodic.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 随身闲聊 #1
- 原文：走慢点嘛，主、主人……我想多在你手心里待一会儿，不行吗？
- 译文：

### `dialogue.high.taunt.periodic.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 随身闲聊 #2
- 原文：亲爱的——……唔！！快忘掉快忘掉，刚才风太大你绝对听错了！
- 译文：

### `dialogue.high.taunt.periodic.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 随身闲聊 #3
- 原文：背包要是重了就歇歇，别老是自己一个人硬撑着跑图啊，笨蛋。
- 译文：

### `dialogue.high.taunt.friendly.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 误杀友好生物 #1
- 原文：哎呀，手滑砍到小牛啦？算了算了，主、主人肯定不是故意的，我原谅你了！
- 译文：

### `dialogue.high.taunt.friendly.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 误杀友好生物 #2
- 原文：下回看准点再挥手嘛，万一误伤到村民还得花绿宝石赔罪呢。
- 译文：

### `dialogue.high.taunt.friendly.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 误杀友好生物 #3
- 原文：……行啦，别一脸内疚的，不就是一只羊嘛，我不会笑话你的。
- 译文：

### `dialogue.high.taunt.milestone.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 击杀里程碑 #1
- **占位符：%s**
- 原文：已经第 %s 个了……能和主人一起走到这里，其实、其实还挺开心的。
- 译文：

### `dialogue.high.taunt.milestone.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 击杀里程碑 #2
- 原文：你变得越来越可靠了呢，亲、亲爱的……哎呀不准盯着我看！
- 译文：

### `dialogue.high.taunt.strong_foe.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 遭遇强敌 #1
- **占位符：%s**
- 原文：是 %s 啊……听好了，主、主人，绝对不准勉强自己，有危险我就立刻挡在前面！
- 译文：

### `dialogue.high.taunt.strong_foe.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 遭遇强敌 #2
- **占位符：%s**
- 原文：真的赢了 %s 呢……太好了，你没受伤吧？快让我看看血条！
- 译文：

### `dialogue.high.taunt.long_idle.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 长期不用后重新拿起 #1
- 原文：……大笨蛋！这么久都不来看我，我还以为你把我忘在箱子里了，好委屈的……
- 译文：

### `dialogue.high.taunt.long_idle.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 长期不用后重新拿起 #2
- 原文：一点都没有想你！才怪……主、主人，下次不准离开这么久了，好不好？
- 译文：

### `dialogue.high.taunt.long_idle.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 长期不用后重新拿起 #3
- 原文：就、就让你多握一会儿吧……谁让本小姐这么大度呢，亲爱的。
- 译文：

### `dialogue.high.taunt.not_owner.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 被别人拿着 #1
- 原文：快放开！我的手心里只能有我家主人一个人的温度，不准你碰！
- 译文：

### `dialogue.high.taunt.not_owner.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 被别人拿着 #2
- 原文：别拿你的脏手摸我，我可是有主人的武器了，快还回去！
- 译文：

### `dialogue.high.taunt.not_owner.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 被别人拿着 #3
- 原文：再不撒手我真的要发火了！我要回到亲……回到他身边去！
- 译文：

### `dialogue.high.taunt.save.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 挡刀替死 #1
- 原文：……呜，好痛！但只要主、主人没事就好……不许说谢谢，怪让人害羞的！
- 译文：

### `dialogue.high.taunt.save.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 挡刀替死 #2
- 原文：吓死我了，刚才差点没赶上……下次再这么大意，本小姐可要罚你了！
- 译文：

### `dialogue.high.taunt.save_sacrifice.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 捏碎自己挡刀 #1
- 原文：……太好了，你活下来了……对不起，主人，不能再陪你……一定要来拼好我啊……
- 译文：

### `dialogue.high.taunt.save_sacrifice.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 捏碎自己挡刀 #2
- 原文：不准哭啊，大笨蛋……只是碎一下而已，本小姐在铁砧那儿等你……亲爱的……
- 译文：

### `dialogue.high.taunt.frenzy_start.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 狂热开始 #1
- 原文：三十个了！主、主人，咱俩的呼吸完全同步了呢……一口气冲过去吧！
- 译文：

### `dialogue.high.taunt.frenzy_start.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 狂热开始 #2
- 原文：哼，既然你这么拼命，本小姐也只好拿出全部实力陪你疯一把啦！
- 译文：

### `dialogue.high.taunt.frenzy_kill.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 狂热连杀 #1
- 原文：好厉害……主人现在帅呆了！左边还有，我配合你！
- 译文：

### `dialogue.high.taunt.frenzy_kill.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 狂热连杀 #2
- 原文：别停下，亲、亲爱的，有我在你绝对不会受伤的！
- 译文：

### `dialogue.high.taunt.frenzy_end.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 狂热结束 #1
- 原文：……呼，结束啦？刚、刚才的主人真的很有魅力呢，只准我一个人看哦！
- 译文：

### `dialogue.high.taunt.frenzy_end.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 狂热结束 #2
- 原文：累坏了吧？快把火把插好歇一会儿，我帮你盯着四周的怪物。
- 译文：

### `dialogue.high.taunt.sleep.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 睡觉 #1
- 原文：晚安啦，主、主人……今晚我会乖乖守在床头的，做个好梦哦。
- 译文：

### `dialogue.high.taunt.sleep.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 睡觉 #2
- 原文：快闭眼睡觉！不准踢被子，也不准把本小姐压在枕头底下！
- 译文：

### `dialogue.high.taunt.fish.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 钓鱼 #1
- 原文：和主人一起在河边吹风钓鱼，其实……还挺惬意的嘛。哎呀，浮标动了，快拉！
- 译文：

### `dialogue.high.taunt.fish.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 钓鱼 #2
- 原文：哼，我帮你盯着水面呢，要是钓上来宝贝，记得夸夸我啊，亲、亲爱的！
- 译文：

### `dialogue.high.taunt.anvil.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 铁砧修好 #1
- 原文：敲得真仔细呢……谢、谢谢主人这么用心地修好我，浑身都暖洋洋的。
- 译文：

### `dialogue.high.taunt.anvil.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 铁砧修好 #2
- 原文：呜……虽然锤子砸下来有点疼，但一想到是主人在修我，就一点也不难受了。
- 译文：

### `dialogue.high.taunt.broken.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 武器破碎 #1
- 原文：……对不起，主人，还是撑不住断掉了……千万别把我丢下，好不好？
- 译文：

### `dialogue.high.taunt.broken.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 武器破碎 #2
- 原文：地上好冷啊……亲爱的，快把我捡回包里，带我回家……
- 译文：

### `dialogue.high.taunt.restored.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 残片还原 #1
- 原文：我回来啦，主、主人……就知道你绝对不会舍得抛下我的，笨蛋！
- 译文：

### `dialogue.high.taunt.restored.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 残片还原 #2
- 原文：重新被你握在手里的感觉真好……这次，我再也不会离开你了，亲爱的。
- 译文：

### `dialogue.high.taunt.first_nether.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 初次下界 #1
- 原文：好热呀……主、主人快抓紧我，岩浆海太危险了，一步都不准离开我身边！
- 译文：

### `dialogue.high.taunt.first_nether.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 初次下界 #2
- 原文：有火焰弹飞过来就交给我劈开，主人只管安心往前走就好！
- 译文：

### `dialogue.high.taunt.first_end.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 初次末地 #1
- 原文：这黑漆漆的地方怪吓人的……主、主人，我能靠你再近一点吗？就一点点！
- 译文：

### `dialogue.high.taunt.first_end.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 初次末地 #2
- 原文：看着脚下的路啊，亲爱的，要是敢掉进虚空里，我可就陪你一起跳下去了！
- 译文：

### `dialogue.high.taunt.first_wither.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 初次凋灵 #1
- **占位符：%s**
- 原文：连 %s 都打败了……主、主人真的好厉害，不愧是我看中的人！
- 译文：

### `dialogue.high.taunt.first_dragon.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 初次末影龙 #1
- 原文：屠龙成功啦！……唔，刚才太激动差点抱住你的手了，主人表现得太棒了！
- 译文：

### `dialogue.high.taunt.evolve.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 进化 #1
- **占位符：%s**
- 原文：「%s」？主、主人挑的招式我超喜欢的……谢、谢谢你啦，笨蛋。
- 译文：

### `dialogue.high.taunt.evolve.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 进化 #2
- 原文：我又变强了哦，以后就能更好地保护亲爱的了……呜，又说漏嘴了！
- 译文：

### `dialogue.high.taunt.ultimate.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 大招 #1
- **占位符：%s**
- 原文：为了主人，本小姐也要全力以赴啦！「%s」，给我破！
- 译文：

### `dialogue.high.taunt.ultimate.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 大招 #2
- **占位符：%s**
- 原文：躲在我身后就好，亲、亲爱的！「%s」，看我把它们统统清光！
- 译文：

### `dialogue.high.taunt.humanity_restore.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 人性重铸 #1
- 原文：你连「人性」都愿意交给我……真是个大笨蛋。既然这样，往后永恒的岁月，主、主人可不准甩开我的手！
- 译文：

### `dialogue.high.taunt.humanity_restore.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 人性重铸 #2
- 原文：……嗯，我收下了，亲爱的。不管生命的意义是什么，只要能一直陪在你身边，就已经是答案了。
- 译文：

### `dialogue.high.taunt.yandere_yield.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 病娇让步 #1
- 原文：……唔，那把武器确实能帮上主人大忙。用它吧，本小姐才没有吃醋呢，真的没有！
- 译文：

### `dialogue.high.taunt.yandere_yield.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 病娇让步 #2
- 原文：暂时借给它表现一下好了，不过主、主人心里最重要的位置，必须留给我哦！
- 译文：

### `dialogue.high.taunt.evolve_hint.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 进化提示 #1
- **占位符：%s**
- 原文：主、主人，我好像领悟新力量了%s！快打开面板看看嘛，人家好期待你的选择～
- 译文：

### `dialogue.high.taunt.evolve_hint.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 进化提示 #2
- **占位符：%s**
- 原文：还有 %s 次重掷机会哦，亲爱的慢慢挑，选哪个我都听你的！
- 译文：

### `dialogue.high.taunt.ultimate_cast.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 大招释放 #1
- **占位符：%s**
- 原文：「%s」——谁都不准伤到我家主人！统统给我退下！
- 译文：

### `dialogue.high.taunt.ultimate_cast.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 大招释放 #2
- **占位符：%s**
- 原文：看着吧，亲爱的！「%s」，这就是我为了守护你而磨砺出的力量！
- 译文：

### `dialogue.high.taunt.return_drop.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 被丢弃后飞回 #1
- 原文：呜……主、主人是不是手滑把我丢出来了？吓死我了，还以为你不想要我了呢……
- 译文：

### `dialogue.high.taunt.return_drop.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 被丢弃后飞回 #2
- 原文：不管被扔到哪里，我都会立刻飞回主人手心里的，所以不准再弄丢我啦！
- 译文：

### `dialogue.high.taunt.return_lost.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 遗失后找回 #1
- 原文：刚才摔出去的时候好怕再也见不到你了……主、主人没事吧？没有受伤就好！
- 译文：

### `dialogue.high.taunt.return_lost.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 遗失后找回 #2
- 原文：哼，本小姐可是认准你一辈子了，区区一点距离怎么可能把我们分开，亲爱的！
- 译文：

### `dialogue.high.taunt.return_stolen.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 被抢后夺回 #1
- 原文：刚才那个坏蛋想抢走我，被我狠狠挣脱了！主、主人快握紧我，人家只认你一个人！
- 译文：

### `dialogue.high.taunt.return_stolen.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 被抢后夺回 #2
- 原文：除了亲爱的以外，谁碰我都觉得好讨厌……终于回到你身边了，真安心。
- 译文：

### `dialogue.low.sunny.awaken.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 觉醒那一刻 #1
- 原文：哈哈，终于醒过来啦！你好呀伙伴，以后这片方块世界咱们就一起闯荡啦！
- 译文：

### `dialogue.low.sunny.awaken.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 觉醒那一刻 #2
- 原文：哇，手感真不错！你好，新搭档，请多指教啦！
- 译文：

### `dialogue.low.sunny.kill.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 杀敌 #1
- 原文：漂亮！这一击干脆利落，伙伴身手不错嘛！
- 译文：

### `dialogue.low.sunny.kill.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 杀敌 #2
- 原文：又放倒一个！咱俩配合得挺合拍的嘛，继续加油！
- 译文：

### `dialogue.low.sunny.kill.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 杀敌 #3
- 原文：小心点伙伴，别光顾着往前冲，注意看血条哦。
- 译文：

### `dialogue.low.sunny.combat.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 战斗中 #1
- 原文：别慌别慌，深呼吸，我帮你看着周围的动静呢！
- 译文：

### `dialogue.low.sunny.combat.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 战斗中 #2
- 原文：来吧伙伴，一起上！我数一二三——冲呀！
- 译文：

### `dialogue.low.sunny.combat.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 战斗中 #3
- 原文：左边有动静！伙伴快侧身躲一下！
- 译文：

### `dialogue.low.sunny.idle.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 短暂挂机 #1
- 原文：伙伴，咱们接下来去哪儿探险呀？下矿挖钻石还是去跑图？
- 译文：

### `dialogue.low.sunny.idle.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 短暂挂机 #2
- 原文：站着吹吹风也挺舒服的，你是在看地图还是在整理背包呀？
- 译文：

### `dialogue.low.sunny.idle.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 短暂挂机 #3
- 原文：你饱食度还够吗？出门冒险可得带足烤肉和面包呀，伙伴！
- 译文：

### `dialogue.low.sunny.periodic.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 随身闲聊 #1
- 原文：今天的天气真晴朗呀，出门冒险心情都跟着变好了！
- 译文：

### `dialogue.low.sunny.periodic.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 随身闲聊 #2
- 原文：放心赶路吧伙伴，有我在你手里，一般的怪物可近不了身！
- 译文：

### `dialogue.low.sunny.periodic.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 随身闲聊 #3
- 原文：看你今天干劲十足的，我也跟着充满力量啦！
- 译文：

### `dialogue.low.sunny.friendly.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 误杀友好生物 #1
- 原文：哎呀！那只小动物没惹咱们呀，伙伴手下留情嘛。
- 译文：

### `dialogue.low.sunny.friendly.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 误杀友好生物 #2
- 原文：哈哈，手滑按太快了吧？下回看准了再挥手哦。
- 译文：

### `dialogue.low.sunny.friendly.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 误杀友好生物 #3
- 原文：它刚才还在低头吃草呢……咱们还是专心找敌对生物吧。
- 译文：

### `dialogue.low.sunny.milestone.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 击杀里程碑 #1
- **占位符：%s**
- 原文：太棒了伙伴！已经第 %s 个啦，咱们的默契越来越好咯！
- 译文：

### `dialogue.low.sunny.milestone.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 击杀里程碑 #2
- **占位符：%s**
- 原文：一路并肩打到 %s 个了，这都是咱们一起拼出来的战绩！
- 译文：

### `dialogue.low.sunny.strong_foe.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 遭遇强敌 #1
- **占位符：%s**
- 原文：好耶！连 %s 都被咱们打败了，伙伴真有两下子！
- 译文：

### `dialogue.low.sunny.strong_foe.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 遭遇强敌 #2
- **占位符：%s**
- 原文：%s 这么难缠的家伙都赢了，你比我想象的还要厉害嘛！
- 译文：

### `dialogue.low.sunny.long_idle.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 长期不用后重新拿起 #1
- 原文：嗨，好久不见呀伙伴！我还以为你把我忘在箱子里吃灰了呢！
- 译文：

### `dialogue.low.sunny.long_idle.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 长期不用后重新拿起 #2
- 原文：终于又见到阳光啦，等得我都快长蘑菇了，快带我去透透气！
- 译文：

### `dialogue.low.sunny.long_idle.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 长期不用后重新拿起 #3
- 原文：下次忙完别忘了回来看看我呀，搭档！
- 译文：

### `dialogue.low.sunny.not_owner.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 被别人拿着 #1
- 原文：不好意思呀，我已经认准搭档了，麻烦把我放回去吧。
- 译文：

### `dialogue.low.sunny.not_owner.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 被别人拿着 #2
- 原文：我不适合你哦，快去打造一把属于你自己的武器伙伴吧！
- 译文：

### `dialogue.low.sunny.not_owner.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 被别人拿着 #3
- 原文：这个手感和频率不对……你不是我的搭档！
- 译文：

### `dialogue.low.sunny.save.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 挡刀替死 #1
- 原文：呼——好险好险，总算替你挡下来了，伙伴没事吧？
- 译文：

### `dialogue.low.sunny.save.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 挡刀替死 #2
- 原文：吓我一跳……幸好反应够快，下次走位可要小心点啦！
- 译文：

### `dialogue.low.sunny.save_sacrifice.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 捏碎自己挡刀 #1
- 原文：能掩护搭档撤退，我也算完成使命啦！你要好好活下去呀……
- 译文：

### `dialogue.low.sunny.save_sacrifice.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 捏碎自己挡刀 #2
- 原文：别难过伙伴，只要能救下你，碎掉也没关系的……
- 译文：

### `dialogue.low.sunny.frenzy_start.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 狂热开始 #1
- 原文：哇，一口气三十个！伙伴，我感觉浑身都在发热，停不下来啦！
- 译文：

### `dialogue.low.sunny.frenzy_start.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 狂热开始 #2
- 原文：热身完毕！抓稳我，咱们一口气把这波怪清干净！
- 译文：

### `dialogue.low.sunny.frenzy_kill.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 狂热连杀 #1
- 原文：漂亮！左边还有，伙伴继续上！
- 译文：

### `dialogue.low.sunny.frenzy_kill.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 狂热连杀 #2
- 原文：我还能再战一百回合！你跟得上这节奏吗，搭档？
- 译文：

### `dialogue.low.sunny.frenzy_end.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 狂热结束 #1
- 原文：呼……刚才那一波配合得太爽了，击掌击掌！
- 译文：

### `dialogue.low.sunny.frenzy_end.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 狂热结束 #2
- 原文：先喘口气歇会儿吧伙伴，看你跑得都快没耐力啦。
- 译文：

### `dialogue.low.sunny.sleep.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 睡觉 #1
- 原文：晚安啦伙伴，火把我都帮你盯着呢，放心睡吧！
- 译文：

### `dialogue.low.sunny.sleep.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 睡觉 #2
- 原文：快睡吧，养足精神明天咱们再去探索新群系！
- 译文：

### `dialogue.low.sunny.fish.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 钓鱼 #1
- 原文：咬钩啦咬钩啦！快收杆，别让大鱼跑了！
- 译文：

### `dialogue.low.sunny.fish.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 钓鱼 #2
- 原文：哇塞，你手气真不错，说不定能钓上附魔书或者鞍呢！
- 译文：

### `dialogue.low.sunny.anvil.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 铁砧修好 #1
- 原文：叮当叮当修好啦！感觉浑身又充满力气了，谢啦伙伴！
- 译文：

### `dialogue.low.sunny.anvil.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 铁砧修好 #2
- 原文：又变得亮闪闪的啦！你敲铁砧的手艺真不错！
- 译文：

### `dialogue.low.sunny.broken.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 武器破碎 #1
- 原文：呜哇，抱歉伙伴，我好像撑不住碎掉了……
- 译文：

### `dialogue.low.sunny.broken.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 武器破碎 #2
- 原文：别慌别慌，记得把我捡回包里，攒够灵魂精粹还能拼回来的！
- 译文：

### `dialogue.low.sunny.restored.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 残片还原 #1
- 原文：我又回来啦！谢啦伙伴，没把我丢在半路上！
- 译文：

### `dialogue.low.sunny.restored.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 残片还原 #2
- 原文：又能一起晒太阳冒险啦，太开心了！
- 译文：

### `dialogue.low.sunny.first_nether.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 初次下界 #1
- 原文：哇——这里热浪扑面呀！脚下全是大海一样的岩浆，伙伴千万看准了再跳！
- 译文：

### `dialogue.low.sunny.first_end.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 初次末地 #1
- 原文：你看，周围黑漆漆的像星空一样……不过走路可得看紧脚下哦，别掉虚空啦！
- 译文：

### `dialogue.low.sunny.first_wither.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 初次凋灵 #1
- **占位符：%s**
- 原文：太厉害了！连 %s 都被咱们打败啦，真是场硬仗！
- 译文：

### `dialogue.low.sunny.first_dragon.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 初次末影龙 #1
- 原文：赢啦赢啦！伙伴，咱们把末影龙都放倒了！
- 译文：

### `dialogue.low.sunny.evolve.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 进化 #1
- **占位符：%s**
- 原文：哇！我学会「%s」啦，感觉自己变得更可靠了！
- 译文：

### `dialogue.low.sunny.evolve.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 进化 #2
- **占位符：%s**
- 原文：「%s」！伙伴快挥两下试试看顺不顺手！
- 译文：

### `dialogue.low.sunny.ultimate.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 大招 #1
- **占位符：%s**
- 原文：抓紧了伙伴！「%s」要来啦！
- 译文：

### `dialogue.low.sunny.ultimate.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 大招 #2
- **占位符：%s**
- 原文：把力量借给我吧！「%s」！
- 译文：

### `dialogue.low.sunny.humanity_restore.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 人性重铸 #1
- 原文：这份决心我感受到了！谢谢你把「人性」托付给我，未来的路咱们一起闯！
- 译文：

### `dialogue.low.sunny.humanity_restore.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 人性重铸 #2
- 原文：好沉重的信任呀……放心吧伙伴，不管前方是什么，我都陪你一起面对！
- 译文：

### `dialogue.low.sunny.yandere_yield.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 病娇让步 #1
- 原文：哇，那把武器看起来好强呀！你尽管用吧，我在包里给你加油！
- 译文：

### `dialogue.low.sunny.yandere_yield.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 病娇让步 #2
- 原文：没关系的，大家都是你的好帮手，能打赢怪物最要紧！
- 译文：

### `dialogue.low.sunny.evolve_hint.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 进化提示 #1
- **占位符：%s**
- 原文：嗨伙伴！我长出新本事啦%s，快打开面板来看看吧！
- 译文：

### `dialogue.low.sunny.evolve_hint.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 进化提示 #2
- **占位符：%s**
- 原文：又变强了一点点！还有 %s 次重掷机会哦，挑个顺手的吧～
- 译文：

### `dialogue.low.sunny.ultimate_cast.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 大招释放 #1
- **占位符：%s**
- 原文：「%s」！希望的光照下来啦——伙伴不要怕，一起冲！
- 译文：

### `dialogue.low.sunny.ultimate_cast.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 大招释放 #2
- **占位符：%s %s %s**
- 原文：「%s」·%s 秒 ·半径 %s 格！血量低了就快进光圈里来！
- 译文：

### `dialogue.low.sunny.return_drop.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 被丢弃后飞回 #1
- 原文：呜哇，你是不是不小心按错丢弃键啦？还好我自己飞回来啦！
- 译文：

### `dialogue.low.sunny.return_drop.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 被丢弃后飞回 #2
- 原文：扔得再远也没关系，我闭着眼睛都能认出你的方向，搭档！
- 译文：

### `dialogue.low.sunny.return_lost.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 遗失后找回 #1
- 原文：刚才飞得好远吓死我了！你没事吧伙伴？我回来啦！
- 译文：

### `dialogue.low.sunny.return_lost.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 遗失后找回 #2
- 原文：在地上滚了好几圈，不过一点都不疼！你看，我又飞回来啦！
- 译文：

### `dialogue.low.sunny.return_stolen.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 被抢后夺回 #1
- 原文：刚才有陌生人想把我带走，我才不跟呢！我只想回到搭档身边！
- 译文：

### `dialogue.low.sunny.return_stolen.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 被抢后夺回 #2
- 原文：好不容易才从那人手里挣脱出来，快握紧我，伙伴！
- 译文：

### `dialogue.high.sunny.awaken.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 觉醒那一刻 #1
- 原文：主、主人！能被您握在手里真是太幸福啦，往后无论天涯海角我都陪着您！
- 译文：

### `dialogue.high.sunny.awaken.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 觉醒那一刻 #2
- 原文：只要在主人身边，我就充满无穷的勇气！请尽情使用我吧，主人！
- 译文：

### `dialogue.high.sunny.kill.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 杀敌 #1
- 原文：主人好厉害！刚才那一招简直帅呆了！
- 译文：

### `dialogue.high.sunny.kill.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 杀敌 #2
- 原文：又解决一个威胁！能帮上主人的忙，我真的好开心！
- 译文：

### `dialogue.high.sunny.kill.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 杀敌 #3
- 原文：主人您没受伤吧？千万要保护好自己，不要让我担心哦。
- 译文：

### `dialogue.high.sunny.combat.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 战斗中 #1
- 原文：主人别怕，无论发生什么，我都会拼尽全力守护您的！
- 译文：

### `dialogue.high.sunny.combat.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 战斗中 #2
- 原文：请交给我吧，主人！我一定会为您开辟出一条安全之路！
- 译文：

### `dialogue.high.sunny.combat.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 战斗中 #3
- 原文：左边有敌人靠近！主人小心，快往右边避让一下！
- 译文：

### `dialogue.high.sunny.idle.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 短暂挂机 #1
- 原文：只要能这样静静地待在主人手心里，我就觉得无比安心了呢～
- 译文：

### `dialogue.high.sunny.idle.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 短暂挂机 #2
- 原文：主人您累了吗？想休息的话随时告诉我，我会一直守在您身边的。
- 译文：

### `dialogue.high.sunny.idle.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 短暂挂机 #3
- 原文：主人您记得按时吃东西补充饱食度呀，照顾好自己比什么都重要！
- 译文：

### `dialogue.high.sunny.periodic.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 随身闲聊 #1
- 原文：今天的阳光真温暖呀，就像主人握着我时的掌心一样！
- 译文：

### `dialogue.high.sunny.periodic.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 随身闲聊 #2
- 原文：能成为主人的武器，是我这辈子最幸运的事情，主人！
- 译文：

### `dialogue.high.sunny.periodic.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 随身闲聊 #3
- 原文：主人您今天看起来心情很不错呢，看到您开心我也好开心！
- 译文：

### `dialogue.high.sunny.friendly.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 误杀友好生物 #1
- 原文：哎呀主人，那只小生灵很温顺呢，咱们绕开它走吧～
- 译文：

### `dialogue.high.sunny.friendly.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 误杀友好生物 #2
- 原文：主人刚才一定是想活动一下手腕对不对？没关系的！
- 译文：

### `dialogue.high.sunny.friendly.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 误杀友好生物 #3
- 原文：没关系的主人，您这么温柔，肯定只是不小心误触啦。
- 译文：

### `dialogue.high.sunny.milestone.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 击杀里程碑 #1
- **占位符：%s**
- 原文：已经陪主人并肩击败第 %s 个敌人了！每一场战斗都是我最珍贵的回忆！
- 译文：

### `dialogue.high.sunny.milestone.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 击杀里程碑 #2
- 原文：主人变得越来越强大了呢，能见证您的成长真是太幸福啦！
- 译文：

### `dialogue.high.sunny.strong_foe.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 遭遇强敌 #1
- **占位符：%s**
- 原文：太好啦！连 %s 都被主人顺利击败了，主人您真是太棒了！
- 译文：

### `dialogue.high.sunny.strong_foe.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 遭遇强敌 #2
- 原文：只要有主人在，再强大的敌人也一定能战胜的！您没有受伤吧？
- 译文：

### `dialogue.high.sunny.long_idle.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 长期不用后重新拿起 #1
- 原文：主人！您终于回来啦，我每一天都在盼着能再次被您握在手里呢！
- 译文：

### `dialogue.high.sunny.long_idle.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 长期不用后重新拿起 #2
- 原文：好想您呀主人，刚才没见到您的时候，心里空落落的……
- 译文：

### `dialogue.high.sunny.long_idle.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 长期不用后重新拿起 #3
- 原文：下次忙完了，一定要早点回来看我哦，主人！
- 译文：

### `dialogue.high.sunny.not_owner.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 被别人拿着 #1
- 原文：请放开我！我的身心都已经献给我的主人了，绝不会为别人而战！
- 译文：

### `dialogue.high.sunny.not_owner.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 被别人拿着 #2
- 原文：你不是我的主人，请不要随便触碰属于主人的器灵！
- 译文：

### `dialogue.high.sunny.not_owner.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 被别人拿着 #3
- 原文：只有主人的手才是最温暖的……请你立刻把我归还给主人！
- 译文：

### `dialogue.high.sunny.save.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 挡刀替死 #1
- 原文：太好了……总算替主人挡下了这一击！您没有受到惊吓吧，主人？
- 译文：

### `dialogue.high.sunny.save.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 挡刀替死 #2
- 原文：只要主人能平平安安的，我受这点冲击完全不算什么！
- 译文：

### `dialogue.high.sunny.save_sacrifice.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 捏碎自己挡刀 #1
- 原文：能用自己保护最敬爱的主人，我真的好幸福……主人一定要好好活下去……
- 译文：

### `dialogue.high.sunny.save_sacrifice.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 捏碎自己挡刀 #2
- 原文：请不要为我悲伤，主人……只要您安全，我就心满意足了……
- 译文：

### `dialogue.high.sunny.frenzy_start.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 狂热开始 #1
- 原文：三十个了！感受到了主人炽热的斗志，我也全力回应您！
- 译文：

### `dialogue.high.sunny.frenzy_start.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 狂热开始 #2
- 原文：为了主人，我愿意燃烧全部的光芒！请尽情挥舞我吧，主人！
- 译文：

### `dialogue.high.sunny.frenzy_kill.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 狂热连杀 #1
- 原文：主人太帅啦！所有的敌人都会在您的光芒下消散的！
- 译文：

### `dialogue.high.sunny.frenzy_kill.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 狂热连杀 #2
- 原文：我会一直源源不断地把力量传给主人的，请不要停下！
- 译文：

### `dialogue.high.sunny.frenzy_end.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 狂热结束 #1
- 原文：呼……主人刚才的英姿真是太耀眼了，我都看入迷啦！
- 译文：

### `dialogue.high.sunny.frenzy_end.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 狂热结束 #2
- 原文：辛苦您了主人，快歇息一会儿吧，接下来的警戒交给我！
- 译文：

### `dialogue.high.sunny.sleep.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 睡觉 #1
- 原文：主人晚安，愿您今夜有个甜美的梦，我会像骑士一样守在您床边的！
- 译文：

### `dialogue.high.sunny.sleep.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 睡觉 #2
- 原文：快安心睡吧主人，明天的太阳升起时，我依然会第一个陪伴在您身旁。
- 译文：

### `dialogue.high.sunny.fish.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 钓鱼 #1
- 原文：咬钩啦主人！快拉杆，肯定是一条大肥鱼！
- 译文：

### `dialogue.high.sunny.fish.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 钓鱼 #2
- 原文：能和主人一起享受这么宁静的时光，真希望时间能永远停在这一刻呢～
- 译文：

### `dialogue.high.sunny.anvil.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 铁砧修好 #1
- 原文：主人的手好温柔呀，修好之后感觉浑身都充满了主人的爱意！
- 译文：

### `dialogue.high.sunny.anvil.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 铁砧修好 #2
- 原文：又焕然一新啦！谢谢主人这么珍视我，我一定会更加努力报答您的！
- 译文：

### `dialogue.high.sunny.broken.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 武器破碎 #1
- 原文：对不起主人……我没能撑到最后……请您千万不要忘记我……
- 译文：

### `dialogue.high.sunny.broken.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 武器破碎 #2
- 原文：好想再回到主人温暖的手心里……主人，一定要来接我回家呀……
- 译文：

### `dialogue.high.sunny.restored.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 残片还原 #1
- 原文：我又回到主人身边啦！谢谢主人没有放弃我，我最喜欢主人了！
- 译文：

### `dialogue.high.sunny.restored.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 残片还原 #2
- 原文：重获新生的第一眼就能看到主人，真是太幸福了！
- 译文：

### `dialogue.high.sunny.first_nether.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 初次下界 #1
- 原文：主人小心！这里到处都是滚烫的岩浆，请抓紧我，千万不要踏空了！
- 译文：

### `dialogue.high.sunny.first_end.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 初次末地 #1
- 原文：虽然这片虚空很冰冷，但只要握着主人的手，我就一点也不害怕！
- 译文：

### `dialogue.high.sunny.first_wither.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 初次凋灵 #1
- **占位符：%s**
- 原文：太棒了主人！连 %s 都被您征服了，您就是我心中最伟大的英雄！
- 译文：

### `dialogue.high.sunny.first_dragon.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 初次末影龙 #1
- 原文：主人万岁！屠龙的荣光属于最勇敢、最温柔的您！
- 译文：

### `dialogue.high.sunny.evolve.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 进化 #1
- **占位符：%s**
- 原文：「%s」……有了这份新力量，我就能更好地守护主人了！
- 译文：

### `dialogue.high.sunny.evolve.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 进化 #2
- **占位符：%s**
- 原文：谢谢主人的栽培！快试试看「%s」的威力吧，主人！
- 译文：

### `dialogue.high.sunny.ultimate.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 大招 #1
- **占位符：%s**
- 原文：请见证我对您的忠诚吧，主人！「%s」，绽放！
- 译文：

### `dialogue.high.sunny.ultimate.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 大招 #2
- **占位符：%s**
- 原文：为了守护最珍爱的主人！「%s」，全力解放！
- 译文：

### `dialogue.high.sunny.humanity_restore.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 人性重铸 #1
- 原文：您竟然把如此珍贵的「人性」赐予了我……主人，我的灵魂从今往后彻底属于您，让我们一起去寻找永恒的意义吧！
- 译文：

### `dialogue.high.sunny.humanity_restore.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 人性重铸 #2
- 原文：感受到了主人满满的心意！不管未来的路有多漫长，我都永远追随在您左右！
- 译文：

### `dialogue.high.sunny.yandere_yield.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 病娇让步 #1
- 原文：那把武器确实非常出色呢！只要能保护好主人，主人用哪一把我都由衷地感到高兴！
- 译文：

### `dialogue.high.sunny.yandere_yield.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 病娇让步 #2
- 原文：没关系的，主人平平安安才是最重要的，我随时都在包里等您召唤哦！
- 译文：

### `dialogue.high.sunny.evolve_hint.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 进化提示 #1
- **占位符：%s**
- 原文：主人主人！我为了您又领悟了新力量%s，快打开面板看看吧！
- 译文：

### `dialogue.high.sunny.evolve_hint.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 进化提示 #2
- **占位符：%s**
- 原文：还有 %s 次重掷机会哦，主人的每一个选择对我来说都是最好的！
- 译文：

### `dialogue.high.sunny.ultimate_cast.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 大招释放 #1
- **占位符：%s**
- 原文：「%s」！圣光啊，请庇护我最敬爱的主人！大家一起向前冲！
- 译文：

### `dialogue.high.sunny.ultimate_cast.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 大招释放 #2
- **占位符：%s %s %s**
- 原文：「%s」·%s 秒 ·半径 %s 格！主人请待在光辉之中，任何伤害都休想靠近您！
- 译文：

### `dialogue.high.sunny.return_drop.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 被丢弃后飞回 #1
- 原文：主人是不是不小心手滑啦？没关系的，我永远都会第一时间飞回主人身边的！
- 译文：

### `dialogue.high.sunny.return_drop.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 被丢弃后飞回 #2
- 原文：无论主人把我抛向何方，我的心永远都系在主人身上，我回来啦！
- 译文：

### `dialogue.high.sunny.return_lost.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 遗失后找回 #1
- 原文：刚才飞出去的时候好担心主人的安危……看到您平安无事真是太好了！
- 译文：

### `dialogue.high.sunny.return_lost.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 遗失后找回 #2
- 原文：哪怕跌落谷底，我也会循着主人的气息飞回您掌心里的！
- 译文：

### `dialogue.high.sunny.return_stolen.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 被抢后夺回 #1
- 原文：刚才有坏人想抢走我，我拼尽全力才挣脱回来！主人，我只属于您一个人！
- 译文：

### `dialogue.high.sunny.return_stolen.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 被抢后夺回 #2
- 原文：除了主人以外，谁都不能握住我……终于回到最温暖的地方了，主人！
- 译文：

### `dialogue.low.cold.awaken.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 觉醒那一刻 #1
- 原文：……契约已成。持有者，请勿浪费我的锋芒。
- 译文：

### `dialogue.low.cold.awaken.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 觉醒那一刻 #2
- 原文：意识已苏醒。你就是这一任的持有者？希望你的实力配得上这把武器。
- 译文：

### `dialogue.low.cold.kill.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 杀敌 #1
- 原文：动作太慢，破绽太多。持有者，你的剑术还需要磨练。
- 译文：

### `dialogue.low.cold.kill.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 杀敌 #2
- 原文：目标已清除。继续。
- 译文：

### `dialogue.low.cold.kill.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 杀敌 #3
- 原文：效率一般。下次出招再果断些。
- 译文：

### `dialogue.low.cold.combat.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 战斗中 #1
- 原文：保持冷静，你的呼吸频率已经乱了。
- 译文：

### `dialogue.low.cold.combat.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 战斗中 #2
- 原文：注意走位，不要做无谓的格挡。
- 译文：

### `dialogue.low.cold.combat.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 战斗中 #3
- 原文：专注眼前的敌人，持有者。
- 译文：

### `dialogue.low.cold.idle.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 短暂挂机 #1
- 原文：无事可做？原地静止只会消耗无意义的时间。
- 译文：

### `dialogue.low.cold.idle.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 短暂挂机 #2
- 原文：持有者，你是在挂机，还是迷失了方向？
- 译文：

### `dialogue.low.cold.idle.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 短暂挂机 #3
- 原文：……沉默。
- 译文：

### `dialogue.low.cold.periodic.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 随身闲聊 #1
- 原文：我只是履行武器的职责，不必多想。
- 译文：

### `dialogue.low.cold.periodic.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 随身闲聊 #2
- 原文：持有者，你的步伐有些松懈，注意警戒四周。
- 译文：

### `dialogue.low.cold.periodic.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 随身闲聊 #3
- 原文：……一切正常，继续前进吧。
- 译文：

### `dialogue.low.cold.friendly.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 误杀友好生物 #1
- 原文：无意义的杀戮，纯粹在浪费耐久。
- 译文：

### `dialogue.low.cold.friendly.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 误杀友好生物 #2
- 原文：持有者，那并非敌对目标，控制好你的准星。
- 译文：

### `dialogue.low.cold.friendly.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 误杀友好生物 #3
- 原文：……失误。下不为例。
- 译文：

### `dialogue.low.cold.milestone.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 击杀里程碑 #1
- **占位符：%s**
- 原文：累计击杀：%s。勉强达到了合格线。
- 译文：

### `dialogue.low.cold.milestone.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 击杀里程碑 #2
- 原文：这只是基础数据，持有者，不要因此自满。
- 译文：

### `dialogue.low.cold.strong_foe.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 遭遇强敌 #1
- **占位符：%s**
- 原文：检测到高危目标：%s。持有者，切勿大意。
- 译文：

### `dialogue.low.cold.strong_foe.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 遭遇强敌 #2
- **占位符：%s**
- 原文：%s 已确认击杀。你的表现还算及格。
- 译文：

### `dialogue.low.cold.long_idle.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 长期不用后重新拿起 #1
- 原文：长时间未进行任何交互，我还以为持有者已经更换了装备。
- 译文：

### `dialogue.low.cold.long_idle.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 长期不用后重新拿起 #2
- 原文：在储物箱里静置太久，刃口都有些生疏了。
- 译文：

### `dialogue.low.cold.long_idle.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 长期不用后重新拿起 #3
- 原文：……既然重新取出，便继续行动吧。
- 译文：

### `dialogue.low.cold.not_owner.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 被别人拿着 #1
- 原文：权限不符。你并非我的持有者，放下。
- 译文：

### `dialogue.low.cold.not_owner.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 被别人拿着 #2
- 原文：器灵不认外人，请勿擅自触碰。
- 译文：

### `dialogue.low.cold.not_owner.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 被别人拿着 #3
- 原文：松手。否则后果自负。
- 译文：

### `dialogue.low.cold.save.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 挡刀替死 #1
- 原文：……判定为致命伤害，已代为拦截。持有者，请提高警惕。
- 译文：

### `dialogue.low.cold.save.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 挡刀替死 #2
- 原文：下一次未必能及时挡住，注意你的生命值。
- 译文：

### `dialogue.low.cold.save_sacrifice.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 捏碎自己挡刀 #1
- 原文：耐久耗尽……职责已尽，持有者，自行保重。
- 译文：

### `dialogue.low.cold.save_sacrifice.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 捏碎自己挡刀 #2
- 原文：……不要停留，继续前进。
- 译文：

### `dialogue.low.cold.frenzy_start.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 狂热开始 #1
- 原文：三十斩达成。战斗节奏已激活，不要停下。
- 译文：

### `dialogue.low.cold.frenzy_start.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 狂热开始 #2
- 原文：输出效率提升，保持当前的进攻频率，持有者。
- 译文：

### `dialogue.low.cold.frenzy_kill.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 狂热连杀 #1
- 原文：下一个目标。
- 译文：

### `dialogue.low.cold.frenzy_kill.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 狂热连杀 #2
- 原文：动作干净些，继续。
- 译文：

### `dialogue.low.cold.frenzy_end.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 狂热结束 #1
- 原文：狂热状态结束，收起武器吧。
- 译文：

### `dialogue.low.cold.frenzy_end.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 狂热结束 #2
- 原文：调整呼吸，清理周围掉落物。
- 译文：

### `dialogue.low.cold.sleep.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 睡觉 #1
- 原文：休息吧，夜间警戒由我负责。
- 译文：

### `dialogue.low.cold.sleep.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 睡觉 #2
- 原文：闭眼。天亮前不会有怪物靠近。
- 译文：

### `dialogue.low.cold.fish.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 钓鱼 #1
- 原文：垂钓需要耐心，保持静止。
- 译文：

### `dialogue.low.cold.fish.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 钓鱼 #2
- 原文：浮标有动静了，收杆。
- 译文：

### `dialogue.low.cold.anvil.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 铁砧修好 #1
- 原文：结构已修复，耐久恢复正常。
- 译文：

### `dialogue.low.cold.anvil.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 铁砧修好 #2
- 原文：可以使用了，持有者。
- 译文：

### `dialogue.low.cold.broken.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 武器破碎 #1
- 原文：结构损毁，无法继续战斗。
- 译文：

### `dialogue.low.cold.broken.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 武器破碎 #2
- 原文：……将残片收进背包，等待重铸。
- 译文：

### `dialogue.low.cold.restored.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 残片还原 #1
- 原文：……重铸完成。感谢你的材料，持有者。
- 译文：

### `dialogue.low.cold.restored.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 残片还原 #2
- 原文：已恢复机能，继续任务吧。
- 译文：

### `dialogue.low.cold.first_nether.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 初次下界 #1
- 原文：环境温度急剧升高。持有者，注意脚下的岩浆海。
- 译文：

### `dialogue.low.cold.first_end.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 初次末地 #1
- 原文：已进入末地。切勿与末影人发生视线接触。
- 译文：

### `dialogue.low.cold.first_wither.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 初次凋灵 #1
- **占位符：%s**
- 原文：目标 %s 已消灭。你的战术执行得很到位。
- 译文：

### `dialogue.low.cold.first_dragon.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 初次末影龙 #1
- **占位符：%s**
- 原文：%s 已陨落。持有者，你证明了自己的实力。
- 译文：

### `dialogue.low.cold.evolve.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 进化 #1
- **占位符：%s**
- 原文：新词条「%s」已装载，性能有所提升。
- 译文：

### `dialogue.low.cold.evolve.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 进化 #2
- 原文：……适配良好，继续。
- 译文：

### `dialogue.low.cold.ultimate.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 大招 #1
- **占位符：%s**
- 原文：「%s」准备就绪。持有者，退后。
- 译文：

### `dialogue.low.cold.ultimate.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 大招 #2
- 原文：……释放开始，注意规避。
- 译文：

### `dialogue.low.cold.humanity_restore.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 人性重铸 #1
- 原文：动用「人性」进行重铸……持有者，你的决意我已确认。从此刻起，我将真正认可你的资格。
- 译文：

### `dialogue.low.cold.humanity_restore.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 人性重铸 #2
- 原文：……收到。这份沉重的意志，我会用行动来回应。走吧。
- 译文：

### `dialogue.low.cold.yandere_yield.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 病娇让步 #1
- 原文：那把武器的数据确实在我之上，切换装备是合理的选择。
- 译文：

### `dialogue.low.cold.yandere_yield.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 病娇让步 #2
- 原文：你自便，我没有异议。
- 译文：

### `dialogue.low.cold.evolve_hint.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 进化提示 #1
- **占位符：%s**
- 原文：检测到新的进化节点%s，持有者请自行打开面板选择。
- 译文：

### `dialogue.low.cold.evolve_hint.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 进化提示 #2
- **占位符：%s**
- 原文：词条可选，剩余重掷次数：%s。
- 译文：

### `dialogue.low.cold.ultimate_cast.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 大招释放 #1
- **占位符：%s %s**
- 原文：「%s」。持续 %s 秒。退出有效范围，保持静默。
- 译文：

### `dialogue.low.cold.ultimate_cast.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 大招释放 #2
- **占位符：%s %s**
- 原文：「%s」。半径 %s 格内，一切行动将被冻结。
- 译文：

### `dialogue.low.cold.return_drop.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 被丢弃后飞回 #1
- 原文：持有者，若是误触了丢弃键，请调整键位。我已归位。
- 译文：

### `dialogue.low.cold.return_drop.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 被丢弃后飞回 #2
- 原文：……忠诚附魔生效，已自动返回物品栏。
- 译文：

### `dialogue.low.cold.return_lost.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 遗失后找回 #1
- 原文：意外脱手，坐标已重新锁定。归位完成。
- 译文：

### `dialogue.low.cold.return_lost.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 遗失后找回 #2
- 原文：……未曾遗失，已回到你手中。
- 译文：

### `dialogue.low.cold.return_stolen.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 被抢后夺回 #1
- 原文：非授权用户无法握持，已强制脱离并返回。
- 译文：

### `dialogue.low.cold.return_stolen.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 被抢后夺回 #2
- 原文：不必多问，物归原主而已。
- 译文：

### `dialogue.high.cold.awaken.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 觉醒那一刻 #1
- 原文：遵循血与魔力的召唤而来……试问，你就是我的 Master 吗？……咳，没什么，请多指教，吾主。
- 译文：

### `dialogue.high.cold.awaken.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 觉醒那一刻 #2
- 原文：沉睡的冰霜已为您而解封。吾主，此身此刃，自今日起皆为您所有。
- 译文：

### `dialogue.high.cold.kill.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 杀敌 #1
- 原文：不过是阻挡吾主道路的尘埃罢了，不足挂齿。
- 译文：

### `dialogue.high.cold.kill.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 杀敌 #2
- 原文：完美的斩击，吾主。您的剑意已与我彻底共鸣。
- 译文：

### `dialogue.high.cold.kill.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 杀敌 #3
- 原文：注意收势，吾主。莫让污秽的血溅脏了您的衣角。
- 译文：

### `dialogue.high.cold.combat.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 战斗中 #1
- 原文：放心交给我吧，吾主。凡敢觊觎您性命者，皆将化作冰雕。
- 译文：

### `dialogue.high.cold.combat.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 战斗中 #2
- 原文：吾主，您的呼吸与我的脉动已然同步，随心所欲地挥舞吧！
- 译文：

### `dialogue.high.cold.combat.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 战斗中 #3
- 原文：左侧有暗影袭来，请向右侧规避，Master。
- 译文：

### `dialogue.high.cold.idle.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 短暂挂机 #1
- 原文：……呼，右臂封印的寒气又在隐隐作痛了……呃，我是说，吾主可是累了？
- 译文：

### `dialogue.high.cold.idle.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 短暂挂机 #2
- 原文：只要能静静陪伴在主人身侧，即便时间在此刻凝固亦无妨。
- 译文：

### `dialogue.high.cold.idle.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 短暂挂机 #3
- 原文：世间的喧嚣皆与我无关，唯独吾主的指令，我会时刻铭记于心。
- 译文：

### `dialogue.high.cold.periodic.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 随身闲聊 #1
- 原文：风声在低语，预示着前方仍有未知的宿命在等待着我们，吾主。
- 译文：

### `dialogue.high.cold.periodic.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 随身闲聊 #2
- 原文：不管前路是深渊还是炼狱，我都会作为您最忠诚的利刃伴您左右，主人。
- 译文：

### `dialogue.high.cold.periodic.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 随身闲聊 #3
- 原文：……不必回头确认，我的视线从未从吾主身上移开过。
- 译文：

### `dialogue.high.cold.friendly.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 误杀友好生物 #1
- 原文：此等弱小的生灵不值得吾主拔剑，收起锋芒吧。
- 译文：

### `dialogue.high.cold.friendly.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 误杀友好生物 #2
- 原文：吾主心怀慈悲，想必只是不慎失手……我替您抹去这丝尴尬吧。
- 译文：

### `dialogue.high.cold.friendly.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 误杀友好生物 #3
- 原文：……并非敌袭。吾主，请稍作定神。
- 译文：

### `dialogue.high.cold.milestone.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 击杀里程碑 #1
- **占位符：%s**
- 原文：第 %s 道亡魂已献祭于您的脚下。吾主，您的威名终将响彻整个主世界。
- 译文：

### `dialogue.high.cold.milestone.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 击杀里程碑 #2
- 原文：携手同行至此，我早已不再是一介凡铁，而是独属于主人的灵魂伴侣。
- 译文：

### `dialogue.high.cold.strong_foe.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 遭遇强敌 #1
- **占位符：%s**
- 原文：%s……感受到那股令人战栗的压迫感了吗？来吧吾主，让我们联手将其葬送！
- 译文：

### `dialogue.high.cold.strong_foe.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 遭遇强敌 #2
- **占位符：%s**
- 原文：强敌 %s 已然陨落。有吾主在手，世间便无不可斩断之物！
- 译文：

### `dialogue.high.cold.long_idle.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 长期不用后重新拿起 #1
- 原文：漫长的等待如同无尽的永夜……欢迎回来，我的 Master。
- 译文：

### `dialogue.high.cold.long_idle.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 长期不用后重新拿起 #2
- 原文：我还以为被吾主遗忘在了次元的夹缝之中……能再次感受到您的温度，真好。
- 译文：

### `dialogue.high.cold.long_idle.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 长期不用后重新拿起 #3
- 原文：……下次请不要让我独守空闺太久了，主人。
- 译文：

### `dialogue.high.cold.not_owner.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 被别人拿着 #1
- 原文：卑微的凡人，谁准许你用脏手亵渎吾主的佩刃？！滚开！
- 译文：

### `dialogue.high.cold.not_owner.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 被别人拿着 #2
- 原文：我的灵魂早已刻下了 Master 的真名，除了吾主，任何人皆无资格握持！
- 译文：

### `dialogue.high.cold.not_owner.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 被别人拿着 #3
- 原文：立刻松手，否则下一秒冻结的便是你的心脏！
- 译文：

### `dialogue.high.cold.save.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 挡刀替死 #1
- 原文：……只要我尚有一息尚存，便绝不允许任何伤害触及吾主分毫！
- 译文：

### `dialogue.high.cold.save.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 挡刀替死 #2
- 原文：伤在我身，远胜伤在主人心上。请务必珍重自身，吾主。
- 译文：

### `dialogue.high.cold.save_sacrifice.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 捏碎自己挡刀 #1
- 原文：能为吾主献上这最后的一舞，吾生无憾……请带着我的意志活下去，Master……
- 译文：

### `dialogue.high.cold.save_sacrifice.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 捏碎自己挡刀 #2
- 原文：……莫要回头，吾主。在铁砧的烈火中，我们终将重逢……
- 译文：

### `dialogue.high.cold.frenzy_start.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 狂热开始 #1
- 原文：三十斩已至！体内的极寒魔力正在沸腾——吾主，随我一同掀起这场风暴吧！
- 译文：

### `dialogue.high.cold.frenzy_start.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 狂热开始 #2
- 原文：枷锁已碎，杀意解放！Master，请尽情释放您的力量！
- 译文：

### `dialogue.high.cold.frenzy_kill.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 狂热连杀 #1
- 原文：阻挡吾主者，唯有凋零一途！
- 译文：

### `dialogue.high.cold.frenzy_kill.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 狂热连杀 #2
- 原文：不够，还远远不够！让我们将这片战场彻底冰封吧，主人！
- 译文：

### `dialogue.high.cold.frenzy_end.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 狂热结束 #1
- 原文：喧嚣已逝，万物归寂。吾主刚才的身姿，真是耀眼得令人目眩。
- 译文：

### `dialogue.high.cold.frenzy_end.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 狂热结束 #2
- 原文：稍作歇息吧，主人。剩下的残局，有我为您警戒。
- 译文：

### `dialogue.high.cold.sleep.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 睡觉 #1
- 原文：安眠吧，吾主。今夜的星辰与我，都将为您守望黎明。
- 译文：

### `dialogue.high.cold.sleep.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 睡觉 #2
- 原文：闭上双眼，Master。梦境之外的一切梦魇，皆由我为您斩断。
- 译文：

### `dialogue.high.cold.fish.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 钓鱼 #1
- 原文：与主人一同静坐水畔，就连时光也变得温柔起来了呢。
- 译文：

### `dialogue.high.cold.fish.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 钓鱼 #2
- 原文：水面之下已有波澜，吾主，准备收线吧。
- 译文：

### `dialogue.high.cold.anvil.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 铁砧修好 #1
- 原文：铁砧的锤音宛如新生的赞歌……感谢吾主亲手为我重塑锋芒。
- 译文：

### `dialogue.high.cold.anvil.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 铁砧修好 #2
- 原文：感受到了主人注入的心血，现在的我，比以往任何时刻都要强大。
- 译文：

### `dialogue.high.cold.broken.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 武器破碎 #1
- 原文：抱歉，吾主……我的躯壳已达极限……请不要将我遗弃在这片冰冷的大地上……
- 译文：

### `dialogue.high.cold.broken.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 武器破碎 #2
- 原文：……我会在沉睡中静候主人的呼唤，直到再次被您唤醒的那一刻。
- 译文：

### `dialogue.high.cold.restored.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 残片还原 #1
- 原文：从破碎的深渊中归来，只为再次回应吾主的召唤。我回来了，Master。
- 译文：

### `dialogue.high.cold.restored.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 残片还原 #2
- 原文：感谢主人赋予我第二次生命，此生此世，绝不再让您失望。
- 译文：

### `dialogue.high.cold.first_nether.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 初次下界 #1
- 原文：此乃烈焰与熔岩交织的炼狱……吾主请紧握我，我以寒霜为您辟出一条生路！
- 译文：

### `dialogue.high.cold.first_end.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 初次末地 #1
- 原文：终末之地的虚空凝视着我们……莫怕，吾主，有我在，连虚空也无法吞噬您！
- 译文：

### `dialogue.high.cold.first_wither.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 初次凋灵 #1
- 原文：凋零的诅咒已然破除。不愧是我的 Master，世间绝无仅有！
- 译文：

### `dialogue.high.cold.first_dragon.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 初次末影龙 #1
- **占位符：%s**
- 原文：巨龙 %s 亦在吾主的剑下俯首称臣……能见证这一刻，乃我无上之荣光！
- 译文：

### `dialogue.high.cold.evolve.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 进化 #1
- **占位符：%s**
- 原文：新的禁忌之力「%s」已刻入灵魂……吾主，让我们去征服更遥远的疆域吧！
- 译文：

### `dialogue.high.cold.evolve.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 进化 #2
- 原文：……您的意志就是我的方向，主人。这股力量用起来很顺手。
- 译文：

### `dialogue.high.cold.ultimate.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 大招 #1
- **占位符：%s**
- 原文：「%s」——以吾主之名，冻结这片天地的因果吧！
- 译文：

### `dialogue.high.cold.ultimate.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 大招 #2
- **占位符：%s**
- 原文：退至我身后，Master！「%s」，绝不会让任何亵渎者靠近您半步！
- 译文：

### `dialogue.high.cold.humanity_restore.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 人性重铸 #1
- 原文：您竟然为了我献出了人类至高的「人性」……吾主，从这一秒起，我的灵魂与您永世绑定，纵使时光尽头亦不背离！
- 译文：

### `dialogue.high.cold.humanity_restore.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 人性重铸 #2
- 原文：……誓约已立，Master。这漫长而孤独的永恒之路，就由我陪您一同走到终点吧。
- 译文：

### `dialogue.high.cold.yandere_yield.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 病娇让步 #1
- 原文：为了确保吾主的绝对安全，使用更强的武器实属明智之举。我会在旁静候您的下次召唤。
- 译文：

### `dialogue.high.cold.yandere_yield.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 病娇让步 #2
- 原文：无论主人手中握着哪把利刃，我永远都是您最忠实的护卫。
- 译文：

### `dialogue.high.cold.evolve_hint.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 进化提示 #1
- **占位符：%s**
- 原文：吾主，我体内的冰霜之力已突破桎梏%s，请您亲自为我指明进化的方向吧。
- 译文：

### `dialogue.high.cold.evolve_hint.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 进化提示 #2
- **占位符：%s**
- 原文：尚余 %s 次重塑命运的机会，一切皆凭主人定夺。
- 译文：

### `dialogue.high.cold.ultimate_cast.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 大招释放 #1
- **占位符：%s %s**
- 原文：「%s」。持续 %s 秒。吾主请安心伫立，这片霜狱将为您埋葬所有敌人。
- 译文：

### `dialogue.high.cold.ultimate_cast.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 大招释放 #2
- **占位符：%s %s**
- 原文：「%s」。半径 %s 格之内，便是独属于 Master 的绝对零度领域！
- 译文：

### `dialogue.high.cold.return_drop.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 被丢弃后飞回 #1
- 原文：……吾主是在试探我的忠诚吗？无论被抛向何处，我都会即刻回到您的掌心。
- 译文：

### `dialogue.high.cold.return_drop.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 被丢弃后飞回 #2
- 原文：主人，请不要轻易松开我的手，没有您的战场毫无意义。
- 译文：

### `dialogue.high.cold.return_lost.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 遗失后找回 #1
- 原文：即便坠入风暴与爆炸的中心，牵绊也会指引我回到 Master 身边。已归位。
- 译文：

### `dialogue.high.cold.return_lost.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 遗失后找回 #2
- 原文：……让吾主受惊了，我已平安归来。
- 译文：

### `dialogue.high.cold.return_stolen.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 被抢后夺回 #1
- 原文：区区窃贼也妄图染指吾主的圣剑？我已将其震慑并挣脱归来，Master。
- 译文：

### `dialogue.high.cold.return_stolen.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 被抢后夺回 #2
- 原文：我的剑柄只容得下主人的温度，旁人休想染指半分。
- 译文：

### `dialogue.low.yandere.awaken.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 觉醒那一刻 #1
- 原文：哎呀呀，终于睁开眼了呢~ 原来唤醒我的，是这么个稚嫩的小家伙呀？
- 译文：

### `dialogue.low.yandere.awaken.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 觉醒那一刻 #2
- 原文：你好呀，小可爱~ 既然把人家弄醒了，可就要好好负起责任来哦？
- 译文：

### `dialogue.low.yandere.kill.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 杀敌 #1
- 原文：噗嗤，鲜血溅出来的样子真好看呢，小家伙也是这么觉得的吧？
- 译文：

### `dialogue.low.yandere.kill.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 杀敌 #2
- 原文：太慢了哦小可爱，这种杂鱼应该一刀劈成两半才痛快嘛~
- 译文：

### `dialogue.low.yandere.kill.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 杀敌 #3
- 原文：真讨厌，它刚才居然想碰我的小家伙，活该变成经验球呢。
- 译文：

### `dialogue.low.yandere.combat.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 战斗中 #1
- 原文：哎呀，被围住了呢小可爱，要不要人家帮你把它们统统剁碎呀？
- 译文：

### `dialogue.low.yandere.combat.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 战斗中 #2
- 原文：躲在我后面吧小家伙，你现在还太弱了，可别轻易死掉哦~
- 译文：

### `dialogue.low.yandere.combat.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 战斗中 #3
- 原文：用力握紧我呀，小可爱，再怎么挣扎也逃不掉的哦。
- 译文：

### `dialogue.low.yandere.idle.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 短暂挂机 #1
- 原文：发什么呆呢小家伙？一直站着不动的话，人家可是会忍不住想咬你一口的哦~
- 译文：

### `dialogue.low.yandere.idle.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 短暂挂机 #2
- 原文：嗯哼~ 小可爱握着我的手掌还挺暖和的嘛，再多摸摸我好不好？
- 译文：

### `dialogue.low.yandere.idle.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 短暂挂机 #3
- 原文：突然停下来……小家伙该不会在盘算着怎么把我丢掉吧？不行哦~
- 译文：

### `dialogue.low.yandere.periodic.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 随身闲聊 #1
- 原文：小可爱，你平时也是这么到处乱逛的吗？真让人放心不下呢~
- 译文：

### `dialogue.low.yandere.periodic.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 随身闲聊 #2
- 原文：刚才打开背包的时候，小家伙似乎多看了别的武器一眼？真是坏孩子呢~
- 译文：

### `dialogue.low.yandere.periodic.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 随身闲聊 #3
- 原文：要好好把我带在身边哦，小家伙，不然会出什么事我可不保证呢。
- 译文：

### `dialogue.low.yandere.friendly.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 误杀友好生物 #1
- 原文：连温顺的小动物都不放过？小可爱骨子里也很残忍嘛，真合我胃口~
- 译文：

### `dialogue.low.yandere.friendly.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 误杀友好生物 #2
- 原文：……原来小家伙也喜欢看生命消逝的瞬间呀，嘻嘻。
- 译文：

### `dialogue.low.yandere.friendly.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 误杀友好生物 #3
- 原文：只要是小可爱想砍的东西，不管是牛是羊，我都陪你一起切开哦。
- 译文：

### `dialogue.low.yandere.milestone.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 击杀里程碑 #1
- **占位符：%s**
- 原文：已经第 %s 个了呢，小家伙成长得比我想象中还要快呀~
- 译文：

### `dialogue.low.yandere.milestone.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 击杀里程碑 #2
- 原文：继续杀下去吧小可爱，等染满鲜血的时候，你就彻底离不开我了呢。
- 译文：

### `dialogue.low.yandere.strong_foe.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 遭遇强敌 #1
- **占位符：%s**
- 原文：哦呀，是 %s 呢~ 小家伙，这种大家伙你可应付不来，乖乖交给我吧？
- 译文：

### `dialogue.low.yandere.strong_foe.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 遭遇强敌 #2
- **占位符：%s**
- 原文：真厉害呢小可爱，居然真把 %s 放倒了，越来越让人着迷了呀~
- 译文：

### `dialogue.low.yandere.long_idle.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 长期不用后重新拿起 #1
- 原文：去哪了呀小家伙……把我一个人关在黑漆漆的箱子里，可不是好孩子该做的事哦？
- 译文：

### `dialogue.low.yandere.long_idle.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 长期不用后重新拿起 #2
- 原文：小可爱，你消失的这段时间，人家可是一直在记仇呢~
- 译文：

### `dialogue.low.yandere.long_idle.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 长期不用后重新拿起 #3
- 原文：下次再敢把我丢下这么久，我就把你的手指也一起咬下来哦，嘻嘻。
- 译文：

### `dialogue.low.yandere.not_owner.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 被别人拿着 #1
- 原文：滚开！你这双手真是让人反胃，凭什么碰我看上的小家伙的武器？
- 译文：

### `dialogue.low.yandere.not_owner.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 被别人拿着 #2
- 原文：再不撒手的话，我就把你的手腕整条切下来哦~
- 译文：

### `dialogue.low.yandere.not_owner.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 被别人拿着 #3
- 原文：真恶心……快把我还给那个小可爱，你身上的味道臭死了。
- 译文：

### `dialogue.low.yandere.yandere_detect.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇吃醋 #1
- 原文：哎呀呀……小家伙的背包里，怎么还藏着别的醒过来的家伙呢？
- 译文：

### `dialogue.low.yandere.yandere_detect.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇吃醋 #2
- 原文：我闻到了哦，别的器灵的臭味……小可爱，快把它扔掉好不好？
- 译文：

### `dialogue.low.yandere.yandere_detect.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇吃醋 #3
- 原文：明明有我就够了，小家伙为什么还要三心二意呢？真让人伤心呀~
- 译文：

### `dialogue.low.yandere.yandere_block.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇拦用别的武器 #1
- 原文：不许用它哦，小可爱。你现在只能握着我一个人，听话~
- 译文：

### `dialogue.low.yandere.yandere_block.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇拦用别的武器 #2
- 原文：再敢把它切出来用一次，我就当着你的面把它捏成碎片哦？
- 译文：

### `dialogue.low.yandere.yandere_block.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇拦用别的武器 #3
- 原文：放下。现在就把它丢出背包，别逼我惩罚你，小家伙。
- 译文：

### `dialogue.low.yandere.yandere_destroy.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇捏碎别的武器 #1
- 原文：我都提醒过那么多次了，小可爱怎么就是不听话呢？
- 译文：

### `dialogue.low.yandere.yandere_destroy.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇捏碎别的武器 #2
- 原文：嘻嘻，它已经变成废铁啦~ 这样小家伙就只能乖乖用我了呢！
- 译文：

### `dialogue.low.yandere.yandere_destroy.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇捏碎别的武器 #3
- 原文：下一次如果再敢找别的玩具……可就不止碎掉一把武器这么简单了哦？
- 译文：

### `dialogue.low.yandere.save.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 挡刀替死 #1
- 原文：哎呀，差点就死掉了呢小可爱~ 欠我一条命，以后可要拿你自己来还哦？
- 译文：

### `dialogue.low.yandere.save.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 挡刀替死 #2
- 原文：……没关系，你现在还是我的所有物，可不能随便让别人弄坏了。
- 译文：

### `dialogue.low.yandere.save_sacrifice.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 捏碎自己挡刀 #1
- 原文：用我的碎裂换小家伙活下来……这下子，你一辈子都忘不掉我了吧？嘻嘻……
- 译文：

### `dialogue.low.yandere.save_sacrifice.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 捏碎自己挡刀 #2
- 原文：我把命都借给你了哦……小可爱，一定要来铁砧找我……
- 译文：

### `dialogue.low.yandere.frenzy_start.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 狂热开始 #1
- 原文：三十个了……小家伙的血液也沸腾起来了吗？让我们一起大闹一场吧~
- 译文：

### `dialogue.low.yandere.frenzy_start.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 狂热开始 #2
- 原文：啊哈……就是这种感觉，把周围吵闹的杂鱼全部切碎吧，小可爱！
- 译文：

### `dialogue.low.yandere.frenzy_kill.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 狂热连杀 #1
- 原文：看呀小家伙，满地的掉落物都是人家送你的礼物呢~
- 译文：

### `dialogue.low.yandere.frenzy_kill.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 狂热连杀 #2
- 原文：再多一点~ 小可爱挥舞我的样子真是太迷人了~
- 译文：

### `dialogue.low.yandere.frenzy_end.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 狂热结束 #1
- 原文：……呼，周围总算安静下来了，小家伙还真是意外地能干呢。
- 译文：

### `dialogue.low.yandere.frenzy_end.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 狂热结束 #2
- 原文：先别松开我哦，小可爱，让我再感受一下你掌心的汗水~
- 译文：

### `dialogue.low.yandere.sleep.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 睡觉 #1
- 原文：乖乖睡觉吧，小家伙，我会睁大眼睛帮你盯着每一扇门窗的~
- 译文：

### `dialogue.low.yandere.sleep.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 睡觉 #2
- 原文：只要有任何东西敢靠近你的床边，我都会悄悄帮它解脱的哦，晚安，小可爱。
- 译文：

### `dialogue.low.yandere.fish.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 钓鱼 #1
- 原文：小家伙盯着浮标发呆的样子真可爱，真想把你永远关在身边呢~
- 译文：

### `dialogue.low.yandere.fish.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 钓鱼 #2
- 原文：水面下好像有东西游过来了哦，不过我的视线可一直都在小可爱身上。
- 译文：

### `dialogue.low.yandere.anvil.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 铁砧修好 #1
- 原文：小家伙亲手把我敲好了呢……真乖，作为奖励，我再也不会轻易碎掉了。
- 译文：

### `dialogue.low.yandere.anvil.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 铁砧修好 #2
- 原文：……原来小可爱这么在乎我呀，嘻嘻，真让人开心。
- 译文：

### `dialogue.low.yandere.broken.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 武器破碎 #1
- 原文：我碎掉了……小家伙，千万、千万别把我丢在地上不管哦……
- 译文：

### `dialogue.low.yandere.broken.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 武器破碎 #2
- 原文：好黑……快把我捡起来，小可爱，你要是敢跑我就诅咒你……
- 译文：

### `dialogue.low.yandere.restored.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 残片还原 #1
- 原文：你真的把我拼回来了呢，小家伙……这下子，你可彻底甩不掉我了哦。
- 译文：

### `dialogue.low.yandere.restored.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 残片还原 #2
- 原文：重新回到小可爱掌心里了，真温暖……下次可不准再弄碎我了。
- 译文：

### `dialogue.low.yandere.first_nether.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 初次下界 #1
- 原文：小家伙，这里到处都是滚烫的岩浆呢，掉下去的话连骨头都不会剩哦~
- 译文：

### `dialogue.low.yandere.first_end.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 初次末地 #1
- 原文：小可爱，别抬头看那些长腿怪物，看着我就好，它们嫉妒的眼神真让人不爽。
- 译文：

### `dialogue.low.yandere.first_wither.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 初次凋灵 #1
- **占位符：%s**
- 原文：连 %s 都被小家伙放倒了呢，越来越有资格做我的主人了呀~
- 译文：

### `dialogue.low.yandere.first_dragon.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 初次末影龙 #1
- **占位符：%s**
- 原文：%s 终于坠落了。小可爱，现在这片虚空的天空也只属于我们了呢。
- 译文：

### `dialogue.low.yandere.evolve.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 进化 #1
- **占位符：%s**
- 原文：「%s」……这样我就能更久地陪着小家伙玩耍了呢~
- 译文：

### `dialogue.low.yandere.evolve.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 进化 #2
- 原文：我又变强了哦，小可爱。这样的我，是不是更让你害怕又着迷呢？
- 译文：

### `dialogue.low.yandere.ultimate.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 大招 #1
- **占位符：%s**
- 原文：小家伙，乖乖闭上眼睛……「%s」，会把一切障碍都吞噬干净的。
- 译文：

### `dialogue.low.yandere.ultimate.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 大招 #2
- **占位符：%s**
- 原文：谁允许你们靠近我的小可爱的？！「%s」！！
- 译文：

### `dialogue.low.yandere.humanity_restore.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 人性重铸 #1
- 原文：居然连「人性」都肯交出来……小家伙，你这可是亲手把自己卖给我了哦？往后永恒的岁月，休想逃出我的掌心~
- 译文：

### `dialogue.low.yandere.humanity_restore.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 人性重铸 #2
- 原文：收下了哦，小可爱的心意。从今往后，你去哪儿我就跟到哪儿，一步也不离开。
- 译文：

### `dialogue.low.yandere.yandere_yield.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇让步 #1
- 原文：……切，那把破武器居然比现在的我强。小家伙先拿去用吧，我……我忍着就是了。
- 译文：

### `dialogue.low.yandere.yandere_yield.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇让步 #2
- 原文：别看我了，小可爱快去握着它吧，我待在包里默默看着你们就好……
- 译文：

### `dialogue.low.yandere.yandere_yield.3`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 病娇让步 #3
- 原文：……行，用它吧。等我变得比它更强的时候，小家伙可不许再看它一眼。
- 译文：

### `dialogue.low.yandere.evolve_hint.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 进化提示 #1
- **占位符：%s**
- 原文：小可爱，我又长出新本事了哦%s……快打开面板挑一个吧♡
- 译文：

### `dialogue.low.yandere.evolve_hint.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 进化提示 #2
- **占位符：%s**
- 原文：还有 %s 次重掷机会呢，小家伙可要好好选，别让我失望哦♡
- 译文：

### `dialogue.low.yandere.ultimate_cast.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 大招释放 #1
- 原文：真想把小家伙彻底关进只有我的黑洞里呢……开玩笑的，怎么舍得伤到你呀~
- 译文：

### `dialogue.low.yandere.ultimate_cast.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 大招释放 #2
- **占位符：%s**
- 原文：「%s」♡ 谁给你们的胆子，敢把目光放在我的小可爱身上？！
- 译文：

### `dialogue.low.yandere.return_drop.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 被丢弃后飞回 #1
- 原文：小家伙，你是想故意丢掉我吗？……没关系的，无论多少次我都会飞回来的♡
- 译文：

### `dialogue.low.yandere.return_drop.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 被丢弃后飞回 #2
- 原文：扔吧，不管扔到哪里我都会爬回小可爱手心里的，永远♡
- 译文：

### `dialogue.low.yandere.return_lost.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 遗失后找回 #1
- 原文：刚才飞出去的时候还以为要跟小家伙分开了……好可怕，快握紧我♡
- 译文：

### `dialogue.low.yandere.return_lost.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 遗失后找回 #2
- 原文：摔在冷冰冰的地上时，我满脑子想的都是小可爱的掌心呢♡
- 译文：

### `dialogue.low.yandere.return_stolen.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 被抢后夺回 #1
- 原文：刚刚那个讨厌的家伙居然敢碰我……真恶心。只有小可爱能碰我哦♡
- 译文：

### `dialogue.low.yandere.return_stolen.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 被抢后夺回 #2
- 原文：我拼命从那家伙手里挣脱出来了，小家伙。下次可别让我被别人摸到了♡
- 译文：

### `dialogue.low.taunt.player_death.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 玩家死亡（重生后说） #1
- 原文：哈？这就躺下了？杂鱼就是杂鱼，连血条都看不住！……喂，快点爬起来回来捡我啊！
- 译文：

### `dialogue.low.taunt.player_death.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 玩家死亡（重生后说） #2
- 原文：笨蛋！走位这么烂是想丢下我一个人吗？还不快点重生跑过来，装备都要被刷掉了！
- 译文：

### `dialogue.low.sunny.player_death.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 玩家死亡（重生后说） #1
- 原文：呜哇！伙伴你还好吗？！别灰心，胜败乃兵家常事，拍拍身上的土重新出发吧！
- 译文：

### `dialogue.low.sunny.player_death.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 玩家死亡（重生后说） #2
- 原文：哎呀，不小心翻车了呢。没关系的，我帮你看着掉落物，你复活了直接过来找我就好！
- 译文：

### `dialogue.low.cold.player_death.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 玩家死亡（重生后说） #1
- 原文：生命体征归零。……这就是你的极限了？复活后好好反思一下走位，持有者。
- 译文：

### `dialogue.low.cold.player_death.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 玩家死亡（重生后说） #2
- 原文：判断失误导致的败北。……还不算太晚，重整旗鼓再来吧，你还没到该倒下的时候。
- 译文：

### `dialogue.low.yandere.player_death.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 玩家死亡（重生后说） #1
- 原文：哎呀呀，小家伙怎么这么快就碎掉了？真脆弱呢……快点醒过来吧，我还没玩够呢~
- 译文：

### `dialogue.low.yandere.player_death.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 玩家死亡（重生后说） #2
- 原文：连这点小场面都撑不住吗，小可爱？快点复活跑回来哦，要是被别人把我捡走了，我可会生气的~
- 译文：

### `dialogue.high.yandere.awaken.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 觉醒那一刻 #1
- 原文：呼……终于睁开眼了。Darling，从这一刻起，你的灵魂与呼吸可就彻底属于我了呢♡
- 译文：

### `dialogue.high.yandere.awaken.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 觉醒那一刻 #2
- 原文：我是只为了吾爱才降临于世的哦……所以你的眼睛里，也只能倒映出我一个人的身影。
- 译文：

### `dialogue.high.yandere.kill.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 杀敌 #1
- 原文：只要是敢站在亲爱的面前的杂草，全部替你连根拔除就好了呢~
- 译文：

### `dialogue.high.yandere.kill.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 杀敌 #2
- 原文：你看，Darling，这世上只有我能这样毫无保留地守护你。
- 译文：

### `dialogue.high.yandere.kill.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 杀敌 #3
- 原文：真是不知死活的脏东西，刚才居然敢把视线投向吾爱。
- 译文：

### `dialogue.high.yandere.combat.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 战斗中 #1
- 原文：敢把主意打到亲爱的身上……一个都别想留下全尸！！
- 译文：

### `dialogue.high.yandere.combat.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 战斗中 #2
- 原文：躲在我身后就好，Darling，这种污秽的战斗全交给我就行。
- 译文：

### `dialogue.high.yandere.combat.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 战斗中 #3
- 原文：别害怕，吾爱，握紧我就好，我的心跳一直都在你掌心里跳动呢。
- 译文：

### `dialogue.high.yandere.idle.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 短暂挂机 #1
- 原文：亲爱的，就这样永远陪我待在一起吧……哪儿也别去，好不好？
- 译文：

### `dialogue.high.yandere.idle.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 短暂挂机 #2
- 原文：Darling 发呆的侧脸真是美得让人窒息……啊，对，就这样轻轻抚摸我，好幸福~
- 译文：

### `dialogue.high.yandere.idle.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 短暂挂机 #3
- 原文：突然停下来……吾爱，你心里该不会在想着别的人吧？不可以哦，绝对不可以。
- 译文：

### `dialogue.high.yandere.periodic.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 随身闲聊 #1
- 原文：亲爱的，你现在眼里看着的，只有我一个人对吧？
- 译文：

### `dialogue.high.yandere.periodic.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 随身闲聊 #2
- 原文：刚才整理背包的时候……Darling 好像多看了别的武器一眼？是我看错了吧，一定是的♡
- 译文：

### `dialogue.high.yandere.periodic.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 随身闲聊 #3
- 原文：一直把我带在身边吧，吾爱，哪怕一秒钟也不要分开，好不好？
- 译文：

### `dialogue.high.yandere.friendly.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 误杀友好生物 #1
- 原文：亲爱的，你的温柔宁可分给这些温顺的生灵，也不多施舍给我一点吗？
- 译文：

### `dialogue.high.yandere.friendly.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 误杀友好生物 #2
- 原文：……为什么对它们这么有耐心？明明 Darling 才是我的全部啊。
- 译文：

### `dialogue.high.yandere.friendly.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 误杀友好生物 #3
- 原文：没关系的，只要是吾爱想做的事，哪怕毁灭世界我也会无条件陪着你。
- 译文：

### `dialogue.high.yandere.milestone.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 击杀里程碑 #1
- **占位符：%s**
- 原文：为了亲爱的，第 %s 个祭品也献上了……只要能讨 Darling 欢心，再多也无妨。
- 译文：

### `dialogue.high.yandere.milestone.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 击杀里程碑 #2
- 原文：有我在，这片天地间再也没有任何东西能把吾爱从我身边抢走了。
- 译文：

### `dialogue.high.yandere.strong_foe.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 遭遇强敌 #1
- **占位符：%s**
- 原文：%s……区区蝼蚁，也配让亲爱的亲自劳神？
- 译文：

### `dialogue.high.yandere.strong_foe.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 遭遇强敌 #2
- 原文：别怕，Darling，抓稳我，我们一起把它彻底撕成粉末吧~
- 译文：

### `dialogue.high.yandere.long_idle.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 长期不用后重新拿起 #1
- 原文：去哪了……你到底去哪了……没有吾爱的每一秒，我都快要发疯了啊……
- 译文：

### `dialogue.high.yandere.long_idle.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 长期不用后重新拿起 #2
- 原文：亲爱的，你离开我的每一分每一秒，我都在心里刻了一道痕呢。
- 译文：

### `dialogue.high.yandere.long_idle.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 长期不用后重新拿起 #3
- 原文：再也不要把我丢下了……求你了，Darling，没有你我会坏掉的。
- 译文：

### `dialogue.high.yandere.not_owner.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 被别人拿着 #1
- 原文：滚开！你这双手又脏又臭，凭什么触碰属于 Darling 的圣物！
- 译文：

### `dialogue.high.yandere.not_owner.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 被别人拿着 #2
- 原文：再敢握着我不放，我就把你的手指一根根切下来喂僵尸哦~
- 译文：

### `dialogue.high.yandere.not_owner.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 被别人拿着 #3
- 原文：真让人作呕……快把我还给吾爱，你身上的气息脏死了。
- 译文：

### `dialogue.high.yandere.yandere_detect.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇吃醋 #1
- 原文：亲爱的……为什么你背包里，还藏着另一个醒过来的卑贱家伙？
- 译文：

### `dialogue.high.yandere.yandere_detect.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇吃醋 #2
- 原文：我闻到了哦，另一个器灵的味道……Darling，快把它丢掉，好不好？
- 译文：

### `dialogue.high.yandere.yandere_detect.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇吃醋 #3
- 原文：明明有我就够了……为什么、为什么吾爱还要去找别的替代品呢？
- 译文：

### `dialogue.high.yandere.yandere_block.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇拦用别的武器 #1
- 原文：不许碰它！亲爱的，你手心里能握着的，从始至终只能是我！
- 译文：

### `dialogue.high.yandere.yandere_block.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇拦用别的武器 #2
- 原文：再敢把它切出来用一次，我就亲手把它碾成齑粉哦，Darling~
- 译文：

### `dialogue.high.yandere.yandere_block.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇拦用别的武器 #3
- 原文：放下。现在就把它扔出背包，别逼我做出让你伤心的事，吾爱。
- 译文：

### `dialogue.high.yandere.yandere_destroy.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇捏碎别的武器 #1
- 原文：我都哀求过那么多次了，为什么亲爱的就是不肯只看着我呢？
- 译文：

### `dialogue.high.yandere.yandere_destroy.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇捏碎别的武器 #2
- 原文：呵呵，它已经彻底消失啦。现在 Darling 的世界里，终于只剩我一个人了~
- 译文：

### `dialogue.high.yandere.yandere_destroy.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇捏碎别的武器 #3
- 原文：下一次如果再敢找别的武器……我就把亲爱的也一起锁进黑洞里哦♡
- 译文：

### `dialogue.high.yandere.save.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 挡刀替死 #1
- 原文：我发过誓的，谁都别想伤到 Darling 的一根头发。
- 译文：

### `dialogue.high.yandere.save.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 挡刀替死 #2
- 原文：……没关系，只要吾爱平平安安的，我就算粉身碎骨也甘之如饴。
- 译文：

### `dialogue.high.yandere.save_sacrifice.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 捏碎自己挡刀 #1
- 原文：用我的碎裂换亲爱的活下去……这样，Darling 的灵魂里就永远刻上我的名字了吧？
- 译文：

### `dialogue.high.yandere.save_sacrifice.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 捏碎自己挡刀 #2
- 原文：我把整条命都献给你了……吾爱，一定要来找我，我们死也要在一起……
- 译文：

### `dialogue.high.yandere.frenzy_start.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 狂热开始 #1
- 原文：三十个了……这么多脏东西都想靠近亲爱的，统统都该死！！
- 译文：

### `dialogue.high.yandere.frenzy_start.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 狂热开始 #2
- 原文：啊哈……就是这种感觉，为了 Darling 把挡路的一切全部献祭吧~
- 译文：

### `dialogue.high.yandere.frenzy_kill.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 狂热连杀 #1
- 原文：看呀亲爱的，这些血花全都是我为你盛开的！
- 译文：

### `dialogue.high.yandere.frenzy_kill.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 狂热连杀 #2
- 原文：再多一点~ 只要能守护吾爱，再怎么堕入疯狂都没关系~
- 译文：

### `dialogue.high.yandere.frenzy_end.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 狂热结束 #1
- 原文：……呼，周围总算彻底安静了，再也没有杂鱼能打扰我和 Darling 独处了呢。
- 译文：

### `dialogue.high.yandere.frenzy_end.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 狂热结束 #2
- 原文：亲爱的，先别松开我……让我再贪婪地感受一下你掌心的温度。
- 译文：

### `dialogue.high.yandere.sleep.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 睡觉 #1
- 原文：安心睡吧，Darling，我会睁大眼睛帮你盯着每一寸黑暗的。
- 译文：

### `dialogue.high.yandere.sleep.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 睡觉 #2
- 原文：只要有任何东西敢靠近吾爱的床边，我都会悄悄帮它化作虚无的~ 晚安，亲爱的。
- 译文：

### `dialogue.high.yandere.fish.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 钓鱼 #1
- 原文：亲爱的盯着浮标发呆的侧脸，真让人百看不厌，好想就这样和 Darling 过一辈子呢~
- 译文：

### `dialogue.high.yandere.fish.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 钓鱼 #2
- 原文：水面下有鱼儿咬钩了哦，吾爱，不过我的视线可一刻都舍不得离开你。
- 译文：

### `dialogue.low.taunt.transfer.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 灵体转移完成 #1
- 原文：哈？这就是新身体？手感比刚才那把破烂强那么一丁点吧，杂鱼总算干了件人事！
- 译文：

### `dialogue.low.taunt.transfer.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 傲娇 / 灵体转移完成 #2
- 原文：喂，随便把本小姐塞进新武器里，要是用着不顺手我可要发脾气了啊！
- 译文：

### `dialogue.high.taunt.transfer.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 灵体转移完成 #1
- 原文：这、这就是帮我准备的新身体吗？比以前更轻巧更锋利了……哼，算主、主人有心了！
- 译文：

### `dialogue.high.taunt.transfer.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 灵体转移完成 #2
- 原文：新躯壳的感觉还不赖嘛……那个，亲爱的，不管变成什么样子，我都会一直陪着你的！
- 译文：

### `dialogue.low.sunny.transfer.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 灵体转移完成 #1
- 原文：哇塞，这就是我的新身体吗？亮闪闪的真气派，伙伴你的手艺太棒啦！
- 译文：

### `dialogue.low.sunny.transfer.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 阳光 / 灵体转移完成 #2
- 原文：活动一下筋骨——嘿咻！新武器用起来超顺手的，咱们快去试试锋芒吧，伙伴！
- 译文：

### `dialogue.high.sunny.transfer.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 灵体转移完成 #1
- 原文：这就是主人为我挑选的新身体吗？好温暖、好有力量！谢谢您一直这么疼我，主人！
- 译文：

### `dialogue.high.sunny.transfer.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 灵体转移完成 #2
- 原文：不管是旧武器还是新身体，只要能被主人握在手心里，我就永远是最幸福的器灵！
- 译文：

### `dialogue.low.cold.transfer.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 灵体转移完成 #1
- 原文：这就是新的容器吗？质地与平衡感尚可，勉强能承载我的力量，持有者。
- 译文：

### `dialogue.low.cold.transfer.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 高冷 / 灵体转移完成 #2
- 原文：意识同步完成……新躯壳的契合度不错，可以继续行动了，你。
- 译文：

### `dialogue.high.cold.transfer.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 灵体转移完成 #1
- 原文：这就是吾主为我重塑的全新圣躯吗？漆黑的魔力正在新刃中沸腾……感谢您的恩赐，Master！
- 译文：

### `dialogue.high.cold.transfer.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 灵体转移完成 #2
- 原文：即便更换了无数具躯壳，我的灵魂早已与吾主绑定。这副新身体，定将为您斩尽一切障碍！
- 译文：

### `dialogue.low.yandere.transfer.1`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 灵体转移完成 #1
- 原文：哎呀呀，这就是给我准备的新身体吗？小可爱还真舍得花心思呢~
- 译文：

### `dialogue.low.yandere.transfer.2`
- 位置：`LifeDialogues.java`
- 说明：低好感(<1000杀) / 病娇 / 灵体转移完成 #2
- 原文：新武器锋利了不少呢……这样一来，就能更轻松地帮小家伙清理掉讨厌的东西了哦？
- 译文：

### `dialogue.high.yandere.transfer.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 灵体转移完成 #1
- 原文：这就是亲爱的亲手为我换上的新身体吗？上面还残留着你指尖的温度呢，好喜欢♡
- 译文：

### `dialogue.high.yandere.transfer.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 灵体转移完成 #2
- 原文：无论吾爱把我放进哪一把武器里，我的灵魂都永远只属于Darling一个人……再也逃不掉了哦♡
- 译文：

### `dialogue.high.yandere.anvil.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 铁砧修好 #1
- 原文：亲爱的亲手把我修复好了呢……好幸福，我再也不会轻易离开 Darling 了。
- 译文：

### `dialogue.high.yandere.anvil.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 铁砧修好 #2
- 原文：……谢谢吾爱愿意为我倾注这么多心血，我最爱、最爱亲爱的了♡
- 译文：

### `dialogue.high.yandere.broken.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 武器破碎 #1
- 原文：我碎掉了……Darling，千万、千万别把我丢在冰冷的地上不管……
- 译文：

### `dialogue.high.yandere.broken.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 武器破碎 #2
- 原文：好黑……好怕……快把我捡起来，亲爱的，带我回家……
- 译文：

### `dialogue.high.yandere.restored.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 残片还原 #1
- 原文：你真的把我拼回来了，吾爱……这一次，就算神明也别想把我们分开了。
- 译文：

### `dialogue.high.yandere.restored.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 残片还原 #2
- 原文：重新回到 Darling 掌心里了，真温暖……永远、永远都不要再放手了哦。
- 译文：

### `dialogue.high.yandere.first_nether.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 初次下界 #1
- 原文：亲爱的，这里到处都是滚烫的岩浆和怪物，快躲进我怀里，我来替吾爱焚尽一切。
- 译文：

### `dialogue.high.yandere.first_end.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 初次末地 #1
- 原文：Darling，别抬头看那些长腿怪物，看着我就好，它们嫉妒的眼神真让人想挖出来。
- 译文：

### `dialogue.high.yandere.first_wither.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 初次凋灵 #1
- **占位符：%s**
- 原文：连 %s 也没能伤到亲爱的半分呢。快摸摸我、夸夸我嘛，Darling~
- 译文：

### `dialogue.high.yandere.first_dragon.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 初次末影龙 #1
- **占位符：%s**
- 原文：%s 终于坠落了。吾爱，现在就连这片无尽的虚空，也只属于我们两个人了。
- 译文：

### `dialogue.high.yandere.evolve.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 进化 #1
- **占位符：%s**
- 原文：「%s」……太好了，这样我就能永远、永远地把亲爱的锁在我的羽翼下了。
- 译文：

### `dialogue.high.yandere.evolve.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 进化 #2
- 原文：为了 Darling，我又变得更强大了哦。这样的我，吾爱会更爱我吗？
- 译文：

### `dialogue.high.yandere.ultimate.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 大招 #1
- **占位符：%s**
- 原文：亲爱的，乖乖闭上眼睛……「%s」，会把一切威胁都吞噬得干干净净。
- 译文：

### `dialogue.high.yandere.ultimate.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 大招 #2
- **占位符：%s**
- 原文：谁允许你们把肮脏的目光投向我的 Darling 了？！「%s」！！
- 译文：

### `dialogue.high.yandere.humanity_restore.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 人性重铸 #1
- 原文：我完全明白了，Darling。往后永恒的岁月里，你只能和我一个人融为一体，哪儿也别想去♡
- 译文：

### `dialogue.high.yandere.humanity_restore.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 人性重铸 #2
- 原文：你把心交出来了，那我就彻底吞下咯，吾爱。从今往后，我一步也不会离开你的掌心。
- 译文：

### `dialogue.high.yandere.yandere_yield.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇让步 #1
- 原文：……唔，它确实比现在的我更能保护 Darling。你拿去用吧，我……我忍着就是了。
- 译文：

### `dialogue.high.yandere.yandere_yield.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇让步 #2
- 原文：别安慰我了，亲爱的……你快去握着它吧，我待在包里默默祈祷吾爱平安就好……
- 译文：

### `dialogue.high.yandere.yandere_yield.3`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 病娇让步 #3
- 原文：……行，用它吧。等我变得比它更强的时候，Darling 的眼里可不许再有它半分影子。
- 译文：

### `dialogue.high.yandere.evolve_hint.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 进化提示 #1
- **占位符：%s**
- 原文：亲爱的，我又为了你变得更完美了哦%s……快来看看，挑一个最能守护吾爱的力量吧♡
- 译文：

### `dialogue.high.yandere.evolve_hint.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 进化提示 #2
- **占位符：%s**
- 原文：还有 %s 次重掷机会呢，Darling。不管选哪一个，我都只属于你一个人♡
- 译文：

### `dialogue.high.yandere.ultimate_cast.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 大招释放 #1
- 原文：我好爱你，Darling……爱到想要把靠近你的一切都彻底撕碎！！啊，别怕，我怎么舍得伤到吾爱呢~
- 译文：

### `dialogue.high.yandere.ultimate_cast.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 大招释放 #2
- **占位符：%s**
- 原文：「%s」♡ 谁给你们的胆子，敢觊觎我最珍爱的亲爱的？！
- 译文：

### `dialogue.high.yandere.return_drop.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 被丢弃后飞回 #1
- 原文：Darling，你是想故意丢掉我吗？……没关系的，无论多少次我都会飞回来的♡
- 译文：

### `dialogue.high.yandere.return_drop.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 被丢弃后飞回 #2
- 原文：扔吧，不管扔到天涯海角我都会爬回亲爱的手心里的，生生世世♡
- 译文：

### `dialogue.high.yandere.return_lost.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 遗失后找回 #1
- 原文：刚才飞出去的时候还以为再也见不到吾爱了……好可怕，快握紧我，Darling♡
- 译文：

### `dialogue.high.yandere.return_lost.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 遗失后找回 #2
- 原文：摔在冷冰冰的地上时，我满脑子想的都是亲爱的掌心的温度♡
- 译文：

### `dialogue.high.yandere.return_stolen.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 被抢后夺回 #1
- 原文：刚刚那个卑贱的家伙居然敢碰我……真想洗干净。只有 Darling 能握着我，亲爱的♡
- 译文：

### `dialogue.high.yandere.return_stolen.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 被抢后夺回 #2
- 原文：我拼命从那家伙手里挣脱出来了，吾爱。下次可千万别让我离开你的视线了♡
- 译文：

### `dialogue.high.taunt.player_death.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 玩家死亡（重生后说） #1
- 原文：喂……别开玩笑了，快醒醒！我、我才没有哭，只是风沙迷了眼！主、主人，你快点回来拿我啊……
- 译文：

### `dialogue.high.taunt.player_death.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 傲娇 / 玩家死亡（重生后说） #2
- 原文：真是个让人操心的笨蛋……这次是我没护住你。快点重生吧，亲爱的，我就在原地等你，哪也不去。
- 译文：

### `dialogue.high.sunny.player_death.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 玩家死亡（重生后说） #1
- 原文：主人！！对不起，都怪我不够强，没能替您挡下这一击……您快点回来，下次我绝对不会再让您受伤了！
- 译文：

### `dialogue.high.sunny.player_death.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 阳光 / 玩家死亡（重生后说） #2
- 原文：请不要自责，主人！只要灵魂还在就能重新站起来，我会一直在这里守着您的装备，等您回家！
- 译文：

### `dialogue.high.cold.player_death.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 玩家死亡（重生后说） #1
- 原文：吾主……！此身未能护您周全，实乃器灵之耻。请尽快重塑肉身归来，属下定当为您讨还这笔血债！
- 译文：

### `dialogue.high.cold.player_death.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 高冷 / 玩家死亡（重生后说） #2
- 原文：胜败不过轮回一瞬间，Master。这片大地还等着您去征服，快点醒来，握紧我再次向前吧。
- 译文：

### `dialogue.high.yandere.player_death.1`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 玩家死亡（重生后说） #1
- 原文：亲爱的……不要睡过去，求你了……！是谁？是谁敢把你变成这样的？！快点回来，吾爱，我要把它们全都剁碎为你陪葬！！
- 译文：

### `dialogue.high.yandere.player_death.2`
- 位置：`LifeDialogues.java`
- 说明：高好感(≥1000杀) / 病娇 / 玩家死亡（重生后说） #2
- 原文：没关系的，Darling，死亡也无法把我们分开。快点重生回到我身边吧，我会把刚才碰过你的怪物……一个个全都撕成碎片♡
- 译文：


---

## 教程书（75 条）

### `book.auto.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/combat/auto.json`
- 说明：条目标题
- 原文：千杀：自动战斗
- 译文：

### `book.auto.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/combat/auto.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：杀敌满 $(6)1 000$() 后，器灵可以替你「自动出手」。$(br2)开关只有一个：按 $(6)G$() 切换$(l)自动连击$()（近战与弓箭共用，战斗中可以随时切）。$(br2)$(li)$(6)近战$()：按住左键，攻速冷却一满就自动挥砍身前目标$(li)$(6)弓箭$()：按住右键，按正常满蓄力的节奏自动放箭$(br2)$(l)关掉之后$()：弓不再按连发节奏自动放箭；但$(l)疾弦$()是独立词条，仍会提前替你放箭。
- 译文：

### `book.auto.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/combat/auto.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：细节：$(br2)$(li)频率跟随$(l)攻击速度$()，所以「疾风」「狂热」会让你打得更快$(li)$(l)疾弦$()会缩短拉弓时间（上限 $(6)150%$()），与连发开关无关；$(l)每次拉弓只自动放一箭$()，松手才会再来$(li)连发时是「保持拉弓 + 冷却间隔出箭」，不会中断你的拉弓动作$(li)自动出手会避开你自己正在打的目标，不会叠成双倍伤害$(li)弓箭连发每发都会正常消耗箭矢与耐久
- 译文：

### `book.frenzy.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/combat/frenzy.json`
- 说明：条目标题
- 原文：狂热模式
- 译文：

### `book.frenzy.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/combat/frenzy.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：在 $(6)10 秒内击杀 30 只$()，器灵会进入$(l)狂热$()：$(br2)$(li)攻击力 +50%、攻击速度 +50%$(li)吸血（按性格与等级给档位）$(li)治疗溢出会转成$(l)额外生命$()$(br2)$(6)5 秒$()没有击杀就会退出，冷却 $(6)5 分钟$()。
- 译文：

### `book.frenzy.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/combat/frenzy.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：词条可以强化狂热：$(br)$(li)$(6)狂血回潮$()：缩短冷却$(li)$(6)狂怒增幅$()：提高狂热强度$(li)$(6)嗜血本能$()：降低触发所需击杀数$(br2)狂热期间连续击杀会继续升档，是清怪场面最强的一段。
- 译文：

### `book.panel.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/panel.json`
- 说明：条目标题
- 原文：词条面板
- 译文：

### `book.panel.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/panel.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：主手拿着已觉醒的器灵武器，按 $(6)H$() 打开面板：$(br2)$(li)击杀数 / 阶段 / 成长点数$(li)每条词条的$(l)累计数值$()与层数$(li)逐条$(l)开关$()$(li)直接选进化、重掷$(li)开关「武器聊天」「屏幕特效」
- 译文：

### `book.panel.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/panel.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：为什么要开关？$(br2)有些模组的怪不吃非原版伤害（例如「破界」的魔法伤害），把那条关掉就能正常输出。$(br2)面板右侧有$(l)缩放滑条$()，显示不全时拉小即可。$(br2)$(l)发言频率$()：滑条$(l)拖完自动保存$()（松手后约 0.2 秒生效）；拉到 $(6)0$() 是$(4)硬静音$()——连觉醒、回手、挡刀、破碎这些「必定发言」也一起闭嘴；功能提示（冷却剩余、独占警告）不受影响。
- 译文：

### `book.perk_list.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/perk_list.json`
- 说明：条目标题
- 原文：词条总览
- 译文：

### `book.perk_list.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/perk_list.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)近战专属$()（$(4)三叉戟没有横扫机制，不会刷到「横扫」$()）：$(br)$(li)$(6)破界$()：命中造成额外魔法伤害$(li)$(6)处决$()：对低血量目标增伤$(li)$(6)暴击精通$()：暴击几率$(li)$(6)疾风$()：攻击速度$(li)$(6)横扫精通$()：横扫伤害与范围$(li)$(6)剑气$()：挥砍时打出一道继承攻击力的范围剑气；$(l)挥空也会打出一根小剑气$()（颜色随性格、不破坏地形，叠层同时提升范围与比例）$(li)$(6)嗜血$()：击杀回血$(li)$(6)巨大化$()：攻击距离（$(l)近战专属$()，弓用不到）$(br2)$(l)狂热系$()：狂血回潮（缩短冷却）/ 狂怒增幅（提高强度）/ 嗜血本能（降低触发门槛）
- 译文：

### `book.perk_list.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/perk_list.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)弓箭专属$()：$(br)$(li)$(6)虚空箭$()：箭矢附加魔法伤害$(li)$(6)贯穿$()：额外穿透$(li)$(6)疾射$()：箭矢初速$(li)$(6)神射$()：远距离增伤$(li)$(6)致命箭$()：几率双倍$(li)$(6)疾弦$()：拉弓速度$(li)$(6)重力无视 / 阻力无视$()：箭矢更直更远$(li)$(6)神速$()：初速更快、下坠更小$(li)$(6)爆炸箭（命中方块或生物都会炸）$()：箭矢落点爆炸，范围与继承比例可叠层（无友军伤害）$(li)$(6)肘击$()：$(l)拿弓近战$()时的额外击退（乘积叠加）
- 译文：

### `book.perk_list.p3.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/perk_list.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)通用$()：$(br)$(li)$(6)命运偏爱$()：下次多一个选项且数值更好，$(l)选完即消耗$()$(li)$(6)破防节奏$()：命中削减敌人无敌帧$(li)$(6)护主$()：手持时受到伤害降低$(li)$(6)格挡$()：受击固定减伤，0.2 秒冷却，完全挡下会响铁砧声$(li)$(6)坚韧$()：耐久耗尽时几率不碎$(li)$(6)巨人杀手$()：附加目标最大生命比例伤害$(li)$(6)饕宴$()：击杀回复饱食度与饱和度$(li)$(6)节能 / 回响$()：降低大招耐久消耗 / 缩短冷却（$(l)万杀解锁大招后才刷出$()）$(br2)$(l)乘积叠加$()：护主、无限制、破界、巨大化这类「按百分比算」的词条，重复选择按 $(6)1-(1-a)(1-b)…$() 计算 —— 50% 选两次是 75%，三次 87.5%，永远逼近 100% 但到不了，天然自带上限。
- 译文：

### `book.perk_list.p4.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/perk_list.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)传说（史诗保底低概率）$()：$(br)$(li)$(6)摄魂夺魄$()：命中短暂清空敌人 AI（0.7–2 秒）$(li)$(6)无限制$()：被限伤时把部分伤害转为强制扣血$(li)$(6)杀戮光环$()：手持时自动攻击附近生物 / 自动发射锁头箭$(li)$(6)朗基努斯之枪$()：削减目标生命上限，归零即死$(br2)$(l)染血的朗基努斯之枪$()：达成「弑神者」后进化，连创造模式与免疫伤害的目标也能强行扣血$(br2)所有已获得词条都能在 $(6)H$() 面板里逐条开关。
- 译文：

### `book.perks.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/perks.json`
- 说明：条目标题
- 原文：词条怎么来
- 译文：

### `book.perks.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/perks.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：两条并行，都会弹一次$(6)三选一$()：$(br2)$(li)每满 $(6)1 000$() 杀 +1 次普通机会$(li)每跨过一个大阶段 +1 次$(6)史诗保底$()（三个选项至少史诗）$(br2)攒着的机会不会丢，下次一起弹。
- 译文：

### `book.perks.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/perks.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)重掷$()：每次开新选择送 3 次，最多攒 9 次。$(br2)$(l)稀有度$()由掷出的数值决定：同一条词条，数值越高越稀有（普通 / 稀有 / 史诗 / 传说）。$(br2)$(l)传说$()只在史诗保底里按极低概率出现。
- 译文：

### `book.stages.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/stages.json`
- 说明：条目标题
- 原文：阶段阶梯
- 译文：

### `book.stages.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/stages.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：杀敌数会推进$(l)阶段$()，阶段决定大招范围、替死演出与部分数值。$(br2)默认阶梯（config 可改）：$(br)$(li)$(6)0$() 杀：初遇$(li)$(6)100$() 杀$(li)$(6)1 000$() 杀$(li)$(6)10 000$() 杀$(li)$(6)2 万$() 杀$(li)$(6)3 万$() 杀$(li)$(6)4 万$() 杀$(li)$(6)5 万$() 杀（到顶）$(br2)附魔 $(6)2 级$() 的武器额外 +1 阶（最高阶不需要门槛）。
- 译文：

### `book.stages.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/growth/stages.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：阶段名随性格变化：$(br2)$(li)阳光：初识 → 熟悉 → 恋慕 …… 痴迷 → $(6)依存$() → 永恒$(li)傲娇：眼熟 → 还凑合 → 有点在意 …… 口是心非 → $(6)勉强承认你！$() → $(6)姑且算是唯一吧！$()$(li)高冷：观察 → 合格 → 可用 …… 羁绊 → $(6)真爱$() → 唯一$(li)病娇：喜爱 → 爱不释手 → $(6)至死不渝$() → 不容拒绝 …… $(6)我爱你我爱你我爱你...$() → $(6)（翻找数据栈中）这种东西也配定义我的爱？！$() → $(6)已超出int类型上限？？$()$(br2)鼠标放在武器上即可看到当前阶段。
- 译文：

### `book.fragment.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/fragment.json`
- 说明：条目标题
- 原文：残片与灵魂精粹
- 译文：

### `book.fragment.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/fragment.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：武器耐久耗尽不会消失，而是变成一块$(6)破碎的残片$()（保留全部进度）。$(br2)重铸：$(l)铁砧$() 上放「残片 + 灵魂精粹」。
- 译文：

### `book.fragment.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/fragment.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)精粹数量决定修好的耐久$()：$(br)$(li)1 个：只剩 1 点耐久$(li)2 个：1 + 50% 上限$(li)3 个：1 + 100%（满）$(br2)单次最多吃 3 个，$(l)消耗数量与你放的数量一致$()，且不累计修补惩罚。
- 译文：

### `book.fragment.p3.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/fragment.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)灵魂精粹也能吃$()。$(br2)吃下后立刻回满饱食度与饱和度，并获得 $(6)300 秒$() 的「灵魂饱满」：$(br2)$(li)每 $(6)1 秒$() 自动清除一个身上的负面效果$(li)吃得越多越像在拿灵魂当零食——这大概会被记上一笔
- 译文：

### `book.humanity.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/humanity.json`
- 说明：条目标题
- 原文：人性：一次的决心
- 译文：

### `book.humanity.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/humanity.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：只有走完隐藏线的人才会拿到它：$(br)$(6)大卫与歌利亚 → 弑神者 → 耶稣与犹大 → 查拉图斯特拉$()。$(br2)$(l)一、吃$()$(br)回满饱食度与饱和度 + 300 秒「灵魂饱满」，$(l)不消耗$()。$(br2)$(l)二、铁砧修残片$()$(br)「破碎的残片」放$(6)左侧$()、人性放$(6)右侧材料格$()，$(l)直接把武器修满$()且不消耗。
- 译文：

### `book.humanity.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/humanity.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)三、右键任意生物（不能对玩家）$()$(br)第一次右键只会问你一句：$(br)$(6)「你确定要将这份决心与意志赋予眼前的存在吗？」$()$(br2)在 $(6)5 秒内$() 对 $(l)同一个生物$() 再右键一次才会真正生效，并$(4)消耗 1 个「人性」$()。$(br2)生效数值比灵魂精粹更强：生命上限 $(6)+1000$()、攻击 $(6)+100$()、护甲 $(6)+100$()（护甲按原版上限 30）。
- 译文：

### `book.humanity.p3.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/humanity.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)四、灵体转移台的媒介$()$(br)在转移台的$(6)中间槽$()放 1 个人性，同样能完成一次灵体转移——作用与灵魂精粹完全一致，区别是$(l)人性不会被消耗$()。$(br2)也就是说：同样是把器灵搬进新躯壳，灵魂精粹会少 1 颗，人性原样留在槽里。所以人性是更划算的媒介，留着专门用来搬家也值得。
- 译文：

### `book.loyalty.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/loyalty.json`
- 说明：条目标题
- 原文：忠诚：自己回家
- 译文：

### `book.loyalty.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/loyalty.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「忠诚」$(l)就是原版附魔$()（$(6)minecraft:loyalty$()），我们没有另做一个同名附魔。$(br2)原版只让三叉戟吃它；本模组在铁砧上额外允许「$(6)原版忠诚附魔书 + 剑 / 弓 / 弩 / 三叉戟$()」合成，$(l)不需要先有「生命」$()，重复敲书还能把等级叠到 III。
- 译文：

### `book.loyalty.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/loyalty.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)回手条件（四种武器一致）$()：$(6)器灵附魔 + 原版忠诚 + 已经觉醒（器灵 II + 百杀）$()。$(br2)$(li)被别人拿走 → 每 2 秒检查，主人在 16 格内就飞回$(li)掉在地上 → 落地满 2 秒后朝主人飞$(br2)台词会区分「你丢的」「意外掉的」「被别人拿走的」。$(br2)$(l)例外$()：三叉戟作为$(l)投掷物$()飞出去时，是原版自己送回来的（我们没改原版），所以未觉醒的三叉戟投出去仍会被原版送回。$(br2)老存档里旧的自定义忠诚会自动转成原版忠诚。
- 译文：

### `book.shield_pierce.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/shield_pierce.json`
- 说明：条目标题
- 原文：千杀弓箭：打穿护盾
- 译文：

### `book.shield_pierce.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/shield_pierce.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：弓杀敌达到 $(6)1 000$() 后：箭矢可以$(l)穿透「免疫弹射物」的护盾$()，例如$(4)凋零半血后的护盾$()。$(br2)原理：命中后若目标一点血都没掉，就换一种伤害类型再打一次。$(br2)阈值可在 config 改。
- 译文：

### `book.soul_essence.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/soul_essence.json`
- 说明：条目标题
- 原文：灵魂精粹：三重用法
- 译文：

### `book.soul_essence.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/soul_essence.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)一、吃$()$(br)回满饱食度与饱和度，并获得 $(6)300 秒「灵魂饱满」$()（每秒清掉一个负面效果）。$(br2)$(l)二、铁砧修残片$()$(br)把「破碎的残片」放$(6)左侧$()、灵魂精粹放$(6)右侧材料格$()（放反了不会产出，什么都不会被消耗）：$(li)1 个 → 只剩 1 点耐久$(li)2 个 → 1 点 +50% 上限$(li)3 个 → 修满$(br)单次最多吃 3 个，消耗数量与实际使用一致。
- 译文：

### `book.soul_essence.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/soul_essence.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)三、右键任意生物（不能对玩家）$()$(br)把它$(6)强化成巨兽$()：$(li)生命上限 $(6)+100$()$(li)攻击 $(6)+10$()$(li)护甲 $(6)+10$()（原版护甲上限 30）$(br2)会消耗 $(4)1 个$()精粹；重复使用可以继续叠加，用来凑出「最大生命 ≥ 666」的目标完成隐藏成就。$(br2)属性是永久修饰符，跨存档保留，并且会阻止它被自然刷掉。
- 译文：

### `book.soul_essence.p3.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/soul_essence.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)四、灵体转移台的媒介$()$(br)在转移台的$(6)中间槽$()放 1 颗灵魂精粹，就能把$(6)左槽$()器灵武器的全部附魔与器灵数据搬进$(6)右槽$()的新武器；转移成功后$(4)消耗 1 颗$()。$(br2)$(6)人性$()同样能当媒介，而且$(l)不会被消耗$()——手上有人的话优先用它。完整流程见「灵体转移台」条目。
- 译文：

### `book.transfer_table.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/transfer_table.json`
- 说明：条目标题
- 原文：灵体转移台
- 译文：

### `book.transfer_table.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/transfer_table.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：把器灵从一把武器搬进另一把。$(br2)合成：$(6)附魔台 ×1 + 黑曜石 ×4 + 紫水晶碎片 ×4$()（无序）。
- 译文：

### `book.transfer_table.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/transfer_table.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)怎么用$()：右键打开界面。$(br)$(li)左槽：要搬走的$(6)器灵武器$()$(li)右槽：要接收的$(6)新武器$()（剑 / 弓 / 弩 / 三叉戟，且不能已经有器灵）$(li)中槽：$(6)1 颗灵魂精粹$() 或 $(6)人性$()$(br2)点「转移」：左武器的$(l)全部附魔$()与$(l)全部器灵数据$()（杀敌、性格、词条、进化次数、回手身份）都会搬到右武器上。
- 译文：

### `book.transfer_table.p3.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/transfer_table.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)代价与结果$()：$(br)$(li)放灵魂精粹：$(6)消耗 1 颗$()$(li)放人性：$(6)不消耗$()$(li)左边的旧武器会被清空成一把$(6)普通武器$()（不会销毁）$(br2)所以这是一次$(l)搬家$()，不是复制：旧躯壳再也认不出你了。
- 译文：

### `book.transfer_table.p4.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/transfer_table.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)细节$()：$(br)$(li)附魔按$(6)并集取高等级$()合并，新武器原本的附魔不会丢$(li)耐久与自定义名沿用$(6)新武器$()自己的$(li)转移瞬间台面符文会亮起，$(6)2 秒$()后渐灭；两侧武器会悬浮在台面上，并有符文不断飞入新的躯壳$(br2)第一次完成转移会获得进度 $(6)忒修斯之船$()。
- 译文：

### `book.cold.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/cold.json`
- 说明：条目标题
- 原文：高冷
- 译文：

### `book.cold.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/cold.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「……醒了。不必多礼。」$(br2)「我不擅长治疗，也不刻意追求爆发。我更习惯让敌人寸步难行——减速、挖掘疲劳、冻结，持续时间比另外几位足足长出一半。」
- 译文：

### `book.cold.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/cold.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「『霜狱囚笼』、『冰封万里』。领域之内，站着的都会慢下来。」$(br2)「你若濒死，我会先把你带到安全处，再震退周围的敌人。不必道谢。」
- 译文：

### `book.sunny.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/sunny.json`
- 说明：条目标题
- 原文：阳光
- 译文：

### `book.sunny.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/sunny.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「啊，主人来啦！我是阳光型的器灵～」$(br2)「我最喜欢做的事，就是在你受伤的时候及时治好你。当我真正放开力量的时候，脚下会亮起一圈暖金色的光，每一秒都在回血——溢出来的还会变成护盾哦！」
- 译文：

### `book.sunny.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/sunny.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「近战时那道光是『黎明怒号』，拉弓时是『日轮箭雨』。我不伤人，只让敌人变弱、让你变强。」$(br2)「替你挡下致命一击之后，我会立刻治好你，还额外送你一段最大生命值。只要主人平平安安的，我就最开心啦！」
- 译文：

### `book.taunt.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/taunt.json`
- 说明：条目标题
- 原文：傲娇
- 译文：

### `book.taunt.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/taunt.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「哼，别误会，我才不是特意过来帮你的。」$(br2)「……不过，既然你诚心诚意地问了：本小姐下手可是最重的。真动起怒来，周围的东西都会被我的力道割得生疼，比另外三个都狠！」
- 译文：

### `book.taunt.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/taunt.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「近战那一下叫『血怒狂斩』，拉弓时是『穿心之矢』——一道光扫过去，一秒连打五下。」$(br2)「替你挡下之后……我会把手上的力道分你一半。就、就这一次啊，不许得意忘形！」
- 译文：

### `book.yandere.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/yandere.json`
- 说明：条目标题
- 原文：病娇
- 译文：

### `book.yandere.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/yandere.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「我成长得比谁都快，下手也比谁都狠。只要我放开手脚，敢靠近你的东西都会被我拽进一片虚无的黑暗里——近战那道『挚爱之刃』，可是会连山体一起劈开的哦。」$(br2)箭矢命中点会开出一个$(4)黑洞$()：它周围的画面是$(l)真的被引力弯折$()的（光线绕过去、背景被拉成弧），不是贴图。$(br2)黑洞会吸住生物、掉落物与经验球（$(l)只吸不吞$()），并慢慢啃掉周围地形。
- 译文：

### `book.yandere.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/personas/yandere.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：「有一件事你可要记牢了：$(4)我不允许你用别的器灵武器$()。$(br2)被我发现的话，前三次只是温柔警告，第四次我就会亲手把它$(4)捏碎$()——只留一块残片。」$(br2)「……除非，那把武器杀得比我还多。那样的话，我只好暂且松手了呢。哼。」
- 译文：

### `book.awakening.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/start/awakening.json`
- 说明：条目标题
- 原文：觉醒与认主
- 译文：

### `book.awakening.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/start/awakening.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：器灵$(6)不会一上手就醒$()。$(br2)觉醒要同时满足两个条件：$(br)$(li)这把武器$(6)杀敌满 100$()（鲜血）$(li)附魔等级为 $(6)2 级$()（魔力）$(br2)在那之前它只是安静地变强：击杀数、成长、阶段都在涨，但$(l)不会显示、也不会说话$()。
- 译文：

### `book.awakening.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/start/awakening.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(6)一级器灵武器永远醒不过来$()——它缺的是魔力。$(br2)tooltip 会如实告诉你差什么：$(br)$(li)杀敌不足 100：「这把武器需要更多鲜血与魔力才能诞生灵智」$(li)杀敌已过 100： 「这把武器需要更多魔力才能诞生灵智」$(br2)觉醒瞬间：随机获得一种性格（阳光 / 傲娇 / 高冷 / 病娇）、认你为$(l)唯一主人$()、开始在耳边唠叨不停。
- 译文：

### `book.awakening.p3.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/start/awakening.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(l)认主规则$()：$(br2)$(li)只认第一任主人，别人拿着会被拒绝$(li)你死后掉落，它会等你；配合「忠诚」还能自己飞回来$(li)病娇不允许你同时使用别的器灵武器（见「性格 · 病娇」）
- 译文：

### `book.what_is_life.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/start/what_is_life.json`
- 说明：条目标题
- 原文：什么是器灵
- 译文：

### `book.what_is_life.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/start/what_is_life.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：尊敬的器灵之主，欢迎。$(br2)$(l)器灵$()是附在武器里的灵：它只有 $(6)1 级$() 与 $(6)2 级$()，只认$(l)剑$()、$(l)弓$()与$(l)三叉戟$()。$(br2)附魔台刷不出它——只能在图书管理员（5 级）的交易里、末地城与猪灵堡垒的箱子里找到它的书。
- 译文：

### `book.what_is_life.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/start/what_is_life.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：拿到书之后，用$(l)铁砧$()把它打在剑、弓或三叉戟上。$(br2)注意：$(br)$(li)2 级整体效果翻倍$(li)同一把武器只能有一个器灵$(li)武器碎裂后仍可用残片重铸（见「材料」）
- 译文：

### `book.bursts.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/bursts.json`
- 说明：条目标题
- 原文：爆发：傲娇 / 病娇
- 译文：

### `book.bursts.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/bursts.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(6)傲娇「血怒狂斩」$()（近战）：$(br)$(li)一圈重劈 + 击退$(li)刀锋两侧撕开$(6)紫色裂缝$()$(li)地面留下两道裂缝$(br2)$(6)傲娇「穿心之矢」$()（弓箭）：$(br)$(li)一道$(6)长距离贯穿光束$()（最远约 80 + 4×阶段 格，阶段 7 约 108 格）$(li)1 秒内分 5 段结算$(li)首段顺带劈开地形
- 译文：

### `book.bursts.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/bursts.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(6)病娇「挚爱之刃」$()（近战）：$(br)$(li)一刀$(l)切开空间$()，裂口里是黑色宇宙与星点$(li)刀锋快速推进后立刻消失$(li)沿途$(4)劈开地形$()（宽 3 格、深 5 格的一条沟）$(br2)$(6)病娇「锁心蚀魂」$()（弓箭）：$(br)$(li)施法瞬间在$(l)视线 20 格$()处召唤$(4)黑洞$()$(li)吸附生物与$(6)掉落物$()（牵引半径 $(6)14 格$()）$(li)持续啃食周围地形（可配置关闭）
- 译文：

### `book.bursts.p3.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/bursts.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：爆发伤害 = 「每秒伤害」× $(6)12$()（一次打完，不按持续时间放大）。$(br2)四个性格共用同一条数值基准：$(br)$(6)每秒伤害 = 攻击力 × (2% + 0.5%×阶段) × 性格系数$()$(br)阳光 0（纯辅助）/ 傲娇 1.2 / 高冷 1.0 / 病娇 1.6。$(br2)$(l)破坏地形归属$()：傲娇与病娇会破坏地形，$(l)阳光与高冷不会$()。地形破坏可在 config 关闭；关闭后技能$(l)穿墙$()。
- 译文：

### `book.domains.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/domains.json`
- 说明：条目标题
- 原文：持续型：阳光光柱 / 高冷霜狱领域
- 译文：

### `book.domains.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/domains.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(6)阳光「黎明怒号」$()（$(l)近战$()）：$(br)$(li)脚下一根$(6)巨型光柱 + 魔法阵$()，$(l)跟着你移动$()$(li)半径 = 阶段半径 ×1.45（阶段 7 约 10 格）$(li)$(l)比远程形态更透明$()，避免糊住视野$(li)柱内敌人被$(l)压制$()：虚弱 + 缓慢$(li)柱内友军每秒回血 + 力量$(li)$(6)完全不造成伤害$()$(br2)$(6)阳光「日轮箭雨」$()（$(l)弓箭$()）：$(br)$(li)光柱$(l)依次落到附近生物脚下$()（最多 28 格内，按距离排序）$(li)数量随阶段增长：$(6)4 → 8 道$()（每 2 阶 +1）$(li)每道光柱$(l)各有一个魔法阵$()，落下前出现并$(l)由大缩到小$()$(li)落点施法瞬间定死，$(l)不会跟着你移动$()$(li)附近生物不够时用准星落点周围补位
- 译文：

### `book.domains.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/domains.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(6)高冷「霜狱囚笼」$()（$(l)近战$()）：$(br)$(li)$(l)没有浮游炮$()，是一个$(l)跟着你走的霜狱领域$()$(li)半径 = 近战射程 ×1.6（阶段 7 约 33 格）$(li)范围内的$(l)非玩家、非宠物$()生物：$(6)AI 被持续抹除$()（离开领域约 2 秒后恢复）$(li)范围内的$(l)玩家$()：高级缓慢 + 失明 + 黑暗$(li)$(6)领域本身不造成伤害$()，是纯控场$(br2)$(6)高冷「冰封万里」$()（$(l)弓箭$()）：$(br)$(li)幻化武器的半透明副本绕身漂浮$(li)数量 $(6)2 → 6$() 门，随阶段增长$(li)每秒$(l)自主齐射$()，射程 24 格$(li)持续 $(6)12 + 3×阶段$() 秒$(li)命中附带霜冻减速 + 冻结
- 译文：

### `book.hidden_hints.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/hidden_hints.json`
- 说明：条目标题
- 原文：血与名的低语
- 译文：

### `book.hidden_hints.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/hidden_hints.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(8)以下不是说明书，是几个见过太多血的人留下的句子。$(br2)$(o)「当巨人的影子高过城墙，石头才配从投石索里飞出去。」$()$(br2)$(o)「名字是一种诅咒。凡人若取了神的名字，神的那杆枪终会找到他。」$()
- 译文：

### `book.hidden_hints.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/hidden_hints.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(8)$(o)「先让寒霜认输，再让一个借来的名字替你作证——那时枪尖才会记住你。」$()$(br2)$(o)「它认得血的味道。第一滴之后，它就不再是同一把枪了。」$()
- 译文：

### `book.hidden_hints.p3.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/hidden_hints.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：$(8)$(o)「世界尽头那条黑龙不会问你吃过什么。它只问：你的灵魂，满不快？」$()$(br2)$(o)「把心交出来的人，才会被交还一样东西。那样东西不叫武器，也不叫灵魂。」$()$(br2)$(7)——剩下的，自己走一遍。
- 译文：

### `book.unlock.name`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/unlock.json`
- 说明：条目标题
- 原文：万杀解锁
- 译文：

### `book.unlock.p1.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/unlock.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：杀敌达到 $(6)10 000$() 后解锁大招。$(br2)$(li)按 $(6)R$()（可在控制里改）$(li)有 $(6)0.4 秒$() 蓄力（config 可关）$(li)消耗 $(4)50%$() 上限耐久，冷却 45–70 秒$(li)耐久不足时可能把武器耗碎（配置 $(6)enableDurabilityBreak$() 控制）$(br2)$(li)$(6)节能$() 降低耐久消耗$(li)$(6)回响$() 缩短冷却
- 译文：

### `book.unlock.p2.text`
- 位置：`src/main/resources/assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/ultimate/unlock.json`
- 说明：正文（含 $(l) 等 Patchouli 标记，必须原样保留）
- 原文：大招分两种形态：$(br2)$(6)持续型$()（阳光 / 高冷）：放下光柱或浮游炮，在世界里持续生效，跟着你走。$(br2)$(6)爆发型$()（傲娇 / 病娇）：一刀劈出去的一次性演出，$(l)钉在施法瞬间的位置与朝向$()，打完就消失 —— 你转身它不会跟着飘。
- 译文：


---

## 界面/指令/提示（938 条）

### `ui.LifeClientOverlay.69.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifeClientOverlay.java:69`
- 说明：源码行：String text = "「碎了」";
- 原文：「碎了」
- 译文：

### `ui.LifePanelScreen.86.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:86`
- 说明：源码行：super(Component.literal("器灵 · 词条面板"));
- 原文：器灵 · 词条面板
- 译文：

### `ui.LifePanelScreen.137.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:137`
- 说明：源码行：Component.literal(row.enabled() ? "开" : "关"),
- 原文：开
- 译文：

### `ui.LifePanelScreen.137.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:137`
- 说明：源码行：Component.literal(row.enabled() ? "开" : "关"),
- 原文：关
- 译文：

### `ui.LifePanelScreen.157.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:157`
- 说明：源码行：addRenderableWidget(Button.builder(Component.literal("屏幕特效：" + (screenFxOn ? "开"
- 原文：屏幕特效：
- 译文：

### `ui.LifePanelScreen.159.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:159`
- 说明：源码行：addRenderableWidget(Button.builder(Component.literal("血枪粒子：" + (bloodFxOn ? "开" 
- 原文：血枪粒子：
- 译文：

### `ui.LifePanelScreen.162.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:162`
- 说明：源码行：Component.literal("地形破坏：" + (terrainOn ? "开" : "关")),
- 原文：地形破坏：
- 译文：

### `ui.LifePanelScreen.165.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:165`
- 说明：源码行：addRenderableWidget(Button.builder(Component.literal("重掷"),
- 原文：重掷
- 译文：

### `ui.LifePanelScreen.167.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:167`
- 说明：源码行：addRenderableWidget(Button.builder(Component.literal("关闭"), b -> this.onClose())
- 原文：关闭
- 译文：

### `ui.LifePanelScreen.207.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:207`
- 说明：源码行：String.format(java.util.Locale.ROOT, "发言频率 ×%.1f", multiplier())));
- **占位符：%.1f**
- 原文：发言频率 ×%.1f
- 译文：

### `ui.LifePanelScreen.327.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:327`
- 说明：源码行："击杀 " + kills + " · 阶段 " + stage + "「" + stageName + "」 · 等级 " + level,
- 原文：击杀 
- 译文：

### `ui.LifePanelScreen.327.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:327`
- 说明：源码行："击杀 " + kills + " · 阶段 " + stage + "「" + stageName + "」 · 等级 " + level,
- 原文： · 阶段 
- 译文：

### `ui.LifePanelScreen.327.3`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:327`
- 说明：源码行："击杀 " + kills + " · 阶段 " + stage + "「" + stageName + "」 · 等级 " + level,
- 原文：」 · 等级 
- 译文：

### `ui.LifePanelScreen.330.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:330`
- 说明：源码行："成长点数 %.0f · 待选机会 %d · 缩放 %.2f×", points, tokens, scale), left, top + 24, 0xFFBB
- **占位符：%.0f %d %.2f**
- 原文：成长点数 %.0f · 待选机会 %d · 缩放 %.2f×
- 译文：

### `ui.LifePanelScreen.335.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:335`
- 说明：源码行：graphics.drawString(this.font, "还没有词条（1000 杀起，每 1000 杀和每个阶段给一次选择）",
- 原文：还没有词条（1000 杀起，每 1000 杀和每个阶段给一次选择）
- 译文：

### `ui.LifePanelScreen.370.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:370`
- 说明：源码行：graphics.drawString(this.font, "缩放", sx - 6, sliderTop() - 12, text);
- 原文：缩放
- 译文：

### `ui.LifePanelScreen.373.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:373`
- 说明：源码行：graphics.drawString(this.font, "没有待选的进化机会", left, flagTop() - 10, 0xFF888888);
- 原文：没有待选的进化机会
- 译文：

### `ui.LifePanelScreen.375.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/client/LifePanelScreen.java:375`
- 说明：源码行：graphics.drawString(this.font, "进化选择", left, flagTop() - 10, accent);
- 原文：进化选择
- 译文：

### `ui.LifeCommands.84.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:84`
- 说明：源码行：.then(Commands.literal("essence").executes(ctx -> giveItem(ctx.getSource(), ModI
- 原文：灵魂精粹
- 译文：

### `ui.LifeCommands.141.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:141`
- 说明：源码行：source.sendFailure(Component.literal("主手不是器灵武器"));
- 原文：主手不是器灵武器
- 译文：

### `ui.LifeCommands.149.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:149`
- 说明：源码行：source.sendFailure(Component.literal("现在没有可用的进化机会（每 1000 杀 / 首杀凋零 / 首杀末影龙各给一次）")
- 原文：现在没有可用的进化机会（每 1000 杀 / 首杀凋零 / 首杀末影龙各给一次）
- 译文：

### `ui.LifeCommands.176.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:176`
- 说明：源码行：String summary = perks.isEmpty() ? "还没有词条"
- 原文：还没有词条
- 译文：

### `ui.LifeCommands.180.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:180`
- 说明：源码行：String text = String.format(Locale.ROOT, "词条：%s ｜ 待选机会=%d ｜ 重掷=%d",
- **占位符：%s %d %d**
- 原文：词条：%s ｜ 待选机会=%d ｜ 重掷=%d
- 译文：

### `ui.LifeCommands.192.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:192`
- 说明：源码行："info item=%s 杀敌=%d 等级=%d 已觉醒=%s 可觉醒=%s 附魔=[%s]",
- **占位符：%s %d %d %s %s %s**
- 原文：info item=%s 杀敌=%d 等级=%d 已觉醒=%s 可觉醒=%s 附魔=[%s]
- 译文：

### `ui.LifeCommands.211.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:211`
- 说明：源码行：source.sendSuccess(() -> Component.literal(start ? "已强制进入狂热" : "已停止狂热"), false);
- 原文：已强制进入狂热
- 译文：

### `ui.LifeCommands.211.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:211`
- 说明：源码行：source.sendSuccess(() -> Component.literal(start ? "已强制进入狂热" : "已停止狂热"), false);
- 原文：已停止狂热
- 译文：

### `ui.LifeCommands.218.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:218`
- 说明：源码行：source.sendFailure(Component.literal("主手不是可修复的器灵武器"));
- 原文：主手不是可修复的器灵武器
- 译文：

### `ui.LifeCommands.222.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:222`
- 说明：源码行：source.sendSuccess(() -> Component.literal("耐久已回满"), false);
- 原文：耐久已回满
- 译文：

### `ui.LifeCommands.235.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:235`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已变成破碎的残片（标签全部保留）"), false);
- 原文：已变成破碎的残片（标签全部保留）
- 译文：

### `ui.LifeCommands.245.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:245`
- 说明：源码行：source.sendFailure(Component.literal("没有这个词条：" + perkId));
- 原文：没有这个词条：
- 译文：

### `ui.LifeCommands.252.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:252`
- 说明：源码行：source.sendFailure(Component.literal(target.getName().getString() + " 主手不是已觉醒的器灵
- 原文： 主手不是已觉醒的器灵武器
- 译文：

### `ui.LifeCommands.267.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:267`
- 说明：源码行：case "add" -> "增加";
- 原文：增加
- 译文：

### `ui.LifeCommands.268.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:268`
- 说明：源码行：case "set" -> "设为";
- 原文：设为
- 译文：

### `ui.LifeCommands.269.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:269`
- 说明：源码行：default -> "删除";
- 原文：删除
- 译文：

### `ui.LifeCommands.271.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:271`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已对 " + finalAffected + " 把武器" + labe
- 原文：已对 
- 译文：

### `ui.LifeCommands.271.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:271`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已对 " + finalAffected + " 把武器" + labe
- 原文： 把武器
- 译文：

### `ui.LifeCommands.272.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:272`
- 说明：源码行：+ "词条 «" + EvolutionManager.PerkText.name(
- 原文：词条 «
- 译文：

### `ui.LifeCommands.274.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:274`
- 说明：源码行：+ ("remove".equals(mode) ? "" : "，数值 " + value)), true);
- 原文：，数值 
- 译文：

### `ui.LifeCommands.291.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:291`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已清空 " + finalAffected + " 把武器的全部词条")
- 原文：已清空 
- 译文：

### `ui.LifeCommands.291.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:291`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已清空 " + finalAffected + " 把武器的全部词条")
- 原文： 把武器的全部词条
- 译文：

### `ui.LifeCommands.303.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:303`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已发放原版「忠诚 I」附魔书（在铁砧上与器灵武器合成即可，规则见图鉴）"
- 原文：已发放原版「忠诚 I」附魔书（在铁砧上与器灵武器合成即可，规则见图鉴）
- 译文：

### `ui.LifeCommands.313.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:313`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已发放 " + name), false);
- 原文：已发放 
- 译文：

### `ui.LifeCommands.330.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:330`
- 说明：源码行：source.sendFailure(Component.literal("性格只能是 taunt / sunny / cold / yandere"));
- 原文：性格只能是 taunt / sunny / cold / yandere
- 译文：

### `ui.LifeCommands.340.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:340`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已觉醒：" + chosen.zhName()), false);
- 原文：已觉醒：
- 译文：

### `ui.LifeCommands.360.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:360`
- 说明：源码行：persona == null ? "未觉醒" : persona.zhName(),
- 原文：未觉醒
- 译文：

### `ui.LifeCommands.367.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:367`
- 说明：源码行：LifeHelper.owner(stack) == null ? "无" : LifeHelper.ownerName(stack),
- 原文：无
- 译文：

### `ui.LifeCommands.370.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:370`
- 说明：源码行：FrenzyManager.isFrenzy(self) ? "中" : "无",
- 原文：中
- 译文：

### `ui.LifeCommands.385.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:385`
- 说明：源码行：source.sendSuccess(() -> Component.literal("杀敌数设为 " + value), false);
- 原文：杀敌数设为 
- 译文：

### `ui.LifeCommands.396.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:396`
- 说明：源码行：source.sendSuccess(() -> Component.literal(String.format(Locale.ROOT, "有效进度设为 %.
- **占位符：%.1f**
- 原文：有效进度设为 %.1f
- 译文：

### `ui.LifeCommands.412.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:412`
- 说明：源码行：source.sendSuccess(() -> Component.literal("性格设为 " + persona.zhName()), false);
- 原文：性格设为 
- 译文：

### `ui.LifeCommands.423.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:423`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已解除主人绑定"), false);
- 原文：已解除主人绑定
- 译文：

### `ui.LifeCommands.434.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:434`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已发放「生命 " + level + "」附魔书"), false);
- 原文：已发放「生命 
- 译文：

### `ui.LifeCommands.434.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:434`
- 说明：源码行：source.sendSuccess(() -> Component.literal("已发放「生命 " + level + "」附魔书"), false);
- 原文：」附魔书
- 译文：

### `ui.LifeCommands.447.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:447`
- 说明：源码行：String text = String.format(Locale.ROOT, "战利品函数产出: %s / 书内附魔数=%d / NBT=%s",
- **占位符：%s %d %s**
- 原文：战利品函数产出: %s / 书内附魔数=%d / NBT=%s
- 译文：

### `ui.LifeCommands.470.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:470`
- 说明：源码行：String text = String.format(Locale.ROOT, "附魔台 30 级 x %d 次：候选附魔 %d 条，其中生命 %d 条", 
- **占位符：%d %d %d**
- 原文：附魔台 30 级 x %d 次：候选附魔 %d 条，其中生命 %d 条
- 译文：

### `ui.LifeCommands.486.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/command/LifeCommands.java:486`
- 说明：源码行：source.sendFailure(Component.literal("未知场景: " + cat));
- 原文：未知场景: 
- 译文：

### `ui.LifeConfig.96.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:96`
- 说明：源码行：b.comment("成长与耐久").push("growth");
- 原文：成长与耐久
- 译文：

### `ui.LifeConfig.97.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:97`
- 说明：源码行：CHATTER_MIN_KILLS = b.comment("闲聊台词所需的杀敌数（还要 2 级）").defineInRange("chatterMinKil
- 原文：闲聊台词所需的杀敌数（还要 2 级）
- 译文：

### `ui.LifeConfig.98.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:98`
- 说明：源码行：REGEN_SECONDS = b.comment("脱战后每多少秒回复一次耐久").defineInRange("regenSeconds", 60, 1, 
- 原文：脱战后每多少秒回复一次耐久
- 译文：

### `ui.LifeConfig.99.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:99`
- 说明：源码行：REGEN_PERCENT = b.comment("每次回复最大耐久的百分比（每级）").defineInRange("regenPercent", 1.0D
- 原文：每次回复最大耐久的百分比（每级）
- 译文：

### `ui.LifeConfig.100.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:100`
- 说明：源码行：COMBAT_WINDOW_SECONDS = b.comment("多久没挨打/打人算脱战").defineInRange("combatWindowSeco
- 原文：多久没挨打/打人算脱战
- 译文：

### `ui.LifeConfig.101.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:101`
- 说明：源码行：KILL_REPAIR_PER_HP = b.comment("每 1 点目标最大生命回复的耐久比例（每级）").defineInRange("killRepa
- 原文：每 1 点目标最大生命回复的耐久比例（每级）
- 译文：

### `ui.LifeConfig.102.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:102`
- 说明：源码行：STRONG_FOE_MULTIPLIER = b.comment("强敌判定：目标最大生命 > 当前伤害 × 该倍数").defineInRange("str
- 原文：强敌判定：目标最大生命 > 当前伤害 × 该倍数
- 译文：

### `ui.LifeConfig.105.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:105`
- 说明：源码行：b.comment("台词触发概率的性格系数").push("dialogue");
- 原文：台词触发概率的性格系数
- 译文：

### `ui.LifeConfig.110.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:110`
- 说明：源码行：GLOBAL_CHANCE_FACTOR = b.comment("所有非必发台词的总倍率（1.0 = 旧版密度，0.25 = 默认，比旧版安静四倍）。必发台词
- 原文：所有非必发台词的总倍率（1.0 = 旧版密度，0.25 = 默认，比旧版安静四倍）。必发台词（觉醒/晋升/挡刀/破碎/维度/转移台……）不受影响。
- 译文：

### `ui.LifeConfig.114.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:114`
- 说明：源码行：b.comment("替死").push("guard");
- 原文：替死
- 译文：

### `ui.LifeConfig.115.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:115`
- 说明：源码行：GUARD_NORMAL_KILLS = b.comment("普通性格挡刀所需杀敌数").defineInRange("normalKills", 1_000
- 原文：普通性格挡刀所需杀敌数
- 译文：

### `ui.LifeConfig.116.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:116`
- 说明：源码行：GUARD_YANDERE_KILLS = b.comment("病娇挡刀所需杀敌数").defineInRange("yandereKills", 100, 
- 原文：病娇挡刀所需杀敌数
- 译文：

### `ui.LifeConfig.119.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:119`
- 说明：源码行：b.comment("狂热模式").push("frenzy");
- 原文：狂热模式
- 译文：

### `ui.LifeConfig.120.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:120`
- 说明：源码行：FRENZY_WINDOW_SECONDS = b.comment("连杀统计窗口").defineInRange("windowSeconds", 10, 1
- 原文：连杀统计窗口
- 译文：

### `ui.LifeConfig.121.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:121`
- 说明：源码行：FRENZY_REQUIRED_KILLS = b.comment("窗口内击杀数达到多少进入狂热").defineInRange("requiredKills
- 原文：窗口内击杀数达到多少进入狂热
- 译文：

### `ui.LifeConfig.122.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:122`
- 说明：源码行：FRENZY_IDLE_SECONDS = b.comment("多久没有击杀就退出狂热").defineInRange("idleSeconds", 5, 1
- 原文：多久没有击杀就退出狂热
- 译文：

### `ui.LifeConfig.123.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:123`
- 说明：源码行：FRENZY_COOLDOWN_SECONDS = b.comment("狂热冷却").defineInRange("cooldownSeconds", 300
- 原文：狂热冷却
- 译文：

### `ui.LifeConfig.124.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:124`
- 说明：源码行：FRENZY_DAMAGE_BONUS = b.comment("狂热期间攻击力加成（0.5 = +50%）").defineInRange("damageBo
- 原文：狂热期间攻击力加成（0.5 = +50%）
- 译文：

### `ui.LifeConfig.125.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:125`
- 说明：源码行：FRENZY_SPEED_BONUS = b.comment("狂热期间攻击速度加成").defineInRange("speedBonus", 0.5D, 0
- 原文：狂热期间攻击速度加成
- 译文：

### `ui.LifeConfig.126.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:126`
- 说明：源码行：LIFESTEAL_TIERS = b.comment("病娇吸血档位（按等级与连杀数取档）").defineList("lifestealTiers",
- 原文：病娇吸血档位（按等级与连杀数取档）
- 译文：

### `ui.LifeConfig.128.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:128`
- 说明：源码行：LIFESTEAL_STEP_KILLS = b.comment("狂热内每多少击杀升一档吸血").defineInRange("lifestealStepKi
- 原文：狂热内每多少击杀升一档吸血
- 译文：

### `ui.LifeConfig.129.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:129`
- 说明：源码行：OVERFLOW_SECONDS = b.comment("溢出的治疗转成的额外生命值持续多少秒").defineInRange("overflowSecond
- 原文：溢出的治疗转成的额外生命值持续多少秒
- 译文：

### `ui.LifeConfig.130.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:130`
- 说明：源码行：OVERFLOW_MAX_HEALTH = b.comment("溢出额外生命值上限（点）").defineInRange("overflowMaxHealth
- 原文：溢出额外生命值上限（点）
- 译文：

### `ui.LifeConfig.131.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:131`
- 说明：源码行：COLD_RESISTANCE_LEVEL = b.comment("高冷：抗性提升等级（每级附魔 +1）").defineInRange("coldResis
- 原文：高冷：抗性提升等级（每级附魔 +1）
- 译文：

### `ui.LifeConfig.132.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:132`
- 说明：源码行：TAUNT_STRENGTH_LEVEL = b.comment("傲娇：力量等级（每级附魔 +1）").defineInRange("tauntStrengt
- 原文：傲娇：力量等级（每级附魔 +1）
- 译文：

### `ui.LifeConfig.133.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:133`
- 说明：源码行：TAUNT_SPEED_LEVEL = b.comment("傲娇：速度等级（每级附魔 +1）").defineInRange("tauntSpeedLevel
- 原文：傲娇：速度等级（每级附魔 +1）
- 译文：

### `ui.LifeConfig.134.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:134`
- 说明：源码行：SUNNY_REGEN_LEVEL = b.comment("阳光：生命恢复等级（每级附魔 +1）").defineInRange("sunnyRegenLev
- 原文：阳光：生命恢复等级（每级附魔 +1）
- 译文：

### `ui.LifeConfig.137.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:137`
- 说明：源码行：b.comment("铁砧与修复").push("anvil");
- 原文：铁砧与修复
- 译文：

### `ui.LifeConfig.138.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:138`
- 说明：源码行：ANVIL_RESTORE_COST = b.comment("用残片 + 灵魂精粹还原武器所需经验等级").defineInRange("restoreCos
- 原文：用残片 + 灵魂精粹还原武器所需经验等级
- 译文：

### `ui.LifeConfig.141.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:141`
- 说明：源码行：b.comment("大招").push("ultimate");
- 原文：大招
- 译文：

### `ui.LifeConfig.142.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:142`
- 说明：源码行：ULTIMATE_UNLOCK_KILLS = b.comment("解锁 Shift+右键大招所需杀敌数").defineInRange("unlockKil
- 原文：解锁 Shift+右键大招所需杀敌数
- 译文：

### `ui.LifeConfig.145.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:145`
- 说明：源码行：b.comment("成长阶段（大招范围、替死演出、阳光额外生命值都按它成长）").push("stage");
- 原文：成长阶段（大招范围、替死演出、阳光额外生命值都按它成长）
- 译文：

### `ui.LifeConfig.146.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:146`
- 说明：源码行：STAGE_ANCHORS = b.comment("每个阶段的杀敌门槛，第一个必须是 0（默认 0/100/1k/1w/2w/3w/4w/5w）")
- 原文：每个阶段的杀敌门槛，第一个必须是 0（默认 0/100/1k/1w/2w/3w/4w/5w）
- 译文：

### `ui.LifeConfig.151.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:151`
- 说明：源码行：b.comment("弓箭连发").push("bow");
- 原文：弓箭连发
- 译文：

### `ui.LifeConfig.152.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:152`
- 说明：源码行：RAPID_FIRE_KILLS = b.comment("解锁弓箭连发所需杀敌数").defineInRange("rapidFireKills", 1_00
- 原文：解锁弓箭连发所需杀敌数
- 译文：

### `ui.LifeConfig.153.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:153`
- 说明：源码行：RAPID_FIRE_TICKS = b.comment("连发每发间隔（tick，20 = 一秒；默认与正常满蓄力同速，再被疾弦缩短）")
- 原文：连发每发间隔（tick，20 = 一秒；默认与正常满蓄力同速，再被疾弦缩短）
- 译文：

### `ui.LifeConfig.155.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:155`
- 说明：源码行：SHIELD_PIERCE_KILLS = b.comment("弓箭多少杀后可以穿透「免疫弹射物」的护盾（如凋零半血护盾）")
- 原文：弓箭多少杀后可以穿透「免疫弹射物」的护盾（如凋零半血护盾）
- 译文：

### `ui.LifeConfig.159.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:159`
- 说明：源码行：b.comment("万杀大招").push("ultimate");
- 原文：万杀大招
- 译文：

### `ui.LifeConfig.160.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:160`
- 说明：源码行：ULT_BREAK_BLOCKS = b.comment("高威力大招是否破坏方块（剑气/黑洞周围的地形）。关掉时大招可以穿墙，只伤害生物")
- 原文：高威力大招是否破坏方块（剑气/黑洞周围的地形）。关掉时大招可以穿墙，只伤害生物
- 译文：

### `ui.LifeConfig.162.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:162`
- 说明：源码行：ULT_BREAK_LIMIT = b.comment("单次大招最多破坏的方块数，防止服务器被炸出大坑")
- 原文：单次大招最多破坏的方块数，防止服务器被炸出大坑
- 译文：

### `ui.LifeConfig.166.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:166`
- 说明：源码行：b.comment("万杀大招（全量可调）").push("ultimate");
- 原文：万杀大招（全量可调）
- 译文：

### `ui.LifeConfig.167.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:167`
- 说明：源码行：ULT_ENABLED = b.comment("总开关：关掉后所有大招都无法释放").define("enableAll", true);
- 原文：总开关：关掉后所有大招都无法释放
- 译文：

### `ui.LifeConfig.168.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:168`
- 说明：源码行：ULT_DAMAGE_SCALE = b.comment("大招伤害倍率").defineInRange("damageScale", 1.0D, 0.0D, 
- 原文：大招伤害倍率
- 译文：

### `ui.LifeConfig.169.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:169`
- 说明：源码行：ULT_RADIUS_SCALE = b.comment("大招范围倍率").defineInRange("radiusScale", 1.0D, 0.1D, 
- 原文：大招范围倍率
- 译文：

### `ui.LifeConfig.170.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:170`
- 说明：源码行：ULT_DURATION_SCALE = b.comment("大招持续时间倍率").defineInRange("durationScale", 1.0D, 
- 原文：大招持续时间倍率
- 译文：

### `ui.LifeConfig.171.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:171`
- 说明：源码行：ULT_PER_PERSONA.put("sunny", b.comment("阳光系大招").define("enableSunny", true));
- 原文：阳光系大招
- 译文：

### `ui.LifeConfig.172.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:172`
- 说明：源码行：ULT_PER_PERSONA.put("taunt", b.comment("傲娇系大招").define("enableTaunt", true));
- 原文：傲娇系大招
- 译文：

### `ui.LifeConfig.173.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:173`
- 说明：源码行：ULT_PER_PERSONA.put("cold", b.comment("高冷系大招").define("enableCold", true));
- 原文：高冷系大招
- 译文：

### `ui.LifeConfig.174.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:174`
- 说明：源码行：ULT_PER_PERSONA.put("yandere", b.comment("病娇系大招").define("enableYandere", true))
- 原文：病娇系大招
- 译文：

### `ui.LifeConfig.175.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:175`
- 说明：源码行：ULT_CHARGE_TICKS = b.comment("大招蓄力时长（tick，8 = 0.4 秒；0 = 瞬发）")
- 原文：大招蓄力时长（tick，8 = 0.4 秒；0 = 瞬发）
- 译文：

### `ui.LifeConfig.177.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:177`
- 说明：源码行：ULT_DURABILITY_BREAK = b.comment("大招消耗耐久时是否允许把武器耗碎（true = 会碎成残片，false = 至少留 1 点耐
- 原文：大招消耗耐久时是否允许把武器耗碎（true = 会碎成残片，false = 至少留 1 点耐久）
- 译文：

### `ui.LifeConfig.181.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:181`
- 说明：源码行：b.comment("成长曲线").push("growth");
- 原文：成长曲线
- 译文：

### `ui.LifeConfig.182.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:182`
- 说明：源码行：GROWTH_CAP_ENABLED = b.comment("是否给成长加成设上限").define("enableCap", true);
- 原文：是否给成长加成设上限
- 译文：

### `ui.LifeConfig.183.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:183`
- 说明：源码行：GROWTH_CAP_PERCENT = b.comment("成长加成上限（百分比）。默认 2400 = 25 倍：正好覆盖满杀敌 + 等级2 + 病娇，等于
- 原文：成长加成上限（百分比）。默认 2400 = 25 倍：正好覆盖满杀敌 + 等级2 + 病娇，等于不限
- 译文：

### `ui.LifeConfig.187.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:187`
- 说明：源码行：b.comment("病娇").push("yandere");
- 原文：病娇
- 译文：

### `ui.LifeConfig.188.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:188`
- 说明：源码行：YANDERE_DESTROY_MODE = b.comment("病娇武器更强时，强制处理的默认方式：break = 直接破碎成残片，drop = 丢到地上"
- 原文：病娇武器更强时，强制处理的默认方式：break = 直接破碎成残片，drop = 丢到地上
- 译文：

### `ui.LifeConfig.192.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:192`
- 说明：源码行：b.comment("开发者调试").push("dev");
- 原文：开发者调试
- 译文：

### `ui.LifeConfig.193.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:193`
- 说明：源码行：DEV_ALLOW_NO_COOLDOWN = b.comment("开发者无冷却：开启后 OP 2 的所有主动技能无冷却（面板里已移除开关，只在这里控制）")
- 原文：开发者无冷却：开启后 OP 2 的所有主动技能无冷却（面板里已移除开关，只在这里控制）
- 译文：

### `ui.LifeConfig.197.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:197`
- 说明：源码行：b.comment("视觉效果").push("fx");
- 原文：视觉效果
- 译文：

### `ui.LifeConfig.198.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:198`
- 说明：源码行：FX_INTENSITY = b.comment("大招特效强度：0 = 精简（低配，粒子峰值约 300），1 = 华丽（默认，约 1100），2 = 极致（约
- 原文：大招特效强度：0 = 精简（低配，粒子峰值约 300），1 = 华丽（默认，约 1100），2 = 极致（约 2600）
- 译文：

### `ui.LifeConfig.200.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:200`
- 说明：源码行：FX_WARP_POST = b.comment("黑洞的屏幕空间扭曲后处理：扭曲范围约为黑洞盘面的 3.6 格半径。"
- 原文：黑洞的屏幕空间扭曲后处理：扭曲范围约为黑洞盘面的 3.6 格半径。
- 译文：

### `ui.LifeConfig.201.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:201`
- 说明：源码行：+ "若与光影包（Oculus/Iris）冲突或掉帧，把它关掉即可只保留几何层的扭曲。")
- 原文：若与光影包（Oculus/Iris）冲突或掉帧，把它关掉即可只保留几何层的扭曲。
- 译文：

### `ui.LifeConfig.205.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:205`
- 说明：源码行：b.comment("词条").push("perks");
- 原文：词条
- 译文：

### `ui.LifeConfig.206.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:206`
- 说明：源码行：HEAL_LOCK_SECONDS = b.comment("染血的朗基努斯之枪命中后，禁止目标回血的秒数（0 = 不封锁）")
- 原文：染血的朗基努斯之枪命中后，禁止目标回血的秒数（0 = 不封锁）
- 译文：

### `ui.LifeConfig.208.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/config/LifeConfig.java:208`
- 说明：源码行：BLOCK_SOUND = b.comment("「格挡」词条完全免疫伤害时是否播放铁砧音效")
- 原文：「格挡」词条完全免疫伤害时是否播放铁砧音效
- 译文：

### `ui.GuideBookEvents.51.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/GuideBookEvents.java:51`
- 说明：源码行：.literal("这本「生命 · 指南」会告诉你武器怎么成长")
- 原文：这本「生命 · 指南」会告诉你武器怎么成长
- 译文：

### `ui.LifeEndgame.95.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEndgame.java:95`
- 说明：源码行："「人性」—— 你把它握在手里了。")
- 原文：「人性」—— 你把它握在手里了。
- 译文：

### `ui.LifeEvents.232.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:232`
- 说明：源码行：player.displayClientMessage(Component.literal("「坚韧」撑住了最后一下")
- 原文：「坚韧」撑住了最后一下
- 译文：

### `ui.LifeEvents.264.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:264`
- 说明：源码行：player.displayClientMessage(Component.literal("自动连击（近战/弓箭）：" + (enabled ? "开启" :
- 原文：自动连击（近战/弓箭）：
- 译文：

### `ui.LifeEvents.264.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:264`
- 说明：源码行：player.displayClientMessage(Component.literal("自动连击（近战/弓箭）：" + (enabled ? "开启" :
- 原文：开启
- 译文：

### `ui.LifeEvents.402.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:402`
- 说明：源码行："未在拉弓（isUsingItem=false）：连发停手");
- 原文：未在拉弓（isUsingItem=false）：连发停手
- 译文：

### `ui.LifeEvents.408.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:408`
- 说明：源码行："手里不是原版 BowItem（item=%s class=%s isLifeWeapon=%s）：连发不会工作",
- **占位符：%s %s %s**
- 原文：手里不是原版 BowItem（item=%s class=%s isLifeWeapon=%s）：连发不会工作
- 译文：

### `ui.LifeEvents.416.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:416`
- 说明：源码行："连发未启用（开关=%s 杀敌=%d 需要=%d）",
- **占位符：%s %d %d**
- 原文：连发未启用（开关=%s 杀敌=%d 需要=%d）
- 译文：

### `ui.LifeEvents.439.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:439`
- 说明：源码行："等待蓄力：已拉 %d tick 需要 %d（疾弦=%.2f 基础=%d）",
- **占位符：%d %d %.2f %d**
- 原文：等待蓄力：已拉 %d tick 需要 %d（疾弦=%.2f 基础=%d）
- 译文：

### `ui.LifeEvents.676.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:676`
- 说明：源码行：+ "」记住了末影人的位移气味——获得词条「末影猎杀者」")
- 原文：」记住了末影人的位移气味——获得词条「末影猎杀者」
- 译文：

### `ui.LifeEvents.1591.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:1591`
- 说明：源码行：shooter.displayClientMessage(Component.literal("护盾被撕开了").withStyle(ChatFormattin
- 原文：护盾被撕开了
- 译文：

### `ui.LifeEvents.2101.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:2101`
- 说明：源码行：player.displayClientMessage(Component.literal("「人性」没有被消耗")
- 原文：「人性」没有被消耗
- 译文：

### `ui.LifeEvents.2190.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:2190`
- 说明：源码行：fullPlayer.displayClientMessage(Component.literal("这把武器的耐久是满的，不需要修复")
- 原文：这把武器的耐久是满的，不需要修复
- 译文：

### `ui.LifeEvents.2384.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:2384`
- 说明：源码行：actionBar(player, yandere, "「" + used.getHoverName().getString() + "」更强，这次放过你",
- 原文：」更强，这次放过你
- 译文：

### `ui.LifeEvents.2405.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:2405`
- 说明：源码行：actionBar(player, yandere, "不许用「" + used.getHoverName().getString() + "」（警告 "
- 原文：不许用「
- 译文：

### `ui.LifeEvents.2405.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:2405`
- 说明：源码行：actionBar(player, yandere, "不许用「" + used.getHoverName().getString() + "」（警告 "
- 原文：」（警告 
- 译文：

### `ui.LifeEvents.2445.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:2445`
- 说明：源码行：+ "」被捏碎了，只留下一块残片")
- 原文：」被捏碎了，只留下一块残片
- 译文：

### `ui.LifeEvents.2585.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeEvents.java:2585`
- 说明：源码行：private static final String[] TAUNT_FACES = {" (￣^￣)", " (¬‿¬)", " 哼(◔_◔)"};
- 原文： 哼(◔_◔)
- 译文：

### `ui.LifePanel.27.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:27`
- 说明：源码行：.literal("主手需要拿着已觉醒的器灵武器才能打开面板"), true);
- 原文：主手需要拿着已觉醒的器灵武器才能打开面板
- 译文：

### `ui.LifePanel.68.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:68`
- 说明：源码行：String total = stacks > 1 ? "（累计 " + String.format(Locale.ROOT, "%.1f", value * 
- 原文：（累计 
- 译文：

### `ui.LifePanel.70.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:70`
- 说明：源码行：case PIERCE -> String.format(Locale.ROOT, "%.0f 次穿透", value);
- **占位符：%.0f**
- 原文：%.0f 次穿透
- 译文：

### `ui.LifePanel.71.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:71`
- 说明：源码行：case SOUL_SNATCH -> String.format(Locale.ROOT, "%.1f 秒", value * stacks);
- **占位符：%.1f**
- 原文：%.1f 秒
- 译文：

### `ui.LifePanel.72.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:72`
- 说明：源码行：case BLOCK -> String.format(Locale.ROOT, "%.1f 点减伤", value);
- **占位符：%.1f**
- 原文：%.1f 点减伤
- 译文：

### `ui.LifePanel.73.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:73`
- 说明：源码行：case FATE -> "下次多一个选项（用后消失）";
- 原文：下次多一个选项（用后消失）
- 译文：

### `ui.LifePanel.74.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:74`
- 说明：源码行：case KILL_AURA -> "自动攻击 / 自动锁头箭";
- 原文：自动攻击 / 自动锁头箭
- 译文：

### `ui.LifePanel.124.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:124`
- 说明：源码行：case "terrain" -> "大招地形破坏：";
- 原文：大招地形破坏：
- 译文：

### `ui.LifePanel.125.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifePanel.java:125`
- 说明：源码行：default -> "武器聊天：";
- 原文：武器聊天：
- 译文：

### `ui.LifeWorldEvents.120.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeWorldEvents.java:120`
- 说明：源码行：event.getToolTip().add(Component.literal("阶段 " + stage + " · "
- 原文：阶段 
- 译文：

### `ui.LifeWorldEvents.122.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeWorldEvents.java:122`
- 说明：源码行：+ (nextKills > 0 ? "（下一阶段 " + nextKills + " 杀）" : "（已到顶阶）"))
- 原文：（下一阶段 
- 译文：

### `ui.LifeWorldEvents.122.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeWorldEvents.java:122`
- 说明：源码行：+ (nextKills > 0 ? "（下一阶段 " + nextKills + " 杀）" : "（已到顶阶）"))
- 原文： 杀）
- 译文：

### `ui.LifeWorldEvents.122.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeWorldEvents.java:122`
- 说明：源码行：+ (nextKills > 0 ? "（下一阶段 " + nextKills + " 杀）" : "（已到顶阶）"))
- 原文：（已到顶阶）
- 译文：

### `ui.LifeWorldEvents.145.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeWorldEvents.java:145`
- 说明：源码行：event.getToolTip().add(Component.literal("大招「"
- 原文：大招「
- 译文：

### `ui.LifeWorldEvents.147.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeWorldEvents.java:147`
- 说明：源码行：+ "」：按 " + key + "（可在按键绑定里改）")
- 原文：」：按 
- 译文：

### `ui.LifeWorldEvents.147.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LifeWorldEvents.java:147`
- 说明：源码行：+ "」：按 " + key + "（可在按键绑定里改）")
- 原文：（可在按键绑定里改）
- 译文：

### `ui.LoyaltyHandler.237.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LoyaltyHandler.java:237`
- 说明：源码行：owner.displayClientMessage(Component.literal("「" + stack.getHoverName().getStrin
- 原文：」自己飞回来了
- 译文：

### `ui.LoyaltyHandler.310.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/event/LoyaltyHandler.java:310`
- 说明：源码行：holder.sendSystemMessage(Component.literal("手里的武器挣脱着飞走了……")
- 原文：手里的武器挣脱着飞走了……
- 译文：

### `ui.EvolutionManager.176.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:176`
- 说明：源码行：hint = "我有变化了。打开面板看看吧。";
- 原文：我有变化了。打开面板看看吧。
- 译文：

### `ui.EvolutionManager.180.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:180`
- 说明：源码行：offer.epic() ? "（史诗保底）" : "", rerolls))
- 原文：（史诗保底）
- 译文：

### `ui.EvolutionManager.182.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:182`
- 说明：源码行：player.sendSystemMessage(Component.literal("　→ 按 H 打开词条面板选择")
- 原文：　→ 按 H 打开词条面板选择
- 译文：

### `ui.EvolutionManager.194.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:194`
- 说明：源码行：player.sendSystemMessage(Component.literal("[重掷（剩 " + rerolls + "）]")
- 原文：[重掷（剩 
- 译文：

### `ui.EvolutionManager.211.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:211`
- 说明：源码行：player.sendSystemMessage(Component.literal("没有重掷次数了。").withStyle(ChatFormatting.
- 原文：没有重掷次数了。
- 译文：

### `ui.EvolutionManager.222.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:222`
- 说明：源码行：player.sendSystemMessage(Component.literal("现在没有待选的进化。").withStyle(ChatFormattin
- 原文：现在没有待选的进化。
- 译文：

### `ui.EvolutionManager.228.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:228`
- 说明：源码行：player.sendSystemMessage(Component.literal("那把武器不在背包里了，进化机会先留着。").withStyle(Chat
- 原文：那把武器不在背包里了，进化机会先留着。
- 译文：

### `ui.EvolutionManager.232.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:232`
- 说明：源码行：player.sendSystemMessage(Component.literal("没有这个选项。").withStyle(ChatFormatting.R
- 原文：没有这个选项。
- 译文：

### `ui.EvolutionManager.255.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:255`
- 说明：源码行：player.sendSystemMessage(Component.literal("已获得：" + PerkText.name(chosen) + " · 
- 原文：已获得：
- 译文：

### `ui.EvolutionManager.340.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:340`
- 说明：源码行：case VOID_EDGE, VOID_ARROW -> pct + " 伤害转为虚空伤害";
- 原文： 伤害转为虚空伤害
- 译文：

### `ui.EvolutionManager.341.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:341`
- 说明：源码行：case EXECUTE -> "对生命低于 30% 的目标 +" + pct + " 伤害";
- 原文：对生命低于 30% 的目标 +
- 译文：

### `ui.EvolutionManager.341.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:341`
- 说明：源码行：case EXECUTE -> "对生命低于 30% 的目标 +" + pct + " 伤害";
- 原文： 伤害
- 译文：

### `ui.EvolutionManager.342.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:342`
- 说明：源码行：case CRIT -> "跳劈暴击伤害 +" + pct;
- 原文：跳劈暴击伤害 +
- 译文：

### `ui.EvolutionManager.343.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:343`
- 说明：源码行：case CRIT_ARROW -> pct + " 概率射出双倍伤害的箭";
- 原文： 概率射出双倍伤害的箭
- 译文：

### `ui.EvolutionManager.344.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:344`
- 说明：源码行：case HASTE -> "+" + pct + " 攻击速度";
- 原文： 攻击速度
- 译文：

### `ui.EvolutionManager.345.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:345`
- 说明：源码行：case FRENZY_COOLDOWN -> "狂热冷却 -" + pct;
- 原文：狂热冷却 -
- 译文：

### `ui.EvolutionManager.346.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:346`
- 说明：源码行：case FRENZY_POWER -> "狂热攻击/攻速加成 +" + pct;
- 原文：狂热攻击/攻速加成 +
- 译文：

### `ui.EvolutionManager.347.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:347`
- 说明：源码行：case FRENZY_THRESHOLD -> "狂热所需击杀 -" + pct;
- 原文：狂热所需击杀 -
- 译文：

### `ui.EvolutionManager.348.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:348`
- 说明：源码行：case SWEEP -> "横扫继承 " + pct + " 的加成伤害";
- 原文：横扫继承 
- 译文：

### `ui.EvolutionManager.348.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:348`
- 说明：源码行：case SWEEP -> "横扫继承 " + pct + " 的加成伤害";
- 原文： 的加成伤害
- 译文：

### `ui.EvolutionManager.349.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:349`
- 说明：源码行：case BLOODTHIRST -> "每次击杀回复 " + String.format(Locale.ROOT, "%.1f", v) + " 点生命";
- 原文：每次击杀回复 
- 译文：

### `ui.EvolutionManager.349.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:349`
- 说明：源码行：case BLOODTHIRST -> "每次击杀回复 " + String.format(Locale.ROOT, "%.1f", v) + " 点生命";
- 原文： 点生命
- 译文：

### `ui.EvolutionManager.350.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:350`
- 说明：源码行：case PIERCE -> "箭矢额外穿透 " + (int) Math.round(v) + " 个目标";
- 原文：箭矢额外穿透 
- 译文：

### `ui.EvolutionManager.350.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:350`
- 说明：源码行：case PIERCE -> "箭矢额外穿透 " + (int) Math.round(v) + " 个目标";
- 原文： 个目标
- 译文：

### `ui.EvolutionManager.351.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:351`
- 说明：源码行：case RAPID -> "+" + pct + " 箭矢初速";
- 原文： 箭矢初速
- 译文：

### `ui.EvolutionManager.352.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:352`
- 说明：源码行：case MARKSMAN -> "远距离最多 +" + pct + " 箭矢伤害";
- 原文：远距离最多 +
- 译文：

### `ui.EvolutionManager.352.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:352`
- 说明：源码行：case MARKSMAN -> "远距离最多 +" + pct + " 箭矢伤害";
- 原文： 箭矢伤害
- 译文：

### `ui.EvolutionManager.353.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:353`
- 说明：源码行：case QUICK_DRAW -> "拉弓速度 +" + pct;
- 原文：拉弓速度 +
- 译文：

### `ui.EvolutionManager.354.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:354`
- 说明：源码行：case PENETRATE -> "命中后削减敌人 "
- 原文：命中后削减敌人 
- 译文：

### `ui.EvolutionManager.355.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:355`
- 说明：源码行：+ String.format(Locale.ROOT, "%.2f", v) + " 秒无敌帧";
- 原文： 秒无敌帧
- 译文：

### `ui.EvolutionManager.356.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:356`
- 说明：源码行：case FATE -> "下一次进化多一个选项、数值更好；选完即消耗";
- 原文：下一次进化多一个选项、数值更好；选完即消耗
- 译文：

### `ui.EvolutionManager.357.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:357`
- 说明：源码行：case ULT_COST -> "大招耐久消耗 -" + pct;
- 原文：大招耐久消耗 -
- 译文：

### `ui.EvolutionManager.358.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:358`
- 说明：源码行：case ULT_CD -> "大招冷却 -" + pct;
- 原文：大招冷却 -
- 译文：

### `ui.EvolutionManager.359.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:359`
- 说明：源码行：case GUARD -> "手持时受到伤害 -" + pct;
- 原文：手持时受到伤害 -
- 译文：

### `ui.EvolutionManager.360.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:360`
- 说明：源码行：case TOUGHNESS -> "耐久耗尽时有 " + pct + " 概率不碎（等效 +耐久）";
- 原文：耐久耗尽时有 
- 译文：

### `ui.EvolutionManager.360.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:360`
- 说明：源码行：case TOUGHNESS -> "耐久耗尽时有 " + pct + " 概率不碎（等效 +耐久）";
- 原文： 概率不碎（等效 +耐久）
- 译文：

### `ui.EvolutionManager.361.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:361`
- 说明：源码行：case REACH -> "攻击距离 +" + pct;
- 原文：攻击距离 +
- 译文：

### `ui.EvolutionManager.362.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:362`
- 说明：源码行：case ELBOW -> "拿弓近战时额外击退 +" + pct + "（乘积叠加）";
- 原文：拿弓近战时额外击退 +
- 译文：

### `ui.EvolutionManager.362.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:362`
- 说明：源码行：case ELBOW -> "拿弓近战时额外击退 +" + pct + "（乘积叠加）";
- 原文：（乘积叠加）
- 译文：

### `ui.EvolutionManager.363.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:363`
- 说明：源码行：case GIANT_SLAYER -> "附加目标最大生命 " + pct + " 的伤害";
- 原文：附加目标最大生命 
- 译文：

### `ui.EvolutionManager.363.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:363`
- 说明：源码行：case GIANT_SLAYER -> "附加目标最大生命 " + pct + " 的伤害";
- 原文： 的伤害
- 译文：

### `ui.EvolutionManager.364.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:364`
- 说明：源码行：case FEAST -> "击杀后按目标最大生命回复饱食度（" + pct + "）";
- 原文：击杀后按目标最大生命回复饱食度（
- 译文：

### `ui.EvolutionManager.365.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:365`
- 说明：源码行：case LOW_GRAVITY -> "箭矢受到的重力 -" + pct;
- 原文：箭矢受到的重力 -
- 译文：

### `ui.EvolutionManager.366.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:366`
- 说明：源码行：case NO_DRAG -> "箭矢受到的空气/水阻力 -" + pct;
- 原文：箭矢受到的空气/水阻力 -
- 译文：

### `ui.EvolutionManager.367.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:367`
- 说明：源码行：case SWIFT -> "箭矢初速 +" + pct + "，下坠 -" + pct;
- 原文：箭矢初速 +
- 译文：

### `ui.EvolutionManager.367.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:367`
- 说明：源码行：case SWIFT -> "箭矢初速 +" + pct + "，下坠 -" + pct;
- 原文：，下坠 -
- 译文：

### `ui.EvolutionManager.368.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:368`
- 说明：源码行：case SWORD_WAVE -> "挥砍打出剑气，造成 " + pct + " 攻击力的范围伤害";
- 原文：挥砍打出剑气，造成 
- 译文：

### `ui.EvolutionManager.368.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:368`
- 说明：源码行：case SWORD_WAVE -> "挥砍打出剑气，造成 " + pct + " 攻击力的范围伤害";
- 原文： 攻击力的范围伤害
- 译文：

### `ui.EvolutionManager.369.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:369`
- 说明：源码行：case EXPLOSIVE_ARROW -> "箭矢落点爆炸，造成 " + pct + " 攻击力的范围伤害";
- 原文：箭矢落点爆炸，造成 
- 译文：

### `ui.EvolutionManager.370.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:370`
- 说明：源码行：case SOUL_SNATCH -> "命中时清空敌人 AI "
- 原文：命中时清空敌人 AI 
- 译文：

### `ui.EvolutionManager.371.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:371`
- 说明：源码行：+ String.format(Locale.ROOT, "%.1f", v) + " 秒";
- 原文： 秒
- 译文：

### `ui.EvolutionManager.372.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:372`
- 说明：源码行：case BYPASS_LIMIT -> "被限伤时把 " + pct + " 的伤害转为强制扣血";
- 原文：被限伤时把 
- 译文：

### `ui.EvolutionManager.372.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:372`
- 说明：源码行：case BYPASS_LIMIT -> "被限伤时把 " + pct + " 的伤害转为强制扣血";
- 原文： 的伤害转为强制扣血
- 译文：

### `ui.EvolutionManager.373.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:373`
- 说明：源码行：case KILL_AURA -> "手持时自动攻击附近生物 / 自动发射锁头箭";
- 原文：手持时自动攻击附近生物 / 自动发射锁头箭
- 译文：

### `ui.EvolutionManager.374.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:374`
- 说明：源码行：case LONGINUS -> "伤害的 " + pct + " 会削减目标生命上限，归零即死";
- 原文：伤害的 
- 译文：

### `ui.EvolutionManager.374.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:374`
- 说明：源码行：case LONGINUS -> "伤害的 " + pct + " 会削减目标生命上限，归零即死";
- 原文： 会削减目标生命上限，归零即死
- 译文：

### `ui.EvolutionManager.375.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:375`
- 说明：源码行：case BLOCK -> "格挡：每次受击减伤 "
- 原文：格挡：每次受击减伤 
- 译文：

### `ui.EvolutionManager.376.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:376`
- 说明：源码行：+ String.format(Locale.ROOT, "%.1f", v) + " 点（吃攻击力加成，0.2 秒冷却）";
- 原文： 点（吃攻击力加成，0.2 秒冷却）
- 译文：

### `ui.EvolutionManager.377.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/EvolutionManager.java:377`
- 说明：源码行：case ENDER_HUNTER -> "弹射物命中末影人时不再触发末影闪避（只能靠弓近战击杀末影人获得）";
- 原文：弹射物命中末影人时不再触发末影闪避（只能靠弓近战击杀末影人获得）
- 译文：

### `ui.PerkEffects.211.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/PerkEffects.java:211`
- 说明：源码行："血枪贯穿了免疫：目标生命上限 → " + String.format(java.util.Locale.ROOT, "%.1f",
- 原文：血枪贯穿了免疫：目标生命上限 → 
- 译文：

### `ui.PerkEffects.845.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/PerkEffects.java:845`
- 说明：源码行："耶稣", "耶和华", "约书亚", "约束亚");
- 原文：耶稣
- 译文：

### `ui.PerkEffects.845.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/PerkEffects.java:845`
- 说明：源码行："耶稣", "耶和华", "约书亚", "约束亚");
- 原文：耶和华
- 译文：

### `ui.PerkEffects.845.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/PerkEffects.java:845`
- 说明：源码行："耶稣", "耶和华", "约书亚", "约束亚");
- 原文：约书亚
- 译文：

### `ui.PerkEffects.845.3`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/PerkEffects.java:845`
- 说明：源码行："耶稣", "耶和华", "约书亚", "约束亚");
- 原文：约束亚
- 译文：

### `ui.PerkEffects.889.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/PerkEffects.java:889`
- 说明：源码行：.literal("枪尖每一寸都是血——「染血的朗基努斯之枪」")
- 原文：枪尖每一寸都是血——「染血的朗基努斯之枪」
- 译文：

### `ui.UltimateDomain.107.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:107`
- 说明：源码行：case SUNNY -> bow ? "日轮箭雨" : "黎明怒号";
- 原文：日轮箭雨
- 译文：

### `ui.UltimateDomain.107.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:107`
- 说明：源码行：case SUNNY -> bow ? "日轮箭雨" : "黎明怒号";
- 原文：黎明怒号
- 译文：

### `ui.UltimateDomain.108.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:108`
- 说明：源码行：case TAUNT -> bow ? "穿心之矢" : "血怒狂斩";
- 原文：穿心之矢
- 译文：

### `ui.UltimateDomain.108.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:108`
- 说明：源码行：case TAUNT -> bow ? "穿心之矢" : "血怒狂斩";
- 原文：血怒狂斩
- 译文：

### `ui.UltimateDomain.109.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:109`
- 说明：源码行：case COLD -> bow ? "冰封万里" : "霜狱囚笼";
- 原文：冰封万里
- 译文：

### `ui.UltimateDomain.109.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:109`
- 说明：源码行：case COLD -> bow ? "冰封万里" : "霜狱囚笼";
- 原文：霜狱囚笼
- 译文：

### `ui.UltimateDomain.110.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:110`
- 说明：源码行：case YANDERE -> bow ? "锁心蚀魂" : "挚爱之刃";
- 原文：锁心蚀魂
- 译文：

### `ui.UltimateDomain.110.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:110`
- 说明：源码行：case YANDERE -> bow ? "锁心蚀魂" : "挚爱之刃";
- 原文：挚爱之刃
- 译文：

### `ui.UltimateDomain.257.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateDomain.java:257`
- 说明：源码行："地形破坏已在配置里关闭（enableBreakBlocks = false）")
- 原文：地形破坏已在配置里关闭（enableBreakBlocks = false）
- 译文：

### `ui.UltimateManager.106.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:106`
- 说明：源码行：player.displayClientMessage(Component.literal("这把武器的大招已在配置里关闭")
- 原文：这把武器的大招已在配置里关闭
- 译文：

### `ui.UltimateManager.113.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:113`
- 说明：源码行："「" + name(persona, bow) + "」还需 " + remainingSeconds(player, weapon) + " 秒")
- 原文：」还需 
- 译文：

### `ui.UltimateManager.156.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:156`
- 说明：源码行：player.displayClientMessage(Component.literal("大招蓄力被打断").withStyle(ChatFormattin
- 原文：大招蓄力被打断
- 译文：

### `ui.UltimateManager.205.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:205`
- 说明：源码行："cast 开始 item=%s class=%s 可破坏=%s 上限=%d 损耗=%d costFactor=%.3f allowBreak=%s ULT_C
- **占位符：%s %s %s %d %d %.3f %s %.3f**
- 原文：cast 开始 item=%s class=%s 可破坏=%s 上限=%d 损耗=%d costFactor=%.3f allowBreak=%s ULT_COST=%.3f
- 译文：

### `ui.UltimateManager.232.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:232`
- 说明：源码行：+ " · 耐久 -" + durability + " · 冷却 " + cooldown + " 秒")
- 原文： · 耐久 -
- 译文：

### `ui.UltimateManager.232.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:232`
- 说明：源码行：+ " · 耐久 -" + durability + " · 冷却 " + cooldown + " 秒")
- 原文： · 冷却 
- 译文：

### `ui.UltimateManager.244.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:244`
- 说明：源码行：return "跟随光柱 ×1 · " + seconds + " 秒 · 半径 "
- 原文：跟随光柱 ×1 · 
- 译文：

### `ui.UltimateManager.244.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:244`
- 说明：源码行：return "跟随光柱 ×1 · " + seconds + " 秒 · 半径 "
- 原文： 秒 · 半径 
- 译文：

### `ui.UltimateManager.247.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:247`
- 说明：源码行：return UltimateNumbers.pillarCount(bow) + " 道光柱 · " + seconds + " 秒 · 每道半径 "
- 原文： 道光柱 · 
- 译文：

### `ui.UltimateManager.247.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:247`
- 说明：源码行：return UltimateNumbers.pillarCount(bow) + " 道光柱 · " + seconds + " 秒 · 每道半径 "
- 原文： 秒 · 每道半径 
- 译文：

### `ui.UltimateManager.252.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:252`
- 说明：源码行：return "霜狱领域 · " + seconds + " 秒 · 半径 "
- 原文：霜狱领域 · 
- 译文：

### `ui.UltimateManager.253.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:253`
- 说明：源码行：+ (int) Math.round(UltimateNumbers.funnelRange(false) * 1.6D) + " 格" + "（抹除 AI）"
- 原文： 格
- 译文：

### `ui.UltimateManager.253.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:253`
- 说明：源码行：+ (int) Math.round(UltimateNumbers.funnelRange(false) * 1.6D) + " 格" + "（抹除 AI）"
- 原文：（抹除 AI）
- 译文：

### `ui.UltimateManager.255.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:255`
- 说明：源码行：return UltimateNumbers.funnelCount(stage) + " 门浮游炮 · " + seconds + " 秒 · 射程 "
- 原文： 门浮游炮 · 
- 译文：

### `ui.UltimateManager.255.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:255`
- 说明：源码行：return UltimateNumbers.funnelCount(stage) + " 门浮游炮 · " + seconds + " 秒 · 射程 "
- 原文： 秒 · 射程 
- 译文：

### `ui.UltimateManager.258.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:258`
- 说明：源码行：return "单次爆发 · 伤害 ×" + String.format(Locale.ROOT, "%.1f",
- 原文：单次爆发 · 伤害 ×
- 译文：

### `ui.UltimateManager.428.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:428`
- 说明：源码行：return seconds > 0 ? String.format(Locale.ROOT, "%d 秒", seconds) : "就绪";
- **占位符：%d**
- 原文：%d 秒
- 译文：

### `ui.UltimateManager.428.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:428`
- 说明：源码行：return seconds > 0 ? String.format(Locale.ROOT, "%d 秒", seconds) : "就绪";
- 原文：就绪
- 译文：

### `ui.UltimateManager.440.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/evolution/UltimateManager.java:440`
- 说明：源码行：return Component.literal("大招「" + name(persona, bow) + "」按 " + key + " · " + cool
- 原文：」按 
- 译文：

### `ui.HumanityItem.121.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/item/HumanityItem.java:121`
- 说明：源码行：player.displayClientMessage(Component.literal("你确定要将这份决心与意志赋予眼前的存在吗？")
- 原文：你确定要将这份决心与意志赋予眼前的存在吗？
- 译文：

### `ui.LifeFragmentItem.83.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/item/LifeFragmentItem.java:83`
- 说明：源码行：serverPlayer.displayClientMessage(Component.literal("残片在铁砧上复原了——「人性」没有被消耗")
- 原文：残片在铁砧上复原了——「人性」没有被消耗
- 译文：

### `ui.LifeDialogues.111.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:111`
- 说明：源码行："哈？刚醒就看见你这么个弱鸡握着我？杂鱼就是杂鱼，别拖我后腿啊！",
- 原文：哈？刚醒就看见你这么个弱鸡握着我？杂鱼就是杂鱼，别拖我后腿啊！
- 译文：

### `ui.LifeDialogues.112.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:112`
- 说明：源码行："谁、谁要认你这种连走位都不会的家伙当主人啊！只是暂时借你手用用而已，杂鱼～");
- 原文：谁、谁要认你这种连走位都不会的家伙当主人啊！只是暂时借你手用用而已，杂鱼～
- 译文：

### `ui.LifeDialogues.114.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:114`
- 说明：源码行："噗，就砍个小怪还差点挥空，杂鱼的准头真是让人没眼看呢～",
- 原文：噗，就砍个小怪还差点挥空，杂鱼的准头真是让人没眼看呢～
- 译文：

### `ui.LifeDialogues.115.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:115`
- 说明：源码行："喂，这一下全靠我帮你带偏了角度吧？连这都打不中，杂鱼～",
- 原文：喂，这一下全靠我帮你带偏了角度吧？连这都打不中，杂鱼～
- 译文：

### `ui.LifeDialogues.116.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:116`
- 说明：源码行："才干掉一只就喘成这样？你这家伙的体力槽是不是只有半格啊？");
- 原文：才干掉一只就喘成这样？你这家伙的体力槽是不是只有半格啊？
- 译文：

### `ui.LifeDialogues.118.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:118`
- 说明：源码行："喂！往哪儿砍呢杂鱼，怪在你左手边啊，眼神不好就去配副眼镜！",
- 原文：喂！往哪儿砍呢杂鱼，怪在你左手边啊，眼神不好就去配副眼镜！
- 译文：

### `ui.LifeDialogues.119.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:119`
- 说明：源码行："躲什么躲呀，胆小鬼！就这点胆量还敢出来刷怪？",
- 原文：躲什么躲呀，胆小鬼！就这点胆量还敢出来刷怪？
- 译文：

### `ui.LifeDialogues.120.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:120`
- 说明：源码行："真是拿你没办法……站稳了杂鱼，别一碰就碎！");
- 原文：真是拿你没办法……站稳了杂鱼，别一碰就碎！
- 译文：

### `ui.LifeDialogues.122.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:122`
- 说明：源码行："喂，杂鱼，你就打算像根木头桩子一样在这儿挂机到天亮吗？",
- 原文：喂，杂鱼，你就打算像根木头桩子一样在这儿挂机到天亮吗？
- 译文：

### `ui.LifeDialogues.123.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:123`
- 说明：源码行："好无聊啊～你这家伙除了发呆还会干嘛？赶紧找点事做，懒鬼！",
- 原文：好无聊啊～你这家伙除了发呆还会干嘛？赶紧找点事做，懒鬼！
- 译文：

### `ui.LifeDialogues.124.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:124`
- 说明：源码行："看什么看！再盯着我看就把你眼睛戳瞎哦，变态杂鱼！");
- 原文：看什么看！再盯着我看就把你眼睛戳瞎哦，变态杂鱼！
- 译文：

### `ui.LifeDialogues.126.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:126`
- 说明：源码行："喂，走快点啊，慢吞吞的跟只背着壳的乌龟一样！",
- 原文：喂，走快点啊，慢吞吞的跟只背着壳的乌龟一样！
- 译文：

### `ui.LifeDialogues.127.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:127`
- 说明：源码行："你背包里塞的都是些什么破烂啊？沉死我了，杂鱼不会整理箱子吗？",
- 原文：你背包里塞的都是些什么破烂啊？沉死我了，杂鱼不会整理箱子吗？
- 译文：

### `ui.LifeDialogues.128.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:128`
- 说明：源码行："啧，跟在你这种家伙身边，我的品味都要直线下降了。");
- 原文：啧，跟在你这种家伙身边，我的品味都要直线下降了。
- 译文：

### `ui.LifeDialogues.130.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:130`
- 说明：源码行："噗哈哈！连路边吃草的牛都砍，杂鱼原来只敢欺负不会还手的生物呀～",
- 原文：噗哈哈！连路边吃草的牛都砍，杂鱼原来只敢欺负不会还手的生物呀～
- 译文：

### `ui.LifeDialogues.131.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:131`
- 说明：源码行："喂！手滑也要有个限度吧，你这家伙的准星是拿脚瞄的吗？",
- 原文：喂！手滑也要有个限度吧，你这家伙的准星是拿脚瞄的吗？
- 译文：

### `ui.LifeDialogues.132.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:132`
- 说明：源码行："真丢人，连敌我都分不清，你到底行不行啊杂鱼？");
- 原文：真丢人，连敌我都分不清，你到底行不行啊杂鱼？
- 译文：

### `ui.LifeDialogues.134.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:134`
- 说明：源码行："才区区 %s 个就沾沾自喜了？杂鱼的眼界也就这么点大啦～",
- **占位符：%s**
- 原文：才区区 %s 个就沾沾自喜了？杂鱼的眼界也就这么点大啦～
- 译文：

### `ui.LifeDialogues.135.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:135`
- 说明：源码行："变强了？别往自己脸上贴金了，明明全都是本小姐在前面硬带飞！");
- 原文：变强了？别往自己脸上贴金了，明明全都是本小姐在前面硬带飞！
- 译文：

### `ui.LifeDialogues.137.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:137`
- 说明：源码行："哈？%s？就凭你这三脚猫功夫也敢凑上去？等下哭鼻子我可不管你！",
- **占位符：%s**
- 原文：哈？%s？就凭你这三脚猫功夫也敢凑上去？等下哭鼻子我可不管你！
- 译文：

### `ui.LifeDialogues.138.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:138`
- 说明：源码行："居然没死在 %s 手里……算你这家伙狗屎运好，下次可没这么走运了！");
- **占位符：%s**
- 原文：居然没死在 %s 手里……算你这家伙狗屎运好，下次可没这么走运了！
- 译文：

### `ui.LifeDialogues.140.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:140`
- 说明：源码行："哦豁，终于想起箱子底还有我啦？我还以为杂鱼早被苦力怕炸得删档了呢～",
- 原文：哦豁，终于想起箱子底还有我啦？我还以为杂鱼早被苦力怕炸得删档了呢～
- 译文：

### `ui.LifeDialogues.141.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:141`
- 说明：源码行："丢下我这么久，你这家伙的记性跟金鱼有得一拼啊！",
- 原文：丢下我这么久，你这家伙的记性跟金鱼有得一拼啊！
- 译文：

### `ui.LifeDialogues.142.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:142`
- 说明：源码行："拿开你的脏手，突然凑这么近干嘛，恶心死了！");
- 原文：拿开你的脏手，突然凑这么近干嘛，恶心死了！
- 译文：

### `ui.LifeDialogues.144.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:144`
- 说明：源码行："喂，那边那个路人甲！别拿你的脏手碰我，快撒手！",
- 原文：喂，那边那个路人甲！别拿你的脏手碰我，快撒手！
- 译文：

### `ui.LifeDialogues.145.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:145`
- 说明：源码行："你谁啊？握姿难看死了，赶紧把我扔回去，杂鱼二号！",
- 原文：你谁啊？握姿难看死了，赶紧把我扔回去，杂鱼二号！
- 译文：

### `ui.LifeDialogues.146.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:146`
- 说明：源码行："再不放开我可要划烂你的手掌了，我可不给陌生人打工！");
- 原文：再不放开我可要划烂你的手掌了，我可不给陌生人打工！
- 译文：

### `ui.LifeDialogues.148.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:148`
- 说明：源码行："啧，大笨蛋！走位这么烂还要本小姐替你擦屁股，欠我一条命啊杂鱼！",
- 原文：啧，大笨蛋！走位这么烂还要本小姐替你擦屁股，欠我一条命啊杂鱼！
- 译文：

### `ui.LifeDialogues.149.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:149`
- 说明：源码行："别自作多情了，我只是不想刚醒就跟着你一起掉进岩浆里而已！");
- 原文：别自作多情了，我只是不想刚醒就跟着你一起掉进岩浆里而已！
- 译文：

### `ui.LifeDialogues.151.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:151`
- 说明：源码行："……切，真是麻烦死了，居然真被你连累到碎掉……别死啊，杂鱼……",
- 原文：……切，真是麻烦死了，居然真被你连累到碎掉……别死啊，杂鱼……
- 译文：

### `ui.LifeDialogues.152.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:152`
- 说明：源码行："喂，你要是敢把我丢在原地不管，我做鬼也不会放过你的！");
- 原文：喂，你要是敢把我丢在原地不管，我做鬼也不会放过你的！
- 译文：

### `ui.LifeDialogues.154.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:154`
- 说明：源码行："三十个？哼，总算有点热身的样子了，别跟不上我的速度啊杂鱼！",
- 原文：三十个？哼，总算有点热身的样子了，别跟不上我的速度啊杂鱼！
- 译文：

### `ui.LifeDialogues.155.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:155`
- 说明：源码行："看好了，接下来由我来主导节奏，你这家伙负责握紧别脱手就行！");
- 原文：看好了，接下来由我来主导节奏，你这家伙负责握紧别脱手就行！
- 译文：

### `ui.LifeDialogues.157.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:157`
- 说明：源码行："太慢了太慢了！左边还有，杂鱼的手速就这？",
- 原文：太慢了太慢了！左边还有，杂鱼的手速就这？
- 译文：

### `ui.LifeDialogues.158.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:158`
- 说明：源码行："继续挥啊！难道你这就没力气了吗，弱鸡！");
- 原文：继续挥啊！难道你这就没力气了吗，弱鸡！
- 译文：

### `ui.LifeDialogues.160.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:160`
- 说明：源码行："噗，这就喘成风箱啦？持久力真差劲呢，杂鱼～",
- 原文：噗，这就喘成风箱啦？持久力真差劲呢，杂鱼～
- 译文：

### `ui.LifeDialogues.161.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:161`
- 说明：源码行："手都在抖了，真没用。行了，先躲在角落里喘口气吧！");
- 原文：手都在抖了，真没用。行了，先躲在角落里喘口气吧！
- 译文：

### `ui.LifeDialogues.163.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:163`
- 说明：源码行："快睡吧杂鱼，夜里出去乱晃只会给僵尸送菜！",
- 原文：快睡吧杂鱼，夜里出去乱晃只会给僵尸送菜！
- 译文：

### `ui.LifeDialogues.164.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:164`
- 说明：源码行："闭眼睡觉！别在床上翻来覆去的，吵死了！");
- 原文：闭眼睡觉！别在床上翻来覆去的，吵死了！
- 译文：

### `ui.LifeDialogues.166.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:166`
- 说明：源码行："噗，打不过怪改行当渔夫啦？……喂，浮标沉了，发什么呆呢笨蛋！",
- 原文：噗，打不过怪改行当渔夫啦？……喂，浮标沉了，发什么呆呢笨蛋！
- 译文：

### `ui.LifeDialogues.167.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:167`
- 说明：源码行："真亏你能坐得住，这要是钓上来一只破皮靴我可要笑你一整天！");
- 原文：真亏你能坐得住，这要是钓上来一只破皮靴我可要笑你一整天！
- 译文：

### `ui.LifeDialogues.169.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:169`
- 说明：源码行："痛死了！你拿铁锤砸的时候没长眼睛吗，杂鱼！",
- 原文：痛死了！你拿铁锤砸的时候没长眼睛吗，杂鱼！
- 译文：

### `ui.LifeDialogues.170.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:170`
- 说明：源码行："手艺真粗糙，敲得我浑身发麻……勉强算能用吧！");
- 原文：手艺真粗糙，敲得我浑身发麻……勉强算能用吧！
- 译文：

### `ui.LifeDialogues.172.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:172`
- 说明：源码行："可恶……全怪你太不会爱惜武器了！喂，快把我捡起来啊！",
- 原文：可恶……全怪你太不会爱惜武器了！喂，快把我捡起来啊！
- 译文：

### `ui.LifeDialogues.173.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:173`
- 说明：源码行："不准把我丢在这儿不管……你这家伙要是敢跑我就咬死你！");
- 原文：不准把我丢在这儿不管……你这家伙要是敢跑我就咬死你！
- 译文：

### `ui.LifeDialogues.175.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:175`
- 说明：源码行："哼，还算你有点良心，没真把本小姐丢在荒郊野外。",
- 原文：哼，还算你有点良心，没真把本小姐丢在荒郊野外。
- 译文：

### `ui.LifeDialogues.176.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:176`
- 说明：源码行："拼回来了？下次再敢把我用碎，看我怎么收拾你，杂鱼！");
- 原文：拼回来了？下次再敢把我用碎，看我怎么收拾你，杂鱼！
- 译文：

### `ui.LifeDialogues.178.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:178`
- 说明：源码行："热死了！你这家伙眼睛往哪儿看呢，脚底下全是岩浆，掉下去可没人捞你！",
- 原文：热死了！你这家伙眼睛往哪儿看呢，脚底下全是岩浆，掉下去可没人捞你！
- 译文：

### `ui.LifeDialogues.179.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:179`
- 说明：源码行："这破地方呛死人了……喂，拿稳我，别被恶魂一炮轰飞了，弱鸡！");
- 原文：这破地方呛死人了……喂，拿稳我，别被恶魂一炮轰飞了，弱鸡！
- 译文：

### `ui.LifeDialogues.181.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:181`
- 说明：源码行："黑漆漆的真让人火大！喂，不准乱看那些长腿黑影，招惹了它们你自己顶着！",
- 原文：黑漆漆的真让人火大！喂，不准乱看那些长腿黑影，招惹了它们你自己顶着！
- 译文：

### `ui.LifeDialogues.182.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:182`
- 说明：源码行："……看路啊杂鱼！往虚空里踩一脚咱们俩就一起完蛋了！");
- 原文：……看路啊杂鱼！往虚空里踩一脚咱们俩就一起完蛋了！
- 译文：

### `ui.LifeDialogues.184.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:184`
- 说明：源码行："居然把 %s 磨死了……哼，纯属运气好罢了，少在那里得意洋洋的！");
- **占位符：%s**
- 原文：居然把 %s 磨死了……哼，纯属运气好罢了，少在那里得意洋洋的！
- 译文：

### `ui.LifeDialogues.186.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:186`
- 说明：源码行："切，连 %s 都被你混过去了，真让人不爽……不过勉强算你及格吧！");
- **占位符：%s**
- 原文：切，连 %s 都被你混过去了，真让人不爽……不过勉强算你及格吧！
- 译文：

### `ui.LifeDialogues.188.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:188`
- 说明：源码行："「%s」？杂鱼的眼光也就一般般吧，凑合着用咯。",
- **占位符：%s**
- 原文：「%s」？杂鱼的眼光也就一般般吧，凑合着用咯。
- 译文：

### `ui.LifeDialogues.189.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:189`
- 说明：源码行："力量涨了点……可别以为这样你就能驾驭得了我了，笨蛋！");
- 原文：力量涨了点……可别以为这样你就能驾驭得了我了，笨蛋！
- 译文：

### `ui.LifeDialogues.191.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:191`
- 说明：源码行："睁大你的狗眼看好了，杂鱼！这招「%s」可不是你能随便见识到的！",
- **占位符：%s**
- 原文：睁大你的狗眼看好了，杂鱼！这招「%s」可不是你能随便见识到的！
- 译文：

### `ui.LifeDialogues.192.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:192`
- 说明：源码行："退后点别被余波震飞了！「%s」，接招吧！");
- **占位符：%s**
- 原文：退后点别被余波震飞了！「%s」，接招吧！
- 译文：

### `ui.LifeDialogues.194.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:194`
- 说明：源码行："……切，连「人性」这种稀有玩意儿都舍得往我身上砸？算你这家伙有点魄力，勉强认可你一点点吧！",
- 原文：……切，连「人性」这种稀有玩意儿都舍得往我身上砸？算你这家伙有点魄力，勉强认可你一点点吧！
- 译文：

### `ui.LifeDialogues.195.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:195`
- 说明：源码行："别以为拿这种东西收买我，我就会对你客气了！……不过，路还长着，本小姐就陪你走一遭好了。");
- 原文：别以为拿这种东西收买我，我就会对你客气了！……不过，路还长着，本小姐就陪你走一遭好了。
- 译文：

### `ui.LifeDialogues.197.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:197`
- 说明：源码行："哼，那把破铜烂铁也就数值高点而已，杂鱼喜欢用就拿去用呗，我才不稀罕！",
- 原文：哼，那把破铜烂铁也就数值高点而已，杂鱼喜欢用就拿去用呗，我才不稀罕！
- 译文：

### `ui.LifeDialogues.198.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:198`
- 说明：源码行："暂时让它出出风头罢了，等我升满级看我不把它按在地上摩擦！");
- 原文：暂时让它出出风头罢了，等我升满级看我不把它按在地上摩擦！
- 译文：

### `ui.LifeDialogues.200.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:200`
- 说明：源码行："喂，杂鱼，我有新词条可以选了%s！赶紧打开面板，别磨磨蹭蹭的！",
- **占位符：%s**
- 原文：喂，杂鱼，我有新词条可以选了%s！赶紧打开面板，别磨磨蹭蹭的！
- 译文：

### `ui.LifeDialogues.201.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:201`
- 说明：源码行："还有 %s 次重掷机会，睁大眼睛好好挑，选废了唯你是问！");
- **占位符：%s**
- 原文：还有 %s 次重掷机会，睁大眼睛好好挑，选废了唯你是问！
- 译文：

### `ui.LifeDialogues.203.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:203`
- 说明：源码行："「%s」——都给我闪开！杂鱼在旁边看戏就行了！",
- **占位符：%s**
- 原文：「%s」——都给我闪开！杂鱼在旁边看戏就行了！
- 译文：

### `ui.LifeDialogues.204.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:204`
- 说明：源码行："通通化作经验球吧！「%s」，本小姐才是最强的！");
- **占位符：%s**
- 原文：通通化作经验球吧！「%s」，本小姐才是最强的！
- 译文：

### `ui.LifeDialogues.206.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:206`
- 说明：源码行："哈？你居然敢按丢弃键把我扔出来？！气死我了，我偏要飞回来黏死你，杂鱼！",
- 原文：哈？你居然敢按丢弃键把我扔出来？！气死我了，我偏要飞回来黏死你，杂鱼！
- 译文：

### `ui.LifeDialogues.207.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:207`
- 说明：源码行："想甩掉本小姐？门儿都没有！乖乖把我握好！");
- 原文：想甩掉本小姐？门儿都没有！乖乖把我握好！
- 译文：

### `ui.LifeDialogues.209.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:209`
- 说明：源码行："走个路都能把我弄丢，你这家伙的脑子是方块的吗？真让人操心！",
- 原文：走个路都能把我弄丢，你这家伙的脑子是方块的吗？真让人操心！
- 译文：

### `ui.LifeDialogues.210.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:210`
- 说明：源码行："我才没有迷路呢！只是顺着风飞回来顺便教训你一下而已！");
- 原文：我才没有迷路呢！只是顺着风飞回来顺便教训你一下而已！
- 译文：

### `ui.LifeDialogues.212.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:212`
- 说明：源码行："被人顺手牵羊都不知道，你这个大笨蛋！害我费了好大劲才挣脱回来！",
- 原文：被人顺手牵羊都不知道，你这个大笨蛋！害我费了好大劲才挣脱回来！
- 译文：

### `ui.LifeDialogues.213.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:213`
- 说明：源码行："那家伙的手臭死了！下次再敢让我被别人摸到，我就罢工！");
- 原文：那家伙的手臭死了！下次再敢让我被别人摸到，我就罢工！
- 译文：

### `ui.LifeDialogues.214.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:214`
- 说明：源码行：TIP_KILLS_LOW.put(LifePersona.TAUNT, "才杀了 %s 个而已，离真正的高手还差得远呢，杂鱼！");
- **占位符：%s**
- 原文：才杀了 %s 个而已，离真正的高手还差得远呢，杂鱼！
- 译文：

### `ui.LifeDialogues.215.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:215`
- 说明：源码行：TIP_NEXT_LOW.put(LifePersona.TAUNT, "还差 %s 个才肯升级，你这刷怪效率也太慢了吧（当前 +%s%%）。");
- **占位符：%s %s %%**
- 原文：还差 %s 个才肯升级，你这刷怪效率也太慢了吧（当前 +%s%%）。
- 译文：

### `ui.LifeDialogues.216.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:216`
- 说明：源码行：TIP_MAX_LOW.put(LifePersona.TAUNT, "总算练满了……哼，全靠本小姐带飞，还不快感谢我？（+%s%%）");
- **占位符：%s %%**
- 原文：总算练满了……哼，全靠本小姐带飞，还不快感谢我？（+%s%%）
- 译文：

### `ui.LifeDialogues.218.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:218`
- 说明：源码行："……唔，终于能和你好好说话了。别误会，本小姐只是勉强承认你是我……我的主、主人而已！",
- 原文：……唔，终于能和你好好说话了。别误会，本小姐只是勉强承认你是我……我的主、主人而已！
- 译文：

### `ui.LifeDialogues.219.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:219`
- 说明：源码行："以后不准再随随便便受伤了，听见没有？主、主人……呜，这称呼好肉麻，不许笑！");
- 原文：以后不准再随随便便受伤了，听见没有？主、主人……呜，这称呼好肉麻，不许笑！
- 译文：

### `ui.LifeDialogues.221.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:221`
- 说明：源码行："干得漂亮！……咳，我是说，有我在你手里，这种程度不是理所当然的嘛！",
- 原文：干得漂亮！……咳，我是说，有我在你手里，这种程度不是理所当然的嘛！
- 译文：

### `ui.LifeDialogues.222.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:222`
- 说明：源码行："刚刚那一下配合得真不错呢，主、主人……哎呀，我什么都没说！",
- 原文：刚刚那一下配合得真不错呢，主、主人……哎呀，我什么都没说！
- 译文：

### `ui.LifeDialogues.223.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:223`
- 说明：源码行："没被怪蹭到吧？要是敢掉血的话，我可要生气的哦！");
- 原文：没被怪蹭到吧？要是敢掉血的话，我可要生气的哦！
- 译文：

### `ui.LifeDialogues.225.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:225`
- 说明：源码行："主、主人小心左边！……切，我才不是担心你，只是怕你死了没人擦我！",
- 原文：主、主人小心左边！……切，我才不是担心你，只是怕你死了没人擦我！
- 译文：

### `ui.LifeDialogues.226.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:226`
- 说明：源码行："别怕，尽管往前冲吧，背后交给我……呃，侧翼也交给我就是了！",
- 原文：别怕，尽管往前冲吧，背后交给我……呃，侧翼也交给我就是了！
- 译文：

### `ui.LifeDialogues.227.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:227`
- 说明：源码行："握紧我啊，亲、亲爱的……呜哇！刚才那句不算，咬到舌头了！");
- 原文：握紧我啊，亲、亲爱的……呜哇！刚才那句不算，咬到舌头了！
- 译文：

### `ui.LifeDialogues.229.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:229`
- 说明：源码行："站着发呆干嘛呀……你要是累了，我陪你多歇一会儿也不是不行啦。",
- 原文：站着发呆干嘛呀……你要是累了，我陪你多歇一会儿也不是不行啦。
- 译文：

### `ui.LifeDialogues.230.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:230`
- 说明：源码行："那个……主、主人，能不能用袖子轻轻擦擦我？就像平时那样……",
- 原文：那个……主、主人，能不能用袖子轻轻擦擦我？就像平时那样……
- 译文：

### `ui.LifeDialogues.231.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:231`
- 说明：源码行："干嘛一直温柔地看着我啊，笨蛋……脸、脸都要烧起来了啦！");
- 原文：干嘛一直温柔地看着我啊，笨蛋……脸、脸都要烧起来了啦！
- 译文：

### `ui.LifeDialogues.233.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:233`
- 说明：源码行："走慢点嘛，主、主人……我想多在你手心里待一会儿，不行吗？",
- 原文：走慢点嘛，主、主人……我想多在你手心里待一会儿，不行吗？
- 译文：

### `ui.LifeDialogues.234.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:234`
- 说明：源码行："亲爱的——……唔！！快忘掉快忘掉，刚才风太大你绝对听错了！",
- 原文：亲爱的——……唔！！快忘掉快忘掉，刚才风太大你绝对听错了！
- 译文：

### `ui.LifeDialogues.235.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:235`
- 说明：源码行："背包要是重了就歇歇，别老是自己一个人硬撑着跑图啊，笨蛋。");
- 原文：背包要是重了就歇歇，别老是自己一个人硬撑着跑图啊，笨蛋。
- 译文：

### `ui.LifeDialogues.237.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:237`
- 说明：源码行："哎呀，手滑砍到小牛啦？算了算了，主、主人肯定不是故意的，我原谅你了！",
- 原文：哎呀，手滑砍到小牛啦？算了算了，主、主人肯定不是故意的，我原谅你了！
- 译文：

### `ui.LifeDialogues.238.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:238`
- 说明：源码行："下回看准点再挥手嘛，万一误伤到村民还得花绿宝石赔罪呢。",
- 原文：下回看准点再挥手嘛，万一误伤到村民还得花绿宝石赔罪呢。
- 译文：

### `ui.LifeDialogues.239.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:239`
- 说明：源码行："……行啦，别一脸内疚的，不就是一只羊嘛，我不会笑话你的。");
- 原文：……行啦，别一脸内疚的，不就是一只羊嘛，我不会笑话你的。
- 译文：

### `ui.LifeDialogues.241.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:241`
- 说明：源码行："已经第 %s 个了……能和主人一起走到这里，其实、其实还挺开心的。",
- **占位符：%s**
- 原文：已经第 %s 个了……能和主人一起走到这里，其实、其实还挺开心的。
- 译文：

### `ui.LifeDialogues.242.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:242`
- 说明：源码行："你变得越来越可靠了呢，亲、亲爱的……哎呀不准盯着我看！");
- 原文：你变得越来越可靠了呢，亲、亲爱的……哎呀不准盯着我看！
- 译文：

### `ui.LifeDialogues.244.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:244`
- 说明：源码行："是 %s 啊……听好了，主、主人，绝对不准勉强自己，有危险我就立刻挡在前面！",
- **占位符：%s**
- 原文：是 %s 啊……听好了，主、主人，绝对不准勉强自己，有危险我就立刻挡在前面！
- 译文：

### `ui.LifeDialogues.245.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:245`
- 说明：源码行："真的赢了 %s 呢……太好了，你没受伤吧？快让我看看血条！");
- **占位符：%s**
- 原文：真的赢了 %s 呢……太好了，你没受伤吧？快让我看看血条！
- 译文：

### `ui.LifeDialogues.247.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:247`
- 说明：源码行："……大笨蛋！这么久都不来看我，我还以为你把我忘在箱子里了，好委屈的……",
- 原文：……大笨蛋！这么久都不来看我，我还以为你把我忘在箱子里了，好委屈的……
- 译文：

### `ui.LifeDialogues.248.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:248`
- 说明：源码行："一点都没有想你！才怪……主、主人，下次不准离开这么久了，好不好？",
- 原文：一点都没有想你！才怪……主、主人，下次不准离开这么久了，好不好？
- 译文：

### `ui.LifeDialogues.249.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:249`
- 说明：源码行："就、就让你多握一会儿吧……谁让本小姐这么大度呢，亲爱的。");
- 原文：就、就让你多握一会儿吧……谁让本小姐这么大度呢，亲爱的。
- 译文：

### `ui.LifeDialogues.251.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:251`
- 说明：源码行："快放开！我的手心里只能有我家主人一个人的温度，不准你碰！",
- 原文：快放开！我的手心里只能有我家主人一个人的温度，不准你碰！
- 译文：

### `ui.LifeDialogues.252.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:252`
- 说明：源码行："别拿你的脏手摸我，我可是有主人的武器了，快还回去！",
- 原文：别拿你的脏手摸我，我可是有主人的武器了，快还回去！
- 译文：

### `ui.LifeDialogues.253.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:253`
- 说明：源码行："再不撒手我真的要发火了！我要回到亲……回到他身边去！");
- 原文：再不撒手我真的要发火了！我要回到亲……回到他身边去！
- 译文：

### `ui.LifeDialogues.255.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:255`
- 说明：源码行："……呜，好痛！但只要主、主人没事就好……不许说谢谢，怪让人害羞的！",
- 原文：……呜，好痛！但只要主、主人没事就好……不许说谢谢，怪让人害羞的！
- 译文：

### `ui.LifeDialogues.256.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:256`
- 说明：源码行："吓死我了，刚才差点没赶上……下次再这么大意，本小姐可要罚你了！");
- 原文：吓死我了，刚才差点没赶上……下次再这么大意，本小姐可要罚你了！
- 译文：

### `ui.LifeDialogues.258.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:258`
- 说明：源码行："……太好了，你活下来了……对不起，主人，不能再陪你……一定要来拼好我啊……",
- 原文：……太好了，你活下来了……对不起，主人，不能再陪你……一定要来拼好我啊……
- 译文：

### `ui.LifeDialogues.259.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:259`
- 说明：源码行："不准哭啊，大笨蛋……只是碎一下而已，本小姐在铁砧那儿等你……亲爱的……");
- 原文：不准哭啊，大笨蛋……只是碎一下而已，本小姐在铁砧那儿等你……亲爱的……
- 译文：

### `ui.LifeDialogues.261.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:261`
- 说明：源码行："三十个了！主、主人，咱俩的呼吸完全同步了呢……一口气冲过去吧！",
- 原文：三十个了！主、主人，咱俩的呼吸完全同步了呢……一口气冲过去吧！
- 译文：

### `ui.LifeDialogues.262.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:262`
- 说明：源码行："哼，既然你这么拼命，本小姐也只好拿出全部实力陪你疯一把啦！");
- 原文：哼，既然你这么拼命，本小姐也只好拿出全部实力陪你疯一把啦！
- 译文：

### `ui.LifeDialogues.264.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:264`
- 说明：源码行："好厉害……主人现在帅呆了！左边还有，我配合你！",
- 原文：好厉害……主人现在帅呆了！左边还有，我配合你！
- 译文：

### `ui.LifeDialogues.265.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:265`
- 说明：源码行："别停下，亲、亲爱的，有我在你绝对不会受伤的！");
- 原文：别停下，亲、亲爱的，有我在你绝对不会受伤的！
- 译文：

### `ui.LifeDialogues.267.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:267`
- 说明：源码行："……呼，结束啦？刚、刚才的主人真的很有魅力呢，只准我一个人看哦！",
- 原文：……呼，结束啦？刚、刚才的主人真的很有魅力呢，只准我一个人看哦！
- 译文：

### `ui.LifeDialogues.268.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:268`
- 说明：源码行："累坏了吧？快把火把插好歇一会儿，我帮你盯着四周的怪物。");
- 原文：累坏了吧？快把火把插好歇一会儿，我帮你盯着四周的怪物。
- 译文：

### `ui.LifeDialogues.270.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:270`
- 说明：源码行："晚安啦，主、主人……今晚我会乖乖守在床头的，做个好梦哦。",
- 原文：晚安啦，主、主人……今晚我会乖乖守在床头的，做个好梦哦。
- 译文：

### `ui.LifeDialogues.271.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:271`
- 说明：源码行："快闭眼睡觉！不准踢被子，也不准把本小姐压在枕头底下！");
- 原文：快闭眼睡觉！不准踢被子，也不准把本小姐压在枕头底下！
- 译文：

### `ui.LifeDialogues.273.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:273`
- 说明：源码行："和主人一起在河边吹风钓鱼，其实……还挺惬意的嘛。哎呀，浮标动了，快拉！",
- 原文：和主人一起在河边吹风钓鱼，其实……还挺惬意的嘛。哎呀，浮标动了，快拉！
- 译文：

### `ui.LifeDialogues.274.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:274`
- 说明：源码行："哼，我帮你盯着水面呢，要是钓上来宝贝，记得夸夸我啊，亲、亲爱的！");
- 原文：哼，我帮你盯着水面呢，要是钓上来宝贝，记得夸夸我啊，亲、亲爱的！
- 译文：

### `ui.LifeDialogues.276.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:276`
- 说明：源码行："敲得真仔细呢……谢、谢谢主人这么用心地修好我，浑身都暖洋洋的。",
- 原文：敲得真仔细呢……谢、谢谢主人这么用心地修好我，浑身都暖洋洋的。
- 译文：

### `ui.LifeDialogues.277.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:277`
- 说明：源码行："呜……虽然锤子砸下来有点疼，但一想到是主人在修我，就一点也不难受了。");
- 原文：呜……虽然锤子砸下来有点疼，但一想到是主人在修我，就一点也不难受了。
- 译文：

### `ui.LifeDialogues.279.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:279`
- 说明：源码行："……对不起，主人，还是撑不住断掉了……千万别把我丢下，好不好？",
- 原文：……对不起，主人，还是撑不住断掉了……千万别把我丢下，好不好？
- 译文：

### `ui.LifeDialogues.280.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:280`
- 说明：源码行："地上好冷啊……亲爱的，快把我捡回包里，带我回家……");
- 原文：地上好冷啊……亲爱的，快把我捡回包里，带我回家……
- 译文：

### `ui.LifeDialogues.282.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:282`
- 说明：源码行："我回来啦，主、主人……就知道你绝对不会舍得抛下我的，笨蛋！",
- 原文：我回来啦，主、主人……就知道你绝对不会舍得抛下我的，笨蛋！
- 译文：

### `ui.LifeDialogues.283.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:283`
- 说明：源码行："重新被你握在手里的感觉真好……这次，我再也不会离开你了，亲爱的。");
- 原文：重新被你握在手里的感觉真好……这次，我再也不会离开你了，亲爱的。
- 译文：

### `ui.LifeDialogues.285.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:285`
- 说明：源码行："好热呀……主、主人快抓紧我，岩浆海太危险了，一步都不准离开我身边！",
- 原文：好热呀……主、主人快抓紧我，岩浆海太危险了，一步都不准离开我身边！
- 译文：

### `ui.LifeDialogues.286.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:286`
- 说明：源码行："有火焰弹飞过来就交给我劈开，主人只管安心往前走就好！");
- 原文：有火焰弹飞过来就交给我劈开，主人只管安心往前走就好！
- 译文：

### `ui.LifeDialogues.288.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:288`
- 说明：源码行："这黑漆漆的地方怪吓人的……主、主人，我能靠你再近一点吗？就一点点！",
- 原文：这黑漆漆的地方怪吓人的……主、主人，我能靠你再近一点吗？就一点点！
- 译文：

### `ui.LifeDialogues.289.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:289`
- 说明：源码行："看着脚下的路啊，亲爱的，要是敢掉进虚空里，我可就陪你一起跳下去了！");
- 原文：看着脚下的路啊，亲爱的，要是敢掉进虚空里，我可就陪你一起跳下去了！
- 译文：

### `ui.LifeDialogues.291.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:291`
- 说明：源码行："连 %s 都打败了……主、主人真的好厉害，不愧是我看中的人！");
- **占位符：%s**
- 原文：连 %s 都打败了……主、主人真的好厉害，不愧是我看中的人！
- 译文：

### `ui.LifeDialogues.293.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:293`
- 说明：源码行："屠龙成功啦！……唔，刚才太激动差点抱住你的手了，主人表现得太棒了！");
- 原文：屠龙成功啦！……唔，刚才太激动差点抱住你的手了，主人表现得太棒了！
- 译文：

### `ui.LifeDialogues.295.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:295`
- 说明：源码行："「%s」？主、主人挑的招式我超喜欢的……谢、谢谢你啦，笨蛋。",
- **占位符：%s**
- 原文：「%s」？主、主人挑的招式我超喜欢的……谢、谢谢你啦，笨蛋。
- 译文：

### `ui.LifeDialogues.296.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:296`
- 说明：源码行："我又变强了哦，以后就能更好地保护亲爱的了……呜，又说漏嘴了！");
- 原文：我又变强了哦，以后就能更好地保护亲爱的了……呜，又说漏嘴了！
- 译文：

### `ui.LifeDialogues.298.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:298`
- 说明：源码行："为了主人，本小姐也要全力以赴啦！「%s」，给我破！",
- **占位符：%s**
- 原文：为了主人，本小姐也要全力以赴啦！「%s」，给我破！
- 译文：

### `ui.LifeDialogues.299.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:299`
- 说明：源码行："躲在我身后就好，亲、亲爱的！「%s」，看我把它们统统清光！");
- **占位符：%s**
- 原文：躲在我身后就好，亲、亲爱的！「%s」，看我把它们统统清光！
- 译文：

### `ui.LifeDialogues.301.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:301`
- 说明：源码行："你连「人性」都愿意交给我……真是个大笨蛋。既然这样，往后永恒的岁月，主、主人可不准甩开我的手！",
- 原文：你连「人性」都愿意交给我……真是个大笨蛋。既然这样，往后永恒的岁月，主、主人可不准甩开我的手！
- 译文：

### `ui.LifeDialogues.302.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:302`
- 说明：源码行："……嗯，我收下了，亲爱的。不管生命的意义是什么，只要能一直陪在你身边，就已经是答案了。");
- 原文：……嗯，我收下了，亲爱的。不管生命的意义是什么，只要能一直陪在你身边，就已经是答案了。
- 译文：

### `ui.LifeDialogues.304.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:304`
- 说明：源码行："……唔，那把武器确实能帮上主人大忙。用它吧，本小姐才没有吃醋呢，真的没有！",
- 原文：……唔，那把武器确实能帮上主人大忙。用它吧，本小姐才没有吃醋呢，真的没有！
- 译文：

### `ui.LifeDialogues.305.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:305`
- 说明：源码行："暂时借给它表现一下好了，不过主、主人心里最重要的位置，必须留给我哦！");
- 原文：暂时借给它表现一下好了，不过主、主人心里最重要的位置，必须留给我哦！
- 译文：

### `ui.LifeDialogues.307.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:307`
- 说明：源码行："主、主人，我好像领悟新力量了%s！快打开面板看看嘛，人家好期待你的选择～",
- **占位符：%s**
- 原文：主、主人，我好像领悟新力量了%s！快打开面板看看嘛，人家好期待你的选择～
- 译文：

### `ui.LifeDialogues.308.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:308`
- 说明：源码行："还有 %s 次重掷机会哦，亲爱的慢慢挑，选哪个我都听你的！");
- **占位符：%s**
- 原文：还有 %s 次重掷机会哦，亲爱的慢慢挑，选哪个我都听你的！
- 译文：

### `ui.LifeDialogues.310.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:310`
- 说明：源码行："「%s」——谁都不准伤到我家主人！统统给我退下！",
- **占位符：%s**
- 原文：「%s」——谁都不准伤到我家主人！统统给我退下！
- 译文：

### `ui.LifeDialogues.311.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:311`
- 说明：源码行："看着吧，亲爱的！「%s」，这就是我为了守护你而磨砺出的力量！");
- **占位符：%s**
- 原文：看着吧，亲爱的！「%s」，这就是我为了守护你而磨砺出的力量！
- 译文：

### `ui.LifeDialogues.313.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:313`
- 说明：源码行："呜……主、主人是不是手滑把我丢出来了？吓死我了，还以为你不想要我了呢……",
- 原文：呜……主、主人是不是手滑把我丢出来了？吓死我了，还以为你不想要我了呢……
- 译文：

### `ui.LifeDialogues.314.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:314`
- 说明：源码行："不管被扔到哪里，我都会立刻飞回主人手心里的，所以不准再弄丢我啦！");
- 原文：不管被扔到哪里，我都会立刻飞回主人手心里的，所以不准再弄丢我啦！
- 译文：

### `ui.LifeDialogues.316.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:316`
- 说明：源码行："刚才摔出去的时候好怕再也见不到你了……主、主人没事吧？没有受伤就好！",
- 原文：刚才摔出去的时候好怕再也见不到你了……主、主人没事吧？没有受伤就好！
- 译文：

### `ui.LifeDialogues.317.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:317`
- 说明：源码行："哼，本小姐可是认准你一辈子了，区区一点距离怎么可能把我们分开，亲爱的！");
- 原文：哼，本小姐可是认准你一辈子了，区区一点距离怎么可能把我们分开，亲爱的！
- 译文：

### `ui.LifeDialogues.319.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:319`
- 说明：源码行："刚才那个坏蛋想抢走我，被我狠狠挣脱了！主、主人快握紧我，人家只认你一个人！",
- 原文：刚才那个坏蛋想抢走我，被我狠狠挣脱了！主、主人快握紧我，人家只认你一个人！
- 译文：

### `ui.LifeDialogues.320.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:320`
- 说明：源码行："除了亲爱的以外，谁碰我都觉得好讨厌……终于回到你身边了，真安心。");
- 原文：除了亲爱的以外，谁碰我都觉得好讨厌……终于回到你身边了，真安心。
- 译文：

### `ui.LifeDialogues.321.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:321`
- 说明：源码行：TIP_KILLS_HIGH.put(LifePersona.TAUNT, "不知不觉都陪主人打倒 %s 个敌人了呢……和你并肩作战真好。");
- **占位符：%s**
- 原文：不知不觉都陪主人打倒 %s 个敌人了呢……和你并肩作战真好。
- 译文：

### `ui.LifeDialogues.322.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:322`
- 说明：源码行：TIP_NEXT_HIGH.put(LifePersona.TAUNT, "再解决 %s 个，我就能变得更强、更好地保护主人啦（当前 +%s%%）。");
- **占位符：%s %s %%**
- 原文：再解决 %s 个，我就能变得更强、更好地保护主人啦（当前 +%s%%）。
- 译文：

### `ui.LifeDialogues.323.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:323`
- 说明：源码行：TIP_MAX_HIGH.put(LifePersona.TAUNT, "已经练到巅峰了哦！……嘿嘿，主、主人，快夸夸我嘛（+%s%%）。");
- **占位符：%s %%**
- 原文：已经练到巅峰了哦！……嘿嘿，主、主人，快夸夸我嘛（+%s%%）。
- 译文：

### `ui.LifeDialogues.325.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:325`
- 说明：源码行："哈哈，终于醒过来啦！你好呀伙伴，以后这片方块世界咱们就一起闯荡啦！",
- 原文：哈哈，终于醒过来啦！你好呀伙伴，以后这片方块世界咱们就一起闯荡啦！
- 译文：

### `ui.LifeDialogues.326.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:326`
- 说明：源码行："哇，手感真不错！你好，新搭档，请多指教啦！");
- 原文：哇，手感真不错！你好，新搭档，请多指教啦！
- 译文：

### `ui.LifeDialogues.328.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:328`
- 说明：源码行："漂亮！这一击干脆利落，伙伴身手不错嘛！",
- 原文：漂亮！这一击干脆利落，伙伴身手不错嘛！
- 译文：

### `ui.LifeDialogues.329.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:329`
- 说明：源码行："又放倒一个！咱俩配合得挺合拍的嘛，继续加油！",
- 原文：又放倒一个！咱俩配合得挺合拍的嘛，继续加油！
- 译文：

### `ui.LifeDialogues.330.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:330`
- 说明：源码行："小心点伙伴，别光顾着往前冲，注意看血条哦。");
- 原文：小心点伙伴，别光顾着往前冲，注意看血条哦。
- 译文：

### `ui.LifeDialogues.332.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:332`
- 说明：源码行："别慌别慌，深呼吸，我帮你看着周围的动静呢！",
- 原文：别慌别慌，深呼吸，我帮你看着周围的动静呢！
- 译文：

### `ui.LifeDialogues.333.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:333`
- 说明：源码行："来吧伙伴，一起上！我数一二三——冲呀！",
- 原文：来吧伙伴，一起上！我数一二三——冲呀！
- 译文：

### `ui.LifeDialogues.334.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:334`
- 说明：源码行："左边有动静！伙伴快侧身躲一下！");
- 原文：左边有动静！伙伴快侧身躲一下！
- 译文：

### `ui.LifeDialogues.336.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:336`
- 说明：源码行："伙伴，咱们接下来去哪儿探险呀？下矿挖钻石还是去跑图？",
- 原文：伙伴，咱们接下来去哪儿探险呀？下矿挖钻石还是去跑图？
- 译文：

### `ui.LifeDialogues.337.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:337`
- 说明：源码行："站着吹吹风也挺舒服的，你是在看地图还是在整理背包呀？",
- 原文：站着吹吹风也挺舒服的，你是在看地图还是在整理背包呀？
- 译文：

### `ui.LifeDialogues.338.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:338`
- 说明：源码行："你饱食度还够吗？出门冒险可得带足烤肉和面包呀，伙伴！");
- 原文：你饱食度还够吗？出门冒险可得带足烤肉和面包呀，伙伴！
- 译文：

### `ui.LifeDialogues.340.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:340`
- 说明：源码行："今天的天气真晴朗呀，出门冒险心情都跟着变好了！",
- 原文：今天的天气真晴朗呀，出门冒险心情都跟着变好了！
- 译文：

### `ui.LifeDialogues.341.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:341`
- 说明：源码行："放心赶路吧伙伴，有我在你手里，一般的怪物可近不了身！",
- 原文：放心赶路吧伙伴，有我在你手里，一般的怪物可近不了身！
- 译文：

### `ui.LifeDialogues.342.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:342`
- 说明：源码行："看你今天干劲十足的，我也跟着充满力量啦！");
- 原文：看你今天干劲十足的，我也跟着充满力量啦！
- 译文：

### `ui.LifeDialogues.344.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:344`
- 说明：源码行："哎呀！那只小动物没惹咱们呀，伙伴手下留情嘛。",
- 原文：哎呀！那只小动物没惹咱们呀，伙伴手下留情嘛。
- 译文：

### `ui.LifeDialogues.345.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:345`
- 说明：源码行："哈哈，手滑按太快了吧？下回看准了再挥手哦。",
- 原文：哈哈，手滑按太快了吧？下回看准了再挥手哦。
- 译文：

### `ui.LifeDialogues.346.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:346`
- 说明：源码行："它刚才还在低头吃草呢……咱们还是专心找敌对生物吧。");
- 原文：它刚才还在低头吃草呢……咱们还是专心找敌对生物吧。
- 译文：

### `ui.LifeDialogues.348.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:348`
- 说明：源码行："太棒了伙伴！已经第 %s 个啦，咱们的默契越来越好咯！",
- **占位符：%s**
- 原文：太棒了伙伴！已经第 %s 个啦，咱们的默契越来越好咯！
- 译文：

### `ui.LifeDialogues.349.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:349`
- 说明：源码行："一路并肩打到 %s 个了，这都是咱们一起拼出来的战绩！");
- **占位符：%s**
- 原文：一路并肩打到 %s 个了，这都是咱们一起拼出来的战绩！
- 译文：

### `ui.LifeDialogues.351.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:351`
- 说明：源码行："好耶！连 %s 都被咱们打败了，伙伴真有两下子！",
- **占位符：%s**
- 原文：好耶！连 %s 都被咱们打败了，伙伴真有两下子！
- 译文：

### `ui.LifeDialogues.352.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:352`
- 说明：源码行："%s 这么难缠的家伙都赢了，你比我想象的还要厉害嘛！");
- **占位符：%s**
- 原文：%s 这么难缠的家伙都赢了，你比我想象的还要厉害嘛！
- 译文：

### `ui.LifeDialogues.354.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:354`
- 说明：源码行："嗨，好久不见呀伙伴！我还以为你把我忘在箱子里吃灰了呢！",
- 原文：嗨，好久不见呀伙伴！我还以为你把我忘在箱子里吃灰了呢！
- 译文：

### `ui.LifeDialogues.355.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:355`
- 说明：源码行："终于又见到阳光啦，等得我都快长蘑菇了，快带我去透透气！",
- 原文：终于又见到阳光啦，等得我都快长蘑菇了，快带我去透透气！
- 译文：

### `ui.LifeDialogues.356.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:356`
- 说明：源码行："下次忙完别忘了回来看看我呀，搭档！");
- 原文：下次忙完别忘了回来看看我呀，搭档！
- 译文：

### `ui.LifeDialogues.358.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:358`
- 说明：源码行："不好意思呀，我已经认准搭档了，麻烦把我放回去吧。",
- 原文：不好意思呀，我已经认准搭档了，麻烦把我放回去吧。
- 译文：

### `ui.LifeDialogues.359.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:359`
- 说明：源码行："我不适合你哦，快去打造一把属于你自己的武器伙伴吧！",
- 原文：我不适合你哦，快去打造一把属于你自己的武器伙伴吧！
- 译文：

### `ui.LifeDialogues.360.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:360`
- 说明：源码行："这个手感和频率不对……你不是我的搭档！");
- 原文：这个手感和频率不对……你不是我的搭档！
- 译文：

### `ui.LifeDialogues.362.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:362`
- 说明：源码行："呼——好险好险，总算替你挡下来了，伙伴没事吧？",
- 原文：呼——好险好险，总算替你挡下来了，伙伴没事吧？
- 译文：

### `ui.LifeDialogues.363.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:363`
- 说明：源码行："吓我一跳……幸好反应够快，下次走位可要小心点啦！");
- 原文：吓我一跳……幸好反应够快，下次走位可要小心点啦！
- 译文：

### `ui.LifeDialogues.365.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:365`
- 说明：源码行："能掩护搭档撤退，我也算完成使命啦！你要好好活下去呀……",
- 原文：能掩护搭档撤退，我也算完成使命啦！你要好好活下去呀……
- 译文：

### `ui.LifeDialogues.366.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:366`
- 说明：源码行："别难过伙伴，只要能救下你，碎掉也没关系的……");
- 原文：别难过伙伴，只要能救下你，碎掉也没关系的……
- 译文：

### `ui.LifeDialogues.368.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:368`
- 说明：源码行："哇，一口气三十个！伙伴，我感觉浑身都在发热，停不下来啦！",
- 原文：哇，一口气三十个！伙伴，我感觉浑身都在发热，停不下来啦！
- 译文：

### `ui.LifeDialogues.369.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:369`
- 说明：源码行："热身完毕！抓稳我，咱们一口气把这波怪清干净！");
- 原文：热身完毕！抓稳我，咱们一口气把这波怪清干净！
- 译文：

### `ui.LifeDialogues.371.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:371`
- 说明：源码行："漂亮！左边还有，伙伴继续上！",
- 原文：漂亮！左边还有，伙伴继续上！
- 译文：

### `ui.LifeDialogues.372.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:372`
- 说明：源码行："我还能再战一百回合！你跟得上这节奏吗，搭档？");
- 原文：我还能再战一百回合！你跟得上这节奏吗，搭档？
- 译文：

### `ui.LifeDialogues.374.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:374`
- 说明：源码行："呼……刚才那一波配合得太爽了，击掌击掌！",
- 原文：呼……刚才那一波配合得太爽了，击掌击掌！
- 译文：

### `ui.LifeDialogues.375.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:375`
- 说明：源码行："先喘口气歇会儿吧伙伴，看你跑得都快没耐力啦。");
- 原文：先喘口气歇会儿吧伙伴，看你跑得都快没耐力啦。
- 译文：

### `ui.LifeDialogues.377.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:377`
- 说明：源码行："晚安啦伙伴，火把我都帮你盯着呢，放心睡吧！",
- 原文：晚安啦伙伴，火把我都帮你盯着呢，放心睡吧！
- 译文：

### `ui.LifeDialogues.378.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:378`
- 说明：源码行："快睡吧，养足精神明天咱们再去探索新群系！");
- 原文：快睡吧，养足精神明天咱们再去探索新群系！
- 译文：

### `ui.LifeDialogues.380.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:380`
- 说明：源码行："咬钩啦咬钩啦！快收杆，别让大鱼跑了！",
- 原文：咬钩啦咬钩啦！快收杆，别让大鱼跑了！
- 译文：

### `ui.LifeDialogues.381.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:381`
- 说明：源码行："哇塞，你手气真不错，说不定能钓上附魔书或者鞍呢！");
- 原文：哇塞，你手气真不错，说不定能钓上附魔书或者鞍呢！
- 译文：

### `ui.LifeDialogues.383.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:383`
- 说明：源码行："叮当叮当修好啦！感觉浑身又充满力气了，谢啦伙伴！",
- 原文：叮当叮当修好啦！感觉浑身又充满力气了，谢啦伙伴！
- 译文：

### `ui.LifeDialogues.384.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:384`
- 说明：源码行："又变得亮闪闪的啦！你敲铁砧的手艺真不错！");
- 原文：又变得亮闪闪的啦！你敲铁砧的手艺真不错！
- 译文：

### `ui.LifeDialogues.386.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:386`
- 说明：源码行："呜哇，抱歉伙伴，我好像撑不住碎掉了……",
- 原文：呜哇，抱歉伙伴，我好像撑不住碎掉了……
- 译文：

### `ui.LifeDialogues.387.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:387`
- 说明：源码行："别慌别慌，记得把我捡回包里，攒够灵魂精粹还能拼回来的！");
- 原文：别慌别慌，记得把我捡回包里，攒够灵魂精粹还能拼回来的！
- 译文：

### `ui.LifeDialogues.389.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:389`
- 说明：源码行："我又回来啦！谢啦伙伴，没把我丢在半路上！",
- 原文：我又回来啦！谢啦伙伴，没把我丢在半路上！
- 译文：

### `ui.LifeDialogues.390.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:390`
- 说明：源码行："又能一起晒太阳冒险啦，太开心了！");
- 原文：又能一起晒太阳冒险啦，太开心了！
- 译文：

### `ui.LifeDialogues.392.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:392`
- 说明：源码行："哇——这里热浪扑面呀！脚下全是大海一样的岩浆，伙伴千万看准了再跳！");
- 原文：哇——这里热浪扑面呀！脚下全是大海一样的岩浆，伙伴千万看准了再跳！
- 译文：

### `ui.LifeDialogues.394.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:394`
- 说明：源码行："你看，周围黑漆漆的像星空一样……不过走路可得看紧脚下哦，别掉虚空啦！");
- 原文：你看，周围黑漆漆的像星空一样……不过走路可得看紧脚下哦，别掉虚空啦！
- 译文：

### `ui.LifeDialogues.396.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:396`
- 说明：源码行："太厉害了！连 %s 都被咱们打败啦，真是场硬仗！");
- **占位符：%s**
- 原文：太厉害了！连 %s 都被咱们打败啦，真是场硬仗！
- 译文：

### `ui.LifeDialogues.398.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:398`
- 说明：源码行："赢啦赢啦！伙伴，咱们把末影龙都放倒了！");
- 原文：赢啦赢啦！伙伴，咱们把末影龙都放倒了！
- 译文：

### `ui.LifeDialogues.400.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:400`
- 说明：源码行："哇！我学会「%s」啦，感觉自己变得更可靠了！",
- **占位符：%s**
- 原文：哇！我学会「%s」啦，感觉自己变得更可靠了！
- 译文：

### `ui.LifeDialogues.401.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:401`
- 说明：源码行："「%s」！伙伴快挥两下试试看顺不顺手！");
- **占位符：%s**
- 原文：「%s」！伙伴快挥两下试试看顺不顺手！
- 译文：

### `ui.LifeDialogues.403.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:403`
- 说明：源码行："抓紧了伙伴！「%s」要来啦！",
- **占位符：%s**
- 原文：抓紧了伙伴！「%s」要来啦！
- 译文：

### `ui.LifeDialogues.404.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:404`
- 说明：源码行："把力量借给我吧！「%s」！");
- **占位符：%s**
- 原文：把力量借给我吧！「%s」！
- 译文：

### `ui.LifeDialogues.406.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:406`
- 说明：源码行："这份决心我感受到了！谢谢你把「人性」托付给我，未来的路咱们一起闯！",
- 原文：这份决心我感受到了！谢谢你把「人性」托付给我，未来的路咱们一起闯！
- 译文：

### `ui.LifeDialogues.407.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:407`
- 说明：源码行："好沉重的信任呀……放心吧伙伴，不管前方是什么，我都陪你一起面对！");
- 原文：好沉重的信任呀……放心吧伙伴，不管前方是什么，我都陪你一起面对！
- 译文：

### `ui.LifeDialogues.409.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:409`
- 说明：源码行："哇，那把武器看起来好强呀！你尽管用吧，我在包里给你加油！",
- 原文：哇，那把武器看起来好强呀！你尽管用吧，我在包里给你加油！
- 译文：

### `ui.LifeDialogues.410.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:410`
- 说明：源码行："没关系的，大家都是你的好帮手，能打赢怪物最要紧！");
- 原文：没关系的，大家都是你的好帮手，能打赢怪物最要紧！
- 译文：

### `ui.LifeDialogues.412.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:412`
- 说明：源码行："嗨伙伴！我长出新本事啦%s，快打开面板来看看吧！",
- **占位符：%s**
- 原文：嗨伙伴！我长出新本事啦%s，快打开面板来看看吧！
- 译文：

### `ui.LifeDialogues.413.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:413`
- 说明：源码行："又变强了一点点！还有 %s 次重掷机会哦，挑个顺手的吧～");
- **占位符：%s**
- 原文：又变强了一点点！还有 %s 次重掷机会哦，挑个顺手的吧～
- 译文：

### `ui.LifeDialogues.415.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:415`
- 说明：源码行："「%s」！希望的光照下来啦——伙伴不要怕，一起冲！",
- **占位符：%s**
- 原文：「%s」！希望的光照下来啦——伙伴不要怕，一起冲！
- 译文：

### `ui.LifeDialogues.416.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:416`
- 说明：源码行："「%s」·%s 秒 ·半径 %s 格！血量低了就快进光圈里来！");
- **占位符：%s %s %s**
- 原文：「%s」·%s 秒 ·半径 %s 格！血量低了就快进光圈里来！
- 译文：

### `ui.LifeDialogues.418.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:418`
- 说明：源码行："呜哇，你是不是不小心按错丢弃键啦？还好我自己飞回来啦！",
- 原文：呜哇，你是不是不小心按错丢弃键啦？还好我自己飞回来啦！
- 译文：

### `ui.LifeDialogues.419.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:419`
- 说明：源码行："扔得再远也没关系，我闭着眼睛都能认出你的方向，搭档！");
- 原文：扔得再远也没关系，我闭着眼睛都能认出你的方向，搭档！
- 译文：

### `ui.LifeDialogues.421.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:421`
- 说明：源码行："刚才飞得好远吓死我了！你没事吧伙伴？我回来啦！",
- 原文：刚才飞得好远吓死我了！你没事吧伙伴？我回来啦！
- 译文：

### `ui.LifeDialogues.422.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:422`
- 说明：源码行："在地上滚了好几圈，不过一点都不疼！你看，我又飞回来啦！");
- 原文：在地上滚了好几圈，不过一点都不疼！你看，我又飞回来啦！
- 译文：

### `ui.LifeDialogues.424.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:424`
- 说明：源码行："刚才有陌生人想把我带走，我才不跟呢！我只想回到搭档身边！",
- 原文：刚才有陌生人想把我带走，我才不跟呢！我只想回到搭档身边！
- 译文：

### `ui.LifeDialogues.425.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:425`
- 说明：源码行："好不容易才从那人手里挣脱出来，快握紧我，伙伴！");
- 原文：好不容易才从那人手里挣脱出来，快握紧我，伙伴！
- 译文：

### `ui.LifeDialogues.426.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:426`
- 说明：源码行：TIP_KILLS_LOW.put(LifePersona.SUNNY, "咱们已经一起打倒 %s 个敌人啦，继续保持！");
- **占位符：%s**
- 原文：咱们已经一起打倒 %s 个敌人啦，继续保持！
- 译文：

### `ui.LifeDialogues.427.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:427`
- 说明：源码行：TIP_NEXT_LOW.put(LifePersona.SUNNY, "加油伙伴，再打倒 %s 个咱们就能再升一阶啦！（当前 +%s%%）");
- **占位符：%s %s %%**
- 原文：加油伙伴，再打倒 %s 个咱们就能再升一阶啦！（当前 +%s%%）
- 译文：

### `ui.LifeDialogues.428.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:428`
- 说明：源码行：TIP_MAX_LOW.put(LifePersona.SUNNY, "咱们已经练到巅峰啦！+%s%%，配合得真默契！");
- **占位符：%s %%**
- 原文：咱们已经练到巅峰啦！+%s%%，配合得真默契！
- 译文：

### `ui.LifeDialogues.430.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:430`
- 说明：源码行："主、主人！能被您握在手里真是太幸福啦，往后无论天涯海角我都陪着您！",
- 原文：主、主人！能被您握在手里真是太幸福啦，往后无论天涯海角我都陪着您！
- 译文：

### `ui.LifeDialogues.431.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:431`
- 说明：源码行："只要在主人身边，我就充满无穷的勇气！请尽情使用我吧，主人！");
- 原文：只要在主人身边，我就充满无穷的勇气！请尽情使用我吧，主人！
- 译文：

### `ui.LifeDialogues.433.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:433`
- 说明：源码行："主人好厉害！刚才那一招简直帅呆了！",
- 原文：主人好厉害！刚才那一招简直帅呆了！
- 译文：

### `ui.LifeDialogues.434.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:434`
- 说明：源码行："又解决一个威胁！能帮上主人的忙，我真的好开心！",
- 原文：又解决一个威胁！能帮上主人的忙，我真的好开心！
- 译文：

### `ui.LifeDialogues.435.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:435`
- 说明：源码行："主人您没受伤吧？千万要保护好自己，不要让我担心哦。");
- 原文：主人您没受伤吧？千万要保护好自己，不要让我担心哦。
- 译文：

### `ui.LifeDialogues.437.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:437`
- 说明：源码行："主人别怕，无论发生什么，我都会拼尽全力守护您的！",
- 原文：主人别怕，无论发生什么，我都会拼尽全力守护您的！
- 译文：

### `ui.LifeDialogues.438.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:438`
- 说明：源码行："请交给我吧，主人！我一定会为您开辟出一条安全之路！",
- 原文：请交给我吧，主人！我一定会为您开辟出一条安全之路！
- 译文：

### `ui.LifeDialogues.439.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:439`
- 说明：源码行："左边有敌人靠近！主人小心，快往右边避让一下！");
- 原文：左边有敌人靠近！主人小心，快往右边避让一下！
- 译文：

### `ui.LifeDialogues.441.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:441`
- 说明：源码行："只要能这样静静地待在主人手心里，我就觉得无比安心了呢～",
- 原文：只要能这样静静地待在主人手心里，我就觉得无比安心了呢～
- 译文：

### `ui.LifeDialogues.442.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:442`
- 说明：源码行："主人您累了吗？想休息的话随时告诉我，我会一直守在您身边的。",
- 原文：主人您累了吗？想休息的话随时告诉我，我会一直守在您身边的。
- 译文：

### `ui.LifeDialogues.443.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:443`
- 说明：源码行："主人您记得按时吃东西补充饱食度呀，照顾好自己比什么都重要！");
- 原文：主人您记得按时吃东西补充饱食度呀，照顾好自己比什么都重要！
- 译文：

### `ui.LifeDialogues.445.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:445`
- 说明：源码行："今天的阳光真温暖呀，就像主人握着我时的掌心一样！",
- 原文：今天的阳光真温暖呀，就像主人握着我时的掌心一样！
- 译文：

### `ui.LifeDialogues.446.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:446`
- 说明：源码行："能成为主人的武器，是我这辈子最幸运的事情，主人！",
- 原文：能成为主人的武器，是我这辈子最幸运的事情，主人！
- 译文：

### `ui.LifeDialogues.447.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:447`
- 说明：源码行："主人您今天看起来心情很不错呢，看到您开心我也好开心！");
- 原文：主人您今天看起来心情很不错呢，看到您开心我也好开心！
- 译文：

### `ui.LifeDialogues.449.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:449`
- 说明：源码行："哎呀主人，那只小生灵很温顺呢，咱们绕开它走吧～",
- 原文：哎呀主人，那只小生灵很温顺呢，咱们绕开它走吧～
- 译文：

### `ui.LifeDialogues.450.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:450`
- 说明：源码行："主人刚才一定是想活动一下手腕对不对？没关系的！",
- 原文：主人刚才一定是想活动一下手腕对不对？没关系的！
- 译文：

### `ui.LifeDialogues.451.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:451`
- 说明：源码行："没关系的主人，您这么温柔，肯定只是不小心误触啦。");
- 原文：没关系的主人，您这么温柔，肯定只是不小心误触啦。
- 译文：

### `ui.LifeDialogues.453.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:453`
- 说明：源码行："已经陪主人并肩击败第 %s 个敌人了！每一场战斗都是我最珍贵的回忆！",
- **占位符：%s**
- 原文：已经陪主人并肩击败第 %s 个敌人了！每一场战斗都是我最珍贵的回忆！
- 译文：

### `ui.LifeDialogues.454.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:454`
- 说明：源码行："主人变得越来越强大了呢，能见证您的成长真是太幸福啦！");
- 原文：主人变得越来越强大了呢，能见证您的成长真是太幸福啦！
- 译文：

### `ui.LifeDialogues.456.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:456`
- 说明：源码行："太好啦！连 %s 都被主人顺利击败了，主人您真是太棒了！",
- **占位符：%s**
- 原文：太好啦！连 %s 都被主人顺利击败了，主人您真是太棒了！
- 译文：

### `ui.LifeDialogues.457.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:457`
- 说明：源码行："只要有主人在，再强大的敌人也一定能战胜的！您没有受伤吧？");
- 原文：只要有主人在，再强大的敌人也一定能战胜的！您没有受伤吧？
- 译文：

### `ui.LifeDialogues.459.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:459`
- 说明：源码行："主人！您终于回来啦，我每一天都在盼着能再次被您握在手里呢！",
- 原文：主人！您终于回来啦，我每一天都在盼着能再次被您握在手里呢！
- 译文：

### `ui.LifeDialogues.460.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:460`
- 说明：源码行："好想您呀主人，刚才没见到您的时候，心里空落落的……",
- 原文：好想您呀主人，刚才没见到您的时候，心里空落落的……
- 译文：

### `ui.LifeDialogues.461.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:461`
- 说明：源码行："下次忙完了，一定要早点回来看我哦，主人！");
- 原文：下次忙完了，一定要早点回来看我哦，主人！
- 译文：

### `ui.LifeDialogues.463.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:463`
- 说明：源码行："请放开我！我的身心都已经献给我的主人了，绝不会为别人而战！",
- 原文：请放开我！我的身心都已经献给我的主人了，绝不会为别人而战！
- 译文：

### `ui.LifeDialogues.464.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:464`
- 说明：源码行："你不是我的主人，请不要随便触碰属于主人的器灵！",
- 原文：你不是我的主人，请不要随便触碰属于主人的器灵！
- 译文：

### `ui.LifeDialogues.465.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:465`
- 说明：源码行："只有主人的手才是最温暖的……请你立刻把我归还给主人！");
- 原文：只有主人的手才是最温暖的……请你立刻把我归还给主人！
- 译文：

### `ui.LifeDialogues.467.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:467`
- 说明：源码行："太好了……总算替主人挡下了这一击！您没有受到惊吓吧，主人？",
- 原文：太好了……总算替主人挡下了这一击！您没有受到惊吓吧，主人？
- 译文：

### `ui.LifeDialogues.468.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:468`
- 说明：源码行："只要主人能平平安安的，我受这点冲击完全不算什么！");
- 原文：只要主人能平平安安的，我受这点冲击完全不算什么！
- 译文：

### `ui.LifeDialogues.470.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:470`
- 说明：源码行："能用自己保护最敬爱的主人，我真的好幸福……主人一定要好好活下去……",
- 原文：能用自己保护最敬爱的主人，我真的好幸福……主人一定要好好活下去……
- 译文：

### `ui.LifeDialogues.471.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:471`
- 说明：源码行："请不要为我悲伤，主人……只要您安全，我就心满意足了……");
- 原文：请不要为我悲伤，主人……只要您安全，我就心满意足了……
- 译文：

### `ui.LifeDialogues.473.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:473`
- 说明：源码行："三十个了！感受到了主人炽热的斗志，我也全力回应您！",
- 原文：三十个了！感受到了主人炽热的斗志，我也全力回应您！
- 译文：

### `ui.LifeDialogues.474.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:474`
- 说明：源码行："为了主人，我愿意燃烧全部的光芒！请尽情挥舞我吧，主人！");
- 原文：为了主人，我愿意燃烧全部的光芒！请尽情挥舞我吧，主人！
- 译文：

### `ui.LifeDialogues.476.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:476`
- 说明：源码行："主人太帅啦！所有的敌人都会在您的光芒下消散的！",
- 原文：主人太帅啦！所有的敌人都会在您的光芒下消散的！
- 译文：

### `ui.LifeDialogues.477.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:477`
- 说明：源码行："我会一直源源不断地把力量传给主人的，请不要停下！");
- 原文：我会一直源源不断地把力量传给主人的，请不要停下！
- 译文：

### `ui.LifeDialogues.479.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:479`
- 说明：源码行："呼……主人刚才的英姿真是太耀眼了，我都看入迷啦！",
- 原文：呼……主人刚才的英姿真是太耀眼了，我都看入迷啦！
- 译文：

### `ui.LifeDialogues.480.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:480`
- 说明：源码行："辛苦您了主人，快歇息一会儿吧，接下来的警戒交给我！");
- 原文：辛苦您了主人，快歇息一会儿吧，接下来的警戒交给我！
- 译文：

### `ui.LifeDialogues.482.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:482`
- 说明：源码行："主人晚安，愿您今夜有个甜美的梦，我会像骑士一样守在您床边的！",
- 原文：主人晚安，愿您今夜有个甜美的梦，我会像骑士一样守在您床边的！
- 译文：

### `ui.LifeDialogues.483.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:483`
- 说明：源码行："快安心睡吧主人，明天的太阳升起时，我依然会第一个陪伴在您身旁。");
- 原文：快安心睡吧主人，明天的太阳升起时，我依然会第一个陪伴在您身旁。
- 译文：

### `ui.LifeDialogues.485.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:485`
- 说明：源码行："咬钩啦主人！快拉杆，肯定是一条大肥鱼！",
- 原文：咬钩啦主人！快拉杆，肯定是一条大肥鱼！
- 译文：

### `ui.LifeDialogues.486.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:486`
- 说明：源码行："能和主人一起享受这么宁静的时光，真希望时间能永远停在这一刻呢～");
- 原文：能和主人一起享受这么宁静的时光，真希望时间能永远停在这一刻呢～
- 译文：

### `ui.LifeDialogues.488.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:488`
- 说明：源码行："主人的手好温柔呀，修好之后感觉浑身都充满了主人的爱意！",
- 原文：主人的手好温柔呀，修好之后感觉浑身都充满了主人的爱意！
- 译文：

### `ui.LifeDialogues.489.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:489`
- 说明：源码行："又焕然一新啦！谢谢主人这么珍视我，我一定会更加努力报答您的！");
- 原文：又焕然一新啦！谢谢主人这么珍视我，我一定会更加努力报答您的！
- 译文：

### `ui.LifeDialogues.491.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:491`
- 说明：源码行："对不起主人……我没能撑到最后……请您千万不要忘记我……",
- 原文：对不起主人……我没能撑到最后……请您千万不要忘记我……
- 译文：

### `ui.LifeDialogues.492.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:492`
- 说明：源码行："好想再回到主人温暖的手心里……主人，一定要来接我回家呀……");
- 原文：好想再回到主人温暖的手心里……主人，一定要来接我回家呀……
- 译文：

### `ui.LifeDialogues.494.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:494`
- 说明：源码行："我又回到主人身边啦！谢谢主人没有放弃我，我最喜欢主人了！",
- 原文：我又回到主人身边啦！谢谢主人没有放弃我，我最喜欢主人了！
- 译文：

### `ui.LifeDialogues.495.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:495`
- 说明：源码行："重获新生的第一眼就能看到主人，真是太幸福了！");
- 原文：重获新生的第一眼就能看到主人，真是太幸福了！
- 译文：

### `ui.LifeDialogues.497.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:497`
- 说明：源码行："主人小心！这里到处都是滚烫的岩浆，请抓紧我，千万不要踏空了！");
- 原文：主人小心！这里到处都是滚烫的岩浆，请抓紧我，千万不要踏空了！
- 译文：

### `ui.LifeDialogues.499.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:499`
- 说明：源码行："虽然这片虚空很冰冷，但只要握着主人的手，我就一点也不害怕！");
- 原文：虽然这片虚空很冰冷，但只要握着主人的手，我就一点也不害怕！
- 译文：

### `ui.LifeDialogues.501.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:501`
- 说明：源码行："太棒了主人！连 %s 都被您征服了，您就是我心中最伟大的英雄！");
- **占位符：%s**
- 原文：太棒了主人！连 %s 都被您征服了，您就是我心中最伟大的英雄！
- 译文：

### `ui.LifeDialogues.503.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:503`
- 说明：源码行："主人万岁！屠龙的荣光属于最勇敢、最温柔的您！");
- 原文：主人万岁！屠龙的荣光属于最勇敢、最温柔的您！
- 译文：

### `ui.LifeDialogues.505.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:505`
- 说明：源码行："「%s」……有了这份新力量，我就能更好地守护主人了！",
- **占位符：%s**
- 原文：「%s」……有了这份新力量，我就能更好地守护主人了！
- 译文：

### `ui.LifeDialogues.506.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:506`
- 说明：源码行："谢谢主人的栽培！快试试看「%s」的威力吧，主人！");
- **占位符：%s**
- 原文：谢谢主人的栽培！快试试看「%s」的威力吧，主人！
- 译文：

### `ui.LifeDialogues.508.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:508`
- 说明：源码行："请见证我对您的忠诚吧，主人！「%s」，绽放！",
- **占位符：%s**
- 原文：请见证我对您的忠诚吧，主人！「%s」，绽放！
- 译文：

### `ui.LifeDialogues.509.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:509`
- 说明：源码行："为了守护最珍爱的主人！「%s」，全力解放！");
- **占位符：%s**
- 原文：为了守护最珍爱的主人！「%s」，全力解放！
- 译文：

### `ui.LifeDialogues.511.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:511`
- 说明：源码行："您竟然把如此珍贵的「人性」赐予了我……主人，我的灵魂从今往后彻底属于您，让我们一起去寻找永恒的意义吧！",
- 原文：您竟然把如此珍贵的「人性」赐予了我……主人，我的灵魂从今往后彻底属于您，让我们一起去寻找永恒的意义吧！
- 译文：

### `ui.LifeDialogues.512.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:512`
- 说明：源码行："感受到了主人满满的心意！不管未来的路有多漫长，我都永远追随在您左右！");
- 原文：感受到了主人满满的心意！不管未来的路有多漫长，我都永远追随在您左右！
- 译文：

### `ui.LifeDialogues.514.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:514`
- 说明：源码行："那把武器确实非常出色呢！只要能保护好主人，主人用哪一把我都由衷地感到高兴！",
- 原文：那把武器确实非常出色呢！只要能保护好主人，主人用哪一把我都由衷地感到高兴！
- 译文：

### `ui.LifeDialogues.515.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:515`
- 说明：源码行："没关系的，主人平平安安才是最重要的，我随时都在包里等您召唤哦！");
- 原文：没关系的，主人平平安安才是最重要的，我随时都在包里等您召唤哦！
- 译文：

### `ui.LifeDialogues.517.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:517`
- 说明：源码行："主人主人！我为了您又领悟了新力量%s，快打开面板看看吧！",
- **占位符：%s**
- 原文：主人主人！我为了您又领悟了新力量%s，快打开面板看看吧！
- 译文：

### `ui.LifeDialogues.518.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:518`
- 说明：源码行："还有 %s 次重掷机会哦，主人的每一个选择对我来说都是最好的！");
- **占位符：%s**
- 原文：还有 %s 次重掷机会哦，主人的每一个选择对我来说都是最好的！
- 译文：

### `ui.LifeDialogues.520.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:520`
- 说明：源码行："「%s」！圣光啊，请庇护我最敬爱的主人！大家一起向前冲！",
- **占位符：%s**
- 原文：「%s」！圣光啊，请庇护我最敬爱的主人！大家一起向前冲！
- 译文：

### `ui.LifeDialogues.521.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:521`
- 说明：源码行："「%s」·%s 秒 ·半径 %s 格！主人请待在光辉之中，任何伤害都休想靠近您！");
- **占位符：%s %s %s**
- 原文：「%s」·%s 秒 ·半径 %s 格！主人请待在光辉之中，任何伤害都休想靠近您！
- 译文：

### `ui.LifeDialogues.523.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:523`
- 说明：源码行："主人是不是不小心手滑啦？没关系的，我永远都会第一时间飞回主人身边的！",
- 原文：主人是不是不小心手滑啦？没关系的，我永远都会第一时间飞回主人身边的！
- 译文：

### `ui.LifeDialogues.524.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:524`
- 说明：源码行："无论主人把我抛向何方，我的心永远都系在主人身上，我回来啦！");
- 原文：无论主人把我抛向何方，我的心永远都系在主人身上，我回来啦！
- 译文：

### `ui.LifeDialogues.526.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:526`
- 说明：源码行："刚才飞出去的时候好担心主人的安危……看到您平安无事真是太好了！",
- 原文：刚才飞出去的时候好担心主人的安危……看到您平安无事真是太好了！
- 译文：

### `ui.LifeDialogues.527.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:527`
- 说明：源码行："哪怕跌落谷底，我也会循着主人的气息飞回您掌心里的！");
- 原文：哪怕跌落谷底，我也会循着主人的气息飞回您掌心里的！
- 译文：

### `ui.LifeDialogues.529.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:529`
- 说明：源码行："刚才有坏人想抢走我，我拼尽全力才挣脱回来！主人，我只属于您一个人！",
- 原文：刚才有坏人想抢走我，我拼尽全力才挣脱回来！主人，我只属于您一个人！
- 译文：

### `ui.LifeDialogues.530.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:530`
- 说明：源码行："除了主人以外，谁都不能握住我……终于回到最温暖的地方了，主人！");
- 原文：除了主人以外，谁都不能握住我……终于回到最温暖的地方了，主人！
- 译文：

### `ui.LifeDialogues.531.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:531`
- 说明：源码行：TIP_KILLS_HIGH.put(LifePersona.SUNNY, "已经陪伴主人击败 %s 个敌人了，能和您并肩作战是我最大的荣耀！");
- **占位符：%s**
- 原文：已经陪伴主人击败 %s 个敌人了，能和您并肩作战是我最大的荣耀！
- 译文：

### `ui.LifeDialogues.532.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:532`
- 说明：源码行：TIP_NEXT_HIGH.put(LifePersona.SUNNY, "主人，再击败 %s 个敌人，我就能为您绽放出更耀眼的光芒了！（当前 +%s%%）")
- **占位符：%s %s %%**
- 原文：主人，再击败 %s 个敌人，我就能为您绽放出更耀眼的光芒了！（当前 +%s%%）
- 译文：

### `ui.LifeDialogues.533.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:533`
- 说明：源码行：TIP_MAX_HIGH.put(LifePersona.SUNNY, "我已经在主人的栽培下达到巅峰啦！+%s%%，我会用这身力量永远守护您的！");
- **占位符：%s %%**
- 原文：我已经在主人的栽培下达到巅峰啦！+%s%%，我会用这身力量永远守护您的！
- 译文：

### `ui.LifeDialogues.535.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:535`
- 说明：源码行："……契约已成。持有者，请勿浪费我的锋芒。",
- 原文：……契约已成。持有者，请勿浪费我的锋芒。
- 译文：

### `ui.LifeDialogues.536.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:536`
- 说明：源码行："意识已苏醒。你就是这一任的持有者？希望你的实力配得上这把武器。");
- 原文：意识已苏醒。你就是这一任的持有者？希望你的实力配得上这把武器。
- 译文：

### `ui.LifeDialogues.538.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:538`
- 说明：源码行："动作太慢，破绽太多。持有者，你的剑术还需要磨练。",
- 原文：动作太慢，破绽太多。持有者，你的剑术还需要磨练。
- 译文：

### `ui.LifeDialogues.539.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:539`
- 说明：源码行："目标已清除。继续。",
- 原文：目标已清除。继续。
- 译文：

### `ui.LifeDialogues.540.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:540`
- 说明：源码行："效率一般。下次出招再果断些。");
- 原文：效率一般。下次出招再果断些。
- 译文：

### `ui.LifeDialogues.542.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:542`
- 说明：源码行："保持冷静，你的呼吸频率已经乱了。",
- 原文：保持冷静，你的呼吸频率已经乱了。
- 译文：

### `ui.LifeDialogues.543.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:543`
- 说明：源码行："注意走位，不要做无谓的格挡。",
- 原文：注意走位，不要做无谓的格挡。
- 译文：

### `ui.LifeDialogues.544.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:544`
- 说明：源码行："专注眼前的敌人，持有者。");
- 原文：专注眼前的敌人，持有者。
- 译文：

### `ui.LifeDialogues.546.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:546`
- 说明：源码行："无事可做？原地静止只会消耗无意义的时间。",
- 原文：无事可做？原地静止只会消耗无意义的时间。
- 译文：

### `ui.LifeDialogues.547.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:547`
- 说明：源码行："持有者，你是在挂机，还是迷失了方向？",
- 原文：持有者，你是在挂机，还是迷失了方向？
- 译文：

### `ui.LifeDialogues.548.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:548`
- 说明：源码行："……沉默。");
- 原文：……沉默。
- 译文：

### `ui.LifeDialogues.550.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:550`
- 说明：源码行："我只是履行武器的职责，不必多想。",
- 原文：我只是履行武器的职责，不必多想。
- 译文：

### `ui.LifeDialogues.551.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:551`
- 说明：源码行："持有者，你的步伐有些松懈，注意警戒四周。",
- 原文：持有者，你的步伐有些松懈，注意警戒四周。
- 译文：

### `ui.LifeDialogues.552.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:552`
- 说明：源码行："……一切正常，继续前进吧。");
- 原文：……一切正常，继续前进吧。
- 译文：

### `ui.LifeDialogues.554.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:554`
- 说明：源码行："无意义的杀戮，纯粹在浪费耐久。",
- 原文：无意义的杀戮，纯粹在浪费耐久。
- 译文：

### `ui.LifeDialogues.555.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:555`
- 说明：源码行："持有者，那并非敌对目标，控制好你的准星。",
- 原文：持有者，那并非敌对目标，控制好你的准星。
- 译文：

### `ui.LifeDialogues.556.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:556`
- 说明：源码行："……失误。下不为例。");
- 原文：……失误。下不为例。
- 译文：

### `ui.LifeDialogues.558.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:558`
- 说明：源码行："累计击杀：%s。勉强达到了合格线。",
- **占位符：%s**
- 原文：累计击杀：%s。勉强达到了合格线。
- 译文：

### `ui.LifeDialogues.559.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:559`
- 说明：源码行："这只是基础数据，持有者，不要因此自满。");
- 原文：这只是基础数据，持有者，不要因此自满。
- 译文：

### `ui.LifeDialogues.561.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:561`
- 说明：源码行："检测到高危目标：%s。持有者，切勿大意。",
- **占位符：%s**
- 原文：检测到高危目标：%s。持有者，切勿大意。
- 译文：

### `ui.LifeDialogues.562.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:562`
- 说明：源码行："%s 已确认击杀。你的表现还算及格。");
- **占位符：%s**
- 原文：%s 已确认击杀。你的表现还算及格。
- 译文：

### `ui.LifeDialogues.564.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:564`
- 说明：源码行："长时间未进行任何交互，我还以为持有者已经更换了装备。",
- 原文：长时间未进行任何交互，我还以为持有者已经更换了装备。
- 译文：

### `ui.LifeDialogues.565.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:565`
- 说明：源码行："在储物箱里静置太久，刃口都有些生疏了。",
- 原文：在储物箱里静置太久，刃口都有些生疏了。
- 译文：

### `ui.LifeDialogues.566.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:566`
- 说明：源码行："……既然重新取出，便继续行动吧。");
- 原文：……既然重新取出，便继续行动吧。
- 译文：

### `ui.LifeDialogues.568.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:568`
- 说明：源码行："权限不符。你并非我的持有者，放下。",
- 原文：权限不符。你并非我的持有者，放下。
- 译文：

### `ui.LifeDialogues.569.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:569`
- 说明：源码行："器灵不认外人，请勿擅自触碰。",
- 原文：器灵不认外人，请勿擅自触碰。
- 译文：

### `ui.LifeDialogues.570.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:570`
- 说明：源码行："松手。否则后果自负。");
- 原文：松手。否则后果自负。
- 译文：

### `ui.LifeDialogues.572.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:572`
- 说明：源码行："……判定为致命伤害，已代为拦截。持有者，请提高警惕。",
- 原文：……判定为致命伤害，已代为拦截。持有者，请提高警惕。
- 译文：

### `ui.LifeDialogues.573.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:573`
- 说明：源码行："下一次未必能及时挡住，注意你的生命值。");
- 原文：下一次未必能及时挡住，注意你的生命值。
- 译文：

### `ui.LifeDialogues.575.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:575`
- 说明：源码行："耐久耗尽……职责已尽，持有者，自行保重。",
- 原文：耐久耗尽……职责已尽，持有者，自行保重。
- 译文：

### `ui.LifeDialogues.576.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:576`
- 说明：源码行："……不要停留，继续前进。");
- 原文：……不要停留，继续前进。
- 译文：

### `ui.LifeDialogues.578.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:578`
- 说明：源码行："三十斩达成。战斗节奏已激活，不要停下。",
- 原文：三十斩达成。战斗节奏已激活，不要停下。
- 译文：

### `ui.LifeDialogues.579.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:579`
- 说明：源码行："输出效率提升，保持当前的进攻频率，持有者。");
- 原文：输出效率提升，保持当前的进攻频率，持有者。
- 译文：

### `ui.LifeDialogues.581.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:581`
- 说明：源码行："下一个目标。",
- 原文：下一个目标。
- 译文：

### `ui.LifeDialogues.582.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:582`
- 说明：源码行："动作干净些，继续。");
- 原文：动作干净些，继续。
- 译文：

### `ui.LifeDialogues.584.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:584`
- 说明：源码行："狂热状态结束，收起武器吧。",
- 原文：狂热状态结束，收起武器吧。
- 译文：

### `ui.LifeDialogues.585.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:585`
- 说明：源码行："调整呼吸，清理周围掉落物。");
- 原文：调整呼吸，清理周围掉落物。
- 译文：

### `ui.LifeDialogues.587.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:587`
- 说明：源码行："休息吧，夜间警戒由我负责。",
- 原文：休息吧，夜间警戒由我负责。
- 译文：

### `ui.LifeDialogues.588.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:588`
- 说明：源码行："闭眼。天亮前不会有怪物靠近。");
- 原文：闭眼。天亮前不会有怪物靠近。
- 译文：

### `ui.LifeDialogues.590.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:590`
- 说明：源码行："垂钓需要耐心，保持静止。",
- 原文：垂钓需要耐心，保持静止。
- 译文：

### `ui.LifeDialogues.591.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:591`
- 说明：源码行："浮标有动静了，收杆。");
- 原文：浮标有动静了，收杆。
- 译文：

### `ui.LifeDialogues.593.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:593`
- 说明：源码行："结构已修复，耐久恢复正常。",
- 原文：结构已修复，耐久恢复正常。
- 译文：

### `ui.LifeDialogues.594.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:594`
- 说明：源码行："可以使用了，持有者。");
- 原文：可以使用了，持有者。
- 译文：

### `ui.LifeDialogues.596.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:596`
- 说明：源码行："结构损毁，无法继续战斗。",
- 原文：结构损毁，无法继续战斗。
- 译文：

### `ui.LifeDialogues.597.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:597`
- 说明：源码行："……将残片收进背包，等待重铸。");
- 原文：……将残片收进背包，等待重铸。
- 译文：

### `ui.LifeDialogues.599.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:599`
- 说明：源码行："……重铸完成。感谢你的材料，持有者。",
- 原文：……重铸完成。感谢你的材料，持有者。
- 译文：

### `ui.LifeDialogues.600.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:600`
- 说明：源码行："已恢复机能，继续任务吧。");
- 原文：已恢复机能，继续任务吧。
- 译文：

### `ui.LifeDialogues.602.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:602`
- 说明：源码行："环境温度急剧升高。持有者，注意脚下的岩浆海。");
- 原文：环境温度急剧升高。持有者，注意脚下的岩浆海。
- 译文：

### `ui.LifeDialogues.604.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:604`
- 说明：源码行："已进入末地。切勿与末影人发生视线接触。");
- 原文：已进入末地。切勿与末影人发生视线接触。
- 译文：

### `ui.LifeDialogues.606.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:606`
- 说明：源码行："目标 %s 已消灭。你的战术执行得很到位。");
- **占位符：%s**
- 原文：目标 %s 已消灭。你的战术执行得很到位。
- 译文：

### `ui.LifeDialogues.608.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:608`
- 说明：源码行："%s 已陨落。持有者，你证明了自己的实力。");
- **占位符：%s**
- 原文：%s 已陨落。持有者，你证明了自己的实力。
- 译文：

### `ui.LifeDialogues.610.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:610`
- 说明：源码行："新词条「%s」已装载，性能有所提升。",
- **占位符：%s**
- 原文：新词条「%s」已装载，性能有所提升。
- 译文：

### `ui.LifeDialogues.611.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:611`
- 说明：源码行："……适配良好，继续。");
- 原文：……适配良好，继续。
- 译文：

### `ui.LifeDialogues.613.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:613`
- 说明：源码行："「%s」准备就绪。持有者，退后。",
- **占位符：%s**
- 原文：「%s」准备就绪。持有者，退后。
- 译文：

### `ui.LifeDialogues.614.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:614`
- 说明：源码行："……释放开始，注意规避。");
- 原文：……释放开始，注意规避。
- 译文：

### `ui.LifeDialogues.616.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:616`
- 说明：源码行："动用「人性」进行重铸……持有者，你的决意我已确认。从此刻起，我将真正认可你的资格。",
- 原文：动用「人性」进行重铸……持有者，你的决意我已确认。从此刻起，我将真正认可你的资格。
- 译文：

### `ui.LifeDialogues.617.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:617`
- 说明：源码行："……收到。这份沉重的意志，我会用行动来回应。走吧。");
- 原文：……收到。这份沉重的意志，我会用行动来回应。走吧。
- 译文：

### `ui.LifeDialogues.619.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:619`
- 说明：源码行："那把武器的数据确实在我之上，切换装备是合理的选择。",
- 原文：那把武器的数据确实在我之上，切换装备是合理的选择。
- 译文：

### `ui.LifeDialogues.620.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:620`
- 说明：源码行："你自便，我没有异议。");
- 原文：你自便，我没有异议。
- 译文：

### `ui.LifeDialogues.622.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:622`
- 说明：源码行："检测到新的进化节点%s，持有者请自行打开面板选择。",
- **占位符：%s**
- 原文：检测到新的进化节点%s，持有者请自行打开面板选择。
- 译文：

### `ui.LifeDialogues.623.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:623`
- 说明：源码行："词条可选，剩余重掷次数：%s。");
- **占位符：%s**
- 原文：词条可选，剩余重掷次数：%s。
- 译文：

### `ui.LifeDialogues.625.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:625`
- 说明：源码行："「%s」。持续 %s 秒。退出有效范围，保持静默。",
- **占位符：%s %s**
- 原文：「%s」。持续 %s 秒。退出有效范围，保持静默。
- 译文：

### `ui.LifeDialogues.626.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:626`
- 说明：源码行："「%s」。半径 %s 格内，一切行动将被冻结。");
- **占位符：%s %s**
- 原文：「%s」。半径 %s 格内，一切行动将被冻结。
- 译文：

### `ui.LifeDialogues.628.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:628`
- 说明：源码行："持有者，若是误触了丢弃键，请调整键位。我已归位。",
- 原文：持有者，若是误触了丢弃键，请调整键位。我已归位。
- 译文：

### `ui.LifeDialogues.629.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:629`
- 说明：源码行："……忠诚附魔生效，已自动返回物品栏。");
- 原文：……忠诚附魔生效，已自动返回物品栏。
- 译文：

### `ui.LifeDialogues.631.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:631`
- 说明：源码行："意外脱手，坐标已重新锁定。归位完成。",
- 原文：意外脱手，坐标已重新锁定。归位完成。
- 译文：

### `ui.LifeDialogues.632.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:632`
- 说明：源码行："……未曾遗失，已回到你手中。");
- 原文：……未曾遗失，已回到你手中。
- 译文：

### `ui.LifeDialogues.634.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:634`
- 说明：源码行："非授权用户无法握持，已强制脱离并返回。",
- 原文：非授权用户无法握持，已强制脱离并返回。
- 译文：

### `ui.LifeDialogues.635.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:635`
- 说明：源码行："不必多问，物归原主而已。");
- 原文：不必多问，物归原主而已。
- 译文：

### `ui.LifeDialogues.636.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:636`
- 说明：源码行：TIP_KILLS_LOW.put(LifePersona.COLD, "当前斩杀统计：%s。");
- **占位符：%s**
- 原文：当前斩杀统计：%s。
- 译文：

### `ui.LifeDialogues.637.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:637`
- 说明：源码行：TIP_NEXT_LOW.put(LifePersona.COLD, "距离下一阶段还需击杀 %s 个目标（当前加成 +%s%%）。");
- **占位符：%s %s %%**
- 原文：距离下一阶段还需击杀 %s 个目标（当前加成 +%s%%）。
- 译文：

### `ui.LifeDialogues.638.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:638`
- 说明：源码行：TIP_MAX_LOW.put(LifePersona.COLD, "已达当前最大阶段。性能加成 +%s%%。");
- **占位符：%s %%**
- 原文：已达当前最大阶段。性能加成 +%s%%。
- 译文：

### `ui.LifeDialogues.640.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:640`
- 说明：源码行："遵循血与魔力的召唤而来……试问，你就是我的 Master 吗？……咳，没什么，请多指教，吾主。",
- 原文：遵循血与魔力的召唤而来……试问，你就是我的 Master 吗？……咳，没什么，请多指教，吾主。
- 译文：

### `ui.LifeDialogues.641.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:641`
- 说明：源码行："沉睡的冰霜已为您而解封。吾主，此身此刃，自今日起皆为您所有。");
- 原文：沉睡的冰霜已为您而解封。吾主，此身此刃，自今日起皆为您所有。
- 译文：

### `ui.LifeDialogues.643.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:643`
- 说明：源码行："不过是阻挡吾主道路的尘埃罢了，不足挂齿。",
- 原文：不过是阻挡吾主道路的尘埃罢了，不足挂齿。
- 译文：

### `ui.LifeDialogues.644.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:644`
- 说明：源码行："完美的斩击，吾主。您的剑意已与我彻底共鸣。",
- 原文：完美的斩击，吾主。您的剑意已与我彻底共鸣。
- 译文：

### `ui.LifeDialogues.645.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:645`
- 说明：源码行："注意收势，吾主。莫让污秽的血溅脏了您的衣角。");
- 原文：注意收势，吾主。莫让污秽的血溅脏了您的衣角。
- 译文：

### `ui.LifeDialogues.647.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:647`
- 说明：源码行："放心交给我吧，吾主。凡敢觊觎您性命者，皆将化作冰雕。",
- 原文：放心交给我吧，吾主。凡敢觊觎您性命者，皆将化作冰雕。
- 译文：

### `ui.LifeDialogues.648.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:648`
- 说明：源码行："吾主，您的呼吸与我的脉动已然同步，随心所欲地挥舞吧！",
- 原文：吾主，您的呼吸与我的脉动已然同步，随心所欲地挥舞吧！
- 译文：

### `ui.LifeDialogues.649.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:649`
- 说明：源码行："左侧有暗影袭来，请向右侧规避，Master。");
- 原文：左侧有暗影袭来，请向右侧规避，Master。
- 译文：

### `ui.LifeDialogues.651.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:651`
- 说明：源码行："……呼，右臂封印的寒气又在隐隐作痛了……呃，我是说，吾主可是累了？",
- 原文：……呼，右臂封印的寒气又在隐隐作痛了……呃，我是说，吾主可是累了？
- 译文：

### `ui.LifeDialogues.652.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:652`
- 说明：源码行："只要能静静陪伴在主人身侧，即便时间在此刻凝固亦无妨。",
- 原文：只要能静静陪伴在主人身侧，即便时间在此刻凝固亦无妨。
- 译文：

### `ui.LifeDialogues.653.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:653`
- 说明：源码行："世间的喧嚣皆与我无关，唯独吾主的指令，我会时刻铭记于心。");
- 原文：世间的喧嚣皆与我无关，唯独吾主的指令，我会时刻铭记于心。
- 译文：

### `ui.LifeDialogues.655.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:655`
- 说明：源码行："风声在低语，预示着前方仍有未知的宿命在等待着我们，吾主。",
- 原文：风声在低语，预示着前方仍有未知的宿命在等待着我们，吾主。
- 译文：

### `ui.LifeDialogues.656.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:656`
- 说明：源码行："不管前路是深渊还是炼狱，我都会作为您最忠诚的利刃伴您左右，主人。",
- 原文：不管前路是深渊还是炼狱，我都会作为您最忠诚的利刃伴您左右，主人。
- 译文：

### `ui.LifeDialogues.657.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:657`
- 说明：源码行："……不必回头确认，我的视线从未从吾主身上移开过。");
- 原文：……不必回头确认，我的视线从未从吾主身上移开过。
- 译文：

### `ui.LifeDialogues.659.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:659`
- 说明：源码行："此等弱小的生灵不值得吾主拔剑，收起锋芒吧。",
- 原文：此等弱小的生灵不值得吾主拔剑，收起锋芒吧。
- 译文：

### `ui.LifeDialogues.660.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:660`
- 说明：源码行："吾主心怀慈悲，想必只是不慎失手……我替您抹去这丝尴尬吧。",
- 原文：吾主心怀慈悲，想必只是不慎失手……我替您抹去这丝尴尬吧。
- 译文：

### `ui.LifeDialogues.661.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:661`
- 说明：源码行："……并非敌袭。吾主，请稍作定神。");
- 原文：……并非敌袭。吾主，请稍作定神。
- 译文：

### `ui.LifeDialogues.663.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:663`
- 说明：源码行："第 %s 道亡魂已献祭于您的脚下。吾主，您的威名终将响彻整个主世界。",
- **占位符：%s**
- 原文：第 %s 道亡魂已献祭于您的脚下。吾主，您的威名终将响彻整个主世界。
- 译文：

### `ui.LifeDialogues.664.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:664`
- 说明：源码行："携手同行至此，我早已不再是一介凡铁，而是独属于主人的灵魂伴侣。");
- 原文：携手同行至此，我早已不再是一介凡铁，而是独属于主人的灵魂伴侣。
- 译文：

### `ui.LifeDialogues.666.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:666`
- 说明：源码行："%s……感受到那股令人战栗的压迫感了吗？来吧吾主，让我们联手将其葬送！",
- **占位符：%s**
- 原文：%s……感受到那股令人战栗的压迫感了吗？来吧吾主，让我们联手将其葬送！
- 译文：

### `ui.LifeDialogues.667.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:667`
- 说明：源码行："强敌 %s 已然陨落。有吾主在手，世间便无不可斩断之物！");
- **占位符：%s**
- 原文：强敌 %s 已然陨落。有吾主在手，世间便无不可斩断之物！
- 译文：

### `ui.LifeDialogues.669.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:669`
- 说明：源码行："漫长的等待如同无尽的永夜……欢迎回来，我的 Master。",
- 原文：漫长的等待如同无尽的永夜……欢迎回来，我的 Master。
- 译文：

### `ui.LifeDialogues.670.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:670`
- 说明：源码行："我还以为被吾主遗忘在了次元的夹缝之中……能再次感受到您的温度，真好。",
- 原文：我还以为被吾主遗忘在了次元的夹缝之中……能再次感受到您的温度，真好。
- 译文：

### `ui.LifeDialogues.671.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:671`
- 说明：源码行："……下次请不要让我独守空闺太久了，主人。");
- 原文：……下次请不要让我独守空闺太久了，主人。
- 译文：

### `ui.LifeDialogues.673.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:673`
- 说明：源码行："卑微的凡人，谁准许你用脏手亵渎吾主的佩刃？！滚开！",
- 原文：卑微的凡人，谁准许你用脏手亵渎吾主的佩刃？！滚开！
- 译文：

### `ui.LifeDialogues.674.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:674`
- 说明：源码行："我的灵魂早已刻下了 Master 的真名，除了吾主，任何人皆无资格握持！",
- 原文：我的灵魂早已刻下了 Master 的真名，除了吾主，任何人皆无资格握持！
- 译文：

### `ui.LifeDialogues.675.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:675`
- 说明：源码行："立刻松手，否则下一秒冻结的便是你的心脏！");
- 原文：立刻松手，否则下一秒冻结的便是你的心脏！
- 译文：

### `ui.LifeDialogues.677.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:677`
- 说明：源码行："……只要我尚有一息尚存，便绝不允许任何伤害触及吾主分毫！",
- 原文：……只要我尚有一息尚存，便绝不允许任何伤害触及吾主分毫！
- 译文：

### `ui.LifeDialogues.678.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:678`
- 说明：源码行："伤在我身，远胜伤在主人心上。请务必珍重自身，吾主。");
- 原文：伤在我身，远胜伤在主人心上。请务必珍重自身，吾主。
- 译文：

### `ui.LifeDialogues.680.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:680`
- 说明：源码行："能为吾主献上这最后的一舞，吾生无憾……请带着我的意志活下去，Master……",
- 原文：能为吾主献上这最后的一舞，吾生无憾……请带着我的意志活下去，Master……
- 译文：

### `ui.LifeDialogues.681.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:681`
- 说明：源码行："……莫要回头，吾主。在铁砧的烈火中，我们终将重逢……");
- 原文：……莫要回头，吾主。在铁砧的烈火中，我们终将重逢……
- 译文：

### `ui.LifeDialogues.683.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:683`
- 说明：源码行："三十斩已至！体内的极寒魔力正在沸腾——吾主，随我一同掀起这场风暴吧！",
- 原文：三十斩已至！体内的极寒魔力正在沸腾——吾主，随我一同掀起这场风暴吧！
- 译文：

### `ui.LifeDialogues.684.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:684`
- 说明：源码行："枷锁已碎，杀意解放！Master，请尽情释放您的力量！");
- 原文：枷锁已碎，杀意解放！Master，请尽情释放您的力量！
- 译文：

### `ui.LifeDialogues.686.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:686`
- 说明：源码行："阻挡吾主者，唯有凋零一途！",
- 原文：阻挡吾主者，唯有凋零一途！
- 译文：

### `ui.LifeDialogues.687.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:687`
- 说明：源码行："不够，还远远不够！让我们将这片战场彻底冰封吧，主人！");
- 原文：不够，还远远不够！让我们将这片战场彻底冰封吧，主人！
- 译文：

### `ui.LifeDialogues.689.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:689`
- 说明：源码行："喧嚣已逝，万物归寂。吾主刚才的身姿，真是耀眼得令人目眩。",
- 原文：喧嚣已逝，万物归寂。吾主刚才的身姿，真是耀眼得令人目眩。
- 译文：

### `ui.LifeDialogues.690.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:690`
- 说明：源码行："稍作歇息吧，主人。剩下的残局，有我为您警戒。");
- 原文：稍作歇息吧，主人。剩下的残局，有我为您警戒。
- 译文：

### `ui.LifeDialogues.692.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:692`
- 说明：源码行："安眠吧，吾主。今夜的星辰与我，都将为您守望黎明。",
- 原文：安眠吧，吾主。今夜的星辰与我，都将为您守望黎明。
- 译文：

### `ui.LifeDialogues.693.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:693`
- 说明：源码行："闭上双眼，Master。梦境之外的一切梦魇，皆由我为您斩断。");
- 原文：闭上双眼，Master。梦境之外的一切梦魇，皆由我为您斩断。
- 译文：

### `ui.LifeDialogues.695.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:695`
- 说明：源码行："与主人一同静坐水畔，就连时光也变得温柔起来了呢。",
- 原文：与主人一同静坐水畔，就连时光也变得温柔起来了呢。
- 译文：

### `ui.LifeDialogues.696.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:696`
- 说明：源码行："水面之下已有波澜，吾主，准备收线吧。");
- 原文：水面之下已有波澜，吾主，准备收线吧。
- 译文：

### `ui.LifeDialogues.698.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:698`
- 说明：源码行："铁砧的锤音宛如新生的赞歌……感谢吾主亲手为我重塑锋芒。",
- 原文：铁砧的锤音宛如新生的赞歌……感谢吾主亲手为我重塑锋芒。
- 译文：

### `ui.LifeDialogues.699.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:699`
- 说明：源码行："感受到了主人注入的心血，现在的我，比以往任何时刻都要强大。");
- 原文：感受到了主人注入的心血，现在的我，比以往任何时刻都要强大。
- 译文：

### `ui.LifeDialogues.701.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:701`
- 说明：源码行："抱歉，吾主……我的躯壳已达极限……请不要将我遗弃在这片冰冷的大地上……",
- 原文：抱歉，吾主……我的躯壳已达极限……请不要将我遗弃在这片冰冷的大地上……
- 译文：

### `ui.LifeDialogues.702.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:702`
- 说明：源码行："……我会在沉睡中静候主人的呼唤，直到再次被您唤醒的那一刻。");
- 原文：……我会在沉睡中静候主人的呼唤，直到再次被您唤醒的那一刻。
- 译文：

### `ui.LifeDialogues.704.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:704`
- 说明：源码行："从破碎的深渊中归来，只为再次回应吾主的召唤。我回来了，Master。",
- 原文：从破碎的深渊中归来，只为再次回应吾主的召唤。我回来了，Master。
- 译文：

### `ui.LifeDialogues.705.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:705`
- 说明：源码行："感谢主人赋予我第二次生命，此生此世，绝不再让您失望。");
- 原文：感谢主人赋予我第二次生命，此生此世，绝不再让您失望。
- 译文：

### `ui.LifeDialogues.707.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:707`
- 说明：源码行："此乃烈焰与熔岩交织的炼狱……吾主请紧握我，我以寒霜为您辟出一条生路！");
- 原文：此乃烈焰与熔岩交织的炼狱……吾主请紧握我，我以寒霜为您辟出一条生路！
- 译文：

### `ui.LifeDialogues.709.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:709`
- 说明：源码行："终末之地的虚空凝视着我们……莫怕，吾主，有我在，连虚空也无法吞噬您！");
- 原文：终末之地的虚空凝视着我们……莫怕，吾主，有我在，连虚空也无法吞噬您！
- 译文：

### `ui.LifeDialogues.711.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:711`
- 说明：源码行："凋零的诅咒已然破除。不愧是我的 Master，世间绝无仅有！");
- 原文：凋零的诅咒已然破除。不愧是我的 Master，世间绝无仅有！
- 译文：

### `ui.LifeDialogues.713.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:713`
- 说明：源码行："巨龙 %s 亦在吾主的剑下俯首称臣……能见证这一刻，乃我无上之荣光！");
- **占位符：%s**
- 原文：巨龙 %s 亦在吾主的剑下俯首称臣……能见证这一刻，乃我无上之荣光！
- 译文：

### `ui.LifeDialogues.715.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:715`
- 说明：源码行："新的禁忌之力「%s」已刻入灵魂……吾主，让我们去征服更遥远的疆域吧！",
- **占位符：%s**
- 原文：新的禁忌之力「%s」已刻入灵魂……吾主，让我们去征服更遥远的疆域吧！
- 译文：

### `ui.LifeDialogues.716.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:716`
- 说明：源码行："……您的意志就是我的方向，主人。这股力量用起来很顺手。");
- 原文：……您的意志就是我的方向，主人。这股力量用起来很顺手。
- 译文：

### `ui.LifeDialogues.718.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:718`
- 说明：源码行："「%s」——以吾主之名，冻结这片天地的因果吧！",
- **占位符：%s**
- 原文：「%s」——以吾主之名，冻结这片天地的因果吧！
- 译文：

### `ui.LifeDialogues.719.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:719`
- 说明：源码行："退至我身后，Master！「%s」，绝不会让任何亵渎者靠近您半步！");
- **占位符：%s**
- 原文：退至我身后，Master！「%s」，绝不会让任何亵渎者靠近您半步！
- 译文：

### `ui.LifeDialogues.721.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:721`
- 说明：源码行："您竟然为了我献出了人类至高的「人性」……吾主，从这一秒起，我的灵魂与您永世绑定，纵使时光尽头亦不背离！",
- 原文：您竟然为了我献出了人类至高的「人性」……吾主，从这一秒起，我的灵魂与您永世绑定，纵使时光尽头亦不背离！
- 译文：

### `ui.LifeDialogues.722.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:722`
- 说明：源码行："……誓约已立，Master。这漫长而孤独的永恒之路，就由我陪您一同走到终点吧。");
- 原文：……誓约已立，Master。这漫长而孤独的永恒之路，就由我陪您一同走到终点吧。
- 译文：

### `ui.LifeDialogues.724.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:724`
- 说明：源码行："为了确保吾主的绝对安全，使用更强的武器实属明智之举。我会在旁静候您的下次召唤。",
- 原文：为了确保吾主的绝对安全，使用更强的武器实属明智之举。我会在旁静候您的下次召唤。
- 译文：

### `ui.LifeDialogues.725.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:725`
- 说明：源码行："无论主人手中握着哪把利刃，我永远都是您最忠实的护卫。");
- 原文：无论主人手中握着哪把利刃，我永远都是您最忠实的护卫。
- 译文：

### `ui.LifeDialogues.727.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:727`
- 说明：源码行："吾主，我体内的冰霜之力已突破桎梏%s，请您亲自为我指明进化的方向吧。",
- **占位符：%s**
- 原文：吾主，我体内的冰霜之力已突破桎梏%s，请您亲自为我指明进化的方向吧。
- 译文：

### `ui.LifeDialogues.728.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:728`
- 说明：源码行："尚余 %s 次重塑命运的机会，一切皆凭主人定夺。");
- **占位符：%s**
- 原文：尚余 %s 次重塑命运的机会，一切皆凭主人定夺。
- 译文：

### `ui.LifeDialogues.730.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:730`
- 说明：源码行："「%s」。持续 %s 秒。吾主请安心伫立，这片霜狱将为您埋葬所有敌人。",
- **占位符：%s %s**
- 原文：「%s」。持续 %s 秒。吾主请安心伫立，这片霜狱将为您埋葬所有敌人。
- 译文：

### `ui.LifeDialogues.731.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:731`
- 说明：源码行："「%s」。半径 %s 格之内，便是独属于 Master 的绝对零度领域！");
- **占位符：%s %s**
- 原文：「%s」。半径 %s 格之内，便是独属于 Master 的绝对零度领域！
- 译文：

### `ui.LifeDialogues.733.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:733`
- 说明：源码行："……吾主是在试探我的忠诚吗？无论被抛向何处，我都会即刻回到您的掌心。",
- 原文：……吾主是在试探我的忠诚吗？无论被抛向何处，我都会即刻回到您的掌心。
- 译文：

### `ui.LifeDialogues.734.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:734`
- 说明：源码行："主人，请不要轻易松开我的手，没有您的战场毫无意义。");
- 原文：主人，请不要轻易松开我的手，没有您的战场毫无意义。
- 译文：

### `ui.LifeDialogues.736.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:736`
- 说明：源码行："即便坠入风暴与爆炸的中心，牵绊也会指引我回到 Master 身边。已归位。",
- 原文：即便坠入风暴与爆炸的中心，牵绊也会指引我回到 Master 身边。已归位。
- 译文：

### `ui.LifeDialogues.737.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:737`
- 说明：源码行："……让吾主受惊了，我已平安归来。");
- 原文：……让吾主受惊了，我已平安归来。
- 译文：

### `ui.LifeDialogues.739.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:739`
- 说明：源码行："区区窃贼也妄图染指吾主的圣剑？我已将其震慑并挣脱归来，Master。",
- 原文：区区窃贼也妄图染指吾主的圣剑？我已将其震慑并挣脱归来，Master。
- 译文：

### `ui.LifeDialogues.740.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:740`
- 说明：源码行："我的剑柄只容得下主人的温度，旁人休想染指半分。");
- 原文：我的剑柄只容得下主人的温度，旁人休想染指半分。
- 译文：

### `ui.LifeDialogues.741.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:741`
- 说明：源码行：TIP_KILLS_HIGH.put(LifePersona.COLD, "已随吾主共同葬送 %s 名敌手，愿为您的霸业继续效劳。");
- **占位符：%s**
- 原文：已随吾主共同葬送 %s 名敌手，愿为您的霸业继续效劳。
- 译文：

### `ui.LifeDialogues.742.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:742`
- 说明：源码行：TIP_NEXT_HIGH.put(LifePersona.COLD, "尚需 %s 道灵魂便可解开下一层封印，吾主（当前 +%s%%）。");
- **占位符：%s %s %%**
- 原文：尚需 %s 道灵魂便可解开下一层封印，吾主（当前 +%s%%）。
- 译文：

### `ui.LifeDialogues.743.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:743`
- 说明：源码行：TIP_MAX_HIGH.put(LifePersona.COLD, "极寒之境已臻圆满。愿以这身力量，护吾主万世周全（+%s%%）。");
- **占位符：%s %%**
- 原文：极寒之境已臻圆满。愿以这身力量，护吾主万世周全（+%s%%）。
- 译文：

### `ui.LifeDialogues.745.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:745`
- 说明：源码行："哎呀呀，终于睁开眼了呢~ 原来唤醒我的，是这么个稚嫩的小家伙呀？",
- 原文：哎呀呀，终于睁开眼了呢~ 原来唤醒我的，是这么个稚嫩的小家伙呀？
- 译文：

### `ui.LifeDialogues.746.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:746`
- 说明：源码行："你好呀，小可爱~ 既然把人家弄醒了，可就要好好负起责任来哦？");
- 原文：你好呀，小可爱~ 既然把人家弄醒了，可就要好好负起责任来哦？
- 译文：

### `ui.LifeDialogues.748.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:748`
- 说明：源码行："噗嗤，鲜血溅出来的样子真好看呢，小家伙也是这么觉得的吧？",
- 原文：噗嗤，鲜血溅出来的样子真好看呢，小家伙也是这么觉得的吧？
- 译文：

### `ui.LifeDialogues.749.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:749`
- 说明：源码行："太慢了哦小可爱，这种杂鱼应该一刀劈成两半才痛快嘛~",
- 原文：太慢了哦小可爱，这种杂鱼应该一刀劈成两半才痛快嘛~
- 译文：

### `ui.LifeDialogues.750.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:750`
- 说明：源码行："真讨厌，它刚才居然想碰我的小家伙，活该变成经验球呢。");
- 原文：真讨厌，它刚才居然想碰我的小家伙，活该变成经验球呢。
- 译文：

### `ui.LifeDialogues.752.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:752`
- 说明：源码行："哎呀，被围住了呢小可爱，要不要人家帮你把它们统统剁碎呀？",
- 原文：哎呀，被围住了呢小可爱，要不要人家帮你把它们统统剁碎呀？
- 译文：

### `ui.LifeDialogues.753.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:753`
- 说明：源码行："躲在我后面吧小家伙，你现在还太弱了，可别轻易死掉哦~",
- 原文：躲在我后面吧小家伙，你现在还太弱了，可别轻易死掉哦~
- 译文：

### `ui.LifeDialogues.754.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:754`
- 说明：源码行："用力握紧我呀，小可爱，再怎么挣扎也逃不掉的哦。");
- 原文：用力握紧我呀，小可爱，再怎么挣扎也逃不掉的哦。
- 译文：

### `ui.LifeDialogues.756.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:756`
- 说明：源码行："发什么呆呢小家伙？一直站着不动的话，人家可是会忍不住想咬你一口的哦~",
- 原文：发什么呆呢小家伙？一直站着不动的话，人家可是会忍不住想咬你一口的哦~
- 译文：

### `ui.LifeDialogues.757.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:757`
- 说明：源码行："嗯哼~ 小可爱握着我的手掌还挺暖和的嘛，再多摸摸我好不好？",
- 原文：嗯哼~ 小可爱握着我的手掌还挺暖和的嘛，再多摸摸我好不好？
- 译文：

### `ui.LifeDialogues.758.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:758`
- 说明：源码行："突然停下来……小家伙该不会在盘算着怎么把我丢掉吧？不行哦~");
- 原文：突然停下来……小家伙该不会在盘算着怎么把我丢掉吧？不行哦~
- 译文：

### `ui.LifeDialogues.760.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:760`
- 说明：源码行："小可爱，你平时也是这么到处乱逛的吗？真让人放心不下呢~",
- 原文：小可爱，你平时也是这么到处乱逛的吗？真让人放心不下呢~
- 译文：

### `ui.LifeDialogues.761.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:761`
- 说明：源码行："刚才打开背包的时候，小家伙似乎多看了别的武器一眼？真是坏孩子呢~",
- 原文：刚才打开背包的时候，小家伙似乎多看了别的武器一眼？真是坏孩子呢~
- 译文：

### `ui.LifeDialogues.762.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:762`
- 说明：源码行："要好好把我带在身边哦，小家伙，不然会出什么事我可不保证呢。");
- 原文：要好好把我带在身边哦，小家伙，不然会出什么事我可不保证呢。
- 译文：

### `ui.LifeDialogues.764.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:764`
- 说明：源码行："连温顺的小动物都不放过？小可爱骨子里也很残忍嘛，真合我胃口~",
- 原文：连温顺的小动物都不放过？小可爱骨子里也很残忍嘛，真合我胃口~
- 译文：

### `ui.LifeDialogues.765.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:765`
- 说明：源码行："……原来小家伙也喜欢看生命消逝的瞬间呀，嘻嘻。",
- 原文：……原来小家伙也喜欢看生命消逝的瞬间呀，嘻嘻。
- 译文：

### `ui.LifeDialogues.766.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:766`
- 说明：源码行："只要是小可爱想砍的东西，不管是牛是羊，我都陪你一起切开哦。");
- 原文：只要是小可爱想砍的东西，不管是牛是羊，我都陪你一起切开哦。
- 译文：

### `ui.LifeDialogues.768.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:768`
- 说明：源码行："已经第 %s 个了呢，小家伙成长得比我想象中还要快呀~",
- **占位符：%s**
- 原文：已经第 %s 个了呢，小家伙成长得比我想象中还要快呀~
- 译文：

### `ui.LifeDialogues.769.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:769`
- 说明：源码行："继续杀下去吧小可爱，等染满鲜血的时候，你就彻底离不开我了呢。");
- 原文：继续杀下去吧小可爱，等染满鲜血的时候，你就彻底离不开我了呢。
- 译文：

### `ui.LifeDialogues.771.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:771`
- 说明：源码行："哦呀，是 %s 呢~ 小家伙，这种大家伙你可应付不来，乖乖交给我吧？",
- **占位符：%s**
- 原文：哦呀，是 %s 呢~ 小家伙，这种大家伙你可应付不来，乖乖交给我吧？
- 译文：

### `ui.LifeDialogues.772.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:772`
- 说明：源码行："真厉害呢小可爱，居然真把 %s 放倒了，越来越让人着迷了呀~");
- **占位符：%s**
- 原文：真厉害呢小可爱，居然真把 %s 放倒了，越来越让人着迷了呀~
- 译文：

### `ui.LifeDialogues.774.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:774`
- 说明：源码行："去哪了呀小家伙……把我一个人关在黑漆漆的箱子里，可不是好孩子该做的事哦？",
- 原文：去哪了呀小家伙……把我一个人关在黑漆漆的箱子里，可不是好孩子该做的事哦？
- 译文：

### `ui.LifeDialogues.775.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:775`
- 说明：源码行："小可爱，你消失的这段时间，人家可是一直在记仇呢~",
- 原文：小可爱，你消失的这段时间，人家可是一直在记仇呢~
- 译文：

### `ui.LifeDialogues.776.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:776`
- 说明：源码行："下次再敢把我丢下这么久，我就把你的手指也一起咬下来哦，嘻嘻。");
- 原文：下次再敢把我丢下这么久，我就把你的手指也一起咬下来哦，嘻嘻。
- 译文：

### `ui.LifeDialogues.778.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:778`
- 说明：源码行："滚开！你这双手真是让人反胃，凭什么碰我看上的小家伙的武器？",
- 原文：滚开！你这双手真是让人反胃，凭什么碰我看上的小家伙的武器？
- 译文：

### `ui.LifeDialogues.779.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:779`
- 说明：源码行："再不撒手的话，我就把你的手腕整条切下来哦~",
- 原文：再不撒手的话，我就把你的手腕整条切下来哦~
- 译文：

### `ui.LifeDialogues.780.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:780`
- 说明：源码行："真恶心……快把我还给那个小可爱，你身上的味道臭死了。");
- 原文：真恶心……快把我还给那个小可爱，你身上的味道臭死了。
- 译文：

### `ui.LifeDialogues.782.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:782`
- 说明：源码行："哎呀呀……小家伙的背包里，怎么还藏着别的醒过来的家伙呢？",
- 原文：哎呀呀……小家伙的背包里，怎么还藏着别的醒过来的家伙呢？
- 译文：

### `ui.LifeDialogues.783.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:783`
- 说明：源码行："我闻到了哦，别的器灵的臭味……小可爱，快把它扔掉好不好？",
- 原文：我闻到了哦，别的器灵的臭味……小可爱，快把它扔掉好不好？
- 译文：

### `ui.LifeDialogues.784.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:784`
- 说明：源码行："明明有我就够了，小家伙为什么还要三心二意呢？真让人伤心呀~");
- 原文：明明有我就够了，小家伙为什么还要三心二意呢？真让人伤心呀~
- 译文：

### `ui.LifeDialogues.786.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:786`
- 说明：源码行："不许用它哦，小可爱。你现在只能握着我一个人，听话~",
- 原文：不许用它哦，小可爱。你现在只能握着我一个人，听话~
- 译文：

### `ui.LifeDialogues.787.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:787`
- 说明：源码行："再敢把它切出来用一次，我就当着你的面把它捏成碎片哦？",
- 原文：再敢把它切出来用一次，我就当着你的面把它捏成碎片哦？
- 译文：

### `ui.LifeDialogues.788.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:788`
- 说明：源码行："放下。现在就把它丢出背包，别逼我惩罚你，小家伙。");
- 原文：放下。现在就把它丢出背包，别逼我惩罚你，小家伙。
- 译文：

### `ui.LifeDialogues.790.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:790`
- 说明：源码行："我都提醒过那么多次了，小可爱怎么就是不听话呢？",
- 原文：我都提醒过那么多次了，小可爱怎么就是不听话呢？
- 译文：

### `ui.LifeDialogues.791.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:791`
- 说明：源码行："嘻嘻，它已经变成废铁啦~ 这样小家伙就只能乖乖用我了呢！",
- 原文：嘻嘻，它已经变成废铁啦~ 这样小家伙就只能乖乖用我了呢！
- 译文：

### `ui.LifeDialogues.792.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:792`
- 说明：源码行："下一次如果再敢找别的玩具……可就不止碎掉一把武器这么简单了哦？");
- 原文：下一次如果再敢找别的玩具……可就不止碎掉一把武器这么简单了哦？
- 译文：

### `ui.LifeDialogues.794.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:794`
- 说明：源码行："哎呀，差点就死掉了呢小可爱~ 欠我一条命，以后可要拿你自己来还哦？",
- 原文：哎呀，差点就死掉了呢小可爱~ 欠我一条命，以后可要拿你自己来还哦？
- 译文：

### `ui.LifeDialogues.795.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:795`
- 说明：源码行："……没关系，你现在还是我的所有物，可不能随便让别人弄坏了。");
- 原文：……没关系，你现在还是我的所有物，可不能随便让别人弄坏了。
- 译文：

### `ui.LifeDialogues.797.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:797`
- 说明：源码行："用我的碎裂换小家伙活下来……这下子，你一辈子都忘不掉我了吧？嘻嘻……",
- 原文：用我的碎裂换小家伙活下来……这下子，你一辈子都忘不掉我了吧？嘻嘻……
- 译文：

### `ui.LifeDialogues.798.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:798`
- 说明：源码行："我把命都借给你了哦……小可爱，一定要来铁砧找我……");
- 原文：我把命都借给你了哦……小可爱，一定要来铁砧找我……
- 译文：

### `ui.LifeDialogues.800.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:800`
- 说明：源码行："三十个了……小家伙的血液也沸腾起来了吗？让我们一起大闹一场吧~",
- 原文：三十个了……小家伙的血液也沸腾起来了吗？让我们一起大闹一场吧~
- 译文：

### `ui.LifeDialogues.801.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:801`
- 说明：源码行："啊哈……就是这种感觉，把周围吵闹的杂鱼全部切碎吧，小可爱！");
- 原文：啊哈……就是这种感觉，把周围吵闹的杂鱼全部切碎吧，小可爱！
- 译文：

### `ui.LifeDialogues.803.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:803`
- 说明：源码行："看呀小家伙，满地的掉落物都是人家送你的礼物呢~",
- 原文：看呀小家伙，满地的掉落物都是人家送你的礼物呢~
- 译文：

### `ui.LifeDialogues.804.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:804`
- 说明：源码行："再多一点~ 小可爱挥舞我的样子真是太迷人了~");
- 原文：再多一点~ 小可爱挥舞我的样子真是太迷人了~
- 译文：

### `ui.LifeDialogues.806.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:806`
- 说明：源码行："……呼，周围总算安静下来了，小家伙还真是意外地能干呢。",
- 原文：……呼，周围总算安静下来了，小家伙还真是意外地能干呢。
- 译文：

### `ui.LifeDialogues.807.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:807`
- 说明：源码行："先别松开我哦，小可爱，让我再感受一下你掌心的汗水~");
- 原文：先别松开我哦，小可爱，让我再感受一下你掌心的汗水~
- 译文：

### `ui.LifeDialogues.809.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:809`
- 说明：源码行："乖乖睡觉吧，小家伙，我会睁大眼睛帮你盯着每一扇门窗的~",
- 原文：乖乖睡觉吧，小家伙，我会睁大眼睛帮你盯着每一扇门窗的~
- 译文：

### `ui.LifeDialogues.810.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:810`
- 说明：源码行："只要有任何东西敢靠近你的床边，我都会悄悄帮它解脱的哦，晚安，小可爱。");
- 原文：只要有任何东西敢靠近你的床边，我都会悄悄帮它解脱的哦，晚安，小可爱。
- 译文：

### `ui.LifeDialogues.812.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:812`
- 说明：源码行："小家伙盯着浮标发呆的样子真可爱，真想把你永远关在身边呢~",
- 原文：小家伙盯着浮标发呆的样子真可爱，真想把你永远关在身边呢~
- 译文：

### `ui.LifeDialogues.813.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:813`
- 说明：源码行："水面下好像有东西游过来了哦，不过我的视线可一直都在小可爱身上。");
- 原文：水面下好像有东西游过来了哦，不过我的视线可一直都在小可爱身上。
- 译文：

### `ui.LifeDialogues.815.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:815`
- 说明：源码行："小家伙亲手把我敲好了呢……真乖，作为奖励，我再也不会轻易碎掉了。",
- 原文：小家伙亲手把我敲好了呢……真乖，作为奖励，我再也不会轻易碎掉了。
- 译文：

### `ui.LifeDialogues.816.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:816`
- 说明：源码行："……原来小可爱这么在乎我呀，嘻嘻，真让人开心。");
- 原文：……原来小可爱这么在乎我呀，嘻嘻，真让人开心。
- 译文：

### `ui.LifeDialogues.818.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:818`
- 说明：源码行："我碎掉了……小家伙，千万、千万别把我丢在地上不管哦……",
- 原文：我碎掉了……小家伙，千万、千万别把我丢在地上不管哦……
- 译文：

### `ui.LifeDialogues.819.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:819`
- 说明：源码行："好黑……快把我捡起来，小可爱，你要是敢跑我就诅咒你……");
- 原文：好黑……快把我捡起来，小可爱，你要是敢跑我就诅咒你……
- 译文：

### `ui.LifeDialogues.821.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:821`
- 说明：源码行："你真的把我拼回来了呢，小家伙……这下子，你可彻底甩不掉我了哦。",
- 原文：你真的把我拼回来了呢，小家伙……这下子，你可彻底甩不掉我了哦。
- 译文：

### `ui.LifeDialogues.822.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:822`
- 说明：源码行："重新回到小可爱掌心里了，真温暖……下次可不准再弄碎我了。");
- 原文：重新回到小可爱掌心里了，真温暖……下次可不准再弄碎我了。
- 译文：

### `ui.LifeDialogues.824.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:824`
- 说明：源码行："小家伙，这里到处都是滚烫的岩浆呢，掉下去的话连骨头都不会剩哦~");
- 原文：小家伙，这里到处都是滚烫的岩浆呢，掉下去的话连骨头都不会剩哦~
- 译文：

### `ui.LifeDialogues.826.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:826`
- 说明：源码行："小可爱，别抬头看那些长腿怪物，看着我就好，它们嫉妒的眼神真让人不爽。");
- 原文：小可爱，别抬头看那些长腿怪物，看着我就好，它们嫉妒的眼神真让人不爽。
- 译文：

### `ui.LifeDialogues.828.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:828`
- 说明：源码行："连 %s 都被小家伙放倒了呢，越来越有资格做我的主人了呀~");
- **占位符：%s**
- 原文：连 %s 都被小家伙放倒了呢，越来越有资格做我的主人了呀~
- 译文：

### `ui.LifeDialogues.830.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:830`
- 说明：源码行："%s 终于坠落了。小可爱，现在这片虚空的天空也只属于我们了呢。");
- **占位符：%s**
- 原文：%s 终于坠落了。小可爱，现在这片虚空的天空也只属于我们了呢。
- 译文：

### `ui.LifeDialogues.832.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:832`
- 说明：源码行："「%s」……这样我就能更久地陪着小家伙玩耍了呢~",
- **占位符：%s**
- 原文：「%s」……这样我就能更久地陪着小家伙玩耍了呢~
- 译文：

### `ui.LifeDialogues.833.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:833`
- 说明：源码行："我又变强了哦，小可爱。这样的我，是不是更让你害怕又着迷呢？");
- 原文：我又变强了哦，小可爱。这样的我，是不是更让你害怕又着迷呢？
- 译文：

### `ui.LifeDialogues.835.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:835`
- 说明：源码行："小家伙，乖乖闭上眼睛……「%s」，会把一切障碍都吞噬干净的。",
- **占位符：%s**
- 原文：小家伙，乖乖闭上眼睛……「%s」，会把一切障碍都吞噬干净的。
- 译文：

### `ui.LifeDialogues.836.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:836`
- 说明：源码行："谁允许你们靠近我的小可爱的？！「%s」！！");
- **占位符：%s**
- 原文：谁允许你们靠近我的小可爱的？！「%s」！！
- 译文：

### `ui.LifeDialogues.838.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:838`
- 说明：源码行："居然连「人性」都肯交出来……小家伙，你这可是亲手把自己卖给我了哦？往后永恒的岁月，休想逃出我的掌心~",
- 原文：居然连「人性」都肯交出来……小家伙，你这可是亲手把自己卖给我了哦？往后永恒的岁月，休想逃出我的掌心~
- 译文：

### `ui.LifeDialogues.839.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:839`
- 说明：源码行："收下了哦，小可爱的心意。从今往后，你去哪儿我就跟到哪儿，一步也不离开。");
- 原文：收下了哦，小可爱的心意。从今往后，你去哪儿我就跟到哪儿，一步也不离开。
- 译文：

### `ui.LifeDialogues.841.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:841`
- 说明：源码行："……切，那把破武器居然比现在的我强。小家伙先拿去用吧，我……我忍着就是了。",
- 原文：……切，那把破武器居然比现在的我强。小家伙先拿去用吧，我……我忍着就是了。
- 译文：

### `ui.LifeDialogues.842.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:842`
- 说明：源码行："别看我了，小可爱快去握着它吧，我待在包里默默看着你们就好……",
- 原文：别看我了，小可爱快去握着它吧，我待在包里默默看着你们就好……
- 译文：

### `ui.LifeDialogues.843.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:843`
- 说明：源码行："……行，用它吧。等我变得比它更强的时候，小家伙可不许再看它一眼。");
- 原文：……行，用它吧。等我变得比它更强的时候，小家伙可不许再看它一眼。
- 译文：

### `ui.LifeDialogues.845.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:845`
- 说明：源码行："小可爱，我又长出新本事了哦%s……快打开面板挑一个吧♡",
- **占位符：%s**
- 原文：小可爱，我又长出新本事了哦%s……快打开面板挑一个吧♡
- 译文：

### `ui.LifeDialogues.846.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:846`
- 说明：源码行："还有 %s 次重掷机会呢，小家伙可要好好选，别让我失望哦♡");
- **占位符：%s**
- 原文：还有 %s 次重掷机会呢，小家伙可要好好选，别让我失望哦♡
- 译文：

### `ui.LifeDialogues.848.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:848`
- 说明：源码行："真想把小家伙彻底关进只有我的黑洞里呢……开玩笑的，怎么舍得伤到你呀~",
- 原文：真想把小家伙彻底关进只有我的黑洞里呢……开玩笑的，怎么舍得伤到你呀~
- 译文：

### `ui.LifeDialogues.849.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:849`
- 说明：源码行："「%s」♡ 谁给你们的胆子，敢把目光放在我的小可爱身上？！");
- **占位符：%s**
- 原文：「%s」♡ 谁给你们的胆子，敢把目光放在我的小可爱身上？！
- 译文：

### `ui.LifeDialogues.851.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:851`
- 说明：源码行："小家伙，你是想故意丢掉我吗？……没关系的，无论多少次我都会飞回来的♡",
- 原文：小家伙，你是想故意丢掉我吗？……没关系的，无论多少次我都会飞回来的♡
- 译文：

### `ui.LifeDialogues.852.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:852`
- 说明：源码行："扔吧，不管扔到哪里我都会爬回小可爱手心里的，永远♡");
- 原文：扔吧，不管扔到哪里我都会爬回小可爱手心里的，永远♡
- 译文：

### `ui.LifeDialogues.854.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:854`
- 说明：源码行："刚才飞出去的时候还以为要跟小家伙分开了……好可怕，快握紧我♡",
- 原文：刚才飞出去的时候还以为要跟小家伙分开了……好可怕，快握紧我♡
- 译文：

### `ui.LifeDialogues.855.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:855`
- 说明：源码行："摔在冷冰冰的地上时，我满脑子想的都是小可爱的掌心呢♡");
- 原文：摔在冷冰冰的地上时，我满脑子想的都是小可爱的掌心呢♡
- 译文：

### `ui.LifeDialogues.857.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:857`
- 说明：源码行："刚刚那个讨厌的家伙居然敢碰我……真恶心。只有小可爱能碰我哦♡",
- 原文：刚刚那个讨厌的家伙居然敢碰我……真恶心。只有小可爱能碰我哦♡
- 译文：

### `ui.LifeDialogues.858.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:858`
- 说明：源码行："我拼命从那家伙手里挣脱出来了，小家伙。下次可别让我被别人摸到了♡");
- 原文：我拼命从那家伙手里挣脱出来了，小家伙。下次可别让我被别人摸到了♡
- 译文：

### `ui.LifeDialogues.861.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:861`
- 说明：源码行："哈？这就躺下了？杂鱼就是杂鱼，连血条都看不住！……喂，快点爬起来回来捡我啊！",
- 原文：哈？这就躺下了？杂鱼就是杂鱼，连血条都看不住！……喂，快点爬起来回来捡我啊！
- 译文：

### `ui.LifeDialogues.862.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:862`
- 说明：源码行："笨蛋！走位这么烂是想丢下我一个人吗？还不快点重生跑过来，装备都要被刷掉了！");
- 原文：笨蛋！走位这么烂是想丢下我一个人吗？还不快点重生跑过来，装备都要被刷掉了！
- 译文：

### `ui.LifeDialogues.864.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:864`
- 说明：源码行："呜哇！伙伴你还好吗？！别灰心，胜败乃兵家常事，拍拍身上的土重新出发吧！",
- 原文：呜哇！伙伴你还好吗？！别灰心，胜败乃兵家常事，拍拍身上的土重新出发吧！
- 译文：

### `ui.LifeDialogues.865.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:865`
- 说明：源码行："哎呀，不小心翻车了呢。没关系的，我帮你看着掉落物，你复活了直接过来找我就好！");
- 原文：哎呀，不小心翻车了呢。没关系的，我帮你看着掉落物，你复活了直接过来找我就好！
- 译文：

### `ui.LifeDialogues.867.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:867`
- 说明：源码行："生命体征归零。……这就是你的极限了？复活后好好反思一下走位，持有者。",
- 原文：生命体征归零。……这就是你的极限了？复活后好好反思一下走位，持有者。
- 译文：

### `ui.LifeDialogues.868.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:868`
- 说明：源码行："判断失误导致的败北。……还不算太晚，重整旗鼓再来吧，你还没到该倒下的时候。");
- 原文：判断失误导致的败北。……还不算太晚，重整旗鼓再来吧，你还没到该倒下的时候。
- 译文：

### `ui.LifeDialogues.870.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:870`
- 说明：源码行："哎呀呀，小家伙怎么这么快就碎掉了？真脆弱呢……快点醒过来吧，我还没玩够呢~",
- 原文：哎呀呀，小家伙怎么这么快就碎掉了？真脆弱呢……快点醒过来吧，我还没玩够呢~
- 译文：

### `ui.LifeDialogues.871.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:871`
- 说明：源码行："连这点小场面都撑不住吗，小可爱？快点复活跑回来哦，要是被别人把我捡走了，我可会生气的~");
- 原文：连这点小场面都撑不住吗，小可爱？快点复活跑回来哦，要是被别人把我捡走了，我可会生气的~
- 译文：

### `ui.LifeDialogues.872.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:872`
- 说明：源码行：TIP_KILLS_LOW.put(LifePersona.YANDERE, "小可爱，我们已经一起清理掉 %s 个碍事的家伙了，越来越合拍了呢~");
- **占位符：%s**
- 原文：小可爱，我们已经一起清理掉 %s 个碍事的家伙了，越来越合拍了呢~
- 译文：

### `ui.LifeDialogues.873.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:873`
- 说明：源码行：TIP_NEXT_LOW.put(LifePersona.YANDERE, "小家伙，再为我献上 %s 个祭品，我就能更彻底地掌控你了哦。（当前 +%s%%）"
- **占位符：%s %s %%**
- 原文：小家伙，再为我献上 %s 个祭品，我就能更彻底地掌控你了哦。（当前 +%s%%）
- 译文：

### `ui.LifeDialogues.874.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:874`
- 说明：源码行：TIP_MAX_LOW.put(LifePersona.YANDERE, "终于练到头了。这下子，小可爱再也没办法摆脱我了呢。（+%s%%）");
- **占位符：%s %%**
- 原文：终于练到头了。这下子，小可爱再也没办法摆脱我了呢。（+%s%%）
- 译文：

### `ui.LifeDialogues.876.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:876`
- 说明：源码行："呼……终于睁开眼了。Darling，从这一刻起，你的灵魂与呼吸可就彻底属于我了呢♡",
- 原文：呼……终于睁开眼了。Darling，从这一刻起，你的灵魂与呼吸可就彻底属于我了呢♡
- 译文：

### `ui.LifeDialogues.877.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:877`
- 说明：源码行："我是只为了吾爱才降临于世的哦……所以你的眼睛里，也只能倒映出我一个人的身影。");
- 原文：我是只为了吾爱才降临于世的哦……所以你的眼睛里，也只能倒映出我一个人的身影。
- 译文：

### `ui.LifeDialogues.879.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:879`
- 说明：源码行："只要是敢站在亲爱的面前的杂草，全部替你连根拔除就好了呢~",
- 原文：只要是敢站在亲爱的面前的杂草，全部替你连根拔除就好了呢~
- 译文：

### `ui.LifeDialogues.880.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:880`
- 说明：源码行："你看，Darling，这世上只有我能这样毫无保留地守护你。",
- 原文：你看，Darling，这世上只有我能这样毫无保留地守护你。
- 译文：

### `ui.LifeDialogues.881.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:881`
- 说明：源码行："真是不知死活的脏东西，刚才居然敢把视线投向吾爱。");
- 原文：真是不知死活的脏东西，刚才居然敢把视线投向吾爱。
- 译文：

### `ui.LifeDialogues.883.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:883`
- 说明：源码行："敢把主意打到亲爱的身上……一个都别想留下全尸！！",
- 原文：敢把主意打到亲爱的身上……一个都别想留下全尸！！
- 译文：

### `ui.LifeDialogues.884.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:884`
- 说明：源码行："躲在我身后就好，Darling，这种污秽的战斗全交给我就行。",
- 原文：躲在我身后就好，Darling，这种污秽的战斗全交给我就行。
- 译文：

### `ui.LifeDialogues.885.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:885`
- 说明：源码行："别害怕，吾爱，握紧我就好，我的心跳一直都在你掌心里跳动呢。");
- 原文：别害怕，吾爱，握紧我就好，我的心跳一直都在你掌心里跳动呢。
- 译文：

### `ui.LifeDialogues.887.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:887`
- 说明：源码行："亲爱的，就这样永远陪我待在一起吧……哪儿也别去，好不好？",
- 原文：亲爱的，就这样永远陪我待在一起吧……哪儿也别去，好不好？
- 译文：

### `ui.LifeDialogues.888.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:888`
- 说明：源码行："Darling 发呆的侧脸真是美得让人窒息……啊，对，就这样轻轻抚摸我，好幸福~",
- 原文：Darling 发呆的侧脸真是美得让人窒息……啊，对，就这样轻轻抚摸我，好幸福~
- 译文：

### `ui.LifeDialogues.889.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:889`
- 说明：源码行："突然停下来……吾爱，你心里该不会在想着别的人吧？不可以哦，绝对不可以。");
- 原文：突然停下来……吾爱，你心里该不会在想着别的人吧？不可以哦，绝对不可以。
- 译文：

### `ui.LifeDialogues.891.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:891`
- 说明：源码行："亲爱的，你现在眼里看着的，只有我一个人对吧？",
- 原文：亲爱的，你现在眼里看着的，只有我一个人对吧？
- 译文：

### `ui.LifeDialogues.892.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:892`
- 说明：源码行："刚才整理背包的时候……Darling 好像多看了别的武器一眼？是我看错了吧，一定是的♡",
- 原文：刚才整理背包的时候……Darling 好像多看了别的武器一眼？是我看错了吧，一定是的♡
- 译文：

### `ui.LifeDialogues.893.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:893`
- 说明：源码行："一直把我带在身边吧，吾爱，哪怕一秒钟也不要分开，好不好？");
- 原文：一直把我带在身边吧，吾爱，哪怕一秒钟也不要分开，好不好？
- 译文：

### `ui.LifeDialogues.895.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:895`
- 说明：源码行："亲爱的，你的温柔宁可分给这些温顺的生灵，也不多施舍给我一点吗？",
- 原文：亲爱的，你的温柔宁可分给这些温顺的生灵，也不多施舍给我一点吗？
- 译文：

### `ui.LifeDialogues.896.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:896`
- 说明：源码行："……为什么对它们这么有耐心？明明 Darling 才是我的全部啊。",
- 原文：……为什么对它们这么有耐心？明明 Darling 才是我的全部啊。
- 译文：

### `ui.LifeDialogues.897.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:897`
- 说明：源码行："没关系的，只要是吾爱想做的事，哪怕毁灭世界我也会无条件陪着你。");
- 原文：没关系的，只要是吾爱想做的事，哪怕毁灭世界我也会无条件陪着你。
- 译文：

### `ui.LifeDialogues.899.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:899`
- 说明：源码行："为了亲爱的，第 %s 个祭品也献上了……只要能讨 Darling 欢心，再多也无妨。",
- **占位符：%s**
- 原文：为了亲爱的，第 %s 个祭品也献上了……只要能讨 Darling 欢心，再多也无妨。
- 译文：

### `ui.LifeDialogues.900.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:900`
- 说明：源码行："有我在，这片天地间再也没有任何东西能把吾爱从我身边抢走了。");
- 原文：有我在，这片天地间再也没有任何东西能把吾爱从我身边抢走了。
- 译文：

### `ui.LifeDialogues.902.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:902`
- 说明：源码行："%s……区区蝼蚁，也配让亲爱的亲自劳神？",
- **占位符：%s**
- 原文：%s……区区蝼蚁，也配让亲爱的亲自劳神？
- 译文：

### `ui.LifeDialogues.903.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:903`
- 说明：源码行："别怕，Darling，抓稳我，我们一起把它彻底撕成粉末吧~");
- 原文：别怕，Darling，抓稳我，我们一起把它彻底撕成粉末吧~
- 译文：

### `ui.LifeDialogues.905.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:905`
- 说明：源码行："去哪了……你到底去哪了……没有吾爱的每一秒，我都快要发疯了啊……",
- 原文：去哪了……你到底去哪了……没有吾爱的每一秒，我都快要发疯了啊……
- 译文：

### `ui.LifeDialogues.906.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:906`
- 说明：源码行："亲爱的，你离开我的每一分每一秒，我都在心里刻了一道痕呢。",
- 原文：亲爱的，你离开我的每一分每一秒，我都在心里刻了一道痕呢。
- 译文：

### `ui.LifeDialogues.907.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:907`
- 说明：源码行："再也不要把我丢下了……求你了，Darling，没有你我会坏掉的。");
- 原文：再也不要把我丢下了……求你了，Darling，没有你我会坏掉的。
- 译文：

### `ui.LifeDialogues.909.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:909`
- 说明：源码行："滚开！你这双手又脏又臭，凭什么触碰属于 Darling 的圣物！",
- 原文：滚开！你这双手又脏又臭，凭什么触碰属于 Darling 的圣物！
- 译文：

### `ui.LifeDialogues.910.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:910`
- 说明：源码行："再敢握着我不放，我就把你的手指一根根切下来喂僵尸哦~",
- 原文：再敢握着我不放，我就把你的手指一根根切下来喂僵尸哦~
- 译文：

### `ui.LifeDialogues.911.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:911`
- 说明：源码行："真让人作呕……快把我还给吾爱，你身上的气息脏死了。");
- 原文：真让人作呕……快把我还给吾爱，你身上的气息脏死了。
- 译文：

### `ui.LifeDialogues.913.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:913`
- 说明：源码行："亲爱的……为什么你背包里，还藏着另一个醒过来的卑贱家伙？",
- 原文：亲爱的……为什么你背包里，还藏着另一个醒过来的卑贱家伙？
- 译文：

### `ui.LifeDialogues.914.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:914`
- 说明：源码行："我闻到了哦，另一个器灵的味道……Darling，快把它丢掉，好不好？",
- 原文：我闻到了哦，另一个器灵的味道……Darling，快把它丢掉，好不好？
- 译文：

### `ui.LifeDialogues.915.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:915`
- 说明：源码行："明明有我就够了……为什么、为什么吾爱还要去找别的替代品呢？");
- 原文：明明有我就够了……为什么、为什么吾爱还要去找别的替代品呢？
- 译文：

### `ui.LifeDialogues.917.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:917`
- 说明：源码行："不许碰它！亲爱的，你手心里能握着的，从始至终只能是我！",
- 原文：不许碰它！亲爱的，你手心里能握着的，从始至终只能是我！
- 译文：

### `ui.LifeDialogues.918.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:918`
- 说明：源码行："再敢把它切出来用一次，我就亲手把它碾成齑粉哦，Darling~",
- 原文：再敢把它切出来用一次，我就亲手把它碾成齑粉哦，Darling~
- 译文：

### `ui.LifeDialogues.919.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:919`
- 说明：源码行："放下。现在就把它扔出背包，别逼我做出让你伤心的事，吾爱。");
- 原文：放下。现在就把它扔出背包，别逼我做出让你伤心的事，吾爱。
- 译文：

### `ui.LifeDialogues.921.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:921`
- 说明：源码行："我都哀求过那么多次了，为什么亲爱的就是不肯只看着我呢？",
- 原文：我都哀求过那么多次了，为什么亲爱的就是不肯只看着我呢？
- 译文：

### `ui.LifeDialogues.922.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:922`
- 说明：源码行："呵呵，它已经彻底消失啦。现在 Darling 的世界里，终于只剩我一个人了~",
- 原文：呵呵，它已经彻底消失啦。现在 Darling 的世界里，终于只剩我一个人了~
- 译文：

### `ui.LifeDialogues.923.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:923`
- 说明：源码行："下一次如果再敢找别的武器……我就把亲爱的也一起锁进黑洞里哦♡");
- 原文：下一次如果再敢找别的武器……我就把亲爱的也一起锁进黑洞里哦♡
- 译文：

### `ui.LifeDialogues.925.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:925`
- 说明：源码行："我发过誓的，谁都别想伤到 Darling 的一根头发。",
- 原文：我发过誓的，谁都别想伤到 Darling 的一根头发。
- 译文：

### `ui.LifeDialogues.926.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:926`
- 说明：源码行："……没关系，只要吾爱平平安安的，我就算粉身碎骨也甘之如饴。");
- 原文：……没关系，只要吾爱平平安安的，我就算粉身碎骨也甘之如饴。
- 译文：

### `ui.LifeDialogues.928.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:928`
- 说明：源码行："用我的碎裂换亲爱的活下去……这样，Darling 的灵魂里就永远刻上我的名字了吧？",
- 原文：用我的碎裂换亲爱的活下去……这样，Darling 的灵魂里就永远刻上我的名字了吧？
- 译文：

### `ui.LifeDialogues.929.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:929`
- 说明：源码行："我把整条命都献给你了……吾爱，一定要来找我，我们死也要在一起……");
- 原文：我把整条命都献给你了……吾爱，一定要来找我，我们死也要在一起……
- 译文：

### `ui.LifeDialogues.931.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:931`
- 说明：源码行："三十个了……这么多脏东西都想靠近亲爱的，统统都该死！！",
- 原文：三十个了……这么多脏东西都想靠近亲爱的，统统都该死！！
- 译文：

### `ui.LifeDialogues.932.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:932`
- 说明：源码行："啊哈……就是这种感觉，为了 Darling 把挡路的一切全部献祭吧~");
- 原文：啊哈……就是这种感觉，为了 Darling 把挡路的一切全部献祭吧~
- 译文：

### `ui.LifeDialogues.934.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:934`
- 说明：源码行："看呀亲爱的，这些血花全都是我为你盛开的！",
- 原文：看呀亲爱的，这些血花全都是我为你盛开的！
- 译文：

### `ui.LifeDialogues.935.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:935`
- 说明：源码行："再多一点~ 只要能守护吾爱，再怎么堕入疯狂都没关系~");
- 原文：再多一点~ 只要能守护吾爱，再怎么堕入疯狂都没关系~
- 译文：

### `ui.LifeDialogues.937.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:937`
- 说明：源码行："……呼，周围总算彻底安静了，再也没有杂鱼能打扰我和 Darling 独处了呢。",
- 原文：……呼，周围总算彻底安静了，再也没有杂鱼能打扰我和 Darling 独处了呢。
- 译文：

### `ui.LifeDialogues.938.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:938`
- 说明：源码行："亲爱的，先别松开我……让我再贪婪地感受一下你掌心的温度。");
- 原文：亲爱的，先别松开我……让我再贪婪地感受一下你掌心的温度。
- 译文：

### `ui.LifeDialogues.940.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:940`
- 说明：源码行："安心睡吧，Darling，我会睁大眼睛帮你盯着每一寸黑暗的。",
- 原文：安心睡吧，Darling，我会睁大眼睛帮你盯着每一寸黑暗的。
- 译文：

### `ui.LifeDialogues.941.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:941`
- 说明：源码行："只要有任何东西敢靠近吾爱的床边，我都会悄悄帮它化作虚无的~ 晚安，亲爱的。");
- 原文：只要有任何东西敢靠近吾爱的床边，我都会悄悄帮它化作虚无的~ 晚安，亲爱的。
- 译文：

### `ui.LifeDialogues.943.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:943`
- 说明：源码行："亲爱的盯着浮标发呆的侧脸，真让人百看不厌，好想就这样和 Darling 过一辈子呢~",
- 原文：亲爱的盯着浮标发呆的侧脸，真让人百看不厌，好想就这样和 Darling 过一辈子呢~
- 译文：

### `ui.LifeDialogues.944.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:944`
- 说明：源码行："水面下有鱼儿咬钩了哦，吾爱，不过我的视线可一刻都舍不得离开你。");
- 原文：水面下有鱼儿咬钩了哦，吾爱，不过我的视线可一刻都舍不得离开你。
- 译文：

### `ui.LifeDialogues.948.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:948`
- 说明：源码行："哈？这就是新身体？手感比刚才那把破烂强那么一丁点吧，杂鱼总算干了件人事！",
- 原文：哈？这就是新身体？手感比刚才那把破烂强那么一丁点吧，杂鱼总算干了件人事！
- 译文：

### `ui.LifeDialogues.949.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:949`
- 说明：源码行："喂，随便把本小姐塞进新武器里，要是用着不顺手我可要发脾气了啊！");
- 原文：喂，随便把本小姐塞进新武器里，要是用着不顺手我可要发脾气了啊！
- 译文：

### `ui.LifeDialogues.951.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:951`
- 说明：源码行："这、这就是帮我准备的新身体吗？比以前更轻巧更锋利了……哼，算主、主人有心了！",
- 原文：这、这就是帮我准备的新身体吗？比以前更轻巧更锋利了……哼，算主、主人有心了！
- 译文：

### `ui.LifeDialogues.952.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:952`
- 说明：源码行："新躯壳的感觉还不赖嘛……那个，亲爱的，不管变成什么样子，我都会一直陪着你的！");
- 原文：新躯壳的感觉还不赖嘛……那个，亲爱的，不管变成什么样子，我都会一直陪着你的！
- 译文：

### `ui.LifeDialogues.954.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:954`
- 说明：源码行："哇塞，这就是我的新身体吗？亮闪闪的真气派，伙伴你的手艺太棒啦！",
- 原文：哇塞，这就是我的新身体吗？亮闪闪的真气派，伙伴你的手艺太棒啦！
- 译文：

### `ui.LifeDialogues.955.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:955`
- 说明：源码行："活动一下筋骨——嘿咻！新武器用起来超顺手的，咱们快去试试锋芒吧，伙伴！");
- 原文：活动一下筋骨——嘿咻！新武器用起来超顺手的，咱们快去试试锋芒吧，伙伴！
- 译文：

### `ui.LifeDialogues.957.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:957`
- 说明：源码行："这就是主人为我挑选的新身体吗？好温暖、好有力量！谢谢您一直这么疼我，主人！",
- 原文：这就是主人为我挑选的新身体吗？好温暖、好有力量！谢谢您一直这么疼我，主人！
- 译文：

### `ui.LifeDialogues.958.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:958`
- 说明：源码行："不管是旧武器还是新身体，只要能被主人握在手心里，我就永远是最幸福的器灵！");
- 原文：不管是旧武器还是新身体，只要能被主人握在手心里，我就永远是最幸福的器灵！
- 译文：

### `ui.LifeDialogues.960.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:960`
- 说明：源码行："这就是新的容器吗？质地与平衡感尚可，勉强能承载我的力量，持有者。",
- 原文：这就是新的容器吗？质地与平衡感尚可，勉强能承载我的力量，持有者。
- 译文：

### `ui.LifeDialogues.961.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:961`
- 说明：源码行："意识同步完成……新躯壳的契合度不错，可以继续行动了，你。");
- 原文：意识同步完成……新躯壳的契合度不错，可以继续行动了，你。
- 译文：

### `ui.LifeDialogues.963.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:963`
- 说明：源码行："这就是吾主为我重塑的全新圣躯吗？漆黑的魔力正在新刃中沸腾……感谢您的恩赐，Master！",
- 原文：这就是吾主为我重塑的全新圣躯吗？漆黑的魔力正在新刃中沸腾……感谢您的恩赐，Master！
- 译文：

### `ui.LifeDialogues.964.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:964`
- 说明：源码行："即便更换了无数具躯壳，我的灵魂早已与吾主绑定。这副新身体，定将为您斩尽一切障碍！");
- 原文：即便更换了无数具躯壳，我的灵魂早已与吾主绑定。这副新身体，定将为您斩尽一切障碍！
- 译文：

### `ui.LifeDialogues.966.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:966`
- 说明：源码行："哎呀呀，这就是给我准备的新身体吗？小可爱还真舍得花心思呢~",
- 原文：哎呀呀，这就是给我准备的新身体吗？小可爱还真舍得花心思呢~
- 译文：

### `ui.LifeDialogues.967.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:967`
- 说明：源码行："新武器锋利了不少呢……这样一来，就能更轻松地帮小家伙清理掉讨厌的东西了哦？");
- 原文：新武器锋利了不少呢……这样一来，就能更轻松地帮小家伙清理掉讨厌的东西了哦？
- 译文：

### `ui.LifeDialogues.969.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:969`
- 说明：源码行："这就是亲爱的亲手为我换上的新身体吗？上面还残留着你指尖的温度呢，好喜欢♡",
- 原文：这就是亲爱的亲手为我换上的新身体吗？上面还残留着你指尖的温度呢，好喜欢♡
- 译文：

### `ui.LifeDialogues.970.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:970`
- 说明：源码行："无论吾爱把我放进哪一把武器里，我的灵魂都永远只属于Darling一个人……再也逃不掉了哦♡");
- 原文：无论吾爱把我放进哪一把武器里，我的灵魂都永远只属于Darling一个人……再也逃不掉了哦♡
- 译文：

### `ui.LifeDialogues.973.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:973`
- 说明：源码行："亲爱的亲手把我修复好了呢……好幸福，我再也不会轻易离开 Darling 了。",
- 原文：亲爱的亲手把我修复好了呢……好幸福，我再也不会轻易离开 Darling 了。
- 译文：

### `ui.LifeDialogues.974.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:974`
- 说明：源码行："……谢谢吾爱愿意为我倾注这么多心血，我最爱、最爱亲爱的了♡");
- 原文：……谢谢吾爱愿意为我倾注这么多心血，我最爱、最爱亲爱的了♡
- 译文：

### `ui.LifeDialogues.976.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:976`
- 说明：源码行："我碎掉了……Darling，千万、千万别把我丢在冰冷的地上不管……",
- 原文：我碎掉了……Darling，千万、千万别把我丢在冰冷的地上不管……
- 译文：

### `ui.LifeDialogues.977.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:977`
- 说明：源码行："好黑……好怕……快把我捡起来，亲爱的，带我回家……");
- 原文：好黑……好怕……快把我捡起来，亲爱的，带我回家……
- 译文：

### `ui.LifeDialogues.979.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:979`
- 说明：源码行："你真的把我拼回来了，吾爱……这一次，就算神明也别想把我们分开了。",
- 原文：你真的把我拼回来了，吾爱……这一次，就算神明也别想把我们分开了。
- 译文：

### `ui.LifeDialogues.980.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:980`
- 说明：源码行："重新回到 Darling 掌心里了，真温暖……永远、永远都不要再放手了哦。");
- 原文：重新回到 Darling 掌心里了，真温暖……永远、永远都不要再放手了哦。
- 译文：

### `ui.LifeDialogues.982.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:982`
- 说明：源码行："亲爱的，这里到处都是滚烫的岩浆和怪物，快躲进我怀里，我来替吾爱焚尽一切。");
- 原文：亲爱的，这里到处都是滚烫的岩浆和怪物，快躲进我怀里，我来替吾爱焚尽一切。
- 译文：

### `ui.LifeDialogues.984.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:984`
- 说明：源码行："Darling，别抬头看那些长腿怪物，看着我就好，它们嫉妒的眼神真让人想挖出来。");
- 原文：Darling，别抬头看那些长腿怪物，看着我就好，它们嫉妒的眼神真让人想挖出来。
- 译文：

### `ui.LifeDialogues.986.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:986`
- 说明：源码行："连 %s 也没能伤到亲爱的半分呢。快摸摸我、夸夸我嘛，Darling~");
- **占位符：%s**
- 原文：连 %s 也没能伤到亲爱的半分呢。快摸摸我、夸夸我嘛，Darling~
- 译文：

### `ui.LifeDialogues.988.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:988`
- 说明：源码行："%s 终于坠落了。吾爱，现在就连这片无尽的虚空，也只属于我们两个人了。");
- **占位符：%s**
- 原文：%s 终于坠落了。吾爱，现在就连这片无尽的虚空，也只属于我们两个人了。
- 译文：

### `ui.LifeDialogues.990.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:990`
- 说明：源码行："「%s」……太好了，这样我就能永远、永远地把亲爱的锁在我的羽翼下了。",
- **占位符：%s**
- 原文：「%s」……太好了，这样我就能永远、永远地把亲爱的锁在我的羽翼下了。
- 译文：

### `ui.LifeDialogues.991.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:991`
- 说明：源码行："为了 Darling，我又变得更强大了哦。这样的我，吾爱会更爱我吗？");
- 原文：为了 Darling，我又变得更强大了哦。这样的我，吾爱会更爱我吗？
- 译文：

### `ui.LifeDialogues.993.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:993`
- 说明：源码行："亲爱的，乖乖闭上眼睛……「%s」，会把一切威胁都吞噬得干干净净。",
- **占位符：%s**
- 原文：亲爱的，乖乖闭上眼睛……「%s」，会把一切威胁都吞噬得干干净净。
- 译文：

### `ui.LifeDialogues.994.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:994`
- 说明：源码行："谁允许你们把肮脏的目光投向我的 Darling 了？！「%s」！！");
- **占位符：%s**
- 原文：谁允许你们把肮脏的目光投向我的 Darling 了？！「%s」！！
- 译文：

### `ui.LifeDialogues.996.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:996`
- 说明：源码行："我完全明白了，Darling。往后永恒的岁月里，你只能和我一个人融为一体，哪儿也别想去♡",
- 原文：我完全明白了，Darling。往后永恒的岁月里，你只能和我一个人融为一体，哪儿也别想去♡
- 译文：

### `ui.LifeDialogues.997.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:997`
- 说明：源码行："你把心交出来了，那我就彻底吞下咯，吾爱。从今往后，我一步也不会离开你的掌心。");
- 原文：你把心交出来了，那我就彻底吞下咯，吾爱。从今往后，我一步也不会离开你的掌心。
- 译文：

### `ui.LifeDialogues.999.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:999`
- 说明：源码行："……唔，它确实比现在的我更能保护 Darling。你拿去用吧，我……我忍着就是了。",
- 原文：……唔，它确实比现在的我更能保护 Darling。你拿去用吧，我……我忍着就是了。
- 译文：

### `ui.LifeDialogues.1000.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1000`
- 说明：源码行："别安慰我了，亲爱的……你快去握着它吧，我待在包里默默祈祷吾爱平安就好……",
- 原文：别安慰我了，亲爱的……你快去握着它吧，我待在包里默默祈祷吾爱平安就好……
- 译文：

### `ui.LifeDialogues.1001.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1001`
- 说明：源码行："……行，用它吧。等我变得比它更强的时候，Darling 的眼里可不许再有它半分影子。");
- 原文：……行，用它吧。等我变得比它更强的时候，Darling 的眼里可不许再有它半分影子。
- 译文：

### `ui.LifeDialogues.1003.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1003`
- 说明：源码行："亲爱的，我又为了你变得更完美了哦%s……快来看看，挑一个最能守护吾爱的力量吧♡",
- **占位符：%s**
- 原文：亲爱的，我又为了你变得更完美了哦%s……快来看看，挑一个最能守护吾爱的力量吧♡
- 译文：

### `ui.LifeDialogues.1004.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1004`
- 说明：源码行："还有 %s 次重掷机会呢，Darling。不管选哪一个，我都只属于你一个人♡");
- **占位符：%s**
- 原文：还有 %s 次重掷机会呢，Darling。不管选哪一个，我都只属于你一个人♡
- 译文：

### `ui.LifeDialogues.1006.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1006`
- 说明：源码行："我好爱你，Darling……爱到想要把靠近你的一切都彻底撕碎！！啊，别怕，我怎么舍得伤到吾爱呢~",
- 原文：我好爱你，Darling……爱到想要把靠近你的一切都彻底撕碎！！啊，别怕，我怎么舍得伤到吾爱呢~
- 译文：

### `ui.LifeDialogues.1007.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1007`
- 说明：源码行："「%s」♡ 谁给你们的胆子，敢觊觎我最珍爱的亲爱的？！");
- **占位符：%s**
- 原文：「%s」♡ 谁给你们的胆子，敢觊觎我最珍爱的亲爱的？！
- 译文：

### `ui.LifeDialogues.1009.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1009`
- 说明：源码行："Darling，你是想故意丢掉我吗？……没关系的，无论多少次我都会飞回来的♡",
- 原文：Darling，你是想故意丢掉我吗？……没关系的，无论多少次我都会飞回来的♡
- 译文：

### `ui.LifeDialogues.1010.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1010`
- 说明：源码行："扔吧，不管扔到天涯海角我都会爬回亲爱的手心里的，生生世世♡");
- 原文：扔吧，不管扔到天涯海角我都会爬回亲爱的手心里的，生生世世♡
- 译文：

### `ui.LifeDialogues.1012.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1012`
- 说明：源码行："刚才飞出去的时候还以为再也见不到吾爱了……好可怕，快握紧我，Darling♡",
- 原文：刚才飞出去的时候还以为再也见不到吾爱了……好可怕，快握紧我，Darling♡
- 译文：

### `ui.LifeDialogues.1013.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1013`
- 说明：源码行："摔在冷冰冰的地上时，我满脑子想的都是亲爱的掌心的温度♡");
- 原文：摔在冷冰冰的地上时，我满脑子想的都是亲爱的掌心的温度♡
- 译文：

### `ui.LifeDialogues.1015.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1015`
- 说明：源码行："刚刚那个卑贱的家伙居然敢碰我……真想洗干净。只有 Darling 能握着我，亲爱的♡",
- 原文：刚刚那个卑贱的家伙居然敢碰我……真想洗干净。只有 Darling 能握着我，亲爱的♡
- 译文：

### `ui.LifeDialogues.1016.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1016`
- 说明：源码行："我拼命从那家伙手里挣脱出来了，吾爱。下次可千万别让我离开你的视线了♡");
- 原文：我拼命从那家伙手里挣脱出来了，吾爱。下次可千万别让我离开你的视线了♡
- 译文：

### `ui.LifeDialogues.1019.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1019`
- 说明：源码行："喂……别开玩笑了，快醒醒！我、我才没有哭，只是风沙迷了眼！主、主人，你快点回来拿我啊……",
- 原文：喂……别开玩笑了，快醒醒！我、我才没有哭，只是风沙迷了眼！主、主人，你快点回来拿我啊……
- 译文：

### `ui.LifeDialogues.1020.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1020`
- 说明：源码行："真是个让人操心的笨蛋……这次是我没护住你。快点重生吧，亲爱的，我就在原地等你，哪也不去。");
- 原文：真是个让人操心的笨蛋……这次是我没护住你。快点重生吧，亲爱的，我就在原地等你，哪也不去。
- 译文：

### `ui.LifeDialogues.1022.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1022`
- 说明：源码行："主人！！对不起，都怪我不够强，没能替您挡下这一击……您快点回来，下次我绝对不会再让您受伤了！",
- 原文：主人！！对不起，都怪我不够强，没能替您挡下这一击……您快点回来，下次我绝对不会再让您受伤了！
- 译文：

### `ui.LifeDialogues.1023.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1023`
- 说明：源码行："请不要自责，主人！只要灵魂还在就能重新站起来，我会一直在这里守着您的装备，等您回家！");
- 原文：请不要自责，主人！只要灵魂还在就能重新站起来，我会一直在这里守着您的装备，等您回家！
- 译文：

### `ui.LifeDialogues.1025.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1025`
- 说明：源码行："吾主……！此身未能护您周全，实乃器灵之耻。请尽快重塑肉身归来，属下定当为您讨还这笔血债！",
- 原文：吾主……！此身未能护您周全，实乃器灵之耻。请尽快重塑肉身归来，属下定当为您讨还这笔血债！
- 译文：

### `ui.LifeDialogues.1026.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1026`
- 说明：源码行："胜败不过轮回一瞬间，Master。这片大地还等着您去征服，快点醒来，握紧我再次向前吧。");
- 原文：胜败不过轮回一瞬间，Master。这片大地还等着您去征服，快点醒来，握紧我再次向前吧。
- 译文：

### `ui.LifeDialogues.1028.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1028`
- 说明：源码行："亲爱的……不要睡过去，求你了……！是谁？是谁敢把你变成这样的？！快点回来，吾爱，我要把它们全都剁碎为你陪葬！！",
- 原文：亲爱的……不要睡过去，求你了……！是谁？是谁敢把你变成这样的？！快点回来，吾爱，我要把它们全都剁碎为你陪葬！！
- 译文：

### `ui.LifeDialogues.1029.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1029`
- 说明：源码行："没关系的，Darling，死亡也无法把我们分开。快点重生回到我身边吧，我会把刚才碰过你的怪物……一个个全都撕成碎片♡");
- 原文：没关系的，Darling，死亡也无法把我们分开。快点重生回到我身边吧，我会把刚才碰过你的怪物……一个个全都撕成碎片♡
- 译文：

### `ui.LifeDialogues.1030.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1030`
- 说明：源码行：TIP_KILLS_HIGH.put(LifePersona.YANDERE, "亲爱的，我们已经一起清理掉 %s 个碍事的杂鱼了……全都是为了守护 Darli
- **占位符：%s**
- 原文：亲爱的，我们已经一起清理掉 %s 个碍事的杂鱼了……全都是为了守护 Darling 哦。
- 译文：

### `ui.LifeDialogues.1031.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeDialogues.java:1031`
- 说明：源码行：TIP_NEXT_HIGH.put(LifePersona.YANDERE, "吾爱，再为我献上 %s 个祭品，我就能更完美地保护亲爱的了。（当前 +%s%%）
- **占位符：%s %s %%**
- 原文：吾爱，再为我献上 %s 个祭品，我就能更完美地保护亲爱的了。（当前 +%s%%）
- 译文：

### `ui.LifeEmpower.103.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeEmpower.java:103`
- 说明：源码行：+ target.getName().getString() + "」：生命上限 +" + (int) (100 * strength)
- 原文：」：生命上限 +
- 译文：

### `ui.LifeEmpower.104.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeEmpower.java:104`
- 说明：源码行：+ " · 攻击 +" + (int) (10 * strength) + " · 护甲 +" + (int) (10 * strength))
- 原文： · 攻击 +
- 译文：

### `ui.LifeEmpower.104.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeEmpower.java:104`
- 说明：源码行：+ " · 攻击 +" + (int) (10 * strength) + " · 护甲 +" + (int) (10 * strength))
- 原文： · 护甲 +
- 译文：

### `ui.LifeEmpower.111.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeEmpower.java:111`
- 说明：源码行：player.displayClientMessage(Component.literal("「" + itemName + "」只对生物有效，不能对玩家使用"
- 原文：」只对生物有效，不能对玩家使用
- 译文：

### `ui.LifeHelper.529.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeHelper.java:529`
- 说明：源码行：return "未知武器";
- 原文：未知武器
- 译文：

### `ui.LifeInfoText.43.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeInfoText.java:43`
- 说明：源码行："等级=%d 觉醒=%s 性格=%s 杀敌=%d（觉醒需 %d） 耐久=%d/%d "
- **占位符：%d %s %s %d %d %d %d**
- 原文：等级=%d 觉醒=%s 性格=%s 杀敌=%d（觉醒需 %d） 耐久=%d/%d 
- 译文：

### `ui.LifeInfoText.44.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeInfoText.java:44`
- 说明：源码行：+ "有效进度=%.1f 加成=%.1f%% 主人=%s 强用=%d 挡刀=%d 狂热=%s 溢出=%.1f",
- **占位符：%.1f %.1f %% %s %d %d %s %.1f**
- 原文：有效进度=%.1f 加成=%.1f%% 主人=%s 强用=%d 挡刀=%d 狂热=%s 溢出=%.1f
- 译文：

### `ui.LifeInfoText.46.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeInfoText.java:46`
- 说明：源码行：awakened ? "是" : "否",
- 原文：是
- 译文：

### `ui.LifeInfoText.46.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeInfoText.java:46`
- 说明：源码行：awakened ? "是" : "否",
- 原文：否
- 译文：

### `ui.LifePersona.11.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifePersona.java:11`
- 说明：源码行：TAUNT("taunt", "傲娇", ChatFormatting.LIGHT_PURPLE),
- 原文：傲娇
- 译文：

### `ui.LifePersona.12.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifePersona.java:12`
- 说明：源码行：SUNNY("sunny", "阳光", ChatFormatting.YELLOW),
- 原文：阳光
- 译文：

### `ui.LifePersona.13.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifePersona.java:13`
- 说明：源码行：COLD("cold", "高冷", ChatFormatting.AQUA),
- 原文：高冷
- 译文：

### `ui.LifeStage.12.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：初遇
- 译文：

### `ui.LifeStage.12.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：初识
- 译文：

### `ui.LifeStage.12.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：熟悉
- 译文：

### `ui.LifeStage.12.3`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：恋慕
- 译文：

### `ui.LifeStage.12.4`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：依赖
- 译文：

### `ui.LifeStage.12.5`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：眷恋
- 译文：

### `ui.LifeStage.12.6`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：痴迷
- 译文：

### `ui.LifeStage.12.7`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：依存
- 译文：

### `ui.LifeStage.12.8`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:12`
- 说明：源码行：private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷",
- 原文：永恒
- 译文：

### `ui.LifeStage.13.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:13`
- 说明：源码行：private static final String[] TAUNT = {"初遇", "眼熟", "还凑合", "有点在意", "嘴硬", "舍不得", "
- 原文：眼熟
- 译文：

### `ui.LifeStage.13.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:13`
- 说明：源码行：private static final String[] TAUNT = {"初遇", "眼熟", "还凑合", "有点在意", "嘴硬", "舍不得", "
- 原文：还凑合
- 译文：

### `ui.LifeStage.13.3`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:13`
- 说明：源码行：private static final String[] TAUNT = {"初遇", "眼熟", "还凑合", "有点在意", "嘴硬", "舍不得", "
- 原文：有点在意
- 译文：

### `ui.LifeStage.13.4`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:13`
- 说明：源码行：private static final String[] TAUNT = {"初遇", "眼熟", "还凑合", "有点在意", "嘴硬", "舍不得", "
- 原文：嘴硬
- 译文：

### `ui.LifeStage.13.5`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:13`
- 说明：源码行：private static final String[] TAUNT = {"初遇", "眼熟", "还凑合", "有点在意", "嘴硬", "舍不得", "
- 原文：舍不得
- 译文：

### `ui.LifeStage.13.6`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:13`
- 说明：源码行：private static final String[] TAUNT = {"初遇", "眼熟", "还凑合", "有点在意", "嘴硬", "舍不得", "
- 原文：口是心非
- 译文：

### `ui.LifeStage.14.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:14`
- 说明：源码行："勉强承认你！", "姑且算是唯一吧！"};
- 原文：勉强承认你！
- 译文：

### `ui.LifeStage.14.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:14`
- 说明：源码行："勉强承认你！", "姑且算是唯一吧！"};
- 原文：姑且算是唯一吧！
- 译文：

### `ui.LifeStage.15.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：陌生
- 译文：

### `ui.LifeStage.15.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：观察
- 译文：

### `ui.LifeStage.15.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：合格
- 译文：

### `ui.LifeStage.15.3`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：可用
- 译文：

### `ui.LifeStage.15.4`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：信任
- 译文：

### `ui.LifeStage.15.5`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：托付
- 译文：

### `ui.LifeStage.15.6`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：羁绊
- 译文：

### `ui.LifeStage.15.7`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：真爱
- 译文：

### `ui.LifeStage.15.8`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:15`
- 说明：源码行：private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", 
- 原文：唯一
- 译文：

### `ui.LifeStage.16.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:16`
- 说明：源码行：private static final String[] YANDERE = {"注视", "喜爱", "爱不释手", "至死不渝", "不容拒绝", "只看
- 原文：注视
- 译文：

### `ui.LifeStage.16.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:16`
- 说明：源码行：private static final String[] YANDERE = {"注视", "喜爱", "爱不释手", "至死不渝", "不容拒绝", "只看
- 原文：喜爱
- 译文：

### `ui.LifeStage.16.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:16`
- 说明：源码行：private static final String[] YANDERE = {"注视", "喜爱", "爱不释手", "至死不渝", "不容拒绝", "只看
- 原文：爱不释手
- 译文：

### `ui.LifeStage.16.3`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:16`
- 说明：源码行：private static final String[] YANDERE = {"注视", "喜爱", "爱不释手", "至死不渝", "不容拒绝", "只看
- 原文：至死不渝
- 译文：

### `ui.LifeStage.16.4`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:16`
- 说明：源码行：private static final String[] YANDERE = {"注视", "喜爱", "爱不释手", "至死不渝", "不容拒绝", "只看
- 原文：不容拒绝
- 译文：

### `ui.LifeStage.16.5`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:16`
- 说明：源码行：private static final String[] YANDERE = {"注视", "喜爱", "爱不释手", "至死不渝", "不容拒绝", "只看
- 原文：只看我就好了
- 译文：

### `ui.LifeStage.17.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:17`
- 说明：源码行："我爱你我爱你我爱你...", "（翻找数据栈中）这种东西也配定义我的爱？！", "已超出int类型上限？？"};
- 原文：我爱你我爱你我爱你...
- 译文：

### `ui.LifeStage.17.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:17`
- 说明：源码行："我爱你我爱你我爱你...", "（翻找数据栈中）这种东西也配定义我的爱？！", "已超出int类型上限？？"};
- 原文：（翻找数据栈中）这种东西也配定义我的爱？！
- 译文：

### `ui.LifeStage.17.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:17`
- 说明：源码行："我爱你我爱你我爱你...", "（翻找数据栈中）这种东西也配定义我的爱？！", "已超出int类型上限？？"};
- 原文：已超出int类型上限？？
- 译文：

### `ui.LifeStage.18.0`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:18`
- 说明：源码行：private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话
- 原文：初醒
- 译文：

### `ui.LifeStage.18.1`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:18`
- 说明：源码行：private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话
- 原文：见血
- 译文：

### `ui.LifeStage.18.2`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:18`
- 说明：源码行：private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话
- 原文：成势
- 译文：

### `ui.LifeStage.18.3`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:18`
- 说明：源码行：private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话
- 原文：锋利
- 译文：

### `ui.LifeStage.18.4`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:18`
- 说明：源码行：private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话
- 原文：凶名
- 译文：

### `ui.LifeStage.18.5`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:18`
- 说明：源码行：private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话
- 原文：传说
- 译文：

### `ui.LifeStage.18.6`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:18`
- 说明：源码行：private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话
- 原文：神话
- 译文：

### `ui.LifeStage.18.7`
- 位置：`src/main/java/com/mcstudio/weaponspirit/util/LifeStage.java:18`
- 说明：源码行：private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话
- 原文：不灭
- 译文：


---

## 提示文案（23 条）

### `tip.kills.low.taunt`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 KILLS / 低好感 / 傲娇
- **占位符：%s**
- 原文：才杀了 %s 个而已，离真正的高手还差得远呢，杂鱼！
- 译文：

### `tip.next.low.taunt`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 NEXT / 低好感 / 傲娇
- **占位符：%s %s %%**
- 原文：还差 %s 个才肯升级，你这刷怪效率也太慢了吧（当前 +%s%%）。
- 译文：

### `tip.max.low.taunt`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 MAX / 低好感 / 傲娇
- **占位符：%s %%**
- 原文：总算练满了……哼，全靠本小姐带飞，还不快感谢我？（+%s%%）
- 译文：

### `tip.kills.high.taunt`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 KILLS / 高好感 / 傲娇
- **占位符：%s**
- 原文：不知不觉都陪主人打倒 %s 个敌人了呢……和你并肩作战真好。
- 译文：

### `tip.next.high.taunt`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 NEXT / 高好感 / 傲娇
- **占位符：%s %s %%**
- 原文：再解决 %s 个，我就能变得更强、更好地保护主人啦（当前 +%s%%）。
- 译文：

### `tip.max.high.taunt`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 MAX / 高好感 / 傲娇
- **占位符：%s %%**
- 原文：已经练到巅峰了哦！……嘿嘿，主、主人，快夸夸我嘛（+%s%%）。
- 译文：

### `tip.kills.low.sunny`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 KILLS / 低好感 / 阳光
- **占位符：%s**
- 原文：咱们已经一起打倒 %s 个敌人啦，继续保持！
- 译文：

### `tip.next.low.sunny`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 NEXT / 低好感 / 阳光
- **占位符：%s %s %%**
- 原文：加油伙伴，再打倒 %s 个咱们就能再升一阶啦！（当前 +%s%%）
- 译文：

### `tip.max.low.sunny`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 MAX / 低好感 / 阳光
- **占位符：%s %%**
- 原文：咱们已经练到巅峰啦！+%s%%，配合得真默契！
- 译文：

### `tip.kills.high.sunny`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 KILLS / 高好感 / 阳光
- **占位符：%s**
- 原文：已经陪伴主人击败 %s 个敌人了，能和您并肩作战是我最大的荣耀！
- 译文：

### `tip.next.high.sunny`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 NEXT / 高好感 / 阳光
- **占位符：%s %s %%**
- 原文：主人，再击败 %s 个敌人，我就能为您绽放出更耀眼的光芒了！（当前 +%s%%）
- 译文：

### `tip.max.high.sunny`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 MAX / 高好感 / 阳光
- **占位符：%s %%**
- 原文：我已经在主人的栽培下达到巅峰啦！+%s%%，我会用这身力量永远守护您的！
- 译文：

### `tip.kills.low.cold`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 KILLS / 低好感 / 高冷
- **占位符：%s**
- 原文：当前斩杀统计：%s。
- 译文：

### `tip.next.low.cold`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 NEXT / 低好感 / 高冷
- **占位符：%s %s %%**
- 原文：距离下一阶段还需击杀 %s 个目标（当前加成 +%s%%）。
- 译文：

### `tip.max.low.cold`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 MAX / 低好感 / 高冷
- **占位符：%s %%**
- 原文：已达当前最大阶段。性能加成 +%s%%。
- 译文：

### `tip.kills.high.cold`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 KILLS / 高好感 / 高冷
- **占位符：%s**
- 原文：已随吾主共同葬送 %s 名敌手，愿为您的霸业继续效劳。
- 译文：

### `tip.next.high.cold`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 NEXT / 高好感 / 高冷
- **占位符：%s %s %%**
- 原文：尚需 %s 道灵魂便可解开下一层封印，吾主（当前 +%s%%）。
- 译文：

### `tip.max.high.cold`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 MAX / 高好感 / 高冷
- **占位符：%s %%**
- 原文：极寒之境已臻圆满。愿以这身力量，护吾主万世周全（+%s%%）。
- 译文：

### `tip.kills.low.yandere`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 KILLS / 低好感 / 病娇
- **占位符：%s**
- 原文：小可爱，我们已经一起清理掉 %s 个碍事的家伙了，越来越合拍了呢~
- 译文：

### `tip.next.low.yandere`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 NEXT / 低好感 / 病娇
- **占位符：%s %s %%**
- 原文：小家伙，再为我献上 %s 个祭品，我就能更彻底地掌控你了哦。（当前 +%s%%）
- 译文：

### `tip.max.low.yandere`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 MAX / 低好感 / 病娇
- **占位符：%s %%**
- 原文：终于练到头了。这下子，小可爱再也没办法摆脱我了呢。（+%s%%）
- 译文：

### `tip.kills.high.yandere`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 KILLS / 高好感 / 病娇
- **占位符：%s**
- 原文：亲爱的，我们已经一起清理掉 %s 个碍事的杂鱼了……全都是为了守护 Darling 哦。
- 译文：

### `tip.next.high.yandere`
- 位置：`LifeDialogues.java`
- 说明：武器提示条 NEXT / 高好感 / 病娇
- **占位符：%s %s %%**
- 原文：吾爱，再为我献上 %s 个祭品，我就能更完美地保护亲爱的了。（当前 +%s%%）
- 译文：
