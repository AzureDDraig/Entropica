package ddraig.net.entropica.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * Exact Blockbench 5.0 keyframe animations for M1 — Nighthaunt Feline ({@code entropica:nighthaunt_feline}, Canonical Fauna 35) with fixed neck & 3-joint S-curve tail rig..
 */
public final class NighthauntFelineAnimations {

	private NighthauntFelineAnimations() {
	}

	private static Keyframe rotKf(float time, float x, float y, float z) {
		return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
	}

	private static Keyframe posKf(float time, float x, float y, float z) {
		return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
	}

	private static Keyframe scaleKf(float time, float x, float y, float z) {
		return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
	}

	public static final AnimationDefinition IDLE = create_idle();
	public static final AnimationDefinition idle = IDLE;
	public static final AnimationDefinition WALK = create_walk();
	public static final AnimationDefinition walk = WALK;
	public static final AnimationDefinition ATTACK = create_attack();
	public static final AnimationDefinition attack = ATTACK;
	public static final AnimationDefinition BLINK_IN = create_blink_in();
	public static final AnimationDefinition blink_in = BLINK_IN;

	private static AnimationDefinition create_idle() {
		AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(3.2F).looping();
		fill_idle_0(b);
		fill_idle_1(b);
		return b.build();
	}

	private static void fill_idle_0(AnimationDefinition.Builder b) {
		b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
			posKf(0.0F, 0.0F, 0.0F, 0.0F),
			posKf(0.8F, 0.0F, 0.22F, 0.0F),
			posKf(1.6F, 0.0F, 0.0F, 0.0F),
			posKf(2.4F, 0.0F, 0.22F, 0.0F),
			posKf(3.2F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.8F, 1.4F, 0.0F, 0.0F),
			rotKf(1.6F, 0.0F, 0.0F, 0.0F),
			rotKf(2.4F, 1.4F, 0.0F, 0.0F),
			rotKf(3.2F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.8F, -1.8F, -1.5F, 0.0F),
			rotKf(1.6F, 0.0F, 0.0F, 0.0F),
			rotKf(2.4F, -1.8F, 1.5F, 0.0F),
			rotKf(3.2F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.8F, 1.2F, -2.2F, 0.0F),
			rotKf(1.6F, 0.0F, 0.0F, 0.0F),
			rotKf(2.4F, 1.2F, 2.2F, 0.0F),
			rotKf(3.2F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(1.1F, 0.0F, 0.0F, 0.0F),
			rotKf(1.25F, -6.0F, 8.0F, -5.0F),
			rotKf(1.45F, 0.0F, 0.0F, 0.0F),
			rotKf(3.2F, 0.0F, 0.0F, 0.0F)
		));
	}

	private static void fill_idle_1(AnimationDefinition.Builder b) {
		b.addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(2.1F, 0.0F, 0.0F, 0.0F),
			rotKf(2.25F, -6.0F, -8.0F, 5.0F),
			rotKf(2.45F, 0.0F, 0.0F, 0.0F),
			rotKf(3.2F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.8F, -2.5F, -11.0F, 0.0F),
			rotKf(1.6F, 0.0F, 0.0F, 0.0F),
			rotKf(2.4F, -2.5F, 11.0F, 0.0F),
			rotKf(3.2F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 5.0F, 0.0F),
			rotKf(0.8F, 3.0F, -14.0F, 0.0F),
			rotKf(1.6F, 0.0F, -5.0F, 0.0F),
			rotKf(2.4F, 3.0F, 14.0F, 0.0F),
			rotKf(3.2F, 0.0F, 5.0F, 0.0F)
		));
		b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 8.0F, 0.0F),
			rotKf(0.8F, -4.0F, -16.0F, 0.0F),
			rotKf(1.6F, 0.0F, -8.0F, 0.0F),
			rotKf(2.4F, -4.0F, 16.0F, 0.0F),
			rotKf(3.2F, 0.0F, 8.0F, 0.0F)
		));
	}

	private static AnimationDefinition create_walk() {
		AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(1.0F).looping();
		fill_walk_0(b);
		fill_walk_1(b);
		fill_walk_2(b);
		fill_walk_3(b);
		return b.build();
	}

	private static void fill_walk_0(AnimationDefinition.Builder b) {
		b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
			posKf(0.0F, 0.0F, 0.0F, 0.0F),
			posKf(0.0625F, 0.0F, 0.134F, 0.0F),
			posKf(0.125F, 0.0F, 0.247F, 0.0F),
			posKf(0.1875F, 0.0F, 0.323F, 0.0F),
			posKf(0.25F, 0.0F, 0.35F, 0.0F),
			posKf(0.3125F, 0.0F, 0.323F, 0.0F),
			posKf(0.375F, 0.0F, 0.247F, 0.0F),
			posKf(0.4375F, 0.0F, 0.134F, 0.0F),
			posKf(0.5F, 0.0F, 0.0F, 0.0F),
			posKf(0.5625F, 0.0F, 0.134F, 0.0F),
			posKf(0.625F, 0.0F, 0.247F, 0.0F),
			posKf(0.6875F, 0.0F, 0.323F, 0.0F),
			posKf(0.75F, 0.0F, 0.35F, 0.0F),
			posKf(0.8125F, 0.0F, 0.323F, 0.0F),
			posKf(0.875F, 0.0F, 0.247F, 0.0F),
			posKf(0.9375F, 0.0F, 0.134F, 0.0F),
			posKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("chest_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.0625F, -1.273F, -0.957F, 0.689F),
			rotKf(0.125F, -1.8F, -1.768F, 1.273F),
			rotKf(0.1875F, -1.273F, -2.31F, 1.663F),
			rotKf(0.25F, 0.0F, -2.5F, 1.8F),
			rotKf(0.3125F, 1.273F, -2.31F, 1.663F),
			rotKf(0.375F, 1.8F, -1.768F, 1.273F),
			rotKf(0.4375F, 1.273F, -0.957F, 0.689F),
			rotKf(0.5625F, -1.273F, 0.957F, -0.689F),
			rotKf(0.625F, -1.8F, 1.768F, -1.273F),
			rotKf(0.6875F, -1.273F, 2.31F, -1.663F),
			rotKf(0.75F, 0.0F, 2.5F, -1.8F),
			rotKf(0.8125F, 1.273F, 2.31F, -1.663F),
			rotKf(0.875F, 1.8F, 1.768F, -1.273F),
			rotKf(0.9375F, 1.273F, 0.957F, -0.689F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("abdomen_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.0625F, 1.131F, 0.957F, -0.612F),
			rotKf(0.125F, 1.6F, 1.768F, -1.131F),
			rotKf(0.1875F, 1.131F, 2.31F, -1.478F),
			rotKf(0.25F, 0.0F, 2.5F, -1.6F),
			rotKf(0.3125F, -1.131F, 2.31F, -1.478F),
			rotKf(0.375F, -1.6F, 1.768F, -1.131F),
			rotKf(0.4375F, -1.131F, 0.957F, -0.612F),
			rotKf(0.5625F, 1.131F, -0.957F, 0.612F),
			rotKf(0.625F, 1.6F, -1.768F, 1.131F),
			rotKf(0.6875F, 1.131F, -2.31F, 1.478F),
			rotKf(0.75F, 0.0F, -2.5F, 1.6F),
			rotKf(0.8125F, -1.131F, -2.31F, 1.478F),
			rotKf(0.875F, -1.6F, -1.768F, 1.131F),
			rotKf(0.9375F, -1.131F, -0.957F, 0.612F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.0625F, 1.556F, 0.574F, 0.0F),
			rotKf(0.125F, 2.2F, 1.061F, 0.0F),
			rotKf(0.1875F, 1.556F, 1.386F, 0.0F),
			rotKf(0.25F, 0.0F, 1.5F, 0.0F),
			rotKf(0.3125F, -1.556F, 1.386F, 0.0F),
			rotKf(0.375F, -2.2F, 1.061F, 0.0F),
			rotKf(0.4375F, -1.556F, 0.574F, 0.0F),
			rotKf(0.5625F, 1.556F, -0.574F, 0.0F),
			rotKf(0.625F, 2.2F, -1.061F, 0.0F),
			rotKf(0.6875F, 1.556F, -1.386F, 0.0F),
			rotKf(0.75F, 0.0F, -1.5F, 0.0F),
			rotKf(0.8125F, -1.556F, -1.386F, 0.0F),
			rotKf(0.875F, -2.2F, -1.061F, 0.0F),
			rotKf(0.9375F, -1.556F, -0.574F, 0.0F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("head_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.0625F, -1.131F, 0.383F, 0.0F),
			rotKf(0.125F, -1.6F, 0.707F, 0.0F),
			rotKf(0.1875F, -1.131F, 0.924F, 0.0F),
			rotKf(0.25F, 0.0F, 1.0F, 0.0F),
			rotKf(0.3125F, 1.131F, 0.924F, 0.0F),
			rotKf(0.375F, 1.6F, 0.707F, 0.0F),
			rotKf(0.4375F, 1.131F, 0.383F, 0.0F),
			rotKf(0.5625F, -1.131F, -0.383F, 0.0F),
			rotKf(0.625F, -1.6F, -0.707F, 0.0F),
			rotKf(0.6875F, -1.131F, -0.924F, 0.0F),
			rotKf(0.75F, 0.0F, -1.0F, 0.0F),
			rotKf(0.8125F, 1.131F, -0.924F, 0.0F),
			rotKf(0.875F, 1.6F, -0.707F, 0.0F),
			rotKf(0.9375F, 1.131F, -0.383F, 0.0F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
	}

	private static void fill_walk_1(AnimationDefinition.Builder b) {
		b.addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.0625F, -10.715F, 0.0F, 0.0F),
			rotKf(0.125F, -19.799F, 0.0F, 0.0F),
			rotKf(0.1875F, -25.869F, 0.0F, 0.0F),
			rotKf(0.25F, -28.0F, 0.0F, 0.0F),
			rotKf(0.3125F, -25.869F, 0.0F, 0.0F),
			rotKf(0.375F, -19.799F, 0.0F, 0.0F),
			rotKf(0.4375F, -10.715F, 0.0F, 0.0F),
			rotKf(0.5625F, 10.715F, 0.0F, 0.0F),
			rotKf(0.625F, 19.799F, 0.0F, 0.0F),
			rotKf(0.6875F, 25.869F, 0.0F, 0.0F),
			rotKf(0.75F, 28.0F, 0.0F, 0.0F),
			rotKf(0.8125F, 25.869F, 0.0F, 0.0F),
			rotKf(0.875F, 19.799F, 0.0F, 0.0F),
			rotKf(0.9375F, 10.715F, 0.0F, 0.0F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("forearm_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.25F, 0.0F, 0.0F, 0.0F),
			rotKf(0.3125F, -8.419F, 0.0F, 0.0F),
			rotKf(0.375F, -15.556F, 0.0F, 0.0F),
			rotKf(0.4375F, -20.325F, 0.0F, 0.0F),
			rotKf(0.5F, -22.0F, 0.0F, 0.0F),
			rotKf(0.5625F, -20.325F, 0.0F, 0.0F),
			rotKf(0.625F, -15.556F, 0.0F, 0.0F),
			rotKf(0.6875F, -8.419F, 0.0F, 0.0F),
			rotKf(0.75F, 0.0F, 0.0F, 0.0F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.0625F, 10.715F, 0.0F, 0.0F),
			rotKf(0.125F, 19.799F, 0.0F, 0.0F),
			rotKf(0.1875F, 25.869F, 0.0F, 0.0F),
			rotKf(0.25F, 28.0F, 0.0F, 0.0F),
			rotKf(0.3125F, 25.869F, 0.0F, 0.0F),
			rotKf(0.375F, 19.799F, 0.0F, 0.0F),
			rotKf(0.4375F, 10.715F, 0.0F, 0.0F),
			rotKf(0.5625F, -10.715F, 0.0F, 0.0F),
			rotKf(0.625F, -19.799F, 0.0F, 0.0F),
			rotKf(0.6875F, -25.869F, 0.0F, 0.0F),
			rotKf(0.75F, -28.0F, 0.0F, 0.0F),
			rotKf(0.8125F, -25.869F, 0.0F, 0.0F),
			rotKf(0.875F, -19.799F, 0.0F, 0.0F),
			rotKf(0.9375F, -10.715F, 0.0F, 0.0F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("forearm_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, -22.0F, 0.0F, 0.0F),
			rotKf(0.0625F, -20.325F, 0.0F, 0.0F),
			rotKf(0.125F, -15.556F, 0.0F, 0.0F),
			rotKf(0.1875F, -8.419F, 0.0F, 0.0F),
			rotKf(0.25F, 0.0F, 0.0F, 0.0F),
			rotKf(0.75F, 0.0F, 0.0F, 0.0F),
			rotKf(0.8125F, -8.419F, 0.0F, 0.0F),
			rotKf(0.875F, -15.556F, 0.0F, 0.0F),
			rotKf(0.9375F, -20.325F, 0.0F, 0.0F),
			rotKf(1.0F, -22.0F, 0.0F, 0.0F)
		));
		b.addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.0625F, 9.95F, 0.0F, 0.0F),
			rotKf(0.125F, 18.385F, 0.0F, 0.0F),
			rotKf(0.1875F, 24.021F, 0.0F, 0.0F),
			rotKf(0.25F, 26.0F, 0.0F, 0.0F),
			rotKf(0.3125F, 24.021F, 0.0F, 0.0F),
			rotKf(0.375F, 18.385F, 0.0F, 0.0F),
			rotKf(0.4375F, 9.95F, 0.0F, 0.0F),
			rotKf(0.5625F, -9.95F, 0.0F, 0.0F),
			rotKf(0.625F, -18.385F, 0.0F, 0.0F),
			rotKf(0.6875F, -24.021F, 0.0F, 0.0F),
			rotKf(0.75F, -26.0F, 0.0F, 0.0F),
			rotKf(0.8125F, -24.021F, 0.0F, 0.0F),
			rotKf(0.875F, -18.385F, 0.0F, 0.0F),
			rotKf(0.9375F, -9.95F, 0.0F, 0.0F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
	}

	private static void fill_walk_2(AnimationDefinition.Builder b) {
		b.addAnimation("hock_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.25F, 0.0F, 0.0F, 0.0F),
			rotKf(0.3125F, 6.888F, 0.0F, 0.0F),
			rotKf(0.375F, 12.728F, 0.0F, 0.0F),
			rotKf(0.4375F, 16.63F, 0.0F, 0.0F),
			rotKf(0.5F, 18.0F, 0.0F, 0.0F),
			rotKf(0.5625F, 16.63F, 0.0F, 0.0F),
			rotKf(0.625F, 12.728F, 0.0F, 0.0F),
			rotKf(0.6875F, 6.888F, 0.0F, 0.0F),
			rotKf(0.75F, 0.0F, 0.0F, 0.0F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.0625F, -9.95F, 0.0F, 0.0F),
			rotKf(0.125F, -18.385F, 0.0F, 0.0F),
			rotKf(0.1875F, -24.021F, 0.0F, 0.0F),
			rotKf(0.25F, -26.0F, 0.0F, 0.0F),
			rotKf(0.3125F, -24.021F, 0.0F, 0.0F),
			rotKf(0.375F, -18.385F, 0.0F, 0.0F),
			rotKf(0.4375F, -9.95F, 0.0F, 0.0F),
			rotKf(0.5625F, 9.95F, 0.0F, 0.0F),
			rotKf(0.625F, 18.385F, 0.0F, 0.0F),
			rotKf(0.6875F, 24.021F, 0.0F, 0.0F),
			rotKf(0.75F, 26.0F, 0.0F, 0.0F),
			rotKf(0.8125F, 24.021F, 0.0F, 0.0F),
			rotKf(0.875F, 18.385F, 0.0F, 0.0F),
			rotKf(0.9375F, 9.95F, 0.0F, 0.0F),
			rotKf(1.0F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("hock_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 18.0F, 0.0F, 0.0F),
			rotKf(0.0625F, 16.63F, 0.0F, 0.0F),
			rotKf(0.125F, 12.728F, 0.0F, 0.0F),
			rotKf(0.1875F, 6.888F, 0.0F, 0.0F),
			rotKf(0.25F, 0.0F, 0.0F, 0.0F),
			rotKf(0.75F, 0.0F, 0.0F, 0.0F),
			rotKf(0.8125F, 6.888F, 0.0F, 0.0F),
			rotKf(0.875F, 12.728F, 0.0F, 0.0F),
			rotKf(0.9375F, 16.63F, 0.0F, 0.0F),
			rotKf(1.0F, 18.0F, 0.0F, 0.0F)
		));
		b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, -4.0F, 0.0F, 0.0F),
			rotKf(0.0625F, -6.121F, -3.444F, 0.0F),
			rotKf(0.125F, -7.0F, -6.364F, 0.0F),
			rotKf(0.1875F, -6.121F, -8.315F, 0.0F),
			rotKf(0.25F, -4.0F, -9.0F, 0.0F),
			rotKf(0.3125F, -1.879F, -8.315F, 0.0F),
			rotKf(0.375F, -1.0F, -6.364F, 0.0F),
			rotKf(0.4375F, -1.879F, -3.444F, 0.0F),
			rotKf(0.5625F, -6.121F, 3.444F, 0.0F),
			rotKf(0.625F, -7.0F, 6.364F, 0.0F),
			rotKf(0.6875F, -6.121F, 8.315F, 0.0F),
			rotKf(0.75F, -4.0F, 9.0F, 0.0F),
			rotKf(0.8125F, -1.879F, 8.315F, 0.0F),
			rotKf(0.875F, -1.0F, 6.364F, 0.0F),
			rotKf(0.9375F, -1.879F, 3.444F, 0.0F),
			rotKf(1.0F, -4.0F, 0.0F, 0.0F)
		));
		b.addAnimation("tail_2_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, -12.0F, 0.0F),
			rotKf(0.0625F, 1.768F, -11.087F, 0.0F),
			rotKf(0.125F, 2.5F, -8.485F, 0.0F),
			rotKf(0.1875F, 1.768F, -4.592F, 0.0F),
			rotKf(0.3125F, -1.768F, 4.592F, 0.0F),
			rotKf(0.375F, -2.5F, 8.485F, 0.0F),
			rotKf(0.4375F, -1.768F, 11.087F, 0.0F),
			rotKf(0.5F, 0.0F, 12.0F, 0.0F),
			rotKf(0.5625F, 1.768F, 11.087F, 0.0F),
			rotKf(0.625F, 2.5F, 8.485F, 0.0F),
			rotKf(0.6875F, 1.768F, 4.592F, 0.0F),
			rotKf(0.8125F, -1.768F, -4.592F, 0.0F),
			rotKf(0.875F, -2.5F, -8.485F, 0.0F),
			rotKf(0.9375F, -1.768F, -11.087F, 0.0F),
			rotKf(1.0F, 0.0F, -12.0F, 0.0F)
		));
	}

	private static void fill_walk_3(AnimationDefinition.Builder b) {
		b.addAnimation("tail_3_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, -14.0F, 0.0F),
			rotKf(0.0625F, -1.768F, -12.934F, 0.0F),
			rotKf(0.125F, -2.5F, -9.899F, 0.0F),
			rotKf(0.1875F, -1.768F, -5.358F, 0.0F),
			rotKf(0.3125F, 1.768F, 5.358F, 0.0F),
			rotKf(0.375F, 2.5F, 9.899F, 0.0F),
			rotKf(0.4375F, 1.768F, 12.934F, 0.0F),
			rotKf(0.5F, 0.0F, 14.0F, 0.0F),
			rotKf(0.5625F, -1.768F, 12.934F, 0.0F),
			rotKf(0.625F, -2.5F, 9.899F, 0.0F),
			rotKf(0.6875F, -1.768F, 5.358F, 0.0F),
			rotKf(0.8125F, 1.768F, -5.358F, 0.0F),
			rotKf(0.875F, 2.5F, -9.899F, 0.0F),
			rotKf(0.9375F, 1.768F, -12.934F, 0.0F),
			rotKf(1.0F, 0.0F, -14.0F, 0.0F)
		));
	}

	private static AnimationDefinition create_attack() {
		AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(0.65F);
		fill_attack_0(b);
		fill_attack_1(b);
		return b.build();
	}

	private static void fill_attack_0(AnimationDefinition.Builder b) {
		b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.15F, 10.0F, 0.0F, 0.0F),
			rotKf(0.32F, -14.0F, 0.0F, 0.0F),
			rotKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
			posKf(0.0F, 0.0F, 0.0F, 0.0F),
			posKf(0.15F, 0.0F, -1.2F, 0.8F),
			posKf(0.32F, 0.0F, 1.8F, -2.0F),
			posKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("neck_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.15F, -10.0F, 0.0F, 0.0F),
			rotKf(0.32F, 12.0F, 0.0F, 0.0F),
			rotKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("jaw_group", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.18F, 26.0F, 0.0F, 0.0F),
			rotKf(0.36F, -4.0F, 0.0F, 0.0F),
			rotKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("leg_fl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.18F, -46.0F, -10.0F, -8.0F),
			rotKf(0.36F, 16.0F, 6.0F, 4.0F),
			rotKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
	}

	private static void fill_attack_1(AnimationDefinition.Builder b) {
		b.addAnimation("leg_fr_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.18F, -36.0F, 10.0F, 8.0F),
			rotKf(0.36F, 14.0F, -6.0F, -4.0F),
			rotKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("leg_bl_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.15F, -18.0F, 0.0F, 0.0F),
			rotKf(0.32F, 28.0F, 0.0F, 0.0F),
			rotKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("leg_br_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.15F, -18.0F, 0.0F, 0.0F),
			rotKf(0.32F, 28.0F, 0.0F, 0.0F),
			rotKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("tail_1_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 0.0F, 0.0F, 0.0F),
			rotKf(0.25F, -16.0F, 0.0F, 0.0F),
			rotKf(0.65F, 0.0F, 0.0F, 0.0F)
		));
	}

	private static AnimationDefinition create_blink_in() {
		AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(0.45F);
		fill_blink_in_0(b);
		return b.build();
	}

	private static void fill_blink_in_0(AnimationDefinition.Builder b) {
		b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
			posKf(0.0F, 0.0F, -2.4F, 1.4F),
			posKf(0.22F, 0.0F, 0.5F, -0.3F),
			posKf(0.45F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("body_root", new AnimationChannel(AnimationChannel.Targets.SCALE,
			scaleKf(0.0F, 0.72F, 0.65F, 1.18F),
			scaleKf(0.22F, 1.04F, 1.04F, 0.96F),
			scaleKf(0.45F, 1.0F, 1.0F, 1.0F)
		));
		b.addAnimation("ear_l_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 18.0F, -10.0F, 0.0F),
			rotKf(0.45F, 0.0F, 0.0F, 0.0F)
		));
		b.addAnimation("ear_r_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			rotKf(0.0F, 18.0F, 10.0F, 0.0F),
			rotKf(0.45F, 0.0F, 0.0F, 0.0F)
		));
	}

}
