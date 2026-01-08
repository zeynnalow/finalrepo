class NonPerishableItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    quantity: Int,
    location: String,
    private var shelfLife: String = "Indefinite"
) : InventoryItem(itemName, itemNumber, itemDescription, quantity, location) {

    fun getShelfLife(): String = shelfLife

    fun setShelfLife(newShelfLife: String) {
        shelfLife = newShelfLife
    }
}
