fun main() {
    val warehouse = WarehouseManager()
    val item = InventoryItem("Test", 1, "desc", 5, "A1")
    try {
        println("Adding item first time...")
        warehouse.addItem(item)
        println("Adding item second time (should throw)...")
        warehouse.addItem(item)
        println("Second add did NOT throw (unexpected)")
    } catch (e: Exception) {
        println("Caught exception as expected: ${'$'}{e::class.simpleName} - ${'$'}{e.message}")
    }
}

