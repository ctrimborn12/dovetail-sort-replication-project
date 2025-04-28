import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
	
	//test sequential
	
	public void testSequentialMode() {
		
		ParallelWork.nextInter = ParallelWork.Interleaving.SEQUENTIAL;
		List<Integer> taskOrder = new ArrayList<>();
		
		Runnable task1 = () -> taskOrder.add(1);
		Runnable task2 = () -> taskOrder.add(2);
		Runnable task3 = () -> taskOrder.add(3);
		Runnable task4 = () -> taskOrder.add(4);
		
		ParallelWork.forEach(task1, task2, task3, task4);
		
		assertEquals("Wrong number of executed tasks", 4, taskOrder.size());
		assertEquals("task 1 not first", Integer.valueOf(1), taskOrder.get(0));
		assertEquals("task 2 not second", Integer.valueOf(2), taskOrder.get(1));
		assertEquals("task 3 not third", Integer.valueOf(3), taskOrder.get(2));
		assertEquals("task 4 not fourth", Integer.valueOf(4), taskOrder.get(3));
	}
	
	//test reverse
	
	public void testReverseMode() {
		ParallelWork.nextInter = ParallelWork.Interleaving.REVERSE;
		List<Integer> taskOrder = new ArrayList<>();
		
		Runnable task1 = () -> taskOrder.add(1);
		Runnable task2 = () -> taskOrder.add(2);
		Runnable task3 = () -> taskOrder.add(3);
		Runnable task4 = () -> taskOrder.add(4);
		
		ParallelWork.forEach(task1, task2, task3, task4);
		
		assertEquals("Wrong number of executed tasks", 4, taskOrder.size());
		assertEquals("task 4 not first", Integer.valueOf(4), taskOrder.get(0));
		assertEquals("task 3 not second", Integer.valueOf(3), taskOrder.get(1));
		assertEquals("task 2 not third", Integer.valueOf(2), taskOrder.get(2));
		assertEquals("task 1 not fourth", Integer.valueOf(1), taskOrder.get(3));
	}
	
	//test compound grouping of threads
	
	public void testCompoundMode() {
		ParallelWork.nextInter = ParallelWork.Interleaving.COMPOUND;
		ParallelWork.CompoundThreads = 3;
		
		final int[] threadedTask = new int [9];
		final int SLEEP_TIMER = 200;
		
		Runnable[] tasks = new Runnable [9];
		for (int i = 0; i < 9; i++) {
			final int taskIndex = i;
			tasks[i] = new Runnable() {
				public void run() {
					threadedTask[taskIndex] = Thread.currentThread().hashCode();
					try {
						Thread.sleep(SLEEP_TIMER);
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
					}
				}
			};
		}
		
		ParallelWork.forEach(tasks);
		
		// Thread 1: tasks 0, 3, 6
	    // Thread 2: tasks 1, 4, 7
		// Thread 3: tasks 2, 5, 8
		assertEquals("Task 0, Task 3 ran on same thread", threadedTask[0], threadedTask[3]);
		assertEquals("Task 3, Task 6 ran on same thread", threadedTask[3], threadedTask[6]);
		assertEquals("Task 1, Task 4 ran on same thread", threadedTask[1], threadedTask[4]);
		assertEquals("Task 4, Task 7 ran on same thread", threadedTask[4], threadedTask[7]);
		assertEquals("Task 2, Task 5 ran on same thread", threadedTask[2], threadedTask[5]);
		assertEquals("Task 5, Task 8 ran on same thread", threadedTask[5], threadedTask[8]);
		assertEquals("Task 1, Task 4, Task 7 are ran in seperate tasks", threadedTask[1], threadedTask[4], threadedTask[7]);
		assertEquals("Task 2, Task 5, Task 8 are ran in seperate tasks", threadedTask[2], threadedTask[5], threadedTask[8]);
		
		Set<Integer> threadCounter = new HashSet<>();
		for (int task : threadedTask) {
			threadCounter.add(task);
		}
		assertEquals("3 total threads", 3, threadCounter.size());
	}
	
	//test an empty list of threads
	
	public void testEmptyTaskList() {
		
		for (ParallelWork.Interleaving mode : ParallelWork.Interleaving.values()) {
			ParallelWork.nextInter = mode;
			ParallelWork.rotate = false;

		ParallelWork.forEach();
		assertTrue(true);
	}
	}
	
	//test that threads will run dispite a runtime exception
	
	public void testExceptionHandling() {
		for (ParallelWork.Interleaving mode : ParallelWork.Interleaving.values()) {
	        ParallelWork.nextInter = mode;
	        ParallelWork.rotate = false;
	        
	        if (mode == ParallelWork.Interleaving.COMPOUND) {
	            ParallelWork.CompoundThreads = 2;
	        }
		
		final boolean[] taskTracker = new boolean [4];
		
		Runnable task1 = () -> {
			taskTracker[0] = true;
			};
		Runnable task2 = () -> {
			taskTracker[1] = true;
			throw new RuntimeException("Exception for testing sequential threads");
			};
		Runnable task3 = () -> {
			taskTracker[2] = true;
		};
		Runnable task4 = () -> {
			taskTracker[3] = true;
		};
		
		ParallelWork.forEach(task1, task2, task3, task4);
		
		assertTrue(taskTracker[0]);
		assertTrue(taskTracker[1]);
		assertTrue(taskTracker[2]);
		assertTrue(taskTracker[3]);
	}
	}
	
	//Test the order of the forEach()
	
	public void testRotationFeature() {
		ParallelWork.nextInter = ParallelWork.Interleaving.PARALLEL;
		ParallelWork.rotate = true;
		
		Runnable task = () -> {};
		
		ParallelWork.forEach(task);
		assertEquals("First forEach call is not SEQUENTIAL",
			ParallelWork.Interleaving.SEQUENTIAL, ParallelWork.nextInter);
		ParallelWork.forEach(task);
		assertEquals("Second forEach call is not SEQUENTIAL",
			ParallelWork.Interleaving.REVERSE, ParallelWork.nextInter);
		ParallelWork.forEach(task);
		assertEquals("Third forEach call is not SEQUENTIAL",
			ParallelWork.Interleaving.COMPOUND, ParallelWork.nextInter);
		ParallelWork.forEach(task);
		assertEquals("Fourth forEach call is not SEQUENTIAL",
			ParallelWork.Interleaving.PARALLEL, ParallelWork.nextInter);
		ParallelWork.forEach(task);
		assertEquals("Fourth forEach call is not SEQUENTIAL",
			ParallelWork.Interleaving.SEQUENTIAL, ParallelWork.nextInter);
	}
	
	//Test to compare the four modes on handling threads to 
	
	public void testForEachPerformance() { 
	    ParallelWork.rotate = false;
	    final int NUM_TASKS = 8; 
	    final long TASK_DURATION = 100; 

	    Runnable[] parallelTasks = new Runnable[NUM_TASKS];
	    Runnable[] sequentialTasks = new Runnable[NUM_TASKS];
	    Runnable[] reverseTasks = new Runnable[NUM_TASKS];
	    Runnable[] compoundTasks = new Runnable[NUM_TASKS];
	    
	    for (int i = 0; i < NUM_TASKS; i++) {
	        parallelTasks[i] = new Runnable() {
	            public void run() {
	                try { 
	                    Thread.sleep(TASK_DURATION); 
	                } catch (InterruptedException e) { 
	                    Thread.currentThread().interrupt(); 
	                }
	            }
	        };
	        
	        sequentialTasks[i] = new Runnable() {
	            public void run() {
	                try { 
	                    Thread.sleep(TASK_DURATION); 
	                } catch (InterruptedException e) { 
	                    Thread.currentThread().interrupt(); 
	                }
	            }
	        };
	        
	        reverseTasks[i] = new Runnable() {
	            public void run() {
	                try { 
	                    Thread.sleep(TASK_DURATION); 
	                } catch (InterruptedException e) { 
	                    Thread.currentThread().interrupt(); 
	                }
	            }
	        };
	        
	        compoundTasks[i] = new Runnable() {
	            public void run() {
	                try { 
	                    Thread.sleep(TASK_DURATION); 
	                } catch (InterruptedException e) { 
	                    Thread.currentThread().interrupt(); 
	                }
	            }
	        };
	    }

	    ParallelWork.nextInter = ParallelWork.Interleaving.PARALLEL;
	    long startParallel = System.currentTimeMillis();
	    ParallelWork.forEach(parallelTasks);
	    long timeParallel = System.currentTimeMillis() - startParallel;

	    ParallelWork.nextInter = ParallelWork.Interleaving.SEQUENTIAL;
	    long startSequential = System.currentTimeMillis();
	    ParallelWork.forEach(sequentialTasks);
	    long timeSequential = System.currentTimeMillis() - startSequential;

	    ParallelWork.nextInter = ParallelWork.Interleaving.REVERSE;
	    long startReverse = System.currentTimeMillis();
	    ParallelWork.forEach(reverseTasks);
	    long timeReverse = System.currentTimeMillis() - startReverse;

	    ParallelWork.nextInter = ParallelWork.Interleaving.COMPOUND;
	    ParallelWork.CompoundThreads = 4;
	    long startCompound = System.currentTimeMillis();
	    ParallelWork.forEach(compoundTasks);
	    long timeCompound = System.currentTimeMillis() - startCompound;


	    assertTrue("Parallel execution faster than sequential execution", 
	               timeParallel < (timeSequential / 2));

	    assertTrue("Parallel execution time is close to single task duration", 
	               timeParallel < (TASK_DURATION * 2));

	    assertTrue("Sequential time is near the sum of all task durations", 
	               timeSequential > (TASK_DURATION * NUM_TASKS * 0.9));

	    assertTrue("Reverse time is near the sum of all task durations", 
	               timeReverse > (TASK_DURATION * NUM_TASKS * 0.9));

	    assertTrue("Compound execution should be faster than sequential execution",
	               timeCompound < timeSequential);
	    
	    assertTrue("Compound execution time within a certain range",
	               timeCompound > (timeParallel) && timeCompound < (timeSequential));
	}
}