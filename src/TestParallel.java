import edu.uwm.cs351.dovetailsort.ParallelWork;
import junit.framework.TestCase;

public class TestParallel extends TestCase {

	protected void setUp() throws Exception {
		super.setUp();
	}

	//test for parallel

	public void testParallelMode() {
		ParallelWork.nextInter = ParallelWork.Interleaving.PARALLEL;
		ParallelWork.rotate = false;

		final int SLEEP_TIMER = 200;
		final int NUM_TASKS = 4;

		final long[] startTime = new long [NUM_TASKS];
		final long[] endTime = new long [NUM_TASKS];
		final boolean[] completeTasks = new boolean [NUM_TASKS];

		Runnable[] tasks = new Runnable[NUM_TASKS];
		for (int i = 0; i < NUM_TASKS; i++) {
			final int taskIndex = i;
			tasks[i] = new Runnable() {
				public void run() {
					startTime[taskIndex] = System.currentTimeMillis();
					try {
						Thread.sleep(SLEEP_TIMER);
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
					}
					endTime[taskIndex] = System.currentTimeMillis();
					completeTasks[taskIndex] = true;
				}
			};
		}

		long start = System.currentTimeMillis();
		ParallelWork.forEach(tasks);
		long end = System.currentTimeMillis();
		long totalTimer = end - start;

		assertTrue (totalTimer < (SLEEP_TIMER * NUM_TASKS));

		int concurrentTasks = 0;
		for (int i = 0; i < NUM_TASKS; i++) {
			for (int j = i + 1; j < NUM_TASKS; j++) {
				if (!(endTime[i] <= startTime[j] || endTime[j] <= startTime[i])) {
					concurrentTasks++;
				}
			}
		}
		assertTrue (concurrentTasks > 3);
	}
}
