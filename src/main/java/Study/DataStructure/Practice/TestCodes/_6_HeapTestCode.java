package Study.DataStructure.Practice.TestCodes;

public class _6_HeapTestCode {

  public static void main(String[] args) {
    System.out.println("""
        static final Class<? extends RuntimeException> NULL_EXCEPTION = IllegalArgumentException.class;
        static final Class<? extends RuntimeException> EMPTY_EXCEPTION = NoSuchElementException.class;
        static final Class<? extends RuntimeException> TYPE_EXCEPTION = IllegalArgumentException.class;

        static final Heap.HeapType[] TYPES = Heap.HeapType.values();
        static final int[] PROBES = {-1, 0, 5, 50, 95, 1000};

        public static void main(String[] args) {
          testConstructor();          // 생성자: type 검증 / null · 빈 리스트 허용
          testEmpty();                // 빈 힙
          testNullPolicy();           // null 입력 거부 + 거부 후 상태 유지
          testRegression();           // 구현 중 나오기 쉬운 버그 재현 시나리오 (내부 배열 상태까지 확인)
          testBuildHeap();            // buildHeap: 정확한 배열 / 원본 리스트와 분리
          testExhaustiveBuild();      // 작은 크기의 모든 순열 · 중복 조합 (buildHeap / insert)
          testExhaustiveRemove();     // 모든 순열 x 모든 값 removeValue (siftUp / siftDown 분기 전수 검사)
          testExhaustivePairs();      // removeValue 2회 연속의 모든 (a, b) 조합
          testExhaustiveSequences();  // insert / remove / removeValue 모든 조합 (연쇄 버그 확인)
          testRandom();               // PriorityQueue 와 비교하는 랜덤 테스트
          testLarge();                // 대량 데이터 + 성능
          System.out.println("ALL PASSED");
        }

        // ---------- 시나리오 테스트 ----------

        @SuppressWarnings("all")
        static void testConstructor() {
          expectThrows(TYPE_EXCEPTION, () -> new Heap<Integer>((Heap.HeapType) null), "생성자(type=null)");
          expectThrows(TYPE_EXCEPTION, () -> new Heap<Integer>(new ArrayList<Integer>(), null), "생성자(빈 리스트, type=null)");
          expectThrows(TYPE_EXCEPTION, () -> new Heap<Integer>(new ArrayList<Integer>(Arrays.asList(3, 1, 2)), null), "생성자(리스트, type=null)");
          expectThrows(TYPE_EXCEPTION, () -> new Heap<Integer>(null, null), "생성자(null, null)");

          for (Heap.HeapType type : TYPES) {
            Heap<Integer> a = new Heap<>(type);
            check(a.type == type, "생성자: type 저장 " + type);
            checkEmpty(a, "생성자(type) " + type);

            Heap<Integer> b = new Heap<Integer>(null, type);          // null 리스트는 빈 힙
            check(b.type == type, "생성자(null, type): type 저장 " + type);
            checkEmpty(b, "생성자(null 리스트, " + type + ")");

            Heap<Integer> c = new Heap<Integer>(new ArrayList<Integer>(), type);
            checkEmpty(c, "생성자(빈 리스트, " + type + ")");
            c.insert(3);                                              // 생성 직후에도 정상 동작
            c.insert(7);
            check(Objects.equals(c.peek(), type == Heap.HeapType.MAX ? 7 : 3), "생성자(빈 리스트) 후 insert " + type);
          }
        }

        static void testEmpty() {
          for (Heap.HeapType type : TYPES) {
            checkEmpty(new Heap<Integer>(type), "empty " + type);
          }
        }

        // n 0~8 에서 null 입력이 거부되고, 거부된 연산이 상태를 바꾸지 않는지 확인
        static void testNullPolicy() {
          for (Heap.HeapType type : TYPES) {
            for (int n = 0; n <= 8; n++) {
              String base = type + " n=" + n;
              PriorityQueue<Integer> ref = newRef(type);
              Heap<Integer> mine = newByInsert(type, seq(n), ref);

              expectThrows(NULL_EXCEPTION, () -> mine.insert(null), base + ": insert(null)");
              expectThrows(NULL_EXCEPTION, () -> mine.insert(null), base + ": insert(null) 두 번째");
              expectThrows(NULL_EXCEPTION, () -> mine.removeValue(null), base + ": removeValue(null)");
              expectThrows(NULL_EXCEPTION, () -> mine.contains(null), base + ": contains(null)");
              verifyAll(mine, ref, base + " null 거부 후");

              mine.insert(1);                                         // 거부 이후에도 정상 동작하는지
              ref.add(1);
              verifyAll(mine, ref, base + " null 거부 후 insert(1)");
              mine.insert(500);
              ref.add(500);
              verifyAll(mine, ref, base + " null 거부 후 insert(500)");
            }
          }

          // 생성자(buildHeap) 로 들어오는 리스트의 null 원소 거부 (원소 1개일 때도 포함: 비교가 일어나지 않아 조용히 통과하기 쉬움)
          for (Heap.HeapType type : TYPES) {
            for (int n = 1; n <= 8; n++) {
              for (int pos = 0; pos < n; pos++) {
                ArrayList<Integer> list = new ArrayList<>();
                for (int i = 0; i < n; i++) {
                  list.add(i == pos ? null : i + 10);
                }
                expectThrows(NULL_EXCEPTION, () -> new Heap<Integer>(list, type), type + " n=" + n + " 생성자 리스트의 null 위치 " + pos);
              }
            }
          }
        }

        // 구현 중 실제로 나오기 쉬운 버그를 그대로 재현하는 시나리오 (실패 위치가 바로 원인을 가리키도록 따로 분리)
        @SuppressWarnings("all")
        static void testRegression() {
          // 원소 1개: 마지막 원소 삭제 경계 (removeAt 에서 index == 마지막 인덱스)
          for (Heap.HeapType type : TYPES) {
            Heap<Integer> a = heapOf(type, 5);
            check(Objects.equals(a.remove(), 5), "regression: 원소 1개 remove 반환값 " + type);
            checkEmpty(a, "regression: 원소 1개 remove 후 " + type);
            a.insert(7);
            expectArr(a, "regression: 비운 뒤 insert " + type, 7);
            check(a.removeValue(7), "regression: 원소 1개 removeValue " + type);
            checkEmpty(a, "regression: 원소 1개 removeValue 후 " + type);
          }

          // 원소 2개: 루트 삭제 / 마지막 원소 삭제
          Heap<Integer> b = heapOf(Heap.HeapType.MAX, 10, 5);
          expectArr(b, "regression: MAX insert 10,5", 10, 5);
          check(Objects.equals(b.remove(), 10), "regression: size 2 remove() 반환값");
          expectArr(b, "regression: size 2 에서 remove()", 5);

          b = heapOf(Heap.HeapType.MAX, 10, 5);
          check(b.removeValue(5), "regression: size 2 에서 마지막 원소 removeValue");
          expectArr(b, "regression: size 2 에서 마지막 원소 삭제", 10);

          // insert 후 siftUp 결과 (정확한 배열)
          expectArr(heapOf(Heap.HeapType.MAX, 100, 50, 90, 40, 45, 80, 85), "regression: MAX 이미 힙인 입력", 100, 50, 90, 40, 45, 80, 85);
          expectArr(heapOf(Heap.HeapType.MAX, 10, 20, 30, 40, 50), "regression: MAX 오름차순 insert (siftUp 연쇄)", 50, 40, 20, 10, 30);
          expectArr(heapOf(Heap.HeapType.MIN, 5, 3, 8, 1), "regression: MIN insert 5,3,8,1", 1, 3, 8, 5);

          // MIN 의 remove(): siftDown 에서 '작은 자식' 을 골라야 함
          Heap<Integer> c = heapOf(Heap.HeapType.MIN, 5, 3, 8, 1);
          check(Objects.equals(c.remove(), 1), "regression: MIN remove() 반환값");
          expectArr(c, "regression: MIN remove() 후", 3, 5, 8);

          // remove() 연속: 오른쪽 자식이 더 클 때 오른쪽으로 내려가야 함
          Heap<Integer> d = heapOf(Heap.HeapType.MAX, 100, 50, 90, 40, 45, 80, 85);
          check(Objects.equals(d.remove(), 100), "regression: remove() 1회 반환값");
          expectArr(d, "regression: remove() 1회 (오른쪽 자식 선택)", 90, 50, 85, 40, 45, 80);
          check(Objects.equals(d.remove(), 90), "regression: remove() 2회 반환값");
          expectArr(d, "regression: remove() 2회", 85, 50, 80, 40, 45);

          // removeValue 로 루트(index 0) 삭제: 부모 인덱스 계산 (index - 1) / 2 가 index 0 에서 음수 절삭에 기대지 않는지
          Heap<Integer> e = heapOf(Heap.HeapType.MAX, 100, 50, 90, 40, 45, 80, 85);
          check(e.removeValue(100), "regression: removeValue(루트)");
          expectArr(e, "regression: removeValue(루트) 후", 90, 50, 85, 40, 45, 80);

          // removeValue 로 마지막 원소 삭제
          Heap<Integer> f = heapOf(Heap.HeapType.MAX, 100, 50, 90, 40, 45, 80, 85);
          check(f.removeValue(85), "regression: removeValue(마지막 원소)");
          expectArr(f, "regression: removeValue(마지막 원소) 후", 100, 50, 90, 40, 45, 80);

          // 중간 삭제인데 마지막 원소가 부모보다 커서 위로 올라가야 하는 경우 (siftUp 분기)
          Heap<Integer> g = heapOf(Heap.HeapType.MAX, 100, 50, 90, 40, 45, 80, 85);
          check(g.removeValue(40), "regression: removeValue(40)");
          expectArr(g, "regression: removeValue(40) → 마지막 원소 85 가 위로 (siftUp)", 100, 85, 90, 50, 45, 80);

          // 마지막 원소가 부모보다 작아서 제자리 / 아래로 가는 경우 (siftDown 분기)
          Heap<Integer> h = heapOf(Heap.HeapType.MAX, 100, 50, 90, 40, 45, 80, 85);
          check(h.removeValue(50), "regression: removeValue(50)");
          expectArr(h, "regression: removeValue(50) → 마지막 원소 85 가 자리 차지", 100, 85, 90, 40, 45, 80);

          Heap<Integer> i2 = heapOf(Heap.HeapType.MAX, 100, 50, 90, 40, 45, 80, 85);
          check(i2.removeValue(80), "regression: removeValue(80)");
          expectArr(i2, "regression: removeValue(80) → 마지막 원소 85 가 자리 차지", 100, 50, 90, 40, 45, 85);

          // 여러 층을 내려가야 하는 siftDown (MAX)
          Heap<Integer> j = heapOf(Heap.HeapType.MAX, 100, 90, 80, 70, 60, 50, 40, 30, 20, 10);
          check(j.removeValue(90), "regression: removeValue(90)");
          expectArr(j, "regression: removeValue(90) → 마지막 원소 10 이 두 층 내려감", 100, 70, 80, 30, 60, 50, 40, 10, 20);

          // 같은 시나리오 (MIN)
          Heap<Integer> k = heapOf(Heap.HeapType.MIN, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100);
          check(k.removeValue(20), "regression: MIN removeValue(20)");
          expectArr(k, "regression: MIN removeValue(20) → 마지막 원소 100 이 두 층 내려감", 10, 40, 30, 80, 50, 60, 70, 100, 90);

          Heap<Integer> l = heapOf(Heap.HeapType.MIN, 100, 150, 110, 160, 155, 120, 115);
          check(l.removeValue(160), "regression: MIN removeValue(160)");
          expectArr(l, "regression: MIN removeValue(160) → 마지막 원소 115 가 위로 (siftUp)", 100, 115, 110, 150, 155, 120);

          // 중복 값: 하나만 삭제되어야 하고, 나머지는 정상 순서로 나와야 함
          Heap<Integer> m = heapOf(Heap.HeapType.MAX, 5, 5, 5, 3, 5);
          check(m.removeValue(5), "regression: 중복 removeValue(5)");
          check(m.size() == 4, "regression: 중복 removeValue 후 size");
          check(countOf(m, 5) == 3, "regression: 중복 값은 하나만 삭제되어야 함");
          check(m.contains(5), "regression: 중복 값 하나 삭제 후에도 contains(5)");
          checkStructure(m, "regression: 중복 removeValue 후");
          int[] dupOrder = {5, 5, 5, 3};
          for (int x : dupOrder) {
            check(Objects.equals(m.remove(), x), "regression: 중복 값 remove 순서 " + x);
          }
          checkEmpty(m, "regression: 중복 값 전부 remove 후");

          // 전부 같은 값
          for (Heap.HeapType type : TYPES) {
            Heap<Integer> n = new Heap<>(type);
            for (int x = 0; x < 10; x++) {
              n.insert(7);
            }
            checkStructure(n, "regression: 같은 값 10개 insert " + type);
            for (int x = 0; x < 10; x++) {
              check(Objects.equals(n.remove(), 7), "regression: 같은 값 remove " + x + " " + type);
            }
            checkEmpty(n, "regression: 같은 값 전부 remove 후 " + type);
          }

          // 없는 값 removeValue / peek / contains 는 상태를 바꾸지 않음
          for (Heap.HeapType type : TYPES) {
            Heap<Integer> o = heapOf(type, 10, 20, 30, 40, 50, 60, 70);
            List<Integer> snapshot = new ArrayList<>(o.arr);
            check(!o.removeValue(35), "regression: 없는 값 removeValue(35) 는 false " + type);
            check(!o.removeValue(-1), "regression: 없는 값 removeValue(-1) 는 false " + type);
            check(o.arr.equals(snapshot), "regression: 없는 값 removeValue 가 상태를 바꿈 " + type);
            o.peek();
            o.peek();
            check(Objects.equals(o.peek(), type == Heap.HeapType.MAX ? 70 : 10), "regression: peek 값 " + type);
            check(o.arr.equals(snapshot), "regression: peek 이 상태를 바꿈 " + type);
            check(!o.contains(35) && o.contains(40), "regression: contains " + type);
            check(o.arr.equals(snapshot), "regression: contains 가 상태를 바꿈 " + type);
          }

          // Integer 캐시 범위(-128~127) 를 넘는 값: == 비교 버그 확인
          Heap<Integer> p = heapOf(Heap.HeapType.MAX, 1000, 2000, 1000, 3000);
          check(p.contains(Integer.valueOf(1000)), "regression: contains(큰 Integer) — equals 로 비교해야 함");
          check(p.removeValue(Integer.valueOf(2000)), "regression: removeValue(큰 Integer) 2000");
          check(p.removeValue(Integer.valueOf(1000)), "regression: removeValue(큰 Integer) 1000 첫 번째");
          check(p.removeValue(Integer.valueOf(1000)), "regression: removeValue(큰 Integer) 1000 두 번째");
          check(!p.removeValue(Integer.valueOf(1000)), "regression: removeValue(큰 Integer) 1000 세 번째는 없음");
          check(p.size() == 1 && Objects.equals(p.peek(), 3000), "regression: 큰 Integer 삭제 후 상태");

          // 우선순위가 같으면 swap 하지 않음: 1000 이상의 Integer 는 값이 같아도 인스턴스가 달라서 == 로 위치를 확인할 수 있음
          for (Heap.HeapType type : TYPES) {
            Integer t1 = Integer.valueOf(1000);
            Integer t2 = Integer.valueOf(1000);
            Integer t3 = Integer.valueOf(1000);
            Heap<Integer> tie = new Heap<>(type);
            tie.insert(t1);
            tie.insert(t2);
            tie.insert(t3);
            check(tie.arr.get(0) == t1 && tie.arr.get(1) == t2 && tie.arr.get(2) == t3, "regression: siftUp 은 우선순위가 같으면 swap 하지 않아야 함 " + type);
            check(tie.remove() == t1, "regression: remove() 는 루트 원소를 그대로 반환해야 함 " + type);
            check(tie.arr.get(0) == t3 && tie.arr.get(1) == t2, "regression: siftDown 은 우선순위가 같으면 swap 하지 않아야 함 " + type);
          }

          // compareTo 기반 비교: 음수 / 경계 값 (뺄셈으로 비교하면 오버플로)
          int[] extremes = {Integer.MIN_VALUE, Integer.MAX_VALUE, 0, -1, 1};
          int[] maxOrder = {Integer.MAX_VALUE, 1, 0, -1, Integer.MIN_VALUE};
          Heap<Integer> q = heapOf(Heap.HeapType.MAX, extremes);
          for (int x : maxOrder) {
            check(Objects.equals(q.remove(), x), "regression: MAX 경계 값 remove 순서 " + x);
          }
          Heap<Integer> r = heapOf(Heap.HeapType.MIN, extremes);
          for (int idx = maxOrder.length - 1; idx >= 0; idx--) {
            check(Objects.equals(r.remove(), maxOrder[idx]), "regression: MIN 경계 값 remove 순서 " + maxOrder[idx]);
          }

          // Comparable 이면 Integer 가 아니어도 동작 (String)
          Heap<String> s = new Heap<>(Heap.HeapType.MIN);
          for (String x : new String[]{"pear", "apple", "fig", "banana", "cherry", "apple"}) {
            s.insert(x);
          }
          String[] order = {"apple", "apple", "banana", "cherry", "fig", "pear"};
          for (String x : order) {
            String got = s.remove();
            if (!x.equals(got)) {
              check(false, "regression: String 힙 remove 순서 기대=" + x + ", 실제=" + got);
            }
          }
          check(s.isEmpty(), "regression: String 힙 전부 remove 후 isEmpty");
        }

        // buildHeap: 정확한 배열 + 원본 리스트와의 분리
        static void testBuildHeap() {
          // 뒤에서부터 siftDown 하는 방식(Floyd)으로 만들어진 배열. 이 구현(buildHeap)의 결과를 고정해 둔 값
          expectArr(buildOf(Heap.HeapType.MAX, 1, 2, 3, 4, 5, 6, 7), "build: MAX 1~7", 7, 5, 6, 4, 2, 1, 3);
          expectArr(buildOf(Heap.HeapType.MIN, 7, 6, 5, 4, 3, 2, 1), "build: MIN 7~1", 1, 3, 2, 4, 6, 7, 5);
          expectArr(buildOf(Heap.HeapType.MAX, 1, 2), "build: MAX 원소 2개 (마지막 부모 인덱스)", 2, 1);
          expectArr(buildOf(Heap.HeapType.MAX, 5), "build: 원소 1개", 5);
          expectArr(buildOf(Heap.HeapType.MIN, 5, 5, 5, 5), "build: 같은 값", 5, 5, 5, 5);

          for (Heap.HeapType type : TYPES) {
            ArrayList<Integer> src = new ArrayList<>(Arrays.asList(5, 1, 9, 3, 7, 2, 8));
            List<Integer> snapshot = new ArrayList<>(src);
            PriorityQueue<Integer> ref = newRef(type);
            ref.addAll(snapshot);

            Heap<Integer> mine = new Heap<>(src, type);
            check(src.equals(snapshot), type + ": 생성자가 원본 리스트의 순서를 바꿈 (복사하지 않고 그대로 사용?)");
            check(mine.arr != src, type + ": 내부 배열이 원본 리스트와 같은 객체임");
            verifyAll(mine, ref, type + ": 생성 직후");

            src.add(100);                                             // 원본을 바꿔도 힙은 영향이 없어야 함
            src.set(0, 1000);
            verifyAll(mine, ref, type + ": 원본 리스트 수정 후 힙이 영향 받음");

            mine.insert(50);                                          // 힙을 바꿔도 원본은 영향이 없어야 함
            ref.add(50);
            verifyAll(mine, ref, type + ": 생성 후 insert");
            check(src.size() == 8 && src.get(0) == 1000 && src.get(7) == 100, type + ": 힙 연산이 원본 리스트를 바꿈");
          }
        }

        // ---------- 전수 검사 ----------

        // 서로 다른 값의 모든 순열(n 0~7) + 중복 값(0~2) 의 모든 조합(n 0~8) 을 buildHeap / insert 두 방식으로 만들어 검사
        static void testExhaustiveBuild() {
          for (Heap.HeapType type : TYPES) {
            for (int n = 0; n <= 7; n++) {
              int[] p = seq(n);
              do {
                checkBuilt(type, p, type + " 순열=" + Arrays.toString(p));
              } while (nextPermutation(p));
            }

            for (int n = 0; n <= 8; n++) {
              int total = 1;
              for (int i = 0; i < n; i++) {
                total *= 3;
              }
              for (int code = 0; code < total; code++) {
                int[] values = new int[n];
                int c = code;
                for (int i = 0; i < n; i++) {
                  values[i] = c % 3;
                  c /= 3;
                }
                checkBuilt(type, values, type + " 중복 값=" + Arrays.toString(values));
              }
            }
          }
        }

        static void checkBuilt(Heap.HeapType type, int[] values, String where) {
          PriorityQueue<Integer> ref1 = newRef(type);
          Heap<Integer> byBuild = newByBuild(type, values, ref1);
          verifyAll(byBuild, ref1, where + " buildHeap");
          drain(byBuild, ref1, where + " buildHeap drain");

          PriorityQueue<Integer> ref2 = newRef(type);
          Heap<Integer> byInsert = newByInsert(type, values, ref2);
          verifyAll(byInsert, ref2, where + " insert");
          drain(byInsert, ref2, where + " insert drain");
        }

        // n 0~7 의 모든 순열로 만든 힙(insert / buildHeap 두 방식)에서, 모든 값(+ 존재하지 않는 값 5) 을 removeValue.
        // 루트 삭제 / 마지막 원소 삭제 / 중간 삭제(siftUp 이 필요한 경우, siftDown 이 필요한 경우) 가 전부 포함됨
        @SuppressWarnings("all")
        static void testExhaustiveRemove() {
          for (Heap.HeapType type : TYPES) {
            for (int n = 0; n <= 7; n++) {
              int[] p = seq(n);
              do {
                for (int mode = 0; mode < 2; mode++) {
                  for (int t = -1; t < n; t++) {
                    int target = (t == -1) ? 5 : 10 + t;
                    String where = type + (mode == 0 ? " insert" : " build") + " 순열=" + Arrays.toString(p) + " removeValue(" + target + ")";
                    PriorityQueue<Integer> ref = newRef(type);
                    Heap<Integer> mine = (mode == 0) ? newByInsert(type, p, ref) : newByBuild(type, p, ref);

                    boolean expected = ref.remove(Integer.valueOf(target));
                    boolean actual = mine.removeValue(target);
                    check(expected == actual, where + ": 반환값 기대=" + expected + ", 실제=" + actual);
                    verifyAll(mine, ref, where);

                    mine.insert(99);                                  // 삭제 후에도 정상 동작하는지
                    ref.add(99);
                    verify(mine, ref, where + " 후 insert(99)");
                    mine.insert(1);
                    ref.add(1);
                    verify(mine, ref, where + " 후 insert(1)");

                    Integer top = ref.poll();                         // 삭제 후 remove() 도 정상인지
                    check(Objects.equals(mine.remove(), top), where + " 후 remove() 반환값");
                    verifyAll(mine, ref, where + " 후 remove()");
                    drain(mine, ref, where + " drain");
                  }
                }
              } while (nextPermutation(p));
            }
          }
        }

        // removeValue 를 연속 2번: 첫 삭제가 남긴 잘못된 상태가 두 번째 삭제에서 드러나는 버그 확인 (a == b 면 두 번째는 없는 값)
        @SuppressWarnings("all")
        static void testExhaustivePairs() {
          for (Heap.HeapType type : TYPES) {
            for (int n = 0; n <= 6; n++) {
              int[] p = seq(n);
              do {
                for (int a = 0; a < n; a++) {
                  for (int b = 0; b < n; b++) {
                    String where = type + " 순열=" + Arrays.toString(p) + " removeValue(" + (10 + a) + ") -> removeValue(" + (10 + b) + ")";
                    PriorityQueue<Integer> ref = newRef(type);
                    Heap<Integer> mine = newByInsert(type, p, ref);

                    boolean e1 = ref.remove(Integer.valueOf(10 + a));
                    boolean a1 = mine.removeValue(10 + a);
                    check(e1 == a1, where + ": 첫 반환값");
                    boolean e2 = ref.remove(Integer.valueOf(10 + b));
                    boolean a2 = mine.removeValue(10 + b);
                    check(e2 == a2, where + ": 둘째 반환값 기대=" + e2 + ", 실제=" + a2);
                    verifyAll(mine, ref, where);
                  }
                }
              } while (nextPermutation(p));
            }
          }
        }

        // insert(1~3) / remove() / removeValue(1~3) 7종 연산의 길이 6 모든 조합 (7^6 가지). 빈 힙에서의 remove 도 포함.
        // (앞 연산이 남긴 잘못된 내부 상태가 뒤 연산에서 드러나는 버그 확인)
        @SuppressWarnings("all")
        static void testExhaustiveSequences() {
          int len = 6;
          int total = 1;
          for (int i = 0; i < len; i++) {
            total *= 7;
          }

          for (Heap.HeapType type : TYPES) {
            for (int code = 0; code < total; code++) {
              Heap<Integer> mine = new Heap<>(type);
              PriorityQueue<Integer> ref = newRef(type);
              StringBuilder ops = new StringBuilder();
              int c = code;

              for (int step = 0; step < len; step++) {
                int op = c % 7;
                c /= 7;
                ops.append(op < 3 ? "insert(" + (op + 1) + ") " : (op == 3 ? "remove() " : "removeValue(" + (op - 3) + ") "));
                String where = type + " 연산 순서: " + ops;

                if (op < 3) {
                  mine.insert(op + 1);
                  ref.add(op + 1);
                } else if (op == 3) {
                  if (ref.isEmpty()) {
                    expectThrows(EMPTY_EXCEPTION, () -> mine.remove(), where + ": 빈 힙 remove");
                  } else {
                    Integer expected = ref.poll();
                    Integer actual = mine.remove();
                    check(Objects.equals(expected, actual), where + ": remove 반환값 기대=" + expected + ", 실제=" + actual);
                  }
                } else {
                  boolean expected = ref.remove(Integer.valueOf(op - 3));
                  boolean actual = mine.removeValue(op - 3);
                  check(expected == actual, where + ": removeValue 반환값 기대=" + expected + ", 실제=" + actual);
                }
                verify(mine, ref, where);
              }
              verifyAll(mine, ref, type + " 연산 순서: " + ops + " (최종)");
            }
          }
        }

        // PriorityQueue 와 결과를 비교하는 랜덤 테스트 (seed 고정 → 항상 같은 결과로 재현 가능)
        @SuppressWarnings("all")
        static void testRandom() {
          Random r = new Random(1);
          int[] ranges = {3, 10, 100, 100_000};                       // 값 범위가 좁을수록 중복이 많아짐

          for (int t = 0; t < 1000; t++) {
            Heap.HeapType type = TYPES[t % TYPES.length];
            int range = ranges[(t / TYPES.length) % ranges.length];
            PriorityQueue<Integer> ref = newRef(type);
            Heap<Integer> mine;
            if (t % 3 == 0) {                                         // 3번에 1번은 buildHeap 으로 시작
              int[] init = new int[r.nextInt(31)];
              for (int i = 0; i < init.length; i++) {
                init[i] = r.nextInt(range);
              }
              mine = newByBuild(type, init, ref);
            } else {
              mine = new Heap<Integer>(type);
            }
            List<String> log = new ArrayList<>();

            try {
              for (int step = 0; step < 300; step++) {
                boolean growing = (step / 50) % 2 == 0;               // 50스텝마다 추가 위주 <-> 삭제 위주 (빈 힙 / 재확장 유도)
                int v = r.nextInt(range);
                int op = r.nextInt(10);
                if (growing && op >= 4 && op <= 6 && r.nextInt(3) != 0) {
                  op = r.nextInt(3);
                }
                if (!growing && op <= 2 && r.nextInt(3) != 0) {
                  op = 4 + r.nextInt(3);
                }

                switch (op) {
                  case 0, 1, 2 -> {                                   // insert
                    log.add("insert(" + v + ")");
                    mine.insert(v);
                    ref.add(v);
                  }
                  case 3 -> {                                         // peek (빈 힙이면 예외)
                    log.add("peek");
                    if (ref.isEmpty()) {
                      expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), "peek: 빈 힙");
                    } else {
                      Integer expected = ref.peek();
                      Integer actual = mine.peek();
                      check(Objects.equals(expected, actual), "peek 값: 기대=" + expected + ", 실제=" + actual);
                    }
                  }
                  case 4, 5 -> {                                      // remove (빈 힙이면 예외)
                    log.add("remove");
                    if (ref.isEmpty()) {
                      expectThrows(EMPTY_EXCEPTION, () -> mine.remove(), "remove: 빈 힙");
                    } else {
                      Integer expected = ref.poll();
                      Integer actual = mine.remove();
                      check(Objects.equals(expected, actual), "remove 반환값: 기대=" + expected + ", 실제=" + actual);
                    }
                  }
                  case 6 -> {                                         // removeValue: 존재하는 값
                    if (!ref.isEmpty()) {
                      List<Integer> list = new ArrayList<>(ref);
                      Integer x = list.get(r.nextInt(list.size()));
                      log.add("removeValue(" + x + ")");
                      boolean expected = ref.remove(x);
                      boolean actual = mine.removeValue(x);
                      check(expected == actual, "removeValue(존재하는 값) 반환값: 기대=" + expected + ", 실제=" + actual);
                    }
                  }
                  case 7 -> {                                         // removeValue: 있을 수도 없을 수도 있는 값
                    log.add("removeValue?(" + v + ")");
                    boolean expected = ref.remove(Integer.valueOf(v));
                    boolean actual = mine.removeValue(v);
                    check(expected == actual, "removeValue(임의 값) 반환값: 기대=" + expected + ", 실제=" + actual);
                  }
                  case 8 -> {                                         // contains
                    log.add("contains(" + v + ")");
                    check(mine.contains(v) == ref.contains(v), "contains(" + v + ")");
                  }
                  case 9 -> {                                         // null 입력은 거부, 상태는 그대로
                    log.add("null");
                    expectThrows(NULL_EXCEPTION, () -> mine.insert(null), "insert(null)");
                    expectThrows(NULL_EXCEPTION, () -> mine.removeValue(null), "removeValue(null)");
                    expectThrows(NULL_EXCEPTION, () -> mine.contains(null), "contains(null)");
                  }
                }

                verify(mine, ref, "step " + step);
                if (step % 10 == 0) {
                  verifyAll(mine, ref, "step " + step + " (전체 확인)");
                }
              }
            } catch (AssertionError | RuntimeException e) {
              throw new AssertionError("[trial=" + t + ", " + type + ", 값 범위=" + range + ", 연산 " + log.size() + "개 실행] 원인: " + e
                  + " | 마지막 연산: " + recent(log) + " | heap 상태: " + mine.arr, e);
            }
          }
        }

        @SuppressWarnings("all")
        static void testLarge() {
          int n = 200_000;
          Random r = new Random(7);
          int[] values = new int[n];
          int[] asc = new int[n];
          for (int i = 0; i < n; i++) {
            values[i] = r.nextInt();                                  // 음수 / 중복 포함
            asc[i] = i;
          }
          int[] sorted = values.clone();
          Arrays.sort(sorted);

          for (Heap.HeapType type : TYPES) {
            boolean max = type == Heap.HeapType.MAX;

            // insert n 번 (siftUp 은 O(log n))
            Heap<Integer> a = new Heap<>(type);
            long start = System.nanoTime();
            for (int i = 0; i < n; i++) {
              a.insert(values[i]);
            }
            long ms = (System.nanoTime() - start) / 1_000_000;
            check(ms < 2000, type + " insert " + n + "번에 " + ms + "ms: O(log n) 이어야 함");
            check(a.size() == n, type + " large: size");
            check(Objects.equals(a.peek(), max ? sorted[n - 1] : sorted[0]), type + " large: peek");
            checkStructure(a, type + " large insert");

            // 전부 remove: 정렬된 순서로 나와야 함 (siftDown 은 O(log n))
            start = System.nanoTime();
            drainSorted(a, sorted, type, type + " large insert drain");
            ms = (System.nanoTime() - start) / 1_000_000;
            check(ms < 3000, type + " remove " + n + "번에 " + ms + "ms: O(log n) 이어야 함");

            // buildHeap 은 O(n)
            ArrayList<Integer> list = new ArrayList<>(n);
            for (int v : values) {
              list.add(v);
            }
            start = System.nanoTime();
            Heap<Integer> b = new Heap<>(list, type);
            ms = (System.nanoTime() - start) / 1_000_000;
            check(ms < 2000, type + " buildHeap " + n + "개에 " + ms + "ms: O(n) 이어야 함");
            check(b.size() == n, type + " large buildHeap: size");
            checkStructure(b, type + " large buildHeap");
            drainSorted(b, sorted, type, type + " large buildHeap drain");

            // 오름차순 / 내림차순 insert (한쪽 방향이 siftUp 최악)
            for (int dir = 0; dir < 2; dir++) {
              Heap<Integer> c = new Heap<>(type);
              start = System.nanoTime();
              for (int i = 0; i < n; i++) {
                c.insert(dir == 0 ? i : n - 1 - i);
              }
              ms = (System.nanoTime() - start) / 1_000_000;
              check(ms < 2000, type + " " + (dir == 0 ? "오름차순" : "내림차순") + " insert " + n + "번에 " + ms + "ms");
              checkStructure(c, type + " large " + (dir == 0 ? "오름차순" : "내림차순") + " insert");
              drainSorted(c, asc, type, type + " large " + (dir == 0 ? "오름차순" : "내림차순") + " drain");
            }

            // 대량 removeValue (indexOf 는 O(n) 이라 개수를 줄임)
            int m = 50_000;
            List<Integer> shuffled = new ArrayList<>();
            for (int i = 0; i < m; i++) {
              shuffled.add(i);
            }
            Collections.shuffle(shuffled, new Random(3));
            Heap<Integer> d = new Heap<Integer>(new ArrayList<Integer>(shuffled), type);
            boolean[] removed = new boolean[m];
            for (int i = 0; i < 1_000; i++) {
              int x = shuffled.get(i);
              if (!d.removeValue(x)) {
                check(false, type + " large: removeValue(" + x + ") 가 false");
              }
              removed[x] = true;
              if (d.removeValue(x)) {
                check(false, type + " large: 이미 삭제한 값 removeValue(" + x + ") 가 true");
              }
            }
            check(d.size() == m - 1_000, type + " large: removeValue 후 size");
            checkStructure(d, type + " large removeValue");
            int[] rest = new int[m - 1_000];
            int k = 0;
            for (int v = 0; v < m; v++) {
              if (!removed[v]) {
                rest[k++] = v;
              }
            }
            drainSorted(d, rest, type, type + " large removeValue 후 drain");

            // 같은 크기 근처에서 insert + remove 반복: 매번 재구성하면 매우 느려짐
            Heap<Integer> e = new Heap<>(type);
            for (int i = 0; i < 1_000; i++) {
              e.insert(i);
            }
            start = System.nanoTime();
            for (int i = 0; i < 1_000_000; i++) {
              int v = max ? 1_000_000 + i : -1_000_000 - i;           // 항상 최우선 값 → 넣자마자 나와야 함
              e.insert(v);
              Integer got = e.remove();
              if (got != v) {
                check(false, type + " large: insert/remove 반복 반환값 " + i);
              }
            }
            ms = (System.nanoTime() - start) / 1_000_000;
            check(ms < 2000, type + " insert/remove 100만 번 반복에 " + ms + "ms");
            check(e.size() == 1_000, type + " large: insert/remove 반복 후 size");
            check(Objects.equals(e.peek(), max ? 999 : 0), type + " large: insert/remove 반복 후 peek");
            checkStructure(e, type + " large insert/remove 반복 후");
          }
        }

        // ---------- 검증 도구 ----------

        static PriorityQueue<Integer> newRef(Heap.HeapType type) {
          if (type == Heap.HeapType.MAX) {
            return new PriorityQueue<Integer>(Collections.reverseOrder());
          }
          return new PriorityQueue<Integer>();
        }

        static int[] seq(int n) {
          int[] a = new int[n];
          for (int i = 0; i < n; i++) {
            a[i] = 10 + i;                                            // 서로 다른 값 → 밀림/덮어쓰기 버그가 드러남
          }
          return a;
        }

        // 다음 순열로 바꾸고 true, 마지막 순열이면 false (중복 값이 있어도 동작)
        static boolean nextPermutation(int[] a) {
          int i = a.length - 2;
          while (i >= 0 && a[i] >= a[i + 1]) {
            i--;
          }
          if (i < 0) {return false;}

          int j = a.length - 1;
          while (a[j] <= a[i]) {
            j--;
          }
          int temp = a[i];
          a[i] = a[j];
          a[j] = temp;

          for (int lo = i + 1, hi = a.length - 1; lo < hi; lo++, hi--) {
            temp = a[lo];
            a[lo] = a[hi];
            a[hi] = temp;
          }
          return true;
        }

        static Heap<Integer> newByInsert(Heap.HeapType type, int[] values, PriorityQueue<Integer> ref) {
          Heap<Integer> h = new Heap<>(type);
          for (int v : values) {
            h.insert(v);
            ref.add(v);
          }
          return h;
        }

        static Heap<Integer> newByBuild(Heap.HeapType type, int[] values, PriorityQueue<Integer> ref) {
          ArrayList<Integer> src = new ArrayList<>();
          for (int v : values) {
            src.add(v);
            ref.add(v);
          }
          return new Heap<>(src, type);
        }

        static Heap<Integer> heapOf(Heap.HeapType type, int... values) {
          return newByInsert(type, values, new PriorityQueue<Integer>());
        }

        static Heap<Integer> buildOf(Heap.HeapType type, int... values) {
          return newByBuild(type, values, new PriorityQueue<Integer>());
        }

        @SuppressWarnings("all")
        static int countOf(Heap<Integer> mine, int value) {
          int count = 0;
          for (Integer x : mine.arr) {
            if (x == value) {count++;}
          }
          return count;
        }

        // 내부 배열이 기대한 배열과 정확히 같은지 + 힙 속성 (정확한 배열은 siftUp / siftDown 의 동작 방식까지 고정함)
        @SuppressWarnings("all")
        static void expectArr(Heap<Integer> mine, String where, Integer... expected) {
          if (!mine.arr.equals(Arrays.asList(expected))) {
            check(false, where + ": 내부 배열 기대=" + Arrays.asList(expected) + ", 실제=" + mine.arr);
          }
          checkStructure(mine, where);
        }

        // size, isEmpty, 힙 속성, peek(또는 빈 힙의 예외) 를 빠르게 비교 (큰 데이터에서도 사용 가능)
        @SuppressWarnings("all")
        static void verify(Heap<Integer> mine, PriorityQueue<Integer> ref, String where) {
          if (mine.size() != ref.size()) {
            check(false, where + ": size " + mine.size() + " != " + ref.size());
          }
          check(mine.isEmpty() == ref.isEmpty(), where + ": isEmpty");
          checkStructure(mine, where);

          if (ref.isEmpty()) {
            expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 힙 peek");
            check(mine.size() == 0, where + ": 빈 힙 예외 후 size");
          } else {
            Integer expected = ref.peek();
            Integer actual = mine.peek();
            if (!Objects.equals(expected, actual)) {
              check(false, where + ": peek 기대=" + expected + ", 실제=" + actual);
            }
          }
        }

        // verify + 내용물(multiset) 비교 + contains (작은 크기에서만 사용)
        @SuppressWarnings("all")
        static void verifyAll(Heap<Integer> mine, PriorityQueue<Integer> ref, String where) {
          verify(mine, ref, where);

          List<Integer> actual = new ArrayList<>(mine.arr);
          List<Integer> expected = new ArrayList<>(ref);
          Collections.sort(actual);
          Collections.sort(expected);
          if (!actual.equals(expected)) {
            check(false, where + ": 내용 불일치 (유실 / 중복 / 덮어쓰기) 기대=" + expected + ", 실제=" + actual);
          }

          for (Integer x : ref) {
            if (!mine.contains(x)) {
              check(false, where + ": contains(" + x + ") 가 false");
            }
          }
          for (int v : PROBES) {
            if (mine.contains(v) != ref.contains(v)) {
              check(false, where + ": contains(" + v + ") 기대=" + ref.contains(v));
            }
          }
        }

        // 모든 부모-자식 관계가 힙 속성을 만족하는지 + null 이 없는지 (값만 비교해서는 안 잡히는 구조 버그 확인용)
        @SuppressWarnings("all")
        static void checkStructure(Heap<Integer> mine, String where) {
          boolean max = mine.type == Heap.HeapType.MAX;

          for (int i = 0; i < mine.arr.size(); i++) {
            if (mine.arr.get(i) == null) {
              check(false, where + ": arr[" + i + "] 가 null");
            }
            if (i == 0) {continue;}

            int parent = (i - 1) / 2;
            int cmp = mine.arr.get(parent).compareTo(mine.arr.get(i));
            if (max ? cmp < 0 : cmp > 0) {
              check(false,
                  where + ": 힙 속성 위반 parent[" + parent + "]=" + mine.arr.get(parent) + ", child[" + i + "]=" + mine.arr.get(i) + " | arr="
                      + mine.arr);
            }
          }
        }

        // 빈 힙은 peek / remove 가 예외여야 하고, removeValue / contains 는 false, 실패한 연산이 상태를 바꾸면 안 됨 (여러 번 반복)
        @SuppressWarnings("all")
        static void checkEmpty(Heap<Integer> mine, String where) {
          check(mine.isEmpty(), where + ": isEmpty");
          check(mine.size() == 0, where + ": size");
          for (int i = 0; i < 3; i++) {
            expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 힙 peek");
            expectThrows(EMPTY_EXCEPTION, () -> mine.remove(), where + ": 빈 힙 remove");
            check(!mine.removeValue(1), where + ": 빈 힙 removeValue 는 false");
            check(!mine.contains(1), where + ": 빈 힙 contains 는 false");
          }
          check(mine.isEmpty(), where + ": 예외 발생 후 isEmpty");
          check(mine.size() == 0, where + ": 예외 발생 후 size 가 변함");
          check(mine.arr.isEmpty(), where + ": 내부 배열이 비어 있어야 함");
        }

        // 끝까지 remove() 하며 PriorityQueue 와 반환값 / 상태를 비교
        @SuppressWarnings("all")
        static void drain(Heap<Integer> mine, PriorityQueue<Integer> ref, String where) {
          while (!ref.isEmpty()) {
            Integer expected = ref.poll();
            Integer actual = mine.remove();
            if (!Objects.equals(expected, actual)) {
              check(false, where + ": remove() 반환값 기대=" + expected + ", 실제=" + actual);
            }
            verify(mine, ref, where);
          }
          check(mine.isEmpty() && mine.size() == 0 && mine.arr.isEmpty(), where + ": 전부 remove 후 비어 있어야 함");
        }

        // 큰 데이터용: 정렬된 배열(MAX 는 내림차순, MIN 은 오름차순) 순서대로 나오는지 확인
        @SuppressWarnings("all")
        static void drainSorted(Heap<Integer> mine, int[] sorted, Heap.HeapType type, String where) {
          int n = sorted.length;
          for (int i = 0; i < n; i++) {
            int expected = (type == Heap.HeapType.MAX) ? sorted[n - 1 - i] : sorted[i];
            Integer actual = mine.remove();
            if (actual != expected) {
              check(false, where + ": remove 순서 " + i + " 기대=" + expected + ", 실제=" + actual);
            }
          }
          checkEmpty(mine, where + " 전부 remove 후");
        }

        static String recent(List<String> log) {
          return String.join(", ", log.subList(Math.max(0, log.size() - 8), log.size()));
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
        }String recent(List<String> log) {
                  return String.join(", ", log.subList(Math.max(0, log.size() - 8), log.size()));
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
  }
}
