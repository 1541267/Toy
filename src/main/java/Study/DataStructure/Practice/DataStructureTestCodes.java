package Study.DataStructure.Practice;

import Study.DataStructure.Practice.TestCodes._1_DynamicArrayTestCode;
import Study.DataStructure.Practice.TestCodes._2_SinglyLinkedListTestCode;
import Study.DataStructure.Practice.TestCodes._3_DoublyLinkedListTestCode;
import Study.DataStructure.Practice.TestCodes._4_1_ArrayBasedStackTestCode;
import Study.DataStructure.Practice.TestCodes._4_2_LinkedListBasedStackTestCode;
import Study.DataStructure.Practice.TestCodes._5_1_LinkedListBasedLinearQueueTestCode;
import Study.DataStructure.Practice.TestCodes._5_2_DynamicArrayBasedLinearQueueTestCode;
import Study.DataStructure.Practice.TestCodes._5_3_DynamicArrayBasedCircularQueueTestCode;
import Study.DataStructure.Practice.TestCodes._6_HeapTestCode;
import Study.DataStructure.Practice.TestCodes._7_ChainingHashMapTestCode;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

// Practice 에서 구현 연습에 사용되는 테스트 코드 
public class DataStructureTestCodes {

  public static void main(String[] args) throws IOException {

    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

    System.out.println("""
         ==========================================================
         Base
          \s
         - Array
         1: DynamicArray
          \s
         - LinkedList
         2: Singly, 3: Doubly
          \s
         - Stack
         4: Array Based, 5: LinkedList Based
          \s
         - Queue
         6: LinkedList Based Linear, 7: Dynamic Array Based Linear, 8: Dynamic Array Based Circular
          \s
         9: Heap (MAX & MIN)
          \s
         10: Chaining HashMap
          \s
         Tier 1
          \s
         Tier 2
          \s
         Tier 3
          \s
         ==========================================================
        """);

    switch (br.readLine()) {
      case "1" -> _1_DynamicArrayTestCode.main(null);

      case "2" -> _2_SinglyLinkedListTestCode.main(null);

      case "3" -> _3_DoublyLinkedListTestCode.main(null);

      case "4" -> _4_1_ArrayBasedStackTestCode.main(null);

      case "5" -> _4_2_LinkedListBasedStackTestCode.main(null);

      case "6" -> _5_1_LinkedListBasedLinearQueueTestCode.main(null);

      case "7" -> _5_2_DynamicArrayBasedLinearQueueTestCode.main(null);

      case "8" -> _5_3_DynamicArrayBasedCircularQueueTestCode.main(null);

      case "9" -> _6_HeapTestCode.main(null);

      case "10" -> _7_ChainingHashMapTestCode.main(null);

      default -> main(null);
    }
  }
}