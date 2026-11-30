package Study.DataStructure.Practice.TestCodes;

public class _5_1_LinkedListBasedLinearQueueTestCode {

  public static void main(String[] args) {
    System.out.println("""
        static final Class<? extends RuntimeException> NULL_EXCEPTION = NullPointerException.class;
        static final Class<? extends RuntimeException> EMPTY_EXCEPTION = NoSuchElementException.class;

        public static void main(String[] args) {
          testEmpty();                // 빈 큐
          testNullPolicy();           // null 입력 거부 + 거부 후 상태 유지
          testRegression();           // 구현 중 나오기 쉬운 버그 재현 시나리오
          testExhaustiveSmall();      // 작은 크기에서 모든 상태의 enqueue/dequeue/peek (전수 검사)
          testExhaustiveSequences();  // enqueue/dequeue 모든 조합 (연쇄 버그 확인)
          testRandom();               // ArrayDeque 와 비교하는 랜덤 테스트
          testLarge();                // 대량 데이터 + 성능(tail 활용)
          System.out.println("ALL PASSED");
        }

        // ---------- 시나리오 테스트 ----------

        static void testEmpty() {
          LinkedListBasedLinearQueue<Integer> q = new LinkedListBasedLinearQueue<>();
          checkEmpty(q, "empty");
        }

        // n 0~10 에서 null 입력이 거부되고, 거부된 enqueue 가 상태(size / head / tail)를 바꾸지 않는지 확인
        static void testNullPolicy() {
          for (int n = 0; n <= 10; n++) {
            String base = "n=" + n;
            Deque<Integer> ref = new ArrayDeque<>();
            LinkedListBasedLinearQueue<Integer> mine = newFilled(n, ref);

            expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), base + ": enqueue(null)");
            expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), base + ": enqueue(null) 두 번째");
            verify(mine, ref, base + " null 거부 후");

            mine.enqueue(1);                          // 거부 이후에도 정상 동작하는지
            ref.addLast(1);
            verify(mine, ref, base + " null 거부 후 enqueue(1)");
            mine.enqueue(2);
            ref.addLast(2);
            verify(mine, ref, base + " null 거부 후 enqueue(2)");
          }
        }

        // 구현 중 실제로 나오기 쉬운 버그를 그대로 재현하는 시나리오 (실패 위치가 바로 원인을 가리키도록 따로 분리)
        @SuppressWarnings("all")
        static void testRegression() {
          // FIFO 순서
          LinkedListBasedLinearQueue<Integer> a = new LinkedListBasedLinearQueue<>();
          a.enqueue(1);
          a.enqueue(2);
          a.enqueue(3);
          expectQueue(a, "regression: enqueue 1,2,3", 1, 2, 3);
          check(Objects.equals(a.dequeue(), 1), "regression: dequeue 반환값 1");
          check(Objects.equals(a.dequeue(), 2), "regression: dequeue 반환값 2");
          check(Objects.equals(a.dequeue(), 3), "regression: dequeue 반환값 3");
          checkEmpty(a, "regression: 전부 dequeue 후");

          // 노드 2개 이상일 때 연결 방향 (tail.next = newNode 가 아니면 head.next 가 끊겨 2번째 값이 유실됨)
          LinkedListBasedLinearQueue<Integer> b = new LinkedListBasedLinearQueue<>();
          b.enqueue(1);
          b.enqueue(2);
          check(b.head.next == b.tail, "regression: head.next 가 tail 을 가리키지 않음 (연결 방향 오류)");
          check(Objects.equals(b.dequeue(), 1), "regression: 2개 중 첫 dequeue");
          check(b.size() == 1, "regression: 첫 dequeue 후 size");
          check(Objects.equals(b.peek(), 2), "regression: 첫 dequeue 후 peek (2 가 유실됨)");
          expectQueue(b, "regression: 2개 중 1개 dequeue 후", 2);
          check(Objects.equals(b.dequeue(), 2), "regression: 둘째 dequeue");
          checkEmpty(b, "regression: 2개 전부 dequeue 후");

          // peek 은 상태를 바꾸지 않음
          LinkedListBasedLinearQueue<Integer> c = new LinkedListBasedLinearQueue<>();
          c.enqueue(5);
          c.enqueue(6);
          check(Objects.equals(c.peek(), 5), "regression: peek 1회");
          check(Objects.equals(c.peek(), 5), "regression: peek 2회 (peek 이 head 를 움직임)");
          check(c.size() == 2, "regression: peek 후 size");
          expectQueue(c, "regression: peek 반복 후", 5, 6);

          // 마지막 원소를 빼고 난 뒤 stale tail 이 남으면 다음 enqueue 가 끊긴 노드에 붙음
          LinkedListBasedLinearQueue<Integer> d = new LinkedListBasedLinearQueue<>();
          d.enqueue(1);
          d.dequeue();
          check(d.head == null && d.tail == null, "regression: 마지막 원소 dequeue 후 head/tail 은 null 이어야 함");
          d.enqueue(2);
          check(d.head == d.tail, "regression: 원소 1개일 때 head == tail 이어야 함");
          d.enqueue(3);
          expectQueue(d, "regression: 비운 뒤 enqueue 2,3", 2, 3);
          check(Objects.equals(d.dequeue(), 2), "regression: 비운 뒤 dequeue 반환값 2");
          check(Objects.equals(d.dequeue(), 3), "regression: 비운 뒤 dequeue 반환값 3");
          checkEmpty(d, "regression: 비운 뒤 재사용 후 전부 dequeue");

          // enqueue / dequeue 교차: head 와 tail 이 같은 노드가 되었다 갈라지는 구간
          LinkedListBasedLinearQueue<Integer> e = new LinkedListBasedLinearQueue<>();
          e.enqueue(1);
          e.enqueue(2);
          check(Objects.equals(e.dequeue(), 1), "regression: 교차 dequeue 1");
          e.enqueue(3);
          expectQueue(e, "regression: 교차 enqueue(3) 후", 2, 3);
          check(Objects.equals(e.dequeue(), 2), "regression: 교차 dequeue 2");
          check(Objects.equals(e.dequeue(), 3), "regression: 교차 dequeue 3");
          e.enqueue(4);
          expectQueue(e, "regression: 교차 후 비운 뒤 enqueue(4)", 4);

          // 빈 큐에서 dequeue / peek 이 여러 번 실패해도 size 가 음수로 내려가지 않고 상태 유지
          LinkedListBasedLinearQueue<Integer> f = new LinkedListBasedLinearQueue<>();
          f.enqueue(1);
          f.dequeue();
          expectThrows(EMPTY_EXCEPTION, () -> f.dequeue(), "regression: 빈 큐 dequeue 1회");
          expectThrows(EMPTY_EXCEPTION, () -> f.dequeue(), "regression: 빈 큐 dequeue 2회");
          expectThrows(EMPTY_EXCEPTION, () -> f.peek(), "regression: 빈 큐 peek");
          check(f.size() == 0, "regression: 빈 큐 dequeue 실패 후 size (음수가 되면 안 됨)");
          check(f.isEmpty(), "regression: 빈 큐 dequeue 실패 후 isEmpty");
          f.enqueue(2);
          check(f.size() == 1, "regression: 실패 후 enqueue 의 size");
          expectQueue(f, "regression: 빈 큐 dequeue 실패 후 enqueue", 2);

          // 원소가 1개일 때 null 이 거부된 뒤에도 정상 동작
          LinkedListBasedLinearQueue<Integer> g = new LinkedListBasedLinearQueue<>();
          g.enqueue(1);
          expectThrows(NULL_EXCEPTION, () -> g.enqueue(null), "regression: 원소 1개 상태 enqueue(null)");
          expectQueue(g, "regression: 원소 1개 상태에서 null 거부 후", 1);
          g.enqueue(2);
          expectQueue(g, "regression: 원소 1개 상태에서 null 거부 후 enqueue(2)", 1, 2);

          // 넣은 객체 그대로 (같은 인스턴스) 돌려줘야 함
          LinkedListBasedLinearQueue<String> h = new LinkedListBasedLinearQueue<>();
          String x = new String("x");
          String y = new String("y");
          h.enqueue(x);
          h.enqueue(y);
          check(h.peek() == x, "regression: peek 은 같은 인스턴스여야 함");
          check(h.dequeue() == x, "regression: dequeue 는 같은 인스턴스여야 함 (x)");
          check(h.dequeue() == y, "regression: dequeue 는 같은 인스턴스여야 함 (y)");
          check(h.isEmpty(), "regression: 객체 큐 비움");

          // 중복 값 / Integer 캐시 범위를 넘는 값 (== 비교 버그 확인)
          LinkedListBasedLinearQueue<Integer> i = new LinkedListBasedLinearQueue<>();
          i.enqueue(1000);
          i.enqueue(1000);
          i.enqueue(1000);
          check(Objects.equals(i.dequeue(), 1000), "regression: 중복 큰 값 dequeue 1");
          check(Objects.equals(i.dequeue(), 1000), "regression: 중복 큰 값 dequeue 2");
          check(Objects.equals(i.dequeue(), 1000), "regression: 중복 큰 값 dequeue 3");
          checkEmpty(i, "regression: 중복 큰 값 전부 dequeue 후");
        }

        // n 0~20 의 모든 크기에서 모든 상태에 대해 연산을 검사한다.
        // (빈 큐 / 원소 1개 / head == tail 경계 / 여러 개가 모두 포함됨)
        static void testExhaustiveSmall() {
          for (int n = 0; n <= 20; n++) {
            String base = "n=" + n;

            // 채운 직후 + 추가로 0~25개 더 enqueue
            for (int extra = 0; extra <= 25; extra++) {
              Deque<Integer> ref = new ArrayDeque<>();
              LinkedListBasedLinearQueue<Integer> mine = newFilled(n, ref);
              verify(mine, ref, base + " 채운 직후");
              for (int i = 0; i < extra; i++) {
                mine.enqueue(100 + i);
                ref.addLast(100 + i);
              }
              verify(mine, ref, base + " 추가 enqueue " + extra + "개 후");
            }

            // k 번 dequeue 한 뒤 (k = 0 ~ n) 상태 확인 + 이어서 enqueue / dequeue
            for (int k = 0; k <= n; k++) {
              Deque<Integer> ref = new ArrayDeque<>();
              LinkedListBasedLinearQueue<Integer> mine = newFilled(n, ref);
              for (int i = 0; i < k; i++) {
                Integer expected = ref.removeFirst();
                Integer actual = mine.dequeue();
                check(Objects.equals(expected, actual), base + " dequeue " + k + "번 중 " + i + "번째 반환값: 기대=" + expected + ", 실제=" + actual);
              }
              verify(mine, ref, base + " dequeue " + k + "번 후");
              mine.enqueue(97);                       // dequeue 뒤에도 tail 연결이 정상인지
              ref.addLast(97);
              verify(mine, ref, base + " dequeue " + k + "번 후 enqueue(97)");
              mine.enqueue(98);
              ref.addLast(98);
              verify(mine, ref, base + " dequeue " + k + "번 후 enqueue(98)");
              Integer expected = ref.removeFirst();
              check(Objects.equals(mine.dequeue(), expected), base + " dequeue " + k + "번 후 추가 dequeue 반환값");
              verify(mine, ref, base + " dequeue " + k + "번 후 추가 dequeue");
            }

            // 전부 dequeue -> 빈 큐 -> 재사용 (3회 반복)
            {
              Deque<Integer> ref = new ArrayDeque<>();
              LinkedListBasedLinearQueue<Integer> mine = newFilled(n, ref);
              for (int round = 0; round < 3; round++) {
                while (!ref.isEmpty()) {
                  Integer expected = ref.removeFirst();
                  Integer actual = mine.dequeue();
                  check(Objects.equals(expected, actual), base + " 전부 dequeue round=" + round + " 반환값: 기대=" + expected + ", 실제=" + actual);
                  verify(mine, ref, base + " 전부 dequeue round=" + round);
                }
                checkEmpty(mine, base + " 전부 dequeue 후 round=" + round);
                for (int i = 0; i < n + round; i++) {   // 비워진 뒤 재사용 (stale head/tail 확인)
                  mine.enqueue(i + 30 * round);
                  ref.addLast(i + 30 * round);
                }
                verify(mine, ref, base + " 재사용 후 round=" + round);
              }
            }

            // 현재 크기에서 enqueue / dequeue 번갈아: 경계에서 head/tail 이 꼬이지 않는지
            {
              Deque<Integer> ref = new ArrayDeque<>();
              LinkedListBasedLinearQueue<Integer> mine = newFilled(n, ref);
              for (int i = 0; i < 6; i++) {
                mine.enqueue(90 + i);                 // enqueue -> dequeue
                ref.addLast(90 + i);
                verify(mine, ref, base + " 경계 enqueue(" + (90 + i) + ")");
                Integer expected = ref.removeFirst();
                check(Objects.equals(mine.dequeue(), expected), base + " 경계 dequeue 반환값 " + i);
                verify(mine, ref, base + " 경계 dequeue " + i);
              }
              for (int i = 0; i < 6; i++) {
                mine.enqueue(80 + i);                 // enqueue, enqueue -> dequeue
                ref.addLast(80 + i);
                mine.enqueue(70 + i);
                ref.addLast(70 + i);
                Integer expected = ref.removeFirst();
                check(Objects.equals(mine.dequeue(), expected), base + " 경계 enqueue,enqueue,dequeue 반환값 " + i);
                verify(mine, ref, base + " 경계 enqueue,enqueue,dequeue " + i);
              }
              for (int i = 0; i < 6; i++) {
                Integer expected = ref.removeFirst();   // dequeue, dequeue -> enqueue (비워질 때까지 반복)
                check(Objects.equals(mine.dequeue(), expected), base + " 경계 dequeue,dequeue,enqueue 첫 반환값 " + i);
                if (!ref.isEmpty()) {
                  expected = ref.removeFirst();
                  check(Objects.equals(mine.dequeue(), expected), base + " 경계 dequeue,dequeue,enqueue 둘째 반환값 " + i);
                }
                mine.enqueue(60 + i);
                ref.addLast(60 + i);
                verify(mine, ref, base + " 경계 dequeue,dequeue,enqueue " + i);
              }
            }
          }
        }

        // 시작 크기 0~3 에서 enqueue / dequeue 길이 11 의 모든 조합 (2^11 가지). 빈 큐에서의 dequeue 도 포함.
        // (앞 연산이 남긴 잘못된 head / tail 상태가 뒤 연산에서 드러나는 버그 확인)
        @SuppressWarnings("all")
        static void testExhaustiveSequences() {
          int len = 11;

          for (int start = 0; start <= 3; start++) {
            for (int mask = 0; mask < (1 << len); mask++) {
              Deque<Integer> ref = new ArrayDeque<>();
              LinkedListBasedLinearQueue<Integer> mine = newFilled(start, ref);
              StringBuilder ops = new StringBuilder();

              for (int step = 0; step < len; step++) {
                boolean isEnqueue = ((mask >> step) & 1) == 1;
                ops.append(isEnqueue ? "enqueue " : "dequeue ");
                String where = "start=" + start + ", 연산 순서: " + ops;

                if (isEnqueue) {
                  mine.enqueue(step + 100);
                  ref.addLast(step + 100);
                } else if (ref.isEmpty()) {
                  expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), where + ": 빈 큐 dequeue");
                } else {
                  Integer expected = ref.removeFirst();
                  Integer actual = mine.dequeue();
                  check(Objects.equals(expected, actual), where + ": dequeue 반환값 기대=" + expected + ", 실제=" + actual);
                }
                verify(mine, ref, where);
              }
            }
          }
        }

        // ArrayDeque 와 결과를 비교하는 랜덤 테스트 (seed 고정 → 항상 같은 결과로 재현 가능)
        @SuppressWarnings("all")
        static void testRandom() {
          Random r = new Random(1);

          for (int t = 0; t < 1000; t++) {
            LinkedListBasedLinearQueue<Integer> mine = new LinkedListBasedLinearQueue<>();
            Deque<Integer> ref = new ArrayDeque<>();
            List<String> log = new ArrayList<>();

            try {
              for (int step = 0; step < 300; step++) {
                boolean growing = (step / 50) % 2 == 0;   // 50스텝마다 enqueue 위주 <-> dequeue 위주 (빈 큐 / 재사용 유도)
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
                    ref.addLast(v);
                  }
                  case 3 -> {                              // peek (빈 큐면 예외)
                    log.add("peek");
                    if (ref.isEmpty()) {
                      expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), "peek: 빈 큐");
                    } else {
                      Integer expected = ref.peekFirst();
                      Integer actual = mine.peek();
                      check(Objects.equals(expected, actual), "peek 값: 기대=" + expected + ", 실제=" + actual);
                    }
                  }
                  case 4, 5, 6 -> {                        // dequeue (빈 큐면 예외)
                    log.add("dequeue");
                    if (ref.isEmpty()) {
                      expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), "dequeue: 빈 큐");
                    } else {
                      Integer expected = ref.removeFirst();
                      Integer actual = mine.dequeue();
                      check(Objects.equals(expected, actual), "dequeue 반환값: 기대=" + expected + ", 실제=" + actual);
                    }
                  }
                  case 7 -> {                              // null 입력은 거부, 상태는 그대로
                    log.add("enqueue(null)");
                    expectThrows(NULL_EXCEPTION, () -> mine.enqueue(null), "enqueue(null)");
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
          LinkedListBasedLinearQueue<Integer> a = new LinkedListBasedLinearQueue<>();

          long start = System.nanoTime();
          for (int i = 0; i < n; i++) {
            a.enqueue(i);
          }
          long ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 1000, "enqueue " + n + "번에 " + ms + "ms: O(1) 이어야 함 (tail 활용 확인)");
          check(a.size() == n, "large: size");
          check(!a.isEmpty(), "large: isEmpty");
          check(Objects.equals(a.peek(), 0), "large: peek");
          checkStructure(a, "large enqueue 후");

          start = System.nanoTime();
          for (int i = 0; i < n; i++) {                // 앞에서부터 전부 dequeue: 반환 순서 확인
            check(Objects.equals(a.peek(), i), "large: peek 순서 " + i);
            Integer got = a.dequeue();
            check(Objects.equals(got, i), "large: dequeue 순서 " + i);
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 1000, "dequeue " + n + "번에 " + ms + "ms: O(1) 이어야 함");
          check(a.size() == 0, "large: 전부 dequeue 후 size");
          checkEmpty(a, "large 전부 dequeue 후");

          for (int i = 0; i < 1_000; i++) {            // 비워진 뒤 재사용
            a.enqueue(i * 2);
          }
          for (int i = 0; i < 1_000; i++) {
            check(Objects.equals(a.dequeue(), i * 2), "large: 재사용 후 dequeue 순서 " + i);
          }
          checkEmpty(a, "large 재사용 후 전부 dequeue");

          // 1000 개가 쌓인 상태에서 enqueue / dequeue 반복: 매번 순회하면 매우 느려짐
          LinkedListBasedLinearQueue<Integer> b = new LinkedListBasedLinearQueue<>();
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
          check(ms < 1000, "enqueue/dequeue 100만 번 반복에 " + ms + "ms: O(1) 이어야 함");
          check(b.size() == 1_000, "large: enqueue/dequeue 반복 후 size");
          check(Objects.equals(b.peek(), 1_000_000), "large: enqueue/dequeue 반복 후 peek");
          checkStructure(b, "large enqueue/dequeue 반복 후");

          // 빈 큐 <-> 1개 상태 반복
          LinkedListBasedLinearQueue<Integer> c = new LinkedListBasedLinearQueue<>();
          start = System.nanoTime();
          for (int i = 0; i < 1_000_000; i++) {
            c.enqueue(i);
            Integer got = c.dequeue();
            if (!Objects.equals(got, i)) {
              check(false, "large: 빈 큐 <-> 1개 반복 반환값 " + i);
            }
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 1000, "빈 큐 <-> 1개 100만 번 반복에 " + ms + "ms: O(1) 이어야 함");
          checkEmpty(c, "large 빈 큐 <-> 1개 반복 후");
        }

        // ---------- 검증 도구 ----------

        static LinkedListBasedLinearQueue<Integer> newFilled(int n, Deque<Integer> ref) {
          LinkedListBasedLinearQueue<Integer> q = new LinkedListBasedLinearQueue<>();
          for (int i = 0; i < n; i++) {
            q.enqueue(i + 10);                       // 서로 다른 값 → 순서/연결 버그가 드러남
            ref.addLast(i + 10);                     // ref 의 첫 원소 = 큐의 head
          }
          return q;
        }

        static void expectQueue(LinkedListBasedLinearQueue<Integer> mine, String where, Integer... frontToBack) {
          verify(mine, new ArrayDeque<>(Arrays.asList(frontToBack)), where);
        }

        // size, isEmpty, peek(또는 빈 큐의 예외), 내부 연결 구조, head -> tail 순회 값까지 한 번에 비교 (작은 크기에서만 사용)
        @SuppressWarnings("all")
        static void verify(LinkedListBasedLinearQueue<Integer> mine, Deque<Integer> ref, String where) {
          check(mine.size() == ref.size(), where + ": size " + mine.size() + " != " + ref.size());
          check(mine.isEmpty() == ref.isEmpty(), where + ": isEmpty");
          checkStructure(mine, where);                // 노드 수가 size 와 같음이 보장된 뒤에 값 순회

          if (ref.isEmpty()) {
            expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 큐 peek");
            expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), where + ": 빈 큐 dequeue");
            check(mine.size() == 0, where + ": 빈 큐 예외 후 size");
            checkStructure(mine, where + " (빈 큐 예외 후)");
          } else {
            Integer expected = ref.peekFirst();
            Integer actual = mine.peek();
            check(Objects.equals(expected, actual), where + ": peek 기대=" + expected + ", 실제=" + actual);
            check(Objects.equals(mine.tail.data, ref.peekLast()), where + ": tail 값 기대=" + ref.peekLast() + ", 실제=" + mine.tail.data);

            Node<Integer> cur = mine.head;
            int k = 0;
            for (Integer value : ref) {
              check(Objects.equals(cur.data, value), where + ": 순회 값 (" + k + ") 기대=" + value + ", 실제=" + cur.data);
              cur = cur.next;
              k++;
            }
          }
        }

        // head ~ tail 연결 구조 검증 (값만 비교해서는 잡히지 않는 tail 버그 / 연결 방향 버그 확인용)
        // 빈 큐면 head == tail == null, 아니면 head 부터 센 노드 수 == size, 마지막 노드 == tail, tail.next == null
        static void checkStructure(LinkedListBasedLinearQueue<Integer> q, String where) {
          int size = q.size();

          if (size == 0) {
            check(q.head == null && q.tail == null, where + ": 빈 큐인데 head/tail 이 null 이 아님");
            return;
          }

          check(q.head != null && q.tail != null, where + ": size > 0 인데 head/tail 이 null");
          check(q.tail.next == null, where + ": tail.next != null");

          int count = 0;
          Node<Integer> cur = q.head;
          Node<Integer> last = null;

          while (cur != null) {
            last = cur;
            cur = cur.next;
            count++;
            check(count <= size, where + ": 노드 수가 size 보다 많음 (유실/순환 의심)");
          }

          check(count == size, where + ": head 부터 센 노드 수(" + count + ") != size(" + size + ")");
          check(last == q.tail, where + ": 마지막 노드 != tail");
        }

        // 빈 큐는 dequeue / peek 이 모두 예외여야 하고, 실패한 연산이 상태를 바꾸면 안 됨 (여러 번 반복)
        @SuppressWarnings("all")
        static void checkEmpty(LinkedListBasedLinearQueue<Integer> mine, String where) {
          check(mine.isEmpty(), where + ": isEmpty");
          check(mine.size() == 0, where + ": size");
          check(mine.head == null && mine.tail == null, where + ": 빈 큐의 head/tail 은 null 이어야 함");
          for (int i = 0; i < 3; i++) {
            expectThrows(EMPTY_EXCEPTION, () -> mine.dequeue(), where + ": 빈 큐 dequeue");
            expectThrows(EMPTY_EXCEPTION, () -> mine.peek(), where + ": 빈 큐 peek");
          }
          check(mine.isEmpty(), where + ": 예외 발생 후 isEmpty");
          check(mine.size() == 0, where + ": 예외 발생 후 size 가 변함");
          checkStructure(mine, where + " (예외 발생 후)");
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
