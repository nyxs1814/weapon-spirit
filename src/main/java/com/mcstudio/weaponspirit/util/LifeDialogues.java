package com.mcstudio.weaponspirit.util;

import net.minecraft.util.RandomSource;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * 台词库：4 种性格 × **低好感 / 高好感** 两套 × 若干场景。
 *
 * <p>好感分层：千杀（1000 击杀）之前说低好感那套，之后换成高好感那套，
 * 由 {@link #pick(LifePersona, Cat, RandomSource, int)} 按击杀数选择；
 * 调用方不用自己判断，把武器的击杀数传进来即可。</p>
 */
public final class LifeDialogues {

    /** 低好感 / 高好感的分界击杀数。 */
    public static final int HIGH_FAVOR_KILLS = 1_000;

    public enum Cat {
        AWAKEN(1.0, 0),
        /** 击杀：连杀时每只都会判定，冷却必须够长，否则一刀砍死一群就是刷屏。 */
        KILL(0.22, 200),
        COMBAT(0.12, 400),
        IDLE(0.25, 600),
        PERIODIC(0.2, 1200),
        FRIENDLY(0.25, 400),
        MILESTONE(1.0, 0),
        STRONG_FOE(1.0, 0),
        LONG_IDLE(0.6, 2400),
        NOT_OWNER(1.0, 400),
        SAVE(1.0, 0),
        SAVE_SACRIFICE(1.0, 0),
        FRENZY_START(1.0, 0),
        FRENZY_KILL(1.0, 200),
        FRENZY_END(1.0, 0),
        SLEEP(0.85, 1200),
        FISH(0.7, 1200),
        /** 玩家死亡：死亡那一刻记账，重生后再开口；同一把武器 5 分钟内只安慰一次。 */
        PLAYER_DEATH(0.7, 6000),
        ANVIL(1.0, 0),
        BROKEN(1.0, 0),
        RESTORED(1.0, 0),
        FIRST_NETHER(1.0, 0),
        FIRST_END(1.0, 0),
        FIRST_WITHER(1.0, 0),
        FIRST_DRAGON(1.0, 0),
        EVOLVE(1.0, 0),
        ULTIMATE(1.0, 0),
        HUMANITY_RESTORE(1.0, 0),
        /** 病娇让步（对方武器更强）：20 秒冷却，否则每次挥砍都会重复同一句。 */
    YANDERE_YIELD(1.0, 400),
        EVOLVE_HINT(0.35, 400),
        ULTIMATE_CAST(1.0, 0),
        RETURN_DROP(1.0, 0),
        RETURN_LOST(1.0, 0),
        RETURN_STOLEN(1.0, 0),
        YANDERE_DETECT(1.0, 1200),
        YANDERE_BLOCK(1.0, 200),
        YANDERE_DESTROY(1.0, 0),
        /** 灵体转移台：灵体从旧武器搬进新武器的那一刻（必发）。 */
        TRANSFER(1.0, 0),
        ;

        private final double chance;
        private final int cooldownTicks;

        Cat(double chance, int cooldownTicks) {
            this.chance = chance;
            this.cooldownTicks = cooldownTicks;
        }

        public double chance() {
            return chance;
        }

        /**
         * 闲聊概率：按性格系数缩放（阳光/病娇更爱说、高冷更沉默），再乘全局总倍率。
         *
         * <p>必发类别（chance = 1.0）原样返回，不吃全局倍率——觉醒 / 晋升 / 挡刀 / 破碎
         * 这些关键时刻必须出声，不能因为“降频”变成有时沉默。</p>
         */
        public double chance(LifePersona persona) {
            double base = chance;
            if (base >= 1.0D) {
                return 1.0D;
            }
            double scaled = base
                    * com.mcstudio.weaponspirit.config.LifeConfig.chanceFactor(persona)
                    * com.mcstudio.weaponspirit.config.LifeConfig.globalChanceFactor();
            return Math.min(0.95D, scaled);
        }

        public int cooldownTicks() {
            return cooldownTicks;
        }
    }

    private static final Map<LifePersona, Map<Cat, String[]>> LOW = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, Map<Cat, String[]>> HIGH = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_KILLS_LOW = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_KILLS_HIGH = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_NEXT_LOW = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_NEXT_HIGH = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_MAX_LOW = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_MAX_HIGH = new EnumMap<>(LifePersona.class);

    static {
        put(LOW, LifePersona.TAUNT, Cat.AWAKEN,
                "哈？刚醒就看见你这么个弱鸡握着我？杂鱼就是杂鱼，别拖我后腿啊！",
                "谁、谁要认你这种连走位都不会的家伙当主人啊！只是暂时借你手用用而已，杂鱼～");
        put(LOW, LifePersona.TAUNT, Cat.KILL,
                "噗，就砍个小怪还差点挥空，杂鱼的准头真是让人没眼看呢～",
                "喂，这一下全靠我帮你带偏了角度吧？连这都打不中，杂鱼～",
                "才干掉一只就喘成这样？你这家伙的体力槽是不是只有半格啊？");
        put(LOW, LifePersona.TAUNT, Cat.COMBAT,
                "喂！往哪儿砍呢杂鱼，怪在你左手边啊，眼神不好就去配副眼镜！",
                "躲什么躲呀，胆小鬼！就这点胆量还敢出来刷怪？",
                "真是拿你没办法……站稳了杂鱼，别一碰就碎！");
        put(LOW, LifePersona.TAUNT, Cat.IDLE,
                "喂，杂鱼，你就打算像根木头桩子一样在这儿挂机到天亮吗？",
                "好无聊啊～你这家伙除了发呆还会干嘛？赶紧找点事做，懒鬼！",
                "看什么看！再盯着我看就把你眼睛戳瞎哦，变态杂鱼！");
        put(LOW, LifePersona.TAUNT, Cat.PERIODIC,
                "喂，走快点啊，慢吞吞的跟只背着壳的乌龟一样！",
                "你背包里塞的都是些什么破烂啊？沉死我了，杂鱼不会整理箱子吗？",
                "啧，跟在你这种家伙身边，我的品味都要直线下降了。");
        put(LOW, LifePersona.TAUNT, Cat.FRIENDLY,
                "噗哈哈！连路边吃草的牛都砍，杂鱼原来只敢欺负不会还手的生物呀～",
                "喂！手滑也要有个限度吧，你这家伙的准星是拿脚瞄的吗？",
                "真丢人，连敌我都分不清，你到底行不行啊杂鱼？");
        put(LOW, LifePersona.TAUNT, Cat.MILESTONE,
                "才区区 %s 个就沾沾自喜了？杂鱼的眼界也就这么点大啦～",
                "变强了？别往自己脸上贴金了，明明全都是本小姐在前面硬带飞！");
        put(LOW, LifePersona.TAUNT, Cat.STRONG_FOE,
                "哈？%s？就凭你这三脚猫功夫也敢凑上去？等下哭鼻子我可不管你！",
                "居然没死在 %s 手里……算你这家伙狗屎运好，下次可没这么走运了！");
        put(LOW, LifePersona.TAUNT, Cat.LONG_IDLE,
                "哦豁，终于想起箱子底还有我啦？我还以为杂鱼早被苦力怕炸得删档了呢～",
                "丢下我这么久，你这家伙的记性跟金鱼有得一拼啊！",
                "拿开你的脏手，突然凑这么近干嘛，恶心死了！");
        put(LOW, LifePersona.TAUNT, Cat.NOT_OWNER,
                "喂，那边那个路人甲！别拿你的脏手碰我，快撒手！",
                "你谁啊？握姿难看死了，赶紧把我扔回去，杂鱼二号！",
                "再不放开我可要划烂你的手掌了，我可不给陌生人打工！");
        put(LOW, LifePersona.TAUNT, Cat.SAVE,
                "啧，大笨蛋！走位这么烂还要本小姐替你擦屁股，欠我一条命啊杂鱼！",
                "别自作多情了，我只是不想刚醒就跟着你一起掉进岩浆里而已！");
        put(LOW, LifePersona.TAUNT, Cat.SAVE_SACRIFICE,
                "……切，真是麻烦死了，居然真被你连累到碎掉……别死啊，杂鱼……",
                "喂，你要是敢把我丢在原地不管，我做鬼也不会放过你的！");
        put(LOW, LifePersona.TAUNT, Cat.FRENZY_START,
                "三十个？哼，总算有点热身的样子了，别跟不上我的速度啊杂鱼！",
                "看好了，接下来由我来主导节奏，你这家伙负责握紧别脱手就行！");
        put(LOW, LifePersona.TAUNT, Cat.FRENZY_KILL,
                "太慢了太慢了！左边还有，杂鱼的手速就这？",
                "继续挥啊！难道你这就没力气了吗，弱鸡！");
        put(LOW, LifePersona.TAUNT, Cat.FRENZY_END,
                "噗，这就喘成风箱啦？持久力真差劲呢，杂鱼～",
                "手都在抖了，真没用。行了，先躲在角落里喘口气吧！");
        put(LOW, LifePersona.TAUNT, Cat.SLEEP,
                "快睡吧杂鱼，夜里出去乱晃只会给僵尸送菜！",
                "闭眼睡觉！别在床上翻来覆去的，吵死了！");
        put(LOW, LifePersona.TAUNT, Cat.FISH,
                "噗，打不过怪改行当渔夫啦？……喂，浮标沉了，发什么呆呢笨蛋！",
                "真亏你能坐得住，这要是钓上来一只破皮靴我可要笑你一整天！");
        put(LOW, LifePersona.TAUNT, Cat.ANVIL,
                "痛死了！你拿铁锤砸的时候没长眼睛吗，杂鱼！",
                "手艺真粗糙，敲得我浑身发麻……勉强算能用吧！");
        put(LOW, LifePersona.TAUNT, Cat.BROKEN,
                "可恶……全怪你太不会爱惜武器了！喂，快把我捡起来啊！",
                "不准把我丢在这儿不管……你这家伙要是敢跑我就咬死你！");
        put(LOW, LifePersona.TAUNT, Cat.RESTORED,
                "哼，还算你有点良心，没真把本小姐丢在荒郊野外。",
                "拼回来了？下次再敢把我用碎，看我怎么收拾你，杂鱼！");
        put(LOW, LifePersona.TAUNT, Cat.FIRST_NETHER,
                "热死了！你这家伙眼睛往哪儿看呢，脚底下全是岩浆，掉下去可没人捞你！",
                "这破地方呛死人了……喂，拿稳我，别被恶魂一炮轰飞了，弱鸡！");
        put(LOW, LifePersona.TAUNT, Cat.FIRST_END,
                "黑漆漆的真让人火大！喂，不准乱看那些长腿黑影，招惹了它们你自己顶着！",
                "……看路啊杂鱼！往虚空里踩一脚咱们俩就一起完蛋了！");
        put(LOW, LifePersona.TAUNT, Cat.FIRST_WITHER,
                "居然把 %s 磨死了……哼，纯属运气好罢了，少在那里得意洋洋的！");
        put(LOW, LifePersona.TAUNT, Cat.FIRST_DRAGON,
                "切，连 %s 都被你混过去了，真让人不爽……不过勉强算你及格吧！");
        put(LOW, LifePersona.TAUNT, Cat.EVOLVE,
                "「%s」？杂鱼的眼光也就一般般吧，凑合着用咯。",
                "力量涨了点……可别以为这样你就能驾驭得了我了，笨蛋！");
        put(LOW, LifePersona.TAUNT, Cat.ULTIMATE,
                "睁大你的狗眼看好了，杂鱼！这招「%s」可不是你能随便见识到的！",
                "退后点别被余波震飞了！「%s」，接招吧！");
        put(LOW, LifePersona.TAUNT, Cat.HUMANITY_RESTORE,
                "……切，连「人性」这种稀有玩意儿都舍得往我身上砸？算你这家伙有点魄力，勉强认可你一点点吧！",
                "别以为拿这种东西收买我，我就会对你客气了！……不过，路还长着，本小姐就陪你走一遭好了。");
        put(LOW, LifePersona.TAUNT, Cat.YANDERE_YIELD,
                "哼，那把破铜烂铁也就数值高点而已，杂鱼喜欢用就拿去用呗，我才不稀罕！",
                "暂时让它出出风头罢了，等我升满级看我不把它按在地上摩擦！");
        put(LOW, LifePersona.TAUNT, Cat.EVOLVE_HINT,
                "喂，杂鱼，我有新词条可以选了%s！赶紧打开面板，别磨磨蹭蹭的！",
                "还有 %s 次重掷机会，睁大眼睛好好挑，选废了唯你是问！");
        put(LOW, LifePersona.TAUNT, Cat.ULTIMATE_CAST,
                "「%s」——都给我闪开！杂鱼在旁边看戏就行了！",
                "通通化作经验球吧！「%s」，本小姐才是最强的！");
        put(LOW, LifePersona.TAUNT, Cat.RETURN_DROP,
                "哈？你居然敢按丢弃键把我扔出来？！气死我了，我偏要飞回来黏死你，杂鱼！",
                "想甩掉本小姐？门儿都没有！乖乖把我握好！");
        put(LOW, LifePersona.TAUNT, Cat.RETURN_LOST,
                "走个路都能把我弄丢，你这家伙的脑子是方块的吗？真让人操心！",
                "我才没有迷路呢！只是顺着风飞回来顺便教训你一下而已！");
        put(LOW, LifePersona.TAUNT, Cat.RETURN_STOLEN,
                "被人顺手牵羊都不知道，你这个大笨蛋！害我费了好大劲才挣脱回来！",
                "那家伙的手臭死了！下次再敢让我被别人摸到，我就罢工！");
        TIP_KILLS_LOW.put(LifePersona.TAUNT, "才杀了 %s 个而已，离真正的高手还差得远呢，杂鱼！");
        TIP_NEXT_LOW.put(LifePersona.TAUNT, "还差 %s 个才肯升级，你这刷怪效率也太慢了吧（当前 +%s%%）。");
        TIP_MAX_LOW.put(LifePersona.TAUNT, "总算练满了……哼，全靠本小姐带飞，还不快感谢我？（+%s%%）");
        put(HIGH, LifePersona.TAUNT, Cat.AWAKEN,
                "……唔，终于能和你好好说话了。别误会，本小姐只是勉强承认你是我……我的主、主人而已！",
                "以后不准再随随便便受伤了，听见没有？主、主人……呜，这称呼好肉麻，不许笑！");
        put(HIGH, LifePersona.TAUNT, Cat.KILL,
                "干得漂亮！……咳，我是说，有我在你手里，这种程度不是理所当然的嘛！",
                "刚刚那一下配合得真不错呢，主、主人……哎呀，我什么都没说！",
                "没被怪蹭到吧？要是敢掉血的话，我可要生气的哦！");
        put(HIGH, LifePersona.TAUNT, Cat.COMBAT,
                "主、主人小心左边！……切，我才不是担心你，只是怕你死了没人擦我！",
                "别怕，尽管往前冲吧，背后交给我……呃，侧翼也交给我就是了！",
                "握紧我啊，亲、亲爱的……呜哇！刚才那句不算，咬到舌头了！");
        put(HIGH, LifePersona.TAUNT, Cat.IDLE,
                "站着发呆干嘛呀……你要是累了，我陪你多歇一会儿也不是不行啦。",
                "那个……主、主人，能不能用袖子轻轻擦擦我？就像平时那样……",
                "干嘛一直温柔地看着我啊，笨蛋……脸、脸都要烧起来了啦！");
        put(HIGH, LifePersona.TAUNT, Cat.PERIODIC,
                "走慢点嘛，主、主人……我想多在你手心里待一会儿，不行吗？",
                "亲爱的——……唔！！快忘掉快忘掉，刚才风太大你绝对听错了！",
                "背包要是重了就歇歇，别老是自己一个人硬撑着跑图啊，笨蛋。");
        put(HIGH, LifePersona.TAUNT, Cat.FRIENDLY,
                "哎呀，手滑砍到小牛啦？算了算了，主、主人肯定不是故意的，我原谅你了！",
                "下回看准点再挥手嘛，万一误伤到村民还得花绿宝石赔罪呢。",
                "……行啦，别一脸内疚的，不就是一只羊嘛，我不会笑话你的。");
        put(HIGH, LifePersona.TAUNT, Cat.MILESTONE,
                "已经第 %s 个了……能和主人一起走到这里，其实、其实还挺开心的。",
                "你变得越来越可靠了呢，亲、亲爱的……哎呀不准盯着我看！");
        put(HIGH, LifePersona.TAUNT, Cat.STRONG_FOE,
                "是 %s 啊……听好了，主、主人，绝对不准勉强自己，有危险我就立刻挡在前面！",
                "真的赢了 %s 呢……太好了，你没受伤吧？快让我看看血条！");
        put(HIGH, LifePersona.TAUNT, Cat.LONG_IDLE,
                "……大笨蛋！这么久都不来看我，我还以为你把我忘在箱子里了，好委屈的……",
                "一点都没有想你！才怪……主、主人，下次不准离开这么久了，好不好？",
                "就、就让你多握一会儿吧……谁让本小姐这么大度呢，亲爱的。");
        put(HIGH, LifePersona.TAUNT, Cat.NOT_OWNER,
                "快放开！我的手心里只能有我家主人一个人的温度，不准你碰！",
                "别拿你的脏手摸我，我可是有主人的武器了，快还回去！",
                "再不撒手我真的要发火了！我要回到亲……回到他身边去！");
        put(HIGH, LifePersona.TAUNT, Cat.SAVE,
                "……呜，好痛！但只要主、主人没事就好……不许说谢谢，怪让人害羞的！",
                "吓死我了，刚才差点没赶上……下次再这么大意，本小姐可要罚你了！");
        put(HIGH, LifePersona.TAUNT, Cat.SAVE_SACRIFICE,
                "……太好了，你活下来了……对不起，主人，不能再陪你……一定要来拼好我啊……",
                "不准哭啊，大笨蛋……只是碎一下而已，本小姐在铁砧那儿等你……亲爱的……");
        put(HIGH, LifePersona.TAUNT, Cat.FRENZY_START,
                "三十个了！主、主人，咱俩的呼吸完全同步了呢……一口气冲过去吧！",
                "哼，既然你这么拼命，本小姐也只好拿出全部实力陪你疯一把啦！");
        put(HIGH, LifePersona.TAUNT, Cat.FRENZY_KILL,
                "好厉害……主人现在帅呆了！左边还有，我配合你！",
                "别停下，亲、亲爱的，有我在你绝对不会受伤的！");
        put(HIGH, LifePersona.TAUNT, Cat.FRENZY_END,
                "……呼，结束啦？刚、刚才的主人真的很有魅力呢，只准我一个人看哦！",
                "累坏了吧？快把火把插好歇一会儿，我帮你盯着四周的怪物。");
        put(HIGH, LifePersona.TAUNT, Cat.SLEEP,
                "晚安啦，主、主人……今晚我会乖乖守在床头的，做个好梦哦。",
                "快闭眼睡觉！不准踢被子，也不准把本小姐压在枕头底下！");
        put(HIGH, LifePersona.TAUNT, Cat.FISH,
                "和主人一起在河边吹风钓鱼，其实……还挺惬意的嘛。哎呀，浮标动了，快拉！",
                "哼，我帮你盯着水面呢，要是钓上来宝贝，记得夸夸我啊，亲、亲爱的！");
        put(HIGH, LifePersona.TAUNT, Cat.ANVIL,
                "敲得真仔细呢……谢、谢谢主人这么用心地修好我，浑身都暖洋洋的。",
                "呜……虽然锤子砸下来有点疼，但一想到是主人在修我，就一点也不难受了。");
        put(HIGH, LifePersona.TAUNT, Cat.BROKEN,
                "……对不起，主人，还是撑不住断掉了……千万别把我丢下，好不好？",
                "地上好冷啊……亲爱的，快把我捡回包里，带我回家……");
        put(HIGH, LifePersona.TAUNT, Cat.RESTORED,
                "我回来啦，主、主人……就知道你绝对不会舍得抛下我的，笨蛋！",
                "重新被你握在手里的感觉真好……这次，我再也不会离开你了，亲爱的。");
        put(HIGH, LifePersona.TAUNT, Cat.FIRST_NETHER,
                "好热呀……主、主人快抓紧我，岩浆海太危险了，一步都不准离开我身边！",
                "有火焰弹飞过来就交给我劈开，主人只管安心往前走就好！");
        put(HIGH, LifePersona.TAUNT, Cat.FIRST_END,
                "这黑漆漆的地方怪吓人的……主、主人，我能靠你再近一点吗？就一点点！",
                "看着脚下的路啊，亲爱的，要是敢掉进虚空里，我可就陪你一起跳下去了！");
        put(HIGH, LifePersona.TAUNT, Cat.FIRST_WITHER,
                "连 %s 都打败了……主、主人真的好厉害，不愧是我看中的人！");
        put(HIGH, LifePersona.TAUNT, Cat.FIRST_DRAGON,
                "屠龙成功啦！……唔，刚才太激动差点抱住你的手了，主人表现得太棒了！");
        put(HIGH, LifePersona.TAUNT, Cat.EVOLVE,
                "「%s」？主、主人挑的招式我超喜欢的……谢、谢谢你啦，笨蛋。",
                "我又变强了哦，以后就能更好地保护亲爱的了……呜，又说漏嘴了！");
        put(HIGH, LifePersona.TAUNT, Cat.ULTIMATE,
                "为了主人，本小姐也要全力以赴啦！「%s」，给我破！",
                "躲在我身后就好，亲、亲爱的！「%s」，看我把它们统统清光！");
        put(HIGH, LifePersona.TAUNT, Cat.HUMANITY_RESTORE,
                "你连「人性」都愿意交给我……真是个大笨蛋。既然这样，往后永恒的岁月，主、主人可不准甩开我的手！",
                "……嗯，我收下了，亲爱的。不管生命的意义是什么，只要能一直陪在你身边，就已经是答案了。");
        put(HIGH, LifePersona.TAUNT, Cat.YANDERE_YIELD,
                "……唔，那把武器确实能帮上主人大忙。用它吧，本小姐才没有吃醋呢，真的没有！",
                "暂时借给它表现一下好了，不过主、主人心里最重要的位置，必须留给我哦！");
        put(HIGH, LifePersona.TAUNT, Cat.EVOLVE_HINT,
                "主、主人，我好像领悟新力量了%s！快打开面板看看嘛，人家好期待你的选择～",
                "还有 %s 次重掷机会哦，亲爱的慢慢挑，选哪个我都听你的！");
        put(HIGH, LifePersona.TAUNT, Cat.ULTIMATE_CAST,
                "「%s」——谁都不准伤到我家主人！统统给我退下！",
                "看着吧，亲爱的！「%s」，这就是我为了守护你而磨砺出的力量！");
        put(HIGH, LifePersona.TAUNT, Cat.RETURN_DROP,
                "呜……主、主人是不是手滑把我丢出来了？吓死我了，还以为你不想要我了呢……",
                "不管被扔到哪里，我都会立刻飞回主人手心里的，所以不准再弄丢我啦！");
        put(HIGH, LifePersona.TAUNT, Cat.RETURN_LOST,
                "刚才摔出去的时候好怕再也见不到你了……主、主人没事吧？没有受伤就好！",
                "哼，本小姐可是认准你一辈子了，区区一点距离怎么可能把我们分开，亲爱的！");
        put(HIGH, LifePersona.TAUNT, Cat.RETURN_STOLEN,
                "刚才那个坏蛋想抢走我，被我狠狠挣脱了！主、主人快握紧我，人家只认你一个人！",
                "除了亲爱的以外，谁碰我都觉得好讨厌……终于回到你身边了，真安心。");
        TIP_KILLS_HIGH.put(LifePersona.TAUNT, "不知不觉都陪主人打倒 %s 个敌人了呢……和你并肩作战真好。");
        TIP_NEXT_HIGH.put(LifePersona.TAUNT, "再解决 %s 个，我就能变得更强、更好地保护主人啦（当前 +%s%%）。");
        TIP_MAX_HIGH.put(LifePersona.TAUNT, "已经练到巅峰了哦！……嘿嘿，主、主人，快夸夸我嘛（+%s%%）。");
        put(LOW, LifePersona.SUNNY, Cat.AWAKEN,
                "哈哈，终于醒过来啦！你好呀伙伴，以后这片方块世界咱们就一起闯荡啦！",
                "哇，手感真不错！你好，新搭档，请多指教啦！");
        put(LOW, LifePersona.SUNNY, Cat.KILL,
                "漂亮！这一击干脆利落，伙伴身手不错嘛！",
                "又放倒一个！咱俩配合得挺合拍的嘛，继续加油！",
                "小心点伙伴，别光顾着往前冲，注意看血条哦。");
        put(LOW, LifePersona.SUNNY, Cat.COMBAT,
                "别慌别慌，深呼吸，我帮你看着周围的动静呢！",
                "来吧伙伴，一起上！我数一二三——冲呀！",
                "左边有动静！伙伴快侧身躲一下！");
        put(LOW, LifePersona.SUNNY, Cat.IDLE,
                "伙伴，咱们接下来去哪儿探险呀？下矿挖钻石还是去跑图？",
                "站着吹吹风也挺舒服的，你是在看地图还是在整理背包呀？",
                "你饱食度还够吗？出门冒险可得带足烤肉和面包呀，伙伴！");
        put(LOW, LifePersona.SUNNY, Cat.PERIODIC,
                "今天的天气真晴朗呀，出门冒险心情都跟着变好了！",
                "放心赶路吧伙伴，有我在你手里，一般的怪物可近不了身！",
                "看你今天干劲十足的，我也跟着充满力量啦！");
        put(LOW, LifePersona.SUNNY, Cat.FRIENDLY,
                "哎呀！那只小动物没惹咱们呀，伙伴手下留情嘛。",
                "哈哈，手滑按太快了吧？下回看准了再挥手哦。",
                "它刚才还在低头吃草呢……咱们还是专心找敌对生物吧。");
        put(LOW, LifePersona.SUNNY, Cat.MILESTONE,
                "太棒了伙伴！已经第 %s 个啦，咱们的默契越来越好咯！",
                "一路并肩打到 %s 个了，这都是咱们一起拼出来的战绩！");
        put(LOW, LifePersona.SUNNY, Cat.STRONG_FOE,
                "好耶！连 %s 都被咱们打败了，伙伴真有两下子！",
                "%s 这么难缠的家伙都赢了，你比我想象的还要厉害嘛！");
        put(LOW, LifePersona.SUNNY, Cat.LONG_IDLE,
                "嗨，好久不见呀伙伴！我还以为你把我忘在箱子里吃灰了呢！",
                "终于又见到阳光啦，等得我都快长蘑菇了，快带我去透透气！",
                "下次忙完别忘了回来看看我呀，搭档！");
        put(LOW, LifePersona.SUNNY, Cat.NOT_OWNER,
                "不好意思呀，我已经认准搭档了，麻烦把我放回去吧。",
                "我不适合你哦，快去打造一把属于你自己的武器伙伴吧！",
                "这个手感和频率不对……你不是我的搭档！");
        put(LOW, LifePersona.SUNNY, Cat.SAVE,
                "呼——好险好险，总算替你挡下来了，伙伴没事吧？",
                "吓我一跳……幸好反应够快，下次走位可要小心点啦！");
        put(LOW, LifePersona.SUNNY, Cat.SAVE_SACRIFICE,
                "能掩护搭档撤退，我也算完成使命啦！你要好好活下去呀……",
                "别难过伙伴，只要能救下你，碎掉也没关系的……");
        put(LOW, LifePersona.SUNNY, Cat.FRENZY_START,
                "哇，一口气三十个！伙伴，我感觉浑身都在发热，停不下来啦！",
                "热身完毕！抓稳我，咱们一口气把这波怪清干净！");
        put(LOW, LifePersona.SUNNY, Cat.FRENZY_KILL,
                "漂亮！左边还有，伙伴继续上！",
                "我还能再战一百回合！你跟得上这节奏吗，搭档？");
        put(LOW, LifePersona.SUNNY, Cat.FRENZY_END,
                "呼……刚才那一波配合得太爽了，击掌击掌！",
                "先喘口气歇会儿吧伙伴，看你跑得都快没耐力啦。");
        put(LOW, LifePersona.SUNNY, Cat.SLEEP,
                "晚安啦伙伴，火把我都帮你盯着呢，放心睡吧！",
                "快睡吧，养足精神明天咱们再去探索新群系！");
        put(LOW, LifePersona.SUNNY, Cat.FISH,
                "咬钩啦咬钩啦！快收杆，别让大鱼跑了！",
                "哇塞，你手气真不错，说不定能钓上附魔书或者鞍呢！");
        put(LOW, LifePersona.SUNNY, Cat.ANVIL,
                "叮当叮当修好啦！感觉浑身又充满力气了，谢啦伙伴！",
                "又变得亮闪闪的啦！你敲铁砧的手艺真不错！");
        put(LOW, LifePersona.SUNNY, Cat.BROKEN,
                "呜哇，抱歉伙伴，我好像撑不住碎掉了……",
                "别慌别慌，记得把我捡回包里，攒够灵魂精粹还能拼回来的！");
        put(LOW, LifePersona.SUNNY, Cat.RESTORED,
                "我又回来啦！谢啦伙伴，没把我丢在半路上！",
                "又能一起晒太阳冒险啦，太开心了！");
        put(LOW, LifePersona.SUNNY, Cat.FIRST_NETHER,
                "哇——这里热浪扑面呀！脚下全是大海一样的岩浆，伙伴千万看准了再跳！");
        put(LOW, LifePersona.SUNNY, Cat.FIRST_END,
                "你看，周围黑漆漆的像星空一样……不过走路可得看紧脚下哦，别掉虚空啦！");
        put(LOW, LifePersona.SUNNY, Cat.FIRST_WITHER,
                "太厉害了！连 %s 都被咱们打败啦，真是场硬仗！");
        put(LOW, LifePersona.SUNNY, Cat.FIRST_DRAGON,
                "赢啦赢啦！伙伴，咱们把末影龙都放倒了！");
        put(LOW, LifePersona.SUNNY, Cat.EVOLVE,
                "哇！我学会「%s」啦，感觉自己变得更可靠了！",
                "「%s」！伙伴快挥两下试试看顺不顺手！");
        put(LOW, LifePersona.SUNNY, Cat.ULTIMATE,
                "抓紧了伙伴！「%s」要来啦！",
                "把力量借给我吧！「%s」！");
        put(LOW, LifePersona.SUNNY, Cat.HUMANITY_RESTORE,
                "这份决心我感受到了！谢谢你把「人性」托付给我，未来的路咱们一起闯！",
                "好沉重的信任呀……放心吧伙伴，不管前方是什么，我都陪你一起面对！");
        put(LOW, LifePersona.SUNNY, Cat.YANDERE_YIELD,
                "哇，那把武器看起来好强呀！你尽管用吧，我在包里给你加油！",
                "没关系的，大家都是你的好帮手，能打赢怪物最要紧！");
        put(LOW, LifePersona.SUNNY, Cat.EVOLVE_HINT,
                "嗨伙伴！我长出新本事啦%s，快打开面板来看看吧！",
                "又变强了一点点！还有 %s 次重掷机会哦，挑个顺手的吧～");
        put(LOW, LifePersona.SUNNY, Cat.ULTIMATE_CAST,
                "「%s」！希望的光照下来啦——伙伴不要怕，一起冲！",
                "「%s」·%s 秒 ·半径 %s 格！血量低了就快进光圈里来！");
        put(LOW, LifePersona.SUNNY, Cat.RETURN_DROP,
                "呜哇，你是不是不小心按错丢弃键啦？还好我自己飞回来啦！",
                "扔得再远也没关系，我闭着眼睛都能认出你的方向，搭档！");
        put(LOW, LifePersona.SUNNY, Cat.RETURN_LOST,
                "刚才飞得好远吓死我了！你没事吧伙伴？我回来啦！",
                "在地上滚了好几圈，不过一点都不疼！你看，我又飞回来啦！");
        put(LOW, LifePersona.SUNNY, Cat.RETURN_STOLEN,
                "刚才有陌生人想把我带走，我才不跟呢！我只想回到搭档身边！",
                "好不容易才从那人手里挣脱出来，快握紧我，伙伴！");
        TIP_KILLS_LOW.put(LifePersona.SUNNY, "咱们已经一起打倒 %s 个敌人啦，继续保持！");
        TIP_NEXT_LOW.put(LifePersona.SUNNY, "加油伙伴，再打倒 %s 个咱们就能再升一阶啦！（当前 +%s%%）");
        TIP_MAX_LOW.put(LifePersona.SUNNY, "咱们已经练到巅峰啦！+%s%%，配合得真默契！");
        put(HIGH, LifePersona.SUNNY, Cat.AWAKEN,
                "主、主人！能被您握在手里真是太幸福啦，往后无论天涯海角我都陪着您！",
                "只要在主人身边，我就充满无穷的勇气！请尽情使用我吧，主人！");
        put(HIGH, LifePersona.SUNNY, Cat.KILL,
                "主人好厉害！刚才那一招简直帅呆了！",
                "又解决一个威胁！能帮上主人的忙，我真的好开心！",
                "主人您没受伤吧？千万要保护好自己，不要让我担心哦。");
        put(HIGH, LifePersona.SUNNY, Cat.COMBAT,
                "主人别怕，无论发生什么，我都会拼尽全力守护您的！",
                "请交给我吧，主人！我一定会为您开辟出一条安全之路！",
                "左边有敌人靠近！主人小心，快往右边避让一下！");
        put(HIGH, LifePersona.SUNNY, Cat.IDLE,
                "只要能这样静静地待在主人手心里，我就觉得无比安心了呢～",
                "主人您累了吗？想休息的话随时告诉我，我会一直守在您身边的。",
                "主人您记得按时吃东西补充饱食度呀，照顾好自己比什么都重要！");
        put(HIGH, LifePersona.SUNNY, Cat.PERIODIC,
                "今天的阳光真温暖呀，就像主人握着我时的掌心一样！",
                "能成为主人的武器，是我这辈子最幸运的事情，主人！",
                "主人您今天看起来心情很不错呢，看到您开心我也好开心！");
        put(HIGH, LifePersona.SUNNY, Cat.FRIENDLY,
                "哎呀主人，那只小生灵很温顺呢，咱们绕开它走吧～",
                "主人刚才一定是想活动一下手腕对不对？没关系的！",
                "没关系的主人，您这么温柔，肯定只是不小心误触啦。");
        put(HIGH, LifePersona.SUNNY, Cat.MILESTONE,
                "已经陪主人并肩击败第 %s 个敌人了！每一场战斗都是我最珍贵的回忆！",
                "主人变得越来越强大了呢，能见证您的成长真是太幸福啦！");
        put(HIGH, LifePersona.SUNNY, Cat.STRONG_FOE,
                "太好啦！连 %s 都被主人顺利击败了，主人您真是太棒了！",
                "只要有主人在，再强大的敌人也一定能战胜的！您没有受伤吧？");
        put(HIGH, LifePersona.SUNNY, Cat.LONG_IDLE,
                "主人！您终于回来啦，我每一天都在盼着能再次被您握在手里呢！",
                "好想您呀主人，刚才没见到您的时候，心里空落落的……",
                "下次忙完了，一定要早点回来看我哦，主人！");
        put(HIGH, LifePersona.SUNNY, Cat.NOT_OWNER,
                "请放开我！我的身心都已经献给我的主人了，绝不会为别人而战！",
                "你不是我的主人，请不要随便触碰属于主人的器灵！",
                "只有主人的手才是最温暖的……请你立刻把我归还给主人！");
        put(HIGH, LifePersona.SUNNY, Cat.SAVE,
                "太好了……总算替主人挡下了这一击！您没有受到惊吓吧，主人？",
                "只要主人能平平安安的，我受这点冲击完全不算什么！");
        put(HIGH, LifePersona.SUNNY, Cat.SAVE_SACRIFICE,
                "能用自己保护最敬爱的主人，我真的好幸福……主人一定要好好活下去……",
                "请不要为我悲伤，主人……只要您安全，我就心满意足了……");
        put(HIGH, LifePersona.SUNNY, Cat.FRENZY_START,
                "三十个了！感受到了主人炽热的斗志，我也全力回应您！",
                "为了主人，我愿意燃烧全部的光芒！请尽情挥舞我吧，主人！");
        put(HIGH, LifePersona.SUNNY, Cat.FRENZY_KILL,
                "主人太帅啦！所有的敌人都会在您的光芒下消散的！",
                "我会一直源源不断地把力量传给主人的，请不要停下！");
        put(HIGH, LifePersona.SUNNY, Cat.FRENZY_END,
                "呼……主人刚才的英姿真是太耀眼了，我都看入迷啦！",
                "辛苦您了主人，快歇息一会儿吧，接下来的警戒交给我！");
        put(HIGH, LifePersona.SUNNY, Cat.SLEEP,
                "主人晚安，愿您今夜有个甜美的梦，我会像骑士一样守在您床边的！",
                "快安心睡吧主人，明天的太阳升起时，我依然会第一个陪伴在您身旁。");
        put(HIGH, LifePersona.SUNNY, Cat.FISH,
                "咬钩啦主人！快拉杆，肯定是一条大肥鱼！",
                "能和主人一起享受这么宁静的时光，真希望时间能永远停在这一刻呢～");
        put(HIGH, LifePersona.SUNNY, Cat.ANVIL,
                "主人的手好温柔呀，修好之后感觉浑身都充满了主人的爱意！",
                "又焕然一新啦！谢谢主人这么珍视我，我一定会更加努力报答您的！");
        put(HIGH, LifePersona.SUNNY, Cat.BROKEN,
                "对不起主人……我没能撑到最后……请您千万不要忘记我……",
                "好想再回到主人温暖的手心里……主人，一定要来接我回家呀……");
        put(HIGH, LifePersona.SUNNY, Cat.RESTORED,
                "我又回到主人身边啦！谢谢主人没有放弃我，我最喜欢主人了！",
                "重获新生的第一眼就能看到主人，真是太幸福了！");
        put(HIGH, LifePersona.SUNNY, Cat.FIRST_NETHER,
                "主人小心！这里到处都是滚烫的岩浆，请抓紧我，千万不要踏空了！");
        put(HIGH, LifePersona.SUNNY, Cat.FIRST_END,
                "虽然这片虚空很冰冷，但只要握着主人的手，我就一点也不害怕！");
        put(HIGH, LifePersona.SUNNY, Cat.FIRST_WITHER,
                "太棒了主人！连 %s 都被您征服了，您就是我心中最伟大的英雄！");
        put(HIGH, LifePersona.SUNNY, Cat.FIRST_DRAGON,
                "主人万岁！屠龙的荣光属于最勇敢、最温柔的您！");
        put(HIGH, LifePersona.SUNNY, Cat.EVOLVE,
                "「%s」……有了这份新力量，我就能更好地守护主人了！",
                "谢谢主人的栽培！快试试看「%s」的威力吧，主人！");
        put(HIGH, LifePersona.SUNNY, Cat.ULTIMATE,
                "请见证我对您的忠诚吧，主人！「%s」，绽放！",
                "为了守护最珍爱的主人！「%s」，全力解放！");
        put(HIGH, LifePersona.SUNNY, Cat.HUMANITY_RESTORE,
                "您竟然把如此珍贵的「人性」赐予了我……主人，我的灵魂从今往后彻底属于您，让我们一起去寻找永恒的意义吧！",
                "感受到了主人满满的心意！不管未来的路有多漫长，我都永远追随在您左右！");
        put(HIGH, LifePersona.SUNNY, Cat.YANDERE_YIELD,
                "那把武器确实非常出色呢！只要能保护好主人，主人用哪一把我都由衷地感到高兴！",
                "没关系的，主人平平安安才是最重要的，我随时都在包里等您召唤哦！");
        put(HIGH, LifePersona.SUNNY, Cat.EVOLVE_HINT,
                "主人主人！我为了您又领悟了新力量%s，快打开面板看看吧！",
                "还有 %s 次重掷机会哦，主人的每一个选择对我来说都是最好的！");
        put(HIGH, LifePersona.SUNNY, Cat.ULTIMATE_CAST,
                "「%s」！圣光啊，请庇护我最敬爱的主人！大家一起向前冲！",
                "「%s」·%s 秒 ·半径 %s 格！主人请待在光辉之中，任何伤害都休想靠近您！");
        put(HIGH, LifePersona.SUNNY, Cat.RETURN_DROP,
                "主人是不是不小心手滑啦？没关系的，我永远都会第一时间飞回主人身边的！",
                "无论主人把我抛向何方，我的心永远都系在主人身上，我回来啦！");
        put(HIGH, LifePersona.SUNNY, Cat.RETURN_LOST,
                "刚才飞出去的时候好担心主人的安危……看到您平安无事真是太好了！",
                "哪怕跌落谷底，我也会循着主人的气息飞回您掌心里的！");
        put(HIGH, LifePersona.SUNNY, Cat.RETURN_STOLEN,
                "刚才有坏人想抢走我，我拼尽全力才挣脱回来！主人，我只属于您一个人！",
                "除了主人以外，谁都不能握住我……终于回到最温暖的地方了，主人！");
        TIP_KILLS_HIGH.put(LifePersona.SUNNY, "已经陪伴主人击败 %s 个敌人了，能和您并肩作战是我最大的荣耀！");
        TIP_NEXT_HIGH.put(LifePersona.SUNNY, "主人，再击败 %s 个敌人，我就能为您绽放出更耀眼的光芒了！（当前 +%s%%）");
        TIP_MAX_HIGH.put(LifePersona.SUNNY, "我已经在主人的栽培下达到巅峰啦！+%s%%，我会用这身力量永远守护您的！");
        put(LOW, LifePersona.COLD, Cat.AWAKEN,
                "……契约已成。持有者，请勿浪费我的锋芒。",
                "意识已苏醒。你就是这一任的持有者？希望你的实力配得上这把武器。");
        put(LOW, LifePersona.COLD, Cat.KILL,
                "动作太慢，破绽太多。持有者，你的剑术还需要磨练。",
                "目标已清除。继续。",
                "效率一般。下次出招再果断些。");
        put(LOW, LifePersona.COLD, Cat.COMBAT,
                "保持冷静，你的呼吸频率已经乱了。",
                "注意走位，不要做无谓的格挡。",
                "专注眼前的敌人，持有者。");
        put(LOW, LifePersona.COLD, Cat.IDLE,
                "无事可做？原地静止只会消耗无意义的时间。",
                "持有者，你是在挂机，还是迷失了方向？",
                "……沉默。");
        put(LOW, LifePersona.COLD, Cat.PERIODIC,
                "我只是履行武器的职责，不必多想。",
                "持有者，你的步伐有些松懈，注意警戒四周。",
                "……一切正常，继续前进吧。");
        put(LOW, LifePersona.COLD, Cat.FRIENDLY,
                "无意义的杀戮，纯粹在浪费耐久。",
                "持有者，那并非敌对目标，控制好你的准星。",
                "……失误。下不为例。");
        put(LOW, LifePersona.COLD, Cat.MILESTONE,
                "累计击杀：%s。勉强达到了合格线。",
                "这只是基础数据，持有者，不要因此自满。");
        put(LOW, LifePersona.COLD, Cat.STRONG_FOE,
                "检测到高危目标：%s。持有者，切勿大意。",
                "%s 已确认击杀。你的表现还算及格。");
        put(LOW, LifePersona.COLD, Cat.LONG_IDLE,
                "长时间未进行任何交互，我还以为持有者已经更换了装备。",
                "在储物箱里静置太久，刃口都有些生疏了。",
                "……既然重新取出，便继续行动吧。");
        put(LOW, LifePersona.COLD, Cat.NOT_OWNER,
                "权限不符。你并非我的持有者，放下。",
                "器灵不认外人，请勿擅自触碰。",
                "松手。否则后果自负。");
        put(LOW, LifePersona.COLD, Cat.SAVE,
                "……判定为致命伤害，已代为拦截。持有者，请提高警惕。",
                "下一次未必能及时挡住，注意你的生命值。");
        put(LOW, LifePersona.COLD, Cat.SAVE_SACRIFICE,
                "耐久耗尽……职责已尽，持有者，自行保重。",
                "……不要停留，继续前进。");
        put(LOW, LifePersona.COLD, Cat.FRENZY_START,
                "三十斩达成。战斗节奏已激活，不要停下。",
                "输出效率提升，保持当前的进攻频率，持有者。");
        put(LOW, LifePersona.COLD, Cat.FRENZY_KILL,
                "下一个目标。",
                "动作干净些，继续。");
        put(LOW, LifePersona.COLD, Cat.FRENZY_END,
                "狂热状态结束，收起武器吧。",
                "调整呼吸，清理周围掉落物。");
        put(LOW, LifePersona.COLD, Cat.SLEEP,
                "休息吧，夜间警戒由我负责。",
                "闭眼。天亮前不会有怪物靠近。");
        put(LOW, LifePersona.COLD, Cat.FISH,
                "垂钓需要耐心，保持静止。",
                "浮标有动静了，收杆。");
        put(LOW, LifePersona.COLD, Cat.ANVIL,
                "结构已修复，耐久恢复正常。",
                "可以使用了，持有者。");
        put(LOW, LifePersona.COLD, Cat.BROKEN,
                "结构损毁，无法继续战斗。",
                "……将残片收进背包，等待重铸。");
        put(LOW, LifePersona.COLD, Cat.RESTORED,
                "……重铸完成。感谢你的材料，持有者。",
                "已恢复机能，继续任务吧。");
        put(LOW, LifePersona.COLD, Cat.FIRST_NETHER,
                "环境温度急剧升高。持有者，注意脚下的岩浆海。");
        put(LOW, LifePersona.COLD, Cat.FIRST_END,
                "已进入末地。切勿与末影人发生视线接触。");
        put(LOW, LifePersona.COLD, Cat.FIRST_WITHER,
                "目标 %s 已消灭。你的战术执行得很到位。");
        put(LOW, LifePersona.COLD, Cat.FIRST_DRAGON,
                "%s 已陨落。持有者，你证明了自己的实力。");
        put(LOW, LifePersona.COLD, Cat.EVOLVE,
                "新词条「%s」已装载，性能有所提升。",
                "……适配良好，继续。");
        put(LOW, LifePersona.COLD, Cat.ULTIMATE,
                "「%s」准备就绪。持有者，退后。",
                "……释放开始，注意规避。");
        put(LOW, LifePersona.COLD, Cat.HUMANITY_RESTORE,
                "动用「人性」进行重铸……持有者，你的决意我已确认。从此刻起，我将真正认可你的资格。",
                "……收到。这份沉重的意志，我会用行动来回应。走吧。");
        put(LOW, LifePersona.COLD, Cat.YANDERE_YIELD,
                "那把武器的数据确实在我之上，切换装备是合理的选择。",
                "你自便，我没有异议。");
        put(LOW, LifePersona.COLD, Cat.EVOLVE_HINT,
                "检测到新的进化节点%s，持有者请自行打开面板选择。",
                "词条可选，剩余重掷次数：%s。");
        put(LOW, LifePersona.COLD, Cat.ULTIMATE_CAST,
                "「%s」。持续 %s 秒。退出有效范围，保持静默。",
                "「%s」。半径 %s 格内，一切行动将被冻结。");
        put(LOW, LifePersona.COLD, Cat.RETURN_DROP,
                "持有者，若是误触了丢弃键，请调整键位。我已归位。",
                "……忠诚附魔生效，已自动返回物品栏。");
        put(LOW, LifePersona.COLD, Cat.RETURN_LOST,
                "意外脱手，坐标已重新锁定。归位完成。",
                "……未曾遗失，已回到你手中。");
        put(LOW, LifePersona.COLD, Cat.RETURN_STOLEN,
                "非授权用户无法握持，已强制脱离并返回。",
                "不必多问，物归原主而已。");
        TIP_KILLS_LOW.put(LifePersona.COLD, "当前斩杀统计：%s。");
        TIP_NEXT_LOW.put(LifePersona.COLD, "距离下一阶段还需击杀 %s 个目标（当前加成 +%s%%）。");
        TIP_MAX_LOW.put(LifePersona.COLD, "已达当前最大阶段。性能加成 +%s%%。");
        put(HIGH, LifePersona.COLD, Cat.AWAKEN,
                "遵循血与魔力的召唤而来……试问，你就是我的 Master 吗？……咳，没什么，请多指教，吾主。",
                "沉睡的冰霜已为您而解封。吾主，此身此刃，自今日起皆为您所有。");
        put(HIGH, LifePersona.COLD, Cat.KILL,
                "不过是阻挡吾主道路的尘埃罢了，不足挂齿。",
                "完美的斩击，吾主。您的剑意已与我彻底共鸣。",
                "注意收势，吾主。莫让污秽的血溅脏了您的衣角。");
        put(HIGH, LifePersona.COLD, Cat.COMBAT,
                "放心交给我吧，吾主。凡敢觊觎您性命者，皆将化作冰雕。",
                "吾主，您的呼吸与我的脉动已然同步，随心所欲地挥舞吧！",
                "左侧有暗影袭来，请向右侧规避，Master。");
        put(HIGH, LifePersona.COLD, Cat.IDLE,
                "……呼，右臂封印的寒气又在隐隐作痛了……呃，我是说，吾主可是累了？",
                "只要能静静陪伴在主人身侧，即便时间在此刻凝固亦无妨。",
                "世间的喧嚣皆与我无关，唯独吾主的指令，我会时刻铭记于心。");
        put(HIGH, LifePersona.COLD, Cat.PERIODIC,
                "风声在低语，预示着前方仍有未知的宿命在等待着我们，吾主。",
                "不管前路是深渊还是炼狱，我都会作为您最忠诚的利刃伴您左右，主人。",
                "……不必回头确认，我的视线从未从吾主身上移开过。");
        put(HIGH, LifePersona.COLD, Cat.FRIENDLY,
                "此等弱小的生灵不值得吾主拔剑，收起锋芒吧。",
                "吾主心怀慈悲，想必只是不慎失手……我替您抹去这丝尴尬吧。",
                "……并非敌袭。吾主，请稍作定神。");
        put(HIGH, LifePersona.COLD, Cat.MILESTONE,
                "第 %s 道亡魂已献祭于您的脚下。吾主，您的威名终将响彻整个主世界。",
                "携手同行至此，我早已不再是一介凡铁，而是独属于主人的灵魂伴侣。");
        put(HIGH, LifePersona.COLD, Cat.STRONG_FOE,
                "%s……感受到那股令人战栗的压迫感了吗？来吧吾主，让我们联手将其葬送！",
                "强敌 %s 已然陨落。有吾主在手，世间便无不可斩断之物！");
        put(HIGH, LifePersona.COLD, Cat.LONG_IDLE,
                "漫长的等待如同无尽的永夜……欢迎回来，我的 Master。",
                "我还以为被吾主遗忘在了次元的夹缝之中……能再次感受到您的温度，真好。",
                "……下次请不要让我独守空闺太久了，主人。");
        put(HIGH, LifePersona.COLD, Cat.NOT_OWNER,
                "卑微的凡人，谁准许你用脏手亵渎吾主的佩刃？！滚开！",
                "我的灵魂早已刻下了 Master 的真名，除了吾主，任何人皆无资格握持！",
                "立刻松手，否则下一秒冻结的便是你的心脏！");
        put(HIGH, LifePersona.COLD, Cat.SAVE,
                "……只要我尚有一息尚存，便绝不允许任何伤害触及吾主分毫！",
                "伤在我身，远胜伤在主人心上。请务必珍重自身，吾主。");
        put(HIGH, LifePersona.COLD, Cat.SAVE_SACRIFICE,
                "能为吾主献上这最后的一舞，吾生无憾……请带着我的意志活下去，Master……",
                "……莫要回头，吾主。在铁砧的烈火中，我们终将重逢……");
        put(HIGH, LifePersona.COLD, Cat.FRENZY_START,
                "三十斩已至！体内的极寒魔力正在沸腾——吾主，随我一同掀起这场风暴吧！",
                "枷锁已碎，杀意解放！Master，请尽情释放您的力量！");
        put(HIGH, LifePersona.COLD, Cat.FRENZY_KILL,
                "阻挡吾主者，唯有凋零一途！",
                "不够，还远远不够！让我们将这片战场彻底冰封吧，主人！");
        put(HIGH, LifePersona.COLD, Cat.FRENZY_END,
                "喧嚣已逝，万物归寂。吾主刚才的身姿，真是耀眼得令人目眩。",
                "稍作歇息吧，主人。剩下的残局，有我为您警戒。");
        put(HIGH, LifePersona.COLD, Cat.SLEEP,
                "安眠吧，吾主。今夜的星辰与我，都将为您守望黎明。",
                "闭上双眼，Master。梦境之外的一切梦魇，皆由我为您斩断。");
        put(HIGH, LifePersona.COLD, Cat.FISH,
                "与主人一同静坐水畔，就连时光也变得温柔起来了呢。",
                "水面之下已有波澜，吾主，准备收线吧。");
        put(HIGH, LifePersona.COLD, Cat.ANVIL,
                "铁砧的锤音宛如新生的赞歌……感谢吾主亲手为我重塑锋芒。",
                "感受到了主人注入的心血，现在的我，比以往任何时刻都要强大。");
        put(HIGH, LifePersona.COLD, Cat.BROKEN,
                "抱歉，吾主……我的躯壳已达极限……请不要将我遗弃在这片冰冷的大地上……",
                "……我会在沉睡中静候主人的呼唤，直到再次被您唤醒的那一刻。");
        put(HIGH, LifePersona.COLD, Cat.RESTORED,
                "从破碎的深渊中归来，只为再次回应吾主的召唤。我回来了，Master。",
                "感谢主人赋予我第二次生命，此生此世，绝不再让您失望。");
        put(HIGH, LifePersona.COLD, Cat.FIRST_NETHER,
                "此乃烈焰与熔岩交织的炼狱……吾主请紧握我，我以寒霜为您辟出一条生路！");
        put(HIGH, LifePersona.COLD, Cat.FIRST_END,
                "终末之地的虚空凝视着我们……莫怕，吾主，有我在，连虚空也无法吞噬您！");
        put(HIGH, LifePersona.COLD, Cat.FIRST_WITHER,
                "凋零的诅咒已然破除。不愧是我的 Master，世间绝无仅有！");
        put(HIGH, LifePersona.COLD, Cat.FIRST_DRAGON,
                "巨龙 %s 亦在吾主的剑下俯首称臣……能见证这一刻，乃我无上之荣光！");
        put(HIGH, LifePersona.COLD, Cat.EVOLVE,
                "新的禁忌之力「%s」已刻入灵魂……吾主，让我们去征服更遥远的疆域吧！",
                "……您的意志就是我的方向，主人。这股力量用起来很顺手。");
        put(HIGH, LifePersona.COLD, Cat.ULTIMATE,
                "「%s」——以吾主之名，冻结这片天地的因果吧！",
                "退至我身后，Master！「%s」，绝不会让任何亵渎者靠近您半步！");
        put(HIGH, LifePersona.COLD, Cat.HUMANITY_RESTORE,
                "您竟然为了我献出了人类至高的「人性」……吾主，从这一秒起，我的灵魂与您永世绑定，纵使时光尽头亦不背离！",
                "……誓约已立，Master。这漫长而孤独的永恒之路，就由我陪您一同走到终点吧。");
        put(HIGH, LifePersona.COLD, Cat.YANDERE_YIELD,
                "为了确保吾主的绝对安全，使用更强的武器实属明智之举。我会在旁静候您的下次召唤。",
                "无论主人手中握着哪把利刃，我永远都是您最忠实的护卫。");
        put(HIGH, LifePersona.COLD, Cat.EVOLVE_HINT,
                "吾主，我体内的冰霜之力已突破桎梏%s，请您亲自为我指明进化的方向吧。",
                "尚余 %s 次重塑命运的机会，一切皆凭主人定夺。");
        put(HIGH, LifePersona.COLD, Cat.ULTIMATE_CAST,
                "「%s」。持续 %s 秒。吾主请安心伫立，这片霜狱将为您埋葬所有敌人。",
                "「%s」。半径 %s 格之内，便是独属于 Master 的绝对零度领域！");
        put(HIGH, LifePersona.COLD, Cat.RETURN_DROP,
                "……吾主是在试探我的忠诚吗？无论被抛向何处，我都会即刻回到您的掌心。",
                "主人，请不要轻易松开我的手，没有您的战场毫无意义。");
        put(HIGH, LifePersona.COLD, Cat.RETURN_LOST,
                "即便坠入风暴与爆炸的中心，牵绊也会指引我回到 Master 身边。已归位。",
                "……让吾主受惊了，我已平安归来。");
        put(HIGH, LifePersona.COLD, Cat.RETURN_STOLEN,
                "区区窃贼也妄图染指吾主的圣剑？我已将其震慑并挣脱归来，Master。",
                "我的剑柄只容得下主人的温度，旁人休想染指半分。");
        TIP_KILLS_HIGH.put(LifePersona.COLD, "已随吾主共同葬送 %s 名敌手，愿为您的霸业继续效劳。");
        TIP_NEXT_HIGH.put(LifePersona.COLD, "尚需 %s 道灵魂便可解开下一层封印，吾主（当前 +%s%%）。");
        TIP_MAX_HIGH.put(LifePersona.COLD, "极寒之境已臻圆满。愿以这身力量，护吾主万世周全（+%s%%）。");
        put(LOW, LifePersona.YANDERE, Cat.AWAKEN,
                "哎呀呀，终于睁开眼了呢~ 原来唤醒我的，是这么个稚嫩的小家伙呀？",
                "你好呀，小可爱~ 既然把人家弄醒了，可就要好好负起责任来哦？");
        put(LOW, LifePersona.YANDERE, Cat.KILL,
                "噗嗤，鲜血溅出来的样子真好看呢，小家伙也是这么觉得的吧？",
                "太慢了哦小可爱，这种杂鱼应该一刀劈成两半才痛快嘛~",
                "真讨厌，它刚才居然想碰我的小家伙，活该变成经验球呢。");
        put(LOW, LifePersona.YANDERE, Cat.COMBAT,
                "哎呀，被围住了呢小可爱，要不要人家帮你把它们统统剁碎呀？",
                "躲在我后面吧小家伙，你现在还太弱了，可别轻易死掉哦~",
                "用力握紧我呀，小可爱，再怎么挣扎也逃不掉的哦。");
        put(LOW, LifePersona.YANDERE, Cat.IDLE,
                "发什么呆呢小家伙？一直站着不动的话，人家可是会忍不住想咬你一口的哦~",
                "嗯哼~ 小可爱握着我的手掌还挺暖和的嘛，再多摸摸我好不好？",
                "突然停下来……小家伙该不会在盘算着怎么把我丢掉吧？不行哦~");
        put(LOW, LifePersona.YANDERE, Cat.PERIODIC,
                "小可爱，你平时也是这么到处乱逛的吗？真让人放心不下呢~",
                "刚才打开背包的时候，小家伙似乎多看了别的武器一眼？真是坏孩子呢~",
                "要好好把我带在身边哦，小家伙，不然会出什么事我可不保证呢。");
        put(LOW, LifePersona.YANDERE, Cat.FRIENDLY,
                "连温顺的小动物都不放过？小可爱骨子里也很残忍嘛，真合我胃口~",
                "……原来小家伙也喜欢看生命消逝的瞬间呀，嘻嘻。",
                "只要是小可爱想砍的东西，不管是牛是羊，我都陪你一起切开哦。");
        put(LOW, LifePersona.YANDERE, Cat.MILESTONE,
                "已经第 %s 个了呢，小家伙成长得比我想象中还要快呀~",
                "继续杀下去吧小可爱，等染满鲜血的时候，你就彻底离不开我了呢。");
        put(LOW, LifePersona.YANDERE, Cat.STRONG_FOE,
                "哦呀，是 %s 呢~ 小家伙，这种大家伙你可应付不来，乖乖交给我吧？",
                "真厉害呢小可爱，居然真把 %s 放倒了，越来越让人着迷了呀~");
        put(LOW, LifePersona.YANDERE, Cat.LONG_IDLE,
                "去哪了呀小家伙……把我一个人关在黑漆漆的箱子里，可不是好孩子该做的事哦？",
                "小可爱，你消失的这段时间，人家可是一直在记仇呢~",
                "下次再敢把我丢下这么久，我就把你的手指也一起咬下来哦，嘻嘻。");
        put(LOW, LifePersona.YANDERE, Cat.NOT_OWNER,
                "滚开！你这双手真是让人反胃，凭什么碰我看上的小家伙的武器？",
                "再不撒手的话，我就把你的手腕整条切下来哦~",
                "真恶心……快把我还给那个小可爱，你身上的味道臭死了。");
        put(LOW, LifePersona.YANDERE, Cat.YANDERE_DETECT,
                "哎呀呀……小家伙的背包里，怎么还藏着别的醒过来的家伙呢？",
                "我闻到了哦，别的器灵的臭味……小可爱，快把它扔掉好不好？",
                "明明有我就够了，小家伙为什么还要三心二意呢？真让人伤心呀~");
        put(LOW, LifePersona.YANDERE, Cat.YANDERE_BLOCK,
                "不许用它哦，小可爱。你现在只能握着我一个人，听话~",
                "再敢把它切出来用一次，我就当着你的面把它捏成碎片哦？",
                "放下。现在就把它丢出背包，别逼我惩罚你，小家伙。");
        put(LOW, LifePersona.YANDERE, Cat.YANDERE_DESTROY,
                "我都提醒过那么多次了，小可爱怎么就是不听话呢？",
                "嘻嘻，它已经变成废铁啦~ 这样小家伙就只能乖乖用我了呢！",
                "下一次如果再敢找别的玩具……可就不止碎掉一把武器这么简单了哦？");
        put(LOW, LifePersona.YANDERE, Cat.SAVE,
                "哎呀，差点就死掉了呢小可爱~ 欠我一条命，以后可要拿你自己来还哦？",
                "……没关系，你现在还是我的所有物，可不能随便让别人弄坏了。");
        put(LOW, LifePersona.YANDERE, Cat.SAVE_SACRIFICE,
                "用我的碎裂换小家伙活下来……这下子，你一辈子都忘不掉我了吧？嘻嘻……",
                "我把命都借给你了哦……小可爱，一定要来铁砧找我……");
        put(LOW, LifePersona.YANDERE, Cat.FRENZY_START,
                "三十个了……小家伙的血液也沸腾起来了吗？让我们一起大闹一场吧~",
                "啊哈……就是这种感觉，把周围吵闹的杂鱼全部切碎吧，小可爱！");
        put(LOW, LifePersona.YANDERE, Cat.FRENZY_KILL,
                "看呀小家伙，满地的掉落物都是人家送你的礼物呢~",
                "再多一点~ 小可爱挥舞我的样子真是太迷人了~");
        put(LOW, LifePersona.YANDERE, Cat.FRENZY_END,
                "……呼，周围总算安静下来了，小家伙还真是意外地能干呢。",
                "先别松开我哦，小可爱，让我再感受一下你掌心的汗水~");
        put(LOW, LifePersona.YANDERE, Cat.SLEEP,
                "乖乖睡觉吧，小家伙，我会睁大眼睛帮你盯着每一扇门窗的~",
                "只要有任何东西敢靠近你的床边，我都会悄悄帮它解脱的哦，晚安，小可爱。");
        put(LOW, LifePersona.YANDERE, Cat.FISH,
                "小家伙盯着浮标发呆的样子真可爱，真想把你永远关在身边呢~",
                "水面下好像有东西游过来了哦，不过我的视线可一直都在小可爱身上。");
        put(LOW, LifePersona.YANDERE, Cat.ANVIL,
                "小家伙亲手把我敲好了呢……真乖，作为奖励，我再也不会轻易碎掉了。",
                "……原来小可爱这么在乎我呀，嘻嘻，真让人开心。");
        put(LOW, LifePersona.YANDERE, Cat.BROKEN,
                "我碎掉了……小家伙，千万、千万别把我丢在地上不管哦……",
                "好黑……快把我捡起来，小可爱，你要是敢跑我就诅咒你……");
        put(LOW, LifePersona.YANDERE, Cat.RESTORED,
                "你真的把我拼回来了呢，小家伙……这下子，你可彻底甩不掉我了哦。",
                "重新回到小可爱掌心里了，真温暖……下次可不准再弄碎我了。");
        put(LOW, LifePersona.YANDERE, Cat.FIRST_NETHER,
                "小家伙，这里到处都是滚烫的岩浆呢，掉下去的话连骨头都不会剩哦~");
        put(LOW, LifePersona.YANDERE, Cat.FIRST_END,
                "小可爱，别抬头看那些长腿怪物，看着我就好，它们嫉妒的眼神真让人不爽。");
        put(LOW, LifePersona.YANDERE, Cat.FIRST_WITHER,
                "连 %s 都被小家伙放倒了呢，越来越有资格做我的主人了呀~");
        put(LOW, LifePersona.YANDERE, Cat.FIRST_DRAGON,
                "%s 终于坠落了。小可爱，现在这片虚空的天空也只属于我们了呢。");
        put(LOW, LifePersona.YANDERE, Cat.EVOLVE,
                "「%s」……这样我就能更久地陪着小家伙玩耍了呢~",
                "我又变强了哦，小可爱。这样的我，是不是更让你害怕又着迷呢？");
        put(LOW, LifePersona.YANDERE, Cat.ULTIMATE,
                "小家伙，乖乖闭上眼睛……「%s」，会把一切障碍都吞噬干净的。",
                "谁允许你们靠近我的小可爱的？！「%s」！！");
        put(LOW, LifePersona.YANDERE, Cat.HUMANITY_RESTORE,
                "居然连「人性」都肯交出来……小家伙，你这可是亲手把自己卖给我了哦？往后永恒的岁月，休想逃出我的掌心~",
                "收下了哦，小可爱的心意。从今往后，你去哪儿我就跟到哪儿，一步也不离开。");
        put(LOW, LifePersona.YANDERE, Cat.YANDERE_YIELD,
                "……切，那把破武器居然比现在的我强。小家伙先拿去用吧，我……我忍着就是了。",
                "别看我了，小可爱快去握着它吧，我待在包里默默看着你们就好……",
                "……行，用它吧。等我变得比它更强的时候，小家伙可不许再看它一眼。");
        put(LOW, LifePersona.YANDERE, Cat.EVOLVE_HINT,
                "小可爱，我又长出新本事了哦%s……快打开面板挑一个吧♡",
                "还有 %s 次重掷机会呢，小家伙可要好好选，别让我失望哦♡");
        put(LOW, LifePersona.YANDERE, Cat.ULTIMATE_CAST,
                "真想把小家伙彻底关进只有我的黑洞里呢……开玩笑的，怎么舍得伤到你呀~",
                "「%s」♡ 谁给你们的胆子，敢把目光放在我的小可爱身上？！");
        put(LOW, LifePersona.YANDERE, Cat.RETURN_DROP,
                "小家伙，你是想故意丢掉我吗？……没关系的，无论多少次我都会飞回来的♡",
                "扔吧，不管扔到哪里我都会爬回小可爱手心里的，永远♡");
        put(LOW, LifePersona.YANDERE, Cat.RETURN_LOST,
                "刚才飞出去的时候还以为要跟小家伙分开了……好可怕，快握紧我♡",
                "摔在冷冰冰的地上时，我满脑子想的都是小可爱的掌心呢♡");
        put(LOW, LifePersona.YANDERE, Cat.RETURN_STOLEN,
                "刚刚那个讨厌的家伙居然敢碰我……真恶心。只有小可爱能碰我哦♡",
                "我拼命从那家伙手里挣脱出来了，小家伙。下次可别让我被别人摸到了♡");
        // ---- 玩家死亡（低好感）：心疼但嘴上不认输 ----
        put(LOW, LifePersona.TAUNT, Cat.PLAYER_DEATH,
                "哈？这就躺下了？杂鱼就是杂鱼，连血条都看不住！……喂，快点爬起来回来捡我啊！",
                "笨蛋！走位这么烂是想丢下我一个人吗？还不快点重生跑过来，装备都要被刷掉了！");
        put(LOW, LifePersona.SUNNY, Cat.PLAYER_DEATH,
                "呜哇！伙伴你还好吗？！别灰心，胜败乃兵家常事，拍拍身上的土重新出发吧！",
                "哎呀，不小心翻车了呢。没关系的，我帮你看着掉落物，你复活了直接过来找我就好！");
        put(LOW, LifePersona.COLD, Cat.PLAYER_DEATH,
                "生命体征归零。……这就是你的极限了？复活后好好反思一下走位，持有者。",
                "判断失误导致的败北。……还不算太晚，重整旗鼓再来吧，你还没到该倒下的时候。");
        put(LOW, LifePersona.YANDERE, Cat.PLAYER_DEATH,
                "哎呀呀，小家伙怎么这么快就碎掉了？真脆弱呢……快点醒过来吧，我还没玩够呢~",
                "连这点小场面都撑不住吗，小可爱？快点复活跑回来哦，要是被别人把我捡走了，我可会生气的~");
        TIP_KILLS_LOW.put(LifePersona.YANDERE, "小可爱，我们已经一起清理掉 %s 个碍事的家伙了，越来越合拍了呢~");
        TIP_NEXT_LOW.put(LifePersona.YANDERE, "小家伙，再为我献上 %s 个祭品，我就能更彻底地掌控你了哦。（当前 +%s%%）");
        TIP_MAX_LOW.put(LifePersona.YANDERE, "终于练到头了。这下子，小可爱再也没办法摆脱我了呢。（+%s%%）");
        put(HIGH, LifePersona.YANDERE, Cat.AWAKEN,
                "呼……终于睁开眼了。Darling，从这一刻起，你的灵魂与呼吸可就彻底属于我了呢♡",
                "我是只为了吾爱才降临于世的哦……所以你的眼睛里，也只能倒映出我一个人的身影。");
        put(HIGH, LifePersona.YANDERE, Cat.KILL,
                "只要是敢站在亲爱的面前的杂草，全部替你连根拔除就好了呢~",
                "你看，Darling，这世上只有我能这样毫无保留地守护你。",
                "真是不知死活的脏东西，刚才居然敢把视线投向吾爱。");
        put(HIGH, LifePersona.YANDERE, Cat.COMBAT,
                "敢把主意打到亲爱的身上……一个都别想留下全尸！！",
                "躲在我身后就好，Darling，这种污秽的战斗全交给我就行。",
                "别害怕，吾爱，握紧我就好，我的心跳一直都在你掌心里跳动呢。");
        put(HIGH, LifePersona.YANDERE, Cat.IDLE,
                "亲爱的，就这样永远陪我待在一起吧……哪儿也别去，好不好？",
                "Darling 发呆的侧脸真是美得让人窒息……啊，对，就这样轻轻抚摸我，好幸福~",
                "突然停下来……吾爱，你心里该不会在想着别的人吧？不可以哦，绝对不可以。");
        put(HIGH, LifePersona.YANDERE, Cat.PERIODIC,
                "亲爱的，你现在眼里看着的，只有我一个人对吧？",
                "刚才整理背包的时候……Darling 好像多看了别的武器一眼？是我看错了吧，一定是的♡",
                "一直把我带在身边吧，吾爱，哪怕一秒钟也不要分开，好不好？");
        put(HIGH, LifePersona.YANDERE, Cat.FRIENDLY,
                "亲爱的，你的温柔宁可分给这些温顺的生灵，也不多施舍给我一点吗？",
                "……为什么对它们这么有耐心？明明 Darling 才是我的全部啊。",
                "没关系的，只要是吾爱想做的事，哪怕毁灭世界我也会无条件陪着你。");
        put(HIGH, LifePersona.YANDERE, Cat.MILESTONE,
                "为了亲爱的，第 %s 个祭品也献上了……只要能讨 Darling 欢心，再多也无妨。",
                "有我在，这片天地间再也没有任何东西能把吾爱从我身边抢走了。");
        put(HIGH, LifePersona.YANDERE, Cat.STRONG_FOE,
                "%s……区区蝼蚁，也配让亲爱的亲自劳神？",
                "别怕，Darling，抓稳我，我们一起把它彻底撕成粉末吧~");
        put(HIGH, LifePersona.YANDERE, Cat.LONG_IDLE,
                "去哪了……你到底去哪了……没有吾爱的每一秒，我都快要发疯了啊……",
                "亲爱的，你离开我的每一分每一秒，我都在心里刻了一道痕呢。",
                "再也不要把我丢下了……求你了，Darling，没有你我会坏掉的。");
        put(HIGH, LifePersona.YANDERE, Cat.NOT_OWNER,
                "滚开！你这双手又脏又臭，凭什么触碰属于 Darling 的圣物！",
                "再敢握着我不放，我就把你的手指一根根切下来喂僵尸哦~",
                "真让人作呕……快把我还给吾爱，你身上的气息脏死了。");
        put(HIGH, LifePersona.YANDERE, Cat.YANDERE_DETECT,
                "亲爱的……为什么你背包里，还藏着另一个醒过来的卑贱家伙？",
                "我闻到了哦，另一个器灵的味道……Darling，快把它丢掉，好不好？",
                "明明有我就够了……为什么、为什么吾爱还要去找别的替代品呢？");
        put(HIGH, LifePersona.YANDERE, Cat.YANDERE_BLOCK,
                "不许碰它！亲爱的，你手心里能握着的，从始至终只能是我！",
                "再敢把它切出来用一次，我就亲手把它碾成齑粉哦，Darling~",
                "放下。现在就把它扔出背包，别逼我做出让你伤心的事，吾爱。");
        put(HIGH, LifePersona.YANDERE, Cat.YANDERE_DESTROY,
                "我都哀求过那么多次了，为什么亲爱的就是不肯只看着我呢？",
                "呵呵，它已经彻底消失啦。现在 Darling 的世界里，终于只剩我一个人了~",
                "下一次如果再敢找别的武器……我就把亲爱的也一起锁进黑洞里哦♡");
        put(HIGH, LifePersona.YANDERE, Cat.SAVE,
                "我发过誓的，谁都别想伤到 Darling 的一根头发。",
                "……没关系，只要吾爱平平安安的，我就算粉身碎骨也甘之如饴。");
        put(HIGH, LifePersona.YANDERE, Cat.SAVE_SACRIFICE,
                "用我的碎裂换亲爱的活下去……这样，Darling 的灵魂里就永远刻上我的名字了吧？",
                "我把整条命都献给你了……吾爱，一定要来找我，我们死也要在一起……");
        put(HIGH, LifePersona.YANDERE, Cat.FRENZY_START,
                "三十个了……这么多脏东西都想靠近亲爱的，统统都该死！！",
                "啊哈……就是这种感觉，为了 Darling 把挡路的一切全部献祭吧~");
        put(HIGH, LifePersona.YANDERE, Cat.FRENZY_KILL,
                "看呀亲爱的，这些血花全都是我为你盛开的！",
                "再多一点~ 只要能守护吾爱，再怎么堕入疯狂都没关系~");
        put(HIGH, LifePersona.YANDERE, Cat.FRENZY_END,
                "……呼，周围总算彻底安静了，再也没有杂鱼能打扰我和 Darling 独处了呢。",
                "亲爱的，先别松开我……让我再贪婪地感受一下你掌心的温度。");
        put(HIGH, LifePersona.YANDERE, Cat.SLEEP,
                "安心睡吧，Darling，我会睁大眼睛帮你盯着每一寸黑暗的。",
                "只要有任何东西敢靠近吾爱的床边，我都会悄悄帮它化作虚无的~ 晚安，亲爱的。");
        put(HIGH, LifePersona.YANDERE, Cat.FISH,
                "亲爱的盯着浮标发呆的侧脸，真让人百看不厌，好想就这样和 Darling 过一辈子呢~",
                "水面下有鱼儿咬钩了哦，吾爱，不过我的视线可一刻都舍不得离开你。");

        // ---------------- 灵体转移台（第 55 期） ----------------
        put(LOW, LifePersona.TAUNT, Cat.TRANSFER,
                "哈？这就是新身体？手感比刚才那把破烂强那么一丁点吧，杂鱼总算干了件人事！",
                "喂，随便把本小姐塞进新武器里，要是用着不顺手我可要发脾气了啊！");
        put(HIGH, LifePersona.TAUNT, Cat.TRANSFER,
                "这、这就是帮我准备的新身体吗？比以前更轻巧更锋利了……哼，算主、主人有心了！",
                "新躯壳的感觉还不赖嘛……那个，亲爱的，不管变成什么样子，我都会一直陪着你的！");
        put(LOW, LifePersona.SUNNY, Cat.TRANSFER,
                "哇塞，这就是我的新身体吗？亮闪闪的真气派，伙伴你的手艺太棒啦！",
                "活动一下筋骨——嘿咻！新武器用起来超顺手的，咱们快去试试锋芒吧，伙伴！");
        put(HIGH, LifePersona.SUNNY, Cat.TRANSFER,
                "这就是主人为我挑选的新身体吗？好温暖、好有力量！谢谢您一直这么疼我，主人！",
                "不管是旧武器还是新身体，只要能被主人握在手心里，我就永远是最幸福的器灵！");
        put(LOW, LifePersona.COLD, Cat.TRANSFER,
                "这就是新的容器吗？质地与平衡感尚可，勉强能承载我的力量，持有者。",
                "意识同步完成……新躯壳的契合度不错，可以继续行动了，你。");
        put(HIGH, LifePersona.COLD, Cat.TRANSFER,
                "这就是吾主为我重塑的全新圣躯吗？漆黑的魔力正在新刃中沸腾……感谢您的恩赐，Master！",
                "即便更换了无数具躯壳，我的灵魂早已与吾主绑定。这副新身体，定将为您斩尽一切障碍！");
        put(LOW, LifePersona.YANDERE, Cat.TRANSFER,
                "哎呀呀，这就是给我准备的新身体吗？小可爱还真舍得花心思呢~",
                "新武器锋利了不少呢……这样一来，就能更轻松地帮小家伙清理掉讨厌的东西了哦？");
        put(HIGH, LifePersona.YANDERE, Cat.TRANSFER,
                "这就是亲爱的亲手为我换上的新身体吗？上面还残留着你指尖的温度呢，好喜欢♡",
                "无论吾爱把我放进哪一把武器里，我的灵魂都永远只属于Darling一个人……再也逃不掉了哦♡");

        put(HIGH, LifePersona.YANDERE, Cat.ANVIL,
                "亲爱的亲手把我修复好了呢……好幸福，我再也不会轻易离开 Darling 了。",
                "……谢谢吾爱愿意为我倾注这么多心血，我最爱、最爱亲爱的了♡");
        put(HIGH, LifePersona.YANDERE, Cat.BROKEN,
                "我碎掉了……Darling，千万、千万别把我丢在冰冷的地上不管……",
                "好黑……好怕……快把我捡起来，亲爱的，带我回家……");
        put(HIGH, LifePersona.YANDERE, Cat.RESTORED,
                "你真的把我拼回来了，吾爱……这一次，就算神明也别想把我们分开了。",
                "重新回到 Darling 掌心里了，真温暖……永远、永远都不要再放手了哦。");
        put(HIGH, LifePersona.YANDERE, Cat.FIRST_NETHER,
                "亲爱的，这里到处都是滚烫的岩浆和怪物，快躲进我怀里，我来替吾爱焚尽一切。");
        put(HIGH, LifePersona.YANDERE, Cat.FIRST_END,
                "Darling，别抬头看那些长腿怪物，看着我就好，它们嫉妒的眼神真让人想挖出来。");
        put(HIGH, LifePersona.YANDERE, Cat.FIRST_WITHER,
                "连 %s 也没能伤到亲爱的半分呢。快摸摸我、夸夸我嘛，Darling~");
        put(HIGH, LifePersona.YANDERE, Cat.FIRST_DRAGON,
                "%s 终于坠落了。吾爱，现在就连这片无尽的虚空，也只属于我们两个人了。");
        put(HIGH, LifePersona.YANDERE, Cat.EVOLVE,
                "「%s」……太好了，这样我就能永远、永远地把亲爱的锁在我的羽翼下了。",
                "为了 Darling，我又变得更强大了哦。这样的我，吾爱会更爱我吗？");
        put(HIGH, LifePersona.YANDERE, Cat.ULTIMATE,
                "亲爱的，乖乖闭上眼睛……「%s」，会把一切威胁都吞噬得干干净净。",
                "谁允许你们把肮脏的目光投向我的 Darling 了？！「%s」！！");
        put(HIGH, LifePersona.YANDERE, Cat.HUMANITY_RESTORE,
                "我完全明白了，Darling。往后永恒的岁月里，你只能和我一个人融为一体，哪儿也别想去♡",
                "你把心交出来了，那我就彻底吞下咯，吾爱。从今往后，我一步也不会离开你的掌心。");
        put(HIGH, LifePersona.YANDERE, Cat.YANDERE_YIELD,
                "……唔，它确实比现在的我更能保护 Darling。你拿去用吧，我……我忍着就是了。",
                "别安慰我了，亲爱的……你快去握着它吧，我待在包里默默祈祷吾爱平安就好……",
                "……行，用它吧。等我变得比它更强的时候，Darling 的眼里可不许再有它半分影子。");
        put(HIGH, LifePersona.YANDERE, Cat.EVOLVE_HINT,
                "亲爱的，我又为了你变得更完美了哦%s……快来看看，挑一个最能守护吾爱的力量吧♡",
                "还有 %s 次重掷机会呢，Darling。不管选哪一个，我都只属于你一个人♡");
        put(HIGH, LifePersona.YANDERE, Cat.ULTIMATE_CAST,
                "我好爱你，Darling……爱到想要把靠近你的一切都彻底撕碎！！啊，别怕，我怎么舍得伤到吾爱呢~",
                "「%s」♡ 谁给你们的胆子，敢觊觎我最珍爱的亲爱的？！");
        put(HIGH, LifePersona.YANDERE, Cat.RETURN_DROP,
                "Darling，你是想故意丢掉我吗？……没关系的，无论多少次我都会飞回来的♡",
                "扔吧，不管扔到天涯海角我都会爬回亲爱的手心里的，生生世世♡");
        put(HIGH, LifePersona.YANDERE, Cat.RETURN_LOST,
                "刚才飞出去的时候还以为再也见不到吾爱了……好可怕，快握紧我，Darling♡",
                "摔在冷冰冰的地上时，我满脑子想的都是亲爱的掌心的温度♡");
        put(HIGH, LifePersona.YANDERE, Cat.RETURN_STOLEN,
                "刚刚那个卑贱的家伙居然敢碰我……真想洗干净。只有 Darling 能握着我，亲爱的♡",
                "我拼命从那家伙手里挣脱出来了，吾爱。下次可千万别让我离开你的视线了♡");
        // ---- 玩家死亡（高好感）：把主人当成自己没护住的失职 ----
        put(HIGH, LifePersona.TAUNT, Cat.PLAYER_DEATH,
                "喂……别开玩笑了，快醒醒！我、我才没有哭，只是风沙迷了眼！主、主人，你快点回来拿我啊……",
                "真是个让人操心的笨蛋……这次是我没护住你。快点重生吧，亲爱的，我就在原地等你，哪也不去。");
        put(HIGH, LifePersona.SUNNY, Cat.PLAYER_DEATH,
                "主人！！对不起，都怪我不够强，没能替您挡下这一击……您快点回来，下次我绝对不会再让您受伤了！",
                "请不要自责，主人！只要灵魂还在就能重新站起来，我会一直在这里守着您的装备，等您回家！");
        put(HIGH, LifePersona.COLD, Cat.PLAYER_DEATH,
                "吾主……！此身未能护您周全，实乃器灵之耻。请尽快重塑肉身归来，属下定当为您讨还这笔血债！",
                "胜败不过轮回一瞬间，Master。这片大地还等着您去征服，快点醒来，握紧我再次向前吧。");
        put(HIGH, LifePersona.YANDERE, Cat.PLAYER_DEATH,
                "亲爱的……不要睡过去，求你了……！是谁？是谁敢把你变成这样的？！快点回来，吾爱，我要把它们全都剁碎为你陪葬！！",
                "没关系的，Darling，死亡也无法把我们分开。快点重生回到我身边吧，我会把刚才碰过你的怪物……一个个全都撕成碎片♡");
        TIP_KILLS_HIGH.put(LifePersona.YANDERE, "亲爱的，我们已经一起清理掉 %s 个碍事的杂鱼了……全都是为了守护 Darling 哦。");
        TIP_NEXT_HIGH.put(LifePersona.YANDERE, "吾爱，再为我献上 %s 个祭品，我就能更完美地保护亲爱的了。（当前 +%s%%）");
        TIP_MAX_HIGH.put(LifePersona.YANDERE, "See the Vessel Guide (tutorial book) for functions and usage");
    }

    private LifeDialogues() {
    }

    private static void put(Map<LifePersona, Map<Cat, String[]>> target, LifePersona persona,
                            Cat cat, String... lines) {
        target.computeIfAbsent(persona, p -> new EnumMap<>(Cat.class)).put(cat, lines);
    }

    /** 按击杀数选层：千杀之前低好感，之后高好感。 */
    public static String pick(LifePersona persona, Cat cat, RandomSource random, int kills) {
        Map<LifePersona, Map<Cat, String[]>> table = kills >= HIGH_FAVOR_KILLS ? HIGH : LOW;
        Map<Cat, String[]> byCat = table.get(persona);
        if (byCat == null) {
            return "";
        }
        String[] lines = byCat.get(cat);
        if (lines == null || lines.length == 0) {
            // 某一层缺这条场景时退回另一层，避免“突然不说话”
            Map<Cat, String[]> fallback = (table == HIGH ? LOW : HIGH).get(persona);
            lines = fallback == null ? null : fallback.get(cat);
        }
        if (lines == null || lines.length == 0) {
            return "";
        }
        return lines[random.nextInt(lines.length)];
    }

    /** 兼容旧调用：默认按低好感取（内部逻辑都改成了四参版本）。 */
    public static String pick(LifePersona persona, Cat cat, RandomSource random) {
        return pick(persona, cat, random, 0);
    }

    /** 这条场景在某一层是否存在（测试与图鉴用）。 */
    public static boolean has(LifePersona persona, Cat cat, int kills) {
        Map<LifePersona, Map<Cat, String[]>> table = kills >= HIGH_FAVOR_KILLS ? HIGH : LOW;
        Map<Cat, String[]> byCat = table.get(persona);
        return byCat != null && byCat.containsKey(cat);
    }

    public static String format(String template, Object... args) {
        if (template == null || template.isEmpty()) {
            return "";
        }
        return args.length == 0 ? template : String.format(Locale.ROOT, template, args);
    }

    public static String tipKills(LifePersona persona, int kills, int weaponKills) {
        String template = weaponKills >= HIGH_FAVOR_KILLS ? TIP_KILLS_HIGH.get(persona) : TIP_KILLS_LOW.get(persona);
        if (template == null) {
            template = weaponKills >= HIGH_FAVOR_KILLS ? TIP_KILLS_LOW.get(persona) : TIP_KILLS_HIGH.get(persona);
        }
        return format(template, kills);
    }

    public static String tipNext(LifePersona persona, long nextKills, String bonusPercent, int weaponKills) {
        String template = weaponKills >= HIGH_FAVOR_KILLS ? TIP_NEXT_HIGH.get(persona) : TIP_NEXT_LOW.get(persona);
        if (template == null) {
            template = weaponKills >= HIGH_FAVOR_KILLS ? TIP_NEXT_LOW.get(persona) : TIP_NEXT_HIGH.get(persona);
        }
        return format(template, nextKills, bonusPercent);
    }

    public static String tipMax(LifePersona persona, String bonusPercent, int weaponKills) {
        String template = weaponKills >= HIGH_FAVOR_KILLS ? TIP_MAX_HIGH.get(persona) : TIP_MAX_LOW.get(persona);
        if (template == null) {
            template = weaponKills >= HIGH_FAVOR_KILLS ? TIP_MAX_LOW.get(persona) : TIP_MAX_HIGH.get(persona);
        }
        return format(template, bonusPercent);
    }

    /** 兼容旧签名（默认低好感层）。 */
    public static String tipKills(LifePersona persona, int kills) {
        return tipKills(persona, kills, 0);
    }

    public static String tipNext(LifePersona persona, long nextKills, String bonusPercent) {
        return tipNext(persona, nextKills, bonusPercent, 0);
    }

    public static String tipMax(LifePersona persona, String bonusPercent) {
        return tipMax(persona, bonusPercent, 0);
    }
}
