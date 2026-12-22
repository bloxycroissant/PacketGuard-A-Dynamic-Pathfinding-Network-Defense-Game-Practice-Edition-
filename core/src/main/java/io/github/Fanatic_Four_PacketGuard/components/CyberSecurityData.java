package io.github.Fanatic_Four_PacketGuard.components;

import java.util.ArrayList;
import java.util.List;

public class CyberSecurityData {

    public enum VisualType {
        WEIGHTED_GRAPH,
        ASTAR_FRONTIER,
        DIJKSTRA_VS_BFS,
        MALICIOUS_PACKETS,
        SECURITY_GUARDS,
        ADJACENCY_LIST,
        MIN_HEAP,
        FIFO_QUEUE,
        NARY_TREE,
        DOUBLY_LINKED,
        TRIE_SEARCH,
        DDOS_FLOOD,
        MITM,
        COMPLEXITY_CHART
    }

    public static class Topic {
        public final String id;
        public final String kicker;
        public final String title;
        public final String subtitle;
        public final String visualTitle;
        public final String visualFormula;
        public final VisualType visualType;

        public final String studentHeadline;
        public final String studentDesc;
        public final String conceptHeadline;
        public final String conceptDesc;
        public final String teacherHeadline;
        public final String teacherDesc;
        public final String strategyHeadline;
        public final String strategyDesc;

        public final String flowLeft;
        public final String flowMid;
        public final String flowRight;

        public final String[] step1Bullets;
        public final String[] step2Bullets;
        public final String[] step3Bullets;

        public final String simExample;
        public final String readerTip;

        public Topic(
            String id, String kicker, String title, String subtitle,
            String visualTitle, String visualFormula, VisualType visualType,
            String studentHeadline, String studentDesc,
            String conceptHeadline, String conceptDesc,
            String teacherHeadline, String teacherDesc,
            String strategyHeadline, String strategyDesc,
            String flowLeft, String flowMid, String flowRight,
            String[] step1Bullets, String[] step2Bullets, String[] step3Bullets,
            String simExample, String readerTip
        ) {
            this.id = id;
            this.kicker = kicker;
            this.title = title;
            this.subtitle = subtitle;
            this.visualTitle = visualTitle;
            this.visualFormula = visualFormula;
            this.visualType = visualType;
            this.studentHeadline = studentHeadline;
            this.studentDesc = studentDesc;
            this.conceptHeadline = conceptHeadline;
            this.conceptDesc = conceptDesc;
            this.teacherHeadline = teacherHeadline;
            this.teacherDesc = teacherDesc;
            this.strategyHeadline = strategyHeadline;
            this.strategyDesc = strategyDesc;
            this.flowLeft = flowLeft;
            this.flowMid = flowMid;
            this.flowRight = flowRight;
            this.step1Bullets = step1Bullets;
            this.step2Bullets = step2Bullets;
            this.step3Bullets = step3Bullets;
            this.simExample = simExample;
            this.readerTip = readerTip;
        }
    }

