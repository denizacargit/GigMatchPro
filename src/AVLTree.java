// Using AVLTree to compare the values and get the best fitting one
import java.util.ArrayList;

public class AVLTree {

    // Defining the node class inside the AVLTree class
    private static class Node {
        Freelancer data;
        int score;
        int height;
        Node left;
        Node right;

        Node(Freelancer free, int score) {
            this.data = free;
            this.score = score;
            this.height = 1;
        }
    }

    private Node root;
    private final ServiceType typeOfService;
    private int size;
    private final HashMap<String, Integer> scoreMap;

    // Main constructor
    public AVLTree(ServiceType st) {
        this.typeOfService = st;
        this.root = null;
        this.size = 0;
        this.scoreMap = new HashMap<>();     // The scores will be in hashmap but compared using the AVLTree
    }

    public int getSize() {
        return size;
    }

    private int getNodeHeight(Node n) {
        return (n == null) ? 0 : n.height;
    }

    // We need a balance factor in order to make the BST an AVL
    private int balanceFactor(Node n) {
        return (n == null) ? 0 : getNodeHeight(n.left) - getNodeHeight(n.right);
    }


    private void refreshHeight(Node n) {
        if (n != null) {
            int lh = getNodeHeight(n.left);
            int rh = getNodeHeight(n.right);
            n.height = Math.max(lh, rh) + 1;
        }
    }

    private int compareScore(int score1, String id1, int score2, String id2) {
        if (score1 < score2) return -1;
        if (score1 > score2) return 1;
        // If scores equal, smaller ID is greater priority.
        return id2.compareTo(id1);
    }

    private Node rotateRight(Node y) {
        if (y == null || y.left == null) return y;
        Node x = y.left;
        Node temp = x.right;
        x.right = y;
        y.left = temp;
        refreshHeight(y);
        refreshHeight(x);
        return x;
    }

    private Node rotateLeft(Node y) {
        if (y == null || y.right == null) return y;
        Node x = y.right;
        Node temp = x.left;
        x.left = y;
        y.right = temp;
        refreshHeight(y);
        refreshHeight(x);
        return x;
    }

    // Constantly will need to use this rebalance when adding or removing elements
    private Node rebalance(Node node) {
        if (node == null) return null;

        refreshHeight(node);
        int diff = balanceFactor(node);

        if (diff > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        if (diff < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    public void removeItem(Freelancer freelancer) {
        if (freelancer == null) return;
        String id = freelancer.getFreelancerId();

        Integer previous = scoreMap.getValue(id);
        if (previous == null) {
            return;
        }
        root = delete(root, previous, id);
        scoreMap.remove(id);
    }


    public void addOrUpdate(Freelancer freelancer) {
        if (freelancer == null) return;

        String id = freelancer.getFreelancerId();
        Integer oldScore = scoreMap.getValue(id);
        int newScore = freelancer.getCompositeScore(typeOfService);

        if (oldScore != null) {
            root = delete(root, oldScore, id);
        }
        root = insert(root, freelancer, newScore);
        scoreMap.put(id, newScore);
    }

    // Inserting a new freelancer as a node (according to its composite score)
    private Node insert(Node node, Freelancer currentFreelancer, int compositeScore) {
        if (node == null) {
            size++;
            return new Node(currentFreelancer, compositeScore);
        }

        int cmp = compareScore(compositeScore, currentFreelancer.getFreelancerId(), node.score, node.data.getFreelancerId());
        if (cmp < 0) {
            node.left = insert(node.left, currentFreelancer, compositeScore);
        } else if (cmp > 0) {
            node.right = insert(node.right, currentFreelancer, compositeScore);
        } else {
            // same key (score+id), update freelancer instance
            node.data = currentFreelancer;
            node.score = compositeScore;
            return node;
        }

        return rebalance(node);
    }

    private Node findMax(Node node) {
        if (node == null) return null;
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    // Deleting the node
    private Node delete(Node node, int compositeScore, String id) {
        if (node == null) {
            return null;
        }

        int cmp = compareScore(compositeScore, id, node.score, node.data.getFreelancerId());
        if (cmp < 0) {
            node.left = delete(node.left, compositeScore, id);
        } else if (cmp > 0) {
            node.right = delete(node.right, compositeScore, id);
        } else {
            // node to remove
            if (node.left == null || node.right == null) {
                Node child = (node.left != null) ? node.left : node.right;
                size--;
                return child;
            } else {
                // replace with max of left subtree
                Node predecessor = findMax(node.left);
                node.data = predecessor.data;
                node.score = predecessor.score;
                node.left = delete(node.left, predecessor.score, predecessor.data.getFreelancerId());
            }
        }
        return rebalance(node);
    }


    private void traverseDescending(Node node, ArrayList<Freelancer> result, int key, Customer customer) {
        if (node == null || result.size() >= key) return;

        // Visit higher scores first: right subtree, then node, then left
        traverseDescending(node.right, result, key, customer);
        if (result.size() >= key) return;
        Freelancer f = node.data;
        boolean eligible = true;
        if (f.isBlacklisted() || !f.isNotEmployed()) {
            eligible = false;
        }
        if (eligible && customer != null && customer.isBlacklisted(f.getFreelancerId())) {
            eligible = false;
        }

        if (eligible) {
            result.add(f);
        }

        if (result.size() >= key) return;

        traverseDescending(node.left, result, key, customer);
    }

    // Traverse in descending order in order to find the highest key (best fitting option that we're searching for)
    public ArrayList<Freelancer> getKeyOfTop(int key, Customer customer) {
        ArrayList<Freelancer> result = new ArrayList<>();
        traverseDescending(root, result, key, customer);
        return result;
    }
}

