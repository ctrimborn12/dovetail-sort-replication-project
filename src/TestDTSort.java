import junit.framework.TestCase;
import java.util.Arrays;
import java.util.Random;
import edu.uwm.cs351.dovetailsort.DTSort;


public class TestDTSort extends TestCase {

	protected void setUp() throws Exception {
		super.setUp();
	}

	//tests
	int[] Array01 = {9,8,7,6,5,4,3,2,1,0};
	int[] Array02 = {22,75,42,31,76,44,1,94,82,28,17,66,51};
	
	
	public void test00() {
		int[] array00 = {1,2,3};
		int[] copy00 = {1,2,3};
		DTSort.sort(array00);
		boolean isEqual = Arrays.equals(array00, copy00);
		assertEquals(isEqual, true);
		
	}
	
	public void test01() {
		int[] array01 = {99,2};
		DTSort.sort(array01);
		assertEquals(array01[0], 2);
	}
	
	public void test02() {
		int[] array02 = {8,3,7};
		DTSort.sort(array02);
		assertEquals(array02[1], 7);
	}

	public void test03() {
		int[] array03 = {5,4,3,2,1,0};
		int[] sorted03 = {0,1,2,3,4,5};
		DTSort.sort(array03);
		boolean isEqual = Arrays.equals(array03, sorted03);
		assertEquals(isEqual, true);
	}

	public void test04() {
		int[] array04 = {99,88,77,66,55};
		DTSort.sort(array04);
		assertEquals(array04[0], 55);
		assertEquals(array04[1], 66);
		assertEquals(array04[2], 77);
		assertEquals(array04[3], 88);
		assertEquals(array04[4], 99);
	}

	public void test05() {
		int[] copy = new int[Array02.length];
	    for (int i = 0; i < Array02.length; i++) {
	        copy[i] = Array02[i];
	    }
	    Arrays.sort(copy);
	    DTSort.sort(Array02);
	    
	    boolean isEqual = Arrays.equals(Array02, copy);
		assertEquals(isEqual, true);
	}
	
	public void test06(){
		int[] copy1 = new int[Array01.length];
	    for (int i = 0; i < Array01.length; i++) {
	        copy1[i] = Array01[i];
	    }
	    
	    DTSort.sort(Array02);
	    
	    boolean isEqual = Arrays.equals(Array02, copy1);
		assertEquals(isEqual, false);
	}
	
	public void test07(){
		int[] randomArray = new int[50];
        Random random = new Random();

        // Fill the array with random integers between 0 (inclusive) and 100 (exclusive)
        for (int i = 0; i < randomArray.length; i++) {
            randomArray[i] = random.nextInt(1000);
        }
        
        int[] copy2 = new int[randomArray.length];
	    for (int i = 0; i < randomArray.length; i++) {
	        copy2[i] = randomArray[i];
	    }
	    
	    DTSort.sort(randomArray);
	    Arrays.sort(copy2);
	    
	    boolean isEqual = Arrays.equals(randomArray, copy2);
		assertEquals(isEqual, true);  
	}
	
	public void test08() {
		int[] zeros = {0,0};
		DTSort.sort(zeros);
		assertEquals(zeros[0], 0);
		assertEquals(zeros[1], 0);
	}
	
	public void test09() {
		int[] empty = new int[0];
		DTSort.sort(empty);
		assertEquals(empty.length, 0);
	}
	
	public void test10() {
		int[] nullarray = null;
		DTSort.sort(nullarray);
		assertNull(nullarray);
	}
}
