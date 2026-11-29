package Study.DataStructure.Practice;

import Study.DataStructure.Practice.TestCodes._1_DynamicArrayTestCode;
import Study.DataStructure.Practice.TestCodes._2_SinglyLinkedListTestCode;
import Study.DataStructure.Practice.TestCodes._3_DoublyLinkedListTestCode;
import Study.DataStructure.Practice.TestCodes._4_1_ArrayBasedStackTestCode;
import Study.DataStructure.Practice.TestCodes._4_2_LinkedListBasedStackTestCode;
import Study.DataStructure.Practice.TestCodes._5_1_LinkedListBasedLineaerQueueTestCode;
import Study.DataStructure.Practice.TestCodes._5_2_DynamicArrayBasedLineaerQueueTestQueue;
import Study.DataStructure.Practice.TestCodes._5_3_DynamicArrayBasedCircularQueueTestCode;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

// Practice 에서 구현 연습에 사용되는 테스트 코드 
public class DataStructureTestCodes {

  public static void main(String[] args) throws IOException {

    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

    System.out.println("==========================================================");
    System.out.println("1: DynamicArray, 2: Singly LinkedList, 3: Doubly LinkedList, 4: Array Based Stack\n"
        + "5: LinkedList Based Stack, 6: Dynamic Array Based Linear Queue, 7: Dynamic Array Based Circular Queue");
    System.out.println("==========================================================");

    switch (br.readLine()) {
      case "1" -> _1_DynamicArrayTestCode.main(null);

      case "2" -> _2_SinglyLinkedListTestCode.main(null);

      case "3" -> _3_DoublyLinkedListTestCode.main(null);

      case "4" -> _4_1_ArrayBasedStackTestCode.main(null);

      case "5" -> _4_2_LinkedListBasedStackTestCode.main(null);

      case "6" -> _5_1_LinkedListBasedLineaerQueueTestCode.main(null);

      case "7" -> _5_2_DynamicArrayBasedLineaerQueueTestQueue.main(null);

      case "8" -> _5_3_DynamicArrayBasedCircularQueueTestCode.main(null);

      default -> main(null);
    }
  }
}