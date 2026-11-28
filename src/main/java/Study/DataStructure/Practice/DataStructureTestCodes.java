package Study.DataStructure.Practice;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

// Practice 에서 구현 연습에 사용되는 테스트 코드 
public class DataStructureTestCodes {

  public static void main(String[] args) throws IOException {

    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

    System.out.println("1: Array, 2: Singly LinkedList, 3: Doubly LinkedList, 4: Array Based Stack\n"
        + "5: LinkedList Based Stack, 6: Dynamic Array Based Queue");

    switch (br.readLine()) {
      case "1":
        System.out.println("""
              public static void main(String[] args) {
                testEmpty();            // 빈 배열
                testDuplicates();       // 중복 값의 indexOf / lastIndexOf
                testExhaustiveSmall();  // 작은 용량·크기에서 모든 위치의 삽입/삭제/수정 (전수 검사)
                testRandom();           // ArrayList 와 비교하는 랜덤 테스트
                testLarge();            // 대량 데이터 + 성능(용량 증가 정책)
                // testZeroCapacity();  // (선택) 용량 0 생성을 허용하도록 구현했다면 주석 해제
                System.out.println("ALL PASSED");
              }

            // ---------- 시나리오 테스트 ----------

              static void testEmpty() {
                for (int cap = 1; cap <= 4; cap++) {
                  DynamicArray<Integer> a = new DynamicArray<>(cap);
                  check(a.size() == 0, "empty: size");
                  check(a.indexOf(1) == -1, "empty: indexOf");
                  check(a.lastIndexOf(1) == -1, "empty: lastIndexOf");
                  checkBounds(a, 0, "empty cap=" + cap);
                }
              }

              @SuppressWarnings("all")
              static void testDuplicates() {
                DynamicArray<Integer> a = new DynamicArray<>(1);
                List<Integer> ref = new ArrayList<>();
                for (int v : new int[]{1, 2, 1, 2, 1, 3}) {
                  a.add(v);
                  ref.add(v);
                }
                verifyAll(a, ref, "dup 초기");

                a.remove(0);
                ref.remove(0);
                verifyAll(a, ref, "dup remove(0)");

                a.set(1, 1);
                ref.set(1, 1);
                verifyAll(a, ref, "dup set(1,1)");

                a.add(0, 1);
                ref.add(0, 1);
                verifyAll(a, ref, "dup add(0,1)");
              }

              // (선택) 용량 0 으로 만들어도 증가가 되어야 함 (0 * 2 = 0 이 되는 증가 버그 확인)
              @SuppressWarnings("all")
              static void testZeroCapacity() {
                DynamicArray<Integer> a = new DynamicArray<>(0);
                List<Integer> ref = new ArrayList<>();
                for (int i = 0; i < 20; i++) {
                  a.add(i + 10);
                  ref.add(i + 10);
                }
                verifyAll(a, ref, "cap=0 add");

                DynamicArray<Integer> b = new DynamicArray<>(0);
                b.add(0, 1);
                check(b.size() == 1 && b.get(0) == 1, "cap=0 add(0,v)");
              }

              // cap 1~8, n 0~20 의 모든 조합에서 모든 위치에 대해 연산을 검사한다.
              // (용량이 꽉 찬 상태 / 한 칸 남은 상태 / 여유 있는 상태가 모두 포함됨)
              @SuppressWarnings("all")
              static void testExhaustiveSmall() {
                for (int cap = 1; cap <= 8; cap++) {
                  for (int n = 0; n <= 20; n++) {
                    String base = "cap=" + cap + ", n=" + n;

                    // 모든 위치에 삽입 (맨 앞, 중간, 맨 뒤)
                    for (int idx = 0; idx <= n; idx++) {
                      List<Integer> ref = new ArrayList<>();
                      DynamicArray<Integer> mine = newFilled(cap, n, ref);
                      mine.add(idx, 99);
                      ref.add(idx, 99);
                      verifyAll(mine, ref, base + " add(" + idx + ",99)");
                      mine.add(98);                 // 삽입 후에도 내부 상태가 정상인지
                      ref.add(98);
                      verifyAll(mine, ref, base + " add(" + idx + ",99) 후 add(98)");
                      mine.add(0, 97);
                      ref.add(0, 97);
                      verifyAll(mine, ref, base + " add(" + idx + ",99) 후 add(0,97)");
                    }

                    // 모든 위치 삭제 / 수정
                    for (int idx = 0; idx < n; idx++) {
                      List<Integer> ref = new ArrayList<>();
                      DynamicArray<Integer> mine = newFilled(cap, n, ref);
                      mine.remove(idx);
                      ref.remove(idx);
                      verifyAll(mine, ref, base + " remove(" + idx + ")");
                      mine.add(97);                 // 삭제 후 size 가 올바르게 줄어 있는지
                      ref.add(97);
                      verifyAll(mine, ref, base + " remove(" + idx + ") 후 add(97)");
                      checkBounds(mine, ref.size(), base + " remove(" + idx + ") 후");

                      ref = new ArrayList<>();
                      mine = newFilled(cap, n, ref);
                      mine.set(idx, 95);
                      ref.set(idx, 95);
                      verifyAll(mine, ref, base + " set(" + idx + ",95)");
                    }

                    // 앞 / 뒤 / 중간에서부터 전부 삭제
                    for (int mode = 0; mode < 3; mode++) {
                      List<Integer> ref = new ArrayList<>();
                      DynamicArray<Integer> mine = newFilled(cap, n, ref);
                      while (!ref.isEmpty()) {
                        int idx = (mode == 0) ? 0 : (mode == 1 ? ref.size() - 1 : ref.size() / 2);
                        mine.remove(idx);
                        ref.remove(idx);
                        verifyAll(mine, ref, base + " 전부 삭제 mode=" + mode + " idx=" + idx);
                      }
                      checkBounds(mine, 0, base + " 전부 삭제 후 mode=" + mode);
                      mine.add(1);                  // 비워진 뒤 재사용
                      ref.add(1);
                      mine.add(0, 2);
                      ref.add(0, 2);
                      verifyAll(mine, ref, base + " 전부 삭제 후 재사용 mode=" + mode);
                    }

                    // 범위 밖 index (용량 > size 인 경우 포함)
                    checkBounds(newFilled(cap, n, new ArrayList<>()), n, base);
                  }
                }
              }

              // ArrayList 와 결과를 비교하는 랜덤 테스트 (seed 고정 → 항상 같은 결과로 재현 가능)
              @SuppressWarnings("all")
              static void testRandom() {
                Random r = new Random(1);
                int[] caps = {1, 2, 3, 5, 16};

                for (int t = 0; t < 1000; t++) {
                  int cap = caps[t % caps.length];
                  DynamicArray<Integer> mine = new DynamicArray<>(cap);
                  List<Integer> ref = new ArrayList<>();
                  List<String> log = new ArrayList<>();

                  try {
                    for (int step = 0; step < 300; step++) {
                      boolean growing = (step / 50) % 2 == 0;   // 50스텝마다 추가 위주 <-> 삭제 위주 (빈 배열 / 재확장 유도)
                      int v = r.nextInt(5);                     // 값 범위를 좁혀 중복을 자주 만듦
                      int op = r.nextInt(8);
                      if (growing && op >= 4 && op <= 6 && r.nextInt(3) != 0) {
                        op = r.nextInt(3);
                      }
                      if (!growing && op <= 2 && r.nextInt(3) != 0) {
                        op = 4 + r.nextInt(3);
                      }

                      switch (op) {
                        case 0 -> {                              // add(v)
                          log.add("add(" + v + ")");
                          mine.add(v);
                          ref.add(v);
                        }
                        case 1 -> {                              // add(idx, v) : 0 ~ size 전체
                          int idx = r.nextInt(ref.size() + 1);
                          log.add("add(" + idx + "," + v + ")");
                          mine.add(idx, v);
                          ref.add(idx, v);
                        }
                        case 2 -> {                              // add(0, v) : 맨 앞 삽입
                          log.add("add(0," + v + ")");
                          mine.add(0, v);
                          ref.add(0, v);
                        }
                        case 3 -> {                              // set
                          if (!ref.isEmpty()) {
                            int idx = r.nextInt(ref.size());
                            log.add("set(" + idx + "," + v + ")");
                            mine.set(idx, v);
                            ref.set(idx, v);
                          }
                        }
                        case 4, 5, 6 -> {                        // remove : 임의 위치 / 맨 앞 / 맨 뒤
                          if (!ref.isEmpty()) {
                            int idx = (op == 4) ? r.nextInt(ref.size()) : (op == 5 ? 0 : ref.size() - 1);
                            log.add("remove(" + idx + ")");
                            mine.remove(idx);
                            ref.remove(idx);                     // int → 인덱스 기준 삭제
                            // remove 가 삭제한 값을 반환하도록 구현했다면 위 두 줄을 아래처럼 바꿔서 반환값도 검증:
                            // Integer expected = ref.remove(idx);
                            // check(Objects.equals(mine.remove(idx), expected), "remove 반환값");
                          }
                        }
                        case 7 -> {                              // 범위 밖 index 는 예외, 상태는 그대로
                          log.add("bounds");
                          checkBounds(mine, ref.size(), "bounds");
                        }
                      }

                      verify(mine, ref, "step " + step);
                    }
                  } catch (AssertionError | RuntimeException e) {
                    throw new AssertionError(
                        "[trial=" + t + ", cap=" + cap + ", 연산 " + log.size() + "개 실행] 원인: " + e + " | 마지막 연산: " + recent(log) + " | ref 상태: " + ref,
                        e);
                  }
                }
              }

              static void testLarge() {
                int n = 300_000;
                DynamicArray<Integer> a = new DynamicArray<>(1);

                long start = System.nanoTime();
                for (int i = 0; i < n; i++) {
                  a.add(i);
                }
                long ms = (System.nanoTime() - start) / 1_000_000;
                check(ms < 1000, "add " + n + "번에 " + ms + "ms: 용량 증가가 2배 방식(amortized O(1))이 아닐 수 있음");
                check(a.size() == n, "large: size");
                for (int i = 0; i < n; i++) {
                  check(a.get(i) == i, "large: get(" + i + ")");
                }

                for (int i = n - 1; i >= 0; i--) {         // 뒤에서부터 전부 삭제
                  a.remove(i);
                }
                check(a.size() == 0, "large: 전부 삭제 후 size");
                checkBounds(a, 0, "large 삭제 후");

                int m = 5_000;                             // 앞쪽 삽입/삭제는 O(n) 이라 개수를 줄임
                DynamicArray<Integer> b = new DynamicArray<>(1);
                for (int i = 0; i < m; i++) {
                  b.add(0, i);
                }
                for (int i = 0; i < m; i++) {
                  check(b.get(i) == m - 1 - i, "large: add(0,v) 결과 순서 get(" + i + ")");
                }
                for (int i = 0; i < m; i++) {
                  check(b.get(0) == m - 1 - i, "large: remove(0) 순서 " + i);
                  b.remove(0);
                }
                check(b.size() == 0, "large: remove(0) 반복 후 size");
              }

            // ---------- 검증 도구 ----------

              static DynamicArray<Integer> newFilled(int cap, int n, List<Integer> ref) {
                DynamicArray<Integer> a = new DynamicArray<>(cap);
                for (int i = 0; i < n; i++) {
                  a.add(i + 10);                           // 서로 다른 값 → 밀림/덮어쓰기 버그가 드러남
                  ref.add(i + 10);
                }
                return a;
              }

              // size, 모든 get, 일부 값의 indexOf/lastIndexOf 비교 (값 -1, 5 는 존재하지 않는 값)
              static void verify(DynamicArray<Integer> mine, List<Integer> ref, String where) {
                check(mine.size() == ref.size(), where + ": size " + mine.size() + " != " + ref.size());
                for (int i = 0; i < ref.size(); i++) {
                  check(Objects.equals(mine.get(i), ref.get(i)), where + ": get(" + i + ")");
                }
                for (int v = -1; v <= 5; v++) {
                  check(mine.indexOf(v) == ref.indexOf(v), where + ": indexOf(" + v + ")");
                  check(mine.lastIndexOf(v) == ref.lastIndexOf(v), where + ": lastIndexOf(" + v + ")");
                }
              }

              // verify + 모든 원소 값에 대한 indexOf/lastIndexOf (작은 크기에서만 사용)
              static void verifyAll(DynamicArray<Integer> mine, List<Integer> ref, String where) {
                verify(mine, ref, where);
                for (Integer x : ref) {
                  check(mine.indexOf(x) == ref.indexOf(x), where + ": indexOf(" + x + ")");
                  check(mine.lastIndexOf(x) == ref.lastIndexOf(x), where + ": lastIndexOf(" + x + ")");
                }
                for (int v = 9; v <= 100; v++) {            // 삭제/덮어쓴 값이 내부에 남아 찾아지지 않는지 확인
                  check(mine.indexOf(v) == ref.indexOf(v), where + ": indexOf(" + v + ")");
                  check(mine.lastIndexOf(v) == ref.lastIndexOf(v), where + ": lastIndexOf(" + v + ")");
                }
              }

              // 범위 밖 index 는 모두 예외여야 하고, 실패한 연산이 size 를 바꾸면 안 됨
              static void checkBounds(DynamicArray<Integer> mine, int size, String where) {
                expectIOOBE(() -> mine.get(-1), where + ": get(-1)");
                expectIOOBE(() -> mine.get(size), where + ": get(size)");
                expectIOOBE(() -> mine.get(Integer.MAX_VALUE), where + ": get(MAX)");
                expectIOOBE(() -> mine.set(-1, 0), where + ": set(-1)");
                expectIOOBE(() -> mine.set(size, 0), where + ": set(size)");
                expectIOOBE(() -> mine.remove(-1), where + ": remove(-1)");
                expectIOOBE(() -> mine.remove(size), where + ": remove(size)");
                expectIOOBE(() -> mine.add(-1, 0), where + ": add(-1)");
                expectIOOBE(() -> mine.add(size + 1, 0), where + ": add(size+1)");
                expectIOOBE(() -> mine.add(Integer.MAX_VALUE, 0), where + ": add(MAX)");
                check(mine.size() == size, where + ": 예외 발생 후 size 가 변함");
              }

              static String recent(List<String> log) {
                return String.join(", ", log.subList(Math.max(0, log.size() - 8), log.size()));
              }

              static void expectIOOBE(Runnable action, String msg) {
                try {
                  action.run();
                } catch (IndexOutOfBoundsException e) {
                  return;
                }
                throw new AssertionError(msg + ": 예외가 발생하지 않음");
              }

              static void check(boolean cond, String msg) {
                if (!cond) {throw new AssertionError(msg);}
              }
            """);
        break;

      case "2": {
        System.out.println("""
            public static void main(String[] args) {
              testEmpty();            // 빈 리스트
              testExhaustiveSmall();  // 작은 크기에서 모든 위치의 삽입/삭제/수정 (전수 검사)
              testRandom();           // ArrayList 와 비교하는 랜덤 테스트
              testLarge();            // 대량 데이터 + 성능(tail 활용)
              System.out.println("ALL PASSED");
            }

            // ---------- 시나리오 테스트 ----------

            static void testEmpty() {
              _2_SinglyLinkedList.SinglyLinkedList<Integer> list = new SinglyLinkedList<>();
              check(list.isEmpty(), "empty: isEmpty");
              check(list.size() == 0, "empty: size");
              check(list.head == null && list.tail == null, "empty: head/tail 은 null 이어야 함");
              checkBounds(list, 0, "empty");
              checkStructure(list, "empty");
            }

            // n 0~12 에서 모든 위치에 대해 연산을 검사한다.
            // head 삭제 / tail 삭제 / 마지막 1개 삭제 / 빈 리스트에 삽입 / 맨 뒤 삽입 등 경계가 전부 포함됨
            @SuppressWarnings("all")
            static void testExhaustiveSmall() {
              for (int n = 0; n <= 12; n++) {
                String base = "n=" + n;

                // 모든 위치에 삽입 (맨 앞, 중간, 맨 뒤)
                for (int idx = 0; idx <= n; idx++) {
                  List<Integer> ref = new ArrayList<>();
                  SinglyLinkedList<Integer> mine = newFilled(n, ref);
                  mine.add(idx, 99);
                  ref.add(idx, 99);
                  verify(mine, ref, base + " add(" + idx + ",99)");
                  mine.add(98);                   // 삽입 직후 tail 이 올바른지 (맨 뒤 삽입 후 add 로 확인)
                  ref.add(98);
                  verify(mine, ref, base + " add(" + idx + ",99) 후 add(98)");
                  mine.add(0, 97);
                  ref.add(0, 97);
                  verify(mine, ref, base + " add(" + idx + ",99) 후 add(0,97)");
                }

                // 모든 위치 삭제 / 수정
                for (int idx = 0; idx < n; idx++) {
                  List<Integer> ref = new ArrayList<>();
                  SinglyLinkedList<Integer> mine = newFilled(n, ref);
                  Integer expected = ref.remove(idx);
                  Integer actual = mine.remove(idx);
                  check(Objects.equals(expected, actual), base + " remove(" + idx + ") 반환값: 기대=" + expected + ", 실제=" + actual);
                  verify(mine, ref, base + " remove(" + idx + ")");
                  mine.add(97);                   // tail 을 지운 뒤에도 add 가 정상인지
                  ref.add(97);
                  verify(mine, ref, base + " remove(" + idx + ") 후 add(97)");
                  mine.add(0, 96);
                  ref.add(0, 96);
                  verify(mine, ref, base + " remove(" + idx + ") 후 add(0,96)");
                  checkBounds(mine, ref.size(), base + " remove(" + idx + ") 후");

                  ref = new ArrayList<>();
                  mine = newFilled(n, ref);
                  mine.set(idx, 95);
                  ref.set(idx, 95);
                  verify(mine, ref, base + " set(" + idx + ",95)");
                  mine.add(94);                   // set 이 구조를 건드리지 않았는지
                  ref.add(94);
                  verify(mine, ref, base + " set(" + idx + ") 후 add(94)");
                }

                // 앞 / 뒤 / 중간에서부터 전부 삭제 → 빈 리스트 → 재사용
                for (int mode = 0; mode < 3; mode++) {
                  List<Integer> ref = new ArrayList<>();
                  SinglyLinkedList<Integer> mine = newFilled(n, ref);
                  while (!ref.isEmpty()) {
                    int idx = (mode == 0) ? 0 : (mode == 1 ? ref.size() - 1 : ref.size() / 2);
                    Integer expected = ref.remove(idx);
                    Integer actual = mine.remove(idx);
                    check(Objects.equals(expected, actual), base + " 전부 삭제 mode=" + mode + " remove(" + idx + ") 반환값");
                    verify(mine, ref, base + " 전부 삭제 mode=" + mode + " idx=" + idx);
                  }
                  checkBounds(mine, 0, base + " 전부 삭제 후 mode=" + mode);
                  mine.add(1);                    // 비워진 뒤 재사용 (stale head/tail 확인)
                  ref.add(1);
                  verify(mine, ref, base + " 전부 삭제 후 add(1) mode=" + mode);
                  mine.add(0, 2);
                  ref.add(0, 2);
                  verify(mine, ref, base + " 전부 삭제 후 add(0,2) mode=" + mode);
                  mine.add(3);
                  ref.add(3);
                  verify(mine, ref, base + " 전부 삭제 후 add(3) mode=" + mode);
                }

                checkBounds(newFilled(n, new ArrayList<>()), n, base);
              }
            }

            // ArrayList 와 결과를 비교하는 랜덤 테스트 (seed 고정 → 항상 같은 결과로 재현 가능)
            @SuppressWarnings("all")
            static void testRandom() {
              Random r = new Random(1);

              for (int t = 0; t < 1000; t++) {
                SinglyLinkedList<Integer> mine = new SinglyLinkedList<>();
                List<Integer> ref = new ArrayList<>();
                List<String> log = new ArrayList<>();

                try {
                  for (int step = 0; step < 300; step++) {
                    boolean growing = (step / 50) % 2 == 0;   // 50스텝마다 추가 위주 <-> 삭제 위주 (빈 리스트 자주 발생)
                    int v = r.nextInt(5);
                    int op = r.nextInt(8);
                    if (growing && op >= 4 && op <= 6 && r.nextInt(3) != 0) {
                      op = r.nextInt(3);
                    }
                    if (!growing && op <= 2 && r.nextInt(3) != 0) {
                      op = 4 + r.nextInt(3);
                    }

                    switch (op) {
                      case 0 -> {                              // add(v)
                        log.add("add(" + v + ")");
                        mine.add(v);
                        ref.add(v);
                      }
                      case 1 -> {                              // add(idx, v) : 0 ~ size 전체 (맨 뒤 삽입 포함)
                        int idx = r.nextInt(ref.size() + 1);
                        log.add("add(" + idx + "," + v + ")");
                        mine.add(idx, v);
                        ref.add(idx, v);
                      }
                      case 2 -> {                              // add(0, v) : 맨 앞 삽입
                        log.add("add(0," + v + ")");
                        mine.add(0, v);
                        ref.add(0, v);
                      }
                      case 3 -> {                              // set
                        if (!ref.isEmpty()) {
                          int idx = r.nextInt(ref.size());
                          log.add("set(" + idx + "," + v + ")");
                          mine.set(idx, v);
                          ref.set(idx, v);
                        }
                      }
                      case 4, 5, 6 -> {                        // remove : 임의 위치 / head / tail
                        if (!ref.isEmpty()) {
                          int idx = (op == 4) ? r.nextInt(ref.size()) : (op == 5 ? 0 : ref.size() - 1);
                          log.add("remove(" + idx + ")");
                          Integer expected = ref.remove(idx);  // int → 인덱스 기준 삭제
                          Integer actual = mine.remove(idx);
                          check(Objects.equals(expected, actual), "remove 반환값: 기대=" + expected + ", 실제=" + actual);
                        }
                      }
                      case 7 -> {                              // 범위 밖 index 는 예외, 상태는 그대로
                        log.add("bounds");
                        checkBounds(mine, ref.size(), "bounds");
                      }
                    }

                    verify(mine, ref, "step " + step);
                  }
                } catch (AssertionError | RuntimeException e) {
                  throw new AssertionError("[trial=" + t + ", 연산 " + log.size() + "개 실행] 원인: " + e
                      + " | 마지막 연산: " + recent(log) + " | ref 상태: " + ref, e);
                }
              }
            }

            static void testLarge() {
              int n = 100_000;
              SinglyLinkedList<Integer> mine = new SinglyLinkedList<>();

              long start = System.nanoTime();
              for (int i = 0; i < n; i++) {
                mine.add(i);
              }
              long ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 2000, "add(v) " + n + "번에 " + ms + "ms: O(1) 이어야 함 (tail 활용 확인)");
              check(mine.size() == n, "large: size");
              check(Objects.equals(mine.getData(0), 0), "large: getData(0)");
              check(Objects.equals(mine.getData(n / 2), n / 2), "large: getData(n/2)");
              check(Objects.equals(mine.getData(n - 1), n - 1), "large: getData(n-1)");
              checkStructure(mine, "large add");

              for (int i = 0; i < n; i++) {              // 앞에서부터 전부 삭제: 반환 순서 확인
                Integer got = mine.remove(0);
                check(Objects.equals(got, i), "large: remove(0) 순서 " + i);
              }
              check(mine.isEmpty(), "large: 전부 삭제 후 isEmpty");
              checkStructure(mine, "large drain");

              start = System.nanoTime();
              for (int i = 0; i < n; i++) {
                mine.add(0, i);
              }
              ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 2000, "add(0, v) " + n + "번에 " + ms + "ms: O(1) 이어야 함");
              check(Objects.equals(mine.getData(0), n - 1), "large: add(0,v) getData(0)");
              check(Objects.equals(mine.getData(n - 1), 0), "large: add(0,v) getData(n-1)");
              checkStructure(mine, "large add(0,v)");

              for (int i = 0; i < 300; i++) {            // 뒤에서 삭제는 O(n) 이라 개수를 줄임
                Integer got = mine.remove(mine.size() - 1);
                check(Objects.equals(got, i), "large: 마지막 노드 remove 순서 " + i);
              }
              check(mine.size() == n - 300, "large: 마지막 노드 삭제 후 size");
              checkStructure(mine, "large 마지막 노드 삭제 후");
            }

            // ---------- 검증 도구 ----------

            static SinglyLinkedList<Integer> newFilled(int n, List<Integer> ref) {
              SinglyLinkedList<Integer> list = new SinglyLinkedList<>();
              for (int i = 0; i < n; i++) {
                list.add(i + 10);                        // 서로 다른 값 → 순서/연결 버그가 드러남
                ref.add(i + 10);
              }
              return list;
            }

            // size, isEmpty, 모든 getData, 내부 연결 구조까지 한 번에 비교
            static void verify(SinglyLinkedList<Integer> mine, List<Integer> ref, String where) {
              check(mine.size() == ref.size(), where + ": size " + mine.size() + " != " + ref.size());
              check(mine.isEmpty() == ref.isEmpty(), where + ": isEmpty");
              for (int i = 0; i < ref.size(); i++) {
                check(Objects.equals(mine.getData(i), ref.get(i)), where + ": getData(" + i + ")");
              }
              checkStructure(mine, where);
            }

            // head ~ tail 연결 구조 검증 (값만 비교해서는 잡히지 않는 tail 버그 확인용)
            static void checkStructure(SinglyLinkedList<Integer> list, String where) {
              int count = 0;
              Node<Integer> cur = list.head;
              Node<Integer> last = null;

              while (cur != null) {
                last = cur;
                cur = cur.next;
                count++;
                check(count <= list.size(), where + ": 노드 수가 size 보다 많음 (유실/순환 의심)");
              }

              check(count == list.size(), where + ": head 부터 센 노드 수(" + count + ") != size(" + list.size() + ")");
              check(last == list.tail, where + ": 마지막 노드 != tail");
              check(list.tail == null || list.tail.next == null, where + ": tail.next != null");
            }

            // 범위 밖 index 는 모두 예외여야 하고, 실패한 연산이 size / 구조를 바꾸면 안 됨
            static void checkBounds(SinglyLinkedList<Integer> mine, int size, String where) {
              expectIOOBE(() -> mine.getData(-1), where + ": getData(-1)");
              expectIOOBE(() -> mine.getData(size), where + ": getData(size)");
              expectIOOBE(() -> mine.getData(Integer.MAX_VALUE), where + ": getData(MAX)");
              expectIOOBE(() -> mine.set(-1, 0), where + ": set(-1)");
              expectIOOBE(() -> mine.set(size, 0), where + ": set(size)");
              expectIOOBE(() -> mine.remove(-1), where + ": remove(-1)");
              expectIOOBE(() -> mine.remove(size), where + ": remove(size)");
              expectIOOBE(() -> mine.add(-1, 0), where + ": add(-1)");
              expectIOOBE(() -> mine.add(size + 1, 0), where + ": add(size+1)");
              expectIOOBE(() -> mine.add(Integer.MAX_VALUE, 0), where + ": add(MAX)");
              check(mine.size() == size, where + ": 예외 발생 후 size 가 변함");
              checkStructure(mine, where + " (예외 발생 후)");
            }

            static String recent(List<String> log) {
              return String.join(", ", log.subList(Math.max(0, log.size() - 8), log.size()));
            }

            @SuppressWarnings("all")
            static void expectIOOBE(Runnable action, String msg) {
              try {
                action.run();
              } catch (IndexOutOfBoundsException e) {
                return;
              }
              throw new AssertionError(msg + ": 예외가 발생하지 않음");
            }

            static void check(boolean cond, String msg) {
              if (!cond) {throw new AssertionError(msg);}
            }
            """);
        break;
      }
      case "3": {
        System.out.println("""
            static final Class<? extends RuntimeException> NULL_EXCEPTION = IllegalArgumentException.class;

            public static void main(String[] args) {
              testEmpty();               // 빈 리스트
              testNullPolicy();          // null 입력 거부 + 거부 후 상태 유지
              testRegression();          // 구현 중 실제로 나왔던 버그 재현 시나리오
              testExhaustiveSmall();     // 작은 크기에서 모든 위치의 삽입/삭제/수정 (전수 검사)
              testExhaustivePairs();     // 연산 2개 연속의 모든 (i, j) 조합 (연쇄 버그 확인)
              testRemovedNodeDetached(); // 삭제된 노드의 prev / next 정리
              testRandom();              // ArrayList 와 비교하는 랜덤 테스트
              testLarge();               // 대량 데이터 + 성능(tail 활용, 양방향 탐색)
              System.out.println("ALL PASSED");
            }

            // ---------- 시나리오 테스트 ----------

            static void testEmpty() {
              DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
              check(list.isEmpty(), "empty: isEmpty");
              check(list.size() == 0, "empty: size");
              check(list.head == null && list.tail == null, "empty: head/tail 은 null 이어야 함");
              checkBounds(list, 0, "empty");
              checkStructure(list, "empty");
            }

            // n 0~6 에서 모든 위치에 대해 null 입력이 거부되고, 거부된 연산이 상태를 바꾸지 않는지 확인
            @SuppressWarnings("all")
            static void testNullPolicy() {
              for (int n = 0; n <= 6; n++) {
                String base = "n=" + n;
                List<Integer> ref = new ArrayList<>();
                DoublyLinkedList<Integer> mine = newFilled(n, ref);

                expectThrows(NULL_EXCEPTION, () -> mine.add(null), base + ": add(null)");
                for (int idx = 0; idx <= n; idx++) {
                  final int i = idx;
                  expectThrows(NULL_EXCEPTION, () -> mine.add(i, null), base + ": add(" + i + ",null)");
                }
                for (int idx = 0; idx < n; idx++) {
                  final int i = idx;
                  expectThrows(NULL_EXCEPTION, () -> mine.set(i, null), base + ": set(" + i + ",null)");
                }
                verify(mine, ref, base + " null 거부 후");

                mine.add(1);                              // 거부 이후에도 정상 동작하는지
                ref.add(1);
                mine.add(0, 2);
                ref.add(0, 2);
                verify(mine, ref, base + " null 거부 후 add");
              }
            }

            // 구현 중 실제로 나왔던 버그를 그대로 재현하는 시나리오 (실패 위치가 바로 원인을 가리키도록 따로 분리)
            static void testRegression() {
              // 빈 리스트에 add(0, v): head 가 null 이어도 동작해야 함
              DoublyLinkedList<Integer> a = new DoublyLinkedList<>();
              a.add(0, 1);
              expectList(a, "regression: 빈 리스트 add(0,1)", 1);

              // size 1 에서 앞 삽입
              a.add(0, 2);
              expectList(a, "regression: size 1 에서 add(0,2)", 2, 1);

              // index == size - 1 은 '맨 뒤'가 아니라 '마지막 원소 앞' 삽입
              a.add(1, 3);
              expectList(a, "regression: add(size-1, v)", 2, 3, 1);

              // index == size 는 맨 뒤 삽입
              a.add(3, 4);
              expectList(a, "regression: add(size, v)", 2, 3, 1, 4);

              // getNode 의 뒤쪽 탐색(tail 에서 prev 로 이동)
              DoublyLinkedList<Integer> b = newFilled(10, new ArrayList<>());
              for (int i = 0; i < 10; i++) {
                check(Objects.equals(b.getData(i), 10 + i), "regression: getData(" + i + ") 뒤쪽 탐색 방향");
              }

              // 중간 삭제 연속 2회: 삭제 뒤 노드의 prev 가 갱신되지 않으면 두 번째에서 깨짐
              DoublyLinkedList<Integer> c = newFilled(5, new ArrayList<>());
              check(Objects.equals(c.remove(1), 11), "regression: remove(1) 반환값");
              expectList(c, "regression: remove(1) 1회", 10, 12, 13, 14);
              check(Objects.equals(c.remove(1), 12), "regression: remove(1) 2회 반환값");
              expectList(c, "regression: remove(1) 2회", 10, 13, 14);

              // 마지막 노드 삭제 후 새 tail.next 가 null 이어야 함 (값 비교만으로는 안 잡힘)
              DoublyLinkedList<Integer> d = newFilled(4, new ArrayList<>());
              check(Objects.equals(d.remove(3), 13), "regression: tail 삭제 반환값");
              check(d.tail.next == null, "regression: tail 삭제 후 tail.next 가 null 이 아님");
              d.add(3, 50);
              expectList(d, "regression: tail 삭제 후 add(size,50)", 10, 11, 12, 50);
              d.remove(3);
              d.add(2, 51);
              expectList(d, "regression: tail 삭제 후 add(2,51)", 10, 11, 51, 12);
            }

            // n 0~12 에서 모든 위치에 대해 연산을 검사한다.
            // head 삭제 / tail 삭제 / 마지막 1개 삭제 / 빈 리스트에 삽입 / 맨 뒤 삽입 / 앞·뒤 절반 탐색 경계가 전부 포함됨
            @SuppressWarnings("all")
            static void testExhaustiveSmall() {
              for (int n = 0; n <= 12; n++) {
                String base = "n=" + n;

                // 모든 위치에 삽입 (맨 앞, 중간, 맨 뒤)
                for (int idx = 0; idx <= n; idx++) {
                  List<Integer> ref = new ArrayList<>();
                  DoublyLinkedList<Integer> mine = newFilled(n, ref);
                  mine.add(idx, 99);
                  ref.add(idx, 99);
                  verify(mine, ref, base + " add(" + idx + ",99)");
                  mine.add(98);                       // 삽입 직후 tail 이 올바른지
                  ref.add(98);
                  verify(mine, ref, base + " add(" + idx + ",99) 후 add(98)");
                  mine.add(0, 97);                    // 삽입 직후 head 가 올바른지
                  ref.add(0, 97);
                  verify(mine, ref, base + " add(" + idx + ",99) 후 add(0,97)");
                  mine.add(ref.size(), 96);           // index == size 로 맨 뒤 삽입
                  ref.add(ref.size(), 96);
                  verify(mine, ref, base + " add(" + idx + ",99) 후 add(size,96)");
                }

                // 모든 위치 삭제 / 수정
                for (int idx = 0; idx < n; idx++) {
                  List<Integer> ref = new ArrayList<>();
                  DoublyLinkedList<Integer> mine = newFilled(n, ref);
                  Integer expected = ref.remove(idx);
                  Integer actual = mine.remove(idx);
                  check(Objects.equals(expected, actual), base + " remove(" + idx + ") 반환값: 기대=" + expected + ", 실제=" + actual);
                  verify(mine, ref, base + " remove(" + idx + ")");
                  mine.add(97);                       // tail 을 지운 뒤에도 add 가 정상인지
                  ref.add(97);
                  verify(mine, ref, base + " remove(" + idx + ") 후 add(97)");
                  mine.add(0, 96);                    // head 를 지운 뒤에도 앞 삽입이 정상인지
                  ref.add(0, 96);
                  verify(mine, ref, base + " remove(" + idx + ") 후 add(0,96)");
                  checkBounds(mine, ref.size(), base + " remove(" + idx + ") 후");

                  ref = new ArrayList<>();
                  mine = newFilled(n, ref);
                  mine.set(idx, 95);
                  ref.set(idx, 95);
                  verify(mine, ref, base + " set(" + idx + ",95)");
                  mine.add(94);                       // set 이 구조를 건드리지 않았는지
                  ref.add(94);
                  verify(mine, ref, base + " set(" + idx + ") 후 add(94)");
                }

                // 앞 / 뒤 / 중간 / 앞뒤 번갈아 전부 삭제 → 빈 리스트 → 재사용
                for (int mode = 0; mode < 4; mode++) {
                  List<Integer> ref = new ArrayList<>();
                  DoublyLinkedList<Integer> mine = newFilled(n, ref);
                  while (!ref.isEmpty()) {
                    int idx;
                    if (mode == 0) {
                      idx = 0;
                    } else if (mode == 1) {
                      idx = ref.size() - 1;
                    } else if (mode == 2) {
                      idx = ref.size() / 2;
                    } else {
                      idx = (ref.size() % 2 == 0) ? 0 : ref.size() - 1;
                    }
                    Integer expected = ref.remove(idx);
                    Integer actual = mine.remove(idx);
                    check(Objects.equals(expected, actual), base + " 전부 삭제 mode=" + mode + " remove(" + idx + ") 반환값");
                    verify(mine, ref, base + " 전부 삭제 mode=" + mode + " idx=" + idx);
                  }
                  check(mine.isEmpty(), base + " 전부 삭제 후 isEmpty mode=" + mode);
                  checkBounds(mine, 0, base + " 전부 삭제 후 mode=" + mode);
                  mine.add(1);                        // 비워진 뒤 재사용 (stale head/tail 확인)
                  ref.add(1);
                  verify(mine, ref, base + " 전부 삭제 후 add(1) mode=" + mode);
                  mine.add(0, 2);
                  ref.add(0, 2);
                  verify(mine, ref, base + " 전부 삭제 후 add(0,2) mode=" + mode);
                  mine.add(3);
                  ref.add(3);
                  verify(mine, ref, base + " 전부 삭제 후 add(3) mode=" + mode);
                }

                checkBounds(newFilled(n, new ArrayList<>()), n, base);
              }
            }

            // 연산 2개를 연속으로 수행하는 모든 (i, j) 조합 (첫 연산의 포인터 오류가 두 번째 연산에서 드러나는 버그 확인)
            static void testExhaustivePairs() {
              for (int n = 0; n <= 8; n++) {
                String base = "n=" + n;

                // 삽입 -> 삽입
                for (int i = 0; i <= n; i++) {
                  for (int j = 0; j <= n + 1; j++) {
                    List<Integer> ref = new ArrayList<>();
                    DoublyLinkedList<Integer> mine = newFilled(n, ref);
                    mine.add(i, 91);
                    ref.add(i, 91);
                    mine.add(j, 92);
                    ref.add(j, 92);
                    verify(mine, ref, base + " add(" + i + ") -> add(" + j + ")");
                  }
                }

                // 삭제 -> 삭제 (연속 중간 삭제로 prev 연결이 깨지는 버그)
                for (int i = 0; i < n; i++) {
                  for (int j = 0; j < n - 1; j++) {
                    List<Integer> ref = new ArrayList<>();
                    DoublyLinkedList<Integer> mine = newFilled(n, ref);
                    Integer e1 = ref.remove(i);
                    Integer a1 = mine.remove(i);
                    check(Objects.equals(e1, a1), base + " remove(" + i + ") -> remove(" + j + ") 첫 반환값");
                    Integer e2 = ref.remove(j);
                    Integer a2 = mine.remove(j);
                    check(Objects.equals(e2, a2), base + " remove(" + i + ") -> remove(" + j + ") 둘째 반환값");
                    verify(mine, ref, base + " remove(" + i + ") -> remove(" + j + ")");
                  }
                }

                // 삽입 -> 삭제
                for (int i = 0; i <= n; i++) {
                  for (int j = 0; j <= n; j++) {
                    List<Integer> ref = new ArrayList<>();
                    DoublyLinkedList<Integer> mine = newFilled(n, ref);
                    mine.add(i, 91);
                    ref.add(i, 91);
                    Integer expected = ref.remove(j);
                    Integer actual = mine.remove(j);
                    check(Objects.equals(expected, actual), base + " add(" + i + ") -> remove(" + j + ") 반환값");
                    verify(mine, ref, base + " add(" + i + ") -> remove(" + j + ")");
                  }
                }

                // 삭제 -> 삽입
                for (int i = 0; i < n; i++) {
                  for (int j = 0; j <= n - 1; j++) {
                    List<Integer> ref = new ArrayList<>();
                    DoublyLinkedList<Integer> mine = newFilled(n, ref);
                    mine.remove(i);
                    ref.remove(i);
                    mine.add(j, 92);
                    ref.add(j, 92);
                    verify(mine, ref, base + " remove(" + i + ") -> add(" + j + ")");
                  }
                }
              }
            }

            // 삭제된 노드는 prev / next 가 모두 null 이어야 함 (정책 테스트)
            static void testRemovedNodeDetached() {
              for (int n = 1; n <= 6; n++) {
                for (int idx = 0; idx < n; idx++) {
                  DoublyLinkedList<Integer> mine = newFilled(n, new ArrayList<>());
                  List<Node<Integer>> nodes = new ArrayList<>();
                  for (Node<Integer> cur = mine.head; cur != null; cur = cur.next) {
                    nodes.add(cur);
                  }

                  Node<Integer> removed = nodes.get(idx);
                  mine.remove(idx);
                  check(removed.prev == null, "n=" + n + " remove(" + idx + "): 삭제된 노드의 prev 가 정리되지 않음");
                  check(removed.next == null, "n=" + n + " remove(" + idx + "): 삭제된 노드의 next 가 정리되지 않음");
                }
              }
            }

            // ArrayList 와 결과를 비교하는 랜덤 테스트 (seed 고정 → 항상 같은 결과로 재현 가능)
            @SuppressWarnings("all")
            static void testRandom() {
              Random r = new Random(1);

              for (int t = 0; t < 1000; t++) {
                DoublyLinkedList<Integer> mine = new DoublyLinkedList<>();
                List<Integer> ref = new ArrayList<>();
                List<String> log = new ArrayList<>();

                try {
                  for (int step = 0; step < 300; step++) {
                    boolean growing = (step / 50) % 2 == 0;   // 50스텝마다 추가 위주 <-> 삭제 위주 (빈 리스트 자주 발생)
                    int v = r.nextInt(5);
                    int op = r.nextInt(10);
                    if (growing && op >= 4 && op <= 6 && r.nextInt(3) != 0) {
                      op = r.nextInt(3);
                    }
                    if (!growing && (op <= 2 || op == 8) && r.nextInt(3) != 0) {
                      op = 4 + r.nextInt(3);
                    }

                    switch (op) {
                      case 0 -> {                              // add(v)
                        log.add("add(" + v + ")");
                        mine.add(v);
                        ref.add(v);
                      }
                      case 1 -> {                              // add(idx, v) : 0 ~ size 전체
                        int idx = r.nextInt(ref.size() + 1);
                        log.add("add(" + idx + "," + v + ")");
                        mine.add(idx, v);
                        ref.add(idx, v);
                      }
                      case 2 -> {                              // add(0, v) : 맨 앞 삽입
                        log.add("add(0," + v + ")");
                        mine.add(0, v);
                        ref.add(0, v);
                      }
                      case 3 -> {                              // set
                        if (!ref.isEmpty()) {
                          int idx = r.nextInt(ref.size());
                          log.add("set(" + idx + "," + v + ")");
                          mine.set(idx, v);
                          ref.set(idx, v);
                        }
                      }
                      case 4, 5, 6 -> {                        // remove : 임의 위치 / head / tail
                        if (!ref.isEmpty()) {
                          int idx = (op == 4) ? r.nextInt(ref.size()) : (op == 5 ? 0 : ref.size() - 1);
                          log.add("remove(" + idx + ")");
                          Integer expected = ref.remove(idx);  // int → 인덱스 기준 삭제
                          Integer actual = mine.remove(idx);
                          check(Objects.equals(expected, actual), "remove 반환값: 기대=" + expected + ", 실제=" + actual);
                        }
                      }
                      case 7 -> {                              // 범위 밖 index 는 예외, 상태는 그대로
                        log.add("bounds");
                        checkBounds(mine, ref.size(), "bounds");
                      }
                      case 8 -> {                              // add(size, v) : index 로 맨 뒤 삽입
                        log.add("add(size=" + ref.size() + "," + v + ")");
                        mine.add(ref.size(), v);
                        ref.add(ref.size(), v);
                      }
                      case 9 -> {                              // null 입력은 거부, 상태는 그대로
                        log.add("null");
                        int idx = r.nextInt(ref.size() + 1);
                        expectThrows(NULL_EXCEPTION, () -> mine.add(null), "null: add(null)");
                        expectThrows(NULL_EXCEPTION, () -> mine.add(idx, null), "null: add(" + idx + ",null)");
                        if (!ref.isEmpty()) {
                          int setIdx = r.nextInt(ref.size());
                          expectThrows(NULL_EXCEPTION, () -> mine.set(setIdx, null), "null: set(" + setIdx + ",null)");
                        }
                      }
                    }

                    verify(mine, ref, "step " + step);
                  }
                } catch (AssertionError | RuntimeException e) {
                  throw new AssertionError(
                      "[trial=" + t + ", 연산 " + log.size() + "개 실행] 원인: " + e + " | 마지막 연산: " + recent(log) + " | ref 상태: " + ref, e);
                }
              }
            }

            static void testLarge() {
              int n = 100_000;
              DoublyLinkedList<Integer> mine = new DoublyLinkedList<>();

              long start = System.nanoTime();
              for (int i = 0; i < n; i++) {
                mine.add(i);
              }
              long ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 2000, "add(v) " + n + "번에 " + ms + "ms: O(1) 이어야 함 (tail 활용 확인)");
              check(mine.size() == n, "large: size");
              check(Objects.equals(mine.getData(0), 0), "large: getData(0)");
              check(Objects.equals(mine.getData(n / 2), n / 2), "large: getData(n/2)");
              check(Objects.equals(mine.getData(n - 1), n - 1), "large: getData(n-1)");
              checkStructure(mine, "large add");

              // 뒤쪽 원소 접근이 tail 쪽에서 탐색하는지 (head 에서만 탐색하면 매우 느려짐)
              start = System.nanoTime();
              for (int i = 0; i < 5_000; i++) {
                int idx = n - 1 - (i % 50);
                check(Objects.equals(mine.getData(idx), idx), "large: getData(" + idx + ")");
              }
              ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 1000, "뒤쪽 원소 getData 5000번에 " + ms + "ms: 양방향 탐색이 아닐 수 있음");

              // 뒤쪽 중간 삭제도 tail 쪽에서 탐색해야 함
              DoublyLinkedList<Integer> tailSide = new DoublyLinkedList<>();
              for (int i = 0; i < n; i++) {
                tailSide.add(i);
              }
              start = System.nanoTime();
              for (int i = 0; i < 5_000; i++) {
                Integer got = tailSide.remove(tailSide.size() - 2);
                check(Objects.equals(got, n - 2 - i), "large: remove(size-2) 반환값 " + i);
              }
              ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 1000, "뒤쪽 remove(size-2) 5000번에 " + ms + "ms: 양방향 탐색이 아닐 수 있음");
              check(tailSide.size() == n - 5_000, "large: remove(size-2) 후 size");
              check(Objects.equals(tailSide.getData(tailSide.size() - 1), n - 1), "large: remove(size-2) 후 마지막 값");
              checkStructure(tailSide, "large remove(size-2)");

              for (int i = 0; i < n; i++) {              // 앞에서부터 전부 삭제: 반환 순서 확인
                Integer got = mine.remove(0);
                check(Objects.equals(got, i), "large: remove(0) 순서 " + i);
              }
              check(mine.isEmpty(), "large: 전부 삭제 후 isEmpty");
              checkStructure(mine, "large drain");

              start = System.nanoTime();
              for (int i = 0; i < n; i++) {
                mine.add(0, i);
              }
              ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 2000, "add(0, v) " + n + "번에 " + ms + "ms: O(1) 이어야 함");
              check(Objects.equals(mine.getData(0), n - 1), "large: add(0,v) getData(0)");
              check(Objects.equals(mine.getData(n - 1), 0), "large: add(0,v) getData(n-1)");
              checkStructure(mine, "large add(0,v)");

              start = System.nanoTime();
              for (int i = 0; i < n; i++) {              // 뒤에서부터 전부 삭제: tail 덕분에 O(1) 이어야 함
                Integer got = mine.remove(mine.size() - 1);
                check(Objects.equals(got, i), "large: 마지막 노드 remove 순서 " + i);
              }
              ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 2000, "마지막 노드 remove " + n + "번에 " + ms + "ms: O(1) 이어야 함");
              check(mine.isEmpty(), "large: 뒤에서 전부 삭제 후 isEmpty");
              checkStructure(mine, "large 뒤에서 전부 삭제 후");
            }

            // ---------- 검증 도구 ----------

            static DoublyLinkedList<Integer> newFilled(int n, List<Integer> ref) {
              DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
              for (int i = 0; i < n; i++) {
                list.add(i + 10);                        // 서로 다른 값 → 순서/연결 버그가 드러남
                ref.add(i + 10);
              }
              return list;
            }

            static void expectList(DoublyLinkedList<Integer> mine, String where, Integer... expected) {
              verify(mine, Arrays.asList(expected), where);
            }

            // size, isEmpty, 모든 getData, 정방향/역방향 순회 값, 내부 연결 구조까지 한 번에 비교
            static void verify(DoublyLinkedList<Integer> mine, List<Integer> ref, String where) {
              check(mine.size() == ref.size(), where + ": size " + mine.size() + " != " + ref.size());
              check(mine.isEmpty() == ref.isEmpty(), where + ": isEmpty");
              for (int i = 0; i < ref.size(); i++) {
                check(Objects.equals(mine.getData(i), ref.get(i)), where + ": getData(" + i + ")");
              }
              checkStructure(mine, where);                // 노드 수가 size 와 같음이 보장된 뒤에 값 순회

              int k = 0;
              for (Node<Integer> cur = mine.head; cur != null; cur = cur.next) {
                check(Objects.equals(cur.data, ref.get(k)), where + ": 정방향 순회 값 (" + k + ")");
                k++;
              }
              k = ref.size() - 1;
              for (Node<Integer> cur = mine.tail; cur != null; cur = cur.prev) {
                check(Objects.equals(cur.data, ref.get(k)), where + ": 역방향 순회 값 (" + k + ")");
                k--;
              }
            }

            // head ~ tail 연결 구조 검증 (값만 비교해서는 잡히지 않는 prev / tail 버그 확인용)
            // head.prev == null, tail.next == null, 정방향·역방향 노드 수 == size, 모든 노드의 prev/next 가 서로 대칭
            static void checkStructure(DoublyLinkedList<Integer> list, String where) {
              int size = list.size();

              if (size == 0) {
                check(list.head == null && list.tail == null, where + ": 빈 리스트인데 head/tail 이 null 이 아님");
                return;
              }

              check(list.head != null && list.tail != null, where + ": size > 0 인데 head/tail 이 null");
              check(list.head.prev == null, where + ": head.prev != null");
              check(list.tail.next == null, where + ": tail.next != null");

              int count = 0;
              Node<Integer> cur = list.head;
              Node<Integer> last = null;

              while (cur != null) {
                check(cur.prev == last, where + ": 정방향 " + count + "번째 노드의 prev 가 직전 노드와 다름");
                last = cur;
                cur = cur.next;
                count++;
                check(count <= size, where + ": 정방향 노드 수가 size 보다 많음 (유실/순환 의심)");
              }
              check(count == size, where + ": head 부터 센 노드 수(" + count + ") != size(" + size + ")");
              check(last == list.tail, where + ": 정방향 마지막 노드 != tail");

              count = 0;
              cur = list.tail;
              Node<Integer> after = null;

              while (cur != null) {
                check(cur.next == after, where + ": 역방향 " + count + "번째 노드의 next 가 직후 노드와 다름");
                after = cur;
                cur = cur.prev;
                count++;
                check(count <= size, where + ": 역방향 노드 수가 size 보다 많음 (유실/순환 의심)");
              }
              check(count == size, where + ": tail 부터 센 노드 수(" + count + ") != size(" + size + ")");
              check(after == list.head, where + ": 역방향 마지막 노드 != head");
            }

            // 범위 밖 index 는 모두 예외여야 하고, 실패한 연산이 size / 구조를 바꾸면 안 됨
            static void checkBounds(DoublyLinkedList<Integer> mine, int size, String where) {
              expectIOOBE(() -> mine.getData(-1), where + ": getData(-1)");
              expectIOOBE(() -> mine.getData(size), where + ": getData(size)");
              expectIOOBE(() -> mine.getData(Integer.MAX_VALUE), where + ": getData(MAX)");
              expectIOOBE(() -> mine.getData(Integer.MIN_VALUE), where + ": getData(MIN)");
              expectIOOBE(() -> mine.set(-1, 0), where + ": set(-1)");
              expectIOOBE(() -> mine.set(size, 0), where + ": set(size)");
              expectIOOBE(() -> mine.set(Integer.MAX_VALUE, 0), where + ": set(MAX)");
              expectIOOBE(() -> mine.remove(-1), where + ": remove(-1)");
              expectIOOBE(() -> mine.remove(size), where + ": remove(size)");
              expectIOOBE(() -> mine.remove(Integer.MAX_VALUE), where + ": remove(MAX)");
              expectIOOBE(() -> mine.add(-1, 0), where + ": add(-1)");
              expectIOOBE(() -> mine.add(size + 1, 0), where + ": add(size+1)");
              expectIOOBE(() -> mine.add(Integer.MAX_VALUE, 0), where + ": add(MAX)");
              expectIOOBE(() -> mine.add(Integer.MIN_VALUE, 0), where + ": add(MIN)");
              check(mine.size() == size, where + ": 예외 발생 후 size 가 변함");
              checkStructure(mine, where + " (예외 발생 후)");
            }

            static String recent(List<String> log) {
              return String.join(", ", log.subList(Math.max(0, log.size() - 8), log.size()));
            }

            static void expectIOOBE(Runnable action, String msg) {
              expectThrows(IndexOutOfBoundsException.class, action, msg);
            }

            static void expectThrows(Class<? extends RuntimeException> type, Runnable action, String msg) {
              try {
                action.run();
              } catch (RuntimeException e) {
                if (type.isInstance(e)) {
                  return;
                }
                throw new AssertionError(msg + ": 기대 예외=" + type.getSimpleName() + ", 실제=" + e, e);
              }
              throw new AssertionError(msg + ": 예외가 발생하지 않음");
            }

            static void check(boolean cond, String msg) {
              if (!cond) {throw new AssertionError(msg);}
            }
            """);
        break;
      }

      case "4": {
        System.out.println("""
            static final Class<? extends RuntimeException> NULL_EXCEPTION = NullPointerException.class;
            static final Class<? extends RuntimeException> EMPTY_EXCEPTION = EmptyStackException.class;
            static final Class<? extends RuntimeException> CAPACITY_EXCEPTION = IllegalArgumentException.class;

            public static void main(String[] args) {
              testConstructor();          // 생성자 용량 검증 (1 미만 거부)
              testEmpty();                // 빈 스택
              testNullPolicy();           // null 입력 거부 + 거부 후 상태 유지
              testRegression();           // 구현 중 나오기 쉬운 버그 재현 시나리오
              testExhaustiveSmall();      // 작은 용량·크기에서 모든 상태의 push/pop/peek (전수 검사)
              testExhaustiveSequences();  // push/pop 모든 조합 (연쇄 버그 확인)
              testRandom();               // ArrayList 와 비교하는 랜덤 테스트
              testLarge();                // 대량 데이터 + 성능(용량 증가 정책)
              System.out.println("ALL PASSED");
            }

            // ---------- 시나리오 테스트 ----------

            // 용량 1 미만은 거부, 1 이상은 허용 (허용된 용량보다 많이 넣어도 정상 증가)
            static void testConstructor() {
              int[] invalid = {0, -1, -2, -100, Integer.MIN_VALUE};
              for (int cap : invalid) {
                expectThrows(CAPACITY_EXCEPTION, () -> new ArrayBasedStack<Integer>(cap), "생성자 capacity=" + cap);
              }

              for (int cap = 1; cap <= 20; cap++) {
                ArrayBasedStack<Integer> s = new ArrayBasedStack<>(cap);
                checkEmpty(s, "생성자 cap=" + cap);
                List<Integer> ref = new ArrayList<>();
                for (int i = 0; i < 50; i++) {
                  s.push(i + 10);
                  ref.add(i + 10);
                }
                verifyAll(s, ref, "생성자 cap=" + cap + " 용량보다 많이 push");
              }
            }

            static void testEmpty() {
              for (int cap = 1; cap <= 4; cap++) {
                ArrayBasedStack<Integer> s = new ArrayBasedStack<>(cap);
                checkEmpty(s, "empty cap=" + cap);
              }
            }

            // 모든 용량 / 크기 (용량이 꽉 찬 상태 포함) 에서 null 입력이 거부되고, 거부된 push 가 상태를 바꾸지 않는지 확인
            static void testNullPolicy() {
              for (int cap = 1; cap <= 4; cap++) {
                for (int n = 0; n <= 10; n++) {
                  String base = "cap=" + cap + ", n=" + n;
                  List<Integer> ref = new ArrayList<>();
                  ArrayBasedStack<Integer> mine = newFilled(cap, n, ref);

                  expectThrows(NULL_EXCEPTION, () -> mine.push(null), base + ": push(null)");
                  expectThrows(NULL_EXCEPTION, () -> mine.push(null), base + ": push(null) 두 번째");
                  verifyAll(mine, ref, base + " null 거부 후");

                  mine.push(1);                           // 거부 이후에도 정상 동작하는지
                  ref.add(1);
                  verifyAll(mine, ref, base + " null 거부 후 push(1)");
                  mine.push(2);
                  ref.add(2);
                  verifyAll(mine, ref, base + " null 거부 후 push(2)");
                }
              }
            }

            // 구현 중 실제로 나오기 쉬운 버그를 그대로 재현하는 시나리오 (실패 위치가 바로 원인을 가리키도록 따로 분리)
            @SuppressWarnings("all")
            static void testRegression() {
              // LIFO 순서
              ArrayBasedStack<Integer> a = new ArrayBasedStack<>(4);
              a.push(1);
              a.push(2);
              a.push(3);
              expectStack(a, "regression: push 1,2,3", 1, 2, 3);
              check(Objects.equals(a.pop(), 3), "regression: pop 반환값 3");
              check(Objects.equals(a.pop(), 2), "regression: pop 반환값 2");
              check(Objects.equals(a.pop(), 1), "regression: pop 반환값 1");
              checkEmpty(a, "regression: 전부 pop 후");

              // peek 은 상태를 바꾸지 않음
              ArrayBasedStack<Integer> b = new ArrayBasedStack<>(2);
              b.push(5);
              check(Objects.equals(b.peek(), 5), "regression: peek 1회");
              check(Objects.equals(b.peek(), 5), "regression: peek 2회 (peek 이 top 을 움직임)");
              check(b.size() == 1, "regression: peek 후 size");
              expectStack(b, "regression: peek 반복 후", 5);

              // 용량이 꽉 찬 상태에서 push -> 증가 후 기존 원소 보존 (1 -> 3 -> 7)
              ArrayBasedStack<Integer> c = new ArrayBasedStack<>(1);
              c.push(1);                                  // 용량이 꽉 참
              c.push(2);                                  // 여기서 증가: 기존 원소가 유지되어야 함
              expectStack(c, "regression: 용량 1 에서 증가", 1, 2);
              c.push(3);
              c.push(4);                                  // 두 번째 증가
              c.push(5);
              expectStack(c, "regression: 두 번째 증가 후", 1, 2, 3, 4, 5);

              // 꽉 찬 상태에서 pop 후 push: 증가 없이 빈 자리 재사용
              ArrayBasedStack<Integer> d = new ArrayBasedStack<>(2);
              d.push(1);
              d.push(2);
              check(Objects.equals(d.pop(), 2), "regression: 꽉 찬 상태 pop 반환값");
              d.push(3);
              expectStack(d, "regression: 꽉 찬 상태에서 pop 후 push", 1, 3);
              d.pop();
              d.pop();
              d.push(4);
              expectStack(d, "regression: 비운 뒤 push", 4);

              // 빈 스택에서 pop / peek 이 여러 번 실패해도 top 이 음수로 내려가지 않음
              @SuppressWarnings("all")
              ArrayBasedStack<Integer> e = new ArrayBasedStack<>(2);
              e.push(1);
              e.pop();
              expectThrows(EMPTY_EXCEPTION, () -> e.pop(), "regression: 빈 스택 pop 1회");
              expectThrows(EMPTY_EXCEPTION, () -> e.pop(), "regression: 빈 스택 pop 2회");
              expectThrows(EMPTY_EXCEPTION, () -> e.peek(), "regression: 빈 스택 peek");
              check(e.size() == 0, "regression: 빈 스택 pop 실패 후 size (음수가 되면 안 됨)");
              check(e.isEmpty(), "regression: 빈 스택 pop 실패 후 isEmpty");
              e.push(2);
              check(e.size() == 1, "regression: 실패 후 push 의 size");
              expectStack(e, "regression: 빈 스택 pop 실패 후 push", 2);

              // 꽉 찬 상태에서 null 이 거부된 뒤에도 정상 동작
              ArrayBasedStack<Integer> f = new ArrayBasedStack<>(1);
              f.push(1);
              expectThrows(NULL_EXCEPTION, () -> f.push(null), "regression: 꽉 찬 상태 push(null)");
              expectStack(f, "regression: 꽉 찬 상태에서 null 거부 후", 1);
              f.push(2);
              expectStack(f, "regression: 꽉 찬 상태에서 null 거부 후 push(2)", 1, 2);

              // 넣은 객체 그대로 (같은 인스턴스) 돌려줘야 함
              @SuppressWarnings("all")
              ArrayBasedStack<String> g = new ArrayBasedStack<>(1);
              String
            """);
        break;
      }

      case "5": {
        System.out.println("""
              static final Class<? extends RuntimeException> NULL_EXCEPTION = NullPointerException.class;
              static final Class<? extends RuntimeException> EMPTY_EXCEPTION = EmptyStackException.class;

              public static void main(String[] args) {
                testEmpty();                // 빈 스택
                testNullPolicy();           // null 입력 거부 + 거부 후 상태 유지
                testRegression();           // 구현 중 실제로 나왔던 버그 재현 시나리오
                testExhaustiveSmall();      // 작은 크기에서 모든 상태의 push/pop/peek (전수 검사)
                testExhaustiveSequences();  // push/pop 모든 조합 (연쇄 버그 확인)
                // testRemovedNodeDetached();  // (선택) pop 한 노드의 next 를 끊도록 구현했다면 주석 해제
                testRandom();               // ArrayList 와 비교하는 랜덤 테스트
                testLarge();                // 대량 데이터 + 성능(O(1) push/pop)
                System.out.println("ALL PASSED");
              }

              // ---------- 시나리오 테스트 ----------

              static void testEmpty() {
                LinkedListBasedStack<Integer> s = new LinkedListBasedStack<>();
                check(s.top == null, "empty: top 은 null 이어야 함");
                checkEmpty(s, "empty");
                checkStructure(s, "empty");
              }

              // n 0~10 에서 null 입력이 거부되고, 거부된 push 가 size / top 을 바꾸지 않는지 확인
              static void testNullPolicy() {
                for (int n = 0; n <= 10; n++) {
                  String base = "n=" + n;
                  List<Integer> ref = new ArrayList<>();
                  LinkedListBasedStack<Integer> mine = newFilled(n, ref);

                  expectThrows(NULL_EXCEPTION, () -> mine.push(null), base + ": push(null)");
                  expectThrows(NULL_EXCEPTION, () -> mine.push(null), base + ": push(null) 두 번째");
                  verify(mine, ref, base + " null 거부 후");

                  mine.push(1);                             // 거부 이후에도 정상 동작하는지
                  ref.add(1);
                  verify(mine, ref, base + " null 거부 후 push(1)");
                  mine.push(2);
                  ref.add(2);
                  verify(mine, ref, base + " null 거부 후 push(2)");
                }
              }

              // 구현 중 실제로 나왔던 버그를 그대로 재현하는 시나리오 (실패 위치가 바로 원인을 가리키도록 따로 분리)
              @SuppressWarnings("all")
              static void testRegression() {
                // push 마다 top 이 새 노드로 이동해야 함 + LIFO 순서
                LinkedListBasedStack<Integer> a = new LinkedListBasedStack<>();
                a.push(1);
                check(Objects.equals(a.peek(), 1), "regression: push(1) 후 peek");
                a.push(2);
                check(Objects.equals(a.peek(), 2), "regression: push(2) 후 peek: top 이 새 노드로 이동하지 않음");
                a.push(3);
                check(Objects.equals(a.peek(), 3), "regression: push(3) 후 peek: top 이 새 노드로 이동하지 않음");
                expectStack(a, "regression: push 1,2,3", 1, 2, 3);
                check(Objects.equals(a.pop(), 3), "regression: pop 반환값 3");
                check(Objects.equals(a.pop(), 2), "regression: pop 반환값 2");
                check(Objects.equals(a.pop(), 1), "regression: pop 반환값 1");
                checkEmpty(a, "regression: 전부 pop 후");

                // 새 노드가 기존 top 을 가리켜야 함 (top.next 방향이 반대로 되면 노드가 유실됨)
                LinkedListBasedStack<Integer> b = new LinkedListBasedStack<>();
                b.push(10);
                b.push(20);
                check(b.top != null, "regression: push 후 top 이 null");
                check(Objects.equals(b.top.data, 20), "regression: top 이 마지막 push 한 노드가 아님");
                check(b.top.next != null, "regression: 두 번째 push 후 top.next 가 null (새 노드가 기존 top 을 가리켜야 함)");
                check(Objects.equals(b.top.next.data, 10), "regression: top.next 가 이전 top 이 아님");
                check(b.top.next.next == null, "regression: 바닥 노드의 next 가 null 이 아님");

                // pop 은 top 을 다음 노드로 옮겨야 함 (옮기지 않으면 같은 값이 계속 반환됨)
                LinkedListBasedStack<Integer> c = new LinkedListBasedStack<>();
                c.push(1);
                c.push(2);
                c.push(3);
                check(Objects.equals(c.pop(), 3), "regression: pop 첫 반환값");
                check(c.size() == 2, "regression: pop 후 size");
                check(Objects.equals(c.peek(), 2), "regression: pop 후 peek: top 이 다음 노드로 이동하지 않음");
                check(Objects.equals(c.pop(), 2), "regression: pop 두 번째 반환값 (같은 값이 반복되면 top 미이동)");
                check(Objects.equals(c.pop(), 1), "regression: pop 세 번째 반환값");
                checkEmpty(c, "regression: pop 3회 후 (size 0 인데 top 이 남아 있으면 안 됨)");

                // peek 은 상태를 바꾸지 않음
                LinkedListBasedStack<Integer> d = new LinkedListBasedStack<>();
                d.push(5);
                check(Objects.equals(d.peek(), 5), "regression: peek 1회");
                check(Objects.equals(d.peek(), 5), "regression: peek 2회 (peek 이 top 을 움직임)");
                check(d.size() == 1, "regression: peek 후 size");
                expectStack(d, "regression: peek 반복 후", 5);

                // 빈 스택에서 pop / peek 이 여러 번 실패해도 size 가 음수로 내려가지 않음
                LinkedListBasedStack<Integer> e = new LinkedListBasedStack<>();
                e.push(1);
                e.pop();
                expectThrows(EMPTY_EXCEPTION, () -> e.pop(), "regression: 빈 스택 pop 1회");
                expectThrows(EMPTY_EXCEPTION, () -> e.pop(), "regression: 빈 스택 pop 2회");
                expectThrows(EMPTY_EXCEPTION, () -> e.peek(), "regression: 빈 스택 peek");
                check(e.size() == 0, "regression: 빈 스택 pop 실패 후 size (음수가 되면 안 됨)");
                check(e.isEmpty(), "regression: 빈 스택 pop 실패 후 isEmpty");
                e.push(2);
                check(e.size() == 1, "regression: 실패 후 push 의 size");
                check(e.top.next == null, "regression: 비운 뒤 push 한 노드의 next 가 null 이 아님 (이전 노드가 남아 있음)");
                expectStack(e, "regression: 빈 스택 pop 실패 후 push", 2);

                // pop 후 push: 이전 노드가 아니라 현재 top 아래에 연결되어야 함
                LinkedListBasedStack<Integer> f = new LinkedListBasedStack<>();
                f.push(1);
                f.push(2);
                check(Objects.equals(f.pop(), 2), "regression: pop 반환값");
                f.push(3);
                expectStack(f, "regression: pop 후 push", 1, 3);
                check(f.top.next != null && Objects.equals(f.top.next.data, 1), "regression: pop 후 push 한 노드가 바닥 노드를 가리켜야 함");

                // 빈 스택에서 null 거부 + 거부 후 size / top 유지
                LinkedListBasedStack<Integer> g = new LinkedListBasedStack<>();
                expectThrows(NULL_EXCEPTION, () -> g.push(null), "regression: 빈 스택 push(null)");
                check(g.size() == 0, "regression: 빈 스택 push(null) 거부 후 size 가 증가함");
                check(g.top == null, "regression: 빈 스택 push(null) 거부 후 top 이 null 이 아님");
                checkEmpty(g, "regression: 빈 스택 null 거부 후");
                g.push(1);
                expectThrows(NULL_EXCEPTION, () -> g.push(null), "regression: size 1 에서 push(null)");
                check(g.size() == 1, "regression: push(null) 거부 후 size 가 증가함");
                expectStack(g, "regression: null 거부 후", 1);
                g.push(2);
                expectStack(g, "regression: null 거부 후 push(2)", 1, 2);

                // 넣은 객체 그대로 (같은 인스턴스) 돌려줘야 함
                LinkedListBasedStack<String> h = new LinkedListBasedStack<>();
                String x = new String("x");
                String y = new String("y");
                h.push(x);
                h.push(y);
                check(h.peek() == y, "regression: peek 은 같은 인스턴스여야 함");
                check(h.pop() == y, "regression: pop 은 같은 인스턴스여야 함 (y)");
                check(h.pop() == x, "regression: pop 은 같은 인스턴스여야 함 (x)");
                check(h.isEmpty(), "regression: 객체 스택 비움");

                // 중복 값 / Integer 캐시 범위를 넘는 값 (== 비교 버그 확인)
                LinkedListBasedStack<Integer> big = new LinkedListBasedStack<>();
                big.push(1000);
                big.push(1000);
                big.push(1000);
                check(Objects.equals(big.pop(), 1000), "regression: 중복 큰 값 pop 1");
                check(Objects.equals(big.pop(), 1000), "regression: 중복 큰 값 pop 2");
                check(Objects.equals(big.pop(), 1000), "regression: 중복 큰 값 pop 3");
                checkEmpty(big, "regression: 중복 큰 값 전부 pop 후");
              }

              // n 0~20 에서 모든 상태에 대해 연산을 검사한다.
              // (빈 스택 / 노드 1개 / 여러 개 / pop 으로 비워진 뒤 재사용 경계가 모두 포함됨)
              @SuppressWarnings("all")
              static void testExhaustiveSmall() {
                for (int n = 0; n <= 20; n++) {
                  String base = "n=" + n;

                  // 채운 직후 + peek 반복 + 추가로 0~25개 더 push
                  for (int extra = 0; extra <= 25; extra++) {
                    List<Integer> ref = new ArrayList<>();
                    LinkedListBasedStack<Integer> mine = newFilled(n, ref);
                    verify(mine, ref, base + " 채운 직후");
                    verify(mine, ref, base + " peek 반복 1");   // verify 안에서 peek 을 호출하므로 반복 호출이 상태를 바꾸지 않는지 확인됨
                    verify(mine, ref, base + " peek 반복 2");
                    for (int i = 0; i < extra; i++) {
                      mine.push(100 + i);
                      ref.add(100 + i);
                    }
                    verify(mine, ref, base + " 추가 push " + extra + "개 후");
                  }

                  // k 번 pop 한 뒤 (k = 0 ~ n) 상태 확인 + 이어서 push
                  for (int k = 0; k <= n; k++) {
                    List<Integer> ref = new ArrayList<>();
                    LinkedListBasedStack<Integer> mine = newFilled(n, ref);
                    for (int i = 0; i < k; i++) {
                      Integer expected = ref.remove(ref.size() - 1);
                      Integer actual = mine.pop();
                      check(Objects.equals(expected, actual), base + " pop " + k + "번 중 " + i + "번째 반환값: 기대=" + expected + ", 실제=" + actual);
                    }
                    verify(mine, ref, base + " pop " + k + "번 후");
                    mine.push(97);                            // pop 으로 비워진 뒤 정상적으로 연결되는지
                    ref.add(97);
                    verify(mine, ref, base + " pop " + k + "번 후 push(97)");
                    mine.push(98);
                    ref.add(98);
                    verify(mine, ref, base + " pop " + k + "번 후 push(98)");
                  }

                  // 전부 pop -> 빈 스택 -> 재사용 (3회 반복)
                  {
                    List<Integer> ref = new ArrayList<>();
                    LinkedListBasedStack<Integer> mine = newFilled(n, ref);
                    for (int round = 0; round < 3; round++) {
                      while (!ref.isEmpty()) {
                        Integer expected = ref.remove(ref.size() - 1);
                        Integer actual = mine.pop();
                        check(Objects.equals(expected, actual), base + " 전부 pop round=" + round + " 반환값: 기대=" + expected + ", 실제=" + actual);
                        verify(mine, ref, base + " 전부 pop round=" + round);
                      }
                      checkEmpty(mine, base + " 전부 pop 후 round=" + round);
                      for (int i = 0; i < n + round; i++) {   // 비워진 뒤 재사용 (stale top 확인)
                        mine.push(i + 30 * round);
                        ref.add(i + 30 * round);
                      }
                      verify(mine, ref, base + " 재사용 후 round=" + round);
                    }
                  }

                  // 현재 크기에서 push / pop 번갈아: 노드 연결이 밀리거나 유실되지 않는지
                  {
                    List<Integer> ref = new ArrayList<>();
                    LinkedListBasedStack<Integer> mine = newFilled(n, ref);
                    for (int i = 0; i < 6; i++) {
                      mine.push(90 + i);                      // push -> pop
                      ref.add(90 + i);
                      verify(mine, ref, base + " 경계 push(" + (90 + i) + ")");
                      Integer expected = ref.remove(ref.size() - 1);
                      check(Objects.equals(mine.pop(), expected), base + " 경계 pop 반환값 " + i);
                      verify(mine, ref, base + " 경계 pop " + i);
                    }
                    for (int i = 0; i < 6; i++) {
                      mine.push(80 + i);                      // push, push -> pop
                      ref.add(80 + i);
                      mine.push(70 + i);
                      ref.add(70 + i);
                      Integer expected = ref.remove(ref.size() - 1);
                      check(Objects.equals(mine.pop(), expected), base + " 경계 push,push,pop 반환값 " + i);
                      verify(mine, ref, base + " 경계 push,push,pop " + i);
                    }
                  }
                }
              }

              // push / pop 길이 12 의 모든 조합 (2^12 가지). 빈 스택에서의 pop 도 포함.
              // (앞 연산이 남긴 잘못된 top / size 상태가 뒤 연산에서 드러나는 버그 확인)
              @SuppressWarnings("all")
              static void testExhaustiveSequences() {
                int len = 12;

                for (int mask = 0; mask < (1 << len); mask++) {
                  LinkedListBasedStack<Integer> mine = new LinkedListBasedStack<>();
                  List<Integer> ref = new ArrayList<>();
                  StringBuilder ops = new StringBuilder();

                  for (int step = 0; step < len; step++) {
                    boolean isPush = ((mask >> step) & 1) == 1;
                    ops.append(isPush ? "push " : "pop ");
                    String where = "연산 순서: " + ops;

                    if (isPush) {
                      mine.push(step + 10);
                      ref.add(step + 10);
                    } else if (ref.isEmpty()) {
                      expectThrows(EMPTY_EXCEPTION, () -> mine.pop(), where + ": 빈 스택 pop");
                    } else {
                      Integer expected = ref.remove(ref.size() - 1);
                      Integer actual = mine.pop();
                      check(Objects.equals(expected, actual), where + ": pop 반환값 기대=" + expected + ", 실제=" + actual);
                    }
                    verify(mine, ref, where);
                  }
                }
              }

              // (선택) pop 된 노드는 next 가 null 이어야 함 (정책 테스트: pop 시 poped.next = null 로 끊도록 구현했다면 사용)
              @SuppressWarnings("all")
              static void testRemovedNodeDetached() {
                for (int n = 1; n <= 6; n++) {
                  LinkedListBasedStack<Integer> mine = newFilled(n, new ArrayList<>());
                  List<Node<Integer>> nodes = new ArrayList<>();   // top -> 바닥 순서
                  for (Node<Integer> cur = mine.top; cur != null; cur = cur.next) {
                    nodes.add(cur);
                  }

                  for (int i = 0; i < n; i++) {
                    mine.pop();
                    check(nodes.get(i).next == null, "n=" + n + " pop " + (i + 1) + "번째: 제거된 노드의 next 가 정리되지 않음");
                  }
                }
              }

              // ArrayList 와 결과를 비교하는 랜덤 테스트 (seed 고정 → 항상 같은 결과로 재현 가능)
              @SuppressWarnings("all")
              static void testRandom() {
                Random r = new Random(1);

                for (int t = 0; t < 1000; t++) {
                  LinkedListBasedStack<Integer> mine = new LinkedListBasedStack<>();
                  List<Integer> ref = new ArrayList<>();
                  List<String> log = new ArrayList<>();

                  try {
                    for (int step = 0; step < 300; step++) {
                      boolean growing = (step / 50) % 2 == 0;   // 50스텝마다 push 위주 <-> pop 위주 (빈 스택 / 재확장 유도)
                      int v = r.nextInt(100);
                      int op = r.nextInt(8);
                      if (growing && op >= 4 && op <= 6 && r.nextInt(3) != 0) {
                        op = r.nextInt(3);
                      }
                      if (!growing && op <= 2 && r.nextInt(3) != 0) {
                        op = 4 + r.nextInt(3);
                      }

                      switch (op) {
                        case 0, 1, 2 -> {                        // push
                          log.add("push(" + v + ")");
                          mine.push(v);
                          ref.add(v);
                        }
                        case 3 -> {                              // peek (빈 스택이면 예외)
                          log.add("peek");
                          if (ref.isEmpty()) {
                            expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), "peek: 빈 스택");
                          } else {
                            Integer expected = ref.get(ref.size() - 1);
                            Integer actual = mine.peek();
                            check(Objects.equals(expected, actual), "peek 값: 기대=" + expected + ", 실제=" + actual);
                          }
                        }
                        case 4, 5, 6 -> {                        // pop (빈 스택이면 예외)
                          log.add("pop");
                          if (ref.isEmpty()) {
                            expectThrows(EMPTY_EXCEPTION, () -> mine.pop(), "pop: 빈 스택");
                          } else {
                            Integer expected = ref.remove(ref.size() - 1);  // int → 인덱스 기준 삭제
                            Integer actual = mine.pop();
                            check(Objects.equals(expected, actual), "pop 반환값: 기대=" + expected + ", 실제=" + actual);
                          }
                        }
                        case 7 -> {                              // null 입력은 거부, 상태는 그대로
                          log.add("push(null)");
                          expectThrows(NULL_EXCEPTION, () -> mine.push(null), "push(null)");
                        }
                      }

                      verify(mine, ref, "step " + step);
                    }
                  } catch (AssertionError | RuntimeException e) {
                    throw new AssertionError("[trial=" + t + ", 연산 " + log.size() + "개 실행] 원인: " + e
                        + " | 마지막 연산: " + recent(log) + " | ref 상태: " + ref, e);
                  }
                }
              }

              @SuppressWarnings("all")
              static void testLarge() {
                int n = 300_000;
                LinkedListBasedStack<Integer> a = new LinkedListBasedStack<>();

                long start = System.nanoTime();
                for (int i = 0; i < n; i++) {
                  a.push(i);
                }
                long ms = (System.nanoTime() - start) / 1_000_000;
                check(ms < 2000, "push " + n + "번에 " + ms + "ms: O(1) 이어야 함 (맨 끝까지 탐색하거나 복사하는지 확인)");
                check(a.size() == n, "large: size");
                check(!a.isEmpty(), "large: isEmpty");
                check(Objects.equals(a.peek(), n - 1), "large: peek");
                checkStructure(a, "large push");

                start = System.nanoTime();
                for (int i = n - 1; i >= 0; i--) {              // 뒤에서부터 전부 pop: 반환 순서 확인
                  if (!Objects.equals(a.peek(), i)) {
                    check(false, "large: peek 순서 " + i);
                  }
                  Integer got = a.pop();
                  if (!Objects.equals(got, i)) {
                    check(false, "large: pop 순서 " + i);
                  }
                }
                ms = (System.nanoTime() - start) / 1_000_000;
                check(ms < 2000, "pop " + n + "번에 " + ms + "ms: O(1) 이어야 함");
                check(a.size() == 0, "large: 전부 pop 후 size");
                checkEmpty(a, "large 전부 pop 후");
                checkStructure(a, "large drain");

                for (int i = 0; i < 1_000; i++) {               // 비워진 뒤 재사용
                  a.push(i * 2);
                }
                checkStructure(a, "large 재사용 push 후");
                for (int i = 999; i >= 0; i--) {
                  check(Objects.equals(a.pop(), i * 2), "large: 재사용 후 pop 순서 " + i);
                }
                checkEmpty(a, "large 재사용 후 전부 pop");

                // 같은 크기 근처에서 push / pop 반복: 매번 순회하거나 복사하면 매우 느려짐
                LinkedListBasedStack<Integer> b = new LinkedListBasedStack<>();
                for (int i = 0; i < 1_000; i++) {
                  b.push(i);
                }
                start = System.nanoTime();
                for (int i = 0; i < 1_000_000; i++) {
                  b.push(i);
                  Integer got = b.pop();
                  if (!Objects.equals(got, i)) {
                    check(false, "large: push/pop 반복 반환값 " + i);
                  }
                }
                ms = (System.nanoTime() - start) / 1_000_000;
                check(ms < 2000, "push/pop 100만 번 반복에 " + ms + "ms: O(1) 이어야 함");
                check(b.size() == 1_000, "large: push/pop 반복 후 size");
                check(Objects.equals(b.peek(), 999), "large: push/pop 반복 후 peek");
                checkStructure(b, "large push/pop 반복 후");

                // 빈 스택 <-> 1개 상태 반복
                LinkedListBasedStack<Integer> c = new LinkedListBasedStack<>();
                start = System.nanoTime();
                for (int i = 0; i < 1_000_000; i++) {
                  c.push(i);
                  Integer got = c.pop();
                  if (!Objects.equals(got, i)) {
                    check(false, "large: 빈 스택 push/pop 반복 반환값 " + i);
                  }
                }
                ms = (System.nanoTime() - start) / 1_000_000;
                check(ms < 2000, "빈 스택 push/pop 100만 번 반복에 " + ms + "ms: O(1) 이어야 함");
                checkEmpty(c, "large 빈 스택 push/pop 반복 후");
              }

              // ---------- 검증 도구 ----------

              static LinkedListBasedStack<Integer> newFilled(int n, List<Integer> ref) {
                LinkedListBasedStack<Integer> s = new LinkedListBasedStack<>();
                for (int i = 0; i < n; i++) {
                  s.push(i + 10);                            // 서로 다른 값 → 순서/연결 버그가 드러남
                  ref.add(i + 10);                           // ref 의 마지막 원소 = 스택의 top
                }
                return s;
              }

              static void expectStack(LinkedListBasedStack<Integer> mine, String where, Integer... bottomToTop) {
                verify(mine, Arrays.asList(bottomToTop), where);
              }

              // size, isEmpty, peek(또는 빈 스택의 예외), 내부 연결 구조와 모든 노드 값(top → 바닥)을 한 번에 비교
              @SuppressWarnings("all")
              static void verify(LinkedListBasedStack<Integer> mine, List<Integer> ref, String where) {
                check(mine.size() == ref.size(), where + ": size " + mine.size() + " != " + ref.size());
                check(mine.isEmpty() == ref.isEmpty(), where + ": isEmpty");
                checkStructure(mine, where);                 // 노드 수가 size 와 같음이 보장된 뒤에 값 순회

                if (ref.isEmpty()) {
                  expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 스택 peek");
                  expectThrows(EMPTY_EXCEPTION, () -> mine.pop(), where + ": 빈 스택 pop");
                  check(mine.size() == 0, where + ": 빈 스택 예외 후 size");
                  check(mine.top == null, where + ": 빈 스택 예외 후 top 이 null 이 아님");
                } else {
                  Integer expected = ref.get(ref.size() - 1);
                  Integer actual = mine.peek();
                  check(Objects.equals(expected, actual), where + ": peek 기대=" + expected + ", 실제=" + actual);
                }

                int k = ref.size() - 1;
                for (Node<Integer> cur = mine.top; cur != null; cur = cur.next) {
                  check(Objects.equals(cur.data, ref.get(k)), where + ": top 부터 순회한 값 (" + k + ")");
                  k--;
                }
              }

              // top ~ 바닥 연결 구조 검증 (size 와 top 이 항상 일치하는지, 노드 유실/순환이 없는지)
              static void checkStructure(LinkedListBasedStack<Integer> s, String where) {
                int size = s.size();

                check(size >= 0, where + ": size 가 음수 (" + size + ")");
                if (size == 0) {
                  check(s.top == null, where + ": size 가 0 인데 top 이 null 이 아님");
                  check(s.isEmpty(), where + ": size 가 0 인데 isEmpty 가 false");
                  return;
                }

                check(s.top != null, where + ": size > 0 인데 top 이 null");
                check(!s.isEmpty(), where + ": size > 0 인데 isEmpty 가 true");

                int count = 0;
                Node<Integer> cur = s.top;

                while (cur != null) {
                  cur = cur.next;
                  count++;
                  check(count <= size, where + ": 노드 수가 size 보다 많음 (순환 의심)");
                }
                check(count == size, where + ": top 부터 센 노드 수(" + count + ") != size(" + size + ") (노드 유실 의심)");
              }

              // 빈 스택은 pop / peek 이 모두 예외여야 하고, 실패한 연산이 상태를 바꾸면 안 됨 (여러 번 반복)
              @SuppressWarnings("all")
              static void checkEmpty(LinkedListBasedStack<Integer> mine, String where) {
                check(mine.isEmpty(), where + ": isEmpty");
                check(mine.size() == 0, where + ": size");
                check(mine.top == null, where + ": top 은 null 이어야 함");
                for (int i = 0; i < 3; i++) {
                  expectThrows(EMPTY_EXCEPTION, () -> mine.pop(), where + ": 빈 스택 pop");
                  expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 스택 peek");
                }
                check(mine.isEmpty(), where + ": 예외 발생 후 isEmpty");
                check(mine.size() == 0, where + ": 예외 발생 후 size 가 변함");
                check(mine.top == null, where + ": 예외 발생 후 top 이 변함");
              }

              static String recent(List<String> log) {
                return String.join(", ", log.subList(Math.max(0, log.size() - 8), log.size()));
              }

              @SuppressWarnings("all")
              static void expectThrows(Class<? extends RuntimeException> type, Runnable action, String msg) {
                try {
                  action.run();
                } catch (RuntimeException e) {
                  if (type.isInstance(e)) {
                    return;
                  }
                  throw new AssertionError(msg + ": 기대 예외=" + type.getSimpleName() + ", 실제=" + e, e);
                }
                throw new AssertionError(msg + ": 예외가 발생하지 않음");
              }

              static void check(boolean cond, String msg) {
                if (!cond) {throw new AssertionError(msg);}
              }
            }
            """);
        break;
      }
      case "6": {
        System.out.println("""
            static final Class<? extends RuntimeException> NULL_EXCEPTION = NullPointerException.class;
            static final Class<? extends RuntimeException> EMPTY_EXCEPTION = NoSuchElementException.class;
            static final Class<? extends RuntimeException> CAPACITY_EXCEPTION = IllegalArgumentException.class;

            public static void main(String[] args) {
              testConstructor();          // 생성자 용량 검증 (1 미만 거부)
              testEmpty();                // 빈 큐
              testNullPolicy();           // null 입력 거부 + 거부 후 내부 상태 유지 (relocation/resize 보다 먼저 검사)
              testRegression();           // 구현 중 나오기 쉬운 버그 재현 시나리오
              testExhaustiveSmall();      // 작은 용량·크기·front 위치에서 모든 상태의 enqueue/dequeue (전수 검사)
              testExhaustiveSequences();  // enqueue/dequeue 모든 조합 (연쇄 버그 확인)
              testRandom();               // ArrayList 와 비교하는 랜덤 테스트
              testLarge();                // 대량 데이터 + 성능(용량 증가 정책)
              // testRelocatePerformance(); // (선택) relocation 조건을 개선(front >= size 등)했다면 주석 해제
              // testResetWhenEmpty();      // (선택) dequeue 로 비워질 때 front/rear 를 0 으로 리셋하도록 구현했다면 주석 해제
              System.out.println("ALL PASSED");
            }

            // ---------- 시나리오 테스트 ----------

            // 용량 1 미만은 거부, 1 이상은 허용 (허용된 용량보다 많이 넣어도 정상 증가)
            static void testConstructor() {
              int[] invalid = {0, -1, -2, -100, Integer.MIN_VALUE};
              for (int cap : invalid) {
                expectThrows(CAPACITY_EXCEPTION, () -> new DynamicArrayBasedLinearQueue<Integer>(cap), "생성자 capacity=" + cap);
              }

              for (int cap = 1; cap <= 20; cap++) {
                DynamicArrayBasedLinearQueue<Integer> q = new DynamicArrayBasedLinearQueue<>(cap);
                checkEmpty(q, "생성자 cap=" + cap);
                List<Integer> ref = new ArrayList<>();
                for (int i = 0; i < 50; i++) {
                  q.enqueue(i + 10);
                  ref.add(i + 10);
                  verify(q, ref, "생성자 cap=" + cap + " 용량보다 많이 enqueue " + (i + 1) + "개");
                }
                drainCheck(q, ref, "생성자 cap=" + cap);
              }
            }

            static void testEmpty() {
              for (int cap = 1; cap <= 4; cap++) {
                DynamicArrayBasedLinearQueue<Integer> q = new DynamicArrayBasedLinearQueue<>(cap);
                checkEmpty(q, "empty cap=" + cap);
              }
            }

            // 모든 용량 / 크기 / front 위치 (rear 가 배열 끝이고 front > 0 인 relocation 직전 상태 포함) 에서
            // null 입력이 거부되고, 거부된 enqueue 가 relocation / resize 를 먼저 수행하거나 상태를 바꾸지 않는지 확인
            static void testNullPolicy() {
              for (int cap = 1; cap <= 4; cap++) {
                for (int n = 0; n <= 10; n++) {
                  for (int k = 0; k <= n; k++) {
                    String base = "cap=" + cap + ", n=" + n + ", k=" + k;
                    List<Integer> ref = new ArrayList<>();
                    DynamicArrayBasedLinearQueue<Integer> mine = newShifted(cap, n, k, ref);

                    Object[] arrayBefore = mine.queue;
                    int frontBefore = mine.front;
                    int rearBefore = mine.rear;
                    int capacityBefore = mine.capacity;

                    expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), base + ": enqueue(null)");
                    expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), base + ": enqueue(null) 두 번째");
                    check(mine.queue == arrayBefore && mine.front == frontBefore && mine.rear == rearBefore && mine.capacity == capacityBefore,
                        base + ": null 거부 전에 relocation/resize 가 먼저 수행됨 (null 검사는 가장 먼저 해야 함)");
                    verify(mine, ref, base + " null 거부 후");

                    mine.enqueue(1);                          // 거부 이후에도 정상 동작하는지
                    ref.add(1);
                    verify(mine, ref, base + " null 거부 후 enqueue(1)");
                    mine.enqueue(2);
                    ref.add(2);
                    drainCheck(mine, ref, base + " null 거부 후 enqueue(2)");
                  }
                }
              }
            }

            // 구현 중 실제로 나오기 쉬운 버그를 그대로 재현하는 시나리오 (실패 위치가 바로 원인을 가리키도록 따로 분리)
            @SuppressWarnings("all")
            static void testRegression() {
              // FIFO 순서
              DynamicArrayBasedLinearQueue<Integer> a = new DynamicArrayBasedLinearQueue<>(4);
              a.enqueue(1);
              a.enqueue(2);
              a.enqueue(3);
              expectQueue(a, "regression: enqueue 1,2,3", 1, 2, 3);
              check(Objects.equals(a.dequeue(), 1), "regression: dequeue 반환값 1");
              check(Objects.equals(a.dequeue(), 2), "regression: dequeue 반환값 2");
              check(Objects.equals(a.dequeue(), 3), "regression: dequeue 반환값 3");
              checkEmpty(a, "regression: 전부 dequeue 후");

              // peek 은 상태를 바꾸지 않음
              DynamicArrayBasedLinearQueue<Integer> b = new DynamicArrayBasedLinearQueue<>(2);
              b.enqueue(5);
              check(Objects.equals(b.peek(), 5), "regression: peek 1회");
              check(Objects.equals(b.peek(), 5), "regression: peek 2회 (peek 이 front 를 움직임)");
              check(b.size() == 1, "regression: peek 후 size");
              expectQueue(b, "regression: peek 반복 후", 5);

              // 가득 찬 상태 (front == 0) 에서 enqueue -> relocation 이 아니라 resize (1 -> 2 -> 4 -> 8)
              DynamicArrayBasedLinearQueue<Integer> c = new DynamicArrayBasedLinearQueue<>(1);
              c.enqueue(1);
              check(c.capacity == 1, "regression: 용량 1 에서 첫 enqueue 후 capacity");
              c.enqueue(2);                               // 여기서 증가: 기존 원소가 유지되어야 함
              check(c.capacity == 2, "regression: 1 -> 2 증가 (2배)");
              expectQueue(c, "regression: 용량 1 에서 증가", 1, 2);
              c.enqueue(3);
              check(c.capacity == 4, "regression: 2 -> 4 증가 (2배)");
              c.enqueue(4);
              c.enqueue(5);
              check(c.capacity == 8, "regression: 4 -> 8 증가 (2배)");
              expectQueue(c, "regression: 두 번째 증가 후", 1, 2, 3, 4, 5);

              // rear == capacity 이고 front > 0 이면 resize 가 아니라 relocation (앞으로 당김)
              DynamicArrayBasedLinearQueue<Integer> d = new DynamicArrayBasedLinearQueue<>(4);
              d.enqueue(1);
              d.enqueue(2);
              d.enqueue(3);
              d.enqueue(4);
              check(Objects.equals(d.dequeue(), 1), "regression: relocation 준비 dequeue 1");
              check(Objects.equals(d.dequeue(), 2), "regression: relocation 준비 dequeue 2");   // front=2, rear=4
              d.enqueue(5);                               // relocation 발생
              check(d.capacity == 4, "regression: 앞에 빈 공간이 있으면 resize 가 아니라 relocation 이어야 함");
              check(d.front == 0 && d.rear == 3, "regression: relocation 후 front=0, rear=size+1 이어야 함 (front=" + d.front + ", rear=" + d.rear + ")");
              expectQueue(d, "regression: relocation 후", 3, 4, 5);
              d.enqueue(6);                               // 정확히 가득 참 (이때는 아직 resize 아님)
              check(d.capacity == 4, "regression: 가득 찼더라도 그 시점에 resize 하면 안 됨 (다음 enqueue 에서)");
              expectQueue(d, "regression: 가득 찬 상태", 3, 4, 5, 6);
              d.enqueue(7);                               // 가득 찬 상태에서 enqueue -> resize
              check(d.capacity == 8, "regression: 가득 찬 상태에서 enqueue 시 resize");
              expectQueue(d, "regression: relocation 후 resize", 3, 4, 5, 6, 7);

              // relocation 후 옛 위치 [size, 이전 rear) 의 참조가 정리되어야 함 (front >= size 인 경우)
              DynamicArrayBasedLinearQueue<Integer> e = new DynamicArrayBasedLinearQueue<>(5);
              for (int i = 1; i <= 5; i++) {
                e.enqueue(i);
              }
              for (int i = 1; i <= 3; i++) {
                check(Objects.equals(e.dequeue(), i), "regression: stale 준비 dequeue " + i);   // front=3, rear=5, size=2
              }
              e.enqueue(6);                               // relocation: [4,5,6,null,null] 이어야 함
              expectQueue(e, "regression: relocation(front >= size) 후", 4, 5, 6);
              check(e.queue[3] == null && e.queue[4] == null, "regression: relocation 후 이전 위치에 참조가 남음 (stale reference, front >= size)");

              // relocation 후 옛 위치 참조 정리 (front < size 인 경우: 복사 결과와 겹치지 않는 구간만 정리)
              DynamicArrayBasedLinearQueue<Integer> f = new DynamicArrayBasedLinearQueue<>(6);
              for (int i = 1; i <= 6; i++) {
                f.enqueue(i);
              }
              check(Objects.equals(f.dequeue(), 1), "regression: stale2 준비 dequeue 1");
              check(Objects.equals(f.dequeue(), 2), "regression: stale2 준비 dequeue 2");   // front=2, rear=6, size=4
              f.enqueue(7);                               // relocation: [3,4,5,6,7,null] 이어야 함
              expectQueue(f, "regression: relocation(front < size) 후", 3, 4, 5, 6, 7);
              check(f.queue[5] == null, "regression: relocation 후 이전 위치에 참조가 남음 (stale reference, front < size)");

              // dequeue 한 칸은 null 로 정리 (Loitering Object)
              DynamicArrayBasedLinearQueue<Integer> g = new DynamicArrayBasedLinearQueue<>(3);
              g.enqueue(1);
              g.enqueue(2);
              check(Objects.equals(g.dequeue(), 1), "regression: dequeue 반환값");
              check(g.queue[0] == null, "regression: dequeue 한 칸이 null 로 정리되지 않음 (Loitering Object)");
              expectQueue(g, "regression: dequeue 후", 2);

              // 비어 있는데 front == rear == capacity 인 상태 (size == 0): resize 가 아니라 relocation 으로 처리
              DynamicArrayBasedLinearQueue<Integer> h = new DynamicArrayBasedLinearQueue<>(2);
              h.enqueue(1);
              h.enqueue(2);
              check(Objects.equals(h.dequeue(), 1), "regression: 빈 큐 끝 준비 dequeue 1");
              check(Objects.equals(h.dequeue(), 2), "regression: 빈 큐 끝 준비 dequeue 2");
              checkEmpty(h, "regression: front == rear == capacity 인 빈 큐");
              h.enqueue(3);
              check(h.capacity == 2, "regression: 빈 큐인데 rear == capacity 라는 이유로 resize 함");
              check(h.front == 0 && h.rear == 1, "regression: 빈 큐 relocation 후 front=0, rear=1 이어야 함 (front=" + h.front + ", rear=" + h.rear + ")");
              expectQueue(h, "regression: 빈 큐 끝에서 enqueue", 3);
              h.enqueue(4);
              expectQueue(h, "regression: 빈 큐 끝에서 enqueue 두 번", 3, 4);

              // 빈 큐에서 dequeue / peek 이 여러 번 실패해도 front 가 움직이거나 size 가 음수가 되지 않음

              DynamicArrayBasedLinearQueue<Integer> j = new DynamicArrayBasedLinearQueue<>(2);
              j.enqueue(1);
              j.dequeue();
              expectThrows(EMPTY_EXCEPTION, () -> j.dequeue(), "regression: 빈 큐 dequeue 1회");
              expectThrows(EMPTY_EXCEPTION, () -> j.dequeue(), "regression: 빈 큐 dequeue 2회");
              expectThrows(EMPTY_EXCEPTION, () -> j.peek(), "regression: 빈 큐 peek");
              check(j.size() == 0, "regression: 빈 큐 dequeue 실패 후 size (음수가 되면 안 됨)");
              check(j.isEmpty(), "regression: 빈 큐 dequeue 실패 후 isEmpty");
              j.enqueue(2);
              check(j.size() == 1, "regression: 실패 후 enqueue 의 size");
              expectQueue(j, "regression: 빈 큐 dequeue 실패 후 enqueue", 2);

              // 만석 근처에서 dequeue -> enqueue 반복 (relocation 이 연속으로 일어나도 값이 밀리거나 유실되지 않음)
              List<Integer> refK = new ArrayList<>();
              DynamicArrayBasedLinearQueue<Integer> k = newFilled(3, 3, refK);
              for (int i = 0; i < 10; i++) {
                Integer expected = refK.remove(0);
                check(Objects.equals(k.dequeue(), expected), "regression: 만석 근처 반복 dequeue 반환값 " + i);
                verify(k, refK, "regression: 만석 근처 반복 dequeue " + i);
                k.enqueue(50 + i);
                refK.add(50 + i);
                verify(k, refK, "regression: 만석 근처 반복 enqueue " + i);
              }

              // 넣은 객체 그대로 (같은 인스턴스) 돌려줘야 함
              DynamicArrayBasedLinearQueue<String> s = new DynamicArrayBasedLinearQueue<>(1);
              String x = new String("x");
              String y = new String("y");
              s.enqueue(x);
              s.enqueue(y);
              check(s.peek() == x, "regression: peek 은 같은 인스턴스여야 함");
              check(s.dequeue() == x, "regression: dequeue 는 같은 인스턴스여야 함 (x)");
              check(s.dequeue() == y, "regression: dequeue 는 같은 인스턴스여야 함 (y)");
              check(s.isEmpty(), "regression: 객체 큐 비움");

              // 중복 값 / Integer 캐시 범위를 넘는 값 (== 비교 버그 확인)
              DynamicArrayBasedLinearQueue<Integer> m = new DynamicArrayBasedLinearQueue<>(1);
              m.enqueue(1000);
              m.enqueue(1000);
              m.enqueue(1000);
              check(Objects.equals(m.dequeue(), 1000), "regression: 중복 큰 값 dequeue 1");
              check(Objects.equals(m.dequeue(), 1000), "regression: 중복 큰 값 dequeue 2");
              check(Objects.equals(m.dequeue(), 1000), "regression: 중복 큰 값 dequeue 3");
              checkEmpty(m, "regression: 중복 큰 값 전부 dequeue 후");
            }

            // cap 1~8, n 0~20, k 0~n (n 개 넣고 k 개 뺀 상태 = front 가 k 만큼 밀려 있음) 의 모든 조합에서 연산을 검사한다.
            // (용량이 꽉 찬 상태 / rear 가 배열 끝인 상태 / 앞에 빈 공간이 있는 상태 / 빈 큐 / 증가 직후 상태가 모두 포함됨)
            @SuppressWarnings("all")
            static void testExhaustiveSmall() {
              for (int cap = 1; cap <= 8; cap++) {
                for (int n = 0; n <= 20; n++) {
                  for (int k = 0; k <= n; k++) {
                    String base = "cap=" + cap + ", n=" + n + ", k=" + k;

                    // (1) 준비 상태에서 25개 더 enqueue (relocation / resize 가 여러 번 일어나는 구간 포함)
                    {
                      List<Integer> ref = new ArrayList<>();
                      DynamicArrayBasedLinearQueue<Integer> mine = newShifted(cap, n, k, ref);
                      verify(mine, ref, base + " 준비 직후");
                      for (int i = 0; i < 25; i++) {
                        mine.enqueue(100 + i);
                        ref.add(100 + i);
                        verify(mine, ref, base + " 추가 enqueue " + (i + 1) + "개 후");
                      }
                      drainCheck(mine, ref, base + " 추가 enqueue 후 전체 확인");
                    }

                    // (2) dequeue -> enqueue 번갈아 (큐 크기를 유지한 채 front/rear 가 배열 끝을 계속 넘나듦)
                    {
                      List<Integer> ref = new ArrayList<>();
                      DynamicArrayBasedLinearQueue<Integer> mine = newShifted(cap, n, k, ref);
                      for (int i = 0; i < 30; i++) {
                        if (!ref.isEmpty()) {
                          Integer expected = ref.remove(0);
                          Integer actual = mine.dequeue();
                          check(Objects.equals(expected, actual), base + " 번갈아 " + i + " dequeue 반환값: 기대=" + expected + ", 실제=" + actual);
                          verify(mine, ref, base + " 번갈아 " + i + " dequeue 후");
                        }
                        mine.enqueue(200 + i);
                        ref.add(200 + i);
                        verify(mine, ref, base + " 번갈아 " + i + " enqueue 후");
                      }
                      drainCheck(mine, ref, base + " 번갈아 후 전체 확인");
                    }

                    // (3) enqueue, enqueue, dequeue 반복 (크기가 점점 늘어나며 relocation 과 resize 가 섞임)
                    {
                      List<Integer> ref = new ArrayList<>();
                      DynamicArrayBasedLinearQueue<Integer> mine = newShifted(cap, n, k, ref);
                      for (int i = 0; i < 10; i++) {
                        mine.enqueue(300 + 2 * i);
                        ref.add(300 + 2 * i);
                        mine.enqueue(301 + 2 * i);
                        ref.add(301 + 2 * i);
                        Integer expected = ref.remove(0);
                        Integer actual = mine.dequeue();
                        check(Objects.equals(expected, actual), base + " enq,enq,deq " + i + " 반환값: 기대=" + expected + ", 실제=" + actual);
                        verify(mine, ref, base + " enq,enq,deq " + i);
                      }
                      drainCheck(mine, ref, base + " enq,enq,deq 후 전체 확인");
                    }

                    // (4) 전부 dequeue -> 빈 큐 -> 재사용 (3회 반복)
                    {
                      List<Integer> ref = new ArrayList<>();
                      DynamicArrayBasedLinearQueue<Integer> mine = newShifted(cap, n, k, ref);
                      for (int round = 0; round < 3; round++) {
                        while (!ref.isEmpty()) {
                          Integer expected = ref.remove(0);
                          Integer actual = mine.dequeue();
                          check(Objects.equals(expected, actual), base + " 전부 dequeue round=" + round + " 반환값: 기대=" + expected + ", 실제=" + actual);
                          verify(mine, ref, base + " 전부 dequeue round=" + round);
                        }
                        checkEmpty(mine, base + " 전부 dequeue 후 round=" + round);
                        for (int i = 0; i < n + round + 1; i++) {   // 비워진 뒤 재사용
                          mine.enqueue(i + 30 * round);
                          ref.add(i + 30 * round);
                        }
                        verify(mine, ref, base + " 재사용 후 round=" + round);
                      }
                      drainCheck(mine, ref, base + " 재사용 후 전체 확인");
                    }
                  }
                }
              }
            }

            // cap 1~4 에서 enqueue / dequeue 길이 12 의 모든 조합 (2^12 가지). 빈 큐에서의 dequeue 도 포함.
            // (앞 연산이 남긴 잘못된 내부 상태가 뒤 연산에서 드러나는 버그 확인)
            @SuppressWarnings("all")
            static void testExhaustiveSequences() {
              int len = 12;

              for (int cap = 1; cap <= 4; cap++) {
                for (int mask = 0; mask < (1 << len); mask++) {
                  DynamicArrayBasedLinearQueue<Integer> mine = new DynamicArrayBasedLinearQueue<>(cap);
                  List<Integer> ref = new ArrayList<>();
                  StringBuilder ops = new StringBuilder();

                  for (int step = 0; step < len; step++) {
                    boolean isEnqueue = ((mask >> step) & 1) == 1;
                    ops.append(isEnqueue ? "enqueue " : "dequeue ");
                    String where = "cap=" + cap + ", 연산 순서: " + ops;

                    if (isEnqueue) {
                      mine.enqueue(step + 10);
                      ref.add(step + 10);
                    } else if (ref.isEmpty()) {
                      expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), where + ": 빈 큐 dequeue");
                    } else {
                      Integer expected = ref.remove(0);
                      Integer actual = mine.dequeue();
                      check(Objects.equals(expected, actual), where + ": dequeue 반환값 기대=" + expected + ", 실제=" + actual);
                    }
                    verify(mine, ref, where);
                  }
                  drainCheck(mine, ref, "cap=" + cap + ", 연산 순서: " + ops + " (전체 확인)");
                }
              }
            }

            // ArrayList 와 결과를 비교하는 랜덤 테스트 (seed 고정 → 항상 같은 결과로 재현 가능)
            @SuppressWarnings("all")
            static void testRandom() {
              Random r = new Random(1);
              int[] caps = {1, 2, 3, 5, 16};

              for (int t = 0; t < 1000; t++) {
                int cap = caps[t % caps.length];
                DynamicArrayBasedLinearQueue<Integer> mine = new DynamicArrayBasedLinearQueue<>(cap);
                List<Integer> ref = new ArrayList<>();
                List<String> log = new ArrayList<>();

                try {
                  for (int step = 0; step < 300; step++) {
                    boolean growing = (step / 50) % 2 == 0;   // 50스텝마다 enqueue 위주 <-> dequeue 위주 (빈 큐 / 재확장 유도)
                    int v = r.nextInt(100);
                    int op = r.nextInt(10);
                    if (growing && op >= 4 && op <= 6 && r.nextInt(3) != 0) {
                      op = r.nextInt(3);
                    }
                    if (growing && op == 8) {
                      op = r.nextInt(3);
                    }
                    if (!growing && op <= 2 && r.nextInt(3) != 0) {
                      op = 4 + r.nextInt(3);
                    }

                    switch (op) {
                      case 0, 1, 2 -> {                        // enqueue
                        log.add("enqueue(" + v + ")");
                        mine.enqueue(v);
                        ref.add(v);
                      }
                      case 3 -> {                              // peek (빈 큐면 예외)
                        log.add("peek");
                        if (ref.isEmpty()) {
                          expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), "peek: 빈 큐");
                        } else {
                          Integer expected = ref.get(0);
                          Integer actual = mine.peek();
                          check(Objects.equals(expected, actual), "peek 값: 기대=" + expected + ", 실제=" + actual);
                        }
                      }
                      case 4, 5, 6 -> {                        // dequeue (빈 큐면 예외)
                        log.add("dequeue");
                        if (ref.isEmpty()) {
                          expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), "dequeue: 빈 큐");
                        } else {
                          Integer expected = ref.remove(0);    // int → 인덱스 기준 삭제
                          Integer actual = mine.dequeue();
                          check(Objects.equals(expected, actual), "dequeue 반환값: 기대=" + expected + ", 실제=" + actual);
                        }
                      }
                      case 7 -> {                              // null 입력은 거부, 상태는 그대로
                        log.add("enqueue(null)");
                        expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), "enqueue(null)");
                      }
                      case 8 -> {                              // 전부 dequeue (빈 큐 상태 / 배열 끝에서 비워지는 상태 유도)
                        log.add("전부 dequeue(" + ref.size() + "개)");
                        while (!ref.isEmpty()) {
                          Integer expected = ref.remove(0);
                          Integer actual = mine.dequeue();
                          check(Objects.equals(expected, actual), "전부 dequeue 반환값: 기대=" + expected + ", 실제=" + actual);
                        }
                      }
                      case 9 -> {                              // enqueue 직후 dequeue (크기 유지 + front/rear 이동)
                        log.add("enqueue(" + v + ") 후 dequeue");
                        mine.enqueue(v);
                        ref.add(v);
                        Integer expected = ref.remove(0);
                        Integer actual = mine.dequeue();
                        check(Objects.equals(expected, actual), "enqueue 후 dequeue 반환값: 기대=" + expected + ", 실제=" + actual);
                      }
                    }

                    verify(mine, ref, "step " + step);
                  }
                  drainCheck(mine, ref, "trial 종료 후 전체 확인");
                } catch (AssertionError | RuntimeException e) {
                  throw new AssertionError("[trial=" + t + ", cap=" + cap + ", 연산 " + log.size() + "개 실행] 원인: " + e
                      + " | 마지막 연산: " + recent(log) + " | ref 상태: " + ref, e);
                }
              }
            }

            @SuppressWarnings("all")
            static void testLarge() {
              int n = 300_000;
              DynamicArrayBasedLinearQueue<Integer> a = new DynamicArrayBasedLinearQueue<>(1);

              long start = System.nanoTime();
              for (int i = 0; i < n; i++) {
                a.enqueue(i);
              }
              long ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 1000, "enqueue " + n + "번에 " + ms + "ms: 용량 증가가 2배 방식(amortized O(1))이 아닐 수 있음");
              check(a.size() == n, "large: size");
              check(!a.isEmpty(), "large: isEmpty");
              check(Objects.equals(a.peek(), 0), "large: peek");
              checkBasicStructure(a, "large enqueue 후");

              for (int i = 0; i < n; i++) {               // 앞에서부터 전부 dequeue: 반환 순서 확인
                check(Objects.equals(a.peek(), i), "large: peek 순서 " + i);
                Integer got = a.dequeue();
                check(Objects.equals(got, i), "large: dequeue 순서 " + i);
              }
              check(a.size() == 0, "large: 전부 dequeue 후 size");
              checkEmpty(a, "large 전부 dequeue 후");

              for (int i = 0; i < 1_000; i++) {           // 비워진 뒤 재사용
                a.enqueue(i * 2);
              }
              for (int i = 0; i < 1_000; i++) {
                check(Objects.equals(a.dequeue(), i * 2), "large: 재사용 후 dequeue 순서 " + i);
              }
              checkEmpty(a, "large 재사용 후 전부 dequeue");

              // 큰 크기에서 relocation 이 한 번 일어나도 순서와 값이 유지되는지
              DynamicArrayBasedLinearQueue<Integer> d = new DynamicArrayBasedLinearQueue<>(100_000);
              for (int i = 0; i < 100_000; i++) {
                d.enqueue(i);
              }
              for (int i = 0; i < 50_000; i++) {
                check(Objects.equals(d.dequeue(), i), "large: relocation 준비 dequeue " + i);
              }
              for (int i = 0; i < 50_000; i++) {          // 첫 enqueue 에서 relocation 발생
                d.enqueue(100_000 + i);
              }
              check(d.size() == 100_000, "large: relocation 후 size");
              checkBasicStructure(d, "large relocation 후");
              for (int i = 0; i < 100_000; i++) {
                check(Objects.equals(d.dequeue(), 50_000 + i), "large: relocation 후 dequeue 순서 " + i);
              }
              checkEmpty(d, "large relocation 후 전부 dequeue");

              // 크기 1,000 을 유지한 채 enqueue / dequeue 100만 번 반복: 배열 끝을 계속 넘나듦
              DynamicArrayBasedLinearQueue<Integer> b = new DynamicArrayBasedLinearQueue<>(1);
              for (int i = 0; i < 1_000; i++) {
                b.enqueue(i);
              }
              start = System.nanoTime();
              for (int i = 0; i < 1_000_000; i++) {
                b.enqueue(1_000 + i);
                Integer got = b.dequeue();
                if (!Objects.equals(got, i)) {
                  check(false, "large: enqueue/dequeue 반복 반환값 " + i);
                }
              }
              ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 2000, "크기 1,000 유지 enqueue/dequeue 100만 번 반복에 " + ms + "ms: relocation 이 과도하게 일어날 수 있음");
              check(b.size() == 1_000, "large: enqueue/dequeue 반복 후 size");
              check(Objects.equals(b.peek(), 1_000_000), "large: enqueue/dequeue 반복 후 peek");
              checkBasicStructure(b, "large enqueue/dequeue 반복 후");

              // 빈 큐 <-> 1개 상태 반복 (용량 1): 빈 큐의 relocation 은 O(1) 이어야 함
              DynamicArrayBasedLinearQueue<Integer> c = new DynamicArrayBasedLinearQueue<>(1);
              start = System.nanoTime();
              for (int i = 0; i < 1_000_000; i++) {
                c.enqueue(i);
                Integer got = c.dequeue();
                if (!Objects.equals(got, i)) {
                  check(false, "large: 용량 1 enqueue/dequeue 반복 반환값 " + i);
                }
              }
              ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 1000, "용량 1 enqueue/dequeue 100만 번 반복에 " + ms + "ms: O(1) 이어야 함");
              checkEmpty(c, "large 용량 1 enqueue/dequeue 반복 후");
            }

            // (선택) 만석 근처에서 dequeue -> enqueue 반복 시 relocation 이 매번 O(n) 복사가 되지 않는지 확인
            // 원래 방식 (rear == capacity && front > 0 이면 무조건 relocation) 은 이 테스트에서 실패하는 것이 정상.
            // relocation 조건을 개선 (예: front >= size 일 때만 relocation, 아니면 resize) 했을 때만 주석 해제해서 사용
            @SuppressWarnings("all")
            static void testRelocatePerformance() {
              int n = 50_000;
              DynamicArrayBasedLinearQueue<Integer> a = new DynamicArrayBasedLinearQueue<>(n);
              for (int i = 0; i < n; i++) {
                a.enqueue(i);                             // 용량이 정확히 가득 찬 상태
              }

              long start = System.nanoTime();
              for (int i = 0; i < 200_000; i++) {
                Integer got = a.dequeue();
                if (!Objects.equals(got, i)) {
                  check(false, "relocate 성능: dequeue 반환값 " + i);
                }
                a.enqueue(n + i);
                if (i % 1_000 == 0) {                     // 느린 구현은 끝까지 기다리지 않고 중간에 실패 처리
                  long elapsed = (System.nanoTime() - start) / 1_000_000;
                  check(elapsed < 1000, "만석 근처 dequeue/enqueue " + i + "번 반복에 이미 " + elapsed + "ms: enqueue 마다 O(n) relocation 이 일어나는 중");
                }
              }
              long ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 1000, "만석 근처 dequeue/enqueue 20만 번 반복에 " + ms + "ms: relocation 이 amortized O(1) 이어야 함");
              check(a.size() == n, "relocate 성능: 반복 후 size");
              check(Objects.equals(a.peek(), 200_000), "relocate 성능: 반복 후 peek");
              checkBasicStructure(a, "relocate 성능 반복 후");
            }

            // (선택) dequeue 로 큐가 비면 front / rear 를 0 으로 리셋하도록 구현했을 때만 주석 해제해서 사용
            @SuppressWarnings("all")
            static void testResetWhenEmpty() {
              for (int cap = 1; cap <= 5; cap++) {
                for (int n = 1; n <= 10; n++) {
                  for (int k = 0; k < n; k++) {
                    List<Integer> ref = new ArrayList<>();
                    DynamicArrayBasedLinearQueue<Integer> mine = newShifted(cap, n, k, ref);
                    while (!ref.isEmpty()) {
                      ref.remove(0);
                      mine.dequeue();
                    }
                    check(mine.front == 0 && mine.rear == 0,
                        "cap=" + cap + ", n=" + n + ", k=" + k + ": 비워진 뒤 front/rear 가 0 이 아님 (front=" + mine.front + ", rear=" + mine.rear + ")");
                    checkEmpty(mine, "cap=" + cap + ", n=" + n + ", k=" + k + " 비워진 뒤");
                  }
                }
              }
            }

            // ---------- 검증 도구 ----------

            static DynamicArrayBasedLinearQueue<Integer> newFilled(int cap, int n, List<Integer> ref) {
              DynamicArrayBasedLinearQueue<Integer> q = new DynamicArrayBasedLinearQueue<>(cap);
              for (int i = 0; i < n; i++) {
                q.enqueue(i + 10);                       // 서로 다른 값 → 밀림/덮어쓰기 버그가 드러남
                ref.add(i + 10);                         // ref 의 첫 원소 = 큐의 front
              }
              return q;
            }

            // n 개를 enqueue 한 뒤 k 개를 dequeue 한 상태 (front 가 k 만큼 밀려 있고, rear 가 배열 끝에 닿아 있을 수 있음)
            @SuppressWarnings("all")
            static DynamicArrayBasedLinearQueue<Integer> newShifted(int cap, int n, int k, List<Integer> ref) {
              DynamicArrayBasedLinearQueue<Integer> q = newFilled(cap, n, ref);
              for (int i = 0; i < k; i++) {
                Integer expected = ref.remove(0);        // int → 인덱스 기준 삭제
                Integer actual = q.dequeue();
                check(Objects.equals(expected, actual), "준비 단계 dequeue 반환값: 기대=" + expected + ", 실제=" + actual);
              }
              return q;
            }

            static void expectQueue(DynamicArrayBasedLinearQueue<Integer> mine, String where, Integer... frontToRear) {
              verify(mine, Arrays.asList(frontToRear), where);
            }

            // size, isEmpty, peek(또는 빈 큐의 예외), 내부 배열 구조까지 한 번에 비교 (큐 상태를 바꾸지 않음)
            @SuppressWarnings("all")
            static void verify(DynamicArrayBasedLinearQueue<Integer> mine, List<Integer> ref, String where) {
              check(mine.size() == ref.size(), where + ": size " + mine.size() + " != " + ref.size());
              check(mine.isEmpty() == ref.isEmpty(), where + ": isEmpty");
              if (ref.isEmpty()) {
                expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 큐 peek");
                expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), where + ": 빈 큐 dequeue");
                check(mine.size() == 0, where + ": 빈 큐 예외 후 size");
              } else {
                Integer expected = ref.get(0);
                Integer actual = mine.peek();
                check(Objects.equals(expected, actual), where + ": peek 기대=" + expected + ", 실제=" + actual);
                check(Objects.equals(expected, mine.peek()), where + ": peek 을 반복하면 값이 바뀜");
                check(mine.size() == ref.size(), where + ": peek 후 size 가 변함");
              }
              checkStructure(mine, ref, where);
            }

            // verify + 큐 안의 원소 전부를 dequeue 로 꺼내 ref 와 비교 (호출 후 mine 은 비어 있음, ref 는 변경하지 않음)
            static void drainCheck(DynamicArrayBasedLinearQueue<Integer> mine, List<Integer> ref, String where) {
              verify(mine, ref, where);
              try {
                for (int i = 0; i < ref.size(); i++) {
                  Integer got = mine.dequeue();
                  if (!Objects.equals(got, ref.get(i))) {
                    throw new AssertionError(where + ": 전체 확인 dequeue (index " + i + ") 기대=" + ref.get(i) + ", 실제=" + got);
                  }
                }
              } catch (RuntimeException e) {
                throw new AssertionError(where + ": 전체 확인 중 예외 " + e, e);
              }
              checkEmpty(mine, where + " (전체 확인 후)");
            }

            // 내부 배열 구조 + 값 검증: [front, rear) 안은 ref 와 같은 값, 바깥은 전부 null (stale reference 확인)
            static void checkStructure(DynamicArrayBasedLinearQueue<Integer> mine, List<Integer> ref, String where) {
              checkBasicStructure(mine, where);
              check(mine.rear - mine.front == ref.size(), where + ": rear - front(" + (mine.rear - mine.front) + ") != 기대 크기(" + ref.size() + ")");
              for (int i = mine.front; i < mine.rear; i++) {
                if (!Objects.equals(mine.queue[i], ref.get(i - mine.front))) {
                  throw new AssertionError(where + ": 내부 배열 [" + i + "] 값 " + mine.queue[i] + " != 기대 " + ref.get(i - mine.front));
                }
              }
            }

            // 값 비교 없이 내부 배열 구조만 검증 (큰 데이터에서도 사용 가능)
            // 배열 길이 == capacity, 0 <= front <= rear <= capacity, rear - front == size, [front, rear) 바깥은 전부 null
            static void checkBasicStructure(DynamicArrayBasedLinearQueue<Integer> mine, String where) {
              check(mine.queue.length == mine.capacity, where + ": 배열 길이(" + mine.queue.length + ") != capacity(" + mine.capacity + ")");
              check(0 <= mine.front && mine.front <= mine.rear && mine.rear <= mine.capacity,
                  where + ": front/rear 범위 오류 (front=" + mine.front + ", rear=" + mine.rear + ", capacity=" + mine.capacity + ")");
              check(mine.rear - mine.front == mine.size(), where + ": rear - front(" + (mine.rear - mine.front) + ") != size(" + mine.size() + ")");
              for (int i = 0; i < mine.queue.length; i++) {
                boolean inside = i >= mine.front && i < mine.rear;
                if (inside && mine.queue[i] == null) {
                  throw new AssertionError(where + ": [front, rear) 안의 [" + i + "] 가 null (front=" + mine.front + ", rear=" + mine.rear + ")");
                }
                if (!inside && mine.queue[i] != null) {
                  throw new AssertionError(
                      where + ": [front, rear) 바깥 [" + i + "] 에 참조가 남아 있음 (stale reference, front=" + mine.front + ", rear=" + mine.rear + ")");
                }
              }
            }

            // 빈 큐는 dequeue / peek 이 모두 예외여야 하고, 실패한 연산이 상태를 바꾸면 안 됨 (여러 번 반복)
            @SuppressWarnings("all")
            static void checkEmpty(DynamicArrayBasedLinearQueue<Integer> mine, String where) {
              check(mine.isEmpty(), where + ": isEmpty");
              check(mine.size() == 0, where + ": size");
              for (int i = 0; i < 3; i++) {
                expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), where + ": 빈 큐 dequeue");
                expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 큐 peek");
              }
              check(mine.isEmpty(), where + ": 예외 발생 후 isEmpty");
              check(mine.size() == 0, where + ": 예외 발생 후 size 가 변함");
              checkBasicStructure(mine, where + " (빈 큐)");
            }

            static String recent(List<String> log) {
              return String.join(", ", log.subList(Math.max(0, log.size() - 8), log.size()));
            }

            @SuppressWarnings("all")
            static void expectThrows(Class<? extends RuntimeException> type, Runnable action, String msg) {
              try {
                action.run();
              } catch (RuntimeException e) {
                if (type.isInstance(e)) {
                  return;
                }
                throw new AssertionError(msg + ": 기대 예외=" + type.getSimpleName() + ", 실제=" + e, e);
              }
              throw new AssertionError(msg + ": 예외가 발생하지 않음");
            }

            static void check(boolean cond, String msg) {
              if (!cond) {throw new AssertionError(msg);}
            }
            """);
        break;
      }
      default:
        break;
    }
  }
}