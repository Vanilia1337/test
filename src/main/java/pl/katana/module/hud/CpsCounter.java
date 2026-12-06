package pl.katana.module.hud;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;

/** Liczy klikniecia (przejscie klawisza z "puszczony" na "wcisniety") w ostatniej sekundzie. */
public final class CpsCounter {
	private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
	private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
	private static boolean lastL, lastR;

	private CpsCounter() {}

	public static void tick(MinecraftClient c) {
		boolean l = c.options.attackKey.isPressed();
		boolean r = c.options.useKey.isPressed();
		long now = System.currentTimeMillis();
		if (l && !lastL) LEFT.add(now);
		if (r && !lastR) RIGHT.add(now);
		lastL = l;
		lastR = r;
		while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
		while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
	}

	public static int left() { return LEFT.size(); }
	public static int right() { return RIGHT.size(); }
}
