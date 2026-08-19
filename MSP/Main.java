import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main extends JPanel {
    int n, e;
    int[][] edges;
    int[][] stepEdge;
    boolean[] stepCycle;
    int totalSteps, currentStep;
    int[] uniqueNodes;
    int uniqueCount;
    static int[] parent;

    static int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }
    static void union(int a, int b) { parent[find(a)] = find(b); }

    static void merge(int[][] arr, int l, int m, int r) {
        int n1 = m - l + 1, n2 = r - m;
        int[][] L = new int[n1][3], R = new int[n2][3];
        for (int i = 0; i < n1; i++) L[i] = arr[l + i];
        for (int i = 0; i < n2; i++) R[i] = arr[m + 1 + i];
        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2) arr[k++] = (L[i][2] <= R[j][2]) ? L[i++] : R[j++];
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }
    static void mergeSort(int[][] arr, int l, int r) {
        if (l < r) { int m = (l + r) / 2; mergeSort(arr, l, m); mergeSort(arr, m + 1, r); merge(arr, l, m, r); }
    }
    static int[][] copyEdges(int[][] src) {
        int[][] dst = new int[src.length][3];
        for (int i = 0; i < src.length; i++) for (int j = 0; j < 3; j++) dst[i][j] = src[i][j];
        return dst;
    }
    int maxNode(int[][] arr) {
        int max = 0;
        for (int[] edge : arr) { if (edge[0] > max) max = edge[0]; if (edge[1] > max) max = edge[1]; }
        return max;
    }
    boolean contains(int[] arr, int len, int val) {
        for (int i = 0; i < len; i++) if (arr[i] == val) return true;
        return false;
    }
    void collectNodes() {
        uniqueNodes = new int[e * 2]; uniqueCount = 0;
        for (int[] edge : edges) {
            if (!contains(uniqueNodes, uniqueCount, edge[0])) uniqueNodes[uniqueCount++] = edge[0];
            if (!contains(uniqueNodes, uniqueCount, edge[1])) uniqueNodes[uniqueCount++] = edge[1];
        }
    }

    Main(int n, int e, int[][] edges) {
        this.n = n; this.e = e; this.edges = edges; this.currentStep = -1;
        collectNodes();
        int max = maxNode(edges);
        parent = new int[max + 1];
        for (int i = 0; i <= max; i++) parent[i] = i;
        int[][] sorted = copyEdges(edges);
        mergeSort(sorted, 0, sorted.length - 1);
        stepEdge = new int[e][3]; stepCycle = new boolean[e]; totalSteps = e;
        for (int s = 0; s < e; s++) {
            stepEdge[s] = sorted[s];
            int u = sorted[s][0], v = sorted[s][1];
            if (find(u) != find(v)) { union(u, v); stepCycle[s] = false; }
            else stepCycle[s] = true;
        }
        setPreferredSize(new Dimension(760, 460));
        setBackground(new Color(15, 15, 30));
    }

    SimpleMap getPositions() {
        SimpleMap pos = new SimpleMap(uniqueCount + 1);
        int cx = 370, cy = 225, r = 165;
        for (int i = 0; i < uniqueCount; i++) {
            double angle = 2 * Math.PI * i / uniqueCount - Math.PI / 2;
            pos.put(uniqueNodes[i], new Point(cx + (int)(r * Math.cos(angle)), cy + (int)(r * Math.sin(angle))));
        }
        return pos;
    }

    int getEdgeStep(int u, int v) {
        for (int s = 0; s < totalSteps; s++)
            if ((stepEdge[s][0] == u && stepEdge[s][1] == v) || (stepEdge[s][0] == v && stepEdge[s][1] == u))
                return s;
        return -1;
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        SimpleMap pos = getPositions();

        for (int[] edge : edges) {
            Point a = pos.get(edge[0]), b = pos.get(edge[1]);
            int step = getEdgeStep(edge[0], edge[1]);
            Color col; float width;
            if (step == currentStep) {
                col = new Color(255, 215, 0); width = 4.5f;       // YELLOW = currently checking
            } else if (step < currentStep && !stepCycle[step]) {
                col = new Color(0, 220, 140); width = 3.5f;       // GREEN = added to MST
            } else if (step < currentStep && stepCycle[step]) {
                col = new Color(220, 50, 50); width = 2f;         // RED = cycle, rejected
            } else {
                col = new Color(70, 70, 110); width = 1.5f;       // GREY = not yet checked
            }
            g2.setStroke(new BasicStroke(width));
            g2.setColor(col);
            g2.drawLine(a.x, a.y, b.x, b.y);
            int mx = (a.x + b.x) / 2, my = (a.y + b.y) / 2;
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.setColor(col.brighter());
            g2.drawString(String.valueOf(edge[2]), mx + 4, my - 4);
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            g2.setColor(Color.BLACK);
            if (step >= 0 && step < currentStep && stepCycle[step])
                g2.drawString("Skipped", mx - 20, my + 16);
            if (step >= 0 && step < currentStep && !stepCycle[step])
                g2.drawString("Added", mx - 14, my + 16);
        }

        for (int i = 0; i < uniqueCount; i++) {
            Point p = pos.get(uniqueNodes[i]);
            g2.setColor(new Color(55, 75, 175)); g2.fillOval(p.x - 20, p.y - 20, 40, 40);
            g2.setColor(new Color(100, 140, 255)); g2.setStroke(new BasicStroke(2)); g2.drawOval(p.x - 20, p.y - 20, 40, 40);
            g2.setColor(Color.WHITE); g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString(String.valueOf(uniqueNodes[i]), p.x - 5, p.y + 6);
        }


    }

    public static void main(String[] args) {
        java.util.Scanner sc = new java.util.Scanner(System.in);
        System.out.print("Number of nodes: "); int n = sc.nextInt();
        System.out.print("Number of edges: "); int e = sc.nextInt();
        int[][] edges = new int[e][3];
        System.out.println("Enter each edge as: node1 node2 weight");
        for (int i = 0; i < e; i++) { edges[i][0] = sc.nextInt(); edges[i][1] = sc.nextInt(); edges[i][2] = sc.nextInt(); }

        JFrame frame = new JFrame("Kruskal's MST - Step by Step");
        Main panel = new Main(n, e, edges);

        JButton nextBtn = new JButton("Next Step  >");
        nextBtn.setBackground(new Color(40, 110, 200)); nextBtn.setForeground(Color.WHITE);
        nextBtn.setFont(new Font("Arial", Font.BOLD, 14)); nextBtn.setFocusPainted(false);
        nextBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ev) {
                if (panel.currentStep < panel.totalSteps - 1) { panel.currentStep++; panel.repaint(); }
            }
        });

        JButton resetBtn = new JButton("Reset");
        resetBtn.setBackground(new Color(80, 80, 100)); resetBtn.setForeground(Color.WHITE);
        resetBtn.setFont(new Font("Arial", Font.BOLD, 14)); resetBtn.setFocusPainted(false);
        resetBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ev) { panel.currentStep = -1; panel.repaint(); }
        });

        JPanel btnPanel = new JPanel(); btnPanel.setBackground(new Color(20, 20, 40));
        btnPanel.add(nextBtn); btnPanel.add(resetBtn);
        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.CENTER);
        frame.add(btnPanel, BorderLayout.SOUTH);
        frame.setTitle("Minimum Spanning Tree - Kruskal's Step by Step");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack(); frame.setLocationRelativeTo(null); frame.setVisible(true);
    }
}

class SimpleMap {
    int[] keys; Point[] values; int size;
    SimpleMap(int cap) { keys = new int[cap]; values = new Point[cap]; size = 0; }
    void put(int key, Point val) { keys[size] = key; values[size] = val; size++; }
    Point get(int key) {
        for (int i = 0; i < size; i++) if (keys[i] == key) return values[i];
        return null;
    }
}

