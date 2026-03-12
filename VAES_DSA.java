import java.util.*;



public class VAES_DSA {

    static class VisitNode {
        String id, visitorName, phone, purpose, block, flat, status, via, time;
        VisitNode next;

        VisitNode(String id, String name, String phone, String purpose,
                  String block, String flat, String status, String via) {
            this.id = id; this.visitorName = name; this.phone = phone;
            this.purpose = purpose; this.block = block; this.flat = flat;
            this.status = status; this.via = via;
            this.time = new java.text.SimpleDateFormat("dd-MMM HH:mm")
                            .format(new java.util.Date());
            this.next = null;
        }

        @Override public String toString() {
            return String.format("| %-18s | %-12s | %-10s | %s-%s | %-8s | %-16s |",
                visitorName, phone, purpose, block, flat, status.toUpperCase(), via);
        }
    }

    // Singly Linked List for Visit Log
    static class VisitLog {
        VisitNode head;
        int size = 0;

        void addFront(VisitNode node) {          // O(1) insert at head
            node.next = head;
            head = node;
            size++;
        }

        // CO1 — LINEAR SEARCH: find by visitor name (O(n))
        VisitNode linearSearchByName(String name) {
            VisitNode cur = head;
            while (cur != null) {
                if (cur.visitorName.equalsIgnoreCase(name)) return cur;
                cur = cur.next;
            }
            return null;
        }

        // CO1 — BINARY SEARCH on sorted array snapshot by ID (O(log n))
        VisitNode binarySearchById(String[] sortedIds, VisitNode[] nodeArr, String targetId) {
            int lo = 0, hi = sortedIds.length - 1;
            while (lo <= hi) {
                int mid = (lo + hi) / 2;
                int cmp = sortedIds[mid].compareTo(targetId);
                if (cmp == 0) return nodeArr[mid];
                else if (cmp < 0) lo = mid + 1;
                else hi = mid - 1;
            }
            return null;
        }

        // Update status of a visit by ID
        boolean updateStatus(String id, String newStatus, String newVia) {
            VisitNode cur = head;
            while (cur != null) {
                if (cur.id.equals(id)) { cur.status = newStatus; cur.via = newVia; return true; }
                cur = cur.next;
            }
            return false;
        }

        // Get all visits for a flat
        List<VisitNode> getByFlat(String block, String flat) {
            List<VisitNode> res = new ArrayList<>();
            VisitNode cur = head;
            while (cur != null) {
                if (cur.block.equalsIgnoreCase(block) && cur.flat.equalsIgnoreCase(flat))
                    res.add(cur);
                cur = cur.next;
            }
            return res;
        }

        void printAll() {
            if (head == null) { System.out.println("  [Empty log]"); return; }
            String border = "+--------------------+--------------+------------+------+----------+------------------+";
            System.out.println(border);
            System.out.println("| Visitor Name       | Phone        | Purpose    | Flat | Status   | Via              |");
            System.out.println(border);
            VisitNode cur = head;
            while (cur != null) { System.out.println(cur); cur = cur.next; }
            System.out.println(border);
        }
    }

    // ══════════════════════════════════════════
    //  CO2 — DOUBLY LINKED LIST  (Pre-Approvals)
    // ══════════════════════════════════════════
    static class PANode {
        String id, name, phone, relation, block, flat, schedule;
        PANode prev, next;

        PANode(String id, String name, String phone, String relation,
               String block, String flat, String schedule) {
            this.id = id; this.name = name; this.phone = phone;
            this.relation = relation; this.block = block;
            this.flat = flat; this.schedule = schedule;
        }

        @Override public String toString() {
            return String.format("  %-20s | %-12s | %-15s | %-8s | %s",
                name, phone, relation, schedule, block + "-" + flat);
        }
    }

    static class PreApprovalList {
        PANode head, tail;
        int size = 0;

        // Insert at tail — O(1)
        void addBack(PANode node) {
            if (tail == null) { head = tail = node; }
            else { tail.next = node; node.prev = tail; tail = node; }
            size++;
        }

