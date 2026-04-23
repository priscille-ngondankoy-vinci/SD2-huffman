import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;


public class Huffman {

	private static class Node {
		private char ch;
		private int freq;
		private final Node left, right;

		public Node(char ch, int freq, Node left, Node right) {
			this.ch = ch;
			this.freq = freq;
			this.left = left;
			this.right = right;
		}

		public boolean isLeaf() {
			return left == null && right == null;
		}

	}

	// renvoie une map qui a comme cl� les lettres de la chaine de
	// caract�re donn�e en param�tre et comme valeur la fr�quence de
	// ces lettres
	public static Map<Character, Integer> computeFreq(String s) {
		Map<Character, Integer> map = new HashMap<>();
		for (char ch : s.toCharArray()) {
			map.put(ch, map.getOrDefault(ch, 0) + 1);
		}
		return map;
	}

	// renvoie l'arbre de Huffman obtenu � partir de la map des fr�quences des lettres
	public static Node buildTree(Map<Character, Integer> freq) {
		PriorityQueue<Node> queue = new PriorityQueue<>((a, b) -> a.freq - b.freq); // Tri par fréquence croissante

		for (Map.Entry<Character, Integer> entry : freq.entrySet()) { // On prend toutes les char asociés à leur fréquence
			queue.add(new Node(entry.getKey(), entry.getValue(), null, null));

		}
		while (queue.size() > 1) { // Tant qu'on est pas dans la racine
			Node left = queue.poll(); // On prend ce qui est à gauche
			Node right = queue.poll(); // Puis ce qui est à droite

			Node parent = new Node('\0', left.freq + right.freq, left, right); // Et on additionne les fréquences pour construire le parent
			queue.add(parent);
		}


		return queue.poll();
	}

	public static Map<Character, String> buildCode(Node root) {
		Map<Character, String> map = new HashMap<>();
		buildCodeRec(root, "", map);
		return map;
	}

	private static void buildCodeRec(Node node, String prefix, Map<Character, String> map) {
		if (node == null) return; // Si y a pas de racine, pas d'arbre

		if (node.left == null && node.right == null) { // Si le noeud est uen feuille, on prend le caractère et le string
			map.put(node.ch, prefix);
			return;
		}


		buildCodeRec(node.left, prefix + "0", map);


		buildCodeRec(node.right, prefix + "1", map);
	}


	// encode la chaine de caract�re prise en param�tre en une chaine de
	// bit (0 et 1) en utilisant la map des codes codeMap
	public static String compress(String s, Map<Character, String> codeMap) {
		StringBuilder sb = new StringBuilder();
		for (char ch : s.toCharArray()) {
			if (codeMap.containsKey(ch)) {
				sb.append(codeMap.get(ch));
			}
		}


		return sb.toString();
	}

	// Cette m�thode d�code une chaine de 0 et de 1 cod� � l'aide de l'algorithme de Huffman
	// En param�tre, en plus de la chaine � d�coder, est sp�cifi� la racine de l'arbre de
	// Huffman
	public static String expand(Node root, String t) {
		StringBuilder sb = new StringBuilder(); // String qu'on va renvoyer
		Node n = root;
		for (int i = 0; i < t.length(); i++) {
			if (t.charAt(i) == '0') { // Si le bit est à 0 on va à gauche
				n = n.left;

			} else { // Sinon on va à droite
				n = n.right;
			}
			if (n.left == null && n.right == null) { // Si le noeud est une feuille on prend le caractère
				sb.append(n.ch); // On l'ajoute au String
				n = root; // Et on revient à la racine
			}


		}


		return sb.toString();
	}
	public static void main(String[] args) throws IOException {
		String s=HuffmanReadFile.loadFile(new File("11-0.txt"));
		Map<Character, Integer> freq = computeFreq(s);
		Node root = buildTree(freq);
		Map<Character, String> code= buildCode(root);
		String compress = compress(s, code);
		HuffmanWriteFile.write("fichier_compresse",compress);
		String texteOriginal =
				expand(root,HuffmanReadFile.read("fichier_compresse"));
		System.out.println(texteOriginal);
	}
}





