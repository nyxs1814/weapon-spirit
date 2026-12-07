package com.mcstudio.weaponspirit.util;

import com.mcstudio.weaponspirit.enchant.ModEnchantments;
import com.mcstudio.weaponspirit.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * 器灵武器的 NBT 约定。
 *
 * 注意：这些写操作都会让手持物品产生同步包，客户端会重渲染手里的东西（就是“抽动”）。
 * 所以每秒 tick 绝不能写 NBT —— 计时类状态放 LifeRuntime（服务端内存）。
 */
public final class LifeHelper {

    public static final String TAG_KILLS = "life_kills";
    public static final String TAG_POINTS = "life_points";
    public static final String TAG_OWNER = "life_owner";
    public static final String TAG_OWNER_NAME = "life_owner_name";
    public static final String TAG_PERSONA = "life_persona";
    public static final String TAG_AWAKENED = "life_awakened";
    public static final String TAG_ID = "life_id";
    public static final String TAG_FORCE = "life_force";
    public static final String TAG_GUARD = "life_guard_count";
    /** 铁砧修复/强化后的“待说一句”标记，上手时清掉并开口。 */
    public static final String TAG_ANVIL_ACK = "life_anvil_ack";
    /** 一次性事件的标记（首次进下界 / 末地 / 首杀凋零 / 首杀末影龙）。 */
    public static final String TAG_FLAG_NETHER = "life_flag_nether";
    public static final String TAG_FLAG_END = "life_flag_end";
    public static final String TAG_FLAG_WITHER = "life_flag_wither";
    public static final String TAG_FLAG_DRAGON = "life_flag_dragon";

    public static boolean hasFlag(ItemStack stack, String flag) {
        return stack.hasTag() && stack.getTag().getBoolean(flag);
    }

    public static void setFlag(ItemStack stack, String flag) {
        stack.getOrCreateTag().putBoolean(flag, true);
    }

    /** 玩家持久数据：只落在服务端，不会同步给客户端，所以随便写。 */
    public static final String PD_LAST_COMBAT = "life_p_last_combat";
    public static final String PD_LAST_ACTION = "life_p_last_action";
    /** 「人性」重铸台词是否已经说过（只第一次说）。 */
    public static final String PD_HUMANITY_SPOKEN = "life_p_humanity_spoken";
    /** 「染血的朗基努斯之枪」标记：达成弑神者后打在武器上。 */
    public static final String TAG_BLOOD_LONGINUS = "life_blood_longinus";

    /**
     * Forge 在**重生 / 换维度**时只搬运这个子标签，顶层键一律丢弃
     * （见 {@code ServerPlayer#restoreFrom}：它只 copy {@code PlayerPersisted}）。
     *
     * <p>所以玩家设置（发言频率、各种开关）必须放在这里面，否则死一次就全部回到默认值。</p>
     */
    public static final String PERSISTED = "PlayerPersisted";

    /** 取「跨死亡」的设置袋，没有就建一个。 */
    public static CompoundTag prefs(net.minecraft.world.entity.player.Player player) {
        CompoundTag pd = player.getPersistentData();
        var existing = pd.get(PERSISTED);
        if (existing instanceof CompoundTag bag) {
            return bag;
        }
        CompoundTag bag = new CompoundTag();
        pd.put(PERSISTED, bag);
        return bag;
    }

    /**
     * 读一个设置：先看 PERSISTED 里有没有，再看旧存档放在顶层的同名键。
     *
     * <p>老版本把设置写在顶层，死亡就丢。这里读到旧键会顺手搬进 PERSISTED 并删掉顶层键，
     * 所以更新后玩家不用重新调一遍（只要他还没死过）。</p>
     */
    public static boolean prefFlag(net.minecraft.world.entity.player.Player player, String key) {
        CompoundTag bag = prefs(player);
        if (bag.contains(key)) {
            return bag.getBoolean(key);
        }
        CompoundTag pd = player.getPersistentData();
        if (pd.contains(key)) {
            boolean legacy = pd.getBoolean(key);
            bag.putBoolean(key, legacy);
            pd.remove(key);
            return legacy;
        }
        return false;
    }

    public static void setPrefFlag(net.minecraft.world.entity.player.Player player, String key, boolean value) {
        prefs(player).putBoolean(key, value);
        player.getPersistentData().remove(key);
    }

