import junit.framework.TestCase;
import edu.uwm.cs351.dovetailsort.DTSort;
import java.util.Arrays;

public class TestInternals extends TestCase {
	//private DTSort.Spy spy;

	protected void setUp() throws Exception {
		//spy = new DTSort.Spy();
	}

	private int[] a1 = {};
	private int[] a2 = {1, 2, 3};
	private int[] a3 = {3, 1, 2};
	private int[] a4 = {1, 1, 1};
	private int[] a5 = {0, 3, -3};
	
	// Base case tests
	
	public void testA1() {
		int[] a = Arrays.copyOf(a3, a3.length);
		int[] b = DTSort.Spy.sort(a, 0);
		int[] c = Arrays.copyOf(a5, a5.length);
		assertEquals(a, b);
		assertNotSame(b, c);
	}
	
	public void testA2() {
		int[] a = Arrays.copyOf(a3, a3.length);
		int[] b = DTSort.Spy.sort(a, Integer.SIZE);
		int[] c = Arrays.copyOf(a2, a2.length);
		assertTrue(Arrays.equals(b, c));
		
		int[] d = Arrays.copyOf(a1, a1.length);
		int[] e = DTSort.Spy.sort(d, Integer.SIZE);
		assertTrue(Arrays.equals(d, e));
	}
	
	// hash64 tests
	// Note: C++ version produces:
	// 42 -> 14558803520972736065
	// 117 -> 9160925386179017608
	// 865468 -> 13698859393726546679
	
	public void testB1() {
		assertEquals(DTSort.Spy.hash64(42), DTSort.Spy.hash64(42));
		assertEquals(DTSort.Spy.hash64(117), DTSort.Spy.hash64(117));
		assertEquals(DTSort.Spy.hash64(865468), DTSort.Spy.hash64(865468));
	}
	
	public void testB2() {
		assertFalse(DTSort.Spy.hash64(42) == DTSort.Spy.hash64(117));
		assertFalse(DTSort.Spy.hash64(117) == DTSort.Spy.hash64(865468));
		assertFalse(DTSort.Spy.hash64(865468) == DTSort.Spy.hash64(42));
	}

}
