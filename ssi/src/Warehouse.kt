interface Warehouse {
    fun addItem(item: Item)
    fun removeItem(itemNumber: Int)
    fun updateQuantity(itemNumber: Int, newQuantity: Int)
}

