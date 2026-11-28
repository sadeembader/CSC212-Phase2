// K is the type of the key, T is the type of the data
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {
   private BSTNode<K, T> root, current;
   private int count; // number of keys in the tree

   public BST() {
      root = current = null;
      count = 0;
   }

   public boolean empty() {
      return root == null;
   }

   public int size() {
      return count;
   }

   public T retrieve() {
      return current.data;
   }

    // search for the key, if not found current stays on the last node we checked
   public boolean findKey(K tkey) {
      BSTNode<K, T> p = root, q = root;
   
      if (empty())
         return false;
   
      while (p != null) {
         q = p;
         if (tkey.compareTo(p.key) == 0) {
            current = p;
            return true;
         }
         else if (tkey.compareTo(p.key) < 0)
            p = p.left;
         else
            p = p.right;
      }
   
      current = q;
      return false;
   }

   public boolean insert(K k, T val) {
      BSTNode<K, T> p, q = current;
   
        // key already in the tree
      if (findKey(k)) {
         current = q;
         return false;
      }
   
      p = new BSTNode<K, T>(k, val);
      if (empty()) {
         root = current = p;
      }
      else {
            // current is the parent of the new node
         if (k.compareTo(current.key) < 0)
            current.left = p;
         else
            current.right = p;
         current = p;
      }
      count++;
      return true;
   }

    // returns the data sorted by key
   public LinkedList<T> inOrder() {
      LinkedList<T> result = new LinkedList<T>();
      inOrder(root, result);
      return result;
   }

    // left, then the node, then right
   private void inOrder(BSTNode<K, T> p, LinkedList<T> result) {
      if (p == null)
         return;
      inOrder(p.left, result);
      result.insert(p.data);
      inOrder(p.right, result);
   }

       // removes the node with this key (iterative version from the lecture)
    // if the key is removed, root becomes the current node
   public boolean removeKey(K key) {
      BSTNode<K, T> p = root;
      BSTNode<K, T> q = null; // parent of p
      boolean found = false;
   
        // search for the key, q follows one step behind p
      while (p != null && !found) {
         int res = key.compareTo(p.key);
         if (res < 0) {
            q = p;
            p = p.left;
         }
         else if (res > 0) {
            q = p;
            p = p.right;
         }
         else
            found = true;
      }
   
      if (!found)
         return false; // key not in the tree, nothing changes
   
        // case 3: two children
      if (p.left != null && p.right != null) {
            // find the smallest key in the right subtree (it has no left child)
         BSTNode<K, T> min = p.right;
         q = p;
         while (min.left != null) {
            q = min;
            min = min.left;
         }
            // copy it into p, then delete the min node instead (case 1 or 2)
         p.key = min.key;
         p.data = min.data;
         deleteNode(min, q);
      }
      else // case 1 (leaf) and case 2 (one child)
         deleteNode(p, q);
   
      count--;
      current = root;
      return true;
   }

    // removes node n that has at most one child; parent is the parent of n
   private void deleteNode(BSTNode<K, T> n, BSTNode<K, T> parent) {
      BSTNode<K, T> child;
      if (n.left != null)
         child = n.left;
      else
         child = n.right; // can be null if n is a leaf
   
      if (parent == null) // n is the root
         root = child;
      else if (n.key.compareTo(parent.key) < 0) // n is the left child
         parent.left = child;
      else // n is the right child (equal keys happen in case 3 when parent is p)
         parent.right = child;
   }

       // number of nodes on the longest root-to-leaf path (0 if empty)
   public int height() {
      return height(root);
   }

    // height of the subtree p: 0 if empty, otherwise 1 + the taller child subtree
   private int height(BSTNode<K, T> p) {
      if (p == null)
         return 0;
      int leftHeight = height(p.left);
      int rightHeight = height(p.right);
      if (leftHeight > rightHeight)
         return 1 + leftHeight;
      return 1 + rightHeight;
   }

    // number of nodes visited when searching for the key (one comparison per node)
    // same path as findKey, but it does not change current
   public int nbKeyComp(K key) {
      BSTNode<K, T> p = root;
      int nb = 0;
      while (p != null) {
         nb++; // p is visited and its key is compared with the key
         int res = key.compareTo(p.key);
         if (res == 0)
            return nb; // found
         else if (res < 0)
            p = p.left;
         else
            p = p.right;
      }
      return nb; // not found (0 if the tree is empty)
   }

   @Override
   public LinkedList<T> rangeSearch(K low, K high) {
      LinkedList<T> result = new LinkedList<T>();
   
      if (low.compareTo(high) > 0)
         return result;
   
      rangeSearch(root, low, high, result);
      return result;
   }

   private void rangeSearch(BSTNode<K, T> p, K low, K high, LinkedList<T> result) {
      if (p == null)
         return;
   
      if (low.compareTo(p.key) < 0)
         rangeSearch(p.left, low, high, result);
   
      if (low.compareTo(p.key) <= 0 && high.compareTo(p.key) >= 0)
         result.insert(p.data);
   
      if (high.compareTo(p.key) > 0)
         rangeSearch(p.right, low, high, result);
   }  
    
    
    
}