        // Remove by ID — O(n) traverse + O(1) pointer fix
        boolean remove(String id) {
            PANode cur = head;
            while (cur != null) {
                if (cur.id.equals(id)) {
                    if (cur.prev != null) cur.prev.next = cur.next;
                    else head = cur.next;
                    if (cur.next != null) cur.next.prev = cur.prev;
                    else tail = cur.prev;
                    size--; return true;
                }
                cur = cur.next;
            }
            return false;
        }

        // CO1 — Linear Search by phone (O(n))
        PANode findByPhone(String block, String flat, String phone) {
            PANode cur = head;
            while (cur != null) {
                if (cur.block.equalsIgnoreCase(block) &&
                    cur.flat.equalsIgnoreCase(flat) &&
                    cur.phone.equals(phone)) return cur;
                cur = cur.next;
            }
            return null;
        }

        List<PANode> getByFlat(String block, String flat) {
            List<PANode> res = new ArrayList<>();
            PANode cur = head;
            while (cur != null) {
                if (cur.block.equalsIgnoreCase(block) && cur.flat.equalsIgnoreCase(flat))
                    res.add(cur);
                cur = cur.next;
            }
            return res;
        }

        // Traverse backwards (doubly linked)
        void printReverse() {
            if (tail == null) { System.out.println("  [No pre-approvals]"); return; }
            PANode cur = tail;
            System.out.printf("  %-20s | %-12s | %-15s | %-8s | %s%n",
                "Name","Phone","Relation","Schedule","Flat");
            System.out.println("  " + "-".repeat(72));
            while (cur != null) { System.out.println(cur); cur = cur.prev; }
        }

        void printForward() {
            if (head == null) { System.out.println("  [No pre-approvals]"); return; }
            PANode cur = head;
            System.out.printf("  %-20s | %-12s | %-15s | %-8s | %s%n",
                "Name","Phone","Relation","Schedule","Flat");
            System.out.println("  " + "-".repeat(72));
            while (cur != null) { System.out.println(cur); cur = cur.next; }
        }
    }

    // ══════════════════════════════════════════
    //  CO3 — QUEUE  (Approval Request Queue)
    //         Simple linked-list backed queue
    // ══════════════════════════════════════════
    static class ApprovalQueue {
        // Each node wraps a VisitNode (the request)
        static class QNode {
            VisitNode visit;
            QNode next;
            QNode(VisitNode v) { visit = v; }
        }
        QNode front, rear;
        int size = 0;

        // Enqueue — O(1)
        void enqueue(VisitNode v) {
            QNode node = new QNode(v);
            if (rear == null) { front = rear = node; }
            else { rear.next = node; rear = node; }
            size++;
        }

        // Dequeue — O(1)
        VisitNode dequeue() {
            if (front == null) return null;
            VisitNode v = front.visit;
            front = front.next;
            if (front == null) rear = null;
            size--;
            return v;
        }

        VisitNode peek() { return front == null ? null : front.visit; }

        boolean isEmpty() { return front == null; }

        void printAll() {
            if (front == null) { System.out.println("  [No pending requests]"); return; }
            System.out.printf("  %-6s | %-18s | %-12s | %s%n","ID","Visitor","Phone","Flat");
            System.out.println("  " + "-".repeat(55));
            QNode cur = front;
            while (cur != null) {
                VisitNode v = cur.visit;
                System.out.printf("  %-6s | %-18s | %-12s | %s-%s%n",
                    v.id.substring(v.id.length()-4), v.visitorName, v.phone, v.block, v.flat);
                cur = cur.next;
            }
        }
    }

    // ══════════════════════════════════════════
    //  CO3 — MIN-HEAP / PRIORITY QUEUE
    //         Pending visits sorted by arrival time (oldest = highest priority)
    // ══════════════════════════════════════════
    static class PriorityApprovalQueue {
        // Using Java's PriorityQueue (binary heap internally) — O(log n) insert/remove
        PriorityQueue<VisitNode> heap;

