package Study.DataStructure.Code;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/*
- Heap: 부모-자식 간 순서만 보장하는 완전 이진 트리 (전체 정렬은 보장 안 함)
  - BST와의 차이
    -> BST: 왼쪽 서브트리 < 노드 < 오른쪽 서브트리 (전체 순서 보장) -> 탐색 O(log n) 최적화
    -> Heap: 부모가 자식보다 크거나(Max) 작음(Min), 형제 간 순서는 무관
       -> 최댓값/최솟값 반복 추출에 최적화
    -> Heap은 항상 완전 이진 트리 (구조가 절대 불균형해지지 않음), BST는 편향 가능
    -> Heap에서 특정 값 탐색은 O(n) (형제 간 순서가 없어 전체를 검사해야 함)

- 완전 이진 트리 + 배열 표현
  -> 완전 이진 트리(마지막 레벨만 왼쪽부터 채워짐, 빈 구멍 없음)라는 성질 덕분에
     포인터(left/right) 없이 배열 인덱스 연산만으로 부모-자식 관계 표현 가능
  -> parent = (i-1)/2, left = 2i+1, right = 2i+2
  -> BST처럼 Node 객체 + 좌우 포인터 불필요 -> 메모리 효율 + 캐시 친화적

- insert(e) & siftUp
  -> 배열 맨 끝에 추가 후, 부모와 비교하며 Heap 조건 위반 시 swap하며 위로 이동
  -> 위로 올라가는 거리 = 트리 높이 이내 -> O(log n)
  -> maxHeap: 자식이 부모보다 크면 위반 / minHeap: 자식이 부모보다 작으면 위반

- remove() & removeAt(index) & siftDown
  -> remove(): 루트(배열[0])를 제거하기 위해 removeAt(0)을 호출하고 제거된 원소 반환
  -> removeAt(index):
     1. 삭제할 원소를 저장
     2. 배열의 마지막 원소를 제거
     3. 마지막 원소가 삭제 대상 위치였다면 재배치 없이 종료
     4. 아니라면 마지막 원소를 삭제 위치에 배치한 뒤 힙 재구성
  -> 맨 끝 원소를 사용하는 이유
     --> 중간 원소를 제거하면 완전 이진 트리 구조에 빈 구멍이 생겨 배열 인덱스 공식이 깨짐
     --> 맨 끝 원소는 제거해도 구조가 깨지지 않으므로 해당 원소를 옮겨서 재조정
  -> 재배치된 원소는 부모와 한 번 비교하여 siftUp 또는 siftDown 중 하나만 수행
     --> 부모 방향 위반과 자식 방향 위반이 동시에 발생할 수 없기 때문
  -> index가 0인 경우 부모 인덱스 계산 결과도 0이므로 자기 자신과 비교하게 되고,
     --> siftUp은 수행되지 않아 siftDown으로 재구성
  -> 이동 거리는 트리 높이 이내 -> O(log n)

- removeValue(E e): 값으로 삭제
  -> incomingDataCheck()로 null 입력 방지
  -> arr.indexOf(e)로 삭제할 원소의 인덱스를 탐색 -> O(n)
  -> 찾지 못하면 false 반환
  -> 찾으면 removeAt(index)를 재사용하고 true 반환
  -> 탐색 자체가 O(n)이므로 전체 시간복잡도도 O(n)
     (힙 구조에서는 특정 값의 위치를 빠르게 찾을 수 없다는 근본적인 한계)

- contains(E data): 값 존재 여부 확인
  -> incomingDataCheck()로 null 입력 방지
  -> ArrayList.contains()를 사용하여 값 존재 여부 확인
  -> 내부적으로 선형 탐색을 수행하므로 O(n)

- peek(): 루트 확인
  -> emptyCheck()로 빈 힙인지 검사
  -> arr.getFirst()로 루트 원소를 제거하지 않고 반환
  -> 배열의 첫 번째 원소 접근이므로 O(1)

- buildHeap(array): 배열을 한 번에 힙으로 구성 (Heap Sort의 첫 단계와 동일)
  -> insert()를 n번 반복 -> O(n log n)
  -> buildHeap(): (n/2)-1 (마지막 non-leaf 노드)부터 0까지 역순으로
     각 인덱스에 siftDown 호출 -> O(n)
  -> 리프 노드는 애초에 건드릴 필요 없이 시작 (리프가 전체 노드의 절반)
  -> 대부분의 노드가 트리 아래쪽(얕은 높이)에 몰려있어 siftDown이 실제로 이동하는 거리가
     짧은 노드가 압도적으로 많음
  -> 레벨별 (노드 수 × 최대 이동 높이)의 합이 등비급수로 수렴해 O(n)
  -> 생성자(Heap(ArrayList, HeapType))에서 private buildHeap() 호출
     -> 배열을 전달하여 생성과 동시에 힙 구성 가능
  -> 외부 ArrayList를 그대로 사용하지 않고 새로운 내부 ArrayList에 원소를 하나씩 복사
     -> 외부 배열을 수정해도 Heap 내부 데이터가 변경되지 않는 방어적 복사(defensive copy)
  -> 복사 과정에서 각 원소의 null 여부 검사
     -> 배열 자체가 null이면 빈 힙으로 구성
     -> 배열 안에 null 원소가 있으면 IllegalArgumentException 발생

- 설계 및 입력 검증
  -> HeapType이 null이면 IllegalArgumentException (fail-fast)
     -> MAX/MIN 모두 의미 있는 선택이므로 임의의 기본값을 지정하지 않음
  -> insert(), contains(), removeValue(), buildHeap()의 개별 원소 입력에
     null이 전달되면 IllegalArgumentException
  -> remove(), peek()에서 빈 힙에 접근하면 emptyCheck()를 통해 NoSuchElementException
  -> buildHeap()은 private이며 생성자 내부에서만 호출하도록 제한

- 활용
  -> 우선순위 큐(Priority Queue)의 표준 구현체 (Java PriorityQueue가 이 구조 사용)
  -> Heap Sort (buildHeap으로 O(n) 힙 구성 후 remove()를 n번 반복하며 정렬)
  -> 그래프 알고리즘(Dijkstra 등)에서 다음으로 처리할 최소 비용 노드를 꺼낼 때 사용

- 시간복잡도
  -> peek(): O(1)
  -> contains(E): O(n)
  -> insert(E): O(log n)
  -> remove(): O(log n)
  -> removeAt(int): O(log n)
  -> removeValue(E): O(n)
  -> buildHeap(ArrayList): O(n)
*/

