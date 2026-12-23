package io.github.Fanatic_Four_PacketGuard.components;

import java.util.ArrayList;
import java.util.List;

public class CyberSecurityData {

        public enum VisualType {
        WEIGHTED_GRAPH,
        ASTAR_FRONTIER,
        DIJKSTRA_VS_BFS,
        MALICIOUS_PACKETS,
        RANSOMWARE,
        SECURITY_GUARDS,
        BANDWIDTH_INVARIANTS,
        ADJACENCY_LIST,
        MIN_HEAP,
        FIFO_QUEUE,
        NARY_TREE,
        DOUBLY_LINKED,
        TRIE_SEARCH,
        DDOS_FLOOD,
        MITM,
        SYSTEM_LAYERS,
        COMPLEXITY_CHART,
        CRYPTO_HASHING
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

        public final String cardLeftTitle;
        public final String cardLeftBody;
        public final String cardRightTitle;
        public final String cardRightBody;

        public final String calloutStudent;
        public final String calloutConcept;
        public final String calloutTeacher;
        public final String calloutStrategy;

        public final String footLeftTitle;
        public final String footLeftBody;
        public final String footRightTitle;
        public final String footRightBody;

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
            String cardLeftTitle, String cardLeftBody,
            String cardRightTitle, String cardRightBody,
            String calloutStudent, String calloutConcept,
            String calloutTeacher, String calloutStrategy,
            String footLeftTitle, String footLeftBody,
            String footRightTitle, String footRightBody,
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
            this.cardLeftTitle = cardLeftTitle;
            this.cardLeftBody = cardLeftBody;
            this.cardRightTitle = cardRightTitle;
            this.cardRightBody = cardRightBody;
            this.calloutStudent = calloutStudent;
            this.calloutConcept = calloutConcept;
            this.calloutTeacher = calloutTeacher;
            this.calloutStrategy = calloutStrategy;
            this.footLeftTitle = footLeftTitle;
            this.footLeftBody = footLeftBody;
            this.footRightTitle = footRightTitle;
            this.footRightBody = footRightBody;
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
            "What changes on the board",
            "Placing a Firewall raises the edge weight of adjacent tiles instead of deleting the graph vertex. Threats stay mobile but prefer cheaper routes.",
            "How the game connects it",
            "The engine stores every tile in an adjacency list. When weights change, A* recalculates the orange optimal path from Malware Ingress to Server Core.",
            "In plain language: A higher number means a harder road. Packets naturally steer toward cheaper roads unless every road costs more.",
            "Pseudocode: for each edge (u, v) in adj[u]: if dist[u] + weight(u, v) < dist[v] update dist[v] and push to Min-Heap.",
            "Demonstration: Place one Firewall on the direct horizontal path and ask students to predict the detour before resuming the wave.",
            "Strategy tip: Combine high-weight Firewalls with low-cost kill-box corridors so packets walk slowly past overlapping defense ranges.",
            "Beginner Tip", "Start by placing just one Firewall at a central junction and watch the dashed orange line bend.",
            "Real-World Connection", "Internet routing protocols like OSPF adjust link costs dynamically to steer traffic around congested cables.",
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
            "What changes on the board",
            "Yellow frontier rings highlight candidate tiles waiting inside the open set. The tile with the smallest F-score always expands first.",
            "How the game connects it",
            "PacketGuard uses Manhattan distance h(n) = |dx| + |dy| on the weighted circuit grid to keep recalculations fast every frame.",
            "In plain language: g(n) is steps already taken; h(n) is the best guess to the finish. Adding them picks the most promising next tile.",
            "Pseudocode: f[v] = g[v] + heuristic(v, core); openSet.push(v, f[v]); pop minimum until v == core.",
            "Demonstration: Compare the small yellow frontier of A* against the wide flood of BFS on the same empty grid.",
            "Strategy tip: Raise weights directly along the greedy diagonal to force A* into a longer scenic route past your towers.",
            "Complexity + Performance", "Worst case O((V+E) log V), but dramatically fewer explored nodes than Dijkstra when guided by h(n).",
            "Real-World Connection", "GPS navigation apps and robotics planners use A* variants to compute fast turn-by-turn routes in real time.",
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
            "What changes on the board",
            "BFS expands ring by ring using equal step costs. Dijkstra expands outward by lowest accumulated weight.",
            "How the game connects it",
            "PacketGuard runs BFS strictly as a legality guard and uses weighted search (A* / Dijkstra) to steer live threats.",
            "In plain language: BFS only asks 'how many hops?'; Dijkstra asks 'how much total effort?'",
            "Pseudocode: BFS uses Queue.poll() in O(V+E); Dijkstra uses MinHeap.poll() in O((V+E) log V).",
            "Demonstration: Place a heavy Firewall on the shortest straight line and watch BFS ignore it while Dijkstra detours around it.",
            "Strategy tip: Never assume fewer tiles means a safer route—always weigh traversal cost against exposure time.",
            "Beginner Tip", "Remember that BFS is simply Dijkstra where every single edge weight is locked to 1.",
            "Real-World Connection", "Network discovery scans use BFS to map hop distance, while traffic engineering relies on weighted shortest paths.",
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
            "What changes on the board",
            "High-severity threats carry elevated priority tags, thicker armor shells, or faster movement speeds along the active route.",
            "How the game connects it",
            "Defense turrets read packet metadata and prioritize targets with the highest threat score inside their detection radius.",
            "In plain language: Not all bugs are equal. Stopping one heavy attacker saves more Core health than chasing five tiny decoys.",
            "Pseudocode: Target best = minHeap.peek(); engage(best) before lower-priority packets.",
            "Demonstration: Show two packets entering together—one low-risk Malware and one high-impact threat—and compare their triage order.",
            "Strategy tip: Pair Deep Scan Nodes with high-damage defenses so stealthy or armored packets lose their advantage early.",
            "Complexity + Performance", "Priority Queue insertion and extract-max/min both operate in O(log n) time.",
            "Real-World Connection", "Security operations centers (SOCs) triage alerts by severity, confidence, and potential business impact.",
            new String[] { "Check threat type, speed, and armor.", "Spot the Priority 1 packet in the queue.", "Watch how the scheduler orders threats." },
            new String[] { "Focus deep scans on high-severity threats.", "Do not waste bandwidth on low-risk decoys.", "Track the top three queued threats." },
            new String[] { "Pause the wave and inspect Priority 1.", "Place the recommended counter node.", "Confirm Core integrity holds above zero." },
            "Ransomware outranks Tier-1 Malware because its Core damage and impact score are significantly higher.",
            "Always triage incoming alerts by potential Core damage rather than arrival time alone."
        ));

        list.add(new Topic(
            "ransomware", "THREATS // 05", "Ransomware",
            "Armored, high-severity payloads that threaten massive Core integrity loss if allowed to reach the Server Core unchecked.",
            "Ransomware // LIVE LAB", "Severity: CRITICAL", VisualType.RANSOMWARE,
            "Stop heavy payloads before they lock the Core",
            "Ransomware moves slower than basic Malware but absorbs heavy damage and inflicts severe Core penalties upon breach.",
            "Armored state and sustained DPS",
            "Defensive nodes must stack slowing debuffs and armor-piercing inspection to reduce effective HP before the breach deadline.",
            "Discuss defense-in-depth",
            "Ask students why a single turret fails against armored threats and how layered controls solve the problem.",
            "Layer slow, scan, and damage",
            "Use Encryption Relays to double exposure time inside Antivirus and Deep Scan ranges.",
            "PAYLOAD", "ARMOR", "BREACH",
            "What changes on the board",
            "A glowing lock-core shield surrounds the Ransomware packet, signaling reduced damage from basic un-upgraded turrets.",
            "How the game connects it",
            "The priority scheduler elevates Ransomware above standard packets so defense systems immediately shift focus when it enters range.",
            "In plain language: Heavy armor means you need more time and stronger tools—slow it down first, then break the shell.",
            "Pseudocode: effectiveDamage = max(1, baseDamage * armorPierce - packetArmor).",
            "Demonstration: Compare clearing a Ransomware packet with and without an overlapping Encryption Relay.",
            "Strategy tip: Keep reserve bandwidth ready for boss waves so you can upgrade your central kill-box on demand.",
            "Beginner Tip", "A single slow node can turn a guaranteed breach into a clean interception.",
            "Real-World Connection", "Real-world ransomware defenses rely on network segmentation, immutable backups, and rapid endpoint isolation.",
            new String[] { "Spot the armored crimson payload.", "Track its reduced damage intake.", "Watch priority turrets lock onto it." },
            new String[] { "Layer slowing relays along its route.", "Focus Deep Scan upgrades on armor pierce.", "Protect Core integrity before final approach." },
            new String[] { "Send a heavy payload down the test route.", "Add a slowing relay mid-corridor.", "Verify it is neutralized before reaching Core." },
            "Slowing Ransomware by 50% doubles the firing window of every adjacent defensive node.",
            "Defense-in-depth ensures no single failure allows a critical breach."
        ));

        list.add(new Topic(
            "security_guards", "DEFENSE // 06", "Security Guards",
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
            "What changes on the board",
            "A green VALID badge appears when a path remains open; a red BLOCKED badge flashes and rolls back any wall-off attempt.",
            "How the game connects it",
            "Before deducting bandwidth, the placement controller clones the reachability mask and runs BFS from Ingress to Core.",
            "In plain language: You are allowed to build a maze, never a sealed brick wall.",
            "Pseudocode: if (!bfsReachable(tempGraph, ingress, core)) return PlacementResult.REJECTED;",
            "Demonstration: Block every opening except one, then try placing the final tile to trigger the live rollback.",
            "Strategy tip: Shape long S-curves that keep one tile open at each alternating edge of the board.",
            "Beginner Tip", "Rejected placements automatically refund 100% of your bandwidth.",
            "Real-World Connection", "Database transactions and firewall config validators test invariants before committing changes to production.",
            new String[] { "Submit a candidate node placement.", "Watch the BFS flood fill test connectivity.", "Check the green VALID or red BLOCKED badge." },
            new String[] { "Every legal board keeps one open path.", "Rejected placements refund full bandwidth.", "Chain bends to lengthen packet travel." },
            new String[] { "Try closing the upper and lower gaps.", "Observe the guard reject the sealing tile.", "Move the node one tile aside to reroute." },
            "A proposed placement is applied to a temporary graph. If Core is unreachable from Ingress, the change rolls back.",
            "Invariants guarantee game rules remain valid before any state mutation commits."
        ));

        list.add(new Topic(
            "bandwidth_invariants", "DEFENSE // 07", "Bandwidth Invariants",
            "Resource budgets strictly prevent spending more Mbps than available, keeping defensive economy balanced and valid.",
            "Bandwidth Invariants // LIVE LAB", "spent <= capacity", VisualType.BANDWIDTH_INVARIANTS,
            "Spend only the bandwidth you have",
            "Every turret placement and upgrade checks your available Mbps pool first so your budget can never drop below zero.",
            "Resource conservation invariant",
            "State transitions enforce bandwidth >= cost before mutating active towers, and refund exact cost on legal cancellations.",
            "Trace a failed purchase",
            "Show learners how the invariant catches an over-budget upgrade cleanly without corrupting game state.",
            "Maximize damage per Mbps",
            "Early-game Firewalls give high routing value per Mbps compared to expensive late-game upgrades.",
            "BUDGET", "CHECK", "ALLOCATE",
            "What changes on the board",
            "The horizontal bandwidth meter fills as capacity is allocated and locks out actions that exceed remaining headroom.",
            "How the game connects it",
            "The economy manager validates every placement request alongside the BFS Reachability Guard before committing.",
            "In plain language: Never spend money that isn't in your wallet—check the balance before buying.",
            "Pseudocode: if (availableMbps < node.cost) return reject('Insufficient bandwidth');",
            "Demonstration: Try placing an expensive Deep Scan Node when remaining bandwidth is only 40 Mbps.",
            "Strategy tip: Keep a small reserve of bandwidth during waves so you can react to sudden flank routes.",
            "Complexity + Performance", "Constant-time O(1) arithmetic check executed before every placement or upgrade.",
            "Real-World Connection", "Cloud auto-scalers and rate limiters enforce strict quota invariants to prevent runaway infrastructure costs.",
            new String[] { "Monitor current available Mbps.", "Compare turret cost against remaining pool.", "Verify blocked purchases leave state clean." },
            new String[] { "Invest early in cheap rerouting Firewalls.", "Upgrade high-traffic choke points first.", "Avoid overspending before boss waves." },
            new String[] { "Inspect the live capacity bar below.", "Calculate cost-to-coverage ratio.", "Plan a balanced 160 Mbps opening build." },
            "With 60 Mbps left, a 40 Mbps Firewall succeeds (20 left) while a 70 Mbps Deep Scan is blocked.",
            "Atomic checks keep UI counters and simulation state perfectly synchronized."
        ));

        list.add(new Topic(
            "adjacency_lists", "DATA STRUCTURES // 08", "Adjacency Lists",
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
            "What changes on the board",
            "Highlighting a single vertex illuminates only its direct neighbor edges instead of scanning the entire grid.",
            "How the game connects it",
            "GraphNode maps directly to a List<WeightedEdge> so pathfinding loops only iterate valid connected moves.",
            "In plain language: Only write down the friends each house is actually connected to by a road.",
            "Pseudocode: Map<Integer, List<Edge>> adj = new HashMap<>();",
            "Demonstration: Compare storing 4 edges per tile vs an empty N x N table of zeroes.",
            "Strategy tip: Border vertices have degree 2 or 3, meaning fewer alternate exits for attackers to exploit.",
            "Complexity + Performance", "Uses O(V + E) space and O(deg(v)) iteration time per vertex expansion.",
            "Real-World Connection", "Social networks and road maps use adjacency lists because most nodes connect to only a tiny fraction of the whole graph.",
            new String[] { "Pick any vertex on the circuit grid.", "Follow its outgoing edge pointers.", "Count only real connected neighbors." },
            new String[] { "Grid vertices have degree 2, 3, or 4.", "Edge weights live inside each list entry.", "Avoid scanning disconnected vertices." },
            new String[] { "Click a junction vertex in the lab.", "Inspect its weighted neighbor array.", "Verify the symmetry of undirected edges." },
            "Each vertex key maps to a list of outgoing WeightedEdges, saving memory on sparse circuit boards.",
            "Adjacency lists outperform matrices whenever edges are much fewer than V^2."
        ));

        list.add(new Topic(
            "min_heap", "DATA STRUCTURES // 09", "Min-Heap Priority Queue",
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
            "What changes on the board",
            "Diamond heap nodes glow green at the root index where the lowest-cost tile sits ready for O(1) peek and O(log n) pop.",
            "How the game connects it",
            "Both A* open sets and Dijkstra relaxations rely on Min-Heaps to pick the next best vertex without sorting the whole array.",
            "In plain language: It's a self-organizing podium where the smallest number automatically climbs to first place.",
            "Pseudocode: while (i > 0 && heap[i] < heap[parent(i)]) swap(i, parent(i));",
            "Demonstration: Insert a new cost of 2 at the bottom leaf and watch it bubble up past 9 and 4 to the root.",
            "Strategy tip: Lowering the open-set size with a strong heuristic directly reduces heap swap overhead.",
            "Complexity + Performance", "Peek: O(1) | Insert: O(log n) | Extract-Min: O(log n).",
            "Real-World Connection", "OS task schedulers, network packet QoS queues, and event simulators all rely on binary heaps.",
            new String[] { "New records enter the next open leaf.", "Compare the child against its parent.", "Swap upward while child < parent." },
            new String[] { "Root index always holds the minimum key.", "Left child is 2i+1; right child is 2i+2.", "No full array sort is needed." },
            new String[] { "Watch the live insertion swap upward.", "Trace the root extraction.", "Count swaps against tree height." },
            "Inserting cost 4 into a heap with parent 9 swaps once upward, promoting 4 closer to the root.",
            "Min-Heaps power both A* open sets and Dijkstra shortest-path queues."
        ));

        list.add(new Topic(
            "fifo_queue", "DATA STRUCTURES // 10", "FIFO Wave Queue",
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
            "What changes on the board",
            "Incoming wave packets slide sequentially through buffered slots from tail (right) toward head (left) dispatch.",
            "How the game connects it",
            "WaveSpawner dequeues one packet per interval tick so bursts remain fair, smooth, and deterministic.",
            "In plain language: Whoever gets in line first gets served first—no cutting allowed.",
            "Pseudocode: queue.addLast(packet); Packet next = queue.removeFirst();",
            "Demonstration: Show how a sudden burst lengthens the queue while dequeue rate stays steady.",
            "Strategy tip: Area-of-effect slowing nodes break up tightly queued bursts before they overwhelm single-target turrets.",
            "Beginner Tip", "BFS pathfinding uses the exact same FIFO Queue rule under the hood.",
            "Real-World Connection", "Printers, web server request pools, and router ingress buffers process jobs using FIFO queues.",
            new String[] { "New packets append to the tail.", "Dispatched packets leave from the head.", "Order never jumps ahead." },
            new String[] { "Queue length tracks incoming burst pressure.", "BFS also uses a FIFO queue internally.", "O(1) operations avoid frame lag." },
            new String[] { "Watch packets slide from tail to head.", "Notice how arrival order is preserved.", "Compare FIFO against Min-Heap order." },
            "Packet #1 enters before Packet #2 and is guaranteed to dispatch onto the board first.",
            "Deterministic FIFO ordering makes wave simulations fair and repeatable."
        ));

        list.add(new Topic(
            "nary_tree", "DATA STRUCTURES // 11", "N-ary Upgrade Trees",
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
            "What changes on the board",
            "Upgrading a base node unlocks connected child specializations: INCREASE, JUNCTION, and DEFENSIVE branches.",
            "How the game connects it",
            "Each UpgradeNode stores a List<UpgradeNode> children so tech trees can scale naturally without rigid binary limits.",
            "In plain language: One trunk can split into as many specialized branches as your strategy needs.",
            "Pseudocode: class UpgradeNode { String name; List<UpgradeNode> children; }",
            "Demonstration: Trace how one base Firewall splits into three distinct defensive specializations.",
            "Strategy tip: Pick complementary branches on adjacent tiles instead of duplicating the exact same upgrade twice.",
            "Complexity + Performance", "Full tree traversal visits every node once in O(N) time.",
            "Real-World Connection", "File system directories, HTML DOM trees, and RPG skill trees are all real-world N-ary trees.",
            new String[] { "The base turret is the root node.", "Each upgrade tier links to a child node.", "Sibling branches solve different threats." },
            new String[] { "Parents can reference N child nodes.", "Recursive traversal checks total tree cost.", "Cycles are forbidden in valid trees." },
            new String[] { "Select a root and trace a full branch.", "Compare damage versus slowing perks.", "Avoid spending all bandwidth on one line." },
            "Branching into Firewall -> Deep Scan counters stealth threats while Firewall -> Cryo slows DDoS bursts.",
            "Trees model file systems, DOM layouts, and branching game skill systems."
        ));

        list.add(new Topic(
            "doubly_linked", "DATA STRUCTURES // 12", "Doubly Linked Navigation",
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
            "What changes on the board",
            "Active selection slides seamlessly left or right across linked nodes using bidirectional arrows.",
            "How the game connects it",
            "Prev/Next navigation buttons jump directly along node.prev and node.next without recalculating indexes.",
            "In plain language: Every page remembers both the page before it and the page right after it.",
            "Pseudocode: current = current.next;  // or current = current.prev;",
            "Demonstration: Step forward three nodes, then reverse cleanly using prev pointers.",
            "Strategy tip: Check null pointers at head and tail so navigation stops safely at the edges.",
            "Complexity + Performance", "Adjacent step: O(1) | Arbitrary index search: O(n).",
            "Real-World Connection", "Web browser Back/Forward buttons and IDE undo/redo timelines use doubly linked lists.",
            new String[] { "Each node points to prev and next.", "Head has prev = null; tail has next = null.", "Moving one step takes O(1) time." },
            new String[] { "Extra pointer per node enables reverse travel.", "No array shifting on local insertion.", "Great for sequential history views." },
            new String[] { "Step forward then backward across nodes.", "Verify both links stay symmetric.", "Confirm boundary checks stop at null." },
            "Following node.prev returns directly to the previous topic in constant O(1) time.",
            "Doubly linked lists power undo/redo pipelines and media playlists."
        ));

        list.add(new Topic(
            "trie_search", "DATA STRUCTURES // 13", "Trie Keyword Search",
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
            "What changes on the board",
            "Each typed letter steps one level deeper down the tree, pruning away every unrelated branch instantaneously.",
            "How the game connects it",
            "The sidebar search box filters curriculum topics instantly regardless of how many lessons are added.",
            "In plain language: It's a spelling tree where words sharing the same beginning share the same hallway.",
            "Pseudocode: for (char c : query) node = node.children.get(c);",
            "Demonstration: Type 'M' and watch only matching topics remain illuminated.",
            "Strategy tip: Use short prefixes when scanning a large cybersecurity threat database.",
            "Complexity + Performance", "Lookup time: O(L) where L is query length.",
            "Real-World Connection", "IP routers use binary Tries (radix trees) for longest-prefix matching at line speed.",
            new String[] { "Start at the empty root node.", "Follow one edge per typed character.", "Collect all matching descendant words." },
            new String[] { "Lookup time is O(L) for word length L.", "Shared prefixes reduce duplicate storage.", "Ideal for autocomplete and routing." },
            new String[] { "Type a prefix in the sidebar search.", "Watch unrelated branches get pruned.", "Notice lookup speed stays constant." },
            "Searching 'A*' resolves in 2 character hops regardless of how many total topics exist.",
            "IP routers use binary Tries (radix trees) for longest-prefix matching."
        ));

        list.add(new Topic(
            "ddos_flood", "CYBERSECURITY // 14", "DDoS Floods",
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
            "What changes on the board",
            "Red overflow slots light up across the buffer as incoming burst packets arrive faster than defenses clear them.",
            "How the game connects it",
            "High-rate waves flood the corridor simultaneously, punishing un-layered single-target builds.",
            "In plain language: One tiny door can't let a whole stadium exit at once—traffic backs up fast.",
            "Pseudocode: queueOverflow = arrivalRate > serviceCapacity;",
            "Demonstration: Compare a steady trickle against a sudden 8-packet spike hitting the same buffer.",
            "Strategy tip: Spread AoE slowing nodes across the whole route to smooth out arrival density.",
            "Beginner Tip", "If you see a wave warning for a flood, prioritize splash/slow over single-target snipers.",
            "Real-World Connection", "Real networks mitigate DDoS with CDN scrubbing, rate limiting, and anycast routing.",
            new String[] { "Many packets arrive in a tight cluster.", "Queue pressure climbs toward capacity.", "Watch Core health drop if unmitigated." },
            new String[] { "Rate limiters smooth burst spikes.", "AoE defenses scale better than single-target.", "Redundant paths prevent choke overload." },
            new String[] { "Monitor queue depth during the burst.", "Overlap slowing nodes along the corridor.", "Verify arrival rate drops below capacity." },
            "When 24 packets arrive in 2 seconds against 8/s defense capacity, 8 packets back up in the queue.",
            "Real networks mitigate DDoS with CDN scrubbing, rate limiting, and anycast routing."
        ));

        list.add(new Topic(
            "mitm", "CYBERSECURITY // 15", "Man-in-the-Middle",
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
            "What changes on the board",
            "An inline amber interceptor pulses directly between the sender and Core nodes, inspecting passing traffic.",
            "How the game connects it",
            "Encryption Relays scramble packet metadata while Deep Scan verifies checksums along the path.",
            "In plain language: It's like someone secretly opening your mail, changing a number, and taping it back shut.",
            "Pseudocode: if (!verifySignature(packet.payload, packet.hmac)) flagAlert(packet);",
            "Demonstration: Trace a clean packet entering the interceptor and leaving with a tampered flag.",
            "Strategy tip: Always inspect packets at the final choke point before they enter the Server Core.",
            "Beginner Tip", "Encryption hides the message; hashing proves nobody changed it.",
            "Real-World Connection", "HTTPS / TLS certificates defeat most passive and active MitM eavesdropping attempts.",
            new String[] { "Attacker sits inline on the route.", "Legitimate traffic passes through silently.", "Tampered packets carry mismatched flags." },
            new String[] { "Encryption protects confidentiality.", "Signatures/hashes protect integrity.", "Deep Scan catches spoofed metadata." },
            new String[] { "Watch the inline interceptor pulse.", "Trace the tampered packet path.", "Verify encrypted hops block inspection." },
            "A Deep Scan Node flags packets whose checksum no longer matches the sender signature.",
            "Authentication and TLS certificates defeat most passive MitM attacks."
        ));

        list.add(new Topic(
            "system_layers", "ARCHITECTURE // 16", "PacketGuard System Layers",
            "Understand how Rendering, Simulation, Pathfinding, and Data Layers cooperate cleanly at 60 frames per second.",
            "PacketGuard System Layers // LIVE LAB", "UI -> Engine -> DSA", VisualType.SYSTEM_LAYERS,
            "Clean layers keep the game fast",
            "Visual screens draw buttons and animations, the simulation updates game rules, and the DSA layer handles graphs and heaps.",
            "Separation of concerns",
            "Isolating graph algorithms from LibGDX rendering makes pathfinding independently testable and easy to swap.",
            "Map code to concepts",
            "Ask students which layer changes if we replace A* with Dijkstra without touching any UI code.",
            "Modular debugging",
            "When a bug happens, isolate whether it belongs to rendering, economy state, or graph reachability.",
            "UI LAYER", "ENGINE", "DSA CORE",
            "What changes on the board",
            "Three stacked architecture tiers pulse sequentially as data flows from user input down to core structures and back.",
            "How the game connects it",
            "Screens invoke controller actions, which validate invariants and query the weighted graph module.",
            "In plain language: The screen is the dashboard, the engine is the steering wheel, and DSA is the engine under the hood.",
            "Pseudocode: Screen -> GameController -> GraphPathfinder -> AdjacencyList + MinHeap.",
            "Demonstration: Trace one mouse click from UI hit-test through BFS Guard to updated orange path rendering.",
            "Strategy tip: Keep rendering code stateless so toggling visual overlays never alters simulation outcomes.",
            "Beginner Tip", "Clean separation lets teammates build UI and algorithms in parallel without conflicts.",
            "Real-World Connection", "Production web and game engines separate presentation, domain logic, and persistence layers.",
            new String[] { "Spot the UI, Engine, and DSA layers.", "Trace one event flowing downward.", "See results render back on screen." },
            new String[] { "Decouple LibGDX drawing from graph logic.", "Keep invariants inside the engine layer.", "Swap A*, Dijkstra, and BFS cleanly." },
            new String[] { "Inspect how Screens call CyberSecurityData.", "Check how state resets stay isolated.", "Trace a full click-to-render frame." },
            "Swapping A* for Dijkstra only updates the Pathfinding module—zero lines of UI layout code need to change.",
            "Modular architecture keeps group projects maintainable as features grow."
        ));

        list.add(new Topic(
            "complexity", "REFERENCE // 17", "Complexity Cheat Sheet",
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
            "What changes on the board",
            "Animated bars rise left-to-right from flat O(1) green up to steep O(n^2) red growth curves.",
            "How the game connects it",
            "Every hot-loop operation in PacketGuard uses O(1), O(log n), or O(V+E) structures to stay responsive.",
            "In plain language: Good algorithms stay fast even when the puzzle gets ten times bigger.",
            "Pseudocode: O(1) < O(log n) < O(n) < O(n log n) < O(n^2).",
            "Demonstration: Compare how many operations happen when grid size doubles from 100 to 200 tiles.",
            "Strategy tip: Whenever you see a nested loop scanning every tile pair, ask if an adjacency list or heap works instead.",
            "Beginner Tip", "Focus on growth rate as N gets large rather than tiny constant factors.",
            "Real-World Connection", "Database indexes (B-Trees) and search engines rely on logarithmic complexity to query billions of records.",
            new String[] { "Compare O(1), O(log n), O(n), and O(V+E).", "Watch bar heights scale with input size.", "Spot the steepest growth curve." },
            new String[] { "Constant O(1) is unaffected by size.", "Logarithmic O(log n) scales very gently.", "Quadratic O(n^2) hurts large grids." },
            new String[] { "Compare Min-Heap vs linear scan.", "Check Adjacency List vs Matrix memory.", "Review optimal structures per task." },
            "Doubling the grid quadruples O(n^2) work, while O(log n) grows by just one extra step.",
            "Always match data structure choice to your most frequent runtime operation."
        ));

        return list;
    }
}
