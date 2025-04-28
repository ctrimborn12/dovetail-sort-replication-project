# CompSt 751 Group Project

## Name

Dove Tail Sort

## People

- Andrew Lin - @pineapplefish - lin62@uwm.edu
- Carson Trimborn - @ctrimborn12 - trimbor5@uwm.edu
- Eric Rizk - @Rizke-UWM - ericrizk@uwm.edu
- Sylvester Schulteis - @SylvesterSchul - schul487@uwm.edu


## Paper

https://dl-acm-org.ezproxy.lib.uwm.edu/doi/10.1145/3627535.3638483

### Scope

DoveTail Sort including four subjects:

1.	The base implementation (required): Implement the Dove Tail sort and the Dove Tail Merge. Andrew Lin
2.	Primary unit tests (required) pr random tests or a combination: Test for the implementation of the the sort and merge in the primary unit tests by creating arrays for the sort and merge. Random tests will include a generated array that will test the implementation of of the Dove Tail sort and Dove Tail Merge. Eric Rizk
3.	Efficiency tests (required for algorithm projects): Create new tests that will include the duplicate keys in order to efficiently sort throughout the array. Carson Trimborn
4.	Multi-threaded tests (required for concurrency projects with at least four participants): Test the algorithm in a multi-threaded context by implementing multiple sections of the array to be sorted at the same time. Sylvester Schulteis


### Artifacts found

https://github.com/ucrparlay/DovetailSort

## Plan

### Main classes

<!--- What classes will you implement to demonstrate the technique of the paper? -->

- DTSort
	- Contains the public sorting method using DovetailSort 
	- Private recursive DTSort and DTMerge methods as specified in the paper
	- Minor private helper methods

### Helper classes

<!--- Are there any helpers you need to implement?
These can be from other open source projects, as long as you credit them -->

- Sylvester: I worked on the implementation of ParallelWork. This class will contain a nested class forEach that will create and start the threads that are required within the recursion and DTMerge sections of the psuedocode.

- Bucket
	- Stores location, key, and msd information for use by DTSort and DTMerge
	- Stores indices of primary array instead of maintaining its own copy

### Test Suites

<!--- Provide a section for each test suite that is planned and a paragraph describing what it will do. -->

#### Functionality testing

#### Efficiency testing

#### Multi-threaded testing


## Status

### Milestone #3 (2025/3/2)

- Survey of existing code
    - Found existing implementations of radix sort 
        - Parallel implementations appear limited to LSD radix sort and languages other than Java 
    - Paper code available but will need to be adapted from C++ 
- Implementation started for ParallelWork

### Milestone #4 (2025/3/30)

- Started implementation on DTSort
	- Passes base case tests
	- Started implementation on "Sampling" section (Pseudocode lines 3-14)
- Testing class stubs

- Added enumerations of sequential, reverse, and compound to ParallelWork.java.
	- Added the rotate boolean variable into the method to navigate through the enumerations.
	- Helper methods for each enumeration to utilize.
- Started the TestParallel to make sure that the running in parallel is working.
	- Created 4 threads to run and make sure it is less than tasks * sleep when set to PARALLEL.
	- Confirm at least four of the tasks are being processed at the same time.
- Began implementing TestEfficiency to ensure that the sorting runs in a reasonable time
	- Created 2 tests that generate large lists that contain duplicate key
	
### Milestone #5 (2025/4/13)

 - Initial DTSort and DTMerge implementations complete
	- Needs testing
	
 - Added more JUnit tests for TestParallel.java for all four ways to handle the threads
	- Thought of more cases for an empty list of tasks, an exception thrown within one task will not cause a problem within the other threads, and make sure the forEach will call the appropriate emuneration for the next mode.

- Added more efficiency tests for nearly sorted array and reverse order array	

### Milestone #6 (2025/4/27)

 - DTSort and DTMerge bug fixes
 - Updated counting sort implementation to be "stable"
	- Not really helpful in this case, but potentially useful if updated for int keys attached to something else
 - Added efficiency test for reverse order with duplicates and fixed test03
 - Added one more test on TestParallel to compare the execution time between the four modes.
	