public class _6_Heap {

  static class Heap<E extends Comparable<E>> {

    enum HeapType {MAX, MIN}

    private ArrayList<E> arr = new ArrayList<>();
    private final HeapType type;

    public Heap(HeapType type) {
      if (type == null) {
        throw new IllegalArgumentException("Heap 생성 시 Heap Type 지정 필요");
      }
      this.type = type;
    }

    // 초기에 생성 된 heap에 insert()를 계속해서 값을 넣으면 insert() 호출 마다 O(log n) => 총 O(n log n)
    // 대신 초기 생성 시 이미 삽입 된 배열을 받아 Build Heap을 하면 O(n)이 가능
    // Heap Sort에서 정렬 안 된 배열을 힙으로 바꾸는 첫 단계도 이 단계
    public Heap(ArrayList<E> arr, HeapType type) {
      this(type);
      buildHeap(arr);
    }

    public int size() {return this.arr.size();}

    public boolean isEmpty() {return arr.isEmpty();}

    public boolean contains(E data) {
      incomingDataCheck(data);
      return arr.contains(data);
    }

    private void buildHeap(ArrayList<E> newArr) {
      arr = new ArrayList<>();

      // 기존 arr에 있을 수 있는 null 방어
      if (newArr != null) {
        for (E data : newArr) {
          incomingDataCheck(data);
          arr.add(data);
        }
      }

      for (int i = (size() / 2) - 1; i >= 0; i--) {siftDown(i);}
    }

    // heap sort와 다르게 맨 뒤에 삽입 후 부모와 값 비교하며 힙 구성
    public void insert(E e) {
      incomingDataCheck(e);

      arr.add(e);

      siftUp(size() - 1);
    }

    // poll() 역할 (루트 제거)
    public E remove() {
      emptyCheck();
      return removeAt(0);
    }

    public boolean removeValue(E e) {
      incomingDataCheck(e);

      int index = arr.indexOf(e);
      if (index == -1) {return false;}

      removeAt(index);
      return true;
    }

    private E removeAt(int index) {
      E removedData = arr.get(index);
      E lastData = arr.removeLast();

      if (index == size()) {return removedData;}

      arr.set(index, lastData);

      int parentIdx = (index - 1) / 2;

      // // 비교 과정
      // if (HeapType.MAX.equals(type)) {
      //   // maxHeap, 현재 값이 부모보다 크면 Heap 조건 위반 -> siftUp
      //   if (arr.get(i).compareTo(arr.get(parentIdx)) > 0) {
      //     siftUp(i);
      //   } else {
      //     // 위로 올라갈 필요가 없으면 아래쪽 확인
      //     siftDown(i);
      //   }
      // } else {
      //   // minHeap, 현재 값이 부모보다 작으면 Heap 조건 위반
      //   // 위로 올라가야 함
      //   if (arr.get(i).compareTo(arr.get(parentIdx)) < 0) {
      //     siftUp(i);
      //   } else {
      //     // 위로 올라갈 필요가 없으면 아래쪽 확인
      //     siftDown(i);
      //   }
      // }

      // 간소화, siftUp & siftDown 을 조건없이 호출해도
      // 재구성이 필요 없는 경우 바로 멈추기 때문에 문제는 없으나 분기 표기
      if (higherPriority(index, parentIdx)) {
        siftUp(index);
      } else {
        siftDown(index);
      }

      return removedData;
    }

