package playground.levelordertraversal;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class BinaryTree {

    public record Node(int value, Node left, Node right) {
    }

    public static List<List<Integer>> getValuesPerLevel(Node rootNode) {

        int level = 0;

        List<List<Integer>> result = new ArrayList<>();
        if(rootNode!= null) {
            addNode(result, level, List.of(rootNode));
        }


        return result;
    }

    private static void addNode(List<List<Integer>> result, int level, List<Node> nodes) {
        Deque<Node> queue = new ArrayDeque<>();
        nodes.forEach(queue::offer);
        while(!queue.isEmpty()){
            int qSize = queue.size();
            for (int i = 0; i < qSize; i++){
                Node node = queue.poll();
                if(result.size() >= level + 1) {
                    result.get(level).add(node.value);
                }else{
                    List<Integer> tmpList = new ArrayList<>();
                    tmpList.add(node.value);
                    result.add(tmpList);
                }
                if(node.right != null && node.left != null){
                    queue.offer(node.left);
                    queue.offer(node.right);
                }else if(node.left != null){
                    queue.offer(node.left);
                } else if(node.right != null){
                    queue.offer(node.right);
                }
            }
            level++;

        }

    }

}
