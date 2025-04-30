import junit.framework.TestCase;
import java.util.Random;
import edu.uwm.cs351.dovetailsort.DTSort;
import java.util.Arrays;



public class TestEfficiency extends TestCase {

    private Random r;

    @Override //implementation
    protected void setUp() throws Exception {
    	r = new Random();
    	super.setUp();
    }
    
    private static final int MAX_LENGTH = 1 << 20; // Over 1 million elements
    private static final int KEY_RANGE = 1 << 16;  // Limited key range to introduce duplicates
    
    
    public void test01() {
    	int[] array = new int[MAX_LENGTH];
    	// Generate an array with duplicate keys
    	for (int i = 0; i < MAX_LENGTH; i++) {
    		int key = r.nextInt(KEY_RANGE); // Randomly generated keys within a smaller range than length of array
    		array[i] = key;
    	}
    	
    	int[] copy = array.clone();
    	long start = System.currentTimeMillis();
    	Arrays.sort(copy);
    	long end = System.currentTimeMillis();
    	
    	long startDT = System.currentTimeMillis();
        int[] sortedArray = DTSort.sort(array);
        long endDT = System.currentTimeMillis();
        
        long time = end - start;
        long timeDT = endDT - startDT;
        
        System.out.println("Arrays library sort time: " + time + "ms" +  "   " + "DoveTail sort time: " + timeDT + "ms");
        
        for (int i = 0; i < array.length - 1; i++) {
           	assertTrue("DT sorted array is not sorted", array[i] <= array[i + 1]);
           	assertTrue("Java library sorted array is not sorted", copy[i] <= copy[i + 1]);
        }     
    }
    
    
    public void test02() {
    	// Test sorting a large array with a lot of duplicate keys
    	int[] array = new int[MAX_LENGTH];
    	for (int i = 0; i < MAX_LENGTH; i++) {
    		int key = r.nextInt(KEY_RANGE / 20);
    		array[i] = key;
    	}
    	
    	
    	int[] copy = array.clone();
    	long start = System.currentTimeMillis();
    	Arrays.sort(copy);
    	long end = System.currentTimeMillis();
    	
    	long startDT = System.currentTimeMillis();
        int[] sortedArray = DTSort.sort(array);
        long endDT = System.currentTimeMillis();
        
        long time = end - start;
        long timeDT = endDT - startDT;
        
        System.out.println("Arrays library sort time: " + time + "ms" +  "   " + "DoveTail sort time: " + timeDT + "ms");
        
        for (int i = 0; i < array.length - 1; i++) {
           	assertTrue("DT sorted array is not sorted", array[i] <= array[i + 1]);
           	assertTrue("Java library sorted array is not sorted", copy[i] <= copy[i + 1]);
        } 
    }

    
	public void test03() {
		// Test array that is nearly sorted with lots of duplicates
		int[] array = new int[MAX_LENGTH];
		for (int i = 0; i < MAX_LENGTH; i++) {
			array[i] = i % (KEY_RANGE / 20);
		}
		int numSwaps = MAX_LENGTH / 100;
		
		for(int i = 0; i < numSwaps; i++) {
			int firstSwap = r.nextInt(MAX_LENGTH);
			int nextSwap = r.nextInt(MAX_LENGTH);
			int temp = array[firstSwap];
			array[firstSwap] = array[nextSwap];
			array[nextSwap] = temp;
		}
		
		int[] copy = array.clone();
    	long start = System.currentTimeMillis();
    	Arrays.sort(copy);
    	long end = System.currentTimeMillis();
    	
    	long startDT = System.currentTimeMillis();
        int[] sortedArray = DTSort.sort(array);
        long endDT = System.currentTimeMillis();
        
        long time = end - start;
        long timeDT = endDT - startDT;
        
        System.out.println("Arrays library sort time: " + time + "ms" +  "   " + "DoveTail sort time: " + timeDT + "ms");
        
        for (int i = 0; i < array.length - 1; i++) {
           	assertTrue("DT sorted array is not sorted", array[i] <= array[i + 1]);
           	assertTrue("Java library sorted array is not sorted", copy[i] <= copy[i + 1]);
        } 
        
      }
	
	
	public void test04() {
		// Test an array thats in reverse order
		int[] array = new int[MAX_LENGTH];
		for (int i = 0; i < MAX_LENGTH; i++) {
			array[i] = MAX_LENGTH - i;
		}
		int[] copy = array.clone();
    	long start = System.currentTimeMillis();
    	Arrays.sort(copy);
    	long end = System.currentTimeMillis();
    	
    	long startDT = System.currentTimeMillis();
    	int[] sortedArray = DTSort.sort(array);
        long endDT = System.currentTimeMillis();
        
        long time = end - start;
        long timeDT = endDT - startDT;
        
        System.out.println("Arrays library sort time: " + time + "ms" +  "   " + "DoveTail sort time: " + timeDT + "ms");
        
        for (int i = 0; i < array.length - 1; i++) {
           	assertTrue("DT sorted array is not sorted", array[i] <= array[i + 1]);
           	assertTrue("Java library sorted array is not sorted", copy[i] <= copy[i + 1]);
        } 
	}
	
	
	public void test05() {
		// Test an array that is in reverse order with duplicates
		int[] array = new int[MAX_LENGTH];
		for (int i = 0; i < MAX_LENGTH; i++) {
			array[i] = (MAX_LENGTH - i) % KEY_RANGE;
		}
		
		int[] copy = array.clone();
    	long start = System.currentTimeMillis();
    	Arrays.sort(copy);
    	long end = System.currentTimeMillis();
    	
    	long startDT = System.currentTimeMillis();
        int[] sortedArray = DTSort.sort(array);
        long endDT = System.currentTimeMillis();
        
        long time = end - start;
        long timeDT = endDT - startDT;
        
        System.out.println("Arrays library sort time: " + time + "ms" +  "   " + "DoveTail sort time: " + timeDT + "ms");
        
        for (int i = 0; i < array.length - 1; i++) {
           	assertTrue("DT sorted array is not sorted", array[i] <= array[i + 1]);
           	assertTrue("Java library sorted array is not sorted", copy[i] <= copy[i + 1]);
        } 
	}
}
