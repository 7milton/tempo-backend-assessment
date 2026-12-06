import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterTest {
  @Test
  fun `filters the example from the exercise`() {
    val forest = ArrayBasedHierarchy(
      intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11),
      intArrayOf(0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2)
    )

    val result = forest.filter { it % 3 != 0 }

    assertEquals("[1:0, 2:1, 5:1, 8:0, 10:1, 11:2]", result.formatString())
  }

  @Test
  fun `empty input produces an empty hierarchy`() {
    val empty = ArrayBasedHierarchy(intArrayOf(), intArrayOf())
    assertEquals(0, empty.filter { error("Empty input has no IDs") }.size)
  }

  @Test
  fun `accepting every node preserves root and sibling order`() {
    val forest = ArrayBasedHierarchy(intArrayOf(20, 7, -3, 0), intArrayOf(0, 1, 1, 0))
    assertEquals("[20:0, 7:1, -3:1, 0:0]", forest.filter { true }.formatString())
  }

  @Test
  fun `rejecting all roots removes even matching descendants`() {
    val forest = ArrayBasedHierarchy(intArrayOf(20, 7, 30, 8), intArrayOf(0, 1, 0, 1))
    assertEquals(0, forest.filter { it < 10 }.size)
  }

  @Test
  fun `a matching second child is pruned with its rejected parent`() {
    val tree = ArrayBasedHierarchy(intArrayOf(10, 20, 30), intArrayOf(0, 1, 1))

    val result = tree.filter { it == 30 }

    assertEquals(0, result.size)
  }

  @Test
  fun `rejection ends at a sibling or a shallower branch`() {
    val forest = ArrayBasedHierarchy(
      intArrayOf(50, 20, 31, 32, 21, 33, 22, 23, 34, 24, 60),
      intArrayOf( 0,  1,  2,  3,  1,  2,  1,  2,  3,  1,  0)
    )

    val result = forest.filter { it != 20 && it != 23 }

    assertEquals("[50:0, 21:1, 33:2, 22:1, 24:1, 60:0]", result.formatString())
  }

  @Test
  fun `handles a deeply nested tree without exhausting the call stack`() {
    val nodeCount = 100_000
    val chain = ArrayBasedHierarchy(IntArray(nodeCount) { it }, IntArray(nodeCount) { it })
    val cutoff = nodeCount - 2

    val result = chain.filter { it != cutoff }

    assertEquals(cutoff, result.size)
    assertEquals(cutoff - 1, result.nodeId(result.size - 1))
    assertEquals(cutoff - 1, result.depth(result.size - 1))
  }
}
