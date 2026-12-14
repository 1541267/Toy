package Study.DataStructure.Practice.TestCodes;

public class _7_ChainingHashMapTestCode {

  public static void main(String[] args) {
    System.out.println("""
        static final Class<? extends RuntimeException> NULL_EXCEPTION = NullPointerException.class;
        static final Class<? extends RuntimeException> CAPACITY_EXCEPTION = IllegalArgumentException.class;
        static final int MODES = 6;

        public static void main(String[] args) {
          testConstructor();          // 생성자 용량 검증 (1 미만 거부), 기본 용량 16
          testEmpty();                // 빈 맵
          testNullPolicy();           // null key / value 거부 + 거부 후 상태 유지
          testRegression();           // 구현 중 나오기 쉬운 버그 재현 시나리오
          testChainPolicy();          // 체인 순서 정책 (put 은 tail 삽입, resize 재배치는 head 삽입)
          testRemovedNodeDetached();  // 삭제된 Entry 의 next 정리 + 체인 재연결
          testExtremeHash();          // 음수 / 극단값 hashCode
          testResize();               // resize 시점 / capacity 증가 / Entry 재사용
          testStringKeys();           // 실제 String key (해시코드가 같은 문자열 포함)
          testExhaustiveSmall();      // 작은 용량·크기, 여러 해시 분포에서 모든 key 의 삽입/삭제/덮어쓰기 (전수 검사)
          testExhaustiveSequences();  // put / remove 모든 조합 (연쇄 버그 확인)
          testRandom();               // HashMap 과 비교하는 랜덤 테스트
          testLarge();                // 대량 데이터 + 성능 (resize 정책, 전부 충돌)
          System.out.println("ALL PASSED");
        }

        // ---------- 시나리오 테스트 ----------

        // 용량 1 미만은 거부, 1 이상은 허용 (허용된 용량보다 많이 넣어도 정상 증가)
        static void testConstructor() {
          int[] invalid = {0, -1, -2, -100, Integer.MIN_VALUE};
          for (int cap : invalid) {
            expectThrows(CAPACITY_EXCEPTION, () -> new ChainingHashMap<Integer, Integer>(cap), "생성자 capacity=" + cap);
          }

          ChainingHashMap<Integer, Integer> d = new ChainingHashMap<>();
          check(d.capacity == 16, "기본 생성자 capacity 는 16 이어야 함: " + d.capacity);
          check(d.bucket.length == 16, "기본 생성자 bucket.length 는 16 이어야 함: " + d.bucket.length);
          checkEmpty(d, "기본 생성자");

          for (int cap = 1; cap <= 20; cap++) {
            ChainingHashMap<Integer, Integer> mine = new ChainingHashMap<>(cap);
            check(mine.capacity == cap, "생성자 cap=" + cap + ": capacity 필드 " + mine.capacity);
            check(mine.bucket.length == cap, "생성자 cap=" + cap + ": bucket.length " + mine.bucket.length);
            checkEmpty(mine, "생성자 cap=" + cap);

            Map<Integer, Integer> ref = new HashMap<>();
            for (int i = 0; i < 100; i++) {
              mine.put(i, i + 10);
              ref.put(i, i + 10);
            }
            verify(mine, ref, "생성자 cap=" + cap + " 용량보다 많이 put");
          }

          // 큰 capacity: 같은 버킷 (5, 1_000_005) 충돌, resize 되지 않아야 함
          ChainingHashMap<Integer, Integer> big = new ChainingHashMap<>(1_000_000);
          check(big.bucket.length == 1_000_000, "큰 capacity: bucket.length");
          check(big.put(5, 1) == null, "큰 capacity: put(5)");
          check(big.put(1_000_005, 2) == null, "큰 capacity: put(1_000_005)");
          check(Objects.equals(big.get(5), 1) && Objects.equals(big.get(1_000_005), 2), "큰 capacity: 충돌 key get");
          check(big.size() == 2 && big.capacity == 1_000_000, "큰 capacity: size / capacity");
          check(Objects.equals(big.remove(5), 1) && big.size() == 1, "큰 capacity: remove(5)");
          check(Objects.equals(big.get(1_000_005), 2), "큰 capacity: 체인 head 삭제 후 get");
        }

        static void testEmpty() {
          for (int cap = 1; cap <= 4; cap++) {
            ChainingHashMap<Integer, Integer> mine = new ChainingHashMap<>(cap);
            checkEmpty(mine, "empty cap=" + cap);
            verify(mine, new HashMap<>(), "empty cap=" + cap + " verify");
          }
        }

        // 모든 용량 / 크기 (resize 직전 상태 포함) 에서 null 입력이 거부되고, 거부된 연산이 상태를 바꾸지 않는지 확인
        static void testNullPolicy() {
          for (int cap = 1; cap <= 4; cap++) {
            for (int n = 0; n <= 12; n++) {
              String base = "cap=" + cap + ", n=" + n;
              Map<Integer, Integer> ref = new HashMap<>();
              ChainingHashMap<Integer, Integer> mine = newFilledInt(cap, n, ref);
              int capBefore = mine.capacity;

              expectThrows(NULL_EXCEPTION, () -> mine.put(null, 1), base + ": put(null, 1)");
              expectThrows(NULL_EXCEPTION, () -> mine.put(null, null), base + ": put(null, null)");
              expectThrows(NULL_EXCEPTION, () -> mine.put(1000, null), base + ": put(새 key, null)");
              expectThrows(NULL_EXCEPTION, () -> mine.put(0, null), base + ": put(key 0, null)");
              expectThrows(NULL_EXCEPTION, () -> mine.get(null), base + ": get(null)");
              expectThrows(NULL_EXCEPTION, () -> mine.remove(null), base + ": remove(null)");
              expectThrows(NULL_EXCEPTION, () -> mine.containsKey(null), base + ": containsKey(null)");

              check(mine.capacity == capBefore, base + ": 거부된 연산 후 capacity 가 변함 (resize 가 일어남)");
              verify(mine, ref, base + " null 거부 후");

              mine.put(1000, 1);                        // 거부 이후에도 정상 동작하는지
              ref.put(1000, 1);
              verify(mine, ref, base + " null 거부 후 put(1000)");
              mine.put(0, 2);                           // value 가 null 로 덮어쓰이지 않았는지 + 정상 덮어쓰기
              ref.put(0, 2);
              verify(mine, ref, base + " null 거부 후 put(0, 2)");
            }
          }
        }

        // 구현 중 실제로 나오기 쉬운 버그를 그대로 재현하는 시나리오 (실패 위치가 바로 원인을 가리키도록 따로 분리)
        // 무한 루프 버그(remove 에서 entry 전진 누락 등)는 실패 메시지 없이 여기서 멈춤
        @SuppressWarnings("all")
        static void testRegression() {
          // put 반환값 / size / 덮어쓰기
          ChainingHashMap<Integer, String> a = new ChainingHashMap<>(16);
          Map<Integer, String> refA = new HashMap<>();
          check(a.put(1, "A") == null, "regression: 새 key put 은 null 을 반환해야 함");
          refA.put(1, "A");
          check(a.size() == 1, "regression: put 후 size");
          check("A".equals(a.put(1, "B")), "regression: 덮어쓰기 put 은 이전 value 를 반환해야 함");
          refA.put(1, "B");
          check(a.size() == 1, "regression: 덮어쓰기가 size 를 늘림");
          check("B".equals(a.get(1)), "regression: 덮어쓴 value");
          verify(a, refA, "regression: 덮어쓰기 후");

          // 없는 key remove 가 size 를 줄이면 안 됨 (size 가 음수가 될 수 있음)
          check("B".equals(a.remove(1)), "regression: remove 반환값");
          refA.remove(1);
          check(a.remove(1) == null, "regression: 이미 삭제된 key remove 1회");
          check(a.remove(1) == null, "regression: 이미 삭제된 key remove 2회");
          check(a.isEmpty(), "regression: 없는 key remove 후 size (음수가 되면 안 됨): " + a.size());
          check(a.isEmpty(), "regression: 없는 key remove 후 isEmpty");
          a.put(1, "C");
          refA.put(1, "C");
          check(a.size() == 1, "regression: 삭제 실패 후 put 의 size");
          verify(a, refA, "regression: 삭제 실패 후 put");

          // 같은 버킷 (전부 충돌) 에서 위치별 덮어쓰기: head / 중간 / tail 모두 value 만 바뀌고 체인은 그대로
          for (int idx = 0; idx < 4; idx++) {
            ChainingHashMap<Key, Integer> m = new ChainingHashMap<>(64);
            Map<Key, Integer> ref = new HashMap<>();
            for (int id = 0; id < 4; id++) {
              Key k = new Key(id, 0);
              m.put(k, id + 10);
              ref.put(k, id + 10);
            }
            Key target = new Key(idx, 0);
            Integer old = m.put(target, 500);
            check(Objects.equals(old, idx + 10), "regression: 체인 " + idx + "번째 덮어쓰기 반환값: " + old);
            ref.put(target, 500);
            verify(m, ref, "regression: 체인 " + idx + "번째 덮어쓰기 후");
            expectChain(m, 0, "regression: 체인 " + idx + "번째 덮어쓰기 후 체인", 0, 1, 2, 3);
          }

          // 같은 버킷의 체인에서 head / tail / 중간 순서로 삭제 (링크 스킵, bucket[idx] 갱신)
          ChainingHashMap<Key, Integer> c = new ChainingHashMap<>(64);
          Map<Key, Integer> refC = new HashMap<>();
          for (int id = 0; id < 5; id++) {
            Key k = new Key(id, 0);
            c.put(k, id + 10);
            refC.put(k, id + 10);
          }
          expectChain(c, 0, "regression: 초기 체인", 0, 1, 2, 3, 4);
          check(Objects.equals(c.remove(new Key(0, 0)), 10), "regression: head 삭제 반환값");
          refC.remove(new Key(0, 0));
          expectChain(c, 0, "regression: head 삭제 후", 1, 2, 3, 4);
          verify(c, refC, "regression: head 삭제 후 verify");
          check(Objects.equals(c.remove(new Key(4, 0)), 14), "regression: tail 삭제 반환값");
          refC.remove(new Key(4, 0));
          expectChain(c, 0, "regression: tail 삭제 후", 1, 2, 3);
          verify(c, refC, "regression: tail 삭제 후 verify");
          check(Objects.equals(c.remove(new Key(2, 0)), 12), "regression: 중간 삭제 반환값");
          refC.remove(new Key(2, 0));
          expectChain(c, 0, "regression: 중간 삭제 후", 1, 3);
          verify(c, refC, "regression: 중간 삭제 후 verify");
          check(c.remove(new Key(99, 0)) == null, "regression: 같은 버킷의 없는 key remove 는 null");
          expectChain(c, 0, "regression: 없는 key remove 후", 1, 3);
          check(Objects.equals(c.remove(new Key(1, 0)), 11), "regression: 남은 head 삭제 반환값");
          refC.remove(new Key(1, 0));
          expectChain(c, 0, "regression: 남은 head 삭제 후", 3);
          check(Objects.equals(c.remove(new Key(3, 0)), 13), "regression: 마지막 1개 삭제 반환값");
          refC.remove(new Key(3, 0));
          check(c.bucket[0] == null, "regression: 마지막 1개 삭제 후 bucket[0] 은 null 이어야 함");
          check(c.isEmpty() && c.isEmpty(), "regression: 전부 삭제 후 size");
          verify(c, refC, "regression: 전부 삭제 후 verify");

          // 같은 버킷에 다른 key 만 있을 때 get / containsKey / remove: 체인 끝까지 찾고 없으면 null / false
          for (int len = 1; len <= 4; len++) {
            ChainingHashMap<Key, Integer> m = new ChainingHashMap<>(64);
            Map<Key, Integer> ref = new HashMap<>();
            for (int id = 0; id < len; id++) {
              Key k = new Key(id, 0);
              m.put(k, id + 10);
              ref.put(k, id + 10);
            }
            Key ghost = new Key(99, 0);
            check(m.get(ghost) == null, "regression: 체인 길이 " + len + ", 없는 key get");
            check(!m.containsKey(ghost), "regression: 체인 길이 " + len + ", 없는 key containsKey");
            check(m.remove(ghost) == null, "regression: 체인 길이 " + len + ", 없는 key remove");
            check(m.size() == len, "regression: 체인 길이 " + len + ", 없는 key remove 후 size");
            verify(m, ref, "regression: 체인 길이 " + len + ", 없는 key 조회/삭제 후");
          }

          // 해시코드는 같지만 equals 가 다른 서로 다른 타입의 key (Integer 1, Long 1, Short 1, Byte 1)
          ChainingHashMap<Object, String> m = new ChainingHashMap<>(16);
          Map<Object, String> refM = new HashMap<>();
          Object[] keys = {1, 1L, (short) 1, (byte) 1};
          for (int i = 0; i < keys.length; i++) {
            check(m.put(keys[i], "v" + i) == null, "regression: 해시만 같은 key put(" + i + ") 은 새 key");
            refM.put(keys[i], "v" + i);
            verify(m, refM, "regression: 해시만 같은 key put(" + i + ") 후");
          }
          check(m.size() == keys.length, "regression: 해시만 같은 key 도 별개의 key 여야 함 (size)");
          for (int i = 0; i < keys.length; i++) {
            check(("v" + i).equals(m.get(keys[i])), "regression: 해시만 같은 key get(" + i + ")");
          }
          for (int i = 0; i < keys.length; i++) {
            check(("v" + i).equals(m.remove(keys[i])), "regression: 해시만 같은 key remove(" + i + ")");
            refM.remove(keys[i]);
            verify(m, refM, "regression: 해시만 같은 key remove(" + i + ") 후");
          }

          // key 비교는 == 이 아니라 equals, value 는 넣은 인스턴스 그대로 반환
          ChainingHashMap<String, String> s = new ChainingHashMap<>(4);
          String v1 = "value";
          s.put("key", v1);
          check(s.get("key") == v1, "regression: get 은 넣은 value 인스턴스를 그대로 반환해야 함");
          check(s.containsKey("key"), "regression: containsKey 는 equals 로 비교해야 함 (==  비교 의심)");
          String v2 = "value2";
          check(s.put("key", v2) == v1, "regression: 덮어쓰기 반환값은 이전 value 인스턴스");
          check(s.size() == 1, "regression: equals 로 같은 key 는 하나만 존재 (size)");
          check(s.remove("key") == v2, "regression: remove 반환값은 value 인스턴스");
          check(s.isEmpty(), "regression: 인스턴스 key 삭제 후 isEmpty");

          // Integer 캐시 범위(-128~127)를 넘는 key 도 equals 로 비교
          ChainingHashMap<Integer, Integer> big = new ChainingHashMap<>(4);
          big.put(1000, 1);
          check(Objects.equals(big.get(1000), 1), "regression: Integer 1000 get");
          check(big.containsKey(1000), "regression: Integer 1000 containsKey");
          check(Objects.equals(big.remove(1000), 1), "regression: Integer 1000 remove");

          // 음수 hashCode 정책: index = Math.floorMod(hashCode, capacity) (Math.abs(MIN_VALUE) 는 음수 → 사용 불가)
          for (int cap = 1; cap <= 10; cap++) {
            ChainingHashMap<Key, Integer> h = new ChainingHashMap<>(cap);
            for (int hc : new int[]{-1, -2, -cap, -cap - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, 0}) {
              int idx = h.hash(new Key(0, hc));
              check(idx >= 0 && idx < cap, "regression: cap=" + cap + ", hashCode=" + hc + " 의 인덱스 " + idx + " 가 범위 밖");
              check(idx == Math.floorMod(hc, cap), "regression: cap=" + cap + ", hashCode=" + hc + " 의 인덱스 " + idx + " != floorMod");
            }
          }
        }

        // (정책) 체인 순서: put 은 tail 삽입, resize 재배치는 head 삽입 (재배치 후 체인 순서 역전)
        static void testChainPolicy() {
          ChainingHashMap<Key, Integer> a = new ChainingHashMap<>(64);
          for (int id = 0; id < 4; id++) {
            a.put(new Key(id, 0), id + 10);
          }
          expectChain(a, 0, "policy: put 은 tail 삽입", 0, 1, 2, 3);
          a.remove(new Key(1, 0));
          expectChain(a, 0, "policy: 중간 삭제 후", 0, 2, 3);
          a.put(new Key(1, 0), 11);
          expectChain(a, 0, "policy: 삭제 후 재삽입은 맨 뒤", 0, 2, 3, 1);
          a.put(new Key(2, 0), 500);
          expectChain(a, 0, "policy: 덮어쓰기는 위치를 바꾸지 않음", 0, 2, 3, 1);

          // resize 재배치는 기존 Entry 를 head 삽입: 같은 새 버킷으로 가는 체인은 순서가 역전됨
          ChainingHashMap<Key, Integer> b = new ChainingHashMap<>(16);
          Map<Key, Integer> refB = new HashMap<>();
          for (int id = 0; id < 3; id++) {                      // 버킷 0 에 0, 1, 2 순서로 연결
            Key k = new Key(id, 0);
            b.put(k, id + 10);
            refB.put(k, id + 10);
          }
          for (int id = 3; id <= 10; id++) {                    // 해시 3 ~ 10 은 각자 다른 버킷 → size 11
            Key k = new Key(id, id);
            b.put(k, id + 10);
            refB.put(k, id + 10);
          }
          check(b.capacity == 16, "policy: size 11 (임계치 12 미만) 에서는 resize 되면 안 됨");
          expectChain(b, 0, "policy: resize 전 체인", 0, 1, 2);
          Key trigger = new Key(11, 11);
          b.put(trigger, 21);                                   // size 12 >= 16 * 0.75 → resize
          refB.put(trigger, 21);
          check(b.capacity == 32, "policy: size 12 에서 capacity 가 32 가 되어야 함: " + b.capacity);
          expectChain(b, 0, "policy: resize 후 체인 (head 삽입으로 역전)", 2, 1, 0);
          verify(b, refB, "policy: resize 후");
        }

        // 삭제된 Entry 는 next 가 null 이어야 하고, 남은 체인은 순서를 유지한 채 다시 연결되어야 함
        static void testRemovedNodeDetached() {
          for (int n = 1; n <= 6; n++) {
            for (int idx = 0; idx < n; idx++) {
              ChainingHashMap<Key, Integer> mine = new ChainingHashMap<>(64);
              Map<Key, Integer> ref = new HashMap<>();
              for (int id = 0; id < n; id++) {
                Key k = new Key(id, 0);
                mine.put(k, id + 10);
                ref.put(k, id + 10);
              }

              List<ChainingHashMap.Entry<Key, Integer>> nodes = new ArrayList<>();
              for (ChainingHashMap.Entry<Key, Integer> cur = mine.bucket[0]; cur != null; cur = cur.next) {
                nodes.add(cur);
              }
              check(nodes.size() == n, "n=" + n + ": 초기 체인 길이");

              ChainingHashMap.Entry<Key, Integer> removed = nodes.get(idx);
              check(Objects.equals(mine.remove(new Key(idx, 0)), idx + 10), "n=" + n + " remove(" + idx + ") 반환값");
              ref.remove(new Key(idx, 0));
              check(removed.next == null, "n=" + n + " remove(" + idx + "): 삭제된 Entry 의 next 가 정리되지 않음");

              int[] expected = new int[n - 1];
              int p = 0;
              for (int id = 0; id < n; id++) {
                if (id != idx) {
                  expected[p++] = id;
                }
              }
              expectChain(mine, 0, "n=" + n + " remove(" + idx + ") 후 체인", expected);
              verify(mine, ref, "n=" + n + " remove(" + idx + ") 후");
            }
          }
        }

        // 음수 / 극단값 hashCode (Math.abs(MIN_VALUE) 가 음수인 경우, % 연산의 음수 결과 등)
        static void testExtremeHash() {
          int[] hashes = {Integer.MIN_VALUE, -1, Integer.MAX_VALUE, 0, 1, -17, 17, Integer.MIN_VALUE + 1,
              Integer.MAX_VALUE - 1, -2, 2, Integer.MIN_VALUE};

          for (int cap = 1; cap <= 10; cap++) {
            String base = "cap=" + cap;
            ChainingHashMap<Key, Integer> mine = new ChainingHashMap<>(cap);
            Map<Key, Integer> ref = new HashMap<>();

            for (int id = 0; id < hashes.length; id++) {
              Key key = new Key(id, hashes[id]);
              check(mine.put(key, id + 10) == null, base + ": put(" + key + ") 은 새 key");
              ref.put(key, id + 10);
              verify(mine, ref, base + " put(" + key + ") 후");
            }
            for (int id = 0; id < hashes.length; id++) {
              Key key = new Key(id, hashes[id]);
              check(mine.containsKey(key), base + ": containsKey(" + key + ")");
              check(Objects.equals(mine.get(key), id + 10), base + ": get(" + key + ")");
            }
            for (int id = 0; id < hashes.length; id++) {
              Key key = new Key(id, hashes[id]);
              check(Objects.equals(mine.remove(key), id + 10), base + ": remove(" + key + ") 반환값");
              ref.remove(key);
              verify(mine, ref, base + " remove(" + key + ") 후");
            }
            checkBucketsEmpty(mine, base + " 전부 삭제 후");
          }
        }

        // resize 시점 / capacity 증가 정책 / 재배치 정책
        static void testResize() {
          // 1) 정확한 시점: put 후 size >= capacity * 0.75 이면 capacity * 2 (새 key 가 추가될 때마다 확인)
          for (int cap = 1; cap <= 10; cap++) {
            ChainingHashMap<Integer, Integer> mine = new ChainingHashMap<>(cap);
            Map<Integer, Integer> ref = new HashMap<>();
            int expectedCap = cap;
            for (int i = 0; i < 100; i++) {
              check(mine.put(i, i + 10) == null, "resize cap=" + cap + ": put(" + i + ") 은 새 key 이므로 null (resize 를 일으켜도 동일)");
              ref.put(i, i + 10);
              expectedCap = nextCapacity(expectedCap, i + 1);
              check(mine.capacity == expectedCap,
                  "resize cap=" + cap + ": put " + (i + 1) + "번째 후 capacity 기대=" + expectedCap + ", 실제=" + mine.capacity);
              check(mine.bucket.length == expectedCap,
                  "resize cap=" + cap + ": put " + (i + 1) + "번째 후 bucket.length 기대=" + expectedCap + ", 실제=" + mine.bucket.length);
              verify(mine, ref, "resize cap=" + cap + " put " + (i + 1) + "번째 후");
            }
          }

          // 2) 덮어쓰기 / null 거부 / 삭제는 resize 나 shrink 를 일으키지 않음
          ChainingHashMap<Integer, Integer> b = new ChainingHashMap<>(16);
          Map<Integer, Integer> refB = new HashMap<>();
          for (int i = 0; i < 11; i++) {
            b.put(i, i);
            refB.put(i, i);
          }
          check(b.capacity == 16, "resize: size 11 에서는 capacity 16 유지");
          for (int round = 0; round < 5; round++) {
            for (int i = 0; i < 11; i++) {
              check(Objects.equals(b.put(i, round * 100 + i), round == 0 ? i : (round - 1) * 100 + i),
                  "resize: 덮어쓰기 반환값 round=" + round + " i=" + i);
              refB.put(i, round * 100 + i);
            }
          }
          check(b.capacity == 16 && b.size() == 11, "resize: 덮어쓰기만 반복했는데 capacity / size 가 변함");
          expectThrows(NULL_EXCEPTION, () -> b.put(null, 1), "resize: put(null, 1)");
          expectThrows(NULL_EXCEPTION, () -> b.put(11, null), "resize: put(11, null)");
          check(b.capacity == 16 && b.size() == 11, "resize: null 거부 후 capacity / size 가 변함");
          verify(b, refB, "resize: 경계 직전");

          check(b.put(11, 11) == null, "resize: 12번째 put 은 새 key 이므로 null");
          refB.put(11, 11);
          check(b.capacity == 32 && b.bucket.length == 32, "resize: 12번째 put 후 capacity 32");
          verify(b, refB, "resize: 12번째 put 후");

          for (int i = 0; i < 12; i++) {
            b.remove(i);
            refB.remove(i);
            check(b.capacity == 32 && b.bucket.length == 32, "resize: remove 로 capacity 가 줄거나 변함 (" + i + ")");
          }
          verify(b, refB, "resize: 전부 삭제 후");

          // 3) (정책) 재배치는 Entry 를 새로 만들지 않고 기존 객체를 재사용
          ChainingHashMap<Integer, Integer> c = new ChainingHashMap<>(16);
          for (int i = 0; i < 11; i++) {
            c.put(i, i);
          }
          Set<Object> before = collectNodes(c);
          c.put(11, 11);
          Set<Object> after = collectNodes(c);
          check(c.capacity == 32, "resize: 재사용 테스트 capacity");
          check(after.size() == before.size() + 1, "resize: resize 후 Entry 수 = 기존 + 새로 추가한 1개여야 함");
          check(after.containsAll(before), "resize: 재배치 시 기존 Entry 객체를 새로 만들지 않고 재사용해야 함");

          // 4) resize 후 새 capacity 로 조회가 되는지 (이전 capacity 로 해시하면 못 찾음), 여러 번 연속 resize
          ChainingHashMap<Integer, Integer> d = new ChainingHashMap<>(1);
          Map<Integer, Integer> refD = new HashMap<>();
          for (int i = 0; i < 200; i += 3) {
            d.put(i, i);
            refD.put(i, i);
            for (int j = 0; j <= i; j++) {
              check(d.containsKey(j) == refD.containsKey(j), "resize: 연속 resize 중 containsKey(" + j + ")");
            }
          }
          verify(d, refD, "resize: 연속 resize 후");
        }

        // 실제 String key: 해시코드가 같은 서로 다른 문자열 + 대량 데이터 (음수 hashCode 포함)
        static void testStringKeys() {
          // "Aa" 와 "BB" 는 hashCode 가 같고, "AaAa" "BBBB" "AaBB" "BBAa" 도 서로 같음
          String[] same = {"Aa", "BB", "AaAa", "BBBB", "AaBB", "BBAa"};
          check("Aa".hashCode() == "BB".hashCode() && "AaAa".hashCode() == "BBBB".hashCode(), "test setup: 해시코드 충돌 문자열");

          for (int cap = 1; cap <= 8; cap++) {
            String base = "String cap=" + cap;
            ChainingHashMap<String, Integer> mine = new ChainingHashMap<>(cap);
            Map<String, Integer> ref = new HashMap<>();
            for (int i = 0; i < same.length; i++) {
              check(mine.put(same[i], i) == null, base + ": put(" + same[i] + ") 은 새 key");
              ref.put(same[i], i);
              verify(mine, ref, base + " put(" + same[i] + ") 후");
            }
            for (int i = 0; i < same.length; i++) {
              check(Objects.equals(mine.get(same[i]), i), base + ": get(" + same[i] + ")");
            }
            for (int i = 0; i < same.length; i++) {
              check(Objects.equals(mine.remove(same[i]), i), base + ": remove(" + same[i] + ") 반환값");
              ref.remove(same[i]);
              verify(mine, ref, base + " remove(" + same[i] + ") 후");
            }
            checkBucketsEmpty(mine, base + " 전부 삭제 후");
          }

          int n = 20_000;
          ChainingHashMap<String, Integer> mine = new ChainingHashMap<>();
          Map<String, Integer> ref = new HashMap<>();
          for (int i = 0; i < n; i++) {
            check(mine.put("user-" + i, i) == null, "String 대량: put(" + i + ")");
            ref.put("user-" + i, i);
          }
          verify(mine, ref, "String 대량 put 후");
          for (int i = 1; i < n; i += 2) {
            check(Objects.equals(mine.remove("user-" + i), i), "String 대량: remove(" + i + ")");
            ref.remove("user-" + i);
          }
          verify(mine, ref, "String 대량 홀수 삭제 후");
          for (int i = 0; i < n; i += 3) {
            check(Objects.equals(mine.put("user-" + i, -i), ref.get("user-" + i)), "String 대량: 덮어쓰기 / 재삽입 반환값(" + i + ")");
            ref.put("user-" + i, -i);
          }
          verify(mine, ref, "String 대량 덮어쓰기 / 재삽입 후");
        }

        // cap 1~8 의 모든 해시 분포 (순차 / 간격 / 전부 충돌 / 음수 / 소수 버킷 / 극단 음수) × n 0~20 에서
        // 모든 key 에 대해 삽입 / 삭제 / 덮어쓰기 / 없는 key 삭제를 검사한다.
        // (체인 head / 중간 / tail, 빈 버킷, resize 직전 / 직후 상태가 모두 포함됨)
        static void testExhaustiveSmall() {
          for (int mode = 0; mode < MODES; mode++) {
            for (int cap = 1; cap <= 8; cap++) {
              for (int n = 0; n <= 20; n++) {
                String base = "mode=" + mode + ", cap=" + cap + ", n=" + n;
                int maxId = n + 6;

                // 새 key 삽입: 기존 key 와 같은 해시 (idx < n) / 완전히 새로운 해시 (idx == n)
                for (int idx = 0; idx <= n; idx++) {
                  Map<Key, Integer> ref = new HashMap<>();
                  ChainingHashMap<Key, Integer> mine = newFilled(mode, cap, n, ref);
                  Key fresh = (idx < n) ? new Key(1000 + idx, hashOf(mode, idx)) : new Key(n, hashOf(mode, n));
                  check(mine.put(fresh, 99) == null, base + " put(" + fresh + ") 은 새 key 이므로 null");
                  ref.put(fresh, 99);
                  verifyKeys(mine, ref, mode, maxId, base + " put(" + fresh + ")");
                  check(Objects.equals(mine.put(fresh, 98), 99), base + " put(" + fresh + ") 덮어쓰기 반환값");
                  ref.put(fresh, 98);
                  verifyKeys(mine, ref, mode, maxId, base + " put(" + fresh + ") 덮어쓰기 후");
                  Key another = new Key(2000, hashOf(mode, idx));      // 같은 버킷 / 다음 위치에 한 번 더 삽입
                  check(mine.put(another, 97) == null, base + " put(" + another + ") 은 새 key 이므로 null");
                  ref.put(another, 97);
                  verifyKeys(mine, ref, mode, maxId, base + " put(" + fresh + ") 후 put(" + another + ")");
                }

                // 모든 key 삭제 / 덮어쓰기 / 해시만 같은 없는 key 삭제
                for (int idx = 0; idx < n; idx++) {
                  Map<Key, Integer> ref = new HashMap<>();
                  ChainingHashMap<Key, Integer> mine = newFilled(mode, cap, n, ref);
                  Key key = new Key(idx, hashOf(mode, idx));

                  Integer expected = ref.remove(key);
                  Integer actual = mine.remove(key);
                  check(Objects.equals(expected, actual), base + " remove(" + idx + ") 반환값: 기대=" + expected + ", 실제=" + actual);
                  verifyKeys(mine, ref, mode, maxId, base + " remove(" + idx + ")");
                  check(mine.remove(key) == null, base + " remove(" + idx + ") 두 번째 호출은 null");
                  verifyKeys(mine, ref, mode, maxId, base + " remove(" + idx + ") 두 번째 호출 후");
                  check(mine.put(key, 77) == null, base + " remove(" + idx + ") 후 재삽입은 새 key 이므로 null");
                  ref.put(key, 77);
                  verifyKeys(mine, ref, mode, maxId, base + " remove(" + idx + ") 후 재삽입");

                  ref = new HashMap<>();
                  mine = newFilled(mode, cap, n, ref);
                  expected = ref.put(key, 95);
                  actual = mine.put(key, 95);
                  check(Objects.equals(expected, actual), base + " put(" + idx + ", 95) 덮어쓰기 반환값: 기대=" + expected + ", 실제=" + actual);
                  verifyKeys(mine, ref, mode, maxId, base + " put(" + idx + ", 95) 덮어쓰기");

                  Key ghost = new Key(10_000 + idx, hashOf(mode, idx));
                  check(mine.remove(ghost) == null, base + " 해시만 같은 없는 key remove(" + ghost + ") 는 null");
                  verifyKeys(mine, ref, mode, maxId, base + " 해시만 같은 없는 key remove 후");
                }

                // 여러 순서로 전부 삭제 → 빈 맵 → 재사용
                for (int type = 0; type < 4; type++) {
                  Map<Key, Integer> ref = new HashMap<>();
                  ChainingHashMap<Key, Integer> mine = newFilled(mode, cap, n, ref);
                  for (int id : removalOrder(type, n)) {
                    Key key = new Key(id, hashOf(mode, id));
                    Integer expected = ref.remove(key);
                    Integer actual = mine.remove(key);
                    check(Objects.equals(expected, actual),
                        base + " 전부 삭제 type=" + type + " remove(" + id + ") 반환값: 기대=" + expected + ", 실제=" + actual);
                    verifyKeys(mine, ref, mode, maxId, base + " 전부 삭제 type=" + type + " remove(" + id + ")");
                  }
                  check(mine.isEmpty() && mine.isEmpty(), base + " 전부 삭제 후 isEmpty type=" + type);
                  for (int round = 0; round < 2; round++) {             // 비워진 뒤 재사용
                    for (int id = 0; id < n + round; id++) {
                      Key key = new Key(id, hashOf(mode, id));
                      mine.put(key, id + 30 * round);
                      ref.put(key, id + 30 * round);
                    }
                    verifyKeys(mine, ref, mode, maxId, base + " 전부 삭제 후 재사용 type=" + type + " round=" + round);
                  }
                }
              }
            }
          }
        }

        // 3개 key 에 대한 put / remove 길이 6 의 모든 조합 (6^6 가지), 전부 충돌 / 순차 해시, cap 1, 3.
        // (앞 연산이 남긴 잘못된 내부 상태 (size, 체인 연결, resize 후 재배치) 가 뒤 연산에서 드러나는 버그 확인)
        static void testExhaustiveSequences() {
          int keys = 3;
          int len = 6;
          int ops = keys * 2;
          int total = 1;
          for (int i = 0; i < len; i++) {
            total *= ops;
          }
          int[] modes = {0, 2};
          int[] caps = {1, 3};

          for (int mode : modes) {
            for (int cap : caps) {
              for (int code = 0; code < total; code++) {
                ChainingHashMap<Key, Integer> mine = new ChainingHashMap<>(cap);
                Map<Key, Integer> ref = new HashMap<>();
                StringBuilder seq = new StringBuilder();
                int c = code;

                for (int step = 0; step < len; step++) {
                  int op = c % ops;
                  c /= ops;
                  int id = op % keys;
                  boolean isPut = op < keys;
                  Key key = new Key(id, hashOf(mode, id));
                  seq.append(isPut ? "put(" : "remove(").append(id).append(") ");
                  String where = "mode=" + mode + ", cap=" + cap + ", 연산 순서: " + seq;

                  Integer expected;
                  Integer actual;
                  if (isPut) {
                    expected = ref.put(key, step + 10);
                    actual = mine.put(key, step + 10);
                  } else {
                    expected = ref.remove(key);
                    actual = mine.remove(key);
                  }
                  check(Objects.equals(expected, actual), where + ": 반환값 기대=" + expected + ", 실제=" + actual);
                  verify(mine, ref, where);
                }
              }
            }
          }
        }

        // HashMap 과 결과를 비교하는 랜덤 테스트 (seed 고정 → 항상 같은 결과로 재현 가능)
        static void testRandom() {
          Random r = new Random(1);
          int[] caps = {1, 2, 3, 5, 16};

          for (int t = 0; t < 500; t++) {
            int cap = caps[t % caps.length];
            int mode = t % MODES;
            ChainingHashMap<Key, Integer> mine = new ChainingHashMap<>(cap);
            Map<Key, Integer> ref = new HashMap<>();
            int refCap = cap;
            List<String> log = new ArrayList<>();

            try {
              for (int step = 0; step < 300; step++) {
                boolean growing = (step / 50) % 2 == 0;     // 50스텝마다 추가 위주 <-> 삭제 위주 (빈 맵 / 재확장 유도)
                int id = r.nextInt(40);                     // key 범위를 좁혀 덮어쓰기 / 충돌이 자주 일어나게 함
                int v = r.nextInt(1000);
                int op = r.nextInt(9);
                if (growing && op >= 4 && op <= 6 && r.nextInt(3) != 0) {
                  op = r.nextInt(3);
                }
                if (!growing && op <= 2 && r.nextInt(3) != 0) {
                  op = 4 + r.nextInt(3);
                }
                Key key = new Key(id, hashOf(mode, id));    // 매번 새 인스턴스 → equals 비교 확인

                switch (op) {
                  case 0, 1, 2 -> {                          // put
                    log.add("put(" + id + "," + v + ")");
                    boolean isNew = !ref.containsKey(key);
                    Integer expected = ref.put(key, v);
                    Integer actual = mine.put(key, v);
                    check(Objects.equals(expected, actual), "put 반환값: 기대=" + expected + ", 실제=" + actual);
                    if (isNew && ref.size() >= refCap * 0.75) {
                      refCap *= 2;
                    }
                  }
                  case 3 -> {                                // get
                    log.add("get(" + id + ")");
                    Integer expected = ref.get(key);
                    Integer actual = mine.get(key);
                    check(Objects.equals(expected, actual), "get 반환값: 기대=" + expected + ", 실제=" + actual);
                  }
                  case 4, 5, 6 -> {                          // remove
                    log.add("remove(" + id + ")");
                    Integer expected = ref.remove(key);
                    Integer actual = mine.remove(key);
                    check(Objects.equals(expected, actual), "remove 반환값: 기대=" + expected + ", 실제=" + actual);
                  }
                  case 7 -> {                                // containsKey
                    log.add("containsKey(" + id + ")");
                    check(mine.containsKey(key) == ref.containsKey(key), "containsKey 결과");
                  }
                  case 8 -> {                                // null 입력은 거부, 상태는 그대로
                    log.add("null");
                    expectThrows(NULL_EXCEPTION, () -> mine.put(null, v), "null: put(null, v)");
                    expectThrows(NULL_EXCEPTION, () -> mine.put(key, null), "null: put(key, null)");
                    expectThrows(NULL_EXCEPTION, () -> mine.get(null), "null: get(null)");
                    expectThrows(NULL_EXCEPTION, () -> mine.remove(null), "null: remove(null)");
                    expectThrows(NULL_EXCEPTION, () -> mine.containsKey(null), "null: containsKey(null)");
                  }
                }

                verify(mine, ref, "step " + step);
                check(mine.capacity == refCap, "step " + step + ": capacity 기대=" + refCap + ", 실제=" + mine.capacity);
                if (step % 10 == 0) {
                  verifyKeys(mine, ref, mode, 45, "step " + step + " (전체 확인)");
                }
              }
            } catch (AssertionError | RuntimeException e) {
              throw new AssertionError("[trial=" + t + ", mode=" + mode + ", cap=" + cap + ", 연산 " + log.size() + "개 실행] 원인: " + e
                  + " | 마지막 연산: " + recent(log) + " | ref 상태: " + ref, e);
            }
          }
        }

        @SuppressWarnings("all")
        static void testLarge() {
          int n = 300_000;
          ChainingHashMap<Integer, Integer> a = new ChainingHashMap<>();
          Map<Integer, Integer> ref = new HashMap<>();

          long start = System.nanoTime();
          for (int i = 0; i < n; i++) {
            a.put(i, i * 2);
          }
          long ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 2000, "put " + n + "번에 " + ms + "ms: resize 가 너무 자주 일어나거나 재해싱이 비효율적 (amortized O(1) 이어야 함)");

          int expectedCap = 16;
          for (int i = 1; i <= n; i++) {
            expectedCap = nextCapacity(expectedCap, i);
            ref.put(i - 1, (i - 1) * 2);
          }
          check(a.capacity == expectedCap, "large: capacity 기대=" + expectedCap + ", 실제=" + a.capacity);
          check(a.size() == n, "large: size");
          verify(a, ref, "large put 후");
          check(maxChainLength(a) <= 4, "large: 체인이 비정상적으로 김 (재해싱 / hash 확인): " + maxChainLength(a));

          start = System.nanoTime();
          for (int i = 0; i < n; i++) {
            check(Objects.equals(a.get(i), i * 2), "large: get(" + i + ")");
            check(a.containsKey(i), "large: containsKey(" + i + ")");
          }
          for (int i = n; i < n + 1000; i++) {                  // 없는 key
            check(a.get(i) == null && !a.containsKey(i), "large: 없는 key 조회(" + i + ")");
          }
          for (int i = -1000; i < 0; i++) {                     // 음수 key
            check(a.get(i) == null && !a.containsKey(i), "large: 음수 key 조회(" + i + ")");
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 2000, "large: 조회 " + ms + "ms: O(1) 이어야 함");

          start = System.nanoTime();
          for (int i = 0; i < n; i++) {                         // 앞에서부터 전부 삭제
            Integer got = a.remove(i);
            check(Objects.equals(got, i * 2), "large: remove(" + i + ") 반환값");
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 2000, "large: remove " + n + "번에 " + ms + "ms: O(1) 이어야 함");
          check(a.isEmpty() && a.isEmpty(), "large: 전부 삭제 후 size");
          check(a.capacity == expectedCap, "large: 삭제로 capacity 가 변하면 안 됨 (shrink 없음)");
          verify(a, new HashMap<>(), "large 전부 삭제 후");

          // 채우고 비우기 반복 (재사용 시 stale 상태 / size 누수 확인)
          for (int round = 0; round < 5; round++) {
            for (int i = 0; i < 1_000; i++) {
              check(a.put(i, i + round) == null, "large: 재사용 round=" + round + " put(" + i + ")");
            }
            check(a.size() == 1_000, "large: 재사용 round=" + round + " size");
            for (int i = 0; i < 1_000; i++) {
              check(Objects.equals(a.remove(i), i + round), "large: 재사용 round=" + round + " remove(" + i + ")");
            }
            check(a.isEmpty(), "large: 재사용 round=" + round + " 전부 삭제 후");
          }

          // 전부 같은 해시: 한 버킷에 체인이 길게 쌓이는 경우 (put 은 tail 삽입이라 O(L), 3000개면 충분히 빠름)
          int m = 3000;
          ChainingHashMap<Key, Integer> b = new ChainingHashMap<>(1);
          Map<Key, Integer> refB = new HashMap<>();
          start = System.nanoTime();
          for (int id = 0; id < m; id++) {
            Key key = new Key(id, 0);
            check(b.put(key, id) == null, "large: 전부 충돌 put(" + id + ")");
            refB.put(key, id);
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 3000, "large: 전부 충돌 put " + m + "번에 " + ms + "ms");
          check(chainKeys(b, 0).size() == m, "large: 전부 같은 해시이면 한 버킷에 " + m + "개가 있어야 함");
          verify(b, refB, "large 전부 충돌 put 후");
          for (int id = 0; id < m / 2; id++) {                  // 앞쪽 (head) 삭제
            check(Objects.equals(b.remove(new Key(id, 0)), id), "large: 전부 충돌 앞에서 remove(" + id + ")");
            refB.remove(new Key(id, 0));
          }
          for (int id = m - 1; id >= m / 2; id--) {             // 뒤쪽 (tail) 삭제
            check(Objects.equals(b.remove(new Key(id, 0)), id), "large: 전부 충돌 뒤에서 remove(" + id + ")");
            refB.remove(new Key(id, 0));
          }
          check(b.isEmpty() && b.bucket[0] == null, "large: 전부 충돌 전부 삭제 후");
          verify(b, refB, "large 전부 충돌 전부 삭제 후");

          // 같은 key 덮어쓰기 반복: size 유지, resize 없음
          ChainingHashMap<Integer, Integer> c = new ChainingHashMap<>(1);
          start = System.nanoTime();
          for (int i = 0; i < 1_000_000; i++) {
            Integer old = c.put(7, i);
            if (i == 0 ? old != null : !Objects.equals(old, i - 1)) {
              check(false, "large: 덮어쓰기 반복 반환값 " + i);
            }
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 1000, "large: 덮어쓰기 100만 번에 " + ms + "ms: O(1) 이어야 함");
          check(c.size() == 1, "large: 덮어쓰기 반복 후 size");
          check(c.capacity == nextCapacity(1, 1), "large: 덮어쓰기 반복 후 capacity (새 key 추가 때만 resize)");

          // resize 경계에서 같은 key 를 put / remove 반복: capacity 가 한 번만 늘고 이후 안정적이어야 함
          ChainingHashMap<Integer, Integer> d = new ChainingHashMap<>(16);
          for (int i = 0; i < 11; i++) {
            d.put(i, i);
          }
          start = System.nanoTime();
          for (int i = 0; i < 200_000; i++) {
            check(d.put(1000, i) == null, "large: 경계 put 은 새 key " + i);
            check(Objects.equals(d.remove(1000), i), "large: 경계 remove 반환값 " + i);
          }
          ms = (System.nanoTime() - start) / 1_000_000;
          check(ms < 1000, "large: 경계 put/remove 20만 번에 " + ms + "ms: capacity 가 계속 커지거나 O(n) 일 수 있음");
          check(d.size() == 11, "large: 경계 put/remove 반복 후 size");
          check(d.capacity == 32, "large: 경계 put/remove 반복 후 capacity 는 32 에서 멈춰야 함: " + d.capacity);
        }

        // ---------- 검증 도구 ----------

        // 해시값을 마음대로 정할 수 있는 key. equals 는 id 만 비교 → "해시는 같지만 서로 다른 key" 를 만들 수 있음
        static class Key {

          final int id;
          final int hash;

          Key(int id, int hash) {
            this.id = id;
            this.hash = hash;
          }

          @Override
          public int hashCode() {return hash;}

          @Override
          public boolean equals(Object o) {
            return (o instanceof Key) && ((Key) o).id == id;
          }

          @Override
          public String toString() {return "K" + id + "(h=" + hash + ")";}
        }

        // 해시 분포: 0 순차, 1 간격 16 (2의 거듭제곱 capacity 에서 충돌), 2 전부 같은 해시, 3 음수, 4 버킷 3개에 몰림, 5 극단적인 음수
        static int hashOf(int mode, int id) {
          return switch (mode) {
            case 0 -> id;
            case 1 -> id * 16;
            case 2 -> 0;
            case 3 -> -id - 1;
            case 4 -> id % 3;
            default -> Integer.MIN_VALUE + id;
          };
        }

        // size 가 initialCap 인 맵에 새 key 가 추가되어 size 가 되었을 때 기대하는 capacity (size >= cap * 0.75 이면 2배)
        static int nextCapacity(int cap, int size) {
          return size >= cap * 0.75 ? cap * 2 : cap;
        }

        static ChainingHashMap<Integer, Integer> newFilledInt(int cap, int n, Map<Integer, Integer> ref) {
          ChainingHashMap<Integer, Integer> mine = new ChainingHashMap<>(cap);
          for (int i = 0; i < n; i++) {
            mine.put(i, i + 10);                       // 서로 다른 값 → 유실/덮어쓰기 버그가 드러남
            ref.put(i, i + 10);
          }
          return mine;
        }

        static ChainingHashMap<Key, Integer> newFilled(int mode, int cap, int n, Map<Key, Integer> ref) {
          ChainingHashMap<Key, Integer> mine = new ChainingHashMap<>(cap);
          for (int id = 0; id < n; id++) {
            Key key = new Key(id, hashOf(mode, id));
            mine.put(key, id + 10);
            ref.put(key, id + 10);
          }
          return mine;
        }

        // type 0 앞에서부터, 1 뒤에서부터, 2 앞뒤 번갈아, 3 가운데에서부터 삭제하는 id 순서
        static List<Integer> removalOrder(int type, int n) {
          List<Integer> ids = new ArrayList<>();
          for (int i = 0; i < n; i++) {
            ids.add(i);
          }
          List<Integer> order = new ArrayList<>();
          while (!ids.isEmpty()) {
            int pos = switch (type) {
              case 0 -> 0;
              case 1 -> ids.size() - 1;
              case 2 -> (order.size() % 2 == 0) ? 0 : ids.size() - 1;
              default -> ids.size() / 2;
            };
            order.add(ids.remove(pos));                // int → 인덱스 기준 삭제
          }
          return order;
        }

        // size, isEmpty, 모든 key 의 containsKey / get, 내부 연결 구조까지 한 번에 비교
        static <K, V> void verify(ChainingHashMap<K, V> mine, Map<K, V> ref, String where) {
          check(mine.size() == ref.size(), where + ": size " + mine.size() + " != " + ref.size());
          check(mine.isEmpty() == ref.isEmpty(), where + ": isEmpty");
          for (Map.Entry<K, V> e : ref.entrySet()) {
            check(mine.containsKey(e.getKey()), where + ": containsKey(" + e.getKey() + ") 가 false");
            check(Objects.equals(mine.get(e.getKey()), e.getValue()),
                where + ": get(" + e.getKey() + ") 기대=" + e.getValue() + ", 실제=" + mine.get(e.getKey()));
          }
          checkStructure(mine, ref, where);
        }

        // verify + id 0 ~ maxId 의 존재 여부 + 해시만 같은 없는 key (id + 10000) 가 조회되지 않는지 확인
        static void verifyKeys(ChainingHashMap<Key, Integer> mine, Map<Key, Integer> ref, int mode, int maxId, String where) {
          verify(mine, ref, where);
          for (int id = 0; id <= maxId; id++) {
            Key key = new Key(id, hashOf(mode, id));
            check(mine.containsKey(key) == ref.containsKey(key), where + ": containsKey(" + id + ")");
            check(Objects.equals(mine.get(key), ref.get(key)), where + ": get(" + id + ")");
            Key ghost = new Key(10_000 + id, hashOf(mode, id));    // 해시는 같지만 equals 는 다른 key
            check(!mine.containsKey(ghost), where + ": 해시만 같은 없는 key containsKey(" + id + ") 가 true");
            check(mine.get(ghost) == null, where + ": 해시만 같은 없는 key get(" + id + ") 가 null 이 아님");
          }
        }

        // 버킷 배열 ~ 체인 구조 검증 (값 조회만으로는 안 잡히는 유실 / 중복 / 잘못된 버킷 / size 불일치 / 순환 / resize 누락 확인용)
        //  - bucket.length == capacity, 어떤 상태에서도 size < capacity * 0.75 (put 직후 resize 가 반드시 수행됨)
        //  - 모든 Entry 는 key / value 가 null 이 아니고, hash(key) 가 자신이 들어 있는 버킷 인덱스와 같음
        //  - key 중복 없음, 체인의 총 Entry 수 == size, 모든 Entry 가 ref 의 내용과 같음
        static <K, V> void checkStructure(ChainingHashMap<K, V> mine, Map<K, V> ref, String where) {
          check(mine.bucket != null, where + ": bucket 이 null");
          check(mine.capacity >= 1, where + ": capacity 가 1 미만: " + mine.capacity);
          check(mine.bucket.length == mine.capacity, where + ": bucket.length(" + mine.bucket.length + ") != capacity(" + mine.capacity + ")");
          check(mine.size < mine.capacity * 0.75, where + ": size(" + mine.size + ") >= capacity(" + mine.capacity + ") * 0.75 인데 resize 되지 않음");

          int count = 0;
          Set<K> seen = new HashSet<>();
          for (int i = 0; i < mine.bucket.length; i++) {
            for (ChainingHashMap.Entry<K, V> cur = mine.bucket[i]; cur != null; cur = cur.next) {
              count++;
              check(count <= mine.size, where + ": Entry 수가 size 보다 많음 (size 불일치 / 순환 의심)");
              check(cur.key != null && cur.value != null, where + ": 버킷 " + i + " 에 key 또는 value 가 null 인 Entry");
              check(mine.hash(cur.key) == i, where + ": key " + cur.key + " 가 잘못된 버킷에 있음 (현재 버킷=" + i + ", hash=" + mine.hash(cur.key) + ")");
              check(seen.add(cur.key), where + ": 중복된 key " + cur.key);
              check(ref.containsKey(cur.key) && Objects.equals(ref.get(cur.key), cur.value),
                  where + ": ref 에 없거나 value 가 다른 Entry " + cur.key + "=" + cur.value);
            }
          }
          check(count == mine.size, where + ": 버킷에서 센 Entry 수(" + count + ") != size(" + mine.size + ")");
        }

        // 빈 맵: 모든 버킷이 null, 조회 / 삭제는 null / false, 실패한 연산이 size 를 바꾸지 않음 (여러 번 반복)
        static void checkEmpty(ChainingHashMap<Integer, Integer> mine, String where) {
          check(mine.isEmpty(), where + ": isEmpty");
          check(mine.isEmpty(), where + ": size");
          for (int i = 0; i < mine.bucket.length; i++) {
            check(mine.bucket[i] == null, where + ": 빈 맵인데 bucket[" + i + "] 가 null 이 아님");
          }
          for (int round = 0; round < 2; round++) {
            for (int k = -3; k <= 40; k++) {
              check(mine.get(k) == null, where + ": 빈 맵 get(" + k + ")");
              check(!mine.containsKey(k), where + ": 빈 맵 containsKey(" + k + ")");
              check(mine.remove(k) == null, where + ": 빈 맵 remove(" + k + ")");
            }
          }
          check(mine.isEmpty(), where + ": 실패한 연산 후 isEmpty");
          check(mine.isEmpty(), where + ": 실패한 연산 후 size 가 변함 (음수 의심)");
        }

        // 모든 버킷이 null 이고 size 가 0 인지 확인 (key 타입 무관)
        static <K, V> void checkBucketsEmpty(ChainingHashMap<K, V> mine, String where) {
          check(mine.isEmpty() && mine.isEmpty(), where + ": isEmpty / size");
          for (int i = 0; i < mine.bucket.length; i++) {
            check(mine.bucket[i] == null, where + ": bucket[" + i + "] 가 null 이 아님");
          }
        }

        static <K, V> List<K> chainKeys(ChainingHashMap<K, V> mine, int bucketIdx) {
          List<K> keys = new ArrayList<>();
          for (ChainingHashMap.Entry<K, V> cur = mine.bucket[bucketIdx]; cur != null; cur = cur.next) {
            keys.add(cur.key);
            check(keys.size() <= mine.size + 1, "chainKeys: 순환 의심 (bucket " + bucketIdx + ")");
          }
          return keys;
        }

        // 해당 버킷의 체인 순서 (head -> tail) 가 id 순서와 같은지 확인
        @SuppressWarnings("all")
        static void expectChain(ChainingHashMap<Key, Integer> mine, int bucketIdx, String where, int... ids) {
          List<Key> keys = chainKeys(mine, bucketIdx);
          check(keys.size() == ids.length, where + ": 체인 길이 기대=" + ids.length + ", 실제=" + keys.size() + " " + keys);
          for (int i = 0; i < ids.length; i++) {
            check(keys.get(i).id == ids[i], where + ": 체인 " + i + "번째 기대 id=" + ids[i] + ", 실제=" + keys.get(i) + " 전체=" + keys);
          }
        }

        @SuppressWarnings("all")
        static <K, V> Set<Object> collectNodes(ChainingHashMap<K, V> mine) {
          Set<Object> nodes = Collections.newSetFromMap(new IdentityHashMap<>());
          int guard = 0;
          for (ChainingHashMap.Entry<K, V> head : mine.bucket) {
            for (ChainingHashMap.Entry<K, V> cur = head; cur != null; cur = cur.next) {
              nodes.add(cur);
              check(++guard <= mine.size + 1, "collectNodes: 순환 의심");
            }
          }
          return nodes;
        }

        static <K, V> int maxChainLength(ChainingHashMap<K, V> mine) {
          int max = 0;
          for (ChainingHashMap.Entry<K, V> head : mine.bucket) {
            int len = 0;
            for (ChainingHashMap.Entry<K, V> cur = head; cur != null; cur = cur.next) {
              len++;
              check(len <= mine.size, "maxChainLength: 순환 의심");
            }
            max = Math.max(max, len);
          }
          return max;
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
