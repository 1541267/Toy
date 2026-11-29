package Study.DataStructure.Practice.TestCodes;

public class _1_DynamicArrayTestCode {

  public static void main(String[] args) {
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
  }

}
