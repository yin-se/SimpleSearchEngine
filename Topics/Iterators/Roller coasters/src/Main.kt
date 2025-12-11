fun checkHeight(iterator: Iterator<Int>) {
    // write your code here
}

fun main() {
    val list = readln().split(" ").map(Integer::parseInt).toList()
    checkHeight(list.iterator())
}