    public static double prefDouble(net.minecraft.world.entity.player.Player player, String key, double fallback) {
        CompoundTag bag = prefs(player);
        if (bag.contains(key)) {
            return bag.getDouble(key);
        }
        CompoundTag pd = player.getPersistentData();
        if (pd.contains(key)) {
            double legacy = pd.getDouble(key);
            bag.putDouble(key, legacy);
            pd.remove(key);
            return legacy;
        }
        return fallback;
    }

    public static void setPrefDouble(net.minecraft.world.entity.player.Player player, String key, double value) {
        prefs(player).putDouble(key, value);
        player.getPersistentData().remove(key);
    }

    /** 发言频率倍率（0 = 完全不说话，1 = 默认，2 = 两倍）。 */
    public static double chatMultiplier(net.minecraft.world.entity.player.Player player) {
        return Math.max(0.0D, Math.min(2.0D, prefDouble(player, "life_chat_mult", 1.0D)));
    }

    public static void setChatMultiplier(net.minecraft.world.entity.player.Player player, double value) {
        setPrefDouble(player, "life_chat_mult", Math.max(0.0D, Math.min(2.0D, value)));
    }

    /** 染血之枪的粒子开关（关掉只影响视觉）。 */
    public static boolean bloodFxDisabled(net.minecraft.world.entity.player.Player player) {
        return prefFlag(player, "life_no_bloodfx");
    }

    /**
     * 静音判定：**发言频率的 0 倍是硬开关**。
     *
     * 面板把倍率调成 0（life_chat_mult = 0）时，连“不经过概率的必定发言”
     * （觉醒 / 回手 / 维度 / 挡刀 / 破碎……）也一起静音。
     * 注意：功能提示（冷却剩余、独占警告、配置关闭提示）不走这里，它们不是台词。
     */
    public static boolean speechMuted(net.minecraft.world.entity.player.Player player) {
        return chatDisabled(player) || chatMultiplier(player) <= 0.0D;
    }

    /** 玩家是否关掉了「武器聊天」。所有台词出口都要先过这一关。 */
    public static boolean chatDisabled(net.minecraft.world.entity.player.Player player) {
        return prefFlag(player, "life_no_chat");
    }

    public static boolean hasBloodLonginus(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(TAG_BLOOD_LONGINUS);
    }

    public static void setBloodLonginus(ItemStack stack) {
        stack.getOrCreateTag().putBoolean(TAG_BLOOD_LONGINUS, true);
    }

    /** 箭矢上标记：这把弓已解锁「穿透弹射物免疫」。 */
    public static final String TAG_SHIELD_PIERCE = "life_shield_pierce";
    /** 弓箭连发后抑制原版多发一箭的截止刻。 */
    public static final String PD_BOW_SUPPRESS = "life_bow_suppress";
    /** 客户端“左键按住”心跳的到期游戏刻（近战自动连击用）。 */
    public static final String PD_ATTACK_HOLD = "life_attack_hold_until";
    public static final String PD_POS_X = "life_p_x";
    public static final String PD_POS_Y = "life_p_y";
    public static final String PD_POS_Z = "life_p_z";
    public static final String PD_NEXT_TALK = "life_p_next_talk";
    public static final String PD_COOLDOWN = "life_p_cooldown";
    public static final String PD_ARROW_MULT = "life_p_arrow_mult";
    public static final String PD_ARROW_EXP = "life_p_arrow_exp";

    /** 箭矢自身 NBT：射出瞬间快照下来的伤害倍率。 */
    public static final String TAG_ARROW_MULT = "life_arrow_mult";

    private LifeHelper() {
    }

    public static boolean isAllowedWeapon(ItemStack stack) {
        return isWeaponLike(stack);
    }

    /**
     * 「像武器的物品」：剑 / 弓 / 弩 / 三叉戟（含模组子类）。
     *
     * <p>注意与 {@link #isLifeWeapon(ItemStack)} 的区别：后者要求已经带「生命」附魔。
     * 铁砧上的「忠诚附魔书」判定要用**前者**，否则会出现“必须先上生命才能上忠诚”的怪流程。</p>
     */
    public static boolean isWeaponLike(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof SwordItem
                || stack.getItem() instanceof BowItem
                || stack.getItem() instanceof net.minecraft.world.item.CrossbowItem
                || stack.getItem() instanceof net.minecraft.world.item.TridentItem;
    }

