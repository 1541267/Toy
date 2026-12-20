package Study.Algorithm.Sort.Code.ComparisonSort;

// 퀵(피벗)정렬: 분할 정복(Divide And Conquer) : 문제를 작은 2개의 문제로 분리 하고 각각 해결
// 불안정 정렬, 다른 원소와의 비교만으로 정렬을 수행, Merge와 달리 배열을 비균등하게 분할
// 하나의 값을 피벗(기준)으로 잡고 피벗보다 왼쪽은 작은 배열, 오른쪽은 큰 배열로 분열(Divide), 재귀적으로 반복
//  -> 이 과정이 partition 과정 (피벗 기준 재배치 & 분할)
// 재귀 호출이 진행될 때마다 하나의 원소는 위치가 정해짐
// 3-way 에서는 재귀 한 번에 "피벗과 같은 값 전부"의 위치가 한꺼번에 확정됨

// 피봇 값을 기준으로 오른쪽에선 작은 값 찾고 킵, 왼쪽에선 큰 값을 찾고 두 값을 스왑
// 이 과정을 반복, 위의 인덱스가 교차하는 (해당 피봇에서 더 바꿀 값이 없으면) 해당 인덱스와 피봇을 스왑, 위 과정 반복

// 개선: 피벗 값이 Min | Max으로 지정되어 파티션이 나누어지지 않았을때 O(n^2) == 정렬하고자 하는 배열이 오름차 | 내림차 정렬 되어 있을 떄 O(n^2)
// 이 때 배열에서 가장 앞에 있는 값과 중간값을 교환해 준다면 확률적으로 시간 복잡도 O(n log2 n)으로 개선 == 최악의 시간 복잡도가 O(n log2 n)이 되는건 아님

// 해결?: Random 피벗이나 중간값 피벗으로 해결 가능 (완전히 줄일 순 없음 O(n log n)에 가깝게), 왼쪽|오른쪽 피벗보다 항상 Random | 중간값이 더 성능이 좋음
// -> 중간값은 이미 or 거의 정렬 or 역정렬 된 상황에서 매우 강함
// 단, 중간값(median-of-3)은 의도적으로 만든 입력(median-of-3 killer)에는 뚫릴 수 있음
// -> 방어가 목적이면 Random 피벗이 더 확실, 공부|일반 입력에서는 중간값도 충분
// -> Random 은 nextInt() 호출 비용이 있고 실행마다 성능이 달라짐

// medianOfThree + 2-way partition(arr[j] > pivot, arr[i] <= pivot) 버전의 문제점
// 1. 이 버전은 "피벗 선택"만 개선한 것이고, 중복 값 문제는 해결하지 못함
//    -> medianOfThree 는 정렬|역정렬 입력(피벗이 한쪽으로 치우치는 경우)만 막아줌
// 2. 피벗과 같은 값이 전부 한쪽(왼쪽, 피벗 이하)으로 쏠림
//    -> 전부 같은 값 | 값의 종류가 적은 입력이면 매번 구간이 1칸씩만 줄어듦
//    -> 시간 O(n^2), 재귀 깊이 O(n) 이라 StackOverflowError 위험
//    -> 백준 'K번째 수'(N=5,000,000)에서 실제로 시간초과가 난 원인
// 3. 피벗과 같은 값도 매번 다시 파티션에 참여함 (이미 위치가 정해졌는데도 재탐색)

// 3-way partition (Dutch National Flag) : 작은 값 | 같은 값 | 큰 값 세 구간으로 분할
// lt, i, gt 세 포인터로 한 번 훑음, 결과: [left, lt-1] < pivot, [lt, gt] == pivot, [gt+1, right] > pivot
// arr[i] < pivot : swap(lt++, i++)
// arr[i] > pivot : swap(i, gt--)  -> 바꿔 온 값은 아직 검사 전이라 i 는 증가시키지 않음 (가장 많이 틀리는 부분)
// arr[i] == pivot: i++
// 퀵정렬: quickSort(left, lt-1), quickSort(gt+1, right) -> 같은 값 구간 [lt, gt] 은 이미 제자리라 재귀에서 제외
// 퀵셀렉트: k 가 [lt, gt] 안이면 바로 종료, 아니면 k 가 있는 쪽만 진행
// 피벗은 인덱스가 아닌 "값"으로 복사해 두고 사용 (파티션 중 배열이 바뀌어도 기준이 흔들리지 않음)
// -> 3-way 는 퀵셀렉트 전용이 아니라 퀵정렬에도 똑같이 사용, 파티션 이후의 처리(한쪽 vs 양쪽)만 다름
// 중복이 많으면 O(n) 에 가까워지고(전부 같은 값이면 한 번에 종료), 중복이 없는 랜덤 데이터에서는
// Hoare 2-way 보다 swap 이 많아 약간 느릴 수 있음 (arr[i] < pivot 일 때도 swap 하기 때문)

