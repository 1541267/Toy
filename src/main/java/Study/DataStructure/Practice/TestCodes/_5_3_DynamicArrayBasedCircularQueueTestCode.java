package Study.DataStructure.Practice.TestCodes;

public class _5_3_DynamicArrayBasedCircularQueueTestCode {

  public static void main(String[] args) {
    System.out.println("""
        static final Class<? extends RuntimeException> NULL_EXCEPTION = NullPointerException.class;
        static final Class<? extends RuntimeException> EMPTY_EXCEPTION = NoSuchElementException.class;
        static final Class<? extends RuntimeException> CAPACITY_EXCEPTION = IllegalArgumentException.class;

        public static void main(String[] args) {
          testConstructor();          // 생성자 용량 검증 (1 미만 거부)
          testEmpty();                // 빈 큐
          testNullPolicy();           // null 입력 거부 + 거부 후 상태 유지 (리사이징 전에 검사하는지)
          testRegression();           // 구현 중 나오기 쉬운 버그 재현 시나리오
          testCapacityPolicy();       // 용량 증가 정책 (2배 증가, 축소 없음)
          testSteadyRotation();       // 크기를 유지한 채 여러 바퀴 순환 (불필요한 증가 없음)
          testExhaustiveSmall();      // 작은 용량·크기·front 위치에서 모든 상태의 enqueue/dequeue (전수 검사)
          testExhaustiveSequences();  // enqueue/dequeue 모든 조합 (연쇄 버그 확인)
          testRandom();               // ArrayList 와 비교하는 랜덤 테스트
          testLarge();                // 대량 데이터 + 성능(용량 증가 정책)
          System.out.println("ALL PASSED");
        }

        // ---------- 시나리오 테스트 ----------

        // 용량 1 미만은 거부, 1 이상은 허용 (허용된 용량보다 많이 넣어도 정상 증가)
        static void testConstructor() {
          int[] invalid = {0, -1, -2, -100, Integer.MIN_VALUE};
          for (int cap : invalid) {
            expectThrows(CAPACITY_EXCEPTION, () -> new DynamicArrayBasedCircularQueue<Integer>(cap), "생성자 capacity=" + cap);
          }

          for (int cap = 1; cap <= 20; cap++) {
            DynamicArrayBasedCircularQueue<Integer> q = new DynamicArrayBasedCircularQueue<>(cap);
            check(q.capacity == cap, "생성자 cap=" + cap + ": 초기 capacity");
            checkEmpty(q, "생성자 cap=" + cap);
            List<Integer> ref = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
              q.enqueue(i + 10);
              ref.add(i + 10);
            }
            verify(q, ref, "생성자 cap=" + cap + " 용량보다 많이 enqueue");
            drainAndCheck(q, ref, "생성자 cap=" + cap);
          }
        }

        static void testEmpty() {
          for (int cap = 1; cap <= 4; cap++) {
            DynamicArrayBasedCircularQueue<Integer> q = new DynamicArrayBasedCircularQueue<>(cap);
            checkEmpty(q, "empty cap=" + cap);
          }
        }

        // 모든 용량 / 크기 / front 위치 (용량이 꽉 찬 상태 포함) 에서 null 입력이 거부되고,
        // 거부된 enqueue 가 상태(리사이징 포함)를 바꾸지 않는지 확인
        static void testNullPolicy() {
          for (int cap = 1; cap <= 4; cap++) {
            for (int shift = 0; shift <= cap * 2; shift++) {
              for (int n = 0; n <= 10; n++) {
                String base = "cap=" + cap + ", shift=" + shift + ", n=" + n;
                List<Integer> ref = new ArrayList<>();
                DynamicArrayBasedCircularQueue<Integer> mine = newRotated(cap, n, shift, ref);
                int capBefore = mine.capacity;
                int frontBefore = mine.front;
                int rearBefore = mine.rear;

                expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), base + ": enqueue(null)");
                expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), base + ": enqueue(null) 두 번째");
                check(mine.capacity == capBefore, base + ": null 거부가 리사이징을 일으킴 (null 검사는 리사이징보다 먼저여야 함)");
                check(mine.front == frontBefore && mine.rear == rearBefore, base + ": null 거부가 front/rear 를 바꿈");
                verify(mine, ref, base + " null 거부 후");

                mine.enqueue(1);                      // 거부 이후에도 정상 동작하는지
                ref.add(1);
                verify(mine, ref, base + " null 거부 후 enqueue(1)");
                mine.enqueue(2);
                ref.add(2);
                verify(mine, ref, base + " null 거부 후 enqueue(2)");
                drainAndCheck(mine, ref, base + " null 거부 후");
              }
            }
          }
        }

        // 구현 중 실제로 나오기 쉬운 버그를 그대로 재현하는 시나리오 (실패 위치가 바로 원인을 가리키도록 따로 분리)
        @SuppressWarnings("all")
        static void testRegression() {
          // FIFO 순서
          DynamicArrayBasedCircularQueue<Integer> a = new DynamicArrayBasedCircularQueue<>(4);
          a.enqueue(1);
          a.enqueue(2);
          a.enqueue(3);
          expectQueue(a, "regression: enqueue 1,2,3", 1, 2, 3);
          check(Objects.equals(a.dequeue(), 1), "regression: dequeue 반환값 1");
          check(Objects.equals(a.dequeue(), 2), "regression: dequeue 반환값 2");
          check(Objects.equals(a.dequeue(), 3), "regression: dequeue 반환값 3");
          checkEmpty(a, "regression: 전부 dequeue 후");

          // peek 은 상태를 바꾸지 않음
          DynamicArrayBasedCircularQueue<Integer> b = new DynamicArrayBasedCircularQueue<>(2);
          b.enqueue(5);
          check(Objects.equals(b.peek(), 5), "regression: peek 1회");
          check(Objects.equals(b.peek(), 5), "regression: peek 2회 (peek 이 front 를 움직임)");
          check(b.size() == 1, "regression: peek 후 size");
          expectQueue(b, "regression: peek 반복 후", 5);

          // 용량 1 에서 증가 (1 -> 2 -> 4 -> 8): 기존 원소 보존
          DynamicArrayBasedCircularQueue<Integer> c = new DynamicArrayBasedCircularQueue<>(1);
          c.enqueue(1);                               // 용량이 꽉 참
          c.enqueue(2);                               // 여기서 증가
          expectQueue(c, "regression: 용량 1 에서 증가", 1, 2);
          c.enqueue(3);
          c.enqueue(4);
          c.enqueue(5);
          expectQueue(c, "regression: 연속 증가 후", 1, 2, 3, 4, 5);
          check(c.capacity == 8, "regression: 용량 1 -> 5개 저장 시 capacity 는 8");

          // front == 1 에서 꽉 찬 뒤 증가 (리사이징 복사 시 front 를 시작점으로 써야 함)
          DynamicArrayBasedCircularQueue<Integer> d = new DynamicArrayBasedCircularQueue<>(3);
          d.enqueue(1);
          d.enqueue(2);
          d.enqueue(3);
          check(Objects.equals(d.dequeue(), 1), "regression: front=1 만들기 dequeue");
          d.enqueue(4);                               // rear 가 한 바퀴 돌아 front 와 같은 위치: 꽉 참
          expectQueue(d, "regression: front=1 꽉 찬 상태", 2, 3, 4);
          d.enqueue(5);                               // 여기서 증가: 2, 3, 4, 5 순서여야 함
          expectQueue(d, "regression: front=1 에서 증가", 2, 3, 4, 5);
          check(d.capacity == 6, "regression: front=1 증가 후 capacity");

          // front == 2 에서 꽉 찬 뒤 증가 (front * i 같은 잘못된 인덱스 계산이 드러남)
          DynamicArrayBasedCircularQueue<Integer> e2 = new DynamicArrayBasedCircularQueue<>(4);
          e2.enqueue(1);
          e2.enqueue(2);
          e2.enqueue(3);
          e2.enqueue(4);
          check(Objects.equals(e2.dequeue(), 1), "regression: front=2 만들기 dequeue 1");
          check(Objects.equals(e2.dequeue(), 2), "regression: front=2 만들기 dequeue 2");
          e2.enqueue(5);
          e2.enqueue(6);                              // front=2, rear=2, 꽉 참 (배열 끝을 넘어 감김)
          expectQueue(e2, "regression: front=2 꽉 찬 상태", 3, 4, 5, 6);
          e2.enqueue(7);                              // 증가
          expectQueue(e2, "regression: front=2 에서 증가", 3, 4, 5, 6, 7);
          e2.enqueue(8);
          expectQueue(e2, "regression: front=2 증가 후 enqueue", 3, 4, 5, 6, 7, 8);

          // 용량 1 -> 2 증가 직후 front=1 에서 다시 증가
          DynamicArrayBasedCircularQueue<Integer> f = new DynamicArrayBasedCircularQueue<>(1);
          f.enqueue(1);
          f.enqueue(2);                               // 증가 (용량 2)
          check(Objects.equals(f.dequeue(), 1), "regression: 증가 직후 dequeue");
          f.enqueue(3);                               // front=1, rear=0, 꽉 참
          expectQueue(f, "regression: 증가 직후 꽉 찬 상태", 2, 3);
          f.enqueue(4);                               // front=1 에서 증가
          expectQueue(f, "regression: front=1 에서 두 번째 증가", 2, 3, 4);

          // 꽉 찬 상태에서 dequeue 후 enqueue: 증가 없이 빈 자리 재사용
          DynamicArrayBasedCircularQueue<Integer> g = new DynamicArrayBasedCircularQueue<>(2);
          g.enqueue(1);
          g.enqueue(2);
          check(Objects.equals(g.dequeue(), 1), "regression: 꽉 찬 상태 dequeue 반환값");
          g.enqueue(3);
          check(g.capacity == 2, "regression: 빈 자리가 있는데 증가함");
          expectQueue(g, "regression: 꽉 찬 상태에서 dequeue 후 enqueue", 2, 3);

          // front 가 배열 끝에서 0 으로 감김 / rear 가 배열 끝에서 0 으로 감김
          DynamicArrayBasedCircularQueue<Integer> h = new DynamicArrayBasedCircularQueue<>(2);
          h.enqueue(1);
          h.enqueue(2);
          check(h.rear == 0, "regression: rear 가 capacity 에 도달하면 0 으로 감겨야 함");
          h.dequeue();
          h.dequeue();
          check(h.front == 0, "regression: front 가 capacity 에 도달하면 0 으로 감겨야 함");
          h.enqueue(3);
          h.enqueue(4);
          check(h.capacity == 2, "regression: 감김 후 불필요한 증가");
          expectQueue(h, "regression: front/rear 감김 후", 3, 4);

          // 빈 큐에서 dequeue / peek 이 여러 번 실패해도 front 가 움직이지 않음
          DynamicArrayBasedCircularQueue<Integer> i2 = new DynamicArrayBasedCircularQueue<>(2);
          i2.enqueue(1);
          i2.dequeue();
          expectThrows(EMPTY_EXCEPTION, () -> i2.dequeue(), "regression: 빈 큐 dequeue 1회");
          expectThrows(EMPTY_EXCEPTION, () -> i2.dequeue(), "regression: 빈 큐 dequeue 2회");
          expectThrows(EMPTY_EXCEPTION, () -> i2.peek(), "regression: 빈 큐 peek");
          check(i2.size() == 0, "regression: 빈 큐 dequeue 실패 후 size (음수가 되면 안 됨)");
          check(i2.isEmpty(), "regression: 빈 큐 dequeue 실패 후 isEmpty");
          i2.enqueue(2);
          check(i2.size() == 1, "regression: 실패 후 enqueue 의 size");
          expectQueue(i2, "regression: 빈 큐 dequeue 실패 후 enqueue", 2);
          check(Objects.equals(i2.dequeue(), 2), "regression: 실패 후 dequeue 반환값");

          // 비운 뒤(front == rear != 0) 재사용 + 증가
          DynamicArrayBasedCircularQueue<Integer> j = new DynamicArrayBasedCircularQueue<>(3);
          j.enqueue(1);
          j.enqueue(2);
          j.dequeue();
          j.dequeue();                                // front == rear == 2
          j.enqueue(3);
          j.enqueue(4);
          j.enqueue(5);                               // front=2, rear=2, 꽉 참
          j.enqueue(6);                               // 증가
          expectQueue(j, "regression: 비운 뒤 재사용 + 증가", 3, 4, 5, 6);

          // 꽉 찬 상태에서 null 이 거부된 뒤에도 정상 동작
          DynamicArrayBasedCircularQueue<Integer> k = new DynamicArrayBasedCircularQueue<>(1);
          k.enqueue(1);
          expectThrows(NULL_EXCEPTION, () -> k.enqueue(null), "regression: 꽉 찬 상태 enqueue(null)");
          check(k.capacity == 1, "regression: 꽉 찬 상태 null 거부가 리사이징을 일으킴");
          expectQueue(k, "regression: 꽉 찬 상태에서 null 거부 후", 1);
          k.enqueue(2);
          expectQueue(k, "regression: 꽉 찬 상태에서 null 거부 후 enqueue(2)", 1, 2);

          // dequeue 한 칸은 null 로 비워야 함 (참조가 남으면 메모리 누수)
          DynamicArrayBasedCircularQueue<Integer> l = new DynamicArrayBasedCircularQueue<>(2);
          l.enqueue(1);
          l.dequeue();
          check(l.queue[0] == null, "regression: dequeue 한 칸이 null 로 정리되지 않음");

          // 넣은 객체 그대로 (같은 인스턴스) 돌려줘야 함
          DynamicArrayBasedCircularQueue<String> m = new DynamicArrayBasedCircularQueue<>(1);
          String x = new String("x");
          String y = new String("y");
          m.enqueue(x);
          m.enqueue(y);
          check(m.peek() == x, "regression: peek 은 같은 인스턴스여야 함");
          check(m.dequeue() == x, "regression: dequeue 는 같은 인스턴스여야 함 (x)");
          check(m.dequeue() == y, "regression: dequeue 는 같은 인스턴스여야 함 (y)");
          check(m.isEmpty(), "regression: 객체 큐 비움");

          // 중복 값 / Integer 캐시 범위를 넘는 값 (== 비교 버그 확인)
          DynamicArrayBasedCircularQueue<Integer> n2 = new DynamicArrayBasedCircularQueue<>(1);
          n2.enqueue(1000);
          n2.enqueue(1000);
          n2.enqueue(1000);
          check(Objects.equals(n2.dequeue(), 1000), "regression: 중복 큰 값 dequeue 1");
          check(Objects.equals(n2.dequeue(), 1000), "regression: 중복 큰 값 dequeue 2");
          check(Objects.equals(n2.dequeue(), 1000), "regression: 중복 큰 값 dequeue 3");
          checkEmpty(n2, "regression: 중복 큰 값 전부 dequeue 후");
        }

        // 용량 증가 정책: 꽉 찼을 때만 2배 증가, 축소 없음
        static void testCapacityPolicy() {
          for (int init = 1; init <= 8; init++) {
            DynamicArrayBasedCircularQueue<Integer> mine = new DynamicArrayBasedCircularQueue<>(init);
            int expected = init;
            for (int i = 1; i <= 200; i++) {
              mine.enqueue(i);
              while (expected < i) {
                expected *= 2;
              }
              check(mine.capacity == expected, "init=" + init + ", " + i + "개 저장 후 capacity 기대=" + expected + ", 실제=" + mine.capacity);
            }

            for (int i = 1; i <= 200; i++) {          // 전부 dequeue 해도 용량은 줄지 않음
              check(Objects.equals(mine.dequeue(), i), "init=" + init + ": dequeue 순서 " + i);
            }
            check(mine.capacity == expected, "init=" + init + ": dequeue 후 capacity 가 변함 (축소 없음)");

            for (int i = 0; i < expected; i++) {      // 용량만큼 다시 채워도 증가하지 않음
              mine.enqueue(i);
            }
            check(mine.capacity == expected, "init=" + init + ": 용량만큼 재사용 시 증가하면 안 됨");
            mine.enqueue(-1);                         // 용량을 넘는 순간에만 증가
            check(mine.capacity == expected * 2, "init=" + init + ": 용량 초과 시 2배 증가");
          }
        }

        // 크기를 유지한 채 여러 바퀴 돌아도 용량이 늘어나지 않고 front/rear 순환이 정확한지 확인
        @SuppressWarnings("all")
        static void testSteadyRotation() {
          for (int cap = 1; cap <= 8; cap++) {
            for (int n = 0; n <= cap; n++) {
              String base = "cap=" + cap + ", n=" + n;
              List<Integer> ref = new ArrayList<>();
              DynamicArrayBasedCircularQueue<Integer> mine = newFilled(cap, n, ref);

              for (int i = 0; i < cap * 5 + 3; i++) {
                if (n > 0) {                          // dequeue -> enqueue (꽉 차 있어도 증가하면 안 됨)
                  Integer expected = ref.remove(0);
                  check(Objects.equals(mine.dequeue(), expected), base + " 순환 dequeue 반환값 " + i);
                  mine.enqueue(200 + i);
                  ref.add(200 + i);
                } else {                              // 빈 큐: enqueue -> dequeue
                  mine.enqueue(200 + i);
                  ref.add(200 + i);
                  Integer expected = ref.remove(0);
                  check(Objects.equals(mine.dequeue(), expected), base + " 순환 dequeue 반환값 " + i);
                }
                verify(mine, ref, base + " 순환 " + i);
                check(mine.capacity == cap, base + ": 순환 중 불필요한 증가 (" + i + "번째)");
              }
              drainAndCheck(mine, ref, base + " 순환 후");
            }
          }
        }

        // cap 1~8, front 위치(shift) 0~2*cap, n 0~20 의 모든 조합에서 연산을 검사한다.
        // (꽉 찬 상태 / 한 칸 남은 상태 / 여유 있는 상태 / 배열 끝을 넘어 감긴 상태 / 증가 직후 상태가 모두 포함됨)
        @SuppressWarnings("all")
        static void testExhaustiveSmall() {
          for (int cap = 1; cap <= 8; cap++) {
            for (int shift = 0; shift <= cap * 2; shift++) {
              for (int n = 0; n <= 20; n++) {
                String base = "cap=" + cap + ", shift=" + shift + ", n=" + n;

                // 채운 직후 + 추가로 25개까지 enqueue (증가가 여러 번 일어나는 구간 포함)
                {
                  List<Integer> ref = new ArrayList<>();
                  DynamicArrayBasedCircularQueue<Integer> mine = newRotated(cap, n, shift, ref);
                  verify(mine, ref, base + " 채운 직후");
                  for (int extra = 0; extra < 25; extra++) {
                    mine.enqueue(100 + extra);
                    ref.add(100 + extra);
                    verify(mine, ref, base + " 추가 enqueue " + (extra + 1) + "개 후");
                  }
                  drainAndCheck(mine, ref, base + " 추가 enqueue 후");
                }

                // k 번 dequeue 한 뒤 (k = 0 ~ n) 상태 확인 + 이어서 enqueue (증가 포함)
                for (int k = 0; k <= n; k++) {
                  List<Integer> ref = new ArrayList<>();
                  DynamicArrayBasedCircularQueue<Integer> mine = newRotated(cap, n, shift, ref);
                  for (int i = 0; i < k; i++) {
                    Integer expected = ref.remove(0);
                    Integer actual = mine.dequeue();
                    check(Objects.equals(expected, actual), base + " dequeue " + k + "번 중 " + i + "번째 반환값: 기대=" + expected + ", 실제=" + actual);
                  }
                  verify(mine, ref, base + " dequeue " + k + "번 후");
                  for (int i = 0; i < 25; i++) {
                    mine.enqueue(97 + i);              // 비워진 칸 재사용 -> 꽉 참 -> 증가
                    ref.add(97 + i);
                    verify(mine, ref, base + " dequeue " + k + "번 후 enqueue " + (i + 1) + "개");
                  }
                  drainAndCheck(mine, ref, base + " dequeue " + k + "번 + enqueue 후");
                }

                // 전부 dequeue -> 빈 큐 -> 재사용 (3회 반복)
                {
                  List<Integer> ref = new ArrayList<>();
                  DynamicArrayBasedCircularQueue<Integer> mine = newRotated(cap, n, shift, ref);
                  for (int round = 0; round < 3; round++) {
                    drainAndCheck(mine, ref, base + " 전부 dequeue round=" + round);
                    for (int i = 0; i < n + round; i++) {   // 비워진 뒤 재사용
                      mine.enqueue(i + 30 * round);
                      ref.add(i + 30 * round);
                    }
                    verify(mine, ref, base + " 재사용 후 round=" + round);
                  }
                  drainAndCheck(mine, ref, base + " 재사용 후 마지막");
                }

                // 현재 크기(경계)에서 enqueue / dequeue 번갈아: 경계에서 증가가 반복되거나 값이 밀리지 않는지
                {
                  List<Integer> ref = new ArrayList<>();
                  DynamicArrayBasedCircularQueue<Integer> mine = newRotated(cap, n, shift, ref);
                  for (int i = 0; i < 6; i++) {
                    mine.enqueue(90 + i);              // enqueue -> dequeue
                    ref.add(90 + i);
                    verify(mine, ref, base + " 경계 enqueue(" + (90 + i) + ")");
                    Integer expected = ref.remove(0);
                    check(Objects.equals(mine.dequeue(), expected), base + " 경계 dequeue 반환값 " + i);
                    verify(mine, ref, base + " 경계 dequeue " + i);
                  }
                  for (int i = 0; i < 6; i++) {
                    mine.enqueue(80 + i);              // enqueue, enqueue -> dequeue
                    ref.add(80 + i);
                    mine.enqueue(70 + i);
                    ref.add(70 + i);
                    Integer expected = ref.remove(0);
                    check(Objects.equals(mine.dequeue(), expected), base + " 경계 enqueue,enqueue,dequeue 반환값 " + i);
                    verify(mine, ref, base + " 경계 enqueue,enqueue,dequeue " + i);
                  }
                  drainAndCheck(mine, ref, base + " 경계 테스트 후");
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
              DynamicArrayBasedCircularQueue<Integer> mine = new DynamicArrayBasedCircularQueue<>(cap);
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
              drainAndCheck(mine, ref, "cap=" + cap + ", 연산 순서: " + ops + " 마지막");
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
            DynamicArrayBasedCircularQueue<Integer> mine = new DynamicArrayBasedCircularQueue<>(cap);
            List<Integer> ref = new ArrayList<>();
            List<String> log = new ArrayList<>();

            try {
              for (int step = 0; step < 300; step++) {
                boolean growing = (step / 50) % 2 == 0;   // 50스텝마다 enqueue 위주 <-> dequeue 위주 (빈 큐 / 재확장 유도)
                int v = r.nextInt(100);
                int op = r.nextInt(8);
                if (growing && op >= 4 && op <= 6 && r.nextInt(3) != 0) {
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
                  case 7 -> {                              // null 입력은 거부, 상태(용량 포함)는 그대로
                    log.add("enqueue(null)");
                    int capBefore = mine.capacity;
                    expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), "enqueue(null)");
                    check(mine.capacity == capBefore, "enqueue(null) 이 리사이징을 일으킴");
                  }
                }

                verify(mine, ref, "step " + step);
                check(mine.capacity % cap == 0 && Integer.bitCount(mine.capacity / cap) == 1,
                    "step " + step + ": capacity(" + mine.capacity + ") 가 초기 용량(" + cap + ")의 2^k 배가 아님");
              }
              drainAndCheck(mine, ref, "trial 종료");
            } catch (AssertionError | RuntimeException e) {
              throw new AssertionError("[trial=" + t + ", cap=" + cap + ", 연산 " + log.size() + "개 실행] 원인: " + e
                  + " | 마지막 연산: " + recent(log) + " | ref 상태: " + ref, e);
            }
          }
        }

        @SuppressWarnings("all")
        static void testLarge() {
          int n = 300_000;
          DynamicArrayBasedCircularQueue<Integer> a = new DynamicArrayBasedCircularQueue<>(1);

          long start = System.nanoTime();
          for (int i = 0; i < n; i++) {
            a.enqueue(i);
          }
          long ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 1000, "enqueue " + n + "번에 " + ms + "ms: 용량 증가가 2배 방식(amortized O(1))이 아닐 수 있음");
          check(a.size() == n, "large: size");
          check(!a.isEmpty(), "large: isEmpty");
          check(Objects.equals(a.peek(), 0), "large: peek");
          checkStructure(a, "large enqueue 후");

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

          // front 가 0 이 아닌 상태에서 큰 증가가 여러 번 일어나도 순서가 유지되는지
          DynamicArrayBasedCircularQueue<Integer> b = new DynamicArrayBasedCircularQueue<>(1);
          for (int i = 0; i < 1_000; i++) {
            b.enqueue(i);
          }
          for (int i = 0; i < 500; i++) {
            check(Objects.equals(b.dequeue(), i), "large: front 이동용 dequeue " + i);
          }
          for (int i = 1_000; i < n; i++) {
            b.enqueue(i);
          }
          check(b.size() == n - 500, "large: front 이동 후 증가 size");
          checkStructure(b, "large front 이동 후 증가");
          for (int i = 500; i < n; i++) {
            check(Objects.equals(b.dequeue(), i), "large: front 이동 후 증가 dequeue 순서 " + i);
          }
          checkEmpty(b, "large front 이동 후 증가 -> 전부 dequeue");

          // 같은 크기 근처에서 dequeue / enqueue 반복: 매번 증가하거나 복사하면 매우 느려짐
          DynamicArrayBasedCircularQueue<Integer> c = new DynamicArrayBasedCircularQueue<>(1);
          for (int i = 0; i < 1_000; i++) {
            c.enqueue(i);
          }
          int capBefore = c.capacity;
          start = System.nanoTime();
          for (int i = 0; i < 1_000_000; i++) {
            Integer got = c.dequeue();
            if (!Objects.equals(got, i)) {
              check(false, "large: dequeue/enqueue 반복 반환값 " + i);
            }
            c.enqueue(1_000 + i);
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 1000, "dequeue/enqueue 100만 번 반복에 " + ms + "ms: O(1) 이어야 함");
          check(c.capacity == capBefore, "large: 크기를 유지하는데 capacity 가 증가함 (" + capBefore + " -> " + c.capacity + ")");
          check(c.size() == 1_000, "large: dequeue/enqueue 반복 후 size");
          check(Objects.equals(c.peek(), 1_000_000), "large: dequeue/enqueue 반복 후 peek");
          checkStructure(c, "large dequeue/enqueue 반복 후");

          // 빈 큐 <-> 1개 상태 반복 (용량 1)
          DynamicArrayBasedCircularQueue<Integer> d = new DynamicArrayBasedCircularQueue<>(1);
          start = System.nanoTime();
          for (int i = 0; i < 1_000_000; i++) {
            d.enqueue(i);
            Integer got = d.dequeue();
            if (!Objects.equals(got, i)) {
              check(false, "large: 용량 1 enqueue/dequeue 반복 반환값 " + i);
            }
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 1000, "용량 1 enqueue/dequeue 100만 번 반복에 " + ms + "ms: O(1) 이어야 함");
          check(d.capacity == 1, "large: 용량 1 반복 중 불필요한 증가");
          checkEmpty(d, "large 용량 1 enqueue/dequeue 반복 후");
        }

        // ---------- 검증 도구 ----------

        // 서로 다른 값으로 n 개를 채움 (front = 0 에서 시작)
        static DynamicArrayBasedCircularQueue<Integer> newFilled(int cap, int n, List<Integer> ref) {
          DynamicArrayBasedCircularQueue<Integer> q = new DynamicArrayBasedCircularQueue<>(cap);
          for (int i = 0; i < n; i++) {
            q.enqueue(i + 10);                       // 서로 다른 값 → 밀림/덮어쓰기 버그가 드러남
            ref.add(i + 10);                         // ref 의 첫 원소 = 큐의 front
          }
          return q;
        }

        // 더미 값을 shift 개 넣었다 빼서 front 를 이동시킨 뒤 n 개를 채움 (rear 가 배열 끝을 넘어 감기는 상태 포함)
        static DynamicArrayBasedCircularQueue<Integer> newRotated(int cap, int n, int shift, List<Integer> ref) {
          DynamicArrayBasedCircularQueue<Integer> q = new DynamicArrayBasedCircularQueue<>(cap);
          for (int i = 0; i < shift; i++) {
            q.enqueue(-1 - i);
          }
          for (int i = 0; i < shift; i++) {
            q.dequeue();
          }
          for (int i = 0; i < n; i++) {
            q.enqueue(i + 10);
            ref.add(i + 10);
          }
          return q;
        }

        static void expectQueue(DynamicArrayBasedCircularQueue<Integer> mine, String where, Integer... frontToRear) {
          verify(mine, new ArrayList<>(Arrays.asList(frontToRear)), where);
        }

        // size, isEmpty, peek(또는 빈 큐의 예외), 내부 구조, 내부 원소 순서를 비교 (큐 상태를 바꾸지 않음)
        @SuppressWarnings("all")
        static void verify(DynamicArrayBasedCircularQueue<Integer> mine, List<Integer> ref, String where) {
          check(mine.size() == ref.size(), where + ": size " + mine.size() + " != " + ref.size());
          check(mine.isEmpty() == ref.isEmpty(), where + ": isEmpty");
          if (ref.isEmpty()) {
            checkEmpty(mine, where);
            return;
          }

          Integer expected = ref.get(0);
          Integer actual = mine.peek();
          check(Objects.equals(expected, actual), where + ": peek 기대=" + expected + ", 실제=" + actual);
          checkStructure(mine, where);

          for (int i = 0; i < ref.size(); i++) {
            Object inner = mine.queue[(mine.front + i) % mine.capacity];
            if (!Objects.equals(inner, ref.get(i))) {
              throw new AssertionError(where + ": 내부 " + i + "번째 원소 기대=" + ref.get(i) + ", 실제=" + inner);
            }
          }
        }

        // 전부 dequeue 하면서 ref 와 비교 (ref 도 함께 비워짐). 마지막에 빈 큐 상태까지 확인
        @SuppressWarnings("all")
        static void drainAndCheck(DynamicArrayBasedCircularQueue<Integer> mine, List<Integer> ref, String where) {
          while (!ref.isEmpty()) {
            Integer expected = ref.remove(0);
            Integer actual = mine.dequeue();
            check(Objects.equals(expected, actual), where + ": 전체 dequeue 기대=" + expected + ", 실제=" + actual);
            verify(mine, ref, where + " (전체 dequeue 중, 남은 " + ref.size() + "개)");
          }
          checkEmpty(mine, where + " (전체 dequeue 후)");
        }

        // 빈 큐는 dequeue / peek 이 모두 예외여야 하고, 실패한 연산이 상태(front / rear)를 바꾸면 안 됨 (여러 번 반복)
        @SuppressWarnings("all")
        static void checkEmpty(DynamicArrayBasedCircularQueue<Integer> mine, String where) {
          check(mine.isEmpty(), where + ": isEmpty");
          check(mine.size() == 0, where + ": size");
          int front = mine.front;
          int rear = mine.rear;
          for (int i = 0; i < 3; i++) {
            expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), where + ": 빈 큐 dequeue");
            expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 큐 peek");
          }
          check(mine.isEmpty(), where + ": 예외 발생 후 isEmpty");
          check(mine.size() == 0, where + ": 예외 발생 후 size 가 변함");
          check(mine.front == front && mine.rear == rear, where + ": 빈 큐 예외가 front/rear 를 바꿈");
          checkStructure(mine, where + " (빈 큐 예외 후)");
        }

        // 내부 불변식 검증 (값만 비교해서는 잡히지 않는 front / rear / 잔여 참조 버그 확인용)
        // capacity == 배열 길이, front/rear 범위, rear == (front + size) % capacity,
        // 사용 중인 칸은 non-null, 사용하지 않는 칸은 null
        static void checkStructure(DynamicArrayBasedCircularQueue<?> q, String where) {
          int cap = q.capacity;
          check(cap >= 1, where + ": capacity < 1");
          check(q.queue.length == cap, where + ": capacity(" + cap + ") != 배열 길이(" + q.queue.length + ")");
          check(q.size == q.size(), where + ": size 필드와 size() 불일치");
          check(q.size >= 0 && q.size <= cap, where + ": size(" + q.size + ") 범위 오류 (capacity=" + cap + ")");
          check(q.front >= 0 && q.front < cap, where + ": front(" + q.front + ") 범위 오류 (capacity=" + cap + ")");
          check(q.rear >= 0 && q.rear < cap, where + ": rear(" + q.rear + ") 범위 오류 (capacity=" + cap + ")");
          check(q.rear == (q.front + q.size) % cap,
              where + ": rear(" + q.rear + ") != (front(" + q.front + ") + size(" + q.size + ")) % capacity(" + cap + ")");

          for (int i = 0; i < cap; i++) {
            boolean live = ((i - q.front + cap) % cap) < q.size;
            if (live && q.queue[i] == null) {
              throw new AssertionError(where + ": 사용 중인 칸 " + i + " 이 null (원소 유실)");
            }
            if (!live && q.queue[i] != null) {
              throw new AssertionError(where + ": 사용하지 않는 칸 " + i + " 에 값이 남아 있음 (dequeue 시 null 처리 누락 / 리사이징 잔여)");
            }
          }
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
  }
}
