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
        public final String flowLeft;
        public final String flowMid;
        public final String flowRight;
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
            String flowLeft, String flowMid, String flowRight,
            String visualTitle, String visualFormula, VisualType visualType,
            String studentHeadline, String studentDesc,
            String conceptHeadline, String conceptDesc,
            String teacherHeadline, String teacherDesc,
            String strategyHeadline, String strategyDesc,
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
            this.flowLeft = flowLeft;
            this.flowMid = flowMid;
            this.flowRight = flowRight;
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
            "01", "PATHFINDING // 01", "Weighted Graphs",
            "How routers, links, and defensive nodes assign traversal costs across a network map.",
            "CONGESTION", "EDGE WEIGHT", "DETOUR ROUTE",
            "Weighted Graph Routing", "g(n) = sum(edgeCost)", VisualType.WEIGHTED_GRAPH,
            "Explain what Weighted Graphs helps the game do.",
            "Routers and network links form a graph where congestion, latency, and trust can become edge weights.",
            "Neighbor lookup: O(deg(v))",
            "Routers and network links form a graph where congestion, latency, and trust can become edge weights.",
            "Explain how Weighted Graphs affects a network-defense decision.",
            "What evidence on the board proves that Weighted Graphs changed the result?",
            "Enable the yellow explored-node overlay.",
            "Layer slowing nodes behind damage nodes so packets stay in range longer.",
            "Remember This", "You do not need to memorize symbols.",
            "Everyday Connection", "Routers and network links assign cost to each hop.",
            "Place three nodes and predict which edge A* will avoid before enabling the overlay.",
            "A route through Tile E4 costs 8. Adding a Firewall adds 150 weight, making a 14-cost detour the new optimal route.",
            "Open Freeplay, place a Firewall on a main lane, and have learners vote on the next route.",
            "Identify the active route and Priority 1 threat before placing defensive nodes.",
            "Core Concept", "Edge weights represent latency, risk, or firewall resistance.",
            "Game Application", "Defenders shape traffic without hard-blocking every lane.",
            new String[] {
                "The engine converts each walkable tile into a vertex.",
                "Neighboring tiles receive edges with a base traversal cost.",
                "Defensive nodes increase edge weights, so the cheapest route changes."
            },
            new String[] {
                "Increase cost at high-traffic junctions instead of blocking random tiles.",
                "Layer slowing nodes behind damage nodes so packets stay in range longer.",
                "Keep at least one valid route or the BFS guard will reject the placement."
            },
            new String[] {
                "Enable the yellow explored-node overlay.",
                "Place a Firewall beside the current orange path.",
                "Compare the old and new path length and inspect changed f(n) values."
            },
            "A route through Tile E4 costs 8. Adding a Firewall adds 150 weight, making a 14-cost detour the new optimal route.",
            "Use the visualizer during Freeplay to compare this concept frame by frame."
        ));

        list.add(new Topic(
            "02", "PATHFINDING // 02", "A* Search",
            "Heuristic-guided shortest-path search that balances travel cost with remaining distance.",
            "g(n) COST", "h(n) HEURISTIC", "f(n) = g + h",
            "A* Frontier Expansion", "f(n) = g(n) + h(n)", VisualType.ASTAR_FRONTIER,
            "Explain how A* picks the next tile toward the Core.",
            "GPS and packet routers combine traveled cost with estimated distance to reach destinations faster.",
            "Time: O((V + E) log V)",
            "Admissible heuristics never overestimate true remaining cost, preserving optimality.",
            "Ask learners why A* checks fewer tiles than an uninformed search.",
            "Compare frontier size before and after placing a high-cost Firewall.",
            "Bait attackers through kill zones using heuristic detours.",
            "Avoid over-inflating weights on every lane at once.",
            "Remember This", "A* checks promising tiles first instead of guessing blindly.",
            "Everyday Connection", "Map apps estimate both distance driven and distance left.",
            "Watch one decision at a time and predict the next highlighted tile.",
            "With h(n) = Manhattan distance, A* skips dead-end corridors unless weights force a detour.",
            "Pause after one expansion step and ask which neighbor enters the frontier next.",
            "Force attackers across two damage towers before reaching the Core.",
            "Heuristic Rule", "Lower f(n) always pops from the open set first.",
            "Tactical Cue", "Watch the frontier ring expand around high-cost tiles.",
            new String[] {
                "Tracks g(n) from the spawn point and h(n) toward the Core.",
                "Pushes candidate tiles into a Min-Heap ordered by f(n).",
                "Recomputes routes dynamically whenever tiles are upgraded."
            },
            new String[] {
                "Stack weight traps along narrow choke corridors.",
                "Use detours to stretch packet travel time under turret fire.",
                "Verify an alternate lane exists before locking a route."
            },
            new String[] {
                "Toggle the A* frontier overlay during an active wave.",
                "Drop a slowing node on the shortest lane.",
                "Observe the orange path reroute around the penalty."
            },
            "Tile B2 has g=4 and h=6 (f=10); after a penalty it rises to f=19 and A* shifts to Tile C2.",
            "Compare the frontier before and after placing a slowing node."
        ));

        list.add(new Topic(
            "03", "ALGORITHM // 03", "Dijkstra vs. BFS",
            "Comparing uniform-hop breadth-first checks against weighted shortest-path relaxation.",
            "BFS HOPS", "RELAXATION", "DIJKSTRA COST",
            "Dijkstra vs. BFS Frontier", "dist[v] = min(dist[v], dist[u] + w)", VisualType.DIJKSTRA_VS_BFS,
            "Explain why counting steps differs from counting cost.",
            "A toll road can be fewer blocks away yet cost more than a longer highway.",
            "Dijkstra: O((V + E) log V)",
            "BFS assumes unit edge weights; Dijkstra handles non-negative weights accurately.",
            "Contrast reachability guards with weighted shortest-path routing.",
            "Show a two-hop expensive path vs. a three-hop cheap path.",
            "Use BFS logic to verify Core reachability; use Dijkstra logic to price lanes.",
            "Never ignore edge weights when comparing two routes.",
            "Remember This", "Fewer hops does not always mean a cheaper path.",
            "Everyday Connection", "Short cuts with heavy traffic can take longer than highways.",
            "Count the tiles on both paths, then compare their total numbers.",
            "BFS picks a 2-tile lane costing 20; Dijkstra picks a 3-tile lane costing 11.",
            "Draw two paths with the same hop count and different weights on the board.",
            "Punish attackers who assume the straightest lane is cheapest.",
            "Key Contrast", "BFS = unweighted layers; Dijkstra = weighted costs.",
            "Guard Check", "BFS reachability blocks illegal placements that seal the Core.",
            new String[] {
                "BFS explores level by level ignoring edge weights.",
                "Dijkstra relaxes edges whenever a cheaper cumulative cost is found.",
                "PacketGuard uses BFS guards to prevent sealing the Core."
            },
            new String[] {
                "Make straight lanes expensive so weighted routing bends inward.",
                "Combine reachability checks with cost penalties.",
                "Re-evaluate paths after every tower placement."
            },
            new String[] {
                "Inspect a lane where two paths tie in tile count.",
                "Add a weight modifier to the shorter lane.",
                "Confirm the new route favors lower total cost."
            },
            "Path A (2 hops, weight 9+9=18) loses to Path B (3 hops, weight 3+3+3=9).",
            "Watch how the BFS guard rejects any wall that disconnects spawn from Core."
        ));

        list.add(new Topic(
            "04", "CYBER THREAT // 04", "Malicious Packets",
            "Inspecting untrusted payloads, spoofed headers, and priority threats inside a wave.",
            "SPOOFED SRC", "INSPECTION", "QUARANTINE",
            "Packet Threat Triage", "priority = severity / ttl", VisualType.MALICIOUS_PACKETS,
            "Explain how the game spots risky traffic in a wave.",
            "Airport scanners check bags by risk level instead of letting everything straight through.",
            "Triage: O(log N) heap pop",
            "Deep packet inspection evaluates headers, anomalies, and rate limits before forwarding.",
            "Ask learners which packet should be intercepted first and why.",
            "Compare normal telemetry packets against high-severity exploit bursts.",
            "Focus high-damage towers on Priority 1 exploits first.",
            "Avoid wasting burst cooldowns on low-impact probes.",
            "Remember This", "Not every moving dot is harmless traffic.",
            "Everyday Connection", "Security checkpoints flag unusual items for extra checks.",
            "Spot the red or amber markers before they reach the Core.",
            "A Priority 1 exploit packet is popped ahead of 12 background ping packets.",
            "Pause mid-wave and ask which packet carries the highest threat score.",
            "Pair inspection towers with slowing lanes to finish high-value targets.",
            "Threat Lens", "Header anomalies and burst rates raise packet priority.",
            "Defense Tip", "Intercepting high-severity packets protects Core integrity.",
            new String[] {
                "Each packet carries route progress, damage, and threat priority.",
                "Defense nodes target highest-priority threats first.",
                "Unchecked packets reduce Core shield reserves on arrival."
            },
            new String[] {
                "Place primary interceptors near bends with clear sightlines.",
                "Stagger slow fields ahead of burst damage nodes.",
                "Watch threat badges to avoid overkilling weak probes."
            },
            new String[] {
                "Highlight active threats during a multi-packet wave.",
                "Upgrade the node covering the heaviest junction.",
                "Verify fewer exploit packets reach the Core."
            },
            "Exploit Packet (P1, 25 dmg) is engaged before Telemetry Packet (P4, 2 dmg).",
            "Check the priority queue before spending credits mid-wave."
        ));

        list.add(new Topic(
            "05", "CYBER THREAT // 05", "Ransomware",
            "Containment and rollback strategies against payloads that lock or encrypt nodes.",
            "LOCK ATTEMPT", "ISOLATION", "RESTORE CORE",
            "Ransomware Containment", "blastRadius = cut(edges)", VisualType.RANSOMWARE,
            "Explain how defenders stop a locking virus from spreading.",
            "Closing fire doors in a hallway stops smoke from filling the whole building.",
            "Cut / Isolation: O(V + E)",
            "Network segmentation limits lateral movement and preserves clean backups.",
            "Discuss why isolating a segment beats shutting down the whole network.",
            "Observe encryption markers when a ransomware carrier enters a zone.",
            "Sever secondary links and reroute clean traffic around infected nodes.",
            "Keep clean backups and alternate lanes active.",
            "Remember This", "Cut the spread early so one node cannot lock the rest.",
            "Everyday Connection", "Fire doors keep a small fire from ruining every room.",
            "Watch where the red lock pulses and see how defenders block it.",
            "Isolating Node C3 stops encryption before it reaches the Core backup.",
            "Ask learners what happens if a defender leaves all cross-links open.",
            "Sacrifice a disposable outer relay to save Core nodes.",
            "Containment", "Segmentation shrinks the blast radius of encryption.",
            "Recovery", "Clean fallback paths keep operations online.",
            new String[] {
                "Ransomware carriers attempt to lock adjacent nodes on contact.",
                "Segmented topologies restrict lateral propagation.",
                "Node weights and guards delay lock completion."
            },
            new String[] {
                "Isolate affected branches using high-cost detours.",
                "Concentrate burst defenses on carrier entry points.",
                "Preserve redundant paths to the Core."
            },
            new String[] {
                "Trigger a wave containing a ransomware carrier.",
                "Reinforce the chokepoint feeding the Core.",
                "Confirm encryption is blocked before completion."
            },
            "Carrier hits Relay D2; detouring traffic and neutralizing it prevents Core lock.",
            "Watch the red encryption pulse near the Core boundary."
        ));

        list.add(new Topic(
            "06", "INTEGRITY // 06", "Security Guards",
            "Invariant checks and guardrails that reject unsafe network edits before apply.",
            "PROPOSED EDIT", "BFS / INVARIANT", "ACCEPT / REJECT",
            "Guardrail Validation", "valid(G') == true", VisualType.SECURITY_GUARDS,
            "Explain why the game sometimes says no to a placement.",
            "Spellcheck and seatbelts stop mistakes before they cause real trouble.",
            "Validation: O(V + E)",
            "Fail-closed guardrails verify reachability, budgets, and policy constraints atomically.",
            "Ask why rejecting a bad move protects both players and the simulation.",
            "Compare a valid Firewall placement against one that seals the Core.",
            "Use guard feedback to test boundary placements quickly.",
            "Treat rejections as design clues, not dead ends.",
            "Remember This", "Rules that block bad moves keep the game fair and working.",
            "Everyday Connection", "Banking apps block transfers that exceed your balance.",
            "Notice when a placement turns green or gets rejected.",
            "A wall blocking the last path to Core fails the BFS guard check.",
            "Have learners predict whether a wall on the final bridge will pass or fail.",
            "Leave a winding detour open so guards accept your defense.",
            "Safety First", "Fail-closed checks prevent unreachable states.",
            "Feedback Loop", "Clear rejection reasons speed up iteration.",
            new String[] {
                "Every build action is checked against graph and resource invariants.",
                "Invalid placements are rejected before mutating board state.",
                "Valid edits immediately update routing tables."
            },
            new String[] {
                "Test perimeter walls while keeping at least one valid lane.",
                "Watch bandwidth and credit thresholds before upgrading.",
                "Use guard rejections to spot unintended chokepoints."
            },
            new String[] {
                "Attempt to enclose the Core completely.",
                "Observe the guard rejection cue.",
                "Open one lane and re-apply the defense."
            },
            "Blocking Tile G2 fails reachability; opening Tile G3 passes validation.",
            "Always check remaining bandwidth before committing a tier upgrade."
        ));

        list.add(new Topic(
            "07", "CAPACITY // 07", "Bandwidth Invariants",
            "Keeping link capacity budgets positive so routes stay valid under load.",
            "TOTAL CAP", "ALLOCATED", "REMAINING BW",
            "Bandwidth Budget Check", "rem = cap - used >= 0", VisualType.BANDWIDTH_INVARIANTS,
            "Explain why lanes have a capacity limit.",
            "A water pipe can only carry so much flow before pressure drops.",
            "Budget Check: O(1)",
            "Conservation invariants ensure allocated bandwidth never exceeds link capacity.",
            "Ask how oversubscription shows up in visual simulations.",
            "Compare a balanced 100 Mbps lane against an overloaded link.",
            "Balance upgrades across active lanes instead of starving backups.",
            "Track remaining capacity before adding high-tier relays.",
            "Remember This", "Too much traffic in one pipe slows everything down.",
            "Everyday Connection", "Home Wi-Fi slows when everyone streams 4K at once.",
            "Check the remaining bandwidth numbers before placing a node.",
            "Bandwidth: 250 - 150 = 100 Mbps valid; adding 120 Mbps would overflow.",
            "Ask learners what happens when allocated load passes total capacity.",
            "Keep reserve capacity for rerouted waves.",
            "Invariant", "Remaining bandwidth must stay non-negative.",
            "Reachability", "Valid paths require both connectivity and capacity.",
            new String[] {
                "Links track total capacity and active allocation.",
                "Upgrades and reroutes recalculate remaining headroom.",
                "Overloaded links degrade throughput and warning states."
            },
            new String[] {
                "Distribute defenses across parallel branches.",
                "Upgrade core relays before stacking secondary buffs.",
                "Re-check headroom after every detour."
            },
            new String[] {
                "Inspect a high-traffic lane's capacity readout.",
                "Add a supporting relay node.",
                "Verify the lane remains in the valid green state."
            },
            "250 Mbps capacity minus 150 Mbps used leaves 100 Mbps valid headroom.",
            "Watch for capacity warnings right before a wave splits."
        ));

        list.add(new Topic(
            "08", "GRAPH MODEL // 08", "Adjacency Lists",
            "Compact sparse-graph storage mapping each router node to its outgoing neighbors.",
            "NODE ID", "NEIGHBOR LIST", "EDGE WEIGHT",
            "Sparse Adjacency Storage", "space = O(V + E)", VisualType.ADJACENCY_LIST,
            "Explain how the game remembers which tiles connect.",
            "A contact list only stores your friends instead of every person on Earth.",
            "Memory: O(V + E)",
            "Adjacency lists avoid O(V^2) waste on sparse grid and network topologies.",
            "Compare adjacency lists vs. adjacency matrices for large maps.",
            "Inspect outgoing edges from a central junction node.",
            "Use sparse connectivity to spot high-degree hubs quickly.",
            "Keep neighbor updates localized when editing tiles.",
            "Remember This", "Only store the connections that actually exist.",
            "Everyday Connection", "A bus map lists stops along each route, not every pair.",
            "Pick one node and count the lines leaving it.",
            "Junction C3 lists neighbors (B3:4, D3:6, C4:5) in O(deg(v)).",
            "Have learners list outgoing edges for a corner tile vs. a center tile.",
            "Fortify hubs with the highest neighbor count first.",
            "Efficiency", "Scales cleanly as map size grows.",
            "Locality", "Edge edits only touch adjacent entries.",
            new String[] {
                "Each vertex stores a list of (neighbor, weight) pairs.",
                "Pathfinding iterates only over reachable neighbors.",
                "Adding or removing a tile updates local edge lists."
            },
            new String[] {
                "Prioritize hubs with high out-degree for monitoring.",
                "Trim unnecessary cross-links during map design.",
                "Verify bidirectional consistency on modified edges."
            },
            new String[] {
                "Select a central relay tile on the grid.",
                "Count its active neighbor connections.",
                "Adjust weights on the heaviest outgoing edge."
            },
            "Node C3 has 3 neighbors instead of scanning all 40 grid tiles.",
            "Sparse lists keep frame times steady during large waves."
        ));

        list.add(new Topic(
            "09", "DATA STRUCTURE // 09", "Min-Heap Priority Queue",
            "Binary min-heap extracting the lowest-cost frontier node in logarithmic time.",
            "INSERT / PUSH", "SIFT UP / DOWN", "EXTRACT MIN",
            "Binary Min-Heap Frontier", "parent <= child", VisualType.MIN_HEAP,
            "Explain how the game always finds the smallest number fast.",
            "A tournament bracket brings the top contender straight to the front.",
            "Push / Pop: O(log n)",
            "Array-backed heaps maintain the heap invariant with cache-friendly indexing.",
            "Ask why sorting the whole list every frame would be too slow.",
            "Watch the root value change after extracting the minimum node.",
            "Understand why frontier spikes happen during heavy reroutes.",
            "Track root cost to predict the next tile A* expands.",
            "Remember This", "The smallest cost always sits at the top of the heap.",
            "Everyday Connection", "An emergency room treats the most urgent case first.",
            "Look at the top diamond [4] and its children [9] and [11].",
            "Popping root [4] promotes [9] to root and restores heap order in O(log n).",
            "Trace one extract-min step with learners before unpausing.",
            "Anticipate which lane gets probed next during a wave.",
            "Heap Order", "Every parent is less than or equal to its children.",
            "Speed", "Logarithmic updates keep pathfinding responsive.",
            new String[] {
                "Stores frontier entries in a complete binary tree array.",
                "Bubble-up and sink-down preserve the min-heap invariant.",
                "Peek inspects the lowest f(n) candidate in O(1)."
            },
            new String[] {
                "Create competing medium-cost lanes to split frontier focus.",
                "Avoid unnecessary weight churn that triggers constant reheaps.",
                "Watch root values during multi-source waves."
            },
            new String[] {
                "Step through one A* expansion cycle.",
                "Note the popped minimum cost.",
                "Confirm the new root satisfies parent <= child."
            },
            "Min root [4] pops; child [9] rises and swaps with [11] only if needed.",
            "Heap operations stay fast even as the frontier grows."
        ));

        list.add(new Topic(
            "10", "DATA STRUCTURE // 10", "FIFO Wave Queue",
            "First-in, first-out queues regulating spawn order, buffers, and fair processing.",
            "ENQUEUE TAIL", "WAIT BUFFER", "DEQUEUE HEAD",
            "FIFO Spawn & Buffer Queue", "order = FIFO", VisualType.FIFO_QUEUE,
            "Explain how waves enter the map in order.",
            "A lunch line serves the first person in line before the next.",
            "Enqueue / Dequeue: O(1)",
            "Bounded FIFO queues prevent unbounded memory growth under bursty arrivals.",
            "Contrast FIFO fairness with priority-queue preemption.",
            "Watch queued packets exit in the exact order they spawned.",
            "Time tower cooldowns to match wave spacing in the queue.",
            "Prevent buffer overflow on choke relays.",
            "Remember This", "First in is first out for standard wave buffers.",
            "Everyday Connection", "Ticket lines and elevators follow FIFO order.",
            "Follow the front packet leaving the buffer first.",
            "Packets P1, P2, P3 dequeue in order; burst delays widen spacing.",
            "Ask learners what changes if a queue switches to LIFO.",
            "Align AoE reloads with dense segments of the queue.",
            "Fairness", "Preserves arrival order across standard traffic.",
            "Backpressure", "Bounded queues signal congestion early.",
            new String[] {
                "Appends arriving packets at the tail pointer.",
                "Releases packets from the head pointer as lanes open.",
                "Tracks queue depth to detect congestion."
            },
            new String[] {
                "Pair slow fields with AoE towers when queue depth spikes.",
                "Avoid leaving unguarded gaps between buffer stages.",
                "Monitor spawn intervals across multi-lane waves."
            },
            new String[] {
                "Observe a steady wave entering from spawn.",
                "Check the order of the first three packets.",
                "Verify matching engagement order at the first tower."
            },
            "Queue [P1, P2, P3] releases P1 first, then P2, then P3.",
            "Steady queues make timing tower upgrades predictable."
        ));

        list.add(new Topic(
            "11", "UPGRADES // 11", "N-ary Upgrade Trees",
            "Hierarchical upgrade branches where each defense node unlocks specialized paths.",
            "FIREWALL ROOT", "BRANCH TIERS", "SPECIALIZED LEAF",
            "N-ary Defense Upgrade Tree", "branches = k >= 2", VisualType.NARY_TREE,
            "Explain how upgrades branch into different powers.",
            "A skill tree lets you pick speed, shield, or damage specialties.",
            "Lookup: O(depth)",
            "N-ary trees model multi-option capabilities and prerequisite dependencies.",
            "Ask learners to trade off breadth (coverage) vs. depth (specialization).",
            "Compare Reinforced, Adaptive, and Reflective firewall branches.",
            "Match each branch leaf to the wave archetype you face.",
            "Respec or plan credits before committing deep branches.",
            "Remember This", "Different branches solve different kinds of attacks.",
            "Everyday Connection", "Choosing between camera, battery, or storage upgrades.",
            "Start at Firewall and follow one branch down to its leaf.",
            "Firewall branches into Reinforced, Adaptive, and Reflective nodes.",
            "Have two groups pick opposite branches and compare wave outcomes.",
            "Mix branch specializations across your network instead of cloning one.",
            "Hierarchy", "Parent nodes set baseline capability; leaves specialize.",
            "Trade-Off", "Specialization boosts strengths while leaving gaps.",
            new String[] {
                "Rooted at a base defense node with multiple child options.",
                "Each level unlocks deeper modifiers or new behaviors.",
                "Leaf nodes represent final tactical specializations."
            },
            new String[] {
                "Pick Adaptive routes against shifting attack patterns.",
                "Use Reinforced branches on primary Core approaches.",
                "Cover blind spots with secondary nodes."
            },
            new String[] {
                "Open the upgrade tree for a Firewall tile.",
                "Compare two child branches.",
                "Apply the leaf that counters the active threat."
            },
            "Firewall -> Adaptive -> Dynamic Weight Penalty lowers attacker efficiency.",
            "Balance deep upgrades with wide map coverage."
        ));

        list.add(new Topic(
            "12", "NAVIGATION // 12", "Doubly Linked Lists",
            "Bidirectional node pointers enabling instant previous/next stepping across lessons.",
            "PREV POINTER", "CURRENT NODE", "NEXT POINTER",
            "Doubly Linked Page Chain", "prev <-> curr <-> next", VisualType.DOUBLY_LINKED,
            "Explain how Previous and Next jump smoothly between topics.",
            "Music playlists let you tap back or forward one track at a time.",
            "Step: O(1)",
            "Each node holds references to both predecessor and successor for O(1) moves.",
            "Ask why doubly linked lists fit sequential cursors better than singly linked ones.",
            "Click Previous and Next to verify constant-time cursor shifts.",
            "Use rapid back-and-forth stepping to compare adjacent topics.",
            "Keep pointer updates safe when filtering lists.",
            "Remember This", "Two pointers let you move both backward and forward easily.",
            "Everyday Connection", "Browser Back and Forward buttons step along a chain.",
            "Watch the highlighted middle card as you step left or right.",
            "prev <- CURRENT -> next moves in O(1) without rescanning the index.",
            "Have learners trace what happens at the head and tail boundaries.",
            "Jump between paired concepts like A* Search and Dijkstra vs. BFS.",
            "Bidirectional", "Supports both forward review and backward checks.",
            "Predictable", "Constant-time step transitions.",
            new String[] {
                "Nodes link to both previous and next entries.",
                "Active selection acts as a movable cursor.",
                "Wrapping at ends keeps navigation continuous."
            },
            new String[] {
                "Step back to prerequisites when a mechanic feels unclear.",
                "Pair notebook review with live board comparisons.",
                "Use search filters to narrow large topic sets."
            },
            new String[] {
                "Click NEXT -> to advance one topic.",
                "Click <- PREVIOUS to return.",
                "Confirm the counter updates immediately."
            },
            "Topic 01 <-> Topic 02 <-> Topic 03 steps in O(1) per click.",
            "Use keyboard or button navigation during study sessions."
        ));

        list.add(new Topic(
            "13", "INDEXING // 13", "Trie Prefix Search",
            "Prefix trees matching search keywords character by character in linear key length.",
            "ROOT NODE", "CHAR EDGES", "MATCHED TOPICS",
            "Trie Keyword Lookup", "time = O(L)", VisualType.TRIE_SEARCH,
            "Explain how the search box finds topics as you type.",
            "Autocomplete suggests words after just two or three letters.",
            "Lookup: O(L)",
            "Tries share common prefixes across keys, independent of total catalog size.",
            "Ask why prefix length L matters more than total topic count N.",
            "Type a prefix like 'he' or 'wa' and watch candidates narrow.",
            "Use short prefixes to jump straight to relevant defenses mid-wave.",
            "Normalize case so queries match reliably.",
            "Remember This", "Searching by prefix narrows choices letter by letter.",
            "Everyday Connection", "Phone contacts filter names as soon as you type.",
            "Follow the branches from ROOT down the matching letters.",
            "Typing 'heap' traverses h -> e -> a -> p in O(4) steps.",
            "Test a 2-letter prefix in class and predict which topics remain.",
            "Look up counter-mechanics fast when a new wave type appears.",
            "Prefix Speed", "Time depends on query length L, not catalog size.",
            "Shared Nodes", "Common prefixes save memory.",
            new String[] {
                "Edges represent characters along a search key.",
                "Shared prefixes merge into common branches.",
                "Terminal nodes point to matching notebook entries."
            },
            new String[] {
                "Search by data structure name during lab prep.",
                "Use threat keywords to locate counters quickly.",
                "Clear the query to restore the full syllabus."
            },
            new String[] {
                "Click the search box in the sidebar.",
                "Type a keyword prefix.",
                "Select the highlighted topic."
            },
            "Query 'tri' resolves in 3 character transitions to Trie Prefix Search.",
            "Combine Trie filtering with HashMap O(1) topic selection."
        ));

        list.add(new Topic(
            "14", "CYBER THREAT // 14", "DDoS Flood",
            "High-volume traffic bursts exhausting queues, CPU budgets, and frame pacing.",
            "TRAFFIC SPIKE", "QUEUE SATURATION", "RATE LIMIT",
            "DDoS Flood & Throttling", "drop = max(0, rate - cap)", VisualType.DDOS_FLOOD,
            "Explain what happens when way too many packets arrive at once.",
            "A stadium door jams if everyone sprints through at the same second.",
            "Throttle: O(1) token check",
            "Rate limiting, load shedding, and backpressure protect core services from collapse.",
            "Ask learners to read the FPS drop as evidence of saturation.",
            "Compare normal flow against a 14-packet flood burst.",
            "Distribute lanes and throttle bursts before they starve Core defenses.",
            "Avoid single-point bottlenecks on primary entry tiles.",
            "Remember This", "Volume alone can overwhelm even strong defenses.",
            "Everyday Connection", "Concert ticket sites lag when millions refresh together.",
            "Watch the red packets crowding the lane and the FPS warning.",
            "Flooding one lane drops throughput from 8 FPS to 3 FPS until throttled.",
            "Ask how shedding excess load preserves service for valid packets.",
            "Split incoming waves across parallel branches to dilute spikes.",
            "Resilience", "Graceful degradation beats total outage.",
            "Mitigation", "Filtering early saves downstream compute.",
            new String[] {
                "Burst arrivals fill buffers faster than towers can drain them.",
                "Contention increases latency and lowers simulation FPS.",
                "Throttling drops excess noise before Core saturation."
            },
            new String[] {
                "Widen approach corridors with multi-target defenses.",
                "Avoid funneling every wave into one fragile node.",
                "Prioritize high-damage threats inside the flood."
            },
            new String[] {
                "Observe a dense multi-packet wave.",
                "Reinforce outer relay coverage.",
                "Monitor recovery toward steady pacing."
            },
            "14 concurrent packets saturate Lane A; splitting routes restores flow.",
            "Watch for queue buildup before Core shields drop."
        ));

        list.add(new Topic(
            "15", "CYBER THREAT // 15", "Man-in-the-Middle",
            "Intercepting or altering messages between endpoints when authenticity is unchecked.",
            "RELAY SPOOF", "TAMPERED PAYLOAD", "VERIFY SIG",
            "MITM Relay Detection", "valid = hash(msg) == sig", VisualType.MITM,
            "Explain how a sneaky middle node can change a message.",
            "Passing a note through a friend who rewrites it before handing it over.",
            "Verification: O(1) digest",
            "Authenticated channels and cryptographic signatures detect relay tampering.",
            "Ask what clue reveals a false relay on the board.",
            "Compare an intact signature against a mismatch alert.",
            "Lock down exposed relay hops and verify integrity at checkpoints.",
            "Never trust unverified redirects during heavy waves.",
            "Remember This", "Always check that a message wasn't changed in transit.",
            "Everyday Connection", "HTTPS padlocks warn you if a connection looks fake.",
            "Spot the purple relay box and the signature mismatch warning.",
            "A false relay alters a packet digest, triggering signature mismatch.",
            "Have learners explain why encryption alone needs origin verification.",
            "Protect relay junctions with inspection and redundancy.",
            "Authenticity", "Signatures catch silent edits mid-path.",
            "Trust", "Verify endpoints before forwarding sensitive state.",
            new String[] {
                "Intermediary nodes can delay, drop, or rewrite payloads.",
                "Digest checks expose altered packets immediately.",
                "Trusted relays preserve end-to-end integrity."
            },
            new String[] {
                "Monitor exposed junction relays closely.",
                "Reroute critical traffic through verified segments.",
                "Pair anomaly alerts with immediate containment."
            },
            new String[] {
                "Inspect a relay segment under MITM simulation.",
                "Check the signature mismatch indicator.",
                "Restore the verified path."
            },
            "Digest a94f...c81e fails against 3b1c...7f02 and flags tampering.",
            "Integrity checks complement shortest-path routing."
        ));

        list.add(new Topic(
            "16", "ARCHITECTURE // 16", "System Layers",
            "Separating UI rendering, DSA engines, security guards, and persistence cleanly.",
            "UI LAYER", "DSA ENGINE", "GUARDS & SAVE",
            "Layered Engine Architecture", "boundary = decoupled", VisualType.SYSTEM_LAYERS,
            "Explain why games split code into clean layers.",
            "A car separates steering, engine, brakes, and dashboard lights.",
            "Coupling: Low / Modular",
            "Clear boundaries let developers swap algorithms or UIs without regressions.",
            "Ask which layer should own A* calculations vs. drawing sprites.",
            "Trace data from Presentation -> Core DSA Engine -> Security -> Persistence.",
            "Debug logic bugs in the DSA layer before tweaking visuals.",
            "Keep invariants enforced inside core services, not just UI.",
            "Remember This", "Clean layers keep one bug from breaking everything.",
            "Everyday Connection", "Apps separate what you see from where data is saved.",
            "Read the four boxes from left to right across the trust boundary.",
            "Core DSA Engine computes routes independently of Screen rendering.",
            "Ask learners what breaks if rendering code mutates graph weights directly.",
            "Isolate pathfinding tests from OpenGL/LibGDX rendering.",
            "Maintainability", "Focused modules are easier to test and grade.",
            "Security", "Centralized guards prevent bypasses.",
            new String[] {
                "Presentation handles camera, input, and HUD rendering.",
                "Core DSA Engine runs graphs, heaps, and simulation ticks.",
                "Security and Persistence guard invariants and save state."
            },
            new String[] {
                "Keep algorithms deterministic inside the core engine.",
                "Validate inputs at module boundaries.",
                "Avoid duplicating state across screens."
            },
            new String[] {
                "Review the four architectural layers.",
                "Trace where a placement command is validated.",
                "Confirm persistence stays below the trust boundary."
            },
            "Placement -> Guard Check -> Graph Update -> Frame Render.",
            "Clean architecture makes group collaboration much smoother."
        ));

        list.add(new Topic(
            "17", "ANALYSIS // 17", "Complexity Chart",
            "Comparing O(1), O(log n), O(n), O(n log n), and O(n^2) growth as waves scale.",
            "INPUT SIZE n", "GROWTH CURVE", "FRAME BUDGET",
            "Asymptotic Growth Bars", "O(1) < O(log n) < O(n^2)", VisualType.COMPLEXITY_CHART,
            "Explain why slow algorithms lag when waves get huge.",
            "Checking one locker is instant; comparing every student to every other takes forever.",
            "Dominant Term: Big-O",
            "Asymptotic analysis predicts scaling bottlenecks before stress tests fail.",
            "Ask which bar explodes fastest when n doubles.",
            "Compare constant/logarithmic lookups against quadratic scans.",
            "Pick O(log n) heaps and O(1) maps for hot simulation loops.",
            "Profile frame spikes during boss waves.",
            "Remember This", "Big-O tells you how fast work grows when things get bigger.",
            "Everyday Connection", "Finding a name in an alphabetized book vs. every page.",
            "Compare the height of the blue bars against the orange O(n^2) bar.",
            "At n = 1,000, O(n log n) stays fast while O(n^2) blows past frame budget.",
            "Have learners predict which data structure survives a 10x wave count.",
            "Replace nested scans with indexed lookups or heaps.",
            "Scalability", "Asymptotic order dominates at large n.",
            "Budgeting", "Keep per-frame work inside 16.6 ms for 60 FPS.",
            new String[] {
                "Constant and logarithmic operations scale gracefully.",
                "Linear passes are acceptable once per wave or frame.",
                "Quadratic loops risk stutters on dense graphs."
            },
            new String[] {
                "Use HashMap for O(1) ID lookups.",
                "Use Min-Heap for O(log n) frontier pops.",
                "Cache derived values instead of recomputing."
            },
            new String[] {
                "Compare the five growth bars in the visual.",
                "Identify the highest-cost curve.",
                "Match each DSA topic to its complexity class."
            },
            "O(1) -> O(log n) -> O(n) -> O(n log n) -> O(n^2) growth comparison.",
            "Always check worst-case growth, not just small test maps."
        ));

        list.add(new Topic(
            "18", "INTEGRITY // 18", "Cryptographic Hashing",
            "Fixed-size digests and avalanche sensitivity for verifying payloads and saves.",
            "INPUT PAYLOAD", "SHA-256 DIGEST", "TAMPER CHECK",
            "Digest & Avalanche Check", "H(m') != H(m)", VisualType.CRYPTO_HASHING,
            "Explain how a tiny edit changes a digital fingerprint.",
            "Changing one letter in a password creates a completely different code.",
            "Digest: Fixed 256-bit",
            "Cryptographic hashes are one-way and sensitive to even a 1-bit change.",
            "Ask why comparing hashes catches silent save-file edits.",
            "Contrast a valid digest against a tampered digest.",
            "Verify checkpoints and leaderboards before trusting scores.",
            "Pair hashes with authenticated channels to prevent replay.",
            "Remember This", "Even a tiny change scrambles a hash completely.",
            "Everyday Connection", "Download pages publish checksums to prove files are intact.",
            "Compare COST: 150 (VALID) against COST: -150 (TAMPER).",
            "Flipping 150 to -150 changes the digest from a94f...c81e to 3b1c...7f02.",
            "Ask learners why you cannot easily reverse a hash back to the original text.",
            "Detect modified configs before loading a match.",
            "Tamper Proof", "Avalanche effect exposes single-bit edits.",
            "One-Way", "Digests verify without exposing raw secrets.",
            new String[] {
                "Maps arbitrary-length data to a fixed-size fingerprint.",
                "Avalanche effect alters roughly half the bits on tiny edits.",
                "Mismatch flags corruption or tampering immediately."
            },
            new String[] {
                "Hash checkpoint payloads and save manifests.",
                "Reject mismatched digests before applying state.",
                "Combine integrity checks with access controls."
            },
            new String[] {
                "Inspect the top valid row vs. bottom tampered row.",
                "Note the SHA-256 transform block.",
                "Confirm mismatch detection."
            },
            "COST: 150 -> a94f...c81e (VALID); COST: -150 -> 3b1c...7f02 (TAMPER).",
            "Use hashing for verification, not reversible compression."
        ));

        return list;
    }
}