        PriorityApprovalQueue() {
            heap = new PriorityQueue<>(Comparator.comparing(v -> v.id)); // id = timestamp → FIFO priority
        }

        void add(VisitNode v) { heap.offer(v); }          // O(log n)
        VisitNode pollHighest() { return heap.poll(); }    // O(log n) — oldest request first
        int size() { return heap.size(); }
        boolean isEmpty() { return heap.isEmpty(); }
    }

    // ══════════════════════════════════════════
    //  CO4 — HASH MAP  (User Store & Absence PWs)
    // ══════════════════════════════════════════
    static class User {
        String role, name, email, password, block, flat, phone, code;

        User(String role, String name, String email, String password,
             String block, String flat, String phone, String code) {
            this.role = role; this.name = name; this.email = email;
            this.password = password; this.block = block; this.flat = flat;
            this.phone = phone; this.code = code;
        }
    }

    // ══════════════════════════════════════════
    //  CO1 — SORTING + BINARY SEARCH
    //         Bubble Sort on visitor names for demo
    // ══════════════════════════════════════════
    static class SortingSearchDemo {

        // Bubble Sort — O(n²) — CO1
        static VisitNode[] bubbleSort(VisitNode[] arr) {
            int n = arr.length;
            for (int i = 0; i < n - 1; i++)
                for (int j = 0; j < n - i - 1; j++)
                    if (arr[j].visitorName.compareToIgnoreCase(arr[j+1].visitorName) > 0) {
                        VisitNode tmp = arr[j]; arr[j] = arr[j+1]; arr[j+1] = tmp;
                    }
            return arr;
        }

        // Selection Sort — O(n²) — CO1
        static VisitNode[] selectionSort(VisitNode[] arr) {
            for (int i = 0; i < arr.length - 1; i++) {
                int minIdx = i;
                for (int j = i+1; j < arr.length; j++)
                    if (arr[j].visitorName.compareToIgnoreCase(arr[minIdx].visitorName) < 0)
                        minIdx = j;
                VisitNode tmp = arr[minIdx]; arr[minIdx] = arr[i]; arr[i] = tmp;
            }
            return arr;
        }

        // Binary Search on sorted array by name — O(log n) — CO1
        static int binarySearchByName(VisitNode[] sorted, String target) {
            int lo = 0, hi = sorted.length - 1;
            while (lo <= hi) {
                int mid = (lo + hi) / 2;
                int cmp = sorted[mid].visitorName.compareToIgnoreCase(target);
                if (cmp == 0) return mid;
                else if (cmp < 0) lo = mid + 1;
                else hi = mid - 1;
            }
            return -1;
        }
    }

    // ══════════════════════════════════════════
    //  MAIN APPLICATION STATE
    // ══════════════════════════════════════════
    static HashMap<String, User> userStore = new HashMap<>();          // CO4
    static HashMap<String, String> absencePwStore = new HashMap<>();   // CO4 — email → pw
    static VisitLog visitLog = new VisitLog();                         // CO2 — Singly LL
    static PreApprovalList preApprovals = new PreApprovalList();       // CO2 — Doubly LL
    static ApprovalQueue approvalQueue = new ApprovalQueue();          // CO3 — Queue
    static PriorityApprovalQueue priorityQueue = new PriorityApprovalQueue(); // CO3 — Heap
    static Scanner sc = new Scanner(System.in);
    static User currentUser = null;

    static String genId() { return String.valueOf(System.currentTimeMillis()); }

    // ══════════════════════════════════════════
    //  SEED DATA  (mirrors hardcoded JS users)
    // ══════════════════════════════════════════
    static void seedData() {
        userStore.put("ramya@gmail.com",
            new User("guard","Ramya","ramya@gmail.com","security@123","","","","sec-001"));
        userStore.put("shamikahasini@gmail.com",
            new User("tenant","Shamika Hasini","shamikahasini@gmail.com","shamika2002","A","101","9182469652","flat-101"));
        userStore.put("udaya@gmail.com",
            new User("tenant","Udaya","udaya@gmail.com","shamika2002","B","402","9182469652","flat-002"));
        userStore.put("kishore@gmail.com",
            new User("tenant","Kishore","kishore@gmail.com","shamika2002","C","202","9182469652","flat-003"));
    }

