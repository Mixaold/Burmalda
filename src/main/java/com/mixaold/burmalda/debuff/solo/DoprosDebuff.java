package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.npc.villager.Villager;
*///? } else {
import net.minecraft.world.entity.npc.Villager;
//? }
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * «Допрос» (Interrogation) — a SOLO trick event. The player is told (lie #1) they were hauled off to a
 * giant megacity, into a thousand-floor tower, floor 900-something. In reality the interrogation room is
 * built right where they were standing, on the ground, a plain dark 9×9 box. An investigator villager
 * ("Сотрудник") fires absurd questions; the player must mash one of two answer pads (ДА / НЕТ) before
 * each question times out — there is no right answer, only the act of answering. After enough answers
 * the clerk lets them go and (lie #2) tells them to take the stairs down — "it's a long way, lift's
 * broken". The player braces for a descent that never happens: the door simply opens onto the ordinary
 * world right outside. No teleport, no corridor, no elevator. "Двери закрываются."
 */
public class DoprosDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int TOTAL_QUESTIONS = 10;
    private static final int QUESTION_WINDOW = 220; // ~11 s to answer before "silence = consent"
    private static final int BLINDNESS_DURATION = 12000; // generously covers the whole interrogation; cleared on release

    // Pre-game sequence, delivered straight to chat (no HUD bar): silence → lie 1 → lie 2 → questioning.
    // Keeps the exact pacing the old progress bar used so it still reads as a slow, ominous build-up.
    private static final int PHASE_SILENT      = 0; // just teleported, blind, nothing shown yet
    private static final int PHASE_LIE         = 1; // chat: the "big city, floor N" lie
    private static final int PHASE_INTRO       = 2; // chat: the "yes or no, press the pad" line
    private static final int PHASE_QUESTIONING = 3; // real questions in chat
    private static final int SILENT_DELAY   = 80; // 4 s
    private static final int LIE_DELAY      = 70; // ~3.5 s
    private static final int INTRO_DELAY    = 70; // ~3.5 s

    // English fallbacks; ru_ru.json provides the Russian (burmalda.chat.dopros.q.N)
    private static final String[] QUESTIONS = {
        "Where were you the night before last at 23:40?",
        "Do you know a citizen named Tolik from the next stairwell?",
        "Where did you put the three-litre jar off the balcony?",
        "Why is your light level... elevated?",
        "Confirm: are you you?",
        "Whose footprints are these? They're yours.",
        "Did you, or did you not? Answer honestly.",
        "Account for every diamond. We'll wait.",
        "Have you ever mined at night? Think carefully.",
        "Do you admit that the creeper acted on your orders?",
        "Where is the rest of the gold? We know there's more.",
        "Last question. You sure about that? Answer.",
        "Are you cooperating with the investigation? Tick a box.",
        "Sign here. And here. And initial that you read nothing.",
    };

    private static final String[] REACTIONS = {
        "burmalda.chat.dopros.react.0", "burmalda.chat.dopros.react.1",
        "burmalda.chat.dopros.react.2", "burmalda.chat.dopros.react.3",
        "burmalda.chat.dopros.react.4", "burmalda.chat.dopros.react.5",
    };

    private static final class Session {
        ServerLevel world;
        int cx, cy, cz;            // box anchor; cy = floor level (built right on the ground)
        BlockPos yesPos, noPos;    // answer pads
        BlockPos doorLower, doorUpper; // the door the player opens themselves to leave
        UUID clerkUuid;
        int[] order;               // picked question indices into QUESTIONS
        int idx;                   // current question (0..TOTAL_QUESTIONS-1)
        int answered;              // questions resolved (press or timeout)
        int presses;               // clean answers
        int timeouts;              // missed answers
        int ticksOnQuestion;
        int phase;                 // PHASE_* — pre-game sequence before real questioning starts
        int phaseTicksLeft;        // countdown within the current phase
        int floor;                 // the random "floor number" lie, picked once, shown during PHASE_BAR_LIE
        boolean released;          // interrogation over, door open, free to leave — no further teleporting
    }

    private final Map<UUID, Session> sessions = new HashMap<>();
    private static DoprosDebuff INSTANCE;

    public DoprosDebuff() {
        super("dopros", "The Interrogation",
                "You're way up high, and you're caught — you're about to be interrogated.",
                DebuffType.SOLO);
        INSTANCE = this;
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────────
    @Override
    public void onStart(ServerPlayer player) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        Session s = new Session();
        s.world = world;

        s.cx = (int) Math.floor(player.getX());
        s.cz = (int) Math.floor(player.getZ());
        // The room is built right on the ground around where the player already stands.
        s.cy = Math.max(BurmaldaCompat.minBuildY(world) + 1, player.blockPosition().getY() - 1);

        // Pick TOTAL_QUESTIONS distinct questions.
        List<Integer> pool = new ArrayList<>();
        for (int i = 0; i < QUESTIONS.length; i++) pool.add(i);
        Collections.shuffle(pool, RANDOM);
        s.order = new int[TOTAL_QUESTIONS];
        for (int i = 0; i < TOTAL_QUESTIONS; i++) s.order[i] = pool.get(i % pool.size());

        build(s);
        sessions.put(player.getUUID(), s);

        // Seat the player facing the clerk (north). Blind for the whole interrogation — cleared on release.
        com.mixaold.burmalda.util.BurmaldaCompat.teleport(player, world,
                s.cx + 0.5, s.cy + 1, s.cz + 1.5, 180f, 0f);
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_DURATION, 0, false, false));
        world.playSound(null, s.cx, s.cy + 1, s.cz, SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1.2f, 0.7f);
        world.playSound(null, s.cx, s.cy + 1, s.cz, BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_BASEDRUM), SoundSource.AMBIENT, 1.4f, 0.5f);

        // Silent beat in the dark before anything is shown at all — sealed in, blind, nothing yet.
        s.floor = 870 + RANDOM.nextInt(120);
        s.phase = PHASE_SILENT;
        s.phaseTicksLeft = SILENT_DELAY;
    }

    /** Advances the pre-game sequence by one step once the current phase's timer runs out. */
    private void advancePhase(ServerPlayer player, Session s) {
        switch (s.phase) {
            case PHASE_SILENT:
                s.phase = PHASE_LIE;
                s.phaseTicksLeft = LIE_DELAY;
                // Lie #1, in chat: the thousand-floor megacity tower (with the random floor number).
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dopros.start",
                        "§8[Сотрудник] §7Тебя доставили в город. Бизнес-центр «Горизонт», этаж %s. Лифт не работает — но об этом потом.",
                        s.floor), false);
                break;
            case PHASE_LIE:
                s.phase = PHASE_INTRO;
                s.phaseTicksLeft = INTRO_DELAY;
                // The rules, in chat: answer YES or NO, don't stay silent.
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dopros.intro",
                        "§8[Сотрудник] §7Садись. Отвечай ДА или НЕТ — жми кнопку, не молчи. Молчание мы трактуем сами."), false);
                break;
            case PHASE_INTRO:
                s.phase = PHASE_QUESTIONING;
                askQuestion(player, s);
                break;
            default:
                break;
        }
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        Session s = sessions.get(player.getUUID());
        if (s == null || s.released) return;

        // Keep the suspect at the desk — wander off and you're marched back.
        if (ticksActive % 2 == 0) {
            double dist = player.distanceToSqr(s.cx + 0.5, s.cy + 1, s.cz + 1.5);
            if (dist > 6.25) { // ~2.5 blocks
                com.mixaold.burmalda.util.BurmaldaCompat.teleport(player, s.world,
                        s.cx + 0.5, s.cy + 1, s.cz + 1.5, 180f, 0f);
                player.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effNausea(), 20, 0));
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dopros.stay",
                        "§c[Сотрудник] §7Сидеть. Допрос не окончен."), true);
            }
        }

        if (s.phase != PHASE_QUESTIONING) {
            // Pre-game lie/intro are one-shot chat messages sent on phase entry; here we just pace them.
            if (--s.phaseTicksLeft <= 0) advancePhase(player, s);
            return;
        }

        // Question timeout — "silence is consent" + a touch of Slowness, then move on.
        s.ticksOnQuestion++;
        if (s.ticksOnQuestion >= QUESTION_WINDOW) {
            s.timeouts++;
            player.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effSlowness(), 120, 0, false, true));
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dopros.timeout",
                    "§c[Сотрудник] §7Молчание — знак согласия. Записал."), false);
            s.world.playSound(null, s.cx, s.cy + 1, s.cz - 3, SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1f, 0.7f);
            advance(player, s);
        }
    }

    @Override
    public void onEnd(ServerPlayer player) {
        Session s = sessions.remove(player.getUUID());
        if (s == null) return;
        // No teleporting needed — the room is real, on the ground, exactly where the player already is.
        player.removeEffect(MobEffects.BLINDNESS);
        releaseClerk(s);
    }

    // ── Answer pads + exit door (wired from BurmaldaMod's UseBlockCallback) ──────
    /** @return true to CANCEL the vanilla interaction. */
    public static boolean handleUse(BlockPos pos, ServerPlayer player) {
        if (INSTANCE == null || pos == null) return false;
        Session s = INSTANCE.sessions.get(player.getUUID());
        if (s == null) return false;
        if (!s.released) {
            if (pos.equals(s.yesPos) || pos.equals(s.noPos)) {
                INSTANCE.registerPress(player, s);
                return true;
            }
            return false;
        }
        // Released: the player opening the door themselves is the punchline — "Height Is a Lie".
        // Don't cancel the interaction, the door must still open normally.
        if (pos.equals(s.doorLower) || pos.equals(s.doorUpper)) {
            com.mixaold.burmalda.advancement.BurmaldaAdvancements.trigger(player,
                    com.mixaold.burmalda.advancement.BurmaldaAdvancements.DOPROS_DOOR);
        }
        return false;
    }

    private void registerPress(ServerPlayer player, Session s) {
        s.presses++;
        // The clerk "writes it down" — same useless reaction regardless of the answer.
        String key = REACTIONS[RANDOM.nextInt(REACTIONS.length)];
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr(key, "§8[Сотрудник] §7Угу. Так и запишем."), true);
        s.world.playSound(null, s.cx, s.cy + 1, s.cz - 3, BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_HAT), SoundSource.AMBIENT, 0.8f, 1.6f);
        s.world.playSound(null, s.cx, s.cy + 1, s.cz - 3, SoundEvents.VILLAGER_TRADE, SoundSource.NEUTRAL, 0.7f, 1.1f);
        advance(player, s);
    }

    private void advance(ServerPlayer player, Session s) {
        s.answered++;
        s.idx++;
        if (s.idx >= TOTAL_QUESTIONS) {
            release(player, s);
        } else {
            askQuestion(player, s);
        }
    }

    private void askQuestion(ServerPlayer player, Session s) {
        s.ticksOnQuestion = 0;
        int qi = s.order[s.idx];
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.lit("§8[Сотрудник] §7").append(
                BurmaldaCompat.tr("burmalda.chat.dopros.q." + qi, QUESTIONS[qi])), false);
        s.world.playSound(null, s.cx, s.cy + 1, s.cz - 3, SoundEvents.VILLAGER_AMBIENT, SoundSource.NEUTRAL, 1f, 0.8f);
    }

    private void release(ServerPlayer player, Session s) {
        s.released = true;
        // Door stays shut — the player opens it themselves, like any normal door, and walks into the
        // ordinary world right outside. No auto-open, no corridor, no teleport. That's the punchline.
        releaseClerk(s);
        player.removeEffect(MobEffects.BLINDNESS);
        s.world.playSound(null, s.cx, s.cy + 1, s.cz, SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.1f, 1f);
        if (s.timeouts > 0) {
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dopros.release_dirty",
                    "§8[Сотрудник] §7Свободен. Наследил ты, конечно, но свободен."), false);
        } else {
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dopros.release",
                    "§8[Сотрудник] §7Свободен. Чист как стекло."), false);
        }
        // Lie #2: brace yourself for a very long way down...
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dopros.stairs",
                "§8[Сотрудник] §7Лифт не работает, так что вниз — по лестнице. Этажей много, не торопись."), false);
        // ...the punchline: open that door yourself and you're already in the ordinary world. No descent at all.
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dopros.doors",
                "§7[Сотрудник] §8Двери закрываются."), false);
    }

    // ── Build ────────────────────────────────────────────────────────────────────
    private void build(Session s) {
        ServerLevel w = s.world;
        int cx = s.cx, cy = s.cy, cz = s.cz;
        BlockState black = com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.BLACK).defaultBlockState();

        // Hollow 9×9 box: floor cy, interior cy+1..cy+4, ceiling cy+5. Plain concrete — no nether blocks.
        for (int dx = -4; dx <= 4; dx++)
            for (int dz = -4; dz <= 4; dz++) {
                set(w, cx + dx, cy, cz + dz, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.GRAY).defaultBlockState());
                set(w, cx + dx, cy + 5, cz + dz, black);
                for (int h = 1; h <= 4; h++) set(w, cx + dx, cy + h, cz + dz, Blocks.AIR.defaultBlockState());
            }
        // Walls.
        for (int d = -4; d <= 4; d++)
            for (int h = 1; h <= 4; h++) {
                set(w, cx + d, cy + h, cz - 4, black);
                set(w, cx + d, cy + h, cz + 4, black);
                set(w, cx - 4, cy + h, cz + d, black);
                set(w, cx + 4, cy + h, cz + d, black);
            }

        // A single bulb over the table — the classic interrogation-room look. Rest of the room stays dark.
        set(w, cx, cy + 4, cz - 2, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));

        // Table in front of the clerk (north), x=-1..+1 at z=-2 — single concrete slab of a desk.
        for (int dx = -1; dx <= 1; dx++)
            set(w, cx + dx, cy + 1, cz - 2, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY).defaultBlockState());

        // Answer pads: ДА (lime) left, НЕТ (red) right, symmetric in front of the table; labels on top.
        s.yesPos = new BlockPos(cx - 1, cy + 1, cz - 1);
        s.noPos  = new BlockPos(cx + 1, cy + 1, cz - 1);
        set(w, s.yesPos.getX(), s.yesPos.getY(), s.yesPos.getZ(), com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIME).defaultBlockState());
        set(w, s.noPos.getX(),  s.noPos.getY(),  s.noPos.getZ(),  com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.RED).defaultBlockState());
        standingSign(w, s.yesPos.getX(), s.yesPos.getY() + 1, s.yesPos.getZ(),
                BurmaldaCompat.tr("burmalda.debuff.dopros.sign.yes", "§a§lДА"));
        standingSign(w, s.noPos.getX(), s.noPos.getY() + 1, s.noPos.getZ(),
                BurmaldaCompat.tr("burmalda.debuff.dopros.sign.no", "§c§lНЕТ"));

        // Door in the south wall (x=0, z=+4) — solid dark wood, fully opaque, no glass or grate.
        // Beyond it is simply the real world, exactly as it already was. No corridor, no teleport.
        // (Early escape is already prevented by the seat leash in onPlayerTick, not by the door itself.)
        BlockState lower = Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        BlockState upper = Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
        s.doorLower = new BlockPos(cx, cy + 1, cz + 4);
        s.doorUpper = new BlockPos(cx, cy + 2, cz + 4);
        set(w, s.doorLower.getX(), s.doorLower.getY(), s.doorLower.getZ(), lower);
        set(w, s.doorUpper.getX(), s.doorUpper.getY(), s.doorUpper.getZ(), upper);

        spawnClerk(s);
    }

    private void spawnClerk(Session s) {
        ServerLevel world = s.world;
        Villager clerk = new Villager(com.mixaold.burmalda.util.BurmaldaEntities.VILLAGER, world);
        // Centered in its own floor cell (cz-2.5), a full cell clear of the wall behind it — spawning
        // exactly on a cell boundary (the old cz-3.0) let half its hitbox clip into the wall and suffocate.
        clerk.setPosRaw(s.cx + 0.5, s.cy + 1, s.cz - 2.5);
        BurmaldaCompat.setVillagerProfession(clerk, world, "librarian");
        clerk.setCustomName(BurmaldaCompat.tr("burmalda.debuff.dopros.clerk", "§8Сотрудник"));
        clerk.setCustomNameVisible(true);
        clerk.setNoAi(true);
        clerk.setPersistenceRequired();
        com.mixaold.burmalda.util.BurmaldaCompat.setYRot(clerk, 0f); // faces south, toward the suspect
        clerk.setYHeadRot(0f);
        world.addFreshEntity(clerk);
        s.clerkUuid = clerk.getUUID();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────────
    private Villager findClerk(Session s) {
        if (s.clerkUuid == null) return null;
        net.minecraft.world.entity.Entity e = s.world.getEntity(s.clerkUuid);
        return e instanceof Villager ? (Villager) e : null;
    }

    /** Hands the clerk back its AI so it just wanders off naturally, like any other villager. */
    private void releaseClerk(Session s) {
        Villager clerk = findClerk(s);
        if (clerk != null) clerk.setNoAi(false);
    }

    private void standingSign(ServerLevel w, int x, int y, int z, Component... lines) {
        BlockPos p = new BlockPos(x, y, z);
        if (!BurmaldaCompat.isInBuildBounds(w, p)) return;
        // Rotation 0 = facing south, readable by the player seated south of the table looking north.
        w.setBlock(p, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 0), 2);
        if (w.getBlockEntity(p) instanceof SignBlockEntity) {
            SignBlockEntity sbe = (SignBlockEntity) w.getBlockEntity(p);
            Component l0 = lines.length > 0 ? lines[0] : BurmaldaCompat.empty();
            Component l1 = lines.length > 1 ? lines[1] : BurmaldaCompat.empty();
            Component l2 = lines.length > 2 ? lines[2] : BurmaldaCompat.empty();
            Component l3 = lines.length > 3 ? lines[3] : BurmaldaCompat.empty();
            BurmaldaCompat.setSignLines(sbe, l0, l1, l2, l3);
        }
    }

    private void set(ServerLevel w, int x, int y, int z, BlockState state) {
        BlockPos p = new BlockPos(x, y, z);
        if (BurmaldaCompat.isInBuildBounds(w, p)) w.setBlock(p, state, 2);
    }
}
