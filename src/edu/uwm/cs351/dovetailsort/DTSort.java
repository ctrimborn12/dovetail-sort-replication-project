package edu.uwm.cs351.dovetailsort;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * Java implementation of the DovetailSort algorithm described in 
 * https://doi.org/10.1145/3627535.3638483
 */
public class DTSort {
	
	private static final int INTEGER_SORT_BASE_CASE_SIZE = 1 << 14;	//TODO: experiment with this, feels unnecessarily massive
	private static final int DIGIT_SIZE = (int)Math.sqrt(Math.log(Integer.SIZE)); // TODO: work out how many bits to do at a time (γ)
	
	/**
	 * Sort an integer array using a variant of MSD radix sort
	 * @param A integer array to be sorted
	 * @return the sorted array
	 */
	public static int[] sort(int[] A) {
		return sort(A, Integer.SIZE / DIGIT_SIZE);
	}
	
	// DTSort algorithm (Algorithm 2 in paper)
	private static int[] sort(int[] A, int d) {
		//TODO: efficiency
		
		//Base cases (pseudocode lines 1-2)
		if (d == 0) return A;
		if (A.length < INTEGER_SORT_BASE_CASE_SIZE) {
			Arrays.sort(A);
			return A;
		}
		
		//Sampling (pseudocode line 3, integer_sort.h line 194)
		int heavy_threshold = (int)Math.log(A.length);
		int num_samples = (int)(heavy_threshold * Math.cbrt(A.length));
		int[] samples = new int[num_samples];
		for (int i = 0; i < num_samples; i++) {
			samples[i] = A[(int)Long.remainderUnsigned(hash64((long)i), (long)num_samples)];
		}
		
		// Pseudocode line 4
		// probably really inefficient, come back to this later
		Arrays.sort(samples);
		int[] subsamples = new int[samples.length / (int)Math.log(samples.length)];
		for (int i = 0; i < subsamples.length; i++) {
			subsamples[i] = samples[i * (int)Math.log(samples.length)];
		}
		HashMap<Integer, Integer> count = new HashMap<Integer, Integer>();
		for (int i = 0; i < subsamples.length; i++) {
			if (count.containsKey(i)) count.put(i, count.get(i) + 1);
		}
		ArrayList<Integer> multSubSamples = new ArrayList<Integer>(); // S' in pseudocode
		for (Integer i : count.keySet()) {
			if (count.get(i) > 1) multSubSamples.add(i);
		}
		
		// Heavy buckets (pseudocode lines 5-6)
		Bucket[] heavyKeys = new Bucket[multSubSamples.size()]; // h in pseudocode
		for (Integer i : multSubSamples) {
			heavyKeys[i] = new Bucket(i >> (Integer.SIZE - (d * DIGIT_SIZE)), i);
		}
		
		// Light buckets (pseudocode lines 7-8)
		Bucket[] lightKeys = new Bucket[((int)Math.pow(2, DIGIT_SIZE)) - 1]; // l in pseudocode
		for (int i = 0; i < (((int)Math.pow(2, DIGIT_SIZE)) - 1); i++) { // 0 to 2^γ-1
			lightKeys[i] = new Bucket(i, -1);
		}
		
		// Merge buckets (pseudocode line 9)
		Bucket[] buckets = new Bucket[heavyKeys.length + lightKeys.length];
		System.arraycopy(heavyKeys, 0, buckets, 0, heavyKeys.length);
		System.arraycopy(lightKeys, 0, buckets, heavyKeys.length, lightKeys.length);
		Arrays.sort(buckets, (Bucket a, Bucket b) -> {
			return a.msd == b.msd ? a.msd - b.msd : a.key - b.key;
		});
		
		// Assign bucket ids (pseudocode lines 10-14)
		HashMap<Integer, Integer> H = new HashMap<Integer, Integer>();
		HashMap<Integer, Integer> L = new HashMap<Integer, Integer>();
		for (int i = 0; i < buckets.length; i++) {
			buckets[i].id = i;
			if (buckets[i].key == -1) L.put(buckets[i].msd, i); // light key
			else H.put(buckets[i].key, i); // heavy key
		}
		
		// Sort buckets (counting sort) (pseudocode line 15, integer_sort.h line 313)
		HashMap<Integer, Integer> hevy = new HashMap<Integer, Integer>();
		HashMap<Integer, ArrayList<Integer>> lite = new HashMap<Integer, ArrayList<Integer>>();
		for (int i = 0; i < A.length; i++) {
			if (H.containsKey(A[i])) hevy.put(A[i], hevy.getOrDefault(A[i], 0) + 1); // heavy key
			else { // light key
				if (!lite.containsKey(A[i] >> (Integer.SIZE - (d * DIGIT_SIZE)))) lite.put(A[i] >> (Integer.SIZE - (d * DIGIT_SIZE)), new ArrayList<Integer>());
				lite.get(A[i] >> (Integer.SIZE - (d * DIGIT_SIZE))).add(A[i]);
			}
		}
		int k = 0;
		for (int i = 0; i < buckets.length; i++) {
			if (buckets[i].key == -1) { // light key
				buckets[i].start = k;
				buckets[i].size = lite.get(buckets[i].msd).size();
				for (int j : lite.get(buckets[i].msd)) {
					A[k] = j;
					k++;
				}
			} else { // heavy key
				buckets[i].start = k;
				buckets[i].size = hevy.get(buckets[i].key);
				for (int j = hevy.get(buckets[i].key); j > 0; j++) {
					A[k] = buckets[i].key;
					k++;
				}
			}
		}
		
		// Recursive sort (pseudocode line 16, integer_sort.h line 337)
		Runnable[] tasks = new Runnable[buckets.length];
		for (int i = 0; i < buckets.length; i++) {
			final int id = i;
			tasks[i] = new Runnable() {
				public void run() {
					System.arraycopy(sort(Arrays.copyOfRange(A, buckets[id].start, buckets[id].start + buckets[id].size), d - 1),
							0, A, buckets[id].start, buckets[id].size);
				}
			};
		}
		ParallelWork.forEach(tasks);
		
		// Dovetail merging (pseudocode lines 17-19, integer_sort.h line 376?)
		tasks = new Runnable[(int)Math.pow(2, DIGIT_SIZE)];
		for (int i = 0; i < (int)Math.pow(2, DIGIT_SIZE); i++) {
			final int msd = i;
			tasks[i] = new Runnable() {
				public void run() {
					ArrayList<Bucket> b = new ArrayList<Bucket>();
					for (int j = 0; j < buckets.length; j++) {
						if (buckets[j].msd == msd) b.add(buckets[j]);
					}
					if (!b.isEmpty()) {
						Bucket[] zone = new Bucket[b.size()];
						merge(A, b.toArray(zone));
					}
				}
			};
		}
		ParallelWork.forEach(tasks);
		
		return A;
	}
	