    public static boolean isLifeWeapon(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        // 残片 / 精粹虽然带着附魔与进度 NBT，但不是武器：不能拿来挡刀、不能当弓用
        if (stack.is(ModItems.LIFE_FRAGMENT.get()) || stack.is(ModItems.SOUL_ESSENCE.get())) {
            return false;
        }
        return EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.LIFE.get(), stack) > 0;
    }

    public static int level(ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.LIFE.get(), stack);
    }

    public static int kills(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt(TAG_KILLS) : 0;
    }

    public static double points(ItemStack stack) {
        if (!stack.hasTag()) {
            return 0.0D;
        }
        CompoundTag tag = stack.getTag();
        return tag.contains(TAG_POINTS) ? tag.getDouble(TAG_POINTS) : tag.getInt(TAG_KILLS);
    }

    public static void setKills(ItemStack stack, int kills) {
        stack.getOrCreateTag().putInt(TAG_KILLS, Math.max(0, kills));
    }


    public static void setPoints(ItemStack stack, double points) {
        stack.getOrCreateTag().putDouble(TAG_POINTS, Math.max(0.0D, points));
    }

    /** 觉醒 = 百杀 + 2 级附魔（魔力）。觉醒前只累计数值，不显示、不说话。 */
    public static boolean isAwakened(ItemStack stack) {
        // 老存档的武器只有 life_persona、没有 life_awakened 标记，按“已觉醒”兼容处理
        return stack.hasTag() && stack.getTag().contains(TAG_PERSONA);
    }

    /** 觉醒所需的杀敌数（与告示牌 / 图鉴文案保持一致）。 */
    public static final int AWAKEN_KILLS = 100;

    /**
     * 能不能觉醒：必须**百杀**且**二级附魔**。
     *
     * 一级武器只有「鲜血」，没有「魔力」，所以永远停在沉睡状态：
     * 数值照常涨（不显示），tooltip 提示“还需要更多魔力”。
     */
    public static boolean canAwaken(ItemStack stack) {
        // 先确认够不够「魔力」（器灵 II），不够就永远不觉醒；够了再看普通击杀数
        if (level(stack) < 2) {
            return false;
        }
        return !isAwakened(stack) && kills(stack) >= AWAKEN_KILLS;
    }

    public static void awaken(ItemStack stack, LifePersona persona) {
        com.mcstudio.weaponspirit.dev.LifeProbe.log("AWAKEN", "觉醒触发 item=%s 杀敌=%d 等级=%d 性格=%s",
                stack.getItem(), kills(stack), level(stack), persona);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(TAG_AWAKENED, true);
        tag.putInt(TAG_PERSONA, persona.ordinal());
        if (!tag.hasUUID(TAG_ID)) {
            tag.putUUID(TAG_ID, UUID.randomUUID());
        }
    }

    /** 觉醒后每把武器一个稳定 id，用来记“上次使用时间”而不必反复写物品 NBT。 */
    public static UUID weaponId(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.hasUUID(TAG_ID)) {
            UUID id = UUID.randomUUID();
            tag.putUUID(TAG_ID, id);
            return id;
        }
        return tag.getUUID(TAG_ID);
    }

    /** 命中后削减敌人无敌帧（秒），带溢出保护：结果永远落在 [0, 原值] 内。 */
    public static void reduceInvulnerableTime(net.minecraft.world.entity.LivingEntity target, double seconds) {
        int current = Math.max(0, target.invulnerableTime);
        int next = reduceIframes(current, seconds);
        if (next != current) {
            target.invulnerableTime = next;
        }
    }

    /** 近战自动连击的两次挥击间隔：直接由攻速属性换算（攻速 1.6 → 13 tick，4.0 → 5 tick）。 */
    public static int meleeIntervalTicks(double attackSpeed) {
        double speed = Math.max(0.1D, attackSpeed);
        return Math.max(3, (int) Math.ceil(20.0D / speed));
    }

    /**
     * 开发者调试：所有主动技能无冷却。需要 OP 2 且在面板里打开（配置可禁用该功能）。
     */
    /**
     * 开发者无冷却：**只由配置文件决定**（`dev.enableDebugNoCooldown`），面板里不再有开关。
     * 仍然要求 OP 2，避免误发给普通玩家。
     */
    public static boolean devNoCooldown(net.minecraft.server.level.ServerPlayer player) {
        return com.mcstudio.weaponspirit.config.LifeConfig.devAllowNoCooldown()
                && player.hasPermissions(2);
    }

    /** 玩家自己关掉的大招地形破坏（面板开关）。 */
    public static boolean terrainFxDisabled(net.minecraft.world.entity.player.Player player) {
        return prefFlag(player, "life_no_terrain");
    }

    public static void setTerrainFxDisabled(net.minecraft.world.entity.player.Player player, boolean disabled) {
        setPrefFlag(player, "life_no_terrain", disabled);
    }

    /**
     * 玩家连接是否可用。登录/断线竞态里 connection 可能是 null 或没有 channel，
     * 这时候发效果包会 NPE —— 表现层（加 buff、发提示、发包）要先查这个。
     */
    public static boolean hasConnection(net.minecraft.server.level.ServerPlayer player) {
        return player.connection != null
                && player.connection.connection != null
                && player.connection.connection.isConnected();
    }

    /** 万杀「超级抵挡」（取消死亡事件）的内置冷却：30 秒，和普通挡刀分开计时。 */
    public static final long SUPER_GUARD_COOLDOWN_TICKS = 600L;

    /** 超级抵挡是否就绪：从未触发过，或距离上次触发已满 30 秒。 */
    public static boolean superGuardReady(long lastTick, long now) {
        return lastTick == Long.MIN_VALUE || now - lastTick >= SUPER_GUARD_COOLDOWN_TICKS;
    }

    /** 忠诚回流：掉落物落地满 2 秒（40 tick）才开始飞回主人。 */
    public static final int LOYALTY_RETURN_DELAY_TICKS = 40;

    /** 回流原因（存在掉落物 NBT 里，回到手上时决定说哪句）。 */    public static final String RETURN_DROP = "drop";
    public static final String RETURN_LOST = "lost";
    public static final String RETURN_STOLEN = "stolen";
    /** 掉落物 NBT 里记录回流原因的键。 */
    public static final String TAG_RETURN_CAUSE = "life_return_cause";

    /**
     * 判定回流原因（纯函数，便于单测）：
     *  - 主人刚死过（deathRecent）→ 意外掉落，优先于“自己丢的”，因为死亡掉落也会带 thrower；
     *  - 是主人自己丢出去的 → 主动丢弃；
     *  - 其它（爆炸、漏斗、箱子被拆…）→ 意外掉落。
     */
    public static String classifyReturn(boolean deathRecent, boolean thrownByOwner) {
        if (deathRecent) {
            return RETURN_LOST;
        }
        return thrownByOwner ? RETURN_DROP : RETURN_LOST;
    }

    /** 回流原因 → 对应台词分类。 */
    public static LifeDialogues.Cat returnCat(String cause) {
        if (RETURN_DROP.equals(cause)) {
            return LifeDialogues.Cat.RETURN_DROP;
        }
        if (RETURN_STOLEN.equals(cause)) {
            return LifeDialogues.Cat.RETURN_STOLEN;
        }
        return LifeDialogues.Cat.RETURN_LOST;
    }

    /** 回流飞行速度：越远越快，上限 1.6 格/tick，避免长距离回手看起来像瞬移。 */
    public static double homingSpeed(double distance) {
        return Math.min(1.6D, 0.35D + Math.max(0.0D, distance) * 0.06D);
    }

    /** 弓箭蓄力/连发间隔：满蓄力基准 × (1 - 疾弦)，带下限保护（至少 1 tick）。 */
    public static int bowDrawTicks(double quickDraw, int baseTicks) {
        int base = Math.max(1, baseTicks);
        double quick = Math.min(0.8D, Math.max(0.0D, quickDraw));
        return Math.max(1, (int) Math.round(base * (1.0D - quick)));
    }

    /** 纯计算版（便于单测）：削多少 tick、绝不出现负数或变大。 */
    public static int reduceIframes(int currentTicks, double seconds) {
        int current = Math.max(0, currentTicks);
        if (seconds <= 0.0D) {
            return current;
        }
        int ticks = (int) Math.round(Math.min(seconds, 1.0D) * 20.0D);
        if (ticks <= 0) {
            return current;
        }
        return Math.max(0, current - ticks);
    }

    /** 只读：不给没有 id 的武器补写 NBT（避免 tick 里写物品触发同步）。 */
    @Nullable
    /**
     * 两个栈是不是**同一把**器灵武器。
     *
     * 不能再用 `a == b`：投掷三叉戟时，事件里的栈是从投掷缓存 NBT 还原出来的**副本**，
     * 与背包里的真栈不是同一个对象——之前就因此把自己判成“另一把病娇武器”，
     * 每投一次记一次警告，第三次把武器自己捏碎（用户报的 bug）。
     */
    /** 在玩家身上找到与 {@code probe} 同一把武器的**真栈**（投掷时事件里拿到的是副本）。 */
    public static ItemStack findSameWeapon(net.minecraft.world.entity.player.Player player, ItemStack probe) {
        if (player == null || probe == null || probe.isEmpty()) {
            return probe;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (sameWeapon(stack, probe)) {
                return stack;
            }
        }
        ItemStack off = player.getOffhandItem();
        if (sameWeapon(off, probe)) {
            return off;
        }
        return probe;
    }

    public static boolean sameWeapon(ItemStack a, ItemStack b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return false;
        }
        UUID idA = weaponIdOrNull(a);
        UUID idB = weaponIdOrNull(b);
        return idA != null && idA.equals(idB);
    }

    public static UUID weaponIdOrNull(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().hasUUID(TAG_ID)) {
            return null;
        }
        return stack.getTag().getUUID(TAG_ID);
    }

    @Nullable
    public static LifePersona persona(ItemStack stack) {
        if (!isAwakened(stack)) {
            return null;
        }
        return LifePersona.byId(stack.getTag().getInt(TAG_PERSONA));
    }

    public static LifePersona personaOrCold(ItemStack stack) {
        LifePersona persona = persona(stack);
        return persona == null ? LifePersona.COLD : persona;
    }

    public static void setPersona(ItemStack stack, LifePersona persona) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(TAG_PERSONA, persona.ordinal());
        tag.putBoolean(TAG_AWAKENED, true);
        if (!tag.hasUUID(TAG_ID)) {
            tag.putUUID(TAG_ID, UUID.randomUUID());
        }
    }

    @Nullable
    public static UUID owner(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().hasUUID(TAG_OWNER)) {
            return null;
        }
        return stack.getTag().getUUID(TAG_OWNER);
    }

    public static String ownerName(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getString(TAG_OWNER_NAME) : "";
    }

    public static void setOwner(ItemStack stack, UUID uuid, String name) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putUUID(TAG_OWNER, uuid);
        tag.putString(TAG_OWNER_NAME, name);
    }

    public static void clearOwner(ItemStack stack) {
        if (stack.hasTag()) {
            stack.getTag().remove(TAG_OWNER);
            stack.getTag().remove(TAG_OWNER_NAME);
        }
    }

    public static boolean ownedBy(ItemStack stack, UUID playerId) {
        UUID owner = owner(stack);
        return owner == null || owner.equals(playerId);
    }

    /** 闲聊门槛：2 级且杀敌达到配置值（默认 100）。 */
    public static boolean canTalk(ItemStack stack) {
        return level(stack) >= 2 && kills(stack) >= com.mcstudio.weaponspirit.config.LifeConfig.chatterMinKills();
    }

    public static int forceCount(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt(TAG_FORCE) : 0;
    }

    public static void setForceCount(ItemStack stack, int value) {
        stack.getOrCreateTag().putInt(TAG_FORCE, Math.max(0, value));
    }

    public static int guardCount(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt(TAG_GUARD) : 0;
    }

    public static void addGuardCount(ItemStack stack) {
        stack.getOrCreateTag().putInt(TAG_GUARD, guardCount(stack) + 1);
    }

    // ------------------------------------------------------------------ 破碎 / 还原

    /** 残片里记录被摔碎的武器 id。 */
    public static final String TAG_ORIGIN = "life_origin";

    /** 耐久掉光时把武器转成残片：整份 NBT 原样带走，只额外记一个来源 id。 */
    public static ItemStack createFragment(ItemStack weapon) {
        ItemStack fragment = new ItemStack(ModItems.LIFE_FRAGMENT.get());
        CompoundTag tag = weapon.hasTag() ? weapon.getTag().copy() : new CompoundTag();
        tag.putString(TAG_ORIGIN, ForgeRegistries.ITEMS.getKey(weapon.getItem()).toString());
        fragment.setTag(tag);
        return fragment;
    }

    public static String fragmentOriginName(ItemStack fragment) {
        if (!fragment.hasTag() || !fragment.getTag().contains(TAG_ORIGIN)) {
            return "未知武器";
        }
        ResourceLocation id = ResourceLocation.tryParse(fragment.getTag().getString(TAG_ORIGIN));
        if (id == null) {
            return "未知武器";
        }
        return new ItemStack(ForgeRegistries.ITEMS.getValue(id)).getHoverName().getString();
    }

    /** 残片 + 灵魂精粹 → 原武器，进度 / 主人 / 性格 / 杀敌数全保留。 */
    @Nullable
    public static ItemStack restoreFromFragment(ItemStack fragment) {
        return restoreFromFragment(fragment, 1);
    }

    /**
     * 老存档迁移：把以前自定义的 {@code weapon_spirit:loyalty} 改成原版 {@code minecraft:loyalty}。
     *
     * 幂等，只在物品 NBT 里真的有旧 id 时才动；找不到就什么都不做。
     */
    public static void migrateLegacyLoyalty(ItemStack stack) {
        if (!stack.hasTag()) {
            return;
        }
        CompoundTag tag = stack.getTag();
        migrateEnchantList(tag, "Enchantments");
        migrateEnchantList(tag, "StoredEnchantments");
    }

    private static void migrateEnchantList(CompoundTag tag, String key) {
        if (!tag.contains(key, net.minecraft.nbt.Tag.TAG_LIST)) {
            return;
        }
        net.minecraft.nbt.ListTag list = tag.getList(key, net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (LEGACY_LOYALTY_ID.equals(entry.getString("id"))) {
                entry.putString("id", "minecraft:loyalty");
            }
        }
    }

    /** 旧版自定义忠诚附魔的 id（只用于迁移判断）。 */
    public static final String LEGACY_LOYALTY_ID = "weapon_spirit:loyalty";

    /**
     * 灵魂精粹数量决定修复后的耐久：1 个只修到剩 1 点，每多 1 个额外恢复 50% 上限耐久（最多 3 个）。
     */
    @Nullable
    public static ItemStack restoreFromFragment(ItemStack fragment, int essenceCount) {
        return restoreFromFragment(fragment, essenceCount, false);
    }

    /**
     * 「人性」修复：{@code full = true} 时**直接修满**，不看材料数量。
     *
     * 两者共用同一套“从残片还原武器”的流程（保留 NBT / 不累计 RepairCost），
     * 只是耐久恢复量不同，避免两条路径以后走偏。
     */
    @Nullable
    public static ItemStack restoreFromFragment(ItemStack fragment, int essenceCount, boolean full) {
        if (!fragment.hasTag() || !fragment.getTag().contains(TAG_ORIGIN)) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(fragment.getTag().getString(TAG_ORIGIN));
        if (id == null) {
            return null;
        }
        var item = ForgeRegistries.ITEMS.getValue(id);
        if (!(item instanceof SwordItem || item instanceof BowItem
                || item instanceof net.minecraft.world.item.CrossbowItem
                || item instanceof net.minecraft.world.item.TridentItem)) {
            return null;
        }
        ItemStack weapon = new ItemStack(item);
        CompoundTag tag = fragment.getTag().copy();
        tag.remove(TAG_ORIGIN);
        weapon.setTag(tag);
        int max = weapon.getMaxDamage();
        if (full) {
            weapon.setDamageValue(0);
        } else {
            int used = Math.max(1, Math.min(3, essenceCount));
            double restored = 1.0D + (used - 1) * 0.5D * max;
            int remaining = (int) Math.min(max, Math.max(1.0D, restored));
            weapon.setDamageValue(Math.max(0, max - remaining));
        }
        // 这种重铸不累计修补惩罚
        if (weapon.getTag() != null) {
            weapon.getTag().putInt("RepairCost", fragment.getTag() == null ? 0
                    : fragment.getTag().getInt("RepairCost"));
        }
        return weapon;
    }

    /** 背包里（含副手）任意一把器灵武器，用于睡觉 / 钓鱼这类“随身触发”的台词。 */
    @Nullable
    public static ItemStack findAnyLifeWeapon(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (isLifeWeapon(stack)) {
                return stack;
            }
        }
        ItemStack off = player.getOffhandItem();
        return isLifeWeapon(off) ? off : null;
    }
}