    // ══════════════════════════════════════════
    //  AUTH
    // ══════════════════════════════════════════
    static User login() {
        System.out.println("\n  ╔══════════════════════════════╗");
        System.out.println("  ║  VAES — Sign In              ║");
        System.out.println("  ╚══════════════════════════════╝");
        System.out.print("  Email    : "); String email = sc.nextLine().trim();
        System.out.print("  Password : "); String pw    = sc.nextLine().trim();
        User u = userStore.get(email.toLowerCase());
        if (u == null || !u.password.equals(pw)) {
            System.out.println("  ❌ Invalid credentials."); return null;
        }
        System.out.println("  ✅ Welcome, " + u.name + " (" + u.role + ")!");
        return u;
    }

    static void signup() {
        System.out.println("\n  ╔══════════════════════════════╗");
        System.out.println("  ║  VAES — Create Account       ║");
        System.out.println("  ╚══════════════════════════════╝");
        System.out.println("  [1] Tenant    [2] Security Guard");
        System.out.print("  Choice: "); String choice = sc.nextLine().trim();

        System.out.print("  Full Name : "); String name  = sc.nextLine().trim();
        System.out.print("  Email     : "); String email = sc.nextLine().trim().toLowerCase();
        System.out.print("  Password  : "); String pw    = sc.nextLine().trim();

        if (choice.equals("1")) {
            System.out.print("  Block     : "); String block = sc.nextLine().trim().toUpperCase();
            System.out.print("  Flat No.  : "); String flat  = sc.nextLine().trim();
            System.out.print("  Phone     : "); String phone = sc.nextLine().trim();
            System.out.print("  Flat Code : "); String code  = sc.nextLine().trim().toLowerCase();
            List<String> validFlat = Arrays.asList("flat-001","flat-002","flat-003","flat-101","flat-102");
            if (!validFlat.contains(code)) { System.out.println("  ❌ Invalid flat code."); return; }
            if (userStore.containsKey(email)) { System.out.println("  ❌ Email already registered."); return; }
            userStore.put(email, new User("tenant", name, email, pw, block, flat, phone, code));
            System.out.println("  🎉 Tenant account created for " + name);
        } else {
            System.out.print("  Sec Code  : "); String code = sc.nextLine().trim().toLowerCase();
            List<String> validSec = Arrays.asList("sec-001","sec-002","sec-003");
            if (!validSec.contains(code)) { System.out.println("  ❌ Invalid security code."); return; }
            if (userStore.containsKey(email)) { System.out.println("  ❌ Email already registered."); return; }
            userStore.put(email, new User("guard", name, email, pw, "", "", "", code));
            System.out.println("  🎉 Guard account created for " + name);
        }
    }

    // ══════════════════════════════════════════
    //  SECURITY GUARD DASHBOARD
    // ══════════════════════════════════════════
    static void guardDashboard() {
        while (true) {
            System.out.println("\n  ┌──────────────────────────────────────────┐");
            System.out.println("  │  🛡️  SECURITY DASHBOARD — " + pad(currentUser.name, 14) + "│");
            System.out.println("  ├──────────────────────────────────────────┤");
            System.out.println("  │  [1] Register Visitor & Send Request     │");
            System.out.println("  │  [2] View Sent Requests (Queue)          │");
            System.out.println("  │  [3] Verify Absence Password             │");
            System.out.println("  │  [4] View Full Visit Log                 │");
            System.out.println("  │  [5] Search Visitor (Linear Search)      │");
            System.out.println("  │  [6] Sort & Binary Search Demo (CO1)     │");
            System.out.println("  │  [7] Stats                               │");
            System.out.println("  │  [0] Sign Out                            │");
            System.out.println("  └──────────────────────────────────────────┘");
            System.out.print("  Choice: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1": registerVisitor(); break;
                case "2": viewQueue(); break;
                case "3": verifyAbsencePw(); break;
                case "4": visitLog.printAll(); break;
                case "5": linearSearchDemo(); break;
                case "6": sortingBinarySearchDemo(); break;
                case "7": printGuardStats(); break;
                case "0": currentUser = null; return;
                default : System.out.println("  ⚠️  Invalid option.");
            }
        }
    }

