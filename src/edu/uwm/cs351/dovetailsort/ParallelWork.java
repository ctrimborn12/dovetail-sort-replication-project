package edu.uwm.cs351.dovetailsort;

public class ParallelWork {

	public static enum Interleaving {
		PARALLEL,
		SEQUENTIAL,
		REVERSE,
		COMPOUND
	};

	public static int CompoundThreads = 4;
	public static Interleaving nextInter = Interleaving.PARALLEL;
	public static boolean rotate = true;

	private static void tryCatchRun(Runnable task) {
		try {
			task.run();
		} catch (Exception e) {
			System.err.println("Task failed: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private static void joinAll(Thread[] threads) {
		for (Thread thread : threads) {
			try {
				thread.join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}


	public static void forEach(Runnable... r) {
		Interleaving mode = nextInter;

		switch (mode) {
		case PARALLEL:

			Thread[] threads = new Thread[r.length];

			for (int i = 0; i < r.length; i++) {
				final Runnable task = r[i];
				threads[i] = new Thread (new Runnable() {
					public void run() {
						tryCatchRun(task);
					}
				});
				threads[i].start();
			}

			joinAll(threads);
			break;

		case SEQUENTIAL:
			for (Runnable task : r) {
				tryCatchRun(task);
			}
			break;

		case REVERSE:
			for (int i = r.length - 1; i >= 0; i--) {
				tryCatchRun (r[i]);
			}
			break;

		case COMPOUND:
			Thread[] compoundThreads = new Thread[CompoundThreads];
			final int interval = CompoundThreads;

			for (int i = 0; i < CompoundThreads; i++) {
				final int threadIndex = i;
				compoundThreads[i] = new Thread(new Runnable() {
					public void run() {
						for (int j = threadIndex; j < r.length; j += interval) {
							tryCatchRun(r[j]);
						}
					}
				});
				compoundThreads[i].start();
			}

			joinAll(compoundThreads);
			break;
		}

		if (rotate) {
			int nextMode = (mode.ordinal() + 1) % Interleaving.values().length;
			nextInter = Interleaving.values()[nextMode];
		}
	}
}
	
	