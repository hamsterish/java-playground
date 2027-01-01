package playground.levelordertraversal;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


public class BinaryTreeTest {

    @Test
    void smalltest() {


        BinaryTree.Node childNode = new BinaryTree.Node(7, null, null);
        BinaryTree.Node node = new BinaryTree.Node(5, null, childNode);

        List<List<Integer>> result = BinaryTree.getValuesPerLevel(node);
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).containsExactly(5);
        assertThat(result.get(1)).containsExactly(7);
    }

    @Test
    void biggerTest() {
        var one = new BinaryTree.Node(1, null, null);
        var nine = new BinaryTree.Node(9, null, null);
        var fourteen = new BinaryTree.Node(14, null, null);
        var three = new BinaryTree.Node(3, one, null);
        var ten = new BinaryTree.Node(10, nine, fourteen);
        var root = new BinaryTree.Node(8, three, ten);
        List<List<Integer>> result = BinaryTree.getValuesPerLevel(root);
        List<List<Integer>> expected = List.of(List.of(8), List.of(3, 10), List.of(1, 9, 14));
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void single() {
        var single = new BinaryTree.Node(4, null, null);
        List<List<Integer>> result = BinaryTree.getValuesPerLevel(single);
        List<List<Integer>> expected = List.of(List.of(4));
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void deepArray(){
        var child =  new BinaryTree.Node(0, null, null);
        for(int i = 1; i <= 1000000; i++){
            child = addParent(child, i);
        }
        List<List<Integer>> result = BinaryTree.getValuesPerLevel(child);
        assertThat(result).hasSize(1_000_001);
    }

    private BinaryTree.Node addParent(BinaryTree.Node child, int i) {
        return new BinaryTree.Node(i, child, null);
    }

}