    static void registerVisitor() {
        System.out.println("\n  📝 Register New Visitor");
        System.out.println("  " + "-".repeat(35));
        System.out.print("  Visitor Name  : "); String name    = sc.nextLine().trim();
        System.out.print("  Phone         : "); String phone   = sc.nextLine().trim();
        System.out.println("  Purpose: [1]Personal [2]Delivery [3]Maintenance [4]Official [5]Other");
        System.out.print("  Choice        : "); String pCh = sc.nextLine().trim();
        String[] purposes = {"Personal Visit","Delivery","Maintenance/Repair","Official Work","Other"};
        String purpose = purposes[Math.max(0, Math.min(Integer.parseInt(pCh.isEmpty()?"5":pCh)-1, 4))];
        System.out.print("  Block (A/B/C) : "); String block   = sc.nextLine().trim().toUpperCase();
        System.out.print("  Flat No.      : "); String flat    = sc.nextLine().trim();

        // CO2 — Check pre-approval list (doubly linked list traversal)
        PANode pa = preApprovals.findByPhone(block, flat, phone);
        String status = (pa != null) ? "approved" : "pending";
        String via    = (pa != null) ? "Pre-Approved" : "Awaiting Approval";

        String id = genId();
        VisitNode entry = new VisitNode(id, name, phone, purpose, block, flat, status, via);

        // CO2 — Add to singly linked list (visit log)
        visitLog.addFront(entry);

        if (status.equals("pending")) {
            // CO3 — Enqueue in approval queue
            approvalQueue.enqueue(entry);
            // CO3 — Also add to priority heap
            priorityQueue.add(entry);
            System.out.println("  📨 Request queued for Flat " + block + "-" + flat);
        } else {
            System.out.println("  ✅ " + name + " is pre-approved! Access granted.");
        }
    }

    static void viewQueue() {
        System.out.println("\n  📋 Pending Approval Queue (CO3 — FIFO Queue)");
        System.out.println("  Queue size: " + approvalQueue.size);
        approvalQueue.printAll();
        System.out.println("\n  Priority Heap size: " + priorityQueue.size() + " (oldest = top priority)");
    }

    static void verifyAbsencePw() {
        System.out.println("\n  🔑 Verify Absence Password");
        System.out.print("  Block   : "); String block = sc.nextLine().trim().toUpperCase();
        System.out.print("  Flat    : "); String flat  = sc.nextLine().trim();
        System.out.print("  Password: "); String pw    = sc.nextLine().trim();

        // CO4 — HashMap lookup: find tenant by block+flat
        User tenant = null;
        for (User u : userStore.values()) {           // O(n) scan over HashMap values
            if ("tenant".equals(u.role) &&
                block.equals(u.block) && flat.equals(u.flat)) { tenant = u; break; }
        }
        if (tenant == null) { System.out.println("  ❌ No tenant at Block " + block + "-" + flat); return; }

        // CO4 — HashMap get: O(1) average
        String saved = absencePwStore.get(tenant.email);
        if (saved == null) { System.out.println("  ⚠️  Tenant has not set an absence password."); return; }
        if (saved.equals(pw)) {
            VisitNode entry = new VisitNode(genId(),"Absence PW Entry","—",
                "Pre-approved (Absence PW)", block, flat, "approved","Absence Password");
            visitLog.addFront(entry);
            System.out.println("  ✅ Correct! Access granted for Block " + block + "-" + flat);
        } else {
            System.out.println("  ❌ Incorrect password.");
        }
    }

