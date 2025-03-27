package edu.uwm.cs351.dovetailsort;

import java.util.List;

public class ParallelWork {

	public static int threadCounter = 0;


	public static void forEach(Runnable... r) {
		Thread[] threads = new Thread[r.length];

		for (int i = 0; i < r.length; i++) {
			final Runnable task = r[i];
			threads[i] = new Thread (new Runnable() {
				public void run() {
					try {
						task.run();
						threadCounter++;
					} catch (Exception e) {
						System.err.println("Task failed: " + e.getMessage());
						e.printStackTrace();
					}
				}
			});
			threads[i].start();
		}

		for (Thread thread : threads) {
			try {
				thread.join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}

	//constructor for the Bucket object//
	//still need a key constructor//
	
	static class Key{}
	
	static class Bucket {
		int start;
		int size;
		boolean isLight;

		public Bucket() {
		}

		public Bucket(int start, int size, boolean isLight) {
			this.start = start;
			this.size = size;
			this.isLight = isLight;
		}
	}


//Attempt to execute the forEach class within the psuedocode line 16 for Recursion

	public static void parallelSortLightBuckets (Key [] A, List<Bucket> lightBuckets, int nextDigit) {
		if (lightBuckets.isEmpty()) return;
		
		Runnable[] lightTasks = new Runnable [lightBuckets.size()];
		
		for (int i =0; i < lightBuckets.size(); i++) {
			final Bucket bucket = lightBuckets.get(i);
			
			lightTasks[i] = new Runnable() {
				@Override
				public void run() {
					Key[] subArray = new Key[bucket.size];
					for (int j = 0; j < bucket.size; j++) {
						subArray[j] = A[bucket.start + j];
					}
					for (int j = 0; j < bucket.size; j++) {
						A[bucket.start + j] = subArray[j];
					}
				}
			};
		}
		forEach(lightTasks);
	}
}

	
	