	// DTMerge algorithm (Algorithm 3 in paper)
	private static void merge(int[] A, Bucket... B) {
		// Get starting indices for heavy buckets when sorted (pseudocode line 1)
		int offset = 0;
		int[] p = new int[B.length]; // p[0] unused
		for (int i = 1; i < B.length; i++) {
			p[i] = Arrays.binarySearch(A, 0, B[0].size, B[i].key) + offset;
			offset += B[i].size;
		}
		
		int hKeys = 0;
		for (int i = 1; i < B.length; i++) hKeys += B[i].size;
		if (B[0].size <= hKeys) { // More heavy keys than light (pseudocode lines 2-12)
			// Copy light keys out and merge
			int[] T = Arrays.copyOfRange(A, 0, B[0].size);
			
			// Move heavy buckets into position (pseudocode lines 3-11)
			for (int i = 1; i < B.length; i++) { 
				if (B[i].start < p[i] + B[i].size || B[i].start + B[i].size > p[i]) { // Current and final positions overlap
					flip(A, B[i].start, B[i].start + B[i].size);
					flip(A, p[i], B[i].start + B[i].size);
				} else {
					Runnable[] tasks = new Runnable[B[i].size];
					for (int j = 0; j < tasks.length; j++) {
						final int idx = j;
						final int buk = i;
						tasks[j] = new Runnable() {
							public void run() {
								A[p[buk] + idx] = A[B[buk].start + idx];
							}
						};
					}
					ParallelWork.forEach(tasks);
				}
			}
			
			// Move light records into position (pseudocode line 12)
			int t = 0;
			int a = 0;
			for (int b = 1; b < p.length;) {
				if (a == p[b]) { // Skip sections where heavy buckets are
					a = p[b] + B[b].size;
					b++;
				}
				A[a] = T[t];
				t++;
				a++;
			}
			while (a < A.length) { // Section after the last heavy bucket
				A[a] = T[t];
				t++;
				a++;
			}
		} else { // More light keys than heavy (pseudocode line 13)
			// Copy heavy keys out and merge
			int[][] T = new int[B.length][]; // T[0] unused
			for (int i = 1; i < B.length; i++) T[i] = Arrays.copyOfRange(A, B[i].start, B[i].start + B[i].size); 
			
			// Move light records into position
			int curr = B[0].size - 1;
			int dest = A.length - 1;
			for (int b = B.length-1; b > 0;) {	// Start from end to avoid overwriting light records
				if (dest == p[b] + B[b].size - 1) {
					dest = p[b] - 1;
					b--;
				}
				A[dest] = A[curr];
				dest--;
				curr--;
			}
			
			// Move heavy records into position
			for (int i = 1; i < T.length; i++) {
				System.arraycopy(T[i], 0, A, p[i], B[i].size);
			}
		}
	}
	