    public E peek() {
      emptyCheck();
      return arr.getFirst();
    }

    // 배열 끝 부터 추가 & 부모와 비교하며 규칙 위반 시 위로 교환(swap) 반복
    // maxHeap은 자식이 부모보다 작은 경우, minHeap 은 반대
    private void siftUp(int childIdx) {
      while (childIdx > 0) {
        int parentIdx = (childIdx - 1) / 2;

        // // 자식이 작음 = maxHeap 구조 만족
        // // 비교 과정
        // if (HeapType.MAX.equals(type)) {
        //   if (arr.get(childIdx).compareTo(arr.get(parentIdx)) <= 0) {break;}
        // } else {
        //   // 자식이 큼 = minHeap 구조 만족
        //   if (arr.get(childIdx).compareTo(arr.get(parentIdx)) >= 0) {break;}
        // }

        // 간소화
        if (!higherPriority(childIdx, parentIdx)) {break;}

        swap(childIdx, parentIdx);
        childIdx = parentIdx;
      }
    }

    // heapify (sift down), siftUp의 반대진행
    private void siftDown(int i) {
      int parent = i;
      int size = size();

      while (true) {
        int left = 2 * parent + 1;
        int right = 2 * parent + 2;

        // 왼쪽도 없으면 종료, 완전 이진 트리로 오른쪽 존재 불가
        if (left >= size) {break;}

        // // maxHeap 경우 부모가 크거나 같아야함
        // // 비교 과정
        // if (HeapType.MAX.equals(type)) {
        //   if (right < size && arr.get(right).compareTo(arr.get(compare)) > 0) {
        //     compare = right;
        //   }
        //
        //   if (arr.get(compare).compareTo(arr.get(parent)) <= 0) {
        //     break;
        //   }
        // } else {
        //   // minHeap
        //   if (right < size && arr.get(right).compareTo(arr.get(compare)) < 0) {
        //     compare = right;
        //   }
        //
        //   if (arr.get(compare).compareTo(arr.get(parent)) >= 0) {
        //     break;
        //   }
        // }

        // swap 할 타겟
        int target = left;

        // 간소화
        if (right < size && higherPriority(right, left)) {
          target = right;
        }

        if (!higherPriority(target, parent)) {break;}

        swap(parent, target);
        parent = target;
      }
    }

    private void swap(int i, int j) {
      E temp = arr.get(i);
      arr.set(i, arr.get(j));
      arr.set(j, temp);
    }

    // a 가 b 보다 루트에 가까워야 하는가 비교
    private boolean higherPriority(int index1, int index2) {
      E a = arr.get(index1);
      E b = arr.get(index2);

      return type == HeapType.MAX
          ? a.compareTo(b) > 0
          : a.compareTo(b) < 0;
    }

    private void incomingDataCheck(E data) {
      if (data == null) {
        throw new IllegalArgumentException("데이터가 Null");
      }
    }

    private void emptyCheck() {
      if (isEmpty()) {throw new NoSuchElementException("빈 Heap");}
    }

    public void printHeap() {
      emptyCheck();

      System.out.println(arr.getFirst());
      printHeap(0, "");

      System.out.println("==========================================================");
    }

    private void printHeap(int index, String prefix) {

      int left = index * 2 + 1;
      int right = index * 2 + 2;

      boolean hasLeft = left < size();
      boolean hasRight = right < size();

      if (hasLeft) {
        System.out.println(prefix + (hasRight ? "├─ L: " : "└─ L: ") + arr.get(left));

        printHeap(left, prefix + (hasRight ? "│   " : "    "));
      }

      if (hasRight) {
        System.out.println(prefix + "└─ R: " + arr.get(right));

        printHeap(right, prefix + "    ");
      }
    }
  }

  public static void main(String[] args) {

    ArrayList<Integer> maxHeapArray = new ArrayList<>();

    for (int i = 1; i < 36; i += 4) {maxHeapArray.add(i);}
    Heap<Integer> heap = new Heap<>(maxHeapArray, Heap.HeapType.MAX);
    heap.printHeap();

    heap.remove();
    heap.printHeap();

    ArrayList<Integer> minHeapArray = new ArrayList<>();
    for (int i = 1; i < 36; i += 4) {minHeapArray.add(i);}

    Heap<Integer> minHeap = new Heap<>(minHeapArray, Heap.HeapType.MIN);

    minHeap.printHeap();

    minHeap.remove();
    minHeap.printHeap();
  }
}