    public static List<Topic> getTopics() {
        List<Topic> list = new ArrayList<>();

        list.add(new Topic(
            "weighted_graphs", "PATHFINDING // 01", "Weighted Graphs",
            "Weighted Graphs is a puzzle rule that helps packets, defenses, or the game engine make a smart choice. Follow the colors and test one change at a time.",
            "Weighted Graphs // LIVE LAB", "f(n) = g(n) + h(n)", VisualType.WEIGHTED_GRAPH,
            "Imagine Weighted Graphs as a strategy puzzle",
            "The circuit board is a roadmap. Every tile is a vertex and every valid connection is a weighted edge. Start with the colored diagram, then follow the three numbered game steps below.",
            "Connect theory, implementation, and complexity",
            "Routers and network maps form a graph where congestion, latency, and trust can become edge weights. Focus on the data structure, invariant, and performance bound used by the engine.",
            "Demonstrate, pause, discuss",
            "This instructor view turns Weighted Graphs into a prediction, demonstration, and discussion activity for a live class. Pause before each state change and collect predictions.",
            "Shape the route before damage arrives",
            "Increase cost at high-traffic junctions instead of blocking random tiles. Layer slowing nodes behind damage nodes so packets stay in range longer.",
            "INGRESS", "+WEIGHT", "CORE",
            new String[] { "Find the colored path or highlighted node.", "Watch one decision happen.", "Pause if the board moves too quickly." },
            new String[] { "Increase cost at high-traffic junctions.", "Layer slowing nodes behind damage nodes.", "Keep at least one valid route for BFS guard." },
            new String[] { "Enable the yellow explored-node overlay.", "Place a Firewall near the current orange path.", "Compare total path cost and inspected values." },
            "A route through Tile A costs 6. Adding a Firewall adds 180 weight, making a 14-cost detour the new optimal route.",
            "Use the Visualizer during Prep to compare this concept frame by frame."
        ));

        list.add(new Topic(
            "astar_search", "PATHFINDING // 02", "A* Search",
            "A* prioritizes the frontier using an estimated total cost. A good heuristic explores fewer vertices than blind flooding.",
            "A* Search // LIVE LAB", "F = g + h", VisualType.ASTAR_FRONTIER,
            "Imagine A* Search as a guided compass",
            "Instead of searching blindly in every direction, A* scores each open tile by distance traveled so far plus estimated distance to the Server Core.",
            "Connect heuristic search and open-list priority",
            "A* pops the lowest f(n) = g(n) + h(n) vertex from a Min-Heap. With an admissible Manhattan heuristic, it guarantees the shortest path on the grid.",
            "Pause at the frontier split",
            "Ask learners to predict which yellow frontier node will expand next before placing a Firewall that forces a recalculation.",
            "Bend the heuristic with smart costs",
            "Place high-cost nodes directly along the shortest straight line to force A* around your kill-box.",
            "START", "g(n)+h(n)", "GOAL",
            new String[] { "Locate the yellow frontier cells.", "Watch the lowest F-score expand first.", "Notice how few dead ends are explored." },
            new String[] { "Place nodes between the ingress and Core.", "Pause repeated recalculations when testing.", "Use the frontier to predict the next detour." },
            new String[] { "Select A* in the Algorithm Visualizer.", "Compare g(n), h(n), and open-list size.", "Verify the orange final path cost." },
            "A* chooses B because 10+8=18 while 12+2=14. A Firewall raises B's cost, so C becomes the next best node.",
            "Admissible heuristics never overestimate the true remaining distance to the Core."
        ));

        list.add(new Topic(
            "dijkstra_bfs", "PATHFINDING // 03", "Dijkstra vs. BFS",
            "Compare equal-cost hop search against weighted shortest-path search across the same circuit topology.",
            "Dijkstra vs. BFS // LIVE LAB", "O((V+E) log V) vs O(V+E)", VisualType.DIJKSTRA_VS_BFS,
            "Same maze, two different rules",
            "BFS counts steps and ignores danger. Dijkstra adds up every edge weight so it respects Firewalls, slowing zones, and congestion.",
            "Weighted Min-Heap vs FIFO Queue",
            "BFS is ideal for unweighted reachability checks and hop distance. Dijkstra relaxes weighted edges in order of accumulated distance g(n).",
            "Side-by-side comparison",
            "Run both algorithms on identical boards with one Firewall placed in the middle. Highlight why BFS picks the shorter hop count.",
            "Use BFS for legality, Dijkstra for cost",
            "BFS guarantees players never completely wall off the Core, while Dijkstra and A* calculate the smartest weighted attack route.",
            "QUEUE", "VS HEAP", "PATH",
            new String[] { "Follow the cyan BFS wave spreading evenly.", "Watch Dijkstra pause at weighted Firewalls.", "Count total hops versus total cost." },
            new String[] { "Use BFS to verify reachability.", "Use Dijkstra when edge weights differ.", "Track explored vertex counts for both." },
            new String[] { "Build one corridor and keep all routes unchanged.", "Run BFS, Dijkstra, and A* separately.", "Compare path cost and path length." },
            "BFS chooses a 4-hop path with cost 364 while Dijkstra chooses an 8-hop route with cost 8 because it respects weights.",
            "BFS is a special case of Dijkstra where every edge weight equals 1."
        ));

        list.add(new Topic(
            "malicious_packets", "THREATS // 04", "Malicious Packets",
            "Each threat changes how it moves or attacks. Their priority score determines order in the Min-Heap scheduler.",
            "Malicious Packets // LIVE LAB", "Priority = Severity", VisualType.MALICIOUS_PACKETS,
            "Different threats need different answers",
            "Match the node to the threat: damage, delay, buff, or deep inspection. Prioritize dangerous packets instead of firing blindly at the nearest target.",
            "Priority extraction and wave scheduling",
            "Threat definitions load into a priority queue. The scheduler sorts threats by severity so security operations handle high-impact alerts first.",
            "Triage under pressure",
            "Ask learners which incoming packet should receive Priority 1 and explain the risk behind their choice.",
            "Prioritize impact, not distance",
            "Target fast exploiters and armored ransomware first. Spend limited bandwidth where Core integrity is most at risk.",
            "INGRESS", "PRIORITY", "TRIAGE",
            new String[] { "Check threat type, speed, and armor.", "Spot the Priority 1 packet in the queue.", "Watch how the scheduler orders threats." },
            new String[] { "Focus deep scans on high-severity threats.", "Do not waste bandwidth on low-risk decoys.", "Track the top three queued threats." },
            new String[] { "Pause the wave and inspect Priority 1.", "Place the recommended counter node.", "Confirm Core integrity holds above zero." },
            "Ransomware outranks Tier-1 Malware because its Core damage and impact score are significantly higher.",
            "Security operations centers triage alerts by severity, confidence, and potential impact."
        ));

        list.add(new Topic(
            "security_guards", "DEFENSE // 05", "Security Guards",
            "A BFS reachability invariant verifies that placing a defensive node never completely walls off the Server Core.",
            "Security Guards // LIVE LAB", "BFS(ingress, core) == true", VisualType.SECURITY_GUARDS,
            "Keep at least one legal path open",
            "Every proposed placement runs through the Reachability Guard. If a tile blocks the last open route, the placement is rejected automatically.",
            "Graph connectivity invariant",
            "Before committing a weight mutation, the engine simulates the blocked graph and executes a BFS flood fill from ingress to core.",
            "Verify the invariant live",
            "Let learners attempt to seal the final corridor and watch the red rejection banner explain why the invariant protected the board.",
            "Channel traffic, never trap it",
            "Build long zig-zag corridors that maximize time-in-range while always leaving a legal exit tile open.",
            "PROPOSE", "BFS GUARD", "ACCEPT",
            new String[] { "Submit a candidate node placement.", "Watch the BFS flood fill test connectivity.", "Check the green VALID or red BLOCKED badge." },
            new String[] { "Every legal board keeps one open path.", "Rejected placements refund full bandwidth.", "Chain bends to lengthen packet travel." },
            new String[] { "Try closing the upper and lower gaps.", "Observe the guard reject the sealing tile.", "Move the node one tile aside to reroute." },
            "A proposed placement is applied to a temporary graph. If Core is unreachable from Ingress, the change rolls back.",
            "Invariants guarantee game rules remain valid before any state mutation commits."
        ));

        list.add(new Topic(
            "adjacency_lists", "DATA STRUCTURES // 06", "Adjacency Lists",
            "The circuit board stores only the connections that actually exist, keeping sparse grid traversal fast and memory-efficient.",
            "Adjacency Lists // LIVE LAB", "Space: O(V + E)", VisualType.ADJACENCY_LIST,
            "Store only real neighbors",
            "Each tile keeps a compact list of its valid up, down, left, and right neighbors instead of a huge empty matrix of every tile pair.",
            "Sparse graph representation",
            "On a grid where each vertex connects to at most 4 neighbors, an adjacency list uses O(V + E) memory rather than O(V^2).",
            "Trace one vertex lookup",
            "Select a single vertex on the board and count how many outgoing edges appear in its neighbor list.",
            "Read topology before building",
            "Corner and border tiles have fewer neighbors, making them natural choke points for Firewall placement.",
            "VERTEX", "EDGE LIST", "NEIGHBORS",
            new String[] { "Pick any vertex on the circuit grid.", "Follow its outgoing edge pointers.", "Count only real connected neighbors." },
            new String[] { "Grid vertices have degree 2, 3, or 4.", "Edge weights live inside each list entry.", "Avoid scanning disconnected vertices." },
            new String[] { "Click a junction vertex in the lab.", "Inspect its weighted neighbor array.", "Verify the symmetry of undirected edges." },
            "Each vertex key maps to a list of outgoing WeightedEdges, saving memory on sparse circuit boards.",
            "Adjacency lists outperform matrices whenever edges are much fewer than V^2."
        ));

        list.add(new Topic(
            "min_heap", "DATA STRUCTURES // 07", "Min-Heap Priority Queue",
            "A binary Min-Heap keeps the lowest f(n) path node or highest-priority threat at the root for fast extraction.",
            "Min-Heap Priority Queue // LIVE LAB", "Push/Pop: O(log n)", VisualType.MIN_HEAP,
            "The smallest cost always floats to the top",
            "Whenever a new candidate tile arrives, it bubbles up until its parent is smaller, so the next best move is always waiting at index 0.",
            "Complete binary tree invariant",
            "Every parent key is less than or equal to its children. Insertion and extract-min both take O(log n) swaps along the tree height.",
            "Watch bubble-up swaps",
            "Insert a low-cost score at the bottom leaf and ask learners how many swaps it takes to reach the root.",
            "Keep the frontier lean",
            "A fast priority queue lets A* recalculate routes instantaneously even when multiple defense nodes change at once.",
            "INSERT", "BUBBLE UP", "ROOT MIN",
            new String[] { "New records enter the next open leaf.", "Compare the child against its parent.", "Swap upward while child < parent." },
            new String[] { "Root index always holds the minimum key.", "Left child is 2i+1; right child is 2i+2.", "No full array sort is needed." },
            new String[] { "Watch the live insertion swap upward.", "Trace the root extraction.", "Count swaps against tree height." },
            "Inserting cost 4 into a heap with parent 9 swaps once upward, promoting 4 closer to the root.",
            "Min-Heaps power both A* open sets and Dijkstra shortest-path queues."
        ));

        list.add(new Topic(
            "fifo_queue", "DATA STRUCTURES // 08", "FIFO Wave Queue",
            "Packets within a scheduled burst are buffered in arrival order so the first packet in is always the first packet dispatched.",
            "FIFO Wave Queue // LIVE LAB", "Enqueue/Dequeue: O(1)", VisualType.FIFO_QUEUE,
            "First in, first out",
            "Think of a wave queue like a single-lane toll booth. New packets join at the rear and exit from the front in exact arrival order.",
            "Linear queue invariant",
            "Head and tail pointers allow O(1) enqueue and O(1) dequeue operations, preserving deterministic packet replay.",
            "Trace head and tail",
            "Highlight how the queue grows during a DDoS spike and drains once defense towers clear the front packet.",
            "Prepare for burst order",
            "When fast packets queue behind slow armored packets, position slowing relays early to stagger arrival timing.",
            "ENQUEUE", "BUFFER", "DEQUEUE",
            new String[] { "New packets append to the tail.", "Dispatched packets leave from the head.", "Order never jumps ahead." },
            new String[] { "Queue length tracks incoming burst pressure.", "BFS also uses a FIFO queue internally.", "O(1) operations avoid frame lag." },
            new String[] { "Watch packets slide from tail to head.", "Notice how arrival order is preserved.", "Compare FIFO against Min-Heap order." },
            "Packet #1 enters before Packet #2 and is guaranteed to dispatch onto the board first.",
            "Deterministic FIFO ordering makes wave simulations fair and repeatable."
        ));

        list.add(new Topic(
            "nary_tree", "DATA STRUCTURES // 09", "N-ary Upgrade Trees",
            "Defense upgrades branch from a single base turret into specialized security paths where one parent can own many children.",
            "N-ary Upgrade Trees // LIVE LAB", "Root -> N Children", VisualType.NARY_TREE,
            "One base, multiple defense branches",
            "Start at the root turret and choose between armor-piercing, slowing, or range upgrades depending on the incoming threat wave.",
            "Hierarchical tree structure",
            "Unlike a binary tree capped at two children, an N-ary tree lets a parent node hold any number of child upgrade nodes.",
            "Compare branch trade-offs",
            "Ask learners why spreading upgrades across complementary branches beats sinking all bandwidth into one path.",
            "Balance synergy across branches",
            "Combine a slowing branch with a damage branch so enemies stay exposed inside both overlapping ranges.",
            "ROOT", "BRANCH", "SPECIALIZE",
            new String[] { "The base turret is the root node.", "Each upgrade tier links to a child node.", "Sibling branches solve different threats." },
            new String[] { "Parents can reference N child nodes.", "Recursive traversal checks total tree cost.", "Cycles are forbidden in valid trees." },
            new String[] { "Select a root and trace a full branch.", "Compare damage versus slowing perks.", "Avoid spending all bandwidth on one line." },
            "Branching into Firewall -> Deep Scan counters stealth threats while Firewall -> Cryo slows DDoS bursts.",
            "Trees model file systems, DOM layouts, and branching game skill systems."
        ));

        list.add(new Topic(
            "doubly_linked", "DATA STRUCTURES // 10", "Doubly Linked Navigation",
            "Every lesson record stores both a next and previous pointer so forward and backward navigation stay instant.",
            "Doubly Linked List // LIVE LAB", "Step: O(1)", VisualType.DOUBLY_LINKED,
            "Move forward and backward instantly",
            "You can jump directly to the previous or next notebook topic without scanning the entire curriculum list from the start.",
            "Bidirectional node pointers",
            "Each node maintains prev and next references, enabling O(1) bidirectional traversal and O(1) splicing once positioned.",
            "Follow both pointers",
            "Show learners the head null terminator and tail null terminator to explain boundary safety.",
            "Keep history responsive",
            "Bidirectional links power browser history, undo/redo stacks, and smooth next/previous notebook buttons.",
            "PREV", "CURRENT", "NEXT",
            new String[] { "Each node points to prev and next.", "Head has prev = null; tail has next = null.", "Moving one step takes O(1) time." },
            new String[] { "Extra pointer per node enables reverse travel.", "No array shifting on local insertion.", "Great for sequential history views." },
            new String[] { "Step forward then backward across nodes.", "Verify both links stay symmetric.", "Confirm boundary checks stop at null." },
            "Following node.prev returns directly to the previous topic in constant O(1) time.",
            "Doubly linked lists power undo/redo pipelines and media playlists."
        ));

        list.add(new Topic(
            "trie_search", "DATA STRUCTURES // 11", "Trie Keyword Search",
            "A prefix tree indexes notebook keywords character by character so live search responds instantly as you type.",
            "Trie Search // LIVE LAB", "Lookup: O(L)", VisualType.TRIE_SEARCH,
            "Shared prefixes make search blazing fast",
            "Words that start with the same letters share the same path from the root, so typing 'DIJ' narrows results immediately.",
            "Prefix tree complexity",
            "Lookup depends only on keyword length L, not the total number of topics N stored in the notebook.",
            "Trace shared characters",
            "Highlight how 'MIN' and 'MITM' branch apart only at the third character.",
            "Instant search feedback",
            "Prefix trees power autocomplete bars, IP routing tables, and fast cybersecurity signature matching.",
            "PREFIX", "BRANCH", "MATCH",
            new String[] { "Start at the empty root node.", "Follow one edge per typed character.", "Collect all matching descendant words." },
            new String[] { "Lookup time is O(L) for word length L.", "Shared prefixes reduce duplicate storage.", "Ideal for autocomplete and routing." },
            new String[] { "Type a prefix in the sidebar search.", "Watch unrelated branches get pruned.", "Notice lookup speed stays constant." },
            "Searching 'A*' resolves in 2 character hops regardless of how many total topics exist.",
            "IP routers use binary Tries (radix trees) for longest-prefix matching."
        ));

        list.add(new Topic(
            "ddos_flood", "CYBERSECURITY // 12", "DDoS Floods",
            "Distributed bursts saturate the FIFO wave queue and test whether your defense network absorbs high-rate traffic.",
            "DDoS Flood // LIVE LAB", "Rate vs Capacity", VisualType.DDOS_FLOOD,
            "Too many packets at once",
            "A DDoS flood sends huge bursts of packets simultaneously to overwhelm bandwidth and slip past single-target defenses.",
            "Queue saturation dynamics",
            "When arrival rate exceeds service rate, queue length grows rapidly and Core latency or integrity degrades.",
            "Observe the burst spike",
            "Pause mid-flood and ask learners to compare queue depth before and after adding a slowing node.",
            "Use area-of-effect and rate limiting",
            "Combine slowing relays with multi-target nodes to flatten arrival spikes before they reach the Core.",
            "BURST", "SATURATE", "MITIGATE",
            new String[] { "Many packets arrive in a tight cluster.", "Queue pressure climbs toward capacity.", "Watch Core health drop if unmitigated." },
            new String[] { "Rate limiters smooth burst spikes.", "AoE defenses scale better than single-target.", "Redundant paths prevent choke overload." },
            new String[] { "Monitor queue depth during the burst.", "Overlap slowing nodes along the corridor.", "Verify arrival rate drops below capacity." },
            "When 24 packets arrive in 2 seconds against 8/s defense capacity, 8 packets back up in the queue.",
            "Real networks mitigate DDoS with CDN scrubbing, rate limiting, and anycast routing."
        ));

        list.add(new Topic(
            "mitm", "CYBERSECURITY // 13", "Man-in-the-Middle",
            "An attacker silently positions between sender and Server Core to intercept or tamper with packets in transit.",
            "Man-in-the-Middle // LIVE LAB", "Inspect & Verify", VisualType.MITM,
            "Someone is listening on the wire",
            "Instead of crashing the Core outright, a MitM node intercepts legitimate traffic and tries to inject spoofed metadata.",
            "Encryption and integrity checks",
            "TLS encryption prevents eavesdropping, while cryptographic checksums and Deep Scan nodes expose tampered packets.",
            "Spot the spoofed hop",
            "Ask learners which node sits inline between sender and Core and how integrity checks detect modification.",
            "Deploy Deep Scan & Encryption",
            "Pair Encryption Relays with Deep Scan inspection to flag altered headers before they reach the Core.",
            "SENDER", "INTERCEPT", "CORE",
            new String[] { "Attacker sits inline on the route.", "Legitimate traffic passes through silently.", "Tampered packets carry mismatched flags." },
            new String[] { "Encryption protects confidentiality.", "Signatures/hashes protect integrity.", "Deep Scan catches spoofed metadata." },
            new String[] { "Watch the inline interceptor pulse.", "Trace the tampered packet path.", "Verify encrypted hops block inspection." },
            "A Deep Scan Node flags packets whose checksum no longer matches the sender signature.",
            "Authentication and TLS certificates defeat most passive MitM attacks."
        ));

        list.add(new Topic(
            "complexity", "REFERENCE // 14", "Complexity Cheat Sheet",
            "Side-by-side Big-O runtime comparison across PacketGuard's core data structures and pathfinding algorithms.",
            "Complexity Cheat Sheet // LIVE LAB", "Big-O Growth", VisualType.COMPLEXITY_CHART,
            "Compare speed as the board grows",
            "As maps get bigger, O(1) and O(log n) stay nearly flat while O(n^2) climbs steeply and slows down the game.",
            "Asymptotic runtime bounds",
            "Big-O measures worst-case growth rate independent of hardware speed, guiding algorithm choice for real-time loops.",
            "Read the bar heights",
            "Point out why using a Min-Heap inside A* keeps large-map recalculations smooth at 60 FPS.",
            "Pick the right tool for the scale",
            "Use HashMap/Trie for lookup, Min-Heap for priority extraction, and Adjacency Lists for sparse grids.",
            "INPUT N", "BIG-O", "LATENCY",
            new String[] { "Compare O(1), O(log n), O(n), and O(V+E).", "Watch bar heights scale with input size.", "Spot the steepest growth curve." },
            new String[] { "Constant O(1) is unaffected by size.", "Logarithmic O(log n) scales very gently.", "Quadratic O(n^2) hurts large grids." },
            new String[] { "Compare Min-Heap vs linear scan.", "Check Adjacency List vs Matrix memory.", "Review optimal structures per task." },
            "Doubling the grid quadruples O(n^2) work, while O(log n) grows by just one extra step.",
            "Always match data structure choice to your most frequent runtime operation."
        ));

        return list;
    }
}
