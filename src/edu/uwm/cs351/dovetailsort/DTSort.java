package edu.uwm.cs351.dovetailsort;

import edu.uwm.cs351.dovetailsort.ParallelWork.*;

/**
 * Java implementation of the DovetailSort algorithm described in 
 * https://doi.org/10.1145/3627535.3638483
 */
public class DTSort {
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
		return null;
	}
	
	// DTMerge algorithm (Algorithm 3 in paper)
	private void merge(int[] A, Bucket... B) {
		
	}
	
	/**
	 * Used for internal testing
	 */
	public static class Spy {
		
	}
}
