enum class NodeType {
	NT_CONST, NT_VAR,
	NT_ADD, NT_MUL
}

data class Node(
	var value: String? = null,
	var type: NodeType,
	var left: Node? = null,
	var right: Node? = null,
	var diff: Node? = null)

fun variable(ch: String) = Node(ch, NodeType.NT_VAR)
fun constant(ch: String) = Node(ch, NodeType.NT_CONST)
fun number(i: Int) = Node(i.toString(), NodeType.NT_CONST)
fun MUL(left: Node, right: Node): Node = Node("*", NodeType.NT_MUL, left, right)
fun ADD(left: Node, right: Node): Node = Node("+", NodeType.NT_ADD, left, right)

fun Node.toEquation():String {
	assert(!(left == null && right != null) && !(left != null && right == null))
	if(left == null && right == null) {
		return this.value!!
	} else {
		return "("+left!!.toEquation() + this.value + right!!.toEquation()+")"
	}
}

fun Node.diffLeaves() {
	assert(!(left == null && right != null) && !(left != null && right == null))
	if(this.left == null || this.right == null) { // leaf node
		when(this.type) {
			NodeType.NT_CONST -> {
				this.diff = Node("0", NodeType.NT_CONST)
			}
			NodeType.NT_VAR -> {
				this.diff = Node("1", NodeType.NT_CONST)
			}
			NodeType.NT_ADD, NodeType.NT_MUL -> error("UNEXPECTED OPERATION")
		}
	} else {
		this.left!!.diffLeaves()
		this.right!!.diffLeaves()
	}
}

fun Node.diff() {
	if(this.left == null || this.right == null)
		error("ERR")
	if(this.diff != null)
		return
	if(this.left!!.diff == null && this.right!!.diff == null) {
		this.left!!.diff()
		this.right!!.diff()
	}
	if(this.left!!.diff != null && this.right!!.diff == null) {
		this.right!!.diff()
	}
	if(this.right!!.diff != null && this.left!!.diff == null) {
		this.left!!.diff()
	}
	if(this.left!!.diff != null && this.right!!.diff != null) {
		when(this.type) {
			NodeType.NT_ADD ->
				this.diff = ADD(this.left!!.diff!!, this.right!!.diff!!)
			NodeType.NT_MUL ->
				this.diff = ADD(
					MUL(
						this.left!!.diff!!,
						this.right!!
					),
					MUL(
						this.left!!,
						this.right!!.diff!!
					)
				)
			else -> error("ERROR")
		}
		//this.diff = Node(this.value, this.type, this.left!!.diff, this.right!!.diff)
	}
}

fun Node.simplify() {
	if(this.left == null || this.right == null)
		return
	//println(head.diff!!.toEquation())
	when(this.type) {
		NodeType.NT_ADD -> {
			if(this.left!!.type == NodeType.NT_CONST && this.left!!.value == "0") {
				this.value = this.right!!.value
				this.type = this.right!!.type
				this.diff = this.right!!.diff
				this.left = this.right!!.left
				this.right = this.right!!.right
			} else if(this.right!!.type == NodeType.NT_CONST && this.right!!.value == "0") {
				this.value = this.left!!.value
				this.type = this.left!!.type
				this.diff = this.left!!.diff
				this.right = this.left!!.right
				this.left = this.left!!.left
			}
		}
		NodeType.NT_MUL -> {
			if(this.left!!.type == NodeType.NT_CONST && this.left!!.value == "1") {
				this.value = this.right!!.value
				this.type = this.right!!.type
				this.diff = this.right!!.diff
				this.left = this.right!!.left
				this.right = this.right!!.right
			} else if(this.right!!.type == NodeType.NT_CONST && this.right!!.value == "1") {
				this.value = this.left!!.value
				this.type = this.left!!.type
				this.diff = this.left!!.diff
				this.right = this.left!!.right
				this.left = this.left!!.left
			} else if((this.left!!.type == NodeType.NT_CONST && this.left!!.value == "0")
				|| (this.right!!.type == NodeType.NT_CONST && this.right!!.value == "0")) {
				this.value = "0"
				this.type = NodeType.NT_CONST
				this.left = null
				this.right = null
				this.diff = number(0)
			}

		}
		else -> {}
	}
	//println("after: "+head.diff!!.toEquation())
	if(this.left != null)
		this.left!!.simplify()
	if(this.right != null && this.left != null)
		this.right!!.simplify()
}
lateinit var head:Node

fun main() {
	head = MUL(
		variable("X"),
		ADD(
			MUL(
				number(2),
				variable("X")
			),
			number(1)
		)
	)
	println("f(x) = ${head.toEquation()}")
	head.diffLeaves()
	head.diff()
	//println("f'(x) = ${head.diff!!.toEquation()}")
	head.diff!!.simplify()
	head.diff!!.simplify()
	println("f'(x) = ${head.diff!!.toEquation()}")
	head.diff!!.diffLeaves()
	head.diff!!.diff()
	head.diff!!.simplify()
	head.diff!!.simplify()
	head.diff!!.simplify()
	println("f''(x) = ${head.diff!!.diff!!.toEquation()}")
}