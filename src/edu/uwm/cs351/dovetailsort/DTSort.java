package edu.uwm.cs351.dovetailsort;

import java.util.Arrays;
import edu.uwm.cs351.dovetailsort.ParallelWork.*;

/**
 * Java implementation of the DovetailSort algorithm described in 
 * https://doi.org/10.1145/3627535.3638483
 */
public class DTSort {
	
	private static final int INTEGER_SORT_BASE_CASE_SIZE = 1 << 14;	//TODO: experiment with this, feels unnecessarily massive
	
	/**
	 * Sort an integer array using a variant of MSD radix sort
	 * @param A integer array to be sorted
	 * @return the sorted array
	 */
	public static int[] sort(int[] A) {
		return sort(A, Integer.SIZE);
	}
	
	// DTSort algorithm (Algorithm 2 in paper)
	private static int[] sort(int[] A, int d) {
		//Base cases
		if (d == 0) return A;
		if (A.length < INTEGER_SORT_BASE_CASE_SIZE) {
			Arrays.sort(A);
			return A;
		}
		
		//Sampling (pseudocode line 3, integer_sort.h line 194)
		//TODO
		
		//Distributing (pseudocode line 15, integer_sort.h line 313)
		//TODO
		
		//Recursing (pseudocode line 16, integer_sort.h line 337)
		//TODO
		
		//Dovetail merging (pseudocode line 17, integer_sort.h line 376?)
		//TODO
		
		return null;
	}
	
	// DTMerge algorithm (Algorithm 3 in paper)
	private static void merge(int[] A, Bucket... B) {
		//TODO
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
		
	}
}