    static void linearSearchDemo() {
        // CO1 — Linear Search O(n)
        System.out.print("\n  🔍 Enter visitor name to search (Linear O(n)): ");
        String name = sc.nextLine().trim();
        VisitNode found = visitLog.linearSearchByName(name);
        if (found != null) System.out.println("  ✅ Found: " + found);
        else System.out.println("  ❌ Not found.");
    }

    static void sortingBinarySearchDemo() {
        System.out.println("\n  📊 Sorting & Binary Search Demo (CO1)");
        // Collect log into array
        List<VisitNode> list = new ArrayList<>();
        VisitNode cur = visitLog.head;
        while (cur != null) { list.add(cur); cur = cur.next; }
        if (list.isEmpty()) { System.out.println("  [No data to sort]"); return; }

        VisitNode[] arr = list.toArray(new VisitNode[0]);

        System.out.println("  Applying Bubble Sort by name... Θ(n²)");
        arr = SortingSearchDemo.bubbleSort(arr);
        System.out.println("  Sorted visitors:");
        for (int i = 0; i < arr.length; i++)
            System.out.printf("  [%d] %s%n", i, arr[i].visitorName);

        System.out.print("\n  🔍 Binary Search — Enter name: ");
        String target = sc.nextLine().trim();
        int idx = SortingSearchDemo.binarySearchByName(arr, target);
        if (idx >= 0) System.out.println("  ✅ Found at index " + idx + ": " + arr[idx]);
        else System.out.println("  ❌ Not found via binary search.");

        // Also demo Selection Sort
        System.out.println("\n  Applying Selection Sort (O(n²)):");
        VisitNode[] arr2 = list.toArray(new VisitNode[0]);
        arr2 = SortingSearchDemo.selectionSort(arr2);
        for (VisitNode v : arr2) System.out.println("    → " + v.visitorName);
    }

    static void printGuardStats() {
        VisitNode cur = visitLog.head;
        int total = 0, approved = 0, denied = 0, pending = 0;
        while (cur != null) {
            total++;
            if ("approved".equals(cur.status)) approved++;
            else if ("denied".equals(cur.status)) denied++;
            else pending++;
            cur = cur.next;
        }
        System.out.println("\n  📊 Stats");
        System.out.println("  Total Visitors : " + total);
        System.out.println("  Approved       : " + approved);
        System.out.println("  Denied         : " + denied);
        System.out.println("  Pending        : " + pending);
        System.out.println("  Queue Size     : " + approvalQueue.size);
    }

    // ══════════════════════════════════════════
    //  TENANT DASHBOARD
    // ══════════════════════════════════════════
    static void tenantDashboard() {
        while (true) {
            long pending = approvalQueue.size > 0 ? countMyPending() : 0;
            String notif = pending > 0 ? " 🔴 " + pending + " pending!" : "";
            System.out.println("\n  ┌────────────────────────────────────────────┐");
            System.out.println("  │  🏠 TENANT — " + pad(currentUser.name,12) + " Flat " +
                               currentUser.block+"-"+currentUser.flat + "          │");
            System.out.println("  ├────────────────────────────────────────────┤");
            System.out.println("  │  [1] 🔔 Approval Requests" + pad(notif,17) + "│");
            System.out.println("  │  [2] ✅ Pre-Approvals (Doubly LL)          │");
            System.out.println("  │  [3] 📅 Schedule Guest                     │");
            System.out.println("  │  [4] 🔒 Set Absence Password               │");
            System.out.println("  │  [5] 🗂  My Visit Log (Singly LL)          │");
            System.out.println("  │  [6] 🔍 Search My Visitors                 │");
            System.out.println("  │  [0] Sign Out                              │");
            System.out.println("  └────────────────────────────────────────────┘");
            System.out.print("  Choice: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1": handleApprovals(); break;
                case "2": managePreApprovals(); break;
                case "3": scheduleGuest(); break;
                case "4": setAbsencePw(); break;
                case "5": printMyLog(); break;
                case "6": searchMyVisitors(); break;
                case "0": currentUser = null; return;
                default : System.out.println("  ⚠️  Invalid option.");
            }
        }
    }