// 피벗 선택(median-of-3 | Random)과 3-way partition 은 대체가 아닌 보완 관계
// 각 기법이 막아주는 최악 케이스
// medianOfThree / Random 피벗: 정렬|역정렬 입력 등 피벗이 한쪽으로 치우치는 경우
// 3-way partition: 중복 값이 많은 경우
// -> 3-way 만 쓰고 피벗을 항상 arr[left] 로 잡으면 정렬된 입력에서 여전히 O(n^2)
// -> medianOfThree 만 쓰면 중복에서 무너짐
// -> 가장 안전한 조합: 피벗 선택(Random | median-of-3) + 3-way partition
// -> 우선순위를 굳이 매기면 중복에 의한 O(n^2) + StackOverflow 가 치명적이라 3-way 가 더 급함
// 3-way 에서는 피벗을 arr[left] 로 옮기는 swap 이 필요 없음
// -> 피벗 "값"만 복사해 두면 되므로 medianOfThree 는 값을 고르는 용도로만 사용 (예: 정렬된 left, mid, right 중 arr[mid] 값)

// 아래 코드 방식은 Hoare Parition (양방향 포인터)이고 Lomuto Parition 방식이 추가로 있음
// Lomuto 방식은 pivot 이 오른쪽에 고정, 포인터인 i 는 partition 도중 pivot 보다 작은 값이 끝나는 인덱스 위치
// 두 번째 포인터인 j 는 검사중인 인덱스 위치
// i = 0 j = 0 부터 검사, j++ 와 pivot 을 비교 후 pivot 보다 작으면 i++ & swap(i, j), 아니면 j++ 로 계속 비교
// j 가 pivot 앞까지 도달하면 swap(i, pivot) 하며 pivot은 위치 확정, 이후 재귀 호출로 분할 정복
// Lomuto 도 같은 값을 한쪽으로 몰아서 중복에 약함 (Hoare 는 같은 값에서 양쪽 포인터가 멈추게 짜면 균등 분산)
// 현재 아래 partition 은 Hoare 변형이지만 arr[j] > pivot, arr[i] <= pivot 이라 같은 값이 왼쪽으로 쏠림

// 시간 복잡도: Best = O(n log n), Avg = O(n log n), Worst = O(n^2)
// 3-way 는 중복이 많을수록 빨라지고(전부 같은 값이면 O(n)), 중복 때문에 생기는 O(n^2)을 막아줌
// 퀵셀렉트(K번째 탐색)는 Avg = O(n), Worst = O(n^2) (N + N/2 + N/4 ... ≈ 2N)
// 공간 복잡도: 주어진 배열 안에서 교환 == O(1), 재귀호출 비용으로 Avg = O(log n), Worst = O(n)
// 작은 쪽만 재귀, 큰 쪽은 반복문으로 처리하면 스택 깊이를 O(log n)으로 제한 가능
// 퀵셀렉트는 한쪽만 따라가므로 while 루프로 구현하면 스택 문제 자체가 없음
// 장점: 불필요한 데이터의 이동을 줄이고 먼 거리의 데이터를 교환, 한 번 결정되니 피벗들이 추 후 연산에서 제외, 시간 복잡도가 O(n log n)의 다른 알고리즘 보다 가장 빠릅
// 단점: 불안정 정렬, 정렬된 배열에 대해선 Quick Sort의 불균형 분할에 의해 오히려 더 많이 걸림
// 단점: 중복 값이 많으면 2-way 파티션은 불균형 분할(O(n^2)) -> 3-way 로 해결

// 평균적으로 가장 빠른 정렬 & CPU Cache 를 잘 활용해
// Primitive 배열 (메모리상에 데이터를 연속으로 저장하는 타입들, char, int ...),
// 메모리 여유, 불안정 정렬도 괜찮은 경우엔 Quick 을 가장 먼저 고려
// -> 주기억장치(RAM | ROM)에서 데이터를 가져올 때 필요한 데이터뿐만 아닌 주변 메모리(캐시 라인)까지 함께 Cache 에 저장
// -> Quick Sort는 배열이 연속된 인덱스에 주로 접근해 Cpu Cache 히트율이 높다
// -> Heap Sort는 배열을 이진 트리처럼 사용해 부모(0) -> 자식(1, 2) -> 손자(3, 4, 5, 6) 처럼
// -> 멀리 떨어진 인덱스를 반복 접근하기 떄문에 CPU Cache 히트율이 낮음

