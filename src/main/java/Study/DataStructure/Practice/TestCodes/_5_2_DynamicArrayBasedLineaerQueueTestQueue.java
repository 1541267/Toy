package Study.DataStructure.Practice.TestCodes;

public class _5_2_DynamicArrayBasedLineaerQueueTestQueue {

  public static void main(String[] args) {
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
  }
}