    static long countMyPending() {
        ApprovalQueue.QNode cur = approvalQueue.front;
        long c = 0;
        while (cur != null) {
            if (cur.visit.block.equals(currentUser.block) &&
                cur.visit.flat.equals(currentUser.flat)) c++;
            cur = cur.next;
        }
        return c;
    }

    static void handleApprovals() {
        System.out.println("\n  🔔 Pending Approvals for Flat " + currentUser.block + "-" + currentUser.flat);
        // Collect pending for this tenant from visit log
        List<VisitNode> mine = visitLog.getByFlat(currentUser.block, currentUser.flat);
        List<VisitNode> pending = new ArrayList<>();
        for (VisitNode v : mine) if ("pending".equals(v.status)) pending.add(v);

        if (pending.isEmpty()) { System.out.println("  🎉 No pending approvals!"); return; }

        for (int i = 0; i < pending.size(); i++) {
            VisitNode v = pending.get(i);
            System.out.printf("  [%d] %-18s | %-12s | %-20s | %s%n",
                i+1, v.visitorName, v.phone, v.purpose, v.time);
        }
        System.out.print("  Select number to action (0=back): ");
        String sel = sc.nextLine().trim();
        if (sel.equals("0")) return;
        int idx = Integer.parseInt(sel) - 1;
        if (idx < 0 || idx >= pending.size()) { System.out.println("  ⚠️ Invalid."); return; }

        VisitNode chosen = pending.get(idx);
        System.out.println("  [1] ✅ Approve   [2] ❌ Deny");
        System.out.print("  Action: ");
        String act = sc.nextLine().trim();
        if (act.equals("1")) {
            // CO2 — update in singly linked list
            visitLog.updateStatus(chosen.id, "approved", "Host Approved");
            System.out.println("  ✅ Visitor approved! Gate notified.");
        } else if (act.equals("2")) {
            visitLog.updateStatus(chosen.id, "denied", "Host Denied");
            System.out.println("  🚫 Visitor denied.");
        }
    }

    static void managePreApprovals() {
        while (true) {
            System.out.println("\n  ✅ Pre-Approvals ");
            List<PANode> mine = preApprovals.getByFlat(currentUser.block, currentUser.flat);
            if (mine.isEmpty()) System.out.println("  [No pre-approvals yet]");
            else {
                preApprovals.printForward();
              
            }
            System.out.println("\n  [1] Add  [2] Remove  [3] View Reverse  [0] Back");
            System.out.print("  Choice: ");
            String ch = sc.nextLine().trim();
            if (ch.equals("0")) return;
            else if (ch.equals("1")) {
                System.out.print("  Name     : "); String n  = sc.nextLine().trim();
                System.out.print("  Phone    : "); String ph = sc.nextLine().trim();
                System.out.print("  Relation : "); String r  = sc.nextLine().trim();
                System.out.println("  Schedule: [1]Any [2]Weekdays [3]Weekends [4]Morning [5]Afternoon");
                System.out.print("  Choice   : "); String sCh = sc.nextLine().trim();
                String[] schedLabels = {"any","weekdays","weekends","morning","afternoon"};
                String sched = schedLabels[Math.max(0,Math.min(Integer.parseInt(sCh.isEmpty()?"1":sCh)-1,4))];
                // CO2 — Insert at tail of doubly linked list
                preApprovals.addBack(new PANode(genId(), n, ph, r,
                    currentUser.block, currentUser.flat, sched));
                System.out.println("  ✅ " + n + " added to pre-approvals.");
            } else if (ch.equals("2")) {
                List<PANode> m2 = preApprovals.getByFlat(currentUser.block, currentUser.flat);
                for (int i = 0; i < m2.size(); i++)
                    System.out.println("  [" + (i+1) + "] " + m2.get(i).name);
                System.out.print("  Remove #: "); String sel = sc.nextLine().trim();
                int i2 = Integer.parseInt(sel) - 1;
                if (i2 >= 0 && i2 < m2.size()) {
                    preApprovals.remove(m2.get(i2).id);
                    System.out.println("  🗑️ Removed.");
                }
            } else if (ch.equals("3")) {
                System.out.println("\n  ↩ Pre-Approvals :");
                preApprovals.printReverse();
            }
        }
    }