import Study.Algorithm.Sort.ArrGenerator;
import java.io.IOException;
import java.util.Arrays;

// 퀵(피벗) 정렬 개선
public class _1_4_Quick {

  static boolean isAllowPrint;

  public static void main(String[] args) throws IOException {

    ArrGenerator a = new ArrGenerator();
    int[] arr = a.initInteger();

    isAllowPrint = a.isAllowPrint();

    // int[] arr = {7, 4, 1, 2, 5, 3, 6};

    int left = 0;
    int right = arr.length - 1;
    System.out.println("Before = " + Arrays.toString(arr));
    System.out.println("==========================================================");
    long start = System.nanoTime();
    quickSort(arr, left, right);
    System.out.println("----------------------------------------------------------");
    System.out.println("result = " + Arrays.toString(arr));
    System.out.println("==========================================================");
    System.out.println("Quick Sort | " + (System.nanoTime() - start) / 1_000_000.0 + "ms");
    if (!a.isIntegerArrSorted(arr)) {System.out.println("정렬 안돼있음");}
  }

  // Random 피벗, 최악을 확률적으로 피하고 Random.nextInt() 호출 비용이 있음
  // 실행마다 성능 예측이 달라짐
  //  private static int randomPivot(int left, int right) {
  //    Random rand = new Random();
  //    return left + rand.nextInt(right - left + 1);
  //  }

  private static void quickSort(int[] arr, int left, int right) {
    if (left >= right) {return;}

    // 개선된 피벗 선택
    int pivotIndex = medianOfThree(arr, left, right);

    if (isAllowPrint) {
      System.out.println("Arr after medianOfThree = " + Arrays.toString(arr));
    }

    swap(arr, left, pivotIndex); // 선택된 피벗을 첫 번째 위치로 이동

    int pivot = partition(arr, left, right);

    quickSort(arr, left, pivot - 1);
    quickSort(arr, pivot + 1, right);
  }

  private static int medianOfThree(int[] arr, int left, int right) {
    int mid = left + (right - left) / 2;

    //    // 중간값 찾기
    //    int a = arr[left], b = arr[mid], c = arr[right];
    //    if ((a > b && a < c) || (a < b && a > c)) {
    //      return left;
    //    } else if ((b > a && b < c) || (b < a && b > c)) {
    //      return mid;
    //    } else {
    //      return right;
    //    }

    // 기존의 중앙값 찾기는 엣지 케이스가 발생 ex) 5, 5, 3
    // left, mid, right 가 최소 & 중앙 & 최대 값으로 먼저 정렬
    if (arr[left] > arr[mid]) {swap(arr, left, mid);}
    if (arr[left] > arr[right]) {swap(arr, left, right);}
    if (arr[mid] > arr[right]) {swap(arr, mid, right);}

    // 이 시점에서 arr[mid]가 중간값
    return mid;
  }

  private static void swap(int[] arr, int i, int j) {
    int temp = arr[i];
    arr[i] = arr[j];
    arr[j] = temp;
  }

  private static int partition(int[] arr, int left, int right) {
    int pivot = arr[left];
    int i = left, j = right;

    if (isAllowPrint) {System.out.println("pivot = " + pivot);}

    while (i < j) {
      // 오른쪽에서 pivot보다 작은 값 찾기
      while (i < j && arr[j] > pivot) {j--;}

      // 왼쪽에서 pivot보다 크거나 같은 값 찾기
      while (i < j && arr[i] <= pivot) {i++;}

      if (i < j) {
        if (isAllowPrint) {
          System.out.println("Before Swap = " + Arrays.toString(arr) + ", i = " + i + ", j = " + j);
        }

        swap(arr, i, j);

        if (isAllowPrint) {
          System.out.println("After Swap =  " + Arrays.toString(arr));
          System.out.println("----------------------------------------------------------");
        }
      }
    }

    if (isAllowPrint) {
      System.out.println("부분 정렬 Before = " + Arrays.toString(arr) + "\ni = " + i + ", j = " + j);
    }

    swap(arr, left, i); // 피벗을 최종 위치로 이동

    if (isAllowPrint) {
      System.out.println("부분 정렬 After = " + Arrays.toString(arr) + "\ni = " + i + ", j = " + j);
      System.out.println("==========================================================");
    }
    return i;
  }
}