	// Integer hashing method provided by ParlayLib
	// Used in sampling for DTSort
	// Does not produce the same value as the C++ version though due to lack
	//  of unsigned ints in Java
	private static long hash64(long u) {
		long v = u * 3935559000370003845l + 2691343689449507681l;
		v ^= v >> 21;
		v ^= v << 37;
		v ^= v >> 4;
		v *= 4768777513237032717l;
		v ^= v << 20;
		v ^= v >> 41;
		v ^= v << 5;
		return v;
	}
	
	// Log base 2 method provided by Parlaylib
	// Returns log base 2 rounded up
	private static int log2_up(int i) {
		int a = 0;
		int b = i - 1;
		while (b > 0) {
			b = b >> 1;
			a++;
		}
		return a;
	}
	
	// Flip the the elements from start (inclusive) to end (exclusive)
	// Assumes valid range indices
	private static void flip(int[] A, int start, int end) {
		int temp;
		for (int i = start, j = end - 1; i < j; i++, j--) {
			temp = A[i];
			A[i] = A[j];
			A[j] = temp;
		}
	}
	
	private static class Bucket {
		public int start;
		public int size;
		public int key;
		public int msd;
		public int id;
		
		public Bucket(int d, int k) {
			this.msd = d;
			this.key = k;
		}
	}
	
	/**
	 * Used for internal testing
	 */
	public static class Spy {
		/**
		 * Sort an integer array using a variant of MSD radix sort
		 * @param A integer array to be sorted
		 * @param d number of digits remaining to be sorted
		 * @return the sorted array
		 */
		public static int[] sort(int[] A, int d) {
			return DTSort.sort(A, d);
		}
		
		/**
		 * Merge sorted sequences
		 * @param A integer array being sorted
		 * @param B consecutive buckets to be merged
		 */
		public static void merge(int[] A, Bucket... B) {
			DTSort.merge(A, B);
		}
		
		/**
		 * Integer hashing method provided by ParlayLib
		 * @param u 64-bit integer to be hashed
		 */
		public static long hash64(long u) {
			return DTSort.hash64(u);
		}
	}
}