    static void scheduleGuest() {
        System.out.println("\n  📅 Schedule a Guest");
        System.out.print("  Guest Name  : "); String n    = sc.nextLine().trim();
        System.out.print("  Phone       : "); String ph   = sc.nextLine().trim();
        System.out.print("  Visit Date  : "); String date = sc.nextLine().trim();
        System.out.print("  Visit Time  : "); String time = sc.nextLine().trim();
        System.out.print("  Purpose     : "); String p    = sc.nextLine().trim();
        // Stored as a pre-approval node with date info embedded
        preApprovals.addBack(new PANode(genId(), n + " (scheduled " + date + " " + time + ")",
            ph, "Scheduled: " + p, currentUser.block, currentUser.flat, "any"));
        System.out.println("  📅 " + n + " scheduled for " + date + " " + time);
    }

    static void setAbsencePw() {
        System.out.println("\n  🔒 Set Absence Password");
        System.out.print("  New password (min 4 chars): "); String pw = sc.nextLine().trim();
        if (pw.length() < 4) { System.out.println("  ⚠️  Too short."); return; }
        // CO4 — HashMap put O(1) average
        absencePwStore.put(currentUser.email, pw);
        System.out.println("  ✅ Absence password saved! Guard can now use it to grant entry.");
    }

    static void printMyLog() {
        System.out.println("\n  🗂  My Visit Log — " + currentUser.block + "-" + currentUser.flat);
        List<VisitNode> mine = visitLog.getByFlat(currentUser.block, currentUser.flat);
        if (mine.isEmpty()) { System.out.println("  [No visits yet]"); return; }
        String border = "+--------------------+----------------------+------------------+----------+------------------+";
        System.out.println(border);
        System.out.printf("| %-18s | %-20s | %-16s | %-8s | %-16s |%n",
            "Visitor","Purpose","Time","Status","Via");
        System.out.println(border);
        for (VisitNode v : mine)
            System.out.printf("| %-18s | %-20s | %-16s | %-8s | %-16s |%n",
                v.visitorName, v.purpose, v.time, v.status, v.via);
        System.out.println(border);
    }

    static void searchMyVisitors() {
        System.out.print("\n  🔍 Search by visitor name (Linear Search O(n)): ");
        String name = sc.nextLine().trim();
        VisitNode found = visitLog.linearSearchByName(name);
        if (found != null && found.block.equals(currentUser.block) && found.flat.equals(currentUser.flat))
            System.out.println("  ✅ Found: " + found);
        else System.out.println("  ❌ Not found in your records.");
    }

    // ══════════════════════════════════════════
    //  MAIN MENU
    // ══════════════════════════════════════════
    public static void main(String[] args) {
        seedData();
        System.out.println();
        System.out.println("  ╔═══════════════════════════════════════════════════╗");
        System.out.println("  ║  VAES · Visitor Approval Entry System             ║");
        System.out.println("  ║   · Security Systems Domain         ║");
        System.out.println("  ╟───────────────────────────────────────────────────╢");
       

        while (true) {
            System.out.println("\n  [1] Sign In   [2] Create Account   [0] Exit");
            System.out.print("  Choice: ");
            String ch = sc.nextLine().trim();
            if (ch.equals("0")) { System.out.println("  👋 Goodbye!"); break; }
            else if (ch.equals("1")) {
                currentUser = login();
                if (currentUser == null) continue;
                if ("guard".equals(currentUser.role)) guardDashboard();
                else tenantDashboard();
            } else if (ch.equals("2")) {
                signup();
            } else {
                System.out.println("  ⚠️  Invalid choice.");
            }
        }
        sc.close();
    }

    static String pad(String s, int len) {
        if (s == null) s = "";
        if (s.length() >= len) return s.substring(0, len);
        return s + " ".repeat(len - s.length());
    }
}