//   3-way partition quick sort
//   private static final DataInputStream inputStream = new DataInputStream(System.in);
//   private static final byte[] byteBuffer = new byte[1 << 16];
//   private static int len = 0, ptr = 0;
//
//   private static int readByte() throws IOException {
//     if (ptr == len) {
//       len = inputStream.read(byteBuffer, 0, byteBuffer.length);
//       ptr = 0;
//       if (len <= 0) {
//         len = 0;
//         return -1;
//       }
//     }
//     return byteBuffer[ptr++];
//   }
//
//   private static int readNumber() throws IOException {
//     int c = readByte();
//     while (c != -1 && c <= ' ') {
//       c = readByte(); // 공백, 개행 건너뜀
//     }
//
//     boolean negative = false;
//     if (c == '-') {
//       negative = true;
//       c = readByte();
//     }
//
//     int value = 0;
//     while (c >= '0' && c <= '9') {
//       value = value * 10 + (c - '0');
//       c = readByte();
//     }
//     return negative ? -value : value;
//   }
//
//   public static void main(String[] args) throws IOException {
//     int n = readNumber();
//     int k = readNumber();
//     int[] arr = new int[n];
//     for (int i = 0; i < n; i++) {
//       arr[i] = readNumber();
//     }
//
//     System.out.println(quickSelectSort(arr, k - 1));
//   }
//
//   private static final Random rd = new Random();
//
//   private static int quickSelectSort(int[] arr, int k) {
//     int left = 0, right = arr.length - 1;
//
//     while (left < right) {
//       int pivot = arr[left + rd.nextInt(right - left + 1)];
//
//       int lt = left, i = left, gt = right;
//
//       while (i <= gt) {
//         if (arr[i] < pivot) {
//           swap(arr, lt++, i++);
//         } else if (arr[i] > pivot) {
//           swap(arr, i, gt--);
//         } else {
//           i++;
//         }
//       }
//
//       if (k < lt) {
//         right = lt - 1;
//       } else if (k > gt) {
//         left = gt + 1;
//       } else {
//         return pivot;
//       }
//     }
//     return arr[left];
//   }
//
//   private static void swap(int[] arr, int i, int j) {
//     int temp = arr[i];
//     arr[i] = arr[j];
//     arr[j] = temp;
//   }
// }

// 피벗이 왼쪽에 고정 -> 이미 정렬된 경우 비효율, O(n^2)
// public class _1_4_Quick {
// 	public static void main(String[] args) {
//
// 		ArrGenerator a = new ArrGenerator();
//
// 		int[] arr = a.generateArr();
//
// 		int left = 0;
// 		int right = arr.length - 1;
// 		System.out.println("Before = " + Arrays.toString(arr));
// 		System.out.println("==========================================================");
// 		quickSort(arr, left, right);
// 		System.out.println("After = " + Arrays.toString(arr));
//
// 	}
//
// 	private static void quickSort(int[] arr, int left, int right) {
// 		if (left >= right)
// 			return;
//
// 		int pivot = parition(arr, left, right);
//
// 		quickSort(arr, left, pivot - 1);
// 		quickSort(arr, pivot + 1, right);
// 	}
//
// 	private static int parition(int[] arr, int left, int right) {
// 		// 최악 경우 개선 방법
// 		// int mid = (left + right) / 2;
// 		// swap(array, left,mid);
// 		//
//
// 		int pivot = arr[left];
// 		int i = left, j = right;
// 		System.out.println("pivot = " + pivot);
//
// 		while (i < j) {
// 			while (pivot < arr[j]) {
// 				j--;
// 			}
// 			while (i < j && pivot >= arr[i]) {
// 				i++;
// 			}
// 			if (i < j) {
// 				System.out.println("Before Swap = " + Arrays.toString(arr) + ", i = " + i + ", j = " + j);
// 				swap(arr, i, j);
// 				System.out.println("After Swap =  " + Arrays.toString(arr));
// 				System.out.println("==========================================================");
// 			}
// 		}
// 		System.out.println("부분 정렬 Before = " + Arrays.toString(arr) + ", i = " + i + ", j = " + j);
// 		arr[left] = arr[i];
// 		arr[i] = pivot;
// 		System.out.println("부분 정렬 After = " + Arrays.toString(arr) + ", i = " + i + ", j = " + j);
// 		System.out.println("==========================================================");
// 		return i;
// 	}
//
// 	private static void swap(int[] arr, int i, int j) {
// 		int temp = arr[i];
// 		arr[i] = arr[j];
// 		arr[j] = temp;
// 	}
// }
